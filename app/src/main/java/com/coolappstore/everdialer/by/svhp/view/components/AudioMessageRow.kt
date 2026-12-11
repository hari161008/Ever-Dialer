package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius

data class AudioRowAction(
    val label: String,
    val icon: ImageVector,
    val isDestructive: Boolean = false,
    val onClick: () -> Unit
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioMessageRow(
    title: String,
    subtitle: String,
    avatarName: String,
    photoUri: String?,
    avatarIcon: ImageVector?,
    emphasized: Boolean,
    canPlay: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    positionMs: () -> Int,
    durationMs: Int,
    isSpeakerOn: Boolean,
    onToggle: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleSpeaker: () -> Unit,
    actions: List<AudioRowAction>,
    subtitleEnd: (@Composable () -> Unit)? = null,
    isLoading: Boolean = false,
    selected: Boolean = false,
    selectionMode: Boolean = false,
    onToggleSelection: (() -> Unit)? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    val rowRadius = (LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (20f / 28f)).dp

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(rowRadius))
            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent)
            .then(
                if (onToggleSelection != null) {
                    Modifier.combinedClickable(
                        onClick = {
                            if (selectionMode) onToggleSelection()
                            else if (canPlay) onToggle()
                        },
                        onLongClick = onToggleSelection
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = stringResource(R.string.voicemail_selected_item),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            } else {
                RivoAvatar(
                    name = avatarName,
                    photoUri = photoUri,
                    icon = avatarIcon,
                    size = 48.dp
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = subtitle,
                        modifier = Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitleEnd != null) {
                        Spacer(Modifier.width(6.dp))
                        subtitleEnd()
                    }
                }
            }

            if (isLoading && !selectionMode) {
                val loadingDescription = stringResource(R.string.voicemail_audio_downloading)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .semantics { contentDescription = loadingDescription },
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp
                    )
                }
            } else if (canPlay && !selectionMode) {
                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (isPlaying) R.string.playback_pause else R.string.playback_play
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (!selectionMode && actions.isNotEmpty()) {
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            Icons.Default.MoreVert,
                            contentDescription = stringResource(R.string.playback_more_options)
                        )
                    }
                    RivoDropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        actions.forEach { action ->
                            RivoDropdownMenuItem(
                                text = action.label,
                                icon = action.icon,
                                isDestructive = action.isDestructive,
                                onClick = {
                                    showMenu = false
                                    action.onClick()
                                }
                            )
                        }
                    }
                }
            }
        }

        if (isCurrent && durationMs > 0 && !selectionMode) {
            PlaybackBar(
                positionMs = positionMs,
                durationMs = durationMs,
                isSpeakerOn = isSpeakerOn,
                onSeek = onSeek,
                onToggleSpeaker = onToggleSpeaker
            )
        }
    }
}

@Composable
private fun PlaybackBar(
    positionMs: () -> Int,
    durationMs: Int,
    isSpeakerOn: Boolean,
    onSeek: (Int) -> Unit,
    onToggleSpeaker: () -> Unit
) {
    var scrubPositionMs by remember { mutableStateOf<Float?>(null) }
    val shownPositionMs = scrubPositionMs?.toInt() ?: positionMs().coerceIn(0, durationMs)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Text(
            text = formatPlaybackTime(shownPositionMs),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Slider(
            value = shownPositionMs.toFloat(),
            onValueChange = { scrubPositionMs = it },
            onValueChangeFinished = {
                scrubPositionMs?.let { onSeek(it.toInt()) }
                scrubPositionMs = null
            },
            valueRange = 0f..durationMs.toFloat(),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
        )
        Text(
            text = formatPlaybackTime(durationMs),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(onClick = onToggleSpeaker) {
            Icon(
                imageVector = if (isSpeakerOn) {
                    Icons.AutoMirrored.Filled.VolumeUp
                } else {
                    Icons.Default.Phone
                },
                contentDescription = stringResource(
                    if (isSpeakerOn) R.string.playback_route_speaker
                    else R.string.playback_route_earpiece
                ),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun formatPlaybackTime(millis: Int): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}
