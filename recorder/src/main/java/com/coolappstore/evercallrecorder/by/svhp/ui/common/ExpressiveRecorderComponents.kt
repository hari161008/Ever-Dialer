package com.coolappstore.evercallrecorder.by.svhp.ui.common

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledRadius
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Applies a springy press-down scale bounce to any clickable/interactive element.
 */
fun Modifier.bouncyPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.92f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bouncyPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Returns the Material 3 Expressive segmented container shape for an item inside a grouped list.
 */
fun expressiveGroupItemShape(
    index: Int,
    count: Int,
    appRoundness: Float,
    outerDp: Float = 26f,
    innerDp: Float = 8f
): RoundedCornerShape {
    val outer = recorderScaledRadius(appRoundness, outerDp)
    val inner = recorderScaledRadius(appRoundness, innerDp)
    return when {
        count <= 1 -> RoundedCornerShape(outer)
        index == 0 -> RoundedCornerShape(topStart = outer, topEnd = outer, bottomStart = inner, bottomEnd = inner)
        index == count - 1 -> RoundedCornerShape(topStart = inner, topEnd = inner, bottomStart = outer, bottomEnd = outer)
        else -> RoundedCornerShape(inner)
    }
}

/**
 * Material 3 Expressive scalloped/wavy pill shape for badges (e.g. Incoming / Outgoing).
 */
fun scallopedBadgeShape(scallopCountTop: Int = 6): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@GenericShape
    val r = h * 0.14f
    val path = Path()
    val rx = h * 0.45f
    val straightW = (w - 2 * rx).coerceAtLeast(1f)
    val step = straightW / scallopCountTop

    path.moveTo(rx, 0f)
    for (i in 0 until scallopCountTop) {
        val x1 = rx + i * step
        val x2 = x1 + step
        val mid = (x1 + x2) / 2f
        path.quadraticTo(mid, r, x2, 0f)
    }
    // Right rounded cap
    path.quadraticTo(w, 0f, w, h / 2f)
    path.quadraticTo(w, h, w - rx, h)

    for (i in scallopCountTop - 1 downTo 0) {
        val x1 = rx + (i + 1) * step
        val x2 = rx + i * step
        val mid = (x1 + x2) / 2f
        path.quadraticTo(mid, h - r, x2, h)
    }
    // Left rounded cap
    path.quadraticTo(0f, h, 0f, h / 2f)
    path.quadraticTo(0f, 0f, rx, 0f)
    path.close()
    addPath(path)
}

/**
 * Material 3 Expressive scalloped-edge card shape (like the Notes card in the design).
 */
fun scallopedEdgeCardShape(cornerFraction: Float = 0.10f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@GenericShape
    val corner = (minOf(w, h) * cornerFraction).coerceIn(12f, minOf(w, h) * 0.22f)
    val bumpAmp = (minOf(w, h) * 0.018f).coerceIn(4f, 14f)
    val usableW = (w - 2f * corner).coerceAtLeast(1f)
    val count = (usableW / (bumpAmp * 6.5f)).toInt().coerceIn(7, 15)
    val step = usableW / count

    val path = Path()
    path.moveTo(corner, bumpAmp)
    for (i in 0 until count) {
        val x1 = corner + i * step
        val x2 = x1 + step
        val mid = (x1 + x2) / 2f
        path.quadraticTo(mid, -bumpAmp * 0.4f, x2, bumpAmp)
    }
    path.quadraticTo(w, bumpAmp, w, corner + bumpAmp)
    path.lineTo(w, h - corner - bumpAmp)
    path.quadraticTo(w, h - bumpAmp, w - corner, h - bumpAmp)

    for (i in count - 1 downTo 0) {
        val x1 = corner + (i + 1) * step
        val x2 = corner + i * step
        val mid = (x1 + x2) / 2f
        path.quadraticTo(mid, h + bumpAmp * 0.4f, x2, h - bumpAmp)
    }
    path.quadraticTo(0f, h - bumpAmp, 0f, h - corner - bumpAmp)
    path.lineTo(0f, corner + bumpAmp)
    path.quadraticTo(0f, bumpAmp, corner, bumpAmp)
    path.close()
    addPath(path)
}

private fun expressiveStarShape(
    lobes: Int,
    innerRatio: Float,
    rotationDeg: Float = 0f
): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@GenericShape
    val cx = w / 2f
    val cy = h / 2f
    val outerR = minOf(w, h) * 0.49f
    val innerR = outerR * innerRatio
    val totalSteps = lobes * 2
    val rotRad = rotationDeg * (PI / 180.0)

    val pts = Array(totalSteps) { i ->
        val angle = rotRad + (i.toDouble() / totalSteps) * 2.0 * PI - PI / 2.0
        val r = if (i % 2 == 0) outerR else innerR
        Offset(
            x = cx + (r * cos(angle)).toFloat(),
            y = cy + (r * sin(angle)).toFloat()
        )
    }

    val path = Path()
    val firstMid = Offset((pts.last().x + pts[0].x) / 2f, (pts.last().y + pts[0].y) / 2f)
    path.moveTo(firstMid.x, firstMid.y)
    for (i in 0 until totalSteps) {
        val curr = pts[i]
        val next = pts[(i + 1) % totalSteps]
        val mid = Offset((curr.x + next.x) / 2f, (curr.y + next.y) / 2f)
        path.quadraticTo(curr.x, curr.y, mid.x, mid.y)
    }
    path.close()
    addPath(path)
}

private fun expressivePolygonShape(sides: Int, rotationDeg: Float = 0f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return@GenericShape
    val cx = w / 2f
    val cy = h / 2f
    val r = minOf(w, h) * 0.49f
    val rotRad = rotationDeg * (PI / 180.0)
    val pts = Array(sides) { i ->
        val angle = rotRad + (i.toDouble() / sides) * 2.0 * PI - PI / 2.0
        Offset(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat())
    }
    val path = Path()
    val firstMid = Offset((pts.last().x + pts[0].x) / 2f, (pts.last().y + pts[0].y) / 2f)
    path.moveTo(firstMid.x, firstMid.y)
    for (i in 0 until sides) {
        val curr = pts[i]
        val next = pts[(i + 1) % sides]
        val mid = Offset((curr.x + next.x) / 2f, (curr.y + next.y) / 2f)
        path.quadraticTo(curr.x, curr.y, mid.x, mid.y)
    }
    path.close()
    addPath(path)
}

private val ExpressiveCookie9Shape: Shape = expressiveStarShape(lobes = 9, innerRatio = 0.80f)
private val ExpressiveCookie12Shape: Shape = expressiveStarShape(lobes = 12, innerRatio = 0.82f)
private val ExpressiveClover4Shape: Shape = expressiveStarShape(lobes = 4, innerRatio = 0.68f, rotationDeg = 45f)
private val ExpressiveClover8Shape: Shape = expressiveStarShape(lobes = 8, innerRatio = 0.76f)
private val ExpressiveBurstShape: Shape = expressiveStarShape(lobes = 10, innerRatio = 0.72f)
private val ExpressiveGemShape: Shape = expressivePolygonShape(sides = 6)
private val ExpressiveSquircleShape: Shape = expressivePolygonShape(sides = 4, rotationDeg = 45f)

private fun resolveRecorderIconShape(shapeKey: String, defaultShape: Shape): Shape {
    val key = shapeKey.split(",").firstOrNull()?.trim()?.lowercase() ?: "default"
    return when {
        key == "circle" -> CircleShape
        key == "square" -> RoundedCornerShape(0.dp)
        key.contains("cookie_12") || key.contains("12") -> ExpressiveCookie12Shape
        key.contains("cookie") || key.contains("sunny") -> ExpressiveCookie9Shape
        key.contains("clover_8") || key.contains("flower") -> ExpressiveClover8Shape
        key.contains("clover") -> ExpressiveClover4Shape
        key.contains("burst") || key.contains("star") -> ExpressiveBurstShape
        key.contains("gem") || key.contains("hex") || key.contains("pentagon") || key.contains("octa") -> ExpressiveGemShape
        key.contains("squircle") || key.contains("pill") -> ExpressiveSquircleShape
        else -> defaultShape
    }
}

private data class RecorderIconAppearance(
    val solidIcons: Boolean,
    val solidIconsDynamic: Boolean,
    val solidStyle: String,
    val iconShape: String,
    val iconSizeScale: Float,
    val iconBgShapeScale: Float,
    val isSaturatedActive: Boolean
)

@Composable
private fun rememberRecorderIconAppearance(): RecorderIconAppearance {
    val context = LocalContext.current
    val rivoPrefs = remember(context) {
        try { context.getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE) } catch (_: Exception) { null }
    }
    var version by remember(rivoPrefs) { mutableIntStateOf(0) }
    DisposableEffect(rivoPrefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> version++ }
        rivoPrefs?.registerOnSharedPreferenceChangeListener(listener)
        onDispose { rivoPrefs?.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    return remember(version, isDark, rivoPrefs) {
        val solidIcons = rivoPrefs?.getBoolean("solid_icons", false) ?: false
        val solidIconsDynamic = rivoPrefs?.getBoolean("solid_icons_dynamic", false) ?: false
        val solidStyle = if (isDark) {
            rivoPrefs?.getString("solid_icons_dark", "dim") ?: "dim"
        } else {
            rivoPrefs?.getString("solid_icons_light", "dim") ?: "dim"
        }
        val iconShape = rivoPrefs?.getString("icon_shape", "default") ?: "default"
        val iconSizeScale = (rivoPrefs?.getFloat("icon_size_scale", 1.0f) ?: 1.0f).coerceIn(0.6f, 1.4f)
        val iconBgShapeScale = (rivoPrefs?.getFloat("icon_bg_shape_scale", 1.0f) ?: 1.0f).coerceIn(0.75f, 1.35f)
        val satEnabled = rivoPrefs?.getBoolean("saturated_colors", false) ?: false
        val isSaturatedActive = if (!satEnabled) false else {
            val modes = (rivoPrefs?.getString("saturated_modes", "light,dark,white,black") ?: "light,dark,white,black")
                .split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
            val themeMode = rivoPrefs?.getString("theme_mode", "auto") ?: "auto"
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
        RecorderIconAppearance(
            solidIcons = solidIcons,
            solidIconsDynamic = solidIconsDynamic,
            solidStyle = solidStyle,
            iconShape = iconShape,
            iconSizeScale = iconSizeScale,
            iconBgShapeScale = iconBgShapeScale,
            isSaturatedActive = isSaturatedActive
        )
    }
}

private fun adjustIconColorForTheme(color: Color, isDark: Boolean): Color {
    val hsl = FloatArray(3)
    ColorUtils.colorToHSL(color.toArgb(), hsl)
    if (isDark) {
        if (hsl[2] < 0.62f) hsl[2] = 0.65f
    } else {
        if (hsl[2] > 0.45f) hsl[2] = 0.40f
    }
    return Color(ColorUtils.HSLToColor(hsl))
}

/**
 * Expressive icon badge that matches Ever Dialer's RivoIconBox (main Settings page):
 * - Default (tinted): translucent baseColor background + adjusted baseColor icon
 * - Solid (non-dynamic): solid adjusted baseColor background + contrasting white/dark icon
 * - Solid (dynamic): uses theme primary / primaryContainer colors
 * Also adapts to icon_shape, icon_size_scale, and icon_bg_shape_scale.
 */
@Composable
fun ExpressiveIconBadge(
    icon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color? = null,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp,
    cornerDp: Float = 14f,
    shapeOverride: Shape? = null,
    modifier: Modifier = Modifier
) {
    val appRoundness = rememberRecorderAppRoundness()
    val appearance = rememberRecorderIconAppearance()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer

    val (resolvedBg, resolvedFg) = if (appearance.solidIcons) {
        if (appearance.solidIconsDynamic) {
            if (appearance.solidStyle == "bright") {
                val fg = if (appearance.isSaturatedActive && isDark) Color.Black
                else if (ColorUtils.calculateLuminance(primary.toArgb()) > 0.45) Color(0xFF1C1B1F)
                else Color.White
                primary to fg
            } else {
                val container = if (!isDark && appearance.isSaturatedActive) lerp(primaryContainer, primary, 0.30f) else primaryContainer
                val isBright = ColorUtils.calculateLuminance(container.toArgb()) > 0.45
                val fg = when {
                    isBright -> Color(0xFF1C1B1F)
                    isDark -> {
                        var t = lerp(primary, Color.White, if (ColorUtils.calculateLuminance(primary.toArgb()) < 0.35) 0.72f else 0.58f)
                        if (ColorUtils.calculateContrast(t.toArgb(), container.toArgb()) < 4.5) {
                            t = lerp(primary, Color.White, 0.84f)
                        }
                        t
                    }
                    else -> onPrimaryContainer
                }
                container to fg
            }
        } else {
            val adjusted = adjustIconColorForTheme(containerColor, isDark)
            val isBright = ColorUtils.calculateLuminance(adjusted.toArgb()) > 0.45
            adjusted to (contentColor ?: if (isBright) Color(0xFF1C1B1F) else Color.White)
        }
    } else {
        val adjusted = adjustIconColorForTheme(containerColor, isDark)
        val bg = adjusted.copy(alpha = if (isDark) 0.22f else 0.16f)
        val fg = contentColor ?: adjusted
        bg to fg
    }

    val defaultShape = recorderScaledShape(appRoundness, cornerDp)
    val resolvedShape = shapeOverride ?: resolveRecorderIconShape(appearance.iconShape, defaultShape)

    Box(
        modifier = modifier
            .size(size * appearance.iconBgShapeScale)
            .clip(resolvedShape)
            .background(resolvedBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = resolvedFg,
            modifier = Modifier.size(iconSize * appearance.iconSizeScale)
        )
    }
}

/**
 * Expressive Material 3 Switch with check/close thumb icons.
 */
@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        enabled = enabled,
        modifier = modifier,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Rounded.Check else Icons.Rounded.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize)
            )
        }
    )
}

/**
 * Clean section header matching Ever Dialer's main Settings page (no icon in heading).
 */
@Composable
fun ExpressiveSectionHeader(
    title: String,
    icon: ImageVector? = null,
    badgeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    badgeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    titleColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Text(
        text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(title),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = titleColor,
        modifier = modifier.padding(start = 12.dp, bottom = 4.dp)
    )
}

/**
 * Container column for Material 3 Expressive segmented cards (3.dp spacing between items).
 */
@Composable
fun ExpressiveSegmentedColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        content = content
    )
}

/**
 * Deterministic decorative waveform preview for recording cards.
 */
@Composable
fun WaveformPreview(
    seed: String,
    activeColor: Color,
    inactiveColor: Color,
    progress: Float = 0.35f,
    barCount: Int = 38,
    modifier: Modifier = Modifier
) {
    val heights = remember(seed, barCount) {
        val baseHash = seed.hashCode()
        List(barCount) { idx ->
            val mixed = abs((baseHash * 31 + idx * 179424673) xor (idx * 7919))
            val wave = 0.22f + 0.78f * ((mixed % 100) / 100f)
            val edgeDist = minOf(idx, barCount - 1 - idx).toFloat() / (barCount * 0.2f).coerceAtLeast(1f)
            (wave * edgeDist.coerceIn(0.35f, 1f)).coerceIn(0.14f, 1f)
        }
    }

    Canvas(modifier = modifier) {
        if (barCount <= 0) return@Canvas
        val totalW = size.width
        val totalH = size.height
        val slotW = totalW / barCount
        val barW = (slotW * 0.56f).coerceIn(2.dp.toPx(), 4.5.dp.toPx())
        val radius = CornerRadius(barW / 2f, barW / 2f)

        heights.forEachIndexed { index, amp ->
            val frac = index.toFloat() / barCount.toFloat()
            val barH = (totalH * amp).coerceAtLeast(barW)
            val x = index * slotW + (slotW - barW) / 2f
            val y = (totalH - barH) / 2f
            drawRoundRect(
                color = if (frac <= progress) activeColor else inactiveColor,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = radius
            )
        }
    }
}

/**
 * Interactive waveform visualizer for the PlaybackScreen.
 */
@Composable
fun InteractiveWaveformVisualizer(
    seed: String,
    progress: Float,
    isPlaying: Boolean,
    activeColor: Color,
    inactiveColor: Color,
    bookmarkFractions: List<Float> = emptyList(),
    bookmarkColor: Color = MaterialTheme.colorScheme.tertiary,
    loopStartFraction: Float? = null,
    loopEndFraction: Float? = null,
    loopHighlightColor: Color = MaterialTheme.colorScheme.secondary,
    onSeekFraction: (Float) -> Unit,
    barCount: Int = 46,
    modifier: Modifier = Modifier
) {
    val baseHeights = remember(seed, barCount) {
        val baseHash = seed.hashCode()
        List(barCount) { idx ->
            val mixed = abs((baseHash * 37 + idx * 15485863) xor (idx * 104729))
            val raw = 0.20f + 0.80f * ((mixed % 100) / 100f)
            val edgeDist = minOf(idx, barCount - 1 - idx).toFloat() / (barCount * 0.18f).coerceAtLeast(1f)
            (raw * edgeDist.coerceIn(0.35f, 1f)).coerceIn(0.15f, 1f)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "waveformPulse")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val playIntensity by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "playIntensity"
    )

    var isDragging by remember { androidx.compose.runtime.mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(progress) }
    val displayProgress = if (isDragging) dragFraction else progress

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeekFraction(frac)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        onSeekFraction(dragFraction)
                        isDragging = false
                    },
                    onDragCancel = {
                        isDragging = false
                    }
                )
            }
    ) {
        val totalW = size.width
        val totalH = size.height
        if (totalW <= 0f || barCount <= 0) return@Canvas

        if (loopStartFraction != null && loopEndFraction != null && loopEndFraction > loopStartFraction) {
            val left = loopStartFraction.coerceIn(0f, 1f) * totalW
            val right = loopEndFraction.coerceIn(0f, 1f) * totalW
            drawRoundRect(
                color = loopHighlightColor.copy(alpha = 0.14f),
                topLeft = Offset(left, 0f),
                size = Size((right - left).coerceAtLeast(2f), totalH),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )
        }

        val slotW = totalW / barCount
        val barW = (slotW * 0.54f).coerceIn(2.5.dp.toPx(), 5.dp.toPx())
        val radius = CornerRadius(barW / 2f, barW / 2f)

        baseHeights.forEachIndexed { index, baseAmp ->
            val frac = (index + 0.5f) / barCount.toFloat()
            val isPlayed = frac <= displayProgress
            val animMod = if (playIntensity > 0.01f && isPlayed) {
                1f + 0.22f * playIntensity * sin(phase + index * 0.55f)
            } else {
                1f
            }
            val amp = (baseAmp * animMod).coerceIn(0.12f, 1f)
            val barH = (totalH * 0.82f * amp).coerceAtLeast(barW)
            val x = index * slotW + (slotW - barW) / 2f
            val y = (totalH - barH) / 2f

            drawRoundRect(
                color = if (isPlayed) activeColor else inactiveColor,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = radius
            )
        }

        bookmarkFractions.forEach { bFrac ->
            val bx = (bFrac.coerceIn(0f, 1f) * totalW).coerceIn(4.dp.toPx(), totalW - 4.dp.toPx())
            drawCircle(
                color = bookmarkColor,
                radius = 4.dp.toPx(),
                center = Offset(bx, 5.dp.toPx())
            )
        }
    }
}

/**
 * Material 3 Expressive wavy/squiggly progress slider.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveWavySlider(
    value: Float,
    isPlaying: Boolean,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    val appRoundness = rememberRecorderAppRoundness()
    val roundScale = (appRoundness / 28f).coerceAtLeast(0.2f)
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    val sliderInteraction = remember { MutableInteractionSource() }
    val sliderPressed by sliderInteraction.collectIsPressedAsState()
    val sliderDragged by sliderInteraction.collectIsDraggedAsState()
    val thumbWidth by animateDpAsState(if (sliderPressed || sliderDragged) 4.dp else 6.dp, label = "wavyThumbW")
    val thumbHeight by animateDpAsState(if (sliderPressed || sliderDragged) 32.dp else 26.dp, label = "wavyThumbH")

    val infiniteTransition = rememberInfiniteTransition(label = "wavySlider")
    val waveShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveShift"
    )
    val waveAmplitudeFraction by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0.35f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "waveAmp"
    )

    val sliderColors = SliderDefaults.colors(
        thumbColor = thumbColor,
        activeTrackColor = activeColor,
        inactiveTrackColor = inactiveColor
    )

    Slider(
        value = value.coerceIn(0f, 1f),
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        colors = sliderColors,
        interactionSource = sliderInteraction,
        thumb = {
            Box(
                modifier = Modifier
                    .size(width = thumbWidth, height = thumbHeight)
                    .clip(RoundedCornerShape((3f * roundScale).dp))
                    .background(thumbColor)
            )
        },
        track = { sliderState ->
            val fraction = sliderState.value.coerceIn(0f, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
            ) {
                val centerY = size.height / 2f
                val strokeW = 5.dp.toPx()
                val gapPx = 8.dp.toPx()
                val visualFrac = if (isRtl) 1f - fraction else fraction
                val thumbX = visualFrac * size.width

                val activeStart = if (isRtl) (thumbX + gapPx).coerceAtMost(size.width) else 0f
                val activeEnd = if (isRtl) size.width else (thumbX - gapPx).coerceAtLeast(0f)
                val inactiveStart = if (isRtl) 0f else (thumbX + gapPx).coerceAtMost(size.width)
                val inactiveEnd = if (isRtl) (thumbX - gapPx).coerceAtLeast(0f) else size.width

                if (activeEnd - activeStart > 2f) {
                    val amplitude = 4.5.dp.toPx() * waveAmplitudeFraction
                    val wavelength = 24.dp.toPx()
                    val step = 2.dp.toPx()
                    val path = Path()
                    var x = activeStart
                    var first = true
                    while (x <= activeEnd) {
                        val y = centerY + amplitude * sin(((x - activeStart) / wavelength) * (2f * PI.toFloat()) - waveShift)
                        if (first) {
                            path.moveTo(x, y)
                            first = false
                        } else {
                            path.lineTo(x, y)
                        }
                        x += step
                    }
                    val endY = centerY + amplitude * sin(((activeEnd - activeStart) / wavelength) * (2f * PI.toFloat()) - waveShift)
                    path.lineTo(activeEnd, endY)
                    drawPath(
                        path = path,
                        color = activeColor,
                        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                if (inactiveEnd - inactiveStart > 2f) {
                    drawLine(
                        color = inactiveColor,
                        start = Offset(inactiveStart, centerY),
                        end = Offset(inactiveEnd, centerY),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
            }
        },
        modifier = modifier.fillMaxWidth()
    )
}
