package com.modiprincekr.thedialer.view.screen.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Animation
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.view.components.ExpressiveAvatar
import com.modiprincekr.thedialer.view.components.RivoExpressiveCard
import com.modiprincekr.thedialer.view.components.RivoSwitchListItem
import com.modiprincekr.thedialer.view.components.SettingsPillTopAppBar
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import com.modiprincekr.thedialer.view.theme.expressive.PfpShapeItem
import com.modiprincekr.thedialer.view.theme.expressive.PfpShapeRegistry
import com.modiprincekr.thedialer.view.theme.expressive.RotatingPfpShapeContainer
import com.modiprincekr.thedialer.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private data class PfpScreenTab(
    val key: String,
    val label: String
)

private val PFP_SCREEN_TABS = listOf(
    PfpScreenTab("all", "All Screens"),
    PfpScreenTab("calls", "Calls"),
    PfpScreenTab("contacts", "Contacts"),
    PfpScreenTab("messages", "Messages"),
    PfpScreenTab("calling_ui", "Calling UI")
)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun PfpShapesScreen(
    navigator: DestinationsNavigator
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var selectedTab by remember { mutableStateOf("all") }
    var animateRotation by remember(settingsVer) {
        mutableStateOf(prefs.isAnimatePfpShapeRotation())
    }
    val selectedShapeForTab = remember(settingsVer, selectedTab) {
        if (selectedTab == "all") prefs.getSelectedPfpShape()
        else prefs.getPfpShapeForScreen(selectedTab)
    }

    val shapeRows = remember { PfpShapeRegistry.allShapes.chunked(2) }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SettingsPillTopAppBar(
                title = "PFP Shapes",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 24.dp + navBarBottom
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "pfp_preview_header") {
                RivoExpressiveCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PFP_SCREEN_TABS.forEach { tab ->
                                FilterChip(
                                    selected = selectedTab == tab.key,
                                    onClick = { selectedTab = tab.key },
                                    label = { Text(tab.label) }
                                )
                            }
                        }

                        ExpressiveAvatar(
                            name = "The Dialer",
                            photoUri = null,
                            size = 96.dp,
                            shapeKey = selectedShapeForTab,
                            animateRotation = animateRotation,
                            autoColorAvatars = false
                        )

                        val activeItem = PfpShapeRegistry.getShapeItem(selectedShapeForTab)
                        val tabTitle = PFP_SCREEN_TABS.firstOrNull { it.key == selectedTab }?.label ?: "All Screens"
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = activeItem.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Active for $tabTitle • ${PfpShapeRegistry.allShapes.size} expressive shapes",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item(key = "pfp_animate_toggle") {
                RivoExpressiveCard {
                    RivoSwitchListItem(
                        headline = "Animate Shape Rotation",
                        supporting = "Smoothly rotate expressive avatar frames while keeping photos upright",
                        leadingIcon = Icons.Outlined.Animation,
                        iconContainerColor = Color(0xFF9C27B0),
                        checked = animateRotation,
                        onCheckedChange = {
                            animateRotation = it
                            prefs.setAnimatePfpShapeRotation(it)
                        }
                    )
                }
            }

            items(
                items = shapeRows,
                key = { row -> row.joinToString("_") { it.key } }
            ) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        PfpShapeGalleryCard(
                            item = item,
                            isSelected = item.key == selectedShapeForTab,
                            animateRotation = animateRotation,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                prefs.setPfpShapeForScreen(selectedTab, item.key)
                            }
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PfpShapeGalleryCard(
    item: PfpShapeItem,
    isSelected: Boolean,
    animateRotation: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val border = if (isSelected) {
        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = border,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                RotatingPfpShapeContainer(
                    shapeKey = item.key,
                    animateRotation = animateRotation,
                    modifier = Modifier.size(68.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "TD",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(20.dp)
                    )
                }
            }

            Text(
                text = item.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
        }
    }
}
