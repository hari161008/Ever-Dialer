package com.modiprincekr.thedialer.view.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun LiquidGlassPanel(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color = MaterialTheme.colorScheme.surface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    blurRadius: Dp = 18.dp,
    isGlassActive: Boolean = true,
    isBlurActive: Boolean = true,
    showSpecularSheen: Boolean = true,
    content: @Composable () -> Unit
) {
    if (!isGlassActive && !isBlurActive) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(tintColor)
        ) {
            content()
        }
        return
    }

    val alpha = if (isGlassActive) 0.34f else 0.48f
    val baseFill = tintColor.copy(alpha = alpha)

    val borderBrush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.55f),
            accentColor.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.25f)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
    ) {
        // 1. Frosted Blur Backdrop (on API 31+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadius > 0.dp && isBlurActive) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(radius = blurRadius)
                    .background(baseFill)
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(baseFill)
            )
        }

        // 2. Specular Liquid Lens Rim / Sheen
        if (showSpecularSheen) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.38f),
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // 3. Foreground content
        content()
    }
}
