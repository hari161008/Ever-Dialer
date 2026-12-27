package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsPaused
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.Quickreply
import androidx.compose.material.icons.outlined.Reply
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsNotificationExtrasHelper
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue    = Color(0xFF2196F3)
private val ColorGreen   = Color(0xFF4CAF50)
private val ColorAmber   = Color(0xFFFF9800)
private val ColorPurple  = Color(0xFF9C27B0)
private val ColorIndigo  = Color(0xFF3F51B5)
private val ColorTeal    = Color(0xFF009688)
private val ColorRed     = Color(0xFFE53935)
private val ColorCyan    = Color(0xFF00BCD4)

@OptIn(ExperimentalLayoutApi::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsNotificationsSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    val notifEnabled = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_ENABLED, true) }
    val otpMode = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_MODE, "normal") ?: "normal" }
    val otpFilterSenders = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_FILTER_SENDERS, "") ?: "" }
    val otpFilterKeywords = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_FILTER_KEYWORDS, "") ?: "" }
    val otpMaskDigits = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_OTP_MASK_DIGITS, false) }
    val otpCopyAction = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_OTP_COPY_ACTION, true) }
    val otpAutoAction = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_ACTION, "none") ?: "none" }
    val otpAutoDelayMin = remember(settingsVer) { prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_DELAY_MIN, 2) }

    val lockPrivacy = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_LOCKSCREEN_PRIVACY, "show_all") ?: "show_all" }
    val unknownMode = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_UNKNOWN_MODE, "normal") ?: "normal" }
    val muteArchived = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_MUTE_ARCHIVED, false) }

    val separateChannels = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_SEPARATE_CHANNELS, false) }
    val vipFavorites = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_VIP_FAVORITES, false) }
    val keywordMute = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_KEYWORD_MUTE, "") ?: "" }
    val showSimBadge = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_SHOW_SIM_BADGE, false) }

    val hideReplyAlphanum = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_HIDE_REPLY_ALPHANUM, true) }
    val extraAction = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_EXTRA_ACTION, "delete") ?: "delete" }
    val cooldownSec = remember(settingsVer) { prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_COOLDOWN_SECONDS, 0) }
    val quietUnknown = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_QUIET_UNKNOWN, false) }
    val quietStartHour = remember(settingsVer) { prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_QUIET_START_HOUR, 22) }
    val quietEndHour = remember(settingsVer) { prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_QUIET_END_HOUR, 7) }
    val reminderMin = remember(settingsVer) { prefs.getInt(PreferenceManager.KEY_SMS_NOTIF_REMINDER_MINUTES, 0) }

    // 8 New Features States
    val otpAllowSenders = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_ALLOW_SENDERS, "") ?: "" }
    val otpAllowKeywords = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_OTP_ALLOW_KEYWORDS, "") ?: "" }
    val autoClearUnlock = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_AUTO_CLEAR_UNLOCK, false) }
    val suppressedLog = remember(settingsVer) { SmsNotificationExtrasHelper.getSuppressedLog(prefs) }
    val contactOverrides = remember(settingsVer) { SmsNotificationExtrasHelper.getContactOverrides(prefs) }
    val catPromo = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_PROMO, "normal") ?: "normal" }
    val catBanking = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_BANKING, "normal") ?: "normal" }
    val catDelivery = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_CAT_DELIVERY, "normal") ?: "normal" }
    val quickTemplatesOn = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_NOTIF_QUICK_TEMPLATES_ON, true) }
    val quickTemplates = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_NOTIF_QUICK_TEMPLATES, "Ok, On my way, Call you back")
            ?: "Ok, On my way, Call you back"
    }
    val flashBlink = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_FLASH_BLINK, "off") ?: "off" }
    val soundUriStr = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_SOUND_URI, "") ?: "" }
    val vibPattern = remember(settingsVer) { prefs.getString(PreferenceManager.KEY_SMS_NOTIF_VIBRATION_PATTERN, "default") ?: "default" }

    val ringtonePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
            } else {
                @Suppress("DEPRECATION")
                result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            }
            prefs.setString(PreferenceManager.KEY_SMS_NOTIF_SOUND_URI, pickedUri?.toString() ?: "")
        }
    }

    // Dialog states
    var showOtpModeDialog by remember { mutableStateOf(false) }
    var showOtpSendersDialog by remember { mutableStateOf(false) }
    var showOtpKeywordsDialog by remember { mutableStateOf(false) }
    var showOtpAutoDialog by remember { mutableStateOf(false) }
    var showLockPrivacyDialog by remember { mutableStateOf(false) }
    var showUnknownModeDialog by remember { mutableStateOf(false) }
    var showKeywordMuteDialog by remember { mutableStateOf(false) }
    var showExtraActionDialog by remember { mutableStateOf(false) }
    var showCooldownDialog by remember { mutableStateOf(false) }
    var showQuietHoursDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showOtpAllowSendersDialog by remember { mutableStateOf(false) }
    var showOtpAllowKeywordsDialog by remember { mutableStateOf(false) }
    var showSuppressedLogDialog by remember { mutableStateOf(false) }
    var showContactOverridesDialog by remember { mutableStateOf(false) }
    var showCategoryFilterDialog by remember { mutableStateOf(false) }
    var showQuickTemplatesDialog by remember { mutableStateOf(false) }
    var showFlashBlinkDialog by remember { mutableStateOf(false) }
    var showVibPatternDialog by remember { mutableStateOf(false) }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "SMS Notifications",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                paddingValues.calculateBottomPadding()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SettingsSearchEntryPoint(navigator = navigator)
                }

                // 1. General
                item {
                    RivoAnimatedSection(delayMs = 0L) {
                        Column {
                            RivoSectionHeader("General")
                            RivoExpressiveCard {
                                RivoSwitchListItem(
                                    headline = "SMS Notifications",
                                    supporting = if (notifEnabled) "Show notifications for incoming text messages" else "All SMS notifications are muted",
                                    leadingIcon = Icons.Outlined.Notifications,
                                    iconContainerColor = ColorBlue,
                                    checked = notifEnabled,
                                    modifier = Modifier.settingsSearchHighlight("sms_notif_enabled", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_ENABLED, it) }
                                )
                            }
                        }
                    }
                }

                if (notifEnabled) {
                    // 2. OTP & Verification
                    item {
                        RivoAnimatedSection(delayMs = 30L) {
                            Column {
                                RivoSectionHeader("OTP & Verification")
                                RivoExpressiveCard {
                                    Column {
                                        RivoListItem(
                                            headline = "OTP notification behavior",
                                            supporting = when (otpMode) {
                                                "silent" -> "Deliver silently without sound or popup"
                                                "hide_specific" -> "Hide OTPs matching specific senders or keywords"
                                                "allow_specific" -> "Only show OTPs from allowlisted senders or keywords"
                                                "hide_all" -> "Hide all OTP notifications"
                                                else -> "Normal notification"
                                            },
                                            leadingIcon = Icons.Outlined.Password,
                                            iconContainerColor = ColorPurple,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            modifier = Modifier.settingsSearchHighlight("sms_notif_otp_mode", highlightedKey) { highlightedKey = null },
                                            onClick = { showOtpModeDialog = true }
                                        )

                                        AnimatedVisibility(visible = otpMode == "hide_specific") {
                                            Column {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                RivoListItem(
                                                    headline = "Hidden OTP senders",
                                                    supporting = formatTagPreview(otpFilterSenders, "Tap to add sender IDs (e.g. HDFCBK, AMAZON)"),
                                                    leadingIcon = Icons.Outlined.FilterAlt,
                                                    iconContainerColor = ColorIndigo,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = { showOtpSendersDialog = true }
                                                )
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                RivoListItem(
                                                    headline = "Hidden OTP keywords",
                                                    supporting = formatTagPreview(otpFilterKeywords, "Tap to add keywords (e.g. login, bank, WhatsApp)"),
                                                    leadingIcon = Icons.Outlined.Tune,
                                                    iconContainerColor = ColorIndigo,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = { showOtpKeywordsDialog = true }
                                                )
                                            }
                                        }

                                        AnimatedVisibility(visible = otpMode == "allow_specific") {
                                            Column {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                RivoListItem(
                                                    headline = "Allowed OTP senders",
                                                    supporting = formatTagPreview(otpAllowSenders, "Tap to add trusted senders (e.g. HDFCBK, GOOGLE)"),
                                                    leadingIcon = Icons.Outlined.FilterAlt,
                                                    iconContainerColor = ColorGreen,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = { showOtpAllowSendersDialog = true }
                                                )
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                RivoListItem(
                                                    headline = "Allowed OTP keywords",
                                                    supporting = formatTagPreview(otpAllowKeywords, "Tap to add trusted keywords (e.g. bank, 2FA)"),
                                                    leadingIcon = Icons.Outlined.Tune,
                                                    iconContainerColor = ColorGreen,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = { showOtpAllowKeywordsDialog = true }
                                                )
                                            }
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "Mask OTP digits in preview",
                                            supporting = "Replace verification codes with •••••• in notification text",
                                            leadingIcon = Icons.Outlined.VisibilityOff,
                                            iconContainerColor = ColorTeal,
                                            checked = otpMaskDigits,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_OTP_MASK_DIGITS, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "One-tap \"Copy OTP\" button",
                                            supporting = "Show a Copy Code action instead of Reply on OTP notifications",
                                            leadingIcon = Icons.Outlined.ContentCopy,
                                            iconContainerColor = ColorGreen,
                                            checked = otpCopyAction,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_OTP_COPY_ACTION, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Auto-clear OTP",
                                            supporting = when (otpAutoAction) {
                                                "dismiss" -> "Dismiss notification after $otpAutoDelayMin min"
                                                "mark_read" -> "Dismiss & mark as read after $otpAutoDelayMin min"
                                                "delete" -> "Dismiss & delete SMS after $otpAutoDelayMin min"
                                                else -> "Off (keep until manually dismissed)"
                                            },
                                            leadingIcon = Icons.Outlined.Timer,
                                            iconContainerColor = ColorAmber,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showOtpAutoDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "Auto-dismiss OTP on unlock",
                                            supporting = "Clear active OTP notifications as soon as you unlock your phone",
                                            leadingIcon = Icons.Outlined.LockOpen,
                                            iconContainerColor = ColorBlue,
                                            checked = autoClearUnlock,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_AUTO_CLEAR_UNLOCK, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Suppressed & OTP log",
                                            supporting = if (suppressedLog.isEmpty()) "No hidden notifications logged yet"
                                                         else "${suppressedLog.size} hidden message${if (suppressedLog.size > 1) "s" else ""} logged",
                                            leadingIcon = Icons.Outlined.History,
                                            iconContainerColor = ColorIndigo,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showSuppressedLogDialog = true }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Privacy & Lock Screen
                    item {
                        RivoAnimatedSection(delayMs = 60L) {
                            Column {
                                RivoSectionHeader("Privacy & Lock Screen")
                                RivoExpressiveCard {
                                    Column {
                                        RivoListItem(
                                            headline = "Lock screen privacy",
                                            supporting = when (lockPrivacy) {
                                                "hide_content" -> "Show sender name, hide message text"
                                                "hide_all" -> "Hide sender and message on lock screen"
                                                else -> "Show sender and message content"
                                            },
                                            leadingIcon = Icons.Outlined.Lock,
                                            iconContainerColor = ColorBlue,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showLockPrivacyDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Unknown senders",
                                            supporting = when (unknownMode) {
                                                "hide_preview" -> "Hide message preview for unsaved numbers"
                                                "silent" -> "Deliver silently without sound or popup"
                                                "hide" -> "Hide all notifications from unknown senders"
                                                else -> "Normal notifications"
                                            },
                                            leadingIcon = Icons.Outlined.PersonOff,
                                            iconContainerColor = ColorAmber,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showUnknownModeDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "Mute archived chats",
                                            supporting = "Do not show notifications for archived conversations",
                                            leadingIcon = Icons.Outlined.Archive,
                                            iconContainerColor = ColorPurple,
                                            checked = muteArchived,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_MUTE_ARCHIVED, it) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Filtering & Contacts
                    item {
                        RivoAnimatedSection(delayMs = 90L) {
                            Column {
                                RivoSectionHeader("Filtering & Contacts")
                                RivoExpressiveCard {
                                    Column {
                                        RivoSwitchListItem(
                                            headline = "VIP priority for favorites",
                                            supporting = "Treat starred contacts as high-priority and allow bypassing DND",
                                            leadingIcon = Icons.Outlined.StarOutline,
                                            iconContainerColor = ColorAmber,
                                            checked = vipFavorites,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_VIP_FAVORITES, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Per-contact overrides",
                                            supporting = if (contactOverrides.isEmpty()) "No custom per-sender rules"
                                                         else "${contactOverrides.size} custom sender rule${if (contactOverrides.size > 1) "s" else ""}",
                                            leadingIcon = Icons.Outlined.PersonAdd,
                                            iconContainerColor = ColorPurple,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showContactOverridesDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Keyword mute list",
                                            supporting = formatTagPreview(keywordMute, "Tap to add words or phrases to mute"),
                                            leadingIcon = Icons.Outlined.Security,
                                            iconContainerColor = ColorRed,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showKeywordMuteDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Smart category filtering",
                                            supporting = "Promotions: $catPromo • Banking: $catBanking • Delivery: $catDelivery",
                                            leadingIcon = Icons.Outlined.Category,
                                            iconContainerColor = ColorBlue,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showCategoryFilterDialog = true }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Channels & Audio
                    item {
                        RivoAnimatedSection(delayMs = 110L) {
                            Column {
                                RivoSectionHeader("Channels & Audio")
                                RivoExpressiveCard {
                                    Column {
                                        RivoSwitchListItem(
                                            headline = "Separate notification channels",
                                            supporting = "Split Contacts, VIPs, Unknown, and OTPs into distinct Android channels",
                                            leadingIcon = Icons.Outlined.NotificationsActive,
                                            iconContainerColor = ColorCyan,
                                            checked = separateChannels,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_SEPARATE_CHANNELS, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "Show SIM badge",
                                            supporting = "Display which SIM received the message in dual-SIM phones",
                                            leadingIcon = Icons.Outlined.SimCard,
                                            iconContainerColor = ColorTeal,
                                            checked = showSimBadge,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_SHOW_SIM_BADGE, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Notification sound",
                                            supporting = if (soundUriStr.isBlank()) "System default" else "Custom ringtone selected",
                                            leadingIcon = Icons.Outlined.MusicNote,
                                            iconContainerColor = ColorCyan,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = {
                                                val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                                    if (soundUriStr.isNotBlank()) {
                                                        putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(soundUriStr))
                                                    }
                                                }
                                                ringtonePickerLauncher.launch(pickerIntent)
                                            }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Vibration pattern",
                                            supporting = when (vibPattern) {
                                                "short" -> "Short pulse"
                                                "double" -> "Double pulse"
                                                "long" -> "Long pulse"
                                                "off" -> "Off"
                                                else -> "System default"
                                            },
                                            leadingIcon = Icons.Outlined.Vibration,
                                            iconContainerColor = ColorTeal,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showVibPatternDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Flashlight blink on SMS",
                                            supporting = when (flashBlink) {
                                                "all" -> "Blink camera flash for all incoming SMS"
                                                "contacts_vip" -> "Blink only for saved contacts & VIPs"
                                                else -> "Off"
                                            },
                                            leadingIcon = Icons.Outlined.FlashlightOn,
                                            iconContainerColor = ColorAmber,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showFlashBlinkDialog = true }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 6. Actions & Timing
                    item {
                        RivoAnimatedSection(delayMs = 130L) {
                            Column {
                                RivoSectionHeader("Actions & Timing")
                                RivoExpressiveCard {
                                    Column {
                                        RivoSwitchListItem(
                                            headline = "Hide Reply for alphanumeric senders",
                                            supporting = "Omit Reply button for shortcodes and service IDs that cannot receive replies",
                                            leadingIcon = Icons.Outlined.Reply,
                                            iconContainerColor = ColorBlue,
                                            checked = hideReplyAlphanum,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_HIDE_REPLY_ALPHANUM, it) }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Third action button",
                                            supporting = when (extraAction) {
                                                "archive" -> "Archive conversation"
                                                "mute" -> "Mute sender"
                                                "block" -> "Block sender"
                                                "bubble" -> "Open floating bubble"
                                                else -> "Delete message"
                                            },
                                            leadingIcon = Icons.Outlined.TouchApp,
                                            iconContainerColor = ColorGreen,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showExtraActionDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "Quick reply templates",
                                            supporting = if (quickTemplatesOn) formatTagPreview(quickTemplates, "No templates set") else "Show preset reply chips inside notifications",
                                            leadingIcon = Icons.Outlined.Quickreply,
                                            iconContainerColor = ColorGreen,
                                            checked = quickTemplatesOn,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_QUICK_TEMPLATES_ON, it) }
                                        )
                                        AnimatedVisibility(visible = quickTemplatesOn) {
                                            Column {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                RivoListItem(
                                                    headline = "Edit quick reply templates",
                                                    supporting = formatTagPreview(quickTemplates, "Tap to add quick replies"),
                                                    leadingIcon = Icons.Outlined.Tune,
                                                    iconContainerColor = ColorGreen,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = { showQuickTemplatesDialog = true }
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Alert cooldown (anti-spam)",
                                            supporting = if (cooldownSec == 0) "Off (alert for every message)" else "Silence repeat alerts from same chat for ${cooldownSec}s",
                                            leadingIcon = Icons.Outlined.NotificationsPaused,
                                            iconContainerColor = ColorIndigo,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showCooldownDialog = true }
                                        )
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoSwitchListItem(
                                            headline = "Quiet hours for unknown senders",
                                            supporting = if (quietUnknown) {
                                                "Silenced from ${formatHour(quietStartHour)} to ${formatHour(quietEndHour)}"
                                            } else {
                                                "Automatically silence unknown senders at night"
                                            },
                                            leadingIcon = Icons.Outlined.Bedtime,
                                            iconContainerColor = ColorPurple,
                                            checked = quietUnknown,
                                            onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_NOTIF_QUIET_UNKNOWN, it) }
                                        )
                                        AnimatedVisibility(visible = quietUnknown) {
                                            Column {
                                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                                RivoListItem(
                                                    headline = "Quiet hours schedule",
                                                    supporting = "${formatHour(quietStartHour)} – ${formatHour(quietEndHour)}",
                                                    leadingIcon = Icons.Outlined.Schedule,
                                                    iconContainerColor = ColorPurple,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = { showQuietHoursDialog = true }
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                        RivoListItem(
                                            headline = "Unread message reminder",
                                            supporting = if (reminderMin == 0) "Off" else "Remind once after $reminderMin min if still unread",
                                            leadingIcon = Icons.Outlined.Schedule,
                                            iconContainerColor = ColorAmber,
                                            trailingIcon = Icons.Default.ChevronRight,
                                            onClick = { showReminderDialog = true }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Dialogs ─────────────────────────────────────────────────────────────────

    if (showOtpModeDialog) {
        RadioChoiceDialog(
            title = "OTP Notification Behavior",
            options = listOf(
                "normal" to "Normal notification",
                "silent" to "Silent (no sound or popup)",
                "hide_specific" to "Hide specific OTPs (by sender or keyword)",
                "allow_specific" to "Only show allowlisted OTPs (hide others)",
                "hide_all" to "Hide all OTP notifications"
            ),
            selected = otpMode,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_OTP_MODE, it)
                showOtpModeDialog = false
            },
            onDismiss = { showOtpModeDialog = false }
        )
    }

    if (showOtpSendersDialog) {
        TagListEditorDialog(
            title = "Hidden OTP Senders",
            hint = "Add a sender ID (e.g. HDFCBK or AMAZON) to hide its OTP alerts",
            placeholder = "e.g. HDFCBK",
            initialValue = otpFilterSenders,
            onSave = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_OTP_FILTER_SENDERS, it)
                showOtpSendersDialog = false
            },
            onDismiss = { showOtpSendersDialog = false }
        )
    }

    if (showOtpKeywordsDialog) {
        TagListEditorDialog(
            title = "Hidden OTP Keywords",
            hint = "Add a keyword (e.g. login or WhatsApp) to hide matching OTP alerts",
            placeholder = "e.g. login",
            initialValue = otpFilterKeywords,
            onSave = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_OTP_FILTER_KEYWORDS, it)
                showOtpKeywordsDialog = false
            },
            onDismiss = { showOtpKeywordsDialog = false }
        )
    }

    if (showOtpAutoDialog) {
        var tempAction by remember { mutableStateOf(otpAutoAction) }
        var tempDelay by remember { mutableStateOf(otpAutoDelayMin) }
        AlertDialog(
            onDismissRequest = { showOtpAutoDialog = false },
            title = { Text(tr("Auto-Clear OTP")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "none" to "Off",
                        "dismiss" to "Dismiss notification only",
                        "mark_read" to "Dismiss & mark SMS as read",
                        "delete" to "Dismiss & delete SMS"
                    ).forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { tempAction = key }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = tempAction == key, onClick = { tempAction = key })
                            Spacer(Modifier.width(8.dp))
                            Text(tr(label), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    if (tempAction != "none") {
                        Text(
                            tr("Delay"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 5, 10).forEach { min ->
                                FilterChip(
                                    selected = tempDelay == min,
                                    onClick = { tempDelay = min },
                                    label = { Text("${min}m") },
                                    leadingIcon = if (tempDelay == min) {
                                        { Icon(Icons.Default.Check, null, Modifier.size(16.dp)) }
                                    } else null,
                                    shape = CircleShape
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.setString(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_ACTION, tempAction)
                    prefs.setInt(PreferenceManager.KEY_SMS_NOTIF_OTP_AUTO_DELAY_MIN, tempDelay)
                    showOtpAutoDialog = false
                }) { Text(tr("Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showOtpAutoDialog = false }) { Text(tr("Cancel")) }
            }
        )
    }

    if (showLockPrivacyDialog) {
        RadioChoiceDialog(
            title = "Lock Screen Privacy",
            options = listOf(
                "show_all" to "Show sender & message",
                "hide_content" to "Show sender, hide message content",
                "hide_all" to "Hide completely on lock screen"
            ),
            selected = lockPrivacy,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_LOCKSCREEN_PRIVACY, it)
                showLockPrivacyDialog = false
            },
            onDismiss = { showLockPrivacyDialog = false }
        )
    }

    if (showUnknownModeDialog) {
        RadioChoiceDialog(
            title = "Unknown Senders",
            options = listOf(
                "normal" to "Normal notifications",
                "hide_preview" to "Hide message preview",
                "silent" to "Silent (no sound or popup)",
                "hide" to "Hide all unknown sender notifications"
            ),
            selected = unknownMode,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_UNKNOWN_MODE, it)
                showUnknownModeDialog = false
            },
            onDismiss = { showUnknownModeDialog = false }
        )
    }

    if (showKeywordMuteDialog) {
        TagListEditorDialog(
            title = "Keyword Mute List",
            hint = "Add words or phrases to silence matching SMS notifications",
            placeholder = "e.g. promo",
            initialValue = keywordMute,
            onSave = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_KEYWORD_MUTE, it)
                showKeywordMuteDialog = false
            },
            onDismiss = { showKeywordMuteDialog = false }
        )
    }

    if (showExtraActionDialog) {
        RadioChoiceDialog(
            title = "Third Action Button",
            options = listOf(
                "delete" to "Delete message",
                "archive" to "Archive conversation",
                "mute" to "Mute sender",
                "block" to "Block sender",
                "bubble" to "Open floating bubble"
            ),
            selected = extraAction,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_EXTRA_ACTION, it)
                showExtraActionDialog = false
            },
            onDismiss = { showExtraActionDialog = false }
        )
    }

    if (showCooldownDialog) {
        RadioChoiceDialog(
            title = "Alert Cooldown (Anti-Spam)",
            options = listOf(
                "0" to "Off (alert for every message)",
                "10" to "10 seconds",
                "30" to "30 seconds",
                "60" to "60 seconds"
            ),
            selected = cooldownSec.toString(),
            onSelect = {
                prefs.setInt(PreferenceManager.KEY_SMS_NOTIF_COOLDOWN_SECONDS, it.toIntOrNull() ?: 0)
                showCooldownDialog = false
            },
            onDismiss = { showCooldownDialog = false }
        )
    }

    if (showQuietHoursDialog) {
        var tempStart by remember { mutableStateOf(quietStartHour) }
        var tempEnd by remember { mutableStateOf(quietEndHour) }
        AlertDialog(
            onDismissRequest = { showQuietHoursDialog = false },
            title = { Text(tr("Quiet Hours for Unknown Senders")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(tr("Start Hour"), style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(20, 21, 22, 23, 0).forEach { h ->
                            FilterChip(
                                selected = tempStart == h,
                                onClick = { tempStart = h },
                                label = { Text(formatHour(h)) },
                                shape = CircleShape
                            )
                        }
                    }
                    Text(tr("End Hour"), style = MaterialTheme.typography.labelMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(5, 6, 7, 8, 9).forEach { h ->
                            FilterChip(
                                selected = tempEnd == h,
                                onClick = { tempEnd = h },
                                label = { Text(formatHour(h)) },
                                shape = CircleShape
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.setInt(PreferenceManager.KEY_SMS_NOTIF_QUIET_START_HOUR, tempStart)
                    prefs.setInt(PreferenceManager.KEY_SMS_NOTIF_QUIET_END_HOUR, tempEnd)
                    showQuietHoursDialog = false
                }) { Text(tr("Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showQuietHoursDialog = false }) { Text(tr("Cancel")) }
            }
        )
    }

    if (showReminderDialog) {
        RadioChoiceDialog(
            title = "Unread Message Reminder",
            options = listOf(
                "0" to "Off",
                "5" to "After 5 minutes",
                "15" to "After 15 minutes",
                "30" to "After 30 minutes"
            ),
            selected = reminderMin.toString(),
            onSelect = {
                prefs.setInt(PreferenceManager.KEY_SMS_NOTIF_REMINDER_MINUTES, it.toIntOrNull() ?: 0)
                showReminderDialog = false
            },
            onDismiss = { showReminderDialog = false }
        )
    }

    if (showOtpAllowSendersDialog) {
        TagListEditorDialog(
            title = "Allowed OTP Senders",
            hint = "Add trusted sender IDs whose OTPs should always be shown",
            placeholder = "e.g. GOOGLE",
            initialValue = otpAllowSenders,
            onSave = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_OTP_ALLOW_SENDERS, it)
                showOtpAllowSendersDialog = false
            },
            onDismiss = { showOtpAllowSendersDialog = false }
        )
    }

    if (showOtpAllowKeywordsDialog) {
        TagListEditorDialog(
            title = "Allowed OTP Keywords",
            hint = "Add trusted keywords whose OTPs should always be shown",
            placeholder = "e.g. 2FA",
            initialValue = otpAllowKeywords,
            onSave = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_OTP_ALLOW_KEYWORDS, it)
                showOtpAllowKeywordsDialog = false
            },
            onDismiss = { showOtpAllowKeywordsDialog = false }
        )
    }

    if (showSuppressedLogDialog) {
        AlertDialog(
            onDismissRequest = { showSuppressedLogDialog = false },
            title = { Text(tr("Suppressed & OTP Log")) },
            text = {
                if (suppressedLog.isEmpty()) {
                    Text(
                        tr("No hidden notifications have been logged yet."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(suppressedLog) { item ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.sender,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        item.reason,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    item.preview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (!item.otpCode.isNullOrBlank()) {
                                    TextButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("OTP", item.otpCode))
                                            Toast.makeText(
                                                context,
                                                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("OTP copied: ${item.otpCode}"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(tr("Copy ${item.otpCode}"))
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSuppressedLogDialog = false }) { Text(tr("Close")) }
            },
            dismissButton = if (suppressedLog.isNotEmpty()) {
                {
                    TextButton(onClick = {
                        SmsNotificationExtrasHelper.clearSuppressedLog(prefs)
                    }) { Text(tr("Clear")) }
                }
            } else null
        )
    }

    if (showContactOverridesDialog) {
        var newSender by remember { mutableStateOf("") }
        var newMode by remember { mutableStateOf("silent") }
        AlertDialog(
            onDismissRequest = { showContactOverridesDialog = false },
            title = { Text(tr("Per-Contact Overrides")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newSender,
                        onValueChange = { newSender = it },
                        label = { Text(tr("Phone number or sender ID")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("silent" to "Silent", "vip" to "VIP", "hide" to "Hide").forEach { (k, label) ->
                            FilterChip(
                                selected = newMode == k,
                                onClick = { newMode = k },
                                label = { Text(tr(label)) },
                                shape = CircleShape
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            if (newSender.isNotBlank()) {
                                SmsNotificationExtrasHelper.setContactOverride(prefs, newSender, newMode)
                                newSender = ""
                            }
                        }
                    ) { Text(tr("Add / Update Rule")) }

                    if (contactOverrides.isNotEmpty()) {
                        HorizontalDivider()
                        LazyColumn(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                            items(contactOverrides.entries.toList()) { (senderKey, mode) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("$senderKey ($mode)", style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = {
                                        SmsNotificationExtrasHelper.setContactOverride(prefs, senderKey, "normal")
                                    }) { Text(tr("Remove")) }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactOverridesDialog = false }) { Text(tr("Done")) }
            }
        )
    }

    if (showCategoryFilterDialog) {
        var tempPromo by remember { mutableStateOf(catPromo) }
        var tempBanking by remember { mutableStateOf(catBanking) }
        var tempDelivery by remember { mutableStateOf(catDelivery) }
        AlertDialog(
            onDismissRequest = { showCategoryFilterDialog = false },
            title = { Text(tr("Smart Category Filtering")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        Triple("Promotions", tempPromo) { v: String -> tempPromo = v },
                        Triple("Banking / Transactions", tempBanking) { v: String -> tempBanking = v },
                        Triple("Delivery Updates", tempDelivery) { v: String -> tempDelivery = v }
                    ).forEach { (label, current, onPick) ->
                        Text(tr(label), style = MaterialTheme.typography.labelMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("normal" to "Normal", "silent" to "Silent", "hide" to "Hide").forEach { (k, name) ->
                                FilterChip(
                                    selected = current == k,
                                    onClick = { onPick(k) },
                                    label = { Text(tr(name)) },
                                    shape = CircleShape
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    prefs.setString(PreferenceManager.KEY_SMS_NOTIF_CAT_PROMO, tempPromo)
                    prefs.setString(PreferenceManager.KEY_SMS_NOTIF_CAT_BANKING, tempBanking)
                    prefs.setString(PreferenceManager.KEY_SMS_NOTIF_CAT_DELIVERY, tempDelivery)
                    showCategoryFilterDialog = false
                }) { Text(tr("Save")) }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryFilterDialog = false }) { Text(tr("Cancel")) }
            }
        )
    }

    if (showQuickTemplatesDialog) {
        TagListEditorDialog(
            title = "Quick Reply Templates",
            hint = "Add preset replies (up to 5 shown as quick chips in notifications)",
            placeholder = "e.g. On my way",
            initialValue = quickTemplates,
            onSave = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_QUICK_TEMPLATES, it)
                showQuickTemplatesDialog = false
            },
            onDismiss = { showQuickTemplatesDialog = false }
        )
    }

    if (showFlashBlinkDialog) {
        RadioChoiceDialog(
            title = "Flashlight Blink on SMS",
            options = listOf(
                "off" to "Off",
                "contacts_vip" to "Contacts & VIPs only",
                "all" to "All incoming SMS"
            ),
            selected = flashBlink,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_FLASH_BLINK, it)
                showFlashBlinkDialog = false
            },
            onDismiss = { showFlashBlinkDialog = false }
        )
    }

    if (showVibPatternDialog) {
        RadioChoiceDialog(
            title = "Vibration Pattern",
            options = listOf(
                "default" to "System default",
                "short" to "Short pulse",
                "double" to "Double pulse",
                "long" to "Long pulse",
                "off" to "Off"
            ),
            selected = vibPattern,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_SMS_NOTIF_VIBRATION_PATTERN, it)
                showVibPatternDialog = false
            },
            onDismiss = { showVibPatternDialog = false }
        )
    }
}

private fun formatHour(hour24: Int): String {
    val h = hour24.coerceIn(0, 23)
    return when {
        h == 0 -> "12:00 AM"
        h < 12 -> "$h:00 AM"
        h == 12 -> "12:00 PM"
        else -> "${h - 12}:00 PM"
    }
}

@Composable
private fun RadioChoiceDialog(
    title: String,
    options: List<Pair<String, String>>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(title)) },
        text = {
            Column {
                options.forEach { (key, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(key) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selected == key, onClick = { onSelect(key) })
                        Spacer(Modifier.width(8.dp))
                        Text(tr(label), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
        }
    )
}

private fun formatTagPreview(raw: String, fallback: String): String {
    val items = raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    return if (items.isEmpty()) fallback else items.joinToString(" • ")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagListEditorDialog(
    title: String,
    hint: String,
    placeholder: String,
    initialValue: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val items = remember {
        mutableStateListOf<String>().apply {
            addAll(initialValue.split(",").map { it.trim() }.filter { it.isNotEmpty() })
        }
    }
    var input by remember { mutableStateOf("") }

    fun addCurrentInput() {
        val parts = input.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        parts.forEach { part ->
            if (items.none { it.equals(part, ignoreCase = true) }) {
                items.add(part)
            }
        }
        input = ""
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    tr(hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = { Text(tr(placeholder)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { addCurrentInput() }),
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalButton(
                        onClick = { addCurrentInput() },
                        enabled = input.isNotBlank()
                    ) {
                        Text(tr("Add"))
                    }
                }
                if (items.isEmpty()) {
                    Text(
                        tr("No items added yet"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items.forEach { tag ->
                            InputChip(
                                selected = true,
                                onClick = { items.remove(tag) },
                                label = { Text(tag) },
                                trailingIcon = {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Remove",
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                shape = CircleShape
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (input.isNotBlank()) addCurrentInput()
                onSave(items.joinToString(", "))
            }) { Text(tr("Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
        }
    )
}
