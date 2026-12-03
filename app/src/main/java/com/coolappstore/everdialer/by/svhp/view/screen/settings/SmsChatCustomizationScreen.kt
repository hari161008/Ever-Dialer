package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Intent
import android.net.Uri
import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.BlurElementConfig
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsChatCustomizationManager
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.LayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.layerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.rememberLayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.drawBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.blur
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.colorControls
import com.coolappstore.everdialer.by.svhp.liquidglass.highlight.Highlight
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.screen.WindowsPhoneBubbleShape
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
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
    initialContactName: String = ""
) {
    val address = initialAddress
    val contactName = initialContactName.ifBlank { null }
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val isChatSpecific = address.isNotBlank()
    var applyGlobally by remember { mutableStateOf(!isChatSpecific) }
    val effectiveAddress = if (applyGlobally) "" else address

    var wallpaperUri by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getWallpaperUri(prefs, effectiveAddress))
    }
    var bgColorInt by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getBackgroundColor(prefs, effectiveAddress))
    }
    var outgoingColorInt by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getOutgoingBubbleColor(prefs, effectiveAddress))
    }
    var incomingColorInt by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getIncomingBubbleColor(prefs, effectiveAddress))
    }
    var textSizeSp by remember(settingsVer, effectiveAddress) {
        mutableFloatStateOf(SmsChatCustomizationManager.getTextSize(prefs, effectiveAddress))
    }

    var showBgColorPicker by remember { mutableStateOf(false) }
    var showBubbleColorPicker by remember { mutableStateOf(false) }
    var bubbleTab by remember { mutableIntStateOf(0) } // 0 = Outgoing, 1 = Incoming

    var isBlurMaster by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isBlurEffectsMasterEnabled(prefs, effectiveAddress))
    }
    var isBlurTopBar by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isElementBlurEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR))
    }
    var isBlurBottomBar by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isElementBlurEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR))
    }
    var isBlurBubbles by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isElementBlurEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES))
    }

    val topBarBlurCfg = remember(settingsVer, effectiveAddress) {
        SmsChatCustomizationManager.getElementBlurConfig(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR)
    }
    val bottomBarBlurCfg = remember(settingsVer, effectiveAddress) {
        SmsChatCustomizationManager.getElementBlurConfig(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR)
    }
    val bubblesBlurCfg = remember(settingsVer, effectiveAddress) {
        SmsChatCustomizationManager.getElementBlurConfig(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES)
    }

    var configuringBlurElementKey by remember { mutableStateOf<String?>(null) }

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

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val uriStr = uri.toString()
            wallpaperUri = uriStr
            SmsChatCustomizationManager.setWallpaperUri(prefs, effectiveAddress, uriStr)
            Toast.makeText(context, "Wallpaper updated", Toast.LENGTH_SHORT).show()
        }
    }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Chat customisation",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp
                                ),
                                color = rivoHeadingColor(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isChatSpecific && !applyGlobally) (contactName ?: address) else "All chats (Global)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    onBackClick = { closeWithAnimation() },
                    endActions = {
                        IconButton(
                            onClick = {
                                SmsChatCustomizationManager.resetChatCustomization(prefs, effectiveAddress)
                                wallpaperUri = null
                                bgColorInt = null
                                outgoingColorInt = null
                                incomingColorInt = null
                                textSizeSp = PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE
                                isBlurMaster = SmsChatCustomizationManager.isBlurEffectsMasterEnabled(prefs, effectiveAddress)
                                isBlurTopBar = false
                                isBlurBottomBar = false
                                isBlurBubbles = false
                                Toast.makeText(context, "Customisation reset to default", Toast.LENGTH_SHORT).show()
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
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Live Preview")
                            LiveChatPreviewCard(
                                wallpaperUri = wallpaperUri,
                                bgColorInt = bgColorInt,
                                outgoingColorInt = outgoingColorInt,
                                incomingColorInt = incomingColorInt,
                                textSizeSp = textSizeSp,
                                contactName = if (isChatSpecific) (contactName ?: address) else "Alex Rivera",
                                appCornerRadius = appCornerRadius,
                                smsAvatarConfig = smsAvatarConfig,
                                autoColorAvatars = autoColor,
                                useBlurTopBar = isBlurMaster && isBlurTopBar,
                                useBlurBottomBar = isBlurMaster && isBlurBottomBar,
                                useBlurBubbles = isBlurMaster && isBlurBubbles,
                                topBarBlurCfg = topBarBlurCfg,
                                bottomBarBlurCfg = bottomBarBlurCfg,
                                bubblesBlurCfg = bubblesBlurCfg
                            )
                        }
                    }
                }

                // ── Section 1: Wallpaper & Background ───────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        Column {
                            RivoSectionHeader("Wallpaper & Background")
                            RivoExpressiveCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledTonalButton(
                                            onClick = { photoLauncher.launch(arrayOf("image/*")) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Pick photo wallpaper", style = MaterialTheme.typography.labelLarge)
                                        }

                                        if (wallpaperUri != null || bgColorInt != null) {
                                            FilledTonalIconButton(
                                                onClick = {
                                                    wallpaperUri = null
                                                    bgColorInt = null
                                                    SmsChatCustomizationManager.setWallpaperUri(prefs, effectiveAddress, null)
                                                    SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, null)
                                                    Toast.makeText(context, "Background cleared", Toast.LENGTH_SHORT).show()
                                                },
                                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                            ) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear background")
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                                    Text(
                                        text = "Solid background color",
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
                                        selectedColorInt = if (wallpaperUri == null) bgColorInt else null,
                                        isPresetActive = wallpaperUri == null && bgColorInt != null && bgColorInt in bgPresets,
                                        isCustomSelected = wallpaperUri == null && bgColorInt != null && bgColorInt !in bgPresets,
                                        onPresetSelected = { cInt ->
                                            wallpaperUri = null
                                            bgColorInt = cInt
                                            SmsChatCustomizationManager.setWallpaperUri(prefs, effectiveAddress, null)
                                            SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, cInt)
                                        },
                                        onPickerClick = { showBgColorPicker = true }
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Section 2: Bubble Colors ────────────────────────────────────
                item {
                    RivoAnimatedSection(delayMs = 60L) {
                        Column {
                            RivoSectionHeader("Bubble Colors")
                            RivoExpressiveCard {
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

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (bubbleTab == 0) "Outgoing bubble color" else "Incoming bubble color",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        TextButton(
                                            onClick = {
                                                if (bubbleTab == 0) {
                                                    outgoingColorInt = null
                                                    SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, null)
                                                } else {
                                                    incomingColorInt = null
                                                    SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, null)
                                                }
                                                Toast.makeText(context, "Restored default theme color", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Text("Reset", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }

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

                                    val activeBubbleColor = if (bubbleTab == 0) outgoingColorInt else incomingColorInt
                                    MaterialYouColorPaletteRow(
                                        presets = bubblePresets,
                                        selectedColorInt = activeBubbleColor,
                                        isPresetActive = activeBubbleColor != null && activeBubbleColor in bubblePresets,
                                        isCustomSelected = activeBubbleColor != null && activeBubbleColor !in bubblePresets,
                                        onPresetSelected = { cInt ->
                                            if (bubbleTab == 0) {
                                                outgoingColorInt = cInt
                                                SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, cInt)
                                            } else {
                                                incomingColorInt = cInt
                                                SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, cInt)
                                            }
                                        },
                                        onPickerClick = { showBubbleColorPicker = true }
                                    )
                                }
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
                                                    text = "Text Size",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = "Adjust font size inside chat bubbles",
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

                                    Slider(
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
                                        Text("12 sp (Small)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("16 sp (Default)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("26 sp (Large)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Section 4: Blur Effects (no Liquid Glass) ───────────────────
                item {
                    RivoAnimatedSection(delayMs = 100L) {
                        Column {
                            RivoSectionHeader("Blur Effects")
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                RivoExpressiveCard {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.BlurOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                "Not supported on this device",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                "Blur effects require Android 12 or higher",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }
                            } else {
                                RivoExpressiveCard {
                                    RivoSwitchListItem(
                                        headline = "Material Blur Effects",
                                        supporting = "Apply frosted glass blur across selected chat elements",
                                        leadingIcon = Icons.Outlined.BlurOn,
                                        iconContainerColor = ColorIndigo,
                                        checked = isBlurMaster,
                                        onCheckedChange = { checked ->
                                            isBlurMaster = checked
                                            SmsChatCustomizationManager.setBlurEffectsMasterEnabled(prefs, effectiveAddress, checked)
                                        }
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                RivoExpressiveCard {
                                    RivoSwitchListItem(
                                        headline = "Chat Top Bar",
                                        supporting = "Frosted blur on conversation header pills",
                                        leadingIcon = Icons.Outlined.VerticalAlignTop,
                                        iconContainerColor = ColorCyan,
                                        checked = isBlurTopBar,
                                        enabled = isBlurMaster,
                                        onCheckedChange = { checked ->
                                            isBlurTopBar = checked
                                            SmsChatCustomizationManager.setElementBlurEnabled(
                                                prefs,
                                                effectiveAddress,
                                                SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR,
                                                checked
                                            )
                                        },
                                        onArrowClick = {
                                            configuringBlurElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isBlurMaster) 0.5f else 0.2f)
                                    )
                                    RivoSwitchListItem(
                                        headline = "Chat Bottom Bar",
                                        supporting = "Frosted blur on message composer bar",
                                        leadingIcon = Icons.Outlined.VerticalAlignBottom,
                                        iconContainerColor = ColorBlue,
                                        checked = isBlurBottomBar,
                                        enabled = isBlurMaster,
                                        onCheckedChange = { checked ->
                                            isBlurBottomBar = checked
                                            SmsChatCustomizationManager.setElementBlurEnabled(
                                                prefs,
                                                effectiveAddress,
                                                SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR,
                                                checked
                                            )
                                        },
                                        onArrowClick = {
                                            configuringBlurElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR
                                        }
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isBlurMaster) 0.5f else 0.2f)
                                    )
                                    RivoSwitchListItem(
                                        headline = "Message Bubbles",
                                        supporting = "Frosted translucent blur behind message bubbles",
                                        leadingIcon = Icons.Outlined.ChatBubbleOutline,
                                        iconContainerColor = ColorPurple,
                                        checked = isBlurBubbles,
                                        enabled = isBlurMaster,
                                        onCheckedChange = { checked ->
                                            isBlurBubbles = checked
                                            SmsChatCustomizationManager.setElementBlurEnabled(
                                                prefs,
                                                effectiveAddress,
                                                SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES,
                                                checked
                                            )
                                        },
                                        onArrowClick = {
                                            configuringBlurElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBgColorPicker) {
        FloatingColorPickerDialog(
            title = "Background Color",
            initialColor = bgColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surface,
            onDismiss = { showBgColorPicker = false },
            onColorSelected = { selColor ->
                wallpaperUri = null
                val argb = selColor.toArgb()
                bgColorInt = argb
                SmsChatCustomizationManager.setWallpaperUri(prefs, effectiveAddress, null)
                SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, argb)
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
                    SmsChatCustomizationManager.setOutgoingBubbleColor(prefs, effectiveAddress, argb)
                } else {
                    incomingColorInt = argb
                    SmsChatCustomizationManager.setIncomingBubbleColor(prefs, effectiveAddress, argb)
                }
                showBubbleColorPicker = false
            }
        )
    }

    if (configuringBlurElementKey != null) {
        val key = configuringBlurElementKey!!
        val title = when (key) {
            SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR -> "Chat Top Bar"
            SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR -> "Chat Bottom Bar"
            else -> "Message Bubbles"
        }
        ChatBlurConfigDialog(
            elementKey = key,
            elementTitle = title,
            prefs = prefs,
            effectiveAddress = effectiveAddress,
            onDismiss = { configuringBlurElementKey = null }
        )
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
                        text = label,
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

private fun Modifier.previewBlurBackdrop(
    backdrop: LayerBackdrop,
    shape: Shape,
    enabled: Boolean,
    blurConfig: BlurElementConfig
): Modifier {
    return if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                val d = density
                colorControls(saturation = blurConfig.saturation)
                if (blurConfig.blurRadiusDp > 0f) blur(blurConfig.blurRadiusDp * d)
            },
            highlight = { Highlight.Default },
            shadow = null
        )
    } else {
        this
    }
}

@Composable
private fun LiveChatPreviewCard(
    wallpaperUri: String?,
    bgColorInt: Int?,
    outgoingColorInt: Int?,
    incomingColorInt: Int?,
    textSizeSp: Float,
    contactName: String,
    appCornerRadius: Float,
    smsAvatarConfig: AvatarDisplayConfig,
    autoColorAvatars: Boolean,
    useBlurTopBar: Boolean,
    useBlurBottomBar: Boolean,
    useBlurBubbles: Boolean,
    topBarBlurCfg: BlurElementConfig,
    bottomBarBlurCfg: BlurElementConfig,
    bubblesBlurCfg: BlurElementConfig
) {
    val cardRadius = LocalCardCornerRadius.current
    val previewShape = RoundedCornerShape(cardRadius)
    val wallpaperBackdrop = rememberLayerBackdrop()
    val chatBackdrop = rememberLayerBackdrop()

    val bubbleCornerRadius = remember(appCornerRadius) {
        if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (14f / 28f)).dp
    }
    val inBubbleShape = remember(bubbleCornerRadius) {
        WindowsPhoneBubbleShape(isOutgoing = false, cornerRadius = bubbleCornerRadius)
    }
    val outBubbleShape = remember(bubbleCornerRadius) {
        WindowsPhoneBubbleShape(isOutgoing = true, cornerRadius = bubbleCornerRadius)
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

    val effectiveUseBlurTop = useBlurTopBar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val effectiveUseBlurBottom = useBlurBottomBar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val effectiveUseBlurBubbles = useBlurBubbles && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val topPillColor = if (effectiveUseBlurTop) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.40f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val bottomPillColor = if (effectiveUseBlurBottom) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.40f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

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
            // Backdrop layer 1: Background color + wallpaper (captured for bubble blur)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(chatBackdrop)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(wallpaperBackdrop)
                        .then(
                            if (bgColorInt != null && wallpaperUri.isNullOrBlank()) {
                                Modifier.background(Color(bgColorInt))
                            } else if (wallpaperUri.isNullOrBlank()) {
                                Modifier.background(MaterialTheme.colorScheme.surfaceContainerLow)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (!wallpaperUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(wallpaperUri),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Bubbles inside chatBackdrop so top/bottom bars can blur them too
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
                                color = if (effectiveUseBlurBubbles) rawInColor.copy(alpha = 0.58f) else rawInColor,
                                border = if (effectiveUseBlurBubbles) BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)) else null,
                                modifier = Modifier
                                    .widthIn(max = 240.dp)
                                    .previewBlurBackdrop(wallpaperBackdrop, inBubbleShape, effectiveUseBlurBubbles, bubblesBlurCfg)
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        start = 12.dp,
                                        end = 12.dp,
                                        top = 20.dp,
                                        bottom = 8.dp
                                    )
                                ) {
                                    Text(
                                        text = "Hey! How does this look?",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = textSizeSp.coerceAtMost(21f).sp
                                        ),
                                        color = inTextColor
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "10:30 AM",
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
                                color = if (effectiveUseBlurBubbles) rawOutColor.copy(alpha = 0.58f) else rawOutColor,
                                border = if (effectiveUseBlurBubbles) BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)) else null,
                                modifier = Modifier
                                    .widthIn(max = 240.dp)
                                    .previewBlurBackdrop(wallpaperBackdrop, outBubbleShape, effectiveUseBlurBubbles, bubblesBlurCfg)
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        start = 12.dp,
                                        end = 12.dp,
                                        top = 8.dp,
                                        bottom = 20.dp
                                    )
                                ) {
                                    Text(
                                        text = "Clean, crisp & matches Ever Dialer!",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = textSizeSp.coerceAtMost(21f).sp
                                        ),
                                        color = outTextColor
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "10:31 AM",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = outTextColor.copy(alpha = 0.68f),
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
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
                    color = if (effectiveUseBlurTop) topPillColor else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(36.dp)
                        .previewBlurBackdrop(chatBackdrop, CircleShape, effectiveUseBlurTop, topBarBlurCfg)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = if (effectiveUseBlurTop) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = topPillColor,
                    border = if (effectiveUseBlurTop) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.previewBlurBackdrop(chatBackdrop, CircleShape, effectiveUseBlurTop, topBarBlurCfg)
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
                Surface(
                    shape = CircleShape,
                    color = bottomPillColor,
                    border = if (effectiveUseBlurBottom) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .previewBlurBackdrop(chatBackdrop, CircleShape, effectiveUseBlurBottom, bottomBarBlurCfg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Text message",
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
private fun ChatBlurElementPreview(
    elementTitle: String,
    blurRadius: Float,
    saturation: Float
) {
    val previewBackdrop = rememberLayerBackdrop()
    val density = LocalDensity.current.density
    val isAndroidS = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val previewShape = RoundedCornerShape(16.dp)

    val effectModifier = if (isAndroidS) {
        Modifier.drawBackdrop(
            backdrop = previewBackdrop,
            shape = { previewShape },
            effects = {
                colorControls(saturation = saturation)
                if (blurRadius > 0f) blur(blurRadius * density)
            },
            highlight = { Highlight.Default }
        )
    } else {
        Modifier
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(previewBackdrop)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF3F51B5),
                            Color(0xFF009688),
                            Color(0xFFFF9800),
                            Color(0xFFE91E63)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "EVER DIALER • SMS CHAT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Text(
                    text = "Sample background text behind $elementTitle",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.95f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Real-time Live Preview",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFFEB3B)))
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFE91E63)))
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(0xFF00E676)))
                    }
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = previewShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f),
                tonalElevation = 2.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .height(48.dp)
                    .fillMaxWidth(0.82f)
                    .then(effectModifier)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.BlurOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = elementTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBlurConfigDialog(
    elementKey: String,
    elementTitle: String,
    prefs: PreferenceManager,
    effectiveAddress: String?,
    onDismiss: () -> Unit
) {
    val initialConfig = remember(elementKey) {
        SmsChatCustomizationManager.getElementBlurConfig(prefs, effectiveAddress ?: "", elementKey)
    }
    var blurRadius by remember(elementKey) { mutableFloatStateOf(initialConfig.blurRadiusDp) }
    var saturation by remember(elementKey) { mutableFloatStateOf(initialConfig.saturation) }

    fun syncPrefs() {
        SmsChatCustomizationManager.setElementBlurConfig(
            prefs,
            effectiveAddress ?: "",
            elementKey,
            BlurElementConfig(
                blurRadiusDp = blurRadius,
                saturation = saturation
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "$elementTitle Blur",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ChatBlurElementPreview(
                    elementTitle = elementTitle,
                    blurRadius = blurRadius,
                    saturation = saturation
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Blur Radius", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${String.format("%.1f", blurRadius)} dp",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = blurRadius,
                        onValueChange = {
                            blurRadius = it
                            syncPrefs()
                        },
                        valueRange = 0f..60f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Color Saturation", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${String.format("%.2f", saturation)}x",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = saturation,
                        onValueChange = {
                            saturation = it
                            syncPrefs()
                        },
                        valueRange = 0.5f..2.5f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    val def = prefs.getBlurDefaultConfig(elementKey)
                    blurRadius = def.blurRadiusDp
                    saturation = def.saturation
                    syncPrefs()
                }
            ) {
                Text("Reset")
            }
        }
    )
}
