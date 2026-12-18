package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telecom.TelecomManager
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicLong

/**
 * Enforces [PreferenceManager.KEY_DEFAULT_RING_PRIORITY] during incoming calls:
 * - [PreferenceManager.RING_PRIORITY_BOTH]: default system ringing on both external & phone speaker.
 * - [PreferenceManager.RING_PRIORITY_EXTERNAL_ONLY]: when Bluetooth / wired / USB audio is connected,
 *   silences the system phone speaker ringer and routes the ringtone strictly to the external output.
 * - [PreferenceManager.RING_PRIORITY_PHONE_ONLY]: even when external audio is connected, silences
 *   Telecom's external ringer and routes the ringtone strictly to the built-in phone speaker.
 */
object RingPriorityController {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sessionToken = AtomicLong(0L)

    @Volatile
    private var activePlayer: MediaPlayer? = null
    @Volatile
    private var activeAudioFocusRequest: AudioFocusRequest? = null
    @Volatile
    private var savedMusicVolume: Int? = null
    private val pendingSilenceRunnables = mutableListOf<Runnable>()

    fun findExternalOutputDevice(am: AudioManager): AudioDeviceInfo? {
        val outputs = try {
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        } catch (_: Throwable) {
            return null
        }

        val primaryTypes = buildSet {
            add(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP)
            add(AudioDeviceInfo.TYPE_WIRED_HEADSET)
            add(AudioDeviceInfo.TYPE_WIRED_HEADPHONES)
            add(AudioDeviceInfo.TYPE_USB_HEADSET)
            add(AudioDeviceInfo.TYPE_USB_DEVICE)
            add(AudioDeviceInfo.TYPE_LINE_ANALOG)
            add(AudioDeviceInfo.TYPE_AUX_LINE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                add(AudioDeviceInfo.TYPE_HEARING_AID)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(AudioDeviceInfo.TYPE_BLE_HEADSET)
                add(AudioDeviceInfo.TYPE_BLE_SPEAKER)
            }
        }
        return outputs.firstOrNull { it.type in primaryTypes }
            ?: outputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }
    }

    fun findBuiltInSpeaker(am: AudioManager): AudioDeviceInfo? {
        val outputs = try {
            am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        } catch (_: Throwable) {
            return null
        }
        return outputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
    }

    /**
     * Resolves whether ringtone playback must override Telecom's dual-output `STREAM_RING` routing,
     * and if so returns the exact target [AudioDeviceInfo] (external device or built-in speaker).
     * Returns `null` when default system ringing should proceed untouched.
     */
    fun resolveOverrideTargetDevice(context: Context, prefs: PreferenceManager): AudioDeviceInfo? {
        val priority = prefs.getString(
            PreferenceManager.KEY_DEFAULT_RING_PRIORITY,
            PreferenceManager.RING_PRIORITY_BOTH
        ) ?: PreferenceManager.RING_PRIORITY_BOTH

        if (priority == PreferenceManager.RING_PRIORITY_BOTH) return null

        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return null
        val externalDevice = findExternalOutputDevice(am) ?: return null

        return when (priority) {
            PreferenceManager.RING_PRIORITY_EXTERNAL_ONLY -> externalDevice
            PreferenceManager.RING_PRIORITY_PHONE_ONLY -> findBuiltInSpeaker(am)
            else -> null
        }
    }

    fun onIncomingCallRinging(
        context: Context,
        prefs: PreferenceManager,
        callerNumber: String?,
        contactsRepository: IContactsRepository?
    ) {
        val appCtx = context.applicationContext
        val targetDevice = resolveOverrideTargetDevice(appCtx, prefs)
        if (targetDevice == null) {
            stopRinging(appCtx)
            return
        }

        val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
        val ringVol = am.getStreamVolume(AudioManager.STREAM_RING)
        if (ringVol <= 0) return
        val maxRingVol = am.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
        val volumeScalar = (ringVol.toFloat() / maxRingVol.toFloat()).coerceIn(0f, 1f)

        val token = sessionToken.incrementAndGet()
        stopPlayerAndFocus(appCtx)
        cancelPendingSilenceRunnables()

        scope.launch {
            val ringtoneUri = resolveRingtoneUri(appCtx, callerNumber, contactsRepository) ?: return@launch
            if (sessionToken.get() != token) return@launch

            withContext(Dispatchers.Main) {
                if (sessionToken.get() != token) return@withContext
                startRoutedPlayer(appCtx, token, ringtoneUri, targetDevice, volumeScalar)
            }
        }
    }

    fun stopRinging(context: Context) {
        sessionToken.incrementAndGet()
        mainHandler.post {
            cancelPendingSilenceRunnables()
            stopPlayerAndFocus(context.applicationContext)
        }
    }

    private fun resolveRingtoneUri(
        context: Context,
        callerNumber: String?,
        contactsRepository: IContactsRepository?
    ): Uri? {
        if (!callerNumber.isNullOrBlank() && contactsRepository != null) {
            val contactId = try {
                contactsRepository.getContactByNumber(callerNumber)?.id
            } catch (_: Throwable) {
                null
            }
            if (!contactId.isNullOrBlank()) {
                val customUri = ContactRingtoneUtils.getCustomRingtoneUri(context, contactId)
                if (customUri == Uri.EMPTY) return null
                if (customUri != null) return customUri
            }
        }
        return RingtoneManager.getActualDefaultRingtoneUri(context, RingtoneManager.TYPE_RINGTONE)
            ?: RingtoneManager.getValidRingtoneUri(context)
    }

    private fun startRoutedPlayer(
        appCtx: Context,
        token: Long,
        uri: Uri,
        targetDevice: AudioDeviceInfo,
        volumeScalar: Float
    ) {
        try {
            val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val attrs = AudioAttributes.Builder()
                // USAGE_MEDIA + setPreferredDevice avoids AudioPolicyManager mirroring STREAM_RING to both speaker and headset.
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener {}
                    .build()
                am.requestAudioFocus(req)
                activeAudioFocusRequest = req
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            }

            // Ensure STREAM_MUSIC is audible if the user's media volume is 0 while ring volume is on,
            // saving the original level so stopPlayerAndFocus() restores it when ringing ends.
            val currentMusicVol = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            if (currentMusicVol <= 0) {
                val maxMusicVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val targetMusicVol = (maxMusicVol * volumeScalar).toInt().coerceIn(1, maxMusicVol)
                try {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, targetMusicVol, 0)
                    savedMusicVolume = currentMusicVol
                } catch (_: Throwable) {
                    // If we cannot raise STREAM_MUSIC (e.g. DND restriction), keep Telecom ringing.
                    stopPlayerAndFocus(appCtx)
                    return
                }
            }

            val player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(appCtx, uri)
                setPreferredDevice(targetDevice)
                isLooping = true
                setVolume(volumeScalar, volumeScalar)
                setOnPreparedListener { mp ->
                    if (sessionToken.get() == token) {
                        mp.setPreferredDevice(targetDevice)
                        mp.start()
                        // Silence Telecom's ringer only after routed playback has actually started.
                        silenceTelecomRinger(appCtx)
                        listOf(120L, 300L).forEach { delayMs ->
                            val runnable = Runnable {
                                if (sessionToken.get() == token) {
                                    silenceTelecomRinger(appCtx)
                                }
                            }
                            pendingSilenceRunnables.add(runnable)
                            mainHandler.postDelayed(runnable, delayMs)
                        }
                    } else {
                        try { mp.release() } catch (_: Throwable) {}
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopRinging(appCtx)
                    true
                }
                prepareAsync()
            }
            activePlayer = player
        } catch (_: Throwable) {
            stopPlayerAndFocus(appCtx)
        }
    }

    private fun silenceTelecomRinger(context: Context) {
        try {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            tm?.silenceRinger()
        } catch (_: Throwable) {}
    }

    private fun cancelPendingSilenceRunnables() {
        pendingSilenceRunnables.forEach { mainHandler.removeCallbacks(it) }
        pendingSilenceRunnables.clear()
    }

    private fun stopPlayerAndFocus(appCtx: Context) {
        try {
            activePlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        } catch (_: Throwable) {}
        activePlayer = null

        try {
            val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            savedMusicVolume?.let { origVol ->
                savedMusicVolume = null
                try { am?.setStreamVolume(AudioManager.STREAM_MUSIC, origVol, 0) } catch (_: Throwable) {}
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                activeAudioFocusRequest?.let { am?.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am?.abandonAudioFocus(null)
            }
        } catch (_: Throwable) {}
        activeAudioFocusRequest = null
    }
}
