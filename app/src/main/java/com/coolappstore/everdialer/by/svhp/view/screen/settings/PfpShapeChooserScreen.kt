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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.material.icons.outlined.*
import kotlin.math.roundToInt

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.RotatingPfpShapeContainer
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.CustomBackgroundPickerScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun PfpShapeChooserScreen(
    navigator: DestinationsNavigator,
    title: String = "PFP Shape",
    shapePrefKey: String,
    animatePrefKey: String,
    applyToAll: Boolean = false
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val allShapeKeys = remember {
        listOf(
            PreferenceManager.KEY_CONTACTS_PFP_SHAPE,
            PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE,
            PreferenceManager.KEY_FAVORITES_PFP_SHAPE,
            PreferenceManager.KEY_DIALPAD_PFP_SHAPE,
            PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE,
            PreferenceManager.KEY_SMS_PFP_SHAPE,
            PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE,
            PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE
        )
    }
    val allAnimateKeys = remember {
        listOf(
            PreferenceManager.KEY_CONTACTS_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_FAVORITES_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_DIALPAD_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE_ANIMATE,
            PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE_ANIMATE
        )
    }

    var animateRotation by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(animatePrefKey, false))
    }
    val rawShapePref = remember(settingsVer) {
        prefs.getString(shapePrefKey, "circle") ?: "circle"
    }
    var selectedKeys by remember(rawShapePref) {
        mutableStateOf(PfpShapeRegistry.parseShapeKeys(rawShapePref).toSet())
    }
    var chooseMultipleShapes by remember(rawShapePref) {
        mutableStateOf(PfpShapeRegistry.parseShapeKeys(rawShapePref).size > 1)
    }
    val isIncomingCallUi = !applyToAll && shapePrefKey == PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE
    val isOngoingCallUi = !applyToAll && shapePrefKey == PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE
    val isCallUiCustomPfpScreen = isIncomingCallUi || isOngoingCallUi

    var pfpBgShapeSize by remember(settingsVer, shapePrefKey, applyToAll) {
        mutableStateOf(
            when {
                isIncomingCallUi -> prefs.getFloat(PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SIZE, 0.5f).coerceIn(0.10f, 1.0f)
                isOngoingCallUi -> prefs.getFloat(PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SIZE, 0.5f).coerceIn(0.10f, 1.0f)
                !applyToAll && shapePrefKey == PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE -> prefs.getContactInfoPfpSize()
                else -> prefs.getPfpBgShapeSize(if (applyToAll) null else shapePrefKey)
            }
        )
    }

    val pfpBgScaleMultiplier = remember(pfpBgShapeSize) {
        if (pfpBgShapeSize <= 0.50f) {
            0.65f + (pfpBgShapeSize - 0.10f) / 0.40f * 0.35f
        } else {
            1.0f + (pfpBgShapeSize - 0.50f) / 0.50f * 0.45f
        }
    }

    fun saveShapes(keys: Set<String>) {
        selectedKeys = keys
        val stringValue = keys.joinToString(",")
        if (applyToAll) {
            allShapeKeys.forEach { key ->
                prefs.setString(key, stringValue)
            }
        } else {
            prefs.setString(shapePrefKey, stringValue)
        }
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = title,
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
                                com.coolappstore.everdialer.by.svhp.controller.util.tr(PfpShapeRegistry.getShapeItem(selectedKeys.first()).label)
                            } else {
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("${selectedKeys.size} shapes selected (randomizes per contact)")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                if (selectedKeys.size == 1) {
                                    "Tap any shape below to apply it"
                                } else {
                                    "Contacts will pick randomly among these selected shapes"
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Live preview card showing sample profile avatars
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 10L) {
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
                                val previewContacts = remember {
                                    listOf(
                                        Pair("Alice", Color(0xFFE91E63)),
                                        Pair("Bob", Color(0xFF009688)),
                                        Pair("Carol", Color(0xFF3F51B5)),
                                        Pair("David", Color(0xFFFF9800))
                                    )
                                }

                                previewContacts.forEachIndexed { idx, (name, color) ->
                                    val resolvedKey = remember(selectedKeys, idx) {
                                        val list = selectedKeys.toList()
                                        if (list.isEmpty()) "circle"
                                        else list[idx % list.size]
                                    }
                                    val shape = remember(resolvedKey) {
                                        PfpShapeRegistry.getShape(resolvedKey)
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RotatingPfpShapeContainer(
                                            shapeKey = resolvedKey,
                                            shape = shape,
                                            animateRotation = animateRotation,
                                            modifier = Modifier.size(50.dp * pfpBgScaleMultiplier)
                                        ) {
                                            Surface(
                                                color = color.copy(alpha = 0.22f),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = name.take(1),
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = color,
                                                        modifier = Modifier.size(24.dp).wrapContentSize(Alignment.Center)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = name,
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

            // Dedicated Call PFP Customization link on Incoming/Ongoing Call UI, or PFP Background Shape slider elsewhere
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 15L) {
                    if (isCallUiCustomPfpScreen) {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Size & Customization"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )
                            RivoExpressiveCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            navigator.navigate(
                                                CustomBackgroundPickerScreenDestination(isIncoming = isIncomingCallUi)
                                            )
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF9C27B0).copy(alpha = 0.15f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Outlined.Tune,
                                                contentDescription = null,
                                                tint = Color(0xFF9C27B0),
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                                if (isIncomingCallUi) "Customize Incoming Call PFP" else "Customize Ongoing Call PFP"
                                            ),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                                "Adjust dedicated PFP size and styling in call customization"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        Icons.Outlined.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Column {
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Container Size"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                            )
                            RivoExpressiveCard {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    // PFP Background Shape Slider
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
                                                        Icons.Outlined.AspectRatio,
                                                        contentDescription = null,
                                                        tint = Color(0xFF9C27B0),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("PFP Background Shape"),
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
                                                "${(pfpBgShapeSize * 100).roundToInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    RivoSlider(
                                        value = pfpBgShapeSize,
                                        onValueChange = {
                                            pfpBgShapeSize = it
                                            prefs.setPfpBgShapeSize(it, if (applyToAll) null else shapePrefKey, applyToAll)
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
            }


            // Options card: Animate Shape Rotation + Choose Multiple Shapes
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 15L) {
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
                                supporting = "Smooth 360° rotating mask while contact photo stays upright",
                                leadingIcon = Icons.Outlined.Loop,
                                iconContainerColor = Color(0xFF009688),
                                checked = animateRotation,
                                onCheckedChange = { isChecked ->
                                    animateRotation = isChecked
                                    if (applyToAll) {
                                        allAnimateKeys.forEach { key ->
                                            prefs.setBoolean(key, isChecked)
                                        }
                                    } else {
                                        prefs.setBoolean(animatePrefKey, isChecked)
                                    }
                                }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            RivoSwitchListItem(
                                headline = "Choose Multiple Shapes",
                                supporting = "Select multiple designs (randomizes per contact)",
                                leadingIcon = Icons.Outlined.GridView,
                                iconContainerColor = Color(0xFFFF9800),
                                checked = chooseMultipleShapes,
                                onCheckedChange = { isChecked ->
                                    chooseMultipleShapes = isChecked
                                    if (!isChecked && selectedKeys.size > 1) {
                                        saveShapes(setOf(selectedKeys.first()))
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Section label for shapes grid
            item(span = { GridItemSpan(3) }) {
                RivoAnimatedSection(delayMs = 25L) {
                    Text(
                        "Available Shapes (${PfpShapeRegistry.allShapes.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp)
                    )
                }
            }

            // 32 Shapes
            items(PfpShapeRegistry.allShapes.size) { index ->
                val item = PfpShapeRegistry.allShapes[index]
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
                            RotatingPfpShapeContainer(
                                shapeKey = item.key,
                                animateRotation = animateRotation,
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
                                        Text(
                                            text = item.label.firstOrNull()?.toString() ?: "?",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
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
