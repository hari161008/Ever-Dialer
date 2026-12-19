package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.rivoScaledShape
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun StrangerModeScreen(navigator: DestinationsNavigator) {
    val prefs: PreferenceManager = koinInject()
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val context = LocalContext.current
    val settingsVer by prefs.settingsChanged.collectAsState()
    val allContacts by contactsVM.allContacts.collectAsState()

    val mainMethod = remember(settingsVer) { StrangerModeManager.getMainCredentialType(prefs) }
    val isMainAuthSet = mainMethod.isNotEmpty()
    val mainCredentialValue = remember(settingsVer, mainMethod) {
        StrangerModeManager.getMainCredentialValue(prefs, mainMethod)
    }
    val strangerCredentialValue = remember(settingsVer, mainMethod) {
        StrangerModeManager.getStrangerCredentialValue(prefs, mainMethod)
    }
    val hasStrangerCredential = isMainAuthSet && strangerCredentialValue.isNotEmpty()

    var strangerEnabled by remember(settingsVer) { mutableStateOf(StrangerModeManager.isEnabled(prefs)) }
    val allowedIds = remember(settingsVer) { StrangerModeManager.getAllowedContactIds(prefs) }
    var eraseOnClose by remember(settingsVer) { mutableStateOf(StrangerModeManager.isEraseOnCloseEnabled(prefs)) }
    var reauthEveryOpen by remember(settingsVer) { mutableStateOf(StrangerModeManager.shouldReauthEveryOpen(prefs)) }
    var hideCallLogs by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideCallLogsEnabled(prefs)) }
    var hideFavourites by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideFavouritesEnabled(prefs)) }
    var hideNotes by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideNotesEnabled(prefs)) }
    var hideHiddenContacts by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideHiddenContactsEnabled(prefs)) }
    var hideSms by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideSmsEnabled(prefs)) }
    var hideExistingChatMessages by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideExistingChatMessagesEnabled(prefs)) }
    var hideRecorder by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideRecorderEnabled(prefs)) }
    var hideSettingsIcon by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideSettingsIconEnabled(prefs)) }
    var fakeDelete by remember(settingsVer) { mutableStateOf(StrangerModeManager.isFakeDeleteEnabled(prefs)) }
    var hideInSettings by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideInSettingsEnabled(prefs)) }
    var enterCode by remember(settingsVer) { mutableStateOf(StrangerModeManager.getEnterCode(prefs)) }
    var exitCode by remember(settingsVer) { mutableStateOf(StrangerModeManager.getExitCode(prefs)) }
    var requireAuthOnExit by remember(settingsVer) { mutableStateOf(StrangerModeManager.isRequireAuthOnExit(prefs)) }
    val fakeContacts = remember(settingsVer) { StrangerModeManager.getFakeContacts(prefs) }
    var fakeCallLogs by remember(settingsVer) { mutableStateOf(StrangerModeManager.isFakeCallLogsEnabled(prefs)) }
    var fakeSmsChats by remember(settingsVer) { mutableStateOf(StrangerModeManager.isFakeSmsChatsEnabled(prefs)) }

    var showCredentialSetup by remember { mutableStateOf(false) }
    var showContactPicker by remember { mutableStateOf(false) }
    var showFakeContactsDialog by remember { mutableStateOf(false) }
    var showEnterCodeDialog by remember { mutableStateOf(false) }
    var showExitCodeDialog by remember { mutableStateOf(false) }
    var contactSearch by remember { mutableStateOf("") }

    val featuresEnabled = strangerEnabled
    val sectionAlpha = if (strangerEnabled) 1f else 0.4f

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Stranger Mode",
                onBackClick = { navigator.navigateUp() }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { innerPadding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            innerPadding.calculateBottomPadding()
        )
        val scrollState = rememberScrollState()
        ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(scrollModifier)
                    .padding(
                        start = 16.dp,
                        top = innerPadding.calculateTopPadding() + 8.dp,
                        end = 16.dp,
                        bottom = 24.dp + navBarBottom
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ── How Stranger Mode Works ────────────────────────────────────────
                RivoScrollAnimatedItem {
                    RivoExpressiveCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = rivoScaledShape(12f),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = tr("How Stranger Mode Works"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = tr("Set a separate PIN, Password, or Pattern. Entering it on the lock screen opens a clean guest space where your existing calls, contacts, favourites, notes, and SMS are hidden. Anything dialed or saved there works normally without exposing your real data, and you can exit anytime by dialing your Exit Code."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // ── Universal Toggle ───────────────────────────────────────────────
                RivoScrollAnimatedItem {
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Enable Stranger Mode",
                            supporting = if (strangerEnabled) "Stranger Mode can be entered via unlock screen or dialpad code" else "Stranger Mode is turned off everywhere",
                            leadingIcon = Icons.Default.VisibilityOff,
                            iconContainerColor = Color(0xFF009688),
                            checked = strangerEnabled,
                            onCheckedChange = { v ->
                                strangerEnabled = v
                                StrangerModeManager.setEnabled(prefs, v)
                            }
                        )
                    }
                }
                // ── Category 1: Stranger Unlock & Entry ────────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Stranger Unlock & Entry")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            if (isMainAuthSet) {
                                val (methodTitle, methodIcon, methodColor) = when (mainMethod) {
                                    "password" -> Triple("Stranger Password", Icons.Default.Key, Color(0xFF4CAF50))
                                    "pattern" -> Triple("Stranger Pattern", Icons.Default.Pattern, Color(0xFFFF9800))
                                    else -> Triple("Stranger PIN", Icons.Default.Pin, Color(0xFF2196F3))
                                }
                                val supportingText = if (hasStrangerCredential) {
                                    "Configured • Entering this unlocks Stranger Mode"
                                } else {
                                    when (mainMethod) {
                                        "password" -> "Tap to set a different Password"
                                        "pattern" -> "Tap to set a different Pattern"
                                        else -> "Tap to set a different PIN"
                                    }
                                }

                                RivoListItem(
                                    headline = methodTitle,
                                    supporting = supportingText,
                                    leadingIcon = methodIcon,
                                    iconContainerColor = methodColor,
                                    trailingIcon = if (hasStrangerCredential) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                                    onClick = { if (featuresEnabled) showCredentialSetup = true }
                                )

                                if (hasStrangerCredential) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    RivoListItem(
                                        headline = "Remove Stranger Credential",
                                        supporting = "Disable Stranger Mode lock-screen unlock",
                                        leadingIcon = Icons.Default.DeleteOutline,
                                        iconContainerColor = MaterialTheme.colorScheme.error,
                                        trailingIcon = null,
                                        onClick = {
                                            if (featuresEnabled) {
                                                StrangerModeManager.clearStrangerCredentials(prefs)
                                                StrangerModeManager.exitStrangerMode(prefs)
                                                Toast.makeText(context, AppStrings.t("Stranger credential removed"), Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }

                            RivoListItem(
                                headline = "Dialpad Code",
                                supporting = if (enterCode.isEmpty()) {
                                    "Not set • Dial a secret number code to enter Stranger Mode"
                                } else {
                                    "Code set (${enterCode.length} chars) • Dial this code to enter Stranger Mode"
                                },
                                leadingIcon = Icons.Default.Dialpad,
                                iconContainerColor = Color(0xFF009688),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { if (featuresEnabled) showEnterCodeDialog = true }
                            )
                        }
                    }
                }

                // ── Category 2: Contacts & Data Visibility ─────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Contacts & Data Visibility")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Show Specific Contacts Only",
                                supporting = if (allowedIds.isEmpty()) {
                                    "None selected • All existing contacts hidden"
                                } else {
                                    "${allowedIds.size} contact${if (allowedIds.size == 1) "" else "s"} visible in Stranger Mode"
                                },
                                leadingIcon = Icons.Default.Group,
                                iconContainerColor = Color(0xFF009688),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    if (featuresEnabled) {
                                        contactSearch = ""
                                        showContactPicker = true
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoListItem(
                                headline = "Add Fake Contact",
                                supporting = if (fakeContacts.isEmpty()) {
                                    "Create contacts visible only in Stranger Mode (never saved to device)"
                                } else {
                                    "${fakeContacts.size} fake contact${if (fakeContacts.size == 1) "" else "s"} • Only visible in Stranger Mode"
                                },
                                leadingIcon = Icons.Default.PersonAddAlt1,
                                iconContainerColor = Color(0xFF00BCD4),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    if (featuresEnabled) {
                                        showFakeContactsDialog = true
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Fake Call Logs",
                                supporting = "Show decoy call history only in Stranger Mode (never saved to device)",
                                leadingIcon = Icons.Default.PhoneCallback,
                                iconContainerColor = Color(0xFF4CAF50),
                                checked = fakeCallLogs,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        fakeCallLogs = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_FAKE_CALL_LOGS, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Fake SMS with Chats",
                                supporting = "Show decoy SMS threads and chats only in Stranger Mode (never saved to device)",
                                leadingIcon = Icons.Default.Forum,
                                iconContainerColor = Color(0xFF2196F3),
                                checked = fakeSmsChats,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        fakeSmsChats = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_FAKE_SMS_CHATS, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Call Logs",
                                supporting = "Hide existing call history in Stranger Mode",
                                leadingIcon = Icons.Default.History,
                                iconContainerColor = Color(0xFF3F51B5),
                                checked = hideCallLogs,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideCallLogs = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_CALL_LOGS, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Favourites",
                                supporting = "Hide real favourites in Stranger Mode",
                                leadingIcon = Icons.Default.Star,
                                iconContainerColor = Color(0xFFFFC107),
                                checked = hideFavourites,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideFavourites = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_FAVOURITES, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Notes",
                                supporting = "Isolate notes so real notes stay hidden",
                                leadingIcon = Icons.Default.EditNote,
                                iconContainerColor = Color(0xFF9C27B0),
                                checked = hideNotes,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideNotes = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_NOTES, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Hidden Contacts",
                                supporting = "Keep Contacts Hider entries hidden in Stranger Mode",
                                leadingIcon = Icons.Default.VisibilityOff,
                                iconContainerColor = Color(0xFF607D8B),
                                checked = hideHiddenContacts,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideHiddenContacts = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_HIDDEN_CONTACTS, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide SMS Messages",
                                supporting = "Hide all SMS chats & messages unless allowed in Show Specific Contacts Only",
                                leadingIcon = Icons.Default.Sms,
                                iconContainerColor = Color(0xFF00BCD4),
                                checked = hideSms,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideSms = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_SMS, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Existing Messages in Chat",
                                supporting = "Hide older messages inside visible chats and show only new Stranger Mode messages",
                                leadingIcon = Icons.Default.MarkChatRead,
                                iconContainerColor = Color(0xFF03A9F4),
                                checked = hideExistingChatMessages,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideExistingChatMessages = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_EXISTING_CHAT_MESSAGES, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Recorder Page",
                                supporting = "Hide Recorder tab and recording results in search during Stranger Mode",
                                leadingIcon = Icons.Default.GraphicEq,
                                iconContainerColor = Color(0xFFE91E63),
                                checked = hideRecorder,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideRecorder = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_RECORDER, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Settings Icon",
                                supporting = "Hide Settings icon and settings results in search during Stranger Mode",
                                leadingIcon = Icons.Default.Tune,
                                iconContainerColor = Color(0xFF673AB7),
                                checked = hideSettingsIcon,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideSettingsIcon = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_SETTINGS_ICON, v)
                                    }
                                }
                            )
                        }
                    }
                }

                // ── Category 3: Session & Privacy Behavior ─────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Session & Privacy Behavior")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            RivoSwitchListItem(
                                headline = "Fake Delete",
                                supporting = "Items deleted in Stranger Mode are only hidden there and never deleted in Main Mode",
                                leadingIcon = Icons.Default.DeleteSweep,
                                iconContainerColor = Color(0xFF4CAF50),
                                checked = fakeDelete,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        fakeDelete = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_FAKE_DELETE, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Erase Stranger Mode Data on App Close",
                                supporting = "Clears only Stranger Mode session tracking & Stranger Notes on close (never deletes existing contacts or call logs)",
                                leadingIcon = Icons.Default.CleaningServices,
                                iconContainerColor = Color(0xFFE91E63),
                                checked = eraseOnClose,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        eraseOnClose = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_ERASE_ON_CLOSE, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Hide Security Settings in Stranger Mode",
                                supporting = "Prevent viewing or changing Passwords & Security while in Stranger Mode",
                                leadingIcon = Icons.Default.AdminPanelSettings,
                                iconContainerColor = Color(0xFF795548),
                                checked = hideInSettings,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        hideInSettings = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_HIDE_IN_SETTINGS, v)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoListItem(
                                headline = "Clear Stranger Mode Data Now",
                                supporting = "Resets only Stranger Mode session tracking & Stranger Notes (existing data stays safe)",
                                leadingIcon = Icons.Default.RestartAlt,
                                iconContainerColor = MaterialTheme.colorScheme.error,
                                trailingIcon = null,
                                onClick = {
                                    if (featuresEnabled) {
                                        StrangerModeManager.eraseStrangerSessionData(context, prefs)
                                        Toast.makeText(context, AppStrings.t("Stranger Mode data cleared"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }

                // ── Category 4: Exit Stranger Mode ─────────────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Exit Stranger Mode")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Exit Stranger Mode Code",
                                supporting = if (exitCode.isEmpty()) {
                                    "Not set • Set a number code to dial to exit Stranger Mode"
                                } else {
                                    "Code set (${exitCode.length} chars) • Dial this code to exit Stranger Mode"
                                },
                                leadingIcon = Icons.Default.Dialpad,
                                iconContainerColor = Color(0xFF4CAF50),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    if (featuresEnabled) {
                                        showExitCodeDialog = true
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Require Main Auth on Exit",
                                supporting = "Prompt for main unlock credential after dialing the exit code",
                                leadingIcon = Icons.Default.Security,
                                iconContainerColor = Color(0xFF2196F3),
                                checked = requireAuthOnExit,
                                onCheckedChange = { v ->
                                    if (featuresEnabled) {
                                        requireAuthOnExit = v
                                        prefs.setBoolean(PreferenceManager.KEY_STRANGER_REQUIRE_AUTH_ON_EXIT, v)
                                    }
                                }
                            )
                        }
                    }
                }

                // ── Category 5: Stranger Mode Activity Logs ────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Activity & Audit")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "See Stranger Logs",
                                supporting = "View calls dialed, contacts saved, SMS sent, notes, and fake-deleted items",
                                leadingIcon = Icons.Default.ReceiptLong,
                                iconContainerColor = Color(0xFF607D8B),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    if (featuresEnabled) {
                                        navigator.navigate(com.ramcosta.composedestinations.generated.destinations.StrangerLogsScreenDestination)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // ── Enter Stranger Mode Dialpad Code Dialog ────────────────────────────────
    if (showEnterCodeDialog) {
        var enterDraft by remember(showEnterCodeDialog) { mutableStateOf(enterCode) }
        var exitDraft by remember(showEnterCodeDialog) { mutableStateOf(exitCode) }
        AlertDialog(
            onDismissRequest = { showEnterCodeDialog = false },
            shape = rivoScaledShape(28f),
            title = { Text(tr("Dialpad Code Setup")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Set both an Entry Code and an Exit Code so you can enter and exit Stranger Mode from the dialpad."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = enterDraft,
                        onValueChange = { input ->
                            enterDraft = input.filter { it.isDigit() || it == '*' || it == '#' }
                        },
                        label = { Text(tr("Entry Dialpad Code")) },
                        singleLine = true,
                        shape = rivoScaledShape(14f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = exitDraft,
                        onValueChange = { input ->
                            exitDraft = input.filter { it.isDigit() || it == '*' || it == '#' }
                        },
                        label = { Text(tr("Exit Dialpad Code")) },
                        singleLine = true,
                        shape = rivoScaledShape(14f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                Row {
                    if (enterCode.isNotEmpty()) {
                        TextButton(onClick = {
                            enterCode = ""
                            prefs.setString(PreferenceManager.KEY_STRANGER_ENTER_CODE, "")
                            showEnterCodeDialog = false
                        }) {
                            Text(tr("Clear"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { showEnterCodeDialog = false }) {
                        Text(tr("Cancel"))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleanedEnter = enterDraft.trim()
                    val cleanedExit = exitDraft.trim()
                    when {
                        cleanedEnter.length < 2 || cleanedExit.length < 2 -> {
                            Toast.makeText(context, AppStrings.t("Both entry and exit codes must be at least 2 characters"), Toast.LENGTH_SHORT).show()
                        }
                        cleanedEnter == cleanedExit -> {
                            Toast.makeText(context, AppStrings.t("Entry and exit codes must be different"), Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            enterCode = cleanedEnter
                            exitCode = cleanedExit
                            prefs.setString(PreferenceManager.KEY_STRANGER_ENTER_CODE, cleanedEnter)
                            prefs.setString(PreferenceManager.KEY_STRANGER_EXIT_CODE, cleanedExit)
                            showEnterCodeDialog = false
                        }
                    }
                }) {
                    Text(tr("Save"))
                }
            }
        )
    }

    // ── Stranger Credential Setup Dialog (matches main method only) ────────────
    if (showCredentialSetup && isMainAuthSet) {
        Dialog(
            onDismissRequest = { showCredentialSetup = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                when (mainMethod) {
                    "pin" -> PinCredentialView(
                        isVerify = false,
                        disallowedPin = mainCredentialValue,
                        disallowedErrorText = "Stranger PIN must differ from main PIN",
                        title = "Set Stranger PIN",
                        onConfirm = { newPin ->
                            StrangerModeManager.setStrangerCredentialValue(prefs, "pin", newPin)
                            showCredentialSetup = false
                            Toast.makeText(context, AppStrings.t("Stranger PIN saved"), Toast.LENGTH_SHORT).show()
                        },
                        onDismiss = { showCredentialSetup = false }
                    )
                    "password" -> PasswordCredentialView(
                        isVerify = false,
                        disallowedPassword = mainCredentialValue,
                        disallowedErrorText = "Stranger Password must differ from main Password",
                        title = "Set Stranger Password",
                        onConfirm = { newPass ->
                            StrangerModeManager.setStrangerCredentialValue(prefs, "password", newPass)
                            showCredentialSetup = false
                            Toast.makeText(context, AppStrings.t("Stranger Password saved"), Toast.LENGTH_SHORT).show()
                        },
                        onDismiss = { showCredentialSetup = false }
                    )
                    "pattern" -> PatternCredentialView(
                        isVerify = false,
                        disallowedPattern = mainCredentialValue,
                        disallowedErrorText = "Stranger Pattern must differ from main Pattern",
                        isPatternVisible = prefs.isPatternVisible(),
                        title = "Set Stranger Pattern",
                        onConfirm = { newPattern ->
                            StrangerModeManager.setStrangerCredentialValue(prefs, "pattern", newPattern)
                            showCredentialSetup = false
                            Toast.makeText(context, AppStrings.t("Stranger Pattern saved"), Toast.LENGTH_SHORT).show()
                        },
                        onDismiss = { showCredentialSetup = false }
                    )
                }
            }
        }
    }

    // ── Show Specific Contacts Only Picker ─────────────────────────────────────
    if (showContactPicker) {
        val currentSelection = remember(showContactPicker, allowedIds) {
            mutableStateOf(allowedIds)
        }
        val filteredContacts = remember(allContacts, contactSearch) {
            if (contactSearch.isBlank()) allContacts
            else {
                val q = contactSearch.trim().lowercase()
                allContacts.filter {
                    it.name.lowercase().contains(q) ||
                        it.phoneNumbers.any { p -> p.contains(q) }
                }
            }
        }

        Dialog(
            onDismissRequest = { showContactPicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .systemBarsPadding(),
                shape = rivoScaledShape(28f),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Show Specific Contacts Only"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${currentSelection.value.size} ${tr("selected")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (currentSelection.value.isNotEmpty()) {
                            TextButton(onClick = { currentSelection.value = emptySet() }) {
                                Text(tr("Clear All"))
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = contactSearch,
                        onValueChange = { contactSearch = it },
                        placeholder = { Text(tr("Search contacts...")) },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        singleLine = true,
                        shape = rivoScaledShape(16f),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filteredContacts, key = { it.id }) { contact ->
                            val checked = contact.id in currentSelection.value
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentSelection.value = if (checked) {
                                            currentSelection.value - contact.id
                                        } else {
                                            currentSelection.value + contact.id
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RivoAvatar(
                                    name = contact.name,
                                    photoUri = contact.photoUri,
                                    modifier = Modifier.size(40.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contact.name.ifBlank { contact.phoneNumbers.firstOrNull() ?: "" },
                                        style = MaterialTheme.typography.bodyLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = contact.phoneNumbers.firstOrNull() ?: ""
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        currentSelection.value = if (isChecked) {
                                            currentSelection.value + contact.id
                                        } else {
                                            currentSelection.value - contact.id
                                        }
                                    }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showContactPicker = false },
                            shape = rivoScaledShape(14f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(tr("Cancel"))
                        }
                        Button(
                            onClick = {
                                StrangerModeManager.setAllowedContactIds(prefs, currentSelection.value)
                                showContactPicker = false
                            },
                            shape = rivoScaledShape(14f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(tr("Save"))
                        }
                    }
                }
            }
        }
    }

    // ── Exit Stranger Mode Dialpad Code Dialog ─────────────────────────────────
    if (showExitCodeDialog) {
        var codeDraft by remember(showExitCodeDialog) { mutableStateOf(exitCode) }
        AlertDialog(
            onDismissRequest = { showExitCodeDialog = false },
            shape = rivoScaledShape(28f),
            title = { Text(tr("Exit Stranger Mode Code")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Enter a number or code (e.g. *#9999# or 0000). Dialing this code in the dialpad exits Stranger Mode."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = codeDraft,
                        onValueChange = { input ->
                            codeDraft = input.filter { it.isDigit() || it == '*' || it == '#' }
                        },
                        label = { Text(tr("Exit Code")) },
                        singleLine = true,
                        shape = rivoScaledShape(14f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                Row {
                    if (exitCode.isNotEmpty() && enterCode.isEmpty()) {
                        TextButton(onClick = {
                            exitCode = ""
                            prefs.setString(PreferenceManager.KEY_STRANGER_EXIT_CODE, "")
                            showExitCodeDialog = false
                        }) {
                            Text(tr("Clear"), color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { showExitCodeDialog = false }) {
                        Text(tr("Cancel"))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cleaned = codeDraft.trim()
                    when {
                        cleaned.length < 2 -> {
                            Toast.makeText(context, AppStrings.t("Code must be at least 2 characters"), Toast.LENGTH_SHORT).show()
                        }
                        enterCode.isNotEmpty() && cleaned == enterCode -> {
                            Toast.makeText(context, AppStrings.t("Entry and exit codes must be different"), Toast.LENGTH_SHORT).show()
                        }
                        else -> {
                            exitCode = cleaned
                            prefs.setString(PreferenceManager.KEY_STRANGER_EXIT_CODE, cleaned)
                            showExitCodeDialog = false
                        }
                    }
                }) {
                    Text(tr("Save"))
                }
            }
        )
    }

    // ── Add / Manage Fake Contacts Dialog ─────────────────────────────────────
    if (showFakeContactsDialog) {
        var nameDraft by remember(showFakeContactsDialog) { mutableStateOf("") }
        var phoneDraft by remember(showFakeContactsDialog) { mutableStateOf("") }
        var emailDraft by remember(showFakeContactsDialog) { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFakeContactsDialog = false },
            shape = rivoScaledShape(28f),
            title = { Text(tr("Fake Contacts")) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = tr("Fake contacts appear only inside Stranger Mode and are never saved to your device."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text(tr("Name")) },
                        singleLine = true,
                        shape = rivoScaledShape(14f),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phoneDraft,
                        onValueChange = { phoneDraft = it },
                        label = { Text(tr("Phone Number")) },
                        singleLine = true,
                        shape = rivoScaledShape(14f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailDraft,
                        onValueChange = { emailDraft = it },
                        label = { Text(tr("Email (optional)")) },
                        singleLine = true,
                        shape = rivoScaledShape(14f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (fakeContacts.isNotEmpty()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        Text(
                            text = tr("Saved Fake Contacts"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(fakeContacts, key = { it.id }) { fc ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RivoAvatar(
                                        name = fc.name,
                                        photoUri = null,
                                        size = 36.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = fc.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val phone = fc.phoneNumbers.firstOrNull().orEmpty()
                                        if (phone.isNotBlank()) {
                                            Text(
                                                text = phone,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            StrangerModeManager.removeFakeContact(prefs, fc.id)
                                            Toast.makeText(context, AppStrings.t("Fake contact removed"), Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = tr("Remove"),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showFakeContactsDialog = false }) {
                    Text(tr("Close"))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nameDraft.isBlank() && phoneDraft.isBlank()) {
                            Toast.makeText(context, AppStrings.t("Enter a name or phone number"), Toast.LENGTH_SHORT).show()
                        } else {
                            StrangerModeManager.addFakeContact(
                                prefs = prefs,
                                name = nameDraft,
                                phoneNumber = phoneDraft,
                                email = emailDraft
                            )
                            nameDraft = ""
                            phoneDraft = ""
                            emailDraft = ""
                            Toast.makeText(context, AppStrings.t("Fake contact added"), Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(tr("Add"))
                }
            }
        )
    }
}
