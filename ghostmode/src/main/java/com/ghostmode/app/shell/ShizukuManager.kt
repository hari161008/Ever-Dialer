package com.ghostmode.app.shell

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.net.Uri
import android.os.IBinder
import android.os.RemoteException
import com.ghostmode.app.BuildConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku

enum class ShizukuStatus { NOT_INSTALLED, NOT_RUNNING, NO_PERMISSION, READY }

enum class ShizukuAutoStartRequest { UNSUPPORTED, MISSING_AUTH, BROADCAST_SENT, BROADCAST_FAILED }

/**
 * Owns the connection to Shizuku (or Sui / compatible forks) and a single bound user service.
 * One instance lives for the whole process — see [com.ghostmode.app.AppGraph].
 *
 * Commands normally run in the user service. When it doesn't come up within [bindTimeoutMs]
 * (Shizuku can't start it on Android 17), they run through [ShizukuDirectProcess] instead, and later
 * commands go there straight away until Shizuku restarts or the user service connects after all.
 */
open class ShizukuManager(
    private val context: Context? = null,
    private val bindTimeoutMs: Long = BIND_TIMEOUT_MS
) {

    protected val statusFlow = MutableStateFlow(ShizukuStatus.NOT_INSTALLED)
    val status: StateFlow<ShizukuStatus> = statusFlow.asStateFlow()

    private val autoStartStore = context?.let(::ShizukuAutoStartStore)

    private val userServiceArgs: Shizuku.UserServiceArgs? = context?.let {
        Shizuku.UserServiceArgs(ComponentName(it.packageName, UserService::class.java.name))
            .tag(USER_SERVICE_TAG)
            .daemon(false)
            .processNameSuffix(PROCESS_NAME_SUFFIX)
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)
    }

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        // A new Shizuku server (or another fork) may start the user service fine.
        userServiceUnavailable = false
        refresh()
    }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        // The user service dies together with the Shizuku server and onServiceDisconnected is
        // not guaranteed to be delivered, so forget the connection explicitly.
        resetConnection()
        refresh()
    }
    private val permissionResultListener = Shizuku.OnRequestPermissionResultListener { _, _ -> refresh() }

    private val userServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(componentName: ComponentName, binder: IBinder) {
            if (!binder.pingBinder()) return
            onUserServiceConnected(IUserService.Stub.asInterface(binder))
        }

        override fun onServiceDisconnected(componentName: ComponentName) {
            resetConnection()
        }
    }

    private val connectionLock = Any()
    private val executionMutex = Mutex()

    @Volatile private var started = false
    @Volatile private var connectedService: IUserService? = null
    @Volatile private var connectionAwaiter: CompletableDeferred<IUserService>? = null
    @Volatile private var isUserServiceBound = false
    @Volatile private var userServiceUnavailable = false

    /** True while commands bypass the user service because it didn't start; shown in Diagnostics. */
    val runsCommandsDirectly: Boolean get() = userServiceUnavailable

    fun start() {
        if (started) return
        started = true
        runShizukuCall { Shizuku.addBinderReceivedListenerSticky(binderReceivedListener) }
        runShizukuCall { Shizuku.addBinderDeadListener(binderDeadListener) }
        runShizukuCall { Shizuku.addRequestPermissionResultListener(permissionResultListener) }
        refresh()
    }

    open fun refresh() {
        statusFlow.value = computeStatus()
    }

    /** True only for Shizuku builds that include the optional auto-start receiver. */
    fun supportsAutoStart(): Boolean {
        val ctx = context ?: return false
        return try {
            ctx.packageManager.getReceiverInfo(
                ComponentName(SHIZUKU_PACKAGE, AUTO_START_RECEIVER),
                0
            )
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        } catch (_: RuntimeException) {
            false
        }
    }

    /** Sends the package-scoped start broadcast when an auth value has been configured. */
    fun requestAutoStart(): ShizukuAutoStartRequest {
        val ctx = context ?: return ShizukuAutoStartRequest.UNSUPPORTED
        if (!supportsAutoStart()) return ShizukuAutoStartRequest.UNSUPPORTED
        val auth = autoStartStore?.read()?.takeIf(String::isNotBlank)
            ?: return ShizukuAutoStartRequest.MISSING_AUTH

        return try {
            ctx.sendBroadcast(
                Intent(AUTO_START_ACTION)
                    .setComponent(ComponentName(SHIZUKU_PACKAGE, AUTO_START_RECEIVER))
                    .putExtra(AUTO_START_AUTH_EXTRA, auth)
            )
            ShizukuAutoStartRequest.BROADCAST_SENT
        } catch (_: RuntimeException) {
            ShizukuAutoStartRequest.BROADCAST_FAILED
        }
    }

    fun hasAutoStartAuth(): Boolean = autoStartStore?.read()?.isNotBlank() == true

    fun saveAutoStartAuth(auth: String): Boolean {
        val store = autoStartStore ?: return false
        return runCatching {
            store.save(auth)
            true
        }.getOrDefault(false)
    }

    fun clearAutoStartAuth() {
        autoStartStore?.clear()
    }

    fun requestPermission() {
        runShizukuCall {
            if (!Shizuku.isPreV11()) Shizuku.requestPermission(PERMISSION_REQUEST_CODE)
        }
    }

    fun openShizukuApp(): Boolean {
        val ctx = context ?: return false
        for (pkg in SHIZUKU_PACKAGES) {
            val launchIntent = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: continue
            ctx.startActivity(launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        }
        return false
    }

    /**
     * Opens the latest Shizuku release on GitHub in the browser. Google Play is not used:
     * it is missing or disabled on many of the phones this app targets.
     */
    fun openShizukuDownload() {
        val ctx = context ?: return
        for (url in listOf(SHIZUKU_RELEASES_URL, SHIZUKU_SITE_URL)) {
            try {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: ActivityNotFoundException) {
                // No app for this link; try the next one.
            }
        }
    }

    open suspend fun execute(command: String): CommandResult {
        if (status.value != ShizukuStatus.READY) refresh()
        if (status.value != ShizukuStatus.READY) {
            return CommandResult(command, "", ERROR_NOT_READY, EXIT_REMOTE_FAILURE)
        }
        return executionMutex.withLock {
            withContext(Dispatchers.IO) {
                try {
                    val service = obtainServiceOrNull()
                    if (service != null) {
                        CommandResult.fromJson(command, service.runCommand(command))
                    } else {
                        runDirectly(command)
                    }
                } catch (error: RemoteException) {
                    remoteFailure(command, error)
                } catch (error: SecurityException) {
                    remoteFailure(command, error)
                } catch (error: IllegalStateException) {
                    remoteFailure(command, error)
                }
            }
        }
    }

    /** The connected user service, or null when it didn't start in time and commands should run directly. */
    private suspend fun obtainServiceOrNull(): IUserService? {
        val awaiter: CompletableDeferred<IUserService>
        synchronized(connectionLock) {
            connectedService?.let { service ->
                if (isServiceAlive(service)) return service
                connectedService = null
                isUserServiceBound = false
            }
            if (userServiceUnavailable) return null
            // The awaiter must exist before binding: the connection callback may arrive at any time.
            awaiter = connectionAwaiter ?: CompletableDeferred<IUserService>().also { connectionAwaiter = it }
        }
        if (shizukuVersion() < MIN_SHIZUKU_VERSION) throw IllegalStateException(ERROR_UNSUPPORTED_VERSION)
        if (!bindUserServiceIfNeeded()) {
            synchronized(connectionLock) { if (connectionAwaiter === awaiter) connectionAwaiter = null }
            return null
        }
        return withTimeoutOrNull(bindTimeoutMs) { awaiter.await() }
            ?: synchronized(connectionLock) {
                if (connectionAwaiter === awaiter) connectionAwaiter = null
                // The binding stays requested: if the user service shows up late, it is used from then on.
                userServiceUnavailable = connectedService == null
                connectedService
            }
    }

    /** False when the Shizuku server refused the user service, so commands should run directly. */
    private fun bindUserServiceIfNeeded(): Boolean {
        synchronized(connectionLock) {
            if (isUserServiceBound) return true
            isUserServiceBound = true
        }
        try {
            bindUserService()
            return true
        } catch (_: IllegalArgumentException) {
            // Some Shizuku forks check the user service arguments and refuse them outright (#41).
            synchronized(connectionLock) {
                isUserServiceBound = false
                userServiceUnavailable = true
            }
            return false
        } catch (error: RuntimeException) {
            synchronized(connectionLock) { isUserServiceBound = false }
            throw IllegalStateException(error.message ?: ERROR_NOT_READY, error)
        }
    }

    protected fun onUserServiceConnected(service: IUserService) {
        synchronized(connectionLock) {
            connectedService = service
            userServiceUnavailable = false
            connectionAwaiter?.complete(service)
            connectionAwaiter = null
        }
    }

    protected open fun bindUserService() {
        val args = userServiceArgs ?: throw IllegalStateException(ERROR_NOT_READY)
        Shizuku.bindUserService(args, userServiceConnection)
    }

    protected open fun shizukuVersion(): Int = Shizuku.getVersion()

    protected open fun isServiceAlive(service: IUserService): Boolean = service.asBinder().pingBinder()

    protected open fun runDirectly(command: String): CommandResult = ShizukuDirectProcess.run(command)

    private fun resetConnection() {
        synchronized(connectionLock) {
            connectedService = null
            isUserServiceBound = false
            userServiceUnavailable = false
            connectionAwaiter?.completeExceptionally(IllegalStateException(ERROR_SERVICE_DISCONNECTED))
            connectionAwaiter = null
        }
    }

    private fun remoteFailure(command: String, error: Exception): CommandResult {
        refresh()
        return CommandResult(command, "", error.message ?: error.javaClass.simpleName, EXIT_REMOTE_FAILURE)
    }

    private fun runShizukuCall(action: () -> Unit) {
        try {
            action()
        } catch (_: IllegalStateException) {
            refresh()
        } catch (_: RuntimeException) {
            // Shizuku throws plain RuntimeExceptions when the binder is gone.
        }
    }

    private fun computeStatus(): ShizukuStatus {
        if (isBinderAlive()) {
            return if (isPermissionGranted()) ShizukuStatus.READY else ShizukuStatus.NO_PERMISSION
        }
        return if (isShizukuInstalled()) ShizukuStatus.NOT_RUNNING else ShizukuStatus.NOT_INSTALLED
    }

    private fun isShizukuInstalled(): Boolean {
        val pm = context?.packageManager ?: return false
        return SHIZUKU_PACKAGES.any { pkg -> pm.getLaunchIntentForPackage(pkg) != null }
    }

    private fun isBinderAlive(): Boolean = try {
        Shizuku.pingBinder()
    } catch (_: RuntimeException) {
        false
    }

    private fun isPermissionGranted(): Boolean = try {
        !Shizuku.isPreV11() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    } catch (_: RuntimeException) {
        false
    }

    companion object {
        /** Letters, digits, '_' and '.' only: OmniShizuku refuses anything else (#41). */
        const val USER_SERVICE_TAG = "ghost_service"
        const val PROCESS_NAME_SUFFIX = "service"
        const val PERMISSION_REQUEST_CODE = 101
        const val SHIZUKU_PACKAGE = "moe.shizuku.privileged.api"
        const val AUTO_START_ACTION = "moe.shizuku.privileged.api.START"
        private const val AUTO_START_AUTH_EXTRA = "auth"
        private const val AUTO_START_RECEIVER = "moe.shizuku.manager.receiver.ManualStartReceiver"
        const val SHIZUKU_RELEASES_URL = "https://github.com/RikkaApps/Shizuku/releases/latest"
        const val SHIZUKU_SITE_URL = "https://shizuku.rikka.app/download/"
        const val NIGHTZUKU_PACKAGE = "kerneldroid.nightzuku"
        const val OMNISHIZUKU_PACKAGE = "com.krishna.omnishizuku"
        val SHIZUKU_PACKAGES = listOf(SHIZUKU_PACKAGE, "rikka.sui", NIGHTZUKU_PACKAGE, OMNISHIZUKU_PACKAGE)
        const val MIN_SHIZUKU_VERSION = 11

        /** A working user service connects in a second or two; past this, commands run directly. */
        const val BIND_TIMEOUT_MS = 3_000L

        private const val EXIT_REMOTE_FAILURE = -1
        private const val ERROR_NOT_READY = "Shizuku is not ready"
        private const val ERROR_UNSUPPORTED_VERSION = "Installed Shizuku version is not supported"
        private const val ERROR_SERVICE_DISCONNECTED = "Shizuku user service connection was lost"
    }
}
