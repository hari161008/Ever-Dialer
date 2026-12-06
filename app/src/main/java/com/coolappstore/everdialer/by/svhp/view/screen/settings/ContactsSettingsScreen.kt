package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.generated.destinations.ContactsAppIconScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

private val ColorBlue   = Color(0xFF2196F3)
private val ColorPurple = Color(0xFF9C27B0)
private val ColorIndigo = Color(0xFF3F51B5)
private val ColorTeal   = Color(0xFF009688)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContactsSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var showContactsToDisplayDialog by remember { mutableStateOf(false) }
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

    var contactsPfpShape by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CONTACTS_PFP_SHAPE, "circle") ?: "circle")
    }
    var showAlphabetScrollingMenu by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_ALPHABET_SCROLLING_MENU, true))
    }

    if (showAppNameDialog) {
        val appNameOptions = listOf("Ever Contacts", "Contacts", "Phonebook", "People", "Address Book")
        AlertDialog(
            onDismissRequest = { showAppNameDialog = false },
            title = { Text("App Name in App Drawer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appNameOptions.forEach { nameOption ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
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
            },
            confirmButton = {
                TextButton(onClick = { showAppNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showContactsToDisplayDialog) {
        val contactsVM: ContactsViewModel = koinActivityViewModel()
        val accounts by contactsVM.availableAccounts.collectAsState()
        val groups by contactsVM.contactGroups.collectAsState()
        val selectedAccountKey by contactsVM.selectedAccountKey.collectAsState()
        val selectedGroupId by contactsVM.selectedGroupId.collectAsState()
        val contacts by contactsVM.allContacts.collectAsState()

        LaunchedEffect(Unit) {
            contactsVM.fetchAvailableAccounts()
            contactsVM.fetchContactGroups()
        }

        ContactsToDisplaySheet(
            accounts = accounts,
            groups = groups,
            selectedAccountKey = selectedAccountKey,
            selectedGroupId = selectedGroupId,
            totalCount = accounts.sumOf { it.contactCount }.takeIf { it > 0 } ?: contacts.size,
            onSelectAccount = { key ->
                contactsVM.setAccountFilter(key)
                showContactsToDisplayDialog = false
            },
            onSelectGroup = { groupId ->
                contactsVM.setGroupFilter(groupId)
                showContactsToDisplayDialog = false
            },
            onDismiss = { showContactsToDisplayDialog = false },
            contactsVM = contactsVM
        )
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Contacts",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSearchEntryPoint(navigator = navigator)

            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        "Display",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Contacts to display",
                            supporting = "Choose which accounts' contacts are shown",
                            leadingIcon = Icons.Outlined.Contacts,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("contacts_to_display", highlightedKey) { highlightedKey = null },
                            onClick = { showContactsToDisplayDialog = true }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show alphabet scrolling menu",
                            supporting = "Show A–Z quick scroll bar on the side of the contacts list",
                            leadingIcon = Icons.Outlined.SortByAlpha,
                            iconContainerColor = ColorTeal,
                            checked = showAlphabetScrollingMenu,
                            modifier = Modifier.settingsSearchHighlight("show_alphabet_scrolling_menu", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                showAlphabetScrollingMenu = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_ALPHABET_SCROLLING_MENU, it)
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 20L) {
                Column {
                    Text(
                        "Profile Picture",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "PFP Shape",
                            supporting = PfpShapeRegistry.getDisplayLabel(contactsPfpShape),
                            leadingIcon = if (contactsPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                            iconContainerColor = ColorPurple,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("contacts_pfp_shape", highlightedKey) { highlightedKey = null },
                            onClick = {
                                navigator.navigate(
                                    PfpShapeChooserScreenDestination(
                                        title = "Contacts PFP Shape",
                                        shapePrefKey = PreferenceManager.KEY_CONTACTS_PFP_SHAPE,
                                        animatePrefKey = PreferenceManager.KEY_CONTACTS_PFP_SHAPE_ANIMATE
                                    )
                                )
                            }
                        )
                    }
                }
            }

            // Swipe Actions Section
            RivoAnimatedSection(delayMs = 30L) {
                SwipeActionConfigSection(
                    sectionKey = "contacts",
                    modifier = Modifier.settingsSearchHighlight("contacts_swipe_actions", highlightedKey) { highlightedKey = null }
                )
            }

            // Launcher / App Drawer Section
            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    Text(
                        "App Drawer",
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
                            headline = "App name",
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
                            headline = "App icon",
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
                }
            }
        }
    }
}
