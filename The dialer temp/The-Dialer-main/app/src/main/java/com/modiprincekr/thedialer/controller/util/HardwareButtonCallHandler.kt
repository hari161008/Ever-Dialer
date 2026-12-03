package com.modiprincekr.thedialer.controller.util

import android.content.Context
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.TelecomManager
import android.view.KeyEvent
import com.modiprincekr.thedialer.controller.CallService

/**
 * Shared handler for in-call / ringing hardware button shortcuts (Volume Up, Volume Down,
 * Power Button, Headset Hook) used by [com.modiprincekr.thedialer.view.screen.CallActivity]
 * and [com.modiprincekr.thedialer.controller.VolumeDndAccessibilityService].
 *
 * Strictly intercepts hardware keys ONLY when a call is actively ringing or in progress,
 * and consumes both ACTION_DOWN and ACTION_UP so system volume dialogs do not pop up.
 */
object HardwareButtonCallHandler {

    fun isCallRingingOrActive(context: Context): Boolean {
        val activeState = CallService.currentCallSession.value?.state
        val incomingState = CallService.incomingCallSession.value?.state
        val sessionBusy = isBusyCallState(activeState) || isBusyCallState(incomingState)
        if (sessionBusy) return true

        return try {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            @Suppress("DEPRECATION")
            tm?.isInCall == true
        } catch (_: Throwable) {
            false
        }
    }

    private fun isBusyCallState(state: Int?): Boolean {
        return state == Call.STATE_RINGING ||
            state == Call.STATE_ACTIVE ||
            state == Call.STATE_DIALING ||
            state == Call.STATE_CONNECTING ||
            state == Call.STATE_HOLDING ||
            state == Call.STATE_PULLING_CALL
    }

    fun handleCallHardwareKey(
        context: Context,
        prefs: PreferenceManager,
        event: KeyEvent
    ): Boolean {
        if (!prefs.getBoolean(PreferenceManager.KEY_HARDWARE_BUTTONS_ENABLED, true)) {
            return false
        }

        val session = CallService.currentCallSession.value ?: CallService.incomingCallSession.value
        val activeState = session?.state
        val incState = CallService.incomingCallSession.value?.state
        val isRinging = activeState == Call.STATE_RINGING || incState == Call.STATE_RINGING
        val isInCall = isBusyCallState(activeState) || isCallRingingOrActive(context)

        if (!isRinging && !isInCall) {
            return false
        }

        val isDown = event.action == KeyEvent.ACTION_DOWN
        val shouldExecute = isDown && event.repeatCount == 0

        return when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                val action = prefs.getString(PreferenceManager.KEY_HW_VOL_UP_RINGING, "silence") ?: "silence"
                handleVolumeShortcut(context, action, isRinging, shouldExecute)
            }
            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                val action = prefs.getString(PreferenceManager.KEY_HW_VOL_DOWN_RINGING, "silence") ?: "silence"
                handleVolumeShortcut(context, action, isRinging, shouldExecute)
            }
            KeyEvent.KEYCODE_POWER, KeyEvent.KEYCODE_HEADSETHOOK -> {
                val action = prefs.getString(PreferenceManager.KEY_HW_POWER_ACTION, "default") ?: "default"
                handlePowerShortcut(context, action, isRinging, shouldExecute)
            }
            else -> false
        }
    }

    private fun handleVolumeShortcut(
        context: Context,
        action: String,
        isRinging: Boolean,
        shouldExecute: Boolean
    ): Boolean {
        return when (action) {
            "silence" -> {
                if (!isRinging) return false
                if (shouldExecute) {
                    try {
                        val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                        @Suppress("DEPRECATION")
                        tm?.silenceRinger()
                    } catch (_: Throwable) {}
                    silenceRingingCall(context)
                }
                true
            }
            "answer" -> {
                if (!isRinging) return false
                if (shouldExecute) {
                    CallService.answerCall()
                }
                true
            }
            "decline" -> {
                if (shouldExecute) {
                    CallService.declineCall()
                }
                true
            }
            "mute" -> {
                if (isRinging) return false
                if (shouldExecute) {
                    val currentlyMuted = CallService.audioState.value?.isMuted == true
                    CallService.setMuted(!currentlyMuted)
                }
                true
            }
            "speaker" -> {
                if (isRinging) return false
                if (shouldExecute) {
                    val currentRoute = CallService.audioState.value?.route ?: CallAudioState.ROUTE_EARPIECE
                    val nextRoute = if (currentRoute == CallAudioState.ROUTE_SPEAKER) {
                        CallAudioState.ROUTE_EARPIECE
                    } else {
                        CallAudioState.ROUTE_SPEAKER
                    }
                    CallService.setAudioRoute(nextRoute)
                }
                true
            }
            else -> false
        }
    }

    private fun handlePowerShortcut(
        context: Context,
        action: String,
        isRinging: Boolean,
        shouldExecute: Boolean
    ): Boolean {
        return when (action) {
            "silence" -> {
                if (!isRinging) return false
                if (shouldExecute) {
                    try {
                        val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                        @Suppress("DEPRECATION")
                        tm?.silenceRinger()
                    } catch (_: Throwable) {}
                    silenceRingingCall(context)
                }
                true
            }
            "end_call" -> {
                if (shouldExecute) {
                    CallService.declineCall()
                }
                true
            }
            "answer_or_end" -> {
                if (shouldExecute) {
                    if (isRinging) CallService.answerCall() else CallService.declineCall()
                }
                true
            }
            else -> false
        }
    }
}
