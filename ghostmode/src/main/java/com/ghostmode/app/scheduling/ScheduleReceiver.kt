package com.ghostmode.app.scheduling

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.ghostmode.app.appGraph

/**
 * Handles schedule boundaries plus system events that invalidate alarms or the applied state
 * (boot, clock / time zone change, app update, exact-alarm permission change).
 */
class ScheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != ACTION_TICK && action !in SYSTEM_ACTIONS) return
        val graph = context.appGraph
        val appContext = context.applicationContext
        val boundaryMs = if (action == ACTION_TICK) boundaryOf(intent) else null
        val pendingResult = goAsync()
        graph.actions.launch {
            try {
                if (action == Intent.ACTION_BOOT_COMPLETED) {
                    // Before the re-apply below, which may otherwise unbind again right away (#7).
                    controller.checkRebootWhileUnbound()
                    if (controller.needsReapply()) reapply()
                }
                if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
                    controller.repairSamsungIms()
                }
                applySchedule(boundaryMs, context = appContext)
            } catch (error: Exception) {
                Log.e(TAG, "Handling $action failed", error)
            } finally {
                ScheduleManager.update(appContext)
                refreshSurfaces()
                pendingResult.finish()
            }
        }
    }

    /**
     * At a boundary the mode follows the window that starts or ends there (see
     * [ScheduleWindow.boundaryAction]). On other events it is only turned on, catching up a start
     * missed while the phone was off, and never forced off, so a mode turned on manually survives
     * a reboot.
     */
    private suspend fun com.ghostmode.app.system.GhostActions.applySchedule(boundaryMs: Long?, context: Context) {
        val state = context.appGraph.state
        if (!state.scheduleEnabled.value) return
        val entries = state.schedules.value
        val isOn = state.isOn.value
        if (boundaryMs != null) {
            when (ScheduleWindow.boundaryAction(boundaryMs, entries, isOn)) {
                ScheduleWindow.BoundaryAction.TURN_ON -> turnOn()
                ScheduleWindow.BoundaryAction.TURN_OFF -> turnOff()
                ScheduleWindow.BoundaryAction.NONE -> Unit
            }
        } else if (!isOn && ScheduleWindow.isActive(System.currentTimeMillis(), entries)) {
            turnOn()
        }
    }

    /** The minute the alarm was set for; alarms armed by 0.2.x carry none, so use the current minute. */
    private fun boundaryOf(intent: Intent): Long {
        val armed = intent.getLongExtra(EXTRA_BOUNDARY_MS, 0L)
        if (armed > 0L) return armed
        val now = System.currentTimeMillis()
        return now - now % MINUTE_MS
    }

    companion object {
        private const val TAG = "GhostSchedule"
        private const val MINUTE_MS = 60_000L
        const val ACTION_TICK = "com.ghostmode.app.schedule.TICK"
        const val EXTRA_BOUNDARY_MS = "boundary_ms"

        private val SYSTEM_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            // AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED (API 31); only ever delivered on 31+.
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        )
    }
}
