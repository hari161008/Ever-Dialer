package com.coolappstore.everdialer.by.svhp.view.components

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiFontFamily
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.TextAnimationConfig
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Safely resolves [TextAnimationConfig] reactively from [PreferenceManager] with fallback when
 * rendered outside a Koin-injected tree.
 */
@Composable
fun rememberTextAnimationConfig(overrideConfig: TextAnimationConfig? = null): TextAnimationConfig {
    if (overrideConfig != null) return overrideConfig
    val context = LocalContext.current
    val prefs = remember(context) {
        runCatching { GlobalContext.getOrNull()?.get<PreferenceManager>() }.getOrNull()
            ?: PreferenceManager(context)
    }
    val config by prefs.textAnimationConfig.collectAsState()
    return config
}

internal data class ResolvedTextVisuals(
    val style: TextStyle,
    val typeface: Typeface,
    val textScaleX: Float = 1f,
    val textSkewX: Float = 0f,
    val emojiTypeface: Typeface? = null
)

@Composable
internal fun rememberResolvedTextVisuals(textStyle: TextStyle): ResolvedTextVisuals {
    val context = LocalContext.current
    val prefs = remember(context) {
        runCatching { GlobalContext.getOrNull()?.get<PreferenceManager>() }.getOrNull()
            ?: PreferenceManager(context)
    }
    val settingsVer by prefs.settingsChanged.collectAsState()
    val customFontKey = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_CUSTOM_FONT_PATH, null)
    }
    val customPrefFontFamily = remember(customFontKey) {
        com.coolappstore.everdialer.by.svhp.view.theme.AppFontHelper.resolveFontFamily(customFontKey)
    }

    val localStyle = LocalTextStyle.current
    val themeBodyStyle = MaterialTheme.typography.bodyLarge
    val hasExplicitCustomKey = !customFontKey.isNullOrEmpty() &&
        customFontKey != com.coolappstore.everdialer.by.svhp.view.theme.AppFontConstants.FONT_ID_SYSTEM

    val chosenFamily = when {
        textStyle.fontFamily != null && (textStyle.fontFamily != FontFamily.Default || !hasExplicitCustomKey) -> textStyle.fontFamily
        localStyle.fontFamily != null && (localStyle.fontFamily != FontFamily.Default || !hasExplicitCustomKey) -> localStyle.fontFamily
        themeBodyStyle.fontFamily != null && (themeBodyStyle.fontFamily != FontFamily.Default || !hasExplicitCustomKey) -> themeBodyStyle.fontFamily
        hasExplicitCustomKey -> customPrefFontFamily
        else -> textStyle.fontFamily ?: localStyle.fontFamily ?: themeBodyStyle.fontFamily
    }
    val effectiveTransform = textStyle.textGeometricTransform
        ?: localStyle.textGeometricTransform
        ?: themeBodyStyle.textGeometricTransform
    val effectiveStyle = remember(textStyle, chosenFamily, effectiveTransform) {
        textStyle.copy(
            fontFamily = chosenFamily,
            textGeometricTransform = effectiveTransform
        )
    }

    val resolver = LocalFontFamilyResolver.current
    val fontWeight = effectiveStyle.fontWeight ?: localStyle.fontWeight ?: FontWeight.Normal
    val fontStyle = effectiveStyle.fontStyle ?: localStyle.fontStyle ?: FontStyle.Normal
    val fontSynthesis = effectiveStyle.fontSynthesis ?: localStyle.fontSynthesis ?: FontSynthesis.All
    val resolvedState = remember(resolver, chosenFamily, fontWeight, fontStyle, fontSynthesis) {
        runCatching {
            resolver.resolve(
                fontFamily = chosenFamily,
                fontWeight = fontWeight,
                fontStyle = fontStyle,
                fontSynthesis = fontSynthesis
            )
        }.getOrNull()
    }
    val resolvedTypeface = (resolvedState?.value as? Typeface)
        ?: remember(customFontKey) {
            if (!customFontKey.isNullOrEmpty()) {
                val file = java.io.File(customFontKey)
                if (file.exists()) runCatching { Typeface.createFromFile(file) }.getOrNull() else null
            } else null
        }
        ?: Typeface.DEFAULT

    val customEmojiFontFamily = LocalCustomEmojiFontFamily.current
    val resolvedEmojiTypeface = remember(resolver, customEmojiFontFamily) {
        if (customEmojiFontFamily != null) {
            runCatching {
                resolver.resolve(
                    fontFamily = customEmojiFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontStyle = FontStyle.Normal,
                    fontSynthesis = FontSynthesis.All
                ).value as? Typeface
            }.getOrNull()
        } else null
    }

    return ResolvedTextVisuals(
        style = effectiveStyle,
        typeface = resolvedTypeface,
        textScaleX = effectiveTransform?.scaleX ?: 1f,
        textSkewX = effectiveTransform?.skewX ?: 0f,
        emojiTypeface = resolvedEmojiTypeface
    )
}

fun textAnimEasing(curve: String): Easing = when (curve) {
    PreferenceManager.TEXT_ANIM_CURVE_LINEAR -> LinearEasing
    PreferenceManager.TEXT_ANIM_CURVE_SMOOTH -> FastOutSlowInEasing
    PreferenceManager.TEXT_ANIM_CURVE_OVERSHOOT -> Easing { x ->
        val t = x - 1f
        val s = 3.25f
        (t * t * ((s + 1f) * t + s) + 1f).coerceIn(0f, 1.32f)
    }
    PreferenceManager.TEXT_ANIM_CURVE_ELASTIC -> Easing { x ->
        when {
            x <= 0f -> 0f
            x >= 1f -> 1f
            else -> 1f - exp(-6f * x) * cos(14f * x)
        }
    }
    PreferenceManager.TEXT_ANIM_CURVE_BOUNCE -> Easing { x ->
        val n1 = 7.5625f
        val d1 = 2.75f
        when {
            x < 1f / d1 -> n1 * x * x
            x < 2f / d1 -> {
                val t = x - 1.5f / d1
                n1 * t * t + 0.75f
            }
            x < 2.5f / d1 -> {
                val t = x - 2.25f / d1
                n1 * t * t + 0.9375f
            }
            else -> {
                val t = x - 2.625f / d1
                n1 * t * t + 0.984375f
            }
        }
    }
    else -> CubicBezierEasing(0.22f, 1f, 0.36f, 1f) // "soft"
}

/**
 * Coordinates particle burst arcs from the text composer into the Send button when sending.
 */
@Stable
class SendButtonBurstController {
    var sendButtonCenterInRoot by mutableStateOf<Offset?>(null)
    var hostOriginInRoot by mutableStateOf(Offset.Zero)
    internal val burstParticles = mutableStateListOf<AnimParticle>()
    var pendingBurstText by mutableStateOf("")
    var burstEpoch by mutableLongStateOf(0L)
        private set

    fun triggerSendBurst(text: String) {
        if (text.isNotEmpty()) {
            pendingBurstText = text
            burstEpoch++
        }
    }

    fun emitBurstFromBoxes(
        boxesInRoot: List<Pair<String, Rect>>,
        config: TextAnimationConfig,
        tintColor: Color
    ) {
        if (!config.enabled || !config.scatter || !config.burstIntoSendButton) return
        val target = sendButtonCenterInRoot ?: return
        val now = System.currentTimeMillis()
        val perChar = (config.particlesPerChar / 2).coerceIn(2, 10)
        val sampled = if (boxesInRoot.size > 18) {
            val step = (boxesInRoot.size / 18f).coerceAtLeast(1f)
            buildList {
                var i = 0f
                while (i.toInt() < boxesInRoot.size) {
                    add(boxesInRoot[i.toInt()])
                    i += step
                }
            }
        } else {
            boxesInRoot
        }

        sampled.forEachIndexed { idx, (glyph, box) ->
            val sx = box.center.x
            val sy = box.center.y
            repeat(perChar) { p ->
                val jitterX = (Random.nextFloat() - 0.5f) * 18f
                val jitterY = (Random.nextFloat() - 0.5f) * 18f
                val arcLift = (Random.nextFloat() - 0.35f) * 140f
                burstParticles.add(
                    AnimParticle(
                        id = burstEpoch * 1000L + idx * 32L + p,
                        glyph = glyph,
                        kind = config.scatterInto,
                        startX = sx + jitterX,
                        startY = sy + jitterY,
                        vx = jitterX * 3f,
                        vy = -90f + arcLift,
                        targetX = target.x + (Random.nextFloat() - 0.5f) * 12f,
                        targetY = target.y + (Random.nextFloat() - 0.5f) * 12f,
                        sizePx = 4.5f + Random.nextFloat() * 5.5f,
                        startRot = Random.nextFloat() * 360f,
                        rotSpeed = (Random.nextFloat() - 0.5f) * 520f,
                        color = pickParticleColor(config.scatterInto, tintColor),
                        startMs = now + (idx * 8L),
                        lifetimeMs = (420L + Random.nextLong(240L)),
                        flutterPhase = Random.nextFloat() * 6.28f
                    )
                )
            }
        }
        burstEpoch++
    }
}

@Composable
fun rememberSendButtonBurstController(): SendButtonBurstController = remember { SendButtonBurstController() }

fun Modifier.trackSendBurstTarget(controller: SendButtonBurstController?): Modifier {
    if (controller == null) return this
    return this.onGloballyPositioned { coords ->
        val pos = coords.positionInRoot()
        controller.sendButtonCenterInRoot = Offset(
            pos.x + coords.size.width / 2f,
            pos.y + coords.size.height / 2f
        )
    }
}

/**
 * Attach to the outer composer / bottom bar container in chat screens so burst-into-send
 * particles can fly unclipped across sibling icons cleanly onto the Send button.
 */
@Composable
fun Modifier.drawSendBurstOverlay(controller: SendButtonBurstController?): Modifier {
    if (controller == null) return this
    val config = rememberTextAnimationConfig()
    if (!config.enabled) return this
    val textVisuals = rememberResolvedTextVisuals(LocalTextStyle.current)
    var frameNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(controller.burstParticles.size, controller.burstEpoch) {
        if (controller.burstParticles.isEmpty()) return@LaunchedEffect
        while (controller.burstParticles.isNotEmpty()) {
            withFrameMillis {
                frameNow = System.currentTimeMillis()
                controller.burstParticles.removeAll { frameNow - it.startMs > it.lifetimeMs }
            }
        }
    }
    return this
        .onGloballyPositioned { coords ->
            controller.hostOriginInRoot = coords.positionInRoot()
        }
        .drawWithContent {
            drawContent()
            if (controller.burstParticles.isNotEmpty()) {
                val origin = controller.hostOriginInRoot
                drawDeletionParticles(
                    particles = controller.burstParticles,
                    nowMs = frameNow,
                    offsetX = -origin.x,
                    offsetY = -origin.y,
                    typeface = textVisuals.typeface,
                    textScaleX = textVisuals.textScaleX,
                    textSkewX = textVisuals.textSkewX
                )
            }
        }
}

private data class GraphemeSlice(
    val start: Int,
    val end: Int,
    val glyph: String
)

private fun isWhitespaceCluster(glyph: String): Boolean =
    glyph.isEmpty() || glyph.all { it.isWhitespace() }

private fun containsEmojiCodePoint(glyph: String): Boolean {
    var i = 0
    while (i < glyph.length) {
        val cp = Character.codePointAt(glyph, i)
        if (CustomEmojiPackManager.isEmojiCodePoint(cp)) return true
        i += Character.charCount(cp)
    }
    return false
}

private fun graphemeSlicesInRange(text: String, start: Int, end: Int): List<GraphemeSlice> {
    val safeStart = start.coerceIn(0, text.length)
    val safeEnd = end.coerceIn(safeStart, text.length)
    if (text.isEmpty() || safeStart >= safeEnd) return emptyList()
    val bi = java.text.BreakIterator.getCharacterInstance()
    bi.setText(text)
    val slices = ArrayList<GraphemeSlice>((safeEnd - safeStart).coerceAtLeast(1))
    var segStart = if (bi.isBoundary(safeStart)) safeStart else {
        val prev = bi.preceding(safeStart)
        if (prev != java.text.BreakIterator.DONE) prev else safeStart
    }
    while (segStart < safeEnd) {
        val rawEnd = bi.following(segStart)
        val segEnd = if (rawEnd == java.text.BreakIterator.DONE) text.length else rawEnd
        if (segEnd <= segStart) break
        if (segEnd > safeStart && segStart < safeEnd) {
            slices.add(GraphemeSlice(segStart, segEnd, text.substring(segStart, segEnd)))
        }
        segStart = segEnd
    }
    return slices
}

private fun alignDiffBoundsToGraphemes(
    oldText: String,
    newText: String,
    rawPrefix: Int,
    rawSuffix: Int
): Pair<Int, Int> {
    val oldBi = java.text.BreakIterator.getCharacterInstance().apply { setText(oldText) }
    val newBi = java.text.BreakIterator.getCharacterInstance().apply { setText(newText) }
    var prefix = rawPrefix.coerceIn(0, min(oldText.length, newText.length))
    while (prefix > 0 && (!oldBi.isBoundary(prefix) || !newBi.isBoundary(prefix))) {
        prefix--
    }
    val maxSuffix = (min(oldText.length, newText.length) - prefix).coerceAtLeast(0)
    var suffix = rawSuffix.coerceIn(0, maxSuffix)
    while (suffix > 0 && (
            !oldBi.isBoundary(oldText.length - suffix) ||
            !newBi.isBoundary(newText.length - suffix)
        )
    ) {
        suffix--
    }
    return prefix to suffix
}

private fun clusterBoundingBox(layoutResult: TextLayoutResult, start: Int, end: Int): Rect? {
    val totalLen = layoutResult.layoutInput.text.length
    val s = start.coerceIn(0, totalLen)
    val e = end.coerceIn(s, totalLen)
    if (s >= e) return null
    var union: Rect? = null
    for (i in s until e) {
        val b = runCatching { layoutResult.getBoundingBox(i) }.getOrNull() ?: continue
        if (b.width <= 0f && b.height <= 0f) continue
        union = if (union == null) b else Rect(
            left = min(union.left, b.left),
            top = min(union.top, b.top),
            right = max(union.right, b.right),
            bottom = max(union.bottom, b.bottom)
        )
    }
    return union
}

private fun isComplexShapingCodePoint(cp: Int): Boolean = when (cp) {
    in 0x0600..0x06FF, // Arabic
    in 0x0700..0x074F, // Syriac
    in 0x0750..0x077F, // Arabic Supplement
    in 0x0780..0x07BF, // Thaana
    in 0x07C0..0x07FF, // N'Ko
    in 0x08A0..0x08FF, // Arabic Extended-A
    in 0x0900..0x0DFF, // Indic scripts (Devanagari..Sinhala)
    in 0x0E00..0x0E7F, // Thai
    in 0x0E80..0x0EFF, // Lao
    in 0x0F00..0x0FFF, // Tibetan
    in 0x1000..0x109F, // Myanmar
    in 0x1100..0x11FF, // Hangul Jamo
    in 0x1780..0x17FF, // Khmer
    in 0x1800..0x18AF, // Mongolian
    in 0x3130..0x318F, // Hangul Compatibility Jamo
    in 0xA960..0xA97F, // Hangul Jamo Extended-A
    in 0xD7B0..0xD7FF, // Hangul Jamo Extended-B
    in 0xFB50..0xFDFF, // Arabic Presentation Forms-A
    in 0xFE70..0xFEFF -> true // Arabic Presentation Forms-B
    else -> false
}

private fun isComplexShapingGlyph(glyph: String): Boolean {
    var i = 0
    while (i < glyph.length) {
        val cp = Character.codePointAt(glyph, i)
        if (isComplexShapingCodePoint(cp)) return true
        i += Character.charCount(cp)
    }
    return false
}

private fun isRtlCodePoint(cp: Int): Boolean {
    val dir = Character.getDirectionality(cp)
    return dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT ||
        dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC ||
        dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING ||
        dir == Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE
}

private fun textHasStrongRtl(text: String): Boolean {
    var i = 0
    while (i < text.length) {
        val cp = Character.codePointAt(text, i)
        if (isRtlCodePoint(cp)) return true
        val dir = Character.getDirectionality(cp)
        if (dir == Character.DIRECTIONALITY_LEFT_TO_RIGHT) return false
        i += Character.charCount(cp)
    }
    return false
}

private fun isOffsetRtl(layoutResult: TextLayoutResult, offset: Int): Boolean {
    val len = layoutResult.layoutInput.text.length
    if (len == 0) return false
    val line = runCatching { layoutResult.getLineForOffset(offset.coerceIn(0, len)) }.getOrElse { 0 }
    val probe = (offset - 1).coerceIn(0, len - 1)
    val bidi = runCatching { layoutResult.getBidiRunDirection(probe) }.getOrNull()
    val para = runCatching { layoutResult.getParagraphDirection(line) }.getOrNull()
    return bidi == ResolvedTextDirection.Rtl || (bidi == null && para == ResolvedTextDirection.Rtl)
}

private fun lineContextForSlice(text: String, start: Int, end: Int): Triple<String, Int, Int> {
    val s = start.coerceIn(0, text.length)
    val e = end.coerceIn(s, text.length)
    val lineStart = text.lastIndexOf('\n', (s - 1).coerceAtLeast(0)).let { if (it < 0) 0 else it + 1 }
    val lineEnd = text.indexOf('\n', e).let { if (it < 0) text.length else it }
    val ctx = text.substring(lineStart, lineEnd)
    return Triple(ctx, (s - lineStart).coerceIn(0, ctx.length), (e - lineStart).coerceIn(0, ctx.length))
}

internal data class EnteringGlyphAnim(
    val id: Long,
    val index: Int,
    val endIndex: Int,
    val glyph: String,
    val startMs: Long,
    val initialAngleDeg: Float,
    val isComplexScript: Boolean = false
)

internal data class DeletedGhostGlyph(
    val id: Long,
    val glyph: String,
    val rect: Rect,
    val fontSizePx: Float,
    val color: Color,
    val startMs: Long,
    val durationMs: Long,
    val contextText: String = "",
    val startInContext: Int = 0,
    val endInContext: Int = 0,
    val isRtl: Boolean = false
)

internal data class AnimParticle(
    val id: Long,
    val glyph: String,
    val kind: String,
    val startX: Float,
    val startY: Float,
    val vx: Float,
    val vy: Float,
    val targetX: Float?,
    val targetY: Float?,
    val sizePx: Float,
    val startRot: Float,
    val rotSpeed: Float,
    val color: Color,
    val startMs: Long,
    val lifetimeMs: Long,
    val flutterPhase: Float,
    val contextText: String = "",
    val startInContext: Int = 0,
    val endInContext: Int = 0,
    val isRtl: Boolean = false
)

internal data class CaretTrailSample(
    val x: Float,
    val topY: Float,
    val bottomY: Float,
    val startMs: Long,
    val color: Color
)

private fun pickParticleColor(kind: String, baseTextColor: Color): Color = when (kind) {
    PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> {
        val pinks = listOf(Color(0xFFFFB7C5), Color(0xFFF48FB1), Color(0xFFFFD1DC), Color(0xFFF06292))
        pinks[Random.nextInt(pinks.size)]
    }
    PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES -> {
        val icy = listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB), Color.White, baseTextColor.copy(alpha = 0.85f))
        icy[Random.nextInt(icy.size)]
    }
    else -> baseTextColor
}

private val SHORT_XHEIGHT_GLYPHS = setOf(
    'a', 'c', 'e', 'g', 'i', 'j', 'm', 'n', 'o', 'p', 'q', 'r', 's', 'u', 'v', 'w', 'x', 'y', 'z',
    '•', '=', '<', '>', '+', '-', '~', '*', ':', ';', '.', ',', '_', '\''
)

internal fun glyphHeightFactor(prevChar: Char?): Float = when {
    prevChar == null -> 0.54f
    prevChar in SHORT_XHEIGHT_GLYPHS -> 0.48f
    prevChar.isUpperCase() -> 0.82f
    prevChar.isDigit() -> 0.82f
    prevChar in charArrayOf('t', 'd', 'f', 'h', 'k', 'l', 'b') -> 0.82f
    else -> 0.82f
}

internal fun cursorSpringStiffness(cursorSpeed: String): Float = when (cursorSpeed) {
    PreferenceManager.TEXT_ANIM_CURSOR_SPEED_SMOOTH -> 260f
    PreferenceManager.TEXT_ANIM_CURSOR_SPEED_FAST -> 680f
    PreferenceManager.TEXT_ANIM_CURSOR_SPEED_VERY_FAST -> 980f
    else -> 420f
}

internal data class CaretTargetMetrics(
    val x: Float,
    val top: Float,
    val bottom: Float,
    val height: Float,
    val blockWidth: Float
)

internal fun computeGlyphAwareCaretTarget(
    layoutResult: TextLayoutResult,
    text: String,
    selectionStart: Int,
    defaultCharWidthPx: Float
): CaretTargetMetrics? {
    val safeOffset = selectionStart.coerceIn(0, layoutResult.layoutInput.text.length)
    val rawCursorRect = runCatching { layoutResult.getCursorRect(safeOffset) }.getOrNull() ?: return null
    val prevChar: Char? = when {
        safeOffset > 0 && text.isNotEmpty() -> {
            val prevIdx = runCatching {
                Character.offsetByCodePoints(text, safeOffset.coerceAtMost(text.length), -1)
            }.getOrElse { (safeOffset - 1).coerceIn(0, text.lastIndex) }
            text[prevIdx]
        }
        text.isNotEmpty() -> text[0]
        else -> null
    }
    val heightFactor = glyphHeightFactor(prevChar)
    val baselineY = rawCursorRect.top + (rawCursorRect.height * 0.84f)
    val targetHeight = (rawCursorRect.height * heightFactor).coerceAtLeast(10f)
    val targetTop = baselineY - targetHeight
    val targetBlockWidth = if (safeOffset > 0 && text.isNotEmpty()) {
        val bi = java.text.BreakIterator.getCharacterInstance().apply { setText(text) }
        val prevStart = bi.preceding(safeOffset.coerceAtMost(text.length)).let {
            if (it == java.text.BreakIterator.DONE) (safeOffset - 1).coerceAtLeast(0) else it
        }
        (clusterBoundingBox(layoutResult, prevStart, safeOffset)?.width ?: defaultCharWidthPx)
            .takeIf { it > 1f }
            ?.coerceAtLeast(defaultCharWidthPx * 0.6f)
            ?: defaultCharWidthPx
    } else {
        defaultCharWidthPx
    }
    return CaretTargetMetrics(
        x = rawCursorRect.left,
        top = targetTop,
        bottom = baselineY,
        height = targetHeight,
        blockWidth = targetBlockWidth
    )
}

internal fun resolveCursorColor(
    config: TextAnimationConfig,
    primaryColor: Color,
    accentColor: Color,
    rainbowCharStep: Int
): Color = when (config.cursorColor) {
    PreferenceManager.TEXT_ANIM_CURSOR_COLOR_THEME -> primaryColor
    PreferenceManager.TEXT_ANIM_CURSOR_COLOR_ACCENT -> accentColor
    else -> {
        val targetHue = (rainbowCharStep * 37f) % 360f
        Color.hsv(hue = targetHue, saturation = 0.88f, value = 0.96f)
    }
}

private fun spawnCharParticles(
    targetList: MutableList<AnimParticle>,
    glyph: String,
    box: Rect,
    config: TextAnimationConfig,
    baseColor: Color,
    nowMs: Long,
    nextId: () -> Long,
    burstTarget: Offset? = null,
    contextText: String = "",
    startInContext: Int = 0,
    endInContext: Int = 0,
    isRtl: Boolean = false
) {
    if (!config.scatter || isWhitespaceCluster(glyph)) return
    val count = config.particlesPerChar
    repeat(count) { i ->
        val px = box.left + Random.nextFloat() * max(6f, box.width)
        val py = box.top + Random.nextFloat() * max(10f, box.height)
        val angle = Random.nextFloat() * (2f * PI.toFloat())
        val speed = when (config.scatterInto) {
            PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES -> 22f + Random.nextFloat() * 48f
            PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> 35f + Random.nextFloat() * 75f
            PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS -> 25f + Random.nextFloat() * 55f
            else -> 45f + Random.nextFloat() * 120f
        }
        val vx = cos(angle) * speed
        val vy = when (config.scatterInto) {
            PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS -> 35f + Random.nextFloat() * 65f
            PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES -> 15f + Random.nextFloat() * 45f
            PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> 10f + Random.nextFloat() * 50f
            else -> sin(angle) * speed - 35f
        }
        val sizePx = when (config.scatterInto) {
            PreferenceManager.TEXT_ANIM_SCATTER_LETTERS,
            PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS -> max(14f, box.height * 0.55f)
            PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES -> 5f + Random.nextFloat() * 5f
            PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> 5.5f + Random.nextFloat() * 6f
            else -> 2.8f + Random.nextFloat() * 4.2f
        }
        val lifetime = when (config.scatterInto) {
            PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES,
            PreferenceManager.TEXT_ANIM_SCATTER_SAKURA,
            PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS -> 680L + Random.nextLong(260L)
            else -> 460L + Random.nextLong(240L)
        }
        targetList.add(
            AnimParticle(
                id = nextId() + i,
                glyph = glyph,
                kind = config.scatterInto,
                startX = px,
                startY = py,
                vx = vx,
                vy = vy,
                targetX = if (config.burstIntoSendButton) burstTarget?.x else null,
                targetY = if (config.burstIntoSendButton) burstTarget?.y else null,
                sizePx = sizePx,
                startRot = Random.nextFloat() * 360f,
                rotSpeed = (Random.nextFloat() - 0.5f) * 440f,
                color = pickParticleColor(config.scatterInto, baseColor),
                startMs = nowMs,
                lifetimeMs = lifetime,
                flutterPhase = Random.nextFloat() * 6.28f,
                contextText = contextText,
                startInContext = startInContext,
                endInContext = endInContext,
                isRtl = isRtl
            )
        )
    }
}

internal fun DrawScope.drawDeletionParticles(
    particles: List<AnimParticle>,
    nowMs: Long,
    offsetX: Float = 0f,
    offsetY: Float = 0f,
    typeface: Typeface = Typeface.DEFAULT,
    textScaleX: Float = 1f,
    textSkewX: Float = 0f,
    emojiTypeface: Typeface? = null
) {
    if (particles.isEmpty()) return
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    for (p in particles) {
        val elapsed = nowMs - p.startMs
        if (elapsed < 0L || elapsed >= p.lifetimeMs) continue
        val t = (elapsed.toFloat() / p.lifetimeMs.toFloat()).coerceIn(0f, 1f)
        val alpha = (1f - t * t).coerceIn(0f, 1f)
        val sec = elapsed / 1000f

        val posX: Float
        val posY: Float
        if (p.targetX != null && p.targetY != null) {
            val u = (t * 1.12f).coerceIn(0f, 1f)
            val easedU = u * u * (3f - 2f * u)
            val midX = (p.startX + p.targetX) * 0.5f + p.vx * 0.25f
            val midY = (p.startY + p.targetY) * 0.5f - 65f + sin(p.flutterPhase) * 35f
            val inv = 1f - easedU
            posX = inv * inv * p.startX + 2f * inv * easedU * midX + easedU * easedU * p.targetX + offsetX
            posY = inv * inv * p.startY + 2f * inv * easedU * midY + easedU * easedU * p.targetY + offsetY
        } else {
            val flutter = when (p.kind) {
                PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES,
                PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> sin(p.flutterPhase + sec * 6f) * 16f
                else -> 0f
            }
            val gravity = when (p.kind) {
                PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS -> 380f
                PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES -> 55f
                PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> 45f
                PreferenceManager.TEXT_ANIM_SCATTER_DUST -> 110f
                else -> 160f
            }
            posX = p.startX + p.vx * sec + flutter + offsetX
            posY = p.startY + p.vy * sec + 0.5f * gravity * sec * sec + offsetY
        }

        val scale = (1f - t * 0.45f).coerceAtLeast(0.25f)
        val rot = p.startRot + p.rotSpeed * sec
        val drawCol = p.color.copy(alpha = (alpha * 0.92f).coerceIn(0f, 1f))

        when (p.kind) {
            PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES -> {
                val r = p.sizePx * scale
                rotate(degrees = rot, pivot = Offset(posX, posY)) {
                    for (k in 0 until 3) {
                        val a = (k * 60.0 * PI / 180.0).toFloat()
                        val dx = cos(a) * r
                        val dy = sin(a) * r
                        drawLine(
                            color = drawCol,
                            start = Offset(posX - dx, posY - dy),
                            end = Offset(posX + dx, posY + dy),
                            strokeWidth = 1.4f
                        )
                    }
                }
            }
            PreferenceManager.TEXT_ANIM_SCATTER_SAKURA -> {
                val r = p.sizePx * scale
                rotate(degrees = rot, pivot = Offset(posX, posY)) {
                    val petal = Path().apply {
                        moveTo(posX, posY - r)
                        cubicTo(posX + r * 0.95f, posY - r * 0.35f, posX + r * 0.65f, posY + r * 0.85f, posX, posY + r)
                        cubicTo(posX - r * 0.65f, posY + r * 0.85f, posX - r * 0.95f, posY - r * 0.35f, posX, posY - r)
                        close()
                    }
                    drawPath(path = petal, color = drawCol)
                }
            }
            PreferenceManager.TEXT_ANIM_SCATTER_LETTERS,
            PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS -> {
                drawIntoCanvas { canvas ->
                    textPaint.color = drawCol.toArgb()
                    textPaint.textSize = (p.sizePx * scale).coerceAtLeast(10f)
                    textPaint.typeface = if (emojiTypeface != null && containsEmojiCodePoint(p.glyph)) emojiTypeface else typeface
                    textPaint.textScaleX = textScaleX
                    textPaint.textSkewX = textSkewX
                    canvas.nativeCanvas.save()
                    canvas.nativeCanvas.rotate(rot, posX, posY)
                    if (p.contextText.isNotEmpty() && p.startInContext < p.endInContext && p.endInContext <= p.contextText.length) {
                        canvas.nativeCanvas.drawTextRun(
                            p.contextText,
                            p.startInContext,
                            p.endInContext,
                            0,
                            p.contextText.length,
                            posX,
                            posY,
                            p.isRtl,
                            textPaint
                        )
                    } else {
                        canvas.nativeCanvas.drawText(p.glyph, posX, posY, textPaint)
                    }
                    canvas.nativeCanvas.restore()
                }
            }
            else -> {
                drawCircle(
                    color = drawCol,
                    radius = (p.sizePx * scale).coerceAtLeast(1.2f),
                    center = Offset(posX, posY)
                )
            }
        }
    }
}

internal fun DrawScope.drawEnteringGlyphs(
    entering: List<EnteringGlyphAnim>,
    layoutResult: TextLayoutResult,
    text: String,
    textColor: Color,
    fontSizePx: Float,
    config: TextAnimationConfig,
    nowMs: Long,
    typeface: Typeface = Typeface.DEFAULT,
    textScaleX: Float = 1f,
    textSkewX: Float = 0f,
    emojiTypeface: Typeface? = null
) {
    if (entering.isEmpty() || text.isEmpty()) return
    val easing = textAnimEasing(config.curve)
    val duration = config.characterDurationMs.toFloat().coerceAtLeast(60f)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        this.textScaleX = textScaleX
        this.textSkewX = textSkewX
    }

    for (item in entering) {
        if (item.index < 0 || item.endIndex > text.length || item.endIndex <= item.index) continue
        if (text.substring(item.index, item.endIndex) != item.glyph) continue
        val elapsed = nowMs - item.startMs
        if (elapsed < 0L || elapsed >= duration) continue
        val rawT = (elapsed.toFloat() / duration).coerceIn(0f, 1f)
        val p = easing.transform(rawT)

        val box = clusterBoundingBox(layoutResult, item.index, item.endIndex) ?: continue
        if (box.width <= 0f && box.height <= 0f) continue

        val slideY = if (config.slideFromAbove) -(1f - p) * 20.dp.toPx() else 0f
        val scale = if (config.growFromPoint) (0.05f + 0.95f * p).coerceIn(0.05f, 1.45f) else 1f
        val rot = if (config.rotateIn) (1f - p) * item.initialAngleDeg else 0f
        val alpha = (if (config.fromBlur) (0.25f + 0.75f * rawT.coerceIn(0f, 1f)) else rawT.coerceIn(0.15f, 1f)).coerceIn(0f, 1f)
        val blurPx = if (config.fromBlur) (1f - rawT) * 8.dp.toPx() else 0f

        val cx = box.center.x
        val cy = box.center.y + slideY
        if (item.isComplexScript) {
            val haloAlpha = (0.34f * (1f - rawT)).coerceIn(0f, 0.4f)
            if (haloAlpha > 0.01f) {
                val r = max(box.width, box.height) * (0.45f + 0.35f * p)
                drawCircle(
                    color = textColor.copy(alpha = haloAlpha),
                    radius = r.coerceAtLeast(8f),
                    center = Offset(cx, cy)
                )
            }
            continue
        }
        val baseline = runCatching {
            val line = layoutResult.getLineForOffset(item.index)
            layoutResult.getLineBaseline(line)
        }.getOrElse { box.bottom - fontSizePx * 0.18f }

        drawIntoCanvas { canvas ->
            paint.typeface = if (emojiTypeface != null && containsEmojiCodePoint(item.glyph)) emojiTypeface else typeface
            paint.color = textColor.copy(alpha = alpha).toArgb()
            paint.textSize = fontSizePx
            paint.maskFilter = if (blurPx > 0.75f) {
                BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
            } else {
                null
            }
            canvas.nativeCanvas.save()
            canvas.nativeCanvas.translate(cx, cy)
            canvas.nativeCanvas.rotate(rot)
            canvas.nativeCanvas.scale(scale, scale)
            canvas.nativeCanvas.translate(-cx, -box.center.y)
            canvas.nativeCanvas.drawText(item.glyph, box.left, baseline, paint)
            canvas.nativeCanvas.restore()
            paint.maskFilter = null
        }
    }
}

internal fun DrawScope.drawDeletedGhostGlyphs(
    ghosts: List<DeletedGhostGlyph>,
    nowMs: Long,
    typeface: Typeface = Typeface.DEFAULT,
    textScaleX: Float = 1f,
    textSkewX: Float = 0f,
    emojiTypeface: Typeface? = null
) {
    if (ghosts.isEmpty()) return
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        this.textScaleX = textScaleX
        this.textSkewX = textSkewX
    }
    for (g in ghosts) {
        val elapsed = nowMs - g.startMs
        if (elapsed < 0L || elapsed >= g.durationMs) continue
        val t = (elapsed.toFloat() / g.durationMs.toFloat()).coerceIn(0f, 1f)
        val alpha = (1f - t).pow(1.4f).coerceIn(0f, 1f)
        val yOffset = -t * 10f
        val scale = (1f - t * 0.2f).coerceAtLeast(0.75f)

        drawIntoCanvas { canvas ->
            paint.typeface = if (emojiTypeface != null && containsEmojiCodePoint(g.glyph)) emojiTypeface else typeface
            paint.color = g.color.copy(alpha = alpha).toArgb()
            paint.textSize = g.fontSizePx
            canvas.nativeCanvas.save()
            canvas.nativeCanvas.translate(g.rect.center.x, g.rect.center.y + yOffset)
            canvas.nativeCanvas.scale(scale, scale)
            canvas.nativeCanvas.translate(-g.rect.center.x, -g.rect.center.y)
            val baseline = g.rect.bottom - g.fontSizePx * 0.18f
            if (g.contextText.isNotEmpty() && g.startInContext < g.endInContext && g.endInContext <= g.contextText.length) {
                canvas.nativeCanvas.drawTextRun(
                    g.contextText,
                    g.startInContext,
                    g.endInContext,
                    0,
                    g.contextText.length,
                    g.rect.left,
                    baseline,
                    g.isRtl,
                    paint
                )
            } else {
                canvas.nativeCanvas.drawText(
                    g.glyph,
                    g.rect.left,
                    baseline,
                    paint
                )
            }
            canvas.nativeCanvas.restore()
        }
    }
}

internal fun DrawScope.drawLiquidSelection(
    layoutResult: TextLayoutResult,
    selection: TextRange,
    cursorColor: Color,
    config: TextAnimationConfig,
    nowMs: Long
) {
    if (selection.collapsed) return
    val start = min(selection.start, selection.end)
    val end = max(selection.start, selection.end)
    if (start >= end || end > layoutResult.layoutInput.text.length) return

    val pulse = if (config.liquidSelection) 0.96f + 0.04f * sin(nowMs / 260f) else 1f
    val startLine = layoutResult.getLineForOffset(start)
    val endLine = layoutResult.getLineForOffset(end)
    for (line in startLine..endLine) {
        val lineStartOffset = max(start, layoutResult.getLineStart(line))
        val lineEndOffset = min(end, layoutResult.getLineEnd(line, visibleEnd = true))
        val leftX = layoutResult.getHorizontalPosition(lineStartOffset, usePrimaryDirection = true)
        val rightX = layoutResult.getHorizontalPosition(lineEndOffset, usePrimaryDirection = true)
        val top = layoutResult.getLineTop(line) + 2f
        val bottom = layoutResult.getLineBottom(line) - 2f
        val rectLeft = min(leftX, rightX)
        val rectW = abs(rightX - leftX).coerceAtLeast(8f)
        val radius = if (config.liquidSelection) 9.dp.toPx() * pulse else 3.dp.toPx()
        drawRoundRect(
            color = cursorColor.copy(alpha = if (config.liquidSelection) 0.26f else 0.22f),
            topLeft = Offset(rectLeft - 2f, top),
            size = Size(rectW + 4f, max(12f, bottom - top)),
            cornerRadius = CornerRadius(radius, radius)
        )
        if (config.liquidSelection) {
            drawRoundRect(
                color = cursorColor.copy(alpha = 0.55f),
                topLeft = Offset(rectLeft - 2f, top),
                size = Size(rectW + 4f, max(12f, bottom - top)),
                cornerRadius = CornerRadius(radius, radius),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
    }
}

internal fun DrawScope.drawAnimatedCaretAndTrail(
    caretX: Float,
    caretTop: Float,
    caretBottom: Float,
    dxRemaining: Float,
    velocityX: Float,
    charWidthHintPx: Float,
    trailPoints: List<CaretTrailSample>,
    cursorColor: Color,
    config: TextAnimationConfig,
    lastEditMs: Long,
    nowMs: Long,
    isRtlCaret: Boolean = false
) {
    // 1. Cursor Trail (ring buffer of up to 6 recent cursor positions)
    if (config.cursorTrail && trailPoints.isNotEmpty()) {
        val recent = trailPoints.takeLast(6)
        recent.forEachIndexed { idx, pt ->
            val age = nowMs - pt.startMs
            if (age in 0L..320L) {
                val ageRatio = (1f - age / 320f).coerceIn(0f, 1f)
                val orderRatio = (idx + 1).toFloat() / recent.size.toFloat()
                val ratio = (ageRatio * 0.7f + orderRatio * 0.3f) * ageRatio
                val w = (2.2.dp.toPx() * (0.55f + 0.45f * ratio)).coerceAtLeast(1f)
                drawRoundRect(
                    color = pt.color.copy(alpha = (0.38f * ratio).coerceIn(0f, 0.45f)),
                    topLeft = Offset(pt.x - w / 2f, pt.topY + 2f),
                    size = Size(w, max(8f, pt.bottomY - pt.topY - 4f)),
                    cornerRadius = CornerRadius(w, w)
                )
            }
        }
    }

    // 2. Blinking Opacity (paused briefly right after typing)
    val msSinceEdit = (nowMs - lastEditMs).coerceAtLeast(0L)
    val blinkAlpha = if (msSinceEdit < 420L) {
        1f
    } else {
        val phase = ((msSinceEdit - 420L) % 1000L) / 1000f
        if (config.softBlinking) {
            0.22f + 0.78f * (0.5f + 0.5f * cos(phase * 2f * PI.toFloat()))
        } else {
            if (phase < 0.5f) 1f else 0f
        }
    }
    if (blinkAlpha <= 0.02f) return

    val h = max(8f, caretBottom - caretTop)
    val speedStretch = if (config.liquidCursor) {
        (abs(dxRemaining) * 0.35f + abs(velocityX) * 0.45f).coerceIn(0f, 14.dp.toPx())
    } else 0f
    val squeezeDelta = (speedStretch * 0.25f).coerceAtMost(h * 0.26f)
    val col = cursorColor.copy(alpha = blinkAlpha)

    when (config.cursorShape) {
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_THIN -> {
            val w = 1.5.dp.toPx() + speedStretch
            val squeezeH = (h - squeezeDelta).coerceAtLeast(6.dp.toPx())
            val yTop = caretTop + (h - squeezeH) / 2f
            drawRoundRect(
                color = col,
                topLeft = Offset(caretX - w / 2f, yTop),
                size = Size(w, squeezeH),
                cornerRadius = CornerRadius(w, w)
            )
        }
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_BOLD -> {
            val w = 4.dp.toPx() + speedStretch
            val squeezeH = (h - squeezeDelta).coerceAtLeast(6.dp.toPx())
            val yTop = caretTop + (h - squeezeH) / 2f
            drawRoundRect(
                color = col,
                topLeft = Offset(caretX - w / 2f, yTop),
                size = Size(w, squeezeH),
                cornerRadius = CornerRadius(w, w)
            )
        }
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_BLOCK -> {
            val w = max(charWidthHintPx, 8.dp.toPx()) + speedStretch * 0.6f
            val squeezeH = (h - squeezeDelta * 0.8f).coerceAtLeast(6.dp.toPx())
            val yTop = caretTop + (h - squeezeH) / 2f
            val blockLeft = if (isRtlCaret) (caretX - w).coerceAtLeast(0f) else caretX
            drawRoundRect(
                color = cursorColor.copy(alpha = blinkAlpha * 0.36f),
                topLeft = Offset(blockLeft, yTop),
                size = Size(w, squeezeH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            drawRoundRect(
                color = col.copy(alpha = blinkAlpha * 0.72f),
                topLeft = Offset(blockLeft, yTop),
                size = Size(w, squeezeH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_UNDERLINE -> {
            val w = max(charWidthHintPx * 1.05f, 12.dp.toPx()) + speedStretch * 0.8f
            val barH = 2.5.dp.toPx()
            val barLeft = if (isRtlCaret) (caretX - w).coerceAtLeast(0f) else caretX
            if (config.liquidCursor) {
                drawRoundRect(
                    color = cursorColor.copy(alpha = blinkAlpha * 0.30f),
                    topLeft = Offset(barLeft - 1.5.dp.toPx(), caretBottom - barH - 1.5.dp.toPx()),
                    size = Size(w + 3.dp.toPx(), barH + 3.dp.toPx()),
                    cornerRadius = CornerRadius(barH, barH)
                )
            }
            drawRoundRect(
                color = col,
                topLeft = Offset(barLeft, caretBottom - barH),
                size = Size(w, barH),
                cornerRadius = CornerRadius(barH, barH)
            )
        }
        else -> { // "normal"
            val w = 2.5.dp.toPx() + speedStretch
            val squeezeH = (h - squeezeDelta).coerceAtLeast(6.dp.toPx())
            val yTop = caretTop + (h - squeezeH) / 2f
            if (config.liquidCursor && speedStretch > 0.4f) {
                drawRoundRect(
                    color = cursorColor.copy(alpha = blinkAlpha * 0.24f),
                    topLeft = Offset(caretX - w * 0.75f, yTop - 1.dp.toPx()),
                    size = Size(w * 1.5f, squeezeH + 2.dp.toPx()),
                    cornerRadius = CornerRadius(w, w)
                )
            }
            drawRoundRect(
                color = col,
                topLeft = Offset(caretX - w / 2f, yTop),
                size = Size(w, squeezeH),
                cornerRadius = CornerRadius(w, w)
            )
        }
    }
}

private class MaskIndicesVisualTransformation(
    private val base: VisualTransformation,
    private val maskedRanges: List<IntRange>
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val baseTransformed = base.filter(text)
        if (maskedRanges.isEmpty()) return baseTransformed
        val origLen = baseTransformed.text.length
        val styled = buildAnnotatedString {
            append(baseTransformed.text)
            for (range in maskedRanges) {
                if (range.isEmpty()) continue
                val mappedStart = runCatching { baseTransformed.offsetMapping.originalToTransformed(range.first) }.getOrElse { range.first }
                val mappedEnd = runCatching { baseTransformed.offsetMapping.originalToTransformed(range.last + 1) }.getOrElse { range.last + 1 }
                val safeStart = mappedStart.coerceIn(0, origLen)
                val safeEnd = mappedEnd.coerceIn(safeStart, origLen)
                if (safeEnd > safeStart) {
                    addStyle(SpanStyle(brush = SolidColor(Color.Transparent), alpha = 0f), safeStart, safeEnd)
                }
            }
        }
        return TransformedText(styled, baseTransformed.offsetMapping)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is MaskIndicesVisualTransformation) return false
        return base == other.base && maskedRanges == other.maskedRanges
    }

    override fun hashCode(): Int = 31 * base.hashCode() + maskedRanges.hashCode()
}

/**
 * Shared animation state & decorator driver for [AnimatedTypingBasicTextField].
 */
private class BasicFieldAnimDriver(
    initialText: String,
    private val fontSizePx: Float,
    private val resolvedTextColor: Color,
    val config: TextAnimationConfig
) {
    var latestLayout by mutableStateOf<TextLayoutResult?>(null)
    var lastText by mutableStateOf(initialText)
    var lastLayoutSnapshot by mutableStateOf<TextLayoutResult?>(null)
    var innerOriginInRoot by mutableStateOf(Offset.Zero)
    var nextAnimId by mutableLongStateOf(1L)

    val enteringGlyphs = mutableStateListOf<EnteringGlyphAnim>()
    val deletedGhosts = mutableStateListOf<DeletedGhostGlyph>()
    val particles = mutableStateListOf<AnimParticle>()
    val trailPoints = mutableStateListOf<CaretTrailSample>()

    var nowMs by mutableLongStateOf(System.currentTimeMillis())
    var lastEditMs by mutableLongStateOf(0L)
    var rainbowCharStep by mutableIntStateOf(0)
    var animCaretX by mutableStateOf<Float?>(null)
    var caretVelX by mutableStateOf(0f)

    val animatedCursorTop = Animatable(0f)
    val animatedCursorHeight = Animatable(fontSizePx * 0.54f)
    val animatedBlockWidth = Animatable(fontSizePx * 0.56f)
    var hasInitializedVertCaret by mutableStateOf(false)
    var lastParaRtl by mutableStateOf<Boolean?>(null)

    fun onTextLayoutResult(res: TextLayoutResult) {
        latestLayout = res
        if (res.layoutInput.text.text == lastText) {
            lastLayoutSnapshot = res
        }
    }
}

@Composable
private fun rememberBasicFieldAnimDriver(
    text: String,
    selection: TextRange,
    isFocused: Boolean,
    textStyle: TextStyle,
    visualTransformation: VisualTransformation,
    sendBurstController: SendButtonBurstController?,
    animConfigOverride: TextAnimationConfig?
): Pair<BasicFieldAnimDriver, Color> {
    val config = rememberTextAnimationConfig(animConfigOverride)
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary
    val resolvedTextColor = if (textStyle.color != Color.Unspecified) textStyle.color else MaterialTheme.colorScheme.onSurface
    val fontSizePx = with(density) { (if (textStyle.fontSize.value > 0f) textStyle.fontSize else 16.sp).toPx() }

    val driver = remember(fontSizePx, resolvedTextColor, config) {
        BasicFieldAnimDriver(text, fontSizePx, resolvedTextColor, config)
    }

    val targetCursorColor = resolveCursorColor(config, primaryColor, accentColor, driver.rainbowCharStep)
    val animatedCursorColor by animateColorAsState(
        targetValue = targetCursorColor,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "basicCursorRainbowColor"
    )
    val liveCursorColor by rememberUpdatedState(animatedCursorColor)

    val lastBurstEpoch = remember { mutableLongStateOf(sendBurstController?.burstEpoch ?: 0L) }
    if (sendBurstController != null && sendBurstController.burstEpoch != lastBurstEpoch.longValue) {
        lastBurstEpoch.longValue = sendBurstController.burstEpoch
    }

    LaunchedEffect(text) {
        val oldText = driver.lastText
        val newText = text
        if (oldText == newText) return@LaunchedEffect
        val now = System.currentTimeMillis()
        driver.lastEditMs = now
        driver.rainbowCharStep++

        val minLen = min(oldText.length, newText.length)
        var rawPrefix = 0
        while (rawPrefix < minLen && oldText[rawPrefix] == newText[rawPrefix]) rawPrefix++
        var rawSuffix = 0
        val maxRawSuffix = minLen - rawPrefix
        while (rawSuffix < maxRawSuffix && oldText[oldText.length - 1 - rawSuffix] == newText[newText.length - 1 - rawSuffix]) {
            rawSuffix++
        }
        val (prefix, suffix) = alignDiffBoundsToGraphemes(oldText, newText, rawPrefix, rawSuffix)

        val removedLen = oldText.length - prefix - suffix
        val addedLen = newText.length - prefix - suffix

        if (config.hapticFeedback && (addedLen > 0 || removedLen > 0)) {
            runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
        }

        val charAnimEnabled = config.fromBlur || config.slideFromAbove || config.growFromPoint || config.rotateIn
        if (addedLen > 0 && charAnimEnabled && visualTransformation !is PasswordVisualTransformation) {
            val endIdx = newText.length - suffix
            for (slice in graphemeSlicesInRange(newText, prefix, endIdx)) {
                val id = driver.nextAnimId++
                driver.enteringGlyphs.add(
                    EnteringGlyphAnim(
                        id = id,
                        index = slice.start,
                        endIndex = slice.end,
                        glyph = slice.glyph,
                        startMs = now,
                        initialAngleDeg = -26f,
                        isComplexScript = isComplexShapingGlyph(slice.glyph)
                    )
                )
            }
        }

        val wasClearedBySend = newText.isEmpty() && oldText.isNotEmpty() &&
            sendBurstController != null &&
            sendBurstController.pendingBurstText.isNotEmpty() &&
            config.scatter && config.burstIntoSendButton

        val oldLayout = driver.lastLayoutSnapshot ?: driver.latestLayout
        if (removedLen > 0 && oldLayout != null) {
            val endDel = oldText.length - suffix
            val deletedSlices = graphemeSlicesInRange(oldText, prefix, endDel)
            if (wasClearedBySend && sendBurstController != null) {
                val boxes = buildList {
                    for (slice in deletedSlices) {
                        if (!isWhitespaceCluster(slice.glyph)) {
                            val b = clusterBoundingBox(oldLayout, slice.start, slice.end) ?: continue
                            add(
                                slice.glyph to Rect(
                                    b.left + driver.innerOriginInRoot.x,
                                    b.top + driver.innerOriginInRoot.y,
                                    b.right + driver.innerOriginInRoot.x,
                                    b.bottom + driver.innerOriginInRoot.y
                                )
                            )
                        }
                    }
                }
                sendBurstController.emitBurstFromBoxes(boxes, config, resolvedTextColor)
                sendBurstController.pendingBurstText = ""
            } else {
                val sendLocalTarget = sendBurstController?.sendButtonCenterInRoot?.let {
                    Offset(it.x - driver.innerOriginInRoot.x, it.y - driver.innerOriginInRoot.y)
                }
                for (slice in deletedSlices) {
                    val b = clusterBoundingBox(oldLayout, slice.start, slice.end) ?: continue
                    val (ctxText, ctxStart, ctxEnd) = lineContextForSlice(oldText, slice.start, slice.end)
                    val rtlSlice = isOffsetRtl(oldLayout, slice.end)
                    if (config.fadeOut && !isWhitespaceCluster(slice.glyph)) {
                        driver.deletedGhosts.add(
                            DeletedGhostGlyph(
                                id = driver.nextAnimId++,
                                glyph = slice.glyph,
                                rect = b,
                                fontSizePx = fontSizePx,
                                color = resolvedTextColor,
                                startMs = now,
                                durationMs = (config.characterDurationMs * 0.9f).toLong().coerceAtLeast(140L),
                                contextText = ctxText,
                                startInContext = ctxStart,
                                endInContext = ctxEnd,
                                isRtl = rtlSlice
                            )
                        )
                    }
                    spawnCharParticles(
                        targetList = driver.particles,
                        glyph = slice.glyph,
                        box = b,
                        config = config,
                        baseColor = resolvedTextColor,
                        nowMs = now,
                        nextId = { driver.nextAnimId++ },
                        burstTarget = if (driver.particles.size < 36) sendLocalTarget else null,
                        contextText = ctxText,
                        startInContext = ctxStart,
                        endInContext = ctxEnd,
                        isRtl = rtlSlice
                    )
                }
            }
        }

        driver.lastText = newText
    }

    val liveSelection by rememberUpdatedState(selection)
    val liveConfig by rememberUpdatedState(config)
    val liveLayout by rememberUpdatedState(driver.latestLayout)

    val caretTarget = remember(driver.latestLayout, text, selection.start, fontSizePx) {
        driver.latestLayout?.let {
            computeGlyphAwareCaretTarget(it, text, selection.start, fontSizePx * 0.56f)
        }
    }

    LaunchedEffect(caretTarget, config.smoothCursor, config.cursorSpeed) {
        val target = caretTarget ?: return@LaunchedEffect
        if (!driver.hasInitializedVertCaret || !config.smoothCursor) {
            driver.animatedCursorTop.snapTo(target.top)
            driver.animatedCursorHeight.snapTo(target.height)
            driver.animatedBlockWidth.snapTo(target.blockWidth)
            driver.hasInitializedVertCaret = true
        } else {
            val springSpec = spring<Float>(
                dampingRatio = 0.80f,
                stiffness = cursorSpringStiffness(config.cursorSpeed)
            )
            launch { driver.animatedCursorTop.animateTo(target.top, springSpec) }
            launch { driver.animatedCursorHeight.animateTo(target.height, springSpec) }
            launch { driver.animatedBlockWidth.animateTo(target.blockWidth, springSpec) }
        }
    }

    val hasActiveAnims = driver.enteringGlyphs.isNotEmpty() ||
        driver.deletedGhosts.isNotEmpty() ||
        driver.particles.isNotEmpty() ||
        driver.trailPoints.isNotEmpty() ||
        isFocused

    LaunchedEffect(hasActiveAnims) {
        if (!hasActiveAnims) return@LaunchedEffect
        var prevTick = System.currentTimeMillis()
        while (hasActiveAnims) {
            withFrameMillis {
                val t = System.currentTimeMillis()
                val dtMs = (t - prevTick).coerceIn(1L, 50L)
                prevTick = t
                driver.nowMs = t

                val cfg = liveConfig
                val curSel = liveSelection
                val layout = liveLayout

                val charDur = cfg.characterDurationMs.toLong()
                driver.enteringGlyphs.removeAll { t - it.startMs >= charDur }
                driver.deletedGhosts.removeAll { t - it.startMs >= it.durationMs }
                driver.particles.removeAll { t - it.startMs >= it.lifetimeMs }
                driver.trailPoints.removeAll { t - it.startMs >= 320L }

                if (layout != null && isFocused) {
                    val safeIdx = curSel.start.coerceIn(0, layout.layoutInput.text.length)
                    val targetRect = runCatching { layout.getCursorRect(safeIdx) }.getOrNull()
                    if (targetRect != null) {
                        val tx = targetRect.left
                        val curLine = runCatching { layout.getLineForOffset(safeIdx) }.getOrElse { 0 }
                        val curParaRtl = runCatching { layout.getParagraphDirection(curLine) == ResolvedTextDirection.Rtl }.getOrElse { false }
                        val prevParaRtl = driver.lastParaRtl
                        driver.lastParaRtl = curParaRtl
                        val prevX = driver.animCaretX
                        val curTop = driver.animatedCursorTop.value
                        val curBot = curTop + driver.animatedCursorHeight.value
                        if (prevX == null || !cfg.smoothCursor || (prevParaRtl != null && prevParaRtl != curParaRtl)) {
                            driver.animCaretX = tx
                            driver.caretVelX = 0f
                        } else {
                            val durMs = cfg.cursorDurationMs.toFloat().coerceAtLeast(16f)
                            val lerpFactor = (dtMs.toFloat() / durMs * 3.0f).coerceIn(0.08f, 1f)
                            val nextX = prevX + (tx - prevX) * lerpFactor
                            driver.caretVelX = nextX - prevX
                            if (cfg.cursorTrail && (abs(driver.caretVelX) > 0.8f || abs(tx - prevX) > 2f)) {
                                driver.trailPoints.add(
                                    CaretTrailSample(
                                        x = nextX,
                                        topY = curTop,
                                        bottomY = curBot,
                                        startMs = t,
                                        color = liveCursorColor
                                    )
                                )
                                while (driver.trailPoints.size > 6) {
                                    driver.trailPoints.removeAt(0)
                                }
                            }
                            driver.animCaretX = nextX
                        }
                    }
                }
            }
        }
    }

    return driver to animatedCursorColor
}

@Composable
private fun AnimatedBasicFieldInnerBox(
    driver: BasicFieldAnimDriver,
    animatedCursorColor: Color,
    text: String,
    selection: TextRange,
    isFocused: Boolean,
    singleLine: Boolean,
    textStyle: TextStyle,
    typeface: Typeface,
    textScaleX: Float,
    textSkewX: Float,
    emojiTypeface: Typeface?,
    rawInner: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val resolvedTextColor = if (textStyle.color != Color.Unspecified) textStyle.color else MaterialTheme.colorScheme.onSurface
    val fontSizePx = with(density) { (if (textStyle.fontSize.value > 0f) textStyle.fontSize else 16.sp).toPx() }
    Box(
        modifier = Modifier
            .onGloballyPositioned { coords ->
                driver.innerOriginInRoot = coords.positionInRoot()
            }
            .drawWithContent {
                driver.latestLayout?.let { layout ->
                    if (!selection.collapsed) {
                        drawLiquidSelection(layout, selection, animatedCursorColor, driver.config, driver.nowMs)
                    }
                }
                drawContent()
                driver.latestLayout?.let { layout ->
                    if (driver.enteringGlyphs.isNotEmpty()) {
                        drawEnteringGlyphs(driver.enteringGlyphs, layout, text, resolvedTextColor, fontSizePx, driver.config, driver.nowMs, typeface, textScaleX, textSkewX, emojiTypeface)
                    }
                    if (driver.deletedGhosts.isNotEmpty()) {
                        drawDeletedGhostGlyphs(driver.deletedGhosts, driver.nowMs, typeface, textScaleX, textSkewX, emojiTypeface)
                    }
                    if (driver.particles.isNotEmpty()) {
                        drawDeletionParticles(driver.particles, driver.nowMs, typeface = typeface, textScaleX = textScaleX, textSkewX = textSkewX, emojiTypeface = emojiTypeface)
                    }
                    if (isFocused) {
                        val safeIdx = selection.start.coerceIn(0, layout.layoutInput.text.length)
                        val targetRect = runCatching { layout.getCursorRect(safeIdx) }.getOrNull()
                        val rawTargetX = targetRect?.left ?: 0f
                        val hScrollOffset = when {
                            !singleLine -> 0f
                            rawTargetX > size.width -> rawTargetX - size.width + 4.dp.toPx()
                            rawTargetX < 0f -> rawTargetX - 4.dp.toPx()
                            else -> 0f
                        }
                        val cx = ((driver.animCaretX ?: rawTargetX) - hScrollOffset).coerceIn(0f, max(0f, size.width - 2f))
                        val fallbackBottom = targetRect?.let { it.top + it.height * 0.84f } ?: max(fontSizePx * 0.84f, size.height - 2f)
                        val ct = if (driver.hasInitializedVertCaret) driver.animatedCursorTop.value else (fallbackBottom - fontSizePx * 0.54f)
                        val cb = if (driver.hasInitializedVertCaret) (driver.animatedCursorTop.value + driver.animatedCursorHeight.value) else fallbackBottom
                        val dxRemaining = rawTargetX - (driver.animCaretX ?: rawTargetX)
                        drawAnimatedCaretAndTrail(
                            caretX = cx,
                            caretTop = ct,
                            caretBottom = cb,
                            dxRemaining = dxRemaining,
                            velocityX = driver.caretVelX,
                            charWidthHintPx = driver.animatedBlockWidth.value,
                            trailPoints = driver.trailPoints.map { it.copy(x = it.x - hScrollOffset) },
                            cursorColor = animatedCursorColor,
                            config = driver.config,
                            lastEditMs = driver.lastEditMs,
                            nowMs = driver.nowMs,
                            isRtlCaret = isOffsetRtl(layout, safeIdx)
                        )
                    }
                }
            }
    ) {
        rawInner()
    }
}

/**
 * Full pixel-exact per-character Text Animation wrapper around [BasicTextField] (`String` state).
 * Renders a completely standard [BasicTextField] when Text Animation is disabled.
 */
@Composable
fun AnimatedTypingBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(Color.Unspecified),
    sendBurstController: SendButtonBurstController? = null,
    animConfigOverride: TextAnimationConfig? = null,
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit = { it() }
) {
    val config = rememberTextAnimationConfig(animConfigOverride)
    if (!config.enabled) {
        val resolvedBrush = if (cursorBrush == SolidColor(Color.Unspecified)) {
            SolidColor(MaterialTheme.colorScheme.primary)
        } else {
            cursorBrush
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            visualTransformation = visualTransformation,
            onTextLayout = onTextLayout,
            interactionSource = interactionSource,
            cursorBrush = resolvedBrush,
            decorationBox = decorationBox
        )
        return
    }

    var tfv by remember { mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length))) }
    LaunchedEffect(value) {
        if (value != tfv.text) {
            val prevCursor = tfv.selection.start.coerceIn(0, value.length)
            val newCursor = if (value.isEmpty()) 0 else value.length.coerceAtMost(prevCursor + max(0, value.length - tfv.text.length))
            tfv = TextFieldValue(
                text = value,
                selection = TextRange(if (value.length > tfv.text.length && tfv.text.isEmpty()) value.length else newCursor)
            )
        }
    }
    AnimatedTypingBasicTextField(
        value = tfv,
        onValueChange = { updated ->
            tfv = updated
            if (updated.text != value) {
                onValueChange(updated.text)
            }
        },
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        sendBurstController = sendBurstController,
        animConfigOverride = animConfigOverride,
        decorationBox = decorationBox
    )
}

/**
 * Full pixel-exact per-character Text Animation wrapper around [BasicTextField] ([TextFieldValue] state).
 * Renders a completely standard [BasicTextField] when Text Animation is disabled.
 */
@Composable
fun AnimatedTypingBasicTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(Color.Unspecified),
    sendBurstController: SendButtonBurstController? = null,
    animConfigOverride: TextAnimationConfig? = null,
    decorationBox: @Composable (innerTextField: @Composable () -> Unit) -> Unit = { it() }
) {
    val config = rememberTextAnimationConfig(animConfigOverride)
    val textVisuals = rememberResolvedTextVisuals(textStyle)
    val effectiveTextStyle = textVisuals.style
    if (!config.enabled) {
        val resolvedBrush = if (cursorBrush == SolidColor(Color.Unspecified)) {
            SolidColor(MaterialTheme.colorScheme.primary)
        } else {
            cursorBrush
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            visualTransformation = visualTransformation,
            onTextLayout = onTextLayout,
            interactionSource = interactionSource,
            cursorBrush = resolvedBrush,
            decorationBox = decorationBox
        )
        return
    }

    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isFocused by resolvedInteraction.collectIsFocusedAsState()

    val (driver, animatedCursorColor) = rememberBasicFieldAnimDriver(
        text = value.text,
        selection = value.selection,
        isFocused = isFocused,
        textStyle = effectiveTextStyle,
        visualTransformation = visualTransformation,
        sendBurstController = sendBurstController,
        animConfigOverride = animConfigOverride
    )

    val activeMaskedRanges = remember(driver.enteringGlyphs.size, driver.nowMs, driver.config.characterDurationMs) {
        driver.enteringGlyphs
            .filter { !it.isComplexScript && driver.nowMs - it.startMs < driver.config.characterDurationMs && it.endIndex > it.index }
            .map { it.index until it.endIndex }
    }
    val effectiveVisualTransform = remember(visualTransformation, activeMaskedRanges) {
        if (activeMaskedRanges.isEmpty() || visualTransformation is PasswordVisualTransformation) {
            visualTransformation
        } else {
            MaskIndicesVisualTransformation(visualTransformation, activeMaskedRanges)
        }
    }

    BasicTextField(
        value = value,
        onValueChange = { updated ->
            if (updated.selection != value.selection) {
                driver.lastEditMs = System.currentTimeMillis()
            }
            onValueChange(updated)
        },
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = effectiveTextStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        visualTransformation = effectiveVisualTransform,
        onTextLayout = { res ->
            driver.onTextLayoutResult(res)
            onTextLayout(res)
        },
        interactionSource = resolvedInteraction,
        cursorBrush = SolidColor(Color.Transparent),
        decorationBox = { rawInner ->
            val wrappedInner: @Composable () -> Unit = {
                AnimatedBasicFieldInnerBox(
                    driver = driver,
                    animatedCursorColor = animatedCursorColor,
                    text = value.text,
                    selection = value.selection,
                    isFocused = isFocused,
                    singleLine = singleLine,
                    textStyle = effectiveTextStyle,
                    typeface = textVisuals.typeface,
                    textScaleX = textVisuals.textScaleX,
                    textSkewX = textVisuals.textSkewX,
                    emojiTypeface = textVisuals.emojiTypeface,
                    rawInner = rawInner
                )
            }
            decorationBox(wrappedInner)
        }
    )
}

/**
 * Drop-in Material 3 [TextField] wrapper adding Text Animation entrance shimmer, deletion particles,
 * haptic ticks, and liquid/rainbow cursor halo without altering M3 decoration behavior.
 */
@Composable
fun AnimatedTypingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = TextFieldDefaults.shape,
    colors: TextFieldColors = TextFieldDefaults.colors()
) {
    val config = rememberTextAnimationConfig()
    val effectiveTextStyle = rememberResolvedTextVisuals(textStyle).style
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    if (!config.enabled) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = resolvedInteraction,
            shape = shape,
            colors = colors
        )
        return
    }

    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    AnimatedTypingFieldOverlay(
        text = value,
        isFocused = isFocused,
        textStyle = effectiveTextStyle,
        hasLeadingIcon = leadingIcon != null,
        hasLabel = label != null
    ) { animMod ->
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(animMod),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = resolvedInteraction,
            shape = shape,
            colors = colors
        )
    }
}

/**
 * Drop-in Material 3 [OutlinedTextField] wrapper adding Text Animation deletion particles,
 * typing haptics, and liquid/rainbow caret feedback while keeping all M3 outline/label/password features intact.
 */
@Composable
fun AnimatedTypingOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    val config = rememberTextAnimationConfig()
    val effectiveTextStyle = rememberResolvedTextVisuals(textStyle).style
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    if (!config.enabled) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = resolvedInteraction,
            shape = shape,
            colors = colors
        )
        return
    }

    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    AnimatedTypingFieldOverlay(
        text = value,
        isFocused = isFocused,
        textStyle = effectiveTextStyle,
        hasLeadingIcon = leadingIcon != null,
        hasLabel = label != null
    ) { animMod ->
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(animMod),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = resolvedInteraction,
            shape = shape,
            colors = colors
        )
    }
}

/**
 * [TextFieldValue] overload of [AnimatedTypingOutlinedTextField].
 */
@Composable
fun AnimatedTypingOutlinedTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    prefix: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    supportingText: @Composable (() -> Unit)? = null,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = OutlinedTextFieldDefaults.colors()
) {
    val config = rememberTextAnimationConfig()
    val effectiveTextStyle = rememberResolvedTextVisuals(textStyle).style
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    if (!config.enabled) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = resolvedInteraction,
            shape = shape,
            colors = colors
        )
        return
    }

    val isFocused by resolvedInteraction.collectIsFocusedAsState()
    AnimatedTypingFieldOverlay(
        text = value.text,
        isFocused = isFocused,
        textStyle = effectiveTextStyle,
        hasLeadingIcon = leadingIcon != null,
        hasLabel = label != null
    ) { animMod ->
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.then(animMod),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = effectiveTextStyle,
            label = label,
            placeholder = placeholder,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            prefix = prefix,
            suffix = suffix,
            supportingText = supportingText,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            interactionSource = resolvedInteraction,
            shape = shape,
            colors = colors
        )
    }
}

@Composable
private fun AnimatedTypingFieldOverlay(
    text: String,
    isFocused: Boolean,
    textStyle: TextStyle,
    hasLeadingIcon: Boolean,
    hasLabel: Boolean,
    content: @Composable (Modifier) -> Unit
) {
    val config = rememberTextAnimationConfig()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val textMeasurer = rememberTextMeasurer()
    val textVisuals = rememberResolvedTextVisuals(textStyle)
    val effectiveStyle = textVisuals.style
    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = MaterialTheme.colorScheme.tertiary
    val inkColor = if (effectiveStyle.color != Color.Unspecified) effectiveStyle.color else MaterialTheme.colorScheme.onSurface

    var prevText by remember { mutableStateOf(text) }
    var nextId by remember { mutableLongStateOf(1L) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var lastPopMs by remember { mutableLongStateOf(0L) }
    var rainbowCharStep by remember { mutableIntStateOf(0) }
    var popPoint by remember { mutableStateOf(Offset.Zero) }
    var boxWidthPx by remember { mutableStateOf(300f) }
    var boxHeightPx by remember { mutableStateOf(56f) }
    val particles = remember { mutableStateListOf<AnimParticle>() }

    val targetFieldColor = resolveCursorColor(config, primaryColor, accentColor, rainbowCharStep)
    val animatedFieldColor by animateColorAsState(
        targetValue = targetFieldColor,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "fieldRainbowColor"
    )

    LaunchedEffect(text) {
        if (text == prevText) return@LaunchedEffect
        val now = System.currentTimeMillis()
        val old = prevText
        prevText = text
        rainbowCharStep++

        if (config.hapticFeedback) {
            runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
        }

        val lastLine = text.substringAfterLast('\n')
        val measured = runCatching {
            textMeasurer.measure(AnnotatedString(lastLine.ifEmpty { " " }), style = effectiveStyle)
        }.getOrNull()
        val densityScale = density.density
        val startOffsetPx = (if (hasLeadingIcon) 48f else 16f) * densityScale
        val measuredWidth = measured?.size?.width?.toFloat() ?: 0f
        val isRtlLine = textHasStrongRtl(lastLine) || (lastLine.isBlank() && layoutDirection == LayoutDirection.Rtl)
        val rawX = if (isRtlLine) {
            boxWidthPx - 16f * densityScale - measuredWidth
        } else {
            startOffsetPx + measuredWidth
        }
        val minBound = min(startOffsetPx, max(16f * densityScale, boxWidthPx - 48f))
        val maxBound = max(startOffsetPx + 8f, boxWidthPx - 48f)
        val cx = rawX.coerceIn(minBound, maxBound)
        val cy = if (hasLabel) boxHeightPx * 0.54f else boxHeightPx * 0.50f

        if (text.length > old.length) {
            lastPopMs = now
            popPoint = Offset(cx, cy)
        } else if (text.length < old.length && old.isNotEmpty()) {
            val allSlices = graphemeSlicesInRange(old, 0, old.length)
            val removed = allSlices.takeLast(min(4, max(1, (old.length - text.length))))
            removed.forEachIndexed { idx, slice ->
                val (ctxText, ctxStart, ctxEnd) = lineContextForSlice(old, slice.start, slice.end)
                spawnCharParticles(
                    targetList = particles,
                    glyph = slice.glyph,
                    box = Rect(cx - idx * 8f, cy - 12f, cx + 10f, cy + 14f),
                    config = config,
                    baseColor = inkColor,
                    nowMs = now,
                    nextId = { nextId++ },
                    contextText = ctxText,
                    startInContext = ctxStart,
                    endInContext = ctxEnd,
                    isRtl = textHasStrongRtl(ctxText) || layoutDirection == LayoutDirection.Rtl
                )
            }
        }
    }

    val animateLoop = particles.isNotEmpty() || (nowMs - lastPopMs < config.characterDurationMs)
    LaunchedEffect(animateLoop, lastPopMs) {
        if (!animateLoop) return@LaunchedEffect
        while (particles.isNotEmpty() || System.currentTimeMillis() - lastPopMs < config.characterDurationMs) {
            withFrameMillis {
                val t = System.currentTimeMillis()
                nowMs = t
                particles.removeAll { t - it.startMs >= it.lifetimeMs }
            }
        }
    }

    content(
        Modifier
            .onGloballyPositioned { coords ->
                boxWidthPx = coords.size.width.toFloat()
                boxHeightPx = coords.size.height.toFloat()
            }
            .drawWithContent {
                drawContent()
                val elapsedPop = nowMs - lastPopMs
                if (isFocused && elapsedPop in 0L..config.characterDurationMs.toLong() &&
                    (config.growFromPoint || config.fromBlur)
                ) {
                    val t = 1f - (elapsedPop.toFloat() / config.characterDurationMs.toFloat()).coerceIn(0f, 1f)
                    drawCircle(
                        color = animatedFieldColor.copy(alpha = 0.25f * t),
                        radius = 12.dp.toPx() * (1.2f - 0.5f * t),
                        center = popPoint
                    )
                }
                if (particles.isNotEmpty()) {
                    drawDeletionParticles(
                        particles,
                        nowMs,
                        typeface = textVisuals.typeface,
                        textScaleX = textVisuals.textScaleX,
                        textSkewX = textVisuals.textSkewX
                    )
                }
            }
    )
}

/**
 * Live per-character animated preview & display canvas used by `TextAnimationScreen` preview box.
 * When `config.enabled` is false, renders completely normal plain text and standard blinking cursor.
 */
@Composable
fun AnimatedTypingPreviewCanvas(
    text: String,
    selection: TextRange = TextRange(text.length),
    config: TextAnimationConfig,
    textStyle: TextStyle,
    textColor: Color,
    primaryColor: Color,
    accentColor: Color,
    isSendBurstDemoActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val textVisuals = rememberResolvedTextVisuals(textStyle)
    val effectiveStyle = textVisuals.style
    val fontSizePx = with(density) { (if (effectiveStyle.fontSize.value > 0f) effectiveStyle.fontSize else 18.sp).toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
    ) {
        val maxWidthPx = with(density) { maxWidth.roundToPx() }.coerceAtLeast(120)
        val layoutResult = remember(text, effectiveStyle, maxWidthPx, textMeasurer) {
            textMeasurer.measure(
                text = AnnotatedString(text),
                style = effectiveStyle,
                constraints = Constraints(maxWidth = maxWidthPx)
            )
        }

        var prevText by remember { mutableStateOf(text) }
        var prevLayout by remember { mutableStateOf(layoutResult) }
        var nextId by remember { mutableLongStateOf(1L) }

        val enteringGlyphs = remember { mutableStateListOf<EnteringGlyphAnim>() }
        val deletedGhosts = remember { mutableStateListOf<DeletedGhostGlyph>() }
        val particles = remember { mutableStateListOf<AnimParticle>() }
        val trailPoints = remember { mutableStateListOf<CaretTrailSample>() }

        var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
        var lastEditMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
        var rainbowCharStep by remember { mutableIntStateOf(0) }
        var animCaretX by remember { mutableStateOf(0f) }
        var caretVelX by remember { mutableStateOf(0f) }
        var sendBurstDot by remember { mutableStateOf<Offset?>(null) }

        val animatedCursorTop = remember { Animatable(0f) }
        val animatedCursorHeight = remember { Animatable(fontSizePx * 0.54f) }
        val animatedBlockWidth = remember { Animatable(fontSizePx * 0.56f) }
        var hasInitializedVertCaret by remember { mutableStateOf(false) }

        val targetCursorColor = resolveCursorColor(config, primaryColor, accentColor, rainbowCharStep)
        val animatedCursorColor by animateColorAsState(
            targetValue = targetCursorColor,
            animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
            label = "previewCursorRainbowColor"
        )
        val liveCursorColor by rememberUpdatedState(animatedCursorColor)

        val liveLayout by rememberUpdatedState(layoutResult)
        val liveSelection by rememberUpdatedState(selection)
        val liveConfig by rememberUpdatedState(config)

        val caretTarget = remember(layoutResult, text, selection.start, fontSizePx) {
            computeGlyphAwareCaretTarget(layoutResult, text, selection.start, fontSizePx * 0.56f)
        }

        LaunchedEffect(config.enabled) {
            if (!config.enabled) {
                enteringGlyphs.clear()
                deletedGhosts.clear()
                particles.clear()
                trailPoints.clear()
            }
        }

        LaunchedEffect(caretTarget, config.enabled, config.smoothCursor, config.cursorSpeed) {
            val target = caretTarget ?: return@LaunchedEffect
            if (!hasInitializedVertCaret || !config.enabled || !config.smoothCursor) {
                animatedCursorTop.snapTo(target.top)
                animatedCursorHeight.snapTo(target.height)
                animatedBlockWidth.snapTo(target.blockWidth)
                hasInitializedVertCaret = true
            } else {
                val springSpec = spring<Float>(
                    dampingRatio = 0.80f,
                    stiffness = cursorSpringStiffness(config.cursorSpeed)
                )
                launch { animatedCursorTop.animateTo(target.top, springSpec) }
                launch { animatedCursorHeight.animateTo(target.height, springSpec) }
                launch { animatedBlockWidth.animateTo(target.blockWidth, springSpec) }
            }
        }

        LaunchedEffect(selection) {
            lastEditMs = System.currentTimeMillis()
        }

        LaunchedEffect(text, config.enabled) {
            val old = prevText
            if (old == text) return@LaunchedEffect
            val now = System.currentTimeMillis()
            lastEditMs = now
            if (!config.enabled) {
                prevText = text
                prevLayout = layoutResult
                return@LaunchedEffect
            }
            rainbowCharStep++

            val minLen = min(old.length, text.length)
            var rawPrefix = 0
            while (rawPrefix < minLen && old[rawPrefix] == text[rawPrefix]) rawPrefix++
            var rawSuffix = 0
            val maxRawSuffix = minLen - rawPrefix
            while (rawSuffix < maxRawSuffix && old[old.length - 1 - rawSuffix] == text[text.length - 1 - rawSuffix]) {
                rawSuffix++
            }
            val (prefix, suffix) = alignDiffBoundsToGraphemes(old, text, rawPrefix, rawSuffix)

            val removed = old.length - prefix - suffix
            val added = text.length - prefix - suffix
            if (added > 0) {
                val endIdx = text.length - suffix
                for (slice in graphemeSlicesInRange(text, prefix, endIdx)) {
                    val id = nextId++
                    enteringGlyphs.add(
                        EnteringGlyphAnim(
                            id = id,
                            index = slice.start,
                            endIndex = slice.end,
                            glyph = slice.glyph,
                            startMs = now,
                            initialAngleDeg = -26f,
                            isComplexScript = isComplexShapingGlyph(slice.glyph)
                        )
                    )
                }
            }
            if (removed > 0) {
                val endDel = old.length - suffix
                val sendTarget = if (isSendBurstDemoActive && config.burstIntoSendButton && sendBurstDot != null) sendBurstDot else null
                for (slice in graphemeSlicesInRange(old, prefix, endDel)) {
                    val b = clusterBoundingBox(prevLayout, slice.start, slice.end) ?: continue
                    val (ctxText, ctxStart, ctxEnd) = lineContextForSlice(old, slice.start, slice.end)
                    val rtlSlice = isOffsetRtl(prevLayout, slice.end)
                    if (config.fadeOut && !isWhitespaceCluster(slice.glyph)) {
                        deletedGhosts.add(
                            DeletedGhostGlyph(
                                id = nextId++,
                                glyph = slice.glyph,
                                rect = b,
                                fontSizePx = fontSizePx,
                                color = textColor,
                                startMs = now,
                                durationMs = (config.characterDurationMs * 0.9f).toLong().coerceAtLeast(140L),
                                contextText = ctxText,
                                startInContext = ctxStart,
                                endInContext = ctxEnd,
                                isRtl = rtlSlice
                            )
                        )
                    }
                    spawnCharParticles(
                        targetList = particles,
                        glyph = slice.glyph,
                        box = b,
                        config = config,
                        baseColor = textColor,
                        nowMs = now,
                        nextId = { nextId++ },
                        burstTarget = sendTarget,
                        contextText = ctxText,
                        startInContext = ctxStart,
                        endInContext = ctxEnd,
                        isRtl = rtlSlice
                    )
                }
            }
            prevText = text
            prevLayout = layoutResult
        }

        LaunchedEffect(Unit) {
            var prevTick = System.currentTimeMillis()
            while (true) {
                withFrameMillis {
                    val t = System.currentTimeMillis()
                    val dt = (t - prevTick).coerceIn(1L, 50L)
                    prevTick = t
                    nowMs = t

                    val cfg = liveConfig
                    val layout = liveLayout
                    val sel = liveSelection

                    if (!cfg.enabled) {
                        val safeIdx = sel.start.coerceIn(0, layout.layoutInput.text.length)
                        val targetRect = runCatching { layout.getCursorRect(safeIdx) }.getOrNull()
                        if (targetRect != null) {
                            animCaretX = targetRect.left
                            caretVelX = 0f
                        }
                        return@withFrameMillis
                    }

                    val charDur = cfg.characterDurationMs.toLong()
                    enteringGlyphs.removeAll { t - it.startMs >= charDur }
                    deletedGhosts.removeAll { t - it.startMs >= it.durationMs }
                    particles.removeAll { t - it.startMs >= it.lifetimeMs }
                    trailPoints.removeAll { t - it.startMs >= 320L }

                    val safeIdx = sel.start.coerceIn(0, layout.layoutInput.text.length)
                    val targetRect = runCatching { layout.getCursorRect(safeIdx) }.getOrNull()
                    if (targetRect != null) {
                        val curTop = animatedCursorTop.value
                        val curBot = curTop + animatedCursorHeight.value
                        if (!cfg.smoothCursor) {
                            animCaretX = targetRect.left
                            caretVelX = 0f
                        } else {
                            val durMs = cfg.cursorDurationMs.toFloat().coerceAtLeast(16f)
                            val factor = (dt.toFloat() / durMs * 3.0f).coerceIn(0.08f, 1f)
                            val nx = animCaretX + (targetRect.left - animCaretX) * factor
                            caretVelX = nx - animCaretX
                            if (cfg.cursorTrail && (abs(caretVelX) > 0.8f || abs(targetRect.left - animCaretX) > 2f)) {
                                trailPoints.add(
                                    CaretTrailSample(
                                        x = nx,
                                        topY = curTop,
                                        bottomY = curBot,
                                        startMs = t,
                                        color = liveCursorColor
                                    )
                                )
                                while (trailPoints.size > 6) {
                                    trailPoints.removeAt(0)
                                }
                            }
                            animCaretX = nx
                        }
                    }
                }
            }
        }

        val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }

        Canvas(modifier = Modifier.matchParentSize()) {
            sendBurstDot = Offset(size.width - 14.dp.toPx(), size.height - 14.dp.toPx())

            if (!config.enabled) {
                // Normal non-animated preview rendering
                if (!selection.collapsed) {
                    val start = min(selection.start, selection.end)
                    val end = max(selection.start, selection.end)
                    if (start < end && end <= layoutResult.layoutInput.text.length) {
                        val startLine = layoutResult.getLineForOffset(start)
                        val endLine = layoutResult.getLineForOffset(end)
                        for (line in startLine..endLine) {
                            val lStart = max(start, layoutResult.getLineStart(line))
                            val lEnd = min(end, layoutResult.getLineEnd(line, visibleEnd = true))
                            val lx = layoutResult.getHorizontalPosition(lStart, usePrimaryDirection = true)
                            val rx = layoutResult.getHorizontalPosition(lEnd, usePrimaryDirection = true)
                            drawRect(
                                color = primaryColor.copy(alpha = 0.25f),
                                topLeft = Offset(min(lx, rx), layoutResult.getLineTop(line)),
                                size = Size(abs(rx - lx).coerceAtLeast(4f), (layoutResult.getLineBottom(line) - layoutResult.getLineTop(line)).coerceAtLeast(12f))
                            )
                        }
                    }
                }
                drawIntoCanvas { canvas ->
                    canvas.save()
                    canvas.clipRect(0f, 0f, size.width, size.height)
                    layoutResult.multiParagraph.paint(canvas, color = textColor)
                    canvas.restore()
                }
                val safeIdx = selection.start.coerceIn(0, layoutResult.layoutInput.text.length)
                val targetRect = runCatching { layoutResult.getCursorRect(safeIdx) }.getOrNull()
                val msSinceEdit = (nowMs - lastEditMs).coerceAtLeast(0L)
                val showCaret = msSinceEdit < 450L || ((msSinceEdit - 450L) % 1000L) < 500L
                if (showCaret && targetRect != null) {
                    val w = 2.dp.toPx()
                    drawRect(
                        color = primaryColor,
                        topLeft = Offset(targetRect.left.coerceIn(0f, max(0f, size.width - w)), targetRect.top + 2f),
                        size = Size(w, (targetRect.height - 4f).coerceAtLeast(10f))
                    )
                }
                return@Canvas
            }

            if (!selection.collapsed) {
                drawLiquidSelection(layoutResult, selection, animatedCursorColor, config, nowMs)
            }

            // Draw settled characters via MultiParagraph so Arabic/Indic shaping & ligatures remain 100% intact
            drawIntoCanvas { canvas ->
                canvas.save()
                canvas.clipRect(0f, 0f, size.width, size.height)
                for (item in enteringGlyphs) {
                    if (item.isComplexScript) continue
                    if (nowMs - item.startMs < config.characterDurationMs) {
                        clusterBoundingBox(layoutResult, item.index, item.endIndex)?.let { eb ->
                            canvas.clipRect(eb, ClipOp.Difference)
                        }
                    }
                }
                layoutResult.multiParagraph.paint(canvas, color = textColor)
                canvas.restore()
            }

            drawEnteringGlyphs(enteringGlyphs, layoutResult, text, textColor, fontSizePx, config, nowMs, textVisuals.typeface, textVisuals.textScaleX, textVisuals.textSkewX, textVisuals.emojiTypeface)
            drawDeletedGhostGlyphs(deletedGhosts, nowMs, textVisuals.typeface, textVisuals.textScaleX, textVisuals.textSkewX, textVisuals.emojiTypeface)
            drawDeletionParticles(particles, nowMs, typeface = textVisuals.typeface, textScaleX = textVisuals.textScaleX, textSkewX = textVisuals.textSkewX, emojiTypeface = textVisuals.emojiTypeface)

            val safeIdx = selection.start.coerceIn(0, layoutResult.layoutInput.text.length)
            val targetRect = runCatching { layoutResult.getCursorRect(safeIdx) }.getOrNull()
            val dxRemaining = (targetRect?.left ?: animCaretX) - animCaretX
            val fallbackBottom = targetRect?.let { it.top + it.height * 0.84f } ?: (fontSizePx * 0.84f)
            val ct = if (hasInitializedVertCaret) animatedCursorTop.value else (fallbackBottom - fontSizePx * 0.54f)
            val cb = if (hasInitializedVertCaret) (animatedCursorTop.value + animatedCursorHeight.value) else fallbackBottom

            drawAnimatedCaretAndTrail(
                caretX = animCaretX.coerceIn(0f, max(0f, size.width - 2f)),
                caretTop = ct,
                caretBottom = cb,
                dxRemaining = dxRemaining,
                velocityX = caretVelX,
                charWidthHintPx = animatedBlockWidth.value,
                trailPoints = trailPoints,
                cursorColor = animatedCursorColor,
                config = config,
                lastEditMs = lastEditMs,
                nowMs = nowMs,
                isRtlCaret = isOffsetRtl(layoutResult, safeIdx)
            )
        }
    }
}

/**
 * Search bar placeholder that alternates every 2.5 seconds between [baseText] and
 * `"Say ' I use Ever Dialer btw :) '"` when [PreferenceManager.KEY_I_USE_EVER_DIALER_BTW]
 * is enabled (default `true`). Transitions smoothly and obeys [TextAnimationConfig] when active.
 */
@Composable
fun AlternatingSearchPlaceholderText(
    baseText: String,
    color: Color,
    style: TextStyle = LocalTextStyle.current,
    modifier: Modifier = Modifier,
    btwText: String = "Say ' I use Ever Dialer btw :) '"
) {
    val context = LocalContext.current
    val prefs = remember(context) {
        runCatching { GlobalContext.getOrNull()?.get<PreferenceManager>() }.getOrNull()
            ?: PreferenceManager(context)
    }
    val settingsVer by prefs.settingsChanged.collectAsState()
    val btwEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_I_USE_EVER_DIALER_BTW, true)
    }

    if (!btwEnabled) {
        Text(
            text = baseText,
            color = color,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
        return
    }

    var showBtw by remember { mutableStateOf(kotlin.random.Random.nextBoolean()) }
    LaunchedEffect(btwEnabled) {
        while (true) {
            delay(2500L)
            showBtw = !showBtw
        }
    }

    val resolvedBtwText = com.coolappstore.everdialer.by.svhp.controller.util.tr(btwText)
    val targetText = if (showBtw) resolvedBtwText else baseText
    val config = rememberTextAnimationConfig()
    val slowConfig = remember(config) {
        config.copy(speed = PreferenceManager.TEXT_ANIM_SPEED_SLOW)
    }

    if (!config.enabled) {
        AnimatedContent(
            targetState = targetText,
            transitionSpec = {
                (fadeIn(tween(durationMillis = 900, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(durationMillis = 900, easing = FastOutSlowInEasing)) { it / 4 }) togetherWith
                    (fadeOut(tween(durationMillis = 750, easing = FastOutSlowInEasing)) +
                        slideOutVertically(tween(durationMillis = 750, easing = FastOutSlowInEasing)) { -it / 4 })
            },
            modifier = modifier,
            label = "btwPlaceholderCrossfade"
        ) { displayText ->
            Text(
                text = displayText,
                color = color,
                style = style,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        return
    }

    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val resolvedVisuals = rememberResolvedTextVisuals(style)
    val resolvedStyle = remember(resolvedVisuals.style, color) {
        resolvedVisuals.style.copy(
            color = color,
            fontSize = if (resolvedVisuals.style.fontSize.value > 0f) resolvedVisuals.style.fontSize else 16.sp,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )
    }
    val fontSizePx = with(density) { resolvedStyle.fontSize.toPx() }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val maxWidthPx = with(density) { maxWidth.roundToPx() }.coerceAtLeast(80)
        val layoutResult = remember(targetText, resolvedStyle, maxWidthPx, textMeasurer) {
            textMeasurer.measure(
                text = AnnotatedString(targetText),
                style = resolvedStyle,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = maxWidthPx)
            )
        }

        var prevText by remember { mutableStateOf(targetText) }
        var prevLayout by remember { mutableStateOf(layoutResult) }
        var nextId by remember { mutableLongStateOf(1L) }
        var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

        val enteringGlyphs = remember { mutableStateListOf<EnteringGlyphAnim>() }
        val deletedGhosts = remember { mutableStateListOf<DeletedGhostGlyph>() }
        val particles = remember { mutableStateListOf<AnimParticle>() }

        LaunchedEffect(targetText, slowConfig.enabled) {
            val old = prevText
            if (old == targetText) return@LaunchedEffect
            val now = System.currentTimeMillis()
            nowMs = now
            enteringGlyphs.clear()

            val oldLimit = min(old.length, prevLayout.layoutInput.text.length)
            graphemeSlicesInRange(old, 0, oldLimit).forEachIndexed { clusterIdx, slice ->
                val box = clusterBoundingBox(prevLayout, slice.start, slice.end) ?: return@forEachIndexed
                if (box.width <= 0f || box.right > maxWidthPx + 2f) return@forEachIndexed
                val staggerMs = now + (clusterIdx * 12L)
                val (ctxText, ctxStart, ctxEnd) = lineContextForSlice(old, slice.start, slice.end)
                val rtlSlice = isOffsetRtl(prevLayout, slice.end)
                if (slowConfig.fadeOut && !isWhitespaceCluster(slice.glyph)) {
                    deletedGhosts.add(
                        DeletedGhostGlyph(
                            id = nextId++,
                            glyph = slice.glyph,
                            rect = box,
                            fontSizePx = fontSizePx,
                            color = color,
                            startMs = staggerMs,
                            durationMs = (slowConfig.characterDurationMs * 0.9f).toLong().coerceAtLeast(650L),
                            contextText = ctxText,
                            startInContext = ctxStart,
                            endInContext = ctxEnd,
                            isRtl = rtlSlice
                        )
                    )
                }
                spawnCharParticles(
                    targetList = particles,
                    glyph = slice.glyph,
                    box = box,
                    config = slowConfig,
                    baseColor = color,
                    nowMs = staggerMs,
                    nextId = { nextId++ },
                    burstTarget = null,
                    contextText = ctxText,
                    startInContext = ctxStart,
                    endInContext = ctxEnd,
                    isRtl = rtlSlice
                )
            }

            graphemeSlicesInRange(targetText, 0, targetText.length).forEachIndexed { clusterIdx, slice ->
                enteringGlyphs.add(
                    EnteringGlyphAnim(
                        id = nextId++,
                        index = slice.start,
                        endIndex = slice.end,
                        glyph = slice.glyph,
                        startMs = now + (clusterIdx * 22L),
                        initialAngleDeg = -26f,
                        isComplexScript = isComplexShapingGlyph(slice.glyph)
                    )
                )
            }

            prevText = targetText
            prevLayout = layoutResult
        }

        LaunchedEffect(enteringGlyphs.size, deletedGhosts.size, particles.size) {
            if (enteringGlyphs.isEmpty() && deletedGhosts.isEmpty() && particles.isEmpty()) {
                return@LaunchedEffect
            }
            while (enteringGlyphs.isNotEmpty() || deletedGhosts.isNotEmpty() || particles.isNotEmpty()) {
                withFrameMillis {
                    val t = System.currentTimeMillis()
                    nowMs = t
                    val charDur = slowConfig.characterDurationMs.toLong()
                    enteringGlyphs.removeAll { t - it.startMs >= charDur }
                    deletedGhosts.removeAll { t - it.startMs >= it.durationMs }
                    particles.removeAll { t - it.startMs >= it.lifetimeMs }
                }
            }
        }

        val lineHeightDp = with(density) { layoutResult.size.height.coerceAtLeast(1).toDp() }
        val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG) }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(lineHeightDp)
        ) {
            val visibleEnd = if (targetText.isEmpty()) 0 else {
                layoutResult.getLineEnd(0, visibleEnd = true).coerceAtMost(targetText.length)
            }

            drawIntoCanvas { canvas ->
                canvas.save()
                canvas.clipRect(0f, 0f, size.width, size.height)
                for (item in enteringGlyphs) {
                    if (item.isComplexScript) continue
                    if (nowMs - item.startMs < slowConfig.characterDurationMs && item.endIndex <= visibleEnd) {
                        clusterBoundingBox(layoutResult, item.index, item.endIndex)?.let { eb ->
                            canvas.clipRect(eb, ClipOp.Difference)
                        }
                    }
                }
                layoutResult.multiParagraph.paint(canvas, color = color)
                canvas.restore()
            }

            val visibleEntering = enteringGlyphs.filter { item ->
                if (item.index < 0 || item.endIndex > visibleEnd) return@filter false
                val box = clusterBoundingBox(layoutResult, item.index, item.endIndex) ?: return@filter false
                box.width > 0f && box.right <= maxWidthPx + 2f
            }
            drawEnteringGlyphs(visibleEntering, layoutResult, targetText, color, fontSizePx, slowConfig, nowMs, resolvedVisuals.typeface, resolvedVisuals.textScaleX, resolvedVisuals.textSkewX, resolvedVisuals.emojiTypeface)
            drawDeletedGhostGlyphs(deletedGhosts, nowMs, resolvedVisuals.typeface, resolvedVisuals.textScaleX, resolvedVisuals.textSkewX, resolvedVisuals.emojiTypeface)
            drawDeletionParticles(particles, nowMs, typeface = resolvedVisuals.typeface, textScaleX = resolvedVisuals.textScaleX, textSkewX = resolvedVisuals.textSkewX, emojiTypeface = resolvedVisuals.emojiTypeface)
        }
    }
}
