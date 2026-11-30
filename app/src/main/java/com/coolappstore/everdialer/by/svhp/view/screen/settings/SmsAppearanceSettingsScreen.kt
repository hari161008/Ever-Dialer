package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.SpeakerNotes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppIconScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue     = Color(0xFF2196F3)
private val ColorAmber    = Color(0xFFFF9800)
private val ColorPurple   = Color(0xFF9C27B0)
private val ColorIndigo   = Color(0xFF3F51B5)
private val ColorTeal     = Color(0xFF009688)
private val ColorRed      = Color(0xFFE53935)

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsAppearanceSettingsScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val textSize = remember(settingsVer) {
        prefs.getFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, 16f)
    }
    val showSimInChat = remember(settingsVer) {
        prefs.isShowSimInChat(context)
    }
    val showAvatar = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)
    }
    val smsPfpShape = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_PFP_SHAPE, "circle") ?: "circle"
    }
    val showStt = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true)
    }
    val disableScreenshots = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_DISABLE_SCREENSHOTS, false)
    }
    val floatingBubble = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_BUBBLE, false)
    }
    val smsLauncherIconEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, true)
    }
    val smsAppName = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS"
    }
    val smsAppIcon = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SELECTED_APP_ICON, "default") ?: "default"
    }

    var showTextSizeDialog by remember { mutableStateOf(false) }
    var showAppNameDialog by remember { mutableStateOf(false) }
    val appNameOptions = remember { listOf("Ever SMS", "Ever Messages", "SMS", "Messages", "Chats") }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Appearance",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding()),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 1: Display & Text
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Display & Text")
                            RivoExpressiveCard {
                                Column {
                                    // Text Size
                                    RivoListItem(
                                        headline = "Message text size",
                                        supporting = when (textSize) {
                                            14f -> "Small (14sp)"
                                            16f -> "Normal (16sp)"
                                            18f -> "Large (18sp)"
                                            22f -> "Extra Large (22sp)"
                                            else -> "${textSize.toInt()}sp"
                                        },
                                        leadingIcon = Icons.Outlined.FormatSize,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showTextSizeDialog = true }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Show SIM in Chat (moved from sending/receiving)
                                    RivoSwitchListItem(
                                        headline = "Show SIM in Chat",
                                        supporting = "Show SIM 1 or SIM 2 icon beside message time",
                                        leadingIcon = Icons.Outlined.SimCard,
                                        iconContainerColor = ColorIndigo,
                                        checked = showSimInChat,
                                        onCheckedChange = { prefs.setShowSimInChat(it) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 2: Avatars
                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        Column {
                            RivoSectionHeader("Avatars")
                            RivoExpressiveCard {
                                Column {
                                    // Show Avatar
                                    RivoSwitchListItem(
                                        headline = "Show avatar",
                                        supporting = "Show contact avatars in message logs",
                                        leadingIcon = Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorPurple,
                                        checked = showAvatar,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // PFP Shape
                                    RivoListItem(
                                        headline = "PFP Shape",
                                        supporting = PfpShapeRegistry.getDisplayLabel(smsPfpShape),
                                        leadingIcon = if (smsPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = {
                                            navigator.navigate(
                                                PfpShapeChooserScreenDestination(
                                                    title = "SMS PFP Shape",
                                                    shapePrefKey = PreferenceManager.KEY_SMS_PFP_SHAPE,
                                                    animatePrefKey = PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Composer & Security
                item {
                    RivoAnimatedSection(delayMs = 60L) {
                        Column {
                            RivoSectionHeader("Composer & Security")
                            RivoExpressiveCard {
                                Column {
                                    // Speech to text button
                                    RivoSwitchListItem(
                                        headline = "Show Speech-to-Text button",
                                        supporting = "Display microphone button in message composer",
                                        leadingIcon = Icons.Outlined.Mic,
                                        iconContainerColor = ColorAmber,
                                        checked = showStt,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_STT, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Prevent Screenshots
                                    RivoSwitchListItem(
                                        headline = "Prevent screenshots",
                                        supporting = "Block screen captures and screen recording in SMS",
                                        leadingIcon = Icons.Outlined.Security,
                                        iconContainerColor = ColorRed,
                                        checked = disableScreenshots,
                                        onCheckedChange = { checked ->
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_DISABLE_SCREENSHOTS, checked)
                                        }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Floating SMS
                                    RivoSwitchListItem(
                                        headline = "Floating SMS",
                                        supporting = "Float a bubble on incoming messages to chat without leaving your current app",
                                        leadingIcon = Icons.Outlined.SpeakerNotes,
                                        iconContainerColor = ColorBlue,
                                        checked = floatingBubble,
                                        onCheckedChange = { checked ->
                                            if (checked && !Settings.canDrawOverlays(context)) {
                                                try {
                                                    val intent = Intent(
                                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                        Uri.parse("package:${context.packageName}")
                                                    )
                                                    context.startActivity(intent)
                                                } catch (_: Exception) {}
                                            }
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_FLOATING_BUBBLE, checked)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 4: App Drawer Integration
                item {
                    RivoAnimatedSection(delayMs = 80L) {
                        Column {
                            RivoSectionHeader("App Drawer Integration")
                            RivoExpressiveCard {
                                Column {
                                    // Direct App Drawer Icon for SMS
                                    RivoSwitchListItem(
                                        headline = "SMS app icon in App Drawer",
                                        supporting = "Show a dedicated icon in your app drawer to launch SMS directly",
                                        leadingIcon = Icons.Outlined.Apps,
                                        iconContainerColor = ColorIndigo,
                                        checked = smsLauncherIconEnabled,
                                        onCheckedChange = { enabled ->
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, enabled)
                                            updateSmsLauncherAlias(context, enabled, smsAppName, smsAppIcon)
                                        }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // SMS App Name
                                    RivoListItem(
                                        headline = "App name",
                                        supporting = smsAppName,
                                        leadingIcon = Icons.Outlined.Badge,
                                        iconContainerColor = if (smsLauncherIconEnabled) ColorTeal else MaterialTheme.colorScheme.surfaceVariant,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        modifier = if (!smsLauncherIconEnabled) Modifier.alpha(0.4f) else Modifier,
                                        onClick = {
                                            if (smsLauncherIconEnabled) {
                                                showAppNameDialog = true
                                            }
                                        }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // SMS App Icon
                                    val smsAppIconLabel = when (smsAppIcon) {
                                        "google" -> if (AppFeatures.isFdroidOrPlay) "Ggl" else "Google"
                                        "nothing" -> "NOTHING"
                                        "lineageos" -> if (AppFeatures.isFdroidOrPlay) "Line" else "LineageOS"
                                        "windows_phone" -> "Windows Phone"
                                        "bubble_blue" -> "Bubble Blue"
                                        "purple" -> "Purple Velvet"
                                        "amoled" -> if (AppFeatures.isFdroidOrPlay) "Black" else "GrapheneOS"
                                        "coral" -> "Coral Sunset"
                                        "neon_green" -> "Neon Mint"
                                        "yellow" -> "Yellow"
                                        else -> "Default"
                                    }
                                    RivoListItem(
                                        headline = "App icon",
                                        supporting = smsAppIconLabel,
                                        leadingIcon = Icons.Outlined.Palette,
                                        iconContainerColor = if (smsLauncherIconEnabled) ColorPurple else MaterialTheme.colorScheme.surfaceVariant,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        modifier = if (!smsLauncherIconEnabled) Modifier.alpha(0.4f) else Modifier,
                                        onClick = {
                                            if (smsLauncherIconEnabled) {
                                                navigator.navigate(SmsAppIconScreenDestination)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showTextSizeDialog) {
        val options = listOf(14f to "Small (14sp)", 16f to "Normal (16sp)", 18f to "Large (18sp)", 22f to "Extra Large (22sp)")
        AlertDialog(
            onDismissRequest = { showTextSizeDialog = false },
            title = { Text("Message Text Size") },
            text = {
                Column {
                    options.forEach { (size, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, size)
                                    showTextSizeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = textSize == size,
                                onClick = {
                                    prefs.setFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, size)
                                    showTextSizeDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontSize = size.sp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTextSizeDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showAppNameDialog) {
        AlertDialog(
            onDismissRequest = { showAppNameDialog = false },
            title = { Text("App Name in App Drawer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appNameOptions.forEach { nameOption ->
                        val isSelected = smsAppName == nameOption
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, nameOption)
                                    updateSmsLauncherAlias(context, smsLauncherIconEnabled, nameOption, smsAppIcon)
                                    showAppNameDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        prefs.setString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, nameOption)
                                        updateSmsLauncherAlias(context, smsLauncherIconEnabled, nameOption, smsAppIcon)
                                        showAppNameDialog = false
                                    }
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(nameOption, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppNameDialog = false }) { Text("Cancel") }
            }
        )
    }
}
