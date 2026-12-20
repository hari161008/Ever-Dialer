package com.coolappstore.evercallrecorder.by.svhp.services.call

import android.content.Context
import android.content.Intent
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.data.call.EnrichedCallData
import com.coolappstore.evercallrecorder.by.svhp.services.RecordingDecisionEngine
import com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService
import com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingServiceState
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger

/**
 * Lightweight bridge kept for Ever Dialer's [AppFeatures] integration.
 * Forwards in-dialer call-answered and multi-call/conference events to [RecordingForegroundService].
 */
class CallSessionManager private constructor(context: Context) {

    companion object {
        private const val TAG = "SCR:CallSessionManager"

        @Volatile
        private var INSTANCE: CallSessionManager? = null

        fun getInstance(context: Context): CallSessionManager {
            return INSTANCE ?: synchronized(this) {
                val safeContext = context.applicationContext
                INSTANCE ?: CallSessionManager(safeContext).also { INSTANCE = it }
            }
        }
    }

    private val appContext = context.applicationContext
    private val appPreferences = AppPreferences(appContext)

    /**
     * Called by Ever Dialer when the user answers an incoming call or an outgoing call
     * transitions to ACTIVE in the dialer. If RECORD_ON_ANSWER is enabled and the
     * recording service is in standby, this promotes it to active recording.
     */
    fun notifyCallAnsweredInDialer() {
        if (!appPreferences.isCallRecordingEnabled()) return
        val state = RecordingForegroundService.globalServiceState.value
        if (state.isRecordingActive) return
        val standbyMeta = (state as? RecordingServiceState.Standby)?.metadata ?: return
        if (!appPreferences.isRecordOnAnswerEnabled()) return

        val shouldRecord = RecordingDecisionEngine.getInstance(appContext).shouldAutoRecord(standbyMeta)
        if (!shouldRecord) {
            AppLogger.i(TAG, "notifyCallAnsweredInDialer() -> auto-record rules returned false; staying in standby")
            return
        }

        AppLogger.d(TAG, "notifyCallAnsweredInDialer() -> promoting standby to ACTION_START_RECORDING")
        try {
            val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
                action = RecordingForegroundService.ACTION_START_RECORDING
                putExtra(EnrichedCallData.EXTRA_METADATA, standbyMeta)
            }
            androidx.core.content.ContextCompat.startForegroundService(appContext, intent)
        } catch (e: Exception) {
            AppLogger.w(TAG, "Failed to notify RecordingForegroundService of call answer: ${e.message}")
        }
    }

    /**
     * Called by Ever Dialer when all calls in the dialer have ended.
     * Ensures any active or starting recording session is cleanly stopped.
     */
    fun notifyAllCallsEndedInDialer() {
        val state = RecordingForegroundService.globalServiceState.value
        if (state.isRecordingActive || state is RecordingServiceState.Starting) {
            AppLogger.i(TAG, "notifyAllCallsEndedInDialer() -> ending active/starting recording session")
            RecordingDecisionEngine.getInstance(appContext).endRecordingSession()
        }
    }

    /**
     * Called by Ever Dialer when a second call is added or calls are merged into a conference.
     */
    fun updateMultiCall(secondNumber: String?, isMerged: Boolean) {
        if (!appPreferences.isCallRecordingEnabled()) return
        AppLogger.i(TAG, "updateMultiCall: secondNum=$secondNumber, isMerged=$isMerged")
        // Multi-call metadata is persisted via MultiCallRecordStore for HomeViewModel display.
    }
}
