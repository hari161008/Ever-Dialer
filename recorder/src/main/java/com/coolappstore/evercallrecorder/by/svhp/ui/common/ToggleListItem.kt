/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.ui.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.ShizucallrecorderTheme

/** A list row with an expressive switch and optional tonal icon badge. Tapping anywhere on the row toggles the switch. */
@Composable
fun ToggleListItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.primary,
    iconContentColor: Color? = null
) {
    val contentAlpha = if (enabled) 1f else 0.38f
    ListItem(
        modifier = modifier.clickable(enabled = enabled) { onCheckedChange(!checked) },
        leadingContent = if (icon != null) {
            {
                ExpressiveIconBadge(
                    icon = icon,
                    containerColor = iconContainerColor.copy(alpha = if (enabled) 1f else 0.4f),
                    contentColor = iconContentColor?.copy(alpha = contentAlpha)
                )
            }
        } else null,
        headlineContent = {
            Text(
                text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(label),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
            )
        },
        supportingContent = if (description != null) {
            {
                Text(
                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr(description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        } else null,
        trailingContent = {
            ExpressiveSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewToggleListItem() {
    ShizucallrecorderTheme(darkTheme = false) {
        Column {
            ToggleListItem(
                label = "Example Checked Toggle",
                checked = true,
                onCheckedChange = {},
                description = "This is what a toggle list item looks like"
            )

            ToggleListItem(
                label = "Example Unchecked Toggle",
                checked = false,
                onCheckedChange = {},
                description = "This is what a toggle list item looks like"
            )

            ToggleListItem(
                label = "Example Disabled Toggle",
                checked = false,
                enabled = false,
                onCheckedChange = {},
                description = "This is what a toggle list item looks like"
            )
        }
    }
}
