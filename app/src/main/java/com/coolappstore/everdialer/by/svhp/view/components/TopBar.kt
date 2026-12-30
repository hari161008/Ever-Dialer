package com.coolappstore.everdialer.by.svhp.view.components

import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import kotlinx.coroutines.launch
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.LayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.layerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.rememberLayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.drawBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.blur
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.colorControls
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.lens
import com.coolappstore.everdialer.by.svhp.liquidglass.highlight.Highlight
import com.coolappstore.everdialer.by.svhp.liquidglass.shadow.Shadow
import com.coolappstore.everdialer.by.svhp.liquidglass.shadow.rivoSoftShadow
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SimCard
import com.coolappstore.everdialer.by.svhp.controller.util.VoiceSearchHelper
import com.coolappstore.everdialer.by.svhp.controller.util.rememberVoiceSearchLauncher
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.theme.SnigletFontFamily
import com.ramcosta.composedestinations.generated.destinations.GhostModePresetsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeSchedulesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.GhostModeScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SearchScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import com.coolappstore.everdialer.by.svhp.view.theme.wpTurnstileHeader
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker

/** The pill-shaped, non-editable "Search in Ever Dialer" bar — tapping it opens the single
 *  unified [SearchScreenDestination] (contacts, non-contacts, contact notes, recording notes).
 *  Shown at the top of the main tabs (via [TopBar]) as well as Settings, Notes, and Recordings,
 *  so every entry point into search looks and behaves identically. */
@Composable
fun SearchBarPill(
    navigator: DestinationsNavigator,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = SettingsClickTracker.isSearchOpening
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    var pillCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val recordSearchClick: () -> Unit = {
        pillCoordinates?.let { coords ->
            val center = coords.boundsInRoot().center
            val rootSize = coords.findRootCoordinates().size
            SettingsClickTracker.recordTap(center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat())
        } ?: SettingsClickTracker.recordNormalized(0.50f, 0.05f)
    }

    val voiceSearchLauncher = rememberVoiceSearchLauncher { spokenText ->
        SettingsClickTracker.isSearchOpening = true
        SettingsClickTracker.triggerSearchBounce()
        recordSearchClick()
        navigator.navigate(SearchScreenDestination(initialQuery = spokenText))
    }

    val searchBounceX = remember { Animatable(0f) }
    val searchBounceY = remember { Animatable(0f) }
    val searchBounceScale = remember { Animatable(1f) }
    val searchBounceTrigger = SettingsClickTracker.searchBounceTrigger

    LaunchedEffect(searchBounceTrigger) {
        if (searchBounceTrigger == 0) return@LaunchedEffect
        launch {
            searchBounceX.snapTo(0f)
            searchBounceX.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 820
                    12f at 260 using FastOutSlowInEasing   // glide right once
                    2f at 560 using FastOutSlowInEasing    // float gently back
                    0f at 820 using FastOutSlowInEasing    // settle center
                }
            )
        }
        launch {
            searchBounceY.snapTo(0f)
            searchBounceY.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 820
                    (-8f) at 260 using FastOutSlowInEasing // float up once
                    (-1f) at 560 using FastOutSlowInEasing // float gently down
                    0f at 820 using FastOutSlowInEasing    // settle center
                }
            )
        }
        launch {
            searchBounceScale.snapTo(1f)
            searchBounceScale.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = 820
                    1.03f at 260 using FastOutSlowInEasing
                    1.005f at 560 using FastOutSlowInEasing
                    1f at 820 using FastOutSlowInEasing
                }
            )
        }
    }

    AppSearchBar(
        modifier = modifier.graphicsLayer {
            translationX = searchBounceX.value
            translationY = searchBounceY.value
            scaleX = searchBounceScale.value
            scaleY = searchBounceScale.value
        },
        isEditable = false,
        onSearchBarClick = {
            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                performAppHaptic(context, prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light", prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f))
            }
            SettingsClickTracker.isSearchOpening = true
            SettingsClickTracker.triggerSearchBounce()
            recordSearchClick()
            navigator.navigate(SearchScreenDestination())
        },
        onVoiceClick = {
            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                performAppHaptic(context, prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light", prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f))
            }
            VoiceSearchHelper.launchVoiceSearch(context, voiceSearchLauncher)
        },
        onGloballyPositioned = { coords -> pillCoordinates = coords }
    )
}

@Composable
fun TopBar(
    navController: NavController,
    navigator: DestinationsNavigator,
    applyStatusBarPadding: Boolean = true,
    trailingAction: (@Composable () -> Unit)? = null
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val showMainSearchBar = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_MAIN_SEARCH_BAR, true)
    }
    val showGhostModeButton = remember(settingsVer) {
        AppFeatures.isGhostModeAvailable &&
            prefs.getBoolean(PreferenceManager.KEY_GHOST_MODE_MAIN_BUTTON, false)
    }
    val standaloneMode = com.coolappstore.everdialer.by.svhp.LocalStandaloneAppMode.current
    // In landscape (when not standalone), Settings is reachable from the NavigationRail, and each
    // tab screen hosts its own search bar inline within its scrollable content (so it scrolls away
    // with the rest of the list instead of staying pinned) — so the shared top bar renders nothing here.
    if (isLandscape && standaloneMode == com.coolappstore.everdialer.by.svhp.StandaloneAppMode.NONE) {
        // Reserve the same top inset the fixed bar used to occupy so page content lines up
        // the same as before, without pinning a non-scrolling search bar on screen.
        Spacer(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars))
        return
    }
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "topBarAlpha"
    )
    val offsetY by animateDpAsState(
        targetValue = if (visible) 0.dp else (-16).dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "topBarOffset"
    )
    LaunchedEffect(Unit) { visible = true }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ""
    val isSettingsRunning = currentRoute.contains("settings", ignoreCase = true) || SettingsClickTracker.isSettingsOpening
    val isSearchRunning = currentRoute.contains("search", ignoreCase = true) || SettingsClickTracker.isSearchOpening
    val hideSettingsForStranger = remember(settingsVer) {
        com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideSettingsIconEnabled(prefs)
    }

    var prevRoute by remember { mutableStateOf(currentRoute) }
    LaunchedEffect(currentRoute) {
        if (prevRoute.contains("settings", ignoreCase = true) && !currentRoute.contains("settings", ignoreCase = true)) {
            SettingsClickTracker.triggerSettingsCloseBounce()
        }
        prevRoute = currentRoute
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isSettingsRunning) 1000f else 1f)
            .then(if (applyStatusBarPadding) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
            .alpha(alpha)
            .offset(y = offsetY),
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .zIndex(if (isSettingsRunning) 1000f else 1f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (showMainSearchBar) {
                    // Search bar
                    SearchBarPill(navigator = navigator, isExpanded = isSearchRunning, modifier = Modifier.weight(1f))
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                if (showGhostModeButton) {
                    GhostModeTopBarButton(navigator = navigator)
                }

                // Spacer placeholder preserving identical SearchBarPill width and alignment
                if (trailingAction != null || !hideSettingsForStranger) {
                    Spacer(modifier = Modifier.size(52.dp))
                }
            }

            // Settings button (or custom trailing action) rendered in floating top layer above row and search bar
            if (trailingAction != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .zIndex(2f)
                ) {
                    trailingAction()
                }
            } else if (!hideSettingsForStranger) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .zIndex(if (isSettingsRunning) 1000f else 2f)
                ) {
                    SettingsIconButton(navigator = navigator, isExpanded = isSettingsRunning)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GhostModeTopBarButton(
    navigator: DestinationsNavigator,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isGhostOn by AppFeatures.observeGhostModeOn(context).collectAsState()
    val isGhostBusy by AppFeatures.observeGhostModeBusy(context).collectAsState()

    var showFeatureMenu by remember { mutableStateOf(false) }
    var showSimPicker by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "ghostModeTopBarScale"
    )

    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val bgColor = if (isGhostOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
    val fgColor = if (isGhostOn) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    val isExpressive = com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive()
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val defaultShape = if (isExpressive) {
        PetalMaterialShapes.Cookie9Sided.toShape()
    } else {
        RoundedCornerShape((appRoundness * (16f / 28f)).dp)
    }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val safeContainerSize = (50.dp * iconBgShapeScale).coerceIn(40.dp, 56.dp)
    val safeIconSize = (22.dp * iconSizeScale).coerceIn(16.dp, 28.dp)
    val shapeKey = remember(iconShape) {
        IconShapeRegistry.resolveShapeKey(iconShape, "top_bar_settings")
    }
    val buttonShape = IconShapeRegistry.resolveShape(shapeKey, defaultShape, 0.dp)

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .size(safeContainerSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(buttonShape)
                .combinedClickable(
                    interactionSource = interactionSource,
                    indication = ripple(),
                    onClick = {
                        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                            performAppHaptic(
                                context,
                                prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                            )
                        }
                        AppFeatures.toggleGhostMode(context)
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val action = prefs.getString(
                            PreferenceManager.KEY_GHOST_MODE_LONG_PRESS_ACTION,
                            PreferenceManager.GHOST_MODE_LONG_PRESS_FEATURE_MENU
                        )
                        if (action == PreferenceManager.GHOST_MODE_LONG_PRESS_OPEN_PAGE) {
                            SettingsClickTracker.recordNormalized(0.80f, 0.05f)
                            navigator.navigate(GhostModeScreenDestination())
                        } else {
                            showFeatureMenu = true
                        }
                    }
                ),
            shape = buttonShape,
            color = bgColor,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isGhostBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(safeIconSize),
                        color = fgColor,
                        strokeWidth = 2.dp
                    )
                } else {
                    AppFeatures.GhostModeIcon(
                        modifier = Modifier.size(safeIconSize),
                        tint = fgColor
                    )
                }
            }
        }

        RivoDropdownMenu(
            expanded = showFeatureMenu,
            onDismissRequest = { showFeatureMenu = false }
        ) {
            val simLabel = remember(showFeatureMenu) { AppFeatures.getGhostModeSimLabel(context) }
            RivoDropdownMenuItem(
                text = tr("SIMs"),
                icon = Icons.Outlined.SimCard,
                iconTint = Color(0xFF7E57C2),
                trailingContent = if (simLabel.isNotBlank()) {
                    {
                        Text(
                            text = simLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else null,
                onClick = {
                    showFeatureMenu = false
                    showSimPicker = true
                }
            )
            RivoDropdownMenuItem(
                text = tr("Schedule"),
                icon = Icons.Outlined.Schedule,
                iconTint = Color(0xFF2E6B52),
                onClick = {
                    showFeatureMenu = false
                    SettingsClickTracker.recordNormalized(0.80f, 0.05f)
                    navigator.navigate(GhostModeSchedulesScreenDestination())
                }
            )
            RivoDropdownMenuItem(
                text = tr("Presets"),
                icon = Icons.Outlined.Layers,
                iconTint = Color(0xFF3362B5),
                onClick = {
                    showFeatureMenu = false
                    SettingsClickTracker.recordNormalized(0.80f, 0.05f)
                    navigator.navigate(GhostModePresetsScreenDestination())
                }
            )
        }
    }

    if (showSimPicker) {
        AppFeatures.GhostModeSimPickerSheetHost(
            onDismiss = { showSimPicker = false }
        )
    }
}

@Composable
fun SettingsIconButton(
    navigator: DestinationsNavigator,
    modifier: Modifier = Modifier,
    isExpanded: Boolean = SettingsClickTracker.isSettingsOpening
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsSource = remember { MutableInteractionSource() }
    val settingsPressed by settingsSource.collectIsPressedAsState()
    val settingsScale by animateFloatAsState(
        targetValue = if (settingsPressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "settingsScale"
    )

    val bounceScale = remember { Animatable(1f) }
    val settingsBounceTrigger = SettingsClickTracker.settingsBounceTrigger
    val isClosingBounce = SettingsClickTracker.isClosingBounce

    LaunchedEffect(settingsBounceTrigger) {
        if (settingsBounceTrigger == 0) return@LaunchedEffect
        val isClosing = isClosingBounce
        val duration = if (isClosing) 750 else 400
        val peakTime = if (isClosing) 320 else 160
        val peakScale = if (isClosing) 1.18f else 1.16f

        launch {
            bounceScale.snapTo(1f)
            bounceScale.animateTo(
                targetValue = 1f,
                animationSpec = keyframes {
                    durationMillis = duration
                    peakScale at peakTime using FastOutSlowInEasing
                    1.00f at duration using FastOutSlowInEasing
                }
            )
        }
    }

    val settingsVer by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val solidIcons = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val solidIconsDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val solidStyle = remember(settingsVer, isDark) { prefs.getSolidIconsStyle(isDark) }
    val isBackgroundTarget = remember(settingsVer) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_BACKGROUND }
    val isDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, true) }

    val (settingsBgColor, settingsFgColor) = resolveSettingsActionButtonColors(
        solidIcons = solidIcons,
        solidIconsDynamic = solidIconsDynamic,
        solidStyle = solidStyle,
        isDark = isDark,
        isSaturatedActive = isSaturatedActive,
        isBackgroundTarget = isBackgroundTarget,
        fallbackUsePrimary = isSaturatedActive || !isDynamic
    )

    val hideSettingsForStranger = remember(settingsVer) {
        com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs) &&
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideSettingsIconEnabled(prefs)
    }
    if (hideSettingsForStranger) return

    val isExpressive = com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive()
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val defaultSettingsShape = if (isExpressive) {
        com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes.Cookie9Sided.toShape()
    } else {
        RoundedCornerShape((appRoundness * (16f / 28f)).dp)
    }
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val safeContainerSize = (50.dp * iconBgShapeScale).coerceIn(40.dp, 56.dp)
    val safeIconSize = (22.dp * iconSizeScale).coerceIn(16.dp, 28.dp)
    val settingsShapeKey = remember(iconShape) {
        IconShapeRegistry.resolveShapeKey(iconShape, "top_bar_settings")
    }
    val settingsShape = IconShapeRegistry.resolveShape(settingsShapeKey, defaultSettingsShape, 0.dp)
    val shouldAnimateSettings = iconAnimate && IconShapeRegistry.isExpressive(settingsShapeKey)
    val rotationAngleProvider = LocalPfpRotationAngle.current

    var iconCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Surface(
        onClick = {
            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                performAppHaptic(context, prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light", prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f))
            }
            SettingsClickTracker.isSettingsOpening = true
            SettingsClickTracker.triggerSettingsOpenBounce()
            iconCoordinates?.let { coords ->
                val center = coords.boundsInRoot().center
                val rootSize = coords.findRootCoordinates().size
                if (rootSize.width > 0 && rootSize.height > 0) {
                    val px = (center.x / rootSize.width.toFloat()).coerceIn(0f, 1f)
                    val py = (center.y / rootSize.height.toFloat()).coerceIn(0f, 1f)
                    SettingsClickTracker.settingsIconOrigin = TransformOrigin(px, py)
                }
                SettingsClickTracker.recordTap(center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat())
            } ?: run {
                SettingsClickTracker.settingsIconOrigin = TransformOrigin(0.92f, 0.05f)
                SettingsClickTracker.recordNormalized(0.92f, 0.05f)
            }
            navigator.navigate(SettingsScreenDestination())
        },
        modifier = modifier
            .size(safeContainerSize)
            .zIndex(if (isExpanded) 1000f else 2f)
            .graphicsLayer {
                val s = settingsScale * bounceScale.value
                scaleX = s
                scaleY = s
                if (shouldAnimateSettings) {
                    rotationZ = rotationAngleProvider()
                }
                transformOrigin = TransformOrigin.Center
            }
            .onGloballyPositioned { coords ->
                iconCoordinates = coords
                val center = coords.boundsInRoot().center
                val rootSize = coords.findRootCoordinates().size
                if (rootSize.width > 0 && rootSize.height > 0) {
                    val px = (center.x / rootSize.width.toFloat()).coerceIn(0f, 1f)
                    val py = (center.y / rootSize.height.toFloat()).coerceIn(0f, 1f)
                    SettingsClickTracker.settingsIconOrigin = TransformOrigin(px, py)
                }
            },
        shape = settingsShape,
        color = settingsBgColor,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        interactionSource = settingsSource
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "Settings",
                tint = settingsFgColor,
                modifier = Modifier
                    .size(safeIconSize)
                    .then(if (shouldAnimateSettings) Modifier.graphicsLayer {
                        rotationZ = -rotationAngleProvider()
                        scaleX = 1.18f
                        scaleY = 1.18f
                    } else Modifier)
            )
        }
    }
}

@Composable
internal fun resolveSettingsActionButtonColors(
    solidIcons: Boolean,
    solidIconsDynamic: Boolean,
    solidStyle: String,
    isDark: Boolean,
    isSaturatedActive: Boolean,
    isBackgroundTarget: Boolean,
    fallbackUsePrimary: Boolean
): Pair<Color, Color> {
    return when {
        solidIcons && solidIconsDynamic -> {
            resolveSolidDynamicIconColors(
                primary = MaterialTheme.colorScheme.primary,
                primaryContainer = MaterialTheme.colorScheme.primaryContainer,
                onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer,
                isDark = isDark,
                isSaturatedActive = isSaturatedActive,
                solidStyle = solidStyle
            )
        }
        isSaturatedActive && isBackgroundTarget -> {
            val primary = MaterialTheme.colorScheme.primary
            val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(primary.toArgb()) > 0.45
            primary to (if (isBright) Color(0xFF1C1B1F) else Color.White)
        }
        solidIcons -> {
            val adjusted = adjustIconColorForTheme(MaterialTheme.colorScheme.primary, isDark)
            val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(adjusted.toArgb()) > 0.45
            adjusted to (if (isBright) Color(0xFF1C1B1F) else Color.White)
        }
        isSaturatedActive -> {
            if (solidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) {
                val primary = MaterialTheme.colorScheme.primary
                if (isDark) primary to Color.Black
                else {
                    val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(primary.toArgb()) > 0.45
                    primary to (if (isBright) Color(0xFF1C1B1F) else Color.White)
                }
            } else {
                val container = if (!isDark) {
                    androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 0.30f)
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
                val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(container.toArgb()) > 0.45
                container to (if (isBright) Color(0xFF1C1B1F) else if (isDark) Color.White else MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        fallbackUsePrimary -> {
            val primary = MaterialTheme.colorScheme.primary
            val isBright = androidx.core.graphics.ColorUtils.calculateLuminance(primary.toArgb()) > 0.45
            primary to (if (isBright) Color(0xFF1C1B1F) else Color.White)
        }
        else -> {
            MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        }
    }
}

/**
 * Resolves the exact container/content colors used by the Settings screen back button,
 * adapting to Solid Icons (Light/Dark Bright/Dim), Dynamic Colored Icons, Saturated Colors,
 * and custom theme colors.
 */
@Composable
fun rememberSettingsBackButtonColors(): Pair<Color, Color> {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, true) }
    val isBackgroundTarget = remember(settingsVer) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_BACKGROUND }
    val solidIcons = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val solidIconsDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
    val solidStyle = remember(settingsVer, isDark) { prefs.getSolidIconsStyle(isDark) }
    return resolveSettingsActionButtonColors(
        solidIcons = solidIcons,
        solidIconsDynamic = solidIconsDynamic,
        solidStyle = solidStyle,
        isDark = isDark,
        isSaturatedActive = isSaturatedActive,
        isBackgroundTarget = isBackgroundTarget,
        fallbackUsePrimary = isSaturatedActive || !isDynamic
    )
}

@Composable
fun SettingsBackIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isSaturatedContainer = remember(settingsVer) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_CONTAINER }
    val isBackgroundTarget = remember(settingsVer) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_BACKGROUND }
    val solidIcons = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false) }
    val solidIconsDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false) }
    val solidStyle = remember(settingsVer, isDark) { prefs.getSolidIconsStyle(isDark) }
    val isDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, true) }
    val (containerBg, contentFg) = if (solidIcons || (isSaturatedActive && isSaturatedContainer)) {
        resolveSettingsActionButtonColors(
            solidIcons = solidIcons,
            solidIconsDynamic = solidIconsDynamic,
            solidStyle = solidStyle,
            isDark = isDark,
            isSaturatedActive = isSaturatedActive,
            isBackgroundTarget = isBackgroundTarget,
            fallbackUsePrimary = isSaturatedActive && isSaturatedContainer
        )
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest to MaterialTheme.colorScheme.onSurface
    }

    val iconShape = remember(settingsVer) { prefs.getIconShape() }
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
    val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
    val backShapeKey = remember(iconShape) {
        IconShapeRegistry.resolveShapeKey(iconShape, "settings_back_btn")
    }
    val backButtonShape = remember(backShapeKey) {
        IconShapeRegistry.resolveShape(backShapeKey, CircleShape, 0.dp)
    }
    val shouldAnimateBack = iconAnimate && IconShapeRegistry.isExpressive(backShapeKey)
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val context = LocalContext.current
    FilledIconButton(
        onClick = {
            if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                performAppHaptic(
                    context,
                    prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                    prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                )
            }
            onClick()
        },
        shape = backButtonShape,
        modifier = modifier
            .size(44.dp * iconBgShapeScale)
            .then(if (shouldAnimateBack) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = containerBg,
            contentColor = contentFg,
            disabledContainerColor = containerBg,
            disabledContentColor = contentFg
        )
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier
                .size(22.dp * iconSizeScale)
                .then(if (shouldAnimateBack) Modifier.graphicsLayer {
                    rotationZ = -rotationAngleProvider()
                    scaleX = 1.18f
                    scaleY = 1.18f
                } else Modifier)
        )
    }
}

val LocalSettingsTopBarBackdrop = compositionLocalOf<LayerBackdrop?> { null }
val LocalSettingsPillAtBottom = compositionLocalOf { false }

/**
 * Drop-in Scaffold wrapper for Settings screens that captures body content in a [LayerBackdrop]
 * so [SettingsPillTopAppBar] can render real Liquid Glass or Blur Effects behind scrolled cards
 * without recursive RenderNode capture. Also supports relocating the floating header pill to the
 * bottom of the screen when [PreferenceManager.KEY_SETTINGS_HEADER_AT_BOTTOM] is enabled.
 */
@Composable
fun RivoSettingsScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floatingActionButtonPosition: FabPosition = FabPosition.End,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(containerColor),
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    showEasterEgg: Boolean = true,
    content: @Composable (PaddingValues) -> Unit
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val settingsAtBottom = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SETTINGS_HEADER_AT_BOTTOM, false)
    }
    val isProPurchased by AppFeatures.observeProPurchased(context).collectAsState()
    val showEasterEggEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_EASTER_EGG_ON_SETTINGS, true)
    }
    val showEasterEggBanner = showEasterEgg && AppFeatures.isPlayStore && isProPurchased && showEasterEggEnabled
    val needTopBarBackdrop = remember(settingsVer) {
        val lg = prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) &&
            prefs.getBoolean(PreferenceManager.KEY_LG_SETTINGS_TOP_BAR, false)
        val bl = prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) &&
            prefs.getBoolean(PreferenceManager.KEY_BLUR_SETTINGS_TOP_BAR, false)
        (lg || bl) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }
    val topBarBackdrop = rememberLayerBackdrop()
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val layoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
    val screenEntryTimeMs = remember { android.os.SystemClock.elapsedRealtime() }

    CompositionLocalProvider(
        LocalSettingsTopBarBackdrop provides if (needTopBarBackdrop) topBarBackdrop else null,
        LocalSettingsPillAtBottom provides settingsAtBottom,
        LocalRivoScreenEntryTimeMs provides screenEntryTimeMs
    ) {
        Scaffold(
            modifier = modifier,
            topBar = if (settingsAtBottom) { {} } else topBar,
            bottomBar = if (settingsAtBottom) {
                {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        bottomBar()
                        topBar()
                    }
                }
            } else {
                bottomBar
            },
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = containerColor,
            contentColor = contentColor,
            contentWindowInsets = contentWindowInsets
        ) { padding ->
            val baseTopPadding = if (settingsAtBottom) statusTop else padding.calculateTopPadding()
            val bannerReserve = if (showEasterEggBanner) 52.dp else 0.dp
            val effectivePadding = PaddingValues(
                start = padding.calculateStartPadding(layoutDir),
                top = baseTopPadding + bannerReserve,
                end = padding.calculateEndPadding(layoutDir),
                bottom = padding.calculateBottomPadding()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (needTopBarBackdrop) {
                            Modifier
                                .layerBackdrop(topBarBackdrop)
                                .background(containerColor)
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (showEasterEggBanner) {
                    SettingsUnlockedEasterEggBanner(
                        textTopPadding = baseTopPadding + 8.dp,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
                content(effectivePadding)
            }
        }
    }
}

@Composable
private fun SettingsUnlockedEasterEggBanner(
    textTopPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(surfaceColor.toArgb()) < 0.5
    val paleBannerBg = Color(
        androidx.core.graphics.ColorUtils.blendARGB(
            surfaceColor.toArgb(),
            primaryContainer.toArgb(),
            if (isDark) 0.38f else 0.44f
        )
    )
    val bannerFg = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = if (isDark) 0.88f else 0.84f)
    val bannerShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 36.dp,
        bottomEnd = 36.dp
    )
    val infiniteTransition = rememberInfiniteTransition(label = "settingsEasterEggShapes")
    val spinCw by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "easterSpinCw"
    )
    val spinCcw by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "easterSpinCcw"
    )
    val rotSwing by infiniteTransition.animateFloat(
        initialValue = -32f,
        targetValue = 34f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "easterRotSwing"
    )
    val scaleFast by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "easterScaleFast"
    )
    val driftX by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "easterDriftX"
    )
    val driftY by infiniteTransition.animateFloat(
        initialValue = -11f,
        targetValue = 11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "easterDriftY"
    )

    val primaryShapeColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.15f else 0.10f)
    val secondaryShapeColor = MaterialTheme.colorScheme.secondary.copy(alpha = if (isDark) 0.15f else 0.10f)
    val tertiaryShapeColor = MaterialTheme.colorScheme.tertiary.copy(alpha = if (isDark) 0.16f else 0.11f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(0.25f),
        shape = bannerShape,
        color = paleBannerBg,
        contentColor = bannerFg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = null
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // 1. Top-left Cookie9Sided
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-12).dp, y = 20.dp)
                    .size(72.dp)
                    .graphicsLayer {
                        rotationZ = spinCw
                        scaleX = scaleFast
                        scaleY = scaleFast
                        translationX = driftX * 0.6f * density
                        translationY = driftY * density
                    }
                    .clip(PetalMaterialShapes.Cookie9Sided.toShape())
                    .background(primaryShapeColor)
            )

            // 2. Top-right Sunny
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 16.dp, y = 14.dp)
                    .size(88.dp)
                    .graphicsLayer {
                        rotationZ = spinCcw
                        scaleX = 2.03f - scaleFast
                        scaleY = 2.03f - scaleFast
                        translationX = -driftX * 0.5f * density
                        translationY = -driftY * density
                    }
                    .clip(PetalMaterialShapes.Sunny.toShape())
                    .background(tertiaryShapeColor)
            )

            // 3. Top-center-right SoftBurst
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = 64.dp, y = 28.dp)
                    .size(48.dp)
                    .graphicsLayer {
                        rotationZ = rotSwing
                        scaleX = scaleFast
                        scaleY = scaleFast
                        translationX = driftX * density
                        translationY = -driftY * 0.8f * density
                    }
                    .clip(PetalMaterialShapes.SoftBurst.toShape())
                    .background(secondaryShapeColor)
            )

            // 4. Center-left Star4Sided
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = 24.dp, y = 8.dp)
                    .size(40.dp)
                    .graphicsLayer {
                        rotationZ = -rotSwing * 1.2f
                        scaleX = 2.03f - scaleFast
                        scaleY = 2.03f - scaleFast
                        translationX = -driftX * 0.8f * density
                        translationY = driftY * 0.7f * density
                    }
                    .clip(PetalMaterialShapes.Star4Sided.toShape())
                    .background(tertiaryShapeColor)
            )

            // 5. Bottom-left Clover4Leaf
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 48.dp, y = 12.dp)
                    .size(58.dp)
                    .graphicsLayer {
                        rotationZ = spinCcw
                        scaleX = scaleFast
                        scaleY = scaleFast
                        translationX = driftX * density
                        translationY = -driftY * 0.6f * density
                    }
                    .clip(PetalMaterialShapes.Clover4Leaf.toShape())
                    .background(secondaryShapeColor)
            )

            // 6. Bottom-center Gem
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(x = (-16).dp, y = 10.dp)
                    .size(46.dp)
                    .graphicsLayer {
                        rotationZ = rotSwing
                        scaleX = 2.03f - scaleFast
                        scaleY = 2.03f - scaleFast
                        translationX = -driftX * density
                        translationY = driftY * 0.8f * density
                    }
                    .clip(PetalMaterialShapes.Gem.toShape())
                    .background(primaryShapeColor)
            )

            // 7. Bottom-right Flower
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-22).dp, y = 12.dp)
                    .size(64.dp)
                    .graphicsLayer {
                        rotationZ = spinCw
                        scaleX = scaleFast
                        scaleY = scaleFast
                        translationX = driftX * 0.7f * density
                        translationY = driftY * 0.7f * density
                    }
                    .clip(PetalMaterialShapes.Flower.toShape())
                    .background(primaryShapeColor)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = textTopPadding, start = 20.dp, end = 20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "Say to all, \"I use unlocked Ever Dialer btw : ))\"",
                    fontFamily = SnigletFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 19.sp,
                    lineHeight = 23.sp,
                    color = bannerFg,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Floating pill-styled top app bar header for Settings screens.
 * Supports solid surface appearance by default (borderless) or live Liquid Glass / Blur Effects
 * when enabled in Liquid & Blur Effects -> Settings.
 */
@Composable
fun SettingsPillTopAppBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    wrapEndActionsInPill: Boolean = true,
    pillShadow: com.coolappstore.everdialer.by.svhp.liquidglass.shadow.Shadow? = null,
    enablePillShadow: Boolean = true
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isBackgroundTarget = remember(settingsVer) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_BACKGROUND }

    val liquidGlass = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) }
    val lgSettingsTopBar = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_LG_SETTINGS_TOP_BAR, false) }
    val blurEffects = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) }
    val blurSettingsTopBar = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_BLUR_SETTINGS_TOP_BAR, false) }
    val lgConfig = remember(settingsVer) { prefs.getLiquidGlassConfig(PreferenceManager.KEY_LG_SETTINGS_TOP_BAR) }
    val blurConfig = remember(settingsVer) { prefs.getBlurConfig(PreferenceManager.KEY_BLUR_SETTINGS_TOP_BAR) }
    val settingsBackdrop = LocalSettingsTopBarBackdrop.current
    val isAtBottom = LocalSettingsPillAtBottom.current
    val headerAlignment = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SETTINGS_HEADER_ALIGNMENT, "left") ?: "left"
    }
    val isRightAligned = headerAlignment == "right"
    val showBackOnRightInPill = isAtBottom && isRightAligned
    val useLgPill = liquidGlass && lgSettingsTopBar && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settingsBackdrop != null
    val useBlurPill = blurEffects && blurSettingsTopBar && !useLgPill && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && settingsBackdrop != null

    val context = LocalContext.current
    val solidPillBackground = if (isSaturatedActive && isBackgroundTarget) {
        if (isDark) Color.Black else Color.White
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val pillCornerRadius = (appRoundness * (36f / 28f)).dp
    val pillShape = RoundedCornerShape(pillCornerRadius)

    val pillEffectModifier: Modifier = when {
        useLgPill -> Modifier.drawBackdrop(
            backdrop = settingsBackdrop!!,
            shape = { pillShape },
            effects = {
                val d = density
                colorControls(brightness = lgConfig.brightness, saturation = lgConfig.saturation)
                if (lgConfig.blurRadiusDp > 0f) blur(lgConfig.blurRadiusDp * d)
                lens(
                    refractionHeight = lgConfig.refractionHeightDp * d,
                    refractionAmount = lgConfig.refractionAmountDp * d,
                    chromaticAberration = lgConfig.chromaticAberration,
                    depthEffect = lgConfig.depthEffect
                )
            },
            highlight = { Highlight.Default },
            shadow = null
        )
        useBlurPill -> Modifier.drawBackdrop(
            backdrop = settingsBackdrop!!,
            shape = { pillShape },
            effects = {
                val d = density
                colorControls(saturation = blurConfig.saturation)
                blur(blurConfig.blurRadiusDp * d)
            },
            highlight = { Highlight.Default },
            shadow = null
        )
        else -> Modifier
    }
    val effectivePillColor = when {
        useLgPill -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
        useBlurPill -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.25f)
        else -> solidPillBackground
    }
    val effectivePillShadow = pillShadow ?: if (enablePillShadow) {
        com.coolappstore.everdialer.by.svhp.liquidglass.shadow.Shadow(
            radius = 14.dp,
            offset = androidx.compose.ui.unit.DpOffset(0.dp, 4.dp),
            color = Color.Black.copy(alpha = if (isDark) 0.44f else 0.18f)
        )
    } else {
        null
    }
    val pillShadowModifier: Modifier = if (effectivePillShadow != null) {
        Modifier.rivoSoftShadow(pillShape, effectivePillShadow)
    } else {
        Modifier
    }

    val mainPill: @Composable (Modifier) -> Unit = { pillModifier ->
        val pillHorizontalPaddingStart = when {
            onBackClick == null -> 16.dp
            showBackOnRightInPill -> if (actions != null) 8.dp else 22.dp
            else -> 7.dp
        }
        val pillHorizontalPaddingEnd = when {
            onBackClick == null -> if (actions != null) 8.dp else 22.dp
            showBackOnRightInPill -> 7.dp
            else -> if (actions != null) 8.dp else 22.dp
        }

        val renderBackButton: @Composable () -> Unit = {
            if (onBackClick != null) {
                val lifecycleOwner = LocalLifecycleOwner.current
                val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
                val isInteractive = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

                val (backBtnBg, backBtnFg) = rememberSettingsBackButtonColors()
                val iconShape = remember(settingsVer) { prefs.getIconShape() }
                val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
                val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
                val iconBgShapeScale = remember(settingsVer) { prefs.getIconBgShapeScale() }
                val backShapeKey = remember(iconShape) {
                    IconShapeRegistry.resolveShapeKey(iconShape, "settings_pill_back")
                }
                val backButtonShape = remember(backShapeKey) {
                    IconShapeRegistry.resolveShape(backShapeKey, CircleShape, 0.dp)
                }
                val shouldAnimateBack = iconAnimate && IconShapeRegistry.isExpressive(backShapeKey)
                val rotationAngleProvider = LocalPfpRotationAngle.current

                FilledIconButton(
                    onClick = {
                        if (!isInteractive) return@FilledIconButton
                        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                            performAppHaptic(
                                context,
                                prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                            )
                        }
                        onBackClick()
                    },
                    enabled = true,
                    shape = backButtonShape,
                    modifier = Modifier
                        .size((44.dp * iconBgShapeScale).coerceIn(36.dp, 50.dp))
                        .then(if (shouldAnimateBack) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = backBtnBg,
                        contentColor = backBtnFg,
                        disabledContainerColor = backBtnBg,
                        disabledContentColor = backBtnFg
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Back"),
                        modifier = Modifier
                            .size((22.dp * iconSizeScale).coerceIn(16.dp, 26.dp))
                            .then(if (shouldAnimateBack) Modifier.graphicsLayer {
                                rotationZ = -rotationAngleProvider()
                                scaleX = 1.18f
                                scaleY = 1.18f
                            } else Modifier)
                    )
                }
            }
        }

        Surface(
            modifier = pillModifier
                .wrapContentSize()
                .wpTurnstileHeader()
                .then(pillShadowModifier)
                .then(pillEffectModifier),
            shape = pillShape,
            color = effectivePillColor,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp,
            border = null
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .heightIn(min = 58.dp)
                    .padding(start = pillHorizontalPaddingStart, end = pillHorizontalPaddingEnd, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBackClick != null && !showBackOnRightInPill) {
                    renderBackButton()
                    Spacer(Modifier.width(10.dp))
                }

                Box(
                    contentAlignment = Alignment.CenterStart
                ) {
                    ProvideTextStyle(
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = rivoHeadingColor()
                        )
                    ) {
                        title()
                    }
                }

                if (actions != null) {
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions()
                    }
                }

                if (onBackClick != null && showBackOnRightInPill) {
                    Spacer(Modifier.width(10.dp))
                    renderBackButton()
                }
            }
        }
    }

    val endActionsPill: @Composable (Modifier) -> Unit = { pillModifier ->
        if (endActions != null) {
            if (wrapEndActionsInPill) {
                Surface(
                    modifier = pillModifier
                        .wrapContentSize()
                        .then(pillShadowModifier)
                        .then(pillEffectModifier),
                    shape = pillShape,
                    color = effectivePillColor,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                    border = null
                ) {
                    Row(
                        modifier = Modifier
                            .wrapContentWidth()
                            .heightIn(min = 58.dp)
                            .padding(horizontal = 7.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        endActions()
                    }
                }
            } else {
                Row(
                    modifier = pillModifier.wrapContentSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    endActions()
                }
            }
        }
    }

    Box(
        modifier = if (isAtBottom) {
            modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 10.dp)
        } else {
            modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
        },
        contentAlignment = when {
            isAtBottom -> Alignment.Center
            isRightAligned -> Alignment.CenterEnd
            else -> Alignment.CenterStart
        }
    ) {
        if (isAtBottom) {
            if (endActions == null) {
                mainPill(Modifier)
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    mainPill(Modifier.weight(1f, fill = false))
                    endActionsPill(Modifier)
                }
            }
        } else if (endActions == null) {
            mainPill(Modifier)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isRightAligned) {
                    endActionsPill(Modifier)
                    Spacer(Modifier.width(10.dp))
                    mainPill(Modifier.weight(1f, fill = false))
                } else {
                    mainPill(Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(10.dp))
                    endActionsPill(Modifier)
                }
            }
        }
    }
}

@Composable
fun SettingsPillTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    endActions: @Composable (RowScope.() -> Unit)? = null,
    wrapEndActionsInPill: Boolean = true,
    pillShadow: Shadow? = null,
    enablePillShadow: Boolean = true
) {
    SettingsPillTopAppBar(
        title = {
            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = rivoHeadingColor(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        modifier = modifier,
        onBackClick = onBackClick,
        actions = actions,
        endActions = endActions,
        wrapEndActionsInPill = wrapEndActionsInPill,
        pillShadow = pillShadow,
        enablePillShadow = enablePillShadow
    )
}


