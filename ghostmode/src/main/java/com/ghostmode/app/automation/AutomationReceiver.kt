package com.ghostmode.app.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.ghostmode.app.appGraph
import com.ghostmode.app.data.CommandLogEntry
import com.ghostmode.app.domain.GhostModeController
import kotlin.math.roundToLong

/**
 * Lets Tasker, Automate, MacroDroid or `adb` turn the mode on and off with a broadcast (#14).
 * Off by default: while it is off, every request is dropped and noted in the command log, so a
 * user wondering why their automation does nothing can see it there.
 *
 * Manifest receivers only get broadcasts aimed at the app, so senders must set the package:
 * `am broadcast -p com.ghostmode.app -a com.ghostmode.app.action.TURN_ON --ei minutes 60`.
 */
class AutomationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action?.takeIf { it in ACTIONS } ?: return
        val graph = context.appGraph
        val state = graph.state
        val nowMs = System.currentTimeMillis()
        if (!state.automationEnabled.value) {
            Log.w(TAG, "Ignored $action: automation is off in Settings")
            state.appendLog(note(nowMs, action, NOTE_DISABLED))
            return
        }
        val extras = intent.extras
        // Bundle.get is deprecated, but only it returns an extra without knowing its type first.
        @Suppress("DEPRECATION")
        val timer = timer(nowMs) { name -> extras?.get(name) }
        val turnsOn = action == ACTION_TURN_ON || (action == ACTION_TOGGLE && !state.isOn.value)
        if (turnsOn && timer is Timer.Invalid) {
            // A typo in the timer must not leave the phone silent with no end, so nothing changes.
            Log.w(TAG, "Ignored $action: the ${timer.extra} extra is not a valid timer")
            state.appendLog(note(nowMs, action, NOTE_BAD_TIMER.format(timer.extra)))
            return
        }
        val offAtMs = (timer as? Timer.Set)?.offAtMs
        state.appendLog(note(nowMs, action, NOTE_RECEIVED))
        val pendingResult = goAsync()
        graph.actions.launch {
            try {
                when (action) {
                    ACTION_TURN_ON -> turnOnUntil(offAtMs)
                    ACTION_TURN_OFF -> turnOff()
                    ACTION_TOGGLE -> if (state.isOn.value) turnOff() else turnOnUntil(offAtMs)
                }
            } catch (error: Exception) {
                Log.e(TAG, "Handling $action failed", error)
            } finally {
                pendingResult.finish()
            }
        }
    }

    /** The auto turn-off timer a request asks for. */
    sealed interface Timer {
        data object None : Timer
        data class Set(val offAtMs: Long) : Timer
        data class Invalid(val extra: String) : Timer
    }

    companion object {
        private const val TAG = "GhostAutomation"
        const val ACTION_TURN_ON = "com.ghostmode.app.action.TURN_ON"
        const val ACTION_TURN_OFF = "com.ghostmode.app.action.TURN_OFF"
        const val ACTION_TOGGLE = "com.ghostmode.app.action.TOGGLE"
        const val EXTRA_MINUTES = "minutes"
        const val EXTRA_SECONDS = "seconds"
        const val EXTRA_UNTIL = "until"
        private val ACTIONS = setOf(ACTION_TURN_ON, ACTION_TURN_OFF, ACTION_TOGGLE)

        /** In order of precedence when a request sets more than one. */
        private val TIMER_EXTRAS = listOf(EXTRA_UNTIL, EXTRA_SECONDS, EXTRA_MINUTES)

        const val NOTE_RECEIVED = "Request from an automation app."
        const val NOTE_DISABLED = "An automation app asked to change Ghost Mode, but automation is off in Settings."
        const val NOTE_BAD_TIMER = "Ignored a request from an automation app: the %s extra must give a turn-off time " +
            "between 1 second and 7 days from now."

        /**
         * Reads the timer from the extras: `minutes` and `seconds` count from [nowMs], `until` is Unix time
         * in seconds or milliseconds. `until` wins over `seconds`, which wins over `minutes`; a wrong value
         * in the winning extra makes the timer [Timer.Invalid] rather than falling back to the next one.
         */
        fun timer(nowMs: Long, extra: (String) -> Any?): Timer {
            val name = TIMER_EXTRAS.firstOrNull { extra(it) != null } ?: return Timer.None
            val value = number(extra(name)) ?: return Timer.Invalid(name)
            val durationMs = when (name) {
                EXTRA_UNTIL -> (if (value >= MS_TIMESTAMP_FROM) value else value * MILLIS_PER_SECOND).roundToLong() - nowMs
                EXTRA_SECONDS -> (value * MILLIS_PER_SECOND).roundToLong()
                else -> (value * MILLIS_PER_MINUTE).roundToLong()
            }
            return if (durationMs in MIN_TIMER_MS..MAX_TIMER_MS) Timer.Set(nowMs + durationMs) else Timer.Invalid(name)
        }

        /** `am` and Automate send ints, longs or doubles; Tasker sends every extra as a string. */
        private fun number(raw: Any?): Double? = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.trim().toDoubleOrNull()
            else -> null
        }?.takeIf { it.isFinite() }

        private fun note(nowMs: Long, action: String, text: String) =
            CommandLogEntry(nowMs, action, text, "", GhostModeController.EXIT_NOTE)

        private const val MILLIS_PER_SECOND = 1_000.0
        private const val MILLIS_PER_MINUTE = 60_000.0
        private const val MIN_TIMER_MS = 1_000L

        /** A week; longer timers are almost certainly a typo. */
        private const val MAX_TIMER_MS = 7 * 24 * 3_600_000L

        /** As seconds this would be the year 5138, as milliseconds 1973: anything above is milliseconds. */
        private const val MS_TIMESTAMP_FROM = 100_000_000_000.0
    }
}
