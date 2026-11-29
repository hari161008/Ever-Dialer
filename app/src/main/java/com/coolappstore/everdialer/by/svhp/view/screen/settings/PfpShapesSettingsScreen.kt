package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeChooserDialog
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorTeal = Color(0xFF009688)
private val ColorGreen = Color(0xFF4CAF50)
private val ColorPink = Color(0xFFE91E63)
private val ColorBlue = Color(0xFF2196F3)
private val ColorPurple = Color(0xFF9C27B0)
private val ColorOrange = Color(0xFFFF9800)
private val ColorIndigo = Color(0xFF3F51B5)

private data class PfpScreenTarget(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val shapePrefKey: String,
    val animatePrefKey: String,
    val searchKey: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun PfpShapesSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var showApplyAllDialog by remember { mutableStateOf(false) }

    val appSections = remember {
        listOf(
            PfpScreenTarget(
                title = "Contacts",
                description = "Contacts list & contact picker avatars",
                icon = Icons.Outlined.Contacts,
                color = ColorTeal,
                shapePrefKey = PreferenceManager.KEY_CONTACTS_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_CONTACTS_PFP_SHAPE_ANIMATE,
                searchKey = "contacts_pfp_shape"
            ),
            PfpScreenTarget(
                title = "Call Logs",
                description = "Call history & recent call avatars",
                icon = Icons.Outlined.Call,
                color = ColorGreen,
                shapePrefKey = PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE_ANIMATE,
                searchKey = "call_logs_pfp_shape"
            ),
            PfpScreenTarget(
                title = "Favourites",
                description = "Starred & favourite contacts grid",
                icon = Icons.Outlined.Star,
                color = ColorPink,
                shapePrefKey = PreferenceManager.KEY_FAVORITES_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_FAVORITES_PFP_SHAPE_ANIMATE,
                searchKey = "favorites_pfp_shape"
            ),
            PfpScreenTarget(
                title = "Dialpad",
                description = "Quick dial search result avatars",
                icon = Icons.Outlined.Dialpad,
                color = ColorBlue,
                shapePrefKey = PreferenceManager.KEY_DIALPAD_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_DIALPAD_PFP_SHAPE_ANIMATE,
                searchKey = "dialpad_pfp_shape"
            ),
            PfpScreenTarget(
                title = "Contact Info",
                description = "Contact details screen profile header",
                icon = Icons.Outlined.Person,
                color = ColorPurple,
                shapePrefKey = PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE,
                searchKey = "contact_info_pfp_shape"
            ),
            PfpScreenTarget(
                title = "SMS",
                description = "SMS conversation list & chat headers",
                icon = Icons.Outlined.Chat,
                color = ColorOrange,
                shapePrefKey = PreferenceManager.KEY_SMS_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE,
                searchKey = "sms_pfp_shape"
            )
        )
    }

    val callUiSections = remember {
        listOf(
            PfpScreenTarget(
                title = "Incoming Call UI",
                description = "Incoming call screen caller avatar",
                icon = Icons.Outlined.CallReceived,
                color = ColorGreen,
                shapePrefKey = PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_INCOMING_CUSTOM_PFP_SHAPE_ANIMATE,
                searchKey = "incoming_pfp_shape"
            ),
            PfpScreenTarget(
                title = "Ongoing Call UI",
                description = "Active & ongoing call screen avatar",
                icon = Icons.Outlined.PhoneInTalk,
                color = ColorBlue,
                shapePrefKey = PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE,
                animatePrefKey = PreferenceManager.KEY_ONGOING_CUSTOM_PFP_SHAPE_ANIMATE,
                searchKey = "ongoing_pfp_shape"
            )
        )
    }

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "PFP Shapes",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSearchEntryPoint(navigator = navigator)

            // ── Quick Action: Apply to All Screens ───────────────────────
            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        "Global Action",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Apply Shape to All Screens",
                            supporting = "Set the same avatar shape and rotation across all 8 screens at once",
                            leadingIcon = Icons.Outlined.AutoAwesome,
                            iconContainerColor = ColorIndigo,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("apply_all_pfp_shapes", highlightedKey) { highlightedKey = null },
                            onClick = { showApplyAllDialog = true }
                        )
                    }
                }
            }

            // ── App Sections ─────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    Text(
                        "App Sections",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        appSections.forEachIndexed { index, target ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                            val shapePref = remember(settingsVer) {
                                prefs.getString(target.shapePrefKey, "circle") ?: "circle"
                            }
                            val isAnimate = remember(settingsVer) {
                                prefs.getBoolean(target.animatePrefKey, false)
                            }
                            val label = PfpShapeRegistry.getDisplayLabel(shapePref)
                            val supportingText = if (isAnimate) "$label · 360° Rotating" else label

                            RivoListItem(
                                headline = target.title,
                                supporting = supportingText,
                                leadingIcon = target.icon,
                                iconContainerColor = target.color,
                                trailingStartContent = {
                                    val firstKey = PfpShapeRegistry.parseShapeKeys(shapePref).firstOrNull() ?: "circle"
                                    val shape = PfpShapeRegistry.getShape(firstKey)
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(shape)
                                            .background(target.color.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = target.color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight(target.searchKey, highlightedKey) { highlightedKey = null },
                                onClick = {
                                    navigator.navigate(
                                        PfpShapeChooserScreenDestination(
                                            title = "${target.title} PFP Shape",
                                            shapePrefKey = target.shapePrefKey,
                                            animatePrefKey = target.animatePrefKey
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // ── Call UI Screens ──────────────────────────────────────────
            RivoAnimatedSection(delayMs = 80L) {
                Column {
                    Text(
                        "Call UI Screens",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        callUiSections.forEachIndexed { index, target ->
                            if (index > 0) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                            val shapePref = remember(settingsVer) {
                                prefs.getString(target.shapePrefKey, "circle") ?: "circle"
                            }
                            val isAnimate = remember(settingsVer) {
                                prefs.getBoolean(target.animatePrefKey, false)
                            }
                            val label = PfpShapeRegistry.getDisplayLabel(shapePref)
                            val supportingText = if (isAnimate) "$label · 360° Rotating" else label

                            RivoListItem(
                                headline = target.title,
                                supporting = supportingText,
                                leadingIcon = target.icon,
                                iconContainerColor = target.color,
                                trailingStartContent = {
                                    val firstKey = PfpShapeRegistry.parseShapeKeys(shapePref).firstOrNull() ?: "circle"
                                    val shape = PfpShapeRegistry.getShape(firstKey)
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(shape)
                                            .background(target.color.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = null,
                                            tint = target.color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                },
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight(target.searchKey, highlightedKey) { highlightedKey = null },
                                onClick = {
                                    navigator.navigate(
                                        PfpShapeChooserScreenDestination(
                                            title = "${target.title} PFP Shape",
                                            shapePrefKey = target.shapePrefKey,
                                            animatePrefKey = target.animatePrefKey
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showApplyAllDialog) {
        val allTargets = remember { appSections + callUiSections }
        var tempAnimate by remember { mutableStateOf(false) }
        val currentSampleShape = remember(settingsVer) {
            prefs.getString(PreferenceManager.KEY_CONTACTS_PFP_SHAPE, "circle") ?: "circle"
        }

        PfpShapeChooserDialog(
            currentShapeKey = currentSampleShape,
            animateRotation = tempAnimate,
            onAnimateRotationChange = { tempAnimate = it },
            onSelectShape = { chosenKey ->
                allTargets.forEach { target ->
                    prefs.setString(target.shapePrefKey, chosenKey)
                    prefs.setBoolean(target.animatePrefKey, tempAnimate)
                }
            },
            onDismiss = { showApplyAllDialog = false },
            title = "Apply Shape to All Screens"
        )
    }
}
