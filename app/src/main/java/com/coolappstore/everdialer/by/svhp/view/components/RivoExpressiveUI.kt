package com.coolappstore.everdialer.by.svhp.view.components

import android.content.res.Configuration
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.IntRange
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import android.os.VibratorManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import kotlinx.coroutines.CancellationException
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.theme.isWindowsPhoneAnimation
import com.coolappstore.everdialer.by.svhp.view.theme.wpTurnstileCard
import android.os.SystemClock
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.verticalScroll
import org.koin.compose.koinInject
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.graphics.graphicsLayer
import com.coolappstore.everdialer.by.svhp.liquidglass.drawBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.drawPlainBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.blur
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.lens
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.colorControls
import com.coolappstore.everdialer.by.svhp.liquidglass.highlight.Highlight
import com.coolappstore.everdialer.by.svhp.liquidglass.LocalLiquidGlassBackdrop
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.ExpressiveShapeHolder
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.featureShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat

// ─── App Haptics Helper ────────────────────────────────────────────────────────

private var lastAppHapticTime = 0L
private var lastScrollHapticTime = 0L

/**
 * strength: "light" | "strong" | "custom"
 * customIntensity: 0f..1f, only used when strength == "custom"
 * fromDirectTouch: true when invoked by direct touch detection (e.g. Activity.dispatchTouchEvent)
 */
fun performAppHaptic(
    context: android.content.Context,
    strength: String,
    customIntensity: Float = 0.5f,
    fromDirectTouch: Boolean = false
) {
    try {
        val prefs = try { org.koin.core.context.GlobalContext.get().get<PreferenceManager>() } catch (_: Throwable) { null }
        val touchOnly = prefs?.getBoolean(PreferenceManager.KEY_HAPTIC_TOUCH_ONLY, false) == true
        if (touchOnly && !fromDirectTouch) {
            // When "Trigger only by just touching screen" is enabled, suppress component-level onClick haptics to prevent duplicates
            return
        }

        val now = android.os.SystemClock.uptimeMillis()
        if (now - lastAppHapticTime < 80L) return
        lastAppHapticTime = now

        val durationMs: Long
        val amplitude: Int
        when (strength) {
            "strong" -> { durationMs = 40; amplitude = VibrationEffect.DEFAULT_AMPLITUDE }
            "custom" -> {
                durationMs = (10 + customIntensity * 70).toLong().coerceIn(10, 80)
                amplitude  = (40  + (customIntensity * 215)).toInt().coerceIn(40, 255)
            }
            else -> { durationMs = 20; amplitude = 80 } // light
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        } else {
            val vibrator = context.getSystemService(Vibrator::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    } catch (_: Exception) {}
}

fun performScrollHaptic(context: android.content.Context, amplitude: Int = 60) {
    try {
        val now = android.os.SystemClock.uptimeMillis()
        if (now - lastScrollHapticTime < 20L) return
        lastScrollHapticTime = now

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            val vibrator = vm?.defaultVibrator
            val effect = VibrationEffect.createOneShot(10, amplitude.coerceIn(1, 255))
            vibrator?.vibrate(effect)
        } else {
            val vibrator = context.getSystemService(Vibrator::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(10, amplitude.coerceIn(1, 255))
                vibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(10L)
            }
        }
    } catch (_: Exception) {}
}

/**
 * A composable effect that triggers scroll haptics based on physical scroll distance for ScrollState.
 */
@Composable
fun ScrollHapticsScrollStateEffect(scrollState: ScrollState) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()

    val scrollHapticsEnabled = remember(settingsVersion) { prefs.getBoolean(PreferenceManager.KEY_SCROLL_HAPTICS, false) }
    val cmPerHaptic = remember(settingsVersion) { prefs.getFloat(PreferenceManager.KEY_SCROLL_CM_PER_HAPTIC, 1.5f) }
    val hapticAmplitude = remember(settingsVersion) { prefs.getInt(PreferenceManager.KEY_SCROLL_HAPTIC_STRENGTH, 60) }

    val pxPerCm = with(density) { (160f / 2.54f).dp.toPx() }
    val pxThreshold = (cmPerHaptic * pxPerCm).coerceAtLeast(8f)

    LaunchedEffect(scrollHapticsEnabled, pxThreshold, hapticAmplitude) {
        if (!scrollHapticsEnabled) return@LaunchedEffect

        var lastAbsolutePx = 0f
        var hapticBucket = 0f
        var initialized = false

        snapshotFlow { scrollState.value.toFloat() }.collect { absolutePx ->
            if (!initialized) {
                lastAbsolutePx = absolutePx
                initialized = true
                return@collect
            }
            val delta = kotlin.math.abs(absolutePx - lastAbsolutePx)
            lastAbsolutePx = absolutePx
            hapticBucket += delta
            if (hapticBucket >= pxThreshold) {
                val count = (hapticBucket / pxThreshold).toInt()
                hapticBucket -= count * pxThreshold
                performScrollHaptic(context, hapticAmplitude)
            }
        }
    }
}

/**
 * A composable effect that triggers scroll haptics based on physical scroll distance.
 * Uses snapshotFlow to reliably track scroll position changes in real time.
 */
@Composable
fun ScrollHapticsEffect(listState: LazyListState) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()

    val scrollHapticsEnabled = remember(settingsVersion) { prefs.getBoolean(PreferenceManager.KEY_SCROLL_HAPTICS, false) }
    val cmPerHaptic = remember(settingsVersion) { prefs.getFloat(PreferenceManager.KEY_SCROLL_CM_PER_HAPTIC, 1.5f) }
    val hapticAmplitude = remember(settingsVersion) { prefs.getInt(PreferenceManager.KEY_SCROLL_HAPTIC_STRENGTH, 60) }

    // Physical pixels per cm on this screen
    val pxPerCm = with(density) { (160f / 2.54f).dp.toPx() }
    val pxThreshold = (cmPerHaptic * pxPerCm).coerceAtLeast(8f)

    LaunchedEffect(scrollHapticsEnabled, pxThreshold, hapticAmplitude) {
        if (!scrollHapticsEnabled) return@LaunchedEffect

        var lastAbsolutePx = 0f
        var hapticBucket = 0f
        var initialized = false

        snapshotFlow {
            // Use layoutInfo so we always get the real item size, not just index+offset
            val info = listState.layoutInfo
            val firstItem = info.visibleItemsInfo.firstOrNull()
            val itemSize = firstItem?.size?.toFloat()?.takeIf { it > 0f }
                ?: info.viewportSize.height.toFloat().takeIf { it > 0f }
                ?: 1f
            val index = listState.firstVisibleItemIndex
            val offset = listState.firstVisibleItemScrollOffset
            // Absolute scroll position in pixels from top of content
            index * itemSize + offset
        }.collect { absolutePx ->
            if (!initialized) {
                lastAbsolutePx = absolutePx
                initialized = true
                return@collect
            }
            val delta = kotlin.math.abs(absolutePx - lastAbsolutePx)
            lastAbsolutePx = absolutePx
            hapticBucket += delta
            if (hapticBucket >= pxThreshold) {
                val count = (hapticBucket / pxThreshold).toInt()
                hapticBucket -= count * pxThreshold
                performScrollHaptic(context, hapticAmplitude)
            }
        }
    }
}

/**
 * Scroll haptics for LazyVerticalGrid / LazyHorizontalGrid.
 */
@Composable
fun ScrollHapticsGridEffect(gridState: androidx.compose.foundation.lazy.grid.LazyGridState) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()

    val scrollHapticsEnabled = remember(settingsVersion) { prefs.getBoolean(PreferenceManager.KEY_SCROLL_HAPTICS, false) }
    val cmPerHaptic = remember(settingsVersion) { prefs.getFloat(PreferenceManager.KEY_SCROLL_CM_PER_HAPTIC, 1.5f) }
    val hapticAmplitude = remember(settingsVersion) { prefs.getInt(PreferenceManager.KEY_SCROLL_HAPTIC_STRENGTH, 60) }

    val pxPerCm = with(density) { (160f / 2.54f).dp.toPx() }
    val pxThreshold = (cmPerHaptic * pxPerCm).coerceAtLeast(8f)

    LaunchedEffect(scrollHapticsEnabled, pxThreshold, hapticAmplitude) {
        if (!scrollHapticsEnabled) return@LaunchedEffect

        var lastAbsolutePx = 0f
        var hapticBucket = 0f
        var initialized = false

        snapshotFlow {
            val info = gridState.layoutInfo
            val firstItem = info.visibleItemsInfo.firstOrNull()
            val itemSize = firstItem?.size?.height?.toFloat()?.takeIf { it > 0f }
                ?: info.viewportSize.height.toFloat().takeIf { it > 0f }
                ?: 1f
            val index = gridState.firstVisibleItemIndex
            val offset = gridState.firstVisibleItemScrollOffset
            index * itemSize + offset
        }.collect { absolutePx ->
            if (!initialized) {
                lastAbsolutePx = absolutePx
                initialized = true
                return@collect
            }
            val delta = kotlin.math.abs(absolutePx - lastAbsolutePx)
            lastAbsolutePx = absolutePx
            hapticBucket += delta
            if (hapticBucket >= pxThreshold) {
                val count = (hapticBucket / pxThreshold).toInt()
                hapticBucket -= count * pxThreshold
                performScrollHaptic(context, hapticAmplitude)
            }
        }
    }
}

// ─── Scroll Animation Context (for verticalScroll & LazyColumn) ────────────────

@Stable
class RivoVerticalScrollContext(
    val scrollState: ScrollState
) {
    var viewportCoordinates: LayoutCoordinates? by mutableStateOf(null)
}

val LocalRivoVerticalScrollContext = compositionLocalOf<RivoVerticalScrollContext?> { null }
val LocalRivoScreenEntryTimeMs = compositionLocalOf<Long> { 0L }
val LocalRivoScrollAnimationEnabled = compositionLocalOf<Boolean?> { null }

private val RivoScrollRevealEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private const val RIVO_SCROLL_REVEAL_DURATION_MS = 320

@Composable
private fun rememberScrollAnimationEnabled(): Boolean {
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val animationsDisabled = remember(settingsVersion) {
        PreferenceManager.currentAnimationsDisabled || prefs.isAnimationDisabled()
    }
    if (animationsDisabled) return false
    LocalRivoScrollAnimationEnabled.current?.let { return it }
    return remember(settingsVersion) {
        prefs.getBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, true)
    }
}

private class ChildCoordsHolder {
    var coords: LayoutCoordinates? = null
}

private fun isChildInScrollViewport(
    scrollCtx: RivoVerticalScrollContext,
    childCoords: LayoutCoordinates?
): Boolean? {
    val vpCoords = scrollCtx.viewportCoordinates
    if (vpCoords == null || !vpCoords.isAttached || childCoords == null || !childCoords.isAttached) {
        return null
    }
    val vpHeight = vpCoords.size.height.toFloat()
    if (vpHeight <= 0f) return null
    return try {
        val topY = vpCoords.localPositionOf(childCoords, Offset.Zero).y
        val bottomY = topY + childCoords.size.height.toFloat()
        bottomY > 0f && topY < vpHeight
    } catch (_: IllegalArgumentException) {
        // Different window/hierarchy (e.g. Dialog or Popup) — never hide.
        true
    } catch (_: Exception) {
        null
    }
}

/**
 * Provides viewport geometry to descendant [RivoAnimatedSection] and [RivoScrollAnimatedItem]
 * composables inside a `verticalScroll` container so items off-screen animate smoothly as they
 * scroll into view when Scroll Animation is enabled.
 *
 * Pass the provided `scrollModifier` directly in place of `.verticalScroll(scrollState)`.
 */
@Composable
fun ProvideRivoVerticalScroll(
    scrollState: ScrollState,
    enabled: Boolean = true,
    content: @Composable (scrollModifier: Modifier) -> Unit
) {
    val ctx = remember(scrollState) { RivoVerticalScrollContext(scrollState) }
    CompositionLocalProvider(LocalRivoVerticalScrollContext provides ctx) {
        content(
            Modifier
                .onGloballyPositioned { coords ->
                    if (coords.isAttached && ctx.viewportCoordinates !== coords) {
                        ctx.viewportCoordinates = coords
                    }
                }
                .verticalScroll(scrollState, enabled = enabled)
        )
    }
}

// ─── Animated Section ──────────────────────────────────────────────────────────
/**
 * Wraps content in a staggered fade+slide-up entrance animation on screen entry, and
 * integrates with the Appearance → Scroll Animation preference for items scrolled into view
 * (both in LazyColumn and verticalScroll screens).
 * delayMs controls when the animation fires relative to initial screen entry.
 */
@Composable
fun RivoAnimatedSection(
    delayMs: Long = 0L,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val animationsDisabled = remember(settingsVersion) {
        PreferenceManager.currentAnimationsDisabled || prefs.isAnimationDisabled()
    }
    if (animationsDisabled) {
        Box(modifier = modifier) { content() }
        return
    }
    val scrollAnimEnabled = rememberScrollAnimationEnabled()
    val scrollCtx = LocalRivoVerticalScrollContext.current

    if (isWindowsPhoneAnimation()) {
        if (scrollAnimEnabled && scrollCtx != null) {
            RivoScrollAnimatedItem(delayMs = 0L, enabled = true, modifier = modifier) {
                Box(modifier = Modifier.wpTurnstileCard(delayMs = delayMs.toInt())) {
                    content()
                }
            }
        } else {
            Box(modifier = modifier.wpTurnstileCard(delayMs = delayMs.toInt())) {
                content()
            }
        }
        return
    }

    if (scrollCtx != null) {
        val coordsHolder = remember { ChildCoordsHolder() }
        var hasMeasured by remember(scrollCtx) { mutableStateOf(false) }
        var isVisibleInViewport by remember(scrollCtx) { mutableStateOf(false) }
        var wasInitiallyVisible by remember(scrollCtx) { mutableStateOf<Boolean?>(null) }

        LaunchedEffect(scrollCtx) {
            snapshotFlow {
                val _scroll = scrollCtx.scrollState.value
                val _vp = scrollCtx.scrollState.viewportSize
                val _vpCoords = scrollCtx.viewportCoordinates
                val _measured = hasMeasured
                isChildInScrollViewport(scrollCtx, coordsHolder.coords)
            }.collect { visibleNow ->
                if (visibleNow != null) {
                    if (wasInitiallyVisible == null) {
                        wasInitiallyVisible = visibleNow
                    }
                    if (visibleNow != isVisibleInViewport) {
                        isVisibleInViewport = visibleNow
                    }
                }
            }
        }

        // Fallback so content never remains hidden if viewport never attaches.
        LaunchedEffect(scrollCtx) {
            delay(350L)
            if (wasInitiallyVisible == null) {
                wasInitiallyVisible = true
                isVisibleInViewport = true
            }
        }

        val progress = remember { Animatable(0f) }
        var initialEntranceDone by remember { mutableStateOf(false) }

        LaunchedEffect(wasInitiallyVisible, isVisibleInViewport, scrollAnimEnabled) {
            val initVis = wasInitiallyVisible ?: return@LaunchedEffect
            if (!initialEntranceDone) {
                if (initVis) {
                    initialEntranceDone = true
                    if (delayMs > 0L) delay(delayMs)
                    progress.animateTo(1f, tween(300, easing = RivoScrollRevealEasing))
                } else if (!scrollAnimEnabled) {
                    progress.snapTo(1f)
                    initialEntranceDone = true
                } else if (isVisibleInViewport) {
                    initialEntranceDone = true
                    progress.snapTo(0f)
                    progress.animateTo(1f, tween(RIVO_SCROLL_REVEAL_DURATION_MS, easing = RivoScrollRevealEasing))
                } else {
                    progress.snapTo(0f)
                }
            } else {
                if (!scrollAnimEnabled) {
                    progress.snapTo(1f)
                } else if (isVisibleInViewport) {
                    if (progress.value < 0.99f) {
                        progress.animateTo(1f, tween(RIVO_SCROLL_REVEAL_DURATION_MS, easing = RivoScrollRevealEasing))
                    }
                } else {
                    progress.snapTo(0f)
                }
            }
        }

        Box(
            modifier = modifier
                .onGloballyPositioned { coords ->
                    coordsHolder.coords = coords
                    if (!hasMeasured) hasMeasured = true
                    if (wasInitiallyVisible == null) {
                        val visibleNow = isChildInScrollViewport(scrollCtx, coords)
                        if (visibleNow != null) {
                            wasInitiallyVisible = visibleNow
                            isVisibleInViewport = visibleNow
                        }
                    }
                }
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    translationY = (1f - p) * 18.dp.toPx()
                    val s = 0.95f + 0.05f * p
                    scaleX = s
                    scaleY = s
                }
        ) {
            content()
        }
        return
    }

    val screenEntryTimeMs = LocalRivoScreenEntryTimeMs.current
    val enteredOnInitialLoad = remember {
        screenEntryTimeMs == 0L || (SystemClock.elapsedRealtime() - screenEntryTimeMs) < 350L
    }

    if (enteredOnInitialLoad) {
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            if (delayMs > 0L) delay(delayMs)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(300, easing = RivoScrollRevealEasing)
            )
        }
        Box(
            modifier = modifier.graphicsLayer {
                val p = progress.value
                alpha = p
                translationY = (1f - p) * 18.dp.toPx()
                val s = 0.95f + 0.05f * p
                scaleX = s
                scaleY = s
            }
        ) {
            content()
        }
    } else if (scrollAnimEnabled) {
        var isPlaced by remember { mutableStateOf(false) }
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            delay(350L)
            if (!isPlaced) isPlaced = true
        }
        LaunchedEffect(isPlaced) {
            if (isPlaced && progress.value < 0.99f) {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(RIVO_SCROLL_REVEAL_DURATION_MS, easing = RivoScrollRevealEasing)
                )
            }
        }
        Box(
            modifier = modifier
                .onPlaced { if (!isPlaced) isPlaced = true }
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    translationY = (1f - p) * 16.dp.toPx()
                    val s = 0.95f + 0.05f * p
                    scaleX = s
                    scaleY = s
                }
        ) {
            content()
        }
    } else {
        Box(modifier = modifier) {
            content()
        }
    }
}

// ─── Card ──────────────────────────────────────────────────────────────────────

val LocalCardCornerRadius = compositionLocalOf { 28.dp }

/** Returns a [RoundedCornerShape] proportional to the user's App Roundness preference (`LocalCardCornerRadius`, default 28.dp). */
@Composable
fun rivoScaledShape(baseDp: Float): RoundedCornerShape {
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    return RoundedCornerShape((appRoundness * (baseDp / 28f)).dp)
}

/** Returns a pill [RoundedCornerShape] scaling smoothly from 0% (sharp) to 50% (pill) with App Roundness. */
@Composable
fun rivoScaledPillShape(): RoundedCornerShape {
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val percent = kotlin.math.round((appRoundness / 28f) * 50f).toInt().coerceIn(0, 50)
    return RoundedCornerShape(percent)
}

@Composable
fun RivoExpressiveCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    icon: ImageVector? = null,
    shape: androidx.compose.ui.graphics.Shape? = null,
    containerColor: Color? = null,
    contentHorizontalPadding: Dp = 16.dp,
    trailingContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isExpressive = isMaterialExpressive()
    val resolvedShape = shape ?: RoundedCornerShape(if (isExpressive) 28.dp else LocalCardCornerRadius.current)
    val resolvedContainerColor = containerColor ?: if (isExpressive) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLow
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = resolvedShape,
        colors = CardDefaults.cardColors(containerColor = resolvedContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = contentHorizontalPadding, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (title != null || icon != null || trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = (16.dp - contentHorizontalPadding).coerceAtLeast(0.dp) + 4.dp, vertical = 4.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            icon, null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    if (title != null) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (trailingContent != null) {
                        Spacer(Modifier.weight(1f))
                        trailingContent()
                    }
                }
            }
            content()
        }
    }
}

// ─── Section Header ────────────────────────────────────────────────────────────

@Composable
fun rivoHeadingColor(): Color {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isBackgroundTarget = remember(settingsVer) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_BACKGROUND }
    return if (isSaturatedActive && isBackgroundTarget) {
        if (isDark) Color.White else Color(0xFF111827)
    } else {
        MaterialTheme.colorScheme.primary
    }
}

@Composable
fun RivoSectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
        style = MaterialTheme.typography.labelLarge,
        color = rivoHeadingColor(),
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp)
    )
}

@Composable
fun RivoSettingsSectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
        style = MaterialTheme.typography.labelLarge,
        color = rivoHeadingColor(),
        modifier = modifier.padding(start = 12.dp, bottom = 8.dp)
    )
}

// ─── Expressive Button ─────────────────────────────────────────────────────────

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun RivoExpressiveButton(
    onClick: () -> Unit,
    icon: ImageVector,
    label: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 64.dp,
    iconSize: Dp = 24.dp,
    modifier: Modifier = Modifier,
    iconBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
    onLongClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) (size / 4) else (size / 2.2f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ButtonShape"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "ButtonScale"
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        val btnShape = RoundedCornerShape(cornerRadius)
        Surface(
            modifier = Modifier
                .size(size)
                .scale(scale)
                .clip(btnShape)
                .then(
                    if (onLongClick != null) {
                        Modifier.combinedClickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            onClick = onClick,
                            onLongClick = onLongClick
                        )
                    } else {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.foundation.LocalIndication.current,
                            onClick = onClick
                        )
                    }
                ),
            shape = btnShape,
            color = if (iconBitmap != null) Color.Transparent else containerColor,
            contentColor = contentColor,
            shadowElevation = 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (iconBitmap != null) {
                    // Real app icons already have their own background baked in — don't put
                    // another filled circle behind them, or it reads as a halo/outline. Let the
                    // icon fill almost the whole tap target instead.
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = label,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .size(size)
                            .clip(CircleShape)
                    )
                } else {
                    Icon(icon, contentDescription = label, modifier = Modifier.size(iconSize))
                }
            }
        }
        if (label != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

// ─── Stat Card ────────────────────────────────────────────────────────────────

@Composable
fun RivoStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    customIcon: (@Composable (tint: Color, size: androidx.compose.ui.unit.Dp) -> Unit)? = null
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val solidIcons = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val solidStyle = remember(settingsVer, isDark) { prefs.getSolidIconsStyle(isDark) }

    val adjustedTint = adjustIconColorForTheme(iconTint, isDark)

    val solidIconsDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
    val usePrimaryContainer = solidIcons && (solidIconsDynamic || isSaturatedActive)

    val actualContainerColor = when {
        !solidIcons -> {
            if (containerColor == Color.Transparent) Color.Transparent
            else adjustedTint.copy(alpha = if (isDark) 0.18f else 0.12f)
        }
        usePrimaryContainer -> {
            if (containerColor == Color.Transparent) Color.Transparent
            else MaterialTheme.colorScheme.primary
        }
        else -> containerColor
    }

    val isSaturatedSolidBrightDark = isDark && isSaturatedActive && solidIcons && solidIconsDynamic && (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT)
    val valueTextColor = if (isSaturatedSolidBrightDark) Color.Black else if (usePrimaryContainer) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val labelTextColor = if (isSaturatedSolidBrightDark) Color.Black.copy(alpha = 0.78f) else if (usePrimaryContainer) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant

    val (iconBgColor, iconContentColor) = when {
        solidIcons -> {
            if (solidIconsDynamic) {
                if (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) {
                    if (isSaturatedActive && isDark) {
                        Color.Black to MaterialTheme.colorScheme.primary
                    } else {
                        val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.45
                        MaterialTheme.colorScheme.onPrimary to (if (isPrimaryBright) MaterialTheme.colorScheme.primary else Color(0xFF1C1B1F))
                    }
                } else {
                    val iconBg = MaterialTheme.colorScheme.onPrimary
                    val isBgBright = androidx.core.graphics.ColorUtils.calculateLuminance(iconBg.toArgb()) > 0.45
                    iconBg to (if (isBgBright) Color(0xFF1C1B1F) else Color.White)
                }
            } else {
                val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(adjustedTint.toArgb()) > 0.45
                adjustedTint to (if (isBright) Color(0xFF1C1B1F) else Color.White)
            }
        }
        else -> {
            // Solid icons is OFF: icon has its translucent colored background and adjusted tint
            val bgAlpha = if (isDark) 0.28f else 0.20f
            adjustedTint.copy(alpha = bgAlpha) to adjustedTint
        }
    }

    Surface(
        shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (20f / 28f)).dp),
        color = actualContainerColor,
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val cardScale = (maxWidth.value / 110f).coerceIn(0.72f, 1.38f)
            val textScale = cardScale.coerceIn(0.78f, 1.25f)

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding((12f * cardScale).dp)
            ) {
                // Icon placed in the top right corner
                val badgeShapeKey = remember(iconShape, icon.name) {
                    IconShapeRegistry.resolveShapeKey(iconShape, icon.name)
                }
                val badgeShape = IconShapeRegistry.resolveShape(badgeShapeKey, RoundedCornerShape((11f * cardScale).dp), 0.dp)
                val shouldAnimateBadge = iconAnimate && IconShapeRegistry.isExpressive(badgeShapeKey)
                val rotationAngleProvider = LocalPfpRotationAngle.current

                Surface(
                    shape = badgeShape,
                    color = iconBgColor,
                    modifier = Modifier
                        .size(34.dp * iconBgShapeScale * cardScale)
                        .align(Alignment.TopEnd)
                        .then(if (shouldAnimateBadge) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (shouldAnimateBadge) Modifier.graphicsLayer {
                                    rotationZ = -rotationAngleProvider()
                                    scaleX = 1.18f
                                    scaleY = 1.18f
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconSize = 20.dp * iconSizeScale * cardScale
                        if (customIcon != null) {
                            customIcon(iconContentColor, iconSize)
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = iconContentColor,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }
                }

                // Value & Label on bottom left with dynamic text scaling
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val baseTitleLarge = MaterialTheme.typography.titleLarge
                    val baseTitleMedium = MaterialTheme.typography.titleMedium
                    val baseLabelSmall = MaterialTheme.typography.labelSmall
                    val valueStyle = when {
                        value.length > 7 -> baseTitleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp * textScale)
                        value.length > 5 -> baseTitleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp * textScale)
                        else -> baseTitleLarge.copy(fontWeight = FontWeight.Bold, fontSize = baseTitleLarge.fontSize * textScale)
                    }
                    Text(
                        text = value,
                        style = valueStyle,
                        color = valueTextColor,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                        style = baseLabelSmall.copy(fontSize = baseLabelSmall.fontSize * textScale),
                        fontWeight = FontWeight.Medium,
                        color = labelTextColor,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// ─── Icon Color & Luminance Helper ────────────────────────────────────────────

internal fun adjustIconColorForTheme(color: Color, isDark: Boolean): Color {
    val hsl = FloatArray(3)
    androidx.core.graphics.ColorUtils.colorToHSL(color.toArgb(), hsl)
    return if (isDark) {
        val newL = hsl[2].coerceAtLeast(0.72f)
        val newS = hsl[1].coerceIn(0.65f, 1f)
        Color(androidx.core.graphics.ColorUtils.HSLToColor(floatArrayOf(hsl[0], newS, newL)))
    } else {
        val newL = hsl[2].coerceAtMost(0.42f)
        val newS = hsl[1].coerceIn(0.65f, 1f)
        Color(androidx.core.graphics.ColorUtils.HSLToColor(floatArrayOf(hsl[0], newS, newL)))
    }
}

// ─── Feature Icon & Hero (Material Expressive) ──────────────────────────────

/**
 * Feature icon in a Material 3 Expressive shape (cookie, sunny, clover, flower...)
 * with a translucent tinted fill.
 */
@Composable
fun FeatureIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    backgroundAlpha: Float = 0.16f,
    shape: ExpressiveShapeHolder = featureShape(tint),
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape.toShape())
            .background(tint.copy(alpha = backgroundAlpha)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

/**
 * Hero banner at the top of settings screens: a slowly rotating Material 3 Expressive shape
 * carrying the feature icon, over a soft tinted container.
 */
@Composable
fun PetalFeatureHero(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    shape: ExpressiveShapeHolder = featureShape(tint),
) {
    val spin = rememberInfiniteTransition(label = "heroSpin")
    val angle by spin.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(32_000, easing = LinearEasing), RepeatMode.Restart),
        label = "heroAngle",
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = tint.copy(alpha = 0.14f).compositeOver(MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = angle }
                        .clip(shape.toShape())
                        .background(tint),
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ─── Icon Container Helper ────────────────────────────────────────────────────
/**
 * Computes (containerBg, contentFg) for Dynamic Colored Solid Icons.
 * In dark mode + Dim style, keeps the container background unchanged and blends
 * the primary dynamic color with white so the inner icon has a light dynamic tint.
 */
fun resolveSolidDynamicIconColors(
    primary: Color,
    primaryContainer: Color,
    onPrimaryContainer: Color,
    isDark: Boolean,
    isSaturatedActive: Boolean,
    solidStyle: String
): Pair<Color, Color> {
    if (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) {
        if (isSaturatedActive && isDark) {
            return primary to Color.Black
        }
        val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(primary.toArgb()) > 0.45
        return primary to (if (isBright) Color(0xFF1C1B1F) else Color.White)
    }
    val container = if (!isDark && isSaturatedActive) {
        androidx.compose.ui.graphics.lerp(primaryContainer, primary, 0.30f)
    } else {
        primaryContainer
    }
    val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(container.toArgb()) > 0.45
    val fgColor = when {
        isBright -> Color(0xFF1C1B1F)
        isDark -> resolveSolidDynamicDimDarkIconTint(primary, container)
        else -> onPrimaryContainer
    }
    return container to fgColor
}

/**
 * Returns a whitish-primary dynamic mix with legible contrast against a dark dim container.
 */
fun resolveSolidDynamicDimDarkIconTint(
    primary: Color,
    container: Color
): Color {
    val primaryLum = androidx.core.graphics.ColorUtils.calculateLuminance(primary.toArgb())
    val initialWhiteFraction = if (primaryLum < 0.35) 0.72f else 0.58f
    var tinted = androidx.compose.ui.graphics.lerp(primary, Color.White, initialWhiteFraction)
    if (androidx.core.graphics.ColorUtils.calculateContrast(tinted.toArgb(), container.toArgb()) < 4.5) {
        tinted = androidx.compose.ui.graphics.lerp(primary, Color.White, 0.84f)
    }
    return tinted
}

/**
 * Renders a colored square or expressive-shaped icon box with translucent tinted background.
 * iconContainerColor = null → falls back to secondaryContainer theming.
 */
@Composable
fun RivoIconBox(
    icon: ImageVector,
    iconContainerColor: Color?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    shape: androidx.compose.ui.graphics.Shape? = null
) {
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val iconScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.5f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "iconScale"
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = tween(250),
        label = "iconAlpha"
    )

    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isExpressive = isMaterialExpressive()
    val solidIcons = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val solidIconsDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
    val solidStyle = remember(settingsVer, isDark) { prefs.getSolidIconsStyle(isDark) }
    val themePrimary = MaterialTheme.colorScheme.primary
    val (bgColor, fgColor) = if (solidIcons) {
        if (solidIconsDynamic) {
            resolveSolidDynamicIconColors(
                primary = themePrimary,
                primaryContainer = MaterialTheme.colorScheme.primaryContainer,
                onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer,
                isDark = isDark,
                isSaturatedActive = isSaturatedActive,
                solidStyle = solidStyle
            )
        } else {
            val baseColor = iconContainerColor ?: themePrimary
            val adjusted = adjustIconColorForTheme(baseColor, isDark)
            val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(adjusted.toArgb()) > 0.45
            adjusted to (if (isBright) Color(0xFF1C1B1F) else Color.White)
        }
    } else {
        val baseColor = iconContainerColor ?: themePrimary
        val adjusted = adjustIconColorForTheme(baseColor, isDark)
        adjusted.copy(alpha = if (isDark) 0.22f else 0.14f) to adjusted
    }

    val cornerRadius = (size.value * (14f / 44f)).dp
    val defaultShape = if (isExpressive) {
        val baseColor = iconContainerColor ?: MaterialTheme.colorScheme.primary
        featureShape(baseColor).toShape()
    } else {
        RoundedCornerShape(cornerRadius)
    }
    val effectiveShapeKey = remember(iconShape, icon.name) {
        IconShapeRegistry.resolveShapeKey(iconShape, icon.name)
    }
    val resolvedShape = IconShapeRegistry.resolveShape(effectiveShapeKey, defaultShape, 0.dp)
    val shouldAnimate = iconAnimate && IconShapeRegistry.isExpressive(effectiveShapeKey)
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val finalBgColor = if (isExpressive && !solidIcons) {
        val baseColor = iconContainerColor ?: MaterialTheme.colorScheme.primary
        val adjusted = adjustIconColorForTheme(baseColor, isDark)
        adjusted.copy(alpha = if (isDark) 0.22f else 0.16f)
    } else {
        bgColor
    }

    val finalFgColor = if (isExpressive && !solidIcons) {
        val baseColor = iconContainerColor ?: MaterialTheme.colorScheme.primary
        adjustIconColorForTheme(baseColor, isDark)
    } else {
        fgColor
    }

    val effectiveBoxSize = size * iconBgShapeScale
    val effectiveIconSize = iconSize * iconSizeScale

    Surface(
        modifier = modifier
            .size(effectiveBoxSize)
            .scale(iconScale)
            .alpha(iconAlpha)
            .then(if (shouldAnimate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier),
        shape = shape ?: resolvedShape,
        color = finalBgColor,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (shouldAnimate) Modifier.graphicsLayer {
                        rotationZ = -rotationAngleProvider()
                        scaleX = 1.18f
                        scaleY = 1.18f
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon, null,
                tint = finalFgColor,
                modifier = Modifier.size(effectiveIconSize)
            )
        }
    }
}

// ─── List Item ────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RivoListItem(
    headline: String,
    supporting: String? = null,
    headlineMaxLines: Int = 1,
    leadingIcon: ImageVector? = null,
    iconContainerColor: Color? = null,
    trailingIcon: ImageVector? = null,
    trailingIconTint: Color? = null,
    trailingIconContainerColor: Color? = null,
    trailingText: String? = null,
    trailingTextColor: Color? = null,
    trailingSubText: String? = null,
    trailingSubTextColor: Color? = null,
    trailingStartContent: (@Composable () -> Unit)? = null,
    headlineStartContent: (@Composable () -> Unit)? = null,
    supportingStartContent: (@Composable () -> Unit)? = null,
    headlineEndContent: (@Composable () -> Unit)? = null,
    supportingEndContent: (@Composable () -> Unit)? = null,
    avatarName: String? = null,
    avatarForcePersonIcon: Boolean = false,
    photoUri: String? = null,
    avatarObeySolidIcons: Boolean = true,
    customAvatar: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    onAvatarClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    isMenuOpen: Boolean = false,
    /** Tighter vertical padding for lists of many short, similar rows (e.g. a contact's several
     *  phone numbers) where the default spacing wastes space. */
    compact: Boolean = false,
    translateHeadline: Boolean = true,
    translateSupporting: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isExpressive = isMaterialExpressive()
    val scale by animateFloatAsState(
        targetValue = if (isMenuOpen) 0.97f else if (isPressed) (if (isExpressive) 0.96f else 0.95f) else 1f,
        animationSpec = spring(stiffness = if (isExpressive) Spring.StiffnessMediumLow else Spring.StiffnessLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ListItemScale"
    )

    var avatarCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val recordAvatarClick: () -> Unit = {
        avatarCoords?.let { coords ->
            val center = coords.boundsInRoot().center
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: rowCoords?.let { coords ->
            val bounds = coords.boundsInRoot()
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                bounds.left + 36f, bounds.center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.12f, 0.5f)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val isInteractive = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    var lastClickTime by remember { mutableLongStateOf(0L) }
    val itemCornerRadius = if (isExpressive) 20.dp else (LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp

    Surface(
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords -> rowCoords = coords }
                .clip(RoundedCornerShape(itemCornerRadius))
                .then(
                    if (isInteractive) {
                        Modifier
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = {
                                    val now = android.os.SystemClock.uptimeMillis()
                                    if (now - lastClickTime < 400L) return@combinedClickable
                                    lastClickTime = now
                                    recordAvatarClick()
                                    if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                                        performAppHaptic(
                                            context,
                                            prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                            prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                        )
                                    }
                                    onClick()
                                },
                                onLongClick = onLongClick
                            )
                            .pointerInput(onLongClick) {
                                if (onLongClick != null) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent(PointerEventPass.Initial)
                                            if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                                onLongClick()
                                            }
                                        }
                                    }
                                }
                            }
                    } else Modifier
                )
                .padding(horizontal = 12.dp, vertical = if (compact) 6.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (customAvatar != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .onGloballyPositioned { coords -> avatarCoords = coords }
                        .then(
                            if (onAvatarClick != null)
                                Modifier
                                     .clip(CircleShape)
                                     .combinedClickable(onClick = {
                                         recordAvatarClick()
                                         onAvatarClick()
                                     })
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    customAvatar()
                }
                Spacer(modifier = Modifier.width(16.dp))
            } else if (avatarName != null || photoUri != null) {
                RivoAvatar(
                    name = avatarName ?: "",
                    photoUri = photoUri,
                    forcePersonIcon = avatarForcePersonIcon,
                    obeySolidIcons = avatarObeySolidIcons,
                    size = 48.dp,
                    modifier = Modifier.onGloballyPositioned { coords -> avatarCoords = coords },
                    onClick = if (onAvatarClick != null) {
                        {
                            recordAvatarClick()
                            onAvatarClick()
                        }
                    } else null
                )
                Spacer(modifier = Modifier.width(16.dp))
            } else if (leadingIcon != null) {
                RivoIconBox(
                    icon = leadingIcon,
                    iconContainerColor = iconContainerColor
                )
                Spacer(modifier = Modifier.width(16.dp))
            }

            val displayHeadline = if (translateHeadline && (avatarName == null || headline == "Unknown" || headline == "Private" || headline == "Private Number" || headline == "Hidden Number" || headline == "Voicemail")) {
                com.coolappstore.everdialer.by.svhp.controller.util.tr(headline)
            } else {
                headline
            }
            val displaySupporting = supporting?.let {
                if (translateSupporting) com.coolappstore.everdialer.by.svhp.controller.util.tr(it) else it
            }

            Column(modifier = Modifier.weight(1f)) {
                if (headlineStartContent != null || headlineEndContent != null) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        headlineStartContent?.let {
                            it()
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = displayHeadline,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = headlineMaxLines,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        headlineEndContent?.let {
                            Spacer(modifier = Modifier.width(6.dp))
                            it()
                        }
                    }
                } else {
                    Text(
                        text = displayHeadline,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = headlineMaxLines,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!displaySupporting.isNullOrBlank()) {
                    if (supportingStartContent != null || supportingEndContent != null) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            supportingStartContent?.let {
                                it()
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = displaySupporting,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            supportingEndContent?.let {
                                Spacer(modifier = Modifier.width(6.dp))
                                it()
                            }
                        }
                    } else {
                        Text(
                            text = displaySupporting,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (trailingStartContent != null) {
                trailingStartContent()
                Spacer(modifier = Modifier.width(8.dp))
            }

            if (trailingText != null || trailingSubText != null) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    if (trailingText != null) {
                        Text(
                            text = trailingText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = trailingTextColor ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (trailingSubText != null) {
                        Text(
                            text = trailingSubText,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            color = trailingSubTextColor ?: MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (trailingIcon != null) {
                val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                val shouldMirror = isRtl && (
                    trailingIcon == Icons.Default.ChevronRight ||
                    trailingIcon == Icons.Outlined.ChevronRight ||
                    trailingIcon == Icons.Default.ArrowForward ||
                    trailingIcon == Icons.Default.KeyboardArrowRight
                )
                val mirrorModifier = if (shouldMirror) Modifier.graphicsLayer { scaleX = -1f } else Modifier
                if (trailingIconContainerColor != null) {
                    Surface(
                        shape = CircleShape,
                        color = trailingIconContainerColor,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                trailingIcon, null,
                                tint = trailingIconTint ?: MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp).then(mirrorModifier)
                            )
                        }
                    }
                } else {
                    Icon(
                        trailingIcon, null,
                        tint = trailingIconTint ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(20.dp).then(mirrorModifier)
                    )
                }
            }
        }
    }
}

// ─── Switch List Item ─────────────────────────────────────────────────────────

/**
 * Switch whose track and thumb corner radii scale with [LocalCardCornerRadius] (App Roundness).
 */
@Composable
fun RivoSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val resolvedInteraction = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by resolvedInteraction.collectIsPressedAsState()
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    val trackShape = RoundedCornerShape((appRoundness * (16f / 28f)).dp)
    val thumbShape = RoundedCornerShape((appRoundness * (12f / 28f)).dp)

    val thumbSize by animateDpAsState(
        targetValue = when {
            isPressed && enabled -> 28.dp
            checked -> 24.dp
            else -> 16.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "rivoSwitchThumbSize"
    )
    val thumbOffsetX by animateDpAsState(
        targetValue = when {
            isPressed && enabled -> if (checked) 22.dp else 2.dp
            checked -> 24.dp
            else -> 8.dp
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "rivoSwitchThumbOffset"
    )

    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> colors.disabledCheckedTrackColor
            !enabled -> colors.disabledUncheckedTrackColor
            checked -> colors.checkedTrackColor
            else -> colors.uncheckedTrackColor
        },
        animationSpec = tween(150),
        label = "rivoSwitchTrackColor"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> colors.disabledCheckedBorderColor
            !enabled -> colors.disabledUncheckedBorderColor
            checked -> colors.checkedBorderColor
            else -> colors.uncheckedBorderColor
        },
        animationSpec = tween(150),
        label = "rivoSwitchBorderColor"
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled && checked -> colors.disabledCheckedThumbColor
            !enabled -> colors.disabledUncheckedThumbColor
            checked -> colors.checkedThumbColor
            else -> colors.uncheckedThumbColor
        },
        animationSpec = tween(150),
        label = "rivoSwitchThumbColor"
    )

    val interactionModifier = if (onCheckedChange != null) {
        Modifier.clickable(
            interactionSource = resolvedInteraction,
            indication = null,
            enabled = enabled,
            role = Role.Switch,
            onClick = { onCheckedChange(!checked) }
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(trackShape)
            .background(trackColor, trackShape)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(2.dp, borderColor, trackShape)
                } else {
                    Modifier
                }
            )
            .then(interactionModifier),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .size(thumbSize)
                .clip(thumbShape)
                .background(thumbColor, thumbShape)
        )
    }
}

@Composable
fun RivoSwitchListItem(
    headline: String,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    iconContainerColor: Color? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onArrowClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "SwitchItemScale"
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val isInteractive = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    Surface(
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .then(if (!enabled) Modifier.alpha(0.38f) else Modifier)
            .then(
                if (isInteractive) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        enabled = enabled,
                        onClick = {
                            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                                performAppHaptic(
                                    context,
                                    prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                    prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                )
                            }
                            onCheckedChange(!checked)
                        }
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                RivoIconBox(
                    icon = leadingIcon,
                    iconContainerColor = iconContainerColor
                )
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(headline),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (supporting != null) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(supporting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
            val isSaturatedActive = remember(settingsVersion, isDark) { prefs.isSaturatedForTheme(isDark) }
            val solidIcons = remember(settingsVersion) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
            val solidStyle = remember(settingsVersion, isDark) { prefs.getSolidIconsStyle(isDark) }
            val isSaturatedSolidBrightDark = isDark && isSaturatedActive && solidIcons && (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT)
            val isTrackBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.40
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RivoSwitch(
                    checked = checked && enabled,
                    onCheckedChange = {
                        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                            performAppHaptic(
                                context,
                                prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                            )
                        }
                        onCheckedChange(it)
                    },
                    enabled = enabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = if (isSaturatedSolidBrightDark) Color.Black else if (isTrackBright) Color(0xFF1C1B1F) else Color.White,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        checkedBorderColor = Color.Transparent,
                        uncheckedThumbColor = if (isDark) Color(0xFFB0B0B5) else Color(0xFF6B7280),
                        uncheckedTrackColor = if (isDark) Color(0xFF2C2C2E) else Color(0xFFE5E7EB),
                        uncheckedBorderColor = if (isDark) Color(0xFF48484A) else Color(0xFF9CA3AF)
                    )
                )

                if (onArrowClick != null) {
                    FilledTonalIconButton(
                        onClick = {
                            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                                performAppHaptic(
                                    context,
                                    prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                    prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                )
                            }
                            onArrowClick()
                        },
                        enabled = enabled,
                        shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Configure",
                            tint = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

// ─── Checkbox List Item ──────────────────────────────────────────────────────

@Composable
fun RivoCheckboxListItem(
    headline: String,
    supporting: String? = null,
    leadingIcon: ImageVector? = null,
    iconContainerColor: Color? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "CheckboxItemScale"
    )

    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val isInteractive = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    Surface(
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .then(
                if (isInteractive) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                                performAppHaptic(
                                    context,
                                    prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                    prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                )
                            }
                            onCheckedChange(!checked)
                        }
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                RivoIconBox(
                    icon = leadingIcon,
                    iconContainerColor = iconContainerColor
                )
                Spacer(modifier = Modifier.width(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(headline),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (supporting != null) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(supporting),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
            val isSaturatedActive = remember(settingsVersion, isDark) { prefs.isSaturatedForTheme(isDark) }
            val solidIcons = remember(settingsVersion) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
            val solidStyle = remember(settingsVersion, isDark) { prefs.getSolidIconsStyle(isDark) }
            val isSaturatedSolidBrightDark = isDark && isSaturatedActive && solidIcons && (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT)
            val isTrackBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.40
            Checkbox(
                checked = checked,
                onCheckedChange = {
                    if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                        performAppHaptic(
                            context,
                            prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                            prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                        )
                    }
                    onCheckedChange(it)
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                    checkmarkColor = if (isSaturatedSolidBrightDark) Color.Black else if (isTrackBright) Color(0xFF1C1B1F) else Color.White,
                    uncheckedColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

// ─── Scroll Animated Item ─────────────────────────────────────────────────────

/**
 * Wraps a list item with a scroll-in fade+slide animation, controlled by the
 * scroll animation preference. Uses a unique composition key so that each time
 * the item is composed (or re-composed after filter changes), the entrance
 * animation replays correctly.
 */
@Composable
fun RivoScrollAnimatedItem(
    delayMs: Long = 0L,
    enabled: Boolean? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val animationsDisabled = remember(settingsVersion) {
        PreferenceManager.currentAnimationsDisabled || prefs.isAnimationDisabled()
    }
    val scrollAnimEnabled = !animationsDisabled && (enabled ?: rememberScrollAnimationEnabled())

    if (!scrollAnimEnabled) {
        Box(modifier = modifier) { content() }
        return
    }

    val scrollCtx = LocalRivoVerticalScrollContext.current
    if (scrollCtx != null) {
        val coordsHolder = remember { ChildCoordsHolder() }
        var hasMeasured by remember(scrollCtx) { mutableStateOf(false) }
        var isVisibleInViewport by remember(scrollCtx) { mutableStateOf(false) }

        LaunchedEffect(scrollCtx) {
            snapshotFlow {
                val _scroll = scrollCtx.scrollState.value
                val _vp = scrollCtx.scrollState.viewportSize
                val _vpCoords = scrollCtx.viewportCoordinates
                val _measured = hasMeasured
                isChildInScrollViewport(scrollCtx, coordsHolder.coords)
            }.collect { visibleNow ->
                if (visibleNow != null && visibleNow != isVisibleInViewport) {
                    isVisibleInViewport = visibleNow
                }
            }
        }

        LaunchedEffect(scrollCtx) {
            delay(350L)
            if (!isVisibleInViewport && isChildInScrollViewport(scrollCtx, coordsHolder.coords) == null) {
                isVisibleInViewport = true
            }
        }

        val progress = remember { Animatable(0f) }
        LaunchedEffect(isVisibleInViewport) {
            if (isVisibleInViewport) {
                if (delayMs > 0L) delay(delayMs)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(RIVO_SCROLL_REVEAL_DURATION_MS, easing = RivoScrollRevealEasing)
                )
            } else {
                progress.snapTo(0f)
            }
        }

        Box(
            modifier = modifier
                .onGloballyPositioned { coords ->
                    coordsHolder.coords = coords
                    if (!hasMeasured) {
                        hasMeasured = true
                        val visibleNow = isChildInScrollViewport(scrollCtx, coords)
                        if (visibleNow != null && visibleNow != isVisibleInViewport) {
                            isVisibleInViewport = visibleNow
                        }
                    }
                }
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    translationY = (1f - p) * 16.dp.toPx()
                    val s = 0.95f + 0.05f * p
                    scaleX = s
                    scaleY = s
                }
        ) {
            content()
        }
    } else {
        var isPlaced by remember { mutableStateOf(false) }
        val progress = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            delay(350L)
            if (!isPlaced) isPlaced = true
        }
        LaunchedEffect(isPlaced) {
            if (isPlaced && progress.value < 0.99f) {
                if (delayMs > 0L) delay(delayMs)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(RIVO_SCROLL_REVEAL_DURATION_MS, easing = RivoScrollRevealEasing)
                )
            }
        }
        Box(
            modifier = modifier
                .onPlaced { if (!isPlaced) isPlaced = true }
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    translationY = (1f - p) * 16.dp.toPx()
                    val s = 0.95f + 0.05f * p
                    scaleX = s
                    scaleY = s
                }
        ) {
            content()
        }
    }
}

// ─── Rivo Dropdown Menu ───────────────────────────────────────────────────────

/**
 * Styled context menu that matches Ever Dialer's card-based design.
 * Uses a Popup so the menu is statically positioned without jumping on finger release.
 * The shadow is rendered by Compose's draw.shadow (not the window elevation)
 * so it clips correctly to the rounded shape on all API levels.
 */
@Composable
fun RivoDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    slowAnimation: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val liquidGlass = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) }
    val lgDropdownMenu = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_LG_DROPDOWN_MENU, true) }
    val blurEffects = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) }
    val blurDropdownMenu = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_BLUR_DROPDOWN_MENU, true) }
    val lgDropdownConfig = remember(settingsVer) { prefs.getLiquidGlassConfig(PreferenceManager.KEY_LG_DROPDOWN_MENU) }
    val blurDropdownConfig = remember(settingsVer) { prefs.getBlurConfig(PreferenceManager.KEY_BLUR_DROPDOWN_MENU) }
    var showContent by remember { mutableStateOf(false) }
    var animateIn by remember { mutableStateOf(false) }
    val animationsDisabled = remember(settingsVer) {
        PreferenceManager.currentAnimationsDisabled || prefs.isAnimationDisabled()
    }

    LaunchedEffect(expanded, animationsDisabled) {
        if (expanded) {
            showContent = true
            if (animationsDisabled) {
                animateIn = true
            } else {
                withFrameNanos { }
                animateIn = true
            }
        } else {
            animateIn = false
            if (animationsDisabled) showContent = false
        }
    }

    if (showContent) {
        val enterDuration = if (slowAnimation) 520 else 280
        val exitDuration = if (slowAnimation) 360 else 200
        val dimDuration = if (slowAnimation) 520 else 320
        val smoothEaseOut = androidx.compose.animation.core.CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity(prefs) {
                val predictiveBackEnabled = remember(settingsVer) {
                    prefs.getBoolean(PreferenceManager.KEY_PREDICTIVE_BACK_GESTURE, true)
                }
                val backScale = remember { Animatable(1f) }
                val backAlpha = remember { Animatable(1f) }

                PredictiveBackHandler(enabled = expanded && predictiveBackEnabled) { progressFlow ->
                    try {
                        progressFlow.collect { backEvent ->
                            val p = backEvent.progress
                            backScale.snapTo(1f - p * 0.28f)
                            backAlpha.snapTo(1f - p * 0.45f)
                        }
                        onDismissRequest()
                    } catch (e: CancellationException) {
                        backScale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                        backAlpha.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                    }
                }

                val dimAlpha by animateFloatAsState(
                    targetValue = if (animateIn) 0.45f else 0f,
                    animationSpec = tween(if (animationsDisabled) 0 else dimDuration, easing = smoothEaseOut),
                    label = "dimAlpha",
                    finishedListener = { if (!expanded && !animateIn) showContent = false }
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = dimAlpha * backAlpha.value))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDismissRequest
                        )
                        .systemBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedVisibility(
                        visible = animateIn,
                        enter = if (animationsDisabled) EnterTransition.None else (
                            scaleIn(
                                animationSpec = if (slowAnimation) {
                                    tween(durationMillis = enterDuration, easing = smoothEaseOut)
                                } else {
                                    spring(
                                        stiffness = Spring.StiffnessLow,
                                        dampingRatio = Spring.DampingRatioMediumBouncy
                                    )
                                },
                                initialScale = if (slowAnimation) 0.84f else 0.75f,
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            ) + fadeIn(tween(enterDuration, easing = smoothEaseOut))
                        ),
                        exit = if (animationsDisabled) ExitTransition.None else (
                            scaleOut(
                                animationSpec = tween(exitDuration, easing = smoothEaseOut),
                                targetScale = 0.86f,
                                transformOrigin = TransformOrigin(0.5f, 0.5f)
                            ) + fadeOut(tween(exitDuration, easing = smoothEaseOut))
                        )
                    ) {
                        val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                        val menuShape = RoundedCornerShape((appRoundness * (35f / 28f)).dp)
                        val regularMenuShape = RoundedCornerShape((appRoundness * (24f / 28f)).dp)
                        val globalBackdrop = LocalLiquidGlassBackdrop.current
                        val isLandscapeMenu = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                        val useLgDropdown = liquidGlass && lgDropdownMenu && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && globalBackdrop != null
                        val useBlurDropdown = blurEffects && blurDropdownMenu && !useLgDropdown

                        Box(
                            modifier = Modifier
                                .then(
                                    if (isLandscapeMenu) Modifier.widthIn(min = 220.dp, max = 680.dp)
                                    else Modifier.widthIn(min = 220.dp, max = 260.dp).fillMaxWidth()
                                )
                                .then(modifier)
                                .scale(backScale.value)
                                .alpha(backAlpha.value)
                                .then(
                                    if (useLgDropdown) Modifier
                                    else Modifier.shadow(
                                        elevation = 16.dp,
                                        shape = regularMenuShape,
                                        spotColor = Color.Black.copy(alpha = 0.28f),
                                        ambientColor = Color.Black.copy(alpha = 0.12f)
                                    )
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {}
                                )
                        ) {
                            val dropdownShape = if (useLgDropdown) menuShape else regularMenuShape
                            val surfaceWidthMod = if (isLandscapeMenu) Modifier.wrapContentWidth() else Modifier.fillMaxWidth()
                            if (useLgDropdown) {
                                Surface(
                                    modifier = surfaceWidthMod
                                        .drawBackdrop(
                                            backdrop = globalBackdrop!!,
                                            shape = { menuShape },
                                            effects = {
                                                val d = density
                                                colorControls(brightness = lgDropdownConfig.brightness, saturation = lgDropdownConfig.saturation)
                                                if (lgDropdownConfig.blurRadiusDp > 0f) blur(lgDropdownConfig.blurRadiusDp * d)
                                                lens(
                                                    refractionHeight = lgDropdownConfig.refractionHeightDp * d,
                                                    refractionAmount = lgDropdownConfig.refractionAmountDp * d,
                                                    chromaticAberration = lgDropdownConfig.chromaticAberration,
                                                    depthEffect = lgDropdownConfig.depthEffect
                                                )
                                            },
                                            highlight = { Highlight.Plain }
                                        ),
                                    shape = menuShape,
                                    color = Color.Black.copy(alpha = 0.25f),
                                    tonalElevation = 0.dp
                                ) {
                                    RivoDropdownMenuContent(isLandscape = isLandscapeMenu, content = content)
                                }
                            } else if (useBlurDropdown && globalBackdrop != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Surface(
                                    modifier = surfaceWidthMod.drawBackdrop(
                                        backdrop = globalBackdrop,
                                        shape    = { dropdownShape },
                                        effects  = {
                                            val d = density
                                            colorControls(saturation = blurDropdownConfig.saturation)
                                            blur(blurDropdownConfig.blurRadiusDp * d)
                                        },
                                        highlight = { Highlight.Default }
                                    ),
                                    shape = dropdownShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f),
                                    tonalElevation = 0.dp
                                ) {
                                    RivoDropdownMenuContent(isLandscape = isLandscapeMenu, content = content)
                                }
                            } else {
                                Surface(
                                    modifier = surfaceWidthMod,
                                    shape = dropdownShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    tonalElevation = 0.dp
                                ) {
                                    RivoDropdownMenuContent(isLandscape = isLandscapeMenu, content = content)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private object RivoMenuColumnScope : ColumnScope {
    override fun Modifier.weight(weight: Float, fill: Boolean): Modifier = this
    override fun Modifier.align(alignment: Alignment.Horizontal): Modifier = this
    override fun Modifier.alignBy(alignmentLine: androidx.compose.ui.layout.VerticalAlignmentLine): Modifier = this
    override fun Modifier.alignBy(alignmentLineBlock: (androidx.compose.ui.layout.Measured) -> Int): Modifier = this
}

@Composable
private fun RivoDropdownMenuContent(
    isLandscape: Boolean,
    content: @Composable ColumnScope.() -> Unit
) {
    if (!isLandscape) {
        Column(
            modifier = Modifier
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
                .padding(vertical = 8.dp)
        ) { content() }
        return
    }

    Layout(
        modifier = Modifier
            .verticalScroll(androidx.compose.foundation.rememberScrollState())
            .padding(vertical = 8.dp, horizontal = 4.dp),
        content = { RivoMenuColumnScope.content() }
    ) { measurables, constraints ->
        val dividerMaxH = 8.dp.roundToPx()
        val probeW = 220.dp.roundToPx()
        val itemMeasurables = measurables.filter { it.maxIntrinsicHeight(probeW) > dividerMaxH }
        val activeMeasurables = if (itemMeasurables.isNotEmpty()) itemMeasurables else measurables

        val cols = when {
            activeMeasurables.size <= 3 -> 1
            activeMeasurables.size <= 8 || constraints.maxWidth < 540.dp.roundToPx() -> 2
            else -> 3
        }

        if (cols == 1) {
            val targetW = constraints.maxWidth.coerceAtMost(260.dp.roundToPx())
            val itemConstraints = Constraints(
                minWidth = targetW,
                maxWidth = targetW,
                minHeight = 0,
                maxHeight = Constraints.Infinity
            )
            val placeables = measurables.map { it.measure(itemConstraints) }
            val totalH = placeables.sumOf { it.height }
            layout(targetW, totalH) {
                var y = 0
                placeables.forEach { p ->
                    p.placeRelative(0, y)
                    y += p.height
                }
            }
        } else {
            val colGap = 4.dp.roundToPx()
            val rowGap = 2.dp.roundToPx()
            val desiredTotalW = if (cols == 2) 480.dp.roundToPx() else 660.dp.roundToPx()
            val targetW = constraints.maxWidth.coerceAtMost(desiredTotalW)
            val cellW = ((targetW - colGap * (cols - 1)) / cols).coerceAtLeast(1)
            val itemConstraints = Constraints(
                minWidth = cellW,
                maxWidth = cellW,
                minHeight = 0,
                maxHeight = Constraints.Infinity
            )
            val placeables = activeMeasurables.map { it.measure(itemConstraints) }
            val rows = (placeables.size + cols - 1) / cols
            val rowHeights = IntArray(rows) { r ->
                var maxH = 0
                for (c in 0 until cols) {
                    val idx = r * cols + c
                    if (idx < placeables.size) {
                        maxH = maxOf(maxH, placeables[idx].height)
                    }
                }
                maxH
            }
            val totalH = rowHeights.sum() + rowGap * (rows - 1).coerceAtLeast(0)
            val totalLayoutW = cellW * cols + colGap * (cols - 1)
            layout(totalLayoutW, totalH) {
                var y = 0
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val idx = r * cols + c
                        if (idx < placeables.size) {
                            val p = placeables[idx]
                            val x = c * (cellW + colGap)
                            val centeredY = y + (rowHeights[r] - p.height) / 2
                            p.placeRelative(x, centeredY)
                        }
                    }
                    y += rowHeights[r] + rowGap
                }
            }
        }
    }
}

/**
 * A single styled item for [RivoDropdownMenu].
 * Icons are rendered inside a tinted rounded box matching the app's icon containers.
 * Supports destructive (error-coloured) styling.
 */
@Composable
fun RivoDropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    isDestructive: Boolean = false,
    maxLines: Int = 2,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val prefs2 = koinInject<PreferenceManager>()
    val settingsVer2 by prefs2.settingsChanged.collectAsState()
    val liquidGlass2 = remember(settingsVer2) { prefs2.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) }
    val lgDropdown   = remember(settingsVer2) { prefs2.getBoolean(PreferenceManager.KEY_LG_DROPDOWN_MENU, false) }

    // Text color: white only when liquid glass dropdown is fully active
    val textColor  = when {
        isDestructive          -> MaterialTheme.colorScheme.error
        liquidGlass2 && lgDropdown -> Color.White
        else                   -> MaterialTheme.colorScheme.onSurface
    }
    val tintColor  = if (isDestructive) MaterialTheme.colorScheme.error else iconTint
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "rMenuItemScale"
    )

    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (12f / 28f)).dp),
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (icon != null || iconBitmap != null) {
                val solidIcons = remember(settingsVer2) { prefs2.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
                val solidIconsDynamic = remember(settingsVer2) { prefs2.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
                val iconShape = remember(settingsVer2) { prefs2.getIconShape() }
                val solidMode = solidIcons || (liquidGlass2 && lgDropdown)
                val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
                val isSaturatedActive = remember(settingsVer2, isDark) { prefs2.isSaturatedForTheme(isDark) }
                val solidStyle = remember(settingsVer2, isDark) { prefs2.getSolidIconsStyle(isDark) }

                val (iconBgColor, iconTintColor) = when {
                    solidMode && isDestructive -> {
                        if (isDark) {
                            Color(0xFFE57373) to Color(0xFF1C1B1F)
                        } else {
                            Color(0xFFD32F2F) to Color.White
                        }
                    }
                    solidMode -> {
                        if (solidIconsDynamic) {
                            resolveSolidDynamicIconColors(
                                primary = MaterialTheme.colorScheme.primary,
                                primaryContainer = MaterialTheme.colorScheme.primaryContainer,
                                onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer,
                                isDark = isDark,
                                isSaturatedActive = isSaturatedActive,
                                solidStyle = solidStyle
                            )
                        } else {
                            val baseColor = adjustIconColorForTheme(tintColor, isDark)
                            val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(baseColor.toArgb()) > 0.45
                            baseColor to (if (isBright) Color(0xFF1C1B1F) else Color.White)
                        }
                    }
                    isDestructive -> {
                        val adjusted = adjustIconColorForTheme(Color(0xFFD32F2F), isDark)
                        adjusted.copy(alpha = if (isDark) 0.22f else 0.14f) to adjusted
                    }
                    else -> {
                        val adjusted = adjustIconColorForTheme(tintColor, isDark)
                        adjusted.copy(alpha = if (isDark) 0.22f else 0.14f) to adjusted
                    }
                }

                val iconSizeScale = remember(settingsVer2) { prefs2.getIconSizeScale() }
                val iconBgShapeScale = remember(settingsVer2) { prefs2.getIconBgShapeScale() }
                val iconAnimate = remember(settingsVer2) { prefs2.getIconShapeAnimate() }
                val effectiveShapeKey = remember(iconShape, icon?.name ?: text) {
                    IconShapeRegistry.resolveShapeKey(iconShape, icon?.name ?: text)
                }
                val resolvedShape = IconShapeRegistry.resolveShape(effectiveShapeKey, RoundedCornerShape(11.dp), 0.dp)
                val shouldAnimate = iconAnimate && IconShapeRegistry.isExpressive(effectiveShapeKey)
                val rotationAngleProvider = LocalPfpRotationAngle.current

                val effectiveBoxSize = 36.dp * iconBgShapeScale
                val effectiveIconSize = 22.dp * iconSizeScale
                val effectiveBitmapSize = 28.dp * iconSizeScale

                Surface(
                    shape = resolvedShape,
                    color = if (iconBitmap != null) Color.Transparent else iconBgColor,
                    modifier = Modifier
                        .size(effectiveBoxSize)
                        .then(if (shouldAnimate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (shouldAnimate) Modifier.graphicsLayer {
                                    rotationZ = -rotationAngleProvider()
                                    scaleX = 1.18f
                                    scaleY = 1.18f
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconBitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = iconBitmap,
                                contentDescription = null,
                                modifier = Modifier.size(effectiveBitmapSize)
                            )
                        } else if (icon != null) {
                            Icon(
                                imageVector        = icon,
                                contentDescription = null,
                                tint               = iconTintColor,
                                modifier           = Modifier.size(effectiveIconSize)
                            )
                        }
                    }
                }
            }
            Text(
                text       = com.coolappstore.everdialer.by.svhp.controller.util.tr(text),
                style      = MaterialTheme.typography.bodyLarge,
                color      = textColor,
                fontWeight = FontWeight.Medium,
                maxLines   = maxLines,
                overflow   = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier   = Modifier.weight(1f, fill = trailingContent != null)
            )
            if (trailingContent != null) {
                trailingContent()
            }
        }
    }
}

/**
 * A FAB that optionally shows a background-only blur effect (frosted glass).
 * When [useBlur] is true and API >= 31, a blurred background layer is drawn
 * behind the content so the icon remains sharp and fully readable.
 */
@Composable
fun RivoBlurFab(
    onClick: () -> Unit,
    shape: androidx.compose.foundation.shape.RoundedCornerShape,
    useBlur: Boolean,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    if (useBlur) {
        FloatingActionButton(
            onClick = onClick,
            containerColor = containerColor,
            contentColor = contentColor,
            shape = shape,
            elevation = FloatingActionButtonDefaults.elevation(0.dp),
            modifier = modifier
        ) { content() }
    } else {
        FloatingActionButton(
            onClick = onClick,
            containerColor = containerColor,
            contentColor = contentColor,
            shape = shape,
            elevation = FloatingActionButtonDefaults.elevation(0.dp),
            modifier = modifier
        ) { content() }
    }
}

/**
 * Material 3 Slider whose track ends, near-thumb corners, stop dot, step ticks, and thumb
 * adapt smoothly to [LocalCardCornerRadius] while delegating all gesture/range/step logic to [Slider].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RivoSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    @IntRange(from = 0) steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
) {
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val roundScale = appRoundness / 28f
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val thumbWidth by animateDpAsState(
        targetValue = if (isPressed || isDragged) 2.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "rivoSliderThumbW"
    )
    val thumbShape = RoundedCornerShape((2f * roundScale).dp)
    val thumbColor = if (enabled) colors.thumbColor else colors.disabledThumbColor
    val activeTrackColor = if (enabled) colors.activeTrackColor else colors.disabledActiveTrackColor
    val inactiveTrackColor = if (enabled) colors.inactiveTrackColor else colors.disabledInactiveTrackColor
    val activeTickColor = if (enabled) colors.activeTickColor else colors.disabledActiveTickColor
    val inactiveTickColor = if (enabled) colors.inactiveTickColor else colors.disabledInactiveTickColor
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors,
        interactionSource = interactionSource,
        thumb = {
            Box(
                modifier = Modifier
                    .size(width = thumbWidth, height = 44.dp)
                    .clip(thumbShape)
                    .background(thumbColor)
            )
        },
        track = { sliderState ->
            val span = (sliderState.valueRange.endInclusive - sliderState.valueRange.start).coerceAtLeast(0.0001f)
            val fraction = ((sliderState.value - sliderState.valueRange.start) / span).coerceIn(0f, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                val trackH = 16.dp.toPx()
                val trackTop = (size.height - trackH) / 2f
                val trackBottom = trackTop + trackH
                val outerR = (8.dp.toPx() * roundScale).coerceAtMost(trackH / 2f)
                val innerR = (2.dp.toPx() * roundScale).coerceAtMost(trackH / 2f)
                val outerRadius = CornerRadius(outerR, outerR)
                val innerRadius = CornerRadius(innerR, innerR)
                val gapPx = 6.dp.toPx()

                val visualFrac = if (isRtl) 1f - fraction else fraction
                val thumbCenterX = visualFrac * size.width
                val activeStart = if (isRtl) (thumbCenterX + gapPx).coerceAtMost(size.width) else 0f
                val activeEnd = if (isRtl) size.width else (thumbCenterX - gapPx).coerceAtLeast(0f)
                val inactiveStart = if (isRtl) 0f else (thumbCenterX + gapPx).coerceAtMost(size.width)
                val inactiveEnd = if (isRtl) (thumbCenterX - gapPx).coerceAtLeast(0f) else size.width

                if (activeEnd - activeStart > 1f) {
                    val activePath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = activeStart,
                                top = trackTop,
                                right = activeEnd,
                                bottom = trackBottom,
                                topLeftCornerRadius = if (isRtl) innerRadius else outerRadius,
                                topRightCornerRadius = if (isRtl) outerRadius else innerRadius,
                                bottomLeftCornerRadius = if (isRtl) innerRadius else outerRadius,
                                bottomRightCornerRadius = if (isRtl) outerRadius else innerRadius
                            )
                        )
                    }
                    drawPath(activePath, color = activeTrackColor)
                }

                if (inactiveEnd - inactiveStart > 1f) {
                    val inactivePath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = inactiveStart,
                                top = trackTop,
                                right = inactiveEnd,
                                bottom = trackBottom,
                                topLeftCornerRadius = if (isRtl) outerRadius else innerRadius,
                                topRightCornerRadius = if (isRtl) innerRadius else outerRadius,
                                bottomLeftCornerRadius = if (isRtl) outerRadius else innerRadius,
                                bottomRightCornerRadius = if (isRtl) innerRadius else outerRadius
                            )
                        )
                    }
                    drawPath(inactivePath, color = inactiveTrackColor)
                }

                val dotSize = 4.dp.toPx()
                val dotCornerPx = (dotSize / 2f) * roundScale.coerceAtMost(1f)
                val dotCorner = CornerRadius(dotCornerPx, dotCornerPx)
                val inset = 6.dp.toPx()
                val stopX = if (isRtl) inset else (size.width - inset - dotSize)
                if (if (isRtl) inactiveEnd - dotSize > stopX else stopX > inactiveStart) {
                    drawRoundRect(
                        color = activeTrackColor,
                        topLeft = Offset(stopX, (size.height - dotSize) / 2f),
                        size = Size(dotSize, dotSize),
                        cornerRadius = dotCorner
                    )
                }

                if (sliderState.steps > 0) {
                    val totalSegments = sliderState.steps + 1
                    for (i in 0..totalSegments) {
                        val tickFrac = i.toFloat() / totalSegments.toFloat()
                        val mappedX = (if (isRtl) 1f - tickFrac else tickFrac) * (size.width - dotSize)
                        val inGap = kotlin.math.abs((mappedX + dotSize / 2f) - thumbCenterX) < gapPx
                        if (!inGap) {
                            val isTickActive = tickFrac <= fraction + 0.0001f
                            drawRoundRect(
                                color = if (isTickActive) activeTickColor else inactiveTickColor,
                                topLeft = Offset(mappedX, (size.height - dotSize) / 2f),
                                size = Size(dotSize, dotSize),
                                cornerRadius = dotCorner
                            )
                        }
                    }
                }
            }
        }
    )
}

/**
 * Expressive slider that seamlessly delegates to [FancyExpressiveSlider] when
 * Material Expressive is selected, or roundness-adaptive [RivoSlider] when in Material You mode.
 */
@Composable
fun RivoExpressiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    displayValue: String? = null
) {
    if (com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive()) {
        com.coolappstore.everdialer.by.svhp.view.theme.expressive.FancyExpressiveSlider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            valueRange = valueRange,
            displayValue = displayValue
        )
    } else {
        RivoSlider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            modifier = modifier
        )
    }
}
