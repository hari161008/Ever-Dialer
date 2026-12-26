package com.ghostmode.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import android.text.format.DateFormat
import com.ghostmode.app.R
import com.ghostmode.app.data.ScheduleEntry
import com.ghostmode.app.data.SimSlotMode
import com.ghostmode.app.scheduling.ScheduleWindow
import com.ghostmode.app.system.SimCard
import com.ghostmode.app.system.SimCarriers
import com.ghostmode.app.ui.components.spokenAs
import com.ghostmode.app.ui.home.simIcon
import com.ghostmode.app.ui.home.simLabel
import com.ghostmode.app.ui.home.simSpokenLabel
import com.ghostmode.app.ui.home.slotLabel
import java.text.DateFormatSymbols

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimSheet(
    current: SimSlotMode,
    cards: List<SimCard>,
    locked: Boolean,
    onSelect: (SimSlotMode) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            Text(stringResource(R.string.sim_sheet_title), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(if (locked) R.string.message_sim_locked else R.string.sim_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            SimSlotMode.entries.forEach { mode ->
                val description = when (mode) {
                    SimSlotMode.ALL -> stringResource(
                        if (SimCarriers.insertedCount(cards) == 1) R.string.sim_all_one_desc else R.string.sim_all_desc
                    )
                    SimSlotMode.SIM_1 -> singleSimDescription(blocked = 0, kept = 1, cards = cards)
                    SimSlotMode.SIM_2 -> singleSimDescription(blocked = 1, kept = 0, cards = cards)
                }
                // A slot without a SIM has nothing to block, so it can't be chosen.
                val slotEmpty = mode != SimSlotMode.ALL && SimCarriers.isSlotEmpty(mode.slots.single(), cards)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (slotEmpty) DISABLED_ALPHA else 1f)
                        .selectable(
                            selected = mode == current,
                            enabled = !locked && !slotEmpty,
                            role = Role.RadioButton,
                            onClick = {
                                onSelect(mode)
                                onDismiss()
                            }
                        )
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = mode == current, onClick = null, enabled = !locked && !slotEmpty)
                    Spacer(Modifier.width(12.dp))
                    Icon(simIcon(mode), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            simLabel(mode, cards),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.spokenAs(simSpokenLabel(mode, cards))
                        )
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

/** Editor for one schedule window; [onDelete] is `null` for a window that is not saved yet. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleSheet(
    entry: ScheduleEntry,
    onSave: (ScheduleEntry) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var start by rememberSaveable { mutableIntStateOf(entry.startMinute) }
    var end by rememberSaveable { mutableIntStateOf(entry.endMinute) }
    var selectedDays by rememberSaveable { mutableIntStateOf(entry.days) }
    var picking by rememberSaveable { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(if (onDelete == null) R.string.schedule_new_window else R.string.schedule_edit_window),
                style = MaterialTheme.typography.titleLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TimeBox(stringResource(R.string.schedule_from), Format.minuteOfDay(context, start), true, Modifier.weight(1f)) { picking = "start" }
                TimeBox(stringResource(R.string.schedule_to), Format.minuteOfDay(context, end), true, Modifier.weight(1f)) { picking = "end" }
            }
            DayPicker(selectedDays, true) { selectedDays = it }
            val length = ScheduleWindow.durationMinutes(start, end)
            val noDays = selectedDays and ScheduleWindow.ALL_DAYS == 0
            val everyDay = selectedDays and ScheduleWindow.ALL_DAYS == ScheduleWindow.ALL_DAYS
            val duration = Format.duration(context, length * 60_000L)
            Text(
                when {
                    start == end -> stringResource(R.string.schedule_empty_window)
                    noDays -> stringResource(R.string.schedule_no_days)
                    everyDay -> stringResource(R.string.schedule_summary, duration)
                    else -> stringResource(R.string.schedule_summary_days, duration, Format.scheduleDays(context, selectedDays))
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (start == end || noDays) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (start > end && !everyDay) {
                Text(
                    stringResource(R.string.schedule_overnight_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (onDelete != null) {
                    TextButton(
                        onClick = {
                            onDelete()
                            onDismiss()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text(stringResource(R.string.action_delete)) }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
                Spacer(Modifier.width(8.dp))
                Button(
                    enabled = start != end && !noDays,
                    onClick = {
                        // Saving a window means it should run, like setting an alarm.
                        onSave(entry.copy(startMinute = start, endMinute = end, days = selectedDays, enabled = true))
                        onDismiss()
                    }
                ) { Text(stringResource(R.string.action_save)) }
            }
        }
    }

    picking?.let { which ->
        val initial = if (which == "start") start else end
        val pickerState = rememberTimePickerState(
            initialHour = initial / 60,
            initialMinute = initial % 60,
            is24Hour = DateFormat.is24HourFormat(context)
        )
        AlertDialog(
            onDismissRequest = { picking = null },
            title = { Text(stringResource(if (which == "start") R.string.schedule_from else R.string.schedule_to)) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    val minute = pickerState.hour * 60 + pickerState.minute
                    if (which == "start") start = minute else end = minute
                    picking = null
                }) { Text(stringResource(R.string.action_ok)) }
            },
            dismissButton = { TextButton(onClick = { picking = null }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}

/** Seven round toggles in the locale's week order. */
@Composable
private fun DayPicker(days: Int, enabled: Boolean, onChange: (Int) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val fullShort = remember(locale) { DateFormatSymbols.getInstance(locale).shortWeekdays }
    val compact = remember(locale) { Format.compactWeekdays(locale) }
    val week = remember(locale) { ScheduleWindow.week(Format.firstDayOfWeek(locale)) }
    Row(
        Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.4f),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        week.forEach { day ->
            val bit = ScheduleWindow.dayBit(day)
            val selected = days and bit != 0
            Surface(
                shape = CircleShape,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .toggleable(value = selected, enabled = enabled, role = Role.Checkbox) { onChange(days xor bit) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val label = compact[day]
                    Text(
                        label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        modifier = Modifier.spokenAs(fullShort[day].takeIf { it != label })
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeBox(label: String, value: String, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    OutlinedCard(modifier = modifier.clickable(enabled = enabled, onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}

private const val DISABLED_ALPHA = 0.38f

/** What choosing one SIM does: says nothing about a SIM that isn't there, since it can't keep receiving calls. */
@Composable
private fun singleSimDescription(blocked: Int, kept: Int, cards: List<SimCard>): String = when {
    SimCarriers.isSlotEmpty(blocked, cards) -> stringResource(R.string.sim_nothing_to_block_desc)
    SimCarriers.isSlotEmpty(kept, cards) -> stringResource(R.string.sim_this_blocked_desc)
    else -> stringResource(R.string.sim_still_reachable_desc, slotLabel(kept, cards))
}
