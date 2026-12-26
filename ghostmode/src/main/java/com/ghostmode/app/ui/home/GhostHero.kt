package com.ghostmode.app.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ghostmode.app.R
import com.ghostmode.app.ui.components.scallopedShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The main switch: layered Material 3 Expressive shapes that rotate, breathe, and morph
 * smoothly between a calm scalloped emblem (idle) and an animated multi-layered burst (active).
 */
@Composable
fun GhostHero(
    isOn: Boolean,
    isBusy: Boolean,
    enabled: Boolean,
    stateDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()

    val transition = rememberInfiniteTransition(label = "hero")
    val breathe by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )
    val floatY by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY"
    )

    val activeAmount by animateFloatAsState(
        targetValue = if (isOn) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "active"
    )

    // Integrate rotation continuously from angular velocity so layers never snap, rewind, or glitch.
    var spinPhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dtSec = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now
            val degPerSec = 5f + 13f * activeAmount
            spinPhase += degPerSec * dtSec
        }
    }
    val pressScale by animateFloatAsState(
        targetValue = when {
            isPressed -> 0.92f
            isBusy -> 0.95f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "pressScale"
    )

    val isLight = scheme.surface.luminance() >= 0.5f

    // Rich expressive palette harmonizing with the screenshot (plum + coral/peach + lavender).
    val plumColor by animateColorAsState(
        targetValue = if (isOn) {
            if (isLight) Color(0xFF8C3B7E) else Color(0xFFD884C8)
        } else {
            if (isLight) Color(0xFFAD5A9B) else Color(0xFF9C4E8C)
        },
        tween(450),
        label = "plumColor"
    )
    val peachColor by animateColorAsState(
        targetValue = if (isOn) {
            if (isLight) Color(0xFFF69A79) else Color(0xFFE88A6B)
        } else {
            if (isLight) Color(0xFFF8B094) else Color(0xFFB36850)
        },
        tween(450),
        label = "peachColor"
    )
    val lavenderColor by animateColorAsState(
        targetValue = if (isOn) {
            if (isLight) Color(0xFFDCCDF9) else Color(0xFF47376B)
        } else {
            if (isLight) Color(0xFFE5DAFA) else Color(0xFF392C56)
        },
        tween(450),
        label = "lavenderColor"
    )
    val coreBg by animateColorAsState(
        targetValue = if (isOn) {
            if (isLight) Color(0xFF6B2D6D) else scheme.primary
        } else {
            if (isLight) Color(0xFFEDE4FC) else Color(0xFF2D2345)
        },
        tween(450),
        label = "coreBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isOn) {
            if (isLight) Color.White else scheme.onPrimary
        } else {
            if (isLight) Color(0xFF2B1638) else Color(0xFFF0E8FF)
        },
        tween(450),
        label = "iconTint"
    )

    val coreShape = remember { scallopedShape(lobes = 8, amplitudeFraction = 0.068f) }

    Box(modifier = modifier.size(218.dp), contentAlignment = Alignment.Center) {
        // Multi-layered animated Material Expressive shapes + floating sparkles/dots.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension / 2f * 0.86f

            // Layer 1: 12-lobed Plum burst
            val l1Scale = 1f + (0.045f * breathe * activeAmount)
            val l1R = maxR * l1Scale
            val l1Amp = l1R * (0.055f + 0.02f * activeAmount)
            drawExpressiveScallop(
                cx = cx,
                cy = cy,
                baseRadius = l1R - l1Amp,
                amplitude = l1Amp,
                lobes = 12,
                rotationDeg = spinPhase,
                color = plumColor
            )

            // Layer 2: 14-lobed Coral/Peach scalloped ring
            val l2Scale = 0.89f + (0.03f * (1f - breathe) * activeAmount)
            val l2R = maxR * l2Scale
            val l2Amp = l2R * (0.055f + 0.02f * activeAmount)
            drawExpressiveScallop(
                cx = cx,
                cy = cy,
                baseRadius = l2R - l2Amp,
                amplitude = l2Amp,
                lobes = 14,
                rotationDeg = -spinPhase * 0.85f,
                color = peachColor
            )

            // Layer 3: 10-lobed Lavender scalloped ring
            val l3R = maxR * 0.78f
            val l3Amp = l3R * 0.06f
            drawExpressiveScallop(
                cx = cx,
                cy = cy,
                baseRadius = l3R - l3Amp,
                amplitude = l3Amp,
                lobes = 10,
                rotationDeg = spinPhase * 0.65f,
                color = lavenderColor
            )

            // Layer 4: 8-lobed Peach inner ring
            val l4R = maxR * 0.67f
            val l4Amp = l4R * 0.065f
            drawExpressiveScallop(
                cx = cx,
                cy = cy,
                baseRadius = l4R - l4Amp,
                amplitude = l4Amp,
                lobes = 8,
                rotationDeg = -spinPhase * 0.55f,
                color = peachColor
            )

            // Decorative floating dots & sparkles around the emblem
            val accentOrbit = maxR * 1.09f
            val dotSpecs = listOf(
                Triple(-145f, 3.5.dp.toPx(), plumColor),
                Triple(-62f, 3.0.dp.toPx(), plumColor),
                Triple(-50f, 1.8.dp.toPx(), peachColor),
                Triple(32f, 3.8.dp.toPx(), plumColor),
                Triple(142f, 3.2.dp.toPx(), plumColor),
                Triple(156f, 2.0.dp.toPx(), lavenderColor)
            )
            dotSpecs.forEachIndexed { idx, (angleDeg, radiusPx, dotCol) ->
                val rad = Math.toRadians((angleDeg + spinPhase * 0.15f).toDouble())
                val dist = accentOrbit + (if (idx % 2 == 0) breathe else 1f - breathe) * 3.dp.toPx()
                val dx = cx + dist * cos(rad).toFloat()
                val dy = cy + dist * sin(rad).toFloat()
                drawCircle(
                    color = dotCol.copy(alpha = 0.7f + 0.3f * breathe),
                    radius = radiusPx,
                    center = androidx.compose.ui.geometry.Offset(dx, dy)
                )
            }
            // Subtle 4-point sparkle at top-left
            val sparkleRad = Math.toRadians((-132f + spinPhase * 0.12f).toDouble())
            val sx = cx + (accentOrbit + 4.dp.toPx()) * cos(sparkleRad).toFloat()
            val sy = cy + (accentOrbit + 4.dp.toPx()) * sin(sparkleRad).toFloat()
            val sSize = 5.5.dp.toPx() * (0.85f + 0.25f * breathe)
            val sparklePath = Path().apply {
                moveTo(sx, sy - sSize)
                quadraticTo(sx, sy, sx + sSize, sy)
                quadraticTo(sx, sy, sx, sy + sSize)
                quadraticTo(sx, sy, sx - sSize, sy)
                quadraticTo(sx, sy, sx, sy - sSize)
                close()
            }
            drawPath(sparklePath, color = plumColor.copy(alpha = 0.85f))
        }

        if (isBusy) {
            CircularProgressIndicator(
                modifier = Modifier.size(196.dp),
                strokeWidth = 3.dp,
                color = if (isOn) scheme.primary else scheme.secondary,
                trackColor = Color.Transparent
            )
        }

        // Layer 5: Interactive inner core + floating ghost icon
        val coreScale = pressScale * (1f + 0.03f * breathe * activeAmount)
        val coreAngle = spinPhase * 0.35f
        Box(
            modifier = Modifier
                .size(104.dp)
                .scale(coreScale)
                .graphicsLayer {
                    rotationZ = coreAngle
                }
                .clip(coreShape)
                .background(coreBg)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    enabled = enabled && !isBusy,
                    role = Role.Switch,
                    onClick = onClick
                )
                .semantics { this.stateDescription = stateDescription },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ghost),
                contentDescription = null,
                tint = iconTint.copy(alpha = if (enabled) 1f else 0.5f),
                modifier = Modifier
                    .size(48.dp)
                    .graphicsLayer {
                        rotationZ = -coreAngle + (floatY * 3.5f * activeAmount)
                    }
                    .offset { IntOffset(0, (floatY * 4f * activeAmount).dp.roundToPx()) }
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawExpressiveScallop(
    cx: Float,
    cy: Float,
    baseRadius: Float,
    amplitude: Float,
    lobes: Int,
    rotationDeg: Float,
    color: Color
) {
    val rotRad = Math.toRadians(rotationDeg.toDouble())
    val steps = lobes * 14
    val path = Path()
    for (i in 0 until steps) {
        val theta = (2.0 * PI * i) / steps
        val r = baseRadius + amplitude * cos(lobes * (theta - rotRad)).toFloat()
        val x = cx + r * cos(theta).toFloat()
        val y = cy + r * sin(theta).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
