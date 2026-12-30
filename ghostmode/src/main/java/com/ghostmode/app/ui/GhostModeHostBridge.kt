package com.ghostmode.app.ui

import android.Manifest
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ghostmode.app.R
import com.ghostmode.app.tile.GhostTileService
import com.ghostmode.app.ui.components.GhostIconStyle
import com.ghostmode.app.ui.components.LocalGhostCornerRadius
import com.ghostmode.app.ui.components.LocalGhostIconStyle
import com.ghostmode.app.ui.home.HomeScreen
import com.ghostmode.app.ui.presets.PresetsScreen
import com.ghostmode.app.ui.schedule.SchedulesContent
import com.ghostmode.app.ui.settings.SettingsScreen
import com.ghostmode.app.ui.tools.DiagnosticsContent
import com.ghostmode.app.ui.tools.LogContent
import com.ghostmode.app.ui.tools.StatsContent

private fun openUrlSafely(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Throwable) {}
}

@Composable
private fun GhostMessageEffect(
    vm: MainViewModel,
    snackbar: SnackbarHostState,
    onOpenLog: (() -> Unit)? = null
) {
    val context = LocalContext.current
    LaunchedEffect(vm) {
        vm.messages.collect { message ->
            val result = snackbar.showSnackbar(
                message = context.getString(message.text),
                actionLabel = if (message.showLogAction && onOpenLog != null) {
                    context.getString(R.string.action_open_log)
                } else {
                    null
                },
                duration = if (message.long) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onOpenLog?.invoke()
            }
        }
    }
}

@Composable
fun GhostModeHubHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpenPresets: () -> Unit,
    onOpenSchedules: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenStats: () -> Unit,
    iconStyle: GhostIconStyle = GhostIconStyle(),
    showMainButton: Boolean? = null,
    onToggleMainButton: ((Boolean) -> Unit)? = null,
    longPressAction: String? = null,
    onSelectLongPressAction: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbar = remember { SnackbarHostState() }
    var showSimSheet by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, vm) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshSystemStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    GhostMessageEffect(vm = vm, snackbar = snackbar, onOpenLog = onOpenLog)

    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        Box(Modifier.fillMaxSize()) {
            HomeScreen(
                vm = vm,
                contentPadding = PaddingValues(top = topPadding + 8.dp, bottom = bottomPadding + 16.dp),
                onOpenPresets = onOpenPresets,
                onOpenDiagnostics = onOpenDiagnostics,
                onOpenStats = onOpenStats,
                onEditSchedule = onOpenSchedules,
                onEditSim = { showSimSheet = true },
                onOpenUrl = { url -> openUrlSafely(context, url) },
                showHeaderTitle = false,
                onOpenLog = onOpenLog,
                onOpenSettings = onOpenSettings,
                showMainButton = showMainButton,
                onToggleMainButton = onToggleMainButton,
                longPressAction = longPressAction,
                onSelectLongPressAction = onSelectLongPressAction
            )
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding)
            )
        }

        if (showSimSheet) {
            val mode by vm.simSlotMode.collectAsStateWithLifecycle()
            val isOn by vm.isOn.collectAsStateWithLifecycle()
            val cards by vm.simCards.collectAsStateWithLifecycle()
            SimSheet(
                current = mode,
                cards = cards,
                locked = isOn,
                onSelect = vm::setSimSlotMode,
                onDismiss = { showSimSheet = false }
            )
        }
    }
}

@Composable
fun GhostModePresetsHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpenLog: () -> Unit,
    iconStyle: GhostIconStyle = GhostIconStyle()
) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(vm::readImport)
    }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(vm::exportPresets)
    }

    GhostMessageEffect(vm = vm, snackbar = snackbar, onOpenLog = onOpenLog)

    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        Box(Modifier.fillMaxSize()) {
            PresetsScreen(
                vm = vm,
                contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
                onImport = { importPicker.launch(arrayOf("application/json", "text/plain", "*/*")) },
                onExport = { exportPicker.launch("ghost-mode-presets.json") }
            )
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding)
            )
        }
    }
}

@Composable
fun GhostModeSchedulesHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    addTrigger: Int,
    iconStyle: GhostIconStyle = GhostIconStyle()
) {
    val snackbar = remember { SnackbarHostState() }
    GhostMessageEffect(vm = vm, snackbar = snackbar)

    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        Box(Modifier.fillMaxSize()) {
            SchedulesContent(
                vm = vm,
                contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
                addTrigger = addTrigger
            )
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding)
            )
        }
    }
}

@Composable
fun GhostModeSettingsHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpenSchedules: () -> Unit,
    onOpenDiagnostics: () -> Unit,
    onOpenLog: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenAbout: () -> Unit,
    iconStyle: GhostIconStyle = GhostIconStyle()
) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setNotificationEnabled(granted)
    }

    GhostMessageEffect(vm = vm, snackbar = snackbar, onOpenLog = onOpenLog)

    val onNotificationToggle: (Boolean) -> Unit = { enabled ->
        if (!enabled) {
            vm.setNotificationEnabled(false)
        } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        ) {
            vm.setNotificationEnabled(true)
        } else {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val onAddTile: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val statusBar = context.getSystemService(StatusBarManager::class.java)
            statusBar?.requestAddTileService(
                ComponentName(context, GhostTileService::class.java),
                context.getString(R.string.tile_label),
                Icon.createWithResource(context, R.drawable.ic_ghost),
                context.mainExecutor
            ) { result -> vm.onTileRequestResult(result) }
        }
    }

    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        Box(Modifier.fillMaxSize()) {
            SettingsScreen(
                vm = vm,
                contentPadding = PaddingValues(top = topPadding + 8.dp, bottom = bottomPadding + 16.dp),
                onNotificationToggle = onNotificationToggle,
                onEditSchedule = onOpenSchedules,
                onAddTile = onAddTile,
                onOpenDiagnostics = onOpenDiagnostics,
                onOpenLog = onOpenLog,
                onOpenStats = onOpenStats,
                onOpenAbout = onOpenAbout,
                showTitle = false
            )
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding)
            )
        }
    }
}

@Composable
fun GhostModeDiagnosticsHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    onOpenLog: () -> Unit,
    iconStyle: GhostIconStyle = GhostIconStyle()
) {
    val snackbar = remember { SnackbarHostState() }
    GhostMessageEffect(vm = vm, snackbar = snackbar, onOpenLog = onOpenLog)

    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        Box(Modifier.fillMaxSize()) {
            DiagnosticsContent(
                vm = vm,
                contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding),
                onOpenLog = onOpenLog
            )
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = bottomPadding)
            )
        }
    }
}

@Composable
fun GhostModeLogHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    iconStyle: GhostIconStyle = GhostIconStyle()
) {
    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        LogContent(
            vm = vm,
            contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding)
        )
    }
}

@Composable
fun GhostModeStatsHostContent(
    vm: MainViewModel,
    cornerRadius: Dp,
    topPadding: Dp,
    bottomPadding: Dp,
    iconStyle: GhostIconStyle = GhostIconStyle()
) {
    CompositionLocalProvider(
        LocalGhostCornerRadius provides cornerRadius,
        LocalGhostIconStyle provides iconStyle
    ) {
        StatsContent(
            vm = vm,
            contentPadding = PaddingValues(top = topPadding, bottom = bottomPadding)
        )
    }
}
