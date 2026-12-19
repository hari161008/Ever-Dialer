package com.coolappstore.evercallrecorder.by.svhp.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CallMade
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forward5
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay5
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.withLink
import com.coolappstore.evercallrecorder.by.svhp.ui.common.ExpressiveIconBadge
import com.coolappstore.evercallrecorder.by.svhp.ui.common.bouncyPressScale
import com.coolappstore.evercallrecorder.by.svhp.ui.common.scallopedBadgeShape
import com.coolappstore.evercallrecorder.by.svhp.ui.common.scallopedEdgeCardShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import com.coolappstore.evercallrecorder.by.svhp.ui.common.DualRecordingAvatar
import com.coolappstore.evercallrecorder.by.svhp.ui.common.ExpressiveWavySlider
import com.coolappstore.evercallrecorder.by.svhp.ui.common.InteractiveWaveformVisualizer
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.ChannelFocusMode
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.HomeViewModel
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.PlaybackViewModel
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.RecordingItem
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.SleepTimerOption
import com.coolappstore.evercallrecorder.by.svhp.ui.viewmodels.VoiceEqPreset
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaybackScreen(
    recording: RecordingItem,
    onBack: () -> Unit,
    highlightQuery: String = "",
    onOpenContactInfo: ((RecordingItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val vm: PlaybackViewModel = viewModel()
    val homeVm: HomeViewModel = viewModel()
    val context = LocalContext.current
    val appRoundness = rememberRecorderAppRoundness()

    val isPlaying by vm.isPlaying.collectAsState()
    val position by vm.currentPosition.collectAsState()
    val duration by vm.duration.collectAsState()
    val note by vm.note.collectAsState()
    val playbackSpeed by vm.playbackSpeed.collectAsState()
    val voiceBoostEnabled by vm.voiceBoostEnabled.collectAsState()
    val skipSilenceEnabled by vm.skipSilenceEnabled.collectAsState()
    val repeatEnabled by vm.repeatEnabled.collectAsState()
    val loopStartMs by vm.loopStartMs.collectAsState()
    val loopEndMs by vm.loopEndMs.collectAsState()
    val bookmarks by vm.bookmarks.collectAsState()
    val audioInfo by vm.audioInfo.collectAsState()
    val leftLevel by vm.leftChannelLevel.collectAsState()
    val rightLevel by vm.rightChannelLevel.collectAsState()
    val channelCount by vm.audioChannelCount.collectAsState()
    val channelFocus by vm.channelFocus.collectAsState()
    val eqPreset by vm.eqPreset.collectAsState()
    val sleepTimerOption by vm.sleepTimerOption.collectAsState()
    val sleepRemainingSec by vm.sleepRemainingSec.collectAsState()

    var showRemainingTime by remember { mutableStateOf(false) }
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showSleepMenu by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isExportingClip by remember { mutableStateOf(false) }

    LaunchedEffect(recording.uri) { vm.load(recording.uri) }
    DisposableEffect(Unit) { onDispose { vm.resetOnLeave() } }
    BackHandler { onBack() }

    val title = when {
        recording.isMergedCall || recording.isMultiCall -> {
            val p1 = recording.contactName?.ifBlank { null } ?: recording.phoneNumber
            val p2 = recording.secondContactName?.ifBlank { null } ?: recording.secondPhoneNumber ?: ""
            if (p2.isNotBlank()) "$p1 & $p2" else p1
        }
        else -> recording.contactName?.ifBlank { null }
            ?: recording.phoneNumber.takeIf { it.isNotBlank() && it != "Unknown" }
            ?: recording.sourceAppName?.let { "$it Call" }
            ?: recording.phoneNumber
    }
    val subtitle = when {
        recording.isMergedCall || recording.isMultiCall -> {
            val n1 = recording.phoneNumber
            val n2 = recording.secondPhoneNumber ?: ""
            if (n2.isNotBlank()) "$n1 • $n2" else n1
        }
        else -> recording.contactName?.let {
            recording.phoneNumber.takeIf { num -> num.isNotBlank() && num != "Unknown" && num != it }
        } ?: ""
    }
    val dateStr = recording.date?.let { SimpleDateFormat("MMMM d, yyyy • hh:mm a", Locale.getDefault()).format(it) } ?: ""
    val isIncoming = recording.direction == "in"
    val accentColor = MaterialTheme.colorScheme.primary
    val badgeContainer = if (isIncoming) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
    val badgeContent = if (isIncoming) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer

    // Load contact photo
    var photoBitmap by remember(recording.phoneNumber) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(recording.phoneNumber) {
        photoBitmap = homeVm.loadContactPhoto(context, recording.phoneNumber)
    }
    var secondPhotoBitmap by remember(recording.secondPhoneNumber) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(recording.secondPhoneNumber) {
        if (!recording.secondPhoneNumber.isNullOrBlank()) {
            secondPhotoBitmap = homeVm.loadContactPhoto(context, recording.secondPhoneNumber!!)
        }
    }
    var appIconBitmap by remember(recording.sourcePackageName) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(recording.sourcePackageName) {
        val pkg = recording.sourcePackageName
        appIconBitmap = if (!pkg.isNullOrBlank()) {
            com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore.loadAppIcon(context, pkg)
        } else null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = rtr("Recording"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        val durDisplay = if (duration > 0) formatMs(duration) else if (recording.durationMs > 0) formatMs(recording.durationMs) else ""
                        if (durDisplay.isNotBlank()) {
                            Text(
                                text = "$durDisplay • ${recording.extension.uppercase().ifBlank { "AUDIO" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    val backInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = onBack,
                        interactionSource = backInteraction,
                        modifier = Modifier.bouncyPressScale(backInteraction, 0.88f)
                    ) {
                        ExpressiveIconBadge(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            size = 38.dp,
                            iconSize = 20.dp,
                            cornerDp = 12f
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val density = LocalDensity.current
        val isImeVisible = WindowInsets.ime.getBottom(density) > 0
        val scrollState = rememberScrollState()

        LaunchedEffect(isImeVisible) {
            if (isImeVisible) {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── 1. Expressive Call Info Card ──────────────────────────────────
            val infoCardInteraction = remember { MutableInteractionSource() }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onOpenContactInfo != null) {
                            Modifier
                                .bouncyPressScale(infoCardInteraction, 0.97f)
                                .clickable(interactionSource = infoCardInteraction, indication = null) {
                                    onOpenContactInfo(recording)
                                }
                        } else Modifier
                    ),
                shape = recorderScaledShape(appRoundness, 26f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(badgeContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (recording.isMultiCall && !recording.secondPhoneNumber.isNullOrBlank()) {
                                val p1 = recording.contactName?.ifBlank { null } ?: recording.phoneNumber
                                val p2 = recording.secondContactName?.ifBlank { null } ?: recording.secondPhoneNumber ?: ""
                                DualRecordingAvatar(
                                    name1 = p1,
                                    number1 = recording.phoneNumber,
                                    photo1 = photoBitmap,
                                    name2 = p2,
                                    number2 = recording.secondPhoneNumber ?: "",
                                    photo2 = secondPhotoBitmap,
                                    size = 54.dp
                                )
                            } else {
                                val isContact = !recording.contactName.isNullOrBlank() &&
                                    recording.contactName != recording.phoneNumber &&
                                    !recording.contactName.equals("Unknown", ignoreCase = true)
                                if (photoBitmap != null) {
                                    Image(
                                        bitmap = photoBitmap!!,
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else if (isContact) {
                                    Text(
                                        text = title.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeContent
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = badgeContent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subtitle.isNotBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (dateStr.isNotBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = dateStr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = scallopedBadgeShape(),
                            color = badgeContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isIncoming) Icons.Rounded.CallReceived else Icons.Rounded.CallMade,
                                    contentDescription = null,
                                    tint = badgeContent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = rtr(if (isIncoming) "Incoming" else "Outgoing"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badgeContent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Technical metadata chips row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (recording.sizeBytes > 0) {
                            MetadataChip(
                                icon = Icons.Rounded.Storage,
                                label = formatSize(recording.sizeBytes)
                            )
                        }
                        audioInfo.bitrateKbps?.let { kbps ->
                            MetadataChip(
                                icon = Icons.Rounded.GraphicEq,
                                label = "${kbps} kbps"
                            )
                        }
                        audioInfo.sampleRateHz?.let { hz ->
                            MetadataChip(
                                icon = Icons.Rounded.Speed,
                                label = "${"%.1f".format(hz / 1000f)} kHz"
                            )
                        }
                        if (!recording.sourceAppName.isNullOrBlank()) {
                            Surface(
                                shape = recorderScaledShape(appRoundness, 10f),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (appIconBitmap != null) {
                                        Image(
                                            bitmap = appIconBitmap!!,
                                            contentDescription = recording.sourceAppName,
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clip(RoundedCornerShape(4.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Text(
                                        text = recording.sourceAppName!!,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            MetadataChip(
                                icon = Icons.Outlined.Call,
                                label = rtr("Call Audio")
                            )
                        }
                    }
                }
            }

            // ── 2. Expressive Audio Player Card (Primary Dynamic Container) ───
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                shape = recorderScaledShape(appRoundness, 30f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Status / A-B Loop / Share Clip / Bookmarks summary pills
                    if (loopStartMs != null || bookmarks.isNotEmpty() || sleepTimerOption != SleepTimerOption.OFF) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                        ) {
                            if (loopStartMs != null) {
                                val aText = formatMs(loopStartMs!!)
                                val bText = loopEndMs?.let { formatMs(it) } ?: "..."
                                val loopPillInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { vm.clearABLoop() },
                                    interactionSource = loopPillInteraction,
                                    modifier = Modifier.bouncyPressScale(loopPillInteraction, 0.90f),
                                    shape = recorderScaledShape(appRoundness, 12f),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Loop, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text(
                                            text = "Loop $aText – $bText",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear loop", modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }

                                if (loopEndMs != null) {
                                    val clipInteraction = remember { MutableInteractionSource() }
                                    Surface(
                                        onClick = {
                                            if (!isExportingClip) {
                                                isExportingClip = true
                                                vm.exportTrimmedClip { clipUri ->
                                                    isExportingClip = false
                                                    if (clipUri != null) {
                                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                                            type = "audio/*"
                                                            putExtra(Intent.EXTRA_STREAM, clipUri)
                                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                        }
                                                        context.startActivity(Intent.createChooser(intent, "Share Trimmed Clip"))
                                                    } else {
                                                        Toast.makeText(context, "Could not trim this audio format", Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        },
                                        interactionSource = clipInteraction,
                                        modifier = Modifier.bouncyPressScale(clipInteraction, 0.90f),
                                        shape = recorderScaledShape(appRoundness, 12f),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Rounded.ContentCut, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimary)
                                            Text(
                                                text = if (isExportingClip) "Trimming…" else "Share Clip",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            if (sleepTimerOption != SleepTimerOption.OFF) {
                                Surface(
                                    onClick = { vm.setSleepTimer(SleepTimerOption.OFF) },
                                    shape = recorderScaledShape(appRoundness, 12f),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                        val timerText = sleepRemainingSec?.let { "${it}s" } ?: sleepTimerOption.label
                                        Text(
                                            text = "Sleep $timerText",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                            if (bookmarks.isNotEmpty()) {
                                Surface(
                                    shape = recorderScaledShape(appRoundness, 12f),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Text(
                                            text = "${bookmarks.size} ${if (bookmarks.size == 1) "Highlight" else "Highlights"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Live Speaker Activity Indicator (Stereo Ch 1 / Ch 2 or Mono Voice Activity)
                    SpeakerActivityStrip(
                        isPlaying = isPlaying,
                        channelCount = channelCount,
                        leftLevel = leftLevel,
                        rightLevel = rightLevel,
                        channelFocus = channelFocus,
                        isConferenceCall = recording.isMultiCall || recording.isMergedCall,
                        appRoundness = appRoundness
                    )

                    // Interactive Waveform Visualizer
                    val currentProgress = if (duration > 0) (position / duration.toFloat()).coerceIn(0f, 1f) else 0f
                    val bookmarkFractions = remember(bookmarks, duration) {
                        if (duration <= 0L) emptyList()
                        else bookmarks.map { (it.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f) }
                    }
                    val loopAFrac = if (duration > 0L && loopStartMs != null) loopStartMs!!.toFloat() / duration.toFloat() else null
                    val loopBFrac = if (duration > 0L && loopEndMs != null) loopEndMs!!.toFloat() / duration.toFloat() else null

                    InteractiveWaveformVisualizer(
                        seed = recording.uri.toString(),
                        progress = currentProgress,
                        isPlaying = isPlaying,
                        activeColor = MaterialTheme.colorScheme.primary,
                        inactiveColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.24f),
                        bookmarkFractions = bookmarkFractions,
                        bookmarkColor = MaterialTheme.colorScheme.tertiary,
                        loopStartFraction = loopAFrac,
                        loopEndFraction = loopBFrac,
                        loopHighlightColor = MaterialTheme.colorScheme.secondary,
                        onSeekFraction = { frac ->
                            if (duration > 0L) {
                                vm.seekTo((frac * duration).toLong())
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(74.dp)
                    )

                    // Expressive Wavy Slider + Timestamps
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        var isSeeking by remember { mutableStateOf(false) }
                        var seekValue by remember { mutableFloatStateOf(0f) }

                        val sliderPosition = if (isSeeking) seekValue else currentProgress

                        ExpressiveWavySlider(
                            value = sliderPosition,
                            isPlaying = isPlaying,
                            onValueChange = { newVal ->
                                if (!isSeeking) seekValue = sliderPosition
                                isSeeking = true
                                seekValue = newVal
                            },
                            onValueChangeFinished = {
                                vm.seekTo((seekValue * duration).toLong())
                                isSeeking = false
                            },
                            activeColor = MaterialTheme.colorScheme.primary,
                            inactiveColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.22f),
                            thumbColor = MaterialTheme.colorScheme.primary
                        )

                        val displayedMs = if (isSeeking) (seekValue * duration).toLong() else position
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatMs(displayedMs),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = if (showRemainingTime && duration > displayedMs) {
                                    "-${formatMs(duration - displayedMs)}"
                                } else {
                                    formatMs(duration)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                modifier = Modifier.clickable { showRemainingTime = !showRemainingTime }
                            )
                        }
                    }

                    // Audio Feature Pills Row (Speed, Voice Boost, Skip Silence, A-B Loop)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        Box {
                            val speedLabel = if (abs(playbackSpeed - 1.0f) < 0.05f) "1.0x Speed" else "${"%.2g".format(playbackSpeed)}x"
                            PlayerFeatureChip(
                                icon = Icons.Rounded.Speed,
                                label = speedLabel,
                                selected = abs(playbackSpeed - 1.0f) > 0.05f,
                                onClick = { showSpeedMenu = true }
                            )
                            DropdownMenu(
                                expanded = showSpeedMenu,
                                onDismissRequest = { showSpeedMenu = false },
                                shape = recorderScaledShape(appRoundness, 16f)
                            ) {
                                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                    val sel = abs(playbackSpeed - spd) < 0.05f
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${"%.2g".format(spd)}x",
                                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        trailingIcon = if (sel) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
                                        } else null,
                                        onClick = {
                                            vm.setPlaybackSpeed(spd)
                                            showSpeedMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        PlayerFeatureChip(
                            icon = Icons.Rounded.VolumeUp,
                            label = rtr("Voice Boost"),
                            selected = voiceBoostEnabled,
                            onClick = { vm.toggleVoiceBoost() }
                        )

                        PlayerFeatureChip(
                            icon = Icons.Rounded.Equalizer,
                            label = if (eqPreset == VoiceEqPreset.NORMAL) rtr("Voice EQ") else eqPreset.label,
                            selected = eqPreset != VoiceEqPreset.NORMAL,
                            onClick = { vm.cycleEqPreset() }
                        )

                        if (channelCount >= 2) {
                            PlayerFeatureChip(
                                icon = Icons.Rounded.Hearing,
                                label = if (channelFocus == ChannelFocusMode.BOTH) rtr("Ch: Both") else channelFocus.label,
                                selected = channelFocus != ChannelFocusMode.BOTH,
                                onClick = { vm.cycleChannelFocus() }
                            )
                        }

                        PlayerFeatureChip(
                            icon = Icons.Rounded.FastForward,
                            label = rtr("Skip Silence"),
                            selected = skipSilenceEnabled,
                            onClick = { vm.toggleSkipSilence() }
                        )

                        val loopLabel = when {
                            loopStartMs == null -> rtr("A-B Loop")
                            loopEndMs == null -> rtr("Set B")
                            else -> rtr("Clear A-B")
                        }
                        PlayerFeatureChip(
                            icon = Icons.Rounded.Loop,
                            label = loopLabel,
                            selected = loopStartMs != null,
                            onClick = { vm.toggleABLoopPoint() }
                        )

                        Box {
                            val sleepLabel = when {
                                sleepRemainingSec != null -> "Sleep ${sleepRemainingSec}s"
                                sleepTimerOption != SleepTimerOption.OFF -> "Sleep: ${sleepTimerOption.label}"
                                else -> rtr("Sleep")
                            }
                            PlayerFeatureChip(
                                icon = Icons.Rounded.Timer,
                                label = sleepLabel,
                                selected = sleepTimerOption != SleepTimerOption.OFF,
                                onClick = { showSleepMenu = true }
                            )
                            DropdownMenu(
                                expanded = showSleepMenu,
                                onDismissRequest = { showSleepMenu = false },
                                shape = recorderScaledShape(appRoundness, 16f)
                            ) {
                                SleepTimerOption.entries.forEach { opt ->
                                    val sel = sleepTimerOption == opt
                                    DropdownMenuItem(
                                        text = { Text(opt.label, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal) },
                                        trailingIcon = if (sel) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp)) }
                                        } else null,
                                        onClick = {
                                            vm.setSleepTimer(opt)
                                            showSleepMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Expressive Transport Controls with tactile click animations
                    val playButtonCorner by animateDpAsState(
                        targetValue = if (isPlaying) 22.dp else 36.dp,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "playCorner"
                    )
                    var seekBackPulse by remember { mutableStateOf(0) }
                    var seekFwdPulse by remember { mutableStateOf(0) }
                    var bookmarkPulse by remember { mutableStateOf(0) }

                    val repeatInteraction = remember { MutableInteractionSource() }
                    val backInteraction = remember { MutableInteractionSource() }
                    val playInteraction = remember { MutableInteractionSource() }
                    val fwdInteraction = remember { MutableInteractionSource() }
                    val bookmarkInteraction = remember { MutableInteractionSource() }

                    val repeatRotation by animateFloatAsState(
                        targetValue = if (repeatEnabled) 360f else 0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
                        label = "repeatSpin"
                    )
                    val backNudge by animateFloatAsState(
                        targetValue = if (seekBackPulse % 2 == 1) -6f else 0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessHigh),
                        label = "backNudge"
                    )
                    val fwdNudge by animateFloatAsState(
                        targetValue = if (seekFwdPulse % 2 == 1) 6f else 0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessHigh),
                        label = "fwdNudge"
                    )
                    val bookmarkPop by animateFloatAsState(
                        targetValue = if (bookmarkPulse % 2 == 1) 1.15f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessHigh),
                        label = "bookmarkPop"
                    )

                    LaunchedEffect(seekBackPulse) {
                        if (seekBackPulse > 0) {
                            kotlinx.coroutines.delay(140)
                            if (seekBackPulse % 2 == 1) seekBackPulse++
                        }
                    }
                    LaunchedEffect(seekFwdPulse) {
                        if (seekFwdPulse > 0) {
                            kotlinx.coroutines.delay(140)
                            if (seekFwdPulse % 2 == 1) seekFwdPulse++
                        }
                    }
                    LaunchedEffect(bookmarkPulse) {
                        if (bookmarkPulse > 0) {
                            kotlinx.coroutines.delay(160)
                            if (bookmarkPulse % 2 == 1) bookmarkPulse++
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { vm.toggleRepeat() },
                            interactionSource = repeatInteraction,
                            modifier = Modifier
                                .bouncyPressScale(repeatInteraction, 0.85f)
                                .graphicsLayer { rotationZ = repeatRotation }
                        ) {
                            ExpressiveIconBadge(
                                icon = if (repeatEnabled) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                containerColor = if (repeatEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                                contentColor = if (repeatEnabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                size = 40.dp,
                                iconSize = 20.dp,
                                cornerDp = 13f
                            )
                        }

                        FilledTonalIconButton(
                            onClick = {
                                seekBackPulse++
                                vm.seekBack()
                            },
                            interactionSource = backInteraction,
                            modifier = Modifier
                                .size(54.dp)
                                .bouncyPressScale(backInteraction, 0.88f)
                                .graphicsLayer { translationX = backNudge },
                            shape = recorderScaledShape(appRoundness, 18f),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.82f),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(Icons.Rounded.Replay5, contentDescription = "Back 5s", modifier = Modifier.size(26.dp))
                        }

                        FilledIconButton(
                            onClick = { vm.togglePlayPause() },
                            interactionSource = playInteraction,
                            modifier = Modifier
                                .size(74.dp)
                                .bouncyPressScale(playInteraction, 0.90f),
                            shape = RoundedCornerShape(playButtonCorner),
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            AnimatedContent(
                                targetState = isPlaying,
                                transitionSpec = {
                                    (scaleIn(initialScale = 0.65f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(150)))
                                        .togetherWith(scaleOut(targetScale = 0.65f, animationSpec = tween(120)) + fadeOut(tween(120)))
                                },
                                label = "playPauseIcon"
                            ) { playing ->
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Pause" else "Play",
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = {
                                seekFwdPulse++
                                vm.seekForward()
                            },
                            interactionSource = fwdInteraction,
                            modifier = Modifier
                                .size(54.dp)
                                .bouncyPressScale(fwdInteraction, 0.88f)
                                .graphicsLayer { translationX = fwdNudge },
                            shape = recorderScaledShape(appRoundness, 18f),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.82f),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(Icons.Rounded.Forward5, contentDescription = "Forward 5s", modifier = Modifier.size(26.dp))
                        }

                        IconButton(
                            onClick = {
                                bookmarkPulse++
                                vm.addBookmarkAtCurrent()
                            },
                            interactionSource = bookmarkInteraction,
                            modifier = Modifier
                                .bouncyPressScale(bookmarkInteraction, 0.85f)
                                .graphicsLayer { scaleX = bookmarkPop; scaleY = bookmarkPop }
                        ) {
                            ExpressiveIconBadge(
                                icon = Icons.Outlined.BookmarkAdd,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                size = 40.dp,
                                iconSize = 20.dp,
                                cornerDp = 13f
                            )
                        }
                    }
                }
            }

            // ── 3. Quick Actions Row ──────────────────────────────────────────
            Surface(
                shape = recorderScaledShape(appRoundness, 24f),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    PlayerActionButton(
                        icon = Icons.Outlined.Share,
                        label = rtr("Share"),
                        badgeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        badgeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "audio/*"
                                putExtra(Intent.EXTRA_STREAM, recording.uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Recording"))
                        }
                    )
                    PlayerActionButton(
                        icon = Icons.Outlined.BookmarkAdd,
                        label = rtr("Bookmark"),
                        badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = { vm.addBookmarkAtCurrent() }
                    )
                    if (recording.phoneNumber.isNotBlank() && recording.phoneNumber != "Unknown") {
                        PlayerActionButton(
                            icon = Icons.Outlined.Call,
                            label = rtr("Call"),
                            badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            onClick = {
                                val dialIntent = Intent(
                                    Intent.ACTION_DIAL,
                                    android.net.Uri.parse("tel:${android.net.Uri.encode(recording.phoneNumber)}")
                                ).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
                                context.startActivity(dialIntent)
                            }
                        )
                    }
                    PlayerActionButton(
                        icon = Icons.Outlined.Delete,
                        label = rtr("Delete"),
                        tint = MaterialTheme.colorScheme.error,
                        badgeContainerColor = MaterialTheme.colorScheme.errorContainer,
                        badgeContentColor = MaterialTheme.colorScheme.onErrorContainer,
                        onClick = { showDeleteConfirm = true }
                    )
                }
            }

            // ── 4. Timestamped Bookmarks Card ─────────────────────────────────
            AnimatedVisibility(
                visible = bookmarks.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = recorderScaledShape(appRoundness, 24f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpressiveIconBadge(
                                icon = Icons.Rounded.Bookmark,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                size = 32.dp,
                                iconSize = 17.dp,
                                cornerDp = 10f
                            )
                            Text(
                                text = rtr("Bookmarks"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bookmarks.forEach { bookmark ->
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = { vm.seekTo(bookmark.positionMs) },
                                    interactionSource = chipInteraction,
                                    modifier = Modifier.bouncyPressScale(chipInteraction, 0.90f),
                                    shape = recorderScaledShape(appRoundness, 14f),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = formatMs(bookmark.positionMs),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove bookmark",
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.75f),
                                            modifier = Modifier
                                                .size(15.dp)
                                                .clickable { vm.removeBookmark(bookmark) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── 5. Notes Card (Scalloped Expressive Shape + Edit/View Mode) ─
            var isEditingNote by remember(recording.uri) { mutableStateOf(false) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                shape = scallopedEdgeCardShape(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExpressiveIconBadge(
                                icon = Icons.Rounded.Notes,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                size = 32.dp,
                                iconSize = 17.dp,
                                cornerDp = 10f
                            )
                            Text(
                                text = rtr("Notes"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (highlightQuery.isNotBlank() && note.lowercase().contains(highlightQuery.lowercase())) {
                                Surface(
                                    shape = recorderScaledShape(appRoundness, 6f),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = rtr("match"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedVisibility(
                                visible = isEditingNote,
                                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                                exit = fadeOut() + scaleOut(targetScale = 0.85f)
                            ) {
                                val stampInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    onClick = {
                                        val stamp = "[${formatMs(position)}] "
                                        val separator = if (note.isBlank() || note.endsWith("\n") || note.endsWith(" ")) "" else "\n"
                                        val updated = "$note$separator$stamp"
                                        vm.updateNote(updated)
                                        homeVm.updateNote(recording.uri, updated)
                                    },
                                    interactionSource = stampInteraction,
                                    modifier = Modifier.bouncyPressScale(stampInteraction, 0.90f),
                                    shape = recorderScaledShape(appRoundness, 12f),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "+ ${formatMs(position)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }

                            val editInteraction = remember { MutableInteractionSource() }
                            Surface(
                                onClick = { isEditingNote = !isEditingNote },
                                interactionSource = editInteraction,
                                modifier = Modifier.bouncyPressScale(editInteraction, 0.90f),
                                shape = recorderScaledShape(appRoundness, 12f),
                                color = if (isEditingNote) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isEditingNote) Icons.Rounded.Check else Icons.Rounded.Edit,
                                        contentDescription = if (isEditingNote) "Done" else "Edit",
                                        tint = if (isEditingNote) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = rtr(if (isEditingNote) "Done" else "Edit"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isEditingNote) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (isEditingNote) {
                        OutlinedTextField(
                            value = note,
                            onValueChange = {
                                vm.updateNote(it)
                                homeVm.updateNote(recording.uri, it)
                            },
                            placeholder = {
                                Text(
                                    rtr("Add notes about this call…"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp),
                            shape = recorderScaledShape(appRoundness, 18f),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (note.isBlank()) Modifier.clickable { isEditingNote = true } else Modifier
                                ),
                            shape = recorderScaledShape(appRoundness, 18f),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            if (note.isBlank()) {
                                Text(
                                    text = rtr("No notes yet. Tap Edit to add notes…"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                val primary = MaterialTheme.colorScheme.primary
                                val onSurface = MaterialTheme.colorScheme.onSurface
                                val linkBg = MaterialTheme.colorScheme.primaryContainer
                                val linkFg = MaterialTheme.colorScheme.onPrimaryContainer
                                val interactiveNote = remember(note, highlightQuery, primary, onSurface, linkBg, linkFg) {
                                    buildClickableNotesText(
                                        text = note,
                                        query = highlightQuery,
                                        textColor = onSurface,
                                        highlightColor = primary,
                                        timestampBg = linkBg,
                                        timestampFg = linkFg,
                                        onTimestampClick = { ms -> vm.seekTo(ms) }
                                    )
                                }
                                Text(
                                    text = interactiveNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }

                    if (isEditingNote && highlightQuery.isNotBlank() && note.isNotBlank()) {
                        val primary = MaterialTheme.colorScheme.primary
                        val onSurface = MaterialTheme.colorScheme.onSurface
                        val highlighted = remember(note, highlightQuery) {
                            buildHighlightedText(note, highlightQuery, primary, onSurface)
                        }
                        if (highlighted != null) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Text(
                                text = rtr("Preview with highlights:"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(text = highlighted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (!isImeVisible) {
                Spacer(Modifier.navigationBarsPadding())
                Spacer(Modifier.height(120.dp))
            } else {
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            shape = recorderScaledShape(appRoundness, 28f),
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(rtr("Delete Recording?")) },
            text = { Text("This will permanently delete the recording of ${recording.contactName ?: recording.phoneNumber}. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        homeVm.deleteRecording(context, recording)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(rtr("Delete")) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text(rtr("Cancel")) }
            }
        )
    }
}

@Composable
private fun SpeakerActivityStrip(
    isPlaying: Boolean,
    channelCount: Int,
    leftLevel: Float,
    rightLevel: Float,
    channelFocus: ChannelFocusMode,
    isConferenceCall: Boolean,
    appRoundness: Float
) {
    val smoothL by animateFloatAsState(
        targetValue = if (isPlaying) leftLevel else 0f,
        animationSpec = tween(90),
        label = "smoothL"
    )
    val smoothR by animateFloatAsState(
        targetValue = if (isPlaying) rightLevel else 0f,
        animationSpec = tween(90),
        label = "smoothR"
    )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = recorderScaledShape(appRoundness, 16f),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.55f)
    ) {
        if (channelCount >= 2) {
            val lActive = isPlaying && smoothL > 0.08f && channelFocus != ChannelFocusMode.RIGHT
            val rActive = isPlaying && smoothR > 0.08f && channelFocus != ChannelFocusMode.LEFT
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeakerMeterBar(
                    label = if (isConferenceCall) "Ch 1 (Remote)" else "Person 1 (L)",
                    level = if (channelFocus == ChannelFocusMode.RIGHT) 0f else smoothL,
                    isActive = lActive,
                    modifier = Modifier.weight(1f)
                )
                SpeakerMeterBar(
                    label = if (isConferenceCall) "Ch 2 (Local)" else "Person 2 (R)",
                    level = if (channelFocus == ChannelFocusMode.LEFT) 0f else smoothR,
                    isActive = rActive,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val active = isPlaying && smoothL > 0.08f
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = rtr(
                        when {
                            isConferenceCall && active -> "Conference Audio • Speaking"
                            isConferenceCall -> "Mixed Conference Audio (Mono)"
                            active -> "Voice Active"
                            else -> "Mono Audio"
                        }
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(smoothL.coerceIn(0.04f, 1f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeakerMeterBar(
    label: String,
    level: Float,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(level.coerceIn(0.04f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun MetadataChip(
    icon: ImageVector,
    label: String
) {
    val appRoundness = rememberRecorderAppRoundness()
    Surface(
        shape = recorderScaledShape(appRoundness, 10f),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PlayerFeatureChip(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val appRoundness = rememberRecorderAppRoundness()
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
        animationSpec = tween(200),
        label = "chipBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(200),
        label = "chipFg"
    )
    val chipRadius by animateDpAsState(
        targetValue = if (selected) 18.dp else 13.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "chipRadius"
    )
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier.bouncyPressScale(interactionSource, 0.90f),
        shape = RoundedCornerShape(chipRadius),
        color = containerColor
    ) {
        Row(
            modifier = Modifier
                .animateContentSize(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(15.dp))
            AnimatedContent(
                targetState = label,
                transitionSpec = { fadeIn(tween(150)).togetherWith(fadeOut(tween(100))) },
                label = "chipLabel"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
private fun PlayerActionButton(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    badgeContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    badgeContentColor: Color = tint,
    onClick: () -> Unit
) {
    val appRoundness = rememberRecorderAppRoundness()
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier.bouncyPressScale(interactionSource, 0.88f),
        shape = recorderScaledShape(appRoundness, 16f),
        color = Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            ExpressiveIconBadge(
                icon = icon,
                containerColor = badgeContainerColor,
                contentColor = badgeContentColor,
                size = 40.dp,
                iconSize = 20.dp,
                cornerDp = 13f
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = tint,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private val TIMESTAMP_REGEX = Regex("""\[?(\d{1,2}):(\d{2})(?::(\d{2}))?]?""")

private fun parseTimestampMs(match: MatchResult): Long {
    val g1 = match.groupValues[1].toLongOrNull() ?: 0L
    val g2 = match.groupValues[2].toLongOrNull() ?: 0L
    val g3 = match.groupValues[3].toLongOrNull()
    return if (g3 != null) {
        ((g1 * 3600L) + (g2 * 60L) + g3) * 1000L
    } else {
        ((g1 * 60L) + g2) * 1000L
    }
}

private fun buildClickableNotesText(
    text: String,
    query: String,
    textColor: Color,
    highlightColor: Color,
    timestampBg: Color,
    timestampFg: Color,
    onTimestampClick: (Long) -> Unit
): androidx.compose.ui.text.AnnotatedString {
    val matches = TIMESTAMP_REGEX.findAll(text).toList()
    val lowerQuery = query.trim().lowercase()

    fun androidx.compose.ui.text.AnnotatedString.Builder.appendWithQueryHighlight(segment: String) {
        if (lowerQuery.isBlank()) {
            withStyle(SpanStyle(color = textColor)) { append(segment) }
            return
        }
        val lowerSeg = segment.lowercase()
        var start = 0
        while (true) {
            val idx = lowerSeg.indexOf(lowerQuery, start)
            if (idx == -1) {
                withStyle(SpanStyle(color = textColor)) { append(segment.substring(start)) }
                break
            }
            if (idx > start) {
                withStyle(SpanStyle(color = textColor)) { append(segment.substring(start, idx)) }
            }
            withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold, background = highlightColor.copy(alpha = 0.18f))) {
                append(segment.substring(idx, idx + lowerQuery.length))
            }
            start = idx + lowerQuery.length
        }
    }

    return buildAnnotatedString {
        var cursor = 0
        matches.forEach { m ->
            if (m.range.first > cursor) {
                appendWithQueryHighlight(text.substring(cursor, m.range.first))
            }
            val ms = parseTimestampMs(m)
            val link = LinkAnnotation.Clickable(
                tag = "ts_$ms",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = timestampFg,
                        background = timestampBg,
                        fontWeight = FontWeight.Bold
                    )
                ),
                linkInteractionListener = { onTimestampClick(ms) }
            )
            withLink(link) {
                append(" ${m.value.trim('[', ']')} ")
            }
            cursor = m.range.last + 1
        }
        if (cursor < text.length) {
            appendWithQueryHighlight(text.substring(cursor))
        }
    }
}

private fun buildHighlightedText(
    text: String,
    query: String,
    highlightColor: Color,
    textColor: Color
): androidx.compose.ui.text.AnnotatedString? {
    if (query.isBlank()) return null
    val lowerText = text.lowercase()
    val lowerQuery = query.lowercase()
    if (!lowerText.contains(lowerQuery)) return null
    return buildAnnotatedString {
        var start = 0
        while (true) {
            val idx = lowerText.indexOf(lowerQuery, start)
            if (idx == -1) {
                withStyle(SpanStyle(color = textColor)) { append(text.substring(start)) }
                break
            }
            withStyle(SpanStyle(color = textColor)) { append(text.substring(start, idx)) }
            withStyle(SpanStyle(color = highlightColor, fontWeight = FontWeight.Bold, background = highlightColor.copy(alpha = 0.18f))) {
                append(text.substring(idx, idx + query.length))
            }
            start = idx + query.length
        }
    }
}

private fun formatMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val mins = TimeUnit.MILLISECONDS.toMinutes(ms)
    val secs = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
    return "%d:%02d".format(mins, secs)
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "${bytes}B"
    bytes < 1024 * 1024 -> "${bytes / 1024}KB"
    else -> "${"%.1f".format(bytes / (1024.0 * 1024.0))}MB"
}
