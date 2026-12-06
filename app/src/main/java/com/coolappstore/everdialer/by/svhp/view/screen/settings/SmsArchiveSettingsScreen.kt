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
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.FiberManualRecord
import androidx.compose.material.icons.outlined.Notifications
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
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import androidx.compose.ui.graphics.Color
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorPurple = Color(0xFF9C27B0)
private val ColorIndigo = Color(0xFF3F51B5)

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsArchiveSettingsScreen(
    navigator: DestinationsNavigator
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val keepChatsArchived = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_KEEP_CHATS_ARCHIVED, true)
    }
    val showDotOn3Dots = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_ARCHIVE_NOTIF_DOT, true)
    }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Archive Settings",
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

                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Archived Chats Behavior")
                            RivoExpressiveCard {
                                Column {
                                    RivoSwitchListItem(
                                        headline = "Keep chats archived when receiving notification",
                                        supporting = "Archived conversations stay in archive even when new messages arrive",
                                        leadingIcon = Icons.Outlined.Archive,
                                        iconContainerColor = ColorPurple,
                                        checked = keepChatsArchived,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_KEEP_CHATS_ARCHIVED, it) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    RivoSwitchListItem(
                                        headline = "Show dot on 3 dots menu if received notification",
                                        supporting = "Display an indicator dot on the 3-dot menu button when archived chats have unread messages",
                                        leadingIcon = Icons.Outlined.FiberManualRecord,
                                        iconContainerColor = ColorIndigo,
                                        checked = showDotOn3Dots,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_ARCHIVE_NOTIF_DOT, it) }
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
