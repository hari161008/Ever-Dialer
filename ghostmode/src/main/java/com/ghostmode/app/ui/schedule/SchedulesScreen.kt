package com.ghostmode.app.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghostmode.app.R
import com.ghostmode.app.data.ScheduleEntry
import com.ghostmode.app.scheduling.ScheduleWindow
import com.ghostmode.app.ui.Format
import com.ghostmode.app.ui.MainViewModel
import com.ghostmode.app.ui.ScheduleSheet
import com.ghostmode.app.ui.components.GhostCard
import com.ghostmode.app.ui.components.ScreenPadding
import com.ghostmode.app.ui.components.SubScreenTopBar

/** Time windows of the schedule, listed like alarms in the clock app (#14). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchedulesScreen(vm: MainViewModel, onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    var addTrigger by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = { SubScreenTopBar(stringResource(R.string.schedule_title), onBack, scrollBehavior) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { addTrigger++ },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.schedule_add)) }
            )
        }
    ) { padding ->
        SchedulesContent(
            vm = vm,
            contentPadding = padding,
            addTrigger = addTrigger
        )
    }
}

@Composable
fun SchedulesContent(
    vm: MainViewModel,
    contentPadding: PaddingValues,
    addTrigger: Int = 0
) {
    val schedules by vm.schedules.collectAsStateWithLifecycle()
    var editing by rememberSaveable(stateSaver = entrySaver) { mutableStateOf<ScheduleEntry?>(null) }
    var lastHandledTrigger by rememberSaveable { mutableStateOf(addTrigger) }
    if (addTrigger != lastHandledTrigger) {
        lastHandledTrigger = addTrigger
        editing = NEW_WINDOW
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = ScreenPadding,
                end = ScreenPadding,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 8.dp
            ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
            Text(
                stringResource(R.string.schedule_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (schedules.isEmpty()) {
                GhostCard {
                    Text(
                        stringResource(R.string.schedule_list_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            schedules.forEach { entry ->
                WindowCard(
                    entry = entry,
                    onClick = { editing = entry },
                    onToggle = { enabled -> vm.saveSchedule(entry.copy(enabled = enabled)) }
                )
            }
            if (schedules.size > 1) {
                Text(
                    stringResource(R.string.schedule_overlap_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                stringResource(R.string.schedule_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        // Keeps the last card clear of the floating button.
        Spacer(Modifier.height(80.dp))
    }

    editing?.let { entry ->
        ScheduleSheet(
            entry = entry,
            onSave = vm::saveSchedule,
            onDelete = if (entry.id == ScheduleEntry.NEW_ID) null else ({ vm.deleteSchedule(entry.id) }),
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun WindowCard(entry: ScheduleEntry, onClick: () -> Unit, onToggle: (Boolean) -> Unit) {
    val context = LocalContext.current
    val content = if (entry.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    GhostCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    Format.window(context, entry.startMinute, entry.endMinute),
                    style = MaterialTheme.typography.headlineSmall,
                    color = content
                )
                Text(
                    Format.scheduleDays(context, entry.days),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = entry.enabled, onCheckedChange = onToggle)
        }
    }
}

/** The old single schedule defaulted to the night; a new window starts there too. */
private val NEW_WINDOW = ScheduleEntry(ScheduleEntry.NEW_ID, 23 * 60, 8 * 60, ScheduleWindow.ALL_DAYS)

private val entrySaver = listSaver<ScheduleEntry?, Int>(
    save = { entry -> entry?.let { listOf(it.id, it.startMinute, it.endMinute, it.days, if (it.enabled) 1 else 0) } ?: emptyList() },
    restore = { values -> if (values.size < 5) null else ScheduleEntry(values[0], values[1], values[2], values[3], values[4] == 1) }
)
