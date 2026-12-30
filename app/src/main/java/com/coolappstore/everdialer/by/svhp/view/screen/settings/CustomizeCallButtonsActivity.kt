package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.StaticCallButton
import com.coolappstore.everdialer.by.svhp.view.theme.Rivo4Theme
import kotlin.math.roundToInt

class CustomizeCallButtonsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = PreferenceManager(this)
        setContent {
            Rivo4Theme {
                CustomizeCallButtonsScreen(
                    prefs = prefs,
                    onBack = ::finish,
                    onSave = ::finish
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomizeCallButtonsScreen(
    prefs: PreferenceManager,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    var leftX by remember { mutableFloatStateOf(prefs.getLeftAnswerBtnXPercent()) }
    var leftY by remember { mutableFloatStateOf(prefs.getLeftAnswerBtnYPercent()) }
    var rightX by remember { mutableFloatStateOf(prefs.getRightAnswerBtnXPercent()) }
    var rightY by remember { mutableFloatStateOf(prefs.getRightAnswerBtnYPercent()) }
    var endX by remember { mutableFloatStateOf(prefs.getOngoingEndBtnXPercent()) }
    var endY by remember { mutableFloatStateOf(prefs.getOngoingEndBtnYPercent()) }
    var buttonSize by remember { mutableIntStateOf(prefs.getStaticCallButtonSizeDp()) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF20232B), Color(0xFF101116))))
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val sizeDp = buttonSize.dp

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Incoming call", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text("Jane Doe", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Medium)
            Text("+1 (555) 019-2834", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                "Drag the green answer buttons and red end-call button",
                color = Color.White.copy(alpha = 0.65f),
                style = MaterialTheme.typography.labelSmall
            )
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter),
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.96f),
            tonalElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Button size", style = MaterialTheme.typography.titleSmall)
                    Text("$buttonSize dp", style = MaterialTheme.typography.labelLarge)
                }
                Slider(
                    value = buttonSize.toFloat(),
                    onValueChange = { buttonSize = it.roundToInt().coerceIn(48, 120) },
                    valueRange = 48f..120f,
                    steps = 71
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TextButton(onClick = {
                        leftX = 0.05f
                        leftY = 0.80f
                        rightX = 0.75f
                        rightY = 0.80f
                        endX = 0.08f
                        endY = 0.82f
                        buttonSize = 72
                    }) {
                        Text("Reset to Default")
                    }
                    Button(onClick = {
                        prefs.setLeftAnswerBtnXPercent(leftX)
                        prefs.setLeftAnswerBtnYPercent(leftY)
                        prefs.setRightAnswerBtnXPercent(rightX)
                        prefs.setRightAnswerBtnYPercent(rightY)
                        prefs.setOngoingEndBtnXPercent(endX)
                        prefs.setOngoingEndBtnYPercent(endY)
                        prefs.setStaticCallButtonSizeDp(buttonSize)
                        onSave()
                    }) {
                        Text("Save")
                    }
                }
            }
        }

        CenterAlignedTopAppBar(
            modifier = Modifier.align(Alignment.TopCenter),
            title = {
                Text(
                    "Customize Call Buttons",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            )
        )

        EditableCallMockButton(
            positionX = leftX,
            positionY = leftY,
            size = sizeDp,
            color = Color(0xFF2E7D32),
            icon = Icons.Default.Call,
            label = "Answer left",
            areaWidthPx = widthPx,
            areaHeightPx = heightPx,
            onPositionChange = { leftX = it.first; leftY = it.second }
        )
        EditableCallMockButton(
            positionX = rightX,
            positionY = rightY,
            size = sizeDp,
            color = Color(0xFF2E7D32),
            icon = Icons.Default.Call,
            label = "Answer right",
            areaWidthPx = widthPx,
            areaHeightPx = heightPx,
            onPositionChange = { rightX = it.first; rightY = it.second }
        )
        EditableCallMockButton(
            positionX = endX,
            positionY = endY,
            size = sizeDp,
            color = Color(0xFFD32F2F),
            icon = Icons.Default.CallEnd,
            label = "End call",
            areaWidthPx = widthPx,
            areaHeightPx = heightPx,
            onPositionChange = { endX = it.first; endY = it.second }
        )
    }
}

@Composable
private fun EditableCallMockButton(
    positionX: Float,
    positionY: Float,
    size: androidx.compose.ui.unit.Dp,
    color: Color,
    icon: ImageVector,
    label: String,
    areaWidthPx: Float,
    areaHeightPx: Float,
    onPositionChange: (Pair<Float, Float>) -> Unit
) {
    val density = LocalDensity.current
    val sizePx = with(density) { size.toPx() }
    val widthPx = areaWidthPx.coerceAtLeast(1f)
    val heightPx = areaHeightPx.coerceAtLeast(1f)
    val latestPosition = rememberUpdatedState(positionX to positionY)
    val latestPositionChange = rememberUpdatedState(onPositionChange)
    val currentX = (positionX * widthPx).coerceIn(0f, (widthPx - sizePx).coerceAtLeast(0f))
    val currentY = (positionY * heightPx).coerceIn(0f, (heightPx - sizePx).coerceAtLeast(0f))

    Box(
        modifier = Modifier
            .offset { IntOffset(currentX.roundToInt(), currentY.roundToInt()) }
            .size(size)
            .pointerInput(widthPx, heightPx, sizePx) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val (xPercent, yPercent) = latestPosition.value
                    val x = (xPercent * widthPx + dragAmount.x)
                        .coerceIn(0f, (widthPx - sizePx).coerceAtLeast(0f))
                    val y = (yPercent * heightPx + dragAmount.y)
                        .coerceIn(0f, (heightPx - sizePx).coerceAtLeast(0f))
                    latestPositionChange.value(x / widthPx to y / heightPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        StaticCallButton(
            size = size,
            color = color,
            icon = icon,
            description = label,
            onClick = {},
            modifier = Modifier.fillMaxSize()
        )
    }
}
