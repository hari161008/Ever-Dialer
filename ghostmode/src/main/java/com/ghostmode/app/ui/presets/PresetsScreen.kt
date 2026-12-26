package com.ghostmode.app.ui.presets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghostmode.app.R
import com.ghostmode.app.data.Preset
import com.ghostmode.app.ui.MainViewModel
import com.ghostmode.app.ui.components.AlertCard
import com.ghostmode.app.ui.components.CodeBlock
import com.ghostmode.app.ui.components.LocalGhostCornerRadius
import com.ghostmode.app.ui.components.ScreenPadding
import com.ghostmode.app.ui.components.cloverBlobShape
import com.ghostmode.app.ui.components.ghostCardColor
import com.ghostmode.app.ui.components.scallopedShape
import com.ghostmode.app.ui.components.teardropShape
import com.ghostmode.app.ui.components.wavyEdgeShape
import com.ghostmode.app.ui.presetDescription
import com.ghostmode.app.ui.presetTitle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PresetsScreen(
    vm: MainViewModel,
    contentPadding: PaddingValues,
    onImport: () -> Unit,
    onExport: () -> Unit
) {
    val presets by vm.presets.collectAsStateWithLifecycle()
    val activeId by vm.activePresetId.collectAsStateWithLifecycle()
    val isOn by vm.isOn.collectAsStateWithLifecycle()
    val snapshot by vm.appliedSnapshot.collectAsStateWithLifecycle()
    val pendingImport by vm.pendingImport.collectAsStateWithLifecycle()

    var editing by rememberSaveable(stateSaver = PresetSaver) { mutableStateOf<Preset?>(null) }
    var deleting by rememberSaveable(stateSaver = PresetSaver) { mutableStateOf<Preset?>(null) }
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val selectedId = if (isOn) snapshot?.presetId ?: activeId else activeId
    val duplicateSuffix = stringResource(R.string.preset_copy_suffix)
    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val density = LocalDensity.current
    val moreBlobShape = remember { cloverBlobShape(lobes = 3, amplitudeFraction = 0.14f) }
    val fabShape = remember(density) {
        with(density) { wavyEdgeShape(waves = 4, amplitudePx = 2.5.dp.toPx(), cornerRadiusPx = 24.dp.toPx()) }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = ScreenPadding,
                end = ScreenPadding,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.presets_title),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            stringResource(R.string.presets_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(moreBlobShape)
                                .background(if (isLight) Color(0xFFD5C4F7) else MaterialTheme.colorScheme.primaryContainer)
                                .clickable(role = Role.Button) { menuOpen = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.MoreVert,
                                contentDescription = stringResource(R.string.action_more),
                                tint = if (isLight) Color(0xFF2B1B4D) else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.presets_import)) },
                                leadingIcon = { Icon(Icons.Outlined.FileDownload, null) },
                                onClick = { menuOpen = false; onImport() }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.presets_export)) },
                                leadingIcon = { Icon(Icons.Outlined.FileUpload, null) },
                                enabled = presets.any { !it.isBuiltIn },
                                onClick = { menuOpen = false; onExport() }
                            )
                        }
                    }
                }
            }
            if (isOn) {
                item {
                    AlertCard(
                        icon = Icons.Outlined.Lock,
                        title = stringResource(R.string.presets_locked_title),
                        text = stringResource(R.string.presets_locked_text),
                        container = MaterialTheme.colorScheme.surfaceContainerHigh,
                        content = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            itemsIndexed(presets, key = { _, preset -> preset.id }) { index, preset ->
                PresetCard(
                    index = index,
                    preset = preset,
                    selected = preset.id == selectedId,
                    locked = isOn,
                    onSelect = { vm.selectPreset(preset.id) },
                    onDuplicate = { title ->
                        vm.savePreset(
                            preset.copy(
                                id = "",
                                title = "$title $duplicateSuffix",
                                isBuiltIn = false,
                                titleRes = 0,
                                descriptionRes = 0
                            )
                        )
                    },
                    onEdit = { editing = preset },
                    onDelete = { deleting = preset }
                )
            }
        }

        Surface(
            onClick = { editing = Preset("", "", "", emptyList(), emptyList(), null, isBuiltIn = false) },
            shape = fabShape,
            color = if (isLight) Color(0xFFF7A78B) else MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = if (isLight) Color(0xFF3A1408) else MaterialTheme.colorScheme.onTertiaryContainer,
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = ScreenPadding, bottom = contentPadding.calculateBottomPadding() + 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Text(
                    stringResource(R.string.presets_new),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    editing?.let { preset ->
        PresetEditorDialog(
            initial = preset,
            onSave = { saved ->
                vm.savePreset(saved)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }

    deleting?.let { preset ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(stringResource(R.string.preset_delete_title)) },
            text = { Text(stringResource(R.string.preset_delete_text, preset.title)) },
            confirmButton = {
                TextButton(onClick = {
                    vm.deletePreset(preset.id)
                    deleting = null
                }) { Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }

    pendingImport?.let { parsed ->
        ImportConfirmDialog(presets = parsed, onConfirm = vm::confirmImport, onDismiss = vm::cancelImport)
    }
}

@Composable
private fun PresetCard(
    index: Int,
    preset: Preset,
    selected: Boolean,
    locked: Boolean,
    onSelect: () -> Unit,
    onDuplicate: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by rememberSaveable(preset.id) { mutableStateOf(false) }
    val title = presetTitle(preset)
    val description = presetDescription(preset)
    val scheme = MaterialTheme.colorScheme
    val isLight = scheme.surface.luminance() >= 0.5f
    val density = LocalDensity.current
    val cornerDp = LocalGhostCornerRadius.current
    val selectedCardShape = remember(density, cornerDp) {
        with(density) { wavyEdgeShape(waves = 9, amplitudePx = 2.5.dp.toPx(), cornerRadiusPx = cornerDp.toPx()) }
    }
    val cardColor = when {
        selected -> if (isLight) Color(0xFFFBE2D6) else Color(0xFF3E261E)
        index % 2 == 0 -> ghostCardColor()
        else -> if (isLight) Color(0xFFF4EFFA) else scheme.surfaceContainer
    }
    val pillBg = if (isLight) Color(0xFFE4D8FA) else scheme.primaryContainer
    val pillFg = if (isLight) Color(0xFF2D1B4E) else scheme.onPrimaryContainer
    val actionShape = remember { teardropShape() }

    Surface(
        onClick = onSelect,
        enabled = !locked || selected,
        shape = if (selected) selectedCardShape else RoundedCornerShape(cornerDp),
        color = cardColor,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth().animateContentSize()
    ) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                ExpressiveSelectionIndicator(
                    selected = selected,
                    lobes = if (index % 3 == 2) 10 else 12,
                    isPolygon = index % 3 == 2,
                    modifier = Modifier.padding(top = 2.dp, end = 12.dp)
                )
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(Modifier.width(8.dp))
                        Badge(if (preset.isBuiltIn) R.string.preset_builtin else R.string.preset_custom, preset.isBuiltIn)
                    }
                    if (description.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            maxLines = if (expanded) Int.MAX_VALUE else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            AnimatedVisibility(expanded) {
                Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.preset_on_commands), style = MaterialTheme.typography.labelLarge, color = scheme.primary)
                    CodeBlock(preset.onCommands.joinToString("\n"))
                    Text(stringResource(R.string.preset_off_commands), style = MaterialTheme.typography.labelLarge, color = scheme.primary)
                    CodeBlock(preset.offCommands.joinToString("\n"))
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBg)
                        .clickable(role = Role.Button) { expanded = !expanded }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = pillFg,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        stringResource(if (expanded) R.string.preset_hide_commands else R.string.preset_show_commands),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = pillFg
                    )
                }
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 36.dp)
                        .clip(actionShape)
                        .background(pillBg)
                        .clickable(role = Role.Button) { onDuplicate(title) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.action_duplicate),
                        tint = pillFg,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (!preset.isBuiltIn) {
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 36.dp)
                            .clip(actionShape)
                            .background(pillBg)
                            .clickable(role = Role.Button, onClick = onEdit),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.action_edit),
                            tint = pillFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    val deleteEnabled = !(locked && selected)
                    Box(
                        modifier = Modifier
                            .size(width = 40.dp, height = 36.dp)
                            .clip(actionShape)
                            .background(if (deleteEnabled) pillBg else pillBg.copy(alpha = 0.45f))
                            .clickable(enabled = deleteEnabled, role = Role.Button, onClick = onDelete),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.action_delete),
                            tint = if (deleteEnabled) pillFg else pillFg.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveSelectionIndicator(
    selected: Boolean,
    lobes: Int,
    isPolygon: Boolean,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val selectedShape = remember { scallopedShape(lobes = 10, amplitudeFraction = 0.11f) }
    if (selected) {
        Box(
            modifier = modifier
                .size(22.dp)
                .clip(selectedShape)
                .background(scheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(scheme.onPrimary)
            )
        }
    } else {
        val strokeColor = scheme.onSurfaceVariant
        Canvas(modifier = modifier.size(22.dp)) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = minOf(cx, cy) - 1.dp.toPx()
            val path = Path()
            if (isPolygon) {
                val sides = 10
                for (i in 0 until sides) {
                    val angle = (2.0 * PI * i) / sides
                    val x = cx + maxR * cos(angle).toFloat()
                    val y = cy + maxR * sin(angle).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            } else {
                val amp = maxR * 0.08f
                val baseR = maxR - amp
                val steps = lobes * 10
                for (i in 0 until steps) {
                    val angle = (2.0 * PI * i) / steps
                    val r = baseR + amp * cos(lobes * angle).toFloat()
                    val x = cx + r * cos(angle).toFloat()
                    val y = cy + r * sin(angle).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            drawPath(path = path, color = strokeColor, style = Stroke(width = 1.6.dp.toPx()))
        }
    }
}

@Composable
private fun Badge(textRes: Int, builtIn: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val isLight = scheme.surface.luminance() >= 0.5f
    val density = LocalDensity.current
    val badgeShape = remember(density) {
        with(density) { wavyEdgeShape(waves = 5, amplitudePx = 1.4.dp.toPx(), cornerRadiusPx = 6.dp.toPx()) }
    }
    Surface(
        shape = badgeShape,
        color = when {
            builtIn && isLight -> Color(0xFFF6C8B6)
            builtIn -> scheme.tertiaryContainer
            isLight -> Color(0xFFE4D8FA)
            else -> scheme.primaryContainer
        },
        contentColor = when {
            builtIn && isLight -> Color(0xFF5E2B19)
            builtIn -> scheme.onTertiaryContainer
            isLight -> Color(0xFF2D1B4E)
            else -> scheme.onPrimaryContainer
        }
    ) {
        Text(
            stringResource(textRes),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
