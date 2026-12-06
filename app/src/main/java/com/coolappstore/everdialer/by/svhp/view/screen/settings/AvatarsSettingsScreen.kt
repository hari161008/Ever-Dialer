package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import androidx.compose.ui.graphics.Color
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.PfpShapesSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue     = Color(0xFF2196F3)
private val ColorGreen    = Color(0xFF4CAF50)
private val ColorAmber    = Color(0xFFFF9800)
private val ColorPurple   = Color(0xFF9C27B0)
private val ColorIndigo   = Color(0xFF3F51B5)
private val ColorTeal     = Color(0xFF009688)

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun AvatarsSettingsScreen(
    navigator: DestinationsNavigator
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val showAvatarsInCalls = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_AVATARS_CALLS, true)
    }
    val showAvatarsInContacts = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_AVATARS_CONTACTS, true)
    }
    val showAvatarSms = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)
    }
    val showPicture = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_PICTURE, true)
    }
    val showFirstLetter = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_FIRST_LETTER, true)
    }
    val colorfulAvatars = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
    }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Avatars",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), paddingValues.calculateBottomPadding())
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = paddingValues.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)
                }

                // Section 1: Visibility
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Visibility")
                            RivoExpressiveCard {
                                Column {
                                    // Show Avatars in Calls
                                    RivoSwitchListItem(
                                        headline = "Show Avatars in Calls",
                                        supporting = "Displays avatars in call history and logs",
                                        leadingIcon = Icons.Outlined.Call,
                                        iconContainerColor = ColorIndigo,
                                        checked = showAvatarsInCalls,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SHOW_AVATARS_CALLS, it) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )

                                    // Show Avatars in Contacts
                                    RivoSwitchListItem(
                                        headline = "Show Avatars in Contacts",
                                        supporting = "Displays avatars in contacts list",
                                        leadingIcon = Icons.Outlined.Person,
                                        iconContainerColor = ColorTeal,
                                        checked = showAvatarsInContacts,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SHOW_AVATARS_CONTACTS, it) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )

                                    // Show avatar in SMS
                                    RivoSwitchListItem(
                                        headline = "Show avatar in SMS",
                                        supporting = "Display contact avatar in SMS messages list",
                                        leadingIcon = Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorPurple,
                                        checked = showAvatarSms,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, it) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 2: Avatar Content & Colors
                item {
                    RivoAnimatedSection(delayMs = 50L) {
                        Column {
                            RivoSectionHeader("Avatar Content & Colors")
                            RivoExpressiveCard {
                                Column {
                                    // Show Picture in Avatar
                                    RivoSwitchListItem(
                                        headline = "Show Picture in Avatar",
                                        supporting = "Shows the contact picture if available",
                                        leadingIcon = Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorGreen,
                                        checked = showPicture,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SHOW_PICTURE, it) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )

                                    // Show First Letter in Avatar
                                    RivoSwitchListItem(
                                        headline = "Show First Letter in Avatar",
                                        supporting = "Displays letter when picture is missing",
                                        leadingIcon = Icons.Outlined.TextFields,
                                        iconContainerColor = ColorAmber,
                                        checked = showFirstLetter,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SHOW_FIRST_LETTER, it) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )

                                    // Use Colorful Avatars
                                    RivoSwitchListItem(
                                        headline = "Use Colorful Avatars",
                                        supporting = "Random colors based on contact name",
                                        leadingIcon = Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorBlue,
                                        checked = colorfulAvatars,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, it) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Customization
                item {
                    RivoAnimatedSection(delayMs = 80L) {
                        Column {
                            RivoSectionHeader("Customization")
                            RivoExpressiveCard {
                                Column {
                                    RivoListItem(
                                        headline = "PFP Shapes",
                                        supporting = "Customize profile picture shapes across all screens",
                                        leadingIcon = Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { navigator.navigate(PfpShapesSettingsScreenDestination()) }
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
