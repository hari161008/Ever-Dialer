/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.coolappstore.evercallrecorder.by.svhp.R
import com.coolappstore.evercallrecorder.by.svhp.integrations.scrcpy.ScrcpyAudioCodec
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.data.recordings.RecordingDirection
import com.coolappstore.evercallrecorder.by.svhp.data.recordings.RecordingMetadata
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.ShizucallrecorderTheme
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import com.coolappstore.evercallrecorder.by.svhp.utils.RecordingFileNameFormatter

/**
 * Dialog for selecting file name format.
 * @param initialFormat The format string to show when the dialog opens, usually the currently saved user preference.
 * @param onConfirm Called with the new format string when the user taps "OK".
 * @param onDismiss Called when the user taps "Cancel" or outside the dialog.
 */
@Composable
fun FileNameFormatDialog(
    initialFormat: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by remember { mutableStateOf(initialFormat) }
    val context = LocalContext.current

    val previewState = remember(text) {
        val fakeMetadata = RecordingMetadata(
            rawPhoneNumber = "+1234567890",
            direction = RecordingDirection.INCOMING,
            standardizedNumber = "+1234567890",
            isCrossCountry = false,
            isEnriched = true
        )
        val result = RecordingFileNameFormatter.formatFileName(
            context, fakeMetadata, ScrcpyAudioCodec.OPUS, customFormat = text,
            fallbackContactName = "John Doe"
        )
        result
    }

    val placeholders = RecordingFileNameFormatter.FileNamePlaceholder.entries
    val descriptionsTexts = placeholders.map { com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(it.descriptionResId) }

    val descriptions = buildAnnotatedString {
        placeholders.forEachIndexed { index, placeholder ->
            pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
            append(placeholder.tag) // Bold placeholder tag
            pop()
            append(" - ${descriptionsTexts[index]}")
            // Add newline after every placeholder except last one
            if (index < placeholders.size - 1) {
                append("\n")
            }
        }
    }

    val appRoundness = rememberRecorderAppRoundness()
    AlertDialog(
        shape = recorderScaledShape(appRoundness, 28f),
        title = { Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_file_name_template)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    isError = text.isBlank(),
                    shape = recorderScaledShape(appRoundness, 14f),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_file_name_template_placeholders),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = descriptions,
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.settings_file_name_template_placeholders_preview, previewState),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        onDismissRequest = onDismiss,
        confirmButton = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(
                    onClick = { text = AppPreferences.DefaultsValue.FILE_NAME_TEMPLATE }
                ) {
                    Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_reset))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_cancel))
                    }
                    Button(
                        onClick = { onConfirm(text) },
                        enabled = text.isNotBlank()
                    ) {
                        Text(com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtrRes(R.string.general_ok))
                    }
                }
            }
        }
    )
}

/**
 * Dialog Previw.
 */
@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ShizucallrecorderTheme(darkTheme = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            FileNameFormatDialog(
                initialFormat = AppPreferences.DefaultsValue.FILE_NAME_TEMPLATE,
                onConfirm = {},
                onDismiss = {}
            )
        }
    }
}

