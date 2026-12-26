package com.ghostmode.app.ui.presets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.PowerOff
import androidx.compose.material.icons.outlined.PowerSettingsNew
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ghostmode.app.R
import com.ghostmode.app.data.Preset
import com.ghostmode.app.ui.components.CodeBlock
import com.ghostmode.app.ui.components.GhostCard
import com.ghostmode.app.ui.components.IconBadge
import com.ghostmode.app.ui.components.LocalGhostCornerRadius
import com.ghostmode.app.ui.components.ScreenPadding
import com.ghostmode.app.ui.components.SectionHeader
import com.ghostmode.app.ui.components.cloverBlobShape
import com.ghostmode.app.ui.components.ghostCardColor
import com.ghostmode.app.ui.components.scallopedShape
import com.ghostmode.app.ui.components.teardropShape
import com.ghostmode.app.ui.components.wavyEdgeShape
import com.ghostmode.app.ui.theme.MonoStyle

private const val SEPARATOR = "\u0000"

/** Saves a [Preset] across configuration changes without making it Parcelable. */
val PresetSaver: Saver<Preset?, String> = Saver(
    save = { preset ->
        preset?.let {
            listOf(
                it.id, it.title, it.description,
                it.onCommands.joinToString("\n"), it.offCommands.joinToString("\n"),
                it.networkMaskCaptureCommand.orEmpty(), it.isBuiltIn.toString(),
                it.titleRes.toString(), it.descriptionRes.toString()
            ).joinToString(SEPARATOR)
        } ?: ""
    },
    restore = { raw ->
        if (raw.isEmpty()) null else raw.split(SEPARATOR).let { parts ->
            Preset(
                id = parts[0],
                title = parts[1],
                description = parts[2],
                onCommands = parts[3].lines().filter { it.isNotBlank() },
                offCommands = parts[4].lines().filter { it.isNotBlank() },
                networkMaskCaptureCommand = parts[5].ifEmpty { null },
                isBuiltIn = parts[6].toBoolean(),
                titleRes = parts[7].toInt(),
                descriptionRes = parts[8].toInt()
            )
        }
    }
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PresetEditorDialog(initial: Preset, onSave: (Preset) -> Unit, onDismiss: () -> Unit) {
    var title by rememberSaveable { mutableStateOf(initial.title) }
    var description by rememberSaveable { mutableStateOf(initial.description) }
    var onText by rememberSaveable { mutableStateOf(initial.onCommands.joinToString("\n")) }
    var offText by rememberSaveable { mutableStateOf(initial.offCommands.joinToString("\n")) }
    var capture by rememberSaveable { mutableStateOf(initial.networkMaskCaptureCommand.orEmpty()) }

    val onCommands = onText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val offCommands = offText.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val canSave = title.isNotBlank() && onCommands.isNotEmpty() && offCommands.isNotEmpty()

    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val peachTint = if (isLight) Color(0xFFD9644A) else Color(0xFFFFB59D)
    val greenTint = if (isLight) Color(0xFF2E6B52) else Color(0xFF8CD9B8)
    val blueTint = if (isLight) Color(0xFF3362B5) else Color(0xFFA0C2FF)
    val purpleTint = if (isLight) Color(0xFF6B4FA2) else Color(0xFFD0BCFF)

    val density = LocalDensity.current
    val cornerDp = LocalGhostCornerRadius.current
    val heroShape = remember(density, cornerDp) {
        with(density) { wavyEdgeShape(waves = 8, amplitudePx = 2.5.dp.toPx(), cornerRadiusPx = cornerDp.toPx()) }
    }
    val closeBlobShape = remember { cloverBlobShape(lobes = 3, amplitudeFraction = 0.14f) }
    val heroBadgeShape = remember { scallopedShape(lobes = 10, amplitudeFraction = 0.10f) }
    val detailsBadgeShape = remember { cloverBlobShape(lobes = 4, amplitudeFraction = 0.12f, rotationDeg = 45f) }
    val onBadgeShape = remember { scallopedShape(lobes = 12, amplitudeFraction = 0.08f) }
    val offBadgeShape = remember { scallopedShape(lobes = 10, amplitudeFraction = 0.09f) }
    val captureBadgeShape = remember { scallopedShape(lobes = 8, amplitudeFraction = 0.10f) }
    val infoBadgeShape = remember { cloverBlobShape(lobes = 3, amplitudeFraction = 0.14f) }
    val pillShape = remember { teardropShape() }

    val savePreset = {
        onSave(
            initial.copy(
                title = title.trim(),
                description = description.trim(),
                onCommands = onCommands,
                offCommands = offCommands,
                networkMaskCaptureCommand = capture.trim().ifEmpty { null },
                isBuiltIn = false,
                titleRes = 0,
                descriptionRes = 0
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.systemBars,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        ),
                        title = {
                            Text(
                                text = stringResource(if (initial.id.isEmpty()) R.string.editor_title_new else R.string.editor_title_edit),
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        navigationIcon = {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(40.dp)
                                    .clip(closeBlobShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(onClick = onDismiss) {
                                    Icon(Icons.Outlined.Close, stringResource(R.string.action_cancel))
                                }
                            }
                        },
                        actions = {
                            Button(
                                enabled = canSave,
                                onClick = savePreset,
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                                modifier = Modifier.padding(end = 8.dp)
                            ) {
                                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold)
                            }
                        }
                    )
                }
            ) { padding ->
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
                val fieldShape = RoundedCornerShape(16.dp)
                val commandStyle = MonoStyle.copy(textDirection = TextDirection.Ltr, textAlign = TextAlign.Left)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = ScreenPadding, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Expressive hero banner
                    Surface(
                        shape = heroShape,
                        color = if (isLight) Color(0xFFE6DCFA) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.Layers,
                                tint = if (isLight) Color(0xFF4A2E83) else MaterialTheme.colorScheme.onPrimaryContainer,
                                container = if (isLight) Color(0xFFD5C5F6) else MaterialTheme.colorScheme.primaryContainer,
                                size = 46,
                                shape = heroBadgeShape
                            )
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(if (initial.id.isEmpty()) R.string.editor_title_new else R.string.editor_title_edit),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) Color(0xFF2D1B4E) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = stringResource(R.string.editor_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isLight) Color(0xFF4A3870) else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    SectionHeader(
                        text = stringResource(R.string.editor_section_details),
                        dotColor = purpleTint
                    )

                    GhostCard(color = ghostCardColor()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.Description,
                                tint = purpleTint,
                                size = 38,
                                shape = detailsBadgeShape
                            )
                            Text(
                                text = stringResource(R.string.editor_section_details),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(stringResource(R.string.editor_field_title)) },
                            singleLine = true,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(stringResource(R.string.editor_field_description)) },
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SectionHeader(
                        text = stringResource(R.string.editor_section_commands),
                        dotColor = greenTint
                    )

                    GhostCard(color = ghostCardColor()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.PowerSettingsNew,
                                tint = greenTint,
                                size = 38,
                                shape = onBadgeShape
                            )
                            Text(
                                text = stringResource(R.string.editor_field_on),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = pillShape,
                                color = greenTint.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${onCommands.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = greenTint,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = onText,
                            onValueChange = { onText = it },
                            supportingText = { Text(stringResource(R.string.editor_one_per_line)) },
                            textStyle = commandStyle,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp)
                        )
                    }

                    GhostCard(color = ghostCardColor()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.PowerOff,
                                tint = peachTint,
                                size = 38,
                                shape = offBadgeShape
                            )
                            Text(
                                text = stringResource(R.string.editor_field_off),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = pillShape,
                                color = peachTint.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "${offCommands.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = peachTint,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = offText,
                            onValueChange = { offText = it },
                            supportingText = { Text(stringResource(R.string.editor_one_per_line)) },
                            textStyle = commandStyle,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp)
                        )
                    }

                    GhostCard(color = ghostCardColor()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.CellTower,
                                tint = blueTint,
                                size = 38,
                                shape = captureBadgeShape
                            )
                            Text(
                                text = stringResource(R.string.editor_field_capture),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = capture,
                            onValueChange = { capture = it },
                            supportingText = { Text(stringResource(R.string.editor_capture_hint)) },
                            singleLine = true,
                            textStyle = commandStyle,
                            shape = fieldShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    SectionHeader(
                        text = stringResource(R.string.editor_placeholders_title),
                        dotColor = blueTint
                    )

                    GhostCard(color = ghostCardColor()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconBadge(
                                icon = Icons.Outlined.Code,
                                tint = blueTint,
                                size = 38,
                                shape = infoBadgeShape
                            )
                            Text(
                                text = stringResource(R.string.editor_placeholders_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("-s 0", "{{SAVED_MASK}}", "{{IMS_PACKAGES}}").forEach { token ->
                                Surface(
                                    shape = pillShape,
                                    color = blueTint.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = token,
                                        style = MonoStyle,
                                        color = blueTint,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.editor_placeholders_text),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        enabled = canSave,
                        onClick = savePreset,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().height(54.dp)
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_save),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

/** Shows exactly which commands an imported file contains before anything is saved. */
@Composable
fun ImportConfirmDialog(presets: List<Preset>, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Outlined.WarningAmber, null) },
        title = { Text(pluralStringResource(R.plurals.import_title, presets.size, presets.size)) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(stringResource(R.string.import_warning), style = MaterialTheme.typography.bodyMedium)
                presets.forEach { preset ->
                    Text(preset.title, style = MaterialTheme.typography.titleSmall)
                    CodeBlock(
                        (preset.onCommands.map { "ON  $it" } + preset.offCommands.map { "OFF $it" }).joinToString("\n")
                    )
                }
            }
        },
        confirmButton = { Button(onClick = onConfirm) { Text(stringResource(R.string.action_import)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}
