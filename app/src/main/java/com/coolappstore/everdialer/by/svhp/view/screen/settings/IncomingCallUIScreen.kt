package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DefaultMessageAppScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun IncomingCallUIScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val context = LocalContext.current
    val prefs: PreferenceManager = koinInject()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    var showFullScreenCallUIOnAnyApps by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_FULL_SCREEN_INCOMING_ON_ANY_APPS, false))
    }
    var showIncomingMuteButton by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_MUTE_BUTTON, false))
    }
    var showIncomingStatusBar by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_STATUS_BAR, true))
    }
    var showIncomingNavBar by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_NAV_BAR, true))
    }

    val incomingBgType = remember(settingsVersion) {
        prefs.getString(PreferenceManager.KEY_INCOMING_BG_TYPE, "none") ?: "none"
    }
    var showContactPfp by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_CONTACT_PFP, true))
    }
    var showForNoPfp by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHOW_FOR_NO_PFP, true))
    }
    var showPhoneNumber by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_INCOMING_SHOW_PHONE_NUMBER, true))
    }

    var incomingPfpShape by remember(settingsVersion) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE, "circle") ?: "circle")
    }

    val bgLabel = when (incomingBgType) {
        "wallpaper" -> "Device Wallpaper"
        "picture"   -> "Custom Picture"
        "video"     -> "Custom Video"
        else        -> "None (Default)"
    }

    val messageAppLabel = when (prefs.getString(PreferenceManager.KEY_DEFAULT_MESSAGE_APP, "calling_card")) {
        "calling_card" -> "Calling Card"
        "whatsapp"     -> "WhatsApp"
        "telegram"     -> "Telegram"
        "ask"          -> "Always ask"
        else           -> "Messages / SMS"
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar(
                title = "Incoming Call UI",
                onBackClick = { navigator.navigateUp() }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        val scrollState = rememberScrollState()
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)

            // ── Show Full screen call UI on any apps ───────────────
            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Full Screen Display"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Show Full screen call UI on any apps",
                            supporting = "Open full screen incoming call UI over any app when a call rings",
                            leadingIcon = Icons.Default.Call,
                            iconContainerColor = Color(0xFF4CAF50),
                            checked = showFullScreenCallUIOnAnyApps,
                            onCheckedChange = {
                                showFullScreenCallUIOnAnyApps = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_FULL_SCREEN_INCOMING_ON_ANY_APPS, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("show_fullscreen_call_ui_on_any_apps", highlightedKey) { highlightedKey = null }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show Mute button",
                            supporting = "Show a button to silence ringtone during incoming calls",
                            leadingIcon = Icons.Default.VolumeOff,
                            iconContainerColor = Color(0xFFFF9800),
                            checked = showIncomingMuteButton,
                            onCheckedChange = {
                                showIncomingMuteButton = it
                                prefs.setBoolean(PreferenceManager.KEY_INCOMING_SHOW_MUTE_BUTTON, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("incoming_show_mute_button", highlightedKey) { highlightedKey = null }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show Status Bar",
                            supporting = "Display the system status bar on the incoming call screen",
                            leadingIcon = Icons.Outlined.Visibility,
                            iconContainerColor = Color(0xFF009688),
                            checked = showIncomingStatusBar,
                            onCheckedChange = {
                                showIncomingStatusBar = it
                                prefs.setBoolean(PreferenceManager.KEY_INCOMING_SHOW_STATUS_BAR, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("incoming_show_status_bar", highlightedKey) { highlightedKey = null }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show Navigation Bar",
                            supporting = "Display the system navigation bar on the incoming call screen",
                            leadingIcon = Icons.Outlined.Menu,
                            iconContainerColor = Color(0xFF3F51B5),
                            checked = showIncomingNavBar,
                            onCheckedChange = {
                                showIncomingNavBar = it
                                prefs.setBoolean(PreferenceManager.KEY_INCOMING_SHOW_NAV_BAR, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("incoming_show_nav_bar", highlightedKey) { highlightedKey = null }
                        )
                    }
                }
            }

            // ── Custom Background & Contact Photo ───────────────
            RivoAnimatedSection(delayMs = 25L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Appearance & Background"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        val currentAnswerStyle = remember(settingsVersion) {
                            prefs.getString(PreferenceManager.KEY_INCOMING_ANSWER_STYLE, PreferenceManager.ANSWER_STYLE_MODERN)
                                ?: PreferenceManager.ANSWER_STYLE_MODERN
                        }
                        val answerStyleLabel = when (currentAnswerStyle) {
                            PreferenceManager.ANSWER_STYLE_CLASSIC -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Google classic")
                            PreferenceManager.ANSWER_STYLE_IOS_SLIDE -> com.coolappstore.everdialer.by.svhp.controller.util.tr("iOS slide style")
                            PreferenceManager.ANSWER_STYLE_BUTTONS -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Direct buttons style")
                            PreferenceManager.ANSWER_STYLE_DIAGONAL -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Diagonal swipe style")
                            PreferenceManager.ANSWER_STYLE_BUTTONS_NAMED -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Answer & Decline buttons")
                            PreferenceManager.ANSWER_STYLE_STATIC_BUTTONS -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Static Custom Buttons")
                            else -> com.coolappstore.everdialer.by.svhp.controller.util.tr("Google modern style")
                        }

                        RivoListItem(
                            headline = "Answer style",
                            supporting = "Currently: $answerStyleLabel",
                            leadingIcon = Icons.Outlined.SwipeVertical,
                            iconContainerColor = Color(0xFF4CAF50),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("incoming_answer_style", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(com.ramcosta.composedestinations.generated.destinations.AnswerStyleScreenDestination) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Customize Call Button Position & Size",
                            supporting = "Drag the static answer and end-call buttons and adjust their size",
                            leadingIcon = Icons.Outlined.TouchApp,
                            iconContainerColor = Color(0xFF2E7D32),
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = {
                                context.startActivity(
                                    Intent(context, CustomizeCallButtonsActivity::class.java)
                                )
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Background And Contact PFP Customisation",
                            supporting = "Currently: $bgLabel",
                            leadingIcon = Icons.Outlined.Wallpaper,
                            iconContainerColor = Color(0xFF9C27B0),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("incoming_custom_background", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(CustomBackgroundPickerScreenDestination(isIncoming = true, initialTab = 0)) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "Contact PFP Customisation",
                            supporting = "Size, height position, custom avatar & text styling",
                            leadingIcon = Icons.Outlined.PhotoSizeSelectLarge,
                            iconContainerColor = Color(0xFF009688),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("incoming_contact_pfp_customisation", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(CustomBackgroundPickerScreenDestination(isIncoming = true, initialTab = 1)) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show Contact PFP",
                            supporting = "Display the caller's avatar photo over the incoming call screen",
                            leadingIcon = Icons.Outlined.AccountCircle,
                            iconContainerColor = Color(0xFF00BCD4),
                            checked = showContactPfp,
                            onCheckedChange = {
                                showContactPfp = it
                                prefs.setBoolean(PreferenceManager.KEY_INCOMING_SHOW_CONTACT_PFP, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("incoming_show_contact_pfp", highlightedKey) { highlightedKey = null }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoListItem(
                            headline = "PFP Shape",
                            supporting = PfpShapeRegistry.getDisplayLabel(incomingPfpShape),
                            leadingIcon = if (incomingPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                            iconContainerColor = Color(0xFF9C27B0),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("incoming_pfp_shape", highlightedKey) { highlightedKey = null },
                            onClick = {
                                navigator.navigate(
                                    PfpShapeChooserScreenDestination(
                                        title = "Incoming Call PFP Shape",
                                        shapePrefKey = PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE,
                                        animatePrefKey = PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE_ANIMATE
                                    )
                                )
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        com.coolappstore.everdialer.by.svhp.view.components.RivoCheckboxListItem(
                            headline = "Show PFP for non-contacts or non-PFP contacts",
                            supporting = "Display custom contact PFP or default avatar for callers without a contact photo",
                            leadingIcon = Icons.Outlined.Face,
                            iconContainerColor = Color(0xFF4CAF50),
                            checked = showForNoPfp,
                            onCheckedChange = {
                                showForNoPfp = it
                                prefs.setBoolean(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHOW_FOR_NO_PFP, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("incoming_custom_pfp_show_for_no_pfp", highlightedKey) { highlightedKey = null }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show Phone Number",
                            supporting = "Display the caller's phone number on the incoming call screen",
                            leadingIcon = Icons.Outlined.Call,
                            iconContainerColor = Color(0xFF4CAF50),
                            checked = showPhoneNumber,
                            onCheckedChange = {
                                showPhoneNumber = it
                                prefs.setBoolean(PreferenceManager.KEY_INCOMING_SHOW_PHONE_NUMBER, it)
                            },
                            modifier = Modifier.settingsSearchHighlight("incoming_show_phone_number", highlightedKey) { highlightedKey = null }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 40L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Quick Actions"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )
                        RivoExpressiveCard {
                            // ── Default Message → separate page ───────────────────
                            RivoListItem(
                                headline = "Default Message",
                                supporting = "Currently: $messageAppLabel",
                                leadingIcon = Icons.Default.Send,
                                iconContainerColor = Color(0xFF29B6F6),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("default_message_link", highlightedKey) { highlightedKey = null },
                                onClick = { navigator.navigate(DefaultMessageAppScreenDestination) }
                            )
                        }
                    }
            }

            RivoAnimatedSection(delayMs = 60L) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                    "Choose which app the Message quick action opens on the " +
                                        "incoming call screen."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
            }
        }
        }
    }
}

