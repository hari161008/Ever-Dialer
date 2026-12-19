/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.coolappstore.evercallrecorder.by.svhp.R
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.ShizucallrecorderTheme
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness

/**
 * Popup asking the user where call recordings should be saved: a user-chosen folder
 * (accessible from any file manager) or the app's own private internal storage
 * (only accessible from within Ever Call Recorder, for extra privacy).
 *
 * Shown both during first-time onboarding (Permissions screen) and from Settings, whenever the
 * user wants to (re)configure where recordings live.
 *
 * @param onChooseFolder  Called when the user picks "Choose a Folder". The caller is responsible
 *                        for launching the SAF folder picker afterwards.
 * @param onChoosePrivate Called when the user picks "Save Privately In-App".
 * @param onDismiss       Called when the user dismisses the dialog without choosing.
 */
@Composable
fun StorageLocationDialog(
    onChooseFolder: () -> Unit,
    onChoosePrivate: () -> Unit,
    onDismiss: () -> Unit
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !isLandscape),
        modifier = if (isLandscape) {
            Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        } else {
            Modifier
        },
        shape = recorderScaledShape(rememberRecorderAppRoundness(), 28f),
        title = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_title), fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StorageOptionCard(
                            icon = Icons.Outlined.Folder,
                            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_folder_title),
                            description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_folder_description),
                            onClick = onChooseFolder,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        StorageOptionCard(
                            icon = Icons.Outlined.Lock,
                            title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_private_title),
                            description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_private_description),
                            onClick = onChoosePrivate,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                } else {
                    StorageOptionCard(
                        icon = Icons.Outlined.Folder,
                        title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_folder_title),
                        description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_folder_description),
                        onClick = onChooseFolder
                    )
                    StorageOptionCard(
                        icon = Icons.Outlined.Lock,
                        title = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_private_title),
                        description = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.storage_choice_private_description),
                        onClick = onChoosePrivate
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_cancel)) }
        }
    )
}

@Composable
private fun StorageOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = recorderScaledShape(rememberRecorderAppRoundness(), 16f),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StorageLocationDialogPreview() {
    ShizucallrecorderTheme {
        StorageLocationDialog(onChooseFolder = {}, onChoosePrivate = {}, onDismiss = {})
    }
}
