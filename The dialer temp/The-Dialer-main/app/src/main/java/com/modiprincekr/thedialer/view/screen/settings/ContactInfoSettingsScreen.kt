package com.modiprincekr.thedialer.view.screen.settings

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.FilterNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.view.screen.settings.CardDivider
import com.modiprincekr.thedialer.view.components.RivoAnimatedSection
import com.modiprincekr.thedialer.view.components.RivoExpressiveCard
import com.modiprincekr.thedialer.view.components.RivoListItem
import com.modiprincekr.thedialer.view.components.RivoSwitchListItem
import com.modiprincekr.thedialer.view.components.SettingsPillTopAppBar
import com.modiprincekr.thedialer.view.components.rivoHeadingColor
import com.modiprincekr.thedialer.view.components.settingsSearchHighlight
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import com.modiprincekr.thedialer.view.theme.expressive.PfpShapeRegistry
import com.modiprincekr.thedialer.view.theme.expressive.RotatingPfpShapeContainer
import com.modiprincekr.thedialer.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorPurple = Color(0xFF9C27B0)
private val ColorIndigo = Color(0xFF3F51B5)

private data class ContactInfoElementOption(
    val key: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val contactInfoElementOptions = listOf(
    ContactInfoElementOption("quick_actions",         "Quick Actions",                                Icons.Default.Call),
    ContactInfoElementOption("contact_info",          "Contact Info",                                 Icons.Default.Info),
    ContactInfoElementOption("social",                "Social",                                       Icons.Default.Share),
    ContactInfoElementOption("description",           "Description (Synced Notes)",                   Icons.Default.Description),
    ContactInfoElementOption("notes",                 "Note (Phone Only)",                            Icons.Default.Note),
    ContactInfoElementOption("events",                "Events & More",                                Icons.Default.Event),
    ContactInfoElementOption("recent_activity",       "Recent Activity",                              Icons.Default.History),
    ContactInfoElementOption("choose_sim",            "Choose Sim",                                   Icons.Default.SimCard),
    ContactInfoElementOption("calling_backgrounds",   "Background And Contact PFP Customisation",     Icons.Default.Wallpaper),
    ContactInfoElementOption("ringtone",              "Ringtone",                                     Icons.Default.MusicNote),
    ContactInfoElementOption("choose_default_number", "Choose Default Number",                        Icons.Default.Numbers),
    ContactInfoElementOption("saved_in",              "Saved In",                                     Icons.Default.Storage),
    ContactInfoElementOption("contact_info_settings", "Contact Info Settings",                        Icons.Default.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContactInfoSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var contactsLauncherIconEnabled by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACTS_LAUNCHER_ICON_ENABLED, false))
    }
    var contactsLauncherAppName by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Contacts") ?: "Contacts")
    }
    var contactsLauncherAppIcon by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_SELECTED_APP_ICON, "default") ?: "default")
    }
    var showContactsAppNameDialog by remember { mutableStateOf(false) }
    var showContactsAppIconDialog by remember { mutableStateOf(false) }

    var hideDuplicateNumbersInContact by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_HIDE_DUPLICATE_NUMBERS_IN_CONTACT, true))
    }

    var contactInfoPfpSize by remember {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_CONTACT_INFO_PFP_SIZE, 0.60f).coerceIn(0.10f, 1.0f))
    }
    var contactInfoPfpShape by remember {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE, "circle") ?: "circle")
    }
    var animateShapeRotation by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE, true))
    }
    var showPfpShapeDialog by remember { mutableStateOf(false) }

    var showContactInfoElementsDialog by remember { mutableStateOf(false) }
    var contactInfoShowQuickActions        by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_QUICK_ACTIONS, true)) }
    var contactInfoShowContactInfo         by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO, true)) }
    var contactInfoShowSocial              by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SOCIAL, true)) }
    var contactInfoShowDescription         by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_DESCRIPTION, true)) }
    var contactInfoShowNotes               by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_NOTES, true)) }
    var contactInfoShowEvents              by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_EVENTS, true)) }
    var contactInfoShowRecentActivity      by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RECENT_ACTIVITY, true)) }
    var contactInfoShowChooseSim           by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_SIM, true)) }
    var contactInfoShowCallingBackgrounds  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CALLING_BACKGROUNDS, true)) }
    var contactInfoShowRingtone            by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RINGTONE, true)) }
    var contactInfoShowChooseDefaultNumber by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_DEFAULT_NUMBER, true)) }
    var contactInfoShowSavedIn             by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SAVED_IN, true)) }
    var contactInfoShowContactInfoSettings by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO_SETTINGS, true)) }

    val contactInfoElementOrder = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString(PreferenceManager.KEY_CONTACT_INFO_ORDER, null)
            val savedKeys = PreferenceManager.parseContactInfoOrder(saved)
            addAll(savedKeys)
        }
    }
    fun persistContactInfoOrder() {
        prefs.setString(PreferenceManager.KEY_CONTACT_INFO_ORDER, contactInfoElementOrder.joinToString(","))
    }
    fun resetContactInfoElementsToDefault() {
        val defaults = PreferenceManager.DEFAULT_CONTACT_INFO_ORDER.split(",").map { it.trim() }.filter { it.isNotBlank() }
        contactInfoElementOrder.clear()
        contactInfoElementOrder.addAll(defaults)
        persistContactInfoOrder()
        contactInfoShowQuickActions        = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_QUICK_ACTIONS, true)
        contactInfoShowContactInfo         = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO, true)
        contactInfoShowSocial              = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SOCIAL, true)
        contactInfoShowDescription         = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_DESCRIPTION, true)
        contactInfoShowNotes               = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_NOTES, true)
        contactInfoShowEvents              = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_EVENTS, true)
        contactInfoShowRecentActivity      = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RECENT_ACTIVITY, true)
        contactInfoShowChooseSim           = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_SIM, true)
        contactInfoShowCallingBackgrounds  = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CALLING_BACKGROUNDS, true)
        contactInfoShowRingtone            = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RINGTONE, true)
        contactInfoShowChooseDefaultNumber = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_DEFAULT_NUMBER, true)
        contactInfoShowSavedIn             = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SAVED_IN, true)
        contactInfoShowContactInfoSettings = true; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO_SETTINGS, true)
    }

    if (showContactInfoElementsDialog) {
        val density = LocalDensity.current
        val haptic = LocalHapticFeedback.current
        val rowHeightDp = 52.dp
        val rowHeightPx = with(density) { rowHeightDp.toPx() }
        var draggedKey by remember { mutableStateOf<String?>(null) }
        var dragOffsetY by remember { mutableStateOf(0f) }

        fun contactInfoChecked(key: String): Boolean = when (key) {
            "quick_actions"         -> contactInfoShowQuickActions
            "contact_info"          -> contactInfoShowContactInfo
            "social"                -> contactInfoShowSocial
            "description"           -> contactInfoShowDescription
            "notes"                 -> contactInfoShowNotes
            "events"                -> contactInfoShowEvents
            "recent_activity"       -> contactInfoShowRecentActivity
            "choose_sim"            -> contactInfoShowChooseSim
            "calling_backgrounds"   -> contactInfoShowCallingBackgrounds
            "ringtone"              -> contactInfoShowRingtone
            "choose_default_number" -> contactInfoShowChooseDefaultNumber
            "saved_in"              -> contactInfoShowSavedIn
            "contact_info_settings" -> contactInfoShowContactInfoSettings
            else                    -> true
        }
        fun setContactInfoChecked(key: String, value: Boolean) {
            when (key) {
                "quick_actions"         -> { contactInfoShowQuickActions = value;        prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_QUICK_ACTIONS, value) }
                "contact_info"          -> { contactInfoShowContactInfo = value;         prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO, value) }
                "social"                -> { contactInfoShowSocial = value;              prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SOCIAL, value) }
                "description"           -> { contactInfoShowDescription = value;         prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_DESCRIPTION, value) }
                "notes"                 -> { contactInfoShowNotes = value;               prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_NOTES, value) }
                "events"                -> { contactInfoShowEvents = value;              prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_EVENTS, value) }
                "recent_activity"       -> { contactInfoShowRecentActivity = value;      prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RECENT_ACTIVITY, value) }
                "choose_sim"            -> { contactInfoShowChooseSim = value;           prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_SIM, value) }
                "calling_backgrounds"   -> { contactInfoShowCallingBackgrounds = value;  prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CALLING_BACKGROUNDS, value) }
                "ringtone"              -> { contactInfoShowRingtone = value;            prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_RINGTONE, value) }
                "choose_default_number" -> { contactInfoShowChooseDefaultNumber = value; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CHOOSE_DEFAULT_NUMBER, value) }
                "saved_in"              -> { contactInfoShowSavedIn = value;             prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_SAVED_IN, value) }
                "contact_info_settings" -> { contactInfoShowContactInfoSettings = value; prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_SHOW_CONTACT_INFO_SETTINGS, value) }
            }
        }

        AlertDialog(
            onDismissRequest = { showContactInfoElementsDialog = false },
            icon = { Icon(Icons.Default.Contacts, null, tint = ColorIndigo) },
            title = { Text("Contact Info Elements") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Choose which elements are visible, and drag the handle to reorder them in contact details.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Column {
                        contactInfoElementOrder.forEach { itemKey ->
                            val option = contactInfoElementOptions.firstOrNull { it.key == itemKey } ?: return@forEach
                            val isDragging = draggedKey == itemKey
                            key(itemKey) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    tonalElevation = if (isDragging) 6.dp else 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .zIndex(if (isDragging) 2f else 0f)
                                        .graphicsLayer {
                                            translationY = if (isDragging) dragOffsetY else 0f
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(rowHeightDp)
                                            .padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = option.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(option.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                        Checkbox(
                                            checked = contactInfoChecked(itemKey),
                                            onCheckedChange = { setContactInfoChecked(itemKey, it) },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = MaterialTheme.colorScheme.primary,
                                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.DragHandle,
                                            contentDescription = "Reorder ${option.label}",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .padding(start = 4.dp)
                                                .pointerInput(itemKey) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            draggedKey = itemKey
                                                            dragOffsetY = 0f
                                                        },
                                                        onDragEnd = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                            persistContactInfoOrder()
                                                        },
                                                        onDragCancel = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragOffsetY += dragAmount.y
                                                            val currentIdx = contactInfoElementOrder.indexOf(itemKey)
                                                            if (currentIdx != -1) {
                                                                val threshold = rowHeightPx * 0.6f
                                                                if (dragOffsetY > threshold && currentIdx < contactInfoElementOrder.lastIndex) {
                                                                    val item = contactInfoElementOrder.removeAt(currentIdx)
                                                                    contactInfoElementOrder.add(currentIdx + 1, item)
                                                                    dragOffsetY -= rowHeightPx
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                } else if (dragOffsetY < -threshold && currentIdx > 0) {
                                                                    val item = contactInfoElementOrder.removeAt(currentIdx)
                                                                    contactInfoElementOrder.add(currentIdx - 1, item)
                                                                    dragOffsetY -= rowHeightPx
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactInfoElementsDialog = false }) { Text("Done") }
            },
            dismissButton = {
                TextButton(onClick = { resetContactInfoElementsToDefault() }) { Text("Default") }
            }
        )
    }

    if (showPfpShapeDialog) {
        AlertDialog(
            onDismissRequest = { showPfpShapeDialog = false },
            title = { Text("Choose PFP Shape", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Animate Shape Rotation Toggle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    animateShapeRotation = !animateShapeRotation
                                    prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE, animateShapeRotation)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    "Animate Shape Rotation",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    "Smooth 360° rotating mask while contact photo stays upright",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = animateShapeRotation,
                                onCheckedChange = {
                                    animateShapeRotation = it
                                    prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE, it)
                                }
                            )
                        }
                    }

                    // 32 Shapes Scrollable Grid
                    Box(modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                        androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                            columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PfpShapeRegistry.allShapes.size) { index ->
                                val item = PfpShapeRegistry.allShapes[index]
                                val isSelected = contactInfoPfpShape == item.key
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            contactInfoPfpShape = item.key
                                            prefs.setString(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE, item.key)
                                            showPfpShapeDialog = false
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        RotatingPfpShapeContainer(
                                            shapeKey = item.key,
                                            shape = item.shape,
                                            animateRotation = animateShapeRotation && isSelected,
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.70f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Default.Person,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPfpShapeDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Contact Info",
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
                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            RivoAnimatedSection(delayMs = 0L) {
                Column {
                    Text(
                        "Contact Display",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Hide Duplicate Numbers In A Contact",
                            supporting = "Show only one of multiple identical or matching numbers saved under the same contact",
                            leadingIcon = Icons.Outlined.FilterNone,
                            iconContainerColor = ColorPurple,
                            checked = hideDuplicateNumbersInContact,
                            modifier = Modifier.settingsSearchHighlight("hide_duplicate_numbers_in_contact", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                hideDuplicateNumbersInContact = it
                                prefs.setBoolean(PreferenceManager.KEY_HIDE_DUPLICATE_NUMBERS_IN_CONTACT, it)
                            }
                        )
                        CardDivider()
                        RivoListItem(
                            headline = "Contact Info Elements",
                            supporting = "Toggle and drag to reorder elements in contact details",
                            leadingIcon = Icons.Default.Contacts,
                            iconContainerColor = ColorIndigo,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("contact_info_elements", highlightedKey) { highlightedKey = null },
                            onClick = { showContactInfoElementsDialog = true }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 20L) {
                Column {
                    Text(
                        "Contact Profile Picture",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        // PFP Size Slider
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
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
                                        color = Color(0xFF009688).copy(alpha = 0.15f),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.PhotoSizeSelectLarge,
                                                contentDescription = null,
                                                tint = Color(0xFF009688),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "PFP Size",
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
                                        "${(contactInfoPfpSize * 100).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Slider(
                                value = contactInfoPfpSize,
                                onValueChange = {
                                    contactInfoPfpSize = it
                                    prefs.setFloat(PreferenceManager.KEY_CONTACT_INFO_PFP_SIZE, it)
                                },
                                valueRange = 0.10f..1.0f,
                                steps = 17,
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                            )
                        }

                        CardDivider()

                        // PFP Shape Chooser
                        RivoListItem(
                            headline = "PFP Shape",
                            supporting = PfpShapeRegistry.getShapeItem(contactInfoPfpShape).label,
                            leadingIcon = if (contactInfoPfpShape == "square") Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                            iconContainerColor = Color(0xFF673AB7),
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = { showPfpShapeDialog = true }
                        )
                        CardDivider()
                        RivoSwitchListItem(
                            headline = "Animate Shape Rotation",
                            supporting = "Continuously rotate outer shape while photo remains upright",
                            leadingIcon = Icons.Default.RotateRight,
                            iconContainerColor = Color(0xFF3F51B5),
                            checked = animateShapeRotation,
                            onCheckedChange = {
                                animateShapeRotation = it
                                prefs.setBoolean(PreferenceManager.KEY_CONTACT_INFO_PFP_SHAPE_ANIMATE, it)
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 40L) {
                SwipeActionConfigSection(sectionKey = "contacts")
            }

            RivoAnimatedSection(delayMs = 50L) {
                Column {
                    Text(
                        text = "App Drawer Shortcut",
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Contacts app icon in App Drawer",
                            supporting = "Show a dedicated icon in your app drawer to launch Contacts directly",
                            leadingIcon = Icons.Outlined.Apps,
                            iconContainerColor = ColorIndigo,
                            checked = contactsLauncherIconEnabled,
                            modifier = Modifier.settingsSearchHighlight("contacts_app_icon", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { enabled ->
                                contactsLauncherIconEnabled = enabled
                                prefs.setBoolean(PreferenceManager.KEY_CONTACTS_LAUNCHER_ICON_ENABLED, enabled)
                                updateContactsLauncherAlias(context, enabled, contactsLauncherAppName, contactsLauncherAppIcon)
                            }
                        )

                        AnimatedVisibility(
                            visible = contactsLauncherIconEnabled,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                CardDivider()
                                RivoListItem(
                                    headline = "App name",
                                    supporting = contactsLauncherAppName,
                                    leadingIcon = Icons.Outlined.Badge,
                                    iconContainerColor = Color(0xFF009688),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { showContactsAppNameDialog = true }
                                )
                                CardDivider()
                                val contactsIconLabel = contactsAppIconLabel(contactsLauncherAppIcon)
                                RivoListItem(
                                    headline = "App icon",
                                    supporting = contactsIconLabel,
                                    leadingIcon = Icons.Outlined.Palette,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { showContactsAppIconDialog = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showContactsAppNameDialog) {
        val nameOptions = listOf("Contacts", "Ever Contacts", "People")
        AlertDialog(
            onDismissRequest = { showContactsAppNameDialog = false },
            title = { Text("Contacts App Name", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    nameOptions.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    contactsLauncherAppName = option
                                    prefs.setString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, option)
                                    updateContactsLauncherAlias(context, contactsLauncherIconEnabled, option, contactsLauncherAppIcon)
                                    showContactsAppNameDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = contactsLauncherAppName == option, onClick = null)
                            Spacer(Modifier.width(10.dp))
                            Text(option, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactsAppNameDialog = false }) { Text("Close") }
            }
        )
    }

    if (showContactsAppIconDialog) {
        val iconOptions = listOf("default", "phone", "google", "nothing", "lineageos")
        AlertDialog(
            onDismissRequest = { showContactsAppIconDialog = false },
            title = { Text("Contacts App Icon", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    iconOptions.forEach { key ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    contactsLauncherAppIcon = key
                                    prefs.setString(PreferenceManager.KEY_CONTACTS_LAUNCHER_SELECTED_APP_ICON, key)
                                    updateContactsLauncherAlias(context, contactsLauncherIconEnabled, contactsLauncherAppName, key)
                                    showContactsAppIconDialog = false
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = contactsLauncherAppIcon == key, onClick = null)
                            Spacer(Modifier.width(10.dp))
                            Text(contactsAppIconLabel(key), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactsAppIconDialog = false }) { Text("Close") }
            }
        )
    }
}

private fun contactsAppIconLabel(iconKey: String): String = when (iconKey) {
    "phone" -> "Classic Phone"
    "google" -> "Google"
    "nothing" -> "NOTHING"
    "lineageos" -> "LineageOS"
    else -> "Default"
}

internal fun updateContactsLauncherAlias(
    context: Context,
    enabled: Boolean,
    appName: String,
    iconKey: String
) {
    val pm = context.packageManager
    val nameMap = mapOf(
        "Contacts" to "Contacts",
        "Ever Contacts" to "EverContacts",
        "People" to "People"
    )
    val icons = listOf("default", "phone", "google", "nothing", "lineageos")
    val iconSuffixMap = mapOf(
        "default" to "",
        "phone" to "_Phone",
        "google" to "_Google",
        "nothing" to "_Nothing",
        "lineageos" to "_LineageOS"
    )

    val targetName = nameMap[appName] ?: "Contacts"
    val targetIcon = iconSuffixMap[iconKey] ?: ""
    val targetAlias = "${context.packageName}.ContactsLauncherAlias${targetName}${targetIcon}"

    for ((_, nameSuffix) in nameMap) {
        for (icon in icons) {
            val iconSuffix = iconSuffixMap[icon] ?: ""
            val componentName = "${context.packageName}.ContactsLauncherAlias${nameSuffix}${iconSuffix}"
            try {
                val shouldEnable = enabled && (componentName == targetAlias)
                val newState = if (shouldEnable) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                val current = pm.getComponentEnabledSetting(ComponentName(context.packageName, componentName))
                if (current != newState) {
                    pm.setComponentEnabledSetting(
                        ComponentName(context.packageName, componentName),
                        newState,
                        PackageManager.DONT_KILL_APP
                    )
                }
            } catch (_: Exception) {}
        }
    }
}
