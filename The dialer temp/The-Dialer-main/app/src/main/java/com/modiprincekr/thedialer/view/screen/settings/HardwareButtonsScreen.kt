package com.modiprincekr.thedialer.view.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.view.components.RivoAnimatedSection
import com.modiprincekr.thedialer.view.components.RivoExpressiveCard
import com.modiprincekr.thedialer.view.components.RivoListItem
import com.modiprincekr.thedialer.view.components.RivoSwitchListItem
import com.modiprincekr.thedialer.view.components.SettingsPillTopAppBar
import com.modiprincekr.thedialer.view.components.rivoHeadingColor
import com.modiprincekr.thedialer.view.components.settingsSearchHighlight
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import com.modiprincekr.thedialer.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue   = Color(0xFF2196F3)
private val ColorTeal   = Color(0xFF009688)
private val ColorRed    = Color(0xFFE53935)

private data class HardwareButtonOption(
    val key: String,
    val label: String,
    val description: String
)

private val volumeUpOptions = listOf(
    HardwareButtonOption("silence", "Silence ringtone", "Mute incoming ringtone and vibration"),
    HardwareButtonOption("answer",  "Answer call",      "Immediately answer the incoming call"),
    HardwareButtonOption("decline", "Decline / End call", "Reject incoming call or hang up active call"),
    HardwareButtonOption("mute",    "Toggle mute",      "Mute or unmute microphone during active call"),
    HardwareButtonOption("default", "System default",   "Adjust ringer / call volume normally")
)

private val volumeDownOptions = listOf(
    HardwareButtonOption("silence", "Silence ringtone", "Mute incoming ringtone and vibration"),
    HardwareButtonOption("answer",  "Answer call",      "Immediately answer the incoming call"),
    HardwareButtonOption("decline", "Decline / End call", "Reject incoming call or hang up active call"),
    HardwareButtonOption("speaker", "Toggle speaker",   "Switch speakerphone during active call"),
    HardwareButtonOption("default", "System default",   "Adjust ringer / call volume normally")
)

private val powerButtonOptions = listOf(
    HardwareButtonOption("default",       "System default",      "Normal power button behavior (screen off)"),
    HardwareButtonOption("silence",       "Silence ringing call","Mute ringtone while incoming call rings"),
    HardwareButtonOption("end_call",      "End / Decline call",  "Disconnect active call or decline ringing call"),
    HardwareButtonOption("answer_or_end", "Answer / End call",   "Answer when ringing, end when in call")
)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun HardwareButtonsScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val prefs = koinInject<PreferenceManager>()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var hwButtonsEnabled by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_HARDWARE_BUTTONS_ENABLED, true))
    }
    var volUpAction by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_HW_VOL_UP_RINGING, "silence") ?: "silence")
    }
    var volDownAction by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_HW_VOL_DOWN_RINGING, "silence") ?: "silence")
    }
    var powerAction by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_HW_POWER_ACTION, "default") ?: "default")
    }

    var activeDialog by remember { mutableStateOf<String?>(null) }

    fun labelForVolumeUp(key: String): String =
        volumeUpOptions.firstOrNull { it.key == key }?.label ?: "Silence ringtone"

    fun labelForVolumeDown(key: String): String =
        volumeDownOptions.firstOrNull { it.key == key }?.label ?: "Silence ringtone"

    fun labelForPower(key: String): String =
        powerButtonOptions.firstOrNull { it.key == key }?.label ?: "System default"

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Hardware Buttons",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            RivoAnimatedSection(delayMs = 0L) {
                RivoExpressiveCard {
                    RivoSwitchListItem(
                        headline = "Enable Hardware Button Shortcuts",
                        supporting = "Intercept Volume & Power keys cleanly during active or ringing calls",
                        leadingIcon = Icons.Outlined.Tune,
                        iconContainerColor = ColorBlue,
                        checked = hwButtonsEnabled,
                        modifier = Modifier.settingsSearchHighlight("hw_master_toggle", highlightedKey) { highlightedKey = null },
                        onCheckedChange = {
                            hwButtonsEnabled = it
                            prefs.setBoolean(PreferenceManager.KEY_HARDWARE_BUTTONS_ENABLED, it)
                        }
                    )
                }
            }

            RivoAnimatedSection(delayMs = 30L) {
                Column(modifier = Modifier.alpha(if (hwButtonsEnabled) 1f else 0.45f)) {
                    Text(
                        "Incoming & In-Call Shortcuts",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Volume Up ringing action",
                            supporting = labelForVolumeUp(volUpAction),
                            leadingIcon = Icons.AutoMirrored.Filled.VolumeUp,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("hw_vol_up_ringing", highlightedKey) { highlightedKey = null },
                            onClick = { if (hwButtonsEnabled) activeDialog = "vol_up" }
                        )
                        CardDivider()
                        RivoListItem(
                            headline = "Volume Down ringing action",
                            supporting = labelForVolumeDown(volDownAction),
                            leadingIcon = Icons.Outlined.VolumeDown,
                            iconContainerColor = ColorTeal,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("hw_vol_down_ringing", highlightedKey) { highlightedKey = null },
                            onClick = { if (hwButtonsEnabled) activeDialog = "vol_down" }
                        )
                        CardDivider()
                        RivoListItem(
                            headline = "Power Button Action",
                            supporting = labelForPower(powerAction),
                            leadingIcon = Icons.Outlined.PowerSettingsNew,
                            iconContainerColor = ColorRed,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("hw_power_action", highlightedKey) { highlightedKey = null },
                            onClick = { if (hwButtonsEnabled) activeDialog = "power" }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 40L) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            Icons.Outlined.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            "Hardware button shortcuts are strictly active only while a call is actively ringing or in progress. Normal system volume, power button, and ADB/Shizuku shortcuts remain untouched whenever no call is active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    activeDialog?.let { dialogType ->
        val (title, options, currentSelection) = when (dialogType) {
            "vol_up" -> Triple("Volume Up Action", volumeUpOptions, volUpAction)
            "vol_down" -> Triple("Volume Down Action", volumeDownOptions, volDownAction)
            else -> Triple("Power Button Action", powerButtonOptions, powerAction)
        }
        AlertDialog(
            onDismissRequest = { activeDialog = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { opt ->
                        val selected = currentSelection == opt.key
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    when (dialogType) {
                                        "vol_up" -> {
                                            volUpAction = opt.key
                                            prefs.setString(PreferenceManager.KEY_HW_VOL_UP_RINGING, opt.key)
                                        }
                                        "vol_down" -> {
                                            volDownAction = opt.key
                                            prefs.setString(PreferenceManager.KEY_HW_VOL_DOWN_RINGING, opt.key)
                                        }
                                        else -> {
                                            powerAction = opt.key
                                            prefs.setString(PreferenceManager.KEY_HW_POWER_ACTION, opt.key)
                                        }
                                    }
                                    activeDialog = null
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = null)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        opt.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Text(
                                        opt.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { activeDialog = null }) { Text("Close") }
            }
        )
    }
}
