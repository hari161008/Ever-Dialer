package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.rivoScaledPillShape
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ActionButtonsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun CallerUIScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var showOngoingCallUIWhenAnswered by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, true))
    }
    var showOngoingCallUIOnLockscreenWhenAnswered by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, true))
    }
    var unlockedAnsweredNotification by remember(settingsVersion) {
        mutableStateOf(
            prefs.getBoolean(
                PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_NOTIFICATION,
                prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_NOTIFICATION, true)
            )
        )
    }
    var unlockedAnsweredFullscreen by remember(settingsVersion) {
        mutableStateOf(
            prefs.getBoolean(
                PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FULLSCREEN,
                prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FULLSCREEN, true)
            )
        )
    }
    var unlockedAnsweredFloating by remember(settingsVersion) {
        mutableStateOf(
            prefs.getBoolean(
                PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FLOATING,
                prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FLOATING, true)
            )
        )
    }
    var lockedAnsweredNotification by remember(settingsVersion) {
        mutableStateOf(
            prefs.getBoolean(
                PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_NOTIFICATION,
                prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_NOTIFICATION, true)
            )
        )
    }
    var lockedAnsweredFullscreen by remember(settingsVersion) {
        mutableStateOf(
            prefs.getBoolean(
                PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FULLSCREEN,
                prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FULLSCREEN, true)
            )
        )
    }
    var lockedAnsweredFloating by remember(settingsVersion) {
        mutableStateOf(
            prefs.getBoolean(
                PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FLOATING,
                prefs.getBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ANSWERED_FLOATING, true)
            )
        )
    }
    var showUnlockedConditionsDialog by remember { mutableStateOf(false) }
    var showLockedConditionsDialog by remember { mutableStateOf(false) }
    val appRoundness = remember(settingsVersion) {
        prefs.getFloat(PreferenceManager.KEY_CORNER_RADIUS, 28f)
    }

    var showOngoingStatusBar by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_STATUS_BAR, true))
    }
    var showOngoingNavBar by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_NAV_BAR, true))
    }

    val ongoingBgType = remember(settingsVersion) {
        prefs.getString(PreferenceManager.KEY_ONGOING_BG_TYPE, "none") ?: "none"
    }
    var showContactPfp by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_CONTACT_PFP, true))
    }
    var showForNoPfp by remember(settingsVersion) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHOW_FOR_NO_PFP, true))
    }
    var showPhoneNumber by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ONGOING_SHOW_PHONE_NUMBER, true))
    }

    var ongoingPfpShape by remember(settingsVersion) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE, "circle") ?: "circle")
    }

    val bgLabel = when (ongoingBgType) {
        "wallpaper" -> "Device Wallpaper"
        "picture"   -> "Custom Picture"
        "video"     -> "Custom Video"
        else        -> "None (Default)"
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar(
                title = "Ongoing Call UI",
                onBackClick = { navigator.navigateUp() }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)
                }

                // ── Show ongoing call UI when the call is answered ───────
                item {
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
                                    headline = "Show ongoing call UI when the call is answered when phone is unlocked",
                                    supporting = "Display the full screen in-call screen when a call is answered",
                                    leadingIcon = Icons.Outlined.Call,
                                    iconContainerColor = Color(0xFF2196F3),
                                    checked = showOngoingCallUIWhenAnswered,
                                    modifier = Modifier.settingsSearchHighlight("show_ongoing_call_ui_when_answered", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        showOngoingCallUIWhenAnswered = it
                                        prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, it)
                                        if (it && !unlockedAnsweredNotification && !unlockedAnsweredFullscreen && !unlockedAnsweredFloating) {
                                            unlockedAnsweredNotification = true
                                            unlockedAnsweredFullscreen = true
                                            unlockedAnsweredFloating = true
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_NOTIFICATION, true)
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FULLSCREEN, true)
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FLOATING, true)
                                        }
                                    }
                                )
                                OngoingConditionsPillRow(
                                    visible = showOngoingCallUIWhenAnswered,
                                    activeCount = listOf(
                                        unlockedAnsweredNotification,
                                        unlockedAnsweredFullscreen,
                                        unlockedAnsweredFloating
                                    ).count { it },
                                    onClick = { showUnlockedConditionsDialog = true }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show ongoing call UI screen in lockscreen when the call is answered",
                                    supporting = "Display the full screen in-call screen on lock screen after answering",
                                    leadingIcon = Icons.Outlined.Lock,
                                    iconContainerColor = Color(0xFF3F51B5),
                                    checked = showOngoingCallUIOnLockscreenWhenAnswered,
                                    modifier = Modifier.settingsSearchHighlight("show_ongoing_call_ui_on_lockscreen_when_answered", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        showOngoingCallUIOnLockscreenWhenAnswered = it
                                        prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, it)
                                        if (it && !lockedAnsweredNotification && !lockedAnsweredFullscreen && !lockedAnsweredFloating) {
                                            lockedAnsweredNotification = true
                                            lockedAnsweredFullscreen = true
                                            lockedAnsweredFloating = true
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_NOTIFICATION, true)
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FULLSCREEN, true)
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FLOATING, true)
                                        }
                                    }
                                )
                                OngoingConditionsPillRow(
                                    visible = showOngoingCallUIOnLockscreenWhenAnswered,
                                    activeCount = listOf(
                                        lockedAnsweredNotification,
                                        lockedAnsweredFullscreen,
                                        lockedAnsweredFloating
                                    ).count { it },
                                    onClick = { showLockedConditionsDialog = true }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show Status Bar",
                                    supporting = "Display the system status bar on the ongoing call screen",
                                    leadingIcon = Icons.Outlined.Visibility,
                                    iconContainerColor = Color(0xFF009688),
                                    checked = showOngoingStatusBar,
                                    modifier = Modifier.settingsSearchHighlight("ongoing_show_status_bar", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        showOngoingStatusBar = it
                                        prefs.setBoolean(PreferenceManager.KEY_ONGOING_SHOW_STATUS_BAR, it)
                                    }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show Navigation Bar",
                                    supporting = "Display the system navigation bar on the ongoing call screen",
                                    leadingIcon = Icons.Outlined.Menu,
                                    iconContainerColor = Color(0xFF3F51B5),
                                    checked = showOngoingNavBar,
                                    modifier = Modifier.settingsSearchHighlight("ongoing_show_nav_bar", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        showOngoingNavBar = it
                                        prefs.setBoolean(PreferenceManager.KEY_ONGOING_SHOW_NAV_BAR, it)
                                    }
                                )
                            }
                        }
                    }
                }

                // ── Custom Background & Contact Photo ───────────────
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Appearance & Background"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )
                            RivoExpressiveCard {
                                com.coolappstore.everdialer.by.svhp.view.components.RivoListItem(
                                    headline = "Background And Contact PFP Customisation",
                                    supporting = "Currently: $bgLabel",
                                    leadingIcon = Icons.Outlined.Wallpaper,
                                    iconContainerColor = Color(0xFF9C27B0),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("ongoing_custom_background", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(CustomBackgroundPickerScreenDestination(isIncoming = false, initialTab = 0)) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                com.coolappstore.everdialer.by.svhp.view.components.RivoListItem(
                                    headline = "Contact PFP Customisation",
                                    supporting = "Size, height position, custom avatar & text styling",
                                    leadingIcon = Icons.Outlined.PhotoSizeSelectLarge,
                                    iconContainerColor = Color(0xFF009688),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("ongoing_contact_pfp_customisation", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(CustomBackgroundPickerScreenDestination(isIncoming = false, initialTab = 1)) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show Contact PFP",
                                    supporting = "Display the contact avatar photo on the ongoing call screen",
                                    leadingIcon = Icons.Outlined.AccountCircle,
                                    iconContainerColor = Color(0xFF00BCD4),
                                    checked = showContactPfp,
                                    onCheckedChange = {
                                        showContactPfp = it
                                        prefs.setBoolean(PreferenceManager.KEY_ONGOING_SHOW_CONTACT_PFP, it)
                                    },
                                    modifier = Modifier.settingsSearchHighlight("ongoing_show_contact_pfp", highlightedKey) { highlightedKey = null }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "PFP Shape",
                                    supporting = PfpShapeRegistry.getDisplayLabel(ongoingPfpShape),
                                    leadingIcon = if (ongoingPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                                    iconContainerColor = Color(0xFF9C27B0),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("ongoing_pfp_shape", highlightedKey) { highlightedKey = null },
                                    onClick = {
                                        navigator.navigate(
                                            PfpShapeChooserScreenDestination(
                                                title = "Ongoing Call PFP Shape",
                                                shapePrefKey = PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE,
                                                animatePrefKey = PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE_ANIMATE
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
                                        prefs.setBoolean(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHOW_FOR_NO_PFP, it)
                                    },
                                    modifier = Modifier.settingsSearchHighlight("ongoing_custom_pfp_show_for_no_pfp", highlightedKey) { highlightedKey = null }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show Phone Number",
                                    supporting = "Display the phone number on the ongoing call screen",
                                    leadingIcon = Icons.Outlined.Call,
                                    iconContainerColor = Color(0xFF4CAF50),
                                    checked = showPhoneNumber,
                                    onCheckedChange = {
                                        showPhoneNumber = it
                                        prefs.setBoolean(PreferenceManager.KEY_ONGOING_SHOW_PHONE_NUMBER, it)
                                    },
                                    modifier = Modifier.settingsSearchHighlight("ongoing_show_phone_number", highlightedKey) { highlightedKey = null }
                                )
                            }
                        }
                    }
                }

                // ── Action Buttons ─────────────────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Action Buttons"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )
                            RivoExpressiveCard {
                                RivoListItem(
                                    headline = "Action Buttons",
                                    supporting = "Customize ongoing call button layout, order, sizing, and visibility",
                                    leadingIcon = Icons.Default.Widgets,
                                    iconContainerColor = Color(0xFF673AB7),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("action_buttons", highlightedKey) { highlightedKey = null },
                                    onClick = {
                                        navigator.navigate(ActionButtonsSettingsScreenDestination())
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUnlockedConditionsDialog) {
        OngoingConditionsDialog(
            appRoundness = appRoundness,
            answeredNotification = unlockedAnsweredNotification,
            answeredFullscreen = unlockedAnsweredFullscreen,
            answeredFloating = unlockedAnsweredFloating,
            onToggleNotification = { next ->
                unlockedAnsweredNotification = next
                prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_NOTIFICATION, next)
                if (!next && !unlockedAnsweredFullscreen && !unlockedAnsweredFloating) {
                    showOngoingCallUIWhenAnswered = false
                    prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, false)
                    showUnlockedConditionsDialog = false
                }
            },
            onToggleFullscreen = { next ->
                unlockedAnsweredFullscreen = next
                prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FULLSCREEN, next)
                if (!unlockedAnsweredNotification && !next && !unlockedAnsweredFloating) {
                    showOngoingCallUIWhenAnswered = false
                    prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, false)
                    showUnlockedConditionsDialog = false
                }
            },
            onToggleFloating = { next ->
                unlockedAnsweredFloating = next
                prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_UNLOCKED_ANSWERED_FLOATING, next)
                if (!unlockedAnsweredNotification && !unlockedAnsweredFullscreen && !next) {
                    showOngoingCallUIWhenAnswered = false
                    prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_WHEN_ANSWERED, false)
                    showUnlockedConditionsDialog = false
                }
            },
            onDismiss = { showUnlockedConditionsDialog = false }
        )
    }

    if (showLockedConditionsDialog) {
        OngoingConditionsDialog(
            appRoundness = appRoundness,
            answeredNotification = lockedAnsweredNotification,
            answeredFullscreen = lockedAnsweredFullscreen,
            answeredFloating = lockedAnsweredFloating,
            onToggleNotification = { next ->
                lockedAnsweredNotification = next
                prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_NOTIFICATION, next)
                if (!next && !lockedAnsweredFullscreen && !lockedAnsweredFloating) {
                    showOngoingCallUIOnLockscreenWhenAnswered = false
                    prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, false)
                    showLockedConditionsDialog = false
                }
            },
            onToggleFullscreen = { next ->
                lockedAnsweredFullscreen = next
                prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FULLSCREEN, next)
                if (!lockedAnsweredNotification && !next && !lockedAnsweredFloating) {
                    showOngoingCallUIOnLockscreenWhenAnswered = false
                    prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, false)
                    showLockedConditionsDialog = false
                }
            },
            onToggleFloating = { next ->
                lockedAnsweredFloating = next
                prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_LOCKED_ANSWERED_FLOATING, next)
                if (!lockedAnsweredNotification && !lockedAnsweredFullscreen && !next) {
                    showOngoingCallUIOnLockscreenWhenAnswered = false
                    prefs.setBoolean(PreferenceManager.KEY_SHOW_ONGOING_CALL_UI_ON_LOCKSCREEN_WHEN_ANSWERED, false)
                    showLockedConditionsDialog = false
                }
            },
            onDismiss = { showLockedConditionsDialog = false }
        )
    }
}

@Composable
private fun OngoingConditionsPillRow(
    visible: Boolean,
    activeCount: Int,
    onClick: () -> Unit
) {
    val pillShape = rivoScaledPillShape()
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(tween(200)),
        exit = shrinkVertically(tween(200, easing = FastOutSlowInEasing)) + fadeOut(tween(160))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 70.dp, end = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = pillShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier
                    .clip(pillShape)
                    .clickable(onClick = onClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${com.coolappstore.everdialer.by.svhp.controller.util.tr("Conditions")} ($activeCount/3)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun OngoingConditionsDialog(
    appRoundness: Float,
    answeredNotification: Boolean,
    answeredFullscreen: Boolean,
    answeredFloating: Boolean,
    onToggleNotification: (Boolean) -> Unit,
    onToggleFullscreen: (Boolean) -> Unit,
    onToggleFloating: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf(
        Triple(
            com.coolappstore.everdialer.by.svhp.controller.util.tr("Answered from incoming call notification"),
            answeredNotification,
            onToggleNotification
        ),
        Triple(
            com.coolappstore.everdialer.by.svhp.controller.util.tr("Answered from full screen incoming call UI"),
            answeredFullscreen,
            onToggleFullscreen
        ),
        Triple(
            com.coolappstore.everdialer.by.svhp.controller.util.tr("Answered from the floating popup"),
            answeredFloating,
            onToggleFloating
        )
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Conditions")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { (label, isSelected, onToggle) ->
                    Surface(
                        shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggle(!isSelected) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { onToggle(it) }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done"))
            }
        }
    )
}
