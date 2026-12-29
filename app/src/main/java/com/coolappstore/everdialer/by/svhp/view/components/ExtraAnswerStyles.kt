package com.coolappstore.everdialer.by.svhp.view.components

import android.content.res.Configuration
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
private fun ExtraQuickPillsRow(
    onMessage: () -> Unit,
    onMute: () -> Unit,
    showMuteButton: Boolean,
    labelColor: Color,
    bgColor: Color
) {
    val pillShape = rivoScaledPillShape()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onMessage,
            shape = pillShape,
            color = bgColor,
            modifier = Modifier.height(45.dp).width(if (showMuteButton) 130.dp else 140.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.ChatBubble, null, tint = labelColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr("Message"), color = labelColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
        if (showMuteButton) {
            Spacer(Modifier.width(12.dp))
            Surface(
                onClick = onMute,
                shape = pillShape,
                color = bgColor,
                modifier = Modifier.height(45.dp).width(110.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.VolumeOff, null, tint = labelColor, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Mute"), color = labelColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun answerColumnModifier(isLandscape: Boolean): Modifier =
    Modifier.fillMaxWidth().padding(bottom = if (isLandscape) 8.dp else 90.dp)

/** Style 3: iOS style — slide the green handle across the track to answer; decline button below. */
@Composable
fun IosSlideToAnswer(
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onMessage: () -> Unit = {},
    onMute: () -> Unit = {},
    showMuteButton: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f),
    bgColor: Color = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f),
    isPocketBlocked: () -> Boolean = { false }
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val answerBtnColor = Color(0xFF34C759)
    val declineBtnColor = Color(0xFFFF3B30)
    val trackWidth = 300.dp
    val handleSize = 62.dp
    val maxOffsetPx = with(density) { (trackWidth - handleSize - 12.dp).toPx() }
    val offsetX = remember { Animatable(0f) }
    var answered by remember { mutableStateOf(false) }

    Column(
        modifier = answerColumnModifier(isLandscape),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ExtraQuickPillsRow(onMessage, onMute, showMuteButton, labelColor, bgColor)
        Spacer(Modifier.height(if (isLandscape) 12.dp else 20.dp))

        // Track is physical (slide toward the end), keep it LTR in RTL locales.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .width(trackWidth)
                    .height(74.dp)
                    .clip(rivoScaledPillShape())
                    .background(bgColor),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 84.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        tr("Slide to answer"),
                        color = labelColor,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(Icons.Default.KeyboardArrowRight, null, tint = labelColor, modifier = Modifier.size(20.dp))
                }
                Surface(
                    shape = CircleShape,
                    color = answerBtnColor,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .padding(start = 6.dp)
                        .absoluteOffset { IntOffset(offsetX.value.roundToInt(), 0) }
                        .size(handleSize)
                        .pointerInput(maxOffsetPx) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (!answered) {
                                        if (offsetX.value > maxOffsetPx * 0.72f && !isPocketBlocked()) {
                                            answered = true
                                            scope.launch { offsetX.animateTo(maxOffsetPx, spring(stiffness = Spring.StiffnessMedium)) }
                                            onAnswer()
                                        } else {
                                            scope.launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                                        }
                                    }
                                },
                                onDragCancel = {
                                    if (!answered) scope.launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                if (!answered) {
                                    scope.launch {
                                        offsetX.snapTo((offsetX.value + dragAmount).coerceIn(0f, maxOffsetPx))
                                    }
                                }
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Call, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(if (isLandscape) 12.dp else 20.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                onClick = { if (!isPocketBlocked()) onDecline() },
                shape = CircleShape,
                color = declineBtnColor,
                shadowElevation = 6.dp,
                modifier = Modifier.size(62.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(tr("Decline"), color = labelColor, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Style 4: Direct buttons — big circular tap targets, no swipe. */
@Composable
fun DirectButtonsAnswer(
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onMessage: () -> Unit = {},
    onMute: () -> Unit = {},
    showMuteButton: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f),
    bgColor: Color = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f),
    isPocketBlocked: () -> Boolean = { false }
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val answerBtnColor = Color(0xFF34C759)
    val declineBtnColor = Color(0xFFFF3B30)
    Column(
        modifier = answerColumnModifier(isLandscape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isLandscape) 12.dp else 24.dp)
    ) {
        ExtraQuickPillsRow(onMessage, onMute, showMuteButton, labelColor, bgColor)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            @Composable
            fun BigButton(isAnswer: Boolean) {
                val color = if (isAnswer) answerBtnColor else declineBtnColor
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        onClick = { if (!isPocketBlocked()) if (isAnswer) onAnswer() else onDecline() },
                        shape = CircleShape,
                        color = color,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(78.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isAnswer) Icons.Default.Call else Icons.Default.CallEnd,
                                null, tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr(if (isAnswer) "Answer" else "Decline"),
                        color = labelColor,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            BigButton(isAnswer = false)
            BigButton(isAnswer = true)
        }
    }
}

/** Style 5: Diagonal swipe — drag the puck up-right to answer, down-left to decline. */
@Composable
fun DiagonalSwipeToAnswer(
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onMessage: () -> Unit = {},
    onMute: () -> Unit = {},
    showMuteButton: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f),
    bgColor: Color = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f),
    isPocketBlocked: () -> Boolean = { false },
    isDark: Boolean = isSystemInDarkTheme(),
    handleColor: Color? = null
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val resolvedHandleColor = handleColor ?: (if (isDark) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surface)
    val answerBtnColor = Color(0xFF34C759)
    val declineBtnColor = Color(0xFFFF3B30)
    val maxRadiusPx = with(density) { (if (isLandscape) 64.dp else 84.dp).toPx() }
    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var decided by remember { mutableStateOf(false) }

    fun reset() {
        scope.launch { offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
        scope.launch { offsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow)) }
    }

    Column(
        modifier = answerColumnModifier(isLandscape),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ExtraQuickPillsRow(onMessage, onMute, showMuteButton, labelColor, bgColor)
        Spacer(Modifier.height(if (isLandscape) 12.dp else 20.dp))

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier.size(if (isLandscape) 190.dp else 230.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (isLandscape) 170.dp else 205.dp)
                        .clip(CircleShape)
                        .background(bgColor.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(52.dp)
                        .clip(CircleShape).background(answerBtnColor.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.Call, null, tint = answerBtnColor, modifier = Modifier.size(26.dp)) }
                Box(
                    modifier = Modifier.align(Alignment.BottomStart).padding(6.dp).size(52.dp)
                        .clip(CircleShape).background(declineBtnColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Default.CallEnd, null, tint = declineBtnColor, modifier = Modifier.size(26.dp)) }

                Surface(
                    shape = CircleShape,
                    color = resolvedHandleColor,
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .absoluteOffset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                        .size(72.dp)
                        .pointerInput(maxRadiusPx) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (!decided) {
                                        val x = offsetX.value
                                        val y = offsetY.value
                                        val towardAnswer = x > maxRadiusPx * 0.45f && y < -maxRadiusPx * 0.45f
                                        val towardDecline = x < -maxRadiusPx * 0.45f && y > maxRadiusPx * 0.45f
                                        when {
                                            towardAnswer && !isPocketBlocked() -> {
                                                decided = true
                                                onAnswer()
                                            }
                                            towardDecline && !isPocketBlocked() -> {
                                                decided = true
                                                onDecline()
                                            }
                                            else -> reset()
                                        }
                                    }
                                },
                                onDragCancel = { if (!decided) reset() }
                            ) { change, dragAmount ->
                                change.consume()
                                if (!decided) {
                                    val nx = offsetX.value + dragAmount.x
                                    val ny = offsetY.value + dragAmount.y
                                    val dist = sqrt(nx * nx + ny * ny)
                                    val scale = if (dist > maxRadiusPx) maxRadiusPx / dist else 1f
                                    scope.launch {
                                        offsetX.snapTo(nx * scale)
                                        offsetY.snapTo(ny * scale)
                                    }
                                }
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Call, null, tint = answerBtnColor, modifier = Modifier.size(34.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(if (isLandscape) 12.dp else 20.dp))
        Text(
            tr("Swipe diagonally to answer or decline"),
            color = labelColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Style 6: Direct named buttons — pill tap buttons labeled "Decline" and "Answer" inside the buttons. */
@Composable
fun DirectNamedButtonsAnswer(
    onAnswer: () -> Unit,
    onDecline: () -> Unit,
    onMessage: () -> Unit = {},
    onMute: () -> Unit = {},
    showMuteButton: Boolean = false,
    labelColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f),
    bgColor: Color = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.55f),
    isPocketBlocked: () -> Boolean = { false }
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val answerBtnColor = Color(0xFF34C759)
    val declineBtnColor = Color(0xFFFF3B30)
    val pillShape = rivoScaledPillShape()
    Column(
        modifier = answerColumnModifier(isLandscape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (isLandscape) 12.dp else 24.dp)
    ) {
        ExtraQuickPillsRow(onMessage, onMute, showMuteButton, labelColor, bgColor)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { if (!isPocketBlocked()) onDecline() },
                shape = pillShape,
                color = declineBtnColor,
                shadowElevation = 8.dp,
                modifier = Modifier.weight(1f).height(64.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.CallEnd, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr("Decline"),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { if (!isPocketBlocked()) onAnswer() },
                shape = pillShape,
                color = answerBtnColor,
                shadowElevation = 8.dp,
                modifier = Modifier.weight(1f).height(64.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Call, null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        tr("Answer"),
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
