package com.ghostmode.app.system

import android.content.Context
import com.ghostmode.app.data.GhostStateRepository
import com.ghostmode.app.data.RestartHint
import com.ghostmode.app.domain.GhostModeController
import com.ghostmode.app.domain.TurnOutcome
import com.ghostmode.app.domain.WorkProfileTrigger
import com.ghostmode.app.scheduling.TimerManager
import com.ghostmode.app.service.StatusNotificationManager
import com.ghostmode.app.tile.GhostTileService
import com.ghostmode.app.widget.GhostWidgetProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Entry point for every user- or system-triggered mode change (app, tile, widget, shortcuts,
 * schedule, timer, notification). Keeps alarms and system surfaces consistent with the result.
 */
class GhostActions(
    private val context: Context,
    val controller: GhostModeController,
    private val state: GhostStateRepository,
    private val scope: CoroutineScope
) {

    suspend fun turnOn(timerMinutes: Int? = null): TurnOutcome =
        turnOnUntil(timerMinutes?.let { System.currentTimeMillis() + it * MILLIS_PER_MINUTE })

    /** Turns the mode on and, if [offAtMs] is set, arms the auto turn-off timer for that moment. */
    suspend fun turnOnUntil(offAtMs: Long?): TurnOutcome {
        val outcome = if (state.isOn.value) controller.reapply() else controller.turnOn()
        if (offAtMs != null && state.isOn.value) armTimerAt(offAtMs)
        refreshSurfaces()
        return outcome
    }

    suspend fun turnOff(): TurnOutcome {
        val outcome = controller.turnOff()
        if (!state.isOn.value) TimerManager.cancel(context)
        refreshSurfaces()
        return outcome
    }

    /**
     * Brings the mode in line with the work profile (#23) when the trigger is enabled in Settings.
     * Only a mode the trigger turned on is turned off again, see [WorkProfileTrigger].
     */
    suspend fun syncWithWorkProfile() {
        if (!state.workProfileTriggerEnabled.value) return
        val paused = WorkProfile.isPaused(context)
        when (WorkProfileTrigger.action(paused, state.isOn.value, state.workProfileOwnsMode.value)) {
            WorkProfileTrigger.Action.TURN_ON -> {
                turnOn()
                if (state.isOn.value) state.setWorkProfileOwnsMode(true)
            }
            WorkProfileTrigger.Action.TURN_OFF -> turnOff()
            WorkProfileTrigger.Action.NONE -> Unit
        }
    }

    suspend fun toggle(): TurnOutcome = if (state.isOn.value) turnOff() else turnOn()

    suspend fun retryRestore(): TurnOutcome {
        val outcome = controller.retryRestore()
        refreshSurfaces()
        return outcome
    }

    fun dismissPendingRestore() {
        controller.dismissPendingRestore()
        refreshSurfaces()
    }

    suspend fun reapply(): TurnOutcome {
        val outcome = controller.reapply()
        refreshSurfaces()
        return outcome
    }

    /** Fire-and-forget variant for callers without their own coroutine scope. */
    fun launch(block: suspend GhostActions.() -> Unit): Job = scope.launch { block() }

    fun armTimerAt(fireAtMs: Long) {
        state.setTimerFireAtMs(fireAtMs)
        TimerManager.schedule(context, fireAtMs)
    }

    fun cancelTimer() {
        TimerManager.cancel(context)
        state.clearTimer()
    }

    fun refreshSurfaces() {
        val isOn = state.isOn.value
        GhostWidgetProvider.refreshAll(context, isOn)
        GhostTileService.requestTileUpdate(context)
        StatusNotificationManager.update(
            context = context,
            isOn = isOn,
            showStatus = state.notificationEnabled.value,
            sinceMs = state.isOnTimestampMs.value,
            needsReapply = controller.needsReapply(),
            callsMayComeThrough = controller.restartHint() == RestartHint.VOLTE_FORCED
        )
    }

    private companion object {
        const val MILLIS_PER_MINUTE = 60_000L
    }
}
