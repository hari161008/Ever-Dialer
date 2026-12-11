package com.coolappstore.evercallrecorder.by.svhp.ui.common

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val RIVO_PREFS_NAME = "rivo_prefs"
private const val KEY_SCROLL_ANIMATION = "scroll_animation_enabled"
private val RecorderScrollRevealEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private const val RECORDER_SCROLL_REVEAL_DURATION_MS = 320

@Composable
fun rememberRivoScrollAnimationEnabled(): Boolean {
    val context = LocalContext.current
    val sharedPrefs = remember(context) {
        context.getSharedPreferences(RIVO_PREFS_NAME, Context.MODE_PRIVATE)
    }
    var enabled by remember(sharedPrefs) {
        mutableStateOf(sharedPrefs.getBoolean(KEY_SCROLL_ANIMATION, true))
    }
    DisposableEffect(sharedPrefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { sp, key ->
            if (key == KEY_SCROLL_ANIMATION || key == null) {
                enabled = sp.getBoolean(KEY_SCROLL_ANIMATION, true)
            }
        }
        sharedPrefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { sharedPrefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return enabled
}

/**
 * Wraps a list item with the same fade-in scroll animation used across Ever Dialer,
 * gated by Settings → Appearance → Scroll Animation (`rivo_prefs`).
 */
@Composable
fun ScrollAnimatedItem(
    enabled: Boolean? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scrollAnimEnabled = enabled ?: rememberRivoScrollAnimationEnabled()
    if (scrollAnimEnabled) {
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
                    animationSpec = tween(RECORDER_SCROLL_REVEAL_DURATION_MS, easing = RecorderScrollRevealEasing)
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
