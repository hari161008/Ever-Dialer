package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.PhotoSizeSelectLarge
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun FavouritesSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var favoritesInList by remember(settingsVer) {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_FAVORITES_IN_LIST, false))
    }

    var favoritesGridColumns by remember(settingsVer) {
        mutableIntStateOf(prefs.getInt(PreferenceManager.KEY_FAVORITES_GRID_COLUMNS, 0))
    }

    var favoritesGridSize by remember(settingsVer) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_FAVORITES_GRID_SIZE, 1.0f).coerceIn(0.70f, 1.30f))
    }

    var favoritesPfpShape by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_FAVORITES_PFP_SHAPE, "circle") ?: "circle")
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Favourites",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        val scrollState = rememberScrollState()
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)

            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Layout Style"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Show favourites in list",
                            supporting = "Display favourite contacts in a vertical list instead of a grid",
                            leadingIcon = Icons.Outlined.FormatListBulleted,
                            iconContainerColor = Color(0xFFE91E63),
                            checked = favoritesInList,
                            modifier = Modifier.settingsSearchHighlight("favorites_in_list", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                favoritesInList = it
                                prefs.setBoolean(PreferenceManager.KEY_FAVORITES_IN_LIST, it)
                            }
                        )

                        AnimatedVisibility(
                            visible = !favoritesInList,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                            val pillCorner = (appRoundness * (14f / 28f)).dp
                            Column {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // Number of grids (columns) selector
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .settingsSearchHighlight("favorites_grid_columns", highlightedKey) { highlightedKey = null }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                                            color = Color(0xFF2196F3).copy(alpha = 0.14f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Outlined.GridView,
                                                    contentDescription = null,
                                                    tint = Color(0xFF2196F3),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Number of grids"),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose how many columns appear per row"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                        ) {
                                            Text(
                                                if (favoritesGridColumns in 2..5) "$favoritesGridColumns" else com.coolappstore.everdialer.by.svhp.controller.util.tr("Auto"),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val columnOptions = listOf(
                                            0 to com.coolappstore.everdialer.by.svhp.controller.util.tr("Auto"),
                                            2 to "2",
                                            3 to "3",
                                            4 to "4",
                                            5 to "5"
                                        )
                                        columnOptions.forEach { (cols, label) ->
                                            val selected = favoritesGridColumns == cols
                                            Surface(
                                                onClick = {
                                                    favoritesGridColumns = cols
                                                    prefs.setInt(PreferenceManager.KEY_FAVORITES_GRID_COLUMNS, cols)
                                                },
                                                shape = RoundedCornerShape(pillCorner),
                                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                                border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(40.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                        color = if (selected) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // Grid size slider
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .settingsSearchHighlight("favorites_grid_size", highlightedKey) { highlightedKey = null }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp),
                                            color = Color(0xFF009688).copy(alpha = 0.14f),
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Outlined.PhotoSizeSelectLarge,
                                                    contentDescription = null,
                                                    tint = Color(0xFF009688),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Grid size"),
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Adjust card and avatar size in grid view"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                        ) {
                                            Text(
                                                "${(favoritesGridSize * 100).roundToInt()}%",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    RivoSlider(
                                        value = favoritesGridSize,
                                        onValueChange = { newSize ->
                                            favoritesGridSize = newSize
                                            prefs.setFloat(PreferenceManager.KEY_FAVORITES_GRID_SIZE, newSize)
                                        },
                                        valueRange = 0.70f..1.30f,
                                        steps = 11,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RivoAnimatedSection(delayMs = 20L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Profile Picture"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "PFP Shape",
                            supporting = PfpShapeRegistry.getDisplayLabel(favoritesPfpShape),
                            leadingIcon = if (favoritesPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                            iconContainerColor = Color(0xFF9C27B0),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("favorites_pfp_shape", highlightedKey) { highlightedKey = null },
                            onClick = {
                                navigator.navigate(
                                    PfpShapeChooserScreenDestination(
                                        title = "Favourites PFP Shape",
                                        shapePrefKey = PreferenceManager.KEY_FAVORITES_PFP_SHAPE,
                                        animatePrefKey = PreferenceManager.KEY_FAVORITES_PFP_SHAPE_ANIMATE
                                    )
                                )
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 20L) {
                SwipeActionConfigSection(sectionKey = "favourites")
            }
        }
        }
    }
}
