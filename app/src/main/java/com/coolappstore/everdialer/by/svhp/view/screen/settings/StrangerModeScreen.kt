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

    val allowedIds = remember(settingsVer) { StrangerModeManager.getAllowedContactIds(prefs) }
    var eraseOnClose by remember(settingsVer) { mutableStateOf(StrangerModeManager.isEraseOnCloseEnabled(prefs)) }
    var reauthEveryOpen by remember(settingsVer) { mutableStateOf(StrangerModeManager.shouldReauthEveryOpen(prefs)) }
    var hideCallLogs by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideCallLogsEnabled(prefs)) }
    var hideFavourites by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideFavouritesEnabled(prefs)) }
    var hideNotes by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideNotesEnabled(prefs)) }
    var hideHiddenContacts by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideHiddenContactsEnabled(prefs)) }
    var hideSms by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideSmsEnabled(prefs)) }
    var hideInSettings by remember(settingsVer) { mutableStateOf(StrangerModeManager.isHideInSettingsEnabled(prefs)) }
    var maskCallerNames by remember(settingsVer) { mutableStateOf(StrangerModeManager.isMaskCallerNamesEnabled(prefs)) }
    var exitCode by remember(settingsVer) { mutableStateOf(StrangerModeManager.getExitCode(prefs)) }
    var requireAuthOnExit by remember(settingsVer) { mutableStateOf(StrangerModeManager.isRequireAuthOnExit(prefs)) }

    var showCredentialSetup by remember { mutableStateOf(false) }
    var showContactPicker by remember { mutableStateOf(false) }
    var showExitCodeDialog by remember { mutableStateOf(false) }
    var contactSearch by remember { mutableStateOf("") }

    val featuresEnabled = isMainAuthSet
    val sectionAlpha = if (featuresEnabled) 1f else 0.35f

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
                if (!isMainAuthSet) {
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr("Main Authentication Required"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = tr("Set up a main PIN, Password, or Pattern in Passwords & Security first. All Stranger Mode options are disabled until then."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Category 1: Stranger Unlock Credential ─────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Stranger Unlock Credential")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
                            val (methodTitle, methodIcon, methodColor) = when (mainMethod) {
                                "password" -> Triple("Stranger Password", Icons.Default.Key, Color(0xFF4CAF50))
                                "pattern" -> Triple("Stranger Pattern", Icons.Default.Pattern, Color(0xFFFF9800))
                                else -> Triple("Stranger PIN", Icons.Default.Pin, Color(0xFF2196F3))
                            }
                            val supportingText = when {
                                !isMainAuthSet -> "Set up main authentication first"
                                hasStrangerCredential -> "Configured • Entering this unlocks Stranger Mode"
                                else -> "Tap to set a different ${mainMethod.replaceFirstChar { it.uppercase() }}"
                            }

                            RivoListItem(
                                headline = methodTitle,
                                supporting = supportingText,
                                leadingIcon = methodIcon,
                                iconContainerColor = methodColor,
                                trailingIcon = if (hasStrangerCredential) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                                onClick = {
                                    if (featuresEnabled) {
                                        showCredentialSetup = true
                                    } else {
                                        Toast.makeText(context, AppStrings.t("Set up main authentication first"), Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )

                            if (hasStrangerCredential) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Remove Stranger Credential",
                                    supporting = "Disable Stranger Mode unlock",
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
                                supporting = "Hide existing SMS conversations in Stranger Mode",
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
                        }
                    }
                }

                // ── Category 3: Session & Privacy Behavior ─────────────────────────
                Column(modifier = Modifier.alpha(sectionAlpha)) {
                    RivoSectionHeader("Session & Privacy Behavior")
                    RivoScrollAnimatedItem {
                        RivoExpressiveCard {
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
            }
        }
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
                    if (exitCode.isNotEmpty()) {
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
                    if (cleaned.length < 2) {
                        Toast.makeText(context, AppStrings.t("Code must be at least 2 characters"), Toast.LENGTH_SHORT).show()
                    } else {
                        exitCode = cleaned
                        prefs.setString(PreferenceManager.KEY_STRANGER_EXIT_CODE, cleaned)
                        showExitCodeDialog = false
                    }
                }) {
                    Text(tr("Save"))
                }
            }
        )
    }
}
