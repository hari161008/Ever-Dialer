package com.coolappstore.everdialer.by.svhp.controller

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.PowerManager
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.InCallService
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ImageSpan
import androidx.core.app.NotificationCompat
import androidx.core.app.Person
import androidx.core.graphics.drawable.IconCompat
import com.coolappstore.everdialer.by.svhp.MainActivity
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.util.NotificationButtonPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.RingPriorityController
import com.coolappstore.everdialer.by.svhp.controller.util.getSimSlotForAccountHandle
import com.coolappstore.everdialer.by.svhp.controller.util.getSimSlotForCall
import com.coolappstore.everdialer.by.svhp.controller.util.restoreRingStreamIfMuted
import com.coolappstore.everdialer.by.svhp.controller.UssdRepository
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository
import com.coolappstore.everdialer.by.svhp.view.screen.BiometricCallActivity
import com.coolappstore.everdialer.by.svhp.view.screen.CallActivity
import com.coolappstore.everdialer.by.svhp.view.screen.settings.KEY_SELECTED_APP_ICON
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import org.koin.android.ext.android.inject

data class CallSession(
    val call: Call,
    val state: Int,
    val updateTime: Long = System.currentTimeMillis()
)

class CallService : InCallService() {

    private val contactsRepository: IContactsRepository by inject()
    private val prefs: PreferenceManager by inject()

    /** Non-urgent call-end work (contact lookup for the post-call popup) runs here, never on the main thread. */
    private val callEndScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val callRingStartTimes = mutableMapOf<Call, Long>()
    private val callAnsweredSet = mutableSetOf<Call>()
    private val handledCallEndedPopups = java.util.Collections.newSetFromMap(java.util.WeakHashMap<Call, Boolean>())
    private val pendingAccountSelectionCalls = java.util.Collections.newSetFromMap(java.util.WeakHashMap<Call, Boolean>())
    private val defaultAudioAppliedForCall = java.util.Collections.newSetFromMap(java.util.WeakHashMap<Call, Boolean>())

    fun applyDefaultAudioRouting(call: Call) {
        if (!defaultAudioAppliedForCall.add(call)) return
        val usePrevious = prefs.getBoolean(PreferenceManager.KEY_USE_PREVIOUS_CALL_AUDIO_CONFIG, false)
        val desiredSpeaker = if (usePrevious) {
            prefs.getString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EXTERNAL) ?: PreferenceManager.SPEAKER_ROUTE_EXTERNAL
        } else {
            prefs.getString(PreferenceManager.KEY_DEFAULT_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EXTERNAL) ?: PreferenceManager.SPEAKER_ROUTE_EXTERNAL
        }

        val supportedMask = _audioState.value?.supportedRouteMask ?: 0
        val btAdapter = try { BluetoothAdapter.getDefaultAdapter() } catch (_: Throwable) { null }
        val hasBluetooth = (supportedMask and CallAudioState.ROUTE_BLUETOOTH) != 0 ||
            try {
                btAdapter?.getProfileConnectionState(BluetoothProfile.HEADSET) == BluetoothProfile.STATE_CONNECTED
            } catch (_: Throwable) { false }
        val hasWired = (supportedMask and CallAudioState.ROUTE_WIRED_HEADSET) != 0
        val isExternalConnected = hasBluetooth || hasWired

        val audioManager = try { getSystemService(Context.AUDIO_SERVICE) as? AudioManager } catch (_: Throwable) { null }

        val btPriorityOnAnswer = prefs.getBoolean(PreferenceManager.KEY_BLUETOOTH_PRIORITY_ANSWER, false)
        if (btPriorityOnAnswer && hasBluetooth) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try {
                    val btDev = audioManager?.availableCommunicationDevices?.firstOrNull {
                        it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && it.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
                    }
                    if (btDev != null) audioManager.setCommunicationDevice(btDev)
                } catch (_: Throwable) {}
            }
            setAudioRoute(CallAudioState.ROUTE_BLUETOOTH)
            return
        }

        when (desiredSpeaker) {
            PreferenceManager.SPEAKER_ROUTE_EXTERNAL -> {
                if (isExternalConnected) {
                    val route = if (hasBluetooth) CallAudioState.ROUTE_BLUETOOTH else CallAudioState.ROUTE_WIRED_HEADSET
                    setAudioRoute(route)
                } else {
                    setAudioRoute(CallAudioState.ROUTE_EARPIECE)
                }
            }
            PreferenceManager.SPEAKER_ROUTE_SPEAKER -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val speakerDev = audioManager?.availableCommunicationDevices?.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                    if (speakerDev != null) audioManager.setCommunicationDevice(speakerDev)
                }
                setAudioRoute(CallAudioState.ROUTE_SPEAKER)
            }
            PreferenceManager.SPEAKER_ROUTE_EAR -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val earpieceDev = audioManager?.availableCommunicationDevices?.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                    if (earpieceDev != null) audioManager.setCommunicationDevice(earpieceDev)
                }
                val targetRoute = if ((supportedMask and CallAudioState.ROUTE_EARPIECE) != 0) {
                    CallAudioState.ROUTE_EARPIECE
                } else if (hasWired) {
                    CallAudioState.ROUTE_WIRED_HEADSET
                } else {
                    CallAudioState.ROUTE_EARPIECE
                }
                setAudioRoute(targetRoute)
            }
            else -> {
                if (isExternalConnected) {
                    val route = if (hasBluetooth) CallAudioState.ROUTE_BLUETOOTH else CallAudioState.ROUTE_WIRED_HEADSET
                    setAudioRoute(route)
                } else {
                    setAudioRoute(CallAudioState.ROUTE_EARPIECE)
                }
            }
        }
    }

    /** Clears stale in-call audio mode and communication device pinning when no active calls remain. */
    private fun resetAudioModeIfIdle(ignoreRinging: Boolean = false) {
        val allCalls = try { calls } catch (_: Throwable) { emptyList() }
        val hasBlockingCall = allCalls.any {
            it.state != Call.STATE_DISCONNECTED &&
                it.state != Call.STATE_DISCONNECTING &&
                (!ignoreRinging || it.state != Call.STATE_RINGING)
        }
        if (hasBlockingCall) return
        val appCtx = applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val am = appCtx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@launch
                if (am.mode == AudioManager.MODE_IN_COMMUNICATION || am.mode == AudioManager.MODE_IN_CALL) {
                    am.mode = AudioManager.MODE_NORMAL
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    am.clearCommunicationDevice()
                }
            } catch (_: Throwable) {}
        }
    }

    private fun recordMissedCallDurationIfNeeded(call: Call) {
        val ringStart = callRingStartTimes.remove(call)
        val wasAnswered = callAnsweredSet.remove(call)
        val isMissed = ringStart != null && !wasAnswered
        val ringDurationSec = if (isMissed) {
            ((System.currentTimeMillis() - (ringStart ?: System.currentTimeMillis())) / 1000L).coerceAtLeast(1L)
        } else {
            0L
        }
        val number = call.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) } ?: ""
        val callDate = call.details?.creationTimeMillis?.takeIf { it > 0 } ?: (ringStart ?: System.currentTimeMillis())

        if (number.isNotBlank()) {
            if (isMissed) {
                com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.saveDuration(
                    this, number, callDate, ringDurationSec
                )
                com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.updateProviderDuration(
                    this, number, ringDurationSec
                )
            }

            // Trigger Missed Call / Call End Popup if enabled and permission granted
            val missedPopupEnabled = prefs.getBoolean(PreferenceManager.KEY_MISSED_CALL_POPUP_ENABLED, false)
            val alwaysAfterCallEnds = prefs.getBoolean(PreferenceManager.KEY_ALWAYS_SHOW_MISSED_CALL_POPUP_AFTER_CALL_END, false)
            val shouldShowPopup = ((isMissed && missedPopupEnabled) || alwaysAfterCallEnds) && android.provider.Settings.canDrawOverlays(this)

            if (shouldShowPopup && handledCallEndedPopups.add(call)) {
                // getContactByNumber() is a synchronous contacts-provider query
                // (with a full phone-table scan fallback on a miss). Doing it on
                // the main thread here froze the UI right as the call ended.
                // Same 300ms delay and same popup, lookup on IO instead.
                val appContext = applicationContext
                callEndScope.launch {
                    delay(300)
                    val contact = try { contactsRepository.getContactByNumber(number) } catch (_: Exception) { null }
                    MissedCallPopupService.start(
                        context = appContext,
                        number = number,
                        name = contact?.name ?: number,
                        photoUri = contact?.photoUri,
                        contactId = contact?.id,
                        callDate = callDate,
                        ringDurationSec = ringDurationSec,
                        isMissedCall = isMissed
                    )
                }
            }
        }
    }

    // ── Proximity screen-off (plain + "Device Orientation with Proximity Sensor") ──────────
    // This used to live entirely inside CallActivity, acquiring/releasing a real
    // PROXIMITY_SCREEN_OFF_WAKE_LOCK from there. That wake lock is only reliably honored by the
    // system while the acquiring app has an actively foregrounded window — so the moment the user
    // switched away to the main Ever Dialer app during a call (leaving CallActivity backgrounded
    // behind it), the near-ear screen-off would silently stop taking effect, even though the
    // sensor readings and gate logic underneath kept ticking along just fine. Re-opening the
    // in-call UI put CallActivity back on top and "fixed" it again — but only by accident.
    // Owning it here instead, in the InCallService that already runs continuously for the whole
    // call as a foreground service regardless of which Activity (if any) is on top, removes that
    // dependency on window focus entirely, for both the plain and orientation-gated modes.
    private var proxSensorManager: SensorManager? = null
    private var proxProximitySensor: Sensor? = null
    private var proxAccelerometer: Sensor? = null
    private var proxWakeLock: PowerManager.WakeLock? = null
    private var mLastProximityNear: Boolean? = null
    private var mInclinationValue: Int? = null
    private var mIsSlanted: Boolean = false
    private var proxSensorsRegistered = false
    private var proxAccelRegistered = false
    private var cachedPhotoUri: String? = null
    private var cachedPhotoBitmap: android.graphics.Bitmap? = null

    private fun acquireProxWakeLock() {
        try {
            if (proxWakeLock?.isHeld == false) proxWakeLock?.acquire()
        } catch (_: Throwable) {}
    }

    private fun releaseProxWakeLock(waitForNoProximity: Boolean = false) {
        try {
            if (proxWakeLock?.isHeld == true) {
                if (waitForNoProximity && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    proxWakeLock?.release(PowerManager.RELEASE_FLAG_WAIT_FOR_NO_PROXIMITY)
                } else {
                    proxWakeLock?.release()
                }
            }
        } catch (_: Throwable) {}
    }

    /** Fresh proximity state for every new call: a stale near/orientation reading
     *  from the previous call must never gate the next one. */
    private fun resetProximityState() {
        mLastProximityNear = null
        mInclinationValue = null
        mIsSlanted = false
        releaseProxWakeLock()
    }

    /** Sensors run only while a call exists. Previously they were registered for
     *  the whole lifetime of this service, so the gate re-ran on every accelerometer
     *  event even with no call at all. */
    private fun ensureProximitySensors(hasCall: Boolean) {
        val sm = proxSensorManager ?: return
        if (!hasCall) {
            if (proxSensorsRegistered || proxAccelRegistered) {
                try { sm.unregisterListener(proxSensorListener) } catch (_: Throwable) {}
                proxSensorsRegistered = false
                proxAccelRegistered = false
            }
            resetProximityState()
            return
        }
        if (!proxSensorsRegistered) {
            proxProximitySensor?.let {
                proxSensorsRegistered = try {
                    sm.registerListener(proxSensorListener, it, SensorManager.SENSOR_DELAY_UI)
                } catch (_: Throwable) { false }
            }
        }
        val orientationGateEnabled = prefs.getBoolean(PreferenceManager.KEY_PROXIMITY_ORIENTATION_BG, false)
        if (orientationGateEnabled && !proxAccelRegistered) {
            proxAccelerometer?.let {
                proxAccelRegistered = try {
                    sm.registerListener(proxSensorListener, it, SensorManager.SENSOR_DELAY_UI)
                } catch (_: Throwable) { false }
            }
        } else if (!orientationGateEnabled && proxAccelRegistered) {
            proxAccelerometer?.let { try { sm.unregisterListener(proxSensorListener, it) } catch (_: Throwable) {} }
            proxAccelRegistered = false
            mInclinationValue = null
            mIsSlanted = false
        }
    }

    /** Deterministic cleanup when the last call ends, on every removal path. */
    private fun cleanupAfterAllCallsEnded() {
        ensureProximitySensors(false)
        try { FloatingCallService.stop(this) } catch (_: Throwable) {}
        removeForeground()
        cancelNotification()
        resetAudioModeIfIdle()
    }

    /** Re-evaluates from the latest cached sensor readings + current call/audio state and
     *  directly acquires/releases the real proximity wake lock. Called on every proximity and
     *  accelerometer update (so either sensor changing, or the phone leaving the ear, reacts
     *  immediately), and whenever call state or audio route changes. */
    private fun updateProximityScreenOffGate() {
        val session = _currentCallSession.value
        val hasCall = session != null || _heldCallSession.value != null || _incomingCallSession.value != null
        ensureProximitySensors(hasCall)
        if (!hasCall) return
        val callState = session?.state
        val currentRoute = _audioState.value?.route
        val isEarActive = when (currentRoute) {
            CallAudioState.ROUTE_EARPIECE -> true
            CallAudioState.ROUTE_SPEAKER,
            CallAudioState.ROUTE_BLUETOOTH,
            CallAudioState.ROUTE_WIRED_HEADSET -> false
            else -> {
                val lastUsedSpeaker = prefs.getString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, "")
                lastUsedSpeaker != PreferenceManager.SPEAKER_ROUTE_SPEAKER
            }
        }
        val inCallForScreenOff = (callState == Call.STATE_ACTIVE || callState == Call.STATE_DIALING || callState == Call.STATE_CONNECTING) && isEarActive

        if (!inCallForScreenOff) {
            releaseProxWakeLock(waitForNoProximity = (callState == Call.STATE_DISCONNECTED || callState == Call.STATE_DISCONNECTING))
            return
        }

        val orientationGateEnabled = prefs.getBoolean(PreferenceManager.KEY_PROXIMITY_ORIENTATION_BG, false)
        val isNear = mLastProximityNear == true

        if (orientationGateEnabled) {
            val inclination = mInclinationValue
            val orientedToEar = inclination != null && inclination in -90..90 && mIsSlanted
            if (isNear && orientedToEar) acquireProxWakeLock() else releaseProxWakeLock()
            return
        }

        // Plain mode: proximity sensor alone, no orientation/tilt gating.
        // Holding the proximity wake lock during earpiece calls allows Android's PowerManager
        // to turn off the display natively when proximity is detected near.
        acquireProxWakeLock()
    }

    private val proxSensorListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            when (event.sensor.type) {
                Sensor.TYPE_ACCELEROMETER -> {
                    val ax = event.values[0]
                    val ay = event.values[1]
                    val az = event.values[2]
                    val normOfG = kotlin.math.sqrt(ax * ax + ay * ay + az * az)
                    if (normOfG > 0f) {
                        val nx = ax / normOfG
                        val ny = ay / normOfG
                        val nz = az / normOfG
                        mInclinationValue = Math.toDegrees(kotlin.math.atan2(nx, ny).toDouble()).roundToInt()
                        val angleFromFlatDeg = Math.toDegrees(kotlin.math.acos(nz.coerceIn(-1f, 1f).toDouble()))
                        val angleFromFlatOrBelow = kotlin.math.min(angleFromFlatDeg, 180.0 - angleFromFlatDeg)
                        val slantThreshold = prefs.getFloat(
                            PreferenceManager.KEY_PROXIMITY_ORIENTATION_SLANT_THRESHOLD,
                            PreferenceManager.DEFAULT_PROXIMITY_ORIENTATION_SLANT_THRESHOLD
                        )
                        mIsSlanted = angleFromFlatOrBelow > slantThreshold.toDouble()
                    }
                    updateProximityScreenOffGate()
                }
                Sensor.TYPE_PROXIMITY -> {
                    val distance = event.values.firstOrNull() ?: return
                    val maxRange = event.sensor.maximumRange
                    mLastProximityNear = if (maxRange > 0f) {
                        distance < minOf(maxRange, 5.0f)
                    } else {
                        distance == 0f
                    }
                    updateProximityScreenOffGate()
                }
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun setupProximityScreenOff() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        val proxSupported = try {
            powerManager.isWakeLockLevelSupported(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK)
        } catch (_: Throwable) { true }
        if (proxSupported) {
            proxWakeLock = powerManager.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "Rivo::ServiceProx")
        }
        proxSensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        proxProximitySensor = proxSensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        proxAccelerometer = proxSensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        // Also re-evaluate whenever the call/audio state or the relevant settings change —
        // covers the moments proxSensorListener alone wouldn't (e.g. the call just went ACTIVE,
        // or speakerphone was toggled, with no new sensor reading yet).
        proxScope.launch {
            combine(_currentCallSession, _audioState, prefs.settingsChanged) { _, _, _ -> Unit }
                .collect { updateProximityScreenOffGate() }
        }
    }

    private fun teardownProximityScreenOff() {
        releaseProxWakeLock()
        proxSensorManager?.unregisterListener(proxSensorListener)
        proxScopeJob.cancel()
    }

    private val proxScopeJob = SupervisorJob()
    private val proxScope = CoroutineScope(Dispatchers.Main + proxScopeJob)

    override fun onCreate() {
        super.onCreate()
        setupProximityScreenOff()
    }

    override fun onDestroy() {
        super.onDestroy()
        RingPriorityController.stopRinging(this)
        teardownProximityScreenOff()
        LiftToReduceVolumeManager.stop(this)
        RainModeManager.stop(this)
    }

    /**
     * The ongoing/incoming-call notification's small icon should look like whichever app icon
     * the user currently has selected (Settings > App Icon), instead of a generic stock phone
     * glyph that doesn't match and can appear mirrored/"inverted" next to it. Each app icon
     * variant already ships a monochrome adaptive-icon layer designed for exactly this purpose.
     */
    private fun currentCallSmallIcon(): Int {
        val iconKey = prefs.getString(com.coolappstore.everdialer.by.svhp.view.screen.settings.KEY_SELECTED_APP_ICON, "default") ?: "default"
        return com.coolappstore.everdialer.by.svhp.view.screen.settings.getAppIconPhoneVectorRes(iconKey)
    }

    /** Loads the contact's photo (if any) as a square bitmap suitable for a Person/large icon. */
    private fun loadContactPhotoBitmap(photoUri: String?): android.graphics.Bitmap? {
        if (photoUri.isNullOrEmpty()) return null
        if (photoUri == cachedPhotoUri) return cachedPhotoBitmap
        val bitmap = try {
            com.coolappstore.everdialer.by.svhp.controller.util.decodeSampledBitmapFromUri(
                this,
                android.net.Uri.parse(photoUri),
                512
            )
        } catch (e: Exception) {
            null
        }
        cachedPhotoUri = photoUri
        cachedPhotoBitmap = bitmap
        return bitmap
    }

    

    

    enum class AnswerSource {
        NOTIFICATION,
        FULLSCREEN_INCOMING_UI,
        FLOATING_POPUP
    }

    companion object {
        private const val CHANNEL_ID = "call_channel"
        private const val CHANNEL_INCOMING_ID = "call_incoming_channel_v3"
        private const val NOTIFICATION_ID = 101

        private val WHATSAPP_PACKAGES = setOf("com.whatsapp", "com.whatsapp.w4b")

        // Fallback list of known third-party VoIP packages in case any OEM/API reports them
        // without PROPERTY_SELF_MANAGED.
        private val SELF_MANAGED_THIRD_PARTY_PACKAGES = WHATSAPP_PACKAGES + setOf(
            "com.snapchat.android"
        )

        /**
         * True if [call] is a self-managed call belonging to another calling app (WhatsApp,
         * Telegram, Meet, Signal, Snapchat, Discord, etc.) that Ever Dialer must never touch.
         * Ever Dialer's own [FakeCallConnectionService] is explicitly excluded so Fake Call
         * continues to use [CallService] / [CallActivity].
         */
        private fun isThirdPartySelfManagedCall(context: Context, call: Call): Boolean {
            val details = try { call.details } catch (_: Throwable) { null } ?: return false
            val pkg = details.accountHandle?.componentName?.packageName
            if (pkg == context.packageName) return false
            if (pkg != null && pkg in SELF_MANAGED_THIRD_PARTY_PACKAGES) return true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                details.hasProperty(Call.Details.PROPERTY_SELF_MANAGED)) {
                return true
            }
            return false
        }

        private fun managedCalls(service: CallService): List<Call> =
            try { service.calls.filter { !isThirdPartySelfManagedCall(service, it) } } catch (_: Throwable) { emptyList() }

        private val _currentCallSession = MutableStateFlow<CallSession?>(null)
        val currentCallSession = _currentCallSession.asStateFlow()

        private val _heldCallSession = MutableStateFlow<CallSession?>(null)
        val heldCallSession = _heldCallSession.asStateFlow()

        private val _incomingCallSession = MutableStateFlow<CallSession?>(null)
        val incomingCallSession = _incomingCallSession.asStateFlow()

        private val _audioState = MutableStateFlow<CallAudioState?>(null)
        val audioState = _audioState.asStateFlow()

        private var instance: CallService? = null

        @Volatile private var isMerging = false

        private val callConnectTimes = java.util.concurrent.ConcurrentHashMap<Call, Long>()
        private val callDisconnectTonePlayed = java.util.Collections.newSetFromMap(java.util.concurrent.ConcurrentHashMap<Call, Boolean>())

        /**
         * Records the moment a call first enters a connected state (ACTIVE/HOLDING) if not already
         * recorded. Never records during DIALING, CONNECTING, or RINGING so pre-answer ring time
         * never leaks into talk duration.
         */
        fun recordCallConnectedIfNeeded(call: Call) {
            val state = call.state
            if (state != Call.STATE_ACTIVE && state != Call.STATE_HOLDING) return
            if (callConnectTimes.containsKey(call)) return
            val detailsConnect = call.details?.connectTimeMillis?.takeIf { it > 0L }
            val childConnect = call.children
                .mapNotNull { it.details?.connectTimeMillis?.takeIf { t -> t > 0L } ?: callConnectTimes[it] }
                .minOrNull()
            callConnectTimes.putIfAbsent(call, detailsConnect ?: childConnect ?: System.currentTimeMillis())
            instance?.let { svc ->
                com.coolappstore.everdialer.by.svhp.controller.util.CallEventTonePlayer.onCallConnected(svc, svc.prefs)
            }
        }

        private fun playDisconnectToneIfNeeded(call: Call) {
            if (callDisconnectTonePlayed.add(call)) {
                instance?.let { svc ->
                    com.coolappstore.everdialer.by.svhp.controller.util.CallEventTonePlayer.onCallDisconnected(svc, svc.prefs)
                }
            }
        }

        /**
         * Single authoritative connect timestamp (in [System.currentTimeMillis] wall-clock ms) used
         * by [CallActivity], the ongoing-call notification chronometer, and the system status-bar
         * call pill so all three display the exact same talk duration. Returns `0L` while the call
         * has not connected yet (ringing, dialing, connecting).
         */
        fun getConnectTimeMillis(call: Call): Long {
            val state = call.state
            if (state != Call.STATE_ACTIVE && state != Call.STATE_HOLDING) return 0L
            val detailsConnect = call.details?.connectTimeMillis?.takeIf { it > 0L }
            if (detailsConnect != null) {
                callConnectTimes[call] = detailsConnect
                return detailsConnect
            }
            val childConnect = call.children
                .mapNotNull { it.details?.connectTimeMillis?.takeIf { t -> t > 0L } ?: callConnectTimes[it] }
                .minOrNull()
            return callConnectTimes.getOrPut(call) { childConnect ?: System.currentTimeMillis() }
        }

        fun setMuted(muted: Boolean) {
            instance?.let { service ->
                try { service.setMuted(muted) } catch (_: Throwable) {}
                try {
                    val am = service.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    am?.isMicrophoneMute = muted
                } catch (_: Throwable) {}
                val curr = _audioState.value
                if (curr != null) {
                    _audioState.value = CallAudioState(muted, curr.route, curr.supportedRouteMask)
                }
            }
        }

        fun setAudioRoute(route: Int) {
            instance?.let { service ->
                try { service.setAudioRoute(route) } catch (_: Throwable) {}
                try {
                    val am = service.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                    if (am != null) {
                        if (route == CallAudioState.ROUTE_SPEAKER) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val speakerDev = am.availableCommunicationDevices.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                                if (speakerDev != null) am.setCommunicationDevice(speakerDev)
                            }
                            am.isSpeakerphoneOn = true
                        } else if (route == CallAudioState.ROUTE_EARPIECE) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                val earDev = am.availableCommunicationDevices.find { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                                if (earDev != null) am.setCommunicationDevice(earDev) else am.clearCommunicationDevice()
                            }
                            am.isSpeakerphoneOn = false
                        }
                    }
                } catch (_: Throwable) {}
                val curr = _audioState.value
                if (curr != null) {
                    _audioState.value = CallAudioState(curr.isMuted, route, curr.supportedRouteMask)
                }
            }
        }
        fun requestBluetoothAudio(device: BluetoothDevice) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    instance?.requestBluetoothAudio(device)
                } catch (_: Throwable) {}
            }
        }

        fun shouldLaunchOngoingCallUi(
            context: Context,
            source: AnswerSource? = null,
            prefsOverride: PreferenceManager? = null
        ): Boolean {
            val pm = prefsOverride ?: PreferenceManager(context)
            val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            val isLocked = km?.isKeyguardLocked == true
            val showOnLock = pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, true)
            val showUiUnlocked = pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, true)
            val lockGatePassed = if (isLocked) showOnLock else showUiUnlocked
            if (!lockGatePassed) return false
            if (source == null) return true
            return if (isLocked) {
                when (source) {
                    AnswerSource.NOTIFICATION -> pm.getBoolean(
                        PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_NOTIFICATION,
                        pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_NOTIFICATION, true)
                    )
                    AnswerSource.FULLSCREEN_INCOMING_UI -> pm.getBoolean(
                        PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FULLSCREEN,
                        pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FULLSCREEN, true)
                    )
                    AnswerSource.FLOATING_POPUP -> pm.getBoolean(
                        PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FLOATING,
                        pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FLOATING, true)
                    )
                }
            } else {
                when (source) {
                    AnswerSource.NOTIFICATION -> pm.getBoolean(
                        PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_NOTIFICATION,
                        pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_NOTIFICATION, true)
                    )
                    AnswerSource.FULLSCREEN_INCOMING_UI -> pm.getBoolean(
                        PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FULLSCREEN,
                        pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FULLSCREEN, true)
                    )
                    AnswerSource.FLOATING_POPUP -> pm.getBoolean(
                        PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FLOATING,
                        pm.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FLOATING, true)
                    )
                }
            }
        }

        fun answerCall(source: AnswerSource? = null) {
            val effectiveSource = source ?: if (CallActivity.isInForeground.value) {
                AnswerSource.FULLSCREEN_INCOMING_UI
            } else {
                AnswerSource.NOTIFICATION
            }
            val incoming = _incomingCallSession.value?.call
            if (incoming != null) {
                answerCallHoldingCurrent(effectiveSource)
                return
            }
            val serviceCalls = instance?.let { managedCalls(it) }.orEmpty()
            val call = _currentCallSession.value?.call
                ?: _heldCallSession.value?.call
                ?: serviceCalls.find { it.state == Call.STATE_RINGING }
                ?: serviceCalls.firstOrNull()
            try {
                call?.answer(VideoProfile.STATE_AUDIO_ONLY)
            } catch (_: Exception) {}
            try {
                instance?.let { s ->
                    if (shouldLaunchOngoingCallUi(s, effectiveSource)) {
                        s.launchCallActivity(
                            answeredFromNotification = (effectiveSource == AnswerSource.NOTIFICATION),
                            answeredSource = effectiveSource
                        )
                    }
                }
            } catch (_: Exception) {}
        }

        fun declineCall() {
            val incoming = _incomingCallSession.value?.call
            if (incoming != null) {
                try {
                    incoming.disconnect()
                } catch (_: Exception) {}
                _incomingCallSession.value = null
                _currentCallSession.value?.call?.let { instance?.updateNotification(it) }
                return
            }
            val serviceCalls = instance?.let { managedCalls(it) }.orEmpty()
            val call = _currentCallSession.value?.call
                ?: _heldCallSession.value?.call
                ?: serviceCalls.firstOrNull()
            try {
                call?.disconnect()
            } catch (_: Exception) {}
        }

        fun answerCallHoldingCurrent(source: AnswerSource? = null) {
            val effectiveSource = source ?: if (CallActivity.isInForeground.value) {
                AnswerSource.FULLSCREEN_INCOMING_UI
            } else {
                AnswerSource.NOTIFICATION
            }
            val incoming = _incomingCallSession.value?.call ?: return
            val current = _currentCallSession.value?.call
            val service = instance ?: return
            try {
                if (current != null && current.state != Call.STATE_HOLDING) {
                    current.hold()
                    current.unregisterCallback(service.callCallback)
                    current.registerCallback(service.heldCallCallback)
                    _heldCallSession.value = CallSession(current, Call.STATE_HOLDING)
                }
            } catch (_: Exception) {}

            try {
                incoming.unregisterCallback(service.incomingCallCallback)
                incoming.registerCallback(service.callCallback)
                incoming.answer(VideoProfile.STATE_AUDIO_ONLY)
                _currentCallSession.value = CallSession(incoming, Call.STATE_ACTIVE)
                _incomingCallSession.value = null
            } catch (_: Exception) {}

            try {
                service.updateNotification(incoming)
                if (shouldLaunchOngoingCallUi(service, effectiveSource)) {
                    service.launchCallActivity(
                        answeredFromNotification = (effectiveSource == AnswerSource.NOTIFICATION),
                        answeredSource = effectiveSource
                    )
                }
            } catch (_: Exception) {}
        }

        fun answerCallEndingCurrent(source: AnswerSource? = null) {
            val effectiveSource = source ?: if (CallActivity.isInForeground.value) {
                AnswerSource.FULLSCREEN_INCOMING_UI
            } else {
                AnswerSource.NOTIFICATION
            }
            val incoming = _incomingCallSession.value?.call ?: return
            val current = _currentCallSession.value?.call
            val service = instance ?: return
            try {
                current?.disconnect()
            } catch (_: Exception) {}

            try {
                incoming.unregisterCallback(service.incomingCallCallback)
                incoming.registerCallback(service.callCallback)
                incoming.answer(VideoProfile.STATE_AUDIO_ONLY)
                _currentCallSession.value = CallSession(incoming, Call.STATE_ACTIVE)
                _incomingCallSession.value = null
            } catch (_: Exception) {}

            try {
                service.updateNotification(incoming)
                if (shouldLaunchOngoingCallUi(service, effectiveSource)) {
                    service.launchCallActivity(
                        answeredFromNotification = (effectiveSource == AnswerSource.NOTIFICATION),
                        answeredSource = effectiveSource
                    )
                }
            } catch (_: Exception) {}
        }

        fun swapCalls() {
            val active = _currentCallSession.value?.call ?: return
            val held = _heldCallSession.value?.call ?: return
            val service = instance ?: return
            try {
                active.hold()
                active.unregisterCallback(service.callCallback)
                active.registerCallback(service.heldCallCallback)

                held.unhold()
                held.unregisterCallback(service.heldCallCallback)
                held.registerCallback(service.callCallback)

                _currentCallSession.value = CallSession(held, Call.STATE_ACTIVE)
                _heldCallSession.value = CallSession(active, Call.STATE_HOLDING)
                service.updateNotification(held)
            } catch (_: Exception) {}
        }

        fun syncCallSessions() {
            val service = instance ?: return
            val allCalls = managedCalls(service)
            if (allCalls.isEmpty()) return

            val confCall = allCalls.find {
                it.state != Call.STATE_DISCONNECTED && (
                    it.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true || it.children.isNotEmpty()
                )
            }

            if (confCall != null) {
                _currentCallSession.value = CallSession(confCall, confCall.state)
                try {
                    confCall.unregisterCallback(service.callCallback)
                    confCall.registerCallback(service.callCallback)
                } catch (_: Throwable) {}
                val heldCall = _heldCallSession.value?.call
                if (heldCall != null && (heldCall.parent == confCall || confCall.children.contains(heldCall) || heldCall.state == Call.STATE_DISCONNECTED)) {
                    _heldCallSession.value = null
                }
                val children = confCall.children
                val num1 = children.getOrNull(0)?.details?.handle?.schemeSpecificPart
                val num2 = children.getOrNull(1)?.details?.handle?.schemeSpecificPart
                if (!num1.isNullOrBlank() && !num2.isNullOrBlank()) {
                    com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.recordMultiCall(
                        service, num1, null, num2, null, isMerged = true
                    )
                    com.coolappstore.everdialer.by.svhp.feature.AppFeatures.updateMultiCall(service, num2, isMerged = true)
                }
                service.updateNotification(confCall)
                return
            }

            val activeCall = allCalls.find { it.state == Call.STATE_ACTIVE || it.state == Call.STATE_DIALING || it.state == Call.STATE_CONNECTING }
            val heldCall = allCalls.find { it.state == Call.STATE_HOLDING && it.parent == null }
            val ringingCall = allCalls.find { it.state == Call.STATE_RINGING }

            if (activeCall != null && activeCall.state == Call.STATE_ACTIVE && heldCall != null) {
                val num1 = activeCall.details?.handle?.schemeSpecificPart
                val num2 = heldCall.details?.handle?.schemeSpecificPart
                if (!num1.isNullOrBlank() && !num2.isNullOrBlank()) {
                    com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.recordMultiCall(
                        service, num1, null, num2, null, isMerged = false
                    )
                    com.coolappstore.everdialer.by.svhp.feature.AppFeatures.updateMultiCall(service, num2, isMerged = false)
                }
            }

            if (activeCall != null && _currentCallSession.value?.call != activeCall) {
                _currentCallSession.value = CallSession(activeCall, activeCall.state)
                try {
                    activeCall.unregisterCallback(service.callCallback)
                    activeCall.registerCallback(service.callCallback)
                } catch (_: Throwable) {}
                service.updateNotification(activeCall)
            }
            if (heldCall != null) {
                if (_heldCallSession.value?.call != heldCall) {
                    _heldCallSession.value = CallSession(heldCall, heldCall.state)
                    try {
                        heldCall.unregisterCallback(service.heldCallCallback)
                        heldCall.registerCallback(service.heldCallCallback)
                    } catch (_: Throwable) {}
                }
            } else if (_heldCallSession.value?.call?.state == Call.STATE_DISCONNECTED || _heldCallSession.value?.call?.parent != null) {
                _heldCallSession.value = null
            }
            if (ringingCall != null && _incomingCallSession.value?.call != ringingCall) {
                _incomingCallSession.value = CallSession(ringingCall, ringingCall.state)
                try {
                    ringingCall.unregisterCallback(service.incomingCallCallback)
                    ringingCall.registerCallback(service.incomingCallCallback)
                } catch (_: Throwable) {}
            }
        }

        fun mergeCalls() {
            val serviceCalls = instance?.let { managedCalls(it) }.orEmpty()
            val primary = _currentCallSession.value?.call
                ?: serviceCalls.find { it.state == Call.STATE_ACTIVE }
                ?: return
            val secondary = _heldCallSession.value?.call
                ?: serviceCalls.find { it.state == Call.STATE_HOLDING }
                ?: return

            if (primary == secondary) return
            isMerging = true

            val num1 = primary.details?.handle?.schemeSpecificPart
            val num2 = secondary.details?.handle?.schemeSpecificPart
            val svc = instance
            if (!num1.isNullOrBlank() && !num2.isNullOrBlank() && svc != null) {
                com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.recordMultiCall(
                    svc, num1, null, num2, null, isMerged = true
                )
                com.coolappstore.everdialer.by.svhp.feature.AppFeatures.updateMultiCall(svc, num2, isMerged = true)
            }

            android.util.Log.d(
                "EverDialerCall",
                "mergeCalls: starting merge. primary=$primary state=${primary.state} caps=${primary.details?.callCapabilities}, " +
                    "secondary=$secondary state=${secondary.state} caps=${secondary.details?.callCapabilities}"
            )

            var mergeTriggered = false

            // 1. If telecom framework explicitly lists the other call as conferenceable, use conference()
            try {
                if (primary.conferenceableCalls.contains(secondary)) {
                    android.util.Log.d("EverDialerCall", "mergeCalls: primary.conference(secondary)")
                    primary.conference(secondary)
                    mergeTriggered = true
                } else if (secondary.conferenceableCalls.contains(primary)) {
                    android.util.Log.d("EverDialerCall", "mergeCalls: secondary.conference(primary)")
                    secondary.conference(primary)
                    mergeTriggered = true
                }
            } catch (t: Throwable) {
                android.util.Log.w("EverDialerCall", "mergeCalls: conferenceableCalls attempt threw", t)
            }

            // 2. Check CAPABILITY_MERGE_CONFERENCE (standard for VoLTE/IMS and CDMA carriers)
            if (!mergeTriggered) {
                try {
                    val primaryCanMerge = primary.details?.can(Call.Details.CAPABILITY_MERGE_CONFERENCE) == true
                    val secondaryCanMerge = secondary.details?.can(Call.Details.CAPABILITY_MERGE_CONFERENCE) == true
                    android.util.Log.d("EverDialerCall", "mergeCalls: primaryCanMerge=$primaryCanMerge, secondaryCanMerge=$secondaryCanMerge")
                    if (primaryCanMerge) {
                        primary.mergeConference()
                        mergeTriggered = true
                    } else if (secondaryCanMerge) {
                        secondary.mergeConference()
                        mergeTriggered = true
                    }
                } catch (t: Throwable) {
                    android.util.Log.w("EverDialerCall", "mergeCalls: mergeConference capability attempt threw", t)
                }
            }

            // 3. Fallbacks: try mergeConference then conference in both directions
            if (!mergeTriggered) {
                try {
                    android.util.Log.d("EverDialerCall", "mergeCalls: fallback trying primary.mergeConference()")
                    primary.mergeConference()
                    mergeTriggered = true
                } catch (t1: Throwable) {
                    try {
                        android.util.Log.d("EverDialerCall", "mergeCalls: fallback trying secondary.mergeConference()")
                        secondary.mergeConference()
                        mergeTriggered = true
                    } catch (t2: Throwable) {
                        try {
                            android.util.Log.d("EverDialerCall", "mergeCalls: fallback trying primary.conference(secondary)")
                            primary.conference(secondary)
                            mergeTriggered = true
                        } catch (t3: Throwable) {
                            try {
                                android.util.Log.d("EverDialerCall", "mergeCalls: fallback trying secondary.conference(primary)")
                                secondary.conference(primary)
                                mergeTriggered = true
                            } catch (t4: Throwable) {
                                android.util.Log.e("EverDialerCall", "mergeCalls: all merge attempts failed", t4)
                                isMerging = false
                            }
                        }
                    }
                }
            }

            // Check if merge completed after delay
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                syncCallSessions()
                if (isMerging) {
                    isMerging = false
                    syncCallSessions()
                }
            }, 1200)

            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                if (isMerging) {
                    isMerging = false
                    syncCallSessions()
                }
            }, 3000)
        }

        fun hasHeldCall(): Boolean = _heldCallSession.value != null && _heldCallSession.value?.state == Call.STATE_HOLDING
        fun hasIncomingCall(): Boolean = _incomingCallSession.value != null && _incomingCallSession.value?.state == Call.STATE_RINGING

        fun hasLiveTelecomCall(): Boolean {
            val hasSession = listOfNotNull(
                _currentCallSession.value,
                _incomingCallSession.value,
                _heldCallSession.value
            ).any { it.state != Call.STATE_DISCONNECTED && it.state != Call.STATE_DISCONNECTING }
            if (hasSession) return true
            val svcCalls = try { instance?.calls } catch (_: Throwable) { null } ?: return false
            return svcCalls.any { it.state != Call.STATE_DISCONNECTED && it.state != Call.STATE_DISCONNECTING }
        }
    }

    // Callback for the primary (active/dialing) call
    private val callCallback: Call.Callback = object : Call.Callback() {
        override fun onChildrenChanged(call: Call, children: MutableList<Call>?) {
            super.onChildrenChanged(call, children)
            android.util.Log.d("EverDialerCall", "callCallback onChildrenChanged call=$call childrenCount=${children?.size}")
            isMerging = false
            syncCallSessions()
        }

        override fun onParentChanged(call: Call, parent: Call?) {
            super.onParentChanged(call, parent)
            android.util.Log.d("EverDialerCall", "callCallback onParentChanged call=$call parent=$parent")
            isMerging = false
            syncCallSessions()
        }

        override fun onConferenceableCallsChanged(call: Call, conferenceableCalls: MutableList<Call>?) {
            super.onConferenceableCallsChanged(call, conferenceableCalls)
            android.util.Log.d("EverDialerCall", "callCallback onConferenceableCallsChanged call=$call count=${conferenceableCalls?.size}")
        }

        override fun onDetailsChanged(call: Call, details: Call.Details) {
            super.onDetailsChanged(call, details)
            val isConf = details.hasProperty(Call.Details.PROPERTY_CONFERENCE)
            if (isConf) {
                isMerging = false
                syncCallSessions()
            }
            // The call's handle/caller info can arrive or change AFTER onCallAdded (e.g. some
            // carriers/OEMs deliver the ringing call before its number is attached, or update
            // caller ID data slightly later). Since the notification and the incoming/ongoing
            // call UI both derive the displayed name from call.details.handle at the moment
            // they're built, missing this callback meant they never re-resolved the contact
            // once the number showed up — leaving the name blank even though the call log
            // (built later, once the call ends) resolved it fine. Refresh both here.
            if (_currentCallSession.value?.call == call) {
                _currentCallSession.value = CallSession(call, call.state)
                updateNotification(call)
            } else if (_heldCallSession.value?.call == call) {
                _heldCallSession.value = CallSession(call, call.state)
                updateNotification(call)
            }
        }

        override fun onConnectionEvent(call: Call, event: String, extras: android.os.Bundle?) {
            super.onConnectionEvent(call, event, extras)
            val number = call.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) } ?: ""
            if (isUssdNumber(number)) {
                val resp = extras?.let { b ->
                    b.getString("ussdResult") ?: b.getString("android.telecom.extra.ussd_message")
                    ?: b.getString("android.telephony.extra.USSD_RESPONSE")
                    ?: b.getString("response") ?: b.getString("result") ?: b.getString("data") ?: b.getString("message")
                }
                if (!resp.isNullOrBlank()) UssdRepository.post(number, resp)
            }
        }

        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)

            android.util.Log.d(
                "EverDialerCall",
                "call state -> ${stateName(state)} number=${call.details?.handle} account=${call.details?.accountHandle}"
            )

            RaiseToAnswerManager.onCallStateChanged(this@CallService, call)
            RainModeManager.onCallStateChanged(this@CallService, call)
            LiftToReduceVolumeManager.onCallsChanged(this@CallService, managedCalls(this@CallService))
            // Answered / rejected / missed / held: ringing is over for this
            // call, so clear any ring-stream mute stuck from older versions.
            if (state != Call.STATE_RINGING) restoreRingStreamIfMuted(this@CallService)

            // Normal state update
            when {
                _currentCallSession.value?.call == call -> _currentCallSession.value = CallSession(call, state)
                _heldCallSession.value?.call == call   -> _heldCallSession.value   = CallSession(call, state)
            }

            if (state == Call.STATE_SELECT_PHONE_ACCOUNT) {
                val num = call.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) } ?: ""
                handleSelectPhoneAccount(call, num)
                return
            }

            if (pendingAccountSelectionCalls.contains(call)) {
                if (state == Call.STATE_DIALING || state == Call.STATE_CONNECTING || state == Call.STATE_ACTIVE) {
                    pendingAccountSelectionCalls.remove(call)
                    updateNotification(call)
                    launchCallActivity()
                } else if (state == Call.STATE_DISCONNECTED) {
                    pendingAccountSelectionCalls.remove(call)
                }
            }

            if (state == Call.STATE_RINGING) {
                callRingStartTimes.getOrPut(call) { System.currentTimeMillis() }
                com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.startIncomingCallHaptics(this@CallService)
                if (_currentCallSession.value?.call == call &&
                    call.details?.hasProperty(Call.Details.PROPERTY_SELF_MANAGED) != true
                ) {
                    val num = call.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) }
                    RingPriorityController.onIncomingCallRinging(this@CallService, prefs, num, contactsRepository)
                }
            } else if (state == Call.STATE_ACTIVE || state == Call.STATE_DIALING) {
                RingPriorityController.stopRinging(this@CallService)
                com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.stopIncomingCallHaptics()
                if (state == Call.STATE_ACTIVE) {
                    callAnsweredSet.add(call)
                    recordCallConnectedIfNeeded(call)
                    com.coolappstore.everdialer.by.svhp.feature.AppFeatures.onCallAnswered(this@CallService)
                }
                applyDefaultAudioRouting(call)
            }

            if (state == Call.STATE_DISCONNECTED) {
                playDisconnectToneIfNeeded(call)
                RingPriorityController.stopRinging(this@CallService)
                com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.stopIncomingCallHaptics()
                defaultAudioAppliedForCall.remove(call)
                recordMissedCallDurationIfNeeded(call)
                val cause = call.details?.disconnectCause
                android.util.Log.w(
                    "EverDialerCall",
                    "call DISCONNECTED number=${call.details?.handle} code=${cause?.code} " +
                        "label=${cause?.label} description=${cause?.description} reason=${cause?.reason}"
                )
                if (_currentCallSession.value?.call == call) {
                    _currentCallSession.value = null
                    val incoming = _incomingCallSession.value
                    val held = _heldCallSession.value
                    if (incoming != null) {
                        _incomingCallSession.value = null
                        incoming.call.unregisterCallback(incomingCallCallback)
                        incoming.call.registerCallback(callCallback)
                        _currentCallSession.value = CallSession(incoming.call, incoming.call.state)
                        updateNotification(incoming.call)
                    } else if (held != null) {
                        _heldCallSession.value = null
                        held.call.unregisterCallback(heldCallCallback)
                        held.call.registerCallback(callCallback)
                        _currentCallSession.value = CallSession(held.call, held.call.state)
                        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                            try { held.call.unhold() } catch (_: Exception) {}
                        }, 300)
                    }
                } else if (_heldCallSession.value?.call == call) {
                    _heldCallSession.value = null
                }
                if (_currentCallSession.value == null && _heldCallSession.value == null && _incomingCallSession.value == null) {
                    cleanupAfterAllCallsEnded()
                }
            } else {
                updateNotification(call)
            }
        }
    }

    private val heldCallCallback: Call.Callback = object : Call.Callback() {
        override fun onChildrenChanged(call: Call, children: MutableList<Call>?) {
            super.onChildrenChanged(call, children)
            android.util.Log.d("EverDialerCall", "heldCallCallback onChildrenChanged call=$call childrenCount=${children?.size}")
            isMerging = false
            syncCallSessions()
        }

        override fun onParentChanged(call: Call, parent: Call?) {
            super.onParentChanged(call, parent)
            android.util.Log.d("EverDialerCall", "heldCallCallback onParentChanged call=$call parent=$parent")
            isMerging = false
            syncCallSessions()
        }

        override fun onDetailsChanged(call: Call, details: Call.Details) {
            super.onDetailsChanged(call, details)
            val isConf = details.hasProperty(Call.Details.PROPERTY_CONFERENCE)
            if (isConf) {
                isMerging = false
                syncCallSessions()
            }
            if (_heldCallSession.value?.call == call) {
                _heldCallSession.value = CallSession(call, call.state)
                updateNotification(call)
            }
        }

        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            RaiseToAnswerManager.onCallStateChanged(this@CallService, call)
            RainModeManager.onCallStateChanged(this@CallService, call)
            LiftToReduceVolumeManager.onCallsChanged(this@CallService, managedCalls(this@CallService))
            // Answered / rejected / missed / held: ringing is over for this
            // call, so clear any ring-stream mute stuck from older versions.
            if (state != Call.STATE_RINGING) restoreRingStreamIfMuted(this@CallService)
            if (state == Call.STATE_RINGING) {
                callRingStartTimes.getOrPut(call) { System.currentTimeMillis() }
            } else if (state == Call.STATE_ACTIVE) {
                callAnsweredSet.add(call)
                recordCallConnectedIfNeeded(call)
            }
            _heldCallSession.value = CallSession(call, state)
            if (state == Call.STATE_DISCONNECTED) {
                playDisconnectToneIfNeeded(call)
                recordMissedCallDurationIfNeeded(call)
                _heldCallSession.value = null
            } else {
                updateNotification(call)
            }
        }
    }

    private val incomingCallCallback: Call.Callback = object : Call.Callback() {
        override fun onDetailsChanged(call: Call, details: Call.Details) {
            super.onDetailsChanged(call, details)
            if (_incomingCallSession.value?.call == call) {
                _incomingCallSession.value = CallSession(call, call.state)
                updateNotification(call)
            }
        }

        override fun onStateChanged(call: Call, state: Int) {
            super.onStateChanged(call, state)
            RaiseToAnswerManager.onCallStateChanged(this@CallService, call)
            RainModeManager.onCallStateChanged(this@CallService, call)
            LiftToReduceVolumeManager.onCallsChanged(this@CallService, managedCalls(this@CallService))
            // Answered / rejected / missed / held: ringing is over for this
            // call, so clear any ring-stream mute stuck from older versions.
            if (state != Call.STATE_RINGING) restoreRingStreamIfMuted(this@CallService)
            if (state == Call.STATE_RINGING) {
                callRingStartTimes.getOrPut(call) { System.currentTimeMillis() }
                _incomingCallSession.value = CallSession(call, state)
                updateNotification(call)
                com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.startIncomingCallHaptics(this@CallService)
            } else if (state == Call.STATE_ACTIVE) {
                com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.stopIncomingCallHaptics()
                callAnsweredSet.add(call)
                recordCallConnectedIfNeeded(call)
                _incomingCallSession.value = null
                _currentCallSession.value = CallSession(call, state)
                updateNotification(call)
            } else if (state == Call.STATE_DISCONNECTED) {
                playDisconnectToneIfNeeded(call)
                com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.stopIncomingCallHaptics()
                recordMissedCallDurationIfNeeded(call)
                _incomingCallSession.value = null
                _currentCallSession.value?.call?.let { updateNotification(it) }
            }
        }
    }

    override fun onCallRemoved(call: Call) {
        super.onCallRemoved(call)
        if (isThirdPartySelfManagedCall(this, call)) return
        // Final safety net for every end path (answered, rejected, missed,
        // call-waiting): never leave the ring stream muted after a call.
        restoreRingStreamIfMuted(this)
        val hasAnotherRingingCall = try {
            calls.any { it != call && it.state == Call.STATE_RINGING }
        } catch (_: Throwable) { false }
        if (!hasAnotherRingingCall) {
            RingPriorityController.stopRinging(this)
        }
        com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.stopIncomingCallHaptics()
        RaiseToAnswerManager.stop(this)
        RainModeManager.onCallStateChanged(this, call)
        LiftToReduceVolumeManager.onCallsChanged(this, managedCalls(this))
        recordMissedCallDurationIfNeeded(call)
        call.unregisterCallback(callCallback)
        call.unregisterCallback(heldCallCallback)
        call.unregisterCallback(incomingCallCallback)
        callConnectTimes.remove(call)
        callDisconnectTonePlayed.remove(call)
        try { call.children.forEach { callConnectTimes.remove(it) } } catch (_: Throwable) {}
        callRingStartTimes.remove(call)
        callAnsweredSet.remove(call)
        defaultAudioAppliedForCall.remove(call)
        pendingAccountSelectionCalls.remove(call)

        if (_incomingCallSession.value?.call == call) {
            _incomingCallSession.value = null
            val current = _currentCallSession.value?.call
            if (current != null) {
                updateNotification(current)
            } else if (_heldCallSession.value == null) {
                instance = null
                cleanupAfterAllCallsEnded()
            }
            return
        }

        if (isMerging) {
            if (_heldCallSession.value?.call == call) {
                _heldCallSession.value = null
            }
            if (_currentCallSession.value?.call == call) {
                val remaining = managedCalls(this).filter { it != call && it.state != Call.STATE_DISCONNECTED }
                val conf = remaining.find { it.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true || it.children.isNotEmpty() }
                val nextActive = conf ?: remaining.find { it.state == Call.STATE_ACTIVE } ?: remaining.firstOrNull()
                if (nextActive != null) {
                    _currentCallSession.value = CallSession(nextActive, nextActive.state)
                    try {
                        nextActive.unregisterCallback(callCallback)
                        nextActive.registerCallback(callCallback)
                    } catch (_: Throwable) {}
                    updateNotification(nextActive)
                } else {
                    _currentCallSession.value = null
                }
            }
            if (_currentCallSession.value != null) {
                return
            }
        }

        // Normal removal — if the current call is removed, promote held call if any
        if (_currentCallSession.value?.call == call) {
            _currentCallSession.value = null
            _heldCallSession.value?.let { held ->
                _heldCallSession.value = null
                held.call.unregisterCallback(heldCallCallback)
                held.call.registerCallback(callCallback)
                _currentCallSession.value = CallSession(held.call, held.call.state)
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                    try { held.call.unhold() } catch (_: Exception) {}
                }, 300)
            }
        } else if (_heldCallSession.value?.call == call) {
            _heldCallSession.value = null
        }

        if (_currentCallSession.value == null) {
            com.coolappstore.everdialer.by.svhp.controller.call.MultiCallRecordStore.endMultiCall(this)
            if (_heldCallSession.value == null && _incomingCallSession.value == null) {
                com.coolappstore.everdialer.by.svhp.feature.AppFeatures.onAllCallsEnded(this)
            }
            instance = null
            cleanupAfterAllCallsEnded()
        }

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            try {
                org.koin.core.context.GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel>()?.refreshLogs()
            } catch (_: Throwable) {}
            try {
                com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.updateBadgeAsync(this)
            } catch (_: Exception) {}
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    org.koin.core.context.GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.util.PcBluetoothSyncManager>()?.triggerImmediateSync()
                } catch (_: Throwable) {}
            }
        }, 300)
    }

    private fun removeForeground() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) stopForeground(STOP_FOREGROUND_REMOVE)
        else @Suppress("DEPRECATION") stopForeground(true)
    }

    /** Returns true for any MMI / USSD code like *124# *#06# ##002# *21*N# */
    private fun isUssdNumber(number: String): Boolean {
        if (number.isBlank()) return false
        val n = android.net.Uri.decode(number).trim()
        return (n.startsWith("*") || n.startsWith("#")) && n.endsWith("#")
    }

    private fun isNumberBlocked(number: String): Boolean =
        com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager.isBlocked(this, prefs, number)

    /** Ringing UI must appear even when the full-screen-intent notification
     *  cannot: device locked/screen off, or the FSI permission is not granted
     *  (Android 14+ restricts it). In those cases launch the call screen
     *  directly from this InCallService instead of relying on the
     *  notification, which otherwise only surfaces after unlocking. */
    private fun shouldLaunchIncomingUiDirectly(): Boolean {
        if (prefs.getBoolean(PreferenceManager.KEY_SHOW_FULL_SCREEN_INCOMING_ON_ANY_APPS, false)) return true
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (km?.isKeyguardLocked == true || pm?.isInteractive == false) return true
        if (Build.VERSION.SDK_INT >= 34) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            if (nm != null && !nm.canUseFullScreenIntent()) return true
        }
        return false
    }

    private fun launchCallActivity(
        answeredFromNotification: Boolean = false,
        answeredSource: AnswerSource? = null
    ) {
        val intent = Intent(this, CallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            if (answeredFromNotification) putExtra("ANSWERED_FROM_NOTIFICATION", true)
            if (answeredSource != null) putExtra("ANSWERED_SOURCE", answeredSource.name)
        }
        try {
            startActivity(intent)
        } catch (_: Throwable) {
            com.coolappstore.everdialer.by.svhp.controller.util.launchActivitySafely(this, intent)
        }
    }

    private fun launchBiometricCallActivity(action: String) {
        val intent = Intent(this, BiometricCallActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra("NOTIFICATION_PENDING_ACTION", action)
        }
        startActivity(intent)
    }

    private fun stateName(state: Int): String = when (state) {
        Call.STATE_NEW -> "NEW"
        Call.STATE_RINGING -> "RINGING"
        Call.STATE_DIALING -> "DIALING"
        Call.STATE_ACTIVE -> "ACTIVE"
        Call.STATE_HOLDING -> "HOLDING"
        Call.STATE_DISCONNECTED -> "DISCONNECTED"
        Call.STATE_CONNECTING -> "CONNECTING"
        Call.STATE_DISCONNECTING -> "DISCONNECTING"
        Call.STATE_SELECT_PHONE_ACCOUNT -> "SELECT_PHONE_ACCOUNT"
        Call.STATE_PULLING_CALL -> "PULLING_CALL"
        Call.STATE_AUDIO_PROCESSING -> "AUDIO_PROCESSING"
        Call.STATE_SIMULATED_RINGING -> "SIMULATED_RINGING"
        else -> "UNKNOWN($state)"
    }

    private fun handleSelectPhoneAccount(call: Call, number: String) {
        pendingAccountSelectionCalls.add(call)
        val telecomManager = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        val availableAccounts = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            call.details?.intentExtras?.getParcelableArrayList<PhoneAccountHandle>(Call.AVAILABLE_PHONE_ACCOUNTS)
        } else null
        val accounts = availableAccounts?.takeIf { it.isNotEmpty() }
            ?: (try { telecomManager?.callCapablePhoneAccounts } catch (_: Throwable) { null })
            ?: emptyList()

        var autoSelected = false
        if (accounts.size == 1) {
            try {
                call.phoneAccountSelected(accounts[0], false)
                autoSelected = true
            } catch (_: Throwable) {}
        } else if (accounts.size > 1) {
            val cleanNum = number.trim()
            val contactKey = try { contactsRepository.getContactByNumber(cleanNum)?.id } catch (_: Exception) { null } ?: cleanNum
            val contactSimChoice = prefs.getContactSimChoice(contactKey, cleanNum)
            val globalSimPref = prefs.getInt(PreferenceManager.KEY_DEFAULT_SIM, prefs.getDefaultSimIndexDefault())
            val useSimFromCallLog = getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE)
                .getBoolean(PreferenceManager.KEY_USE_SIM_FROM_CALL_LOG, false)
            val targetAccount = when (contactSimChoice) {
                PreferenceManager.SIM_CHOICE_SIM1 -> com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, 0)
                PreferenceManager.SIM_CHOICE_SIM2 -> com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, 1)
                PreferenceManager.SIM_CHOICE_CALL_LOG,
                PreferenceManager.SIM_CHOICE_LAST_FOR_CONTACT -> {
                    val slot = com.coolappstore.everdialer.by.svhp.controller.util.queryRecentSimSlot(this, cleanNum)
                    if (slot != null) com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, slot) else null
                }
                PreferenceManager.SIM_CHOICE_LAST_IN_CALL -> {
                    val lastIdx = getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE)
                        .getInt(PreferenceManager.KEY_LAST_USED_SIM_GLOBAL, 0)
                    if (lastIdx in 1..2) com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, lastIdx - 1)
                    else if (lastIdx in 1..accounts.size) accounts[lastIdx - 1]
                    else null
                }
                PreferenceManager.SIM_CHOICE_SETTINGS -> {
                    if (useSimFromCallLog || globalSimPref == 3) {
                        val slot = com.coolappstore.everdialer.by.svhp.controller.util.queryRecentSimSlot(this, cleanNum)
                        if (slot != null) com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, slot)
                        else when (globalSimPref) {
                            1 -> com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, 0)
                            2 -> com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, 1)
                            else -> null
                        }
                    } else {
                        when (globalSimPref) {
                            1 -> com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, 0)
                            2 -> com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot(this, accounts, 1)
                            else -> null
                        }
                    }
                }
                else -> null // SIM_CHOICE_ASK
            }
            if (targetAccount != null) {
                try {
                    call.phoneAccountSelected(targetAccount, false)
                    autoSelected = true
                } catch (_: Throwable) {}
            }
        }

        if (!autoSelected) {
            updateNotification(call, forceForAccountSelection = true)
            launchCallActivity()
        }
    }

    override fun onCallAdded(call: Call) {
        super.onCallAdded(call)
        instance = this
        resetProximityState()
        val direction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) call.details?.callDirection else null
        android.util.Log.d(
            "EverDialerCall",
            "onCallAdded number=${call.details?.handle} state=${stateName(call.state)} " +
                "account=${call.details?.accountHandle} isOutgoing=$direction"
        )

        // Third-party VoIP apps (WhatsApp, Telegram, Meet, Signal, Snapchat, Discord, etc.)
        // register self-managed Telecom connections. Because this InCallService declares
        // INCLUDE_SELF_MANAGED_CALLS (needed for FakeCallConnectionService), Telecom hands
        // third-party calls to us too — bail out immediately so Ever Dialer never shows its
        // notification, banner, or ongoing call screen for another app's call.
        if (isThirdPartySelfManagedCall(this, call)) return

        val number = call.details.handle?.schemeSpecificPart
            ?.let { android.net.Uri.decode(it) } ?: ""

        // ── USSD / MMI outgoing calls ────────────────────────────────────────
        // Do NOT launch CallActivity for codes like *124# *#06# ##002# *21*N#.
        // com.android.phone owns MMI/USSD processing at the RIL level and shows
        // its own system dialog — just return and let it handle everything.
        val isUssd = call.state != Call.STATE_RINGING && isUssdNumber(number)
        if (isUssd) return
        // ────────────────────────────────────────────────────────────────────

        if (prefs.getBoolean(PreferenceManager.KEY_SILENCE_UNKNOWN, false) && number.isBlank() && call.state == Call.STATE_RINGING) {
            call.disconnect(); return
        }
        if (number.isNotBlank() && call.state == Call.STATE_RINGING && isNumberBlocked(number)) {
            val callDate = call.details?.creationTimeMillis?.takeIf { it > 0 } ?: System.currentTimeMillis()
            val ringDurationSec = ((System.currentTimeMillis() - callDate) / 1000L).coerceIn(1L, 60L)
            com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.saveDuration(
                this, number, callDate, ringDurationSec
            )
            com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore.updateProviderBlockedCall(
                this, number, ringDurationSec, callDate
            )
            call.disconnect()
            return
        }

        if (call.state == Call.STATE_RINGING) {
            // A ring-stream mute stuck from an older version would silence
            // this call too; clear it so the incoming call can ring.
            restoreRingStreamIfMuted(this)
            resetAudioModeIfIdle(ignoreRinging = true)
            callRingStartTimes.getOrPut(call) { System.currentTimeMillis() }
            RaiseToAnswerManager.onCallStateChanged(this, call)
            RainModeManager.onCallStateChanged(this, call)
            LiftToReduceVolumeManager.onCallsChanged(this, managedCalls(this))
            com.coolappstore.everdialer.by.svhp.haptics.RingHapticManager.startIncomingCallHaptics(this)
            val isFirstPrimaryCall = _currentCallSession.value == null || _currentCallSession.value?.state == Call.STATE_DISCONNECTED
            if (isFirstPrimaryCall && call.details?.hasProperty(Call.Details.PROPERTY_SELF_MANAGED) != true) {
                RingPriorityController.onIncomingCallRinging(this, prefs, number, contactsRepository)
            }
        } else {
            RainModeManager.onCallStateChanged(this, call)
            LiftToReduceVolumeManager.onCallsChanged(this, managedCalls(this))
        }

        val isConference = call.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true || call.children.isNotEmpty()
        if (isConference || isMerging) {
            isMerging = false
            try {
                call.unregisterCallback(callCallback)
                call.registerCallback(callCallback)
            } catch (_: Throwable) {}
            _currentCallSession.value = CallSession(call, call.state)
            _heldCallSession.value = null
            updateNotification(call)
            launchCallActivity()
            return
        }

        if (_currentCallSession.value != null && _currentCallSession.value?.state != Call.STATE_DISCONNECTED) {
            if (call.state != Call.STATE_RINGING) {
                // Second outgoing call (from "Add to call" or user-initiated)
                val prev = _currentCallSession.value
                if (prev != null && prev.call != call) {
                    try { if (prev.call.state != Call.STATE_HOLDING) prev.call.hold() } catch (_: Exception) {}
                    prev.call.unregisterCallback(callCallback)
                    prev.call.registerCallback(heldCallCallback)
                    _heldCallSession.value = CallSession(prev.call, Call.STATE_HOLDING)
                }
                call.registerCallback(callCallback)
                _currentCallSession.value = CallSession(call, call.state)
                if (call.state == Call.STATE_SELECT_PHONE_ACCOUNT) {
                    handleSelectPhoneAccount(call, number)
                    return
                }
                updateNotification(call)
                launchCallActivity()
            } else {
                // Incoming second call (Call Waiting)
                call.registerCallback(incomingCallCallback)
                _incomingCallSession.value = CallSession(call, call.state)
                updateNotification(call)
                if (shouldLaunchIncomingUiDirectly()) {
                    launchCallActivity()
                }
            }
            return
        }

        call.registerCallback(callCallback)
        _currentCallSession.value = CallSession(call, call.state)
        if (call.state == Call.STATE_SELECT_PHONE_ACCOUNT) {
            handleSelectPhoneAccount(call, number)
            return
        }
        if (call.state == Call.STATE_DIALING || call.state == Call.STATE_CONNECTING || call.state == Call.STATE_ACTIVE) {
            if (call.state == Call.STATE_ACTIVE) {
                recordCallConnectedIfNeeded(call)
            }
            applyDefaultAudioRouting(call)
        }
        updateNotification(call)
        if (call.state != Call.STATE_RINGING) {
            launchCallActivity()
        } else if (shouldLaunchIncomingUiDirectly()) {
            launchCallActivity()
        }
    }

    override fun onCallAudioStateChanged(audioState: CallAudioState?) {
        super.onCallAudioStateChanged(audioState)
        _audioState.value = audioState
        // Rebuild notification so mute/speaker button labels stay in sync
        _currentCallSession.value?.call?.let { updateNotification(it) }

        audioState?.let { state ->
            val currentPref = prefs.getString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, "")
            val speakerVal = when (state.route) {
                CallAudioState.ROUTE_BLUETOOTH -> PreferenceManager.SPEAKER_ROUTE_EXTERNAL
                CallAudioState.ROUTE_WIRED_HEADSET -> {
                    if (currentPref == PreferenceManager.SPEAKER_ROUTE_EAR) {
                        PreferenceManager.SPEAKER_ROUTE_EAR
                    } else {
                        PreferenceManager.SPEAKER_ROUTE_EXTERNAL
                    }
                }
                CallAudioState.ROUTE_SPEAKER -> PreferenceManager.SPEAKER_ROUTE_SPEAKER
                CallAudioState.ROUTE_EARPIECE -> PreferenceManager.SPEAKER_ROUTE_EAR
                else -> null
            }
            if (speakerVal != null) {
                prefs.setString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, speakerVal)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "ANSWER_CALL"  -> {
                val ringingNumber = _incomingCallSession.value?.call?.details?.handle?.schemeSpecificPart
                    ?: _currentCallSession.value?.call?.details?.handle?.schemeSpecificPart
                if (prefs.shouldGateCallWithBiometric(ringingNumber)) {
                    launchBiometricCallActivity("ANSWER")
                } else {
                    answerCall(AnswerSource.NOTIFICATION)
                }
            }
            "DECLINE_CALL" -> {
                val ringingNumber = _incomingCallSession.value?.call?.details?.handle?.schemeSpecificPart
                    ?: _currentCallSession.value?.call?.details?.handle?.schemeSpecificPart
                if (prefs.shouldGateCallWithBiometric(ringingNumber)) {
                    launchBiometricCallActivity("DECLINE")
                } else {
                    declineCall()
                }
            }
            "SILENCE_CALL" -> {
                com.coolappstore.everdialer.by.svhp.controller.util.silenceRingingCall(this)
            }
            "MUTE_CALL"    -> setMuted(!(_audioState.value?.isMuted ?: false))
            "SPEAKER_CALL" -> {
                val isSpeaker = _audioState.value?.route == android.telecom.CallAudioState.ROUTE_SPEAKER
                setAudioRoute(if (isSpeaker) android.telecom.CallAudioState.ROUTE_EARPIECE else android.telecom.CallAudioState.ROUTE_SPEAKER)
            }
            "HOLD_CALL"    -> {
                val call = _currentCallSession.value?.call
                try {
                    if (call?.state == Call.STATE_HOLDING) call.unhold() else call?.hold()
                } catch (_: Exception) {}
            }
            "BLUETOOTH_CALL" -> {
                val isBluetooth = _audioState.value?.route == android.telecom.CallAudioState.ROUTE_BLUETOOTH
                setAudioRoute(if (isBluetooth) android.telecom.CallAudioState.ROUTE_SPEAKER else android.telecom.CallAudioState.ROUTE_BLUETOOTH)
            }
            "NOTES_CALL"   -> {
                val name   = intent.getStringExtra("contact_name") ?: "Unknown"
                val number = intent.getStringExtra("phone_number") ?: ""
                if (android.provider.Settings.canDrawOverlays(this)) {
                    FloatingNotesService.start(this, name, number)
                }
            }
            "HANGUP_CALL"  -> declineCall()
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun updateNotification(call: Call, forceForAccountSelection: Boolean = false) {
        if (call.state == Call.STATE_SELECT_PHONE_ACCOUNT && !forceForAccountSelection) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Delete legacy channels that may have cached default notification sound or vibration
            try { nm.deleteNotificationChannel("call_incoming_channel") } catch (_: Exception) {}
            try { nm.deleteNotificationChannel("call_incoming_channel_v2") } catch (_: Exception) {}

            nm.createNotificationChannel(NotificationChannel(CHANNEL_INCOMING_ID, "Incoming Calls", NotificationManager.IMPORTANCE_HIGH).apply {
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
                vibrationPattern = longArrayOf(0L)
                setBypassDnd(true)
            })
            nm.createNotificationChannel(NotificationChannel(CHANNEL_ID, "Ongoing Calls", NotificationManager.IMPORTANCE_LOW).apply {
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                setSound(null, null)
                enableVibration(false)
                vibrationPattern = longArrayOf(0L)
            })
        }

        val number = call.details.handle?.schemeSpecificPart ?: ""
        val contact = if (number.isNotEmpty()) try { contactsRepository.getContactByNumber(number) } catch (_: Exception) { null } else null
        val hideNames = prefs.getBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_NAMES, false)
        val hiddenIdsRaw = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: ""
        val hiddenIds = if (hiddenIdsRaw.isBlank()) emptySet() else hiddenIdsRaw.split(",").filter { it.isNotBlank() }.toSet()
        val isHiddenContact = contact != null && contact.id in hiddenIds
        val isConf = (call.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true) || call.children.isNotEmpty()
        val contactName = when {
            isConf -> "Conference call"
            isHiddenContact && hideNames -> number.ifEmpty { "Unknown Number" }
            else -> contact?.name ?: number.ifEmpty { "Unknown Number" }
        }

        val fsi = PendingIntent.getActivity(this, 0,
            Intent(this, CallActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT) },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val answerPi = PendingIntent.getService(this, 1,
            Intent(this, CallService::class.java).apply { action = "ANSWER_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val declinePi = PendingIntent.getService(this, 2,
            Intent(this, CallService::class.java).apply { action = "DECLINE_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notesPi = PendingIntent.getService(this, 3,
            Intent(this, CallService::class.java).apply {
                action = "NOTES_CALL"
                putExtra("contact_name", contactName)
                putExtra("phone_number", number)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val mutePi = PendingIntent.getService(this, 4,
            Intent(this, CallService::class.java).apply { action = "MUTE_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val speakerPi = PendingIntent.getService(this, 5,
            Intent(this, CallService::class.java).apply { action = "SPEAKER_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val holdPi = PendingIntent.getService(this, 6,
            Intent(this, CallService::class.java).apply { action = "HOLD_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val bluetoothPi = PendingIntent.getService(this, 7,
            Intent(this, CallService::class.java).apply { action = "BLUETOOTH_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val hangupPi = PendingIntent.getService(this, 9,
            Intent(this, CallService::class.java).apply { action = "HANGUP_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val calculatorPi = PendingIntent.getActivity(this, 10,
            Intent(this, CallActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                putExtra(CallActivity.EXTRA_OPEN_CALCULATOR, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val contactPhotoBitmap = loadContactPhotoBitmap(if (isHiddenContact && hideNames) null else contact?.photoUri)
        val personBuilder = Person.Builder().setName(contactName).setImportant(true)
        if (contactPhotoBitmap != null) {
            personBuilder.setIcon(IconCompat.createWithAdaptiveBitmap(contactPhotoBitmap))
        }
        val person = personBuilder.build()
        val isRinging = call.state == Call.STATE_RINGING
        val isMuted   = _audioState.value?.isMuted ?: false
        val isSpeaker = _audioState.value?.route == android.telecom.CallAudioState.ROUTE_SPEAKER
        val isOnHold  = call.state == Call.STATE_HOLDING
        val bluetoothAvailable = (_audioState.value?.supportedRouteMask ?: 0) and android.telecom.CallAudioState.ROUTE_BLUETOOTH != 0
        val isBluetooth = _audioState.value?.route == android.telecom.CallAudioState.ROUTE_BLUETOOTH
        val effectiveNotifIds = NotificationButtonPrefs.getActiveIds(prefs)
            .filter { it != NotificationButtonPrefs.ID_BLUETOOTH || bluetoothAvailable }
            .take(NotificationButtonPrefs.MAX_ACTIVE)
        val isFullScreenIncoming = isRinging && prefs.getBoolean(PreferenceManager.KEY_SHOW_FULL_SCREEN_INCOMING_ON_ANY_APPS, false)
        val channelId = if (isRinging && !isFullScreenIncoming) CHANNEL_INCOMING_ID else CHANNEL_ID

        // Only show a running chronometer once the call is actually connected (ACTIVE/HOLDING),
        // using the shared authoritative connect timestamp so the call screen, notification, and
        // system status-bar call pill stay completely synchronized.
        val isConnected = call.state == Call.STATE_ACTIVE || call.state == Call.STATE_HOLDING
        val connectTime = if (isConnected) getConnectTimeMillis(call) else 0L
        val showChronometer = isConnected && connectTime > 0L

        val silencePi = PendingIntent.getService(this, 8,
            Intent(this, CallService::class.java).apply { action = "SILENCE_CALL" },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val isDualSim = prefs.getActiveSimCount() >= 2
        val simSlot = if (isDualSim) getSimSlotForCall(this, call) else -1
        val contentText = buildCallNotificationContentText(this, call.state, isDualSim, simSlot)

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(currentCallSmallIcon())
            .setContentTitle(contactName)
            .setContentText(contentText)
            .apply {
                if (isDualSim && simSlot in 0..1) {
                    setSubText(buildSimBadgeSpan(this@CallService, simSlot))
                }
            }
            .setPriority(if (isFullScreenIncoming) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .apply {
                if (!isFullScreenIncoming) {
                    setFullScreenIntent(fsi, true)
                }
            }
            .setContentIntent(fsi)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(false)
            .setSound(null)
            .setDefaults(0)
            .setVibrate(longArrayOf(0L))
            .setOnlyAlertOnce(true)
            .setWhen(if (showChronometer) connectTime else 0L)
            .setShowWhen(showChronometer)
            .setUsesChronometer(showChronometer)
            .setStyle(
                if (isRinging) NotificationCompat.CallStyle.forIncomingCall(person, declinePi, answerPi)
                else           null
            )
            .apply {
                if (!isRinging && contactPhotoBitmap != null) {
                    setLargeIcon(contactPhotoBitmap)
                }
            }
            .setColorized(false)

        val showIncomingMute = prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_MUTE_BUTTON, false)
        if (isRinging && showIncomingMute) {
            builder.addAction(
                NotificationCompat.Action.Builder(
                    R.drawable.ic_notif_volume_off,
                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Mute"),
                    silencePi
                ).build()
            )
        }

        // Ongoing call: up-to-three user-chosen buttons (Settings → Notifications),
        // in the saved order.
        if (!isRinging) {
            val t = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
            for (id in effectiveNotifIds) {
                val action = when (id) {
                    NotificationButtonPrefs.ID_NOTES -> NotificationCompat.Action.Builder(
                        R.drawable.ic_notif_note, t.t("Notes"), notesPi
                    )
                    NotificationButtonPrefs.ID_MUTE -> NotificationCompat.Action.Builder(
                        if (isMuted) R.drawable.ic_notif_mic_on else R.drawable.ic_notif_mic_off,
                        t.t(if (isMuted) "Unmute" else "Mute"), mutePi
                    )
                    NotificationButtonPrefs.ID_SPEAKER -> NotificationCompat.Action.Builder(
                        R.drawable.ic_notif_speaker,
                        t.t(if (isSpeaker) "Earpiece" else "Speaker"), speakerPi
                    )
                    NotificationButtonPrefs.ID_HOLD -> NotificationCompat.Action.Builder(
                        R.drawable.ic_notif_hold,
                        t.t(if (isOnHold) "Resume" else "Hold"), holdPi
                    )
                    NotificationButtonPrefs.ID_BLUETOOTH -> if (bluetoothAvailable) {
                        NotificationCompat.Action.Builder(
                            R.drawable.ic_notif_bluetooth,
                            t.t(if (isBluetooth) "Speaker" else "Bluetooth"), bluetoothPi
                        )
                    } else null
                    NotificationButtonPrefs.ID_HANGUP -> NotificationCompat.Action.Builder(
                        R.drawable.ic_notif_hangup,
                        t.t("Hang Up"), hangupPi
                    )
                    NotificationButtonPrefs.ID_CALCULATOR -> NotificationCompat.Action.Builder(
                        R.drawable.ic_notif_calculator,
                        t.t("Calculator"), calculatorPi
                    )
                    else -> null
                }
                if (action != null) builder.addAction(action.build())
            }
        }

        val notification = builder.build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            startForeground(NOTIFICATION_ID, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL)
        else
            startForeground(NOTIFICATION_ID, notification)

        // Start/stop floating bubble based on preference
        if (call.state != android.telecom.Call.STATE_DISCONNECTED &&
            call.state != android.telecom.Call.STATE_DISCONNECTING &&
            call.state != android.telecom.Call.STATE_SELECT_PHONE_ACCOUNT) {
            maybeStartFloatingCall(contactName, number, if (isHiddenContact && hideNames) null else contact?.photoUri)
        }
    }

    private fun maybeStartFloatingCall(contactName: String, number: String, photoUri: String?) {
        if (!prefs.getBoolean(PreferenceManager.KEY_FLOATING_CALL, false)) return
        if (!android.provider.Settings.canDrawOverlays(this)) return
        FloatingCallService.start(this, contactName, number, photoUri)
    }

    private fun cancelNotification() {
        (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(NOTIFICATION_ID)
    }

    private fun createSimBadgeBitmap(context: Context, slot: Int): Bitmap {
        val density = context.resources.displayMetrics.density
        val widthPx = (16 * density).toInt().coerceAtLeast(1)
        val heightPx = (19 * density).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (slot == 0) android.graphics.Color.parseColor("#2E7D32") else android.graphics.Color.parseColor("#C62828")
            style = Paint.Style.FILL
        }
        val cornerRadius = 4 * density
        val rect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, paint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 10f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fontMetrics = textPaint.fontMetrics
        val textY = (heightPx - (fontMetrics.descent + fontMetrics.ascent)) / 2f
        canvas.drawText((slot + 1).toString(), widthPx / 2f, textY, textPaint)

        return bitmap
    }

    private fun buildSimBadgeSpan(context: Context, simSlot: Int): CharSequence {
        if (simSlot !in 0..1) return ""
        val simTag = "SIM ${simSlot + 1}"
        val ssb = SpannableStringBuilder(simTag)
        try {
            val bitmap = createSimBadgeBitmap(context, simSlot)
            val align = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ImageSpan.ALIGN_CENTER else ImageSpan.ALIGN_BOTTOM
            val imageSpan = ImageSpan(context, bitmap, align)
            ssb.setSpan(imageSpan, 0, simTag.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        } catch (_: Exception) {}
        return ssb
    }

    private fun buildCallNotificationContentText(
        context: Context,
        callState: Int,
        isDualSim: Boolean,
        simSlot: Int
    ): CharSequence {
        val statusLabel = when (callState) {
            Call.STATE_RINGING -> "Incoming call"
            Call.STATE_DIALING, Call.STATE_CONNECTING -> "Calling"
            Call.STATE_HOLDING -> "On Hold"
            else -> "Active call"
        }
        val baseText = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(statusLabel)
        if (!isDualSim || simSlot !in 0..1) return baseText

        val simTag = "SIM ${simSlot + 1}"
        val fullText = "$simTag  $baseText"
        val ssb = SpannableStringBuilder(fullText)
        try {
            val bitmap = createSimBadgeBitmap(context, simSlot)
            val align = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ImageSpan.ALIGN_CENTER else ImageSpan.ALIGN_BOTTOM
            val imageSpan = ImageSpan(context, bitmap, align)
            ssb.setSpan(imageSpan, 0, simTag.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        } catch (_: Exception) {}
        return ssb
    }
}
