package com.modiprincekr.thedialer.view.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import org.koin.compose.koinInject

enum class RippleTrigger {
    SINGLE_TAP,
    LONG_PRESS,
    BEFORE_SCROLL,
    SECTION_CHANGE,
    DELETE_ITEMS,
    PLACE_CALL,
    SWIPE_GESTURES,
    VIEW_DETAILS,
    BACK_GESTURES
}

data class RippleEvent(
    val id: Long,
    val x: Float,
    val y: Float,
    val timestamp: Long = System.currentTimeMillis()
)

object LiquidRippleController {
    private val _rippleEvent = MutableStateFlow<RippleEvent?>(null)
    val rippleEvent = _rippleEvent.asStateFlow()

    private var eventCounter = 0L
    private val lastTriggerTimes = java.util.concurrent.ConcurrentHashMap<RippleTrigger, Long>()

    fun trigger(x: Float, y: Float) {
        _rippleEvent.value = RippleEvent(
            id = ++eventCounter,
            x = x,
            y = y
        )
    }

    fun triggerIfEnabled(
        prefs: PreferenceManager,
        trigger: RippleTrigger,
        x: Float,
        y: Float
    ) {
        if (!prefs.rippleEnabled.value) return
        val allowed = when (trigger) {
            RippleTrigger.SINGLE_TAP -> prefs.rippleTriggerSingleTap.value
            RippleTrigger.LONG_PRESS -> prefs.rippleTriggerLongPress.value
            RippleTrigger.BEFORE_SCROLL -> prefs.rippleTriggerBeforeScroll.value
            RippleTrigger.SECTION_CHANGE -> prefs.rippleTriggerSectionChange.value
            RippleTrigger.DELETE_ITEMS -> prefs.rippleTriggerDeleteItems.value
            RippleTrigger.PLACE_CALL -> prefs.rippleTriggerPlaceCall.value
            RippleTrigger.SWIPE_GESTURES -> prefs.rippleTriggerSwipeGestures.value
            RippleTrigger.VIEW_DETAILS -> prefs.rippleTriggerViewDetails.value
            RippleTrigger.BACK_GESTURES -> prefs.rippleTriggerBackGestures.value
        }
        if (!allowed) return
        val now = android.os.SystemClock.uptimeMillis()
        val prev = lastTriggerTimes[trigger] ?: 0L
        if (now - prev < 120L) return
        lastTriggerTimes[trigger] = now
        trigger(x, y)
    }

    fun triggerCentered(
        context: android.content.Context,
        trigger: RippleTrigger,
        prefs: PreferenceManager? = null
    ) {
        val resolvedPrefs = prefs ?: runCatching {
            org.koin.core.context.GlobalContext.get().get<PreferenceManager>()
        }.getOrNull() ?: PreferenceManager(context)
        val dm = context.resources.displayMetrics
        triggerIfEnabled(
            prefs = resolvedPrefs,
            trigger = trigger,
            x = dm.widthPixels / 2f,
            y = dm.heightPixels / 2f
        )
    }
}

private const val AGSL_RIPPLE_SHADER = """
    uniform shader composable;
    uniform float2 center;
    uniform float progress;
    uniform float amount;
    uniform float2 resolution;

    half4 main(float2 fragCoord) {
        float2 dir = fragCoord - center;
        float dist = length(dir);
        float maxDim = length(resolution);
        float currentRadius = progress * maxDim * 0.95;
        float bandWidth = max(48.0, 95.0 * amount);
        float diff = dist - currentRadius;

        if (abs(diff) < bandWidth * 2.5 && dist > 1.0) {
            float gaussian = exp(-pow(diff / bandWidth, 2.0));
            float edgeEnvelope = sin(clamp(progress, 0.0, 1.0) * 3.14159265);
            float wave = sin((diff / bandWidth) * 3.14159265);
            float rawDisp = wave * 28.0 * amount * gaussian * (0.35 + 0.65 * (1.0 - progress)) * (0.25 + 0.75 * edgeEnvelope);
            float maxMag = 28.0 * max(0.1, amount);
            float displacement = clamp(rawDisp, -maxMag, maxMag);
            float2 uvOffset = (dir / dist) * displacement;
            float2 sampleCoord = clamp(fragCoord + uvOffset, float2(0.0), resolution);
            return composable.eval(sampleCoord);
        }
        return composable.eval(fragCoord);
    }
"""

@Composable
fun LiquidRippleContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val prefs: PreferenceManager = koinInject()

    val rippleEnabled by prefs.rippleEnabled.collectAsState()
    val rippleSpeed by prefs.rippleSpeed.collectAsState()
    val rippleAmount by prefs.rippleAmount.collectAsState()
    val triggerSingleTap by prefs.rippleTriggerSingleTap.collectAsState()
    val triggerLongPress by prefs.rippleTriggerLongPress.collectAsState()
    val triggerBeforeScroll by prefs.rippleTriggerBeforeScroll.collectAsState()
    val triggerSwipeGestures by prefs.rippleTriggerSwipeGestures.collectAsState()

    var containerSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }
    val progressAnim = remember { Animatable(0f) }
    var currentCenter by remember { mutableStateOf(Offset.Zero) }

    val activeRipple by LiquidRippleController.rippleEvent.collectAsState()

    LaunchedEffect(rippleEnabled) {
        if (!rippleEnabled) {
            progressAnim.snapTo(0f)
        }
    }

    LaunchedEffect(activeRipple, rippleEnabled) {
        val event = activeRipple ?: return@LaunchedEffect
        if (!rippleEnabled) {
            progressAnim.snapTo(0f)
            return@LaunchedEffect
        }
        currentCenter = Offset(event.x, event.y)
        progressAnim.snapTo(0f)
        val durationMs = ((1400f - (rippleSpeed.coerceIn(-5.0f, 5.0f) * 220f)).toInt()).coerceIn(280, 2600)
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearOutSlowInEasing)
        )
    }

    val progress = progressAnim.value
    val isRippleActive = rippleEnabled && progress > 0f && progress < 1f

    val runtimeShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                RuntimeShader(AGSL_RIPPLE_SHADER)
            } catch (_: Throwable) {
                null
            }
        } else null
    }

    val shaderModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && runtimeShader != null) {
        Modifier.graphicsLayer {
            if (isRippleActive && containerSize.width > 0 && containerSize.height > 0) {
                try {
                    runtimeShader.setFloatUniform("center", currentCenter.x, currentCenter.y)
                    runtimeShader.setFloatUniform("progress", progress)
                    runtimeShader.setFloatUniform("amount", rippleAmount)
                    runtimeShader.setFloatUniform("resolution", containerSize.width, containerSize.height)
                    val effect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "composable")
                    renderEffect = effect.asComposeRenderEffect()
                } catch (_: Throwable) {
                    renderEffect = null
                }
            } else {
                renderEffect = null
            }
        }
    } else {
        Modifier.drawWithContent {
            drawContent()
            if (isRippleActive) {
                val maxDim = hypot(size.width, size.height) * 0.95f
                val currentRadius = progress * maxDim
                val ringStroke = 36.dp.toPx() * rippleAmount
                val alpha = (1f - progress) * 0.45f * rippleAmount.coerceAtMost(1.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = alpha * 0.8f),
                            Color(0xFF00BCD4).copy(alpha = alpha * 0.45f),
                            Color.Transparent
                        ),
                        center = currentCenter,
                        radius = (currentRadius + ringStroke).coerceAtLeast(1f)
                    ),
                    radius = currentRadius,
                    center = currentCenter,
                    style = Stroke(width = ringStroke)
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it.toSize() }
            .pointerInput(rippleEnabled, triggerSingleTap, triggerLongPress, triggerBeforeScroll, triggerSwipeGestures) {
                if (!rippleEnabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(pass = PointerEventPass.Initial, requireUnconsumed = false)
                    val downPos = down.position
                    var isDragOrScroll = false
                    var longPressFired = false
                    val longPressTimeout = viewConfiguration.longPressTimeoutMillis
                    val touchSlop = viewConfiguration.touchSlop
                    val startTime = System.currentTimeMillis()

                    while (true) {
                        val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                        val currentChange = event.changes.firstOrNull { it.id == down.id } ?: break
                        val elapsed = System.currentTimeMillis() - startTime

                        if (!isDragOrScroll && !longPressFired && elapsed >= longPressTimeout) {
                            if (triggerLongPress) {
                                LiquidRippleController.triggerIfEnabled(
                                    prefs, RippleTrigger.LONG_PRESS, downPos.x, downPos.y
                                )
                            }
                            longPressFired = true
                        }

                        val delta = currentChange.position - downPos
                        val diff = delta.getDistance()
                        if (!isDragOrScroll && diff > touchSlop) {
                            isDragOrScroll = true
                            val isHorizontalSwipe = abs(delta.x) > abs(delta.y) * 1.25f
                            if (isHorizontalSwipe) {
                                if (triggerSwipeGestures) {
                                    LiquidRippleController.triggerIfEnabled(
                                        prefs, RippleTrigger.SWIPE_GESTURES,
                                        currentChange.position.x, currentChange.position.y
                                    )
                                }
                            } else {
                                if (triggerBeforeScroll) {
                                    LiquidRippleController.triggerIfEnabled(
                                        prefs, RippleTrigger.BEFORE_SCROLL,
                                        currentChange.position.x, currentChange.position.y
                                    )
                                }
                            }
                        }

                        if (!currentChange.pressed) {
                            if (!isDragOrScroll && !longPressFired && triggerSingleTap) {
                                LiquidRippleController.triggerIfEnabled(
                                    prefs, RippleTrigger.SINGLE_TAP,
                                    currentChange.position.x, currentChange.position.y
                                )
                            }
                            break
                        }
                    }
                }
            }
            .then(shaderModifier)
    ) {
        content()
    }
}
