package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.MarkChatUnread
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SimCard
import androidx.compose.material.icons.outlined.SpeakerNotes
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.CreateSmsCategoryScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppIconScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

private val ColorBlue     = Color(0xFF2196F3)
private val ColorAmber    = Color(0xFFFF9800)
private val ColorPurple   = Color(0xFF9C27B0)
private val ColorIndigo   = Color(0xFF3F51B5)
private val ColorTeal     = Color(0xFF009688)
private val ColorRed      = Color(0xFFE53935)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsAppearanceSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val contactsRepo = koinInject<IContactsRepository>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    val textSize = remember(settingsVer) {
        prefs.getFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, 16f)
    }
    val showSimInChat = remember(settingsVer) {
        prefs.isShowSimInChat(context)
    }
    val showAllUnreadOnTop = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_ALL_UNREAD_ON_TOP, false)
    }
    var showCategoriesDialog by remember { mutableStateOf(false) }
    var showDefaultCategoryDialog by remember { mutableStateOf(false) }
    var defaultSmsCategory by remember(settingsVer) {
        mutableStateOf(prefs.getDefaultSmsCategory())
    }
    val showAvatar = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)
    }
    val smsPfpShape = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_PFP_SHAPE, "circle") ?: "circle"
    }
    val showStt = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true)
    }
    val disableScreenshots = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_DISABLE_SCREENSHOTS, false)
    }
    val floatingBubble = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_BUBBLE, false)
    }
    val floatingShowUnknown = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_UNKNOWN, true)
    }
    val floatingShowContacts = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_CONTACTS, true)
    }
    val floatingShowFavourites = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_FAVOURITES, true)
    }
    val floatingUseSpecific = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_USE_SPECIFIC, false)
    }
    val floatingSpecificNumbersRaw = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_FLOATING_SPECIFIC_NUMBERS, "") ?: ""
    }
    val selectedSpecificNumbers = remember(floatingSpecificNumbersRaw) {
        if (floatingSpecificNumbersRaw.isBlank()) emptySet()
        else floatingSpecificNumbersRaw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }
    var allContacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    LaunchedEffect(Unit) {
        allContacts = withContext(Dispatchers.IO) {
            runCatching { contactsRepo.getContacts() }.getOrDefault(emptyList())
        }
    }
    val selectedSpecificContactCount = remember(selectedSpecificNumbers, allContacts) {
        allContacts.count { c ->
            c.phoneNumbers.any { n ->
                val normN = n.filter(Char::isDigit).takeLast(10)
                selectedSpecificNumbers.any { s ->
                    val normS = s.filter(Char::isDigit).takeLast(10)
                    normN.isNotEmpty() && normN == normS
                }
            }
        }
    }
    var showSpecificContactPicker by remember { mutableStateOf(false) }
    val smsLauncherIconEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, true)
    }
    val smsAppName = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS"
    }
    val smsAppIcon = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SELECTED_APP_ICON, "default") ?: "default"
    }

    var showTextSizeDialog by remember { mutableStateOf(false) }
    var showAppNameDialog by remember { mutableStateOf(false) }
    val appNameOptions = remember { listOf("Ever SMS", "Ever Messages", "SMS", "Messages", "Chats") }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Appearance",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding()),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section 0: Categories
                item {
                    RivoAnimatedSection(delayMs = 10L) {
                        Column {
                            RivoSectionHeader("Categories")
                            RivoExpressiveCard {
                                Column {
                                    RivoListItem(
                                        headline = "Category",
                                        supporting = "Customize pills, reorder, visibility & custom categories",
                                        leadingIcon = Icons.Default.Category,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        modifier = Modifier.settingsSearchHighlight("sms_category", highlightedKey) { highlightedKey = null },
                                        onClick = { showCategoriesDialog = true }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    val allSmsCategories = remember(settingsVer, showCategoriesDialog, showDefaultCategoryDialog) {
                                        prefs.getAllSmsCategories()
                                    }
                                    val currentSmsCategoryLabel = remember(defaultSmsCategory, allSmsCategories) {
                                        allSmsCategories.firstOrNull { it.id == defaultSmsCategory }?.name ?: "All"
                                    }
                                    RivoListItem(
                                        headline = "Default Category",
                                        supporting = tr("Choose which category opens when SMS screen starts (currently: %1\$s)", tr(currentSmsCategoryLabel)),
                                        leadingIcon = Icons.Default.Tab,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        modifier = Modifier.settingsSearchHighlight("sms_default_category", highlightedKey) { highlightedKey = null },
                                        onClick = { showDefaultCategoryDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 1: Display & Text
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Display & Text")
                            RivoExpressiveCard {
                                Column {
                                    // Text Size
                                    RivoListItem(
                                        headline = "Message text size",
                                        supporting = when (textSize) {
                                            14f -> tr("Small (14sp)")
                                            16f -> tr("Normal (16sp)")
                                            18f -> tr("Large (18sp)")
                                            22f -> tr("Extra Large (22sp)")
                                            else -> tr("%1\$dsp", textSize.toInt())
                                        },
                                        leadingIcon = Icons.Outlined.FormatSize,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { showTextSizeDialog = true }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Show SIM in Chat (moved from sending/receiving)
                                    RivoSwitchListItem(
                                        headline = "Show SIM in Chat",
                                        supporting = "Show SIM 1 or SIM 2 icon beside message time",
                                        leadingIcon = Icons.Outlined.SimCard,
                                        iconContainerColor = ColorIndigo,
                                        checked = showSimInChat,
                                        onCheckedChange = { prefs.setShowSimInChat(it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Show all unread messages on top
                                    RivoSwitchListItem(
                                        headline = "Show all unread messages on top",
                                        supporting = "Group all unread chats under a separate Unread section at the top",
                                        leadingIcon = Icons.Outlined.MarkChatUnread,
                                        iconContainerColor = ColorBlue,
                                        checked = showAllUnreadOnTop,
                                        modifier = Modifier.settingsSearchHighlight("sms_show_all_unread_on_top", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_ALL_UNREAD_ON_TOP, it) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 2: Avatars
                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        Column {
                            RivoSectionHeader("Avatars")
                            RivoExpressiveCard {
                                Column {
                                    // Show Avatar
                                    RivoSwitchListItem(
                                        headline = "Show avatar",
                                        supporting = "Show contact avatars in message logs",
                                        leadingIcon = Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorPurple,
                                        checked = showAvatar,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // PFP Shape
                                    RivoListItem(
                                        headline = "PFP Shape",
                                        supporting = PfpShapeRegistry.localizedDisplayLabel(smsPfpShape),
                                        leadingIcon = if (smsPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = {
                                            navigator.navigate(
                                                PfpShapeChooserScreenDestination(
                                                    title = "SMS PFP Shape",
                                                    shapePrefKey = PreferenceManager.KEY_SMS_PFP_SHAPE,
                                                    animatePrefKey = PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 3: Composer & Security
                item {
                    RivoAnimatedSection(delayMs = 60L) {
                        Column {
                            RivoSectionHeader("Composer & Security")
                            RivoExpressiveCard {
                                Column {
                                    // Speech to text button
                                    RivoSwitchListItem(
                                        headline = "Show Speech-to-Text button",
                                        supporting = "Display microphone button in message composer",
                                        leadingIcon = Icons.Outlined.Mic,
                                        iconContainerColor = ColorAmber,
                                        checked = showStt,
                                        onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_STT, it) }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Prevent Screenshots
                                    RivoSwitchListItem(
                                        headline = "Prevent screenshots",
                                        supporting = "Block screen captures and screen recording in SMS",
                                        leadingIcon = Icons.Outlined.Security,
                                        iconContainerColor = ColorRed,
                                        checked = disableScreenshots,
                                        onCheckedChange = { checked ->
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_DISABLE_SCREENSHOTS, checked)
                                        }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // Floating SMS
                                    RivoSwitchListItem(
                                        headline = "Floating SMS",
                                        supporting = "Float a bubble on incoming messages to chat without leaving your current app",
                                        leadingIcon = Icons.Outlined.SpeakerNotes,
                                        iconContainerColor = ColorBlue,
                                        checked = floatingBubble,
                                        onCheckedChange = { checked ->
                                            if (checked && !Settings.canDrawOverlays(context)) {
                                                try {
                                                    val intent = Intent(
                                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                        Uri.parse("package:${context.packageName}")
                                                    )
                                                    context.startActivity(intent)
                                                } catch (_: Exception) {}
                                            }
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_FLOATING_BUBBLE, checked)
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )

                                    // Floating SMS audience pills
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (floatingBubble) 1f else 0.45f)
                                            .padding(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = tr("Show popup from"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        val normalPillColors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                            disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                            disabledSelectedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        )
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val unknownSelected = floatingShowUnknown && !floatingUseSpecific
                                            FilterChip(
                                                selected = unknownSelected,
                                                enabled = floatingBubble && !floatingUseSpecific,
                                                onClick = {
                                                    prefs.setBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_UNKNOWN, !floatingShowUnknown)
                                                },
                                                label = { Text(tr("Unknown")) },
                                                leadingIcon = if (unknownSelected) {
                                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                                } else null,
                                                shape = CircleShape,
                                                colors = normalPillColors,
                                                border = null
                                            )

                                            val contactsSelected = floatingShowContacts && !floatingUseSpecific
                                            FilterChip(
                                                selected = contactsSelected,
                                                enabled = floatingBubble && !floatingUseSpecific,
                                                onClick = {
                                                    prefs.setBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_CONTACTS, !floatingShowContacts)
                                                },
                                                label = { Text(tr("Contacts")) },
                                                leadingIcon = if (contactsSelected) {
                                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                                } else null,
                                                shape = CircleShape,
                                                colors = normalPillColors,
                                                border = null
                                            )

                                            val favouritesSelected = floatingShowFavourites && !floatingUseSpecific
                                            FilterChip(
                                                selected = favouritesSelected,
                                                enabled = floatingBubble && !floatingUseSpecific,
                                                onClick = {
                                                    prefs.setBoolean(PreferenceManager.KEY_SMS_FLOATING_SHOW_FAVOURITES, !floatingShowFavourites)
                                                },
                                                label = { Text(tr("Favourites")) },
                                                leadingIcon = if (favouritesSelected) {
                                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                                } else null,
                                                shape = CircleShape,
                                                colors = normalPillColors,
                                                border = null
                                            )

                                            FilterChip(
                                                selected = floatingUseSpecific,
                                                enabled = floatingBubble,
                                                onClick = {
                                                    val next = !floatingUseSpecific
                                                    prefs.setBoolean(PreferenceManager.KEY_SMS_FLOATING_USE_SPECIFIC, next)
                                                    if (next && selectedSpecificNumbers.isEmpty()) {
                                                        showSpecificContactPicker = true
                                                    }
                                                },
                                                label = { Text(tr("Choose specific contacts")) },
                                                leadingIcon = if (floatingUseSpecific) {
                                                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                                } else null,
                                                shape = CircleShape,
                                                colors = normalPillColors,
                                                border = null
                                            )
                                        }

                                        AnimatedVisibility(
                                            visible = floatingUseSpecific,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                modifier = Modifier
                                                    .padding(top = 10.dp)
                                                    .clickable(enabled = floatingBubble) {
                                                        showSpecificContactPicker = true
                                                    }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.Person,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (selectedSpecificContactCount > 0) {
                                                            tr("%1\$d contact(s) selected · Tap to edit", selectedSpecificContactCount)
                                                        } else {
                                                            tr("No contacts selected · Tap to choose")
                                                        },
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Icon(
                                                        Icons.Default.ChevronRight,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 4: App Drawer Integration
                item {
                    RivoAnimatedSection(delayMs = 80L) {
                        Column {
                            RivoSectionHeader("App Drawer Integration")
                            RivoExpressiveCard {
                                Column {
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
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                                    // SMS App Name
                                    RivoListItem(
                                        headline = "App name",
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
                                        headline = "App icon",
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
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    if (showTextSizeDialog) {
        val options = listOf(14f to "Small (14sp)", 16f to "Normal (16sp)", 18f to "Large (18sp)", 22f to "Extra Large (22sp)")
        AlertDialog(
            onDismissRequest = { showTextSizeDialog = false },
            title = { Text(tr("Message Text Size")) },
            text = {
                Column {
                    options.forEach { (size, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, size)
                                    showTextSizeDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = textSize == size,
                                onClick = {
                                    prefs.setFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, size)
                                    showTextSizeDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(tr(label), style = MaterialTheme.typography.bodyLarge.copy(fontSize = size.sp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTextSizeDialog = false }) { Text(tr("Cancel")) }
            }
        )
    }

    if (showAppNameDialog) {
        AlertDialog(
            onDismissRequest = { showAppNameDialog = false },
            title = { Text(tr("App Name in App Drawer")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    appNameOptions.forEach { nameOption ->
                        val isSelected = smsAppName == nameOption
                        Surface(
                            shape = RoundedCornerShape(12.dp),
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
                                Text(tr(nameOption), style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppNameDialog = false }) { Text(tr("Cancel")) }
            }
        )
    }

    if (showSpecificContactPicker) {
        FloatingSmsContactPickerDialog(
            contacts = allContacts,
            initialSelectedNumbers = selectedSpecificNumbers,
            onDone = { newNumbers ->
                prefs.setString(PreferenceManager.KEY_SMS_FLOATING_SPECIFIC_NUMBERS, newNumbers.joinToString(","))
                showSpecificContactPicker = false
            },
            onDismiss = { showSpecificContactPicker = false }
        )
    }

    if (showCategoriesDialog) {
        com.coolappstore.everdialer.by.svhp.view.components.SmsCategoriesDialog(
            onDismissRequest = { showCategoriesDialog = false },
            onAddClick = {
                showCategoriesDialog = false
                navigator.navigate(CreateSmsCategoryScreenDestination())
            },
            onEditClick = { categoryId ->
                showCategoriesDialog = false
                navigator.navigate(CreateSmsCategoryScreenDestination(categoryId = categoryId))
            }
        )
    }

    if (showDefaultCategoryDialog) {
        val visibleCategories = remember(showDefaultCategoryDialog) {
            val all = prefs.getAllSmsCategories()
            val hidden = prefs.getHiddenSmsCategories()
            all.filterNot { hidden.contains(it.id) }
        }
        AlertDialog(
            onDismissRequest = { showDefaultCategoryDialog = false },
            icon = { Icon(Icons.Default.Tab, null, tint = ColorPurple) },
            title = { Text(tr("Default Category")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        tr("Choose which category opens when SMS starts."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    visibleCategories.forEach { option ->
                        val isSelected = defaultSmsCategory == option.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        defaultSmsCategory = option.id
                                        prefs.setDefaultSmsCategory(option.id)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (option.isCustom) Icons.Default.People else Icons.Default.Category,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    tr(option.name),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        defaultSmsCategory = option.id
                                        prefs.setDefaultSmsCategory(option.id)
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDefaultCategoryDialog = false }) { Text(tr("Done")) }
            }
        )
    }
}

@Composable
private fun FloatingSmsContactPickerDialog(
    contacts: List<Contact>,
    initialSelectedNumbers: Set<String>,
    onDone: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedNumbers by remember {
        mutableStateOf(initialSelectedNumbers.map { it.filter(Char::isDigit).takeLast(10) }.toSet())
    }
    var searchQuery by remember { mutableStateOf("") }

    fun normalise(n: String) = n.filter(Char::isDigit).takeLast(10)

    fun isContactSelected(contact: Contact) =
        contact.phoneNumbers.any { normalise(it) in selectedNumbers }

    fun toggleContact(contact: Contact) {
        val nums = contact.phoneNumbers.map(::normalise).filter { it.isNotEmpty() }.toSet()
        selectedNumbers = if (isContactSelected(contact)) selectedNumbers - nums
        else selectedNumbers + nums
    }

    fun selectAll() {
        selectedNumbers = contacts.flatMap { c -> c.phoneNumbers.map(::normalise) }.filter { it.isNotEmpty() }.toSet()
    }

    val filteredContacts = remember(contacts, searchQuery) {
        if (searchQuery.isBlank()) contacts.sortedBy { it.name.lowercase() }
        else contacts.filter { c ->
            c.name.contains(searchQuery, ignoreCase = true) ||
                c.phoneNumbers.any { it.contains(searchQuery) }
        }.sortedBy { it.name.lowercase() }
    }

    val selectedContactCount = contacts.count(::isContactSelected)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Column {
                        SettingsPillTopAppBar(
                            title = "Select Contacts",
                            onBackClick = onDismiss,
                            actions = {
                                TextButton(onClick = ::selectAll) {
                                    Text(tr("Select All"), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(tr("Search contacts…")) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                AnimatedVisibility(visible = searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = tr("Clear"),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    if (contacts.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (filteredContacts.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.SearchOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Text(
                                    tr("No contacts found"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 96.dp)
                        ) {
                            items(filteredContacts, key = { it.id }) { contact ->
                                val checked = isContactSelected(contact)
                                val rowBg by animateColorAsState(
                                    if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    else Color.Transparent,
                                    tween(180),
                                    label = "smsFloatCb${contact.id}"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(rowBg)
                                        .clickable { toggleContact(contact) }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    RivoAvatar(
                                        name = contact.name,
                                        photoUri = contact.photoUri,
                                        modifier = Modifier.size(46.dp)
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = contact.name.ifBlank { tr("Unknown") },
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (contact.phoneNumbers.isNotEmpty()) {
                                            Text(
                                                text = contact.phoneNumbers.first(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = { toggleContact(contact) }
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 76.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = selectedContactCount > 0 || initialSelectedNumbers.isNotEmpty(),
                        enter = slideInVertically { it } + fadeIn(tween(200)),
                        exit = slideOutVertically { it } + fadeOut(tween(150)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 28.dp)
                    ) {
                        Button(
                            onClick = {
                                val finalNumbers = contacts
                                    .filter(::isContactSelected)
                                    .flatMap { c -> c.phoneNumbers.map { it.filter(Char::isDigit).takeLast(10) } }
                                    .filter { it.isNotEmpty() }
                                    .toSet()
                                onDone(finalNumbers)
                            },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(52.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                hoveredElevation = 0.dp
                            )
                        ) {
                            Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = tr("Done  ·  %1\$d selected", selectedContactCount),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
