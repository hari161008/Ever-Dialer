package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Check as RoundedCheck
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoCheckboxListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.adjustIconColorForTheme
import com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.RotatingIconShapeContainer
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.featureShape
import com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.DialpadCustomisationScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun IconShapesScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isExpressive = isMaterialExpressive()
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    val gridState = rememberLazyGridState()

    LaunchedEffect(highlightKey) {
        if (highlightKey == "solid_icons_dynamic" || highlightKey == "solid_icons") {
            kotlinx.coroutines.delay(80L)
            gridState.animateScrollToItem(4)
        }
    }

    val rawShapePref = remember(settingsVer) {
        prefs.getIconShape()
    }
    var selectedKeys by remember(rawShapePref) {
        mutableStateOf(IconShapeRegistry.parseShapeKeys(rawShapePref).toSet())
    }
    var chooseMultipleShapes by remember(rawShapePref) {
        mutableStateOf(IconShapeRegistry.parseShapeKeys(rawShapePref).size > 1)
    }
    var animateRotation by remember(settingsVer) {
        mutableStateOf(prefs.getIconShapeAnimate())
    }
    var iconSize by remember(settingsVer) {
        mutableStateOf(prefs.getIconSize())
    }
    var iconBgShapeSize by remember(settingsVer) {
        mutableStateOf(prefs.getIconBgShapeSize())
    }
    var solidIcons by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS, false))
    }
    var solidIconsDynamic by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, false))
    }
    var solidIconsLightStyle by remember(settingsVer) {
        mutableStateOf(prefs.getSolidIconsStyle(isDark = false))
    }
    var solidIconsDarkStyle by remember(settingsVer) {
        mutableStateOf(prefs.getSolidIconsStyle(isDark = true))
    }
    var showSolidIconsLightDialog by remember { mutableStateOf(false) }
    var showSolidIconsDarkDialog by remember { mutableStateOf(false) }

    fun triggerHaptic() {
        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
            performAppHaptic(
                context,
                prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
            )
        }
    }

    fun saveShapes(keys: Set<String>) {
        selectedKeys = keys
        val stringValue = keys.joinToString(",")
        prefs.setIconShape(stringValue)
        triggerHaptic()
    }

    val iconScaleMultiplier = remember(iconSize) {
        if (iconSize <= 0.50f) {
            0.65f + (iconSize - 0.10f) / 0.40f * 0.35f
        } else {
            1.0f + (iconSize - 0.50f) / 0.50f * 0.45f
        }
    }

    val iconBgScaleMultiplier = remember(iconBgShapeSize) {
        if (iconBgShapeSize <= 0.50f) {
            0.65f + (iconBgShapeSize - 0.10f) / 0.40f * 0.35f
        } else {
            1.0f + (iconBgShapeSize - 0.50f) / 0.50f * 0.45f
        }
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Icon Shapes and Size",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = paddingValues.calculateTopPadding() + 8.dp,
                bottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), paddingValues.calculateBottomPadding()) + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(3) }) {
                com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)
            }

            // Selected shape label banner
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 0L) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (selectedKeys.size == 1) {
                                IconShapeRegistry.getShapeItem(selectedKeys.first()).label
                            } else {
                                "${selectedKeys.size} shapes selected (randomizes across icons)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (selectedKeys.size == 1) {
                                if (selectedKeys.first() == IconShapeRegistry.KEY_DEFAULT) {
                                    "Default expressive icon shapes used across the app"
                                } else {
                                    "Icons across the entire app will use this shape"
                                }
                            } else {
                                "Icons across the app will pick randomly among these selected shapes"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live preview card showing sample app icons
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 15L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Preview"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )
                        RivoExpressiveCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val previewIcons = remember {
                                    listOf(
                                        Triple(Icons.Outlined.Call, Color(0xFF4CAF50), "Call"),
                                        Triple(Icons.Outlined.Person, Color(0xFF009688), "Contacts"),
                                        Triple(Icons.Outlined.Star, Color(0xFFE91E63), "Favourites"),
                                        Triple(Icons.Outlined.Settings, Color(0xFF3F51B5), "Settings")
                                    )
                                }

                                val previewSurfaceArgb = MaterialTheme.colorScheme.surface.toArgb()
                                val isDarkPreview = ColorUtils.calculateLuminance(previewSurfaceArgb) < 0.5
                                val isSaturatedActive = remember(settingsVer, isDarkPreview) {
                                    prefs.isSaturatedForTheme(isDarkPreview)
                                }
                                val previewSolidStyle = if (isDarkPreview) solidIconsDarkStyle else solidIconsLightStyle
                                val primaryColor = MaterialTheme.colorScheme.primary
                                val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
                                val onPrimaryContainerColor = MaterialTheme.colorScheme.onPrimaryContainer

                                previewIcons.forEachIndexed { idx, (icon, color, label) ->
                                    val resolvedKey = remember(selectedKeys, idx) {
                                        val list = selectedKeys.toList()
                                        if (list.isEmpty()) IconShapeRegistry.KEY_DEFAULT
                                        else list[idx % list.size]
                                    }
                                    val shape = remember(resolvedKey, color, isExpressive) {
                                        val defaultShape = if (isExpressive) {
                                            featureShape(color).toShape()
                                        } else {
                                            RoundedCornerShape(14.dp)
                                        }
                                        IconShapeRegistry.resolveShape(resolvedKey, defaultShape)
                                    }

                                    val (bgColor, fgColor) = if (solidIcons) {
                                        if (solidIconsDynamic) {
                                            if (previewSolidStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) {
                                                val brightFg = if (isSaturatedActive && isDarkPreview) {
                                                    Color.Black
                                                } else if (ColorUtils.calculateLuminance(primaryColor.toArgb()) > 0.45) {
                                                    Color(0xFF1C1B1F)
                                                } else {
                                                    Color.White
                                                }
                                                primaryColor to brightFg
                                            } else {
                                                val container = if (!isDarkPreview && isSaturatedActive) {
                                                    lerp(primaryContainerColor, primaryColor, 0.30f)
                                                } else {
                                                    primaryContainerColor
                                                }
                                                val dimFg = if (ColorUtils.calculateLuminance(container.toArgb()) > 0.45) {
                                                    Color(0xFF1C1B1F)
                                                } else if (isDarkPreview) {
                                                    Color.White
                                                } else {
                                                    onPrimaryContainerColor
                                                }
                                                container to dimFg
                                            }
                                        } else {
                                            val adjusted = adjustIconColorForTheme(color, isDarkPreview)
                                            val fg = if (ColorUtils.calculateLuminance(adjusted.toArgb()) > 0.45) {
                                                Color(0xFF1C1B1F)
                                            } else {
                                                Color.White
                                            }
                                            adjusted to fg
                                        }
                                    } else {
                                        val adjusted = adjustIconColorForTheme(color, isDarkPreview)
                                        adjusted.copy(alpha = if (isDarkPreview) 0.22f else 0.16f) to adjusted
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RotatingIconShapeContainer(
                                            shapeKey = resolvedKey,
                                            shape = shape,
                                            animateRotation = animateRotation,
                                            modifier = Modifier.size(46.dp * iconBgScaleMultiplier)
                                        ) {
                                            Surface(
                                                color = bgColor,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = icon,
                                                        contentDescription = label,
                                                        tint = fgColor,
                                                        modifier = Modifier.size(24.dp * iconScaleMultiplier)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Slider below preview card to adjust icon size
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 20L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Icon Size"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )
                        RivoExpressiveCard {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFF00BCD4).copy(alpha = 0.15f),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Outlined.PhotoSizeSelectLarge,
                                                    contentDescription = null,
                                                    tint = Color(0xFF00BCD4),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Icon Size"),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text(
                                            "${(iconSize * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                RivoSlider(
                                    value = iconSize,
                                    onValueChange = {
                                        iconSize = it
                                        prefs.setIconSize(it)
                                    },
                                    valueRange = 0.10f..1.0f,
                                    steps = 17,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )

                                // Icon Background Shape Slider
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xFF9C27B0).copy(alpha = 0.15f),
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Outlined.Category,
                                                    contentDescription = null,
                                                    tint = Color(0xFF9C27B0),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Icon Background Shape"),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text(
                                            "${(iconBgShapeSize * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                RivoSlider(
                                    value = iconBgShapeSize,
                                    onValueChange = {
                                        iconBgShapeSize = it
                                        prefs.setIconBgShapeSize(it)
                                    },
                                    valueRange = 0.10f..1.0f,
                                    steps = 17,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Options card: 360 Rotation + Choose Multiple Shapes
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 25L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Shape Options"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )
                        RivoExpressiveCard {
                            val solidRowHighlightTag = if (!solidIcons && highlightedKey == "solid_icons_dynamic") "solid_icons_dynamic" else "solid_icons"
                            RivoSwitchListItem(
                                headline = "Solid Icons",
                                supporting = "Use solid colorful backgrounds behind icons",
                                leadingIcon = Icons.Outlined.Layers,
                                iconContainerColor = Color(0xFF9C27B0),
                                checked = solidIcons,
                                modifier = Modifier.settingsSearchHighlight(solidRowHighlightTag, highlightedKey) { highlightedKey = null },
                                onCheckedChange = { isChecked ->
                                    solidIcons = isChecked
                                    prefs.setBoolean(PreferenceManager.KEY_SOLID_ICONS, isChecked)
                                    triggerHaptic()
                                }
                            )
                            AnimatedVisibility(
                                visible = solidIcons,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column {
                                    RivoCheckboxListItem(
                                        headline = "Dynamic Colored Icons",
                                        supporting = "Use theme accent colors instead of per-icon colors",
                                        leadingIcon = Icons.Outlined.Palette,
                                        iconContainerColor = Color(0xFF2196F3),
                                        checked = solidIconsDynamic,
                                        modifier = Modifier.settingsSearchHighlight("solid_icons_dynamic", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = { isChecked ->
                                            solidIconsDynamic = isChecked
                                            prefs.setBoolean(PreferenceManager.KEY_SOLID_ICONS_DYNAMIC, isChecked)
                                            triggerHaptic()
                                        }
                                    )
                                    AnimatedVisibility(
                                        visible = solidIconsDynamic,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = true,
                                                onClick = { showSolidIconsLightDialog = true },
                                                label = {
                                                    val labelStr = if (solidIconsLightStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) "Bright" else "Dim"
                                                    Text("Light: $labelStr")
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Outlined.LightMode,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            FilterChip(
                                                selected = true,
                                                onClick = { showSolidIconsDarkDialog = true },
                                                label = {
                                                    val labelStr = if (solidIconsDarkStyle == PreferenceManager.SOLID_ICONS_STYLE_BRIGHT) "Bright" else "Dim"
                                                    Text("Dark: $labelStr")
                                                },
                                                leadingIcon = {
                                                    Icon(
                                                        imageVector = Icons.Outlined.DarkMode,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            RivoSwitchListItem(
                                headline = "Animate Shape Rotation",
                                supporting = "Smooth 360° rotating mask while icon stays upright",
                                leadingIcon = Icons.Outlined.Loop,
                                iconContainerColor = Color(0xFF009688),
                                checked = animateRotation,
                                onCheckedChange = { isChecked ->
                                    animateRotation = isChecked
                                    prefs.setIconShapeAnimate(isChecked)
                                    triggerHaptic()
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            RivoSwitchListItem(
                                headline = "Choose Multiple Shapes",
                                supporting = "Select multiple designs (randomizes across icons)",
                                leadingIcon = Icons.Outlined.GridView,
                                iconContainerColor = Color(0xFFFF9800),
                                checked = chooseMultipleShapes,
                                onCheckedChange = { isChecked ->
                                    chooseMultipleShapes = isChecked
                                    if (!isChecked && selectedKeys.size > 1) {
                                        saveShapes(setOf(selectedKeys.first()))
                                    }
                                    triggerHaptic()
                                }
                            )
                        }
                    }
                }
            }

            // Dialpad & PFP Shapes shortcut card
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 28L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad & PFP Shapes"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Customise Dialpad Shape and Size",
                                supporting = "Adjust dialpad button shapes, spacing, height & letter size",
                                leadingIcon = Icons.Outlined.Dialpad,
                                iconContainerColor = Color(0xFF9C27B0),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { navigator.navigate(DialpadCustomisationScreenDestination) }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            RivoListItem(
                                headline = "PFP Shapes",
                                supporting = "Customize profile picture shapes and rotation across the app",
                                leadingIcon = Icons.Outlined.AccountCircle,
                                iconContainerColor = Color(0xFF009688),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    navigator.navigate(
                                        com.ramcosta.composedestinations.generated.destinations.PfpShapesSettingsScreenDestination()
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Section label for shapes grid
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 30L) {
                    Text(
                        "Available Shapes (${IconShapeRegistry.allShapes.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp)
                    )
                }
            }

            // All Shapes grid
            items(IconShapeRegistry.allShapes.size) { index ->
                val item = IconShapeRegistry.allShapes[index]
                val isSelected = selectedKeys.contains(item.key)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (chooseMultipleShapes) {
                                val nextKeys = if (isSelected) {
                                    if (selectedKeys.size > 1) selectedKeys - item.key else selectedKeys
                                } else {
                                    selectedKeys + item.key
                                }
                                saveShapes(nextKeys)
                            } else {
                                saveShapes(setOf(item.key))
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 2.dp, top = 2.dp)
                                    .size(18.dp)
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(2.dp)
                                )
                            }
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val shapeToRender = if (item.key == IconShapeRegistry.KEY_DEFAULT) {
                                RoundedCornerShape(14.dp)
                            } else {
                                item.shape
                            }

                            RotatingIconShapeContainer(
                                shapeKey = item.key,
                                shape = shapeToRender,
                                animateRotation = animateRotation && isSelected,
                                modifier = Modifier.size(52.dp)
                            ) {
                                Surface(
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                    },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val icon = when (item.key) {
                                            IconShapeRegistry.KEY_DEFAULT -> Icons.Outlined.Widgets
                                            IconShapeRegistry.KEY_CIRCLE -> Icons.Outlined.Circle
                                            IconShapeRegistry.KEY_SQUARE -> Icons.Outlined.CropSquare
                                            "diamond" -> Icons.Outlined.Diamond
                                            "heart" -> Icons.Outlined.Favorite
                                            "cloud_10" -> Icons.Outlined.Cloud
                                            "star_12", "sharp_star_12", "soft_star_8" -> Icons.Outlined.Star
                                            else -> Icons.Outlined.Category
                                        }
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = item.label,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(item.label),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }
        }

        if (showSolidIconsLightDialog) {
            AlertDialog(
                onDismissRequest = { showSolidIconsLightDialog = false },
                title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Solid Icons (Light Mode)")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose how Dynamic Colored Solid Icons appear in light theme:"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        listOf(
                            Triple(PreferenceManager.SOLID_ICONS_STYLE_BRIGHT, "Bright", "Vibrant primary accent fill with crisp foreground"),
                            Triple(PreferenceManager.SOLID_ICONS_STYLE_DIM, "Dim", "Soft primary container tint with matching accent glyph")
                        ).forEach { (styleValue, title, subtitle) ->
                            val selected = solidIconsLightStyle == styleValue
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        solidIconsLightStyle = styleValue
                                        prefs.setString(PreferenceManager.KEY_SOLID_ICONS_LIGHT, styleValue)
                                        triggerHaptic()
                                        showSolidIconsLightDialog = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSolidIconsLightDialog = false }) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Close"))
                    }
                }
            )
        }

        if (showSolidIconsDarkDialog) {
            AlertDialog(
                onDismissRequest = { showSolidIconsDarkDialog = false },
                title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Solid Icons (Dark Mode)")) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose how Dynamic Colored Solid Icons appear in dark theme:"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        listOf(
                            Triple(PreferenceManager.SOLID_ICONS_STYLE_BRIGHT, "Bright", "Vibrant primary accent fill with dark or high-contrast glyph"),
                            Triple(PreferenceManager.SOLID_ICONS_STYLE_DIM, "Dim", "Deep primary container fill with light icon glyph")
                        ).forEach { (styleValue, title, subtitle) ->
                            val selected = solidIconsDarkStyle == styleValue
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        solidIconsDarkStyle = styleValue
                                        prefs.setString(PreferenceManager.KEY_SOLID_ICONS_DARK, styleValue)
                                        triggerHaptic()
                                        showSolidIconsDarkDialog = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(title), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSolidIconsDarkDialog = false }) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Close"))
                    }
                }
            )
        }
    }
}
