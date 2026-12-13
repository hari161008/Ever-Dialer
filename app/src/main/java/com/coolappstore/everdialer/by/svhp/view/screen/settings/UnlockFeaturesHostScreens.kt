package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.runtime.Composable
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesDetailsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun UnlockFeaturesScreen(navigator: DestinationsNavigator) {
    AppFeatures.UnlockFeaturesScreenHost(
        navigator = navigator,
        onOpenWhatItUnlocks = {
            navigator.navigate(UnlockFeaturesDetailsScreenDestination())
        }
    )
}

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun UnlockFeaturesDetailsScreen(navigator: DestinationsNavigator) {
    AppFeatures.UnlockFeaturesDetailsScreenHost(navigator = navigator)
}
