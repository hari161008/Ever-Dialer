package com.supernova.networkswitch.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** Bridges host app translations into the standalone `:networkswitch` library module. */
object NetworkSwitchBridge {
    @Volatile
    var translator: ((String) -> String)? = null
}

val LocalNetworkSwitchCornerRadius = compositionLocalOf { 28.dp }
val LocalNetworkSwitchTranslator = compositionLocalOf<(String) -> String> {
    { key -> NetworkSwitchBridge.translator?.invoke(key) ?: key }
}

@Composable
fun nsTr(text: String): String = LocalNetworkSwitchTranslator.current(text)

fun nsTranslate(text: String): String = NetworkSwitchBridge.translator?.invoke(text) ?: text

@Composable
fun nsScaledShape(baseDp: Float): RoundedCornerShape {
    val appRoundness = LocalNetworkSwitchCornerRadius.current.value.coerceAtLeast(0f)
    return RoundedCornerShape((appRoundness * (baseDp / 28f)).dp)
}

@Composable
fun nsPillShape(): RoundedCornerShape {
    val appRoundness = LocalNetworkSwitchCornerRadius.current.value.coerceAtLeast(0f)
    val percent = ((appRoundness / 28f) * 50f).roundToInt().coerceIn(0, 50)
    return RoundedCornerShape(percent)
}

@Composable
fun nsCardShape(): RoundedCornerShape = nsScaledShape(28f)

/** Shared rounded-corner shape used across all Network Switch cards, matching the host app's
 *  expressive Material You design language. */
val NetworkSwitchCardShape = RoundedCornerShape(28.dp)

@Composable
fun CardSection(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconContainerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primaryContainer,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = nsCardShape(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (icon != null) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(iconContainerColor, nsPillShape()),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = nsTr(title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row { actions() }
            }
            content()
        }
    }
}
