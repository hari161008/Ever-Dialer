package com.ghostmode.app

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.telephony.TelephonyManager
import com.ghostmode.app.data.AppliedSnapshot
import com.ghostmode.app.data.BuiltInPresetDetector
import com.ghostmode.app.data.GhostStateRepository
import com.ghostmode.app.data.PresetRepository
import com.ghostmode.app.data.SharedPreferencesStore
import com.ghostmode.app.domain.GhostModeController
import com.ghostmode.app.scheduling.ScheduleManager
import com.ghostmode.app.service.WorkProfileService
import com.ghostmode.app.shell.AutoShellExecutor
import com.ghostmode.app.shell.RootShellExecutor
import com.ghostmode.app.shell.ShizukuManager
import com.ghostmode.app.support.UpdateManager
import com.ghostmode.app.system.GhostActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Process-wide object graph. Activity, Ever Dialer host screens, tile, widget and receivers
 * all share the same shell connection, controller (and therefore the same busy lock) and state.
 */
class AppGraph(context: Context) {

    private val appContext = context.applicationContext
    private val observersStarted = AtomicBoolean(false)

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val state = GhostStateRepository(
        SharedPreferencesStore(appContext.getSharedPreferences(GhostStateRepository.PREFS_NAME, Context.MODE_PRIVATE))
    )

    init {
        // Picks the preset that fits this phone on a fresh install (#29).
        state.selectDetectedPresetOnFreshInstall(isFreshInstall(), BuiltInPresetDetector::detectCurrentDevice)
    }

    val presets = PresetRepository(
        SharedPreferencesStore(appContext.getSharedPreferences(PresetRepository.PREFS_NAME, Context.MODE_PRIVATE))
    )

    val root = RootShellExecutor()

    val shizuku = ShizukuManager(appContext).also { it.start() }

    val shell = AutoShellExecutor(root, shizuku, scope)

    val controller = GhostModeController(
        shell = shell,
        presets = presets,
        state = state,
        bootCount = { readBootCount() },
        activeSlots = { readActiveSlots() }
    )

    val actions = GhostActions(appContext, controller, state, scope)

    val updates = UpdateManager(scope)

    fun startObservers(context: Context) {
        if (!observersStarted.compareAndSet(false, true)) return
        val ctx = context.applicationContext
        ScheduleManager.update(ctx)
        WorkProfileService.update(ctx)
        if (state.updateCheckEnabled.value) updates.check()

        // Keep tile, widget and notification in sync with every state change, whoever made it.
        combine(
            state.isOn,
            state.notificationEnabled,
            state.appliedSnapshot
        ) { _, _, _ -> actions.refreshSurfaces() }
            .launchIn(scope)
    }

    /** Slots whose SIM is ready; `getSimState(slot)` needs no permission. */
    private fun readActiveSlots(): Set<Int>? {
        val telephony = appContext.getSystemService(TelephonyManager::class.java) ?: return null
        val slotCount = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            telephony.activeModemCount
        } else {
            @Suppress("DEPRECATION")
            telephony.phoneCount
        }
        return try {
            (0 until slotCount).filter { telephony.getSimState(it) == TelephonyManager.SIM_STATE_READY }.toSet()
        } catch (_: RuntimeException) {
            null
        }
    }

    /** Install and update times are equal until the app is first installed over an older version. */
    private fun isFreshInstall(): Boolean = try {
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            appContext.packageManager.getPackageInfo(appContext.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            appContext.packageManager.getPackageInfo(appContext.packageName, 0)
        }
        info.firstInstallTime == info.lastUpdateTime
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }

    private fun readBootCount(): Int =
        Settings.Global.getInt(appContext.contentResolver, Settings.Global.BOOT_COUNT, AppliedSnapshot.BOOT_COUNT_UNKNOWN)
}

object GhostModeGraph {
    @Volatile
    private var instance: AppGraph? = null

    fun get(context: Context): AppGraph =
        instance ?: synchronized(this) {
            instance ?: AppGraph(context.applicationContext).also { graph ->
                instance = graph
                graph.startObservers(context.applicationContext)
            }
        }

    fun init(context: Context): AppGraph = get(context)
}

val Context.appGraph: AppGraph
    get() = GhostModeGraph.get(this)
