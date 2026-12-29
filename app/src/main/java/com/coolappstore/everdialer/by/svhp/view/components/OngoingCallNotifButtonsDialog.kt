package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.coolappstore.everdialer.by.svhp.controller.util.NotificationButtonPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import org.koin.compose.koinInject

@Composable
fun OngoingCallNotifButtonsDialog(
    onDismissRequest: () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val rowHeightDp = 52.dp
    val rowHeightPx = with(density) { rowHeightDp.toPx() }
    var draggedKey by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableStateOf(0f) }

    val buttonOrder = remember {
        mutableStateListOf<String>().apply {
            addAll(NotificationButtonPrefs.getOrder(prefs))
        }
    }
    var disabledIds by remember {
        mutableStateOf(NotificationButtonPrefs.getDisabled(prefs))
    }

    fun persistOrder() {
        NotificationButtonPrefs.setOrder(prefs, buttonOrder.toList())
    }

    fun resetToDefault() {
        val defaults = NotificationButtonPrefs.DEFAULT_ORDER.split(",").map { it.trim() }.filter { it.isNotBlank() }
        buttonOrder.clear()
        buttonOrder.addAll(defaults)
        persistOrder()
        val defaultDisabled = NotificationButtonPrefs.DEFAULT_DISABLED.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
        disabledIds = defaultDisabled
        NotificationButtonPrefs.setDisabled(prefs, defaultDisabled)
    }

    val activeCount = buttonOrder.count { it !in disabledIds }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = { Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(tr("Ongoing Call")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val maxListHeight = (LocalConfiguration.current.screenHeightDp.dp * 0.55f).coerceAtLeast(240.dp)
                val scrollState = rememberScrollState()
                val canScroll = scrollState.maxValue > 0

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxListHeight)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = if (canScroll) 10.dp else 0.dp)
                            .verticalScroll(scrollState)
                    ) {
                        buttonOrder.forEach { buttonId ->
                            val spec = NotificationButtonPrefs.specFor(buttonId) ?: return@forEach
                            val isDragging = draggedKey == buttonId
                            val isChecked = buttonId !in disabledIds
                            val canEnable = isChecked || activeCount < NotificationButtonPrefs.MAX_ACTIVE
                            key(buttonId) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isDragging) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceVariant,
                                    tonalElevation = if (isDragging) 8.dp else 0.dp,
                                    shadowElevation = if (isDragging) 6.dp else 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .zIndex(if (isDragging) 10f else 0f)
                                        .graphicsLayer {
                                            translationY = if (isDragging) dragOffsetY else 0f
                                            scaleX = if (isDragging) 1.02f else 1f
                                            scaleY = if (isDragging) 1.02f else 1f
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(rowHeightDp)
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = spec.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = if (isChecked) spec.color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            tr(spec.label),
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Checkbox(
                                            checked = isChecked,
                                            enabled = canEnable,
                                            onCheckedChange = { checked ->
                                                NotificationButtonPrefs.setEnabled(prefs, buttonId, checked)
                                                disabledIds = NotificationButtonPrefs.getDisabled(prefs)
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = MaterialTheme.colorScheme.primary,
                                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.DragHandle,
                                            contentDescription = "Reorder ${spec.label}",
                                            tint = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .padding(start = 4.dp)
                                                .pointerInput(buttonId) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            draggedKey = buttonId
                                                            dragOffsetY = 0f
                                                        },
                                                        onDragEnd = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                            persistOrder()
                                                        },
                                                        onDragCancel = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                            persistOrder()
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragOffsetY += dragAmount.y
                                                            val currentIdx = buttonOrder.indexOf(buttonId)
                                                            if (currentIdx != -1) {
                                                                val threshold = rowHeightPx * 0.6f
                                                                if (dragOffsetY > threshold && currentIdx < buttonOrder.lastIndex) {
                                                                    val item = buttonOrder.removeAt(currentIdx)
                                                                    buttonOrder.add(currentIdx + 1, item)
                                                                    dragOffsetY -= rowHeightPx
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                } else if (dragOffsetY < -threshold && currentIdx > 0) {
                                                                    val item = buttonOrder.removeAt(currentIdx)
                                                                    buttonOrder.add(currentIdx - 1, item)
                                                                    dragOffsetY += rowHeightPx
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { resetToDefault() }) {
                    Text(tr("Reset"))
                }
                Button(onClick = onDismissRequest) {
                    Text(tr("Done"))
                }
            }
        }
    )
}
