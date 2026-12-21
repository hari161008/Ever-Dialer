/*
 * EverCallRecorder: Call recording powered through Shizuku or Root!
 *  This software is licensed under the GNU General Public License v3 or later.
 */

package com.coolappstore.evercallrecorder.by.svhp.integrations.root

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.coolappstore.evercallrecorder.by.svhp.IShellService
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Manages binding and lifecycle of [RootShellService] via libsu [RootService].
 * Provides the same [IShellService] AIDL interface as [com.coolappstore.evercallrecorder.by.svhp.integrations.shizuku.ShizukuConnectionManager].
 */
class RootConnectionManager(
    private val context: Context,
    private val onBinderDied: () -> Unit = {}
) {

    companion object {
        private const val TAG = "SCR:RootConnectionManager"

        /**
         * Fast non-blocking check using libsu's cached shell state.
         * Returns true only if a root shell has already been constructed and root was granted.
         */
        fun isRootGrantedCached(): Boolean {
            return try {
                Shell.isAppGrantedRoot() == true
            } catch (e: Exception) {
                AppLogger.w(TAG, "Error checking cached root status: ${e.message}", e)
                false
            }
        }

        /**
         * Suspends on [Dispatchers.IO] to construct the root shell (prompting the user if needed)
         * and returns whether root access was granted.
         */
        suspend fun checkAndRequestRoot(): Boolean = withContext(Dispatchers.IO) {
            try {
                Shell.getShell()
                Shell.isAppGrantedRoot() == true
            } catch (e: Exception) {
                AppLogger.e(TAG, "Failed to acquire root shell", e)
                false
            }
        }
    }

    private var serviceConnection: ServiceConnection? = null

    /**
     * Ensures root access is granted and binds [RootShellService], returning the [IShellService] proxy.
     *
     * @throws SecurityException if root access is denied or the device is not rooted.
     * @throws IllegalStateException if binding fails or returns a null binder.
     */
    suspend fun getShellService(): IShellService {
        val granted = checkAndRequestRoot()
        if (!granted) {
            throw SecurityException("Root permission denied or device is not rooted")
        }

        return withContext(Dispatchers.Main) {
            suspendCancellableCoroutine { continuation ->
                var isConnecting = true

                val connection = object : ServiceConnection {
                    override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                        isConnecting = false
                        if (binder != null) {
                            val proxy = IShellService.Stub.asInterface(binder)
                            AppLogger.i(TAG, "RootShellService connected successfully")
                            if (continuation.isActive) {
                                continuation.resume(proxy)
                            }
                        } else {
                            val e = IllegalStateException("RootService returned a null binder")
                            AppLogger.e(TAG, "RootShellService connected with null binder", e)
                            if (continuation.isActive) {
                                continuation.resumeWithException(e)
                            }
                        }
                    }

                    override fun onServiceDisconnected(name: ComponentName?) {
                        AppLogger.d(TAG, "RootShellService disconnected prematurely")
                        serviceConnection = null
                        if (isConnecting && continuation.isActive) {
                            isConnecting = false
                            continuation.resumeWithException(
                                IllegalStateException("RootShellService disconnected prematurely")
                            )
                        } else {
                            onBinderDied()
                        }
                    }
                }

                serviceConnection = connection

                continuation.invokeOnCancellation {
                    unbind()
                }

                try {
                    AppLogger.i(TAG, "Binding RootShellService...")
                    RootService.bind(
                        Intent(context, RootShellService::class.java),
                        connection
                    )
                } catch (e: Exception) {
                    isConnecting = false
                    serviceConnection = null
                    AppLogger.e(TAG, "Failed to bind RootShellService", e)
                    if (continuation.isActive) {
                        continuation.resumeWithException(e)
                    }
                }
            }
        }
    }

    /**
     * Unbinds [RootShellService] if currently bound.
     */
    fun unbind() {
        val conn = serviceConnection ?: return
        serviceConnection = null
        val doUnbind = Runnable {
            try {
                RootService.unbind(conn)
                AppLogger.i(TAG, "RootShellService unbound")
            } catch (e: Exception) {
                AppLogger.e(TAG, "Error while unbinding RootShellService", e)
            }
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            doUnbind.run()
        } else {
            Handler(Looper.getMainLooper()).post(doUnbind)
        }
    }
}
