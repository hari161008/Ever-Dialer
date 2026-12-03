package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.DialpadButtonShapesScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun DialpadCustomisationScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs: PreferenceManager = koinInject()
    val scope = rememberCoroutineScope()

    val settingsVersion by prefs.settingsChanged.collectAsState()

    var heightScale by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, 1.0f).coerceIn(0.80f, 1.30f))
    }
    var iconSpacingHeight by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadIconSpacingHeight())
    }
    var iconSpacingWidth by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadIconSpacingWidth())
    }
    var buttonHeight by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadButtonHeight())
    }
    var buttonWidth by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadButtonWidth())
    }
    var dialpadLetterSize by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadLetterSize())
    }
    var customLetterSize by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadCustomLetterSize())
    }
    var customBgShapeSize by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getDialpadCustomBgShapeSize())
    }
    var isSpacingExpanded by remember { mutableStateOf(false) }
    var bgType by remember(settingsVersion) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none") ?: "none")
    }
    var bgPath by remember(settingsVersion) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_DIALPAD_BG_PATH, "") ?: "")
    }
    var bgZoom by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_ZOOM, 1f))
    }
    var bgPanX by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_PAN_X, 0f))
    }
    var bgPanY by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_PAN_Y, 0f))
    }
    var bgDim by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_DIM, 0f))
    }
    var bgBlur by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_BLUR, 0f))
    }
    var bgVideoSpeed by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_VIDEO_SPEED, 1.0f))
    }

    var buttonStyle by remember(settingsVersion) {
        mutableStateOf(prefs.getDialpadButtonStyle())
    }
    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
    val isCustomButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM
    var showButtonStyleDialog by remember { mutableStateOf(false) }

    val customShapePref = remember(settingsVersion) { prefs.getDialpadCustomShape() }
    val customShapeAnimate = remember(settingsVersion) { prefs.getDialpadCustomShapeAnimate() }
    val customLetterSizeScale = remember(customLetterSize) {
        PreferenceManager.calcDialpadLetterSizeScale(customLetterSize)
    }
    val customBgShapeScale = remember(customBgShapeSize) {
        PreferenceManager.calcDialpadCustomBgShapeScale(customBgShapeSize)
    }
    val dialpadLetterSizeScale = remember(dialpadLetterSize) {
        PreferenceManager.calcDialpadLetterSizeScale(dialpadLetterSize)
    }
    val rotationAngleProvider = LocalPfpRotationAngle.current

    var isPreviewLocked by remember { mutableStateOf(true) }
    val scrollState = rememberScrollState()

    var showAlphabetsBelowNumbers by remember(settingsVersion) {
        mutableStateOf(prefs.isDialpadShowAlphabets())
    }

    val bgFile = remember(bgPath) { if (bgPath.isNotEmpty()) File(bgPath) else null }
    val hasCustomBg = (bgType == "wallpaper") || ((bgType == "picture" || bgType == "video") && bgFile != null && bgFile.exists())

    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVersion, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isSaturatedContainer = remember(settingsVersion) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_CONTAINER }

    val bgLuminance = remember(settingsVersion, bgPath, bgDim) {
        if (hasCustomBg && bgFile != null && bgFile.exists()) {
            BackgroundMediaManager.getOrCalculateDialpadLuminance(prefs, bgFile, bgType == "video", bgDim)
        } else 0.2f
    }
    val isBrightBg = hasCustomBg && bgLuminance > 0.48f

    val baseKeyContainer = if (isSaturatedActive && isSaturatedContainer) {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 0.35f)
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val previewKeyBg = if (hasCustomBg) {
        if (isDark) {
            baseKeyContainer
        } else if (isBrightBg) {
            // Bright wallpaper: darken button slightly (by 16%) so it pops out clearly without changing its hue
            androidx.compose.ui.graphics.lerp(baseKeyContainer, Color.Black, 0.16f)
        } else {
            baseKeyContainer
        }
    } else {
        baseKeyContainer
    }

    val previewKeyBgLuminance = remember(previewKeyBg) {
        androidx.core.graphics.ColorUtils.calculateLuminance(previewKeyBg.toArgb())
    }

    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val previewKeyText = remember(previewKeyBg, onPrimaryContainer) {
        if (previewKeyBgLuminance > 0.45) {
            if (androidx.core.graphics.ColorUtils.calculateLuminance(onPrimaryContainer.toArgb()) < 0.45) onPrimaryContainer
            else Color(0xFF1C1B1F)
        } else {
            if (androidx.core.graphics.ColorUtils.calculateLuminance(onPrimaryContainer.toArgb()) >= 0.45) onPrimaryContainer
            else Color.White
        }
    }

    val previewKeySubText = remember(previewKeyText) {
        previewKeyText.copy(alpha = 0.75f)
    }

    val previewContainerBg = if (hasCustomBg) {
        if (isDark) Color.Black.copy(alpha = if (isBrightBg) 0.50f else 0.35f)
        else Color.White.copy(alpha = if (isBrightBg) 0.60f else 0.45f)
    } else MaterialTheme.colorScheme.surfaceContainerLow

    val previewBorder: BorderStroke? = null

    val previewTextPrimary = if (hasCustomBg) {
        if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
    } else MaterialTheme.colorScheme.onSurface

    val previewTextSecondary = if (hasCustomBg) {
        if (isDark) Color.White.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
    } else MaterialTheme.colorScheme.onSurfaceVariant

    val previewIconTint = if (hasCustomBg) {
        if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
    } else MaterialTheme.colorScheme.onSurfaceVariant

    var showOptionsPopup by remember { mutableStateOf(false) }
    var editorMediaState by remember { mutableStateOf<Triple<File, Boolean, String>?>(null) }

    LaunchedEffect(Unit) {
        BackgroundMediaManager.autoCleanInBackground(context, prefs)
    }

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Customise Dialpad",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val spacingHeightScale = remember(iconSpacingHeight) {
            PreferenceManager.calcDialpadIconSpacingHeightScale(iconSpacingHeight)
        }
        val spacingWidthScale = remember(iconSpacingWidth) {
            PreferenceManager.calcDialpadIconSpacingWidthScale(iconSpacingWidth)
        }
        val buttonHeightScale = remember(buttonHeight, isCustomButtons) {
            if (isCustomButtons) 1.0f else PreferenceManager.calcDialpadButtonHeightScale(buttonHeight)
        }
        val buttonWidthScale = remember(buttonWidth, isCustomButtons) {
            if (isCustomButtons) 1.0f else PreferenceManager.calcDialpadButtonWidthScale(buttonWidth)
        }

        val previewSection: @Composable () -> Unit = {
            // ── TOP CONTAINER: REAL PREVIEW OF DIALPAD SCREEN ───────────────
            RivoAnimatedSection(delayMs = 0L) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Preview",
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor()
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (isPreviewLocked) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            IconButton(
                                onClick = { isPreviewLocked = !isPreviewLocked },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = if (isPreviewLocked) Icons.Filled.Lock else Icons.Outlined.LockOpen,
                                    contentDescription = if (isPreviewLocked) "Unlock preview scrolling" else "Lock preview from scrolling",
                                    tint = if (isPreviewLocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Phone frame mockup container (scaled down for compact preview)
                    val currentDensity = LocalDensity.current
                    val previewScale = 0.80f
                    Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        CompositionLocalProvider(
                            LocalDensity provides Density(
                                density = currentDensity.density * previewScale,
                                fontScale = currentDensity.fontScale
                            )
                        ) {
                            Card(
                                modifier = Modifier
                                    .width(225.dp)
                                    .height(465.dp),
                                shape = RoundedCornerShape(28.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Custom Background Layer
                                if (hasCustomBg) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        if (bgType == "wallpaper") {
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
                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.Center,
                                                        modifier = Modifier.padding(16.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Wallpaper,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(36.dp),
                                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Text(
                                                            text = "Device Wallpaper",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                            if (bgDim > 0f) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color.Black.copy(alpha = bgDim))
                                                )
                                            }
                                        } else if (bgFile != null) {
                                            if (bgType == "video") {
                                                LoopingVideoPlayer(
                                                    videoFile = bgFile,
                                                    videoSpeed = bgVideoSpeed,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer {
                                                            scaleX = bgZoom
                                                            scaleY = bgZoom
                                                            translationX = bgPanX * 0.28f
                                                            translationY = bgPanY * 0.28f
                                                        }
                                                        .then(if (bgBlur > 0f) Modifier.blur((bgBlur * 0.5f).dp) else Modifier)
                                                )
                                            } else {
                                                AsyncImage(
                                                    model = bgFile,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .graphicsLayer {
                                                            scaleX = bgZoom
                                                            scaleY = bgZoom
                                                            translationX = bgPanX * 0.28f
                                                            translationY = bgPanY * 0.28f
                                                        }
                                                        .then(if (bgBlur > 0f) Modifier.blur((bgBlur * 0.5f).dp) else Modifier)
                                                )
                                            }
                                        }
                                        if (bgDim > 0f) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = bgDim))
                                            )
                                        }
                                    }
                                }

                                // Dialpad UI Elements inside Preview
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Top Sheet Handle
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp, bottom = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(percent = 50),
                                            color = if (hasCustomBg) (if (isBrightBg) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.6f)) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.size(width = 32.dp, height = 3.5.dp)
                                        ) {}
                                    }

                                    // Search Bar Row (Search field + Dismiss circular X button)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(30.dp),
                                            shape = RoundedCornerShape(18.dp),
                                            color = previewContainerBg,
                                            border = previewBorder
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Search,
                                                    contentDescription = null,
                                                    tint = previewIconTint.copy(alpha = 0.75f),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    "Search contacts...",
                                                    fontSize = 9.5.sp,
                                                    color = previewTextSecondary,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Circular Close Button (as on actual screen)
                                        Surface(
                                            shape = CircleShape,
                                            color = previewContainerBg,
                                            border = previewBorder,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = null,
                                                    tint = previewIconTint,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Sample Recent Contacts Card
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = previewContainerBg,
                                        border = previewBorder
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            // Item 1
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFFE91E63)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "A",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        "Account Info",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = previewTextPrimary,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        "*199#",
                                                        fontSize = 7.5.sp,
                                                        color = previewTextSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            // Item 2
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFFFF5722)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "S",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        "Sim Rupees",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = previewTextPrimary,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        "*111#",
                                                        fontSize = 7.5.sp,
                                                        color = previewTextSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    // Real Dialpad Card Mockup (faithfully replicating actual Dialpad screen)
                                    val customShapeIsCompact = isCustomButtons && IconShapeRegistry.parseShapeKeys(customShapePref).none {
                                        it == IconShapeRegistry.KEY_DEFAULT || it == IconShapeRegistry.KEY_SQUARE
                                    }
                                    val rowSpacingV = if (isGridButtons) 0.dp else (4f * heightScale * spacingHeightScale).coerceIn(0f, 12f).dp
                                    val baseGapH = if (isCircleButtons || customShapeIsCompact) 14f else 6f
                                    val gapH = if (isGridButtons) 0.dp else (baseGapH * spacingWidthScale).coerceIn(0f, 44f).dp
                                    val maxCellW = ((197f - gapH.value * 2f) / 3f).coerceAtLeast(14f)
                                    val keyH = if (isCircleButtons) {
                                        (26f * heightScale * minOf(buttonHeightScale, buttonWidthScale)).coerceIn(12f, minOf(38f, maxCellW)).dp
                                    } else {
                                        (26f * heightScale * buttonHeightScale).coerceIn(12f, 38f).dp
                                    }
                                    val rawKeyW = if (isCircleButtons || customShapeIsCompact) keyH.value else 58f * buttonWidthScale
                                    val keyW = rawKeyW.coerceIn(14f, maxCellW).dp
                                    val defaultKeyShape = if (isCircleButtons) CircleShape else RoundedCornerShape(13.dp)
                                    val letterScale = if (isCustomButtons) customLetterSizeScale else dialpadLetterSizeScale
                                    val bgScale = if (isCustomButtons) customBgShapeScale else 1.0f

                                    Surface(
                                        shape = if (isGridButtons) RectangleShape else RoundedCornerShape(24.dp),
                                        color = if (isGridButtons && hasCustomBg) Color.Transparent else previewContainerBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 6.dp,
                                                    end = 6.dp,
                                                    top = (5 * heightScale).dp,
                                                    bottom = (10 * heightScale).dp
                                                ),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(rowSpacingV)
                                        ) {
                                            // Typing Box with Backspace Button (matching real dialpad)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height((28 * heightScale).coerceIn(22f, 36f).dp)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(
                                                            if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.65f))
                                                            else MaterialTheme.colorScheme.surfaceContainer
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Text(
                                                            "1#",
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = previewTextPrimary
                                                        )
                                                        Text(
                                                            "|",
                                                            fontSize = 15.sp,
                                                            fontWeight = FontWeight.Normal,
                                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                        )
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(6.dp))

                                                // Backspace Button
                                                val backspaceKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, "Backspace") else IconShapeRegistry.KEY_DEFAULT
                                                val backspaceShape = if (isCustomButtons) IconShapeRegistry.resolveShape(backspaceKey, RoundedCornerShape(12.dp), 0.dp) else RoundedCornerShape(12.dp)
                                                val backspaceRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(backspaceKey)
                                                val backspaceBaseSize = (28 * heightScale).coerceIn(22f, 34f)
                                                val backspaceSize = (backspaceBaseSize * bgScale).coerceIn(14f, 34f).dp
                                                Surface(
                                                    shape = backspaceShape,
                                                    color = if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.70f)) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    border = previewBorder,
                                                    modifier = Modifier
                                                        .size(backspaceSize)
                                                        .then(if (backspaceRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.then(if (backspaceRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier)
                                                    ) {
                                                        Icon(
                                                            Icons.Outlined.Backspace,
                                                            contentDescription = null,
                                                            tint = previewIconTint,
                                                            modifier = Modifier.size((13f * letterScale).dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height((2 * heightScale).dp))

                                            // 4 Keypad Rows with actual Digits AND Sub-letters
                                            val keyData = listOf(
                                                listOf("1" to "", "2" to "ABC", "3" to "DEF"),
                                                listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
                                                listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
                                                listOf("*" to "", "0" to "+", "#" to "")
                                            )

                                            if (isGridButtons) {
                                                val gridDividerColor = if (hasCustomBg) {
                                                    if (isDark) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.45f)
                                                } else {
                                                    if (isDark) Color.White.copy(alpha = 0.45f) else Color(0xFF8E9299)
                                                }
                                                Column(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                                ) {
                                                    HorizontalDivider(color = gridDividerColor, thickness = 1.5.dp)
                                                    for (row in keyData) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().height(keyH),
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            row.forEachIndexed { colIndex, (digit, sub) ->
                                                                if (colIndex > 0) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .width(1.5.dp)
                                                                            .fillMaxHeight()
                                                                            .background(gridDividerColor)
                                                                    )
                                                                }
                                                                val showSub = sub.isNotBlank() && (showAlphabetsBelowNumbers || sub == "+")
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .fillMaxHeight(),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Column(
                                                                        modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp),
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        verticalArrangement = Arrangement.Center
                                                                    ) {
                                                                        Text(
                                                                            text = digit,
                                                                            fontSize = ((if (showSub) 12f else 16f) * letterScale).sp,
                                                                            fontWeight = if (showSub) FontWeight.SemiBold else FontWeight.Normal,
                                                                            color = previewKeyText,
                                                                            lineHeight = ((if (showSub) 12f else 16f) * letterScale).sp
                                                                        )
                                                                        if (showSub) {
                                                                            Text(
                                                                                text = sub,
                                                                                fontSize = (5.5f * letterScale).sp,
                                                                                fontWeight = FontWeight.SemiBold,
                                                                                letterSpacing = 0.4.sp,
                                                                                color = previewKeySubText,
                                                                                lineHeight = (6f * letterScale).sp
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        HorizontalDivider(color = gridDividerColor, thickness = 1.5.dp)
                                                    }
                                                }
                                            } else {
                                                for (row in keyData) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(gapH, Alignment.CenterHorizontally),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        for ((digit, sub) in row) {
                                                            val resolvedKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, digit) else IconShapeRegistry.KEY_DEFAULT
                                                            val btnShape = if (isCustomButtons) IconShapeRegistry.resolveShape(resolvedKey, defaultKeyShape, 0.dp) else defaultKeyShape
                                                            val shouldRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(resolvedKey)
                                                            val visualW = (if (shouldRotate) minOf(keyW.value, keyH.value) else keyW.value) * bgScale
                                                            val visualH = (if (shouldRotate) minOf(keyW.value, keyH.value) else keyH.value) * bgScale
                                                            val maxButtonW = maxCellW + (gapH.value * 0.4f).coerceAtMost(3f)
                                                            val effW = visualW.coerceIn(10f, maxButtonW).dp
                                                            val effH = visualH.coerceIn(10f, 38f).dp

                                                            Box(
                                                                modifier = Modifier
                                                                    .width(keyW)
                                                                    .height(maxOf(keyH, effH)),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Surface(
                                                                    shape = btnShape,
                                                                    color = previewKeyBg,
                                                                    border = previewBorder,
                                                                    modifier = Modifier
                                                                        .requiredSize(width = effW, height = effH)
                                                                        .then(if (shouldRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                                ) {
                                                                    val showSub = sub.isNotBlank() && (showAlphabetsBelowNumbers || sub == "+")
                                                                    Column(
                                                                        modifier = Modifier
                                                                            .fillMaxSize()
                                                                            .padding(horizontal = 2.dp)
                                                                            .then(if (shouldRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier),
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        verticalArrangement = Arrangement.Center
                                                                    ) {
                                                                        Text(
                                                                            text = digit,
                                                                            fontSize = ((if (showSub) 11.5f else 15.5f) * letterScale).sp,
                                                                            fontWeight = if (showSub) FontWeight.Bold else FontWeight.SemiBold,
                                                                            color = previewKeyText,
                                                                            lineHeight = ((if (showSub) 12f else 16f) * letterScale).sp
                                                                        )
                                                                        if (showSub) {
                                                                            Text(
                                                                                text = sub,
                                                                                fontSize = (5.5f * letterScale).sp,
                                                                                fontWeight = FontWeight.SemiBold,
                                                                                letterSpacing = 0.4.sp,
                                                                                color = previewKeySubText,
                                                                                lineHeight = (6f * letterScale).sp
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height((if (isGridButtons) 6 else 2 * heightScale.toInt()).dp))

                                            // Action Row (Add Contact, Call Button, Options/Spacer)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = if (isGridButtons) Arrangement.SpaceEvenly else Arrangement.spacedBy(gapH, Alignment.CenterHorizontally),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Add Contact Button
                                                if (isGridButtons) {
                                                    Box(
                                                        modifier = Modifier.size(keyH),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Outlined.PersonAdd,
                                                            contentDescription = null,
                                                            tint = previewIconTint,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    }
                                                } else {
                                                    val addKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, "Add Contact") else IconShapeRegistry.KEY_DEFAULT
                                                    val addShape = if (isCustomButtons) IconShapeRegistry.resolveShape(addKey, defaultKeyShape, 0.dp) else defaultKeyShape
                                                    val addRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(addKey)
                                                    val addW = (if (addRotate) minOf(keyW.value, keyH.value) else keyW.value) * bgScale
                                                    val addH = (if (addRotate) minOf(keyW.value, keyH.value) else keyH.value) * bgScale
                                                    val effAddW = addW.coerceIn(10f, maxCellW + (gapH.value * 0.4f).coerceAtMost(3f)).dp
                                                    val effAddH = addH.coerceIn(10f, 38f).dp
                                                    Box(
                                                        modifier = Modifier
                                                            .width(keyW)
                                                            .height(maxOf(keyH, effAddH)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Surface(
                                                            shape = addShape,
                                                            color = previewKeyBg,
                                                            border = previewBorder,
                                                            modifier = Modifier
                                                                .requiredSize(width = effAddW, height = effAddH)
                                                                .then(if (addRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                        ) {
                                                            Box(
                                                                contentAlignment = Alignment.Center,
                                                                modifier = Modifier.then(if (addRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier)
                                                            ) {
                                                                Icon(
                                                                    Icons.Outlined.PersonAdd,
                                                                    contentDescription = null,
                                                                    tint = previewIconTint,
                                                                    modifier = Modifier.size((13f * letterScale).dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                // Green Call Button (realistic call pill or custom shape)
                                                val callKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, "Call") else IconShapeRegistry.KEY_DEFAULT
                                                val defaultCallShape = if (isCircleButtons || isGridButtons) CircleShape else RoundedCornerShape(percent = 50)
                                                val callShape = if (isCustomButtons) IconShapeRegistry.resolveShape(callKey, defaultCallShape, 0.dp) else defaultCallShape
                                                val callRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(callKey)
                                                val baseCallW = if (isCircleButtons || isGridButtons) keyH.value else keyW.value
                                                val callW = (if (callRotate) minOf(baseCallW, keyH.value) else baseCallW) * bgScale
                                                val callH = (if (callRotate) minOf(baseCallW, keyH.value) else keyH.value) * bgScale
                                                val effCallW = callW.coerceIn(10f, maxCellW + (gapH.value * 0.4f).coerceAtMost(3f)).dp
                                                val effCallH = callH.coerceIn(10f, 38f).dp

                                                Box(
                                                    modifier = Modifier
                                                        .width(if (isCircleButtons || isGridButtons) keyH else keyW)
                                                        .height(maxOf(keyH, effCallH)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Surface(
                                                        shape = callShape,
                                                        color = if (isGridButtons) Color.White.copy(alpha = 0.35f) else Color(0xFF2E7D32),
                                                        shadowElevation = if (isGridButtons) 0.dp else 2.dp,
                                                        modifier = Modifier
                                                            .requiredSize(width = effCallW, height = effCallH)
                                                            .then(if (callRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier.then(if (callRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier)
                                                        ) {
                                                            Icon(
                                                                Icons.Filled.Call,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size((14f * letterScale).dp)
                                                            )
                                                        }
                                                    }
                                                }

                                                // Right item: Spacer for Grid, or Spacer
                                                if (isGridButtons) {
                                                    Spacer(modifier = Modifier.size(keyH))
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .width(keyW)
                                                            .height(keyH)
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
                }
            }
        }

        val settingsSections: @Composable () -> Unit = {

            // ── SLIDER CONTAINER: NUMBERPAD HEIGHT ──────────────────────────
            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    Text(
                        "Number Pad Height",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF2196F3).copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.Height,
                                            contentDescription = null,
                                            tint = Color(0xFF2196F3),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            "Dialpad Container Height",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            "Scale dialpad buttons and container",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                // Reset button on top right corner of the container with icon only
                                IconButton(
                                    onClick = {
                                        heightScale = 1.0f
                                        prefs.setFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, 1.0f)
                                    },
                                    enabled = heightScale != 1.0f,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.RestartAlt,
                                        contentDescription = "Reset height to 100%",
                                        tint = if (heightScale != 1.0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        val newScale = (((heightScale * 100f).roundToInt() - 1) / 100f).coerceIn(0.80f, 1.30f)
                                        heightScale = newScale
                                        prefs.setFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, newScale)
                                    },
                                    enabled = heightScale > 0.80f,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease height by 1%", modifier = Modifier.size(16.dp))
                                }

                                Slider(
                                    value = heightScale,
                                    onValueChange = {
                                        val rounded = (it * 100f).roundToInt() / 100f
                                        heightScale = rounded
                                        prefs.setFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, rounded)
                                    },
                                    valueRange = 0.80f..1.30f,
                                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                                )

                                IconButton(
                                    onClick = {
                                        val newScale = (((heightScale * 100f).roundToInt() + 1) / 100f).coerceIn(0.80f, 1.30f)
                                        heightScale = newScale
                                        prefs.setFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, newScale)
                                    },
                                    enabled = heightScale < 1.30f,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase height by 1%", modifier = Modifier.size(16.dp))
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${(heightScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── SLIDER CONTAINER: ICON SPACING & BUTTON SIZE ────────────────
            RivoAnimatedSection(delayMs = 50L) {
                Column {
                    Text(
                        "Button Spacing & Size",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val isAnySpacingOrSizeModified = if (isCustomButtons) {
                                iconSpacingHeight != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                iconSpacingWidth != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                customLetterSize != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                customBgShapeSize != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                            } else {
                                dialpadLetterSize != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                iconSpacingHeight != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                iconSpacingWidth != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                buttonHeight != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT ||
                                buttonWidth != PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { isSpacingExpanded = !isSpacingExpanded },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color(0xFF009688).copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.Tune,
                                            contentDescription = null,
                                            tint = Color(0xFF009688),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            "Spacing & Button Dimensions",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            if (isCustomButtons) "Adjust spacing, letter size & shape size"
                                            else "Adjust letter size, gaps and button size",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                if (isSpacingExpanded) {
                                    IconButton(
                                        onClick = {
                                            iconSpacingHeight = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                            iconSpacingWidth = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                            prefs.setDialpadIconSpacingHeight(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                            prefs.setDialpadIconSpacingWidth(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                            if (isCustomButtons) {
                                                customLetterSize = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                                customBgShapeSize = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                                prefs.setDialpadCustomLetterSize(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                                prefs.setDialpadCustomBgShapeSize(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                            } else {
                                                dialpadLetterSize = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                                buttonHeight = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                                buttonWidth = PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT
                                                prefs.setDialpadLetterSize(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                                prefs.setDialpadButtonHeight(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                                prefs.setDialpadButtonWidth(PreferenceManager.DEFAULT_DIALPAD_SLIDER_PERCENT)
                                            }
                                        },
                                        enabled = isAnySpacingOrSizeModified,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.RestartAlt,
                                            contentDescription = "Reset spacing and button size to 50%",
                                            tint = if (isAnySpacingOrSizeModified) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { isSpacingExpanded = !isSpacingExpanded },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpacingExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (isSpacingExpanded) "Collapse" else "Expand",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            AnimatedVisibility(visible = isSpacingExpanded) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(modifier = Modifier.height(14.dp))

                                    if (!isCustomButtons) {
                                        DialpadPercentSliderRow(
                                            label = "Letter Size",
                                            value = dialpadLetterSize,
                                            minValue = 0.10f,
                                            maxValue = 1.0f,
                                            onValueChange = {
                                                dialpadLetterSize = it
                                                prefs.setDialpadLetterSize(it)
                                            }
                                        )

                                        HorizontalDivider(
                                            modifier = Modifier.padding(vertical = 14.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        )
                                    }

                                    DialpadPercentSliderRow(
                                        label = "Icon Spacing (Height)",
                                        value = iconSpacingHeight,
                                        minValue = 0.0f,
                                        maxValue = 1.0f,
                                        onValueChange = {
                                            iconSpacingHeight = it
                                            prefs.setDialpadIconSpacingHeight(it)
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    DialpadPercentSliderRow(
                                        label = "Icon Spacing (Width)",
                                        value = iconSpacingWidth,
                                        minValue = 0.0f,
                                        maxValue = 1.0f,
                                        onValueChange = {
                                            iconSpacingWidth = it
                                            prefs.setDialpadIconSpacingWidth(it)
                                        }
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 14.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )

                                    if (isCustomButtons) {
                                        DialpadPercentSliderRow(
                                            label = "Letter Size",
                                            value = customLetterSize,
                                            minValue = 0.10f,
                                            maxValue = 1.0f,
                                            onValueChange = {
                                                customLetterSize = it
                                                prefs.setDialpadCustomLetterSize(it)
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        DialpadPercentSliderRow(
                                            label = "Button Background Shape",
                                            value = customBgShapeSize,
                                            minValue = 0.10f,
                                            maxValue = 1.0f,
                                            onValueChange = {
                                                customBgShapeSize = it
                                                prefs.setDialpadCustomBgShapeSize(it)
                                            }
                                        )
                                    } else {
                                        DialpadPercentSliderRow(
                                            label = "Button Height",
                                            value = buttonHeight,
                                            minValue = 0.10f,
                                            maxValue = 1.0f,
                                            onValueChange = {
                                                buttonHeight = it
                                                prefs.setDialpadButtonHeight(it)
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(10.dp))

                                        DialpadPercentSliderRow(
                                            label = "Button Width",
                                            value = buttonWidth,
                                            minValue = 0.10f,
                                            maxValue = 1.0f,
                                            onValueChange = {
                                                buttonWidth = it
                                                prefs.setDialpadButtonWidth(it)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── BUTTONS STYLE CONTAINER ─────────────────────────────────────
            RivoAnimatedSection(delayMs = 60L) {
                Column {
                    Text(
                        "Buttons Style",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Button Style",
                            supporting = when (buttonStyle) {
                                PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE -> "Circular buttons"
                                PreferenceManager.DIALPAD_BUTTON_STYLE_GRID -> "Grid"
                                PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM -> "Custom (${IconShapeRegistry.getDisplayLabel(customShapePref, customShapeAnimate)})"
                                else -> "Default"
                            },
                            leadingIcon = Icons.Outlined.GridView,
                            iconContainerColor = Color(0xFF9C27B0),
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = { showButtonStyleDialog = true }
                        )
                        if (isCustomButtons) {
                            CardDivider()
                            RivoListItem(
                                headline = "Button Shapes and Size",
                                supporting = "Customize button shape, rotation & letter size",
                                leadingIcon = Icons.Outlined.Category,
                                iconContainerColor = Color(0xFF00BCD4),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { navigator.navigate(DialpadButtonShapesScreenDestination) }
                            )
                        }
                        CardDivider()
                        RivoSwitchListItem(
                            headline = "Alphabets Below Numbers",
                            supporting = "Show alphabet letters (ABC, DEF...) below numbers on dialpad",
                            leadingIcon = Icons.Default.TextFields,
                            iconContainerColor = Color(0xFF673AB7),
                            checked = showAlphabetsBelowNumbers,
                            onCheckedChange = {
                                showAlphabetsBelowNumbers = it
                                prefs.setDialpadShowAlphabets(it)
                            }
                        )
                    }
                }
            }

            // ── CUSTOM BACKGROUND CONTAINER ─────────────────────────────────
            RivoAnimatedSection(delayMs = 80L) {
                Column {
                    Text(
                        "Custom Background",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        val bgLabel = when (bgType) {
                            "wallpaper" -> "Device Wallpaper"
                            "picture" -> "Custom Picture"
                            "video" -> "Custom Video"
                            else -> "None (Default)"
                        }

                        RivoListItem(
                            headline = "Dialpad Background",
                            supporting = "Currently: $bgLabel",
                            leadingIcon = Icons.Outlined.Wallpaper,
                            iconContainerColor = Color(0xFF9C27B0),
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = { showOptionsPopup = true }
                        )

                        if (hasCustomBg) {
                            HorizontalDivider(
                                Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (bgType != "wallpaper") {
                                    OutlinedButton(
                                        onClick = {
                                            bgFile?.let { file ->
                                                editorMediaState = Triple(file, bgType == "video", bgType)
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
                                        Text("Edit / Adjust")
                                    }
                                }

                                Button(
                                    onClick = {
                                        bgType = "none"
                                        prefs.setString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none")
                                        prefs.setString(PreferenceManager.KEY_DIALPAD_BG_PATH, "")
                                        BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                                        Toast.makeText(context, "Default background restored", Toast.LENGTH_SHORT).show()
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
                                    Text("Remove")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isPreviewLocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = padding.calculateTopPadding())
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp)
                ) {
                    previewSection()
                }
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    settingsSections()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = padding.calculateTopPadding())
                    .verticalScroll(scrollState)
                    .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                previewSection()
                settingsSections()
            }
        }
    }

    // Background Option Popup
    if (showOptionsPopup) {
        CustomBackgroundOptionsPopup(
            target = CustomBackgroundTarget.DIALPAD,
            currentType = bgType,
            dialogTitle = "Choose Dialpad Background",
            dialogSubtitle = "Personalise the dialpad with wallpaper, photo, or video",
            noneSubtitle = "Default solid dialpad theme",
            onDismiss = { showOptionsPopup = false },
            onSelectNone = {
                bgType = "none"
                prefs.setString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none")
                prefs.setString(PreferenceManager.KEY_DIALPAD_BG_PATH, "")
                prefs.setFloat(PreferenceManager.KEY_DIALPAD_BG_LUMINANCE, -1f)
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, "Default background applied", Toast.LENGTH_SHORT).show()
                showOptionsPopup = false
            },
            onSelectWallpaper = {
                bgType = "wallpaper"
                bgPath = ""
                prefs.setString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "wallpaper")
                prefs.setString(PreferenceManager.KEY_DIALPAD_BG_PATH, "")
                prefs.setFloat(PreferenceManager.KEY_DIALPAD_BG_LUMINANCE, -1f)
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, "Current device wallpaper applied", Toast.LENGTH_SHORT).show()
                showOptionsPopup = false
            },
            onOpenEditor = { file, isVideo, type ->
                editorMediaState = Triple(file, isVideo, type)
                showOptionsPopup = false
            }
        )
    }

    // Media Editor Dialog (Zoom, Pan, Dim, Blur, Speed)
    editorMediaState?.let { (file, isVideo, type) ->
        CustomBackgroundEditorDialog(
            target = CustomBackgroundTarget.DIALPAD,
            mediaFile = file,
            isVideo = isVideo,
            bgType = type,
            prefixOverride = "dialpad",
            initialZoom = bgZoom,
            initialPanX = bgPanX,
            initialPanY = bgPanY,
            initialDim = bgDim,
            initialBlur = bgBlur,
            initialVideoSpeed = bgVideoSpeed,
            onDismiss = {
                scope.launch(Dispatchers.IO) {
                    BackgroundMediaManager.cleanupFileIfInCache(context, file)
                }
                editorMediaState = null
            },
            onSaveSuccess = {
                bgType = type
                bgPath = prefs.getString(PreferenceManager.KEY_DIALPAD_BG_PATH, "") ?: ""
                bgZoom = prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_ZOOM, 1f)
                bgPanX = prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_PAN_X, 0f)
                bgPanY = prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_PAN_Y, 0f)
                bgDim = prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_DIM, 0f)
                bgBlur = prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_BLUR, 0f)
                bgVideoSpeed = prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_VIDEO_SPEED, 1.0f)
                editorMediaState = null
                BackgroundMediaManager.autoCleanInBackground(context, prefs)
            }
        )
    }

    if (showButtonStyleDialog) {
        AlertDialog(
            onDismissRequest = { showButtonStyleDialog = false },
            icon = { Icon(Icons.Outlined.GridView, null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Button Style") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_SQUIRCLE, "Default", "Standard rounded buttons"),
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE, "Circular buttons", "Circle buttons on dialpad"),
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_GRID, "Grid", "Divider grid dialpad layout"),
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM, "Custom", "Customize button shapes, rotation & letter size")
                    ).forEach { (key, label, desc) ->
                        val isSelected = buttonStyle == key
                        val selectStyle: () -> Unit = {
                            buttonStyle = key
                            prefs.setDialpadButtonStyle(key)
                            showButtonStyleDialog = false
                            if (key == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM) {
                                navigator.navigate(DialpadButtonShapesScreenDestination)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth().clickable { selectStyle() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                                else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                                else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                RadioButton(
                                    selected = isSelected,
                                    onClick = selectStyle
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showButtonStyleDialog = false }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun DialpadPercentSliderRow(
    label: String,
    value: Float,
    minValue: Float,
    maxValue: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${(value * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val next = (((value * 100f).roundToInt() - 1) / 100f).coerceIn(minValue, maxValue)
                    onValueChange(next)
                },
                enabled = value > minValue,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label by 1%", modifier = Modifier.size(16.dp))
            }

            Slider(
                value = value,
                onValueChange = {
                    val rounded = ((it * 100f).roundToInt() / 100f).coerceIn(minValue, maxValue)
                    onValueChange(rounded)
                },
                valueRange = minValue..maxValue,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            )

            IconButton(
                onClick = {
                    val next = (((value * 100f).roundToInt() + 1) / 100f).coerceIn(minValue, maxValue)
                    onValueChange(next)
                },
                enabled = value < maxValue,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label by 1%", modifier = Modifier.size(16.dp))
            }
        }
    }
}
