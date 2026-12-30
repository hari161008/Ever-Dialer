package com.ghostmode.app.ui.home

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LooksOne
import androidx.compose.material.icons.outlined.LooksTwo
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Troubleshoot
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.AlarmOff
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.Button
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghostmode.app.R
import com.ghostmode.app.data.ImsUnbindPolicy
import com.ghostmode.app.data.RestartHint
import com.ghostmode.app.data.SessionStats
import com.ghostmode.app.data.SimSlotMode
import com.ghostmode.app.system.SimCard
import com.ghostmode.app.system.SimCarriers
import com.ghostmode.app.shell.ShellBackend
import com.ghostmode.app.shell.ShizukuStatus
import com.ghostmode.app.support.UpdateState
import com.ghostmode.app.ui.Format
import com.ghostmode.app.ui.MainViewModel
import com.ghostmode.app.ui.components.AlertCard
import com.ghostmode.app.ui.components.GhostCard
import com.ghostmode.app.ui.components.IconBadge
import com.ghostmode.app.ui.components.InfoChip
import com.ghostmode.app.ui.components.LocalGhostCornerRadius
import com.ghostmode.app.ui.components.ScreenPadding
import com.ghostmode.app.ui.components.SettingsGroup
import com.ghostmode.app.ui.components.SettingsRow
import com.ghostmode.app.ui.components.StatusPill
import com.ghostmode.app.ui.components.SwitchRow
import com.ghostmode.app.ui.components.cloverBlobShape
import com.ghostmode.app.ui.components.ghostCardColor
import com.ghostmode.app.ui.components.scallopedShape
import com.ghostmode.app.ui.components.spokenAs
import com.ghostmode.app.ui.components.wavyEdgeShape
import com.ghostmode.app.ui.presetTitle
import com.ghostmode.app.ui.theme.LocalGhostColors
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: MainViewModel,
    contentPadding: PaddingValues,
    onOpenPresets: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenStats: () -> Unit,
    onEditSchedule: () -> Unit,
    onEditSim: () -> Unit,
    onOpenUrl: (String) -> Unit,
    showHeaderTitle: Boolean = true,
    onOpenLog: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    showMainButton: Boolean? = null,
    onToggleMainButton: ((Boolean) -> Unit)? = null,
    longPressAction: String? = null,
    onSelectLongPressAction: ((String) -> Unit)? = null
) {
    val isOn by vm.isOn.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val backend by vm.backend.collectAsStateWithLifecycle()
    val shizukuStatus by vm.shizukuStatus.collectAsStateWithLifecycle()
    val needsReapply by vm.needsReapply.collectAsStateWithLifecycle()
    val restartHint by vm.restartHint.collectAsStateWithLifecycle()
    val imsUnbindPolicy by vm.imsUnbindPolicy.collectAsStateWithLifecycle()
    val sinceMs by vm.isOnSinceMs.collectAsStateWithLifecycle()
    val presets by vm.presets.collectAsStateWithLifecycle()
    val activePresetId by vm.activePresetId.collectAsStateWithLifecycle()
    val snapshot by vm.appliedSnapshot.collectAsStateWithLifecycle()
    val pendingRestoreCommands by vm.pendingRestoreCommands.collectAsStateWithLifecycle()
    val simMode by vm.simSlotMode.collectAsStateWithLifecycle()
    val simCards by vm.simCards.collectAsStateWithLifecycle()
    val timerFireAt by vm.timerFireAtMs.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val scheduleEnabled by vm.scheduleEnabled.collectAsStateWithLifecycle()
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    val updateState by vm.updateState.collectAsStateWithLifecycle()
    val systemStatus by vm.systemStatus.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showLongPressPicker by rememberSaveable { mutableStateOf(false) }

    val now by produceState(System.currentTimeMillis(), isOn, timerFireAt) {
        while (true) {
            value = System.currentTimeMillis()
            delay(TICK_MS)
        }
    }

    val appliedPresetId = if (isOn) snapshot?.presetId ?: activePresetId else activePresetId
    val preset = presets.firstOrNull { it.id == appliedPresetId }
    val hasBackend = backend != null
    val timerArmed = timerFireAt > now

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (showHeaderTitle) {
            Header(backend = backend, shizukuStatus = shizukuStatus)
        }

        // Restore commands that failed at the last turn-off (#32).
        if (pendingRestoreCommands.isNotEmpty()) {
            AlertCard(
                icon = Icons.Outlined.RestartAlt,
                title = stringResource(R.string.restore_pending_title),
                text = stringResource(R.string.restore_pending_text),
                container = MaterialTheme.colorScheme.errorContainer,
                content = MaterialTheme.colorScheme.onErrorContainer
            ) {
                TextButton(onClick = vm::dismissPendingRestore, enabled = !isBusy) {
                    Text(stringResource(R.string.action_dismiss_restore))
                }
                Button(onClick = vm::retryRestore, enabled = hasBackend && !isBusy) {
                    Text(stringResource(R.string.action_retry_restore))
                }
            }
        }

        if (needsReapply) {
            AlertCard(
                icon = Icons.Outlined.RestartAlt,
                title = stringResource(R.string.alert_reapply_title),
                text = stringResource(R.string.alert_reapply_text),
                container = MaterialTheme.colorScheme.errorContainer,
                content = MaterialTheme.colorScheme.onErrorContainer
            ) {
                TextButton(onClick = vm::turnOff, enabled = !isBusy) { Text(stringResource(R.string.action_turn_off)) }
                Button(onClick = vm::reapply, enabled = !isBusy) { Text(stringResource(R.string.action_reapply)) }
            }
        }

        if (imsUnbindPolicy == ImsUnbindPolicy.ASK) {
            AlertCard(
                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                title = stringResource(R.string.alert_reboot_question_title),
                text = stringResource(R.string.alert_reboot_question_text),
                container = MaterialTheme.colorScheme.tertiaryContainer,
                content = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                TextButton(onClick = { vm.answerRebootQuestion(restartedByUser = false) }) {
                    Text(stringResource(R.string.action_restarted_by_itself))
                }
                Button(onClick = { vm.answerRebootQuestion(restartedByUser = true) }) {
                    Text(stringResource(R.string.action_restarted_by_me))
                }
            }
        }

        if (restartHint != RestartHint.NONE && !needsReapply) {
            val volteForced = restartHint == RestartHint.VOLTE_FORCED
            // The user once answered "by itself" (#7): offer to take that back.
            val unbindBlocked = volteForced && imsUnbindPolicy == ImsUnbindPolicy.BLOCKED
            // It restarted by itself again after "Try again": say so, and don't offer it any more.
            val unbindBlockedForGood = volteForced && imsUnbindPolicy == ImsUnbindPolicy.BLOCKED_FOR_GOOD
            AlertCard(
                icon = Icons.Outlined.Call,
                title = stringResource(if (volteForced) R.string.alert_volte_forced_title else R.string.alert_check_calls_title),
                text = stringResource(
                    when {
                        unbindBlockedForGood -> R.string.alert_volte_forced_blocked_for_good_text
                        unbindBlocked -> R.string.alert_volte_forced_blocked_text
                        volteForced -> R.string.alert_volte_forced_text
                        else -> R.string.alert_check_calls_text
                    }
                ),
                container = if (volteForced) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
                content = if (volteForced) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                // No Restart button any more: with Samsung's IMS app left enabled (#36), a restart only lets calls back in.
                actions = when {
                    unbindBlocked -> {
                        {
                            TextButton(onClick = vm::retryWithoutRestart, enabled = hasBackend && !isBusy) {
                                Text(stringResource(R.string.action_retry_without_restart))
                            }
                        }
                    }
                    !volteForced -> {
                        {
                            TextButton(onClick = vm::confirmCallsBlocked) {
                                Text(stringResource(R.string.action_calls_blocked))
                            }
                        }
                    }
                    else -> null
                }
            )
        }

        if (!hasBackend) BackendAlert(shizukuStatus, vm)

        (updateState as? UpdateState.Available)?.let { available ->
            AlertCard(
                icon = Icons.Outlined.NewReleases,
                title = stringResource(R.string.alert_update_title, available.release.versionName),
                text = stringResource(R.string.alert_update_text),
                container = MaterialTheme.colorScheme.surfaceContainerHigh,
                content = MaterialTheme.colorScheme.onSurface
            ) {
                TextButton(onClick = vm::dismissUpdate) { Text(stringResource(R.string.action_later)) }
                Button(onClick = {
                    onOpenUrl(available.release.pageUrl)
                    vm.dismissUpdate()
                }) { Text(stringResource(R.string.action_open_release)) }
            }
        }

        val needsAlarms = scheduleEnabled || timerArmed
        if (needsAlarms && !systemStatus.canScheduleExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlertCard(
                icon = Icons.Outlined.AlarmOff,
                title = stringResource(R.string.alert_alarms_title),
                text = stringResource(R.string.alert_alarms_text),
                container = MaterialTheme.colorScheme.tertiaryContainer,
                content = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                FilledTonalButton(onClick = {
                    context.startActivitySafely(
                        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                    )
                }) { Text(stringResource(R.string.action_allow)) }
            }
        } else if (needsAlarms && !systemStatus.isBatteryExempt) {
            AlertCard(
                icon = Icons.Outlined.BatteryAlert,
                title = stringResource(R.string.alert_battery_title),
                text = stringResource(R.string.alert_battery_text),
                container = MaterialTheme.colorScheme.tertiaryContainer,
                content = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                FilledTonalButton(onClick = { context.requestIgnoreBatteryOptimizations() }) {
                    Text(stringResource(R.string.action_allow))
                }
            }
        }

        val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
        val density = LocalDensity.current
        val cornerDp = LocalGhostCornerRadius.current
        val heroCardShape = remember(density, cornerDp) {
            with(density) { wavyEdgeShape(waves = 8, amplitudePx = 2.5.dp.toPx(), cornerRadiusPx = cornerDp.toPx()) }
        }
        val wavyPillShape = remember(density) {
            with(density) { wavyEdgeShape(waves = 5, amplitudePx = 1.6.dp.toPx(), cornerRadiusPx = 16.dp.toPx()) }
        }
        val heroBg by animateColorAsState(
            targetValue = if (isOn) {
                if (isLight) Color(0xFFFFF3EC) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                ghostCardColor()
            },
            animationSpec = tween(450),
            label = "heroCardBg"
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = heroCardShape,
            color = heroBg,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!showHeaderTitle) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        val (label, dotColor, pillBg) = when (backend) {
                            ShellBackend.ROOT -> Triple(
                                stringResource(R.string.backend_root),
                                if (isLight) Color(0xFFE07052) else LocalGhostColors.current.success,
                                if (isLight) Color(0xFFFBE5DD) else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            ShellBackend.SHIZUKU -> Triple(
                                stringResource(R.string.backend_shizuku),
                                if (isLight) Color(0xFFE07052) else LocalGhostColors.current.success,
                                if (isLight) Color(0xFFFBE5DD) else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            null -> Triple(
                                stringResource(
                                    if (shizukuStatus == ShizukuStatus.NO_PERMISSION) R.string.backend_no_permission else R.string.backend_none
                                ),
                                MaterialTheme.colorScheme.error,
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                            )
                        }
                        StatusPill(text = label, dotColor = dotColor, containerColor = pillBg, shape = wavyPillShape)
                    }
                }
                GhostHero(
                    isOn = isOn,
                    isBusy = isBusy,
                    enabled = hasBackend || isOn,
                    stateDescription = stringResource(if (isOn) R.string.status_title_on else R.string.status_title_off),
                    onClick = vm::toggle
                )
                Text(
                    text = stringResource(
                        when {
                            isBusy -> R.string.status_title_busy
                            isOn -> R.string.status_title_on
                            else -> R.string.status_title_off
                        }
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        when {
                            !hasBackend && !isOn -> R.string.status_subtitle_no_access
                            isOn -> R.string.status_subtitle_on
                            else -> R.string.status_subtitle_off
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(16.dp))
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InfoChip(
                        icon = Icons.Outlined.Layers,
                        text = preset?.let { presetTitle(it) } ?: "—",
                        containerColor = if (isLight) Color(0xFFF8D8CA) else Color(0xFF4A2E23),
                        contentColor = if (isLight) Color(0xFF4A2215) else Color(0xFFFFD6C7),
                        shape = wavyPillShape
                    )
                    val chipMode = snapshot?.slots?.let(::simModeOf) ?: simMode
                    InfoChip(
                        icon = simIcon(chipMode),
                        text = simLabel(chipMode, simCards),
                        spokenText = simSpokenLabel(chipMode, simCards),
                        containerColor = if (isLight) Color(0xFFE6DCFA) else Color(0xFF33284A),
                        contentColor = if (isLight) Color(0xFF2D1B4E) else Color(0xFFE8DDFF),
                        shape = wavyPillShape
                    )
                    if (isOn && sinceMs > 0) {
                        InfoChip(
                            icon = Icons.Outlined.Timer,
                            text = stringResource(R.string.chip_active_for, Format.duration(context, now - sinceMs)),
                            shape = wavyPillShape
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = isOn) {
            TimerCard(
                timerFireAt = timerFireAt,
                now = now,
                onArmMinutes = vm::armTimerMinutes,
                onArmMillis = vm::armTimerMillis,
                onArmClock = vm::armTimerAtClock,
                onArmMorning = vm::armTimerUntilMorning,
                onCancel = vm::cancelTimer
            )
        }

        val cloverShape = remember { cloverBlobShape(lobes = 4, amplitudeFraction = 0.12f, rotationDeg = 45f) }
        val scallop12 = remember { scallopedShape(lobes = 12, amplitudeFraction = 0.08f) }
        val scallop10 = remember { scallopedShape(lobes = 10, amplitudeFraction = 0.09f) }
        val scallop8 = remember { scallopedShape(lobes = 8, amplitudeFraction = 0.10f) }

        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                icon = Icons.Outlined.SimCard,
                title = stringResource(R.string.tile_sim),
                value = simLabel(simMode, simCards),
                valueSpokenText = simSpokenLabel(simMode, simCards),
                onClick = onEditSim,
                containerColor = if (isLight) Color(0xFFEDE2FC) else Color(0xFF2B223E),
                iconTint = if (isLight) Color(0xFF6B4FA2) else Color(0xFFD0BCFF),
                badgeContainerColor = if (isLight) Color(0xFFD7C4F8) else Color(0xFF3E3159),
                badgeShape = cloverShape,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            QuickTile(
                icon = Icons.Outlined.Schedule,
                title = stringResource(R.string.tile_schedule),
                value = Format.scheduleSummary(context, schedules, separator = "\n") ?: stringResource(R.string.value_off),
                onClick = onEditSchedule,
                containerColor = if (isLight) Color(0xFFDCEEE5) else Color(0xFF1A3128),
                iconTint = if (isLight) Color(0xFF2E6B52) else Color(0xFF8CD9B8),
                badgeContainerColor = if (isLight) Color(0xFFBBE0CE) else Color(0xFF25473A),
                badgeShape = scallop12,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile(
                icon = Icons.Outlined.BarChart,
                title = stringResource(R.string.tile_today),
                value = Format.duration(context, SessionStats.durationInWindow(sessions, SessionStats.startOfDay(now), now)),
                onClick = onOpenStats,
                containerColor = if (isLight) Color(0xFFDDE8FC) else Color(0xFF1C2A42),
                iconTint = if (isLight) Color(0xFF3362B5) else Color(0xFFA0C2FF),
                badgeContainerColor = if (isLight) Color(0xFFBFD4FA) else Color(0xFF283C5E),
                badgeShape = scallop10,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            QuickTile(
                icon = Icons.Outlined.Troubleshoot,
                title = stringResource(R.string.tile_diagnostics),
                value = stringResource(R.string.tile_diagnostics_value),
                onClick = onOpenDiagnostics,
                containerColor = if (isLight) Color(0xFFFBE3D7) else Color(0xFF3B241C),
                iconTint = if (isLight) Color(0xFFB55638) else Color(0xFFFFB59D),
                badgeContainerColor = if (isLight) Color(0xFFF6C7B2) else Color(0xFF543328),
                badgeShape = scallop8,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
        GhostCard(
            onClick = onOpenPresets,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(
                    icon = Icons.Outlined.Layers,
                    tint = if (isLight) Color(0xFF6B4FA2) else MaterialTheme.colorScheme.primary,
                    container = if (isLight) Color(0xFFEDE2FC) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = cloverShape
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.home_preset_label), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(preset?.let { presetTitle(it) } ?: "—", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .clip(wavyPillShape)
                        .background(if (isLight) Color(0xFFF7B59C) else MaterialTheme.colorScheme.tertiaryContainer)
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(R.string.action_change),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isLight) Color(0xFF3E180B) else MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
        if (showMainButton != null && onToggleMainButton != null) {
            SettingsGroup {
                SwitchRow(
                    icon = Icons.Outlined.VisibilityOff,
                    title = stringResource(R.string.home_show_main_button_title),
                    summary = stringResource(R.string.home_show_main_button_summary),
                    checked = showMainButton,
                    iconTint = if (isLight) Color(0xFF6B4FA2) else Color(0xFFD0BCFF),
                    onCheckedChange = onToggleMainButton
                )
                if (longPressAction != null && onSelectLongPressAction != null) {
                    SettingsRow(
                        icon = Icons.Outlined.TouchApp,
                        title = stringResource(R.string.home_long_press_title),
                        summary = stringResource(
                            if (longPressAction == "open_page") {
                                R.string.home_long_press_open_page
                            } else {
                                R.string.home_long_press_feature_menu
                            }
                        ),
                        iconTint = if (isLight) Color(0xFF2E6B52) else Color(0xFF8CD9B8),
                        onClick = { showLongPressPicker = true }
                    )
                }
            }
        }
        if (showHeaderTitle && onOpenLog != null && onOpenSettings != null) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickTile(
                    icon = Icons.Outlined.Terminal,
                    title = stringResource(R.string.log_title),
                    value = stringResource(R.string.settings_log_summary),
                    onClick = onOpenLog,
                    iconTint = Color(0xFF607D8B),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                QuickTile(
                    icon = Icons.Outlined.Settings,
                    title = stringResource(R.string.settings_title),
                    value = stringResource(R.string.nav_settings),
                    onClick = onOpenSettings,
                    iconTint = Color(0xFF3F51B5),
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showLongPressPicker && longPressAction != null && onSelectLongPressAction != null) {
        val options = listOf(
            "feature_menu" to (R.string.home_long_press_feature_menu to R.string.home_long_press_feature_menu_desc),
            "open_page" to (R.string.home_long_press_open_page to R.string.home_long_press_open_page_desc)
        )
        ModalBottomSheet(
            onDismissRequest = { showLongPressPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    stringResource(R.string.home_long_press_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(12.dp))
                options.forEach { (value, labels) ->
                    val (titleRes, descRes) = labels
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = longPressAction == value,
                                role = Role.RadioButton,
                                onClick = {
                                    onSelectLongPressAction(value)
                                    showLongPressPicker = false
                                }
                            )
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = longPressAction == value, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(stringResource(titleRes), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                stringResource(descRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(backend: ShellBackend?, shizukuStatus: ShizukuStatus) {
    val ghostColors = LocalGhostColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            stringResource(R.string.ghost_app_name),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )
        val (label, color) = when (backend) {
            ShellBackend.ROOT -> stringResource(R.string.backend_root) to ghostColors.success
            ShellBackend.SHIZUKU -> stringResource(R.string.backend_shizuku) to ghostColors.success
            null -> stringResource(
                if (shizukuStatus == ShizukuStatus.NO_PERMISSION) R.string.backend_no_permission else R.string.backend_none
            ) to MaterialTheme.colorScheme.error
        }
        StatusPill(text = label, dotColor = color)
    }
}

@Composable
private fun BackendAlert(status: ShizukuStatus, vm: MainViewModel) {
    val (title, text) = when (status) {
        ShizukuStatus.NOT_INSTALLED -> R.string.alert_access_title to R.string.alert_access_not_installed
        ShizukuStatus.NOT_RUNNING -> R.string.alert_shizuku_stopped_title to R.string.alert_shizuku_stopped_text
        ShizukuStatus.NO_PERMISSION -> R.string.alert_shizuku_permission_title to R.string.alert_shizuku_permission_text
        ShizukuStatus.READY -> return
    }
    AlertCard(
        icon = Icons.Outlined.Key,
        title = stringResource(title),
        text = stringResource(text),
        container = MaterialTheme.colorScheme.primaryContainer,
        content = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        when (status) {
            ShizukuStatus.NOT_INSTALLED -> Button(onClick = vm::downloadShizuku) { Text(stringResource(R.string.action_get_shizuku)) }
            ShizukuStatus.NOT_RUNNING -> Button(onClick = vm::startShizuku) { Text(stringResource(R.string.action_open_shizuku)) }
            ShizukuStatus.NO_PERMISSION -> {
                TextButton(onClick = vm::openShizuku) { Text(stringResource(R.string.action_open_shizuku)) }
                Button(onClick = vm::requestShizukuPermission) { Text(stringResource(R.string.action_grant)) }
            }
            ShizukuStatus.READY -> Unit
        }
    }
}

@Composable
private fun TimerCard(
    timerFireAt: Long,
    now: Long,
    onArmMinutes: (Int) -> Unit,
    onArmMillis: (Long) -> Unit,
    onArmClock: (Int, Int) -> Unit,
    onArmMorning: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var showLongPressPicker by rememberSaveable { mutableStateOf(false) }
    var showCustomDialog by rememberSaveable { mutableStateOf(false) }

    GhostCard(modifier = Modifier.animateContentSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Outlined.Timer)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.timer_title), style = MaterialTheme.typography.titleMedium)
                Text(
                    if (timerFireAt > now) {
                        stringResource(
                            R.string.timer_armed,
                            Format.clock(context, timerFireAt),
                            Format.duration(context, timerFireAt - now)
                        )
                    } else {
                        stringResource(R.string.timer_hint)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (timerFireAt > now) {
                IconButton(onClick = onCancel) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.timer_cancel))
                }
            }
        }
        if (timerFireAt <= now) {
            Spacer(Modifier.height(12.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TimerPill(stringResource(R.string.timer_30m)) { onArmMinutes(30) }
                TimerPill(stringResource(R.string.timer_1h)) { onArmMinutes(60) }
                TimerPill(stringResource(R.string.timer_2h)) { onArmMinutes(120) }
                TimerPill(stringResource(R.string.timer_morning), onClick = onArmMorning)
                TimerPill(stringResource(R.string.timer_custom)) { showCustomDialog = true }
            }
        }
    }

    if (showCustomDialog) {
        CustomTimerDialog(
            onDismiss = { showCustomDialog = false },
            onConfirmClock = { hour, minute ->
                onArmClock(hour, minute)
                showCustomDialog = false
            },
            onConfirmTimer = { delayMs ->
                onArmMillis(delayMs)
                showCustomDialog = false
            }
        )
    }
}

private enum class AutoOffMode { Clock, Timer }
private enum class AutoOffTimerUnit { Seconds, Minutes }

@Composable
private fun CustomTimerDialog(
    onDismiss: () -> Unit,
    onConfirmClock: (hour: Int, minute: Int) -> Unit,
    onConfirmTimer: (delayMs: Long) -> Unit
) {
    val context = LocalContext.current
    var showLongPressPicker by rememberSaveable { mutableStateOf(false) }
    val defaultCal = remember {
        Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }
    }
    var mode by rememberSaveable { mutableStateOf(AutoOffMode.Clock) }
    var hour by rememberSaveable { mutableStateOf(defaultCal.get(Calendar.HOUR_OF_DAY)) }
    var minute by rememberSaveable { mutableStateOf(defaultCal.get(Calendar.MINUTE)) }
    var showTimePicker by remember { mutableStateOf(false) }

    var timerAmountText by rememberSaveable { mutableStateOf("30") }
    var timerUnit by rememberSaveable { mutableStateOf(AutoOffTimerUnit.Minutes) }

    val timerAmount = timerAmountText.toIntOrNull() ?: 0
    val unitLabel = when {
        timerUnit == AutoOffTimerUnit.Seconds && timerAmount == 1 -> stringResource(R.string.timer_unit_second_singular)
        timerUnit == AutoOffTimerUnit.Seconds -> stringResource(R.string.timer_unit_second_plural)
        timerAmount == 1 -> stringResource(R.string.timer_unit_minute_singular)
        else -> stringResource(R.string.timer_unit_minute_plural)
    }
    val canConfirm = mode == AutoOffMode.Clock || timerAmount > 0

    var scaleIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { scaleIn = true }
    val dialogScale by animateFloatAsState(
        targetValue = if (scaleIn) 1f else 0.86f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "timerDialogScale"
    )
    val dialogAlpha by animateFloatAsState(
        targetValue = if (scaleIn) 1f else 0f,
        animationSpec = tween(220),
        label = "timerDialogAlpha"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnClickOutside = true, dismissOnBackPress = true)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { alpha = dialogAlpha; scaleX = dialogScale; scaleY = dialogScale }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = stringResource(R.string.timer_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.timer_dialog_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Set Clock / Set Timer toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TimerModeTab(
                            label = stringResource(R.string.timer_mode_clock),
                            icon = Icons.Outlined.AccessTime,
                            selected = mode == AutoOffMode.Clock,
                            onClick = { mode = AutoOffMode.Clock },
                            modifier = Modifier.weight(1f)
                        )
                        TimerModeTab(
                            label = stringResource(R.string.timer_mode_timer),
                            icon = Icons.Outlined.Timer,
                            selected = mode == AutoOffMode.Timer,
                            onClick = { mode = AutoOffMode.Timer },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedContent(targetState = mode, label = "autoOffModeContent") { currentMode ->
                    when (currentMode) {
                        AutoOffMode.Clock -> {
                            val formattedTime = Format.minuteOfDay(context, hour * 60 + minute)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showTimePicker = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccessTime,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = formattedTime,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(Modifier.weight(1f))
                                        Icon(
                                            imageVector = Icons.Outlined.Edit,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccessTime,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.timer_turns_off_at, formattedTime),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        AutoOffMode.Timer -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Timer,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        OutlinedTextField(
                                            value = timerAmountText,
                                            onValueChange = { newVal -> timerAmountText = newVal.filter { it.isDigit() }.take(3) },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            modifier = Modifier.width(78.dp)
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            TimerUnitButton(
                                                label = stringResource(R.string.timer_unit_sec),
                                                selected = timerUnit == AutoOffTimerUnit.Seconds,
                                                onClick = { timerUnit = AutoOffTimerUnit.Seconds },
                                                modifier = Modifier.weight(1f)
                                            )
                                            TimerUnitButton(
                                                label = stringResource(R.string.timer_unit_min),
                                                selected = timerUnit == AutoOffTimerUnit.Minutes,
                                                onClick = { timerUnit = AutoOffTimerUnit.Minutes },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Timer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.timer_turns_off_in, "$timerAmount $unitLabel"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(
                        onClick = {
                            if (mode == AutoOffMode.Clock) {
                                onConfirmClock(hour, minute)
                            } else {
                                val delayMs = if (timerUnit == AutoOffTimerUnit.Seconds) {
                                    timerAmount * 1_000L
                                } else {
                                    timerAmount * 60_000L
                                }
                                onConfirmTimer(delayMs)
                            }
                        },
                        enabled = canConfirm,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(50)
                    ) {
                        Icon(Icons.Outlined.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.timer_set),
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                    TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.timer_mode_clock)) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    hour = pickerState.hour
                    minute = pickerState.minute
                    showTimePicker = false
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun TimerModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "timerTabBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "timerTabContent"
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = contentColor, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun TimerUnitButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
        label = "timerUnitBg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "timerUnitContent"
    )
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun TimerPill(label: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = scheme.primaryContainer.copy(alpha = 0.6f),
        contentColor = scheme.onPrimaryContainer,
        tonalElevation = 0.dp
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = ghostCardColor(),
    iconTint: Color = MaterialTheme.colorScheme.primary,
    badgeContainerColor: Color = iconTint.copy(alpha = 0.16f),
    badgeShape: Shape = RoundedCornerShape(12.dp),
    valueSpokenText: String? = null
) {
    GhostCard(
        modifier = modifier,
        onClick = onClick,
        color = containerColor,
        contentPadding = PaddingValues(16.dp)
    ) {
        IconBadge(icon, tint = iconTint, container = badgeContainerColor, size = 38, shape = badgeShape)
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.spokenAs(valueSpokenText)
        )
    }
}

/**
 * What a SIM is called: its carrier, "SIM 1 (empty)" for an empty slot, "SIM 1" / "SIM 2" while it has no name or
 * isn't known yet. Two SIMs of the same carrier get their slot added, or they could not be told apart.
 */
@Composable
fun slotLabel(slot: Int, cards: List<SimCard>): String {
    val carrier = cards.getOrNull(slot)?.carrier
    return when {
        SimCarriers.isSlotEmpty(slot, cards) -> stringResource(R.string.sim_slot_empty, slot + 1)
        carrier == null -> stringResource(if (slot == 0) R.string.sim_1 else R.string.sim_2)
        isCarrierShared(carrier, cards) -> stringResource(R.string.sim_slot_shared_carrier, carrier, slot + 1)
        else -> carrier
    }
}

@Composable
fun simLabel(mode: SimSlotMode, cards: List<SimCard>): String = when (mode) {
    SimSlotMode.ALL -> stringResource(R.string.sim_all)
    SimSlotMode.SIM_1 -> slotLabel(0, cards)
    SimSlotMode.SIM_2 -> slotLabel(1, cards)
}

/**
 * What a screen reader says: the label plus the slot number, which the icon shows but a carrier name doesn't. `null`
 * when the label already says the slot, or the choice isn't a single SIM.
 */
@Composable
fun simSpokenLabel(mode: SimSlotMode, cards: List<SimCard>): String? {
    if (mode == SimSlotMode.ALL) return null
    val slot = mode.slots.single()
    val carrier = cards.getOrNull(slot)?.carrier?.takeUnless { isCarrierShared(it, cards) } ?: return null
    return stringResource(R.string.sim_label_spoken, carrier, slot + 1)
}

private fun isCarrierShared(carrier: String, cards: List<SimCard>): Boolean = cards.count { it.carrier == carrier } > 1

/** A carrier name doesn't say which slot it is in, so the icon does: a boxed 1 or 2, or a SIM card for both. */
fun simIcon(mode: SimSlotMode): ImageVector = when (mode) {
    SimSlotMode.ALL -> Icons.Outlined.SimCard
    SimSlotMode.SIM_1 -> Icons.Outlined.LooksOne
    SimSlotMode.SIM_2 -> Icons.Outlined.LooksTwo
}

private fun simModeOf(slots: List<Int>): SimSlotMode =
    SimSlotMode.entries.firstOrNull { it.slots == slots } ?: SimSlotMode.ALL

fun android.content.Context.startActivitySafely(intent: Intent) {
    try {
        startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
    }
}

fun android.content.Context.requestIgnoreBatteryOptimizations() {
    try {
        startActivity(
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: Exception) {
        startActivitySafely(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }
}

private const val TICK_MS = 15_000L
