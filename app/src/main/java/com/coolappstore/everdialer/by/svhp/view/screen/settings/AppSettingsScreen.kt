package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.coolappstore.everdialer.by.svhp.controller.LiftTestPhase
import com.coolappstore.everdialer.by.svhp.controller.LiftToReduceVolumeManager
import com.coolappstore.everdialer.by.svhp.controller.MissedCallPopupService
import com.coolappstore.everdialer.by.svhp.controller.RaiseToAnswerManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.RainModeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RaiseToAnswerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NetworkSwitchScreenDestination
import com.ramcosta.composedestinations.generated.destinations.UssdCodesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.VolumeDndScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SwipeActionsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorGreen  = Color(0xFF4CAF50)
private val ColorTeal   = Color(0xFF009688)
private val ColorAmber  = Color(0xFFFFC107)
private val ColorBlue   = Color(0xFF2196F3)
private val ColorPink   = Color(0xFFE91E63)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun AppSettingsScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val prefs = koinInject<PreferenceManager>()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var highlightedKey by remember { mutableStateOf(highlightKey) }

    // ── Call Behavior State ───────────────────────────────────────────
    var proximityBg by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PROXIMITY_BG, true)) }
    var proximityOrientationBg by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PROXIMITY_ORIENTATION_BG, false)) }
    var slantThreshold by remember {
        mutableFloatStateOf(
            prefs.getFloat(
                PreferenceManager.KEY_PROXIMITY_ORIENTATION_SLANT_THRESHOLD,
                PreferenceManager.DEFAULT_PROXIMITY_ORIENTATION_SLANT_THRESHOLD
            )
        )
    }
    var previewWouldTurnOff by remember { mutableStateOf(false) }
    DisposableEffect(proximityOrientationBg, slantThreshold) {
        if (!proximityOrientationBg) {
            previewWouldTurnOff = false
            return@DisposableEffect onDispose { }
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
                val ax = event.values[0]; val ay = event.values[1]; val az = event.values[2]
                val normOfG = kotlin.math.sqrt(ax * ax + ay * ay + az * az)
                if (normOfG > 0f) {
                    val nx = ax / normOfG; val ny = ay / normOfG; val nz = az / normOfG
                    val inclination = Math.toDegrees(kotlin.math.atan2(nx, ny).toDouble()).toInt()
                    val angleFromFlatDeg = Math.toDegrees(kotlin.math.acos(nz.coerceIn(-1f, 1f).toDouble()))
                    val angleFromFlatOrBelow = kotlin.math.min(angleFromFlatDeg, 180.0 - angleFromFlatDeg)
                    val isSlanted = angleFromFlatOrBelow > slantThreshold.toDouble()
                    previewWouldTurnOff = isSlanted && inclination in -90..90
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sensorManager.unregisterListener(listener) }
    }
    var pocketModePrevention by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_POCKET_MODE_PREVENTION, false)) }
    var floatingCall by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_FLOATING_CALL, false)) }
    var directCallOnTap by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_DIRECT_CALL_ON_TAP, true)) }
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isProLocked = rememberIsProLocked()
    var autoSpeaker by remember(settingsVer) { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_AUTO_SPEAKER, false)) }
    var liftToReduceVolume by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME, false)) }
    var liftSensitivity by remember {
        mutableFloatStateOf(
            prefs.getFloat(
                PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME_SENSITIVITY,
                PreferenceManager.DEFAULT_LIFT_SENSITIVITY
            )
        )
    }
    var liftTargetVolume by remember {
        mutableFloatStateOf(
            prefs.getFloat(
                PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME_TARGET,
                PreferenceManager.DEFAULT_LIFT_TARGET_VOLUME
            )
        )
    }
    val liftTestStatus by LiftToReduceVolumeManager.testStatus.collectAsState()
    DisposableEffect(liftToReduceVolume) {
        if (!liftToReduceVolume) {
            LiftToReduceVolumeManager.stopTest(context)
        }
        onDispose {
            LiftToReduceVolumeManager.stopTest(context)
        }
    }
    val raiseToAnswerSupported = remember { RaiseToAnswerManager.hasRequiredSensors(context) }
    var raiseToAnswerEnabled by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_RAISE_TO_ANSWER_ENABLED, false) && raiseToAnswerSupported) }
    var rainModeEnabled by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_RAIN_MODE_ENABLED, false)) }
    var autoRedial by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_AUTO_REDIAL_ENABLED, false)) }

    // ── Missed Call Popup State ───────────────────────────────────────
    var missedCallPopupEnabled by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_MISSED_CALL_POPUP_ENABLED, false))
    }
    var quickReply1 by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_MISSED_CALL_QUICK_REPLY_1, PreferenceManager.DEFAULT_MISSED_CALL_REPLY_1) ?: "")
    }
    var quickReply2 by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_MISSED_CALL_QUICK_REPLY_2, PreferenceManager.DEFAULT_MISSED_CALL_REPLY_2) ?: "")
    }
    var quickReply3 by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_MISSED_CALL_QUICK_REPLY_3, PreferenceManager.DEFAULT_MISSED_CALL_REPLY_3) ?: "")
    }
    var customFirst by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_MISSED_CALL_CUSTOM_FIRST, false))
    }
    var alwaysShowAfterCallEnds by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ALWAYS_SHOW_MISSED_CALL_POPUP_AFTER_CALL_END, false))
    }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }

    // ── Lifecycle & Permissions ───────────────────────────────────────
    val lifecycleOwner = LocalLifecycleOwner.current
    var canDrawOverlays by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canDrawOverlays = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // ── Notes Integration State ───────────────────────────────────────
    var integrateNotes by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INTEGRATE_NOTES, true)) }
    var deleteNotesWithRecording by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_DELETE_NOTES_WITH_RECORDING, false)) }

    // ── Dialogs ───────────────────────────────────────────────────────
    if (showOverlayPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayPermissionDialog = false },
            icon = { Icon(Icons.AutoMirrored.Filled.CallMissed, null, tint = ColorAmber) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Display Over Other Apps")) },
            text = {
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("To display the missed call popup over other apps when an incoming call is missed, Ever Dialer requires the 'Display over other apps' permission."))
            },
            confirmButton = {
                Button(
                    onClick = {
                        showOverlayPermissionDialog = false
                        prefs.setBoolean(PreferenceManager.KEY_MISSED_CALL_POPUP_ENABLED, true)
                        try {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
                            try { context.startActivity(intent) } catch (_: Exception) {}
                        }
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Grant Permission"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showOverlayPermissionDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Interesting Settings !",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSearchEntryPoint(navigator = navigator)

            // ── Proximity & Screen ────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    AppSettingsSectionLabel("Proximity & Screen")
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline   = "Device Orientation with Proximity Sensor",
                            supporting = "Uses raise-to-ear orientation together with the proximity sensor to turn off the screen, preventing false screen-offs (e.g. on earpiece speaker or when opening the status bar) on phones with sensitive proximity sensors",
                            leadingIcon = Icons.Outlined.ScreenLockPortrait,
                            iconContainerColor = ColorPink,
                            checked = proximityOrientationBg,
                            modifier = Modifier.settingsSearchHighlight("proximity_orientation_bg", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                proximityOrientationBg = it
                                prefs.setBoolean(PreferenceManager.KEY_PROXIMITY_ORIENTATION_BG, it)
                            }
                        )
                        AnimatedVisibility(visible = proximityOrientationBg) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Slant sensitivity"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(
                                        onClick = {
                                            slantThreshold = PreferenceManager.DEFAULT_PROXIMITY_ORIENTATION_SLANT_THRESHOLD
                                            prefs.setFloat(PreferenceManager.KEY_PROXIMITY_ORIENTATION_SLANT_THRESHOLD, slantThreshold)
                                        }
                                    ) {
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Reset"))
                                    }
                                }
                                RivoSlider(
                                    value = 115f - slantThreshold,
                                    onValueChange = { slantThreshold = 115f - it },
                                    onValueChangeFinished = {
                                        prefs.setFloat(PreferenceManager.KEY_PROXIMITY_ORIENTATION_SLANT_THRESHOLD, slantThreshold)
                                    },
                                    valueRange = 30f..85f,
                                    steps = 10
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (previewWouldTurnOff) Color(0xFF2ECC71) else Color(0xFFE74C3C))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                            if (previewWouldTurnOff)
                                                "Live test: screen would turn OFF right now"
                                            else
                                                "Live test: screen stays ON right now"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        CardDivider()
                        RivoSwitchListItem(
                            headline   = "Proximity Sensor on in background",
                            supporting = "Turn off screen when phone is near ear during a call",
                            leadingIcon = Icons.Outlined.Sensors,
                            iconContainerColor = ColorTeal,
                            checked = proximityBg,
                            modifier = Modifier.settingsSearchHighlight("proximity_sensor_bg", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                proximityBg = it
                                prefs.setBoolean(PreferenceManager.KEY_PROXIMITY_BG, it)
                            }
                        )
                        CardDivider()
                        RivoSwitchListItem(
                            headline   = "Pocket Mode Prevention",
                            supporting = "Block accidental answer/decline when phone is in pocket",
                            leadingIcon = Icons.Outlined.Sensors,
                            iconContainerColor = ColorAmber,
                            checked = pocketModePrevention,
                            modifier = Modifier.settingsSearchHighlight("pocket_mode_prevention", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                pocketModePrevention = it
                                prefs.setBoolean(PreferenceManager.KEY_POCKET_MODE_PREVENTION, it)
                            }
                        )
                    }
                }
            }

            // ── Motion & Call Gestures ────────────────────────────────────────
            RivoAnimatedSection(delayMs = 20L) {
                Column {
                    AppSettingsSectionLabel("Motion & Call Gestures")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline   = "Raise to Answer",
                            supporting = if (!raiseToAnswerSupported)
                                "Not supported on this device"
                            else if (raiseToAnswerEnabled) "On" else "Off",
                            leadingIcon = Icons.Outlined.Vibration,
                            iconContainerColor = Color(0xFF009688),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("raise_to_answer_link", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(RaiseToAnswerScreenDestination()) }
                        )
                        CardDivider()
                        RivoListItem(
                            headline   = "Rain Mode",
                            supporting = if (rainModeEnabled) "On (Shake to answer/reject)" else "Off",
                            leadingIcon = Icons.Outlined.WaterDrop,
                            iconContainerColor = Color(0xFF0288D1),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("rain_mode_link", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(RainModeScreenDestination()) }
                        )
                        CardDivider()
                        RivoSwitchListItem(
                            headline   = "Lift to Reduce Volume",
                            supporting = "Gradually lower ringtone volume when moving the phone during an incoming call (waits until uncovered if in pocket)",
                            leadingIcon = Icons.Outlined.VolumeDown,
                            iconContainerColor = Color(0xFF7E57C2),
                            checked = liftToReduceVolume,
                            modifier = Modifier.settingsSearchHighlight("lift_to_reduce_volume", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                liftToReduceVolume = it
                                prefs.setBoolean(PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME, it)
                            }
                        )
                        AnimatedVisibility(
                            visible = liftToReduceVolume,
                            enter = expandVertically(animationSpec = tween(250)) + fadeIn(animationSpec = tween(250)),
                            exit = shrinkVertically(animationSpec = tween(200)) + fadeOut(animationSpec = tween(200))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UnboundedLiftSlider(
                                    label = "Sensitivity",
                                    value = liftSensitivity,
                                    defaultValue = PreferenceManager.DEFAULT_LIFT_SENSITIVITY,
                                    onValueChange = { liftSensitivity = it },
                                    onValueCommit = {
                                        prefs.setFloat(PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME_SENSITIVITY, it)
                                    }
                                )
                                UnboundedLiftSlider(
                                    label = "Volume",
                                    value = liftTargetVolume,
                                    defaultValue = PreferenceManager.DEFAULT_LIFT_TARGET_VOLUME,
                                    onValueChange = { liftTargetVolume = it },
                                    onValueCommit = {
                                        prefs.setFloat(PreferenceManager.KEY_LIFT_TO_REDUCE_VOLUME_TARGET, it)
                                    }
                                )
                                val isTestActive = liftTestStatus.phase == LiftTestPhase.LISTENING ||
                                    liftTestStatus.phase == LiftTestPhase.REDUCING ||
                                    liftTestStatus.phase == LiftTestPhase.COMPLETED
                                val statusMessage = when (liftTestStatus.phase) {
                                    LiftTestPhase.IDLE -> null
                                    LiftTestPhase.LISTENING -> "Playing ringtone (vol ${liftTestStatus.currentVolume}/${liftTestStatus.maxVolume}). Lift your device to test..."
                                    LiftTestPhase.REDUCING -> "Lift detected! Reducing volume: ${liftTestStatus.currentVolume} → ${liftTestStatus.targetVolume}"
                                    LiftTestPhase.COMPLETED -> "Reduced to ${liftTestStatus.currentVolume}/${liftTestStatus.maxVolume}. Restoring volume..."
                                    LiftTestPhase.SILENT_MODE -> "Device is in Silent/Vibrate mode — switch to Ring mode to test"
                                    LiftTestPhase.NO_SENSOR -> "Accelerometer sensor not available on this device"
                                }
                                if (statusMessage != null) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (liftTestStatus.phase == LiftTestPhase.REDUCING || liftTestStatus.phase == LiftTestPhase.COMPLETED) {
                                            Color(0xFF2ECC71).copy(alpha = 0.16f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = statusMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            if (isTestActive) {
                                                LiftToReduceVolumeManager.stopTest(context)
                                            } else {
                                                LiftToReduceVolumeManager.startTest(
                                                    context = context,
                                                    sensitivity = liftSensitivity,
                                                    targetVolume = liftTargetVolume
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isTestActive) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isTestActive) "Stop Test" else "Test"), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        CardDivider()
                        ProLockedContainer(
                            isLocked = isProLocked,
                            onLockedClick = {
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = proRowShape()
                        ) {
                            RivoSwitchListItem(
                                headline   = "Auto Speaker",
                                supporting = "Automatically switch to loudspeaker when phone is away from ear, and back to earpiece when near",
                                leadingIcon = Icons.Outlined.VolumeUp,
                                iconContainerColor = ColorPink,
                                checked = autoSpeaker,
                                modifier = Modifier.settingsSearchHighlight("auto_speaker", highlightedKey) { highlightedKey = null },
                                onCheckedChange = {
                                    autoSpeaker = it
                                    prefs.setBoolean(PreferenceManager.KEY_AUTO_SPEAKER, it)
                                }
                            )
                        }
                    }
                }
            }

            // ── Call Behavior & Popups ────────────────────────────────────────
            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    AppSettingsSectionLabel("Call Behavior & Popups")
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline   = "Direct Call on Tap",
                            supporting = "Tap a call log entry to call directly instead of viewing contact info",
                            leadingIcon = Icons.Outlined.Call,
                            iconContainerColor = ColorGreen,
                            checked = directCallOnTap,
                            modifier = Modifier.settingsSearchHighlight("direct_call_on_tap", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                directCallOnTap = it
                                prefs.setBoolean(PreferenceManager.KEY_DIRECT_CALL_ON_TAP, it)
                            }
                        )
                        CardDivider()
                        RivoSwitchListItem(
                            headline   = "Auto Redial",
                            supporting = "When a call is rejected, unanswered, or busy, show an option to automatically redial",
                            leadingIcon = Icons.Default.Replay,
                            iconContainerColor = Color(0xFF2196F3),
                            checked = autoRedial,
                            modifier = Modifier.settingsSearchHighlight("auto_redial", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                autoRedial = it
                                prefs.setBoolean(PreferenceManager.KEY_AUTO_REDIAL_ENABLED, it)
                            }
                        )
                        CardDivider()
                        RivoSwitchListItem(
                            headline   = "Floating Ongoing Call",
                            supporting = "Show a draggable floating bubble during calls. Requires 'Display over other apps' permission.",
                            leadingIcon = Icons.Outlined.Sensors,
                            iconContainerColor = ColorBlue,
                            checked = floatingCall,
                            modifier = Modifier.settingsSearchHighlight("floating_ongoing_call", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { newValue ->
                                if (newValue && !Settings.canDrawOverlays(context)) {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                            Uri.parse("package:${context.packageName}")
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                } else {
                                    floatingCall = newValue
                                    prefs.setBoolean(PreferenceManager.KEY_FLOATING_CALL, newValue)
                                }
                            }
                        )
                        CardDivider()
                        RivoSwitchListItem(
                            headline   = "Missed Call Popup",
                            supporting = "Show an interactive popup over other apps with caller info, quick responses, and social apps when a call is missed",
                            leadingIcon = Icons.AutoMirrored.Filled.CallMissed,
                            iconContainerColor = ColorAmber,
                            checked = missedCallPopupEnabled && canDrawOverlays,
                            modifier = Modifier.settingsSearchHighlight("missed_call_popup", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    if (!Settings.canDrawOverlays(context)) {
                                        showOverlayPermissionDialog = true
                                    } else {
                                        missedCallPopupEnabled = true
                                        prefs.setBoolean(PreferenceManager.KEY_MISSED_CALL_POPUP_ENABLED, true)
                                    }
                                } else {
                                    missedCallPopupEnabled = false
                                    prefs.setBoolean(PreferenceManager.KEY_MISSED_CALL_POPUP_ENABLED, false)
                                }
                            }
                        )
                        AnimatedVisibility(
                            visible = missedCallPopupEnabled && canDrawOverlays,
                            enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
                            exit = shrinkVertically(animationSpec = tween(250)) + fadeOut(animationSpec = tween(250))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Custom Quick Responses"),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Customize the 3 quick reply messages shown in the missed call popup. Leave a box empty to hide that response."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                AnimatedTypingOutlinedTextField(
                                    value = quickReply1,
                                    onValueChange = {
                                        quickReply1 = it
                                        prefs.setString(PreferenceManager.KEY_MISSED_CALL_QUICK_REPLY_1, it)
                                    },
                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Response 1")) },
                                    placeholder = { Text(PreferenceManager.DEFAULT_MISSED_CALL_REPLY_1) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                AnimatedTypingOutlinedTextField(
                                    value = quickReply2,
                                    onValueChange = {
                                        quickReply2 = it
                                        prefs.setString(PreferenceManager.KEY_MISSED_CALL_QUICK_REPLY_2, it)
                                    },
                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Response 2")) },
                                    placeholder = { Text(PreferenceManager.DEFAULT_MISSED_CALL_REPLY_2) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                AnimatedTypingOutlinedTextField(
                                    value = quickReply3,
                                    onValueChange = {
                                        quickReply3 = it
                                        prefs.setString(PreferenceManager.KEY_MISSED_CALL_QUICK_REPLY_3, it)
                                    },
                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Response 3")) },
                                    placeholder = { Text(PreferenceManager.DEFAULT_MISSED_CALL_REPLY_3) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            customFirst = !customFirst
                                            prefs.setBoolean(PreferenceManager.KEY_MISSED_CALL_CUSTOM_FIRST, customFirst)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = customFirst,
                                        onCheckedChange = {
                                            customFirst = it
                                            prefs.setBoolean(PreferenceManager.KEY_MISSED_CALL_CUSTOM_FIRST, it)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Put \"Type custom\" first"),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Show the custom message button first in the response list"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            alwaysShowAfterCallEnds = !alwaysShowAfterCallEnds
                                            prefs.setBoolean(PreferenceManager.KEY_ALWAYS_SHOW_MISSED_CALL_POPUP_AFTER_CALL_END, alwaysShowAfterCallEnds)
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = alwaysShowAfterCallEnds,
                                        onCheckedChange = {
                                            alwaysShowAfterCallEnds = it
                                            prefs.setBoolean(PreferenceManager.KEY_ALWAYS_SHOW_MISSED_CALL_POPUP_AFTER_CALL_END, it)
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Always show missed call popup after every call ends"),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Show popup after every call ends with only the custom response option"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            MissedCallPopupService.previewLastMissedCall(context)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Outlined.Visibility, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Preview Popup"), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── Shortcuts & Controls ──────────────────────────────────────────
            RivoAnimatedSection(delayMs = 60L) {
                Column {
                    AppSettingsSectionLabel("Shortcuts & Controls")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Swipe Actions",
                            supporting = "Configure left and right swipe gestures for Call Logs, Contacts, Call Recordings, Notes, and Messages",
                            leadingIcon = Icons.Outlined.Swipe,
                            iconContainerColor = Color(0xFF673AB7),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("swipe_actions", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(SwipeActionsScreenDestination()) }
                        )
                        if (AppFeatures.isVolumeDndAvailable) {
                            CardDivider()
                            RivoListItem(
                                headline = "Volume DND",
                                supporting = "Toggle Do Not Disturb using a volume button sequence",
                                leadingIcon = Icons.Outlined.DoNotDisturbOn,
                                iconContainerColor = Color(0xFF7C4DFF),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("volume_dnd", highlightedKey) { highlightedKey = null },
                                onClick = { navigator.navigate(VolumeDndScreenDestination()) }
                            )
                        }
                    }
                }
            }

            // ── Notes & Recordings ────────────────────────────────────────────
            if (AppFeatures.isCallRecorderAvailable) {
                RivoAnimatedSection(delayMs = 80L) {
                    Column {
                        AppSettingsSectionLabel("Notes & Recordings")
                        RivoExpressiveCard {
                            RivoSwitchListItem(
                                headline   = "Integrate Notes Section",
                                supporting = if (integrateNotes)
                                    "Call recording notes stay separate from the app's Notes section"
                                else
                                    "Call recording notes are merged into the app's Notes section",
                                leadingIcon = Icons.Default.Note,
                                iconContainerColor = Color(0xFFE53935),
                                checked = integrateNotes,
                                modifier = Modifier.settingsSearchHighlight("integrate_notes", highlightedKey) { highlightedKey = null },
                                onCheckedChange = {
                                    integrateNotes = it
                                    prefs.setBoolean(PreferenceManager.KEY_INTEGRATE_NOTES, it)
                                }
                            )
                            AnimatedVisibility(visible = integrateNotes) {
                                Column {
                                    CardDivider()
                                    RivoSwitchListItem(
                                        headline   = "Delete Notes With Recording",
                                        supporting = "Also delete the linked note in Notes when its call recording is deleted",
                                        leadingIcon = Icons.Default.DeleteSweep,
                                        iconContainerColor = Color(0xFF6D4C41),
                                        checked = deleteNotesWithRecording,
                                        modifier = Modifier.settingsSearchHighlight("delete_notes_with_recording", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = {
                                            deleteNotesWithRecording = it
                                            prefs.setBoolean(PreferenceManager.KEY_DELETE_NOTES_WITH_RECORDING, it)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Network & System ──────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 100L) {
                Column {
                    AppSettingsSectionLabel("Network & System")
                    if (AppFeatures.isNetworkSwitchAvailable) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "4G/5G Switcher",
                                supporting = "Quickly toggle your network mode",
                                leadingIcon = Icons.Outlined.SignalCellularAlt,
                                iconContainerColor = Color(0xFF00897B),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("network_switcher", highlightedKey) { highlightedKey = null },
                                onClick = {
                                    navigator.navigate(NetworkSwitchScreenDestination())
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (AppFeatures.isGhostModeAvailable) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Ghost Mode",
                                supporting = "Become unreachable for cellular calls while mobile data keeps working",
                                leadingIcon = Icons.Outlined.VisibilityOff,
                                iconContainerColor = Color(0xFF5E35B1),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("ghost_mode", highlightedKey) { highlightedKey = null },
                                onClick = {
                                    navigator.navigate(GhostModeScreenDestination())
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "USSD & Secret Codes",
                            supporting = "Carrier codes, network settings, and hardware diagnostics",
                            leadingIcon = Icons.Outlined.Key,
                            iconContainerColor = Color(0xFF009688),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("ussd_secret_codes", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(UssdCodesScreenDestination()) }
                        )
                        CardDivider()
                        RivoListItem(
                            headline = "Open System Additional Settings",
                            supporting = "Manage phone accounts in Android system settings",
                            leadingIcon = Icons.Outlined.Settings,
                            iconContainerColor = Color(0xFF607D8B),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("open_system_additional_settings", highlightedKey) { highlightedKey = null },
                            onClick = { openSystemAdditionalSettings(context) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
        }
    }
}

@Composable
private fun UnboundedLiftSlider(
    label: String,
    value: Float,
    defaultValue: Float,
    onValueChange: (Float) -> Unit,
    onValueCommit: (Float) -> Unit
) {
    var showValueDialog by remember { mutableStateOf(false) }
    var textInput by remember(value) { mutableStateOf(formatLiftSliderNumber(value)) }
    val latestValue by rememberUpdatedState(value)

    if (showValueDialog) {
        AlertDialog(
            onDismissRequest = { showValueDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Set $label")) },
            text = {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    label = { Text("$label (%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = textInput.trim().toFloatOrNull()
                        if (parsed != null && parsed.isFinite()) {
                            onValueChange(parsed)
                            onValueCommit(parsed)
                        }
                        showValueDialog = false
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Apply"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showValueDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    val sliderRange = minOf(0f, value)..maxOf(100f, value)

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            textInput = formatLiftSliderNumber(value)
                            showValueDialog = true
                        }
                ) {
                    Text(
                        text = "${formatLiftSliderNumber(value)}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                TextButton(
                    onClick = {
                        onValueChange(defaultValue)
                        onValueCommit(defaultValue)
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Reset"))
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val next = value - 5f
                    onValueChange(next)
                    onValueCommit(next)
                },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Remove,
                    contentDescription = "Decrease $label",
                    modifier = Modifier.size(18.dp)
                )
            }
            RivoSlider(
                value = value,
                onValueChange = onValueChange,
                onValueChangeFinished = { onValueCommit(latestValue) },
                valueRange = sliderRange,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val next = value + 5f
                    onValueChange(next)
                    onValueCommit(next)
                },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Increase $label",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun formatLiftSliderNumber(value: Float): String {
    val rounded = value.roundToInt()
    return if (abs(value - rounded) < 0.05f) {
        rounded.toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

@Composable
private fun AppSettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = rivoHeadingColor(),
        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
    )
}
