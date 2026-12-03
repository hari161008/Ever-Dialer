package com.modiprincekr.thedialer.view.screen

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.modiprincekr.thedialer.controller.util.BlurElementConfig
import com.modiprincekr.thedialer.controller.util.LiquidGlassElementConfig
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.controller.util.SmsChatCustomizationManager
import com.modiprincekr.thedialer.liquidglass.backdrops.layerBackdrop
import com.modiprincekr.thedialer.liquidglass.backdrops.rememberLayerBackdrop
import com.modiprincekr.thedialer.liquidglass.drawBackdrop
import com.modiprincekr.thedialer.liquidglass.effects.*
import com.modiprincekr.thedialer.liquidglass.highlight.Highlight
import com.modiprincekr.thedialer.view.components.ExpressiveAvatar
import com.modiprincekr.thedialer.view.components.FloatingColorPickerDialog
import com.modiprincekr.thedialer.view.components.MaterialYouColorPaletteRow
import com.modiprincekr.thedialer.view.components.SettingsPillTopAppBar
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import com.modiprincekr.thedialer.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import kotlin.math.roundToInt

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

    // Customization states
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
    var pfpShapeKey by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.getPfpShape(prefs, effectiveAddress))
    }
    var isTranslucentBars by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress))
    }
    var isTranslucentBubbles by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isTranslucentBubbles(prefs, effectiveAddress))
    }

    var showBgColorPicker by remember { mutableStateOf(false) }
    var showBubbleColorPicker by remember { mutableStateOf(false) }
    var bubbleTab by remember { mutableIntStateOf(0) } // 0 = Outgoing, 1 = Incoming

    var selectedEffectTab by remember { mutableIntStateOf(0) }
    var isLgMaster by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isLiquidGlassMasterEnabled(prefs, effectiveAddress))
    }
    var isBlurMaster by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isBlurEffectsMasterEnabled(prefs, effectiveAddress))
    }

    var isLgTopBar by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isElementLgEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR))
    }
    var isLgBottomBar by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isElementLgEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR))
    }
    var isLgBubbles by remember(settingsVer, effectiveAddress) {
        mutableStateOf(SmsChatCustomizationManager.isElementLgEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES))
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

    var configuringLgElementKey by remember { mutableStateOf<String?>(null) }
    var configuringBlurElementKey by remember { mutableStateOf<String?>(null) }

    // Photo picker launcher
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

    Scaffold(
        topBar = {
            SettingsPillTopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isChatSpecific && !applyGlobally) "Chat Customization" else "SMS Chat Customization",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isChatSpecific && !applyGlobally) (contactName ?: address) else "Global Default",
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
                            wallpaperUri = null
                            bgColorInt = null
                            outgoingColorInt = null
                            incomingColorInt = null
                            textSizeSp = PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE
                            pfpShapeKey = prefs.getSelectedPfpShape()
                            isTranslucentBars = false
                            isTranslucentBubbles = false
                            isLgMaster = false
                            isBlurMaster = false
                            isLgTopBar = false
                            isLgBottomBar = false
                            isLgBubbles = false
                            isBlurTopBar = false
                            isBlurBottomBar = false
                            isBlurBubbles = false
                            Toast.makeText(context, "Customization reset to default", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Outlined.RestartAlt, contentDescription = "Reset all")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Scope Switcher (only shown when entered from a specific chat)
            if (isChatSpecific) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !applyGlobally,
                            onClick = { applyGlobally = false },
                            label = { Text("This chat only", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (!applyGlobally) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = applyGlobally,
                            onClick = { applyGlobally = true },
                            label = { Text("All chats (Global)", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (applyGlobally) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ── Live Chat Preview Card ──────────────────────────────────────────
            Text(
                text = "Live Chat Preview",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            LiveChatPreviewCard(
                wallpaperUri = wallpaperUri,
                bgColorInt = bgColorInt,
                outgoingColorInt = outgoingColorInt,
                incomingColorInt = incomingColorInt,
                textSizeSp = textSizeSp,
                pfpShapeKey = pfpShapeKey,
                contactName = if (isChatSpecific) (contactName ?: address) else "Alex Rivera",
                isTranslucentBars = (isLgMaster && (isLgTopBar || isLgBottomBar)) || (isBlurMaster && (isBlurTopBar || isBlurBottomBar)),
                isTranslucentBubbles = (isLgMaster && isLgBubbles) || (isBlurMaster && isBlurBubbles)
            )

            // ── Section 1: Chat Wallpaper / Background ───────────────────────────
            CustomizationSectionHeader(
                title = "Chat Wallpaper & Background",
                icon = Icons.Outlined.Wallpaper
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Pick photo button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { photoLauncher.launch(arrayOf("image/*")) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pick photo wallpaper", style = MaterialTheme.typography.labelMedium)
                        }

                        if (wallpaperUri != null || bgColorInt != null) {
                            IconButton(
                                onClick = {
                                    wallpaperUri = null
                                    bgColorInt = null
                                    SmsChatCustomizationManager.setWallpaperUri(prefs, effectiveAddress, null)
                                    SmsChatCustomizationManager.setBackgroundColor(prefs, effectiveAddress, null)
                                    Toast.makeText(context, "Background reset", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Clear background", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                    Text(
                        text = "Or choose solid color:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Quick solid background swatches
                    val bgPresets = listOf(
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

            // ── Section 2: Message Bubble Color ───────────────────────────────────
            CustomizationSectionHeader(
                title = "Message Bubble Colors",
                icon = Icons.Outlined.ColorLens
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Outgoing / Incoming Tab Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = bubbleTab == 0,
                            onClick = { bubbleTab = 0 },
                            label = { Text("Outgoing bubble", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (bubbleTab == 0) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = bubbleTab == 1,
                            onClick = { bubbleTab = 1 },
                            label = { Text("Incoming bubble", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (bubbleTab == 1) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    val currentColor = if (bubbleTab == 0) {
                        outgoingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer
                    } else {
                        incomingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant
                    }

                    // Reset button for current bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (bubbleTab == 0) "Outgoing color palette" else "Incoming color palette",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium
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
                            Text("Reset", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Preset palette for bubbles
                    val bubblePresets = if (bubbleTab == 0) {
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

            // ── Section 3: Chat Text Size ─────────────────────────────────────────
            CustomizationSectionHeader(
                title = "Chat Text Size",
                icon = Icons.Outlined.FormatSize
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Font Size: ${textSizeSp.roundToInt()} sp",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(
                            onClick = {
                                textSizeSp = PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE
                                SmsChatCustomizationManager.setTextSize(prefs, effectiveAddress, null)
                            }
                        ) {
                            Text("Reset (${PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE.roundToInt()} sp)", style = MaterialTheme.typography.labelSmall)
                        }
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

            // ── Section 4: Animated PFP Shapes ────────────────────────────────────
            CustomizationSectionHeader(
                title = "Animated Contact PFP Shapes",
                icon = Icons.Outlined.Animation
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Choose from 32 animated shapes:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                pfpShapeKey = prefs.getSelectedPfpShape()
                                SmsChatCustomizationManager.setPfpShape(prefs, effectiveAddress, null)
                                Toast.makeText(context, "PFP shape reset", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Text("Reset", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // PFP Shapes Horizontal Flow / List
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(PfpShapeRegistry.allShapes) { shapeItem ->
                            val isSelected = pfpShapeKey == shapeItem.key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        pfpShapeKey = shapeItem.key
                                        SmsChatCustomizationManager.setPfpShape(prefs, effectiveAddress, shapeItem.key)
                                    }
                                    .padding(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ExpressiveAvatar(
                                        name = "A",
                                        shapeKey = shapeItem.key,
                                        size = 38.dp,
                                        obeySolidIcons = false
                                    )
                                }
                                Text(
                                    text = shapeItem.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // ── Section 5: Liquid Glass & Blur Effects ───────────────────────────
            CustomizationSectionHeader(
                title = "Liquid Glass & Blur Effects",
                icon = Icons.Outlined.AutoAwesome
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Mode Tabs: Material You Liquid Glass vs Blur Effects
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedEffectTab == 0,
                            onClick = { selectedEffectTab = 0 },
                            label = { Text("Material You Liquid Glass", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (selectedEffectTab == 0) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = selectedEffectTab == 1,
                            onClick = { selectedEffectTab = 1 },
                            label = { Text("Blur Effects", style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = if (selectedEffectTab == 1) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (selectedEffectTab == 0) {
                        // Master Switch: Liquid Glass
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = "Material You Liquid Glass",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Real-time distortion, refraction & chromatic highlight across chat",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isLgMaster,
                                onCheckedChange = { checked ->
                                    isLgMaster = checked
                                    SmsChatCustomizationManager.setLiquidGlassMasterEnabled(prefs, effectiveAddress, checked)
                                    isTranslucentBars = SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress)
                                    isTranslucentBubbles = SmsChatCustomizationManager.isTranslucentBubbles(prefs, effectiveAddress)
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Text(
                            text = "Elements",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Chat Top Bar
                        ChatEffectElementRow(
                            title = "Chat Top Bar",
                            subtitle = "Liquid glass distortion on conversation header",
                            icon = Icons.Outlined.VerticalAlignTop,
                            enabled = isLgMaster,
                            checked = isLgTopBar,
                            onCheckedChange = { checked ->
                                isLgTopBar = checked
                                SmsChatCustomizationManager.setElementLgEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR, checked)
                                isTranslucentBars = SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress)
                            },
                            onConfigureClick = { configuringLgElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Chat Bottom Bar
                        ChatEffectElementRow(
                            title = "Chat Bottom Bar",
                            subtitle = "Liquid glass distortion on message input bar",
                            icon = Icons.Outlined.VerticalAlignBottom,
                            enabled = isLgMaster,
                            checked = isLgBottomBar,
                            onCheckedChange = { checked ->
                                isLgBottomBar = checked
                                SmsChatCustomizationManager.setElementLgEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR, checked)
                                isTranslucentBars = SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress)
                            },
                            onConfigureClick = { configuringLgElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Message Bubbles
                        ChatEffectElementRow(
                            title = "Message Bubbles",
                            subtitle = "Frosted translucent glass with chromatic edge highlights",
                            icon = Icons.Outlined.ChatBubbleOutline,
                            enabled = isLgMaster,
                            checked = isLgBubbles,
                            onCheckedChange = { checked ->
                                isLgBubbles = checked
                                SmsChatCustomizationManager.setElementLgEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES, checked)
                                isTranslucentBubbles = SmsChatCustomizationManager.isTranslucentBubbles(prefs, effectiveAddress)
                            },
                            onConfigureClick = { configuringLgElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES }
                        )
                    } else {
                        // Master Switch: Blur Effects
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = "Material Blur Effects",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Frosted glass blur across selected chat UI elements",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = isBlurMaster,
                                onCheckedChange = { checked ->
                                    isBlurMaster = checked
                                    SmsChatCustomizationManager.setBlurEffectsMasterEnabled(prefs, effectiveAddress, checked)
                                    isTranslucentBars = SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress)
                                    isTranslucentBubbles = SmsChatCustomizationManager.isTranslucentBubbles(prefs, effectiveAddress)
                                }
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Text(
                            text = "Elements",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // Chat Top Bar
                        ChatEffectElementRow(
                            title = "Chat Top Bar",
                            subtitle = "Frosted blur on conversation header",
                            icon = Icons.Outlined.VerticalAlignTop,
                            enabled = isBlurMaster,
                            checked = isBlurTopBar,
                            onCheckedChange = { checked ->
                                isBlurTopBar = checked
                                SmsChatCustomizationManager.setElementBlurEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR, checked)
                                isTranslucentBars = SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress)
                            },
                            onConfigureClick = { configuringBlurElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Chat Bottom Bar
                        ChatEffectElementRow(
                            title = "Chat Bottom Bar",
                            subtitle = "Frosted blur on message input bar",
                            icon = Icons.Outlined.VerticalAlignBottom,
                            enabled = isBlurMaster,
                            checked = isBlurBottomBar,
                            onCheckedChange = { checked ->
                                isBlurBottomBar = checked
                                SmsChatCustomizationManager.setElementBlurEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR, checked)
                                isTranslucentBars = SmsChatCustomizationManager.isTranslucentBars(prefs, effectiveAddress)
                            },
                            onConfigureClick = { configuringBlurElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                        // Message Bubbles
                        ChatEffectElementRow(
                            title = "Message Bubbles",
                            subtitle = "Frosted translucent blur on message bubbles",
                            icon = Icons.Outlined.ChatBubbleOutline,
                            enabled = isBlurMaster,
                            checked = isBlurBubbles,
                            onCheckedChange = { checked ->
                                isBlurBubbles = checked
                                SmsChatCustomizationManager.setElementBlurEnabled(prefs, effectiveAddress, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES, checked)
                                isTranslucentBubbles = SmsChatCustomizationManager.isTranslucentBubbles(prefs, effectiveAddress)
                            },
                            onConfigureClick = { configuringBlurElementKey = SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showBgColorPicker) {
        FloatingColorPickerDialog(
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

    if (configuringLgElementKey != null) {
        val key = configuringLgElementKey!!
        val title = when (key) {
            SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR -> "Chat Top Bar"
            SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR -> "Chat Bottom Bar"
            else -> "Message Bubbles"
        }
        ChatLiquidGlassConfigDialog(
            elementKey = key,
            elementTitle = title,
            prefs = prefs,
            effectiveAddress = effectiveAddress,
            onDismiss = { configuringLgElementKey = null }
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

// ── Components ──────────────────────────────────────────────────────────────────

@Composable
private fun CustomizationSectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun LiveChatPreviewCard(
    wallpaperUri: String?,
    bgColorInt: Int?,
    outgoingColorInt: Int?,
    incomingColorInt: Int?,
    textSizeSp: Float,
    pfpShapeKey: String,
    contactName: String,
    isTranslucentBars: Boolean = false,
    isTranslucentBubbles: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp),
        color = bgColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Wallpaper background if set
            if (!wallpaperUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(wallpaperUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Mini Top Bar
                com.modiprincekr.thedialer.view.components.LiquidGlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    tintColor = MaterialTheme.colorScheme.surface,
                    accentColor = MaterialTheme.colorScheme.primary,
                    blurRadius = 14.dp,
                    isGlassActive = isTranslucentBars,
                    isBlurActive = isTranslucentBars,
                    showSpecularSheen = isTranslucentBars
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExpressiveAvatar(
                            name = contactName,
                            shapeKey = pfpShapeKey,
                            size = 32.dp,
                            obeySolidIcons = false
                        )
                        Column {
                            Text(
                                text = contactName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Mobile • Active now",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Chat Bubbles
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val rawInColor = incomingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant

                    // Incoming Bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        val inShape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = 4.dp,
                            bottomEnd = 16.dp
                        )
                        com.modiprincekr.thedialer.view.components.LiquidGlassPanel(
                            modifier = Modifier.widthIn(max = 240.dp),
                            shape = inShape,
                            tintColor = rawInColor,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            blurRadius = 0.dp,
                            isGlassActive = isTranslucentBubbles,
                            isBlurActive = false,
                            showSpecularSheen = isTranslucentBubbles
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Hey! How does this chat style look?",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSizeSp.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "10:30 AM",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }

                    val rawOutColor = outgoingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer

                    // Outgoing Bubble
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        val outShape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = 16.dp,
                            bottomEnd = 4.dp
                        )
                        com.modiprincekr.thedialer.view.components.LiquidGlassPanel(
                            modifier = Modifier.widthIn(max = 240.dp),
                            shape = outShape,
                            tintColor = rawOutColor,
                            accentColor = MaterialTheme.colorScheme.primary,
                            blurRadius = 0.dp,
                            isGlassActive = isTranslucentBubbles,
                            isBlurActive = false,
                            showSpecularSheen = isTranslucentBubbles
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Text(
                                    text = "Looks sleek, modern & readable! ✨",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = textSizeSp.sp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "10:31 AM • Sent",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.align(Alignment.End)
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
private fun ChatEffectElementRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    enabled: Boolean,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onConfigureClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (enabled) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .clickable(enabled = enabled, onClick = onConfigureClick)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }

        IconButton(
            onClick = onConfigureClick,
            enabled = enabled
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Configure $title",
                modifier = Modifier.size(16.dp),
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}

@Composable
private fun ChatEffectElementPreview(
    elementTitle: String,
    blurRadius: Float,
    refractionHeight: Float? = null,
    refractionAmount: Float? = null,
    chromaticAberration: Boolean = false,
    depthEffect: Boolean = false,
    saturation: Float,
    brightness: Float = 0f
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
                colorControls(brightness = brightness, saturation = saturation)
                if (blurRadius > 0f) blur(blurRadius * density)
                if (refractionHeight != null && refractionAmount != null) {
                    lens(
                        refractionHeight = refractionHeight * density,
                        refractionAmount = refractionAmount * density,
                        chromaticAberration = chromaticAberration,
                        depthEffect = depthEffect
                    )
                }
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
                    text = "THE DIALER • SMS CHAT",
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
                        Icons.Outlined.AutoAwesome,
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
private fun ChatLiquidGlassConfigDialog(
    elementKey: String,
    elementTitle: String,
    prefs: PreferenceManager,
    effectiveAddress: String?,
    onDismiss: () -> Unit
) {
    val initialConfig = remember(elementKey) {
        SmsChatCustomizationManager.getElementLgConfig(prefs, effectiveAddress ?: "", elementKey)
    }
    var blurRadius by remember(elementKey) { mutableFloatStateOf(initialConfig.blurRadiusDp) }
    var refractionHeight by remember(elementKey) { mutableFloatStateOf(initialConfig.refractionHeightDp) }
    var refractionAmount by remember(elementKey) { mutableFloatStateOf(initialConfig.refractionAmountDp) }
    var saturation by remember(elementKey) { mutableFloatStateOf(initialConfig.saturation) }
    var brightness by remember(elementKey) { mutableFloatStateOf(initialConfig.brightness) }
    var chromaticAberration by remember(elementKey) { mutableStateOf(initialConfig.chromaticAberration) }
    var depthEffect by remember(elementKey) { mutableStateOf(initialConfig.depthEffect) }

    fun syncPrefs() {
        SmsChatCustomizationManager.setElementLgConfig(
            prefs,
            effectiveAddress ?: "",
            elementKey,
            LiquidGlassElementConfig(
                blurRadiusDp = blurRadius,
                refractionHeightDp = refractionHeight,
                refractionAmountDp = refractionAmount,
                chromaticAberration = chromaticAberration,
                depthEffect = depthEffect,
                saturation = saturation,
                brightness = brightness
            )
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "$elementTitle Glass",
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
                ChatEffectElementPreview(
                    elementTitle = elementTitle,
                    blurRadius = blurRadius,
                    refractionHeight = refractionHeight,
                    refractionAmount = refractionAmount,
                    chromaticAberration = chromaticAberration,
                    depthEffect = depthEffect,
                    saturation = saturation,
                    brightness = brightness
                )

                // Blur Radius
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
                        valueRange = 0f..32f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Refraction Height
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Refraction Height", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${String.format("%.1f", refractionHeight)} dp",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = refractionHeight,
                        onValueChange = {
                            refractionHeight = it
                            syncPrefs()
                        },
                        valueRange = 0f..60f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Refraction Amount
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Refraction Amount", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            "${String.format("%.1f", refractionAmount)} dp",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = refractionAmount,
                        onValueChange = {
                            refractionAmount = it
                            syncPrefs()
                        },
                        valueRange = 0f..300f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Saturation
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

                // Brightness
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Brightness", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            String.format("%.2f", brightness),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = brightness,
                        onValueChange = {
                            brightness = it
                            syncPrefs()
                        },
                        valueRange = -0.5f..0.5f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Chromatic Aberration
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chromatic Aberration", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Color dispersion on refraction edges", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = chromaticAberration,
                        onCheckedChange = {
                            chromaticAberration = it
                            syncPrefs()
                        }
                    )
                }

                // Depth Effect
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Depth Effect", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Simulates 3D curved lens refraction", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = depthEffect,
                        onCheckedChange = {
                            depthEffect = it
                            syncPrefs()
                        }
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
                    val def = prefs.getLiquidGlassDefaultConfig(elementKey)
                    blurRadius = def.blurRadiusDp
                    refractionHeight = def.refractionHeightDp
                    refractionAmount = def.refractionAmountDp
                    saturation = def.saturation
                    brightness = def.brightness
                    chromaticAberration = def.chromaticAberration
                    depthEffect = def.depthEffect
                    syncPrefs()
                }
            ) {
                Text("Reset")
            }
        }
    )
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
                ChatEffectElementPreview(
                    elementTitle = elementTitle,
                    blurRadius = blurRadius,
                    saturation = saturation
                )

                // Blur Radius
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

                // Saturation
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
