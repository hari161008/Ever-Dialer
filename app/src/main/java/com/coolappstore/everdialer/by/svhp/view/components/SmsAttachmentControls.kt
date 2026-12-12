package com.coolappstore.everdialer.by.svhp.view.components

import android.content.Context
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.util.Locale

private data class AttachOptionSpec(
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

/**
 * Emoji-picker-styled attachment tray displaying horizontal options for Pictures, Videos,
 * Audio, Files, Voice message, and optional Schedule message, styled to match
 * Settings -> Appearance icon shapes, sizes, and solid/dynamic icon colors.
 */
@Composable
fun SmsAttachmentPanel(
    onPickPictures: () -> Unit,
    onPickVideos: () -> Unit,
    onPickAudio: () -> Unit,
    onPickFiles: () -> Unit,
    onStartVoiceMessage: () -> Unit,
    onScheduleMessage: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    heightOverride: Dp = 136.dp
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val solidIcons = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val solidIconsDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val solidStyle = remember(settingsVer, isDark) { prefs.getSolidIconsStyle(isDark) }
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val cornerRadius = (LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (24f / 28f)).dp
    val panelShape = RoundedCornerShape(cornerRadius)

    val options = buildList {
        add(AttachOptionSpec("Pictures", Icons.Outlined.Image, Color(0xFF4CAF50), onPickPictures))
        add(AttachOptionSpec("Videos", Icons.Outlined.Videocam, Color(0xFF2196F3), onPickVideos))
        add(AttachOptionSpec("Audio", Icons.Outlined.AudioFile, Color(0xFFFF9800), onPickAudio))
        add(AttachOptionSpec("Files", Icons.AutoMirrored.Outlined.InsertDriveFile, Color(0xFF9C27B0), onPickFiles))
        add(AttachOptionSpec("Voice", Icons.Default.Mic, Color(0xFFE91E63), onStartVoiceMessage))
        if (onScheduleMessage != null) {
            add(AttachOptionSpec("Schedule", Icons.Default.Schedule, Color(0xFF00ACC1), onScheduleMessage))
        }
    }

    val badgeSize = (44.dp * iconBgShapeScale).coerceIn(34.dp, 54.dp)
    val iconSize = (22.dp * iconSizeScale).coerceIn(16.dp, 30.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(heightOverride),
        shape = panelShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEach { option ->
                val adjustedTint = adjustIconColorForTheme(option.tint, isDark)
                val (iconBgColor, iconContentColor) = when {
                    solidIcons -> {
                        if (solidIconsDynamic) {
                            if (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) {
                                val bg = MaterialTheme.colorScheme.primary
                                val isBgBright = ColorUtils.calculateLuminance(bg.toArgb()) > 0.45
                                bg to (if (isBgBright) Color(0xFF1C1B1F) else MaterialTheme.colorScheme.onPrimary)
                            } else {
                                val bg = if (isSaturatedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                                val fg = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                                bg to fg
                            }
                        } else {
                            val isBright = ColorUtils.calculateLuminance(adjustedTint.toArgb()) > 0.45
                            adjustedTint to (if (isBright) Color(0xFF1C1B1F) else Color.White)
                        }
                    }
                    else -> {
                        val bgAlpha = if (isDark) 0.28f else 0.18f
                        adjustedTint.copy(alpha = bgAlpha) to adjustedTint
                    }
                }

                val badgeShapeKey = remember(iconShape, option.label) {
                    IconShapeRegistry.resolveShapeKey(iconShape, option.label)
                }
                val badgeShape = remember(badgeShapeKey) {
                    IconShapeRegistry.resolveShape(badgeShapeKey, CircleShape, 0.dp)
                }
                val shouldAnimateBadge = iconAnimate && IconShapeRegistry.isExpressive(badgeShapeKey)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = option.onClick)
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Surface(
                        shape = badgeShape,
                        color = iconBgColor,
                        modifier = Modifier
                            .size(badgeSize)
                            .then(
                                if (shouldAnimateBadge) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() }
                                else Modifier
                            )
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(
                                    if (shouldAnimateBadge) Modifier.graphicsLayer {
                                        rotationZ = -rotationAngleProvider()
                                        scaleX = 1.18f
                                        scaleY = 1.18f
                                    } else Modifier
                                )
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = tr(option.label),
                                tint = iconContentColor,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }
                    Text(
                        text = tr(option.label),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

/**
 * Pill-style real-time voice message recorder displayed above the text composer.
 */
@Composable
fun VoiceRecorderPill(
    durationMs: Long,
    isPaused: Boolean,
    amplitudes: List<Float>,
    onDelete: () -> Unit,
    onTogglePause: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    val timeText = String.format(Locale.getDefault(), "%d:%02d", mins, secs)

    val pulseTransition = rememberInfiniteTransition(label = "voicePulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voiceDotAlpha"
    )
    val dotColor by animateColorAsState(
        targetValue = if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.error.copy(alpha = pulseAlpha),
        animationSpec = tween(250),
        label = "voiceDotColor"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Delete button
            FilledTonalIconButton(
                onClick = onDelete,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = tr("Delete voice message"),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Live indicator + timer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Real-time amplitude waveform
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.5.dp, Alignment.End)
            ) {
                val barCount = 22
                val padded = if (amplitudes.size >= barCount) {
                    amplitudes.takeLast(barCount)
                } else {
                    List(barCount - amplitudes.size) { 0.14f } + amplitudes
                }
                padded.forEach { level ->
                    val animatedHeightFrac by animateFloatAsState(
                        targetValue = level.coerceIn(0.14f, 1f),
                        animationSpec = tween(durationMillis = 90),
                        label = "waveBar"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(animatedHeightFrac)
                            .clip(CircleShape)
                            .background(
                                if (isPaused) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                            )
                    )
                }
            }

            // Pause / Resume button
            FilledTonalIconButton(
                onClick = onTogglePause,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = tr(if (isPaused) "Resume recording" else "Pause recording"),
                    modifier = Modifier.size(21.dp)
                )
            }

            // Send voice message button
            FilledIconButton(
                onClick = onSend,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.size(42.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = tr("Send voice message"),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Shared single-active-track audio/voice player controller for chat bubbles.
 * Ensures only one voice bubble plays at a time and supports seeking and speed cycling
 * (1x -> 1.5x -> 2x -> 4x -> 1/2x -> 1x).
 */
object ChatVoicePlayer {
    private val speedCycle = listOf(1f, 1.5f, 2f, 4f, 0.5f)

    var activeUri by mutableStateOf<String?>(null)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableIntStateOf(0)
        private set
    var durationMs by mutableIntStateOf(0)
        private set
    var playbackSpeed by mutableFloatStateOf(1f)
        private set
    val perUriSpeed = mutableStateMapOf<String, Float>()
    val cachedDurations = mutableStateMapOf<String, Int>()

    private var player: MediaPlayer? = null

    fun speedFor(uriStr: String): Float = perUriSpeed[uriStr] ?: 1f

    fun speedLabel(speed: Float): String = when {
        speed == 0.5f -> "1/2x"
        speed == 1f -> "1x"
        speed == 1.5f -> "1.5x"
        speed == 2f -> "2x"
        speed == 4f -> "4x"
        else -> "${speed}x"
    }

    fun togglePlayPause(context: Context, uriStr: String) {
        val targetSpeed = speedFor(uriStr)
        if (activeUri == uriStr && player != null) {
            val mp = player!!
            if (isPlaying) {
                runCatching { mp.pause() }
                isPlaying = false
            } else {
                playbackSpeed = targetSpeed
                applySpeed(mp, targetSpeed)
                runCatching { mp.start() }
                isPlaying = true
            }
            return
        }

        stop()
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return
        val mp = MediaPlayer()
        try {
            mp.setDataSource(context, uri)
            mp.prepare()
            val dur = mp.duration.coerceAtLeast(0)
            cachedDurations[uriStr] = dur
            durationMs = dur
            positionMs = 0
            activeUri = uriStr
            playbackSpeed = targetSpeed
            applySpeed(mp, targetSpeed)
            mp.setOnCompletionListener {
                isPlaying = false
                positionMs = 0
                runCatching { mp.seekTo(0) }
            }
            mp.start()
            player = mp
            isPlaying = true
        } catch (_: Throwable) {
            runCatching { mp.release() }
            stop()
        }
    }

    fun seekTo(uriStr: String, targetMs: Int) {
        if (activeUri == uriStr && player != null) {
            val clamped = targetMs.coerceIn(0, durationMs.coerceAtLeast(0))
            runCatching { player?.seekTo(clamped) }
            positionMs = clamped
        }
    }

    fun cycleSpeed(uriStr: String) {
        val current = speedFor(uriStr)
        val currentIdx = speedCycle.indexOfFirst { it == current }.let { if (it < 0) 0 else it }
        val nextSpeed = speedCycle[(currentIdx + 1) % speedCycle.size]
        perUriSpeed[uriStr] = nextSpeed
        if (activeUri == uriStr && player != null) {
            playbackSpeed = nextSpeed
            if (isPlaying) {
                applySpeed(player!!, nextSpeed)
            }
        }
    }

    fun refreshProgress() {
        val mp = player
        if (mp != null && isPlaying) {
            positionMs = runCatching { mp.currentPosition }.getOrDefault(positionMs)
        }
    }

    fun stop() {
        val mp = player
        player = null
        if (mp != null) {
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        activeUri = null
        isPlaying = false
        positionMs = 0
        durationMs = 0
    }

    fun evictUri(uriStr: String) {
        if (activeUri == uriStr) {
            stop()
        }
        cachedDurations.remove(uriStr)
        perUriSpeed.remove(uriStr)
    }

    private fun applySpeed(mp: MediaPlayer, speed: Float) {
        runCatching {
            val params = mp.playbackParams
            params.speed = speed
            mp.playbackParams = params
        }
    }

    suspend fun probeDuration(context: Context, uriStr: String): Int {
        cachedDurations[uriStr]?.let { return it }
        val probed = withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, Uri.parse(uriStr))
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull() ?: 0
            } catch (_: Throwable) {
                0
            } finally {
                runCatching { retriever.release() }
            }
        }
        if (probed > 0) {
            cachedDurations[uriStr] = probed
        }
        return probed
    }
}

/**
 * Inline audio/voice message player inside a chat bubble: Play/Pause button, seek Slider,
 * duration readout, and speed cycle button (1x -> 1.5x -> 2x -> 4x -> 1/2x -> 1x).
 */
@Composable
fun ChatVoiceMessagePlayer(
    uriStr: String,
    textColor: Color,
    accentColor: Color,
    isSelectionMode: Boolean,
    onSelectionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isCurrent = ChatVoicePlayer.activeUri == uriStr
    val isPlaying = isCurrent && ChatVoicePlayer.isPlaying

    LaunchedEffect(uriStr) {
        ChatVoicePlayer.probeDuration(context, uriStr)
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            ChatVoicePlayer.refreshProgress()
            delay(80)
        }
    }

    val totalMs = if (isCurrent && ChatVoicePlayer.durationMs > 0) {
        ChatVoicePlayer.durationMs
    } else {
        ChatVoicePlayer.cachedDurations[uriStr] ?: 0
    }
    var scrubMs by remember(uriStr) { mutableStateOf<Float?>(null) }
    val currentMs = scrubMs?.toInt() ?: if (isCurrent) ChatVoicePlayer.positionMs else 0
    val shownSpeed = ChatVoicePlayer.speedFor(uriStr)

    val sliderMax = totalMs.coerceAtLeast(1).toFloat()
    val sliderVal = currentMs.coerceIn(0, totalMs.coerceAtLeast(1)).toFloat()

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = textColor.copy(alpha = 0.08f),
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = isSelectionMode) { onSelectionClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Play / Pause button
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.2f),
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (isSelectionMode) onSelectionClick()
                        else ChatVoicePlayer.togglePlayPause(context, uriStr)
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = tr(if (isPlaying) "Pause" else "Play"),
                        tint = textColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Seek Slider + elapsed/total time
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Slider(
                    value = sliderVal,
                    onValueChange = { if (!isSelectionMode) scrubMs = it },
                    onValueChangeFinished = {
                        if (!isSelectionMode) {
                            val target = scrubMs?.toInt() ?: 0
                            if (!isCurrent) {
                                ChatVoicePlayer.togglePlayPause(context, uriStr)
                            }
                            ChatVoicePlayer.seekTo(uriStr, target)
                        }
                        scrubMs = null
                    },
                    valueRange = 0f..sliderMax,
                    colors = SliderDefaults.colors(
                        thumbColor = textColor,
                        activeTrackColor = textColor.copy(alpha = 0.85f),
                        inactiveTrackColor = textColor.copy(alpha = 0.24f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatVoiceMillis(currentMs),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = textColor.copy(alpha = 0.75f)
                    )
                    if (totalMs > 0) {
                        Text(
                            text = formatVoiceMillis(totalMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = textColor.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            // Speed cycle button: 1x -> 1.5x -> 2x -> 4x -> 1/2x -> 1x
            Surface(
                shape = CircleShape,
                color = textColor.copy(alpha = 0.14f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable {
                        if (isSelectionMode) onSelectionClick()
                        else ChatVoicePlayer.cycleSpeed(uriStr)
                    }
            ) {
                Text(
                    text = ChatVoicePlayer.speedLabel(shownSpeed),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = textColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

private fun formatVoiceMillis(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", totalSec / 60, totalSec % 60)
}
