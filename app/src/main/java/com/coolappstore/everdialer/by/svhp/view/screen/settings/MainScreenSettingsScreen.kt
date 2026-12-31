package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Dialpad
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MarkChatRead
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneCallback
import androidx.compose.material.icons.outlined.PictureInPicture
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.CallLogsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactInfoSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialpadSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.FavouritesSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NavigationSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NotesSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue   = Color(0xFF2196F3)
private val ColorGreen  = Color(0xFF4CAF50)
private val ColorOrange = Color(0xFFFF9800)
private val ColorPurple = Color(0xFF9C27B0)
private val ColorIndigo = Color(0xFF3F51B5)
private val ColorPink   = Color(0xFFE91E63)
private val ColorTeal   = Color(0xFF009688)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun MainScreenSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val prefs = koinInject<PreferenceManager>()
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    var showMainSearchBar by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_MAIN_SEARCH_BAR, true))
    }
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    // ── Context Menu Elements ──────────────────────────────────────────────
    var showContextMenuDialog by remember { mutableStateOf(false) }
    var showSmsContextMenuDialog by remember { mutableStateOf(false) }
    var activeContextMenuSection by remember { mutableStateOf<String?>(null) }

    data class ContextMenuSection(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val contextMenuSections = listOf(
        ContextMenuSection("favorites", "Favourites", Icons.Outlined.FavoriteBorder),
        ContextMenuSection("call_logs", "Call Logs",  Icons.Outlined.History),
        ContextMenuSection("contacts",  "Contacts",   Icons.Outlined.Person),
        ContextMenuSection("sms",       "SMS",        Icons.AutoMirrored.Filled.Chat)
    )

    data class ContextMenuItemOption(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val contextMenuItemsBySection = mapOf(
        "favorites" to listOf(
            ContextMenuItemOption("select",          "Select",                    Icons.Default.CheckBox),
            ContextMenuItemOption("call",             "Call",                      Icons.Default.Call),
            ContextMenuItemOption("send_sms",         "Send SMS",                  Icons.Default.Message),
            ContextMenuItemOption("call_chat_via",    "Call/Chat Via",             Icons.AutoMirrored.Filled.Chat),
            ContextMenuItemOption("search_web",       "Web search",                Icons.Default.Search),
            ContextMenuItemOption("view_details",     "View Details",              Icons.Default.Info),
            ContextMenuItemOption("fake_call",        "Fake Call",                 Icons.Outlined.PhoneCallback),
            ContextMenuItemOption("remove_favorite",  "Remove from Favourites",    Icons.Default.Favorite)
        ),
        "call_logs" to listOf(
            ContextMenuItemOption("select",           "Select",                    Icons.Default.CheckBox),
            ContextMenuItemOption("call_back",         "Call back",                 Icons.Default.Call),
            ContextMenuItemOption("view_contact",      "View contact",              Icons.Default.Person),
            ContextMenuItemOption("edit_contact",      "Edit contact",              Icons.Default.Edit),
            ContextMenuItemOption("copy_number",       "Copy number",               Icons.Default.ContentCopy),
            ContextMenuItemOption("add_to_contacts",   "Add contact",               Icons.Default.PersonAdd),
            ContextMenuItemOption("share",             "Share contact",             Icons.Default.Share),
            ContextMenuItemOption("call_chat_via",     "Call/Chat Via",             Icons.AutoMirrored.Filled.Chat),
            ContextMenuItemOption("send_text",         "Send text",                 Icons.AutoMirrored.Filled.Message),
            ContextMenuItemOption("search_truecaller", "Search Truecaller",         Icons.Default.Search),
            ContextMenuItemOption("search_web",        "Web search",                Icons.Default.Search),
            ContextMenuItemOption("move_contact",      "Move contact",              Icons.Default.DriveFileMove),
            ContextMenuItemOption("toggle_favorite",   "Add/Remove Favourites",     Icons.Default.Favorite),
            ContextMenuItemOption("block_number",      "Block/Unblock number",      Icons.Default.Block),
            ContextMenuItemOption("fake_call",         "Fake Call",                 Icons.Outlined.PhoneCallback),
            ContextMenuItemOption("delete_call_log",   "Delete from call log",      Icons.Default.Delete)
        ),
        "contacts" to listOf(
            ContextMenuItemOption("select",           "Select",                    Icons.Default.CheckBox),
            ContextMenuItemOption("call",             "Call",                      Icons.Default.Call),
            ContextMenuItemOption("view_contact",      "View contact",              Icons.Default.Person),
            ContextMenuItemOption("edit_contact",      "Edit contact",              Icons.Default.Edit),
            ContextMenuItemOption("copy_number",       "Copy number",               Icons.Default.ContentCopy),
            ContextMenuItemOption("share_contact",     "Share contact",             Icons.Default.Share),
            ContextMenuItemOption("call_chat_via",     "Call/Chat Via",             Icons.AutoMirrored.Filled.Chat),
            ContextMenuItemOption("send_text",         "Send text",                 Icons.AutoMirrored.Filled.Message),
            ContextMenuItemOption("search_web",        "Web search",                Icons.Default.Search),
            ContextMenuItemOption("move_contact",      "Move contact",              Icons.Default.DriveFileMove),
            ContextMenuItemOption("toggle_favorite",   "Add/Remove Favourites",     Icons.Default.Favorite),
            ContextMenuItemOption("block_contact",     "Block/Unblock contact",     Icons.Default.Block),
            ContextMenuItemOption("fake_call",         "Fake Call",                 Icons.Outlined.PhoneCallback),
            ContextMenuItemOption("delete_contact",    "Delete contact",            Icons.Default.Delete)
        ),
        "sms_section" to listOf(
            ContextMenuItemOption("call",               "Call",                      Icons.Default.Call),
            ContextMenuItemOption("float",              "Float",                     Icons.Outlined.PictureInPicture),
            ContextMenuItemOption("pin_chat",           "Pin chat",                  Icons.Default.PushPin),
            ContextMenuItemOption("mute_notifications", "Mute notifications",        Icons.Default.NotificationsOff),
            ContextMenuItemOption("mark_read_unread",   "Mark as read/unread",       Icons.Outlined.MarkChatRead),
            ContextMenuItemOption("select",             "Select",                    Icons.Default.CheckBox),
            ContextMenuItemOption("search_web",         "Web search",                Icons.Default.Search),
            ContextMenuItemOption("block_number",       "Block number",              Icons.Outlined.Block),
            ContextMenuItemOption("delete",             "Delete",                    Icons.Outlined.Delete)
        ),
        "sms_chat" to listOf(
            ContextMenuItemOption("pin_message",        "Pin message",               Icons.Default.PushPin),
            ContextMenuItemOption("star_message",       "Star message",              Icons.Default.Star),
            ContextMenuItemOption("select",             "Select",                    Icons.Default.CheckBox),
            ContextMenuItemOption("copy_text",          "Copy text",                 Icons.Default.ContentCopy),
            ContextMenuItemOption("search_web",         "Web search",                Icons.Default.Search),
            ContextMenuItemOption("delete",             "Delete",                    Icons.Outlined.Delete)
        )
    )

    fun contextMenuShowKey(section: String, itemKey: String) = "context_menu_${section}_show_$itemKey"
    fun contextMenuOrderKey(section: String) = "context_menu_${section}_order"

    val contextMenuOrders = remember {
        mutableStateMapOf<String, MutableList<String>>().apply {
            val allConfigurableSections = listOf("favorites", "call_logs", "contacts", "sms_section", "sms_chat")
            allConfigurableSections.forEach { sectionKey ->
                val validKeys = contextMenuItemsBySection[sectionKey].orEmpty().map { it.key }
                val saved = prefs.getString(contextMenuOrderKey(sectionKey), null)
                val savedKeys = saved?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
                val list = mutableStateListOf<String>()
                list.addAll(savedKeys.filter { it in validKeys })
                validKeys.forEach { key -> if (key !in list) list.add(key) }
                if (sectionKey == "call_logs") {
                    val copyIdx = list.indexOf("copy_number")
                    val addIdx = list.indexOf("add_to_contacts")
                    val deleteIdx = list.indexOf("delete_call_log")
                    if (copyIdx != -1 && addIdx != -1) {
                        if (deleteIdx != -1 && addIdx > deleteIdx) {
                            list.removeAt(addIdx)
                            val newCopyIdx = list.indexOf("copy_number")
                            list.add(newCopyIdx + 1, "add_to_contacts")
                            prefs.setString(contextMenuOrderKey(sectionKey), list.joinToString(","))
                        } else if (addIdx != copyIdx + 1 && (deleteIdx == -1 || copyIdx < deleteIdx)) {
                            list.removeAt(addIdx)
                            val newCopyIdx = list.indexOf("copy_number")
                            list.add(newCopyIdx + 1, "add_to_contacts")
                            prefs.setString(contextMenuOrderKey(sectionKey), list.joinToString(","))
                        }
                    }
                }
                if (sectionKey == "contacts" && "call" in list) {
                    val selectIdx = list.indexOf("select")
                    val callIdx = list.indexOf("call")
                    val deleteIdx = list.indexOf("delete_contact")
                    if (deleteIdx != -1 && callIdx > deleteIdx) {
                        list.removeAt(callIdx)
                        val targetIdx = if (selectIdx != -1) selectIdx + 1 else 0
                        list.add(targetIdx, "call")
                        prefs.setString(contextMenuOrderKey(sectionKey), list.joinToString(","))
                    }
                }
                this[sectionKey] = list
            }
        }
    }
    fun persistContextMenuOrder(section: String) {
        val order = contextMenuOrders[section] ?: return
        prefs.setString(contextMenuOrderKey(section), order.joinToString(","))
    }

    val dialogOptionShape = RoundedCornerShape((appRoundness * (10f / 28f)).dp)

    if (showContextMenuDialog) {
        AlertDialog(
            onDismissRequest = { showContextMenuDialog = false },
            icon = { Icon(Icons.Default.ViewWeek, null, tint = ColorOrange) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Context Menu Elements")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose a section to view and customize its long-press context menu."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Column {
                        contextMenuSections.forEach { section ->
                            Surface(
                                shape = dialogOptionShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .clickable {
                                        showContextMenuDialog = false
                                        if (section.key == "sms") {
                                            showSmsContextMenuDialog = true
                                        } else {
                                            activeContextMenuSection = section.key
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = section.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(section.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showContextMenuDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
            }
        )
    }

    if (showSmsContextMenuDialog) {
        AlertDialog(
            onDismissRequest = { showSmsContextMenuDialog = false },
            icon = { Icon(Icons.AutoMirrored.Filled.Chat, null, tint = ColorOrange) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("SMS Context Menu")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which SMS context menu you want to customize."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = dialogOptionShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSmsContextMenuDialog = false
                                    activeContextMenuSection = "sms_section"
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("SMS section"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Surface(
                            shape = dialogOptionShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSmsContextMenuDialog = false
                                    activeContextMenuSection = "sms_chat"
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QuestionAnswer,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("SMS Chat"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSmsContextMenuDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSmsContextMenuDialog = false
                    showContextMenuDialog = true
                }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Back")) }
            }
        )
    }

    activeContextMenuSection?.let { sectionKey ->
        val sectionLabel = when (sectionKey) {
            "sms_section" -> "SMS Section"
            "sms_chat"    -> "SMS Chat"
            else          -> contextMenuSections.firstOrNull { it.key == sectionKey }?.label ?: sectionKey
        }
        val sectionIcon = when (sectionKey) {
            "sms_section" -> Icons.AutoMirrored.Filled.Chat
            "sms_chat"    -> Icons.Default.QuestionAnswer
            else          -> contextMenuSections.firstOrNull { it.key == sectionKey }?.icon ?: Icons.Default.ViewWeek
        }
        val sectionItems = contextMenuItemsBySection[sectionKey].orEmpty()
        val sectionOrder = contextMenuOrders[sectionKey]

        if (sectionOrder != null && sectionItems.isNotEmpty()) {
            val density = LocalDensity.current
            val haptic = LocalHapticFeedback.current
            val rowHeightDp = 52.dp
            val rowHeightPx = with(density) { rowHeightDp.toPx() }
            var draggedKey by remember(sectionKey) { mutableStateOf<String?>(null) }
            var dragOffsetY by remember(sectionKey) { mutableStateOf(0f) }

            fun itemChecked(itemKey: String) = prefs.getBoolean(contextMenuShowKey(sectionKey, itemKey), true)
            fun setItemChecked(itemKey: String, value: Boolean) {
                prefs.setBoolean(contextMenuShowKey(sectionKey, itemKey), value)
            }

            AlertDialog(
                onDismissRequest = { activeContextMenuSection = null },
                icon = { Icon(sectionIcon, null, tint = ColorOrange) },
                title = { Text("$sectionLabel Context Menu") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which entries are visible, and drag the handle to reorder them in the context menu."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        val maxListHeight = (LocalConfiguration.current.screenHeightDp.dp * 0.55f).coerceAtLeast(240.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = maxListHeight)
                                .verticalScroll(rememberScrollState())
                        ) {
                            sectionOrder.forEach { itemKey ->
                                val option = sectionItems.firstOrNull { it.key == itemKey } ?: return@forEach
                                val isDragging = draggedKey == itemKey
                                key(itemKey) {
                                    Surface(
                                        shape = dialogOptionShape,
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
                                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(option.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                            Checkbox(
                                                checked = itemChecked(itemKey),
                                                onCheckedChange = { setItemChecked(itemKey, it) },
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
                                                                persistContextMenuOrder(sectionKey)
                                                            },
                                                            onDragCancel = {
                                                                draggedKey = null
                                                                dragOffsetY = 0f
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragOffsetY += dragAmount.y
                                                                val currentIdx = sectionOrder.indexOf(itemKey)
                                                                if (currentIdx != -1) {
                                                                    val threshold = rowHeightPx * 0.6f
                                                                    if (dragOffsetY > threshold && currentIdx < sectionOrder.lastIndex) {
                                                                        val item = sectionOrder.removeAt(currentIdx)
                                                                        sectionOrder.add(currentIdx + 1, item)
                                                                        dragOffsetY -= rowHeightPx
                                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                    } else if (dragOffsetY < -threshold && currentIdx > 0) {
                                                                        val item = sectionOrder.removeAt(currentIdx)
                                                                        sectionOrder.add(currentIdx - 1, item)
                                                                        dragOffsetY += rowHeightPx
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
                    TextButton(onClick = { activeContextMenuSection = null }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        val wasSms = sectionKey in listOf("sms_section", "sms_chat")
                        activeContextMenuSection = null
                        if (wasSms) {
                            showSmsContextMenuDialog = true
                        } else {
                            showContextMenuDialog = true
                        }
                    }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Back")) }
                }
            )
        }
    }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Main Screen",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                paddingValues.calculateBottomPadding()
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    end = 16.dp,
                    bottom = 24.dp + navBarBottom
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    SettingsSearchEntryPoint(navigator = navigator)
                }

                // Category 1: Screens & Views
                item {
                    RivoAnimatedSection(delayMs = 20L) {
                        Column {
                            RivoSectionHeader("Screens & Views")
                            RivoExpressiveCard {
                                RivoListItem(
                                    headline = "Call Logs",
                                    supporting = "Customize call log grouping, SIM icons, call counts, formatting and auto-deletion",
                                    leadingIcon = Icons.Outlined.Call,
                                    iconContainerColor = ColorGreen,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("call_logs_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(CallLogsSettingsScreenDestination()) }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Dialpad",
                                    supporting = "Customize dialpad memory, search list call logs, and startup behavior",
                                    leadingIcon = Icons.Outlined.Dialpad,
                                    iconContainerColor = ColorBlue,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("dialpad_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(DialpadSettingsScreenDestination()) }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Contacts",
                                    supporting = "Customize contacts to display and profile picture shape",
                                    leadingIcon = Icons.Outlined.Contacts,
                                    iconContainerColor = ColorTeal,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("contacts_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(ContactsSettingsScreenDestination()) }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Contact info",
                                    supporting = "Customize contact info display and duplicate numbers",
                                    leadingIcon = Icons.Outlined.Person,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("contact_info_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(ContactInfoSettingsScreenDestination()) }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Favourites",
                                    supporting = "Customize favourites layout and view mode",
                                    leadingIcon = Icons.Outlined.Star,
                                    iconContainerColor = ColorPink,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("favourites_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(FavouritesSettingsScreenDestination()) }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Notes",
                                    supporting = "Customize swipe actions and settings for notes",
                                    leadingIcon = Icons.Outlined.Description,
                                    iconContainerColor = ColorOrange,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("notes_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(NotesSettingsScreenDestination()) }
                                )
                            }
                        }
                    }
                }

                // Category 2: Navigation & Context Menus
                item {
                    RivoAnimatedSection(delayMs = 40L) {
                        Column {
                            RivoSectionHeader("Navigation & Menus")
                            RivoExpressiveCard {
                                RivoListItem(
                                    headline = "Navigation",
                                    supporting = "Customize tab sections, default tab, and bottom bar appearance",
                                    leadingIcon = Icons.Default.ViewWeek,
                                    iconContainerColor = ColorIndigo,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("navigation_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(NavigationSettingsScreenDestination()) }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoListItem(
                                    headline = "Context Menu Elements",
                                    supporting = "Customize Favourites, Call Logs, Contacts, and SMS context menus",
                                    leadingIcon = Icons.Default.MoreVert,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("context_menu_elements", highlightedKey) { highlightedKey = null },
                                    onClick = { showContextMenuDialog = true }
                                )
                                HorizontalDivider(
                                    Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Show Search Bar",
                                    supporting = "Show the search bar at the top of the main screens",
                                    leadingIcon = Icons.Default.Search,
                                    iconContainerColor = ColorBlue,
                                    checked = showMainSearchBar,
                                    modifier = Modifier.settingsSearchHighlight("show_main_search_bar", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        showMainSearchBar = it
                                        prefs.setBoolean(PreferenceManager.KEY_SHOW_MAIN_SEARCH_BAR, it)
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
