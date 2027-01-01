package com.coolappstore.everdialer.by.svhp.view.screen.settings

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Attachment
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.Mms
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingOutlinedTextField
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import androidx.compose.ui.graphics.Color
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue     = Color(0xFF2196F3)
private val ColorGreen    = Color(0xFF4CAF50)
private val ColorAmber    = Color(0xFFFF9800)
private val ColorPurple   = Color(0xFF9C27B0)
private val ColorIndigo   = Color(0xFF3F51B5)
private val ColorTeal     = Color(0xFF009688)
private val ColorCyan     = Color(0xFF00BCD4)
private val ColorBluGrey  = Color(0xFF607D8B)

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsSendingReceivingSettingsScreen(
    navigator: DestinationsNavigator
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val sendDelaySeconds = remember(settingsVer) {
        prefs.getInt(PreferenceManager.KEY_SMS_SEND_DELAY_SECONDS, 0)
    }
    val deliveryReports = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_DELIVERY_REPORTS, true)
    }
    val showSentReceivedToast = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SENT_RECEIVED_TOAST, false)
    }
    val signatureEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SIGNATURE_ENABLED, false)
    }
    val signatureText = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SIGNATURE, "") ?: ""
    }
    val stripUnicode = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_STRIP_UNICODE, false)
    }
    val longAsMms = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_LONG_AS_MMS, false)
    }
    val maxMmsSize = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_MAX_MMS_SIZE, "300KB") ?: "300KB"
    }
    val mobileOnly = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_MOBILE_ONLY, false)
    }
    val defaultSimSlot = remember(settingsVer) {
        prefs.getInt(PreferenceManager.KEY_SMS_DEFAULT_SIM_SLOT, -1)
    }

    var showSendDelayDialog by remember { mutableStateOf(false) }
    var showSignatureDialog by remember { mutableStateOf(false) }
    var showMmsSizeDialog by remember { mutableStateOf(false) }
    var showDefaultSimDialog by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val activeSims = remember {
        try {
            val hasPerm = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.READ_PHONE_STATE
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                val sm = context.getSystemService(android.content.Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? android.telephony.SubscriptionManager
                @Suppress("DEPRECATION")
                (sm?.activeSubscriptionInfoList ?: emptyList()).sortedBy { it.simSlotIndex }
            } else emptyList()
        } catch (_: Throwable) {
            emptyList()
        }
    }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Sending and Receiving",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), paddingValues.calculateBottomPadding())
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = paddingValues.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)
                }

                // Section 1: Sending Options
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Sending Options")
                            RivoExpressiveCard {
                                Column {
                                    // Delayed sending
                                    RivoListItem(
                                        headline = "Delayed sending",
                                        supporting = if (sendDelaySeconds == 0) "No delay" else "$sendDelaySeconds seconds countdown",
                                        leadingIcon = Icons.Outlined.Timer,
                                        iconContainerColor = ColorBlue,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showSendDelayDialog = true }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Signature
                                    RivoListItem(
                                        headline = "Signature",
                                        supporting = if (signatureEnabled && signatureText.isNotBlank()) signatureText else if (signatureEnabled) "Enabled (empty)" else "Disabled",
                                        leadingIcon = Icons.Outlined.Draw,
                                        iconContainerColor = ColorAmber,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showSignatureDialog = true }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Strip unicode
                                    RivoSwitchListItem(
                                        headline = "Strip unicode characters",
                                        supporting = "Convert accented characters to plain ASCII for GSM 7-bit compatibility",
                                        leadingIcon = Icons.Outlined.Translate,
                                        iconContainerColor = ColorCyan,
                                        checked = stripUnicode,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_STRIP_UNICODE, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Mobile numbers only
                                    RivoSwitchListItem(
                                        headline = "Mobile numbers only",
                                        supporting = "Filter out landlines when composing a new message",
                                        leadingIcon = Icons.Outlined.PhoneAndroid,
                                        iconContainerColor = ColorGreen,
                                        checked = mobileOnly,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_MOBILE_ONLY, it) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 2: MMS Configuration
                item {
                    RivoAnimatedSection(delayMs = 50L) {
                        Column {
                            RivoSectionHeader("MMS Configuration")
                            RivoExpressiveCard {
                                Column {
                                    // Long as MMS
                                    RivoSwitchListItem(
                                        headline = "Send long messages as MMS",
                                        supporting = "Convert messages longer than 3 SMS segments to MMS",
                                        leadingIcon = Icons.Outlined.Mms,
                                        iconContainerColor = ColorPurple,
                                        checked = longAsMms,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_LONG_AS_MMS, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Max MMS size
                                    RivoListItem(
                                        headline = "Maximum MMS size",
                                        supporting = maxMmsSize,
                                        leadingIcon = Icons.Outlined.Attachment,
                                        iconContainerColor = ColorBluGrey,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showMmsSizeDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Delivery
                item {
                    RivoAnimatedSection(delayMs = 80L) {
                        Column {
                            RivoSectionHeader("Delivery")
                            RivoExpressiveCard {
                                Column {
                                    // Delivery Reports
                                    RivoSwitchListItem(
                                        headline = "Delivery reports",
                                        supporting = "Request SMS delivery confirmation from carrier",
                                        leadingIcon = Icons.Outlined.DoneAll,
                                        iconContainerColor = ColorTeal,
                                        checked = deliveryReports,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_DELIVERY_REPORTS, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Show toast for sent and received
                                    RivoSwitchListItem(
                                        headline = "Show toast for sent and received",
                                        supporting = "Show a toast notification when a message is sent or delivered",
                                        leadingIcon = Icons.Outlined.NotificationsActive,
                                        iconContainerColor = ColorBlue,
                                        checked = showSentReceivedToast,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SENT_RECEIVED_TOAST, it) }
                                    )
                                }
                            }
                        }
                    }
                }
                // Section 4: Dual SIM
                item {
                    RivoAnimatedSection(delayMs = 110L) {
                        Column {
                            RivoSectionHeader("Dual SIM")
                            RivoExpressiveCard {
                                Column {
                                    val defaultSimLabel = when (defaultSimSlot) {
                                        0 -> "SIM 1"
                                        1 -> "SIM 2"
                                        else -> "Auto (Per conversation)"
                                    }
                                    RivoListItem(
                                        headline = "Default SIM for all conversations",
                                        supporting = defaultSimLabel,
                                        leadingIcon = Icons.Outlined.SimCard,
                                        iconContainerColor = ColorIndigo,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showDefaultSimDialog = true }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    RivoListItem(
                                        headline = "Reset SIM for all conversations",
                                        supporting = "Clear per-chat SIM overrides and apply default SIM across all chats",
                                        leadingIcon = Icons.Outlined.RestartAlt,
                                        iconContainerColor = ColorAmber,
                                        onClick = {
                                            val targetSlot = if (defaultSimSlot in 0..1) defaultSimSlot else 0
                                            val targetSubId = activeSims.firstOrNull { it.simSlotIndex == targetSlot }?.subscriptionId ?: -1
                                            prefs.resetAllSmsDefaultSim(targetSlot, targetSubId)
                                            android.widget.Toast.makeText(
                                                context,
                                                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("All SMS conversations reset to SIM ${targetSlot + 1}"),
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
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

    if (showDefaultSimDialog) {
        val options = listOf(
            -1 to "Auto (Per conversation)",
            0 to "SIM 1",
            1 to "SIM 2"
        )
        AlertDialog(
            onDismissRequest = { showDefaultSimDialog = false },
            title = { Text("Default SMS SIM") },
            text = {
                Column {
                    options.forEach { (slot, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val subId = if (slot in 0..1) {
                                        activeSims.firstOrNull { it.simSlotIndex == slot }?.subscriptionId ?: -1
                                    } else -1
                                    prefs.resetAllSmsDefaultSim(slot, subId)
                                    showDefaultSimDialog = false
                                    android.widget.Toast.makeText(
                                        context,
                                        com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default SMS SIM set to $label"),
                                        android.widget.Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = defaultSimSlot == slot, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDefaultSimDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showSendDelayDialog) {
        val options = listOf(0 to "No delay", 3 to "3 seconds", 5 to "5 seconds", 10 to "10 seconds")
        AlertDialog(
            onDismissRequest = { showSendDelayDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delayed Sending")) },
            text = {
                Column {
                    options.forEach { (sec, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setInt(PreferenceManager.KEY_SMS_SEND_DELAY_SECONDS, sec)
                                    showSendDelayDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = sendDelaySeconds == sec,
                                onClick = {
                                    prefs.setInt(PreferenceManager.KEY_SMS_SEND_DELAY_SECONDS, sec)
                                    showSendDelayDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(label), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSendDelayDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
            }
        )
    }

    if (showSignatureDialog) {
        var tempSignature by remember { mutableStateOf(signatureText) }
        var tempEnabled by remember { mutableStateOf(signatureEnabled) }

        AlertDialog(
            onDismissRequest = { showSignatureDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Message Signature")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Enable signature"), style = MaterialTheme.typography.bodyLarge)
                        com.coolappstore.everdialer.by.svhp.view.components.RivoSwitch(checked = tempEnabled, onCheckedChange = { tempEnabled = it })
                    }
                    if (tempEnabled) {
                        AnimatedTypingOutlinedTextField(
                            value = tempSignature,
                            onValueChange = { tempSignature = it },
                            placeholder = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("e.g. Sent via Ever Dialer")) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.setBoolean(PreferenceManager.KEY_SMS_SIGNATURE_ENABLED, tempEnabled)
                    prefs.setString(PreferenceManager.KEY_SMS_SIGNATURE, tempSignature)
                    showSignatureDialog = false
                }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showSignatureDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
            }
        )
    }

    if (showMmsSizeDialog) {
        val options = listOf("100KB", "200KB", "300KB", "600KB", "1MB", "2MB")
        AlertDialog(
            onDismissRequest = { showMmsSizeDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Maximum MMS Size")) },
            text = {
                Column {
                    options.forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setString(PreferenceManager.KEY_SMS_MAX_MMS_SIZE, opt)
                                    showMmsSizeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = maxMmsSize == opt,
                                onClick = {
                                    prefs.setString(PreferenceManager.KEY_SMS_MAX_MMS_SIZE, opt)
                                    showMmsSizeDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(opt), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMmsSizeDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
            }
        )
    }
}
