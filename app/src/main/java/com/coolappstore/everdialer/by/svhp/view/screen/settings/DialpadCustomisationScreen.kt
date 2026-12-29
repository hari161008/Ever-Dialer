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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Customise Dialpad",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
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
            // ── TOP CONTAINER: REAL 1:1 PROPORTIONAL PREVIEW OF DIALPAD SCREEN ──
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 4.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Preview"),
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

                // Real screen dimensions scaled uniformly so preview proportions match the actual dialpad 1:1
                val configuration = LocalConfiguration.current
                val rawW = configuration.screenWidthDp.toFloat().coerceAtLeast(320f)
                val rawH = configuration.screenHeightDp.toFloat().coerceAtLeast(560f)
                val frameW = minOf(rawW, rawH)
                val frameH = maxOf(rawW, rawH)
                val targetPreviewH = minOf(345f, frameH * 0.40f)
                val previewScale = minOf(178f / frameW, targetPreviewH / frameH)
                val currentDensity = LocalDensity.current

                // Smooth diffused ambient + key shadow (no stepped concentric bands or RenderNode lag)
                Box(
                    modifier = Modifier
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .drawBehind {
                            val baseCorner = (44f * previewScale).dp.toPx()
                            val canvas = drawContext.canvas.nativeCanvas
                            val keyPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                color = android.graphics.Color.argb(46, 0, 0, 0)
                                maskFilter = android.graphics.BlurMaskFilter(14.dp.toPx(), android.graphics.BlurMaskFilter.Blur.NORMAL)
                            }
                            val ambientPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                color = android.graphics.Color.argb(24, 0, 0, 0)
                                maskFilter = android.graphics.BlurMaskFilter(6.dp.toPx(), android.graphics.BlurMaskFilter.Blur.NORMAL)
                            }
                            val keyRect = android.graphics.RectF(
                                0f,
                                5.dp.toPx(),
                                size.width,
                                size.height + 5.dp.toPx()
                            )
                            val ambientRect = android.graphics.RectF(
                                0f,
                                1.5.dp.toPx(),
                                size.width,
                                size.height + 1.5.dp.toPx()
                            )
                            canvas.drawRoundRect(keyRect, baseCorner, baseCorner, keyPaint)
                            canvas.drawRoundRect(ambientRect, baseCorner, baseCorner, ambientPaint)
                        }
                ) {
                    CompositionLocalProvider(
                        LocalDensity provides Density(
                            density = currentDensity.density * previewScale,
                            fontScale = currentDensity.fontScale
                        )
                    ) {
                        Card(
                            modifier = Modifier
                                .width(frameW.dp)
                                .height(frameH.dp),
                            shape = RoundedCornerShape(44.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(3.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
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
                                                        modifier = Modifier.padding(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Wallpaper,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(64.dp),
                                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                        )
                                                        Spacer(modifier = Modifier.height(12.dp))
                                                        Text(
                                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Device Wallpaper"),
                                                            style = MaterialTheme.typography.titleMedium,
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
                                                            translationX = bgPanX
                                                            translationY = bgPanY
                                                        }
                                                        .then(if (bgBlur > 0f) Modifier.blur(bgBlur.dp) else Modifier)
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
                                                            translationX = bgPanX
                                                            translationY = bgPanY
                                                        }
                                                        .then(if (bgBlur > 0f) Modifier.blur(bgBlur.dp) else Modifier)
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

                                // Real Dialpad Screen UI at true screen dimensions (frameW x frameH)
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Top Sheet Handle
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 6.dp, bottom = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(percent = 50),
                                            color = if (hasCustomBg) (if (isBrightBg) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.6f)) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.size(width = 48.dp, height = 5.dp)
                                        ) {}
                                    }

                                    // Search Bar Row (Search field + Dismiss circular X button)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp),
                                            shape = RoundedCornerShape(26.dp),
                                            color = previewContainerBg,
                                            border = previewBorder
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Search,
                                                    contentDescription = null,
                                                    tint = previewIconTint.copy(alpha = 0.75f),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Search contacts..."),
                                                    fontSize = 15.sp,
                                                    color = previewTextSecondary,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Surface(
                                            shape = CircleShape,
                                            color = previewContainerBg,
                                            border = previewBorder,
                                            modifier = Modifier.size(50.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = null,
                                                    tint = previewIconTint,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Sample Recent Contacts Card
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(24.dp),
                                        color = previewContainerBg,
                                        border = previewBorder
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(42.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(Color(0xFFE91E63)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "A",
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Account Info"),
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = previewTextPrimary,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        "*199#",
                                                        fontSize = 12.5.sp,
                                                        color = previewTextSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(42.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(Color(0xFFFF5722)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        "S",
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Sim Rupees"),
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = previewTextPrimary,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        "*111#",
                                                        fontSize = 12.5.sp,
                                                        color = previewTextSecondary,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.weight(1f))

                                    // ── Exact 1:1 Dialpad Layout Matching DIalpad.kt ──
                                    val availableWidth = frameW - 16f
                                    val availableRowWidth = (availableWidth - 12f).coerceAtLeast(160f)
                                    val customShapeIsCompact = isCustomButtons && IconShapeRegistry.parseShapeKeys(customShapePref).none {
                                        it == IconShapeRegistry.KEY_DEFAULT || it == IconShapeRegistry.KEY_SQUARE
                                    }
                                    val screenHeightScale = if (frameH < 580f) (frameH / 580f).coerceIn(0.78f, 1.0f) else 1.0f
                                    val screenProgress = ((frameH - 700f) / 260f).coerceIn(0f, 1f)
                                    val baseScreenKeyH = (if (isCircleButtons) {
                                        (62f + 6f * screenProgress) * screenHeightScale
                                    } else {
                                        (59f + 7f * screenProgress) * screenHeightScale
                                    }) * heightScale
                                    val calculatedKeyH = baseScreenKeyH * buttonHeightScale
                                    val baseKeyHeight = calculatedKeyH.coerceIn(24f, 102f).dp
                                    val scaleFactor = (baseScreenKeyH / 59f).coerceIn(0.85f, 1.35f)

                                    val standardKeySpacingBase = ((6.dp * scaleFactor).coerceIn(5.dp, 8.dp) * heightScale)
                                    val standardKeySpacingV = (standardKeySpacingBase.value * spacingHeightScale).coerceIn(0f, 36f).dp
                                    val maxSpacingH = ((availableRowWidth - 84f) / 2f).coerceAtLeast(0f)
                                    val standardKeySpacingH = (standardKeySpacingBase.value * spacingWidthScale).coerceIn(0f, maxSpacingH).dp

                                    val maxAllowedKeyW = ((availableRowWidth - standardKeySpacingH.value * 2f) / 3f).coerceAtLeast(24f)
                                    val defaultStandardKeyW = ((availableRowWidth - standardKeySpacingBase.value * 2f) / 3f).coerceAtLeast(40f) * 0.90f
                                    val standardKeyWidth = if (isGridButtons) {
                                        (availableRowWidth / 3f).dp
                                    } else {
                                        (defaultStandardKeyW.coerceIn(80f, 112f) * buttonWidthScale).coerceIn(24f, maxAllowedKeyW).dp
                                    }

                                    val circleSpacingV = (((8.dp * scaleFactor).coerceIn(6.dp, 10.dp) * heightScale).value * spacingHeightScale).coerceIn(0f, 36f).dp
                                    val maxCircleDiameterFromW = ((availableRowWidth - 48f) / 3f).coerceAtLeast(48f)
                                    val baseCircleDiameter = (minOf(62f + 6f * screenProgress, maxCircleDiameterFromW) * screenHeightScale * heightScale).coerceIn(44f, 76f)
                                    val circleDiameter = (baseCircleDiameter * minOf(buttonWidthScale, buttonHeightScale)).coerceIn(24f, maxAllowedKeyW).dp

                                    val circleSpacingH = run {
                                        val baseDia = if (customShapeIsCompact) baseKeyHeight.value else baseCircleDiameter
                                        val targetDia = if (customShapeIsCompact) baseKeyHeight.value else circleDiameter.value
                                        val remainingForGaps = (availableRowWidth - (baseDia * 3f) - 48f).coerceAtLeast(24f)
                                        val baseGap = (remainingForGaps / 2f).coerceIn(16f, 32f)
                                        (baseGap * spacingWidthScale).coerceIn(0f, ((availableRowWidth - targetDia * 3f) / 2f).coerceAtLeast(0f)).dp
                                    }

                                    val effectiveKeySpacingV = if (isGridButtons) 0.dp else if (isCircleButtons) circleSpacingV else standardKeySpacingV
                                    val effectiveKeySpacingH = if (isGridButtons) 0.dp else if (isCircleButtons || customShapeIsCompact) circleSpacingH else standardKeySpacingH
                                    val keyWidth = when {
                                        isCircleButtons -> circleDiameter
                                        customShapeIsCompact -> baseKeyHeight.coerceAtMost(maxAllowedKeyW.dp)
                                        else -> standardKeyWidth
                                    }
                                    val keyHeight = if (isCircleButtons) circleDiameter else baseKeyHeight
                                    val callH = if (isCircleButtons || isGridButtons) minOf(keyWidth, keyHeight) else keyHeight
                                    val letterScale = if (isCustomButtons) customLetterSizeScale else dialpadLetterSizeScale
                                    val bgScale = if (isCustomButtons) customBgShapeScale else 1.0f

                                    Surface(
                                        shape = if (isGridButtons) RectangleShape else RoundedCornerShape(32.dp),
                                        color = if (isGridButtons && hasCustomBg) Color.Transparent else previewContainerBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    start = 6.dp,
                                                    end = 6.dp,
                                                    top = ((8 * scaleFactor).coerceIn(6f, 10f) * heightScale).dp,
                                                    bottom = ((16 * scaleFactor).coerceIn(12f, 20f) * heightScale).dp
                                                ),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(effectiveKeySpacingV)
                                        ) {
                                            // Typing Box + Backspace Header Row (matching DIalpad.kt)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val backspaceSpace = (56 * scaleFactor).coerceIn(44f, 60f).dp
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(end = backspaceSpace)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .defaultMinSize(minHeight = ((46 * scaleFactor).coerceIn(40f, 48f) * (0.85f + 0.15f * heightScale)).dp)
                                                            .clip(RoundedCornerShape(24.dp))
                                                            .background(
                                                                if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.65f))
                                                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.30f)
                                                            )
                                                            .padding(vertical = (5 * scaleFactor).coerceIn(4f, 6f).dp, horizontal = 14.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(
                                                                "1#",
                                                                fontSize = (28 * scaleFactor).coerceIn(22f, 34f).sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = previewTextPrimary
                                                            )
                                                            Text(
                                                                "|",
                                                                fontSize = (28 * scaleFactor).coerceIn(22f, 34f).sp,
                                                                fontWeight = FontWeight.Normal,
                                                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                                                            )
                                                        }
                                                    }
                                                }

                                                // Backspace Button (matching BackspaceActionButton)
                                                val backspaceKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, "Backspace") else IconShapeRegistry.KEY_DEFAULT
                                                val backspaceShape = if (isCustomButtons) IconShapeRegistry.resolveShape(backspaceKey, RoundedCornerShape(24.dp), 0.dp) else RoundedCornerShape(24.dp)
                                                val backspaceRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(backspaceKey)
                                                val backspaceBaseSize = (48 * scaleFactor).coerceIn(42f, 52f).dp
                                                val backspaceSize = if (isCustomButtons) {
                                                    (backspaceBaseSize * bgScale).coerceIn(18.dp, minOf(backspaceBaseSize, 54.dp))
                                                } else backspaceBaseSize

                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.CenterEnd)
                                                        .padding(end = 4.dp)
                                                        .size(backspaceBaseSize),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Surface(
                                                        shape = backspaceShape,
                                                        color = if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.70f)) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        border = previewBorder,
                                                        modifier = Modifier
                                                            .requiredSize(backspaceSize)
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
                                                                modifier = Modifier.size(24.dp * letterScale)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(((6 * scaleFactor).coerceIn(4f, 10f) * heightScale).dp))

                                            // 4 Keypad Rows with exact DIalpad.kt font and button formulas
                                            val previewLang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
                                            val previewSubKeys = remember(previewLang) {
                                                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.dialpadSubKeys(previewLang)
                                            }
                                            val keyData = listOf(
                                                listOf("1" to "", "2" to (previewSubKeys["2"] ?: "ABC"), "3" to (previewSubKeys["3"] ?: "DEF")),
                                                listOf("4" to (previewSubKeys["4"] ?: "GHI"), "5" to (previewSubKeys["5"] ?: "JKL"), "6" to (previewSubKeys["6"] ?: "MNO")),
                                                listOf("7" to (previewSubKeys["7"] ?: "PQRS"), "8" to (previewSubKeys["8"] ?: "TUV"), "9" to (previewSubKeys["9"] ?: "WXYZ")),
                                                listOf("*" to "", "0" to "+", "#" to "")
                                            )

                                            if (isGridButtons) {
                                                val gridDividerColor = if (hasCustomBg) {
                                                    if (isBrightBg) Color.Black.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.50f)
                                                } else {
                                                    if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.70f)
                                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                                }
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 4.dp)
                                                ) {
                                                    HorizontalDivider(color = gridDividerColor, thickness = 1.5.dp)
                                                    for (row in keyData) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(baseKeyHeight),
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
                                                                val isStar = digit == "*"
                                                                val isPlusSub = sub.trim() == "+"
                                                                val showSub = sub.isNotBlank() && (showAlphabetsBelowNumbers || isPlusSub)
                                                                val baseMainSize = if (showSub) 32f else 38f
                                                                val baseSubSize = if (isPlusSub) 11.5f else 9.5f
                                                                val maxContentH = (baseKeyHeight.value - (if (letterScale > 1.0f) 4f else 14f)).coerceAtLeast(10f)
                                                                val targetMainH = baseMainSize * scaleFactor * letterScale
                                                                val targetSubH = baseSubSize * scaleFactor * letterScale
                                                                val renderedTotalH = targetMainH + (if (showSub) targetSubH else 0f) + (if (showSub) 1f else 0f)
                                                                val fitRatio = if (renderedTotalH > maxContentH) (maxContentH / renderedTotalH).coerceIn(0.45f, 1.0f) else 1.0f
                                                                val finalMainSp = (targetMainH * fitRatio).coerceAtLeast(6f).sp
                                                                val finalSubSp = (targetSubH * fitRatio).coerceAtLeast(4f).sp

                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .fillMaxHeight(),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Column(
                                                                        modifier = Modifier
                                                                            .fillMaxSize()
                                                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        verticalArrangement = Arrangement.Center
                                                                    ) {
                                                                        Text(
                                                                            text = digit,
                                                                            fontSize = finalMainSp,
                                                                            fontWeight = if (isStar) FontWeight.SemiBold else (if (!showSub) FontWeight.Normal else FontWeight.Medium),
                                                                            color = previewTextPrimary,
                                                                            lineHeight = finalMainSp,
                                                                            maxLines = 1,
                                                                            softWrap = false
                                                                        )
                                                                        if (showSub) {
                                                                            Spacer(modifier = Modifier.height(1.dp))
                                                                            Text(
                                                                                text = sub,
                                                                                fontSize = finalSubSp,
                                                                                fontWeight = if (isPlusSub) FontWeight.Bold else FontWeight.Normal,
                                                                                letterSpacing = if (isPlusSub) 0.sp else 0.4.sp,
                                                                                color = previewTextPrimary.copy(alpha = 0.75f),
                                                                                lineHeight = finalSubSp,
                                                                                maxLines = 1,
                                                                                softWrap = false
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
                                                val defaultKeyCorner = minOf(keyHeight / 2, 26.dp)
                                                val defaultKeyShape = if (isCircleButtons) CircleShape else RoundedCornerShape(defaultKeyCorner)
                                                for (row in keyData) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(effectiveKeySpacingH, Alignment.CenterHorizontally),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        for ((digit, sub) in row) {
                                                            val resolvedKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, digit) else IconShapeRegistry.KEY_DEFAULT
                                                            val btnShape = if (isCustomButtons) IconShapeRegistry.resolveShape(resolvedKey, RoundedCornerShape(defaultKeyCorner), 0.dp) else defaultKeyShape
                                                            val shouldRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(resolvedKey)
                                                            val maxCustomW = keyWidth + maxOf(4.dp, effectiveKeySpacingH * 0.85f)
                                                            val rawCustomW = (keyWidth * bgScale).coerceIn(18.dp, maxCustomW)
                                                            val rawCustomH = (keyHeight * bgScale).coerceIn(18.dp, 98.dp)
                                                            val customSq = (minOf(keyWidth, keyHeight) * bgScale).coerceIn(18.dp, minOf(maxCustomW, 98.dp))
                                                            val effW = when {
                                                                isCustomButtons -> if (shouldRotate) customSq else rawCustomW
                                                                isCircleButtons -> minOf(keyWidth, keyHeight)
                                                                else -> keyWidth
                                                            }
                                                            val effH = when {
                                                                isCustomButtons -> if (shouldRotate) customSq else rawCustomH
                                                                isCircleButtons -> minOf(keyWidth, keyHeight)
                                                                else -> keyHeight
                                                            }

                                                            val isStar = digit == "*"
                                                            val isPlusSub = sub.trim() == "+"
                                                            val showSub = sub.isNotBlank() && (showAlphabetsBelowNumbers || isPlusSub)
                                                            val baseMainSize = if (isStar) {
                                                                if (isCircleButtons) (if (showSub) 32f else 38f) else (if (showSub) 28f else 35f)
                                                            } else {
                                                                if (isCircleButtons) (if (showSub) 28f else 36f) else (if (showSub) 25f else 34f)
                                                            }
                                                            val baseSubSize = if (isPlusSub) 11.5f else 9.5f
                                                            val maxContentH = (effH.value - (if (letterScale > 1.0f || isCustomButtons) 4f else 14f)).coerceAtLeast(10f)
                                                            val targetMainH = baseMainSize * scaleFactor * letterScale
                                                            val targetSubH = baseSubSize * scaleFactor * letterScale
                                                            val renderedTotalH = targetMainH + (if (showSub) targetSubH else 0f) + (if (showSub) 1f else 0f)
                                                            val fitRatio = if (renderedTotalH > maxContentH) (maxContentH / renderedTotalH).coerceIn(0.45f, 1.0f) else 1.0f
                                                            val finalMainSp = (targetMainH * fitRatio).coerceAtLeast(6f).sp
                                                            val finalSubSp = (targetSubH * fitRatio).coerceAtLeast(4f).sp

                                                            Box(
                                                                modifier = if (isCustomButtons) {
                                                                    Modifier.width(keyWidth).height(maxOf(keyHeight, effH))
                                                                } else {
                                                                    Modifier.size(width = effW, height = effH)
                                                                },
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Surface(
                                                                    shape = btnShape,
                                                                    color = previewKeyBg,
                                                                    border = previewBorder,
                                                                    modifier = (if (isCustomButtons) {
                                                                        Modifier.requiredSize(width = effW, height = effH)
                                                                    } else {
                                                                        Modifier.size(width = effW, height = effH)
                                                                    }).then(if (shouldRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                                ) {
                                                                    Column(
                                                                        modifier = Modifier
                                                                            .fillMaxSize()
                                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                                            .then(if (shouldRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier),
                                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                                        verticalArrangement = Arrangement.Center
                                                                    ) {
                                                                        Text(
                                                                            text = digit,
                                                                            fontSize = finalMainSp,
                                                                            fontWeight = if (isStar) FontWeight.SemiBold else (if (!showSub) FontWeight.Normal else FontWeight.Medium),
                                                                            color = previewKeyText,
                                                                            lineHeight = finalMainSp,
                                                                            maxLines = 1,
                                                                            softWrap = false
                                                                        )
                                                                        if (showSub) {
                                                                            Spacer(modifier = Modifier.height(1.dp))
                                                                            Text(
                                                                                text = sub,
                                                                                fontSize = finalSubSp,
                                                                                fontWeight = if (isPlusSub) FontWeight.Bold else FontWeight.Normal,
                                                                                letterSpacing = if (isPlusSub) 0.sp else 0.4.sp,
                                                                                color = previewKeySubText,
                                                                                lineHeight = finalSubSp,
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
                                            }

                                            if (isGridButtons) {
                                                Spacer(modifier = Modifier.height((16.dp * scaleFactor).coerceIn(12.dp, 24.dp)))
                                            }

                                            // Action Row (Add Contact, Call Button, Spacer) matching DIalpad.kt
                                            val actionMaxCustomW = keyWidth + maxOf(4.dp, effectiveKeySpacingH * 0.85f)
                                            val actionRowMinH = if (isCustomButtons && bgScale > 1.0f) {
                                                (callH * bgScale).coerceAtMost(98.dp)
                                            } else callH

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = actionRowMinH),
                                                horizontalArrangement = if (isGridButtons) Arrangement.SpaceEvenly else Arrangement.spacedBy(effectiveKeySpacingH, Alignment.CenterHorizontally),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Add Contact Button
                                                if (isGridButtons) {
                                                    Box(
                                                        modifier = Modifier.size(callH),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            Icons.Default.PersonAdd,
                                                            contentDescription = null,
                                                            tint = previewIconTint,
                                                            modifier = Modifier.size(28.dp * letterScale)
                                                        )
                                                    }
                                                } else {
                                                    val addKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, "Add Contact") else IconShapeRegistry.KEY_DEFAULT
                                                    val addShape = if (isCustomButtons) IconShapeRegistry.resolveShape(addKey, RoundedCornerShape(28.dp), 0.dp) else (if (isCircleButtons) CircleShape else RoundedCornerShape(28.dp))
                                                    val addRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(addKey)
                                                    val effAddW = if (isCustomButtons) (keyWidth * bgScale).coerceIn(18.dp, actionMaxCustomW) else (if (isCircleButtons) minOf(keyWidth, callH) else keyWidth)
                                                    val effAddH = if (isCustomButtons) (callH * bgScale).coerceIn(18.dp, 98.dp) else (if (isCircleButtons) minOf(keyWidth, callH) else callH)
                                                    val addSq = minOf(effAddW, effAddH)

                                                    Box(
                                                        modifier = Modifier.width(keyWidth).height(callH),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Surface(
                                                            shape = addShape,
                                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                            border = previewBorder,
                                                            modifier = (if (isCustomButtons) {
                                                                if (addRotate) Modifier.requiredSize(addSq) else Modifier.requiredSize(width = effAddW, height = effAddH)
                                                            } else {
                                                                Modifier.size(width = effAddW, height = effAddH)
                                                            }).then(if (addRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                        ) {
                                                            Box(
                                                                contentAlignment = Alignment.Center,
                                                                modifier = Modifier.then(if (addRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier)
                                                            ) {
                                                                Icon(
                                                                    Icons.Default.PersonAdd,
                                                                    contentDescription = null,
                                                                    tint = previewIconTint,
                                                                    modifier = Modifier.size(28.dp * letterScale)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                // Call Button
                                                val callKey = if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, "Call") else IconShapeRegistry.KEY_DEFAULT
                                                val defaultCallShape = if (isCircleButtons || isGridButtons) CircleShape else RoundedCornerShape(28.dp)
                                                val callShape = if (isCustomButtons) IconShapeRegistry.resolveShape(callKey, defaultCallShape, 0.dp) else defaultCallShape
                                                val callRotate = isCustomButtons && customShapeAnimate && IconShapeRegistry.isExpressive(callKey)
                                                val baseCallW = if (isCircleButtons || isGridButtons) callH else keyWidth
                                                val effCallW = if (isCustomButtons) (baseCallW * bgScale).coerceIn(18.dp, baseCallW + maxOf(4.dp, effectiveKeySpacingH * 0.85f)) else baseCallW
                                                val effCallH = if (isCustomButtons) (callH * bgScale).coerceIn(18.dp, 98.dp) else callH
                                                val callSq = minOf(effCallW, effCallH)

                                                Box(
                                                    modifier = Modifier
                                                        .width(if (isCircleButtons || isGridButtons) callH else keyWidth)
                                                        .height(callH),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Surface(
                                                        shape = callShape,
                                                        color = if (isGridButtons && hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.35f)) else Color(0xFF34A853),
                                                        shadowElevation = 0.dp,
                                                        modifier = (if (isCustomButtons) {
                                                            if (callRotate) Modifier.requiredSize(callSq) else Modifier.requiredSize(width = effCallW, height = effCallH)
                                                        } else {
                                                            Modifier.size(width = effCallW, height = effCallH)
                                                        }).then(if (callRotate) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier.then(if (callRotate) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier)
                                                        ) {
                                                            Icon(
                                                                Icons.Filled.Call,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(28.dp * letterScale)
                                                            )
                                                        }
                                                    }
                                                }

                                                // Right spacer
                                                if (isGridButtons) {
                                                    Spacer(modifier = Modifier.size(callH))
                                                } else {
                                                    Spacer(modifier = Modifier.width(keyWidth))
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
            SettingsSearchEntryPoint(navigator = navigator)

            // ── SLIDER CONTAINER: NUMBERPAD HEIGHT ──────────────────────────
            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Number Pad Height"),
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
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad Container Height"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Scale dialpad buttons and container"),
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

                                RivoSlider(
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
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Button Spacing & Size"),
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
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Spacing & Button Dimensions"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                                if (isCustomButtons) "Adjust spacing, letter size & shape size"
                                                else "Adjust letter size, gaps and button size"
                                            ),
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
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Buttons Style"),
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
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Custom Background"),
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
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit / Adjust"))
                                    }
                                }

                                Button(
                                    onClick = {
                                        bgType = "none"
                                        prefs.setString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none")
                                        prefs.setString(PreferenceManager.KEY_DIALPAD_BG_PATH, "")
                                        BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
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
                com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .then(scrollModifier)
                        .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    settingsSections()
                }
                }
            }
        } else {
            com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(scrollModifier)
                    .padding(start = 16.dp, top = padding.calculateTopPadding() + 12.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                previewSection()
                settingsSections()
            }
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
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Default background applied"), Toast.LENGTH_SHORT).show()
                showOptionsPopup = false
            },
            onSelectWallpaper = {
                bgType = "wallpaper"
                bgPath = ""
                prefs.setString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "wallpaper")
                prefs.setString(PreferenceManager.KEY_DIALPAD_BG_PATH, "")
                prefs.setFloat(PreferenceManager.KEY_DIALPAD_BG_LUMINANCE, -1f)
                BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Current device wallpaper applied"), Toast.LENGTH_SHORT).show()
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
        val isProLocked = rememberIsProLocked()
        AlertDialog(
            onDismissRequest = { showButtonStyleDialog = false },
            icon = { Icon(Icons.Outlined.GridView, null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Button Style")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_SQUIRCLE, "Default" to Icons.Outlined.RoundedCorner, "Standard rounded buttons"),
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE, "Circular buttons" to Icons.Outlined.RadioButtonUnchecked, "Circle buttons on dialpad"),
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_GRID, "Grid" to Icons.Outlined.GridOn, "Divider grid dialpad layout"),
                        Triple(PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM, "Custom" to Icons.Outlined.Category, "Customize button shapes, rotation & letter size")
                    ).forEach { (key, labelAndIcon, desc) ->
                        val (label, optionIcon) = labelAndIcon
                        val isSelected = buttonStyle == key
                        val isOptionLocked = isProLocked && key == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM
                        val selectStyle: () -> Unit = {
                            buttonStyle = key
                            prefs.setDialpadButtonStyle(key)
                            showButtonStyleDialog = false
                            if (key == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM) {
                                navigator.navigate(DialpadButtonShapesScreenDestination)
                            }
                        }
                        ProLockedContainer(
                            isLocked = isOptionLocked,
                            onLockedClick = {
                                showButtonStyleDialog = false
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            },
                            shape = proDialogItemShape(),
                            badgePadding = PaddingValues(top = 6.dp, end = 6.dp),
                            badgeSize = 20.dp,
                            badgeIconSize = 12.dp
                        ) {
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
                                    Icon(
                                        imageVector = optionIcon,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                               else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr(desc),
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
                }
            },
            confirmButton = {
                TextButton(onClick = { showButtonStyleDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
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
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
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

            RivoSlider(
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
