package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun DialpadButtonShapesScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val rawShapePref = remember(settingsVer) {
        prefs.getDialpadCustomShape()
    }
    var selectedKeys by remember(rawShapePref) {
        mutableStateOf(IconShapeRegistry.parseShapeKeys(rawShapePref).toSet())
    }
    var chooseMultipleShapes by remember(rawShapePref) {
        mutableStateOf(IconShapeRegistry.parseShapeKeys(rawShapePref).size > 1)
    }
    var animateRotation by remember(settingsVer) {
        mutableStateOf(prefs.getDialpadCustomShapeAnimate())
    }
    var letterSize by remember(settingsVer) {
        mutableStateOf(prefs.getDialpadCustomLetterSize())
    }
    var bgShapeSize by remember(settingsVer) {
        mutableStateOf(prefs.getDialpadCustomBgShapeSize())
    }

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
        prefs.setDialpadCustomShape(keys.joinToString(","))
        triggerHaptic()
    }

    val letterScaleMultiplier = remember(letterSize) {
        PreferenceManager.calcDialpadLetterSizeScale(letterSize)
    }

    val bgShapeScaleMultiplier = remember(bgShapeSize) {
        PreferenceManager.calcDialpadCustomBgShapeScale(bgShapeSize)
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Button Shapes and Size",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { paddingValues ->
        LazyVerticalGrid(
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
                                "${selectedKeys.size} shapes selected (randomizes across buttons)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (selectedKeys.size == 1) {
                                if (selectedKeys.first() == IconShapeRegistry.KEY_DEFAULT) {
                                    "Default rounded button shapes used on the dialpad"
                                } else {
                                    "All dialpad buttons will use this shape"
                                }
                            } else {
                                "Dialpad buttons will pick randomly among these selected shapes"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live preview card showing sample dialpad buttons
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
                                    .padding(vertical = 18.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val previewKeys = remember {
                                    listOf(
                                        Triple("1", "", false),
                                        Triple("2", "ABC", false),
                                        Triple("5", "JKL", false),
                                        Triple("", "", true)
                                    )
                                }

                                previewKeys.forEachIndexed { idx, (digit, sub, isCall) ->
                                    val resolvedKey = remember(selectedKeys, idx) {
                                        val list = selectedKeys.toList()
                                        if (list.isEmpty()) IconShapeRegistry.KEY_DEFAULT
                                        else list[idx % list.size]
                                    }
                                    val shape = remember(resolvedKey) {
                                        IconShapeRegistry.resolveShape(
                                            resolvedKey,
                                            RoundedCornerShape(18.dp),
                                            0.dp
                                        )
                                    }
                                    val shouldRotate = animateRotation && IconShapeRegistry.isExpressive(resolvedKey)

                                    Surface(
                                        shape = shape,
                                        color = if (isCall) Color(0xFF34A853) else MaterialTheme.colorScheme.primaryContainer,
                                        modifier = Modifier
                                            .size(44.dp * bgShapeScaleMultiplier)
                                            .then(
                                                if (shouldRotate) {
                                                    Modifier.graphicsLayer { rotationZ = rotationAngleProvider() }
                                                } else {
                                                    Modifier
                                                }
                                            )
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .then(
                                                    if (shouldRotate) {
                                                        Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() }
                                                    } else {
                                                        Modifier
                                                    }
                                                )
                                        ) {
                                            if (isCall) {
                                                Icon(
                                                    imageVector = Icons.Filled.Call,
                                                    contentDescription = "Call",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp * letterScaleMultiplier)
                                                )
                                            } else {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    Text(
                                                        text = digit,
                                                        fontSize = (18f * letterScaleMultiplier).sp,
                                                        lineHeight = (19f * letterScaleMultiplier).sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                    if (sub.isNotEmpty()) {
                                                        Text(
                                                            text = sub,
                                                            fontSize = (7.5f * letterScaleMultiplier).sp,
                                                            lineHeight = (8f * letterScaleMultiplier).sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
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
                    }
                }
            }

            // Letter Size & Button Background Shape sliders
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 20L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Letter Size"),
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
                                                    Icons.Outlined.FormatSize,
                                                    contentDescription = null,
                                                    tint = Color(0xFF00BCD4),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Letter Size"),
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
                                            "${(letterSize * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                RivoSlider(
                                    value = letterSize,
                                    onValueChange = {
                                        letterSize = it
                                        prefs.setDialpadCustomLetterSize(it)
                                    },
                                    valueRange = 0.10f..1.0f,
                                    steps = 17,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )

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
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Button Background Shape"),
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
                                            "${(bgShapeSize * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                RivoSlider(
                                    value = bgShapeSize,
                                    onValueChange = {
                                        bgShapeSize = it
                                        prefs.setDialpadCustomBgShapeSize(it)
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
                            RivoSwitchListItem(
                                headline = "Animate Shape Rotation",
                                supporting = "Smooth 360° rotating mask while letters stay upright",
                                checked = animateRotation,
                                onCheckedChange = { isChecked ->
                                    animateRotation = isChecked
                                    prefs.setDialpadCustomShapeAnimate(isChecked)
                                    triggerHaptic()
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            RivoSwitchListItem(
                                headline = "Choose Multiple Shapes",
                                supporting = "Select multiple designs (randomizes across buttons)",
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

            val sampleDigits = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "*", "0", "#")

            // All Shapes grid
            items(IconShapeRegistry.allShapes.size) { index ->
                val item = IconShapeRegistry.allShapes[index]
                val isSelected = selectedKeys.contains(item.key)

                com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem {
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
                            val shouldRotateTile = animateRotation && isSelected && IconShapeRegistry.isExpressive(item.key)

                            Surface(
                                shape = shapeToRender,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                },
                                modifier = Modifier
                                    .size(52.dp)
                                    .then(
                                        if (shouldRotateTile) {
                                            Modifier.graphicsLayer { rotationZ = rotationAngleProvider() }
                                        } else {
                                            Modifier
                                        }
                                    )
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(
                                            if (shouldRotateTile) {
                                                Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() }
                                            } else {
                                                Modifier
                                            }
                                        )
                                ) {
                                    Text(
                                        text = sampleDigits[index % sampleDigits.size],
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Text(
                                text = item.label,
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
        }
    }
}
