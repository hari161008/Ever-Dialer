package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun StaticCallButton(
    size: Dp,
    color: Color,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(size).semantics { contentDescription = description },
        shape = CircleShape,
        color = color,
        shadowElevation = 6.dp
    ) {
        androidx.compose.foundation.layout.Box(
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
fun StaticCallButtonsOverlay(
    incoming: Boolean,
    buttonSize: Dp,
    leftAnswerX: Float,
    leftAnswerY: Float,
    rightAnswerX: Float,
    rightAnswerY: Float,
    ongoingEndX: Float,
    ongoingEndY: Float,
    onAnswer: () -> Unit,
    onEndCall: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val maxX = (maxWidth - buttonSize).coerceAtLeast(0.dp)
        val maxY = (maxHeight - buttonSize).coerceAtLeast(0.dp)

        fun position(xPercent: Float, yPercent: Float): Modifier {
            val x = (maxWidth * xPercent.coerceIn(0f, 1f)).coerceIn(0.dp, maxX)
            val y = (maxHeight * yPercent.coerceIn(0f, 1f)).coerceIn(0.dp, maxY)
            return Modifier.offset(x = x, y = y)
        }

        if (incoming) {
            StaticCallButton(
                size = buttonSize,
                color = Color(0xFF2E7D32),
                icon = Icons.Default.Call,
                description = "Answer call",
                onClick = onAnswer,
                modifier = position(leftAnswerX, leftAnswerY)
            )
            StaticCallButton(
                size = buttonSize,
                color = Color(0xFF2E7D32),
                icon = Icons.Default.Call,
                description = "Answer call",
                onClick = onAnswer,
                modifier = position(rightAnswerX, rightAnswerY)
            )
        } else {
            StaticCallButton(
                size = buttonSize,
                color = Color(0xFFD32F2F),
                icon = Icons.Default.CallEnd,
                description = "End call",
                onClick = onEndCall,
                modifier = position(ongoingEndX, ongoingEndY)
            )
        }
    }
}
