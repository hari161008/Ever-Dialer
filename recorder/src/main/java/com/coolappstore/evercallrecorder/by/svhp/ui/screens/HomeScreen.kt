package com.coolappstore.evercallrecorder.by.svhp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.coolappstore.evercallrecorder.by.svhp.ui.common.SwipeActionItem
import com.coolappstore.evercallrecorder.by.svhp.ui.common.SwipeableItemContainer
import com.coolappstore.evercallrecorder.by.svhp.ui.common.DualRecordingAvatar
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.coolappstore.evercallrecorder.by.svhp.ui.common.ExpressiveIconBadge
import com.coolappstore.evercallrecorder.by.svhp.ui.common.InteractiveWaveformVisualizer
import com.coolappstore.evercallrecorder.by.svhp.ui.common.bouncyPressScale
import com.coolappstore.evercallrecorder.by.svhp.ui.common.expressiveGroupItemShape
import com.coolappstore.evercallrecorder.by.svhp.ui.common.scallopedBadgeShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledRadius
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    appVersion: String,
    onSettingsClick: () -> Unit,
    onRecordingClick: (com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem, String) -> Unit = { _, _ -> },
    onRecordingClickWithOrigin: ((com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem, String, TransformOrigin) -> Unit)? = null,
    onSelectionModeChanged: (Boolean) -> Unit = {},
    onGlobalSearchClick: () -> Unit = {},
    onEverDialerSettingsClick: () -> Unit = {},
    everDialerSettingsButton: (@Composable () -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    onOpenContactInfo: ((com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val vm: HomeViewModel = viewModel()
    val inlinePlayerVm: PlaybackViewModel = viewModel()
    val inlineIsPlaying by inlinePlayerVm.isPlaying.collectAsState()
    val inlinePosition by inlinePlayerVm.currentPosition.collectAsState()
    val inlineDuration by inlinePlayerVm.duration.collectAsState()
    var activeInlineUri by remember { mutableStateOf<android.net.Uri?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            inlinePlayerVm.resetOnLeave()
            activeInlineUri = null
        }
    }

    val recordings     by vm.recordings.collectAsState()
    val allRecordings  by vm.allRecordings.collectAsState()
    val isLoading      by vm.isLoading.collectAsState()
    val query          by vm.searchQuery.collectAsState()
    val filterTab      by vm.filterTab.collectAsState()
    val sortConfig     by vm.sortConfig.collectAsState()
    val selectedUris   by vm.selectedUris.collectAsState()
    val isSelectionMode = selectedUris.isNotEmpty()
    var directionFilter by remember { mutableStateOf("all") } // "all", "in", "out"
    val displayedRecordings = remember(recordings, directionFilter) {
        when (directionFilter) {
            "in" -> recordings.filter { it.direction == "in" }
            "out" -> recordings.filter { it.direction != "in" }
            else -> recordings
        }
    }
    val context = LocalContext.current
    val isLandscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation ==
        android.content.res.Configuration.ORIENTATION_LANDSCAPE

    // Let the host (Ever Dialer's Recordings tab) know when the recording-selection pill is
    // showing, so it can smoothly animate its own bottom navigation pill out of the way instead
    // of the two pills overlapping.
    LaunchedEffect(isSelectionMode) { onSelectionModeChanged(isSelectionMode) }
    DisposableEffect(Unit) { onDispose { onSelectionModeChanged(false) } }

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = isSelectionMode) { vm.clearSelection() }
    BackHandler(enabled = !isSelectionMode && query.isNotBlank()) {
        vm.searchQuery.value = ""
        keyboardController?.hide()
        focusManager.clearFocus()
    }

    var recordingEnabledState by remember {
        mutableStateOf(com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences(context).isCallRecordingEnabled())
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refresh()
                recordingEnabledState = com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences(context).isCallRecordingEnabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var showBulkDeleteConfirm by remember { mutableStateOf(false) }

    @Composable
    fun MainSettingsPillButton() {
        if (onBackClick == null) {
            if (everDialerSettingsButton != null) {
                everDialerSettingsButton()
            } else {
                Surface(
                    onClick = onEverDialerSettingsClick,
                    modifier = Modifier.size(52.dp),
                    shape = recorderScaledShape(rememberRecorderAppRoundness(), 16f),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.Tune,
                            contentDescription = "Ever Dialer Settings",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun RecorderSettingsActionButton() {
        AnimatedVisibility(visible = !isSelectionMode, enter = fadeIn(), exit = fadeOut()) {
            val btnInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onSettingsClick,
                interactionSource = btnInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .bouncyPressScale(btnInteraction, 0.88f)
            ) {
                ExpressiveIconBadge(
                    icon = Icons.Outlined.Settings,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    size = 42.dp,
                    iconSize = 21.dp,
                    cornerDp = 14f
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            if (!isLandscape) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    // Top row: Search bar + Main Ever Dialer Settings button (matching main screens)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlobalSearchPill(
                            onClick = onGlobalSearchClick,
                            modifier = Modifier.weight(1f)
                        )
                        MainSettingsPillButton()
                    }

                    // Header row: Clean title (no audio icon) + stats + Call Recorder Settings
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (onBackClick != null) 4.dp else 20.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onBackClick != null && !isSelectionMode) {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rtr("Ever Call Recorder"),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (allRecordings.isNotEmpty()) {
                                val totalBytes = remember(allRecordings) { allRecordings.sumOf { it.sizeBytes } }
                                Text(
                                    text = "${allRecordings.size} ${if (allRecordings.size == 1) "recording" else "recordings"} • ${formatSize(totalBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        RecorderSettingsActionButton()
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->

        val grouped: Map<String, List<com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem>> = remember(displayedRecordings) {
            displayedRecordings.groupBy { groupLabel(it.date) }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            val homeListState = androidx.compose.foundation.lazy.rememberLazyListState()
            val scrollAnimEnabled = com.coolappstore.evercallrecorder.by.svhp.ui.common.rememberRivoScrollAnimationEnabled()
            com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollHapticsEffect(listState = homeListState)
            LazyColumn(
                state = homeListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .then(if (isLandscape) Modifier.statusBarsPadding() else Modifier),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                if (isLandscape) {
                    item(key = "home_landscape_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (onBackClick != null && !isSelectionMode) {
                                    IconButton(onClick = onBackClick) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                            contentDescription = "Back"
                                        )
                                    }
                                }
                                Text(
                                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Ever Call Recorder"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            RecorderSettingsActionButton()
                        }
                    }
                    item {
                        GlobalSearchPill(
                            onClick = onGlobalSearchClick,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
                if (!recordingEnabledState) {
                    item {
                        com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(enabled = scrollAnimEnabled) {
                            CallRecordingDisabledBanner(
                                onClick = onSettingsClick,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                item {
                    FilterPillRow(
                        filterTab = filterTab,
                        sortConfig = sortConfig,
                        directionFilter = directionFilter,
                        allCount = allRecordings.size,
                        favCount = remember(allRecordings) { allRecordings.count { it.isFavourite } },
                        onFilterChange = { vm.filterTab.value = it },
                        onDirectionFilterCycle = {
                            directionFilter = when (directionFilter) {
                                "all" -> "in"
                                "in" -> "out"
                                else -> "all"
                            }
                        },
                        onSortChange   = { vm.sortConfig.value = it },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                when {
                    isLoading && displayedRecordings.isEmpty() -> item {
                        Box(modifier = Modifier.fillMaxWidth().height(240.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    displayedRecordings.isEmpty() -> item {
                        EmptyState(isFavourites = filterTab == FilterTab.FAVOURITES, hasQuery = query.isNotBlank() || directionFilter != "all")
                    }
                    else -> {
                        grouped.forEach { (dateLabel, items) ->
                            item(key = "header_$dateLabel") {
                                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(
                                    enabled = scrollAnimEnabled,
                                    modifier = Modifier.animateItem(fadeInSpec = tween(340), placementSpec = spring(stiffness = Spring.StiffnessLow), fadeOutSpec = tween(220))
                                ) {
                                    DateGroupHeader(label = dateLabel, count = items.size)
                                }
                            }
                            item(key = "group_$dateLabel") {
                                com.coolappstore.evercallrecorder.by.svhp.ui.common.ScrollAnimatedItem(
                                    enabled = scrollAnimEnabled,
                                    modifier = Modifier.animateItem(fadeInSpec = tween(380, easing = FastOutSlowInEasing), placementSpec = spring(stiffness = Spring.StiffnessLow), fadeOutSpec = tween(240))
                                ) {
                                    RecordingGroupCard(
                                        items = items,
                                        searchQuery = query,
                                        isSelectionMode = isSelectionMode,
                                        selectedUris = selectedUris,
                                        activeInlineUri = activeInlineUri,
                                        inlineIsPlaying = inlineIsPlaying,
                                        inlinePositionMs = inlinePosition,
                                        inlineDurationMs = inlineDuration,
                                        onInlinePlayToggle = { recording ->
                                            activeInlineUri = recording.uri
                                            inlinePlayerVm.playOrToggle(recording.uri)
                                        },
                                        onInlineSeekFraction = { recording, frac ->
                                            activeInlineUri = recording.uri
                                            inlinePlayerVm.seekUriToFraction(recording.uri, frac, recording.durationMs)
                                        },
                                        onFavouriteToggle = { vm.toggleFavourite(it) },
                                        onRecordingClick  = { recording, origin ->
                                            inlinePlayerVm.resetOnLeave()
                                            activeInlineUri = null
                                            if (onRecordingClickWithOrigin != null) {
                                                onRecordingClickWithOrigin(recording, query, origin)
                                            } else {
                                                onRecordingClick(recording, query)
                                            }
                                        },
                                        onToggleSelect    = { vm.toggleSelection(it.uri) },
                                        onOpenContactInfo = onOpenContactInfo
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Floating selection bar ────────────────────────────────────────
            // Use graphicsLayer instead of AnimatedVisibility so the Surface shadow
            // is captured in the same render layer as the content — preventing the
            // one-frame shadow "blink" that AnimatedVisibility causes on Surface.
            val density = LocalDensity.current
            val offsetPx = with(density) { 110.dp.toPx() }
            val barAlpha by animateFloatAsState(
                targetValue   = if (isSelectionMode) 1f else 0f,
                animationSpec = tween(300, easing = FastOutSlowInEasing),
                label = "barAlpha"
            )
            val barTranslateY by animateFloatAsState(
                targetValue   = if (isSelectionMode) 0f else offsetPx,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness    = Spring.StiffnessMediumLow
                ),
                label = "barTranslate"
            )
            // Only keep in composition while visible to avoid wasted recompositions
            if (barAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 48.dp)
                        .graphicsLayer {
                            alpha        = barAlpha
                            translationY = barTranslateY
                        }
                ) {
                    val selectedSizeBytes = remember(selectedUris, allRecordings) {
                        allRecordings.filter { it.uri in selectedUris }.sumOf { it.sizeBytes }
                    }
                    val allSelectedFav = remember(selectedUris, allRecordings) {
                        val sel = allRecordings.filter { it.uri in selectedUris }
                        sel.isNotEmpty() && sel.all { it.isFavourite }
                    }
                    SelectionBar(
                        count       = selectedUris.size,
                        total       = displayedRecordings.size,
                        selectedSizeText = formatSize(selectedSizeBytes),
                        allSelectedFav = allSelectedFav,
                        onCancel    = { vm.clearSelection() },
                        onSelectAll = { vm.selectAll(displayedRecordings.map { it.uri }) },
                        onToggleFavouriteSelected = {
                            allRecordings.filter { it.uri in selectedUris }.forEach { item ->
                                if (allSelectedFav || !item.isFavourite) {
                                    vm.toggleFavourite(item)
                                }
                            }
                        },
                        onShare     = {
                            val uris = ArrayList(selectedUris.toList())
                            val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                                type = "audio/*"
                                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Recordings"))
                        },
                        onDelete    = { showBulkDeleteConfirm = true }
                    )
                }
            }
        }
    }

    if (showBulkDeleteConfirm) {
        val count = selectedUris.size
        AlertDialog(
            onDismissRequest = { showBulkDeleteConfirm = false },
            shape = recorderScaledShape(rememberRecorderAppRoundness(), 28f),
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete $count Recording${if (count != 1) "s" else ""}?")) },
            text  = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("This will permanently delete the selected recording${if (count != 1) "s" else ""}. This action cannot be undone.")) },
            confirmButton = {
                Button(
                    onClick = { showBulkDeleteConfirm = false; vm.deleteSelected(context) },
                    colors  = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete")) }
            },
            dismissButton = { TextButton(onClick = { showBulkDeleteConfirm = false }) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Cancel")) } }
        )
    }

}

// ── Floating selection action bar ─────────────────────────────────────────────

@Composable
private fun SelectionBar(
    count: Int,
    total: Int,
    selectedSizeText: String = "",
    allSelectedFav: Boolean = false,
    onCancel: () -> Unit,
    onSelectAll: () -> Unit,
    onToggleFavouriteSelected: () -> Unit = {},
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val appRoundness = rememberRecorderAppRoundness()
    Surface(
        shape          = recorderScaledShape(appRoundness, 30f),
        color          = MaterialTheme.colorScheme.surfaceContainerHighest,
        tonalElevation = 8.dp,
        shadowElevation = 0.dp,
        border         = androidx.compose.foundation.BorderStroke(
                             1.dp,
                             MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                         ),
        modifier       = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val cancelInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onCancel,
                interactionSource = cancelInteraction,
                modifier = Modifier.bouncyPressScale(cancelInteraction, 0.86f)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = "Cancel selection", tint = MaterialTheme.colorScheme.onSurface)
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                Text(
                    text  = rtr("$count selected"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (selectedSizeText.isNotBlank()) {
                    Text(
                        text = selectedSizeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            if (count < total) {
                val selAllInteraction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onSelectAll,
                    interactionSource = selAllInteraction,
                    modifier = Modifier.bouncyPressScale(selAllInteraction, 0.90f),
                    shape = recorderScaledShape(appRoundness, 16f),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.SelectAll, contentDescription = null, modifier = Modifier.size(14.dp))
                        Text(rtr("All"), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
            val favInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onToggleFavouriteSelected,
                enabled = count > 0,
                interactionSource = favInteraction,
                modifier = Modifier.bouncyPressScale(favInteraction, 0.86f)
            ) {
                Icon(
                    imageVector = if (allSelectedFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favourite selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            val shareInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onShare,
                enabled = count > 0,
                interactionSource = shareInteraction,
                modifier = Modifier.bouncyPressScale(shareInteraction, 0.86f)
            ) {
                Icon(Icons.Outlined.Share, contentDescription = "Share selected", tint = MaterialTheme.colorScheme.onSurface)
            }
            val deleteInteraction = remember { MutableInteractionSource() }
            IconButton(
                onClick = onDelete,
                enabled = count > 0,
                interactionSource = deleteInteraction,
                modifier = Modifier.bouncyPressScale(deleteInteraction, 0.86f)
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete selected", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

// ── Search bar ────────────────────────────────────────────────────────────────

/** Same look/behaviour as the "Search in Ever Dialer" pill shown atop the main Calls / Contacts
 *  / Favourites tabs: a non-editable pill that opens the app's single unified search screen
 *  (which also searches call recordings and recording notes) rather than filtering only the
 *  recordings list in place. */
@Composable
fun GlobalSearchPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val rivoPrefs = remember { context.getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE) }
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(rivoPrefs, isDark) {
        val sat = rivoPrefs.getBoolean("saturated_colors", false)
        if (!sat) false
        else {
            val modes = (rivoPrefs.getString("saturated_modes", "light,dark,white,black") ?: "light,dark,white,black")
                .split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
            val themeMode = rivoPrefs.getString("theme_mode", "auto") ?: "auto"
            val effectiveMode = when (themeMode) {
                "white" -> "white"
                "black" -> "black"
                "light" -> "light"
                "dark" -> "dark"
                "auto_bw" -> if (isDark) "black" else "white"
                else -> if (isDark) "dark" else "light"
            }
            modes.contains(effectiveMode)
        }
    }

    val searchBarBg = if (isSaturatedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
    val searchBarFg = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    val searchInteraction = remember { MutableInteractionSource() }

    Surface(
        onClick = onClick,
        interactionSource = searchInteraction,
        modifier = modifier
            .height(54.dp)
            .bouncyPressScale(searchInteraction, 0.97f),
        shape = recorderScaledShape(rememberRecorderAppRoundness(), 28f),
        color = searchBarBg
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(start = 10.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Search in Ever Dialer"),
                style = MaterialTheme.typography.bodyLarge,
                color = searchBarFg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ── Filter + Sort pills ────────────────────────────────────────────────────────

@Composable
private fun FilterPillRow(
    filterTab: FilterTab,
    sortConfig: SortConfig,
    directionFilter: String,
    allCount: Int,
    favCount: Int,
    onFilterChange: (FilterTab) -> Unit,
    onDirectionFilterCycle: () -> Unit,
    onSortChange: (SortConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterPill(
                label = if (allCount > 0) "All · $allCount" else "All",
                selected = filterTab == FilterTab.ALL,
                icon = Icons.Outlined.List,
                onClick = { onFilterChange(FilterTab.ALL) }
            )
            FilterPill(
                label = if (favCount > 0) "Favourites · $favCount" else "Favourites",
                selected = filterTab == FilterTab.FAVOURITES,
                icon = if (filterTab == FilterTab.FAVOURITES) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                onClick = { onFilterChange(FilterTab.FAVOURITES) }
            )
            val dirLabel = when (directionFilter) {
                "in" -> "Incoming"
                "out" -> "Outgoing"
                else -> "Calls"
            }
            val dirIcon = when (directionFilter) {
                "in" -> Icons.Rounded.CallReceived
                "out" -> Icons.Rounded.CallMade
                else -> Icons.Rounded.SwapVert
            }
            FilterPill(
                label = dirLabel,
                selected = directionFilter != "all",
                icon = dirIcon,
                onClick = onDirectionFilterCycle
            )
        }
        Box {
            val sortLabel = when (sortConfig.field) {
                SortField.TIME, SortField.DATE -> "Date"
                SortField.NAME -> "Name"
            }
            FilterPill(
                label = sortLabel,
                selected = false,
                icon = Icons.Outlined.Sort,
                trailingIcon = if (sortConfig.order == SortOrder.DESC) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                onClick = { showSortMenu = true }
            )
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }, shape = recorderScaledShape(rememberRecorderAppRoundness(), 16f)) {
                SortOption.entries.forEach { opt ->
                    val selected = sortConfig.field == opt.field && sortConfig.order == opt.order
                    DropdownMenuItem(
                        text = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(opt.label), fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal) },
                        leadingIcon = { Icon(opt.icon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) },
                        trailingIcon = if (selected) {{ Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)) }} else null,
                        onClick = { onSortChange(SortConfig(opt.field, opt.order)); showSortMenu = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, icon: ImageVector, trailingIcon: ImageVector? = null, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        animationSpec = tween(200),
        label = "filterPillBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(200),
        label = "filterPillFg"
    )
    val cornerDp by animateDpAsState(
        targetValue = if (selected) 24.dp else 14.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "filterPillCorner"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier.bouncyPressScale(interactionSource, 0.92f),
        shape = RoundedCornerShape(cornerDp),
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = 0.dp
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(rtr(label), style = MaterialTheme.typography.labelMedium, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
            if (trailingIcon != null) Icon(trailingIcon, contentDescription = null, modifier = Modifier.size(14.dp))
        }
    }
}

// ── Sort options ──────────────────────────────────────────────────────────────

private enum class SortOption(val label: String, val field: SortField, val order: SortOrder, val icon: ImageVector) {
    DATE_DESC("Newest first",  SortField.TIME, SortOrder.DESC, Icons.Rounded.ArrowDownward),
    DATE_ASC ("Oldest first",  SortField.TIME, SortOrder.ASC,  Icons.Rounded.ArrowUpward),
    NAME_ASC ("Name A → Z",    SortField.NAME, SortOrder.ASC,  Icons.Rounded.ArrowDownward),
    NAME_DESC("Name Z → A",    SortField.NAME, SortOrder.DESC, Icons.Rounded.ArrowUpward)
}

// ── Date group header ─────────────────────────────────────────────────────────

@Composable
private fun DateGroupHeader(label: String, count: Int = 0, modifier: Modifier = Modifier) {
    val appRoundness = rememberRecorderAppRoundness()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = rtr(label),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (count > 0) {
            Surface(
                shape = recorderScaledShape(appRoundness, 10f),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

// ── Recording group card ──────────────────────────────────────────────────────

@Composable
private fun RecordingGroupCard(
    items: List<com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem>,
    searchQuery: String,
    isSelectionMode: Boolean,
    selectedUris: Set<android.net.Uri>,
    activeInlineUri: android.net.Uri?,
    inlineIsPlaying: Boolean,
    inlinePositionMs: Long,
    inlineDurationMs: Long,
    onInlinePlayToggle: (com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem) -> Unit,
    onInlineSeekFraction: (com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem, Float) -> Unit,
    onFavouriteToggle: (com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem) -> Unit,
    onRecordingClick:  (com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem, TransformOrigin) -> Unit,
    onToggleSelect:    (com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem) -> Unit,
    onOpenContactInfo: ((com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val appRoundness = rememberRecorderAppRoundness()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items.forEachIndexed { index, item ->
            val rowShape = expressiveGroupItemShape(
                index = index,
                count = items.size,
                appRoundness = appRoundness,
                outerDp = 24f,
                innerDp = 8f
            )
            val isThisActive = activeInlineUri == item.uri
            val effectiveDur = if (isThisActive && inlineDurationMs > 0L) inlineDurationMs else item.durationMs
            val inlineProgress = if (isThisActive && effectiveDur > 0L) {
                (inlinePositionMs.toFloat() / effectiveDur.toFloat()).coerceIn(0f, 1f)
            } else {
                0.35f
            }
            RecordingRow(
                item            = item,
                searchQuery     = searchQuery,
                isSelectionMode = isSelectionMode,
                isSelected      = item.uri in selectedUris,
                isInlineActive  = isThisActive,
                isInlinePlaying = isThisActive && inlineIsPlaying,
                inlineProgress  = inlineProgress,
                inlinePositionMs = if (isThisActive) inlinePositionMs else 0L,
                shape           = rowShape,
                onInlinePlayToggle = { onInlinePlayToggle(item) },
                onInlineSeekFraction = { frac -> onInlineSeekFraction(item, frac) },
                onFavouriteToggle = { onFavouriteToggle(item) },
                onClick         = { origin ->
                    if (isSelectionMode) onToggleSelect(item)
                    else onRecordingClick(item, origin)
                },
                onEnterSelectionMode = { onToggleSelect(item) },
                onOpenContactInfo = onOpenContactInfo
            )
        }
    }
}

private fun resolveRecordingSwipeAction(
    actionKey: String,
    colorScheme: androidx.compose.material3.ColorScheme
): SwipeActionItem? {
    return when (actionKey) {
        "share" -> SwipeActionItem(
            key = actionKey,
            label = "Share",
            icon = Icons.Outlined.Share,
            backgroundColor = colorScheme.tertiary,
            contentColor = colorScheme.onTertiary,
            isDestructive = false
        )
        "delete" -> SwipeActionItem(
            key = actionKey,
            label = "Delete",
            icon = Icons.Outlined.Delete,
            backgroundColor = colorScheme.error,
            contentColor = colorScheme.onError,
            isDestructive = true
        )
        "toggle_favourite", "toggle_favorite" -> SwipeActionItem(
            key = actionKey,
            label = "Favourite",
            icon = Icons.Rounded.Favorite,
            backgroundColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            isDestructive = false
        )
        "view_info" -> SwipeActionItem(
            key = actionKey,
            label = "Info",
            icon = Icons.Outlined.Info,
            backgroundColor = colorScheme.secondary,
            contentColor = colorScheme.onSecondary,
            isDestructive = false
        )
        "select" -> SwipeActionItem(
            key = actionKey,
            label = "Select",
            icon = Icons.Outlined.CheckCircle,
            backgroundColor = colorScheme.secondary,
            contentColor = colorScheme.onSecondary,
            isDestructive = false
        )
        "call", "call_back" -> SwipeActionItem(
            key = actionKey,
            label = "Call",
            icon = Icons.Outlined.Call,
            backgroundColor = colorScheme.primary,
            contentColor = colorScheme.onPrimary,
            isDestructive = false
        )
        else -> null
    }
}

// ── Single recording row ──────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecordingRow(
    item: com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem,
    searchQuery: String,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    isInlineActive: Boolean = false,
    isInlinePlaying: Boolean = false,
    inlineProgress: Float = 0.35f,
    inlinePositionMs: Long = 0L,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(0.dp),
    onInlinePlayToggle: () -> Unit = {},
    onInlineSeekFraction: (Float) -> Unit = {},
    onFavouriteToggle: () -> Unit,
    onClick: (TransformOrigin) -> Unit,
    onEnterSelectionMode: () -> Unit,
    onOpenContactInfo: ((com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem) -> Unit)? = null
) {
    val vm: HomeViewModel = viewModel()
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val sharedPrefs = remember(context) { context.getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE) }
    var leftSwipeKey by remember {
        mutableStateOf(sharedPrefs.getString("swipe_action_recordings_left", "none") ?: "none")
    }
    var rightSwipeKey by remember {
        mutableStateOf(sharedPrefs.getString("swipe_action_recordings_right", "none") ?: "none")
    }

    DisposableEffect(sharedPrefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
            if (key == "swipe_action_recordings_left") {
                leftSwipeKey = sp.getString("swipe_action_recordings_left", "none") ?: "none"
            } else if (key == "swipe_action_recordings_right") {
                rightSwipeKey = sp.getString("swipe_action_recordings_right", "none") ?: "none"
            }
        }
        sharedPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            sharedPrefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val leftSwipeAction = remember(leftSwipeKey, colorScheme) { resolveRecordingSwipeAction(leftSwipeKey, colorScheme) }
    val rightSwipeAction = remember(rightSwipeKey, colorScheme) { resolveRecordingSwipeAction(rightSwipeKey, colorScheme) }

    val appRoundness = rememberRecorderAppRoundness()
    val isIncoming = item.direction == "in"
    val accentColor = MaterialTheme.colorScheme.primary
    val badgeContainer = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
    val badgeContent = MaterialTheme.colorScheme.onSurface
    val directionIcon  = if (isIncoming) Icons.Rounded.CallReceived else Icons.Rounded.CallMade
    val directionLabel = if (isIncoming) rtr("Incoming") else rtr("Outgoing")
    val timeStr    = item.date?.let { java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(it) } ?: ""
    val displayName = when {
        item.isMergedCall || item.isMultiCall -> {
            val p1 = item.contactName?.ifBlank { null } ?: item.phoneNumber
            val p2 = item.secondContactName?.ifBlank { null } ?: item.secondPhoneNumber ?: ""
            if (p2.isNotBlank()) "$p1 & $p2" else p1
        }
        else -> item.contactName?.ifBlank { null }
            ?: item.phoneNumber.takeIf { it.isNotBlank() && it != "Unknown" }
            ?: item.sourceAppName?.let { "$it Call" }
            ?: item.phoneNumber
    }

    var showMenu        by remember { mutableStateOf(false) }
    var showInfoDialog  by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun executeRecordingAction(actionKey: String) {
        when (actionKey) {
            "share" -> {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "audio/*"
                    putExtra(Intent.EXTRA_STREAM, item.uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(intent, "Share Recording"))
            }
            "delete" -> {
                showDeleteConfirm = true
            }
            "toggle_favourite", "toggle_favorite" -> {
                onFavouriteToggle()
            }
            "view_info" -> {
                showInfoDialog = true
            }
            "select" -> {
                onEnterSelectionMode()
            }
            "call", "call_back" -> {
                if (item.phoneNumber.isNotBlank()) {
                    val dialIntent = Intent(Intent.ACTION_CALL, android.net.Uri.parse("tel:${android.net.Uri.encode(item.phoneNumber)}")).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    try {
                        context.startActivity(dialIntent)
                    } catch (e: Exception) {
                        context.startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:${android.net.Uri.encode(item.phoneNumber)}")).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    }
                }
            }
        }
    }

    var photoBitmap by remember(item.phoneNumber) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(item.phoneNumber) { photoBitmap = vm.loadContactPhoto(context, item.phoneNumber) }
    var secondPhotoBitmap by remember(item.secondPhoneNumber) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(item.secondPhoneNumber) {
        if (!item.secondPhoneNumber.isNullOrBlank()) {
            secondPhotoBitmap = vm.loadContactPhoto(context, item.secondPhoneNumber!!)
        }
    }
    var appIconBitmap by remember(item.sourcePackageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(item.sourcePackageName) {
        val pkg = item.sourcePackageName
        appIconBitmap = if (!pkg.isNullOrBlank()) {
            com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore.loadAppIcon(context, pkg)
        } else null
    }

    val lowerQuery = searchQuery.trim().lowercase()
    val noteSnippet: String? = remember(item.noteText, lowerQuery) {
        if (lowerQuery.isNotBlank() && item.noteText.lowercase().contains(lowerQuery))
            buildNoteSnippet(item.noteText, lowerQuery) else null
    }

    // Animated selection background — every recording log uses primaryContainer
    val rowBg by animateColorAsState(
        targetValue  = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.28f) else MaterialTheme.colorScheme.primaryContainer,
        animationSpec = tween(220),
        label = "rowBg"
    )

    val density = LocalDensity.current
    val config = androidx.compose.ui.platform.LocalConfiguration.current
    val screenW = with(density) { config.screenWidthDp.dp.toPx() }.coerceAtLeast(1f)
    val screenH = with(density) { config.screenHeightDp.dp.toPx() }.coerceAtLeast(1f)
    var pfpOrigin by remember { mutableStateOf(TransformOrigin.Center) }

    SwipeableItemContainer(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        enabled = !isSelectionMode,
        leftAction = leftSwipeAction,
        rightAction = rightSwipeAction,
        onSwipeLeft = { executeRecordingAction(leftSwipeKey) },
        onSwipeRight = { executeRecordingAction(rightSwipeKey) }
    ) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(rowBg)
            .then(
                if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape)
                else Modifier
            )
            .combinedClickable(
                onLongClick = { if (isSelectionMode) showMenu = true else onEnterSelectionMode() },
                onClick     = { onClick(pfpOrigin) }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top row: Avatar + Contact/Call info + Direction badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .onGloballyPositioned { coords ->
                            val rect = coords.boundsInWindow()
                            if (rect.width > 0f && rect.height > 0f) {
                                pfpOrigin = TransformOrigin(
                                    pivotFractionX = (rect.center.x / screenW).coerceIn(0.05f, 0.95f),
                                    pivotFractionY = (rect.center.y / screenH).coerceIn(0.05f, 0.95f)
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val avatarAlpha by animateFloatAsState(
                        targetValue   = if (isSelectionMode) 0f else 1f,
                        animationSpec = tween(280, easing = FastOutSlowInEasing),
                        label = "avatarAlpha"
                    )
                    val checkLayerScale by animateFloatAsState(
                        targetValue   = if (isSelectionMode) 1f else 0.65f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                        label = "checkLayerScale"
                    )
                    val checkLayerAlpha by animateFloatAsState(
                        targetValue   = if (isSelectionMode) 1f else 0f,
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                        label = "checkLayerAlpha"
                    )
                    val innerBounce by animateFloatAsState(
                        targetValue   = if (isSelected) 1f else 0.88f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "innerBounce"
                    )
                    val tickAlpha by animateFloatAsState(
                        targetValue   = if (isSelected) 1f else 0f,
                        animationSpec = tween(200, easing = FastOutSlowInEasing),
                        label = "tickAlpha"
                    )
                    val tickScale by animateFloatAsState(
                        targetValue   = if (isSelected) 1f else 0.4f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "tickScale"
                    )

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer { alpha = avatarAlpha }
                            .clip(CircleShape)
                            .background(badgeContainer)
                            .then(if (onOpenContactInfo != null && !isSelectionMode) Modifier.clickable { onOpenContactInfo(item) } else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.isMultiCall && !item.secondPhoneNumber.isNullOrBlank()) {
                            val p1 = item.contactName?.ifBlank { null } ?: item.phoneNumber
                            val p2 = item.secondContactName?.ifBlank { null } ?: item.secondPhoneNumber ?: ""
                            DualRecordingAvatar(
                                name1 = p1,
                                number1 = item.phoneNumber,
                                photo1 = photoBitmap,
                                name2 = p2,
                                number2 = item.secondPhoneNumber ?: "",
                                photo2 = secondPhotoBitmap,
                                size = 46.dp
                            )
                        } else {
                            val isContact = !item.contactName.isNullOrBlank() &&
                                item.contactName != item.phoneNumber &&
                                !item.contactName.equals("Unknown", ignoreCase = true)
                            if (photoBitmap != null) {
                                Image(bitmap = photoBitmap!!, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                            } else if (isContact) {
                                val initial = item.contactName?.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                                Text(initial, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = badgeContent)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = badgeContent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .graphicsLayer { alpha = checkLayerAlpha; scaleX = checkLayerScale; scaleY = checkLayerScale }
                            .scale(innerBounce)
                            .clip(CircleShape)
                            .background(if (isSelected) accentColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainerHigh)
                            .then(if (isSelected) Modifier.border(2.dp, accentColor, CircleShape) else Modifier.border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = accentColor,
                            modifier = Modifier.size(22.dp).graphicsLayer { alpha = tickAlpha; scaleX = tickScale; scaleY = tickScale }
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (item.isMergedCall || item.isMultiCall) {
                        val num1 = item.phoneNumber
                        val num2 = item.secondPhoneNumber ?: ""
                        val subText = if (item.isMergedCall) {
                            if (num2.isNotBlank()) "$num1 • $num2" else num1
                        } else {
                            if (num2.isNotBlank()) "1 active, 1 on hold • $num1 & $num2" else "2 calls connected"
                        }
                        Text(
                            text = subText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    val hasDisplayableNumber = !item.isMergedCall && !item.isMultiCall &&
                        !item.contactName.isNullOrBlank() &&
                        item.phoneNumber.isNotBlank() &&
                        item.phoneNumber != "Unknown" &&
                        item.contactName != item.phoneNumber
                    if (!item.sourceAppName.isNullOrBlank() || hasDisplayableNumber) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!item.sourceAppName.isNullOrBlank()) {
                                if (appIconBitmap != null) {
                                    Image(
                                        bitmap = appIconBitmap!!,
                                        contentDescription = item.sourceAppName,
                                        modifier = Modifier
                                            .size(13.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Text(
                                    text = item.sourceAppName!!,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (hasDisplayableNumber) {
                                if (!item.sourceAppName.isNullOrBlank()) {
                                    Text(
                                        text = "\u00b7",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                                    )
                                }
                                Text(
                                    text = item.phoneNumber,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (timeStr.isNotBlank()) {
                            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f))
                        }
                        if (item.durationMs > 0L) {
                            if (timeStr.isNotBlank()) Text("\u00b7", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f))
                            Text(formatDurationMs(item.durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f))
                        }
                        if (item.sizeBytes > 0) {
                            Text("\u00b7", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f))
                            Text(formatSize(item.sizeBytes), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f))
                        }
                    }
                }

                // Direction Badge Pill (Material 3 Expressive Scalloped Shape)
                Surface(
                    shape = scallopedBadgeShape(),
                    color = badgeContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = directionIcon,
                            contentDescription = null,
                            tint = badgeContent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = directionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = badgeContent
                        )
                    }
                }
            }

            // Interactive Waveform Slider + Play/Pause + Favourite Heart Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = recorderScaledShape(appRoundness, 12f),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InteractiveWaveformVisualizer(
                            seed = item.uri.toString(),
                            progress = inlineProgress,
                            isPlaying = isInlinePlaying,
                            activeColor = MaterialTheme.colorScheme.primary,
                            inactiveColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f),
                            onSeekFraction = onInlineSeekFraction,
                            barCount = 30,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        if (isInlineActive) {
                            Text(
                                text = formatDurationMs(inlinePositionMs),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = isSelectionMode,
                    transitionSpec = { fadeIn(tween(180)).togetherWith(fadeOut(tween(140))) },
                    label = "trailing"
                ) { inSelMode ->
                    if (!inSelMode) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onInlinePlayToggle,
                                shape = recorderScaledShape(appRoundness, 12f),
                                color = if (isInlinePlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isInlinePlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isInlinePlaying) "Pause" else "Play",
                                        tint = if (isInlinePlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                onClick = onFavouriteToggle,
                                shape = recorderScaledShape(appRoundness, 12f),
                                color = if (item.isFavourite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (item.isFavourite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = if (item.isFavourite) "Remove Favourite" else "Add to Favourites",
                                        tint = if (item.isFavourite) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        Spacer(Modifier.size(36.dp))
                    }
                }
            }

            if (noteSnippet != null) {
                val highlightColor = MaterialTheme.colorScheme.primary
                val annotated = buildAnnotatedString {
                    val lower = noteSnippet.lowercase()
                    var start = 0
                    while (true) {
                        val idx = lower.indexOf(lowerQuery, start)
                        if (idx == -1) { withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(noteSnippet.substring(start)) }; break }
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(noteSnippet.substring(start, idx)) }
                        withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold, background = highlightColor.copy(alpha = 0.15f))) { append(noteSnippet.substring(idx, idx + lowerQuery.length)) }
                        start = idx + lowerQuery.length
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Rounded.Notes, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
                    Text(annotated, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Context menu — only when NOT already in selection mode from long-press on this item
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            shape = recorderScaledShape(rememberRecorderAppRoundness(), 16f)
        ) {
            DropdownMenuItem(
                text = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Select")) },
                leadingIcon = { Icon(Icons.Outlined.CheckCircle, contentDescription = null) },
                onClick = { showMenu = false; onEnterSelectionMode() }
            )
            if (onOpenContactInfo != null) {
                DropdownMenuItem(
                    text = { Text(if (item.isMultiCall) "View Contacts" else "View Contact") },
                    leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                    onClick = {
                        showMenu = false
                        onOpenContactInfo(item)
                    }
                )
            }
            DropdownMenuItem(
                text = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Share")) },
                leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) },
                onClick = {
                    showMenu = false
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "audio/*"
                        putExtra(Intent.EXTRA_STREAM, item.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Recording"))
                }
            )
            DropdownMenuItem(
                text = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("View Info")) },
                leadingIcon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                onClick = { showMenu = false; showInfoDialog = true }
            )
            DropdownMenuItem(
                text = { Text(if (item.isFavourite) "Remove Favourite" else "Add to Favourites") },
                leadingIcon = { Icon(if (item.isFavourite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = null) },
                onClick = { showMenu = false; onFavouriteToggle() }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            DropdownMenuItem(
                text = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete"), color = MaterialTheme.colorScheme.error) },
                leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                onClick = { showMenu = false; showDeleteConfirm = true }
            )
        }
    }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = recorderScaledShape(rememberRecorderAppRoundness(), 28f),
            icon  = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete Recording?")) },
            text  = { Text("This will permanently delete the recording of ${item.contactName ?: item.phoneNumber}. This action cannot be undone.") },
            confirmButton = {
                Button(onClick = { showDeleteConfirm = false; vm.deleteRecording(context, item) }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Delete")) }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Cancel")) } }
        )
    }

    if (showInfoDialog) {
        RecordingInfoDialog(item = item, onDismiss = { showInfoDialog = false })
    }
}

@Composable
private fun RecordingInfoDialog(item: com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem, onDismiss: () -> Unit) {
    val isIncoming  = item.direction == "in"
    val accentColor = if (isIncoming) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = recorderScaledShape(rememberRecorderAppRoundness(), 28f),
        icon  = {
            Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(accentColor.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = if (isIncoming) Icons.Rounded.CallReceived else Icons.Rounded.CallMade, contentDescription = null, tint = accentColor, modifier = Modifier.size(24.dp))
            }
        },
        title = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Recording Info"), fontWeight = FontWeight.SemiBold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                if (item.isMultiCall) {
                    InfoRow("Type", if (item.isMergedCall) "Merged Call (2 people)" else "Multi-party Call")
                    InfoRow("Contact 1", item.contactName ?: "\u2014")
                    InfoRow("Number 1", item.phoneNumber)
                    InfoRow("Contact 2", item.secondContactName ?: "\u2014")
                    InfoRow("Number 2", item.secondPhoneNumber ?: "\u2014")
                } else {
                    InfoRow("Contact",   item.contactName ?: "\u2014")
                    InfoRow("Number",    item.phoneNumber)
                }
                if (!item.sourceAppName.isNullOrBlank()) {
                    InfoRow("App", item.sourceAppName!!)
                }
                InfoRow("Direction", if (isIncoming) "Incoming" else "Outgoing")
                InfoRow("Date",      item.date?.let { java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(it) } ?: "\u2014")
                InfoRow("Time",      item.date?.let { java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(it) } ?: "\u2014")
                InfoRow("Duration",  if (item.durationMs > 0L) formatDurationMs(item.durationMs) else "\u2014")
                InfoRow("Size",      formatSize(item.sizeBytes))
                InfoRow("Format",    item.extension.uppercase().ifBlank { "\u2014" })
                InfoRow("Favourite", if (item.isFavourite) "Yes" else "No")
                if (item.noteText.isNotBlank()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Note"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(item.noteText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr("Close")) } }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.4f))
        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(value), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(0.6f), textAlign = TextAlign.End, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

// ── Call recording disabled banner ─────────────────────────────────────────────

@Composable
private fun CallRecordingDisabledBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = recorderScaledShape(rememberRecorderAppRoundness(), 22f),
        color = MaterialTheme.colorScheme.errorContainer,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(recorderScaledShape(rememberRecorderAppRoundness(), 12f))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = rtr("Call recording is turned off"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = rtr("Calls aren't being monitored or recorded. Tap to turn it on in Settings."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f)
                )
            }
            Icon(
                imageVector = Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
            )
        }
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(isFavourites: Boolean, hasQuery: Boolean) {
    val icon  = when { hasQuery -> Icons.Outlined.SearchOff; isFavourites -> Icons.Outlined.FavoriteBorder; else -> Icons.Outlined.MicNone }
    val title = when { hasQuery -> "No results found"; isFavourites -> "No favourites yet"; else -> "No recordings yet" }
    val body  = when {
        hasQuery     -> "Try a different search term."
        isFavourites -> "Tap the heart icon on any recording to save it here."
        else         -> "Recordings will appear here once calls are captured."
    }
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ExpressiveIconBadge(
                icon = icon,
                containerColor = MaterialTheme.colorScheme.primary,
                size = 68.dp,
                iconSize = 32.dp,
                cornerDp = 22f
            )
            Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(body),  style = MaterialTheme.typography.bodySmall,  color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun buildNoteSnippet(noteText: String, query: String): String {
    val idx   = noteText.lowercase().indexOf(query.lowercase())
    if (idx == -1) return noteText.take(80)
    val start  = (idx - 20).coerceAtLeast(0)
    val end    = (idx + query.length + 40).coerceAtMost(noteText.length)
    val prefix = if (start > 0) "\u2026" else ""
    val suffix = if (end < noteText.length) "\u2026" else ""
    return "$prefix${noteText.substring(start, end)}$suffix"
}

private fun groupLabel(date: Date?): String {
    if (date == null) return "Unknown date"
    val now = Calendar.getInstance()
    val cal = Calendar.getInstance().apply { time = date }
    return when {
        isSameDay(now, cal)  -> "Today"
        isYesterday(now, cal)-> "Yesterday"
        isSameWeek(now, cal) -> SimpleDateFormat("EEEE", Locale.getDefault()).format(date)
        isSameYear(now, cal) -> SimpleDateFormat("MMMM d", Locale.getDefault()).format(date)
        else                 -> SimpleDateFormat("MMMM d, yyyy", Locale.getDefault()).format(date)
    }
}

private fun isSameDay(a: Calendar, b: Calendar) = a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
private fun isYesterday(now: Calendar, b: Calendar): Boolean { val y = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }; return isSameDay(y, b) }
private fun isSameWeek(now: Calendar, b: Calendar) = now.get(Calendar.YEAR) == b.get(Calendar.YEAR) && now.get(Calendar.WEEK_OF_YEAR) == b.get(Calendar.WEEK_OF_YEAR)
private fun isSameYear(now: Calendar, b: Calendar) = now.get(Calendar.YEAR) == b.get(Calendar.YEAR)
private fun formatSize(bytes: Long): String = when { bytes < 1024 -> "${bytes}B"; bytes < 1024 * 1024 -> "${bytes / 1024}KB"; else -> "${"%.1f".format(bytes / (1024.0 * 1024.0))}MB" }
private fun formatDurationMs(ms: Long): String { val mins = ms / 60_000; val secs = (ms % 60_000) / 1_000; return "%d:%02d".format(mins, secs) }
