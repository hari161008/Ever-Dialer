package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material.icons.outlined.FormatColorReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun FloatingColorPickerDialog(
    title: String = "Color Picker",
    initialColor: Color,
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    val hsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember(initialColor) { mutableFloatStateOf(hsv[0]) }
    var sat by remember(initialColor) { mutableFloatStateOf(hsv[1].coerceIn(0f, 1f)) }
    var value by remember(initialColor) { mutableFloatStateOf(hsv[2].coerceIn(0f, 1f)) }

    val currentColor = remember(hue, sat, value) {
        val rgb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
        Color(rgb)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(28.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    // Live Color Preview Pill
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .width(80.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(currentColor)
                            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 2D Saturation-Value Panel with Pointer Reticle
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Shade & Brightness"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                sat = (down.position.x / size.width).coerceIn(0f, 1f)
                                value = (1f - down.position.y / size.height).coerceIn(0f, 1f)
                                down.consume()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break
                                    sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                    value = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                                    change.consume()
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // 1. Horizontal gradient: White to pure Hue color
                        val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.White, pureHueColor)
                            )
                        )
                        // 2. Vertical gradient: Transparent to Black
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black)
                            )
                        )

                        // 3. Draw Pointer Reticle
                        val pointerX = (sat * size.width).coerceIn(0f, size.width)
                        val pointerY = ((1f - value) * size.height).coerceIn(0f, size.height)
                        val pointerCenter = Offset(pointerX, pointerY)

                        // Outer ring (black) for contrast
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            radius = 13.dp.toPx(),
                            center = pointerCenter,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        // Inner ring (white)
                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = pointerCenter,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                        // Center dot (current color)
                        drawCircle(
                            color = currentColor,
                            radius = 6.dp.toPx(),
                            center = pointerCenter
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Hue Slider with pointer
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Hue Spectrum"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                hue = (down.position.x / size.width * 360f).coerceIn(0f, 360f)
                                down.consume()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break
                                    hue = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                                    change.consume()
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rainbow = listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red
                        )
                        drawRect(brush = Brush.horizontalGradient(rainbow))

                        // Pointer Thumb on Hue Bar
                        val thumbX = ((hue / 360f) * size.width).coerceIn(12.dp.toPx(), size.width - 12.dp.toPx())
                        val thumbCenter = Offset(thumbX, size.height / 2)

                        drawCircle(
                            color = Color.Black.copy(alpha = 0.5f),
                            radius = 14.dp.toPx(),
                            center = thumbCenter,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 12.dp.toPx(),
                            center = thumbCenter,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        val currentHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                        drawCircle(
                            color = currentHueColor,
                            radius = 8.dp.toPx(),
                            center = thumbCenter
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Hex Code Display
                val hexStr = remember(currentColor) {
                    String.format("#%06X", 0xFFFFFF and currentColor.toArgb())
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Hex Code"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = hexStr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onColorSelected(currentColor) },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Select Color"))
                    }
                }
            }
        }
    }
}

data class MaterialYouSwatchPalette(
    val topPrimary: Color,
    val bottomLeftMid: Color,
    val bottomRightPastel: Color
)

fun computeMaterialYouSwatchTones(base: Color): MaterialYouSwatchPalette {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(base.toArgb(), hsv)
    val hue = hsv[0]
    val sat = hsv[1]
    val valBright = hsv[2]

    if (sat < 0.08f) {
        val top = base
        val mid = if (valBright < 0.5f) lerp(base, Color.White, 0.22f) else lerp(base, Color.Black, 0.14f)
        val soft = if (valBright < 0.5f) lerp(base, Color.White, 0.42f) else lerp(base, Color.Black, 0.28f)
        return MaterialYouSwatchPalette(top, mid, soft)
    }

    val topPrimary = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf(hue, (sat * 1.05f).coerceIn(0.35f, 1f), (valBright * 0.88f).coerceIn(0.28f, 0.90f))
        )
    )
    val bottomLeftMid = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf((hue + 18f) % 360f, (sat * 0.72f).coerceIn(0.22f, 0.82f), (valBright * 1.15f).coerceIn(0.55f, 0.96f))
        )
    )
    val pastelSeed = Color(
        android.graphics.Color.HSVToColor(
            floatArrayOf((hue + 328f) % 360f, (sat * 0.42f).coerceIn(0.14f, 0.48f), 0.95f)
        )
    )
    val bottomRightPastel = lerp(pastelSeed, Color.White, 0.25f)
    return MaterialYouSwatchPalette(topPrimary, bottomLeftMid, bottomRightPastel)
}

/**
 * Horizontal row of 3-tone split Material You circular color swatches with a pinned stationary
 * rainbow-ring eyedropper button on the right.
 */
@Composable
fun MaterialYouColorPaletteRow(
    presets: List<Int>,
    selectedColorInt: Int?,
    isPresetActive: Boolean = selectedColorInt != null && selectedColorInt in presets,
    isCustomSelected: Boolean = selectedColorInt != null && selectedColorInt !in presets,
    onPresetSelected: (Int) -> Unit,
    onPickerClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDefaultOption: Boolean = false,
    isDefaultSelected: Boolean = false,
    onDefaultSelected: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showDefaultOption && onDefaultSelected != null) {
                item {
                    val defContainerRadius by animateDpAsState(
                        targetValue = if (isDefaultSelected) 16.dp else 24.dp,
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        label = "defaultSwatchRadius"
                    )
                    val defRingWidth by animateDpAsState(
                        targetValue = if (isDefaultSelected) 2.5.dp else 1.dp,
                        animationSpec = tween(200),
                        label = "defaultSwatchBorder"
                    )
                    Surface(
                        shape = RoundedCornerShape(defContainerRadius),
                        color = if (isDefaultSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                        border = BorderStroke(
                            width = defRingWidth,
                            color = if (isDefaultSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(defContainerRadius))
                            .clickable { onDefaultSelected() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FormatColorReset,
                                contentDescription = "Default",
                                tint = if (isDefaultSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            items(presets) { cInt ->
                val isSelected = isPresetActive && selectedColorInt == cInt
                val tones = remember(cInt) { computeMaterialYouSwatchTones(Color(cInt)) }
                val containerRadius by animateDpAsState(
                    targetValue = if (isSelected) 16.dp else 24.dp,
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    label = "paletteSwatchRadius"
                )
                val ringWidth by animateDpAsState(
                    targetValue = if (isSelected) 2.5.dp else 0.dp,
                    animationSpec = tween(200),
                    label = "paletteSwatchBorder"
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(containerRadius))
                        .then(
                            if (ringWidth > 0.dp) {
                                Modifier.border(
                                    width = ringWidth,
                                    color = MaterialTheme.colorScheme.primary,
                                    shape = RoundedCornerShape(containerRadius)
                                )
                            } else Modifier
                        )
                        .clickable { onPresetSelected(cInt) }
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    ) {
                        drawArc(
                            color = tones.topPrimary,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = true
                        )
                        drawArc(
                            color = tones.bottomLeftMid,
                            startAngle = 90f,
                            sweepAngle = 90f,
                            useCenter = true
                        )
                        drawArc(
                            color = tones.bottomRightPastel,
                            startAngle = 0f,
                            sweepAngle = 90f,
                            useCenter = true
                        )
                    }
                }
            }
        }
        Spacer(Modifier.width(10.dp))
        Surface(
            shape = CircleShape,
            color = if (isCustomSelected && selectedColorInt != null) {
                Color(selectedColorInt).copy(alpha = 0.22f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHighest
            },
            border = BorderStroke(
                width = if (isCustomSelected) 2.5.dp else 1.dp,
                color = if (isCustomSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onPickerClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 2.5.dp.toPx()
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFFE53935),
                                Color(0xFFFFB300),
                                Color(0xFF43A047),
                                Color(0xFF1E88E5),
                                Color(0xFF8E24AA),
                                Color(0xFFE53935)
                            )
                        ),
                        radius = (size.minDimension / 2f) - strokeW * 1.4f,
                        style = Stroke(width = strokeW)
                    )
                }
                Icon(
                    Icons.Outlined.Colorize,
                    contentDescription = "Pick Custom Color",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
