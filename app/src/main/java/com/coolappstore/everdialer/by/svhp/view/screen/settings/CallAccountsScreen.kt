package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.telecom.TelecomManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.coolappstore.everdialer.by.svhp.controller.sip.SipManager
import com.coolappstore.everdialer.by.svhp.controller.sip.SipRegistrationService
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.modal.data.SipAccount
import com.coolappstore.everdialer.by.svhp.modal.data.SipTransport
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.linphone.core.RegistrationState
import java.util.UUID

private val ColorBlue = Color(0xFF2196F3)
private val ColorGreen = Color(0xFF4CAF50)
private val ColorAmber = Color(0xFFFF9800)
private val ColorRed = Color(0xFFE53935)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun CallAccountsScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val sipManager = koinInject<SipManager>()
    val listState = rememberLazyListState()
    val settingsVersion by prefs.settingsChanged.collectAsState()

    val sipAccounts = remember(settingsVersion) { prefs.getSipAccounts() }
    val incomingSipEnabled = remember(settingsVersion) { prefs.isSipIncomingCallsEnabled() }
    val registrationStates by sipManager.registrationStates.collectAsState()

    var editingAccount by remember { mutableStateOf<SipAccount?>(null) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { /* Best-effort prompt before SIP calling */ }

    fun saveAndSync(updated: List<SipAccount>) {
        prefs.saveSipAccounts(updated)
        SipRegistrationService.syncServiceState(context)
        if (updated.any { it.enabled } &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED
        ) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    if (showAccountDialog) {
        SipAccountEditorDialog(
            initial = editingAccount,
            onDismiss = {
                showAccountDialog = false
                editingAccount = null
            },
            onSave = { saved ->
                saveAndSync(upsertSipAccount(sipAccounts, saved))
                showAccountDialog = false
                editingAccount = null
            },
            onDelete = editingAccount?.let { target ->
                {
                    saveAndSync(sipAccounts.filterNot { it.id == target.id })
                    showAccountDialog = false
                    editingAccount = null
                }
            }
        )
    }

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "SIP & Calling Accounts",
                onBackClick = { navigator.navigateUp() }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingAccount = null
                    showAccountDialog = true
                },
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text(tr("Add SIP")) }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            padding.calculateBottomPadding()
        )
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RivoSectionHeader("System Calling Accounts")
                RivoExpressiveCard {
                    RivoListItem(
                        headline = "Manage Calling Accounts",
                        supporting = "SIM cards and system calling accounts",
                        leadingIcon = Icons.Outlined.SimCard,
                        iconContainerColor = ColorBlue,
                        onClick = { openCallingAccountsSettings(context) }
                    )
                }
            }

            item {
                RivoSectionHeader("SIP Accounts")
                RivoExpressiveCard {
                    RivoSwitchListItem(
                        headline = "Incoming SIP calls",
                        supporting = "Stay connected to SIP server in the background. Disable to save battery (outgoing calls only).",
                        leadingIcon = Icons.Outlined.BatterySaver,
                        iconContainerColor = ColorGreen,
                        checked = incomingSipEnabled,
                        onCheckedChange = { checked ->
                            prefs.setSipIncomingCallsEnabled(checked)
                            SipRegistrationService.syncServiceState(context)
                        }
                    )
                }
            }

            if (sipAccounts.isEmpty()) {
                item {
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "No SIP accounts configured",
                            supporting = "Tap \"Add SIP\" to configure a VoIP account",
                            leadingIcon = Icons.Outlined.PhoneInTalk,
                            iconContainerColor = ColorBlue,
                            onClick = {
                                editingAccount = null
                                showAccountDialog = true
                            }
                        )
                    }
                }
            } else {
                items(sipAccounts, key = { it.id }) { account ->
                    SipAccountStatusCard(
                        account = account,
                        regState = registrationStates[account.id],
                        incomingSipEnabled = incomingSipEnabled,
                        onEditClick = {
                            editingAccount = account
                            showAccountDialog = true
                        },
                        onToggleEnabled = { checked ->
                            saveAndSync(
                                sipAccounts.map {
                                    if (it.id == account.id) it.copy(enabled = checked) else it
                                }
                            )
                        }
                    )
                }
            }
        }
    }
}

internal fun upsertSipAccount(existing: List<SipAccount>, saved: SipAccount): List<SipAccount> {
    val normalized = if (saved.isDefaultForSipUri) {
        existing.map { it.copy(isDefaultForSipUri = false) }
    } else {
        existing
    }
    val exists = normalized.any { it.id == saved.id }
    return if (exists) {
        normalized.map { if (it.id == saved.id) saved else it }
    } else {
        normalized + saved
    }
}

internal fun openCallingAccountsSettings(context: android.content.Context) {
    val intent = Intent(TelecomManager.ACTION_CHANGE_PHONE_ACCOUNTS).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
    try {
        context.startActivity(intent)
    } catch (_: Throwable) {
        try {
            context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (_: Throwable) {}
    }
}

@Composable
internal fun SipAccountStatusCard(
    account: SipAccount,
    regState: RegistrationState?,
    incomingSipEnabled: Boolean,
    onEditClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    val (statusText, statusColor) = when {
        !account.enabled -> tr("Disabled") to MaterialTheme.colorScheme.outline
        !incomingSipEnabled -> tr("Outgoing only") to MaterialTheme.colorScheme.outline
        regState == RegistrationState.Ok -> tr("Registered") to ColorGreen
        regState == RegistrationState.Progress || regState == RegistrationState.Refreshing -> tr("Connecting") to ColorAmber
        regState == RegistrationState.Failed -> tr("Error") to ColorRed
        else -> tr("Connecting") to ColorAmber
    }

    RivoExpressiveCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onEditClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.label.ifBlank { "${account.username}@${account.domain}" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${account.username}@${account.domain}:${account.port} (${account.transport.name})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = buildString {
                        append(statusText)
                        if (account.isDefaultForSipUri) append(" • ${tr("Default for sip:")}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = account.enabled,
                onCheckedChange = onToggleEnabled
            )
        }
    }
}

@Composable
internal fun SipAccountEditorDialog(
    initial: SipAccount?,
    onDismiss: () -> Unit,
    onSave: (SipAccount) -> Unit,
    onDelete: (() -> Unit)?
) {
    val roundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    var label by remember { mutableStateOf(initial?.label.orEmpty()) }
    var username by remember { mutableStateOf(initial?.username.orEmpty()) }
    var password by remember { mutableStateOf(initial?.password.orEmpty()) }
    var showPassword by remember { mutableStateOf(false) }
    var domain by remember { mutableStateOf(initial?.domain.orEmpty()) }
    var transport by remember { mutableStateOf(initial?.transport ?: SipTransport.TLS) }
    var portText by remember { mutableStateOf((initial?.port ?: 5061).toString()) }
    var outboundProxy by remember { mutableStateOf(initial?.outboundProxy.orEmpty()) }
    var isDefaultForSipUri by remember { mutableStateOf(initial?.isDefaultForSipUri ?: true) }

    val isValid = username.isNotBlank() && domain.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(roundness.dp),
        title = { Text(tr(if (initial == null) "Add SIP Account" else "Edit SIP Account")) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(tr("Label (optional)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(tr("Username")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(tr("Password")) },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = domain,
                    onValueChange = { domain = it },
                    label = { Text(tr("Domain / Host")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = portText,
                        onValueChange = { portText = it.filter(Char::isDigit).take(5) },
                        label = { Text(tr("Port")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(100.dp)
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SipTransport.entries.forEach { option ->
                            FilterChip(
                                selected = transport == option,
                                onClick = {
                                    val prevDefaultPort = if (transport == SipTransport.TLS) "5061" else "5060"
                                    transport = option
                                    if (portText == prevDefaultPort) {
                                        portText = if (option == SipTransport.TLS) "5061" else "5060"
                                    }
                                },
                                label = { Text(option.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = outboundProxy,
                    onValueChange = { outboundProxy = it },
                    label = { Text(tr("Outbound Proxy (optional)")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isDefaultForSipUri = !isDefaultForSipUri }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr("Default for sip: links"),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = isDefaultForSipUri,
                        onCheckedChange = { isDefaultForSipUri = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = {
                    val port = portText.toIntOrNull() ?: 5060
                    onSave(
                        SipAccount(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            label = label.trim().ifBlank { "${username.trim()}@${domain.trim()}" },
                            username = username.trim(),
                            domain = domain.trim(),
                            password = password,
                            port = port,
                            transport = transport,
                            outboundProxy = outboundProxy.trim().ifBlank { null },
                            enabled = initial?.enabled ?: true,
                            isDefaultForSipUri = isDefaultForSipUri
                        )
                    )
                }
            ) {
                Text(tr("Save"))
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(tr("Delete"), color = ColorRed)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(tr("Cancel"))
                }
            }
        }
    )
}
