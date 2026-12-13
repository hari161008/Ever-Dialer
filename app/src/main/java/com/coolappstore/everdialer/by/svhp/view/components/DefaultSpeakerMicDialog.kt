package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr

@Composable
internal fun AppNameStyleRadioOptionRow(
    label: String,
    subLabel: String? = null,
    selected: Boolean,
    cornerRadiusDp: Float,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape((cornerRadiusDp * (12f / 28f)).dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr(label),
                    style = MaterialTheme.typography.bodyLarge
                )
                if (subLabel != null) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tr(subLabel),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun DefaultSpeakerMicDialog(
    prefs: PreferenceManager,
    onDismiss: () -> Unit
) {
    var selectedSpeaker by remember {
        mutableStateOf(
            prefs.getString(PreferenceManager.KEY_DEFAULT_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EXTERNAL)
                ?: PreferenceManager.SPEAKER_ROUTE_EXTERNAL
        )
    }
    var usePreviousConfig by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_USE_PREVIOUS_CALL_AUDIO_CONFIG, false))
    }
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(appRoundness.dp),
        title = { Text(tr("Default Ongoing Call Speaker")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AppNameStyleRadioOptionRow(
                    label = "External speaker",
                    subLabel = "Uses connected Bluetooth or headset; falls back to ear speaker",
                    selected = selectedSpeaker == PreferenceManager.SPEAKER_ROUTE_EXTERNAL,
                    cornerRadiusDp = appRoundness,
                    onClick = {
                        selectedSpeaker = PreferenceManager.SPEAKER_ROUTE_EXTERNAL
                        prefs.setString(PreferenceManager.KEY_DEFAULT_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EXTERNAL)
                    }
                )
                AppNameStyleRadioOptionRow(
                    label = "Ear speaker",
                    subLabel = "Uses phone earpiece",
                    selected = selectedSpeaker == PreferenceManager.SPEAKER_ROUTE_EAR,
                    cornerRadiusDp = appRoundness,
                    onClick = {
                        selectedSpeaker = PreferenceManager.SPEAKER_ROUTE_EAR
                        prefs.setString(PreferenceManager.KEY_DEFAULT_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_EAR)
                    }
                )
                AppNameStyleRadioOptionRow(
                    label = "Speaker",
                    subLabel = "Uses phone loudspeaker",
                    selected = selectedSpeaker == PreferenceManager.SPEAKER_ROUTE_SPEAKER,
                    cornerRadiusDp = appRoundness,
                    onClick = {
                        selectedSpeaker = PreferenceManager.SPEAKER_ROUTE_SPEAKER
                        prefs.setString(PreferenceManager.KEY_DEFAULT_SPEAKER_ROUTE, PreferenceManager.SPEAKER_ROUTE_SPEAKER)
                    }
                )

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 6.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                Surface(
                    shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                    color = if (usePreviousConfig) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val next = !usePreviousConfig
                            usePreviousConfig = next
                            prefs.setBoolean(PreferenceManager.KEY_USE_PREVIOUS_CALL_AUDIO_CONFIG, next)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Use previously used configuration"),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (usePreviousConfig) FontWeight.SemiBold else FontWeight.Normal
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tr("Automatically restore the speaker route used in your previous call"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        RivoSwitch(
                            checked = usePreviousConfig,
                            onCheckedChange = {
                                usePreviousConfig = it
                                prefs.setBoolean(PreferenceManager.KEY_USE_PREVIOUS_CALL_AUDIO_CONFIG, it)
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Done"))
            }
        }
    )
}

@Composable
fun DefaultRingPriorityDialog(
    prefs: PreferenceManager,
    onDismiss: () -> Unit
) {
    var selectedPriority by remember {
        mutableStateOf(
            prefs.getString(PreferenceManager.KEY_DEFAULT_RING_PRIORITY, PreferenceManager.RING_PRIORITY_BOTH)
                ?: PreferenceManager.RING_PRIORITY_BOTH
        )
    }
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    val options = remember {
        listOf(
            Triple(
                PreferenceManager.RING_PRIORITY_BOTH,
                "Both External and Phone Speaker",
                "Ring on both phone speaker and connected Bluetooth or headset"
            ),
            Triple(
                PreferenceManager.RING_PRIORITY_EXTERNAL_ONLY,
                "External speaker only if connected",
                "Ring only through connected Bluetooth or headset; falls back to phone speaker"
            ),
            Triple(
                PreferenceManager.RING_PRIORITY_PHONE_ONLY,
                "Phone speaker only even if external connected",
                "Always ring through phone speaker even when external audio is connected"
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(appRoundness.dp),
        title = { Text(tr("Default Ring Priority")) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEach { (key, label, subLabel) ->
                    val select = {
                        selectedPriority = key
                        prefs.setString(PreferenceManager.KEY_DEFAULT_RING_PRIORITY, key)
                        onDismiss()
                    }
                    AppNameStyleRadioOptionRow(
                        label = label,
                        subLabel = subLabel,
                        selected = selectedPriority == key,
                        cornerRadiusDp = appRoundness,
                        onClick = select
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel"))
            }
        }
    )
}
