package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialpadCustomisationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatCustomizationScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.io.File

private val BgColorPurple = Color(0xFF9C27B0)
private val BgColorTeal   = Color(0xFF009688)
private val BgColorPink   = Color(0xFFE91E63)
private val BgColorBlue   = Color(0xFF2196F3)
private val BgColorGreen  = Color(0xFF4CAF50)

private fun formatBgTypeLabel(type: String?, defaultLabel: String = "Default"): String = when (type) {
    "wallpaper" -> "Device Wallpaper"
    "picture"   -> "Custom Photo"
    "video"     -> "Custom Video"
    else        -> defaultLabel
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun BackgroundsSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    val incomingBgType = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_INCOMING_BG_TYPE, "none") ?: "none"
    }
    val ongoingBgType = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_ONGOING_BG_TYPE, "none") ?: "none"
    }
    val dialpadBgType = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none") ?: "none"
    }

    var headerBgType by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "none") ?: "none")
    }
    var infoBgType by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CONTACT_INFO_BG_TYPE, "none") ?: "none")
    }

    var showHeaderOptionsPopup by remember { mutableStateOf(false) }
    var headerEditorMediaState by remember { mutableStateOf<Triple<File, Boolean, String>?>(null) }

    var showInfoBgOptionsPopup by remember { mutableStateOf(false) }
    var infoEditorMediaState by remember { mutableStateOf<Triple<File, Boolean, String>?>(null) }

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Backgrounds",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            padding.calculateBottomPadding()
        )
        val scrollState = rememberScrollState()
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(
                    start = 16.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSearchEntryPoint(navigator = navigator)

            // ── Call Screens ─────────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Call Screens"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Incoming Call Background & PFP",
                            supporting = "Currently: ${formatBgTypeLabel(incomingBgType, "None (Default)")}",
                            leadingIcon = Icons.Outlined.PhoneCallback,
                            iconContainerColor = BgColorPurple,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("bg_incoming_call", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(CustomBackgroundPickerScreenDestination(isIncoming = true)) }
                        )
                        CardDivider()
                        RivoListItem(
                            headline = "Ongoing Call Background & PFP",
                            supporting = "Currently: ${formatBgTypeLabel(ongoingBgType, "None (Default)")}",
                            leadingIcon = Icons.Outlined.PhoneInTalk,
                            iconContainerColor = BgColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("bg_ongoing_call", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(CustomBackgroundPickerScreenDestination(isIncoming = false)) }
                        )
                    }
                }
            }

            // ── Contact Info ─────────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 25L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Contact Info"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        val isProLocked = rememberIsProLocked()
                        val isCustomBgOn = infoBgType != "none"
                        val headerBgLabel = if (isCustomBgOn) {
                            "Disabled while Custom Background is active"
                        } else {
                            formatBgTypeLabel(headerBgType, "None (Blurred Photo)")
                        }
                        ProLockedContainer(
                            isLocked = isProLocked,
                            onLockedClick = {
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = proRowShape()
                        ) {
                            RivoListItem(
                                headline = "Custom Header",
                                supporting = if (isCustomBgOn) {
                                    "Disabled (entire page uses Custom Background)"
                                } else {
                                    "Header banner behind PFP: $headerBgLabel"
                                },
                                leadingIcon = Icons.Outlined.Panorama,
                                iconContainerColor = if (isCustomBgOn) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.20f) else BgColorTeal,
                                trailingIcon = if (isCustomBgOn) null else Icons.Default.ChevronRight,
                                modifier = Modifier
                                    .then(if (isCustomBgOn) Modifier.alpha(0.38f) else Modifier)
                                    .settingsSearchHighlight("bg_contact_header", highlightedKey) { highlightedKey = null },
                                onClick = {
                                    if (!isCustomBgOn) {
                                        showHeaderOptionsPopup = true
                                    }
                                }
                            )
                        }
                        CardDivider()
                        RivoListItem(
                            headline = "Custom Background",
                            supporting = "Entire Contact Info page: ${formatBgTypeLabel(infoBgType, "None (Default Theme)")}",
                            leadingIcon = Icons.Outlined.Wallpaper,
                            iconContainerColor = BgColorPink,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("bg_contact_info", highlightedKey) { highlightedKey = null },
                            onClick = { showInfoBgOptionsPopup = true }
                        )
                    }
                }
            }

            // ── Dialpad ──────────────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 45L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Customise Dialpad",
                            supporting = "Dialpad background: ${formatBgTypeLabel(dialpadBgType, "None (Default)")}, button styles & layout",
                            leadingIcon = Icons.Outlined.Dialpad,
                            iconContainerColor = BgColorGreen,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("bg_dialpad_customise", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(DialpadCustomisationScreenDestination) }
                        )
                    }
                }
            }

            // ── SMS / Messages ───────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 65L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Messages"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Chat customisation",
                            supporting = "Chat wallpaper, background color, bubble colors & text animation",
                            leadingIcon = Icons.Outlined.Chat,
                            iconContainerColor = BgColorTeal,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("bg_sms_chat_customisation", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(SmsChatCustomizationScreenDestination()) }
                        )
                    }
                }
            }
        }
        }
    }

    // ── Custom Header Options Popup ──
    if (showHeaderOptionsPopup) {
        CustomBackgroundOptionsPopup(
            target = CustomBackgroundTarget.CONTACT_HEADER,
            currentType = headerBgType,
            dialogTitle = "Choose Custom Header",
            dialogSubtitle = "Personalise the contact header banner behind the PFP",
            noneSubtitle = "Default blurred contact photo",
            onDismiss = { showHeaderOptionsPopup = false },
            onSelectNone = {
                headerBgType = "none"
                prefs.setString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "none")
                prefs.setString(PreferenceManager.KEY_CONTACT_HEADER_BG_PATH, "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default header restored"), Toast.LENGTH_SHORT).show()
                showHeaderOptionsPopup = false
            },
            onSelectWallpaper = {
                headerBgType = "wallpaper"
                prefs.setString(PreferenceManager.KEY_CONTACT_HEADER_BG_TYPE, "wallpaper")
                prefs.setString(PreferenceManager.KEY_CONTACT_HEADER_BG_PATH, "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Current device wallpaper applied"), Toast.LENGTH_SHORT).show()
                showHeaderOptionsPopup = false
            },
            onOpenEditor = { file, isVideo, type ->
                headerEditorMediaState = Triple(file, isVideo, type)
                showHeaderOptionsPopup = false
            }
        )
    }

    // ── Custom Header Editor Dialog ──
    headerEditorMediaState?.let { (file, isVideo, type) ->
        CustomBackgroundEditorDialog(
            target = CustomBackgroundTarget.CONTACT_HEADER,
            mediaFile = file,
            isVideo = isVideo,
            bgType = type,
            prefixOverride = "contact_header",
            initialZoom = prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_ZOOM, 1f),
            initialPanX = prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_PAN_X, 0f),
            initialPanY = prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_PAN_Y, 0f),
            initialDim = prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_DIM, 0f),
            initialBlur = prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_BLUR, 0f),
            initialVideoSpeed = prefs.getFloat(PreferenceManager.KEY_CONTACT_HEADER_BG_VIDEO_SPEED, 1.0f),
            onDismiss = {
                scope.launch(Dispatchers.IO) {
                    BackgroundMediaManager.cleanupFileIfInCache(context, file)
                }
                headerEditorMediaState = null
            },
            onSaveSuccess = {
                headerBgType = type
                headerEditorMediaState = null
                BackgroundMediaManager.autoCleanInBackground(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Custom header saved"), Toast.LENGTH_SHORT).show()
            }
        )
    }

    // ── Custom Page Background Options Popup ──
    if (showInfoBgOptionsPopup) {
        CustomBackgroundOptionsPopup(
            target = CustomBackgroundTarget.CONTACT_INFO,
            currentType = infoBgType,
            dialogTitle = "Choose Contact Info Background",
            dialogSubtitle = "Personalise the entire Contact Info screen",
            noneSubtitle = "Default solid theme",
            onDismiss = { showInfoBgOptionsPopup = false },
            onSelectNone = {
                infoBgType = "none"
                prefs.setString(PreferenceManager.KEY_CONTACT_INFO_BG_TYPE, "none")
                prefs.setString(PreferenceManager.KEY_CONTACT_INFO_BG_PATH, "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default background restored"), Toast.LENGTH_SHORT).show()
                showInfoBgOptionsPopup = false
            },
            onSelectWallpaper = {
                infoBgType = "wallpaper"
                prefs.setString(PreferenceManager.KEY_CONTACT_INFO_BG_TYPE, "wallpaper")
                prefs.setString(PreferenceManager.KEY_CONTACT_INFO_BG_PATH, "")
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Current device wallpaper applied"), Toast.LENGTH_SHORT).show()
                showInfoBgOptionsPopup = false
            },
            onOpenEditor = { file, isVideo, type ->
                infoEditorMediaState = Triple(file, isVideo, type)
                showInfoBgOptionsPopup = false
            }
        )
    }

    // ── Custom Page Background Editor Dialog ──
    infoEditorMediaState?.let { (file, isVideo, type) ->
        CustomBackgroundEditorDialog(
            target = CustomBackgroundTarget.CONTACT_INFO,
            mediaFile = file,
            isVideo = isVideo,
            bgType = type,
            prefixOverride = "contact_info",
            initialZoom = prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_ZOOM, 1f),
            initialPanX = prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_PAN_X, 0f),
            initialPanY = prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_PAN_Y, 0f),
            initialDim = prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_DIM, 0f),
            initialBlur = prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_BLUR, 0f),
            initialVideoSpeed = prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_BG_VIDEO_SPEED, 1.0f),
            onDismiss = {
                scope.launch(Dispatchers.IO) {
                    BackgroundMediaManager.cleanupFileIfInCache(context, file)
                }
                infoEditorMediaState = null
            },
            onSaveSuccess = {
                infoBgType = type
                infoEditorMediaState = null
                BackgroundMediaManager.autoCleanInBackground(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Contact Info background saved"), Toast.LENGTH_SHORT).show()
            }
        )
    }
}
