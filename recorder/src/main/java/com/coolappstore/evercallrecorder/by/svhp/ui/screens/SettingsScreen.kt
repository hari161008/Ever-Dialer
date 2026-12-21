/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 */

package com.coolappstore.evercallrecorder.by.svhp.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolappstore.evercallrecorder.by.svhp.R
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.data.recording.RecordingCodec
import com.coolappstore.evercallrecorder.by.svhp.data.recording.RecordingSource
import com.coolappstore.evercallrecorder.by.svhp.services.callDetection.CallDetectionMode
import com.coolappstore.evercallrecorder.by.svhp.system.permissions.PermissionChecks
import com.coolappstore.evercallrecorder.by.svhp.system.PersistentFolderPickerContract
import com.coolappstore.evercallrecorder.by.svhp.system.copyToClipboard
import com.coolappstore.evercallrecorder.by.svhp.system.openGithub
import com.coolappstore.evercallrecorder.by.svhp.system.openGithubReportIssue
import com.coolappstore.evercallrecorder.by.svhp.system.openNotificationListenerSettings
import com.coolappstore.evercallrecorder.by.svhp.system.openTelegramSupportGroup
import com.coolappstore.evercallrecorder.by.svhp.system.openTelegramChannel
import com.coolappstore.evercallrecorder.by.svhp.system.openUrlInBrowser
import com.coolappstore.evercallrecorder.by.svhp.system.storage.SafHelper
import com.coolappstore.evercallrecorder.by.svhp.system.takePersistableFolderPermission
import com.coolappstore.evercallrecorder.by.svhp.services.call.AppCallTarget
import com.coolappstore.evercallrecorder.by.svhp.ui.common.*
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.*
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.m3.LibrariesContainer
import kotlinx.coroutines.launch
import org.xmlpull.v1.XmlPullParser
import java.util.Locale

private val IconColorBlue = Color(0xFF1E88E5)
private val IconColorPurple = Color(0xFF8E24AA)
private val IconColorTeal = Color(0xFF00897B)
private val IconColorOrange = Color(0xFFFB8C00)
private val IconColorRed = Color(0xFFE53935)
private val IconColorIndigo = Color(0xFF3949AB)
private val IconColorCyan = Color(0xFF00ACC1)
private val IconColorPink = Color(0xFFD81B60)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit = {},
    onOpenWebView: (url: String, enableDownloads: Boolean, extraBottomDp: Int) -> Unit = { _, _, _ -> },
    onOpenThirdPartyAppPicker: (() -> Unit)? = null,
    enableBackHandler: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val updateTrigger by viewModel.updateTrigger.collectAsState()
    val contactPickerViewModel: ContactPickerViewModel = viewModel()
    val contactPickerState by contactPickerViewModel.contactPickerState.collectAsState()
    var showStorageChoiceDialog by remember { mutableStateOf(false) }

    val folderPickerLauncher = rememberLauncherForActivityResult(PersistentFolderPickerContract()) { uri ->
        if (uri != null) {
            context.takePersistableFolderPermission(uri)
            viewModel.preferences.setRecordingFolderUri(uri)
            viewModel.preferences.setStorageMode(AppPreferences.StorageMode.SAF_FOLDER)
        }
        viewModel.refresh()
    }
    val exportLogLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri: Uri? ->
        if (uri != null) viewModel.exportLogs(uri)
    }

    if (enableBackHandler) {
        BackHandler { onBack() }
    }
    SettingsContent(
        preferences = viewModel.preferences,
        updateTrigger = updateTrigger,
        actions = viewModel,
        contactPickerState = contactPickerState,
        onStorageClick = { showStorageChoiceDialog = true },
        onOpenContactsIncoming = { contactPickerViewModel.openContactPicker(ContactPickerType.INCOMING) },
        onOpenContactsOutgoing = { contactPickerViewModel.openContactPicker(ContactPickerType.OUTGOING) },
        onConfirmContacts = { numbers -> contactPickerViewModel.confirmContactPicker(numbers); viewModel.refresh() },
        onDismissContacts = { contactPickerViewModel.dismissContactPicker() },
        onExportLogs = { exportLogLauncher.launch("evercallrecorder_bug_report.log") },
        onBack = onBack,
        onOpenWebView = onOpenWebView,
        onOpenThirdPartyAppPicker = onOpenThirdPartyAppPicker,
        modifier = modifier
    )

    if (showStorageChoiceDialog) {
        StorageLocationDialog(
            onChooseFolder = {
                showStorageChoiceDialog = false
                folderPickerLauncher.launch(null)
            },
            onChoosePrivate = {
                viewModel.preferences.setStorageMode(AppPreferences.StorageMode.PRIVATE)
                viewModel.refresh()
                showStorageChoiceDialog = false
            },
            onDismiss = { showStorageChoiceDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    preferences: AppPreferences,
    updateTrigger: Int,
    actions: SettingsActions,
    contactPickerState: ContactPickerState?,
    onStorageClick: () -> Unit,
    onOpenContactsIncoming: () -> Unit,
    onOpenContactsOutgoing: () -> Unit,
    onConfirmContacts: (Set<String>) -> Unit,
    onDismissContacts: () -> Unit,
    onExportLogs: () -> Unit,
    onBack: () -> Unit = {},
    onOpenWebView: (url: String, enableDownloads: Boolean, extraBottomDp: Int) -> Unit = { _, _, _ -> },
    onOpenThirdPartyAppPicker: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showStandaloneAppPicker by remember { mutableStateOf(false) }
    val appRoundness = rememberRecorderAppRoundness()

    if (showStandaloneAppPicker) {
        BackHandler { showStandaloneAppPicker = false }
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Select Apps"), fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = { showStandaloneAppPicker = false }) {
                            Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { pickerPadding ->
            ThirdPartyAppPickerPage(
                topPadding = pickerPadding.calculateTopPadding(),
                bottomPadding = pickerPadding.calculateBottomPadding()
            )
        }
        return
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Settings"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val settingsListState = androidx.compose.foundation.lazy.rememberLazyListState()
        val scrollAnimEnabled = com.coolappstore.evercallrecorder.by.svhp.ui.common.rememberRivoScrollAnimationEnabled()
        com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollHapticsEffect(listState = settingsListState)
        LazyColumn(
            state = settingsListState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Categorized order: Master Switch → Notifications → Interface & Gestures → Recording & Auto-Record → Audio & 3rd-Party → Auto Delete → Security → Language → About → Debug
            item(key = "master_switch") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    CallRecordingMasterSwitchSection(preferences, updateTrigger, actions)
                }
            }
            item(key = "appearance") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    AppearanceSection(preferences, updateTrigger, actions)
                }
            }
            item(key = "recording_menu_appearance") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    RecordingMenuAppearanceSection(preferences, updateTrigger, actions)
                }
            }
            item(key = "recording") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    RecordingSection(preferences, updateTrigger, actions, onStorageClick, onOpenContactsIncoming, onOpenContactsOutgoing)
                }
            }
            item(key = "audio") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    AudioSection(
                        preferences = preferences,
                        updateTrigger = updateTrigger,
                        actions = actions,
                        onOpenThirdPartyAppPicker = {
                            if (onOpenThirdPartyAppPicker != null) {
                                onOpenThirdPartyAppPicker()
                            } else {
                                showStandaloneAppPicker = true
                            }
                        }
                    )
                }
            }
            item(key = "auto_delete") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    AutoDeleteSection(preferences, updateTrigger, actions)
                }
            }
            item(key = "security") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    SecuritySection(preferences, updateTrigger, actions)
                }
            }
            item(key = "languages") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    LanguagesSection(preferences, updateTrigger, actions)
                }
            }
            item(key = "about") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    AboutSection(versionString = actions.getAppVersion(), onShowLicenses = { showLicensesDialog = true })
                }
            }
            item(key = "debug") {
                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                    DebugSection(preferences, updateTrigger, actions, onExportLogs)
                }
            }
        }
    }

    if (showLicensesDialog) {
        Dialog(onDismissRequest = { showLicensesDialog = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(modifier = Modifier.fillMaxSize().padding(16.dp), shape = recorderScaledShape(appRoundness, 24f), color = MaterialTheme.colorScheme.surface) {
                Column {
                    Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_licenses), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(16.dp))
                    val libraries by produceLibraries(R.raw.aboutlibraries)
                    LibrariesContainer(libraries, Modifier.fillMaxSize().weight(1f), showAuthor = true, showLicenseBadges = true, showFundingBadges = false, showVersion = true, showDescription = true)
                    TextButton(onClick = { showLicensesDialog = false }, modifier = Modifier.align(Alignment.End).padding(8.dp)) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_close)) }
                }
            }
        }
    }

    contactPickerState?.let { picker ->
        ContactSelectionDialog(
            title = when (picker.type) {
                ContactPickerType.INCOMING -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_select_contacts_incoming)
                ContactPickerType.OUTGOING -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_select_contacts_outgoing)
            },
            contacts = picker.contacts,
            initialSelection = picker.selectedNumbers,
            onConfirm = onConfirmContacts,
            onDismiss = onDismissContacts
        )
    }
}

// ── Universal call recording master switch ────────────────────────────────────

@Composable
private fun CallRecordingMasterSwitchSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val context = LocalContext.current
    val enabled = remember(updateTrigger) { preferences.isCallRecordingEnabled() }
    val rivoPrefs = remember(context) { context.getSharedPreferences("rivo_prefs", android.content.Context.MODE_PRIVATE) }
    var showRecordButton by remember(updateTrigger, enabled) {
        mutableStateOf(preferences.isShowRecordButtonInCallEnabled())
    }
    DisposableEffect(rivoPrefs, enabled) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == "call_buttons_disabled" || key == "recorder_call_recording_enabled") {
                showRecordButton = preferences.isShowRecordButtonInCallEnabled()
            }
        }
        rivoPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { rivoPrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    val appRoundness = rememberRecorderAppRoundness()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = "Call Recording",
            badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        ExpressiveSegmentedColumn {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveGroupItemShape(0, 2, appRoundness),
                color = if (enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainer
            ) {
                ToggleListItem(
                    label = "Enable Call Recording",
                    description = if (enabled)
                        "Call recording is active. Turn off to fully stop all call monitoring."
                    else
                        "Off — nothing about your calls is monitored or recorded.",
                    checked = enabled,
                    onCheckedChange = {
                        actions.setCallRecordingEnabled(it)
                        showRecordButton = preferences.isShowRecordButtonInCallEnabled()
                    },
                    icon = Icons.Outlined.FiberManualRecord,
                    iconContainerColor = if (enabled) IconColorRed else MaterialTheme.colorScheme.outline
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = expressiveGroupItemShape(1, 2, appRoundness),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                ToggleListItem(
                    label = "Show Record Button in Ongoing Call Screen",
                    description = if (enabled)
                        "Displays a manual Record button during calls. Synced with Ongoing Call → Action Buttons."
                    else
                        "Turn on Enable Call Recording to show the Record button during calls.",
                    checked = enabled && showRecordButton,
                    enabled = enabled,
                    onCheckedChange = { checked ->
                        preferences.setShowRecordButtonInCallEnabled(checked)
                        showRecordButton = preferences.isShowRecordButtonInCallEnabled()
                    },
                    icon = Icons.Outlined.RadioButtonChecked,
                    iconContainerColor = IconColorOrange
                )
            }
        }
    }
}

// ── Appearance section (was Visual) ──────────────────────────────────────────

@Composable
private fun AppearanceSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val isRecordingNotificationsEnabled = remember(updateTrigger) { preferences.isRecordingNotificationsEnabled() }
    val isPostRecordingNotificationEnabled = remember(updateTrigger) { preferences.isPostRecordingFileActionsNotificationEnabled() }
    val isShowToastsEnabled  = remember(updateTrigger) { preferences.isShowToastsEnabled() }
    val isVibrationEnabled   = remember(updateTrigger) { preferences.isVibrationEnabled() }
    val appRoundness = rememberRecorderAppRoundness()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = "Notifications & Feedback",
            titleColor = MaterialTheme.colorScheme.primary
        )
        ExpressiveSegmentedColumn {
            Surface(shape = expressiveGroupItemShape(0, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_recording_notifications),
                    checked = isRecordingNotificationsEnabled,
                    onCheckedChange = { actions.setRecordingNotificationsEnabled(it) },
                    icon = Icons.Outlined.NotificationsActive,
                    iconContainerColor = IconColorBlue
                )
            }
            Surface(shape = expressiveGroupItemShape(1, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_post_recording_notification),
                    checked = isPostRecordingNotificationEnabled,
                    onCheckedChange = { actions.setPostRecordingFileActionsNotificationEnabled(it) },
                    description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_post_recording_notification_desc),
                    icon = Icons.Outlined.MarkChatRead,
                    iconContainerColor = IconColorTeal
                )
            }
            Surface(shape = expressiveGroupItemShape(2, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_show_toasts),
                    checked = isShowToastsEnabled,
                    onCheckedChange = { actions.setShowToastsEnabled(it) },
                    icon = Icons.Outlined.ChatBubbleOutline,
                    iconContainerColor = IconColorOrange
                )
            }
            Surface(shape = expressiveGroupItemShape(3, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_vibration_enabled),
                    checked = isVibrationEnabled,
                    onCheckedChange = { actions.setVibrationEnabled(it) },
                    icon = Icons.Outlined.Vibration,
                    iconContainerColor = IconColorPurple
                )
            }
        }
    }
}

// ── Appearance (Call Recording menu placement in Ever Dialer's Settings) ──────────

private data class RecordingSwipeOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private val RECORDING_SWIPE_OPTIONS = listOf(
    RecordingSwipeOption("none", "None", Icons.Outlined.Block),
    RecordingSwipeOption("select", "Select", Icons.Default.CheckBox),
    RecordingSwipeOption("share", "Share", Icons.Default.Share),
    RecordingSwipeOption("view_info", "View Info", Icons.Default.Info),
    RecordingSwipeOption("toggle_favourite", "Add/Remove Favourite", Icons.Default.Favorite),
    RecordingSwipeOption("delete", "Delete", Icons.Default.Delete)
)

@Composable
private fun RecordingMenuAppearanceSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val context = LocalContext.current
    val sharedPrefs = remember(context) { context.getSharedPreferences("rivo_prefs", android.content.Context.MODE_PRIVATE) }
    var leftActionKey by remember {
        mutableStateOf(sharedPrefs.getString("swipe_action_recordings_left", "none") ?: "none")
    }
    var rightActionKey by remember {
        mutableStateOf(sharedPrefs.getString("swipe_action_recordings_right", "none") ?: "none")
    }
    var pickerDirection by remember { mutableStateOf<String?>(null) }

    DisposableEffect(sharedPrefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
            if (key == "swipe_action_recordings_left") {
                leftActionKey = sp.getString("swipe_action_recordings_left", "none") ?: "none"
            } else if (key == "swipe_action_recordings_right") {
                rightActionKey = sp.getString("swipe_action_recordings_right", "none") ?: "none"
            }
        }
        sharedPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            sharedPrefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val showBelowUpdates = remember(updateTrigger) { preferences.isShowRecordingMenuBelowUpdatesEnabled() }
    val appRoundness = rememberRecorderAppRoundness()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = "Interface & Gestures",
            titleColor = MaterialTheme.colorScheme.primary
        )
        ExpressiveSegmentedColumn {
            Surface(shape = expressiveGroupItemShape(0, 3, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ToggleListItem(
                    label = "Show Recording Menu Below Updates",
                    description = "Normally the Call Recording menu sits below Fake Calls in Ever " +
                        "Dialer's Settings. Turn this on to move it up near the top, right below " +
                        "Updates, under its own \"Call Recording\" heading.",
                    checked = showBelowUpdates,
                    onCheckedChange = { actions.setShowRecordingMenuBelowUpdatesEnabled(it) },
                    icon = Icons.Outlined.Tune,
                    iconContainerColor = IconColorIndigo
                )
            }
            Surface(shape = expressiveGroupItemShape(1, 3, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.SwipeLeft,
                    headline = "Left Swipe Action",
                    supporting = RECORDING_SWIPE_OPTIONS.firstOrNull { it.key == leftActionKey }?.label ?: "None",
                    supportingColor = MaterialTheme.colorScheme.primary,
                    iconContainerColor = IconColorCyan,
                    onClick = { pickerDirection = "left" }
                )
            }
            Surface(shape = expressiveGroupItemShape(2, 3, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.SwipeRight,
                    headline = "Right Swipe Action",
                    supporting = RECORDING_SWIPE_OPTIONS.firstOrNull { it.key == rightActionKey }?.label ?: "None",
                    supportingColor = MaterialTheme.colorScheme.primary,
                    iconContainerColor = IconColorPink,
                    onClick = { pickerDirection = "right" }
                )
            }
        }
    }

    if (pickerDirection != null) {
        val direction = pickerDirection!!
        val isLeft = direction == "left"
        val currentKey = if (isLeft) leftActionKey else rightActionKey
        val appRoundness = rememberRecorderAppRoundness()
        AlertDialog(
            onDismissRequest = { pickerDirection = null },
            shape = recorderScaledShape(appRoundness, 28f),
            title = {
                Text(
                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(if (isLeft) "Left Swipe Action" else "Right Swipe Action"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    RECORDING_SWIPE_OPTIONS.forEach { opt ->
                        val isSelected = opt.key == currentKey
                        Surface(
                            onClick = {
                                if (isLeft) {
                                    leftActionKey = opt.key
                                    sharedPrefs.edit().putString("swipe_action_recordings_left", opt.key).apply()
                                } else {
                                    rightActionKey = opt.key
                                    sharedPrefs.edit().putString("swipe_action_recordings_right", opt.key).apply()
                                }
                                pickerDirection = null
                            },
                            shape = recorderScaledShape(appRoundness, 14f),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = opt.icon,
                                    contentDescription = null,
                                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(opt.label),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pickerDirection = null }) {
                    Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Cancel"))
                }
            }
        )
    }
}

// ── Languages section ─────────────────────────────────────────────────────────

@Composable
private fun LanguagesSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val currentLanguage = remember {
        val currentLocales = AppCompatDelegate.getApplicationLocales()
        if (currentLocales.isEmpty) "" else currentLocales[0]?.toLanguageTag() ?: ""
    }
    val languageOptions = remember(context) {
        val options = mutableListOf(OptionItem("", resources.getString(R.string.settings_language_system)))
        @SuppressLint("DiscouragedApi")
        val resId = resources.getIdentifier("_generated_res_locale_config", "xml", context.packageName)
        try {
            val parser = resources.getXml(resId)
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "locale") {
                    val localeName = parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")
                    if (localeName != null) {
                        val locale = Locale.forLanguageTag(localeName)
                        val displayName = locale.getDisplayName(locale).replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
                        options.add(OptionItem(localeName, displayName))
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) { options.add(OptionItem("en", "English (Provided as fallback)")) }
        options.distinctBy { it.key }
    }

    SettingsSection(title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_section_language), icon = Icons.Outlined.Language) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            M3DropdownField(
                label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_language),
                selected = languageOptions.find { it.key == currentLanguage } ?: languageOptions.first(),
                options = languageOptions,
                onOptionSelected = { actions.setAppLanguage(it.key) }
            )
        }
    }
}

// ── About section ─────────────────────────────────────────────────────────────

@Composable
private fun AboutSection(versionString: String, onShowLicenses: () -> Unit) {
    val context = LocalContext.current
    val appRoundness = rememberRecorderAppRoundness()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_section_about),
            titleColor = MaterialTheme.colorScheme.primary
        )
        ExpressiveSegmentedColumn {
            Surface(shape = expressiveGroupItemShape(0, 5, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.Storage,
                    headline = versionString,
                    supporting = "Native Shell Recording Engine",
                    iconContainerColor = IconColorTeal
                )
            }
            Surface(shape = expressiveGroupItemShape(1, 5, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.Description,
                    headline = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_view_licenses),
                    iconContainerColor = IconColorIndigo,
                    onClick = onShowLicenses
                )
            }
            Surface(shape = expressiveGroupItemShape(2, 5, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.Code,
                    headline = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_open_github),
                    supporting = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_open_github_description),
                    iconContainerColor = IconColorPurple,
                    onClick = { context.openGithub() }
                )
            }
            Surface(shape = expressiveGroupItemShape(3, 5, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.Forum,
                    headline = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_telegram_support),
                    supporting = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_telegram_support_description),
                    iconContainerColor = IconColorBlue,
                    onClick = { context.openTelegramSupportGroup() }
                )
            }
            Surface(shape = expressiveGroupItemShape(4, 5, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.Campaign,
                    headline = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_telegram_channel),
                    supporting = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_telegram_channel_description),
                    iconContainerColor = IconColorCyan,
                    onClick = { context.openTelegramChannel() }
                )
            }
        }
    }
}

// ── Recording section ─────────────────────────────────────────────────────────

@Composable
private fun RecordingSection(
    preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions,
    onStorageClick: () -> Unit, onOpenContactsIncoming: () -> Unit, onOpenContactsOutgoing: () -> Unit
) {
    val context = LocalContext.current
    val storageMode          = remember(updateTrigger) { preferences.getStorageMode() }
    val recordingFolderLabel = remember(updateTrigger) { SafHelper.getFolderDisplayNameOrNull(context, preferences.getRecordingFolderUri()) }
    val fileNameFormat       = remember(updateTrigger) { preferences.getFileNameTemplate() }
    val autoRecordIncoming   = remember(updateTrigger) { preferences.isAutoRecordIncomingEnabled() }
    val autoRecordOutgoing   = remember(updateTrigger) { preferences.isAutoRecordOutgoingEnabled() }
    val ignoreAnonymousIncoming    = remember(updateTrigger) { preferences.isIgnoreAnonymousIncomingEnabled() }
    val ignoreCrossCountryIncoming = remember(updateTrigger) { preferences.isIgnoreCrossCountryIncomingEnabled() }
    val ignoreContactsModeIncoming = remember(updateTrigger) { preferences.getIgnoreContactsModeIncoming() }
    val ignoreContactsModeOutgoing = remember(updateTrigger) { preferences.getIgnoreContactsModeOutgoing() }
    val callDetectionMode = remember(updateTrigger) { preferences.getCallDetectionMode() }
    var hasManageOngoingCallsPermission by remember(updateTrigger) { mutableStateOf(actions.hasManageOngoingCallsPermission()) }
    var isGrantingPermission by remember { mutableStateOf(false) }
    val ignoreCrossCountryOutgoing = remember(updateTrigger) { preferences.isIgnoreCrossCountryOutgoingEnabled() }
    val ignoredContactsIncomingCount = remember(updateTrigger) { preferences.getIgnoredContactsIncoming().size }
    val ignoredContactsOutgoingCount = remember(updateTrigger) { preferences.getIgnoredContactsOutgoing().size }
    var showFileNameFormatDialog by remember { mutableStateOf(false) }

    val recordOnAnswer = remember(updateTrigger) { preferences.isRecordOnAnswerEnabled() }

    val appLockEnabled = remember(updateTrigger) { preferences.isAppLockEnabled() }
    val appLockMethod  = remember(updateTrigger) { preferences.getAppLockMethod() }
    var showAppLockSetupDialog by remember { mutableStateOf(false) }
    var showAppLockVerifyDialog by remember { mutableStateOf(false) }
    var pendingAfterAppLockVerify by remember { mutableStateOf<(() -> Unit)?>(null) }


    val storageSupportingText = when (storageMode) {
        AppPreferences.StorageMode.PRIVATE    -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_mode_private_label)
        AppPreferences.StorageMode.SAF_FOLDER -> recordingFolderLabel ?: com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_tap_to_select_folder)
        null                                   -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_tap_to_select_folder)
    }
    val storageIcon = if (storageMode == AppPreferences.StorageMode.PRIVATE) Icons.Outlined.Lock else Icons.Outlined.Folder

    val appRoundness = rememberRecorderAppRoundness()
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = "Recording Behaviour & Storage",
            titleColor = MaterialTheme.colorScheme.primary
        )
        ExpressiveSegmentedColumn {
            Surface(shape = expressiveGroupItemShape(0, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_record_on_answer),
                    description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_record_on_answer_desc),
                    checked = recordOnAnswer,
                    onCheckedChange = { actions.setRecordOnAnswer(it) },
                    icon = Icons.Outlined.PhoneCallback,
                    iconContainerColor = IconColorTeal
                )
            }
            Surface(shape = expressiveGroupItemShape(1, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                ListItem(
                    modifier = Modifier.clickable {
                        if (appLockEnabled) {
                            pendingAfterAppLockVerify = { showAppLockSetupDialog = true }
                            showAppLockVerifyDialog = true
                        } else {
                            showAppLockSetupDialog = true
                        }
                    },
                    leadingContent = {
                        Crossfade(targetState = appLockEnabled, label = "appLockRowIcon") { enabled ->
                            ExpressiveIconBadge(
                                icon = if (enabled) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                                containerColor = if (enabled) IconColorPink else IconColorIndigo
                            )
                        }
                    },
                    headlineContent = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("App Lock"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium) },
                    supportingContent = {
                        Text(
                            text = if (appLockEnabled) "Protected with ${appLockMethodLabel(appLockMethod)}" else "Off · tap to set up",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (appLockEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingContent = {
                        ExpressiveSwitch(
                            checked = appLockEnabled,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    showAppLockSetupDialog = true
                                } else {
                                    pendingAfterAppLockVerify = { actions.disableAppLock() }
                                    showAppLockVerifyDialog = true
                                }
                            }
                        )
                    },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                )
            }
            Surface(shape = expressiveGroupItemShape(2, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = storageIcon,
                    headline = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_recording_folder_label),
                    supporting = storageSupportingText,
                    supportingColor = MaterialTheme.colorScheme.primary,
                    iconContainerColor = IconColorOrange,
                    onClick = onStorageClick
                )
            }
            Surface(shape = expressiveGroupItemShape(3, 4, appRoundness), color = MaterialTheme.colorScheme.surfaceContainer) {
                SectionListItem(
                    icon = Icons.Outlined.DriveFileRenameOutline,
                    headline = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_file_name_template),
                    supporting = fileNameFormat,
                    supportingColor = MaterialTheme.colorScheme.primary,
                    iconContainerColor = IconColorBlue,
                    onClick = { showFileNameFormatDialog = true }
                )
            }
        }
    }

    // Call detection method
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_call_detection_method),
            icon = Icons.Outlined.SettingsPhone,
            badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            titleColor = MaterialTheme.colorScheme.secondary
        )
        Surface(modifier = Modifier.fillMaxWidth(), shape = recorderScaledShape(appRoundness, 24f), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val detectionOptions = CallDetectionMode.entries
                    .filter { it.isSupportedOnCurrentApi() }
                    .map { mode ->
                        OptionItem(
                            mode.key,
                            com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(mode.titleResId),
                            description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(mode.descriptionResId)
                        )
                    }
                M3DropdownField(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_call_detection_method),
                    selected = detectionOptions.find { it.key == callDetectionMode.key } ?: detectionOptions.first(),
                    options = detectionOptions,
                    onOptionSelected = { actions.setCallDetectionMode(CallDetectionMode.fromKey(it.key)) }
                )
                AnimatedVisibility(visible = callDetectionMode == CallDetectionMode.InCallService, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clickable(enabled = !hasManageOngoingCallsPermission && !isGrantingPermission) {
                                isGrantingPermission = true
                                actions.grantInCallServicePermission { granted ->
                                    hasManageOngoingCallsPermission = granted
                                    isGrantingPermission = false
                                }
                            }
                    ) {
                        Icon(
                            imageVector = if (hasManageOngoingCallsPermission) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
                            contentDescription = null,
                            tint = if (hasManageOngoingCallsPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when {
                                hasManageOngoingCallsPermission -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_call_detection_permission_granted)
                                isGrantingPermission -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_call_detection_grant_permission)
                                else -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_call_detection_permission_missing)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasManageOngoingCallsPermission) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    // Incoming
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_auto_record_incoming),
            icon = Icons.Rounded.CallReceived,
            badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Surface(modifier = Modifier.fillMaxWidth(), shape = recorderScaledShape(appRoundness, 24f), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ToggleListItem(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_auto_record_incoming), checked = autoRecordIncoming, onCheckedChange = { actions.setAutoRecordIncoming(it) })
                AnimatedVisibility(visible = autoRecordIncoming, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Column {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleListItem(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_anonymous_incoming), checked = ignoreAnonymousIncoming, onCheckedChange = { actions.setIgnoreAnonymousIncoming(it) })
                        ToggleListItem(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_cross_country_incoming), checked = ignoreCrossCountryIncoming, onCheckedChange = { actions.setIgnoreCrossCountryIncoming(it) })
                        IgnoreContactsOptions(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_contacts_incoming), selectedEnum = ignoreContactsModeIncoming, selectedCount = ignoredContactsIncomingCount, onSelected = { actions.setIgnoreContactsModeIncoming(it) }, onSelectContacts = onOpenContactsIncoming)
                    }
                }
            }
        }
    }

    // Outgoing
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(
            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_auto_record_outgoing),
            icon = Icons.Rounded.CallMade,
            badgeContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            titleColor = MaterialTheme.colorScheme.tertiary
        )
        Surface(modifier = Modifier.fillMaxWidth(), shape = recorderScaledShape(appRoundness, 24f), color = MaterialTheme.colorScheme.surfaceContainer) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ToggleListItem(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_auto_record_outgoing), checked = autoRecordOutgoing, onCheckedChange = { actions.setAutoRecordOutgoing(it) })
                AnimatedVisibility(visible = autoRecordOutgoing, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Column {
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleListItem(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_cross_country_outgoing), checked = ignoreCrossCountryOutgoing, onCheckedChange = { actions.setIgnoreCrossCountryOutgoing(it) })
                        IgnoreContactsOptions(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_contacts_outgoing), selectedEnum = ignoreContactsModeOutgoing, selectedCount = ignoredContactsOutgoingCount, onSelected = { actions.setIgnoreContactsModeOutgoing(it) }, onSelectContacts = onOpenContactsOutgoing)
                    }
                }
            }
        }
    }
    }

    if (showFileNameFormatDialog) {
        FileNameFormatDialog(initialFormat = fileNameFormat, onConfirm = { format -> actions.setFileNameTemplate(format); showFileNameFormatDialog = false }, onDismiss = { showFileNameFormatDialog = false })
    }



    if (showAppLockSetupDialog) {
        AppLockSetupDialog(
            onSetPin = { pin -> actions.setAppLockPin(pin) },
            onSetPassword = { password -> actions.setAppLockPassword(password) },
            onSetBiometric = { actions.setAppLockBiometric() },
            onDismiss = { showAppLockSetupDialog = false }
        )
    }

    if (showAppLockVerifyDialog) {
        AppLockVerifyDialog(
            method = appLockMethod,
            onVerifySecret = { secret -> actions.verifyAppLockSecret(secret) },
            onVerified = {
                showAppLockVerifyDialog = false
                val pending = pendingAfterAppLockVerify
                pendingAfterAppLockVerify = null
                pending?.invoke()
            },
            onDismiss = {
                showAppLockVerifyDialog = false
                pendingAfterAppLockVerify = null
            }
        )
    }
}

// ── Auto Delete section ───────────────────────────────────────────────────────

@Composable
private fun AutoDeleteSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    var timeEnabled  by remember(updateTrigger) { mutableStateOf(preferences.isAutoDeleteByTimeEnabled()) }
    var timeValue    by remember(updateTrigger) { mutableStateOf(preferences.getAutoDeleteByTimeValue().toString()) }
    var timeUnit     by remember(updateTrigger) { mutableStateOf(preferences.getAutoDeleteByTimeUnit()) }
    var spaceEnabled by remember(updateTrigger) { mutableStateOf(preferences.isAutoDeleteBySpaceEnabled()) }
    var spaceValue   by remember(updateTrigger) { mutableStateOf(preferences.getAutoDeleteBySpaceValue().toString()) }
    var spaceUnit    by remember(updateTrigger) { mutableStateOf(preferences.getAutoDeleteBySpaceUnit()) }
    val appRoundness = rememberRecorderAppRoundness()

    SettingsSection(title = "Auto Delete", icon = Icons.Outlined.DeleteSweep) {

        // ── Time-based sub-section ─────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ExpressiveIconBadge(
                    icon = Icons.Outlined.Timer,
                    containerColor = IconColorOrange
                )
                Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Auto Delete With Respect To Time"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                ExpressiveSwitch(
                    checked = timeEnabled,
                    onCheckedChange = { timeEnabled = it; actions.setAutoDeleteByTimeEnabled(it) }
                )
            }
            AnimatedVisibility(
                visible = timeEnabled,
                enter = expandVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeIn(tween(220)),
                exit  = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp, bottom = 4.dp)) {
                    Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete recordings older than:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = timeValue,
                            onValueChange = { v ->
                                val d = v.filter { it.isDigit() }.take(5)
                                timeValue = d
                                d.toIntOrNull()?.let { actions.setAutoDeleteByTimeValue(it) }
                            },
                            modifier = Modifier.width(88.dp),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            shape = recorderScaledShape(appRoundness, 14f),
                            label = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Amount"), style = MaterialTheme.typography.labelSmall) }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("hours", "days").forEach { opt ->
                                val sel = timeUnit == opt
                                Surface(
                                    onClick = { timeUnit = opt; actions.setAutoDeleteByTimeUnit(opt) },
                                    shape = recorderScaledShape(appRoundness, 20f),
                                    color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = if (sel) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Box(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), Alignment.Center) {
                                        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(opt.replaceFirstChar { it.uppercase() }), style = MaterialTheme.typography.labelMedium, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    if (timeValue.toIntOrNull() != null && timeValue.isNotBlank()) {
                        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Recordings older than $timeValue ${timeUnit} will be deleted on next app open"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

        // ── Space-based sub-section ────────────────────────────────────────
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ExpressiveIconBadge(
                    icon = Icons.Outlined.Storage,
                    containerColor = IconColorTeal
                )
                Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Auto Delete With Respect To Space"), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                ExpressiveSwitch(
                    checked = spaceEnabled,
                    onCheckedChange = { spaceEnabled = it; actions.setAutoDeleteBySpaceEnabled(it) }
                )
            }
            AnimatedVisibility(
                visible = spaceEnabled,
                enter = expandVertically(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeIn(tween(220)),
                exit  = shrinkVertically(tween(180)) + fadeOut(tween(140))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp, bottom = 4.dp)) {
                    Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete oldest recordings when folder exceeds:"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = spaceValue,
                            onValueChange = { v ->
                                val d = v.filter { it.isDigit() }.take(6)
                                spaceValue = d
                                d.toIntOrNull()?.let { actions.setAutoDeleteBySpaceValue(it) }
                            },
                            modifier = Modifier.width(96.dp),
                            singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            shape = recorderScaledShape(appRoundness, 14f),
                            label = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Size"), style = MaterialTheme.typography.labelSmall) }
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("mb", "gb").forEach { opt ->
                                val sel = spaceUnit == opt
                                Surface(
                                    onClick = { spaceUnit = opt; actions.setAutoDeleteBySpaceUnit(opt) },
                                    shape = recorderScaledShape(appRoundness, 20f),
                                    color = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    border = if (sel) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                    modifier = Modifier.height(40.dp)
                                ) {
                                    Box(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), Alignment.Center) {
                                        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(opt.uppercase()), style = MaterialTheme.typography.labelMedium, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, color = if (sel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    if (spaceValue.toIntOrNull() != null && spaceValue.isNotBlank()) {
                        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Oldest recordings deleted when folder exceeds $spaceValue ${spaceUnit.uppercase()}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

// ── Audio section ─────────────────────────────────────────────────────────────

@Composable
private fun AudioSection(
    preferences: AppPreferences,
    updateTrigger: Int,
    actions: SettingsActions,
    onOpenThirdPartyAppPicker: () -> Unit = {}
) {
    val context = LocalContext.current
    val isDebugEnabled = remember(updateTrigger) { preferences.isDebugEnabled() }
    val audioSource    = remember(updateTrigger) { preferences.getAudioSource() }
    val audioCodec     = remember(updateTrigger) { preferences.getAudioCodec() }
    val savedBitRate   = remember(updateTrigger) { preferences.getAudioBitRate() }
    val playbackCaptureAllowed = remember(updateTrigger) { preferences.isPlaybackCaptureAllowed() }
    val audioChannelSplit = remember(updateTrigger) { preferences.isAudioChannelSplitEnabled() }
    val overlayEnabled = remember(updateTrigger) { preferences.isOverlayEnabled() }
    val recordThirdParty = remember(updateTrigger) { preferences.isRecordThirdPartyCallsEnabled() }
    SettingsSection(title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_section_audio), icon = Icons.Outlined.Equalizer) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val currentSdk = Build.VERSION.SDK_INT
            val audioSourceOptions = RecordingSource.entries.filter { !it.isDebugOnly || isDebugEnabled }.map { source ->
                OptionItem(key = source.key, label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(source.titleResId), description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(source.descriptionResId), enabled = currentSdk >= source.minApi && (source.maxApi == null || currentSdk <= source.maxApi))
            }
            val selectedAudio = audioSourceOptions.find { it.key == audioSource.key } ?: audioSourceOptions.first()
            M3DropdownField(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_audio_source), selected = selectedAudio, options = audioSourceOptions, onOptionSelected = { opt -> RecordingSource.fromKey(opt.key)?.let { actions.setAudioSource(it) } })
            selectedAudio.description?.let { desc -> Text(text = desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) }
            val codecOptions = RecordingCodec.entries.map { OptionItem(it.key, com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(it.titleResId), enabled = it.isSupported()) }
            M3DropdownField(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_audio_codec), selected = codecOptions.find { it.key == audioCodec.key } ?: codecOptions.first(), options = codecOptions, onOptionSelected = { actions.setAudioCodec(it.key) })
            if (!LocalInspectionMode.current && audioCodec != RecordingCodec.AAC) {
                Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_audio_bitrate_recommendation), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
            }
            val bitrateOptions = listOf(8000, 12000, 16000, 32000, 64000, 128000).map { OptionItem(it.toString(), com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.audio_bitrate_kbps, it / 1000)) }
            M3DropdownField(label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_audio_bitrate), selected = bitrateOptions.find { it.key == savedBitRate.toString() } ?: bitrateOptions.first(), options = bitrateOptions, onOptionSelected = { actions.setAudioBitRate(it.key.toInt()) })
            ToggleListItem(
                label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_playback_capture_title),
                checked = playbackCaptureAllowed,
                onCheckedChange = { actions.setPlaybackCaptureAllowed(it) },
                description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_playback_capture_description),
                icon = Icons.Outlined.GraphicEq,
                iconContainerColor = IconColorPurple
            )
            if (audioSource.isChannelSplitAllowed) {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_audio_channel_split_title),
                    checked = audioChannelSplit,
                    onCheckedChange = { actions.setAudioChannelSplitEnabled(it) },
                    description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_audio_channel_split_description),
                    icon = Icons.Outlined.CallSplit,
                    iconContainerColor = IconColorTeal
                )
            }
            ToggleListItem(
                label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_show_recording_overlay),
                checked = overlayEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && !PermissionChecks.hasOverlayPermission(context)) {
                        val intent = android.content.Intent(
                            android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            android.net.Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    } else {
                        actions.setOverlayEnabled(enabled)
                    }
                },
                description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_show_recording_overlay_description),
                icon = Icons.Outlined.PictureInPictureAlt,
                iconContainerColor = IconColorOrange
            )
            ToggleListItem(
                label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_record_third_party_calls),
                checked = recordThirdParty,
                onCheckedChange = { actions.setRecordThirdPartyCallsEnabled(it) },
                description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_record_third_party_calls_description),
                icon = Icons.Outlined.Apps,
                iconContainerColor = IconColorBlue
            )
            if (recordThirdParty) {
                var disabledApps by remember(updateTrigger) { mutableStateOf(preferences.getDisabledThirdPartyApps()) }
                var totalLaunchableCount by remember {
                    mutableStateOf(RecorderInstalledAppsProvider.getCachedApps()?.size ?: 0)
                }
                var hasNotificationAccess by remember { mutableStateOf(PermissionChecks.hasNotificationListenerPermission(context)) }
                val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
                val appRoundness = rememberRecorderAppRoundness()

                DisposableEffect(lifecycleOwner) {
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            hasNotificationAccess = PermissionChecks.hasNotificationListenerPermission(context)
                            disabledApps = preferences.getDisabledThirdPartyApps()
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                // Pre-warm app list in background so opening the Select Apps page is instant
                LaunchedEffect(Unit) {
                    val loaded = RecorderInstalledAppsProvider.loadLaunchableApps(context)
                    totalLaunchableCount = loaded.size
                }

                if (!hasNotificationAccess) {
                    Surface(
                        shape = recorderScaledShape(appRoundness, 16f),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Notification Access required"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Notification Access is needed to detect calls from 3rd-party apps (WhatsApp, Telegram, Signal, Google Meet, Instagram, Discord, Messenger, etc.)."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            FilledTonalButton(
                                onClick = { context.openNotificationListenerSettings() },
                                shape = recorderScaledShape(appRoundness, 14f)
                            ) {
                                Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Grant Notification Access"))
                            }
                        }
                    }
                }

                Surface(
                    shape = recorderScaledShape(appRoundness, 16f),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenThirdPartyAppPicker() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Select Apps"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            val subtitleText = when {
                                disabledApps.isEmpty() -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("All apps selected")
                                totalLaunchableCount > 0 -> {
                                    val enabledCount = (totalLaunchableCount - disabledApps.size).coerceAtLeast(0)
                                    "$enabledCount of $totalLaunchableCount apps selected"
                                }
                                else -> "${disabledApps.size} app${if (disabledApps.size == 1) "" else "s"} excluded"
                            }
                            Text(
                                text = subtitleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Select apps",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// ── Security section ──────────────────────────────────────────────────────────

@Composable
private fun SecuritySection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions) {
    val privilegeMode        = remember(updateTrigger) { preferences.getPrivilegeMode() }
    val autoManageShizuku    = remember(updateTrigger) { preferences.isShizukuAutoManageEnabled() }
    val shizukuStartOnRecord = remember(updateTrigger) { preferences.isShizukuStartOnRecordEnabled() }
    val shizukuKeepAlive     = remember(updateTrigger) { preferences.isShizukuKeepAliveEnabled() }
    val shizukuAuthKey       = remember(updateTrigger) { preferences.getShizukuAuthKey() }
    val appRoundness         = rememberRecorderAppRoundness()
    val scope                = rememberCoroutineScope()
    var isRootGranted        by remember(privilegeMode, updateTrigger) {
        mutableStateOf(com.coolappstore.evercallrecorder.by.svhp.integrations.root.RootConnectionManager.isRootGrantedCached())
    }

    LaunchedEffect(privilegeMode) {
        if (privilegeMode == AppPreferences.PrivilegeMode.ROOT && !isRootGranted) {
            isRootGranted = com.coolappstore.evercallrecorder.by.svhp.integrations.root.RootConnectionManager.checkAndRequestRoot()
        }
    }

    SettingsSection(title = "Security & Mode", icon = Icons.Outlined.Shield) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            shape = recorderScaledShape(appRoundness, 24f),
            color = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val modeOptions = listOf(
                    OptionItem(
                        AppPreferences.PrivilegeMode.SHIZUKU.key,
                        com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_privilege_mode_shizuku),
                        description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_privilege_mode_shizuku_desc)
                    ),
                    OptionItem(
                        AppPreferences.PrivilegeMode.ROOT.key,
                        com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_privilege_mode_root),
                        description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_privilege_mode_root_desc)
                    )
                )
                M3DropdownField(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_privilege_mode),
                    selected = modeOptions.find { it.key == privilegeMode.key } ?: modeOptions.first(),
                    options = modeOptions,
                    onOptionSelected = { actions.setPrivilegeMode(AppPreferences.PrivilegeMode.fromKey(it.key)) }
                )
                AnimatedVisibility(visible = privilegeMode == AppPreferences.PrivilegeMode.ROOT, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clickable(enabled = !isRootGranted) {
                                scope.launch {
                                    isRootGranted = com.coolappstore.evercallrecorder.by.svhp.integrations.root.RootConnectionManager.checkAndRequestRoot()
                                }
                            }
                    ) {
                        Icon(
                            imageVector = if (isRootGranted) Icons.Filled.CheckCircle else Icons.Outlined.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (isRootGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isRootGranted) "Root access granted" else "Root access not granted — tap to request",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isRootGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        AnimatedVisibility(visible = privilegeMode == AppPreferences.PrivilegeMode.SHIZUKU, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
            Column {
                ToggleListItem(
                    label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_auto_manage),
                    checked = autoManageShizuku,
                    onCheckedChange = { actions.setShizukuAutoManageEnabled(it) },
                    description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_auto_manage_desc),
                    icon = Icons.Outlined.AdminPanelSettings,
                    iconContainerColor = IconColorIndigo
                )
                AnimatedVisibility(visible = autoManageShizuku, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Column {
                        var textState by remember(shizukuAuthKey) { mutableStateOf(shizukuAuthKey) }
                        val keyboardController = LocalSoftwareKeyboardController.current
                        var isFocused by remember { mutableStateOf(false) }
                        OutlinedTextField(
                            value = textState,
                            onValueChange = { textState = it },
                            label = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_auth_key)) },
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp).onFocusChanged { isFocused = it.isFocused },
                            singleLine = true,
                            visualTransformation = if (isFocused) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Password, showKeyboardOnFocus = true),
                            keyboardActions = KeyboardActions(onDone = { actions.setShizukuAuthKey(textState); keyboardController?.hide() })
                        )
                        ToggleListItem(
                            label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_start_on_record),
                            checked = shizukuStartOnRecord,
                            onCheckedChange = { actions.setShizukuStartOnRecordEnabled(it) },
                            description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_start_on_record_desc),
                            icon = Icons.Outlined.PlayCircle,
                            iconContainerColor = IconColorTeal
                        )
                        ToggleListItem(
                            label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_keep_alive),
                            checked = shizukuKeepAlive,
                            onCheckedChange = { actions.setShizukuKeepAliveEnabled(it) },
                            description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_shizuku_keep_alive_desc),
                            icon = Icons.Outlined.Bolt,
                            iconContainerColor = IconColorOrange
                        )
                    }
                }
            }
        }
    }
}

// ── Debug section ─────────────────────────────────────────────────────────────

@Composable
private fun DebugSection(preferences: AppPreferences, updateTrigger: Int, actions: SettingsActions, onExportLogs: () -> Unit) {
    val isDebugEnabled    = remember(updateTrigger) { preferences.isDebugEnabled() }
    val debugCallerNumber = remember(updateTrigger) { preferences.getDebugCallerNumber() }
    val isLoggingEnabled  = remember(updateTrigger) { preferences.isLoggingEnabled() }
    val context = LocalContext.current
    SettingsSection(title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_section_debug), icon = Icons.Outlined.BugReport) {
        ToggleListItem(
            label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_enabled),
            checked = isLoggingEnabled,
            onCheckedChange = { actions.setLoggingEnabled(it) },
            description = if (!isLoggingEnabled) com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_enabled_description) else null,
            icon = Icons.Outlined.Article,
            iconContainerColor = IconColorCyan
        )
        if (isLoggingEnabled) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_title), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
                Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_steps), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_step_warning), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                if (isDebugEnabled) { Spacer(modifier = Modifier.height(5.dp)); Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_step_warning_no_redaction), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error) }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val btnShape = recorderScaledShape(rememberRecorderAppRoundness(), 20f)
                    Button(onClick = onExportLogs, modifier = Modifier.weight(1f), shape = btnShape) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_generate_report)) }
                    OutlinedButton(onClick = { context.openGithubReportIssue() }, modifier = Modifier.weight(1f), shape = btnShape) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_logging_report_on_github)) }
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), thickness = 0.5.dp)
        ToggleListItem(
            label = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_mode),
            checked = isDebugEnabled,
            onCheckedChange = { actions.setDebugEnabled(it) },
            description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_mode_description),
            icon = Icons.Outlined.BugReport,
            iconContainerColor = IconColorRed
        )
        if (isDebugEnabled) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                var textState by remember(debugCallerNumber) { mutableStateOf(debugCallerNumber) }
                val allowedChars = "^[0-9+-]*$".toRegex()
                val keyboardController = LocalSoftwareKeyboardController.current
                OutlinedTextField(
                    value = textState,
                    onValueChange = { newValue -> if (newValue.matches(allowedChars)) { textState = newValue; actions.setDebugCallerNumber(newValue) } },
                    label = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_caller_number)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done, keyboardType = KeyboardType.Phone, showKeyboardOnFocus = true),
                    keyboardActions = KeyboardActions(onDone = { actions.setDebugCallerNumber(textState); keyboardController?.hide() })
                )
                DebugActionGrid(actions)
            }
        }
    }
}

// ── Shared helper composables ─────────────────────────────────────────────────

@Composable
private fun SettingsSection(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    val appRoundness = rememberRecorderAppRoundness()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ExpressiveSectionHeader(title = title, icon = icon)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = recorderScaledShape(appRoundness, 24f),
            color = MaterialTheme.colorScheme.surfaceContainer,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .animateContentSize(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                    .padding(vertical = 4.dp)
            ) { content() }
        }
    }
}

@Composable
private fun SectionListItem(
    icon: ImageVector,
    headline: String,
    supporting: String? = null,
    supportingColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    iconContainerColor: Color = IconColorBlue,
    iconContentColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val mod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ListItem(
        modifier = mod,
        leadingContent = {
            ExpressiveIconBadge(
                icon = icon,
                containerColor = iconContainerColor,
                contentColor = iconContentColor
            )
        },
        headlineContent = {
            Text(
                text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(headline),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        },
        supportingContent = supporting?.let {
            {
                Text(
                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(it),
                    color = supportingColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        trailingContent = if (onClick != null) {
            {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else null,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
private fun IgnoreContactsOptions(label: String, selectedEnum: AppPreferences.IgnoreContactsMode, selectedCount: Int, onSelected: (AppPreferences.IgnoreContactsMode) -> Unit, onSelectContacts: () -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            AppPreferences.IgnoreContactsMode.entries.forEach { mode ->
                val selected = selectedEnum == mode
                val chipLabel = when (mode) {
                    AppPreferences.IgnoreContactsMode.NONE     -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_contacts_none)
                    AppPreferences.IgnoreContactsMode.ALL      -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_contacts_all)
                    AppPreferences.IgnoreContactsMode.SELECTED -> com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_ignore_contacts_selected)
                }
                Surface(
                    onClick = { onSelected(mode) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = recorderScaledShape(rememberRecorderAppRoundness(), 24f),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (selected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp)) {
                        Text(
                            text = chipLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
        if (selectedEnum == AppPreferences.IgnoreContactsMode.SELECTED) {
            Button(onClick = onSelectContacts, modifier = Modifier.fillMaxWidth(), shape = recorderScaledShape(rememberRecorderAppRoundness(), 12f)) {
                Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_select_contacts, selectedCount))
            }
        }
    }
}

@Composable
private fun DebugActionGrid(actions: SettingsActions) {
    val items = listOf(DebugAction.RINGING to com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_action_ringing), DebugAction.OFFHOOK to com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_action_offhook), DebugAction.IDLE to com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_debug_action_idle))
    val pillShape = recorderScaledShape(rememberRecorderAppRoundness(), 20f)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        items.forEach { (action, label) -> FilledTonalButton(onClick = { actions.triggerDebugAction(action) }, modifier = Modifier.weight(1f), shape = pillShape, contentPadding = PaddingValues(horizontal = 4.dp)) { Text(label, style = MaterialTheme.typography.labelSmall) } }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    MaterialTheme {
        val mockContext = LocalContext.current
        val dummyPreferences = AppPreferences(mockContext)
        val dummyActions = object : SettingsActions {
            override fun setCallRecordingEnabled(enabled: Boolean) {}
            override fun setAutoRecordIncoming(enabled: Boolean) {}
            override fun setAutoRecordOutgoing(enabled: Boolean) {}
            override fun setRecordOnAnswer(enabled: Boolean) {}
            override fun setVibrationEnabled(enabled: Boolean) {}
            override fun setIgnoreAnonymousIncoming(enabled: Boolean) {}
            override fun setIgnoreCrossCountryIncoming(enabled: Boolean) {}
            override fun setIgnoreCrossCountryOutgoing(enabled: Boolean) {}
            override fun setIgnoreContactsModeIncoming(modeEnum: AppPreferences.IgnoreContactsMode) {}
            override fun setIgnoreContactsModeOutgoing(modeEnum: AppPreferences.IgnoreContactsMode) {}
            override fun setAudioSource(source: RecordingSource) {}
            override fun setPlaybackCaptureAllowed(enabled: Boolean) {}
            override fun setAudioChannelSplitEnabled(enabled: Boolean) {}
            override fun setAudioCodec(codec: String) {}
            override fun setAudioBitRate(bitRate: Int) {}
            override fun setThemeMode(mode: AppPreferences.ThemeMode) {}
            override fun setDynamicColorEnabled(enabled: Boolean) {}
            override fun setShowToastsEnabled(enabled: Boolean) {}
            override fun setOverlayEnabled(enabled: Boolean) {}
            override fun setRecordingNotificationsEnabled(enabled: Boolean) {}
            override fun setShowRecordingMenuBelowUpdatesEnabled(enabled: Boolean) {}
            override fun setAppLanguage(languageCode: String) {}
            override fun setLoggingEnabled(enabled: Boolean) {}
            override fun setDebugEnabled(enabled: Boolean) {}
            override fun setDebugCallerNumber(number: String) {}
            override fun triggerDebugAction(action: DebugAction) {}
            override fun exportLogs(uri: Uri) {}
            override fun getAppVersion(): String = "Version 3.0.0 (Mock)"
            override fun setPrivilegeMode(mode: AppPreferences.PrivilegeMode) {}
            override fun setShizukuAutoManageEnabled(enabled: Boolean) {}
            override fun setShizukuStartOnRecordEnabled(enabled: Boolean) {}
            override fun setShizukuKeepAliveEnabled(enabled: Boolean) {}
            override fun setShizukuAuthKey(key: String) {}
            override fun setFileNameTemplate(template: String) {}
            override fun setAccentColor(argb: Int) {}
            override fun setAutoDeleteByTimeEnabled(enabled: Boolean) {}
            override fun setAutoDeleteByTimeValue(value: Int) {}
            override fun setAutoDeleteByTimeUnit(unit: String) {}
            override fun setAutoDeleteBySpaceEnabled(enabled: Boolean) {}
            override fun setAutoDeleteBySpaceValue(value: Int) {}
            override fun setAutoDeleteBySpaceUnit(unit: String) {}
            override fun setAutoUpdateCheckEnabled(enabled: Boolean) {}
            override fun setAppLockPin(pin: String) {}
            override fun setAppLockPassword(password: String) {}
            override fun setAppLockBiometric() {}
            override fun disableAppLock() {}
            override fun verifyAppLockSecret(secret: String): Boolean = true
            override fun setRecordCallsFromApp(target: AppCallTarget, enabled: Boolean) {}
            override fun setRecordThirdPartyCallsEnabled(enabled: Boolean) {}
            override fun setThirdPartyAppEnabled(packageName: String, enabled: Boolean) {}
            override fun setAllThirdPartyAppsEnabled(allPackages: List<String>, enabled: Boolean) {}
            override fun setCallDetectionMode(mode: CallDetectionMode) {}
            override fun setPostRecordingFileActionsNotificationEnabled(enabled: Boolean) {}
            override fun hasManageOngoingCallsPermission(): Boolean = false
            override fun grantInCallServicePermission(onResult: (Boolean) -> Unit) { onResult(false) }
        }
        SettingsContent(preferences = dummyPreferences, updateTrigger = 0, actions = dummyActions, contactPickerState = null, onStorageClick = {}, onOpenContactsIncoming = {}, onOpenContactsOutgoing = {}, onConfirmContacts = {}, onDismissContacts = {}, onExportLogs = {}, onBack = {})
    }
}
