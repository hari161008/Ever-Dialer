package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.ClipData
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import org.koin.compose.koinInject
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.AboutAppScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeDiagnosticsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeLogScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModePresetsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeSchedulesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeStatsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModeScreen(
    navigator: DestinationsNavigator,
    openedFromSettings: Boolean = true
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val showMainButton = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_GHOST_MODE_MAIN_BUTTON, false)
    }
    val longPressAction = remember(settingsVer) {
        prefs.getString(
            PreferenceManager.KEY_GHOST_MODE_LONG_PRESS_ACTION,
            PreferenceManager.GHOST_MODE_LONG_PRESS_FEATURE_MENU
        ) ?: PreferenceManager.GHOST_MODE_LONG_PRESS_FEATURE_MENU
    }

    DisposableEffect(openedFromSettings) {
        NavBarVisibilityState.hideForSettingsEntry = openedFromSettings
        onDispose {
            if (openedFromSettings) {
                NavBarVisibilityState.hideForSettingsEntry = false
            }
        }
    }

    ExpandingScreenContainer(onClose = { if (openedFromSettings) navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Ghost Mode",
                    onBackClick = if (openedFromSettings) ({ closeWithAnimation() }) else null,
                    endActions = {
                        IconButton(
                            onClick = {
                                SettingsClickTracker.recordNormalized(0.84f, 0.05f)
                                navigator.navigate(GhostModePresetsScreenDestination())
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Layers,
                                contentDescription = tr("Presets"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = {
                                SettingsClickTracker.recordNormalized(0.92f, 0.05f)
                                navigator.navigate(GhostModeSettingsScreenDestination())
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = tr("Settings"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            ) + if (openedFromSettings) 0.dp else 84.dp
            AppFeatures.GhostModeHubHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom,
                onOpenPresets = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.85f)
                    navigator.navigate(GhostModePresetsScreenDestination())
                },
                onOpenSchedules = {
                    SettingsClickTracker.recordNormalized(0.73f, 0.56f)
                    navigator.navigate(GhostModeSchedulesScreenDestination())
                },
                onOpenSettings = {
                    SettingsClickTracker.recordNormalized(0.92f, 0.05f)
                    navigator.navigate(GhostModeSettingsScreenDestination())
                },
                onOpenDiagnostics = {
                    SettingsClickTracker.recordNormalized(0.73f, 0.72f)
                    navigator.navigate(GhostModeDiagnosticsScreenDestination())
                },
                onOpenLog = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.72f)
                    navigator.navigate(GhostModeLogScreenDestination())
                },
                onOpenStats = {
                    SettingsClickTracker.recordNormalized(0.27f, 0.72f)
                    navigator.navigate(GhostModeStatsScreenDestination())
                },
                showMainButton = showMainButton,
                onToggleMainButton = { enabled ->
                    prefs.setBoolean(PreferenceManager.KEY_GHOST_MODE_MAIN_BUTTON, enabled)
                },
                longPressAction = longPressAction,
                onSelectLongPressAction = { action ->
                    prefs.setString(PreferenceManager.KEY_GHOST_MODE_LONG_PRESS_ACTION, action)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModePresetsScreen(navigator: DestinationsNavigator) {
    DisposableEffect(Unit) {
        NavBarVisibilityState.hideForSettingsEntry = true
        onDispose { NavBarVisibilityState.hideForSettingsEntry = false }
    }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Presets",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            AppFeatures.GhostModePresetsHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom,
                onOpenLog = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.5f)
                    navigator.navigate(GhostModeLogScreenDestination())
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModeSchedulesScreen(navigator: DestinationsNavigator) {
    DisposableEffect(Unit) {
        NavBarVisibilityState.hideForSettingsEntry = true
        onDispose { NavBarVisibilityState.hideForSettingsEntry = false }
    }
    var addTrigger by rememberSaveable { mutableIntStateOf(0) }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Schedule",
                    onBackClick = { closeWithAnimation() },
                    endActions = {
                        IconButton(onClick = { addTrigger++ }) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = tr("Add window"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            AppFeatures.GhostModeSchedulesHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom,
                addTrigger = addTrigger
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModeSettingsScreen(navigator: DestinationsNavigator) {
    DisposableEffect(Unit) {
        NavBarVisibilityState.hideForSettingsEntry = true
        onDispose { NavBarVisibilityState.hideForSettingsEntry = false }
    }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Ghost Mode Settings",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            AppFeatures.GhostModeSettingsHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom,
                onOpenSchedules = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.28f)
                    navigator.navigate(GhostModeSchedulesScreenDestination())
                },
                onOpenDiagnostics = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.72f)
                    navigator.navigate(GhostModeDiagnosticsScreenDestination())
                },
                onOpenLog = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.78f)
                    navigator.navigate(GhostModeLogScreenDestination())
                },
                onOpenStats = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.84f)
                    navigator.navigate(GhostModeStatsScreenDestination())
                },
                onOpenAbout = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.9f)
                    navigator.navigate(AboutAppScreenDestination())
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModeDiagnosticsScreen(navigator: DestinationsNavigator) {
    DisposableEffect(Unit) {
        NavBarVisibilityState.hideForSettingsEntry = true
        onDispose { NavBarVisibilityState.hideForSettingsEntry = false }
    }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Diagnostics",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            AppFeatures.GhostModeDiagnosticsHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom,
                onOpenLog = {
                    SettingsClickTracker.recordNormalized(0.5f, 0.7f)
                    navigator.navigate(GhostModeLogScreenDestination())
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModeLogScreen(navigator: DestinationsNavigator) {
    DisposableEffect(Unit) {
        NavBarVisibilityState.hideForSettingsEntry = true
        onDispose { NavBarVisibilityState.hideForSettingsEntry = false }
    }
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val (hasEntries, actions) = AppFeatures.GhostModeLogActions { text ->
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Ghost Mode Log", text)))
        }
    }
    val (onCopy, onClear) = actions

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Command Log",
                    onBackClick = { closeWithAnimation() },
                    endActions = {
                        IconButton(onClick = onCopy, enabled = hasEntries) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = tr("Copy all"),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (hasEntries) 1f else 0.38f)
                            )
                        }
                        IconButton(onClick = onClear, enabled = hasEntries) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = tr("Clear"),
                                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (hasEntries) 1f else 0.38f)
                            )
                        }
                    }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            AppFeatures.GhostModeLogHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun GhostModeStatsScreen(navigator: DestinationsNavigator) {
    DisposableEffect(Unit) {
        NavBarVisibilityState.hideForSettingsEntry = true
        onDispose { NavBarVisibilityState.hideForSettingsEntry = false }
    }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Statistics",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            AppFeatures.GhostModeStatsHost(
                topPadding = padding.calculateTopPadding(),
                bottomPadding = navBarBottom
            )
        }
    }
}
