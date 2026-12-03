package com.modiprincekr.thedialer.view.screen

import com.modiprincekr.thedialer.R

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.*
import android.telecom.Call
import android.telecom.CallAudioState
import android.telecom.DisconnectCause
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.telecom.VideoProfile
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.modiprincekr.thedialer.controller.MissedCallPopupContent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.ui.text.font.FontFamily
import com.modiprincekr.thedialer.view.theme.expressive.PfpShapeRegistry
import com.modiprincekr.thedialer.view.theme.expressive.RotatingPfpShapeContainer
import com.modiprincekr.thedialer.controller.util.getSimCarrierName
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.PhoneCallback
import androidx.compose.material.icons.automirrored.filled.PhoneForwarded
import androidx.compose.material.icons.filled.*
import com.modiprincekr.thedialer.view.components.performAppHaptic
import com.modiprincekr.thedialer.view.components.ClassicSwipeToAnswer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp as colorLerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.modiprincekr.thedialer.controller.CallService
import com.modiprincekr.thedialer.controller.InputSource
import com.modiprincekr.thedialer.controller.CallSession
import com.modiprincekr.thedialer.controller.util.CallButtonPrefs
import com.modiprincekr.thedialer.controller.util.NoteManager
import com.modiprincekr.thedialer.controller.util.makeCall
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.controller.util.getSimSlotForAccountHandle
import com.modiprincekr.thedialer.controller.util.getSimSlotForCall
import com.modiprincekr.thedialer.controller.util.getSimCarrierName
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.PowerManager
import com.modiprincekr.thedialer.view.theme.isMaterialExpressive
import com.modiprincekr.thedialer.view.theme.expressive.PetalMaterialShapes
import com.modiprincekr.thedialer.modal.`interface`.ICallLogRepository
import com.modiprincekr.thedialer.modal.`interface`.IContactsRepository
import com.modiprincekr.thedialer.modal.data.CallLogEntry
import com.modiprincekr.thedialer.modal.data.Contact
import com.modiprincekr.thedialer.view.components.RivoAvatar
import com.modiprincekr.thedialer.view.components.SimSlotBadge
import com.modiprincekr.thedialer.view.theme.Rivo4Theme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import java.util.*
import kotlin.math.roundToInt
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.WindowManager
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.IntentFilter
import androidx.compose.ui.util.lerp

class CallActivity : FragmentActivity() {

    override fun attachBaseContext(newBase: Context) {
        val prefs = PreferenceManager(newBase)
        val lang = prefs.getAppLanguage()
        val wrapped = com.modiprincekr.thedialer.controller.util.AppLanguageManager.wrapContext(newBase, lang)
        super.attachBaseContext(wrapped)
    }

    private val contactsRepo: IContactsRepository by inject()
    private val callLogRepo: ICallLogRepository by inject()
    private val prefs: PreferenceManager by inject()

    companion object {
        /** FloatingCallService observes this to hide the bubble when CallActivity is visible. */
        val isInForeground = kotlinx.coroutines.flow.MutableStateFlow(false)
        /** Keep the activity alive while an auto-redial dialog or job is pending. */
        val keepAliveForRedial = kotlinx.coroutines.flow.MutableStateFlow(false)
        /** Keep the activity alive while the calling card popup is displayed. */
        val keepAliveForCallingCard = kotlinx.coroutines.flow.MutableStateFlow(false)
    }

    // Pocket mode prevention
    private var sensorManager: SensorManager? = null
    private var proximitySensor: Sensor? = null
    private var accelerometerSensor: Sensor? = null
    private var activityProxWakeLock: PowerManager.WakeLock? = null
    private var isPocketBlocked = false
    // Auto-speaker proximity tracking
    private var autoSpeakerActive = false

    private var mLastProximityNear: Boolean? = null
    private var mInclinationValue: Int? = null
    private var mIsSlanted: Boolean = false
    val isNearScreenOff = mutableStateOf(false)

    private fun acquireActivityProxWakeLock() {
        if (activityProxWakeLock?.isHeld == false) {
            try { activityProxWakeLock?.acquire() } catch (_: Throwable) {}
        }
    }

    private fun releaseActivityProxWakeLock() {
        if (activityProxWakeLock?.isHeld == true) {
            try { activityProxWakeLock?.release() } catch (_: Throwable) {}
        }
    }

    fun finishWithHangupAnimation(animated: Boolean) {
        if (animated) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, R.anim.call_screen_stay, R.anim.call_screen_slide_down)
            }
            finish()
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                @Suppress("DEPRECATION")
                overridePendingTransition(R.anim.call_screen_stay, R.anim.call_screen_slide_down)
            }
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                overrideActivityTransition(Activity.OVERRIDE_TRANSITION_CLOSE, 0, 0)
            }
            finish()
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                @Suppress("DEPRECATION")
                overridePendingTransition(0, 0)
            }
        }
    }

    fun updateActivityProximityScreenOffGate() {
        val session = CallService.currentCallSession.value
        val callState = session?.state
        val audioState = CallService.audioState.value
        val currentRoute = audioState?.route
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
        val inCallForScreenOff = (callState == Call.STATE_ACTIVE || callState == Call.STATE_DIALING) && isEarActive

        if (!inCallForScreenOff) {
            releaseActivityProxWakeLock()
            if (isNearScreenOff.value) {
                isNearScreenOff.value = false
                window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
            }
            return
        }

        val orientationGateEnabled = prefs.getBoolean(PreferenceManager.KEY_PROXIMITY_ORIENTATION_BG, false)
        val isNear = mLastProximityNear == true

        val shouldTurnOff = if (orientationGateEnabled) {
            val inclination = mInclinationValue
            val orientedToEar = inclination != null && inclination in -90..90 && mIsSlanted
            isNear && orientedToEar
        } else {
            isNear
        }

        if (shouldTurnOff) {
            acquireActivityProxWakeLock()
            if (!isNearScreenOff.value) {
                isNearScreenOff.value = true
                window.attributes = window.attributes.apply { screenBrightness = 0.0f }
            }
        } else {
            releaseActivityProxWakeLock()
            if (isNearScreenOff.value) {
                isNearScreenOff.value = false
                window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
            }
        }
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
                    updateActivityProximityScreenOffGate()
                }
                Sensor.TYPE_PROXIMITY -> {
                    val maxRange = event.sensor.maximumRange
                    val isNear = event.values[0] < maxRange * 0.5f || event.values[0] == 0f || (maxRange > 0f && event.values[0] < maxRange)
                    mLastProximityNear = isNear

                    // Pocket mode prevention
                    if (prefs.getBoolean(PreferenceManager.KEY_POCKET_MODE_PREVENTION, false)) {
                        isPocketBlocked = isNear
                    }

                    // Auto speaker: near -> earpiece, far -> speaker
                    if (prefs.getBoolean(PreferenceManager.KEY_AUTO_SPEAKER, false)) {
                        val session = CallService.currentCallSession.value
                        if (session != null && (session.state == android.telecom.Call.STATE_ACTIVE)) {
                            if (isNear && autoSpeakerActive) {
                                // Near ear: switch to earpiece
                                CallService.setAudioRoute(android.telecom.CallAudioState.ROUTE_EARPIECE)
                                autoSpeakerActive = false
                            } else if (!isNear && !autoSpeakerActive) {
                                // Far from ear: switch to speaker
                                CallService.setAudioRoute(android.telecom.CallAudioState.ROUTE_SPEAKER)
                                autoSpeakerActive = true
                            }
                        }
                    }

                    updateActivityProximityScreenOffGate()
                }
            }
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showWhenLockedAndTurnScreenOn()
        // Prevent notification shade from being pulled down during a call
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        enableEdgeToEdge()

        val powerManager = getSystemService(Context.POWER_SERVICE) as? PowerManager
        activityProxWakeLock = try {
            powerManager?.newWakeLock(PowerManager.PROXIMITY_SCREEN_OFF_WAKE_LOCK, "EverDialer:ActivityProx")
        } catch (_: Throwable) { null }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        proximitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        accelerometerSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        proximitySensor?.let {
            sensorManager?.registerListener(proxSensorListener, it, SensorManager.SENSOR_DELAY_UI)
        }
        accelerometerSensor?.let {
            sensorManager?.registerListener(proxSensorListener, it, SensorManager.SENSOR_DELAY_UI)
        }

        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.mode = AudioManager.MODE_IN_COMMUNICATION
        } catch (_: Throwable) {}

        val answeredFromNotif = intent?.getBooleanExtra("ANSWERED_FROM_NOTIFICATION", false) ?: false
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val isLocked = km?.isKeyguardLocked == true
        val showOnLock = prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, true)
        val showOngoing = prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, true)
        val shouldShow = if (isLocked) showOnLock else showOngoing
        if (answeredFromNotif && !shouldShow) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(false)
            }
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            finishAndRemoveTask()
            return
        } else if (answeredFromNotif && !showOnLock) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                setShowWhenLocked(false)
            }
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }

        setContent {
            Rivo4Theme {
                val session by CallService.currentCallSession.collectAsState()
                val heldSession by CallService.heldCallSession.collectAsState()
                val incomingSession by CallService.incomingCallSession.collectAsState()
                val audioState by CallService.audioState.collectAsState()
                val settingsVersion by prefs.settingsChanged.collectAsState()

                val isCallingCardActive by CallActivity.keepAliveForCallingCard.collectAsState()
                var lastKnownSession by remember { mutableStateOf<com.modiprincekr.thedialer.controller.CallSession?>(null) }
                if (session != null) {
                    lastKnownSession = session
                }
                val effectiveSession = session ?: lastKnownSession
                val call = effectiveSession?.call
                val isCallEnded = session == null || session?.state == Call.STATE_DISCONNECTED || call?.state == Call.STATE_DISCONNECTED
                val callState = if (isCallEnded) Call.STATE_DISCONNECTED else (session?.state ?: effectiveSession?.state ?: Call.STATE_ACTIVE)

                val hangupAnimationEnabled = remember(settingsVersion) {
                    if (!prefs.getBoolean(PreferenceManager.KEY_HANGUP_ANIMATION, true)) {
                        prefs.setBoolean(PreferenceManager.KEY_HANGUP_ANIMATION, true)
                    }
                    true
                }

                LaunchedEffect(session, callState) {
                    // Real near-ear screen-off (plain + orientation-gated) is now handled
                    // entirely by CallService regardless of which Activity is on top — this
                    // effect only needs to worry about auto-closing the call screen.
                    if (session == null || callState == Call.STATE_DISCONNECTED || callState == Call.STATE_DISCONNECTING) {
                        if (hangupAnimationEnabled) {
                            delay(120)
                        } else {
                            delay(40)
                        }
                        // Wait for any pending auto-redial loop, dialog, or calling card popup to complete before closing
                        while (CallService.isAutoRedialActive.value || keepAliveForRedial.value || keepAliveForCallingCard.value) {
                            delay(200)
                        }
                        finishWithHangupAnimation(hangupAnimationEnabled)
                    }
                }


                if (call != null && effectiveSession != null) {
                    val isConference = (call.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true) || call.children.isNotEmpty()
                    val number = call.details?.handle?.schemeSpecificPart ?: ""
                    val simSlot = remember(call, effectiveSession?.updateTime, call?.details?.accountHandle) { getSimSlotForCall(this@CallActivity, call) }
                    val isDualSim = remember { prefs.getActiveSimCount() >= 2 }
                    // Stable initial values — number shown immediately, replaced by
                    val hideNames = prefs.getBoolean(PreferenceManager.KEY_CONTACTS_HIDER_HIDE_NAMES, false)
                    val hiddenIdsRaw = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: ""
                    val hiddenIds = remember(hiddenIdsRaw) {
                        if (hiddenIdsRaw.isBlank()) emptySet() else hiddenIdsRaw.split(",").filter { it.isNotBlank() }.toSet()
                    }

                    val conferenceParticipantNames = remember(call, effectiveSession.updateTime) {
                        if (call.children.isNotEmpty()) {
                            call.children.mapNotNull { child ->
                                val n = child.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) } ?: ""
                                if (n.isNotEmpty()) {
                                    val c = try { contactsRepo.getContactByNumber(n) } catch (_: Exception) { null }
                                    c?.name ?: n
                                } else null
                            }
                        } else emptyList()
                    }

                    val initialContact = remember(number) {
                        if (number.isNotEmpty()) {
                            try { contactsRepo.getContactByNumber(number) } catch (_: Exception) { null }
                        } else null
                    }
                    val activeMultiCall = remember(call, effectiveSession.updateTime) {
                        com.modiprincekr.thedialer.controller.call.MultiCallRecordStore.getActiveRecord(this@CallActivity)
                    }

                    val confChild0 = call.children.getOrNull(0)
                    val confChild1 = call.children.getOrNull(1)
                    val confNum1 = confChild0?.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) }?.ifEmpty { null }
                        ?: activeMultiCall?.number1 ?: ""
                    val confNum2 = confChild1?.details?.handle?.schemeSpecificPart?.let { android.net.Uri.decode(it) }?.ifEmpty { null }
                        ?: activeMultiCall?.number2 ?: ""

                    var confName1 by remember(confNum1) { mutableStateOf(activeMultiCall?.name1 ?: confNum1) }
                    var confPhoto1 by remember(confNum1) { mutableStateOf<String?>(null) }
                    var confName2 by remember(confNum2) { mutableStateOf(activeMultiCall?.name2 ?: confNum2) }
                    var confPhoto2 by remember(confNum2) { mutableStateOf<String?>(null) }

                    LaunchedEffect(confNum1) {
                        if (confNum1.isNotEmpty()) {
                            val c = try { contactsRepo.getContactByNumber(confNum1) } catch (_: Exception) { null }
                            if (c != null) {
                                confName1 = if (hideNames && c.id in hiddenIds) confNum1 else c.name
                                confPhoto1 = if (hideNames && c.id in hiddenIds) null else c.photoUri
                            } else if (confName1.isBlank()) {
                                confName1 = confNum1
                            }
                        }
                    }

                    LaunchedEffect(confNum2) {
                        if (confNum2.isNotEmpty()) {
                            val c = try { contactsRepo.getContactByNumber(confNum2) } catch (_: Exception) { null }
                            if (c != null) {
                                confName2 = if (hideNames && c.id in hiddenIds) confNum2 else c.name
                                confPhoto2 = if (hideNames && c.id in hiddenIds) null else c.photoUri
                            } else if (confName2.isBlank()) {
                                confName2 = confNum2
                            }
                        }
                    }

                    var contactName by remember(number, isConference) {
                        mutableStateOf(
                            if (isConference) {
                                if (confName1.isNotBlank() && confName2.isNotBlank()) "$confName1 & $confName2"
                                else if (conferenceParticipantNames.isNotEmpty()) conferenceParticipantNames.joinToString(" & ")
                                else "Conference call"
                            } else if (initialContact != null) {
                                if (hideNames && initialContact.id in hiddenIds) number else initialContact.name
                            } else number.ifEmpty { "" }
                        )
                    }
                    var photoUri by remember(number, isConference) {
                        mutableStateOf(
                            if (isConference) {
                                confPhoto1
                            } else if (initialContact != null) {
                                if (hideNames && initialContact.id in hiddenIds) null else initialContact.photoUri
                            } else null
                        )
                    }
                    var contactId by remember(number, isConference) { mutableStateOf(if (isConference) null else initialContact?.id) }

                    val heldCall = heldSession?.call
                    val heldNumber = heldCall?.details?.handle?.schemeSpecificPart ?: ""
                    val initialHeldContact = remember(heldNumber) {
                        if (heldNumber.isNotEmpty()) {
                            try { contactsRepo.getContactByNumber(heldNumber) } catch (_: Exception) { null }
                        } else null
                    }
                    var heldContactName by remember(heldNumber) {
                        mutableStateOf(
                            if (initialHeldContact != null) {
                                if (hideNames && initialHeldContact.id in hiddenIds) heldNumber else initialHeldContact.name
                            } else heldNumber.ifEmpty { "Unknown" }
                        )
                    }
                    var heldPhotoUri by remember(heldNumber) {
                        mutableStateOf(
                            if (initialHeldContact != null) {
                                if (hideNames && initialHeldContact.id in hiddenIds) null else initialHeldContact.photoUri
                            } else null
                        )
                    }

                    val incomingCall = incomingSession?.call
                    val incomingNumber = incomingCall?.details?.handle?.schemeSpecificPart ?: ""
                    val incomingSimSlot = remember(incomingCall, incomingSession?.updateTime, incomingCall?.details?.accountHandle) { getSimSlotForCall(this@CallActivity, incomingCall) }
                    val initialIncomingContact = remember(incomingNumber) {
                        if (incomingNumber.isNotEmpty()) {
                            try { contactsRepo.getContactByNumber(incomingNumber) } catch (_: Exception) { null }
                        } else null
                    }
                    var incomingContactName by remember(incomingNumber) {
                        mutableStateOf(
                            if (initialIncomingContact != null) {
                                if (hideNames && initialIncomingContact.id in hiddenIds) incomingNumber else initialIncomingContact.name
                            } else incomingNumber.ifEmpty { "Unknown" }
                        )
                    }
                    var incomingPhotoUri by remember(incomingNumber) {
                        mutableStateOf(
                            if (initialIncomingContact != null) {
                                if (hideNames && initialIncomingContact.id in hiddenIds) null else initialIncomingContact.photoUri
                            } else null
                        )
                    }

                    LaunchedEffect(number, isConference, conferenceParticipantNames, confName1, confName2, confPhoto1) {
                        if (isConference) {
                            contactName = if (confName1.isNotBlank() && confName2.isNotBlank()) {
                                "$confName1 & $confName2"
                            } else if (conferenceParticipantNames.isNotEmpty()) {
                                conferenceParticipantNames.joinToString(" & ")
                            } else {
                                "Conference call"
                            }
                            photoUri = confPhoto1
                            contactId = null
                        } else if (number.isNotEmpty()) {
                            val contact = contactsRepo.getContactByNumber(number)
                            if (contact != null) {
                                contactName = if (hideNames && contact.id in hiddenIds) number else contact.name
                                photoUri = if (hideNames && contact.id in hiddenIds) null else contact.photoUri
                                contactId = contact.id
                            } else {
                                val alt = com.modiprincekr.thedialer.controller.util.AlternateNumberRepository.findByNumber(this@CallActivity, number)
                                contactName = alt?.name ?: number
                                contactId = null
                            }
                        } else {
                            contactName = "Unknown"
                            contactId = null
                        }
                    }

                    LaunchedEffect(heldNumber) {
                        if (heldNumber.isNotEmpty()) {
                            val c = contactsRepo.getContactByNumber(heldNumber)
                            if (c != null) {
                                heldContactName = if (hideNames && c.id in hiddenIds) heldNumber else c.name
                                heldPhotoUri = if (hideNames && c.id in hiddenIds) null else c.photoUri
                            } else {
                                val alt = com.modiprincekr.thedialer.controller.util.AlternateNumberRepository.findByNumber(this@CallActivity, heldNumber)
                                heldContactName = alt?.name ?: heldNumber
                                heldPhotoUri = null
                            }
                        } else {
                            heldContactName = ""
                            heldPhotoUri = null
                        }
                    }

                    LaunchedEffect(incomingNumber) {
                        if (incomingNumber.isNotEmpty()) {
                            val c = contactsRepo.getContactByNumber(incomingNumber)
                            if (c != null) {
                                incomingContactName = if (hideNames && c.id in hiddenIds) incomingNumber else c.name
                                incomingPhotoUri = if (hideNames && c.id in hiddenIds) null else c.photoUri
                            } else {
                                val alt = com.modiprincekr.thedialer.controller.util.AlternateNumberRepository.findByNumber(this@CallActivity, incomingNumber)
                                incomingContactName = alt?.name ?: incomingNumber
                                incomingPhotoUri = null
                            }
                        }
                    }

                    val answeredFromNotification = intent?.getBooleanExtra("ANSWERED_FROM_NOTIFICATION", false) ?: false
                    val effectiveHeldCall = heldSession != null && heldSession?.state == Call.STATE_HOLDING && heldSession?.call?.parent == null && !isConference
                    val isMulti = isConference || effectiveHeldCall
                    val secName = if (isConference) confName2 else heldContactName
                    val secNumber = if (isConference) confNum2 else heldNumber
                    val secPhoto = if (isConference) confPhoto2 else heldPhotoUri

                    ExpressiveCallScreen(
                        call = call,
                        callState = callState,
                        contactName = contactName,
                        contactId = contactId,
                        phoneNumber = if (isConference && number.isEmpty()) {
                            if (confNum1.isNotEmpty() && confNum2.isNotEmpty()) "$confNum1 & $confNum2" else ""
                        } else number,
                        photoUri = photoUri,
                        audioState = audioState,
                        hasHeldCall = effectiveHeldCall,
                        heldCallName = heldContactName,
                        incomingCallSession = incomingSession,
                        incomingContactName = incomingContactName,
                        incomingPhoneNumber = incomingNumber,
                        incomingPhotoUri = incomingPhotoUri,
                        incomingSimSlot = incomingSimSlot,
                        contactsRepo = contactsRepo,
                        callLogRepo = callLogRepo,
                        prefs = prefs,
                        isPocketBlocked = { isPocketBlocked },
                        skipIncomingScreen = answeredFromNotification,
                        simSlot = simSlot,
                        showSimBadge = isDualSim,
                        secondContactName = secName,
                        secondPhoneNumber = secNumber,
                        secondPhotoUri = secPhoto,
                        isMultiCall = isMulti
                    )

                    if (callState == Call.STATE_SELECT_PHONE_ACCOUNT) {
                        val telecomManager = remember { this@CallActivity.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager }
                        val availableAccounts = remember(call) {
                            val fromIntent = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                call.details?.intentExtras?.getParcelableArrayList<PhoneAccountHandle>(Call.AVAILABLE_PHONE_ACCOUNTS)
                            } else null
                            fromIntent?.takeIf { it.isNotEmpty() }
                                ?: (try { telecomManager?.callCapablePhoneAccounts } catch (_: Throwable) { null })
                                ?: emptyList()
                        }

                        if (availableAccounts.size == 1) {
                            LaunchedEffect(call) {
                                try {
                                    call.phoneAccountSelected(availableAccounts[0], false)
                                } catch (_: Throwable) {}
                            }
                        } else {
                            com.modiprincekr.thedialer.view.components.SimPickerDialog(
                                title = "Call via",
                                availableAccounts = availableAccounts,
                                number = number,
                                contactName = contactName,
                                onDismissRequest = {
                                    try { call.disconnect() } catch (_: Throwable) {}
                                    finishAndRemoveTask()
                                },
                                onSimSelected = { handle ->
                                    try {
                                        call.phoneAccountSelected(handle, false)
                                    } catch (_: Throwable) {}
                                }
                            )
                        }
                    }

                    LaunchedEffect(session, audioState, settingsVersion) {
                        updateActivityProximityScreenOffGate()
                    }

                    if (isNearScreenOff.value) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            awaitPointerEvent()
                                        }
                                    }
                                }
                                .zIndex(999999f)
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        isInForeground.value = true
        updateActivityProximityScreenOffGate()
    }

    private fun showWhenLockedAndTurnScreenOn() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                android.view.WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        (getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager)?.requestDismissKeyguard(this, null)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (com.modiprincekr.thedialer.controller.util.HardwareButtonCallHandler.handleCallHardwareKey(this, prefs, event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (event != null && com.modiprincekr.thedialer.controller.util.HardwareButtonCallHandler.handleCallHardwareKey(this, prefs, event)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        super.onDestroy()
        releaseActivityProxWakeLock()
        sensorManager?.unregisterListener(proxSensorListener)
        keepAliveForRedial.value = false
        keepAliveForCallingCard.value = false
        if (isNearScreenOff.value) {
            isNearScreenOff.value = false
            window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
        }
        try {
            val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.mode = AudioManager.MODE_NORMAL
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am?.clearCommunicationDevice()
            }
        } catch (_: Throwable) {}
    }

    override fun onPause() {
        super.onPause()
        isInForeground.value = false
        releaseActivityProxWakeLock()
        if (isNearScreenOff.value) {
            isNearScreenOff.value = false
            window.attributes = window.attributes.apply { screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE }
        }
    }

    private var touchDownX = 0f
    private var touchDownY = 0f
    private var pendingTouchHapticFired = false
    private val touchSlop by lazy { android.view.ViewConfiguration.get(this).scaledTouchSlop }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
        if (ev != null) {
            val touchOnlyEnabled = prefs.getBoolean(PreferenceManager.KEY_HAPTIC_TOUCH_ONLY, false)
            val appHapticsEnabled = prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)

            if (appHapticsEnabled) {
                when (ev.actionMasked) {
                    android.view.MotionEvent.ACTION_DOWN -> {
                        touchDownX = ev.x
                        touchDownY = ev.y
                        pendingTouchHapticFired = false
                        if (touchOnlyEnabled) {
                            val strength = prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light"
                            val customIntensity = prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                            com.modiprincekr.thedialer.view.components.performAppHaptic(this, strength, customIntensity, fromDirectTouch = true)
                            pendingTouchHapticFired = true
                        }
                    }
                    android.view.MotionEvent.ACTION_MOVE -> {
                        val dx = ev.x - touchDownX
                        val dy = ev.y - touchDownY
                        if (dx * dx + dy * dy > touchSlop * touchSlop) {
                            pendingTouchHapticFired = true
                        }
                    }
                    android.view.MotionEvent.ACTION_UP -> {
                        if (!pendingTouchHapticFired) {
                            val dx = ev.x - touchDownX
                            val dy = ev.y - touchDownY
                            if (dx * dx + dy * dy <= touchSlop * touchSlop) {
                                val strength = prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light"
                                val customIntensity = prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                com.modiprincekr.thedialer.view.components.performAppHaptic(this, strength, customIntensity, fromDirectTouch = true)
                            }
                        }
                    }
                    android.view.MotionEvent.ACTION_CANCEL -> {
                        pendingTouchHapticFired = true
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }
}

private fun sanitizedPhoneForChatApps(number: String): String = number.filter { it.isDigit() || it == '+' }

private fun handleOngoingUiAfterAnswer(context: Context, prefs: PreferenceManager?) {
    val showOngoingUI = prefs?.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, true) ?: true
    val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    val isLocked = km?.isKeyguardLocked == true
    val showOnLock = prefs?.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, true) ?: true
    val act = context as? Activity
    val shouldShow = if (isLocked) showOnLock else showOngoingUI
    if (!shouldShow) {
        act?.let {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                it.setShowWhenLocked(false)
            }
            it.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
            it.finishAndRemoveTask()
        }
    } else if (!showOnLock) {
        act?.let {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                it.setShowWhenLocked(false)
            }
            it.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }
}

private fun openSmsApp(context: Context, number: String) {
    try {
        context.startActivity(
            Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$number")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {}
}

private fun openWhatsAppChat(context: Context, number: String) {
    val clean = sanitizedPhoneForChatApps(number)
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$clean")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$clean")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {}
    }
}

private fun openTelegramChat(context: Context, number: String) {
    val clean = sanitizedPhoneForChatApps(number)
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?phone=$clean")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/+$clean")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {}
    }
}

private fun openMessageApp(context: Context, number: String, appKey: String) {
    when (appKey) {
        "whatsapp" -> openWhatsAppChat(context, number)
        "telegram" -> openTelegramChat(context, number)
        else -> openSmsApp(context, number)
    }
}

private data class CallBackgroundConfig(
    val bgType: String = "none",
    val bgPath: String = "",
    val bgZoom: Float = 1f,
    val bgPanX: Float = 0f,
    val bgPanY: Float = 0f,
    val bgDim: Float = 0f,
    val bgBlur: Float = 0f,
    val bgVideoSpeed: Float = 1.0f,
    val bgFile: java.io.File? = null,
    val hasCustomBg: Boolean = false,
    val fontColorMode: String = "default",
    val customFontColorInt: Int = android.graphics.Color.WHITE,
    val fontShadow: Boolean = true,
    val fontSizeScale: Float = 1.0f,
    val showContactPfp: Boolean = true,
    val showPhoneNumber: Boolean = true,
    val elementsTheme: String = "auto",
    val pfpType: String = "none",
    val pfpPath: String = "",
    val pfpZoom: Float = 1f,
    val pfpPanX: Float = 0f,
    val pfpPanY: Float = 0f,
    val pfpDim: Float = 0f,
    val pfpBlur: Float = 0f,
    val pfpVideoSpeed: Float = 1.0f,
    val pfpFile: java.io.File? = null,
    val hasCustomPfp: Boolean = false,
    val pfpOverrideExisting: Boolean = true,
    val pfpExceptPfp: Boolean = true,
    val pfpShowForNoPfp: Boolean = true,
    val pfpSize: Float = 0.5f,
    val pfpShape: String = "circle"
)

@Composable
private fun CallAvatar(
    photoUri: String?,
    contactName: String,
    phoneNumber: String,
    config: CallBackgroundConfig,
    hasCustomBg: Boolean,
    controlBtnColor: Color,
    avatarSize: androidx.compose.ui.unit.Dp,
    iconSize: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    secondPhotoUri: String? = null,
    secondContactName: String? = null,
    secondPhoneNumber: String? = null,
    isMultiCall: Boolean = false,
    overlayContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { com.modiprincekr.thedialer.controller.util.PreferenceManager(context) }
    val animateShapeRotation = remember { prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE, true) }
    val contactInfoShape = remember { prefs.getPfpShapeForScreen("calling_ui") }
    val effectiveShapeKey = if (config.pfpShape != "circle" && config.pfpShape.isNotBlank()) config.pfpShape else contactInfoShape
    val isRegisteredExpressive = PfpShapeRegistry.isExpressive(effectiveShapeKey)
    val isExpressive = isMaterialExpressive() || isRegisteredExpressive
    val isCircle = effectiveShapeKey != "square" && !isRegisteredExpressive
    val avatarShape = when {
        isRegisteredExpressive -> PfpShapeRegistry.getShape(effectiveShapeKey)
        isExpressive && effectiveShapeKey == "circle" -> {
            val avatarShapeList = PetalMaterialShapes.avatarShapes
            val key = contactName.ifBlank { phoneNumber }.ifBlank { "unknown" }
            val idx = (kotlin.math.abs(key.hashCode())) % avatarShapeList.size
            avatarShapeList[idx].toShape()
        }
        isCircle -> CircleShape
        else -> RoundedCornerShape(if (config.pfpSize >= 0.95f) 0.dp else 14.dp)
    }
    val isNonCircular = isRegisteredExpressive || (isExpressive && avatarShape != CircleShape && effectiveShapeKey != "square")

    val firstDisplayName = remember(contactName, isMultiCall) {
        if (isMultiCall && contactName.contains(" & ")) contactName.substringBefore(" & ").trim() else contactName
    }
    val (callerAvatarBg, callerIconTint) = remember(firstDisplayName, phoneNumber) {
        val key = firstDisplayName.ifBlank { phoneNumber }.ifBlank { "unknown" }
        val base = com.modiprincekr.thedialer.view.components.avatarColors[
            kotlin.math.abs(key.hashCode()) % com.modiprincekr.thedialer.view.components.avatarColors.size
        ]
        base to Color.White
    }

    val hasRealPfp = !photoUri.isNullOrEmpty()
    val isContactSpecific = config.pfpPath.contains("contact_")
    val shouldUseCustomMedia = if (isContactSpecific) {
        config.hasCustomPfp && config.pfpFile != null
    } else if (hasRealPfp) {
        config.pfpOverrideExisting && !config.pfpExceptPfp && config.hasCustomPfp && config.pfpFile != null
    } else {
        config.pfpShowForNoPfp && config.hasCustomPfp && config.pfpFile != null
    }

    RotatingPfpShapeContainer(
        shapeKey = effectiveShapeKey,
        shape = avatarShape,
        animateRotation = animateShapeRotation && isNonCircular,
        modifier = modifier.size(avatarSize)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (hasCustomBg) Modifier.background(controlBtnColor)
                    else Modifier.background(
                        Brush.radialGradient(
                            listOf(
                                callerAvatarBg,
                                callerAvatarBg.copy(alpha = 0.85f)
                            )
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
        if (isMultiCall && (!secondPhoneNumber.isNullOrBlank() || !secondContactName.isNullOrBlank())) {
            Row(modifier = Modifier.fillMaxSize()) {
                // Left Half - Person 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clipToBounds(),
                    contentAlignment = Alignment.Center
                ) {
                    if (shouldUseCustomMedia && config.pfpFile != null) {
                        AsyncImage(
                            model = config.pfpFile,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (hasRealPfp) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (firstDisplayName.isNotBlank() && firstDisplayName != phoneNumber && !firstDisplayName.equals("Unknown", ignoreCase = true)) {
                        Text(
                            text = firstDisplayName.trim().take(1).uppercase(),
                            fontSize = (avatarSize.value * 0.35f).coerceIn(16f, 72f).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(iconSize * 0.75f)
                        )
                    }
                }

                // Middle Seam / Divider
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.65f))
                )

                // Right Half - Person 2
                val (caller2Bg, _) = remember(secondContactName, secondPhoneNumber) {
                    val key = secondContactName?.ifBlank { null } ?: secondPhoneNumber?.ifBlank { "unknown" } ?: "unknown"
                    val base = com.modiprincekr.thedialer.view.components.avatarColors[
                        kotlin.math.abs(key.hashCode()) % com.modiprincekr.thedialer.view.components.avatarColors.size
                    ]
                    base to Color.White
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(if (!secondPhotoUri.isNullOrEmpty()) Color.Transparent else caller2Bg)
                        .clipToBounds(),
                    contentAlignment = Alignment.Center
                ) {
                    if (!secondPhotoUri.isNullOrEmpty()) {
                        AsyncImage(
                            model = secondPhotoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (!secondContactName.isNullOrBlank() && secondContactName != secondPhoneNumber && !secondContactName.equals("Unknown", ignoreCase = true)) {
                        Text(
                            text = secondContactName.trim().take(1).uppercase(),
                            fontSize = (avatarSize.value * 0.35f).coerceIn(16f, 72f).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(iconSize * 0.75f)
                        )
                    }
                }
            }
        } else if (shouldUseCustomMedia && config.pfpFile != null) {
            if (config.pfpType == "video") {
                com.modiprincekr.thedialer.view.components.LoopingVideoPlayer(
                    videoFile = config.pfpFile,
                    videoSpeed = config.pfpVideoSpeed,
                    isCircular = isCircle,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = config.pfpZoom
                            scaleY = config.pfpZoom
                            translationX = config.pfpPanX * 0.35f
                            translationY = config.pfpPanY * 0.35f
                            clip = true
                            shape = avatarShape
                        }
                        .then(if (config.pfpBlur > 0f) Modifier.blur(config.pfpBlur.dp) else Modifier)
                )
            } else {
                AsyncImage(
                    model = config.pfpFile,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = config.pfpZoom
                            scaleY = config.pfpZoom
                            translationX = config.pfpPanX * 0.35f
                            translationY = config.pfpPanY * 0.35f
                        }
                        .then(if (config.pfpBlur > 0f) Modifier.blur(config.pfpBlur.dp) else Modifier)
                )
            }
            if (config.pfpDim > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = config.pfpDim))
                )
            }
        } else if (hasRealPfp) {
            AsyncImage(
                model = coil.request.ImageRequest.Builder(context)
                    .data(photoUri)
                    .crossfade(false)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = if (config.pfpOverrideExisting) config.pfpZoom else 1f
                        scaleY = if (config.pfpOverrideExisting) config.pfpZoom else 1f
                        translationX = if (config.pfpOverrideExisting) config.pfpPanX * 0.35f else 0f
                        translationY = if (config.pfpOverrideExisting) config.pfpPanY * 0.35f else 0f
                    }
                    .then(if (config.pfpOverrideExisting && config.pfpBlur > 0f) Modifier.blur(config.pfpBlur.dp) else Modifier),
                contentScale = ContentScale.Crop
            )
            if (config.pfpOverrideExisting && config.pfpDim > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = config.pfpDim))
                )
            }
        } else {
            // Default face vector icon when neither custom PFP nor contact photo exists
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.align(Alignment.Center).size(iconSize),
                tint = if (hasCustomBg) Color.White.copy(alpha = 0.85f) else callerIconTint
            )
        }

        if (overlayContent != null) {
            overlayContent()
        }
    }
    }
}

/**
 * High-resolution background rendering for Full Screen Calling Card.
 * Loads the highest available resolution image without thumbnail downsampling:
 * checks ContactMediaManager / contact_pfp/ first, and for system contacts uses
 * openContactPhotoInputStream(contentResolver, contactUri, true) (preferHighres = true)
 * decoded via Coil at full dimensions (Size.ORIGINAL, ContentScale.Crop).
 * Adds a subtle bottom-to-middle dark gradient scrim for text legibility.
 */
private fun isFullScreenCallingCardStyle(style: String?): Boolean = when (style?.lowercase()?.trim()) {
    PreferenceManager.ANSWER_STYLE_CALLING_CARD,
    "full_screen_card",
    "calling_card",
    "2" -> true
    else -> false
}

@Composable
private fun FullScreenCallingCardBackground(
    contactId: String?,
    phoneNumber: String,
    photoUri: String?,
    fallbackConfig: CallBackgroundConfig? = null,
    isDark: Boolean = true,
    driftX: Float = 0f,
    driftY: Float = 0f,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var contactPhotoBitmap by remember(contactId, phoneNumber, photoUri) { mutableStateOf<ImageBitmap?>(null) }
    var isPhotoLookupFinished by remember(contactId, phoneNumber, photoUri) { mutableStateOf(false) }

    LaunchedEffect(contactId, phoneNumber, photoUri) {
        isPhotoLookupFinished = false
        val loadedBitmap = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            fun decodeBitmapBytes(bytes: ByteArray?): ImageBitmap? {
                if (bytes == null || bytes.isEmpty()) return null
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    try {
                        val src = android.graphics.ImageDecoder.createSource(java.nio.ByteBuffer.wrap(bytes))
                        return android.graphics.ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                            decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                            val maxDim = maxOf(info.size.width, info.size.height)
                            var sample = 1
                            while (maxDim / sample > 2400) sample *= 2
                            if (sample > 1) decoder.setTargetSampleSize(sample)
                        }.asImageBitmap()
                    } catch (_: Exception) {}
                }
                return try {
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                    var sample = 1
                    while (maxDim / sample > 2400) sample *= 2
                    val opts = android.graphics.BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888
                    }
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
            }

            fun decodeUriStream(uri: android.net.Uri): ImageBitmap? {
                return try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        decodeBitmapBytes(stream.readBytes())
                    }
                } catch (_: Exception) {
                    null
                }
            }

            fun decodeFileBitmap(file: java.io.File): ImageBitmap? {
                if (!file.exists() || !file.isFile) return null
                return try {
                    file.inputStream().use { decodeBitmapBytes(it.readBytes()) }
                } catch (_: Exception) {
                    null
                }
            }

            val cleanPhone = phoneNumber.substringBefore(';').substringBefore('@').trim()
            val cleanId = contactId?.takeIf { it.isNotBlank() && it != "null" }

            // 1. Check ContactMediaManager / contact_pfp/ full-res local file first
            val mediaPath = com.modiprincekr.thedialer.controller.util.ContactMediaManager.getContactMedia(
                context,
                cleanId,
                cleanPhone
            )
            if (!mediaPath.isNullOrBlank()) {
                decodeFileBitmap(java.io.File(mediaPath))?.let { return@withContext it }
            }

            val pfpDir = java.io.File(context.filesDir, "contact_pfp")
            if (pfpDir.exists() && !cleanId.isNullOrBlank()) {
                val sanitized = cleanId.replace(Regex("[^a-zA-Z0-9_]"), "_")
                val localFile = pfpDir.listFiles { _, name ->
                    name.startsWith("${sanitized}_") || name.startsWith("${cleanId}_")
                }?.maxByOrNull { it.lastModified() }
                if (localFile != null) {
                    decodeFileBitmap(localFile)?.let { return@withContext it }
                }
            }

            if (!photoUri.isNullOrBlank() && (photoUri.startsWith("file://") || photoUri.startsWith("/"))) {
                val path = if (photoUri.startsWith("file://")) photoUri.removePrefix("file://") else photoUri
                decodeFileBitmap(java.io.File(path))?.let { return@withContext it }
            }

            // 2. Collect candidate contact IDs & photo URIs from passed args + ContactsContract.PhoneLookup
            val candidateContactIds = linkedSetOf<String>()
            val candidateLookupPairs = mutableListOf<Pair<Long, String?>>()
            val candidatePhotoUris = linkedSetOf<String>()

            if (!cleanId.isNullOrBlank()) candidateContactIds.add(cleanId)
            photoUri?.takeIf { it.isNotBlank() && it != "null" }?.let { candidatePhotoUris.add(it) }

            val queryNumbers = linkedSetOf<String>().apply {
                if (cleanPhone.isNotBlank()) add(cleanPhone)
                val digitsPlus = cleanPhone.filter { it.isDigit() || it == '+' }
                if (digitsPlus.isNotBlank()) add(digitsPlus)
            }

            for (qNum in queryNumbers) {
                try {
                    val lookupUri = android.net.Uri.withAppendedPath(
                        android.provider.ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
                        android.net.Uri.encode(qNum)
                    )
                    context.contentResolver.query(
                        lookupUri,
                        arrayOf(
                            android.provider.ContactsContract.PhoneLookup.CONTACT_ID,
                            android.provider.ContactsContract.PhoneLookup.LOOKUP_KEY,
                            android.provider.ContactsContract.PhoneLookup.PHOTO_URI,
                            android.provider.ContactsContract.PhoneLookup.PHOTO_THUMBNAIL_URI
                        ),
                        null, null, null
                    )?.use { c ->
                        while (c.moveToNext()) {
                            val cidLong = if (!c.isNull(0)) c.getLong(0) else 0L
                            val lKey = if (!c.isNull(1)) c.getString(1) else null
                            val pUri = if (!c.isNull(2)) c.getString(2) else null
                            val tUri = if (!c.isNull(3)) c.getString(3) else null
                            if (cidLong > 0L) {
                                candidateContactIds.add(cidLong.toString())
                                candidateLookupPairs.add(cidLong to lKey)
                            }
                            if (!pUri.isNullOrBlank()) candidatePhotoUris.add(pUri)
                            if (!tUri.isNullOrBlank()) candidatePhotoUris.add(tUri)
                        }
                    }
                } catch (_: Exception) {}
            }

            // 3. Try full-res DISPLAY_PHOTO and fallback contact photo stream for every candidate contact URI
            val candidateContactUris = linkedSetOf<android.net.Uri>()
            for ((cidLong, lKey) in candidateLookupPairs) {
                candidateContactUris.add(
                    android.content.ContentUris.withAppendedId(android.provider.ContactsContract.Contacts.CONTENT_URI, cidLong)
                )
                if (!lKey.isNullOrBlank()) {
                    candidateContactUris.add(
                        android.provider.ContactsContract.Contacts.getLookupUri(cidLong, lKey)
                    )
                }
            }
            for (cid in candidateContactIds) {
                val idLong = cid.toLongOrNull()
                if (idLong != null) {
                    candidateContactUris.add(
                        android.content.ContentUris.withAppendedId(android.provider.ContactsContract.Contacts.CONTENT_URI, idLong)
                    )
                } else {
                    candidateContactUris.add(
                        android.net.Uri.withAppendedPath(android.provider.ContactsContract.Contacts.CONTENT_URI, cid)
                    )
                }
            }

            for (baseContactUri in candidateContactUris) {
                try {
                    android.provider.ContactsContract.Contacts.openContactPhotoInputStream(
                        context.contentResolver,
                        baseContactUri,
                        true
                    )?.use { stream ->
                        decodeBitmapBytes(stream.readBytes())?.let { return@withContext it }
                    }
                } catch (_: Exception) {}
                try {
                    android.provider.ContactsContract.Contacts.openContactPhotoInputStream(
                        context.contentResolver,
                        baseContactUri,
                        false
                    )?.use { stream ->
                        decodeBitmapBytes(stream.readBytes())?.let { return@withContext it }
                    }
                } catch (_: Exception) {}
            }

            // 4. Fallback: try opening any resolved PHOTO_URI / PHOTO_THUMBNAIL_URI directly
            for (uriStr in candidatePhotoUris) {
                try {
                    decodeUriStream(android.net.Uri.parse(uriStr))?.let { return@withContext it }
                } catch (_: Exception) {}
            }

            null
        }
        contactPhotoBitmap = loadedBitmap
        isPhotoLookupFinished = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        val loadedPhoto = contactPhotoBitmap
        if (loadedPhoto != null) {
            // Render contact's full-screen HD photo as the primary topmost background layer
            Image(
                bitmap = loadedPhoto,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                modifier = Modifier.fillMaxSize()
            )
        } else if (isPhotoLookupFinished && fallbackConfig != null && fallbackConfig.hasCustomBg && fallbackConfig.bgFile != null) {
            // Fall back to custom call wallpaper/GIF/video only if contact has no photo
            CallBackgroundLayer(
                config = fallbackConfig,
                photoUri = photoUri,
                isDark = isDark,
                driftX = driftX,
                driftY = driftY,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF283245),
                                Color(0xFF141924),
                                Color(0xFF0A0D14)
                            )
                        )
                    )
            )
        }

        // Subtle top scrim for status bar and top glass pills
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.55f),
                            Color.Black.copy(alpha = 0.20f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Subtle bottom-to-middle dark gradient scrim so white text and glass pills remain legible on bright photos
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.20f),
                            Color.Black.copy(alpha = 0.65f),
                            Color.Black.copy(alpha = 0.90f)
                        ),
                        startY = 200f
                    )
                )
        )
    }
}

/**
 * Dual horizontal swipe tracks for Full Screen Calling Card:
 * - Upper-left track: White circular Answer button (Icons.Rounded.Call, green tint) with 3 progressive green dots
 * - Lower-right track: Red circular Decline button (Icons.Rounded.CallEnd, white icon) with 3 progressive red dots
 */
@Composable
private fun FullScreenCallingCardSwipeControls(
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val trackWidthDp = 240.dp
    val trackHeightDp = 64.dp
    val buttonSizeDp = 56.dp
    val buttonPaddingDp = 4.dp

    val maxAnswerDragPx = with(density) { (trackWidthDp - buttonSizeDp - buttonPaddingDp * 2).toPx() }
    val maxDeclineDragPx = with(density) { (trackWidthDp - buttonSizeDp - buttonPaddingDp * 2).toPx() }

    val answerOffsetX = remember { Animatable(0f) }
    val declineOffsetX = remember { Animatable(0f) }

    val dotTransition = rememberInfiniteTransition(label = "callingCardDots")
    val dotStep by dotTransition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dotStep"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Upper-left track: White circular Answer button with 3 progressive green indicator dots to its right
        Box(
            modifier = Modifier
                .width(trackWidthDp)
                .height(trackHeightDp)
                .align(Alignment.Start)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                .then(
                    Modifier.pointerInput(maxAnswerDragPx) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (answerOffsetX.value >= maxAnswerDragPx * 0.65f) {
                                        answerOffsetX.animateTo(maxAnswerDragPx, tween(150))
                                        onAnswer()
                                    } else {
                                        answerOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch { answerOffsetX.animateTo(0f) }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val target = (answerOffsetX.value + dragAmount).coerceIn(0f, maxAnswerDragPx)
                                coroutineScope.launch { answerOffsetX.snapTo(target) }
                            }
                        )
                    }
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            // 3 Progressive green indicator dots to the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = buttonSizeDp + 16.dp, end = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val dotColor = Color(0xFF4CAF50)
                for (i in 0..2) {
                    val active = (dotStep.toInt() == i)
                    Box(
                        modifier = Modifier
                            .size(if (active) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(dotColor.copy(alpha = if (active) 1f else 0.45f))
                    )
                }
            }

            // Draggable White circular Answer button
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(start = buttonPaddingDp)
                    .offset { androidx.compose.ui.unit.IntOffset(answerOffsetX.value.toInt(), 0) }
                    .size(buttonSizeDp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Swipe right to answer",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Lower-right track: Red circular Decline button with 3 progressive red indicator dots to its left
        Box(
            modifier = Modifier
                .width(trackWidthDp)
                .height(trackHeightDp)
                .align(Alignment.End)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.18f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                .then(
                    Modifier.pointerInput(maxDeclineDragPx) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (declineOffsetX.value <= -maxDeclineDragPx * 0.65f) {
                                        declineOffsetX.animateTo(-maxDeclineDragPx, tween(150))
                                        onDecline()
                                    } else {
                                        declineOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch { declineOffsetX.animateTo(0f) }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val target = (declineOffsetX.value + dragAmount).coerceIn(-maxDeclineDragPx, 0f)
                                coroutineScope.launch { declineOffsetX.snapTo(target) }
                            }
                        )
                    }
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            // 3 Progressive red indicator dots to the left
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = buttonSizeDp + 16.dp, start = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                val dotColor = Color(0xFFE53935)
                for (i in 2 downTo 0) {
                    val active = (dotStep.toInt() == (2 - i))
                    Box(
                        modifier = Modifier
                            .size(if (active) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(dotColor.copy(alpha = if (active) 1f else 0.45f))
                    )
                }
            }

            // Draggable Red circular Decline button
            Surface(
                shape = CircleShape,
                color = Color(0xFFD32F2F),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(end = buttonPaddingDp)
                    .offset { androidx.compose.ui.unit.IntOffset(declineOffsetX.value.toInt(), 0) }
                    .size(buttonSizeDp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "Swipe left to decline",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

/**
 * Exact Full Screen Calling Card Layout matching One UI / Google Calling Card:
 * - Left-aligned caller info block in lower-middle area:
 *   - Caller Name (large serif display, ~36sp)
 *   - Phone Number (white, ~16sp, semi-bold)
 *   - Ringing... <SIM Carrier Name> (white 85% alpha, ~14sp)
 * - Action Pills: Message and Mute frosted glassmorphic pills
 * - Dual horizontal swipe tracks at bottom section
 */
@Composable
private fun FullScreenCallingCardOverlay(
    contactName: String,
    phoneNumber: String,
    carrierName: String,
    isMuted: Boolean,
    onMuteToggle: () -> Unit,
    onMessage: () -> Unit,
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.weight(1f))

        // ── Caller Info Block (Left-aligned in lower-middle area) ──
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
        ) {
            Text(
                text = contactName.ifEmpty { "Unknown" },
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.85f),
                        blurRadius = 12f,
                        offset = androidx.compose.ui.geometry.Offset(0f, 2f)
                    )
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (phoneNumber.isNotBlank()) {
                Text(
                    text = phoneNumber,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.85f),
                            blurRadius = 8f,
                            offset = androidx.compose.ui.geometry.Offset(0f, 1f)
                        )
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Text(
                text = "Ringing... $carrierName",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = Color.Black.copy(alpha = 0.85f),
                        blurRadius = 8f,
                        offset = androidx.compose.ui.geometry.Offset(0f, 1f)
                    )
                ),
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(14.dp))

            // ── Action Pills (Below caller info, left-aligned row) ──
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Message Pill
                Surface(
                    onClick = onMessage,
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.32f)),
                    modifier = Modifier.height(38.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.ChatBubble,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Message",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }

                // Mute Pill
                Surface(
                    onClick = onMuteToggle,
                    shape = RoundedCornerShape(50),
                    color = if (isMuted) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.22f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color.White.copy(alpha = if (isMuted) 0.70f else 0.32f)
                    ),
                    modifier = Modifier.height(38.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isMuted) "Unmute" else "Mute",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }
        }

        // ── Dual Horizontal Swipe Controls (Bottom section) ──
        FullScreenCallingCardSwipeControls(
            onAnswer = onAnswer,
            onDecline = onDecline
        )
    }
}

@Composable
private fun CallBackgroundLayer(
    config: CallBackgroundConfig,
    photoUri: String?,
    isDark: Boolean,
    driftX: Float,
    driftY: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (config.hasCustomBg && config.bgFile != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (config.bgType == "video") {
                    com.modiprincekr.thedialer.view.components.LoopingVideoPlayer(
                        videoFile = config.bgFile,
                        videoSpeed = config.bgVideoSpeed,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = config.bgZoom
                                scaleY = config.bgZoom
                                translationX = config.bgPanX
                                translationY = config.bgPanY
                            }
                            .then(if (config.bgBlur > 0f) Modifier.blur(config.bgBlur.dp) else Modifier)
                    )
                } else {
                    AsyncImage(
                        model = config.bgFile,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = config.bgZoom
                                scaleY = config.bgZoom
                                translationX = config.bgPanX
                                translationY = config.bgPanY
                            }
                            .then(if (config.bgBlur > 0f) Modifier.blur(config.bgBlur.dp) else Modifier)
                    )
                }

                if (config.bgDim > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = config.bgDim))
                    )
                }
            }
        } else {
            // Blurred background photo (Default)
            if (!photoUri.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            translationX = driftX
                            translationY = driftY
                            scaleX = 1.4f
                            scaleY = 1.4f
                        }
                ) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(80.dp)
                            .alpha(if (isDark) 0.35f else 0.2f),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }

        // Top contrast gradient scrim for maximum text & detail legibility on custom backgrounds
        if (config.hasCustomBg) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.60f),
                                Color.Black.copy(alpha = 0.30f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveCallScreen(
    call: Call,
    callState: Int,
    contactName: String,
    contactId: String? = null,
    phoneNumber: String = "",
    photoUri: String?,
    audioState: CallAudioState?,
    hasHeldCall: Boolean = false,
    heldCallName: String = "",
    incomingCallSession: CallSession? = null,
    incomingContactName: String = "",
    incomingPhoneNumber: String = "",
    incomingPhotoUri: String? = null,
    incomingSimSlot: Int = -1,
    contactsRepo: IContactsRepository? = null,
    callLogRepo: ICallLogRepository? = null,
    prefs: PreferenceManager? = null,
    isPocketBlocked: () -> Boolean = { false },
    skipIncomingScreen: Boolean = false,
    simSlot: Int = -1,
    showSimBadge: Boolean = false,
    secondContactName: String? = null,
    secondPhoneNumber: String? = null,
    secondPhotoUri: String? = null,
    isMultiCall: Boolean = false
) {
    val context = LocalView.current.context
    val ctx = context
    val isMultiCallDisplay = isMultiCall || (hasHeldCall && heldCallName.isNotBlank())
    val effectiveSecondName = secondContactName ?: if (hasHeldCall) heldCallName else null
    val effectiveSecondNumber = secondPhoneNumber ?: ""
    val effectiveSecondPhoto = secondPhotoUri
    var showCallingCardPopup by remember { mutableStateOf(false) }
    var callingCardDismissCallback by remember { mutableStateOf<(() -> Unit)?>(null) }
    var callingCardBackHandler by remember { mutableStateOf<(() -> Boolean)?>(null) }
    var showMessageAppPicker by remember { mutableStateOf(false) }
    val onMessageButtonClick: () -> Unit = {
        com.modiprincekr.thedialer.controller.util.silenceRingingCall(context)
        val pref = prefs?.getString(PreferenceManager.KEY_DEFAULT_MESSAGE_APP, "calling_card") ?: "calling_card"
        when (pref) {
            "calling_card" -> {
                CallActivity.keepAliveForCallingCard.value = true
                showCallingCardPopup = true
            }
            "ask" -> {
                showMessageAppPicker = true
            }
            else -> {
                try { call.disconnect() } catch (_: Exception) {}
                openMessageApp(context, phoneNumber, pref)
            }
        }
    }
    var localAudioRoute by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(audioState?.route) {
        if (audioState?.route == localAudioRoute) {
            localAudioRoute = null
        }
    }
    val effectiveAudioRoute = localAudioRoute ?: (audioState?.route ?: CallAudioState.ROUTE_EARPIECE)
    val isMuted = audioState?.isMuted ?: false
    val isSpeakerOn = effectiveAudioRoute == CallAudioState.ROUTE_SPEAKER
    val isBluetoothActive = effectiveAudioRoute == CallAudioState.ROUTE_BLUETOOTH
    val isAutoRedialActive by CallService.isAutoRedialActive.collectAsState()

    // External audio device availability detection (Bluetooth + Wired Headset)
    var isBluetoothConnected by remember { mutableStateOf(false) }
    var isWiredHeadsetConnected by remember { mutableStateOf(false) }
    var showAudioSwitcherPopup by remember { mutableStateOf(false) }
    var showMicSwitcherPopup by remember { mutableStateOf(false) }
    var selectedMicRoute by remember {
        mutableStateOf(prefs?.getString(PreferenceManager.KEY_LAST_USED_MIC_ROUTE, PreferenceManager.MIC_ROUTE_EXTERNAL) ?: PreferenceManager.MIC_ROUTE_EXTERNAL)
    }

    DisposableEffect(context) {
        val btAdapter = BluetoothAdapter.getDefaultAdapter()
        fun checkBtConnected(): Boolean {
            val supportedMask = audioState?.supportedRouteMask ?: 0
            return (supportedMask and CallAudioState.ROUTE_BLUETOOTH) != 0
        }
        fun checkWiredConnected(): Boolean {
            val supportedMask = audioState?.supportedRouteMask ?: 0
            return (supportedMask and CallAudioState.ROUTE_WIRED_HEADSET) != 0
        }
        isBluetoothConnected = checkBtConnected()
        isWiredHeadsetConnected = checkWiredConnected()

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: android.content.Context, intent: Intent) {
                when (intent.action) {
                    BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED -> {
                        val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, BluetoothProfile.STATE_DISCONNECTED)
                        val connected = state == BluetoothProfile.STATE_CONNECTED
                        isBluetoothConnected = connected
                        if (connected) {
                            selectedMicRoute = PreferenceManager.MIC_ROUTE_EXTERNAL
                            CallService.setMicrophoneInputSource(ctx, InputSource.EXTERNAL)
                        }
                    }
                    BluetoothAdapter.ACTION_STATE_CHANGED -> {
                        val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.STATE_OFF)
                        if (state == BluetoothAdapter.STATE_OFF) isBluetoothConnected = false
                    }
                    Intent.ACTION_HEADSET_PLUG -> {
                        val state = intent.getIntExtra("state", 0)
                        isWiredHeadsetConnected = state == 1
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(Intent.ACTION_HEADSET_PLUG)
        }
        context.registerReceiver(receiver, filter)
        onDispose { context.unregisterReceiver(receiver) }
    }

    // Also update external connected from audioState changes
    LaunchedEffect(audioState) {
        val supportedMask = audioState?.supportedRouteMask ?: 0
        if ((supportedMask and CallAudioState.ROUTE_BLUETOOTH) != 0) {
            if (!isBluetoothConnected) {
                selectedMicRoute = PreferenceManager.MIC_ROUTE_EXTERNAL
                CallService.setMicrophoneInputSource(context, InputSource.EXTERNAL)
            }
            isBluetoothConnected = true
        }
        if ((supportedMask and CallAudioState.ROUTE_WIRED_HEADSET) != 0) {
            isWiredHeadsetConnected = true
        }
    }

    val isExternalConnected = isBluetoothConnected || isWiredHeadsetConnected ||
        ((audioState?.supportedRouteMask ?: 0) and (CallAudioState.ROUTE_BLUETOOTH or CallAudioState.ROUTE_WIRED_HEADSET)) != 0
    // When answered from notification, skip the incoming screen by treating
    // a brief STATE_RINGING flash as already-active for UI purposes
    val effectiveCallState = if (skipIncomingScreen && callState == Call.STATE_RINGING) Call.STATE_ACTIVE else callState
    var localHoldState by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(callState) {
        if (callState == Call.STATE_HOLDING && localHoldState == true) {
            localHoldState = null
        } else if (callState == Call.STATE_ACTIVE && localHoldState == false) {
            localHoldState = null
        }
    }
    val isOnHold = localHoldState ?: (callState == Call.STATE_HOLDING)
    // Manual state for the optional "Record" Feature Button — toggles the bundled call
    // recorder's foreground service on/off for this call. Purely a manual trigger; the
    // recorder's own auto-record setting (Settings → Call Recording) is unaffected.
    var isManuallyRecording by remember { mutableStateOf(false) }
    val isRecordingServiceActive by com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isCurrentlyRecordingFlow().collectAsState()
    var showNoteWindow by remember { mutableStateOf(false) }

    // ── Call-lock biometric ────────────────────────────────────────────────
    val callLockEnabled = remember {
        prefs?.shouldGateCallWithBiometric(phoneNumber) == true
    }
    var callBiometricUnlocked by remember { mutableStateOf(!callLockEnabled || skipIncomingScreen) }
    var showCallBiometricUnlock by remember { mutableStateOf(false) }
    var biometricGatesScreen by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Gate the incoming call screen behind biometric when call arrives ringing
    LaunchedEffect(callState) {
        if (callLockEnabled && !callBiometricUnlocked && !showCallBiometricUnlock) {
            if (callState == Call.STATE_RINGING) {
                biometricGatesScreen = true
                showCallBiometricUnlock = true
            }
        }
    }

    // ── Auto-redial state ────────────────────────────────────────────────────
    val autoRedialEnabled = remember { prefs?.getBoolean(PreferenceManager.KEY_AUTO_REDIAL_ENABLED, false) == true }
    var showRedialDialog by remember { mutableStateOf(false) }
    var redialReason by remember { mutableStateOf("") }
    var wasOutgoingCall by remember { mutableStateOf(false) }
    // Tracks whether the call ever reached STATE_ACTIVE (i.e. actually connected).
    // Auto-redial should only be offered for calls that never connected — not for
    // a completed call that the other party simply hung up on afterwards.
    var callWasConnected by remember { mutableStateOf(false) }
    var redialCountSelected by remember { mutableIntStateOf(3) }
    var redialJobActive by remember { mutableStateOf(false) }
    var redialRemaining by remember { mutableIntStateOf(0) }
    var redialCountdown by remember { mutableIntStateOf(0) }
    val redialScope = rememberCoroutineScope()

    // Track if this was an outgoing call (dialing state)
    // Using a single LaunchedEffect to avoid race between the two callState effects
    LaunchedEffect(callState) {
        if (callState == Call.STATE_DIALING || callState == Call.STATE_CONNECTING) {
            wasOutgoingCall = true
        } else if (callState == Call.STATE_ACTIVE) {
            callWasConnected = true
        } else if (callState == Call.STATE_DISCONNECTED && !isAutoRedialActive && !CallService.suppressPostCallPopup && autoRedialEnabled && wasOutgoingCall &&
                   !callWasConnected && !redialJobActive) {
            val dc = call.details?.disconnectCause?.code ?: DisconnectCause.UNKNOWN
            // REJECTED=5, BUSY=4, REMOTE=2 (unanswered/remote end), MISSED=7
            // Only offered when the call never connected in the first place.
            val shouldOffer = dc == DisconnectCause.REJECTED || dc == DisconnectCause.BUSY ||
                              dc == DisconnectCause.REMOTE   || dc == DisconnectCause.MISSED ||
                              dc == DisconnectCause.ERROR    || dc == DisconnectCause.UNKNOWN
            if (shouldOffer) {
                redialReason = when (dc) {
                    DisconnectCause.REJECTED -> "Call was rejected"
                    DisconnectCause.BUSY     -> "Line was busy"
                    DisconnectCause.REMOTE,
                    DisconnectCause.MISSED   -> "Call was not answered"
                    DisconnectCause.ERROR    -> "Call failed"
                    else                     -> "Call ended"
                }
                // Signal the activity to stay alive until the dialog is resolved
                CallActivity.keepAliveForRedial.value = true
                showRedialDialog = true
            }
        }
    }


    var showMergeConfirm by remember { mutableStateOf(false) }
    var showAddPersonSheet by remember { mutableStateOf(false) }
    var showDialpad by remember { mutableStateOf(false) }
    var dtmfInput by remember { mutableStateOf("") }

    val isConference = (call.details?.hasProperty(Call.Details.PROPERTY_CONFERENCE) == true) || call.children.isNotEmpty()

    // Merge is only available when a held call exists AND current call is active AND neither is already merged
    val canShowMerge = hasHeldCall && callState == Call.STATE_ACTIVE && !isConference

    // Auto-dismiss merge confirm dialog if the held call disappears (held party hung up) or calls are merged
    LaunchedEffect(hasHeldCall, isConference) {
        if (!hasHeldCall || isConference) {
            showMergeConfirm = false
            showAddPersonSheet = false
        }
    }

    var callDuration by remember { mutableLongStateOf(0L) }
    val systemDarkTheme = isSystemInDarkTheme()
    // Respect the user's explicit Light/Dark theme choice (Settings → Interface), not just the
    // system's current mode, so the swipe pill's icon/handle always matches how the app actually
    // looks — otherwise on a device in light mode with the app forced to Dark (or vice versa) the
    // handle icon renders with the wrong, mismatched tint.
    val isDark = when (prefs?.getString(PreferenceManager.KEY_THEME_MODE, "auto")) {
        "light", "white" -> false
        "dark", "black" -> true
        else -> systemDarkTheme
    }

    // Hangup button width from prefs (0.1f .. 1.0f)
    val settingsVersion by (prefs?.settingsChanged ?: kotlinx.coroutines.flow.MutableStateFlow(0)).collectAsState()
    val hangupWidthFraction = remember(settingsVersion) {
        prefs?.getFloat(PreferenceManager.KEY_HANGUP_WIDTH, 0.5f) ?: 0.5f
    }
    // Feature Buttons order/visibility from Settings → Appearance → Caller UI
    val activeButtonIds = remember(settingsVersion) {
        prefs?.let { CallButtonPrefs.getActiveActionIds(it) } ?: listOf(
            CallButtonPrefs.ID_HOLD, CallButtonPrefs.ID_ADD, CallButtonPrefs.ID_DIALPAD,
            CallButtonPrefs.ID_NOTE, CallButtonPrefs.ID_MUTE, CallButtonPrefs.ID_SPEAKER,
            CallButtonPrefs.ID_RECORD,
            CallButtonPrefs.ID_WHATSAPP_VIDEO
        )
    }
    // Legacy standalone Bluetooth button is removed in favor of the newer expandable audio button (ID_SPEAKER).
    // Auto Redial is removed from the active call grid in favor of Record; Record & WhatsApp Video are persistently visible.
    val displayedButtonIds = remember(activeButtonIds) {
        var base = activeButtonIds.filter { it != CallButtonPrefs.ID_BLUETOOTH && it != CallButtonPrefs.ID_AUTO_REDIAL }
        if (CallButtonPrefs.ID_RECORD !in base) {
            val spkIdx = base.indexOf(CallButtonPrefs.ID_SPEAKER)
            if (spkIdx != -1) {
                base = base.toMutableList().apply { add(spkIdx + 1, CallButtonPrefs.ID_RECORD) }
            } else {
                base = base + CallButtonPrefs.ID_RECORD
            }
        }
        if (CallButtonPrefs.ID_WHATSAPP_VIDEO !in base) {
            val recIdx = base.indexOf(CallButtonPrefs.ID_RECORD)
            if (recIdx != -1) {
                base = base.toMutableList().apply { add(recIdx + 1, CallButtonPrefs.ID_WHATSAPP_VIDEO) }
            } else {
                base = base + CallButtonPrefs.ID_WHATSAPP_VIDEO
            }
        }
        base
    }
    // Freeform layout — when enabled in Settings → Appearance → Caller UI, buttons are rendered
    // at the exact custom positions configured there instead of the fixed 3-per-row grid. The
    // real call screen only *renders* this saved layout; dragging/editing happens in Settings.
    val freeformEnabled = remember(settingsVersion) {
        prefs?.let { CallButtonPrefs.isFreeformEnabled(it) } ?: false
    }
    val freeformPositions = remember(settingsVersion) {
        prefs?.let { CallButtonPrefs.getFreeformPositions(it) } ?: emptyMap()
    }
    // Show Names / Element Size — configured in Settings → Appearance → Caller UI, applied to
    // every Feature Button (and Hang Up, in Freeform mode) via CompositionLocalProvider below.
    val showElementNames = remember(settingsVersion) {
        prefs?.let { CallButtonPrefs.isShowNamesEnabled(it) } ?: true
    }
    val elementSizeScale = remember(settingsVersion) {
        prefs?.let { CallButtonPrefs.getElementSize(it) } ?: CallButtonPrefs.ELEMENT_SIZE_DEFAULT
    }
    val ongoingContainerHeight = remember(settingsVersion) {
        prefs?.let { CallButtonPrefs.getContainerHeight(it) } ?: CallButtonPrefs.CONTAINER_HEIGHT_DEFAULT
    }
    var showMoreMenu by remember { mutableStateOf(false) }
    var noteText by remember { mutableStateOf("") }

    LaunchedEffect(phoneNumber) {
        if (phoneNumber.isNotEmpty() && noteText.isBlank()) {
            val existing = NoteManager.readNoteByPhone(context, phoneNumber)
            if (existing.isNotBlank()) noteText = existing
        }
    }

    LaunchedEffect(contactName) {
        if (phoneNumber.isNotEmpty() && noteText.isBlank()) {
            val existing = NoteManager.readNote(context, contactName, phoneNumber)
            if (existing.isNotBlank()) noteText = existing
        }
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(noteText) {
        if (phoneNumber.isNotEmpty() && noteText.isNotBlank()) {
            NoteManager.writeNote(context, contactName, phoneNumber, noteText)
        }
    }

    LaunchedEffect(callState) {
        if ((callState == Call.STATE_DISCONNECTED || callState == Call.STATE_DISCONNECTING) && noteText.isNotBlank() && phoneNumber.isNotEmpty()) {
            NoteManager.writeNote(context, contactName, phoneNumber, noteText)
        }
    }

    var isDisconnecting by remember { mutableStateOf(false) }
    // Settings → Appearance → Visual Effects → "Hangup Animation". When off, the call screen
    // closes immediately; when on, it exits with a smooth slide down window transition.
    val hangupAnimationEnabled = remember(settingsVersion) {
        if (prefs?.getBoolean(PreferenceManager.KEY_HANGUP_ANIMATION, true) == false) {
            prefs.setBoolean(PreferenceManager.KEY_HANGUP_ANIMATION, true)
        }
        true
    }

    var wasRinging by remember { mutableStateOf(callState == Call.STATE_RINGING && !skipIncomingScreen) }
    var screenEntered by remember { mutableStateOf(true) }

    // Smooth answer transition: when ringing → active, gently scale + fade the UI in.
    var callAnswered by remember { mutableStateOf(skipIncomingScreen || (callState == Call.STATE_ACTIVE && !wasRinging)) }
    LaunchedEffect(callState) {
        if (callState == Call.STATE_ACTIVE) {
            callAnswered = true
        }
        if (callState == Call.STATE_RINGING && !skipIncomingScreen) {
            wasRinging = true
        }
        if (callState == Call.STATE_DISCONNECTED || callState == Call.STATE_DISCONNECTING) isDisconnecting = true
        if (callState == Call.STATE_ACTIVE && wasRinging) {
            handleOngoingUiAfterAnswer(context, prefs)
        }
    }

    val isCallEnded = callState == Call.STATE_DISCONNECTED || callState == Call.STATE_DISCONNECTING || (call.state == Call.STATE_DISCONNECTED)
    val isIncomingMode = (callState == Call.STATE_RINGING || (wasRinging && !callAnswered)) && !skipIncomingScreen

    val answerProgress by animateFloatAsState(
        targetValue = if (wasRinging && !callAnswered) 0f else 1f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "answerProgress"
    )
    val acceptScale = if (wasRinging && callAnswered) lerp(0.97f, 1f, answerProgress) else 1f
    val acceptAlpha = if (wasRinging && callAnswered) lerp(0.88f, 1f, answerProgress) else 1f

    LaunchedEffect(Unit) {
        while (true) {
            val connectTime = call.details?.connectTimeMillis ?: 0L
            callDuration = if (connectTime > 0L) (System.currentTimeMillis() - connectTime) / 1000L else 0L
            delay(500)
        }
    }

    val initialResolved = remember(phoneNumber, contactsRepo) {
        if (phoneNumber.isNotEmpty() && contactsRepo != null) {
            try { contactsRepo.getContactByNumber(phoneNumber) } catch (_: Exception) { null }
        } else null
    }
    var resolvedContactId by remember(contactId, phoneNumber) { mutableStateOf(contactId ?: initialResolved?.id) }
    var resolvedContact by remember(phoneNumber) { mutableStateOf<Contact?>(initialResolved) }

    LaunchedEffect(phoneNumber, contactsRepo) {
        if (phoneNumber.isNotEmpty() && contactsRepo != null) {
            val c = contactsRepo.getContactByNumber(phoneNumber)
            resolvedContact = c
            if (c?.id != null) {
                resolvedContactId = c.id
            }
        }
    }

    // Prioritize contact-specific calling background if configured
    val getCustomPrefixFor = { targetPrefix: String ->
        if (prefs == null) null
        else {
            val cleanNum = phoneNumber.trim().replace(" ", "").replace("-", "").replace("(", "").replace(")", "")
            val digitsOnly = cleanNum.filter { it.isDigit() }
            val last10 = if (digitsOnly.length >= 10) digitsOnly.takeLast(10) else ""
            val last7 = if (digitsOnly.length >= 7) digitsOnly.takeLast(7) else ""

            val candidates = mutableSetOf<String>()
            contactId?.let { if (it.isNotBlank()) candidates.add(it) }
            resolvedContactId?.let { if (it.isNotBlank()) candidates.add(it) }
            resolvedContact?.id?.let { if (it.isNotBlank()) candidates.add(it) }
            resolvedContact?.phoneNumbers?.forEach { pn ->
                val pNum = pn.trim()
                if (pNum.isNotBlank()) {
                    candidates.add(pNum)
                    val cDigits = pNum.filter { it.isDigit() }
                    if (cDigits.isNotBlank()) candidates.add(cDigits)
                    if (cDigits.length >= 10) candidates.add(cDigits.takeLast(10))
                    if (cDigits.length >= 7) candidates.add(cDigits.takeLast(7))
                }
            }
            if (phoneNumber.isNotBlank()) candidates.add(phoneNumber.trim())
            if (cleanNum.isNotBlank()) candidates.add(cleanNum)
            if (digitsOnly.isNotBlank()) candidates.add(digitsOnly)
            if (last10.isNotBlank()) candidates.add(last10)
            if (last7.isNotBlank()) candidates.add(last7)
            if (contactName.isNotBlank() && contactName != "Unknown" && contactName != phoneNumber) {
                candidates.add(contactName.trim())
            }

            var foundPrefix: String? = null
            for (cand in candidates) {
                val bgKey = "contact_${cand}_${targetPrefix}_bg_type"
                val pfpKey = "contact_${cand}_${targetPrefix}_custom_pfp_type"
                val bgType = prefs.getString(bgKey, null)
                val pfpType = prefs.getString(pfpKey, null)
                val hasBgOverride = !bgType.isNullOrEmpty() && bgType != "none"
                val hasPfpOverride = !pfpType.isNullOrEmpty() && pfpType != "none"
                if (hasBgOverride || hasPfpOverride) {
                    foundPrefix = "contact_${cand}_$targetPrefix"
                    break
                }
            }
            foundPrefix
        }
    }

    val incomingPrefix = remember(settingsVersion, phoneNumber, contactName, contactId, resolvedContactId, resolvedContact) {
        getCustomPrefixFor("incoming") ?: "incoming"
    }
    val ongoingPrefix = remember(settingsVersion, phoneNumber, contactName, contactId, resolvedContactId, resolvedContact) {
        getCustomPrefixFor("ongoing") ?: "ongoing"
    }

    fun loadBgConfig(prefix: String, isForIncoming: Boolean): CallBackgroundConfig {
        val defaultType = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_BG_TYPE, "none") else prefs?.getString(PreferenceManager.KEY_ONGOING_BG_TYPE, "none")
        val defaultPath = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_BG_PATH, "") else prefs?.getString(PreferenceManager.KEY_ONGOING_BG_PATH, "")
        val defaultZoom = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_BG_ZOOM, 1f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_BG_ZOOM, 1f)
        val defaultPanX = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_BG_PAN_X, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_BG_PAN_X, 0f)
        val defaultPanY = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_BG_PAN_Y, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_BG_PAN_Y, 0f)
        val defaultDim = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_BG_DIM, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_BG_DIM, 0f)
        val defaultBlur = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_BG_BLUR, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_BG_BLUR, 0f)
        val defaultVideoSpeed = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_BG_VIDEO_SPEED, 1.0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_BG_VIDEO_SPEED, 1.0f)
        val defaultFontMode = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_FONT_COLOR_MODE, "default") else prefs?.getString(PreferenceManager.KEY_ONGOING_FONT_COLOR_MODE, "default")
        val defaultFontColor = if (isForIncoming) prefs?.getInt(PreferenceManager.KEY_INCOMING_FONT_COLOR, android.graphics.Color.WHITE) else prefs?.getInt(PreferenceManager.KEY_ONGOING_FONT_COLOR, android.graphics.Color.WHITE)
        val defaultFontShadow = if (isForIncoming) prefs?.getBoolean(PreferenceManager.KEY_INCOMING_FONT_SHADOW, false) ?: false else prefs?.getBoolean(PreferenceManager.KEY_ONGOING_FONT_SHADOW, false) ?: false
        val defaultFontSizeScale = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_FONT_SIZE_SCALE, 1.0f) ?: 1.0f else prefs?.getFloat(PreferenceManager.KEY_ONGOING_FONT_SIZE_SCALE, 1.0f) ?: 1.0f

        val bgType = prefs?.getString("${prefix}_bg_type", defaultType ?: "none") ?: (defaultType ?: "none")
        val bgPath = prefs?.getString("${prefix}_bg_path", defaultPath ?: "") ?: (defaultPath ?: "")
        val bgZoom = prefs?.getFloat("${prefix}_bg_zoom", defaultZoom ?: 1f) ?: (defaultZoom ?: 1f)
        val bgPanX = prefs?.getFloat("${prefix}_bg_pan_x", defaultPanX ?: 0f) ?: (defaultPanX ?: 0f)
        val bgPanY = prefs?.getFloat("${prefix}_bg_pan_y", defaultPanY ?: 0f) ?: (defaultPanY ?: 0f)
        val bgDim = prefs?.getFloat("${prefix}_bg_dim", defaultDim ?: 0f) ?: (defaultDim ?: 0f)
        val bgBlur = prefs?.getFloat("${prefix}_bg_blur", defaultBlur ?: 0f) ?: (defaultBlur ?: 0f)
        val bgVideoSpeed = prefs?.getFloat("${prefix}_bg_video_speed", defaultVideoSpeed ?: 1.0f) ?: (defaultVideoSpeed ?: 1.0f)
        val fontColorMode = prefs?.getString("${prefix}_font_color_mode", defaultFontMode ?: "default") ?: (defaultFontMode ?: "default")
        val customFontColorInt = prefs?.getInt("${prefix}_font_color", defaultFontColor ?: android.graphics.Color.WHITE) ?: (defaultFontColor ?: android.graphics.Color.WHITE)
        val fontShadow = prefs?.getBoolean("${prefix}_font_shadow", defaultFontShadow) ?: defaultFontShadow
        val fontSizeScale = prefs?.getFloat("${prefix}_font_size_scale", defaultFontSizeScale) ?: defaultFontSizeScale
        val showContactPfp = if (isForIncoming) prefs?.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_CONTACT_PFP, true) ?: true
                             else prefs?.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_CONTACT_PFP, true) ?: true
        val showPhoneNumber = if (isForIncoming) prefs?.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_PHONE_NUMBER, true) ?: true
                              else prefs?.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_PHONE_NUMBER, true) ?: true
        val defaultElementsTheme = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_ELEMENTS_THEME, "auto") ?: "auto" else "auto"
        val elementsTheme = prefs?.getString("${prefix}_elements_theme", defaultElementsTheme) ?: defaultElementsTheme

        val defaultPfpType = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_TYPE, "none") else prefs?.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_TYPE, "none")
        val defaultPfpPath = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_PATH, "") else prefs?.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_PATH, "")
        val defaultPfpZoom = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_ZOOM, 1f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_ZOOM, 1f)
        val defaultPfpPanX = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_PAN_X, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_PAN_X, 0f)
        val defaultPfpPanY = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_PAN_Y, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_PAN_Y, 0f)
        val defaultPfpDim = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_DIM, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_DIM, 0f)
        val defaultPfpBlur = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_BLUR, 0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_BLUR, 0f)
        val defaultPfpVideoSpeed = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_VIDEO_SPEED, 1.0f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_VIDEO_SPEED, 1.0f)
        val defaultPfpOverride = if (isForIncoming) prefs?.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_OVERRIDE_EXISTING, true) else prefs?.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_OVERRIDE_EXISTING, true)
        val defaultPfpExceptPfp = if (isForIncoming) prefs?.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_EXCEPT_PFP, false) else prefs?.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_EXCEPT_PFP, false)
        val defaultPfpShowForNoPfp = if (isForIncoming) prefs?.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHOW_FOR_NO_PFP, true) else prefs?.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHOW_FOR_NO_PFP, true)
        val defaultPfpSize = if (isForIncoming) prefs?.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SIZE, 0.5f) else prefs?.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SIZE, 0.5f)
        val defaultPfpShape = if (isForIncoming) prefs?.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE, "circle") else prefs?.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE, "circle")

        val isContactSpecific = prefix.startsWith("contact_")

        val pfpType = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_type") == true) prefs.getString("${prefix}_custom_pfp_type", defaultPfpType ?: "none") ?: (defaultPfpType ?: "none") else (defaultPfpType ?: "none")
        val pfpPath = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_path") == true) prefs.getString("${prefix}_custom_pfp_path", defaultPfpPath ?: "") ?: (defaultPfpPath ?: "") else (defaultPfpPath ?: "")
        val pfpZoom = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_zoom") == true) prefs.getFloat("${prefix}_custom_pfp_zoom", defaultPfpZoom ?: 1f) else (defaultPfpZoom ?: 1f)
        val pfpPanX = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_pan_x") == true) prefs.getFloat("${prefix}_custom_pfp_pan_x", defaultPfpPanX ?: 0f) else (defaultPfpPanX ?: 0f)
        val pfpPanY = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_pan_y") == true) prefs.getFloat("${prefix}_custom_pfp_pan_y", defaultPfpPanY ?: 0f) else (defaultPfpPanY ?: 0f)
        val pfpDim = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_dim") == true) prefs.getFloat("${prefix}_custom_pfp_dim", defaultPfpDim ?: 0f) else (defaultPfpDim ?: 0f)
        val pfpBlur = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_blur") == true) prefs.getFloat("${prefix}_custom_pfp_blur", defaultPfpBlur ?: 0f) else (defaultPfpBlur ?: 0f)
        val pfpVideoSpeed = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_video_speed") == true) prefs.getFloat("${prefix}_custom_pfp_video_speed", defaultPfpVideoSpeed ?: 1.0f) else (defaultPfpVideoSpeed ?: 1.0f)
        val pfpOverrideExisting = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_override_existing") == true) prefs.getBoolean("${prefix}_custom_pfp_override_existing", defaultPfpOverride ?: true) else (defaultPfpOverride ?: true)
        val pfpExceptPfp = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_except_pfp") == true) prefs.getBoolean("${prefix}_custom_pfp_except_pfp", defaultPfpExceptPfp ?: false) else (defaultPfpExceptPfp ?: false)
        val pfpShowForNoPfp = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_show_for_no_pfp") == true) prefs.getBoolean("${prefix}_custom_pfp_show_for_no_pfp", defaultPfpShowForNoPfp ?: true) else (defaultPfpShowForNoPfp ?: true)
        val pfpSize = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_size") == true) prefs.getFloat("${prefix}_custom_pfp_size", defaultPfpSize ?: 0.5f) else (defaultPfpSize ?: 0.5f)
        val pfpShape = if (isContactSpecific && prefs?.contains("${prefix}_custom_pfp_shape") == true) prefs.getString("${prefix}_custom_pfp_shape", defaultPfpShape ?: "circle") ?: (defaultPfpShape ?: "circle") else (defaultPfpShape ?: "circle")

        val bgFile = if (bgPath.isNotEmpty()) java.io.File(bgPath) else null
        val hasCustomBg = (bgType == "wallpaper" || bgType == "picture" || bgType == "video") && bgFile != null && bgFile.exists()

        val pfpFile = if (pfpPath.isNotEmpty()) java.io.File(pfpPath) else null
        val hasCustomPfp = (pfpType == "wallpaper" || pfpType == "picture" || pfpType == "video") && pfpFile != null && pfpFile.exists()

        return CallBackgroundConfig(
            bgType = bgType,
            bgPath = bgPath,
            bgZoom = bgZoom,
            bgPanX = bgPanX,
            bgPanY = bgPanY,
            bgDim = bgDim,
            bgBlur = bgBlur,
            bgVideoSpeed = bgVideoSpeed,
            bgFile = bgFile,
            hasCustomBg = hasCustomBg,
            fontColorMode = fontColorMode,
            customFontColorInt = customFontColorInt,
            fontShadow = fontShadow,
            fontSizeScale = fontSizeScale,
            showContactPfp = showContactPfp,
            showPhoneNumber = showPhoneNumber,
            elementsTheme = elementsTheme,
            pfpType = pfpType,
            pfpPath = pfpPath,
            pfpZoom = pfpZoom,
            pfpPanX = pfpPanX,
            pfpPanY = pfpPanY,
            pfpDim = pfpDim,
            pfpBlur = pfpBlur,
            pfpVideoSpeed = pfpVideoSpeed,
            pfpFile = pfpFile,
            hasCustomPfp = hasCustomPfp,
            pfpOverrideExisting = pfpOverrideExisting,
            pfpExceptPfp = pfpExceptPfp,
            pfpShowForNoPfp = pfpShowForNoPfp,
            pfpSize = pfpSize,
            pfpShape = pfpShape
        )
    }

    val incomingBgConfig = remember(settingsVersion, incomingPrefix) {
        loadBgConfig(incomingPrefix, isForIncoming = true)
    }
    val ongoingBgConfig = remember(settingsVersion, ongoingPrefix) {
        loadBgConfig(ongoingPrefix, isForIncoming = false)
    }

    val currentBgConfig = if (isIncomingMode) incomingBgConfig else ongoingBgConfig
    val hasCustomBg = currentBgConfig.hasCustomBg
    val fontColorMode = currentBgConfig.fontColorMode
    val customFontColorInt = currentBgConfig.customFontColorInt
    val showContactPfp = currentBgConfig.showContactPfp
    val showPhoneNumber = currentBgConfig.showPhoneNumber
    val showIncomingMuteButton = remember(settingsVersion) { prefs?.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_MUTE_BUTTON, false) ?: false }
    val incomingAnswerStyle = remember(settingsVersion, callState) {
        prefs?.getString(PreferenceManager.KEY_INCOMING_ANSWER_STYLE, null)
            ?: prefs?.getString("answer_style", PreferenceManager.ANSWER_STYLE_MODERN)
            ?: PreferenceManager.ANSWER_STYLE_MODERN
    }
    val isCallingCardStyle = isIncomingMode && isFullScreenCallingCardStyle(incomingAnswerStyle)
    val carrierName = remember(simSlot) { getSimCarrierName(context, simSlot) }

    val isIncomingElementsDark = when (incomingBgConfig.elementsTheme) {
        "light" -> false
        "dark" -> true
        else -> isDark
    }
    val isSaturatedActive = remember(settingsVersion, isDark) { prefs?.isSaturatedForTheme(isDark) ?: false }
    val solidIcons = remember(settingsVersion) { prefs?.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) ?: false }
    val solidIconsDarkStyle = remember(settingsVersion, isDark) { prefs?.getSolidIconsStyle(isDark) ?: PreferenceManager.SOLID_ICONS_STYLE_DIM }
    val isSaturatedSolidBrightDark = (isDark || isIncomingElementsDark) && isSaturatedActive && solidIcons && (solidIconsDarkStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT)

    val incomingElemBgColor = when {
        isSaturatedActive -> MaterialTheme.colorScheme.primary
        isIncomingElementsDark -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> colorLerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f)
    }
    val incomingElemFgColor = when {
        isSaturatedSolidBrightDark -> Color.Black
        isSaturatedActive -> MaterialTheme.colorScheme.onPrimary
        isIncomingElementsDark -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    val effectiveOnBgColor = if (fontColorMode == "custom") Color(customFontColorInt)
        else if (hasCustomBg) Color.White
        else MaterialTheme.colorScheme.onSurface
    val effectiveSubtleColor = if (fontColorMode == "custom") Color(customFontColorInt).copy(alpha = 0.85f)
        else if (hasCustomBg) Color.White.copy(alpha = 0.85f)
        else MaterialTheme.colorScheme.onSurfaceVariant
    val textShadow = if (currentBgConfig.fontShadow) androidx.compose.ui.graphics.Shadow(
        color = Color.Black.copy(alpha = 0.80f),
        blurRadius = 8f,
        offset = androidx.compose.ui.geometry.Offset(0f, 2f)
    ) else null

    val bgColor = colorLerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primary, 0.035f)
    val onBgColor = effectiveOnBgColor
    val subtleColor = effectiveSubtleColor
    val overlayColor = if (hasCustomBg) Color.Black.copy(0.35f) else (if (isDark) Color.White.copy(0.08f) else Color.Black.copy(0.06f))
    val controlBtnColor = if (hasCustomBg) Color.Black.copy(0.45f) else (if (isDark) Color.White.copy(0.12f) else Color.Black.copy(0.08f))
    val controlBtnActiveColor = if (isDark || hasCustomBg) Color.White else Color.Black
    val controlBtnActiveFg = if (isDark || hasCustomBg) Color.Black else Color.White
    val controlBtnFg = onBgColor

    // ── Feature Buttons — renders one configurable ongoing-call button by id, honoring the
    // order/visibility chosen in Settings → Appearance → Caller UI → Feature Buttons ──
    @Composable
    fun RenderFeatureButton(id: String) {
        when (id) {
            CallButtonPrefs.ID_HOLD -> AnimatedCallButton(
                icon = if (isOnHold) Icons.Default.PlayArrow else Icons.Default.Pause,
                label = if (isOnHold) "Unhold" else "Hold", isActive = isOnHold,
                btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg
            ) {
                if (isOnHold) {
                    localHoldState = false
                    try { call.unhold() } catch (_: Exception) {}
                } else {
                    localHoldState = true
                    try { call.hold() } catch (_: Exception) {}
                }
            }
            CallButtonPrefs.ID_ADD -> if (canShowMerge) {
                AnimatedCallButton(
                    icon = Icons.Default.CallMerge, label = "Merge", isActive = true,
                    btnColor = controlBtnColor, activeBtnColor = Color(0xFF4CAF50),
                    fgColor = controlBtnFg, activeFgColor = Color.White,
                    onClick = { showMergeConfirm = true }
                )
            } else {
                AnimatedCallButton(
                    icon = Icons.Default.PersonAdd, label = "Add Person", isActive = false,
                    btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                    fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg,
                    onClick = { showAddPersonSheet = true }
                )
            }
            CallButtonPrefs.ID_DIALPAD -> AnimatedCallButton(
                icon = Icons.Default.Dialpad, label = "Dialpad", isActive = showDialpad,
                btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg
            ) { showDialpad = !showDialpad }
            CallButtonPrefs.ID_NOTE -> AnimatedCallButton(
                icon = Icons.Default.EditNote, label = "Note", isActive = showNoteWindow,
                btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg
            ) { showNoteWindow = !showNoteWindow }
            CallButtonPrefs.ID_MUTE -> AnimatedCallButton(
                icon = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                label = if (isMuted) "Unmute" else "Mute",
                isActive = isMuted,
                btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg,
                hasDropdown = isExternalConnected,
                onDropdownClick = { showMicSwitcherPopup = true }
            ) {
                if (isExternalConnected) {
                    showMicSwitcherPopup = true
                } else {
                    CallService.setMuted(!isMuted)
                }
            }
            CallButtonPrefs.ID_AUTO_REDIAL -> AnimatedCallButton(
                icon = Icons.AutoMirrored.Filled.PhoneCallback,
                label = "Auto Redial",
                isActive = isAutoRedialActive,
                btnColor = controlBtnColor,
                activeBtnColor = MaterialTheme.colorScheme.primaryContainer,
                fgColor = controlBtnFg,
                activeFgColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                CallService.toggleAutoRedial()
            }
            CallButtonPrefs.ID_WHATSAPP_VIDEO -> AnimatedCallButton(
                icon = Icons.Default.Videocam,
                label = "WA Video",
                isActive = false,
                btnColor = controlBtnColor,
                activeBtnColor = controlBtnActiveColor,
                fgColor = controlBtnFg,
                activeFgColor = controlBtnActiveFg
            ) {
                if (noteText.isNotBlank() && phoneNumber.isNotEmpty()) {
                    NoteManager.writeNote(context, contactName, phoneNumber, noteText)
                }
                CallService.switchToWhatsAppVideo(context, phoneNumber)
            }
            CallButtonPrefs.ID_SPEAKER -> AnimatedCallButton(
                icon = when {
                    isBluetoothActive -> Icons.Default.Bluetooth
                    effectiveAudioRoute == CallAudioState.ROUTE_WIRED_HEADSET -> Icons.Default.Headset
                    isSpeakerOn -> Icons.AutoMirrored.Filled.VolumeUp
                    else -> Icons.Default.VolumeDown
                },
                label = when {
                    isBluetoothActive -> "Bluetooth"
                    effectiveAudioRoute == CallAudioState.ROUTE_WIRED_HEADSET -> "Headset"
                    isSpeakerOn -> "Speaker"
                    else -> "Ear speaker"
                },
                isActive = isSpeakerOn || isBluetoothActive || effectiveAudioRoute == CallAudioState.ROUTE_WIRED_HEADSET,
                btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg,
                hasDropdown = isExternalConnected,
                onDropdownClick = { showAudioSwitcherPopup = true }
            ) {
                if (isExternalConnected) {
                    showAudioSwitcherPopup = true
                } else {
                    val targetRoute = if (isSpeakerOn) CallAudioState.ROUTE_EARPIECE else CallAudioState.ROUTE_SPEAKER
                    localAudioRoute = targetRoute
                    CallService.setAudioRoute(targetRoute)
                    (context as? CallActivity)?.updateActivityProximityScreenOffGate()
                }
            }
            CallButtonPrefs.ID_RECORD -> {
                val isRecActive = isManuallyRecording || isRecordingServiceActive
                AnimatedCallButton(
                    icon = if (isRecActive) Icons.Default.Stop else Icons.Default.FiberManualRecord,
                    label = if (isRecActive) "Recording" else "Record",
                    isActive = isRecActive,
                    btnColor = controlBtnColor, activeBtnColor = Color(0xFFE53935),
                    fgColor = controlBtnFg, activeFgColor = Color.White
                ) {
                    com.coolappstore.everdialer.by.svhp.feature.AppFeatures.toggleManualRecording(context, isRecActive)
                    isManuallyRecording = !isRecActive
                }
            }
            // Only reached when Freeform is on — Hang Up is otherwise rendered separately as the
            // fixed, dedicated end-call action below/beside the grid.
            CallButtonPrefs.ID_HANGUP -> AnimatedCallButton(
                icon = Icons.Default.CallEnd, label = "Hang Up", isActive = true,
                btnColor = Color(0xFFD32F2F), activeBtnColor = Color(0xFFD32F2F),
                fgColor = Color.White, activeFgColor = Color.White,
                labelColor = controlBtnFg
            ) {
                CallService.cancelAutoRedial()
                if (noteText.isNotBlank() && phoneNumber.isNotEmpty()) {
                    NoteManager.writeNote(context, contactName, phoneNumber, noteText)
                }
                try { call.disconnect() } catch (_: Exception) {}
            }
            CallButtonPrefs.ID_MORE -> Box {
                AnimatedCallButton(
                    icon = Icons.Default.MoreHoriz, label = "More", isActive = showMoreMenu,
                    btnColor = controlBtnColor, activeBtnColor = controlBtnActiveColor,
                    fgColor = controlBtnFg, activeFgColor = controlBtnActiveFg
                ) { showMoreMenu = true }
                DropdownMenu(expanded = showMoreMenu, onDismissRequest = { showMoreMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (showNoteWindow) "Hide Note" else "Note") },
                        leadingIcon = { Icon(Icons.Default.EditNote, null) },
                        onClick = { showMoreMenu = false; showNoteWindow = !showNoteWindow }
                    )
                    if (isBluetoothConnected) {
                        DropdownMenuItem(
                            text = { Text(if (isBluetoothActive) "Switch to Earpiece" else "Switch to Bluetooth") },
                            leadingIcon = { Icon(Icons.Default.Bluetooth, null) },
                            onClick = {
                                showMoreMenu = false
                                if (isBluetoothActive) CallService.setAudioRoute(CallAudioState.ROUTE_EARPIECE)
                                else CallService.setAudioRoute(CallAudioState.ROUTE_BLUETOOTH)
                            }
                        )
                    }
                }
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "bg")
    val driftX by infiniteTransition.animateFloat(-35f, 35f, infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse), label = "x")
    val driftY by infiniteTransition.animateFloat(-25f, 25f, infiniteRepeatable(tween(25000, easing = LinearEasing), RepeatMode.Reverse), label = "y")

    if (showMergeConfirm) {
        AlertDialog(
            onDismissRequest = { showMergeConfirm = false },
            icon = { Icon(Icons.Default.CallMerge, null, tint = Color(0xFF4CAF50)) },
            title = { Text("Merge Calls") },
            text = {
                Text(
                    "This will merge your current call with ${heldCallName.ifBlank { "the held call" }} into a conference call.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = {
                    showMergeConfirm = false
                    CallService.mergeCalls()
                }) { Text("Merge") }
            },
            dismissButton = {
                TextButton(onClick = { showMergeConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showAddPersonSheet) {
        AddPersonSheet(
            context = context,
            contactsRepo = contactsRepo,
            callLogRepo = callLogRepo,
            onDismiss = { showAddPersonSheet = false },
            onPersonSelected = { number ->
                showAddPersonSheet = false
                scope.launch(kotlinx.coroutines.Dispatchers.Main) {
                    localHoldState = true
                    try {
                        call.hold()
                    } catch (e: Exception) {
                        android.util.Log.e("EverDialerCall", "Add call: hold() on current call threw", e)
                    }
                    try {
                        val accountHandle = call.details?.accountHandle
                        android.util.Log.d("EverDialerCall", "Add call: placing second call to $number with account=$accountHandle")
                        makeCall(context, number, accountHandle)
                    } catch (e: Exception) {
                        android.util.Log.e("EverDialerCall", "Add call: makeCall() for second party threw", e)
                        try { call.unhold() } catch (_: Exception) {}
                        android.widget.Toast.makeText(context, "Couldn't place the second call", android.widget.Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Guard against extreme system "Display size" / font-scale accessibility settings pushing
    // critical controls (like End Call) off screen — clamp the effective density used for this
    // screen's layout (not the system's global text rendering) to a sane range.
    val rawDensity = LocalDensity.current
    val clampedCallDensity = remember(rawDensity.density, rawDensity.fontScale) {
        androidx.compose.ui.unit.Density(
            density = rawDensity.density,
            fontScale = rawDensity.fontScale.coerceIn(0.85f, 1.30f)
        )
    }

    val dialpadOffsetY by animateFloatAsState(
        targetValue = if (showDialpad) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "dialpadSlide"
    )
    val dialpadAlpha by animateFloatAsState(
        targetValue = if (showDialpad) 1f else 0f,
        animationSpec = tween(220),
        label = "dialpadAlpha"
    )
    androidx.compose.runtime.CompositionLocalProvider(LocalDensity provides clampedCallDensity) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val isBothVideo = incomingBgConfig.hasCustomBg && ongoingBgConfig.hasCustomBg &&
                    incomingBgConfig.bgType == "video" && ongoingBgConfig.bgType == "video"

            val isSameBg = (incomingBgConfig.bgType == ongoingBgConfig.bgType &&
                    incomingBgConfig.hasCustomBg == ongoingBgConfig.hasCustomBg &&
                    (incomingBgConfig.bgFile?.absolutePath == ongoingBgConfig.bgFile?.absolutePath ||
                     (incomingBgConfig.bgFile != null && ongoingBgConfig.bgFile != null &&
                      incomingBgConfig.bgFile.length() == ongoingBgConfig.bgFile.length() && incomingBgConfig.bgFile.length() > 0))) || isBothVideo

            val isCallingCardActive = isFullScreenCallingCardStyle(incomingAnswerStyle)
            val hasCustomOngoingBg = ongoingBgConfig.hasCustomBg && ongoingBgConfig.bgFile != null

            if (isCallingCardActive) {
                if (!hasCustomOngoingBg) {
                    // Incoming & Ongoing both use Full Screen Calling Card HD photo (falling back to custom wallpaper if no photo)
                    FullScreenCallingCardBackground(
                        contactId = resolvedContactId ?: contactId,
                        phoneNumber = phoneNumber,
                        photoUri = photoUri,
                        fallbackConfig = currentBgConfig,
                        isDark = isDark,
                        driftX = driftX,
                        driftY = driftY,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Incoming uses Full Screen Calling Card HD photo; Ongoing uses user's custom Ongoing Call background
                    if (wasRinging && !skipIncomingScreen && answerProgress < 1f) {
                        FullScreenCallingCardBackground(
                            contactId = resolvedContactId ?: contactId,
                            phoneNumber = phoneNumber,
                            photoUri = photoUri,
                            fallbackConfig = incomingBgConfig,
                            isDark = isDark,
                            driftX = driftX,
                            driftY = driftY,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = 1f - answerProgress }
                        )
                    }
                    if (!wasRinging || skipIncomingScreen || answerProgress > 0f) {
                        CallBackgroundLayer(
                            config = ongoingBgConfig,
                            photoUri = photoUri,
                            isDark = isDark,
                            driftX = driftX,
                            driftY = driftY,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (wasRinging && !skipIncomingScreen && answerProgress < 1f) {
                                        Modifier.graphicsLayer { alpha = answerProgress }
                                    } else Modifier
                                )
                        )
                    }
                }
            } else if (isSameBg) {
                CallBackgroundLayer(
                    config = currentBgConfig,
                    photoUri = photoUri,
                    isDark = isDark,
                    driftX = driftX,
                    driftY = driftY,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                if (wasRinging && !skipIncomingScreen && answerProgress < 1f) {
                    CallBackgroundLayer(
                        config = incomingBgConfig,
                        photoUri = photoUri,
                        isDark = isDark,
                        driftX = driftX,
                        driftY = driftY,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = 1f - answerProgress }
                    )
                }
                if (!wasRinging || skipIncomingScreen || answerProgress > 0f) {
                    CallBackgroundLayer(
                        config = ongoingBgConfig,
                        photoUri = photoUri,
                        isDark = isDark,
                        driftX = driftX,
                        driftY = driftY,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (wasRinging && !skipIncomingScreen && answerProgress < 1f) {
                                    Modifier.graphicsLayer { alpha = answerProgress }
                                } else Modifier
                            )
                    )
                }
            }

            if (isLandscape) {
                // ── LANDSCAPE: two-panel layout ─────────────────────────────
                val lsStatusBarHeight = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
                val lsNavBarHeight = with(LocalDensity.current) { WindowInsets.navigationBars.getBottom(this).toDp() }
                val frozenLsTop = remember { lsStatusBarHeight }
                val frozenLsBottom = remember { lsNavBarHeight }
                if (isCallingCardStyle) {
                    Row(
                        modifier = Modifier.fillMaxSize()
                            .padding(top = frozenLsTop, bottom = frozenLsBottom)
                            .scale(acceptScale).alpha(acceptAlpha)
                    ) {
                        // Left panel: Caller Info & Glass Pills
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 32.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = contactName.ifEmpty { phoneNumber },
                                color = Color.White,
                                fontSize = 32.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (phoneNumber.isNotBlank() && phoneNumber != contactName) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = phoneNumber,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ringing... $carrierName",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = onMessageButtonClick,
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChatBubble,
                                            contentDescription = "Message",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Message",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        val newMute = !isMuted
                                        try { CallService.setMuted(newMute) } catch (_: Exception) {}
                                        try {
                                            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                            am?.isMicrophoneMute = newMute
                                        } catch (_: Exception) {}
                                        if (callState == Call.STATE_RINGING) {
                                            com.modiprincekr.thedialer.controller.util.silenceRingingCall(context)
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = if (isMuted) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = if (isMuted) 0.70f else 0.32f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                            contentDescription = "Mute",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isMuted) "Unmute" else "Mute",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                        // Right panel: Horizontal swipe tracks
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            FullScreenCallingCardSwipeControls(
                                onAnswer = {
                                    if (!isPocketBlocked()) {
                                        if (callBiometricUnlocked) {
                                            try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                            handleOngoingUiAfterAnswer(context, prefs)
                                        } else {
                                            pendingAction = {
                                                try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                handleOngoingUiAfterAnswer(context, prefs)
                                            }
                                            showCallBiometricUnlock = true
                                        }
                                    }
                                },
                                onDecline = {
                                    if (!isPocketBlocked()) {
                                        if (callBiometricUnlocked) {
                                            try { call.disconnect() } catch (_: Exception) {}
                                        } else {
                                            pendingAction = { try { call.disconnect() } catch (_: Exception) {} }
                                            showCallBiometricUnlock = true
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                            )
                        }
                    }
                } else {
                Row(
                    modifier = Modifier.fillMaxSize()
                        .padding(top = frozenLsTop, bottom = frozenLsBottom)
                        .scale(acceptScale).alpha(acceptAlpha)
                ) {
                    // Left panel: avatar + caller info
                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            val shouldShowAvatar = showContactPfp && (!photoUri.isNullOrEmpty() || currentBgConfig.pfpShowForNoPfp || currentBgConfig.hasCustomPfp || isMultiCallDisplay)
                            if (shouldShowAvatar) {
                                val lsPfpFraction = currentBgConfig.pfpSize.coerceIn(0.1f, 1.0f)
                                val lsBaseAvatarSize = 150.dp
                                val lsMaxAvatarSize = 280.dp
                                val lsAvatarSize = if (lsPfpFraction <= 0.50f) {
                                    (lsBaseAvatarSize * (lsPfpFraction / 0.50f)).coerceAtLeast(24.dp)
                                } else {
                                    lsBaseAvatarSize + (lsMaxAvatarSize - lsBaseAvatarSize) * ((lsPfpFraction - 0.50f) / 0.50f)
                                }
                                val lsIconSize = (lsAvatarSize * 0.48f).coerceAtLeast(16.dp)
                                CallAvatar(
                                    photoUri = photoUri,
                                    contactName = contactName,
                                    phoneNumber = phoneNumber,
                                    config = currentBgConfig,
                                    hasCustomBg = hasCustomBg,
                                    controlBtnColor = controlBtnColor,
                                    avatarSize = lsAvatarSize,
                                    iconSize = lsIconSize,
                                    secondPhotoUri = effectiveSecondPhoto,
                                    secondContactName = effectiveSecondName,
                                    secondPhoneNumber = effectiveSecondNumber,
                                    isMultiCall = isMultiCallDisplay
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                            Box(modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 44.dp * currentBgConfig.fontSizeScale.coerceAtLeast(0.85f)).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                val lsBaseNameStyle = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    shadow = textShadow
                                )
                                Text(
                                    text = contactName.ifEmpty { "" },
                                    style = lsBaseNameStyle.copy(fontSize = lsBaseNameStyle.fontSize * currentBgConfig.fontSizeScale),
                                    color = onBgColor.copy(alpha = if (contactName.isEmpty()) 0f else 1f),
                                    maxLines = 3,
                                    softWrap = true,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
                                if (showSimBadge && simSlot in 0..1) {
                                    SimSlotBadge(slot = simSlot, modifier = Modifier.size(width = 16.dp, height = 19.dp))
                                }
                                val lsBaseStatusStyle = MaterialTheme.typography.titleSmall.copy(shadow = textShadow)
                                Text(
                                    text = when {
                                        isOnHold -> "On Hold"
                                        callState == Call.STATE_SELECT_PHONE_ACCOUNT -> "Choose account"
                                        callState == Call.STATE_ACTIVE -> formatDuration(callDuration)
                                        callState == Call.STATE_DIALING -> "Calling"
                                        callState == Call.STATE_RINGING -> "Incoming"
                                        callState == Call.STATE_CONNECTING -> "Calling"
                                        callState == Call.STATE_DISCONNECTING || isDisconnecting || callState == Call.STATE_DISCONNECTED -> {
                                            if (isAutoRedialActive) com.modiprincekr.thedialer.controller.util.tr("Redialing...") else if (isIncomingMode) com.modiprincekr.thedialer.controller.util.tr("Declined") else com.modiprincekr.thedialer.controller.util.tr("Hanging up...")
                                        }
                                        else -> if (isIncomingMode) com.modiprincekr.thedialer.controller.util.tr("Connecting...") else com.modiprincekr.thedialer.controller.util.tr("Calling")
                                    },
                                    color = if (isOnHold) Color(0xFFFFB74D) else subtleColor,
                                    style = lsBaseStatusStyle.copy(fontSize = lsBaseStatusStyle.fontSize * currentBgConfig.fontSizeScale)
                                )
                            }
                            if (hasHeldCall) {
                                Spacer(modifier = Modifier.height(10.dp))
                                MaterialYouHeldCallBadge(
                                    heldCallName = heldCallName,
                                    onClick = { CallService.swapCalls() }
                                )
                            }
                        }
                        if (!isIncomingMode) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = showNoteWindow,
                                enter = fadeIn(tween(160)) +
                                        scaleIn(
                                            initialScale = 0.92f,
                                            animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy)
                                        ),
                                exit = fadeOut(tween(110, easing = FastOutLinearInEasing)) +
                                       scaleOut(
                                           targetScale = 0.92f,
                                           animationSpec = tween(140, easing = FastOutLinearInEasing)
                                       ),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .imePadding()
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .zIndex(20f)
                            ) {
                                FloatingCallNoteBox(
                                    contactName = contactName,
                                    noteText = noteText,
                                    onNoteChange = { noteText = it },
                                    onClose = { showNoteWindow = false }
                                )
                            }
                        }
                    }

                    // Right panel: controls
                    if (!isIncomingMode) {
                        Surface(modifier = Modifier.weight(1f).fillMaxHeight(), color = overlayColor) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                // Scrollable area: feature buttons. Independent of
                                // display/font scale — this area shrinks and scrolls internally,
                                // it never pushes the End Call button below the visible screen.
                                Column(
                                    modifier = Modifier.weight(1f).fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 16.dp, vertical = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Bottom
                                ) {
                                    CompositionLocalProvider(
                                        LocalCallButtonElementSize provides elementSizeScale,
                                        LocalCallButtonShowNames provides showElementNames
                                    ) {
                                        FeatureButtonsLayout(
                                            activeButtonIds = if (freeformEnabled) displayedButtonIds + CallButtonPrefs.ID_HANGUP else displayedButtonIds,
                                            freeformEnabled = freeformEnabled,
                                            freeformPositions = freeformPositions,
                                            rowSpacing = 16.dp,
                                            containerHeightScale = ongoingContainerHeight
                                        ) { id -> RenderFeatureButton(id) }
                                    }
                                }
                                // Fixed footer: End Call button — always visible, never affected
                                // by how tall the scrollable content above is, regardless of
                                // system font/display scale. Hidden in Freeform mode, where Hang
                                // Up is instead a draggable tile inside FeatureButtonsLayout above.
                                if (!freeformEnabled) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val endInteraction2 = remember { MutableInteractionSource() }
                                    val endPressed2 by endInteraction2.collectIsPressedAsState()
                                    val endRadius2 by animateDpAsState(if (endPressed2) 16.dp else 32.dp, spring(stiffness = Spring.StiffnessMedium), label = "endRadius2")
                                    Surface(
                                        onClick = {
                                            CallService.cancelAutoRedial()
                                            if (noteText.isNotBlank() && phoneNumber.isNotEmpty()) NoteManager.writeNote(context, contactName, phoneNumber, noteText)
                                            try { call.disconnect() } catch (_: Exception) {}
                                        },
                                        modifier = Modifier.fillMaxWidth(0.8f).heightIn(min = 56.dp).scale(if (endPressed2) 0.96f else 1f),
                                        shape = RoundedCornerShape(endRadius2), color = Color(0xFFD32F2F), interactionSource = endInteraction2
                                    ) { Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) { Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(28.dp)) } }
                                }
                                }
                            }
                        }
                    } else {
                        val incomingControlsAlpha by animateFloatAsState(
                            targetValue = if (isCallEnded) 0f else 1f,
                            animationSpec = tween(durationMillis = 150),
                            label = "incomingControlsAlphaLandscape"
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer { alpha = incomingControlsAlpha },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (incomingAnswerStyle == PreferenceManager.ANSWER_STYLE_CLASSIC) {
                                ClassicSwipeToAnswer(
                                    onAnswer = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                handleOngoingUiAfterAnswer(context, prefs)
                                            } else {
                                                pendingAction = {
                                                    try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                    handleOngoingUiAfterAnswer(context, prefs)
                                                }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onDecline = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.disconnect() } catch (_: Exception) {}
                                            } else {
                                                pendingAction = { try { call.disconnect() } catch (_: Exception) {} }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onMessage = onMessageButtonClick,
                                    onMute = { com.modiprincekr.thedialer.controller.util.silenceRingingCall(context) },
                                    showMuteButton = showIncomingMuteButton,
                                    labelColor = incomingElemFgColor,
                                    bgColor = incomingElemBgColor,
                                    isPocketBlocked = isPocketBlocked,
                                    isDark = isIncomingElementsDark,
                                    handleColor = if (isSaturatedSolidBrightDark) Color.Black else null
                                )
                            } else {
                                NewSwipeToAnswer(
                                    onAnswer = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                handleOngoingUiAfterAnswer(context, prefs)
                                            } else {
                                                pendingAction = {
                                                    try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                    handleOngoingUiAfterAnswer(context, prefs)
                                                }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onDecline = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.disconnect() } catch (_: Exception) {}
                                            } else {
                                                pendingAction = { try { call.disconnect() } catch (_: Exception) {} }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onMessage = onMessageButtonClick,
                                    onMute = { com.modiprincekr.thedialer.controller.util.silenceRingingCall(context) },
                                    showMuteButton = showIncomingMuteButton,
                                    labelColor = incomingElemFgColor,
                                    bgColor = incomingElemBgColor,
                                    isPocketBlocked = isPocketBlocked,
                                    isDark = isIncomingElementsDark,
                                    handleColor = if (isSaturatedSolidBrightDark) Color.Black else null
                                )
                            }
                        }
                    }
                }
                }
            } else {
                // ── PORTRAIT: original layout ────────────────────────────────
                // Snapshot inset sizes once — never reread them — so window-flag
                // changes during the call (lock-screen → active) can't shift the layout.
                val statusBarHeight = with(LocalDensity.current) {
                    WindowInsets.statusBars.getTop(this).toDp()
                }
                val navBarHeight = with(LocalDensity.current) {
                    WindowInsets.navigationBars.getBottom(this).toDp()
                }
                val frozenStatusBarHeight = remember { statusBarHeight }
                val frozenNavBarHeight = remember { navBarHeight }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = frozenStatusBarHeight, bottom = frozenNavBarHeight)
                        .scale(acceptScale)
                        .alpha(acceptAlpha)
                ) {
                    if (isCallingCardStyle) {
                        FullScreenCallingCardOverlay(
                            contactName = contactName.ifEmpty { phoneNumber },
                            phoneNumber = phoneNumber,
                            carrierName = carrierName,
                            isMuted = isMuted,
                            onMuteToggle = {
                                val newMute = !isMuted
                                try { CallService.setMuted(newMute) } catch (_: Exception) {}
                                try {
                                    val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                    am?.isMicrophoneMute = newMute
                                } catch (_: Exception) {}
                                if (callState == Call.STATE_RINGING) {
                                    com.modiprincekr.thedialer.controller.util.silenceRingingCall(context)
                                }
                            },
                            onMessage = onMessageButtonClick,
                            onAnswer = {
                                if (!isPocketBlocked()) {
                                    if (callBiometricUnlocked) {
                                        try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                        handleOngoingUiAfterAnswer(context, prefs)
                                    } else {
                                        pendingAction = {
                                            try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                            handleOngoingUiAfterAnswer(context, prefs)
                                        }
                                        showCallBiometricUnlock = true
                                    }
                                }
                            },
                            onDecline = {
                                if (!isPocketBlocked()) {
                                    if (callBiometricUnlocked) {
                                        try { call.disconnect() } catch (_: Exception) {}
                                    } else {
                                        pendingAction = { try { call.disconnect() } catch (_: Exception) {} }
                                        showCallBiometricUnlock = true
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                    // ── Top: caller info — absolutely top-anchored, never affected by bottom content ──
                    val isIncomingRinging = isIncomingMode
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .align(Alignment.TopCenter)
                            .padding(top = if (isIncomingRinging) (if (showContactPfp) 130.dp else 180.dp) else (if (showContactPfp) 100.dp else 140.dp)),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        val pfpFraction = currentBgConfig.pfpSize.coerceIn(0.1f, 1.0f)
                        val screenWidthDp = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
                        val baseAvatarSize = if (isIncomingRinging) 165.dp else 155.dp
                        val callAvatarSize = if (pfpFraction <= 0.50f) {
                            (baseAvatarSize * (pfpFraction / 0.50f)).coerceAtLeast(24.dp)
                        } else {
                            baseAvatarSize + (screenWidthDp - baseAvatarSize) * ((pfpFraction - 0.50f) / 0.50f)
                        }
                        val callAvatarIconSize = (callAvatarSize * 0.48f).coerceAtLeast(16.dp)
                        val baseCallNameStyle = if (isIncomingRinging)
                            MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
                        else
                            MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium)
                        val callNameStyle = baseCallNameStyle.copy(fontSize = baseCallNameStyle.fontSize * currentBgConfig.fontSizeScale)
                        val callNameBoxHeight = (if (isIncomingRinging) 64.dp else 50.dp) * currentBgConfig.fontSizeScale.coerceAtLeast(0.85f)

                        val basePhoneStyle = if (isIncomingRinging) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium
                        val phoneStyle = basePhoneStyle.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = basePhoneStyle.fontSize * currentBgConfig.fontSizeScale,
                            shadow = textShadow
                        )

                        val baseStatusStyle = if (isIncomingRinging) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge
                        val statusStyle = baseStatusStyle.copy(
                            fontSize = baseStatusStyle.fontSize * currentBgConfig.fontSizeScale,
                            shadow = textShadow
                        )

                        val isPfpLarge = pfpFraction >= 0.85f
                        val isCircleShape = currentBgConfig.pfpShape != "square"
                        val shouldShowAvatar = showContactPfp && (!photoUri.isNullOrEmpty() || currentBgConfig.pfpShowForNoPfp || currentBgConfig.hasCustomPfp || isMultiCallDisplay)
                        if (shouldShowAvatar) {
                            CallAvatar(
                                photoUri = photoUri,
                                contactName = contactName,
                                phoneNumber = phoneNumber,
                                config = currentBgConfig,
                                hasCustomBg = hasCustomBg,
                                controlBtnColor = controlBtnColor,
                                avatarSize = callAvatarSize,
                                iconSize = callAvatarIconSize,
                                secondPhotoUri = effectiveSecondPhoto,
                                secondContactName = effectiveSecondName,
                                secondPhoneNumber = effectiveSecondNumber,
                                isMultiCall = isMultiCallDisplay,
                                overlayContent = if (isPfpLarge) {{
                                    Column(
                                        modifier = Modifier
                                            .align(if (isCircleShape) Alignment.Center else Alignment.TopStart)
                                            .padding(
                                                start = if (isCircleShape) 28.dp else 24.dp,
                                                top = if (isCircleShape) 0.dp else callAvatarSize * 0.18f,
                                                end = if (isCircleShape) 28.dp else 24.dp
                                            ),
                                        horizontalAlignment = if (isCircleShape) Alignment.CenterHorizontally else Alignment.Start,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = contactName.ifEmpty { "" },
                                            style = callNameStyle.copy(shadow = textShadow),
                                            color = onBgColor.copy(alpha = if (contactName.isEmpty()) 0f else 1f),
                                            maxLines = 3,
                                            softWrap = true,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = if (isCircleShape) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
                                        )
                                        if (showPhoneNumber && phoneNumber.isNotBlank() && phoneNumber != contactName) {
                                            Text(
                                                text = phoneNumber,
                                                style = phoneStyle,
                                                color = onBgColor.copy(alpha = if (contactName.isEmpty()) 0f else 1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = if (isCircleShape) androidx.compose.ui.text.style.TextAlign.Center else androidx.compose.ui.text.style.TextAlign.Start
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = if (isCircleShape) Arrangement.Center else Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(top = 4.dp)
                                        ) {
                                            if (showSimBadge && simSlot in 0..1) {
                                                SimSlotBadge(slot = simSlot, modifier = Modifier.size(width = if (isIncomingRinging) 18.dp else 20.dp, height = if (isIncomingRinging) 21.dp else 23.dp))
                                                if (isCircleShape) Spacer(Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = when {
                                                    isOnHold -> com.modiprincekr.thedialer.controller.util.tr("On Hold")
                                                    callState == Call.STATE_SELECT_PHONE_ACCOUNT -> com.modiprincekr.thedialer.controller.util.tr("Choose account")
                                                    callState == Call.STATE_ACTIVE -> formatDuration(callDuration)
                                                    callState == Call.STATE_DIALING -> com.modiprincekr.thedialer.controller.util.tr("Calling")
                                                    callState == Call.STATE_RINGING -> com.modiprincekr.thedialer.controller.util.tr("Incoming")
                                                    callState == Call.STATE_CONNECTING -> com.modiprincekr.thedialer.controller.util.tr("Calling")
                                                    callState == Call.STATE_DISCONNECTING || isDisconnecting || callState == Call.STATE_DISCONNECTED -> {
                                                        if (isIncomingMode) com.modiprincekr.thedialer.controller.util.tr("Declined") else com.modiprincekr.thedialer.controller.util.tr("Hanging up...")
                                                    }
                                                    else -> if (isIncomingMode) com.modiprincekr.thedialer.controller.util.tr("Connecting...") else com.modiprincekr.thedialer.controller.util.tr("Calling")
                                                },
                                                color = if (isOnHold) Color(0xFFFFB74D) else subtleColor,
                                                style = statusStyle
                                            )
                                        }
                                    }
                                }} else null
                            )

                            if (!isPfpLarge) {
                                Spacer(modifier = Modifier.height(if (isIncomingRinging) 28.dp else 20.dp))
                            }
                        }

                        if (!isPfpLarge || !shouldShowAvatar) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = callNameBoxHeight)
                                    .padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = contactName.ifEmpty { "" },
                                    style = callNameStyle.copy(shadow = textShadow),
                                    color = onBgColor.copy(alpha = if (contactName.isEmpty()) 0f else 1f),
                                    maxLines = 3,
                                    softWrap = true,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }

                            // Show the number this specific call is on — resolved once for this
                            // call session, so it's always the single correct number even when
                            // the matched contact has multiple saved numbers. Hidden if it would
                            // just duplicate the name shown above (e.g. unknown callers), or if disabled in settings.
                            if (showPhoneNumber && phoneNumber.isNotBlank() && phoneNumber != contactName) {
                                Text(
                                    text = phoneNumber,
                                    style = phoneStyle,
                                    color = onBgColor.copy(alpha = if (contactName.isEmpty()) 0f else 1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                                if (showSimBadge && simSlot in 0..1) {
                                    SimSlotBadge(slot = simSlot, modifier = Modifier.size(width = if (isIncomingRinging) 18.dp else 20.dp, height = if (isIncomingRinging) 21.dp else 23.dp))
                                }
                                Text(
                                    text = when {
                                        isOnHold -> com.modiprincekr.thedialer.controller.util.tr("On Hold")
                                        callState == Call.STATE_SELECT_PHONE_ACCOUNT -> com.modiprincekr.thedialer.controller.util.tr("Choose account")
                                        callState == Call.STATE_ACTIVE -> formatDuration(callDuration)
                                        callState == Call.STATE_DIALING -> com.modiprincekr.thedialer.controller.util.tr("Calling")
                                        callState == Call.STATE_RINGING -> com.modiprincekr.thedialer.controller.util.tr("Incoming")
                                        callState == Call.STATE_CONNECTING -> com.modiprincekr.thedialer.controller.util.tr("Calling")
                                        callState == Call.STATE_DISCONNECTING || isDisconnecting || callState == Call.STATE_DISCONNECTED -> {
                                            if (isAutoRedialActive) "Redialing..." else if (isIncomingMode) com.modiprincekr.thedialer.controller.util.tr("Declined") else com.modiprincekr.thedialer.controller.util.tr("Hanging up...")
                                        }
                                        else -> if (isIncomingMode) com.modiprincekr.thedialer.controller.util.tr("Connecting...") else com.modiprincekr.thedialer.controller.util.tr("Calling")
                                    },
                                    color = if (isOnHold) Color(0xFFFFB74D) else subtleColor,
                                    style = statusStyle
                                )
                            }
                        }

                        if (hasHeldCall) {
                            Spacer(modifier = Modifier.height(12.dp))
                            MaterialYouHeldCallBadge(
                                heldCallName = heldCallName,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                onClick = { CallService.swapCalls() }
                            )
                        }
                    }

                    // ── Bottom: controls — anchored to bottom ─────────────────
                    if (!isIncomingMode) {
                        val baseMinHeight = if (freeformEnabled) 260.dp else (if (displayedButtonIds.size > 3) 300.dp else 230.dp)
                        val targetMinHeight = baseMinHeight + 220.dp * (ongoingContainerHeight - 0.6f)
                        val containerVerticalPadding = (16.dp + 55.dp * (ongoingContainerHeight - 0.6f)).coerceIn(12.dp, 80.dp)
                        val buttonRowSpacing = (10.dp + 26.dp * (ongoingContainerHeight - 0.6f)).coerceIn(6.dp, 40.dp)
                        val hangupSpacing = (12.dp + 30.dp * (ongoingContainerHeight - 0.6f)).coerceIn(8.dp, 46.dp)

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .defaultMinSize(minHeight = targetMinHeight)
                                .clip(RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp)),
                            color = overlayColor
                        ) {
                            Column(
                                modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = containerVerticalPadding),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                // Feature Buttons — order & visibility from Settings → Appearance → Caller UI
                                CompositionLocalProvider(
                                    LocalCallButtonElementSize provides elementSizeScale,
                                    LocalCallButtonShowNames provides showElementNames
                                ) {
                                    FeatureButtonsLayout(
                                        activeButtonIds = if (freeformEnabled) displayedButtonIds + CallButtonPrefs.ID_HANGUP else displayedButtonIds,
                                        freeformEnabled = freeformEnabled,
                                        freeformPositions = freeformPositions,
                                        rowSpacing = buttonRowSpacing,
                                        containerHeightScale = ongoingContainerHeight
                                    ) { id -> RenderFeatureButton(id) }
                                }

                                if (!freeformEnabled) {
                                Spacer(modifier = Modifier.height(hangupSpacing))

                                // ── Hangup Button with configurable width ──────────────
                                val endInteraction = remember { MutableInteractionSource() }
                                val endPressed by endInteraction.collectIsPressedAsState()
                                val endRadius by animateDpAsState(if (endPressed) 16.dp else 32.dp, spring(stiffness = Spring.StiffnessMedium), label = "endRadius")

                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    val isCircleHangup = hangupWidthFraction <= 0.1f
                                    Surface(
                                        onClick = {
                                            CallService.cancelAutoRedial()
                                            if (noteText.isNotBlank() && phoneNumber.isNotEmpty()) {
                                                NoteManager.writeNote(context, contactName, phoneNumber, noteText)
                                            }
                                            try { call.disconnect() } catch (e: Exception) {}
                                        },
                                        modifier = if (isCircleHangup) Modifier
                                            .size(76.dp)
                                            .scale(if (endPressed) 0.96f else 1f)
                                        else Modifier
                                            .fillMaxWidth(hangupWidthFraction.coerceIn(0.1f, 1.0f))
                                            .height(76.dp)
                                            .scale(if (endPressed) 0.96f else 1f),
                                        shape = if (isMaterialExpressive()) {
                                            if (isCircleHangup) PetalMaterialShapes.Sunny.toShape()
                                            else RoundedCornerShape(endRadius)
                                        } else {
                                            if (isCircleHangup) androidx.compose.foundation.shape.CircleShape else RoundedCornerShape(endRadius)
                                        },
                                        color = Color(0xFFD32F2F),
                                        interactionSource = endInteraction
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(32.dp))
                                        }
                                    }
                                }
                                }
                            }
                        }
                    } else {
                        // Ringing state — swipe to answer, also anchored to bottom
                        val incomingControlsAlpha by animateFloatAsState(
                            targetValue = if (isCallEnded) 0f else 1f,
                            animationSpec = tween(durationMillis = 150),
                            label = "incomingControlsAlpha"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .graphicsLayer { alpha = incomingControlsAlpha }
                        ) {
                            if (incomingAnswerStyle == PreferenceManager.ANSWER_STYLE_CLASSIC) {
                                ClassicSwipeToAnswer(
                                    onAnswer = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                handleOngoingUiAfterAnswer(context, prefs)
                                            } else {
                                                pendingAction = {
                                                    try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                    handleOngoingUiAfterAnswer(context, prefs)
                                                }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onDecline = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.disconnect() } catch (_: Exception) {}
                                            } else {
                                                pendingAction = { try { call.disconnect() } catch (_: Exception) {} }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onMessage = onMessageButtonClick,
                                    onMute = { com.modiprincekr.thedialer.controller.util.silenceRingingCall(context) },
                                    showMuteButton = showIncomingMuteButton,
                                    labelColor = incomingElemFgColor,
                                    bgColor = incomingElemBgColor,
                                    isPocketBlocked = isPocketBlocked,
                                    isDark = isIncomingElementsDark,
                                    handleColor = if (isSaturatedSolidBrightDark) Color.Black else null
                                )
                            } else {
                                NewSwipeToAnswer(
                                    onAnswer = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                handleOngoingUiAfterAnswer(context, prefs)
                                            } else {
                                                pendingAction = {
                                                    try { call.answer(VideoProfile.STATE_AUDIO_ONLY) } catch (_: Exception) {}
                                                    handleOngoingUiAfterAnswer(context, prefs)
                                                }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onDecline = {
                                        if (!isPocketBlocked()) {
                                            if (callBiometricUnlocked) {
                                                try { call.disconnect() } catch (_: Exception) {}
                                            } else {
                                                pendingAction = { try { call.disconnect() } catch (_: Exception) {} }
                                                showCallBiometricUnlock = true
                                            }
                                        }
                                    },
                                    onMessage = onMessageButtonClick,
                                    onMute = { com.modiprincekr.thedialer.controller.util.silenceRingingCall(context) },
                                    showMuteButton = showIncomingMuteButton,
                                    labelColor = incomingElemFgColor,
                                    bgColor = incomingElemBgColor,
                                    isPocketBlocked = isPocketBlocked,
                                    isDark = isIncomingElementsDark,
                                    handleColor = if (isSaturatedSolidBrightDark) Color.Black else null
                                )
                            }
                        }
                    }
                    }

                    // Floating Notes Box centered on screen, adapts to keyboard
                    if (!isIncomingMode) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showNoteWindow,
                            enter = fadeIn(tween(160)) +
                                    scaleIn(
                                        initialScale = 0.88f,
                                        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy)
                                    ),
                            exit = fadeOut(tween(110, easing = FastOutLinearInEasing)) +
                                   scaleOut(
                                       targetScale = 0.88f,
                                       animationSpec = tween(140, easing = FastOutLinearInEasing)
                                   ),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .imePadding()
                                .padding(horizontal = 24.dp)
                                .zIndex(20f)
                        ) {
                            FloatingCallNoteBox(
                                contactName = contactName,
                                noteText = noteText,
                                onNoteChange = { noteText = it },
                                onClose = { showNoteWindow = false },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

        // ── Call lock — modern AuthLockScreen with smart fallback ─────────
        if (showCallBiometricUnlock && prefs != null) {
            com.modiprincekr.thedialer.view.screen.auth.AuthLockScreen(
                title = "The Dialer",
                subtitle = "Verify your identity to access this call",
                canDismiss = !biometricGatesScreen,
                onSuccess = {
                    callBiometricUnlocked = true
                    biometricGatesScreen = false
                    showCallBiometricUnlock = false
                    pendingAction?.invoke()
                    pendingAction = null
                },
                onDismiss = {
                    showCallBiometricUnlock = false
                    pendingAction = null
                }
            )
        }

        // ── Auto-redial dialog ────────────────────────────────────────────────
        if (showRedialDialog && phoneNumber.isNotEmpty()) {
            AutoRedialDialog(
                reason = redialReason,
                phoneNumber = phoneNumber,
                context = LocalContext.current,
                onConfirm = { count ->
                    showRedialDialog = false
                    redialRemaining = count
                    redialJobActive = true
                    redialCountSelected = count
                    // keepAliveForRedial remains true during the redial job
                    redialScope.launch {
                        var remaining = count
                        while (remaining > 0 && redialJobActive) {
                            for (i in 5 downTo 1) {
                                redialCountdown = i
                                kotlinx.coroutines.delay(1000)
                                if (!redialJobActive) break
                            }
                            if (!redialJobActive) break
                            redialCountdown = 0
                            com.modiprincekr.thedialer.controller.util.makeCall(ctx, phoneNumber)
                            remaining--
                            redialRemaining = remaining
                            // Wait for the new call to connect/disconnect before deciding to redial again
                            kotlinx.coroutines.delay(35_000)
                        }
                        redialJobActive = false
                        // Allow the activity to close now that all redial attempts are done
                        CallActivity.keepAliveForRedial.value = false
                    }
                },
                onDismiss = {
                    showRedialDialog = false
                    // Allow the activity to close since user dismissed the dialog
                    CallActivity.keepAliveForRedial.value = false
                }
            )
        }

        // ── Auto-redial countdown overlay ────────────────────────────────────
        if (redialJobActive && redialCountdown > 0) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                    modifier = Modifier.padding(24.dp).fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Column(Modifier.weight(1f)) {
                            Text("Redialing in ${redialCountdown}s", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("${redialRemaining} attempt${if (redialRemaining != 1) "s" else ""} remaining", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { redialJobActive = false; CallActivity.keepAliveForRedial.value = false }) { Text("Cancel") }
                    }
                }
            }
        }
        // ── Dialpad overlay — last child of main Box, never triggers layout shift ──
        if (showDialpad || dialpadAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = dialpadAlpha }
                    .background(Color.Black.copy(alpha = 0.55f * dialpadAlpha)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationY = dialpadOffsetY * size.height }
                ) {
                    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), contentAlignment = Alignment.Center) {
                            Surface(shape = RoundedCornerShape(3.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(width = 36.dp, height = 4.dp)) {}
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Dialpad", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { showDialpad = false }) { Icon(Icons.Default.Close, null) }
                        }
                        if (dtmfInput.isNotEmpty()) {
                            Text(
                                text = dtmfInput,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Light,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 4.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                        InCallDialPad(
                            onDigit = { digit ->
                                dtmfInput += digit
                                try { call.playDtmfTone(digit[0]); call.stopDtmfTone() } catch (_: Exception) {}
                            },
                            onBackspace = { if (dtmfInput.isNotEmpty()) dtmfInput = dtmfInput.dropLast(1) }
                        )
                    }
                }
            }
        }

        // ── Call Waiting Overlay ──────────────────────────────────────────────
        if (incomingCallSession != null && incomingCallSession.state == Call.STATE_RINGING) {
            CallWaitingCard(
                incomingContactName = incomingContactName,
                incomingPhoneNumber = incomingPhoneNumber,
                incomingPhotoUri = incomingPhotoUri,
                incomingSimSlot = incomingSimSlot,
                showSimBadge = showSimBadge,
                onDecline = { CallService.declineCall() },
                onHoldAndAnswer = { CallService.answerCallHoldingCurrent() },
                onEndAndAnswer = { CallService.answerCallEndingCurrent() }
            )
        }
    }

    if (showMessageAppPicker) {
        Dialog(onDismissRequest = { showMessageAppPicker = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 12.dp)) {
                    Text(
                        "Reply with",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                    val quickReplyOptions = listOf(
                        Triple("sms", "Messages / SMS", Color(0xFF2196F3)),
                        Triple("whatsapp", "WhatsApp", Color(0xFF25D366)),
                        Triple("telegram", "Telegram", Color(0xFF29B6F6))
                    )
                    quickReplyOptions.forEach { (key, label, color) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showMessageAppPicker = false
                                    try { call.disconnect() } catch (_: Exception) {}
                                    openMessageApp(context, phoneNumber, key)
                                }
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = CircleShape, color = color.copy(alpha = 0.15f), modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        when (key) { "whatsapp" -> Icons.Default.Chat; "telegram" -> Icons.Default.Send; else -> Icons.Default.Sms },
                                        null, tint = color, modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(16.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }

    if (showAudioSwitcherPopup) {
        Dialog(onDismissRequest = { showAudioSwitcherPopup = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Audio Output",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    val isEarActive = effectiveAudioRoute == CallAudioState.ROUTE_EARPIECE
                    val isSpeakerActive = effectiveAudioRoute == CallAudioState.ROUTE_SPEAKER
                    val isExtActive = effectiveAudioRoute == CallAudioState.ROUTE_BLUETOOTH || effectiveAudioRoute == CallAudioState.ROUTE_WIRED_HEADSET

                    // Ear speaker
                    PopupSwitcherOptionRow(
                        icon = Icons.Default.PhoneInTalk,
                        title = "Ear speaker",
                        subtitle = "Phone earpiece",
                        isSelected = isEarActive,
                        onClick = {
                            localAudioRoute = CallAudioState.ROUTE_EARPIECE
                            CallService.setAudioRoute(CallAudioState.ROUTE_EARPIECE)
                            prefs?.setString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EAR)
                            (context as? CallActivity)?.updateActivityProximityScreenOffGate()
                            showAudioSwitcherPopup = false
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    // Speaker
                    PopupSwitcherOptionRow(
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        title = "Speaker",
                        subtitle = "Loudspeaker",
                        isSelected = isSpeakerActive,
                        onClick = {
                            localAudioRoute = CallAudioState.ROUTE_SPEAKER
                            CallService.setAudioRoute(CallAudioState.ROUTE_SPEAKER)
                            prefs?.setString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_SPEAKER)
                            (context as? CallActivity)?.updateActivityProximityScreenOffGate()
                            showAudioSwitcherPopup = false
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    // External speaker
                    PopupSwitcherOptionRow(
                        icon = if (isBluetoothConnected) Icons.Default.Bluetooth else Icons.Default.Headset,
                        title = "External speaker",
                        subtitle = if (isBluetoothConnected) "Connected Bluetooth" else "Connected Headset",
                        isSelected = isExtActive,
                        onClick = {
                            val route = if (isBluetoothConnected) CallAudioState.ROUTE_BLUETOOTH else CallAudioState.ROUTE_WIRED_HEADSET
                            localAudioRoute = route
                            CallService.setAudioRoute(route)
                            prefs?.setString(PreferenceManager.KEY_LAST_USED_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EXTERNAL)
                            (context as? CallActivity)?.updateActivityProximityScreenOffGate()
                            showAudioSwitcherPopup = false
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }

    if (showMicSwitcherPopup) {
        Dialog(onDismissRequest = { showMicSwitcherPopup = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 16.dp, horizontal = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Mic, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Microphone",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))

                    // Mute option
                    Surface(
                        onClick = { CallService.setMuted(!isMuted) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isMuted) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                        null,
                                        tint = if (isMuted) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Mute Microphone",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    if (isMuted) "Microphone is muted" else "Microphone is active",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isMuted) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isMuted,
                                onCheckedChange = { CallService.setMuted(it) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Input Switcher",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                    )

                    // System
                    PopupSwitcherOptionRow(
                        icon = Icons.Default.PhoneAndroid,
                        title = "System",
                        subtitle = "Device built-in microphone",
                        isSelected = selectedMicRoute == PreferenceManager.MIC_ROUTE_SYSTEM,
                        onClick = {
                            selectedMicRoute = PreferenceManager.MIC_ROUTE_SYSTEM
                            CallService.setMicrophoneInputSource(context, InputSource.SYSTEM)
                            showMicSwitcherPopup = false
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    // External
                    PopupSwitcherOptionRow(
                        icon = Icons.Default.HeadsetMic,
                        title = "External",
                        subtitle = "Connected headset / Bluetooth microphone",
                        isSelected = selectedMicRoute == PreferenceManager.MIC_ROUTE_EXTERNAL,
                        onClick = {
                            selectedMicRoute = PreferenceManager.MIC_ROUTE_EXTERNAL
                            CallService.setMicrophoneInputSource(context, InputSource.EXTERNAL)
                            showMicSwitcherPopup = false
                        }
                    )
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
    }

    if (showCallingCardPopup) {
        if (isCallEnded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        }
        val dismissCallingCard: () -> Unit = {
            showCallingCardPopup = false
            CallActivity.keepAliveForCallingCard.value = false
            if (isCallEnded || call.state == Call.STATE_DISCONNECTED) {
                (context as? CallActivity)?.finishWithHangupAnimation(hangupAnimationEnabled)
                    ?: (context as? Activity)?.finishAndRemoveTask()
            }
        }
        BackHandler(enabled = true) {
            val handled = callingCardBackHandler?.invoke() ?: false
            if (!handled) {
                callingCardDismissCallback?.invoke() ?: dismissCallingCard()
            }
        }

        MissedCallPopupContent(
            phoneNumber = phoneNumber,
            contactName = contactName.ifBlank { phoneNumber },
            photoUri = photoUri,
            callDate = System.currentTimeMillis(),
            ringDurationSec = 0L,
            contactId = contactId,
            isMissedCall = false,
            showCallButton = false,
            onDismiss = {
                dismissCallingCard()
            },
            onRegisterDismiss = { callingCardDismissCallback = it },
            onRegisterBackHandler = { callingCardBackHandler = it },
            onPreAction = {
                try { call.disconnect() } catch (_: Exception) {}
            }
        )
    }
    }
}

// ─── In-Call Dial Pad ──────────────────────────────────────────────────────────

/**
 * Renders the ongoing call's Feature Buttons either as the fixed 3-per-row grid, or — when
 * Freeform is turned on in Settings → Appearance → Caller UI — at the exact custom positions
 * saved there. Positions are read-only here; editing them happens in the Settings preview.
 */
@Composable
private fun FeatureButtonsLayout(
    activeButtonIds: List<String>,
    freeformEnabled: Boolean,
    freeformPositions: Map<String, Pair<Float, Float>>,
    rowSpacing: androidx.compose.ui.unit.Dp = 20.dp,
    containerHeightScale: Float = 1.0f,
    content: @Composable (String) -> Unit
) {
    if (!freeformEnabled) {
        activeButtonIds.chunked(3).forEachIndexed { rowIndex, rowIds ->
            if (rowIndex > 0) Spacer(modifier = Modifier.height(rowSpacing))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                rowIds.forEach { id -> content(id) }
            }
        }
        return
    }

    val density = LocalDensity.current
    val rows = if (activeButtonIds.isEmpty()) 1 else ((activeButtonIds.size + 2) / 3)
    val areaHeight = ((rows * 75).dp + 160.dp * (containerHeightScale - 0.6f)).coerceAtLeast(100.dp)
    val tileWidthPx = with(density) { 76.dp.toPx() }
    val tileHeightPx = with(density) { 88.dp.toPx() }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth().height(areaHeight)) {
        val containerWidthPx = with(density) { maxWidth.toPx() }
        val containerHeightPx = with(density) { maxHeight.toPx() }

        activeButtonIds.forEachIndexed { index, id ->
            val (fx, fy) = freeformPositions[id] ?: CallButtonPrefs.defaultFreeformFraction(id, index, activeButtonIds.size)
            Box(
                modifier = Modifier.offset {
                    val cx = fx * containerWidthPx - tileWidthPx / 2f
                    val cy = fy * containerHeightPx - tileHeightPx / 2f
                    IntOffset(cx.roundToInt(), cy.roundToInt())
                }
            ) {
                content(id)
            }
        }
    }
}

@Composable
private fun InCallDialPad(
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit
) {
    val keys = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
        listOf("*" to "", "0" to "+", "#" to "")
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                row.forEach { (digit, letters) ->
                    val interaction = remember { MutableInteractionSource() }
                    val isPressed by interaction.collectIsPressedAsState()
                    val keyRadius by animateDpAsState(if (isPressed) 14.dp else 22.dp, spring(stiffness = Spring.StiffnessMedium), label = "keyR")
                    Surface(
                        onClick = { onDigit(digit) },
                        shape = RoundedCornerShape(keyRadius),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f).height(58.dp).scale(if (isPressed) 0.92f else 1f),
                        interactionSource = interaction
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(digit, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                            if (letters.isNotEmpty()) {
                                Text(letters, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        // Backspace row
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.Center) {
            Surface(
                onClick = onBackspace,
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(0.5f).height(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Backspace, null, modifier = Modifier.size(22.dp))
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ─── Add Person Bottom Sheet ───────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPersonSheet(
    context: android.content.Context,
    contactsRepo: IContactsRepository?,
    callLogRepo: ICallLogRepository?,
    onDismiss: () -> Unit,
    onPersonSelected: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    var contacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var callLogs by remember { mutableStateOf<List<CallLogEntry>>(emptyList()) }
    var dialNumber by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            contacts = contactsRepo?.getContacts() ?: emptyList()
            callLogs = callLogRepo?.getCallLogs()?.distinctBy { it.number } ?: emptyList()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp), contentAlignment = Alignment.Center) {
                Surface(shape = RoundedCornerShape(3.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), modifier = Modifier.size(width = 36.dp, height = 4.dp)) {}
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Add Person", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, null) }
            }

            if (selectedTab != 2) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder = { Text(if (selectedTab == 0) "Search call logs..." else "Search contacts...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf("Call Logs" to Icons.Default.History, "Contacts" to Icons.Default.Person, "Dial Pad" to Icons.Default.Dialpad)
                tabs.forEachIndexed { index, (label, icon) ->
                    val selected = selectedTab == index
                    val tabColor by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        spring(stiffness = Spring.StiffnessMediumLow), label = "tabColor"
                    )
                    Surface(
                        onClick = { selectedTab = index; searchQuery = "" },
                        shape = RoundedCornerShape(50.dp),
                        color = tabColor,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, null, modifier = Modifier.size(16.dp),
                                tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text(label, style = MaterialTheme.typography.labelMedium, fontSize = 11.sp,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            Box(modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 420.dp)) {
                when (selectedTab) {
                    0 -> {
                        val filtered = remember(callLogs, searchQuery) {
                            if (searchQuery.isBlank()) callLogs.take(50)
                            else callLogs.filter {
                                val name = it.name ?: ""
                                name.contains(searchQuery, ignoreCase = true) || it.number.contains(searchQuery)
                            }.take(50)
                        }
                        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                            items(filtered, key = { it.number }) { log ->
                                AddPersonRow(
                                    name = log.name?.takeIf { it != log.number } ?: log.number,
                                    subtitle = if (log.name != null && log.name != log.number) log.number else null,
                                    photoUri = log.photoUri,
                                    onClick = { onPersonSelected(log.number) }
                                )
                            }
                        }
                    }
                    1 -> {
                        val filtered = remember(contacts, searchQuery) {
                            if (searchQuery.isBlank()) contacts.take(100)
                            else contacts.filter { it.name.contains(searchQuery, ignoreCase = true) || it.phoneNumbers.any { n -> n.contains(searchQuery) } }.take(100)
                        }
                        LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                            items(filtered, key = { it.id }) { contact ->
                                AddPersonRow(
                                    name = contact.name,
                                    subtitle = contact.phoneNumbers.firstOrNull(),
                                    photoUri = contact.photoUri,
                                    onClick = { contact.phoneNumbers.firstOrNull()?.let { onPersonSelected(it) } }
                                )
                            }
                        }
                    }
                    2 -> {
                        CompactDialPad(
                            number = dialNumber,
                            onNumberChange = { dialNumber = it },
                            onCall = { if (dialNumber.isNotEmpty()) onPersonSelected(dialNumber) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddPersonRow(
    name: String,
    subtitle: String?,
    photoUri: String?,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "rowScale")

    Surface(
        onClick = { isPressed = false; onClick() },
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth().scale(scale)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RivoAvatar(name = name, photoUri = photoUri, modifier = Modifier.size(44.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Icon(Icons.Default.Call, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun CompactDialPad(
    number: String,
    onNumberChange: (String) -> Unit,
    onCall: () -> Unit
) {
    val keys = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
        listOf("*" to "", "0" to "+", "#" to "")
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = number.ifEmpty { "Enter number" },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Light,
            color = if (number.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f) else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        keys.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { (digit, letters) ->
                    val interaction = remember { MutableInteractionSource() }
                    val isPressed by interaction.collectIsPressedAsState()
                    val keyRadius by animateDpAsState(if (isPressed) 14.dp else 22.dp, spring(stiffness = Spring.StiffnessMedium), label = "keyR")
                    Surface(
                        onClick = { onNumberChange(number + digit) },
                        shape = RoundedCornerShape(keyRadius),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f).height(52.dp).scale(if (isPressed) 0.92f else 1f),
                        interactionSource = interaction
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text(digit, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Medium)
                            if (letters.isNotEmpty()) {
                                Text(letters, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = { if (number.isNotEmpty()) onNumberChange(number.dropLast(1)) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.weight(1f).height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Backspace, null, modifier = Modifier.size(22.dp))
                }
            }
            Surface(
                onClick = onCall,
                shape = RoundedCornerShape(22.dp),
                color = if (number.isNotEmpty()) Color(0xFF4CAF50) else MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.weight(2f).height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Call, null, tint = if (number.isNotEmpty()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                }
            }
        }
    }
}

// ─── Animated Call Button ───────────────────────────────────────────────────────

// Ongoing call screen — Feature Button appearance, configured in Settings → Appearance →
// Caller UI. Provided via CompositionLocalProvider around the Feature Buttons layout so
// AnimatedCallButton (used for every Feature Button + Hang Up in Freeform mode) can read it
// without threading extra parameters through every call site.
val LocalCallButtonElementSize = compositionLocalOf { CallButtonPrefs.ELEMENT_SIZE_DEFAULT }
val LocalCallButtonShowNames = compositionLocalOf { true }

@Composable
fun AnimatedCallButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean = false,
    btnColor: Color = Color.White.copy(0.12f),
    activeBtnColor: Color = Color.White,
    fgColor: Color = Color.White,
    activeFgColor: Color = Color.Black,
    labelColor: Color? = null,
    hasDropdown: Boolean = false,
    onDropdownClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val sizeScale = LocalCallButtonElementSize.current
    val showLabel = LocalCallButtonShowNames.current
    val btnSize = (68.dp * sizeScale)
    val iconSize = (26.dp * sizeScale)
    val isExpressive = isMaterialExpressive()
    val radius by animateDpAsState(if (isPressed) 16.dp * sizeScale else 32.dp * sizeScale, spring(stiffness = Spring.StiffnessMedium), label = "btnRadius")

    val buttonShape = if (isExpressive) {
        val shapeHolder = when (label.lowercase().trim()) {
            "mute", "unmute" -> PetalMaterialShapes.Sunny
            "speaker", "audio" -> PetalMaterialShapes.Cookie9Sided
            "keypad", "dialpad" -> PetalMaterialShapes.Cookie12Sided
            "hold", "resume" -> PetalMaterialShapes.Gem
            "note", "notes" -> PetalMaterialShapes.Flower
            "add person", "add call", "merge" -> PetalMaterialShapes.Clover4Leaf
            else -> PetalMaterialShapes.featureShape(btnColor)
        }
        shapeHolder.toShape()
    } else {
        RoundedCornerShape(radius)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                onClick = onClick,
                modifier = Modifier.size(btnSize).scale(if (isPressed) (if (isExpressive) 0.88f else 0.9f) else 1f),
                shape = buttonShape,
                color = if (isActive) activeBtnColor else btnColor,
                interactionSource = interaction
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = if (isActive) activeFgColor else fgColor, modifier = Modifier.size(iconSize))
                }
            }
            if (hasDropdown) {
                val arrowSize = (24.dp * sizeScale).coerceAtLeast(20.dp)
                Surface(
                    onClick = { onDropdownClick?.invoke() ?: onClick() },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 3.dp, y = 3.dp)
                        .size(arrowSize)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Switch",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size((16.dp * sizeScale).coerceAtLeast(14.dp))
                        )
                    }
                }
            }
        }
        if (showLabel) {
            Text(
                text = com.modiprincekr.thedialer.controller.util.tr(label),
                style = MaterialTheme.typography.labelMedium,
                fontFamily = MaterialTheme.typography.labelMedium.fontFamily,
                color = (labelColor ?: fgColor).copy(alpha = if (labelColor != null) labelColor.alpha * 0.7f else 0.7f),
                modifier = Modifier.padding(top = 8.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PopupSwitcherOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isSelected) {
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NewSwipeToAnswer(
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onMessage: () -> Unit = {},
    onMute: () -> Unit = {},
    showMuteButton: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.6f),
    bgColor: Color = colorLerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f),
    isPocketBlocked: () -> Boolean = { false },
    isDark: Boolean = isSystemInDarkTheme(),
    handleColor: Color? = null
) {
    val coroutineScope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val density = LocalDensity.current
    val resolvedHandleColor = handleColor ?: (if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surface)
    val handleFg = MaterialTheme.colorScheme.onSurface

    var pillWidthPx by remember { mutableFloatStateOf(0f) }
    val handleSizePx = with(density) { 72.dp.toPx() }
    val edgeGapPx    = with(density) { 9.dp.toPx() }
    val maxDrag = ((pillWidthPx - handleSizePx) / 2f - edgeGapPx)
        .coerceAtLeast(with(density) { 100.dp.toPx() })

    // Flash-fill progress for confirmed answer/decline (purely cosmetic, fired AFTER action)
    val answerFlash  = remember { Animatable(0f) }
    val declineFlash = remember { Animatable(0f) }

    // Entrance reveal — pill starts narrow (just the handle) and expands outward to both
    // sides fast and smoothly, revealing the Decline/Answer labels as it grows.
    var pillRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(120)
        pillRevealed = true
    }
    val pillWidthFraction by animateFloatAsState(
        targetValue = if (pillRevealed) 0.8f else 0.26f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "pillWidthFraction"
    )
    val pillRevealAlpha = ((pillWidthFraction - 0.26f) / (0.8f - 0.26f)).coerceIn(0f, 1f)

    // The hint only starts shortly after the entrance reveal has fully finished, so the
    // two animations never run at the same time.
    var pulseActive by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(120 + 900 + 300)
        pulseActive = true
    }

    // Hint bar — a subtle translucent capsule that grows outward from the phone-button
    // handle to the pill's edges, then retreats back into the handle, repeating on its
    // own as a recurring hint (no fading — visibility is just its width). The instant
    // the drag coming out of the handle gets close to either end of the pill, this
    // same retreat fires immediately and overrides the cycle, so it clears out of the
    // way of the answer/decline fill instead of waiting for its own timer.
    val pillInset = 98.dp * 0.075f
    val hintHeight = 98.dp - (pillInset * 2)

    var pulseCycleOn by remember { mutableStateOf(false) }
    LaunchedEffect(pulseActive) {
        if (pulseActive) {
            while (true) {
                pulseCycleOn = true
                kotlinx.coroutines.delay(700 + 1400) // grow duration + hold
                pulseCycleOn = false
                kotlinx.coroutines.delay(700 + 500)  // retreat duration + gap before next cycle
            }
        }
    }

    val hintDragFraction = if (maxDrag > 0f) (offsetX.value / maxDrag).coerceIn(-1f, 1f) else 0f
    val hintNearEnd = kotlin.math.abs(hintDragFraction) > 0.6f
    val hintTarget = if (pulseActive && pulseCycleOn && !hintNearEnd) 1f else 0f
    val hintSpec = if (hintNearEnd) tween<Float>(180, easing = FastOutSlowInEasing) else tween<Float>(700, easing = FastOutSlowInEasing)
    val pulseGrowth by animateFloatAsState(targetValue = hintTarget, animationSpec = hintSpec, label = "pulseGrowth")
    val pulseAlpha by animateFloatAsState(targetValue = hintTarget * 0.09f, animationSpec = hintSpec, label = "pulseAlpha")
    val pulseColor = if (isDark) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f) else Color.White

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 150.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Centered Quick Action Pills (Message, and optional Mute ringer)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Message quick-reply pill
            Surface(
                onClick = onMessage,
                shape = CircleShape,
                color = bgColor,
                modifier = Modifier.height(45.dp).width(if (showMuteButton) 130.dp else 140.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.ChatBubble, null, tint = labelColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(com.modiprincekr.thedialer.controller.util.tr("Message"), color = labelColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }

            if (showMuteButton) {
                Spacer(Modifier.width(16.dp))
                // Mute ringer pill
                Surface(
                    onClick = onMute,
                    shape = CircleShape,
                    color = bgColor,
                    modifier = Modifier.height(45.dp).width(130.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.VolumeOff, null, tint = labelColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(com.modiprincekr.thedialer.controller.util.tr("Mute"), color = labelColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Swipe pill, with its recurring hint pulse layered above the solid background
        // but below the labels/handle, so it's actually visible on top of the pill.
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .height(98.dp)
                    .fillMaxWidth(pillWidthFraction)
                    .clip(CircleShape)
                    .background(bgColor)
                    .onSizeChanged { pillWidthPx = it.width.toFloat() },
                contentAlignment = Alignment.Center
            ) {
            // Hint pulse — grows outward from the center (from behind the phone icon
            // handle) up to the pill's own width, inset by a small fixed margin on
            // every side (same gap as top/bottom), and fades, mirroring the entrance
            // reveal. Sized in absolute dp off the pill's real measured width, so it
            // always stays fully inside the pill's own footprint. Drawn as the first
            // child here so it layers on top of the pill's solid background.
            val hintFullWidth = with(density) { pillWidthPx.toDp() } - (pillInset * 2)
            Box(
                modifier = Modifier
                    .height(hintHeight)
                    .width((hintFullWidth.coerceAtLeast(0.dp)) * pulseGrowth)
                    .clip(CircleShape)
                    .background(pulseColor)
                    .alpha(pulseAlpha)
            )

            // Green answer fill — grows from right on confirm
            if (answerFlash.value > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(answerFlash.value)
                        .clip(CircleShape)
                        .background(Color(0xFF43A047))
                        .align(Alignment.CenterEnd)
                )
            }
            // Red decline fill — grows from left on confirm
            if (declineFlash.value > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(declineFlash.value)
                        .clip(CircleShape)
                        .background(Color(0xFFD32F2F))
                        .align(Alignment.CenterStart)
                )
            }

            // Decline / Answer labels
            val labelFade = (1f - maxOf(answerFlash.value, declineFlash.value) * 1.8f).coerceIn(0f, 1f) * pillRevealAlpha
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp).alpha(labelFade),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(com.modiprincekr.thedialer.controller.util.tr("Decline"), color = labelColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(com.modiprincekr.thedialer.controller.util.tr("Answer"),  color = labelColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            }

            // Draggable handle — the pill itself stays a fixed neutral color while
            // dragging; only the phone icon glows green/red as feedback. The icon is
            // green by default and blends to red only as the user drags toward decline.
            val isRtl = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
            val dragDirection = if (isRtl) -1f else 1f
            val dragFraction = if (maxDrag > 0f) ((offsetX.value * dragDirection) / maxDrag).coerceIn(-1f, 1f) else 0f
            val iconTint = if (dragFraction < -0.45f)
                colorLerp(Color(0xFF4CAF50), Color(0xFFF44336), ((-dragFraction - 0.45f) / 0.55f).coerceIn(0f, 1f))
            else
                Color(0xFF4CAF50)
            // Answer (positive drag towards Answer): phone icon rotates to vertical.
            // Decline (negative drag towards Decline): phone icon rotates towards horizontal/hanging up.
            val iconRotation = if (dragFraction >= 0f) {
                if (isRtl) -dragFraction * 90f else dragFraction * 90f
            } else {
                if (isRtl) -dragFraction * 135f else dragFraction * 135f
            }
            val handleAlpha = (1f - maxOf(answerFlash.value, declineFlash.value) * 2f).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .absoluteOffset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(resolvedHandleColor)
                    .alpha(handleAlpha)
                    .pointerInput(isRtl) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                coroutineScope.launch {
                                    val directedX = offsetX.value * dragDirection
                                    when {
                                        directedX >= maxDrag * 0.88f -> {
                                            // Animate fill then fire action
                                            launch { answerFlash.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
                                            kotlinx.coroutines.delay(180)
                                            onAnswer()
                                        }
                                        directedX <= -maxDrag * 0.88f -> {
                                            launch { declineFlash.animateTo(1f, tween(260, easing = FastOutSlowInEasing)) }
                                            kotlinx.coroutines.delay(180)
                                            onDecline()
                                        }
                                        else -> offsetX.animateTo(
                                            0f,
                                            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                                        )
                                    }
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                if (!isPocketBlocked()) {
                                    change.consume()
                                    coroutineScope.launch {
                                        offsetX.snapTo((offsetX.value + dragAmount).coerceIn(-maxDrag, maxDrag))
                                    }
                                } else {
                                    change.consume()
                                    coroutineScope.launch {
                                        offsetX.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                    }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Call,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(30.dp)
                        .graphicsLayer { rotationZ = iconRotation }
                )
            }
            }
        }
    }
}

private fun formatDuration(seconds: Long): String {
    val h = seconds / 3600; val m = (seconds % 3600) / 60; val s = seconds % 60
    return if (h > 0) String.format("%02d:%02d:%02d", h, m, s) else String.format("%02d:%02d", m, s)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutoRedialDialog(
    reason: String,
    phoneNumber: String,
    context: android.content.Context,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(3, 5, 10, 15)
    var selectedCount by remember { mutableIntStateOf(3) }
    var expanded by remember { mutableStateOf(false) }

    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.88f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dialogScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(220),
        label = "dialogAlpha"
    )
    LaunchedEffect(Unit) { visible = true }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth().scale(scale).alpha(alpha)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF2196F3).copy(alpha = 0.15f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Replay, null, tint = Color(0xFF2196F3), modifier = Modifier.size(22.dp))
                        }
                    }
                    Column {
                        Text("Auto Redial?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Text(
                    "Automatically redial $phoneNumber until someone answers.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Count picker
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Redial attempts", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = "$selectedCount times",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            options.forEach { count ->
                                DropdownMenuItem(
                                    text = { Text("$count times") },
                                    onClick = { selectedCount = count; expanded = false },
                                    trailingIcon = if (selectedCount == count) {
                                        { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary) }
                                    } else null
                                )
                            }
                        }
                    }
                }

                // Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onConfirm(selectedCount) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                    ) {
                        Icon(Icons.Default.Replay, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Redial")
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCallNoteBox(
    contactName: String,
    noteText: String,
    onNoteChange: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(32.dp),
                ambientColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                clip = false
            ),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 8.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.EditNote,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Call Note",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (contactName.isNotBlank()) {
                            Text(
                                text = contactName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close Note",
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = noteText,
                onValueChange = onNoteChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp, max = 260.dp),
                placeholder = {
                    Text(
                        "Add a note for this call...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                },
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(20.dp),
                minLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
private fun MaterialYouCallActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
        label = "m3BtnScale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = contentColor)
            ) { onClick() }
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Surface(
            shape = shape,
            color = containerColor,
            tonalElevation = 6.dp,
            shadowElevation = if (isPressed) 1.dp else 4.dp,
            modifier = Modifier.size(width = 64.dp, height = 64.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
fun CallWaitingCard(
    incomingContactName: String,
    incomingPhoneNumber: String,
    incomingPhotoUri: String?,
    incomingSimSlot: Int,
    showSimBadge: Boolean,
    onDecline: () -> Unit,
    onHoldAndAnswer: () -> Unit,
    onEndAndAnswer: () -> Unit
) {
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "callWaitingPulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.60f))
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(36.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 10.dp,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header chip with Dynamic Colors & Material You shape
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    tonalElevation = 2.dp,
                    modifier = Modifier.padding(bottom = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                }
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.PhoneCallback,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Incoming Call Waiting",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Avatar with Material You subtle container border
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shadowElevation = 4.dp,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RivoAvatar(
                            name = incomingContactName,
                            photoUri = incomingPhotoUri,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }

                // Contact Name
                Text(
                    text = incomingContactName.ifEmpty { "Unknown Caller" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                if (incomingPhoneNumber.isNotBlank() && incomingPhoneNumber != incomingContactName) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = incomingPhoneNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (showSimBadge && incomingSimSlot in 0..1) {
                    Spacer(modifier = Modifier.height(8.dp))
                    SimSlotBadge(
                        slot = incomingSimSlot,
                        modifier = Modifier.size(width = 22.dp, height = 25.dp)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Action buttons: 3 options with Material You dynamic color scheme & expressive squircle shapes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1. Decline (Error / Red)
                    MaterialYouCallActionButton(
                        icon = Icons.Default.CallEnd,
                        label = "Decline",
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        shape = RoundedCornerShape(24.dp),
                        onClick = {
                            performAppHaptic(context, "light")
                            onDecline()
                        }
                    )

                    // 2. End & Answer (Tertiary Container / Dynamic Accent)
                    MaterialYouCallActionButton(
                        icon = Icons.AutoMirrored.Filled.PhoneForwarded,
                        label = "End & Answer",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        shape = RoundedCornerShape(24.dp),
                        onClick = {
                            performAppHaptic(context, "light")
                            onEndAndAnswer()
                        }
                    )

                    // 3. Hold & Answer (Primary / Dynamic Green / Hero)
                    MaterialYouCallActionButton(
                        icon = Icons.Default.Call,
                        label = "Hold & Answer",
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(24.dp),
                        onClick = {
                            performAppHaptic(context, "light")
                            onHoldAndAnswer()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MaterialYouHeldCallBadge(
    heldCallName: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
        label = "swapBadgeScale"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        tonalElevation = 4.dp,
        shadowElevation = if (isPressed) 1.dp else 4.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.onSecondaryContainer)
            ) {
                performAppHaptic(context, "light")
                onClick()
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.SwapCalls,
                        contentDescription = "Swap Calls",
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = if (heldCallName.isBlank()) "1 call on hold • Tap to swap" else "$heldCallName on hold • Tap to swap",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
