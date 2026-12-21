package com.coolappstore.everdialer.by.svhp.view.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material.icons.outlined.MarkEmailUnread
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Voicemail
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import android.content.res.Configuration
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.VoicemailViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.formatDuration
import com.coolappstore.everdialer.by.svhp.controller.util.formatTimeOnly
import com.coolappstore.everdialer.by.svhp.controller.util.getSimSlotForPhoneAccountId
import com.coolappstore.everdialer.by.svhp.controller.util.groupedByDay
import com.coolappstore.everdialer.by.svhp.controller.util.hasDualSim
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.modal.data.Voicemail
import com.coolappstore.everdialer.by.svhp.modal.data.VoicemailStatus
import com.coolappstore.everdialer.by.svhp.view.components.AudioMessageRow
import com.coolappstore.everdialer.by.svhp.view.components.AudioRowAction
import com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.ScrollHapticsEffect
import com.coolappstore.everdialer.by.svhp.view.components.SearchBarPill
import com.coolappstore.everdialer.by.svhp.view.components.SimSlotBadge
import com.coolappstore.everdialer.by.svhp.view.components.TabNavigationHelper
import com.coolappstore.everdialer.by.svhp.view.components.TopBar
import com.coolappstore.everdialer.by.svhp.view.components.rememberVoicemailDiagnosticsCopy
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity
import com.coolappstore.everdialer.by.svhp.view.theme.TabTransitionStyle
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.VoicemailScreenDestination
import com.ramcosta.composedestinations.generated.destinations.VoicemailSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = TabTransitionStyle::class)
@Composable
fun VoicemailScreen(
    navController: NavController,
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = koinInject<PreferenceManager>()
    val viewModel: VoicemailViewModel = koinActivityViewModel()

    val voicemails by viewModel.voicemails.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val playback = viewModel.playback.collectAsState()
    val playingId by remember { derivedStateOf { playback.value.playingId } }
    val playerIsPlaying by remember { derivedStateOf { playback.value.isPlaying } }
    val playingDurationMs by remember { derivedStateOf { playback.value.durationMs } }
    val playingPositionMs = remember(playback) { { playback.value.positionMs } }
    val message by viewModel.message.collectAsState()
    val audioUnavailable by viewModel.audioUnavailable.collectAsState()
    val isSpeakerOn by viewModel.isSpeakerOn.collectAsState()
    val downloadingId by viewModel.downloadingId.collectAsState()
    val status by viewModel.status.collectAsState()
    val syncFailed by viewModel.syncFailed.collectAsState()
    val syncFoundNothing by viewModel.syncFoundNothing.collectAsState()

    val settingsState by prefs.settingsChanged.collectAsState()
    val use24Hour = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, false) }
    val isDualSim = remember(settingsState) { hasDualSim(context) }
    val sim1Color = remember(settingsState) { prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR) }
    val sim2Color = remember(settingsState) { prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR) }

    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    val isSelecting = selectedIds.isNotEmpty()
    DisposableEffect(isSelecting) {
        NavBarVisibilityState.hideForSelectionMode = isSelecting
        onDispose { NavBarVisibilityState.hideForSelectionMode = false }
    }
    LaunchedEffect(voicemails) {
        val present = voicemails.map { it.id }.toSet()
        selectedIds = selectedIds.filter { it in present }.toSet()
    }
    BackHandler(enabled = isSelecting) { selectedIds = emptySet() }

    var showDeleteSelectedConfirm by remember { mutableStateOf(false) }
    var pendingDeleteId by remember { mutableStateOf<Long?>(null) }

    if (showDeleteSelectedConfirm && selectedIds.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showDeleteSelectedConfirm = false },
            icon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(pluralStringResource(R.plurals.voicemail_delete_selected_title, selectedIds.size, selectedIds.size)) },
            text = { Text(pluralStringResource(R.plurals.voicemail_delete_selected_message, selectedIds.size)) },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = selectedIds
                    selectedIds = emptySet()
                    showDeleteSelectedConfirm = false
                    viewModel.delete(toDelete)
                }) {
                    Text(stringResource(R.string.voicemail_action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteSelectedConfirm = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    pendingDeleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            icon = { Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(pluralStringResource(R.plurals.voicemail_delete_selected_title, 1, 1)) },
            text = { Text(pluralStringResource(R.plurals.voicemail_delete_selected_message, 1)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDeleteId = null
                    viewModel.delete(setOf(id))
                }) {
                    Text(stringResource(R.string.voicemail_action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    var isDefaultDialer by remember { mutableStateOf(viewModel.isDefaultDialer()) }
    val snackbarHostState = remember { SnackbarHostState() }
    val audioUnavailableText = stringResource(R.string.voicemail_audio_unavailable)

    LaunchedEffect(Unit) {
        if (isDefaultDialer) viewModel.registerSmsFilter()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isDefaultDialer = viewModel.isDefaultDialer()
                    if (isDefaultDialer) viewModel.fetchVoicemails()
                }
                Lifecycle.Event.ON_STOP -> viewModel.stopPlayback()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopPlayback()
        }
    }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.consumeMessage()
        }
    }
    LaunchedEffect(audioUnavailable) {
        if (audioUnavailable) {
            snackbarHostState.showSnackbar(audioUnavailableText)
            viewModel.consumeAudioUnavailable()
        }
    }
    val syncFailedText = stringResource(voicemailStatusTitle(status))
    LaunchedEffect(syncFailed) {
        if (syncFailed) {
            snackbarHostState.showSnackbar(syncFailedText)
            viewModel.consumeSyncFailed()
        }
    }
    val syncFoundNothingText = stringResource(R.string.voicemail_sync_no_new)
    LaunchedEffect(syncFoundNothing) {
        if (syncFoundNothing) {
            snackbarHostState.showSnackbar(syncFoundNothingText)
            viewModel.consumeSyncFoundNothing()
        }
    }

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val isLandscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val pillNav = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_PILL_NAV, true) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomBarInset = if (isLandscape) navBarBottom + 16.dp else navBarBottom + if (pillNav) 96.dp else 80.dp

    ProvideScaledDensity(prefs = prefs) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(isRtl) {
                    awaitPointerEventScope {
                        while (true) {
                            val down = awaitPointerEvent(PointerEventPass.Final).changes.firstOrNull() ?: continue
                            if (!down.pressed) continue
                            val startX = down.position.x
                            val startY = down.position.y
                            val startTime = System.currentTimeMillis()
                            var triggered = false
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Final)
                                val change = event.changes.firstOrNull() ?: break
                                val dx = change.position.x - startX
                                val dy = change.position.y - startY
                                val elapsed = System.currentTimeMillis() - startTime
                                if (!triggered && elapsed >= 150L && !change.isConsumed &&
                                    abs(dx) > 700f &&
                                    abs(dx) > abs(dy) * 5.5f
                                ) {
                                    triggered = true
                                    scope.launch {
                                        TabNavigationHelper.navigateAdjacentTab(
                                            navController = navController,
                                            currentRoute = VoicemailScreenDestination.route,
                                            goForward = dx < 0,
                                            prefs = prefs,
                                            isRtl = isRtl
                                        )
                                    }
                                }
                                if (!change.pressed) break
                            }
                        }
                    }
                },
            topBar = {
                if (isSelecting) {
                    TopAppBar(
                        title = {
                            Text(
                                "${selectedIds.size} ${com.coolappstore.everdialer.by.svhp.controller.util.tr("selected")}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { selectedIds = emptySet() }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear selection")
                            }
                        },
                        actions = {
                            IconButton(onClick = { showDeleteSelectedConfirm = true }) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.voicemail_action_delete),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                } else {
                    Column {
                        TopBar(navController = navController, navigator = navigator)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.nav_voicemail),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { navigator.navigate(VoicemailSettingsScreenDestination()) }) {
                                Icon(
                                    Icons.Outlined.Settings,
                                    contentDescription = stringResource(R.string.voicemail_status_open_settings),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = bottomBarInset)
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = WindowInsets(0)
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                when {
                    !isDefaultDialer -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp)
                                .padding(bottom = bottomBarInset),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val cardRadius = LocalCardCornerRadius.current.coerceAtLeast(16.dp)
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(cardRadius)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Voicemail,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = stringResource(R.string.voicemail_needs_default_dialer_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.voicemail_needs_default_dialer_description),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(onClick = {
                                DefaultDialerManager.createDefaultDialerIntent(context)?.let { intent ->
                                    context.startActivity(intent)
                                }
                            }) {
                                Text(stringResource(R.string.voicemail_set_as_default))
                            }
                        }
                    }

                    isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    else -> {
                        val pullToRefreshState = rememberPullToRefreshState()
                        PullToRefreshBox(
                            isRefreshing = isSyncing,
                            onRefresh = { viewModel.syncNow() },
                            modifier = Modifier.fillMaxSize(),
                            state = pullToRefreshState
                        ) {
                            if (voicemails.isEmpty()) {
                                VoicemailStatusState(
                                    status = status,
                                    bottomPadding = bottomBarInset,
                                    onOpenSettings = { navigator.navigate(VoicemailSettingsScreenDestination()) }
                                )
                            } else {
                                val groupedVoicemails = remember(voicemails) {
                                    voicemails.groupedByDay { it.date }
                                }
                                val listState = rememberLazyListState()
                                ScrollHapticsEffect(listState)
                                LazyColumn(
                                    state = listState,
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 8.dp,
                                        bottom = bottomBarInset + 16.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val showMainSearchBar = prefs.getBoolean(PreferenceManager.KEY_SHOW_MAIN_SEARCH_BAR, true)
                                    if (isLandscape && showMainSearchBar) {
                                        item(key = "search_bar_pill", contentType = "searchBar") {
                                            SearchBarPill(
                                                navigator = navigator,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                            )
                                        }
                                    }
                                    groupedVoicemails.forEach { (header, group) ->
                                        item(key = "header:$header", contentType = "header") {
                                            RivoScrollAnimatedItem {
                                                RivoSectionHeader(title = header)
                                            }
                                        }
                                        items(
                                            items = group,
                                            key = { it.id },
                                            contentType = { "voicemail" }
                                        ) { voicemail ->
                                            val simSlot = remember(voicemail.phoneAccountId, isDualSim) {
                                                if (isDualSim) getSimSlotForPhoneAccountId(context, voicemail.phoneAccountId) else -1
                                            }
                                            RivoScrollAnimatedItem {
                                                RivoExpressiveCard {
                                                    VoicemailRow(
                                                        voicemail = voicemail,
                                                        simSlot = simSlot,
                                                        sim1Color = sim1Color,
                                                        sim2Color = sim2Color,
                                                        use24Hour = use24Hour,
                                                        isDownloading = downloadingId == voicemail.id,
                                                        isCurrent = playingId == voicemail.id,
                                                        isPlaying = playerIsPlaying && playingId == voicemail.id,
                                                        positionMs = playingPositionMs,
                                                        durationMs = playingDurationMs,
                                                        isSpeakerOn = isSpeakerOn,
                                                        onToggle = { viewModel.togglePlayback(voicemail) },
                                                        onSeek = { viewModel.seekTo(it) },
                                                        onToggleSpeaker = { viewModel.toggleSpeaker() },
                                                        onToggleRead = {
                                                            viewModel.markAsRead(voicemail.id, !voicemail.isRead)
                                                        },
                                                        onDelete = { pendingDeleteId = voicemail.id },
                                                        selected = voicemail.id in selectedIds,
                                                        selectionMode = isSelecting,
                                                        onToggleSelection = {
                                                            selectedIds = if (voicemail.id in selectedIds) {
                                                                selectedIds - voicemail.id
                                                            } else {
                                                                selectedIds + voicemail.id
                                                            }
                                                        }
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
            }
        }
    }
}

@Composable
private fun VoicemailRow(
    voicemail: Voicemail,
    simSlot: Int,
    sim1Color: Int,
    sim2Color: Int,
    use24Hour: Boolean,
    isDownloading: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    positionMs: () -> Int,
    durationMs: Int,
    isSpeakerOn: Boolean,
    onToggle: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleRead: () -> Unit,
    onDelete: () -> Unit,
    selected: Boolean,
    selectionMode: Boolean,
    onToggleSelection: () -> Unit
) {
    val context = LocalContext.current
    val displayName = voicemail.contactName
        ?: voicemail.number?.takeIf { it.isNotBlank() }
        ?: com.coolappstore.everdialer.by.svhp.controller.util.tr("Unknown")

    val subtitle = buildString {
        append(formatTimeOnly(voicemail.date, use24Hour = use24Hour))
        if (voicemail.durationSeconds > 0) {
            append(" · ")
            append(formatDuration(voicemail.durationSeconds.toLong()))
        }
    }

    AudioMessageRow(
        title = displayName,
        subtitle = subtitle,
        avatarName = displayName,
        photoUri = voicemail.photoUri,
        avatarIcon = if (voicemail.contactName == null) Icons.Outlined.Voicemail else null,
        emphasized = !voicemail.isRead,
        canPlay = voicemail.hasContent || !voicemail.isOwnedBy(context.packageName),
        isLoading = isDownloading,
        isCurrent = isCurrent,
        isPlaying = isPlaying,
        positionMs = positionMs,
        durationMs = durationMs,
        isSpeakerOn = isSpeakerOn,
        onToggle = onToggle,
        onSeek = onSeek,
        onToggleSpeaker = onToggleSpeaker,
        actions = listOfNotNull(
            voicemail.number?.takeIf { it.isNotBlank() }?.let { number ->
                AudioRowAction(
                    label = stringResource(R.string.voicemail_action_call_back),
                    icon = Icons.Outlined.Call,
                    onClick = { makeCall(context, number) }
                )
            },
            AudioRowAction(
                label = stringResource(
                    if (voicemail.isRead) R.string.voicemail_mark_unread else R.string.voicemail_mark_read
                ),
                icon = if (voicemail.isRead) Icons.Outlined.MarkEmailUnread else Icons.Outlined.MarkEmailRead,
                onClick = onToggleRead
            ),
            AudioRowAction(
                label = stringResource(R.string.voicemail_action_delete),
                icon = Icons.Outlined.Delete,
                isDestructive = true,
                onClick = onDelete
            )
        ),
        subtitleEnd = if (simSlot in 0..1) {
            {
                SimSlotBadge(
                    slot = simSlot,
                    overrideColor = androidx.compose.ui.graphics.Color(if (simSlot == 0) sim1Color else sim2Color),
                    fontSize = 8.sp,
                    modifier = Modifier.size(width = 14.dp, height = 16.dp)
                )
            }
        } else null,
        selected = selected,
        selectionMode = selectionMode,
        onToggleSelection = onToggleSelection
    )
}

@Composable
private fun VoicemailStatusState(
    status: VoicemailStatus,
    bottomPadding: androidx.compose.ui.unit.Dp,
    onOpenSettings: () -> Unit
) {
    val title = stringResource(voicemailStatusTitle(status))
    val description = stringResource(statusDescription(status))
    val offersSettings = status == VoicemailStatus.NotProvisioned ||
        status == VoicemailStatus.AuthenticationRejected
    val offersDiagnostics = status != VoicemailStatus.ActivationPending
    val diagnostics = rememberVoicemailDiagnosticsCopy()
    val cardRadius = LocalCardCornerRadius.current.coerceAtLeast(16.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .padding(bottom = bottomPadding),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(cardRadius)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Voicemail,
                contentDescription = null,
                modifier = Modifier.size(54.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        if (offersSettings) {
            Spacer(modifier = Modifier.height(14.dp))
            Button(onClick = onOpenSettings) {
                Text(stringResource(R.string.voicemail_status_open_settings))
            }
        }
        if (offersDiagnostics) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = diagnostics.copy, enabled = !diagnostics.inProgress) {
                if (diagnostics.inProgress) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(stringResource(R.string.voicemail_copy_diagnostics))
            }
        }
    }
}

internal fun voicemailStatusTitle(status: VoicemailStatus): Int = when (status) {
    VoicemailStatus.CarrierUnsupported -> R.string.voicemail_status_unsupported_title
    VoicemailStatus.NotProvisioned -> R.string.voicemail_status_not_provisioned_title
    VoicemailStatus.ActivationPending -> R.string.voicemail_status_activation_title
    VoicemailStatus.ServiceRefused -> R.string.voicemail_status_refused_title
    VoicemailStatus.AuthenticationRejected -> R.string.voicemail_status_auth_title
    VoicemailStatus.ServerUnreachable -> R.string.voicemail_status_unreachable_title
    VoicemailStatus.Ready, VoicemailStatus.NotDefaultDialer -> R.string.voicemail_empty_title
}

private fun statusDescription(status: VoicemailStatus): Int = when (status) {
    VoicemailStatus.CarrierUnsupported -> R.string.voicemail_status_unsupported_description
    VoicemailStatus.NotProvisioned -> R.string.voicemail_status_not_provisioned_description
    VoicemailStatus.ActivationPending -> R.string.voicemail_status_activation_description
    VoicemailStatus.ServiceRefused -> R.string.voicemail_status_refused_description
    VoicemailStatus.AuthenticationRejected -> R.string.voicemail_status_auth_description
    VoicemailStatus.ServerUnreachable -> R.string.voicemail_status_unreachable_description
    VoicemailStatus.Ready, VoicemailStatus.NotDefaultDialer -> R.string.voicemail_empty_description
}
