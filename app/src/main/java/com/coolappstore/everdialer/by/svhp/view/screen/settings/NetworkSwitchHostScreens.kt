package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.ScrollHapticsScrollStateEffect
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.NetworkSwitchAppPickerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NetworkSwitchSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun NetworkSwitchScreen(navigator: DestinationsNavigator) {
    val scrollState = rememberScrollState()
    ScrollHapticsScrollStateEffect(scrollState)

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "4G/5G Switcher",
                onBackClick = { navigator.navigateUp() },
                endActions = {
                    IconButton(
                        onClick = {
                            SettingsClickTracker.recordNormalized(0.92f, 0.05f)
                            navigator.navigate(NetworkSwitchSettingsScreenDestination())
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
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
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(
                    start = 16.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 16.dp + navBarBottom
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppFeatures.NetworkSwitchHost(
                sectionWrapper = { delayMs, content ->
                    RivoAnimatedSection(delayMs = delayMs) {
                        content()
                    }
                },
                onOpenAppPicker = {
                    navigator.navigate(NetworkSwitchAppPickerScreenDestination())
                }
            )
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun NetworkSwitchSettingsScreen(navigator: DestinationsNavigator) {
    val scrollState = rememberScrollState()
    ScrollHapticsScrollStateEffect(scrollState)

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Settings",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            padding.calculateBottomPadding()
        )
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(
                    start = 16.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 16.dp + navBarBottom
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AppFeatures.NetworkSwitchSettingsHost { delayMs, content ->
                RivoAnimatedSection(delayMs = delayMs) {
                    content()
                }
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun NetworkSwitchAppPickerScreen(navigator: DestinationsNavigator) {
    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Select Apps",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            padding.calculateBottomPadding()
        )
        AppFeatures.NetworkSwitchAppPickerHost(
            topPadding = padding.calculateTopPadding(),
            bottomPadding = navBarBottom
        )
    }
}
