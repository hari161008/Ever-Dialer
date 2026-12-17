package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.sip.SipManager
import com.coolappstore.everdialer.by.svhp.controller.sip.SipRegistrationService
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.modal.data.SipAccount
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.modal.data.ContactAccount
import com.coolappstore.everdialer.by.svhp.modal.data.ContactGroup
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.generated.destinations.CallAccountsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SpeedDialScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SoundVibrationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.UssdCodesScreenDestination
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

private val ColorGreen   = Color(0xFF4CAF50)
private val ColorIndigo  = Color(0xFF3F51B5)
private val ColorTeal    = Color(0xFF009688)
private val ColorAmber   = Color(0xFFFF9800)
private val ColorBlue    = Color(0xFF2196F3)
private val ColorRed     = Color(0xFFE53935)
private val ColorBluGrey = Color(0xFF607D8B)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SimAndCallPlacementScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val prefs = koinInject<PreferenceManager>()
    val syncManager = koinInject<com.coolappstore.everdialer.by.svhp.controller.util.PcBluetoothSyncManager>()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var showContactsToDisplayDialog by remember { mutableStateOf(false) }
    var defaultSim by remember {
        mutableStateOf(com.coolappstore.everdialer.by.svhp.controller.util.syncDefaultSimFromSystem(context, prefs))
    }
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                defaultSim = com.coolappstore.everdialer.by.svhp.controller.util.syncDefaultSimFromSystem(context, prefs)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var showSimDialog by remember { mutableStateOf(false) }
    val activeSimCount = remember { prefs.getActiveSimCount() }
    val hasTwoSims = remember {
        activeSimCount >= 2 || run {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? android.telecom.TelecomManager
            try { (tm?.callCapablePhoneAccounts?.size ?: 0) >= 2 } catch (_: Throwable) { false }
        }
    }
    var showSimButtonsInDialpad by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_SIM_BUTTONS_IN_DIALPAD, false))
    }
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val isProLocked = rememberIsProLocked()
    var confirmPlacingCall by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONFIRM_PLACING_CALL, false))
    }
    var showSimColorDialog by remember { mutableStateOf(false) }
    var missedCallNotification by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_MISSED_CALL_NOTIFICATION, false))
    }
    var showDefaultSpeakerMicDialog by remember { mutableStateOf(false) }
    var showDefaultRingPriorityDialog by remember { mutableStateOf(false) }
    val defaultSpeakerRoute = remember(settingsVersion) {
        prefs.getString(PreferenceManager.KEY_DEFAULT_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EXTERNAL) ?: PreferenceManager.SPEAKER_ROUTE_EXTERNAL
    }
    val usePreviousAudioConfig = remember(settingsVersion) {
        prefs.getBoolean(PreferenceManager.KEY_USE_PREVIOUS_CALL_AUDIO_CONFIG, false)
    }
    val defaultRingPriority = remember(settingsVersion) {
        prefs.getString(PreferenceManager.KEY_DEFAULT_RING_PRIORITY, PreferenceManager.RING_PRIORITY_BOTH) ?: PreferenceManager.RING_PRIORITY_BOTH
    }

    val sipManager = koinInject<SipManager>()
    val sipAccounts = remember(settingsVersion) { prefs.getSipAccounts() }
    val incomingSipEnabled = remember(settingsVersion) { prefs.isSipIncomingCallsEnabled() }
    val registrationStates by sipManager.registrationStates.collectAsState()
    var editingSipAccount by remember { mutableStateOf<SipAccount?>(null) }
    var showSipEditorDialog by remember { mutableStateOf(false) }

    val sipMicPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Best-effort prompt before SIP calling */ }

    fun saveAndSyncSipAccounts(updated: List<SipAccount>) {
        prefs.saveSipAccounts(updated)
        SipRegistrationService.syncServiceState(context)
        if (updated.any { it.enabled } &&
            androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            sipMicPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    if (showSipEditorDialog) {
        SipAccountEditorDialog(
            initial = editingSipAccount,
            onDismiss = {
                showSipEditorDialog = false
                editingSipAccount = null
            },
            onSave = { saved ->
                saveAndSyncSipAccounts(upsertSipAccount(sipAccounts, saved))
                showSipEditorDialog = false
                editingSipAccount = null
            },
            onDelete = editingSipAccount?.let { target ->
                {
                    saveAndSyncSipAccounts(sipAccounts.filterNot { it.id == target.id })
                    showSipEditorDialog = false
                    editingSipAccount = null
                }
            }
        )
    }

    if (showContactsToDisplayDialog) {
        val contactsVM: ContactsViewModel = org.koin.compose.viewmodel.koinActivityViewModel()
        val accounts by contactsVM.availableAccounts.collectAsState()
        val groups by contactsVM.contactGroups.collectAsState()
        val selectedAccountKey by contactsVM.selectedAccountKey.collectAsState()
        val selectedGroupId by contactsVM.selectedGroupId.collectAsState()
        val contacts by contactsVM.allContacts.collectAsState()

        LaunchedEffect(Unit) {
            contactsVM.fetchAvailableAccounts()
            contactsVM.fetchContactGroups()
        }

        ContactsToDisplaySheet(
            accounts = accounts,
            groups = groups,
            selectedAccountKey = selectedAccountKey,
            selectedGroupId = selectedGroupId,
            totalCount = accounts.sumOf { it.contactCount }.takeIf { it > 0 } ?: contacts.size,
            onSelectAccount = { key ->
                contactsVM.setAccountFilter(key)
                showContactsToDisplayDialog = false
            },
            onSelectGroup = { groupId ->
                contactsVM.setGroupFilter(groupId)
                showContactsToDisplayDialog = false
            },
            onDismiss = { showContactsToDisplayDialog = false },
            contactsVM = contactsVM
        )
    }

    if (showSimDialog) {
        val simOptions = remember(hasTwoSims) {
            buildList {
                add(0 to "Ask every time")
                add(1 to "SIM 1")
                if (hasTwoSims) {
                    add(2 to "SIM 2")
                    add(3 to "Use SIM based on call logs")
                }
            }
        }
        val simAppRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
        AlertDialog(
            onDismissRequest = { showSimDialog = false },
            shape = RoundedCornerShape(simAppRoundness.dp),
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default SIM")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    simOptions.forEach { (index, label) ->
                        val selectOption = {
                            defaultSim = index
                            prefs.setInt(PreferenceManager.KEY_DEFAULT_SIM, index)
                            prefs.setBoolean(PreferenceManager.KEY_USE_SIM_FROM_CALL_LOG, index == 3)
                            val currentSysSim = com.coolappstore.everdialer.by.svhp.controller.util.getSystemDefaultSimIndex(context)
                            if (currentSysSim != null) {
                                prefs.setInt(PreferenceManager.KEY_LAST_SYNCED_SYSTEM_DEFAULT_SIM, currentSysSim)
                            }
                            showSimDialog = false
                        }
                        AppNameStyleRadioOptionRow(
                            label = label,
                            selected = defaultSim == index,
                            cornerRadiusDp = simAppRoundness,
                            onClick = selectOption
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSimDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    if (showSimColorDialog) {
        SimColorsCustomizationDialog(
            onDismissRequest = { showSimColorDialog = false }
        )
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Sim And Call Placement",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSearchEntryPoint(navigator = navigator)

            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    SimCallSectionLabel("Accounts & Placement")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Default SIM",
                            supporting = when (defaultSim) {
                                0 -> "Ask every time"
                                1 -> "SIM 1"
                                2 -> "SIM 2"
                                3 -> "Use SIM based on call logs"
                                else -> "Ask every time"
                            },
                            leadingIcon = Icons.Outlined.SimCard,
                            iconContainerColor = ColorGreen,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight(
                                if (highlightedKey == "use_sim_from_call_log") "use_sim_from_call_log" else "default_sim",
                                highlightedKey
                            ) { highlightedKey = null },
                            onClick = { showSimDialog = true }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        ProLockedContainer(
                            isLocked = isProLocked,
                            onLockedClick = {
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = proRowShape()
                        ) {
                            RivoSwitchListItem(
                                headline = "Confirm placing a call",
                                supporting = "Ask for confirmation before placing any outgoing call",
                                leadingIcon = Icons.Outlined.CheckCircle,
                                iconContainerColor = ColorIndigo,
                                checked = confirmPlacingCall,
                                modifier = Modifier.settingsSearchHighlight("confirm_placing_call", highlightedKey) { highlightedKey = null },
                                onCheckedChange = {
                                    confirmPlacingCall = it
                                    prefs.setBoolean(PreferenceManager.KEY_CONFIRM_PLACING_CALL, it)
                                    try { syncManager.triggerSyncNow() } catch (_: Exception) {}
                                }
                            )
                        }
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Speed Dial",
                            supporting = "Configure 3x3 speed dial grid (Keys 1–9) and voicemail",
                            leadingIcon = Icons.Outlined.Speed,
                            iconContainerColor = ColorTeal,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("speed_dial", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(SpeedDialScreenDestination) }
                        )
                        if (hasTwoSims) {
                            HorizontalDivider(
                                Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoSwitchListItem(
                                headline = "Show SIM buttons instead of dial button",
                                supporting = "Shows SIM 1 and SIM 2 buttons in place of the call button on the dialpad. Useful when a default SIM is set to easily place calls from either SIM without changing defaults.",
                                leadingIcon = Icons.Outlined.Dialpad,
                                iconContainerColor = ColorTeal,
                                checked = showSimButtonsInDialpad,
                                modifier = Modifier.settingsSearchHighlight("show_sim_buttons_in_dialpad", highlightedKey) { highlightedKey = null },
                                onCheckedChange = {
                                    showSimButtonsInDialpad = it
                                    prefs.setBoolean(PreferenceManager.KEY_SHOW_SIM_BUTTONS_IN_DIALPAD, it)
                                }
                            )
                            HorizontalDivider(
                                Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            RivoListItem(
                                headline = "Customize SIM Colors",
                                supporting = "Choose custom colors for SIM 1 and SIM 2",
                                leadingIcon = Icons.Outlined.Palette,
                                iconContainerColor = ColorAmber,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("customize_sim_colors", highlightedKey) { highlightedKey = null },
                                onClick = { showSimColorDialog = true }
                            )
                        }
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Contacts to display",
                            supporting = "Choose which accounts' contacts are shown",
                            leadingIcon = Icons.Outlined.Contacts,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("contacts_to_display", highlightedKey) { highlightedKey = null },
                            onClick = { showContactsToDisplayDialog = true }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Missed Call Notification",
                            supporting = if (missedCallNotification) "Showing missed call notifications through Ever Dialer" else "Missed call notifications disabled in Ever Dialer",
                            leadingIcon = Icons.AutoMirrored.Filled.CallMissed,
                            iconContainerColor = ColorRed,
                            checked = missedCallNotification,
                            modifier = Modifier.settingsSearchHighlight("missed_call_notification", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                missedCallNotification = it
                                prefs.setBoolean(PreferenceManager.KEY_MISSED_CALL_NOTIFICATION, it)
                                if (it) {
                                    com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.updateBadge(context)
                                } else {
                                    (context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager)?.cancel(
                                        com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.MISSED_CALLS_NOTIF_ID
                                    )
                                }
                            }
                        )
                    }
                }
            }

            if (showDefaultSpeakerMicDialog) {
                DefaultSpeakerMicDialog(
                    prefs = prefs,
                    onDismiss = { showDefaultSpeakerMicDialog = false }
                )
            }

            if (showDefaultRingPriorityDialog) {
                DefaultRingPriorityDialog(
                    prefs = prefs,
                    onDismiss = { showDefaultRingPriorityDialog = false }
                )
            }

            RivoAnimatedSection(delayMs = 20L) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SimCallSectionLabel(tr("SIP Calling (VoIP)"))
                    RivoExpressiveCard(
                        modifier = Modifier.settingsSearchHighlight("sip_accounts", highlightedKey) { highlightedKey = null }
                    ) {
                        RivoListItem(
                            headline = "SIP & Calling Accounts",
                            supporting = if (sipAccounts.isEmpty()) {
                                "Add and manage VoIP / SIP accounts"
                            } else {
                                "${sipAccounts.count { it.enabled }} enabled of ${sipAccounts.size} SIP account(s)"
                            },
                            leadingIcon = Icons.Outlined.PhoneInTalk,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = { navigator.navigate(CallAccountsScreenDestination()) }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Incoming SIP calls",
                            supporting = "Stay connected to SIP server in the background for incoming calls",
                            leadingIcon = Icons.Outlined.BatterySaver,
                            iconContainerColor = ColorGreen,
                            checked = incomingSipEnabled,
                            onCheckedChange = { checked ->
                                prefs.setSipIncomingCallsEnabled(checked)
                                SipRegistrationService.syncServiceState(context)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Add SIP Account",
                            supporting = "Configure a new SIP/VoIP account (TLS, TCP, or UDP)",
                            leadingIcon = Icons.Outlined.Add,
                            iconContainerColor = ColorTeal,
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = {
                                editingSipAccount = null
                                showSipEditorDialog = true
                            }
                        )
                    }
                    sipAccounts.forEach { account ->
                        SipAccountStatusCard(
                            account = account,
                            regState = registrationStates[account.id],
                            incomingSipEnabled = incomingSipEnabled,
                            onEditClick = {
                                editingSipAccount = account
                                showSipEditorDialog = true
                            },
                            onToggleEnabled = { checked ->
                                saveAndSyncSipAccounts(
                                    sipAccounts.map {
                                        if (it.id == account.id) it.copy(enabled = checked) else it
                                    }
                                )
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 30L) {
                Column {
                    SimCallSectionLabel("Sound & Vibration")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Default Ongoing Call Speaker",
                            supporting = if (usePreviousAudioConfig) {
                                "Use previously used configuration"
                            } else {
                                when (defaultSpeakerRoute) {
                                    PreferenceManager.SPEAKER_ROUTE_EAR -> "Ear speaker"
                                    PreferenceManager.SPEAKER_ROUTE_SPEAKER -> "Speaker"
                                    else -> "External speaker"
                                }
                            },
                            leadingIcon = Icons.Outlined.VolumeUp,
                            iconContainerColor = ColorIndigo,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("default_speaker_mic", highlightedKey) { highlightedKey = null },
                            onClick = { showDefaultSpeakerMicDialog = true }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Default Ring Priority",
                            supporting = when (defaultRingPriority) {
                                PreferenceManager.RING_PRIORITY_EXTERNAL_ONLY -> "External speaker only if connected"
                                PreferenceManager.RING_PRIORITY_PHONE_ONLY -> "Phone speaker only even if external connected"
                                else -> "Both External and Phone Speaker"
                            },
                            leadingIcon = Icons.Outlined.NotificationsActive,
                            iconContainerColor = ColorTeal,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("default_ring_priority", highlightedKey) { highlightedKey = null },
                            onClick = { showDefaultRingPriorityDialog = true }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Sound & Vibration",
                            supporting = "Ringtones and dialpad tones",
                            leadingIcon = Icons.Outlined.VolumeUp,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("sound_vibration_link", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(SoundVibrationScreenDestination()) }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 60L) {
                Column {
                    SimCallSectionLabel("System Accounts")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Open System Additional Settings",
                            supporting = "Manage phone accounts in Android system settings",
                            leadingIcon = Icons.Outlined.Settings,
                            iconContainerColor = ColorBluGrey,
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = { openSystemAdditionalSettings(context) }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "USSD & Secret Codes",
                            supporting = "Carrier codes, network settings, and hardware diagnostics",
                            leadingIcon = Icons.Outlined.Key,
                            iconContainerColor = ColorTeal,
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = { navigator.navigate(UssdCodesScreenDestination()) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
        }
    }
}

@Composable
private fun SimCallSectionLabel(text: String) {
    Text(
        text = tr(text),
        style = MaterialTheme.typography.titleMedium,
        color = rivoHeadingColor(),
        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
    )
}

/** Opens Android's system Phone Account settings, falling back to general Settings. */
internal fun openSystemAdditionalSettings(context: Context) {
    try {
        val intent = Intent().apply {
            component = ComponentName(
                "com.android.phone",
                "com.android.phone.settings.PhoneAccountSettingsActivity"
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Couldn't open system settings"), Toast.LENGTH_SHORT).show()
        }
    }
}
