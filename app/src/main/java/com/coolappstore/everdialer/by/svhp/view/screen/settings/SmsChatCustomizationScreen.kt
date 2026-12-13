package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager
import com.coolappstore.everdialer.by.svhp.controller.util.ChatBackgroundSpec
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsChatCustomizationManager
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.screen.ModernSpeechBubbleShape
import com.coolappstore.everdialer.by.svhp.view.screen.WindowsPhoneBubbleShape
import com.coolappstore.everdialer.by.svhp.view.theme.AppFontHelper
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.CustomEmojiScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomFontScreenDestination
import com.ramcosta.composedestinations.generated.destinations.TextAnimationScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.io.File
import kotlin.math.roundToInt

private val ColorTeal   = Color(0xFF009688)
private val ColorPurple = Color(0xFF9C27B0)
private val ColorIndigo = Color(0xFF5C6BC0)
private val ColorBlue   = Color(0xFF2196F3)
private val ColorCyan   = Color(0xFF00BCD4)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsChatCustomizationScreen(
    navigator: DestinationsNavigator,
    initialAddress: String = "",
    initialContactName: String = "",
    highlightKey: String? = null
) {
    val address = initialAddress
    val contactName = initialContactName.ifBlank { null }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember(highlightKey) { mutableStateOf(highlightKey) }

    val isChatSpecific = address.isNotBlank()
    var applyGlobally by remember { mutableStateOf(!isChatSpecific) }
    val effectiveAddress = if (applyGlobally) "" else address
    val effectiveBgPrefix = SmsChatCustomizationManager.bgPrefix(effectiveAddress)

    var bgSpec by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getBackgroundSpecForScope(prefs, effectiveAddress))
    }
    var bgColorInt by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getBackgroundColor(prefs, effectiveAddress))
    }
    var autoColorBg by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isAutoContactColorBg(prefs, effectiveAddress))
    }
    var outgoingColorInt by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getOutgoingBubbleColor(prefs, effectiveAddress))
    }
    var autoColorOutgoing by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isAutoContactColorOutgoing(prefs, effectiveAddress))
    }
    var incomingColorInt by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getIncomingBubbleColor(prefs, effectiveAddress))
    }
    var autoColorIncoming by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isAutoContactColorIncoming(prefs, effectiveAddress))
    }
    var textSizeSp by remember(settingsVer, effectiveAddress) {
        mutableFloatStateOf(SmsChatCustomizationManager.getTextSize(prefs, effectiveAddress))
    }
    var containerStyle by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getContainerStyle(prefs, effectiveAddress))
    }

    var showBgOptionsPopup by remember { mutableStateOf(false) }
    var bgEditorMediaState by remember { mutableStateOf<Triple<File, Boolean, String>?>(null) }
    var showBgColorPicker by remember { mutableStateOf(false) }
    var showBubbleColorPicker by remember { mutableStateOf(false) }
    var showContainerStylePopup by remember { mutableStateOf(false) }
    var bubbleTab by remember { mutableIntStateOf(0) } // 0 = Outgoing, 1 = Incoming

    val textAnimEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_TEXT_ANIM_ENABLED, false)
    }
    var showSimInChat by remember(settingsVer) {
        mutableStateOf(prefs.isShowSimInChat(context))
    }
    var showAdditionalButton by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true))
    }
    var replaceVoiceWithEmoji by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SMS_REPLACE_VOICE_WITH_EMOJI, false))
    }
    var showAttachButton by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_ATTACH_BUTTON, true))
    }
    var customEmojiPackName by remember(settingsVer) {
        mutableStateOf(CustomEmojiPackManager.getActivePackName(prefs))
    }
    val customEmojiFontFamily = remember(settingsVer) {
        CustomEmojiPackManager.getCustomEmojiFontFamily(prefs)
    }
    val customEmojiImageMap = remember(settingsVer) {
        CustomEmojiPackManager.getImageEmojiMap(prefs)
    }
    var showEmojiPickerPreview by remember { mutableStateOf(false) }

    val smsAvatarConfig = rememberAvatarDisplayConfig(
        prefs,
        settingsVer,
        PreferenceManager.KEY_SMS_PFP_SHAPE,
        PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
    )
    val autoColor = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
    }
    val appCornerRadius = remember(settingsVer) {
        prefs.getFloat(PreferenceManager.KEY_CORNER_RADIUS, 28f)
    }

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = {
                    Column {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Chat customisation"),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = rivoHeadingColor(),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isChatSpecific && !applyGlobally) (contactName ?: address) else com.coolappstore.everdialer.by.svhp.controller.util.tr("All chats (Global)"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                onBackClick = { navigator.navigateUp() },
                endActions = {
                    IconButton(
                        onClick = {
                            SmsChatCustomizationManager.resetChatCustomization(prefs, effectiveAddress)
                            BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                            bgSpec = ChatBackgroundSpec()
                            bgColorInt = null
                            autoColorBg = false
                            outgoingColorInt = null
                            autoColorOutgoing = false
                            incomingColorInt = null
                            autoColorIncoming = false
                            textSizeSp = PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE
                            containerStyle = SmsChatCustomizationManager.CONTAINER_STYLE_DEFAULT
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Customisation reset to default"), Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Icon(
                            Icons.Outlined.RestartAlt,
                            contentDescription = "Reset all",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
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

                // Scope Switcher (only shown when entered from a specific chat)
                if (isChatSpecific) {
                    item {
                        RivoAnimatedSection(delayMs = 0L) {
                            RivoPillSegmentedTabs(
                                tabs = listOf(
                                    "This chat only" to Icons.Outlined.Person,
                                    "All chats (Global)" to Icons.Outlined.Forum
                                ),
                                selectedIndex = if (applyGlobally) 1 else 0,
                                onSelect = { idx ->
                                    performAppHaptic(
                                        context,
                                        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                    )
                                    applyGlobally = idx == 1
                                }
                            )
                        }
                    }
                }

                // ── Live Chat Preview ────────────────────────────────────────────
                item {
                    val isDarkSurface = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
                    val previewContactKey = if (isChatSpecific) (contactName ?: address) else "Alex Rivera"
                    val previewAddressKey = if (isChatSpecific) address else ""
                    val effectivePreviewBgColor = remember(bgSpec, bgColorInt, autoColorBg, previewContactKey, previewAddressKey, isDarkSurface) {
                        when {
                            bgSpec.hasCustomBackground -> bgColorInt
                            bgColorInt != null -> bgColorInt
                            autoColorBg -> SmsChatCustomizationManager.resolveContactAutoBackgroundColorInt(previewContactKey, previewAddressKey, isDarkSurface)
                            else -> null
                        }
                    }
                    val effectivePreviewOutgoingColor = remember(outgoingColorInt, autoColorOutgoing, previewContactKey, previewAddressKey, isDarkSurface) {
                        outgoingColorInt ?: if (autoColorOutgoing) {
                            SmsChatCustomizationManager.resolveContactAutoOutgoingColorInt(previewContactKey, previewAddressKey, isDarkSurface)
                        } else null
                    }
                    val effectivePreviewIncomingColor = remember(incomingColorInt, autoColorIncoming, previewContactKey, previewAddressKey, isDarkSurface) {
                        incomingColorInt ?: if (autoColorIncoming) {
                            SmsChatCustomizationManager.resolveContactAutoIncomingColorInt(previewContactKey, previewAddressKey, isDarkSurface)
                        } else null
                    }
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Live Preview")
                            LiveChatPreviewCard(
                                bgSpec = bgSpec,
                                bgColorInt = effectivePreviewBgColor,
                                outgoingColorInt = effectivePreviewOutgoingColor,
                                incomingColorInt = effectivePreviewIncomingColor,
                                containerStyle = containerStyle,
                                textSizeSp = textSizeSp,
                                contactName = if (isChatSpecific) (contactName ?: address) else "Alex Rivera",
                                appCornerRadius = appCornerRadius,
                                smsAvatarConfig = smsAvatarConfig,
                                autoColorAvatars = autoColor,
                                showAdditionalButton = showAdditionalButton,
                                replaceVoiceWithEmoji = replaceVoiceWithEmoji,
                                onEmojiPreviewClick = { showEmojiPickerPreview = true },
                                customEmojiFontFamily = customEmojiFontFamily,
                                customEmojiImageMap = customEmojiImageMap
                            )
                        }
                    }
                }

                // ── Section 1: Custom Background & Solid Color ──────────────────
                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        Column {
                            RivoSectionHeader("Custom Background")
                            RivoExpressiveCard {
                                val bgLabel = when (bgSpec.type) {
                                    "wallpaper" -> "Device Wallpaper"
                                    "picture" -> "Custom Picture"
                                    "video" -> "Custom Video"
                                    "legacy" -> "Custom Wallpaper"
                                    else -> "None (Default)"
                                }

                                RivoListItem(
                                    headline = "Chat Background",
                                    supporting = "Currently: $bgLabel",
                                    leadingIcon = Icons.Outlined.Wallpaper,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { showBgOptionsPopup = true }
                                )

                                if (bgSpec.hasCustomBackground) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (bgSpec.type != "wallpaper" && bgSpec.type != "legacy") {
                                            OutlinedButton(
                                                onClick = {
                                                    bgSpec.file?.let { file ->
                                                        bgEditorMediaState = Triple(file, bgSpec.type == "video", bgSpec.type)
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Tune,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit / Adjust"))
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                SmsChatCustomizationManager.clearBackgroundSpec(context, prefs, effectiveAddress)
                                                bgSpec = ChatBackgroundSpec()
                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default background restored"), Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                                            ),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.DeleteOutline,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Remove"))
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Solid background color"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    val bgPresets = remember {
                                        listOf(
                                            0xFF121212.toInt(),
                                            0xFF1A1C1E.toInt(),
                                            0xFF1E1E2E.toInt(),
                                            0xFF0F172A.toInt(),
                                            0xFF162521.toInt(),
                                            0xFF2A1B29.toInt(),
                                            0xFFF8FAFC.toInt(),
                                            0xFFF1F5F9.toInt(),
                                            0xFFECEFF1.toInt(),
                                            0xFFF5EBE1.toInt()
                                        )
                                    }

                                    MaterialYouColorPaletteRow(
                                        presets = bgPresets,
                                        selectedColorInt = if (!bgSpec.hasCustomBackground && !autoColorBg) bgColorInt else null,
                                        isPresetActive = !bgSpec.hasCustomBackground && !autoColorBg && bgColorInt != null && bgColorInt in bgPresets,
                                        isCustomSelected = !bgSpec.hasCustomBackground && !autoColorBg && bgColorInt != null && bgColorInt !in bgPresets,
                                        showDefaultOption = true,
                                        isDefaultSelected = !bgSpec.hasCustomBackground && bgColorInt == null && !autoColorBg,
                                        onDefaultSelected = {
                                            SmsChatCustomizationManager.clearBackgroundSpec(context, prefs, effectiveAddress)
                                            SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, null)
                                            SmsChatCustomizationManager.setAutoContactColorBg(prefs, effectiveAddress, false)
                                            bgSpec = ChatBackgroundSpec()
                                            bgColorInt = null
                                            autoColorBg = false
                                        },
                                        onPresetSelected = { cInt ->
                                            SmsChatCustomizationManager.clearBackgroundSpec(context, prefs, effectiveAddress)
                                            SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, cInt)
                                            SmsChatCustomizationManager.setAutoContactColorBg(prefs, effectiveAddress, false)
                                            bgSpec = ChatBackgroundSpec()
                                            bgColorInt = cInt
                                            autoColorBg = false
                                        },
                                        onPickerClick = { showBgColorPicker = true }
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                                RivoSwitchListItem(
                                    headline = "Use automatic contact color",
                                    supporting = "Tint chat background automatically from contact color",
                                    leadingIcon = Icons.Outlined.ColorLens,
                                    iconContainerColor = ColorTeal,
                                    checked = autoColorBg,
                                    modifier = Modifier.settingsSearchHighlight("sms_auto_contact_color_bg", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = { enabled ->
                                        autoColorBg = enabled
                                        SmsChatCustomizationManager.setAutoContactColorBg(prefs, effectiveAddress, enabled)
                                        if (enabled) {
                                            SmsChatCustomizationManager.clearBackgroundSpec(context, prefs, effectiveAddress)
                                            SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, null)
                                            bgSpec = ChatBackgroundSpec()
                                            bgColorInt = null
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // ── Section 2: Message Container ────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 60L) {
                        Column {
                            RivoSectionHeader("Message Container")
                            RivoExpressiveCard {
                                val styleLabel = if (containerStyle == SmsChatCustomizationManager.CONTAINER_STYLE_BUBBLE) {
                                    "Bubble"
                                } else {
                                    "Default"
                                }
                                RivoListItem(
                                    headline = "Message container style",
                                    supporting = "Currently: $styleLabel",
                                    leadingIcon = Icons.Outlined.ChatBubbleOutline,
                                    iconContainerColor = ColorBlue,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { showContainerStylePopup = true }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    RivoPillSegmentedTabs(
                                        tabs = listOf(
                                            "Outgoing" to Icons.Outlined.ArrowOutward,
                                            "Incoming" to Icons.Outlined.CallReceived
                                        ),
                                        selectedIndex = bubbleTab,
                                        onSelect = { idx ->
                                            performAppHaptic(
                                                context,
                                                prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                                prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                            )
                                            bubbleTab = idx
                                        }
                                    )

                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (bubbleTab == 0) "Outgoing bubble color" else "Incoming bubble color"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    val bubblePresets = remember(bubbleTab) {
                                        if (bubbleTab == 0) {
                                            listOf(
                                                0xFF1976D2.toInt(), 0xFF0288D1.toInt(), 0xFF00897B.toInt(),
                                                0xFF388E3C.toInt(), 0xFF673AB7.toInt(), 0xFFE91E63.toInt(),
                                                0xFFD32F2F.toInt(), 0xFFFF6F00.toInt(), 0xFF455A64.toInt()
                                            )
                                        } else {
                                            listOf(
                                                0xFF2C2C2E.toInt(), 0xFF3A3A3C.toInt(), 0xFF263238.toInt(),
                                                0xFF374151.toInt(), 0xFFE2E8F0.toInt(), 0xFFECEFF1.toInt(),
                                                0xFFF1F3F5.toInt(), 0xFFE5E7EB.toInt(), 0xFFEDE7F6.toInt()
                                            )
                                        }
                                    }

                                    val activeAutoBubble = if (bubbleTab == 0) autoColorOutgoing else autoColorIncoming
                                    val activeBubbleColor = if (activeAutoBubble) null else if (bubbleTab == 0) outgoingColorInt else incomingColorInt
                                    MaterialYouColorPaletteRow(
                                        presets = bubblePresets,
                                        selectedColorInt = activeBubbleColor,
                                        isPresetActive = !activeAutoBubble && activeBubbleColor != null && activeBubbleColor in bubblePresets,
                                        isCustomSelected = !activeAutoBubble && activeBubbleColor != null && activeBubbleColor !in bubblePresets,
                                        showDefaultOption = true,
                                        isDefaultSelected = !activeAutoBubble && activeBubbleColor == null,
                                        onDefaultSelected = {
                                            if (bubbleTab == 0) {
                                                outgoingColorInt = null
                                                autoColorOutgoing = false
                                                SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, null)
                                                SmsChatCustomizationManager.setAutoContactColorOutgoing(prefs, effectiveAddress, false)
                                            } else {
                                                incomingColorInt = null
                                                autoColorIncoming = false
                                                SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, null)
                                                SmsChatCustomizationManager.setAutoContactColorIncoming(prefs, effectiveAddress, false)
                                            }
                                        },
                                        onPresetSelected = { cInt ->
                                            if (bubbleTab == 0) {
                                                outgoingColorInt = cInt
                                                autoColorOutgoing = false
                                                SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, cInt)
                                                SmsChatCustomizationManager.setAutoContactColorOutgoing(prefs, effectiveAddress, false)
                                            } else {
                                                incomingColorInt = cInt
                                                autoColorIncoming = false
                                                SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, cInt)
                                                SmsChatCustomizationManager.setAutoContactColorIncoming(prefs, effectiveAddress, false)
                                            }
                                        },
                                        onPickerClick = { showBubbleColorPicker = true }
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                                RivoSwitchListItem(
                                    headline = "Use automatic contact color",
                                    supporting = if (bubbleTab == 0) "Use contact color for outgoing messages" else "Use contact color for incoming messages",
                                    leadingIcon = Icons.Outlined.ColorLens,
                                    iconContainerColor = if (bubbleTab == 0) ColorBlue else ColorPurple,
                                    checked = if (bubbleTab == 0) autoColorOutgoing else autoColorIncoming,
                                    modifier = Modifier.settingsSearchHighlight(
                                        if (bubbleTab == 0) "sms_auto_contact_color_outgoing" else "sms_auto_contact_color_incoming",
                                        highlightedKey
                                    ) { highlightedKey = null },
                                    onCheckedChange = { enabled ->
                                        if (bubbleTab == 0) {
                                            autoColorOutgoing = enabled
                                            SmsChatCustomizationManager.setAutoContactColorOutgoing(prefs, effectiveAddress, enabled)
                                            if (enabled) {
                                                outgoingColorInt = null
                                                SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, null)
                                            }
                                        } else {
                                            autoColorIncoming = enabled
                                            SmsChatCustomizationManager.setAutoContactColorIncoming(prefs, effectiveAddress, enabled)
                                            if (enabled) {
                                                incomingColorInt = null
                                                SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, null)
                                            }
                                        }
                                    }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show SIM in Chat",
                                    supporting = "Show SIM 1 or SIM 2 icon beside message time",
                                    leadingIcon = Icons.Outlined.SimCard,
                                    iconContainerColor = ColorIndigo,
                                    checked = showSimInChat,
                                    modifier = Modifier.settingsSearchHighlight("sms_show_sim_in_chat", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = { enabled ->
                                        showSimInChat = enabled
                                        prefs.setShowSimInChat(enabled)
                                    }
                                )
                            }
                        }
                    }
                }

                // ── Section 3: Message Text Size ────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 80L) {
                        Column {
                            RivoSectionHeader("Message Text Size")
                            RivoExpressiveCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            RivoIconBox(
                                                icon = Icons.Outlined.FormatSize,
                                                iconContainerColor = ColorPurple
                                            )
                                            Column {
                                                Text(
                                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Text Size"),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Adjust font size inside chat bubbles"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${textSizeSp.roundToInt()} sp",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    textSizeSp = PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE
                                                    SmsChatCustomizationManager.setTextSize(prefs, effectiveAddress, null)
                                                }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    RivoSlider(
                                        value = textSizeSp,
                                        onValueChange = {
                                            textSizeSp = it
                                            SmsChatCustomizationManager.setTextSize(prefs, effectiveAddress, it)
                                        },
                                        valueRange = 12f..26f,
                                        steps = 13,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("12 sp (Small)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("16 sp (Default)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("26 sp (Large)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Section 4: Fonts & Text Animation ─────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 100L) {
                        Column {
                            RivoSectionHeader("Fonts & Text Animation")
                            RivoExpressiveCard {
                                Column {
                                    val currentFontName = remember(settingsVer) {
                                        AppFontHelper.getFontDisplayName(prefs.getString(PreferenceManager.KEY_CUSTOM_FONT_PATH, null))
                                    }
                                    RivoListItem(
                                        headline = "Fonts",
                                        supporting = currentFontName,
                                        leadingIcon = Icons.Outlined.TextFormat,
                                        iconContainerColor = ColorPurple,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { navigator.navigate(CustomFontScreenDestination()) }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )
                                    RivoListItem(
                                        headline = "Text animation",
                                        supporting = if (textAnimEnabled) {
                                            "Active · Typing, deletion particles & cursor effects"
                                        } else {
                                            "Off · Tap to enable typing & cursor effects"
                                        },
                                        leadingIcon = Icons.Outlined.TextFields,
                                        iconContainerColor = Color(0xFFE91E63),
                                        trailingIcon = Icons.Default.ChevronRight,
                                        onClick = { navigator.navigate(TextAnimationScreenDestination()) }
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Section 5: Composer ───────────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 120L) {
                        Column {
                            RivoSectionHeader("Composer")
                            RivoExpressiveCard {
                                Column {
                                    RivoSwitchListItem(
                                        headline = "Show Additional Button",
                                        supporting = "Display voice or emoji button beside the message composer",
                                        leadingIcon = Icons.Outlined.Mic,
                                        iconContainerColor = Color(0xFFFF9800),
                                        checked = showAdditionalButton,
                                        modifier = Modifier.settingsSearchHighlight("sms_show_stt", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = { enabled ->
                                            showAdditionalButton = enabled
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_STT, enabled)
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )

                                    RivoSwitchListItem(
                                        headline = "Show add attachment button",
                                        supporting = "Show the + button in the chat text box for media, files, and voice messages",
                                        leadingIcon = Icons.Outlined.AddCircleOutline,
                                        iconContainerColor = ColorBlue,
                                        checked = showAttachButton,
                                        modifier = Modifier.settingsSearchHighlight("sms_show_attach_button", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = { enabled ->
                                            showAttachButton = enabled
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_SHOW_ATTACH_BUTTON, enabled)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Section 6: Emoji ──────────────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 140L) {
                        Column {
                            RivoSectionHeader("Emoji")
                            RivoExpressiveCard {
                                Column {
                                    RivoSwitchListItem(
                                        headline = "Replace voice button with emoji picker",
                                        supporting = "Replace the microphone button in chat with a smooth emoji picker",
                                        leadingIcon = Icons.Outlined.EmojiEmotions,
                                        iconContainerColor = ColorIndigo,
                                        checked = replaceVoiceWithEmoji,
                                        modifier = Modifier.settingsSearchHighlight("sms_replace_voice_with_emoji", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = { enabled ->
                                            replaceVoiceWithEmoji = enabled
                                            prefs.setBoolean(PreferenceManager.KEY_SMS_REPLACE_VOICE_WITH_EMOJI, enabled)
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                    )

                                    RivoListItem(
                                        headline = "Use custom emoji pack",
                                        supporting = if (customEmojiPackName != null) {
                                            "Currently: $customEmojiPackName"
                                        } else {
                                            "Pick an emoji font (.ttf, .otf) or pack (.zip, .json, .txt)"
                                        },
                                        leadingIcon = Icons.Outlined.FolderOpen,
                                        iconContainerColor = ColorTeal,
                                        trailingIcon = Icons.Default.ChevronRight,
                                        modifier = Modifier.settingsSearchHighlight("sms_custom_emoji_pack", highlightedKey) { highlightedKey = null },
                                        onClick = {
                                            navigator.navigate(CustomEmojiScreenDestination())
                                        }
                                    )

                                    if (customEmojiPackName != null) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Button(
                                                onClick = {
                                                    CustomEmojiPackManager.clearCustomEmojiPack(context, prefs)
                                                    customEmojiPackName = null
                                                    Toast.makeText(
                                                        context,
                                                        com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Custom emoji pack removed"),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                                ),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.DeleteOutline,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Remove"))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

    if (showBgOptionsPopup) {
        CustomBackgroundOptionsPopup(
            target = CustomBackgroundTarget.SMS_CHAT,
            currentType = bgSpec.type,
            dialogTitle = "Choose Chat Background",
            dialogSubtitle = "Personalise chat background with wallpaper, photo, or video",
            noneSubtitle = "Default solid chat theme",
            onDismiss = { showBgOptionsPopup = false },
            onSelectNone = {
                SmsChatCustomizationManager.clearBackgroundSpec(context, prefs, effectiveAddress)
                bgSpec = ChatBackgroundSpec()
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default background applied"), Toast.LENGTH_SHORT).show()
                showBgOptionsPopup = false
            },
            onSelectWallpaper = {
                SmsChatCustomizationManager.setWallpaperBackground(context, prefs, effectiveAddress)
                SmsChatCustomizationManager.setAutoContactColorBg(prefs, effectiveAddress, false)
                bgColorInt = null
                autoColorBg = false
                bgSpec = SmsChatCustomizationManager.getBackgroundSpecForScope(prefs, effectiveAddress)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Current device wallpaper applied"), Toast.LENGTH_SHORT).show()
                showBgOptionsPopup = false
            },
            onOpenEditor = { file, isVideo, type ->
                bgEditorMediaState = Triple(file, isVideo, type)
                showBgOptionsPopup = false
            }
        )
    }

    bgEditorMediaState?.let { (file, isVideo, type) ->
        CustomBackgroundEditorDialog(
            target = CustomBackgroundTarget.SMS_CHAT,
            mediaFile = file,
            isVideo = isVideo,
            bgType = type,
            prefixOverride = effectiveBgPrefix,
            initialZoom = bgSpec.zoom,
            initialPanX = bgSpec.panX,
            initialPanY = bgSpec.panY,
            initialDim = bgSpec.dim,
            initialBlur = bgSpec.blur,
            initialVideoSpeed = bgSpec.videoSpeed,
            onDismiss = {
                scope.launch(Dispatchers.IO) {
                    BackgroundMediaManager.cleanupFileIfInCache(context, file)
                }
                bgEditorMediaState = null
            },
            onSaveSuccess = {
                SmsChatCustomizationManager.setWallpaperUri(prefs, effectiveAddress, null)
                SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, null)
                SmsChatCustomizationManager.setAutoContactColorBg(prefs, effectiveAddress, false)
                bgColorInt = null
                autoColorBg = false
                bgSpec = SmsChatCustomizationManager.getBackgroundSpecForScope(prefs, effectiveAddress)
                bgEditorMediaState = null
                BackgroundMediaManager.autoCleanInBackground(context, prefs)
            }
        )
    }

    if (showBgColorPicker) {
        FloatingColorPickerDialog(
            title = "Background Color",
            initialColor = bgColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surface,
            onDismiss = { showBgColorPicker = false },
            onColorSelected = { selColor ->
                val argb = selColor.toArgb()
                SmsChatCustomizationManager.clearBackgroundSpec(context, prefs, effectiveAddress)
                SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, argb)
                SmsChatCustomizationManager.setAutoContactColorBg(prefs, effectiveAddress, false)
                bgSpec = ChatBackgroundSpec()
                bgColorInt = argb
                autoColorBg = false
                showBgColorPicker = false
            }
        )
    }

    if (showBubbleColorPicker) {
        val currentBubbleColor = if (bubbleTab == 0) {
            outgoingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer
        } else {
            incomingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant
        }
        FloatingColorPickerDialog(
            title = if (bubbleTab == 0) "Outgoing Bubble Color" else "Incoming Bubble Color",
            initialColor = currentBubbleColor,
            onDismiss = { showBubbleColorPicker = false },
            onColorSelected = { selColor ->
                val argb = selColor.toArgb()
                if (bubbleTab == 0) {
                    outgoingColorInt = argb
                    autoColorOutgoing = false
                    SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, argb)
                    SmsChatCustomizationManager.setAutoContactColorOutgoing(prefs, effectiveAddress, false)
                } else {
                    incomingColorInt = argb
                    autoColorIncoming = false
                    SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, argb)
                    SmsChatCustomizationManager.setAutoContactColorIncoming(prefs, effectiveAddress, false)
                }
                showBubbleColorPicker = false
            }
        )
    }

    if (showContainerStylePopup) {
        ContainerStylePickerDialog(
            currentStyle = containerStyle,
            outgoingColor = outgoingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer,
            incomingColor = incomingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant,
            appCornerRadius = appCornerRadius,
            onSelect = { selected ->
                performAppHaptic(
                    context,
                    prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                    prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                )
                containerStyle = selected
                SmsChatCustomizationManager.setContainerStyle(prefs, effectiveAddress, selected)
                showContainerStylePopup = false
            },
            onDismiss = { showContainerStylePopup = false }
        )
    }

    if (showEmojiPickerPreview) {
        ModalBottomSheet(
            onDismissRequest = { showEmojiPickerPreview = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            dragHandle = { BottomSheetDefaults.DragHandle() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .padding(bottom = 16.dp)
            ) {
                SmsEmojiPicker(
                    prefs = prefs,
                    settingsVer = settingsVer,
                    onEmojiSelected = { selected ->
                        Toast.makeText(context, selected, Toast.LENGTH_SHORT).show()
                    },
                    onBackspace = {}
                )
            }
        }
    }
}

@Composable
private fun RivoPillSegmentedTabs(
    tabs: List<Pair<String, ImageVector>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(percent = 50))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, (label, icon) ->
            val isSelected = selectedIndex == index
            val bgAnim by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "chatCustomTabBg_$index"
            )
            val fgAnim by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "chatCustomTabFg_$index"
            )
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = bgAnim,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(percent = 50))
                    .clickable { onSelect(index) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = fgAnim, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = fgAnim,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveChatPreviewCard(
    bgSpec: ChatBackgroundSpec,
    bgColorInt: Int?,
    outgoingColorInt: Int?,
    incomingColorInt: Int?,
    containerStyle: String = SmsChatCustomizationManager.CONTAINER_STYLE_DEFAULT,
    textSizeSp: Float,
    contactName: String,
    appCornerRadius: Float,
    smsAvatarConfig: AvatarDisplayConfig,
    autoColorAvatars: Boolean,
    showAdditionalButton: Boolean = true,
    replaceVoiceWithEmoji: Boolean = false,
    onEmojiPreviewClick: () -> Unit = {},
    customEmojiFontFamily: FontFamily? = null,
    customEmojiImageMap: Map<String, File> = emptyMap()
) {
    val context = LocalContext.current
    val emojiInlineContent = remember(customEmojiImageMap) {
        CustomEmojiPackManager.buildEmojiInlineContent(customEmojiImageMap)
    }
    val cardRadius = LocalCardCornerRadius.current
    val previewShape = RoundedCornerShape(cardRadius)

    val isModernBubble = containerStyle == SmsChatCustomizationManager.CONTAINER_STYLE_BUBBLE
    val bubbleCornerRadius = remember(appCornerRadius, isModernBubble) {
        if (appCornerRadius <= 2f) 0.dp
        else if (isModernBubble) (appCornerRadius * (18f / 28f)).coerceAtLeast(14f).dp
        else (appCornerRadius * (14f / 28f)).dp
    }
    val inBubbleShape = remember(bubbleCornerRadius, isModernBubble) {
        if (isModernBubble) {
            ModernSpeechBubbleShape(isOutgoing = false, cornerRadius = bubbleCornerRadius)
        } else {
            WindowsPhoneBubbleShape(isOutgoing = false, cornerRadius = bubbleCornerRadius)
        }
    }
    val outBubbleShape = remember(bubbleCornerRadius, isModernBubble) {
        if (isModernBubble) {
            ModernSpeechBubbleShape(isOutgoing = true, cornerRadius = bubbleCornerRadius)
        } else {
            WindowsPhoneBubbleShape(isOutgoing = true, cornerRadius = bubbleCornerRadius)
        }
    }

    val rawInColor = incomingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant
    val rawOutColor = outgoingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer

    val inTextColor = remember(incomingColorInt, rawInColor) {
        if (incomingColorInt != null) {
            val lum = 0.299f * rawInColor.red + 0.587f * rawInColor.green + 0.114f * rawInColor.blue
            if (lum > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
        } else null
    } ?: MaterialTheme.colorScheme.onSurfaceVariant

    val outTextColor = remember(outgoingColorInt, rawOutColor) {
        if (outgoingColorInt != null) {
            val lum = 0.299f * rawOutColor.red + 0.587f * rawOutColor.green + 0.114f * rawOutColor.blue
            if (lum > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
        } else null
    } ?: MaterialTheme.colorScheme.onPrimaryContainer

    val pillColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        shape = previewShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
            .clip(previewShape),
        color = bgColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (!bgSpec.hasCustomBackground) {
                            Modifier.background(bgColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerLow)
                        } else {
                            Modifier
                        }
                    )
            ) {
                when (bgSpec.type) {
                    "wallpaper" -> {
                        val wallpaperDrawable = remember {
                            try {
                                android.app.WallpaperManager.getInstance(context).drawable
                            } catch (_: Throwable) { null }
                        }
                        if (wallpaperDrawable != null) {
                            AsyncImage(
                                model = wallpaperDrawable,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.38f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Wallpaper,
                                    contentDescription = null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                    "picture", "video" -> {
                        DialpadBackgroundLayer(
                            bgType = bgSpec.type,
                            bgFile = bgSpec.file,
                            bgZoom = bgSpec.zoom,
                            bgPanX = bgSpec.panX,
                            bgPanY = bgSpec.panY,
                            bgDim = bgSpec.dim,
                            bgBlur = bgSpec.blur,
                            bgVideoSpeed = bgSpec.videoSpeed
                        )
                    }
                    "legacy" -> {
                        bgSpec.legacyUri?.let { uriStr ->
                            AsyncImage(
                                model = Uri.parse(uriStr),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp)
                    .padding(top = 64.dp, bottom = 62.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Incoming Bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = inBubbleShape,
                            color = rawInColor,
                            modifier = Modifier.widthIn(max = 240.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    start = if (isModernBubble) 18.dp else 12.dp,
                                    end = 12.dp,
                                    top = if (isModernBubble) 9.dp else 20.dp,
                                    bottom = if (isModernBubble) 11.dp else 8.dp
                                )
                            ) {
                                val inSampleText = com.coolappstore.everdialer.by.svhp.controller.util.tr("Hey! How does this look?")
                                val inSampleAnnotated = remember(inSampleText, customEmojiFontFamily, customEmojiImageMap) {
                                    buildAnnotatedString {
                                        CustomEmojiPackManager.appendTextWithCustomEmojis(this, inSampleText, customEmojiFontFamily, customEmojiImageMap)
                                    }
                                }
                                Text(
                                    text = inSampleAnnotated,
                                    inlineContent = emojiInlineContent,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = textSizeSp.coerceAtMost(21f).sp
                                    ),
                                    color = inTextColor
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("10:30 AM"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = inTextColor.copy(alpha = 0.68f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }

                    // Outgoing Bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = outBubbleShape,
                            color = rawOutColor,
                            modifier = Modifier.widthIn(max = 240.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    end = if (isModernBubble) 18.dp else 12.dp,
                                    top = if (isModernBubble) 9.dp else 8.dp,
                                    bottom = if (isModernBubble) 11.dp else 20.dp
                                )
                            ) {
                                val outSampleText = com.coolappstore.everdialer.by.svhp.controller.util.tr("Clean, crisp & matches Ever Dialer!")
                                val outSampleAnnotated = remember(outSampleText, customEmojiFontFamily, customEmojiImageMap) {
                                    buildAnnotatedString {
                                        CustomEmojiPackManager.appendTextWithCustomEmojis(this, outSampleText, customEmojiFontFamily, customEmojiImageMap)
                                    }
                                }
                                Text(
                                    text = outSampleAnnotated,
                                    inlineContent = emojiInlineContent,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = textSizeSp.coerceAtMost(21f).sp
                                    ),
                                    color = outTextColor
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("10:31 AM"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = outTextColor.copy(alpha = 0.68f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }

            // Mini Floating Top Bar (matches Ever Dialer SmsChatScreen pill header)
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = pillColor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompositionLocalProvider(LocalAvatarDisplayConfig provides smsAvatarConfig) {
                            RivoAvatar(
                                name = contactName,
                                autoColorAvatars = autoColorAvatars,
                                obeySolidIcons = false,
                                size = 28.dp
                            )
                        }
                        Text(
                            text = contactName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                }
            }

            // Mini Floating Bottom Composer (matches Ever Dialer SmsChatScreen)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showAdditionalButton) {
                    Surface(
                        shape = CircleShape,
                        color = pillColor,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable { if (replaceVoiceWithEmoji) onEmojiPreviewClick() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (replaceVoiceWithEmoji) Icons.Outlined.EmojiEmotions else Icons.Outlined.Mic,
                                contentDescription = null,
                                tint = if (replaceVoiceWithEmoji) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = pillColor,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Text message"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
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

@Composable
private fun ContainerStylePickerDialog(
    currentStyle: String,
    outgoingColor: Color,
    incomingColor: Color,
    appCornerRadius: Float,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val defaultRadius = if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (14f / 28f)).dp
    val modernRadius = if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (18f / 28f)).coerceAtLeast(14f).dp
    val lumOut = 0.299f * outgoingColor.red + 0.587f * outgoingColor.green + 0.114f * outgoingColor.blue
    val outText = if (lumOut > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
    val lumIn = 0.299f * incomingColor.red + 0.587f * incomingColor.green + 0.114f * incomingColor.blue
    val inText = if (lumIn > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Message container style"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val options = listOf(
                    Triple(
                        SmsChatCustomizationManager.CONTAINER_STYLE_DEFAULT,
                        "Default",
                        "Classic Ever Dialer bubble with angled tail"
                    ),
                    Triple(
                        SmsChatCustomizationManager.CONTAINER_STYLE_BUBBLE,
                        "Bubble",
                        "Smooth rounded speech bubble with curved bottom tail"
                    )
                )
                options.forEach { (styleKey, title, subtitle) ->
                    val selected = currentStyle == styleKey
                    val isBubble = styleKey == SmsChatCustomizationManager.CONTAINER_STYLE_BUBBLE
                    val inShape = if (isBubble) {
                        ModernSpeechBubbleShape(isOutgoing = false, cornerRadius = modernRadius)
                    } else {
                        WindowsPhoneBubbleShape(isOutgoing = false, cornerRadius = defaultRadius)
                    }
                    val outShape = if (isBubble) {
                        ModernSpeechBubbleShape(isOutgoing = true, cornerRadius = modernRadius)
                    } else {
                        WindowsPhoneBubbleShape(isOutgoing = true, cornerRadius = defaultRadius)
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelect(styleKey) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelect(styleKey) }
                                )
                            }

                            // Mini visual preview matching selected style
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        shape = outShape,
                                        color = outgoingColor
                                    ) {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("So cool!"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = outText,
                                            modifier = Modifier.padding(
                                                start = 12.dp,
                                                end = if (isBubble) 17.dp else 12.dp,
                                                top = if (isBubble) 7.dp else 6.dp,
                                                bottom = if (isBubble) 8.dp else 14.dp
                                            )
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Surface(
                                        shape = inShape,
                                        color = incomingColor
                                    ) {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Looks awesome!"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = inText,
                                            modifier = Modifier.padding(
                                                start = if (isBubble) 17.dp else 12.dp,
                                                end = 12.dp,
                                                top = if (isBubble) 7.dp else 14.dp,
                                                bottom = if (isBubble) 8.dp else 6.dp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Close"))
            }
        }
    )
}
