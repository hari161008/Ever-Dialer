package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.AppIconScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsAppIconScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsAppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialerAppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppIconScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorIndigo = Color(0xFF3F51B5)
private val ColorTeal   = Color(0xFF009688)
private val ColorPurple = Color(0xFF9C27B0)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun AppIconsAndNamesScreen(
    navigator: DestinationsNavigator
) {
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "App Icons And Names",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                paddingValues.calculateBottomPadding()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SettingsSearchEntryPoint(navigator = navigator)
                }

                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Dialer",
                                supporting = "Customize app icon and app name for Ever Dialer",
                                leadingIcon = Icons.Outlined.Call,
                                iconContainerColor = ColorIndigo,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { navigator.navigate(DialerAppIconsAndNamesScreenDestination()) }
                            )
                        }
                    }
                }

                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Contacts",
                                supporting = "App drawer visibility, name, and icon for Contacts",
                                leadingIcon = Icons.Outlined.Contacts,
                                iconContainerColor = ColorTeal,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { navigator.navigate(ContactsAppIconsAndNamesScreenDestination()) }
                            )
                        }
                    }
                }

                item {
                    RivoAnimatedSection(delayMs = 60L) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "SMS",
                                supporting = "App drawer visibility, name, and icon for SMS",
                                leadingIcon = Icons.AutoMirrored.Outlined.Chat,
                                iconContainerColor = ColorPurple,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { navigator.navigate(SmsAppIconsAndNamesScreenDestination()) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun DialerAppIconsAndNamesScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    var showAppNameDialog by remember { mutableStateOf(false) }
    val appNamePresets = remember { buildAppNamePresets(context) }
    var selectedAppNameKey by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_APP_NAME_PRESET, "default") ?: "default")
    }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Dialer",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                paddingValues.calculateBottomPadding()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SettingsSearchEntryPoint(navigator = navigator)
                }

                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "App Icon",
                                supporting = "Choose the app icon displayed on your home screen",
                                leadingIcon = Icons.Outlined.Apps,
                                iconContainerColor = ColorIndigo,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("app_icon_link", highlightedKey) { highlightedKey = null },
                                onClick = { navigator.navigate(AppIconScreenDestination) }
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            RivoListItem(
                                headline = "App Name",
                                supporting = "Currently: " + (appNamePresets.firstOrNull { it.key == selectedAppNameKey }?.label ?: "Ever Dialer (Default)"),
                                leadingIcon = Icons.Outlined.Badge,
                                iconContainerColor = ColorTeal,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("app_name_link", highlightedKey) { highlightedKey = null },
                                onClick = { showAppNameDialog = true }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAppNameDialog) {
        val isProLocked = com.coolappstore.everdialer.by.svhp.view.components.rememberIsProLocked()
        AlertDialog(
            onDismissRequest = { showAppNameDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("App Name")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appNamePresets.forEach { entry ->
                        val isSelected = selectedAppNameKey == entry.key
                        val isEntryLocked = isProLocked && entry.key != "default"
                        com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                            isLocked = isEntryLocked,
                            onLockedClick = {
                                showAppNameDialog = false
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = com.coolappstore.everdialer.by.svhp.view.components.proDialogItemShape(),
                            badgePadding = PaddingValues(top = 6.dp, end = 6.dp),
                            badgeSize = 20.dp,
                            badgeIconSize = 12.dp
                        ) {
                            Surface(
                                shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedAppNameKey = entry.key
                                        prefs.setString(PreferenceManager.KEY_APP_NAME_PRESET, entry.key)
                                        applyAppNamePreset(context, prefs, entry)
                                        showAppNameDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            selectedAppNameKey = entry.key
                                            prefs.setString(PreferenceManager.KEY_APP_NAME_PRESET, entry.key)
                                            applyAppNamePreset(context, prefs, entry)
                                            showAppNameDialog = false
                                        }
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(entry.label, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppNameDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContactsAppIconsAndNamesScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Contacts",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                paddingValues.calculateBottomPadding()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SettingsSearchEntryPoint(navigator = navigator)
                }

                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        ContactsAppDrawerSection(
                            navigator = navigator,
                            highlightKey = highlightedKey,
                            onClearHighlight = { highlightedKey = null }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsAppIconsAndNamesScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "SMS",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                paddingValues.calculateBottomPadding()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SettingsSearchEntryPoint(navigator = navigator)
                }

                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        SmsAppDrawerIntegrationSection(
                            navigator = navigator,
                            highlightKey = highlightedKey,
                            onClearHighlight = { highlightedKey = null }
                        )
                    }
                }
            }
        }
    }
}

/** Shared Contacts "App Drawer" section shown in Contacts Settings and App Icons And Names. */
@Composable
internal fun ContactsAppDrawerSection(
    navigator: DestinationsNavigator,
    highlightKey: String? = null,
    onClearHighlight: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    var showAppNameDialog by remember { mutableStateOf(false) }

    val contactsLauncherIconEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_CONTACTS_LAUNCHER_ICON_ENABLED, true)
    }
    val contactsAppName = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Ever Contacts") ?: "Ever Contacts"
    }
    val contactsAppIcon = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_CONTACTS_SELECTED_APP_ICON, "default") ?: "default"
    }
    val contactsSeparateApp = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_CONTACTS_SEPARATE_APP, PreferenceManager.DEFAULT_CONTACTS_SEPARATE_APP)
    }

    if (showAppNameDialog) {
        val isProLocked = com.coolappstore.everdialer.by.svhp.view.components.rememberIsProLocked()
        val appNameOptions = listOf("Ever Contacts", "Contacts", "Phonebook", "People", "Address Book")
        AlertDialog(
            onDismissRequest = { showAppNameDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("App Name in App Drawer")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appNameOptions.forEach { nameOption ->
                        val isOptionLocked = isProLocked && nameOption != "Ever Contacts"
                        com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                            isLocked = isOptionLocked,
                            onLockedClick = {
                                showAppNameDialog = false
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = com.coolappstore.everdialer.by.svhp.view.components.proDialogItemShape(),
                            badgePadding = PaddingValues(top = 6.dp, end = 6.dp),
                            badgeSize = 20.dp,
                            badgeIconSize = 12.dp
                        ) {
                            Surface(
                                shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                                color = if (contactsAppName == nameOption) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        prefs.setString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, nameOption)
                                        updateContactsLauncherAliasFull(context, contactsLauncherIconEnabled, nameOption, contactsAppIcon)
                                        showAppNameDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = contactsAppName == nameOption,
                                        onClick = {
                                            prefs.setString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, nameOption)
                                            updateContactsLauncherAliasFull(context, contactsLauncherIconEnabled, nameOption, contactsAppIcon)
                                            showAppNameDialog = false
                                        }
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(nameOption, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppNameDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
            }
        )
    }

    Column {
        Text(
            com.coolappstore.everdialer.by.svhp.controller.util.tr("App Drawer"),
            style = MaterialTheme.typography.labelLarge,
            color = rivoHeadingColor(),
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
        )
        RivoExpressiveCard {
            RivoSwitchListItem(
                headline = "Show in App drawer",
                supporting = "Show a dedicated icon in your app drawer to launch Contacts directly",
                leadingIcon = Icons.Outlined.Apps,
                iconContainerColor = ColorIndigo,
                checked = contactsLauncherIconEnabled,
                onCheckedChange = { enabled ->
                    prefs.setBoolean(PreferenceManager.KEY_CONTACTS_LAUNCHER_ICON_ENABLED, enabled)
                    updateContactsLauncherAliasFull(context, enabled, contactsAppName, contactsAppIcon)
                }
            )
        }
        Spacer(Modifier.height(12.dp))
        RivoExpressiveCard {
            RivoListItem(
                headline = "App Name",
                supporting = contactsAppName,
                leadingIcon = Icons.Outlined.Badge,
                iconContainerColor = if (contactsLauncherIconEnabled) ColorTeal else MaterialTheme.colorScheme.surfaceVariant,
                trailingIcon = Icons.Default.ChevronRight,
                modifier = if (!contactsLauncherIconEnabled) Modifier.alpha(0.4f) else Modifier,
                onClick = {
                    if (contactsLauncherIconEnabled) {
                        showAppNameDialog = true
                    }
                }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            val contactsAppIconLabel = when (contactsAppIcon) {
                "google" -> if (AppFeatures.isFdroidOrPlay) "Ggl" else "Google"
                "nothing" -> "NOTHING"
                "blue_contacts" -> "Blue Contacts"
                "windows_phone" -> "Windows Phone"
                "bubble_blue" -> "Bubble Blue"
                "purple" -> "Purple Velvet"
                "amoled" -> if (AppFeatures.isFdroidOrPlay) "Black" else "GrapheneOS"
                "coral" -> "Coral Sunset"
                "neon_green" -> "Neon Mint"
                "yellow" -> "Yellow"
                else -> "Default"
            }
            RivoListItem(
                headline = "App Icon",
                supporting = contactsAppIconLabel,
                leadingIcon = Icons.Outlined.Palette,
                iconContainerColor = if (contactsLauncherIconEnabled) ColorPurple else MaterialTheme.colorScheme.surfaceVariant,
                trailingIcon = Icons.Default.ChevronRight,
                modifier = if (!contactsLauncherIconEnabled) Modifier.alpha(0.4f) else Modifier,
                onClick = {
                    if (contactsLauncherIconEnabled) {
                        navigator.navigate(ContactsAppIconScreenDestination)
                    }
                }
            )
        }
        Spacer(Modifier.height(12.dp))
        RivoExpressiveCard {
            RivoSwitchListItem(
                headline = "Open Contacts as separate app",
                supporting = "Launch Contacts in its own standalone window with a separate Recents card, no bottom bar, and Contacts-only search",
                leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                iconContainerColor = ColorIndigo,
                checked = contactsSeparateApp,
                modifier = Modifier.settingsSearchHighlight("contacts_separate_app", highlightKey, onClearHighlight),
                onCheckedChange = { enabled ->
                    prefs.setBoolean(PreferenceManager.KEY_CONTACTS_SEPARATE_APP, enabled)
                }
            )
        }
    }
}

/** Shared SMS "App Drawer Integration" section shown in SMS Appearance Settings and App Icons And Names. */
@Composable
internal fun SmsAppDrawerIntegrationSection(
    navigator: DestinationsNavigator,
    highlightKey: String? = null,
    onClearHighlight: () -> Unit = {}
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    val smsLauncherIconEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, true)
    }
    val smsAppName = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS"
    }
    val smsAppIcon = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SELECTED_APP_ICON, "default") ?: "default"
    }
    val smsSeparateApp = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, PreferenceManager.DEFAULT_SMS_SEPARATE_APP)
    }

    var showAppNameDialog by remember { mutableStateOf(false) }
    val appNameOptions = remember { listOf("Ever SMS", "Ever Messages", "SMS", "Messages", "Chats") }

    if (showAppNameDialog) {
        val isProLocked = com.coolappstore.everdialer.by.svhp.view.components.rememberIsProLocked()
        AlertDialog(
            onDismissRequest = { showAppNameDialog = false },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("App Name in App Drawer")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appNameOptions.forEach { nameOption ->
                        val isSelected = smsAppName == nameOption
                        val isOptionLocked = isProLocked && nameOption != "Ever SMS"
                        com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                            isLocked = isOptionLocked,
                            onLockedClick = {
                                showAppNameDialog = false
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = com.coolappstore.everdialer.by.svhp.view.components.proDialogItemShape(),
                            badgePadding = PaddingValues(top = 6.dp, end = 6.dp),
                            badgeSize = 20.dp,
                            badgeIconSize = 12.dp
                        ) {
                            Surface(
                                shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        prefs.setString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, nameOption)
                                        updateSmsLauncherAlias(context, smsLauncherIconEnabled, nameOption, smsAppIcon)
                                        showAppNameDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            prefs.setString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, nameOption)
                                            updateSmsLauncherAlias(context, smsLauncherIconEnabled, nameOption, smsAppIcon)
                                            showAppNameDialog = false
                                        }
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(nameOption, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppNameDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
            }
        )
    }

    Column {
        RivoSectionHeader("App Drawer Integration")
        RivoExpressiveCard {
            // Direct App Drawer Icon for SMS
            RivoSwitchListItem(
                headline = "SMS app icon in App Drawer",
                supporting = "Show a dedicated icon in your app drawer to launch SMS directly",
                leadingIcon = Icons.Outlined.Apps,
                iconContainerColor = ColorIndigo,
                checked = smsLauncherIconEnabled,
                onCheckedChange = { enabled ->
                    prefs.setBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, enabled)
                    updateSmsLauncherAlias(context, enabled, smsAppName, smsAppIcon)
                }
            )
        }
        Spacer(Modifier.height(12.dp))
        RivoExpressiveCard {
            Column {
                // SMS App Name
                RivoListItem(
                    headline = "App Name",
                    supporting = smsAppName,
                    leadingIcon = Icons.Outlined.Badge,
                    iconContainerColor = if (smsLauncherIconEnabled) ColorTeal else MaterialTheme.colorScheme.surfaceVariant,
                    trailingIcon = Icons.Default.ChevronRight,
                    modifier = if (!smsLauncherIconEnabled) Modifier.alpha(0.4f) else Modifier,
                    onClick = {
                        if (smsLauncherIconEnabled) {
                            showAppNameDialog = true
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // SMS App Icon
                val smsAppIconLabel = when (smsAppIcon) {
                    "google" -> if (AppFeatures.isFdroidOrPlay) "Ggl" else "Google"
                    "nothing" -> "NOTHING"
                    "lineageos" -> if (AppFeatures.isFdroidOrPlay) "Line" else "LineageOS"
                    "windows_phone" -> "Windows Phone"
                    "bubble_blue" -> "Bubble Blue"
                    "purple" -> "Purple Velvet"
                    "amoled" -> if (AppFeatures.isFdroidOrPlay) "Black" else "GrapheneOS"
                    "coral" -> "Coral Sunset"
                    "neon_green" -> "Neon Mint"
                    "yellow" -> "Yellow"
                    else -> "Default"
                }
                RivoListItem(
                    headline = "App Icon",
                    supporting = smsAppIconLabel,
                    leadingIcon = Icons.Outlined.Palette,
                    iconContainerColor = if (smsLauncherIconEnabled) ColorPurple else MaterialTheme.colorScheme.surfaceVariant,
                    trailingIcon = Icons.Default.ChevronRight,
                    modifier = if (!smsLauncherIconEnabled) Modifier.alpha(0.4f) else Modifier,
                    onClick = {
                        if (smsLauncherIconEnabled) {
                            navigator.navigate(SmsAppIconScreenDestination)
                        }
                    }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        RivoExpressiveCard {
            RivoSwitchListItem(
                headline = "Open SMS as separate app",
                supporting = "Launch SMS in its own standalone window from the app drawer, notifications, or floating chat — with a separate Recents card, no bottom bar, and SMS-only search",
                leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                iconContainerColor = ColorIndigo,
                checked = smsSeparateApp,
                modifier = Modifier.settingsSearchHighlight("sms_separate_app", highlightKey, onClearHighlight),
                onCheckedChange = { enabled ->
                    prefs.setBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, enabled)
                }
            )
        }
    }
}
