package com.coolappstore.everdialer.by.svhp.controller.sip

import android.Manifest
import android.content.ComponentName
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle
import android.provider.CallLog
import android.telecom.CallAudioState
import android.telecom.Connection
import android.telecom.ConnectionRequest
import android.telecom.ConnectionService
import android.telecom.DisconnectCause
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.modal.data.SipAccount
import org.koin.core.context.GlobalContext
import org.linphone.core.Call
import org.linphone.core.Reason
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Self-managed [ConnectionService] that bridges [SipManager] Linphone calls into Android Telecom
 * so SIP calls use Ever-Dialer's existing [com.coolappstore.everdialer.by.svhp.controller.CallService]
 * and [com.coolappstore.everdialer.by.svhp.view.screen.CallActivity] pipeline.
 */
class SipConnectionService : ConnectionService() {

    private fun resolveSipManager(): SipManager? =
        runCatching { GlobalContext.get().get<SipManager>() }.getOrNull()

    override fun onCreateOutgoingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?
    ): Connection {
        val sipManager = resolveSipManager()
        val accountId = request?.accountHandle?.id
            ?: connectionManagerPhoneAccount?.id
            ?: ""
        val address = request?.address
        val target = address?.schemeSpecificPart ?: ""
        val telecomCallId = UUID.randomUUID().toString()

        val connection = SipConnection(
            context = applicationContext,
            sipManager = sipManager,
            accountId = accountId,
            telecomCallId = telecomCallId,
            isIncoming = false,
            remoteNumber = target
        ).apply {
            setConnectionCapabilities(
                Connection.CAPABILITY_MUTE or
                    Connection.CAPABILITY_HOLD or
                    Connection.CAPABILITY_SUPPORT_HOLD
            )
            audioModeIsVoip = true
            setAddress(address, TelecomManager.PRESENTATION_ALLOWED)
            setCallerDisplayName(target.ifBlank { "SIP Call" }, TelecomManager.PRESENTATION_ALLOWED)
            setDialing()
        }

        if (sipManager == null || accountId.isBlank() || target.isBlank()) {
            connection.setDisconnected(DisconnectCause(DisconnectCause.ERROR))
            connection.destroy()
            return connection
        }

        sipManager.registerConnectionCallback(telecomCallId, connection)
        val sdkCall = sipManager.placeOutgoingSipCall(accountId, target, telecomCallId)
        if (sdkCall == null) {
            sipManager.unregisterConnectionCallback(telecomCallId)
            connection.setDisconnected(DisconnectCause(DisconnectCause.ERROR))
            connection.destroy()
        }
        return connection
    }

    override fun onCreateIncomingConnection(
        connectionManagerPhoneAccount: PhoneAccountHandle?,
        request: ConnectionRequest?
    ): Connection {
        val sipManager = resolveSipManager()
        val accountId = request?.accountHandle?.id
            ?: connectionManagerPhoneAccount?.id
            ?: ""
        val address = request?.address
        val remoteNumber = address?.schemeSpecificPart ?: ""
        val telecomCallId = request?.extras?.getString(EXTRA_TELECOM_CALL_ID) ?: ""
        val displayName = request?.extras?.getString(EXTRA_DISPLAY_NAME)
            ?.takeIf { it.isNotBlank() }
            ?: remoteNumber.ifBlank { "SIP Call" }

        val connection = SipConnection(
            context = applicationContext,
            sipManager = sipManager,
            accountId = accountId,
            telecomCallId = telecomCallId,
            isIncoming = true,
            remoteNumber = remoteNumber
        ).apply {
            setConnectionCapabilities(
                Connection.CAPABILITY_MUTE or
                    Connection.CAPABILITY_HOLD or
                    Connection.CAPABILITY_SUPPORT_HOLD
            )
            audioModeIsVoip = true
            setAddress(address, TelecomManager.PRESENTATION_ALLOWED)
            setCallerDisplayName(displayName, TelecomManager.PRESENTATION_ALLOWED)
            setRinging()
        }

        if (sipManager != null && telecomCallId.isNotBlank()) {
            sipManager.registerConnectionCallback(telecomCallId, connection)
        }
        connection.startRingtonePlayback()
        return connection
    }

    companion object {
        private const val TAG = "SipConnectionService"
        const val EXTRA_TELECOM_CALL_ID = "com.coolappstore.everdialer.by.svhp.SIP_TELECOM_CALL_ID"
        const val EXTRA_DISPLAY_NAME = "com.coolappstore.everdialer.by.svhp.SIP_DISPLAY_NAME"

        fun phoneAccountHandle(context: Context, accountId: String): PhoneAccountHandle =
            PhoneAccountHandle(ComponentName(context, SipConnectionService::class.java), accountId)

        fun isSipPhoneAccountHandle(context: Context, handle: PhoneAccountHandle?): Boolean {
            val component = handle?.componentName ?: return false
            return component.packageName == context.packageName &&
                component.className == SipConnectionService::class.java.name
        }

        fun ensureRegistered(
            context: Context,
            accounts: List<SipAccount> = PreferenceManager(context).getSipAccounts()
        ) {
            try {
                val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager ?: return
                val enabledAccounts = accounts.filter {
                    it.enabled && it.username.isNotBlank() && it.domain.isNotBlank()
                }
                val enabledIds = enabledAccounts.map { it.id }.toSet()

                // Unregister removed or disabled SIP PhoneAccounts
                val existing = try {
                    tm.selfManagedPhoneAccounts
                } catch (_: Throwable) {
                    emptyList()
                }
                for (handle in existing) {
                    if (isSipPhoneAccountHandle(context, handle) && handle.id !in enabledIds) {
                        try {
                            tm.unregisterPhoneAccount(handle)
                        } catch (_: Throwable) {}
                    }
                }

                for (account in enabledAccounts) {
                    val handle = phoneAccountHandle(context, account.id)
                    val label = account.label.ifBlank { "${account.username}@${account.domain}" }
                    val phoneAccount = PhoneAccount.builder(handle, label)
                        .setCapabilities(PhoneAccount.CAPABILITY_SELF_MANAGED)
                        .setSupportedUriSchemes(listOf(PhoneAccount.SCHEME_SIP, PhoneAccount.SCHEME_TEL))
                        .setShortDescription("${account.username}@${account.domain}")
                        .setIcon(android.graphics.drawable.Icon.createWithResource(context, R.mipmap.ic_launcher))
                        .build()
                    tm.registerPhoneAccount(phoneAccount)
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to sync SIP PhoneAccounts: ${t.message}")
            }
        }

        fun reportIncomingCall(
            context: Context,
            accountId: String,
            telecomCallId: String,
            remoteUri: String,
            displayName: String
        ) {
            ensureRegistered(context)
            try {
                val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager ?: return
                val handle = phoneAccountHandle(context, accountId)
                val targetPart = remoteUri.removePrefix("sip:").removePrefix("SIP:")
                val address = Uri.fromParts(PhoneAccount.SCHEME_SIP, targetPart, null)
                val extras = Bundle().apply {
                    putParcelable(TelecomManager.EXTRA_INCOMING_CALL_ADDRESS, address)
                    putString(EXTRA_TELECOM_CALL_ID, telecomCallId)
                    putString(EXTRA_DISPLAY_NAME, displayName)
                }
                tm.addNewIncomingCall(handle, extras)
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to report incoming SIP call: ${t.message}")
            }
        }
    }
}

class SipConnection(
    private val context: Context,
    private val sipManager: SipManager?,
    private val accountId: String,
    private val telecomCallId: String,
    private val isIncoming: Boolean,
    private val remoteNumber: String
) : Connection(), SipManager.CallStateCallback {

    private var ringtonePlayer: MediaPlayer? = null
    private val createdAtMillis = System.currentTimeMillis()
    private var connectedAtMillis = 0L
    private val finished = AtomicBoolean(false)

    private fun currentSdkCall(): Call? = sipManager?.getCall(telecomCallId)

    fun startRingtonePlayback() {
        if (ringtonePlayer != null) return
        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

            val ringtoneUri = RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getValidRingtoneUri(context)
                ?: return

            ringtonePlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context, ringtoneUri)
                isLooping = true
                setOnPreparedListener { it.start() }
                setOnErrorListener { _, _, _ -> stopRingtonePlayback(); true }
                prepareAsync()
            }
        } catch (_: Exception) {
            stopRingtonePlayback()
        }
    }

    fun stopRingtonePlayback() {
        try {
            ringtonePlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        } catch (_: Exception) {}
        ringtonePlayer = null
    }

    override fun onAnswer(videoState: Int) {
        super.onAnswer(videoState)
        stopRingtonePlayback()
        try {
            currentSdkCall()?.accept()
        } catch (_: Throwable) {}
        if (connectedAtMillis == 0L) {
            connectedAtMillis = System.currentTimeMillis()
        }
        setActive()
    }

    override fun onReject() {
        super.onReject()
        stopRingtonePlayback()
        try {
            currentSdkCall()?.decline(Reason.Declined)
        } catch (_: Throwable) {}
        finishCall(DisconnectCause.REJECTED, CallLog.Calls.REJECTED_TYPE)
    }

    override fun onDisconnect() {
        super.onDisconnect()
        stopRingtonePlayback()
        try {
            currentSdkCall()?.terminate()
        } catch (_: Throwable) {}
        val type = if (isIncoming) CallLog.Calls.INCOMING_TYPE else CallLog.Calls.OUTGOING_TYPE
        finishCall(DisconnectCause.LOCAL, type)
    }

    override fun onAbort() {
        super.onAbort()
        stopRingtonePlayback()
        try {
            currentSdkCall()?.terminate()
        } catch (_: Throwable) {}
        finishCall(DisconnectCause.CANCELED, CallLog.Calls.OUTGOING_TYPE)
    }

    override fun onHold() {
        super.onHold()
        try {
            currentSdkCall()?.pause()
        } catch (_: Throwable) {}
        setOnHold()
    }

    override fun onUnhold() {
        super.onUnhold()
        try {
            currentSdkCall()?.resume()
        } catch (_: Throwable) {}
        setActive()
    }

    override fun onSilence() {
        super.onSilence()
        stopRingtonePlayback()
    }

    override fun onPlayDtmfTone(c: Char) {
        super.onPlayDtmfTone(c)
        try {
            currentSdkCall()?.sendDtmf(c)
        } catch (_: Throwable) {}
    }

    override fun onCallAudioStateChanged(state: CallAudioState?) {
        super.onCallAudioStateChanged(state)
        if (state == null) return
        sipManager?.setMicEnabled(!state.isMuted)
        sipManager?.setAudioRoute(state.route)
    }

    override fun onSipCallStateChanged(state: Call.State, message: String) {
        when (state) {
            Call.State.OutgoingInit,
            Call.State.OutgoingProgress,
            Call.State.OutgoingRinging,
            Call.State.OutgoingEarlyMedia -> {
                setDialing()
            }
            Call.State.Connected,
            Call.State.StreamsRunning -> {
                stopRingtonePlayback()
                if (connectedAtMillis == 0L) {
                    connectedAtMillis = System.currentTimeMillis()
                }
                setActive()
            }
            Call.State.Paused,
            Call.State.PausedByRemote -> {
                setOnHold()
            }
            Call.State.End -> {
                stopRingtonePlayback()
                val logType = when {
                    isIncoming && connectedAtMillis == 0L -> CallLog.Calls.MISSED_TYPE
                    isIncoming -> CallLog.Calls.INCOMING_TYPE
                    else -> CallLog.Calls.OUTGOING_TYPE
                }
                finishCall(DisconnectCause.REMOTE, logType)
            }
            Call.State.Error -> {
                stopRingtonePlayback()
                val logType = when {
                    isIncoming && connectedAtMillis == 0L -> CallLog.Calls.MISSED_TYPE
                    isIncoming -> CallLog.Calls.INCOMING_TYPE
                    else -> CallLog.Calls.OUTGOING_TYPE
                }
                finishCall(DisconnectCause.ERROR, logType)
            }
            else -> Unit
        }
    }

    private fun finishCall(disconnectCauseCode: Int, callLogType: Int) {
        if (!finished.compareAndSet(false, true)) return
        sipManager?.unregisterConnectionCallback(telecomCallId)
        insertCallLogEntry(callLogType)
        setDisconnected(DisconnectCause(disconnectCauseCode))
        destroy()
    }

    private fun insertCallLogEntry(callLogType: Int) {
        if (remoteNumber.isBlank()) return
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            return
        }
        try {
            val durationSeconds = if (connectedAtMillis > 0L) {
                ((System.currentTimeMillis() - connectedAtMillis) / 1000L).coerceAtLeast(0L)
            } else {
                0L
            }
            val values = ContentValues().apply {
                put(CallLog.Calls.NUMBER, remoteNumber.removePrefix("sip:").removePrefix("SIP:"))
                put(CallLog.Calls.TYPE, callLogType)
                put(CallLog.Calls.DATE, createdAtMillis)
                put(CallLog.Calls.DURATION, durationSeconds)
                if (accountId.isNotBlank()) {
                    put(CallLog.Calls.PHONE_ACCOUNT_ID, accountId)
                    put(
                        CallLog.Calls.PHONE_ACCOUNT_COMPONENT_NAME,
                        ComponentName(context, SipConnectionService::class.java).flattenToString()
                    )
                }
            }
            context.contentResolver.insert(CallLog.Calls.CONTENT_URI, values)
        } catch (t: Throwable) {
            Log.w("SipConnection", "Failed to write SIP call log entry: ${t.message}")
        }
    }
}
