package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.util.PcBluetoothSyncManager
import com.coolappstore.everdialer.by.svhp.controller.util.PcSyncStatus
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.rivoScaledPillShape
import com.coolappstore.everdialer.by.svhp.view.components.rivoScaledShape
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun PcConnectScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val prefs = koinInject<PreferenceManager>()
    val syncManager = koinInject<PcBluetoothSyncManager>()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    val settingsVer by prefs.settingsChanged.collectAsState()
    val bluetoothSyncEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_BLUETOOTH_ENABLED, false)
    }
    var promoDismissed by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_CONNECT_PROMO_DISMISSED, false))
    }

    val syncStatus by syncManager.status.collectAsState()
    val connectedDevice by syncManager.connectedDeviceName.collectAsState()
    val lastSyncTime by syncManager.lastSyncTimestamp.collectAsState()

    var hasPermission by remember {
        mutableStateOf(syncManager.hasBluetoothPermission())
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results.values.all { it }
        hasPermission = granted
        if (granted) {
            if (!bluetoothSyncEnabled) {
                prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_BLUETOOTH_ENABLED, true)
                syncManager.onBluetoothSyncToggled(true)
            }
            syncManager.triggerSyncNow()
        }
    }

    fun triggerHaptic() {
        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
            performAppHaptic(
                context,
                prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
            )
        }
    }

    var syncFavorites by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_FAVOURITES, true))
    }
    var syncCallLogs by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CALL_LOGS, true))
    }
    var syncContacts by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACTS, true))
    }
    var syncSms by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_SMS, true))
    }
    var syncNotes by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_NOTES, true))
    }
    var syncContactPfp by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACT_PFP, true))
    }
    var syncDynamicColors by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_DYNAMIC_COLORS, true))
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "PC Connect",
                onBackClick = { navigator.navigateUp() },
                endActions = {
                    IconButton(
                        onClick = {
                            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.92f, 0.05f)
                            navigator.navigate(
                                com.ramcosta.composedestinations.generated.destinations.PcSyncSettingsScreenDestination()
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "PC Sync Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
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
            com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)

            // ── Dismissible Dreamy PC App Promo Card (Top of PC Sync Container) ──
            AnimatedVisibility(
                visible = !promoDismissed,
                enter = fadeIn(tween(260)) + expandVertically(tween(280)),
                exit = fadeOut(tween(200)) + shrinkVertically(tween(240))
            ) {
                RivoAnimatedSection(delayMs = 0L) {
                    PcDownloadPromoCard(
                        onDismiss = {
                            promoDismissed = true
                            prefs.setBoolean(PreferenceManager.KEY_PC_CONNECT_PROMO_DISMISSED, true)
                        },
                        onActionClick = {
                            triggerHaptic()
                            navigator.navigate(
                                com.ramcosta.composedestinations.generated.destinations.PcSyncSettingsScreenDestination()
                            )
                        }
                    )
                }
            }

            // ── Unified Connected Hero Card & Sync Action Area (Above "To sync") ──
            RivoAnimatedSection(delayMs = 0L) {
                Surface(
                    shape = pcScaledShape(32f),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .settingsSearchHighlight("pc_bluetooth_sync", highlightedKey) { highlightedKey = null }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // ── Top Hero Banner (Dual Pane) ──
                        ExpressivePcConnectionHeroCard(
                            syncStatus = syncStatus,
                            connectedDevice = connectedDevice,
                            bluetoothSyncEnabled = bluetoothSyncEnabled,
                            onCardClick = {
                                if (!bluetoothSyncEnabled) {
                                    navigator.navigate(
                                        com.ramcosta.composedestinations.generated.destinations.PcSyncSettingsScreenDestination()
                                    )
                                }
                            }
                        )

                        // ── Device & Last Sync Stat Cards ──
                        PcConnectionStatsRow(
                            syncStatus = syncStatus,
                            connectedDevice = connectedDevice,
                            lastSyncTime = lastSyncTime,
                            bluetoothSyncEnabled = bluetoothSyncEnabled
                        )

                        // ── Modern Tactile Action Button ──
                        ExpressivePcSyncActionArea(
                            syncStatus = syncStatus,
                            bluetoothSyncEnabled = bluetoothSyncEnabled,
                            onSyncClick = {
                                triggerHaptic()
                                if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.BLUETOOTH_CONNECT,
                                            Manifest.permission.BLUETOOTH_SCAN
                                        )
                                    )
                                } else if (!bluetoothSyncEnabled) {
                                    navigator.navigate(
                                        com.ramcosta.composedestinations.generated.destinations.PcSyncSettingsScreenDestination()
                                    )
                                } else {
                                    syncManager.triggerSyncNow()
                                }
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 60L) {
                Column {
                    SectionLabel("To sync")
                    RivoExpressiveCard {
                        // 1. Favourites
                        RivoSwitchListItem(
                            headline = "Favourites",
                            supporting = "Sync starred & favorite contacts",
                            leadingIcon = Icons.Default.Favorite,
                            iconContainerColor = Color(0xFFE91E63),
                            checked = syncFavorites,
                            enabled = bluetoothSyncEnabled,
                            modifier = Modifier.settingsSearchHighlight("pc_sync_favourites", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { isChecked ->
                                syncFavorites = isChecked
                                prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_FAVOURITES, isChecked)
                                syncManager.triggerSyncNow()
                            }
                        )
                        CardDivider()

                        // 2. Call Logs
                        RivoSwitchListItem(
                            headline = "Call Logs",
                            supporting = "Sync incoming, outgoing, and missed call history",
                            leadingIcon = Icons.Default.History,
                            iconContainerColor = Color(0xFF4CAF50),
                            checked = syncCallLogs,
                            enabled = bluetoothSyncEnabled,
                            modifier = Modifier.settingsSearchHighlight("pc_sync_call_logs", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { isChecked ->
                                syncCallLogs = isChecked
                                prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_CALL_LOGS, isChecked)
                                syncManager.triggerSyncNow()
                            }
                        )
                        CardDivider()

                        // 3. Contacts
                        RivoSwitchListItem(
                            headline = "Contacts",
                            supporting = "Sync full contact list and details",
                            leadingIcon = Icons.Default.Person,
                            iconContainerColor = Color(0xFF2196F3),
                            checked = syncContacts,
                            enabled = bluetoothSyncEnabled,
                            modifier = Modifier.settingsSearchHighlight("pc_sync_contacts", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { isChecked ->
                                syncContacts = isChecked
                                prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_CONTACTS, isChecked)
                                syncManager.triggerSyncNow()
                            }
                        )
                        CardDivider()

                        // 4. SMS
                        RivoSwitchListItem(
                            headline = "SMS",
                            supporting = "Sync text message conversations and chats",
                            leadingIcon = Icons.Default.Chat,
                            iconContainerColor = Color(0xFF9C27B0),
                            checked = syncSms,
                            enabled = bluetoothSyncEnabled,
                            modifier = Modifier.settingsSearchHighlight("pc_sync_sms", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { isChecked ->
                                syncSms = isChecked
                                prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_SMS, isChecked)
                                syncManager.triggerSyncNow()
                            }
                        )
                        CardDivider()

                        // 5. Notes
                        RivoSwitchListItem(
                            headline = "Notes",
                            supporting = "Sync call notes and custom notes",
                            leadingIcon = Icons.Default.Note,
                            iconContainerColor = Color(0xFFFF9800),
                            checked = syncNotes,
                            enabled = bluetoothSyncEnabled,
                            modifier = Modifier.settingsSearchHighlight("pc_sync_notes", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { isChecked ->
                                syncNotes = isChecked
                                prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_NOTES, isChecked)
                                syncManager.triggerSyncNow()
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = if (!bluetoothSyncEnabled) 100L else 50L) {
                RivoExpressiveCard {
                    RivoSwitchListItem(
                        headline = "Contact PFP",
                        supporting = "Sync contact profile pictures to PC",
                        leadingIcon = Icons.Default.AccountCircle,
                        iconContainerColor = Color(0xFF009688),
                        checked = syncContactPfp,
                        enabled = bluetoothSyncEnabled,
                        modifier = Modifier.settingsSearchHighlight("pc_sync_contact_pfp", highlightedKey) { highlightedKey = null },
                        onCheckedChange = { isChecked ->
                            syncContactPfp = isChecked
                            prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_CONTACT_PFP, isChecked)
                            syncManager.triggerSyncNow()
                        }
                    )
                    CardDivider()
                    RivoSwitchListItem(
                        headline = "Dynamic colors",
                        supporting = "Sync phone's theme color to desktop version",
                        leadingIcon = Icons.Default.Palette,
                        iconContainerColor = Color(0xFF6750A4),
                        checked = syncDynamicColors,
                        enabled = bluetoothSyncEnabled,
                        modifier = Modifier.settingsSearchHighlight("pc_sync_dynamic_colors", highlightedKey) { highlightedKey = null },
                        onCheckedChange = { isChecked ->
                            syncDynamicColors = isChecked
                            prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_DYNAMIC_COLORS, isChecked)
                            syncManager.triggerSyncNow()
                        }
                    )
                }
            }
        }
        }
    }
}

// ─── Expressive Hero Status Card (Dual Pane Layout) ───────────────────────

@Composable
private fun ExpressivePcConnectionHeroCard(
    syncStatus: PcSyncStatus,
    connectedDevice: String?,
    bluetoothSyncEnabled: Boolean,
    onCardClick: () -> Unit
) {
    val containerColor = when {
        !bluetoothSyncEnabled || syncStatus == PcSyncStatus.DISABLED -> MaterialTheme.colorScheme.surfaceContainerHigh
        syncStatus == PcSyncStatus.CONNECTED -> MaterialTheme.colorScheme.primaryContainer
        syncStatus == PcSyncStatus.SYNCING -> MaterialTheme.colorScheme.primaryContainer
        syncStatus == PcSyncStatus.CONNECTING -> MaterialTheme.colorScheme.secondaryContainer
        syncStatus == PcSyncStatus.ERROR -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val (titleColor, subtitleColor, tagColor) = when {
        !bluetoothSyncEnabled || syncStatus == PcSyncStatus.DISABLED -> Triple(
            MaterialTheme.colorScheme.onSurface,
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.primary
        )
        syncStatus == PcSyncStatus.CONNECTED || syncStatus == PcSyncStatus.SYNCING -> Triple(
            MaterialTheme.colorScheme.onPrimaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            MaterialTheme.colorScheme.primary
        )
        syncStatus == PcSyncStatus.CONNECTING -> Triple(
            MaterialTheme.colorScheme.onSecondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            MaterialTheme.colorScheme.secondary
        )
        syncStatus == PcSyncStatus.ERROR -> Triple(
            MaterialTheme.colorScheme.onErrorContainer,
            MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
            MaterialTheme.colorScheme.error
        )
        else -> Triple(
            MaterialTheme.colorScheme.onSurface,
            MaterialTheme.colorScheme.onSurfaceVariant,
            MaterialTheme.colorScheme.primary
        )
    }

    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(400),
        label = "heroPcContainerColor"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (!bluetoothSyncEnabled) Modifier.clickable { onCardClick() }
                else Modifier
            ),
        shape = pcScaledShape(24f),
        color = animatedContainerColor,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Left Pane: Hero Status Icon & Badge ──
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroPcStatusIcon(syncStatus = syncStatus, bluetoothSyncEnabled = bluetoothSyncEnabled)

                AnimatedContent(
                    targetState = Pair(syncStatus, bluetoothSyncEnabled),
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "pcStatusBadge"
                ) { (status, enabled) ->
                    when {
                        !enabled || status == PcSyncStatus.DISABLED -> ExpressiveStatusChip(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Disabled"),
                            containerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        status == PcSyncStatus.SYNCING -> ExpressiveStatusChip(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Syncing…"),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            pulsing = true
                        )
                        status == PcSyncStatus.CONNECTING -> ExpressiveStatusChip(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Connecting…"),
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            pulsing = true
                        )
                        status == PcSyncStatus.CONNECTED -> ExpressiveStatusChip(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Connected"),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                        status == PcSyncStatus.ERROR -> ExpressiveStatusChip(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Error"),
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                        else -> ExpressiveStatusChip(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Disconnected"),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Right Pane: App Name, Headline & Description ──
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("EVER DIALER PC"),
                    style = MaterialTheme.typography.labelSmall,
                    color = tagColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                AnimatedContent(
                    targetState = Triple(syncStatus, bluetoothSyncEnabled, connectedDevice),
                    transitionSpec = {
                        (fadeIn(tween(250)) + slideInVertically { it / 2 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically { -it / 2 })
                    },
                    label = "heroPcTitle"
                ) { (status, enabled, device) ->
                    val (title, subtitle) = when {
                        !enabled || status == PcSyncStatus.DISABLED ->
                            "PC Sync Disabled" to "Tap to enable in PC Sync Settings"
                        status == PcSyncStatus.SYNCING ->
                            "Syncing Data…" to (if (!device.isNullOrBlank()) "Syncing with $device" else "Transmitting data to PC")
                        status == PcSyncStatus.CONNECTING ->
                            "Connecting to PC…" to (if (!device.isNullOrBlank()) "Connecting to $device" else "Establishing Bluetooth link")
                        status == PcSyncStatus.CONNECTED ->
                            "Connected to PC" to (if (!device.isNullOrBlank()) "Linked with $device" else "Ready to sync with Ever Dialer PC")
                        status == PcSyncStatus.ERROR ->
                            "Connection Failed" to "Could not connect to Ever Dialer PC"
                        else ->
                            "Ready to Connect" to "Waiting for Ever Dialer PC connection"
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor
                        )
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = subtitleColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroPcStatusIcon(syncStatus: PcSyncStatus, bluetoothSyncEnabled: Boolean) {
    val infinite = rememberInfiniteTransition(label = "heroPcIconAnim")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "heroPcSpin"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heroPcPulse"
    )

    val (icon, iconBgColor, iconTintColor) = when {
        !bluetoothSyncEnabled || syncStatus == PcSyncStatus.DISABLED -> Triple(
            Icons.Outlined.BluetoothSearching,
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.40f),
            MaterialTheme.colorScheme.onSurfaceVariant
        )
        syncStatus == PcSyncStatus.SYNCING -> Triple(
            Icons.Outlined.Sync,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.primary
        )
        syncStatus == PcSyncStatus.CONNECTING -> Triple(
            Icons.Outlined.BluetoothSearching,
            MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f),
            MaterialTheme.colorScheme.secondary
        )
        syncStatus == PcSyncStatus.CONNECTED -> Triple(
            Icons.Outlined.BluetoothConnected,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.primary
        )
        syncStatus == PcSyncStatus.ERROR -> Triple(
            Icons.Outlined.ErrorOutline,
            MaterialTheme.colorScheme.error.copy(alpha = 0.18f),
            MaterialTheme.colorScheme.error
        )
        else -> Triple(
            Icons.Outlined.BluetoothSearching,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            MaterialTheme.colorScheme.primary
        )
    }

    Surface(
        shape = pcScaledShape(22f),
        color = iconBgColor,
        modifier = Modifier
            .size(64.dp)
            .scale(if (syncStatus == PcSyncStatus.CONNECTED) pulse else 1f),
        shadowElevation = 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = Pair(syncStatus, bluetoothSyncEnabled),
                transitionSpec = {
                    (fadeIn(tween(250)) + scaleIn(initialScale = 0.6f)) togetherWith
                        (fadeOut(tween(150)) + scaleOut(targetScale = 0.6f))
                },
                label = "heroPcIconGlyph"
            ) { (status, enabled) ->
                val modifier = if (enabled && (status == PcSyncStatus.SYNCING || status == PcSyncStatus.CONNECTING)) {
                    Modifier.rotate(spin)
                } else Modifier

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTintColor,
                    modifier = modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveStatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    pulsing: Boolean = false
) {
    val infinite = rememberInfiniteTransition(label = "statusChipPulse")
    val alphaAnim by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "chipAlpha"
    )

    Surface(
        shape = pcPillShape(),
        color = containerColor,
        modifier = Modifier.alpha(if (pulsing) alphaAnim else 1f)
    ) {
        Text(
            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(text),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

// ─── PC Connection Stats Row ───────────────────────────────────────────────

@Composable
private fun PcConnectionStatsRow(
    syncStatus: PcSyncStatus,
    connectedDevice: String?,
    lastSyncTime: Long?,
    bluetoothSyncEnabled: Boolean
) {
    val isConnected = bluetoothSyncEnabled && (syncStatus == PcSyncStatus.CONNECTED || syncStatus == PcSyncStatus.SYNCING)

    val deviceText = when {
        !bluetoothSyncEnabled || syncStatus == PcSyncStatus.DISABLED -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Disabled")
        !connectedDevice.isNullOrBlank() -> connectedDevice
        syncStatus == PcSyncStatus.CONNECTING -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Connecting…")
        syncStatus == PcSyncStatus.ERROR -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Error")
        else -> com.coolappstore.everdialer.by.svhp.controller.util.tr("None")
    }

    val lastSyncFormatted = formatSyncTime(lastSyncTime)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ExpressivePcStatCard(
            label = "Connected PC",
            value = deviceText,
            icon = Icons.Outlined.Devices,
            modifier = Modifier.weight(1f),
            iconTint = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            highlighted = isConnected,
            containerBgColor = if (isConnected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                              else MaterialTheme.colorScheme.surfaceContainerHigh
        )

        ExpressivePcStatCard(
            label = "Last Synced",
            value = lastSyncFormatted,
            icon = if (syncStatus == PcSyncStatus.SYNCING) Icons.Outlined.Sync else Icons.Outlined.CheckCircle,
            modifier = Modifier.weight(1f),
            iconTint = MaterialTheme.colorScheme.primary,
            highlighted = syncStatus == PcSyncStatus.SYNCING,
            containerBgColor = if (syncStatus == PcSyncStatus.SYNCING) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                              else MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}

@Composable
private fun ExpressivePcStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    highlighted: Boolean = false,
    containerBgColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh
) {
    val textColor = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    val subtextColor = if (highlighted) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = pcScaledShape(20f),
        color = containerBgColor,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = pcScaledShape(12f),
                color = iconTint.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                    style = MaterialTheme.typography.labelSmall,
                    color = subtextColor,
                    maxLines = 1
                )
            }
        }
    }
}

// ─── Expressive PC Sync Action Area ────────────────────────────────────────

@Composable
private fun ExpressivePcSyncActionArea(
    syncStatus: PcSyncStatus,
    bluetoothSyncEnabled: Boolean,
    onSyncClick: () -> Unit
) {
    AnimatedContent(
        targetState = Pair(syncStatus, bluetoothSyncEnabled),
        transitionSpec = {
            (fadeIn(tween(250)) + slideInVertically { it / 3 }) togetherWith
                (fadeOut(tween(140)) + slideOutVertically { -it / 3 })
        },
        label = "pcSyncActionArea"
    ) { (status, enabled) ->
        when {
            !enabled || status == PcSyncStatus.DISABLED -> {
                Button(
                    onClick = onSyncClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = pcScaledShape(20f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Configure in PC Settings"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            status == PcSyncStatus.SYNCING -> {
                FilledTonalButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = pcScaledShape(20f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Syncing with PC…"), fontWeight = FontWeight.Bold)
                }
            }

            status == PcSyncStatus.CONNECTING -> {
                FilledTonalButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = pcScaledShape(20f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Connecting…"), fontWeight = FontWeight.Bold)
                }
            }

            status == PcSyncStatus.ERROR -> {
                FilledTonalButton(
                    onClick = onSyncClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = pcScaledShape(20f),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Retry Sync"), fontWeight = FontWeight.Bold)
                }
            }

            else -> {
                Button(
                    onClick = onSyncClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = pcScaledShape(20f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Sync Now"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun formatSyncTime(timestamp: Long?): String {
    if (timestamp == null || timestamp <= 0L) return com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Never")
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
private fun pcScaledShape(baseDp: Float): RoundedCornerShape = rivoScaledShape(baseDp)

@Composable
private fun pcPillShape(): RoundedCornerShape = rivoScaledPillShape()

@Composable
private fun PcDownloadPromoCard(
    onDismiss: () -> Unit,
    onActionClick: () -> Unit
) {
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val titleColor = MaterialTheme.colorScheme.onSurface
    val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant
    val chipBg = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.20f else 0.12f)
    val chipFg = MaterialTheme.colorScheme.primary
    val closeBg = MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.40f else 0.65f)
    val closeFg = MaterialTheme.colorScheme.onSurface
    val promoShape = pcScaledShape(30f)
    val pillShape = pcPillShape()

    Surface(
        shape = promoShape,
        color = Color.Transparent,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(promoShape)
            .clickable { onActionClick() }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            WhimsicalDreamyCardBackground(
                isDark = isDark,
                modifier = Modifier.matchParentSize()
            )

            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(32.dp)
                    .clip(pillShape)
                    .background(closeBg)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = closeFg,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, top = 18.dp, end = 50.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = pillShape,
                    color = chipBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = chipFg,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("LINUX & WINDOWS"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = chipFg
                        )
                    }
                }

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Get the Ever Dialer PC App"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor
                )

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("To use this feature, you must download the Ever Dialer PC app, which unlocks a ton of features available for Linux and Windows."),
                    style = MaterialTheme.typography.bodySmall,
                    color = bodyColor,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onActionClick,
                    shape = pcScaledShape(16f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    ModernDownloadIcon(
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Open PC Connect Settings"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Sleek modern download glyph with smooth rounded strokes and a minimalist curved dock tray.
 */
@Composable
internal fun ModernDownloadIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = (w * 0.115f).coerceAtLeast(2.2f)

        // Vertical arrow stem
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.14f),
            end = Offset(w * 0.50f, h * 0.62f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        // Smooth rounded arrow chevron
        val chevron = Path().apply {
            moveTo(w * 0.30f, h * 0.45f)
            lineTo(w * 0.50f, h * 0.65f)
            lineTo(w * 0.70f, h * 0.45f)
        }
        drawPath(
            path = chevron,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Curved minimalist dock tray
        val tray = Path().apply {
            moveTo(w * 0.18f, h * 0.68f)
            quadraticTo(w * 0.18f, h * 0.85f, w * 0.36f, h * 0.85f)
            lineTo(w * 0.64f, h * 0.85f)
            quadraticTo(w * 0.82f, h * 0.85f, w * 0.82f, h * 0.68f)
        }
        drawPath(
            path = tray,
            color = tint,
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Shared 2D whimsical dreamy Canvas background driven by Material You dynamic colors,
 * with aurora gradients, rolling hills, drifting clouds, crescent moon, and twinkling sparkles.
 */
@Composable
internal fun WhimsicalDreamyCardBackground(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val primary = colorScheme.primary
    val primaryContainer = colorScheme.primaryContainer
    val secondaryContainer = colorScheme.secondaryContainer
    val tertiary = colorScheme.tertiary
    val tertiaryContainer = colorScheme.tertiaryContainer
    val surface = colorScheme.surface
    val surfaceHigh = colorScheme.surfaceContainerHigh

    val skyStart = lerp(surfaceHigh, primaryContainer, if (isDark) 0.42f else 0.52f)
    val skyMid = lerp(surfaceHigh, secondaryContainer, if (isDark) 0.35f else 0.44f)
    val skyEnd = lerp(surfaceHigh, tertiaryContainer, if (isDark) 0.40f else 0.50f)

    val hillBackColor = lerp(primaryContainer, surfaceHigh, if (isDark) 0.35f else 0.15f).copy(alpha = if (isDark) 0.48f else 0.55f)
    val hillFrontColor = lerp(tertiaryContainer, secondaryContainer, 0.5f).copy(alpha = if (isDark) 0.44f else 0.52f)
    val cloudColor = if (isDark) Color.White.copy(alpha = 0.09f) else surface.copy(alpha = 0.68f)
    val moonColor = lerp(tertiary, Color.White, if (isDark) 0.45f else 0.25f).copy(alpha = if (isDark) 0.85f else 0.78f)
    val moonGlowColor = tertiary.copy(alpha = if (isDark) 0.28f else 0.30f)
    val starColor = lerp(primary, Color.White, if (isDark) 0.55f else 0.08f)
    val dotColor = lerp(tertiary, primary, 0.45f)

    val infinite = rememberInfiniteTransition(label = "dreamyBg")
    val twinkle by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dreamyTwinkle"
    )
    val drift by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dreamyDrift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Dynamic dreamy sky gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(skyStart, skyMid, skyEnd),
                start = Offset.Zero,
                end = Offset(w, h)
            )
        )

        // 2. Soft dynamic aurora orbs
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = if (isDark) 0.22f else 0.20f), Color.Transparent),
                center = Offset(w * 0.18f, h * 0.22f),
                radius = w * 0.45f
            ),
            radius = w * 0.45f,
            center = Offset(w * 0.18f, h * 0.22f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = if (isDark) 0.20f else 0.22f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.72f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.85f, h * 0.72f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colorScheme.secondary.copy(alpha = if (isDark) 0.16f else 0.18f), Color.Transparent),
                center = Offset(w * 0.65f, h * 0.15f),
                radius = w * 0.32f
            ),
            radius = w * 0.32f,
            center = Offset(w * 0.65f, h * 0.15f)
        )

        // 3. Layered dreamy rolling hills along the bottom
        val hillBack = Path().apply {
            moveTo(0f, h * 0.76f)
            cubicTo(w * 0.25f, h * 0.56f, w * 0.52f, h * 0.88f, w, h * 0.64f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = hillBack, color = hillBackColor)

        val hillFront = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.35f, h * 0.72f, w * 0.72f, h * 0.96f, w, h * 0.78f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = hillFront, color = hillFrontColor)

        // 4. Fluffy 2D whimsical clouds
        fun drawCloud(cx: Float, cy: Float, scale: Float) {
            drawCircle(cloudColor, radius = 16f * scale, center = Offset(cx - 18f * scale, cy + 4f * scale))
            drawCircle(cloudColor, radius = 22f * scale, center = Offset(cx, cy - 2f * scale))
            drawCircle(cloudColor, radius = 17f * scale, center = Offset(cx + 20f * scale, cy + 3f * scale))
            drawCircle(cloudColor, radius = 13f * scale, center = Offset(cx + 34f * scale, cy + 7f * scale))
        }
        drawCloud(w * 0.80f + drift, h * 0.48f, 1.35f)
        drawCloud(w * 0.22f - drift * 0.6f, h * 0.82f, 1.05f)

        // 5. True transparent crescent moon with dynamic radial glow
        val moonCenter = Offset(w * 0.84f, h * 0.26f)
        val moonRadius = (h * 0.11f).coerceIn(14f, 24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(moonGlowColor, Color.Transparent),
                center = moonCenter,
                radius = moonRadius * 2.4f
            ),
            radius = moonRadius * 2.4f,
            center = moonCenter
        )
        val fullMoon = Path().apply {
            addOval(Rect(moonCenter.x - moonRadius, moonCenter.y - moonRadius, moonCenter.x + moonRadius, moonCenter.y + moonRadius))
        }
        val cutout = Path().apply {
            val cx = moonCenter.x + moonRadius * 0.42f
            val cy = moonCenter.y - moonRadius * 0.22f
            val rCut = moonRadius * 0.86f
            addOval(Rect(cx - rCut, cy - rCut, cx + rCut, cy + rCut))
        }
        val crescent = Path().apply {
            op(fullMoon, cutout, PathOperation.Difference)
        }
        drawPath(path = crescent, color = moonColor)

        // 6. Twinkling 4-point stars & whimsical floating dots
        fun drawSparkle(center: Offset, sizePx: Float, alpha: Float) {
            val sparklePath = Path().apply {
                moveTo(center.x, center.y - sizePx)
                quadraticTo(center.x, center.y, center.x + sizePx, center.y)
                quadraticTo(center.x, center.y, center.x, center.y + sizePx)
                quadraticTo(center.x, center.y, center.x - sizePx, center.y)
                quadraticTo(center.x, center.y, center.x, center.y - sizePx)
                close()
            }
            drawPath(sparklePath, color = starColor.copy(alpha = alpha))
        }

        drawSparkle(Offset(w * 0.68f, h * 0.18f), 11f, 0.80f * twinkle)
        drawSparkle(Offset(w * 0.92f, h * 0.44f), 8f, 0.65f * (1.45f - twinkle).coerceIn(0.35f, 1f))
        drawSparkle(Offset(w * 0.56f, h * 0.74f), 9f, 0.70f * twinkle)
        drawSparkle(Offset(w * 0.10f, h * 0.16f), 7f, 0.55f * (1.45f - twinkle).coerceIn(0.35f, 1f))

        drawCircle(dotColor.copy(alpha = 0.45f * twinkle), radius = 3.5f, center = Offset(w * 0.74f, h * 0.34f))
        drawCircle(dotColor.copy(alpha = 0.35f), radius = 2.5f, center = Offset(w * 0.62f, h * 0.28f))
        drawCircle(dotColor.copy(alpha = 0.40f * twinkle), radius = 3f, center = Offset(w * 0.89f, h * 0.62f))
        drawCircle(dotColor.copy(alpha = 0.30f), radius = 2.5f, center = Offset(w * 0.38f, h * 0.12f))
    }
}
