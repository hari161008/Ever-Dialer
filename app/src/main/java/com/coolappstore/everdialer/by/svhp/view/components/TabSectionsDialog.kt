package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.ViewWeek
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

data class TabSectionItem(val key: String, val label: String, val icon: ImageVector)

@Composable
fun TabSectionsDialog(
    onDismissRequest: () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val rowHeightDp = 52.dp
    val rowHeightPx = with(density) { rowHeightDp.toPx() }
    var draggedKey by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableStateOf(0f) }

    var tabShowFavorites  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_FAVORITES,  true)) }
    var tabShowCalls      by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_CALLS,      true)) }
    var tabShowContacts   by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_CONTACTS,   true)) }
    var tabShowSms        by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_SMS,        true)) }
    var tabShowVoicemail  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_VOICEMAIL,  false)) }
    var tabShowGroups     by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_GROUPS,     false)) }
    var tabShowRecordings by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_RECORDINGS, true)) }
    var tabShowGhostMode  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_GHOST_MODE,  false)) }
    var tabShowSearch     by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_SEARCH,     false)) }
    var tabShowNotes      by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_NOTES,      true)) }
    var tabShowDialpad    by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_DIALPAD,    false)) }
    var scrollIndication  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SCROLL_INDICATION,     false)) }
    var pillNav           by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PILL_NAV,              true)) }
    var slideToOpen       by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SLIDE_TO_OPEN,         true)) }
    var showDefaultTabDialog by remember { mutableStateOf(false) }
    var defaultTab        by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_DEFAULT_TAB, "calls") ?: "calls") }

    val tabOptions = remember {
        buildList {
            add(TabSectionItem("favorites",  "Favourites", Icons.Outlined.FavoriteBorder))
            add(TabSectionItem("calls",      "Calls",      Icons.Outlined.History))
            add(TabSectionItem("contacts",   "Contacts",   Icons.Outlined.Person))
            add(TabSectionItem("sms",        "SMS",        Icons.Outlined.Chat))
            add(TabSectionItem("voicemail",  "Voicemail",  Icons.Outlined.Voicemail))
            add(TabSectionItem("groups",     "Groups",     Icons.Outlined.Group))
            if (com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isCallRecorderAvailable) {
                add(TabSectionItem("recordings", "Recordings", Icons.Outlined.FiberManualRecord))
            }
            if (com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isGhostModeAvailable) {
                add(TabSectionItem("ghost_mode", "Ghost Mode", Icons.Outlined.VisibilityOff))
            }
            add(TabSectionItem("search",     "Search",     Icons.Default.Search))
            add(TabSectionItem("notes",      "Note",       Icons.Outlined.Note))
            add(TabSectionItem("dialpad",    "Dialpad",    Icons.Outlined.Dialpad))
        }
    }

    val tabOrder = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString(PreferenceManager.KEY_TAB_ORDER, null)
            val savedKeys = saved?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList()
            val validKeys = tabOptions.map { it.key }
            addAll(savedKeys.filter { it in validKeys })
            validKeys.forEach { key ->
                if (key !in this) {
                    if (key == "voicemail") {
                        val smsIdx = indexOf("sms")
                        if (smsIdx >= 0) add(smsIdx + 1, key) else add(key)
                    } else if (key == "ghost_mode") {
                        val recIdx = indexOf("recordings")
                        val grpIdx = indexOf("groups")
                        when {
                            recIdx >= 0 -> add(recIdx + 1, key)
                            grpIdx >= 0 -> add(grpIdx + 1, key)
                            else -> add(key)
                        }
                    } else if (key == "search") {
                        val ghostIdx = indexOf("ghost_mode")
                        val recIdx = indexOf("recordings")
                        val grpIdx = indexOf("groups")
                        when {
                            ghostIdx >= 0 -> add(ghostIdx + 1, key)
                            recIdx >= 0 -> add(recIdx + 1, key)
                            grpIdx >= 0 -> add(grpIdx + 1, key)
                            else -> add(key)
                        }
                    } else {
                        add(key)
                    }
                }
            }
        }
    }

    fun persistTabOrder() {
        prefs.setString(PreferenceManager.KEY_TAB_ORDER, tabOrder.joinToString(","))
    }

    fun tabChecked(key: String): Boolean = when (key) {
        "favorites"  -> tabShowFavorites
        "calls"      -> tabShowCalls
        "contacts"   -> tabShowContacts
        "sms"        -> tabShowSms
        "voicemail"  -> tabShowVoicemail
        "groups"     -> tabShowGroups
        "recordings" -> tabShowRecordings
        "ghost_mode" -> tabShowGhostMode
        "search"     -> tabShowSearch
        "notes"      -> tabShowNotes
        "dialpad"    -> tabShowDialpad
        else         -> true
    }

    fun setTabChecked(key: String, value: Boolean) {
        when (key) {
            "favorites"  -> { tabShowFavorites = value;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_FAVORITES,  value) }
            "calls"      -> { tabShowCalls = value;      prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_CALLS,      value) }
            "contacts"   -> { tabShowContacts = value;   prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_CONTACTS,   value) }
            "sms"        -> { tabShowSms = value;        prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_SMS,        value) }
            "voicemail"  -> { tabShowVoicemail = value;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_VOICEMAIL,  value) }
            "groups"     -> { tabShowGroups = value;     prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_GROUPS,     value) }
            "recordings" -> { tabShowRecordings = value; prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_RECORDINGS, value) }
            "ghost_mode" -> { tabShowGhostMode = value;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_GHOST_MODE, value) }
            "search"     -> { tabShowSearch = value;     prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_SEARCH,     value) }
            "notes"      -> { tabShowNotes = value;      prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_NOTES,      value) }
            "dialpad"    -> { tabShowDialpad = value;    prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_DIALPAD,    value) }
        }
    }

    fun resetTabSectionsToDefault() {
        val defaults = PreferenceManager.DEFAULT_TAB_ORDER.split(",").map { it.trim() }.filter { it.isNotBlank() }
        tabOrder.clear()
        tabOrder.addAll(defaults)
        persistTabOrder()
        tabShowFavorites  = true;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_FAVORITES,  true)
        tabShowCalls      = true;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_CALLS,      true)
        tabShowContacts   = true;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_CONTACTS,   true)
        tabShowSms        = true;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_SMS,        true)
        tabShowVoicemail  = false; prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_VOICEMAIL,  false)
        tabShowGroups     = false; prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_GROUPS,     false)
        tabShowRecordings = true;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_RECORDINGS, true)
        tabShowGhostMode  = false; prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_GHOST_MODE, false)
        tabShowSearch     = false; prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_SEARCH,     false)
        tabShowNotes      = true;  prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_NOTES,      true)
        tabShowDialpad    = false; prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_DIALPAD,    false)
        scrollIndication  = false; prefs.setBoolean(PreferenceManager.KEY_SCROLL_INDICATION,  false)
        pillNav           = true;  prefs.setBoolean(PreferenceManager.KEY_PILL_NAV,           true)
        slideToOpen       = true;  prefs.setBoolean(PreferenceManager.KEY_SLIDE_TO_OPEN,         true)
        defaultTab        = "calls"; prefs.setString(PreferenceManager.KEY_DEFAULT_TAB,          "calls")
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = { Icon(Icons.Default.ViewWeek, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Tab Sections")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which tabs are visible, and drag the handle to reorder them in the navigation bar."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                val maxListHeight = (LocalConfiguration.current.screenHeightDp.dp * 0.55f).coerceAtLeast(240.dp)
                val scrollState = rememberScrollState()
                val canScroll = scrollState.maxValue > 0

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxListHeight)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = if (canScroll) 10.dp else 0.dp)
                            .verticalScroll(scrollState)
                    ) {
                        tabOrder.forEach { tabKey ->
                            val option = tabOptions.firstOrNull { it.key == tabKey } ?: return@forEach
                            val isDragging = draggedKey == tabKey
                            key(tabKey) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isDragging) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceVariant,
                                    tonalElevation = if (isDragging) 8.dp else 0.dp,
                                    shadowElevation = if (isDragging) 6.dp else 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                        .zIndex(if (isDragging) 10f else 0f)
                                        .graphicsLayer {
                                            translationY = if (isDragging) dragOffsetY else 0f
                                            scaleX = if (isDragging) 1.02f else 1f
                                            scaleY = if (isDragging) 1.02f else 1f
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
                                            checked = tabChecked(tabKey),
                                            onCheckedChange = { setTabChecked(tabKey, it) },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = MaterialTheme.colorScheme.primary,
                                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.Filled.DragHandle,
                                            contentDescription = "Reorder ${option.label}",
                                            tint = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier
                                                .padding(start = 4.dp)
                                                .pointerInput(tabKey) {
                                                    detectDragGestures(
                                                        onDragStart = {
                                                            draggedKey = tabKey
                                                            dragOffsetY = 0f
                                                        },
                                                        onDragEnd = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                            persistTabOrder()
                                                        },
                                                        onDragCancel = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                            persistTabOrder()
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragOffsetY += dragAmount.y
                                                            val currentIdx = tabOrder.indexOf(tabKey)
                                                            if (currentIdx != -1) {
                                                                val threshold = rowHeightPx * 0.6f
                                                                if (dragOffsetY > threshold && currentIdx < tabOrder.lastIndex) {
                                                                    val item = tabOrder.removeAt(currentIdx)
                                                                    tabOrder.add(currentIdx + 1, item)
                                                                    dragOffsetY -= rowHeightPx
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                } else if (dragOffsetY < -threshold && currentIdx > 0) {
                                                                    val item = tabOrder.removeAt(currentIdx)
                                                                    tabOrder.add(currentIdx - 1, item)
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

                        Spacer(Modifier.height(10.dp))

                        // Separate container for Scroll indication and Pill style navigation
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            Column {
                                // Scroll indication toggle
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val newValue = !scrollIndication
                                            scrollIndication = newValue
                                            prefs.setBoolean(PreferenceManager.KEY_SCROLL_INDICATION, newValue)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.LinearScale,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Scroll Indication"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Show line indicator when tabs are scrollable"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    RivoSwitch(
                                        checked = scrollIndication,
                                        onCheckedChange = {
                                            scrollIndication = it
                                            prefs.setBoolean(PreferenceManager.KEY_SCROLL_INDICATION, it)
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // Pill style navigation toggle (copied from appearance settings)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val newValue = !pillNav
                                            pillNav = newValue
                                            prefs.setBoolean(PreferenceManager.KEY_PILL_NAV, newValue)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ViewStream,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Pill Style Navigation"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Show a floating pill-style nav bar instead of the standard bottom bar"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    RivoSwitch(
                                        checked = pillNav,
                                        onCheckedChange = {
                                            pillNav = it
                                            prefs.setBoolean(PreferenceManager.KEY_PILL_NAV, it)
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // Slide to Open toggle
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val newValue = !slideToOpen
                                            slideToOpen = newValue
                                            prefs.setBoolean(PreferenceManager.KEY_SLIDE_TO_OPEN, newValue)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Swipe,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Slide to Open"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Drag the highlighted pill to slide across tabs and switch on release"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    RivoSwitch(
                                        checked = slideToOpen,
                                        onCheckedChange = {
                                            slideToOpen = it
                                            prefs.setBoolean(PreferenceManager.KEY_SLIDE_TO_OPEN, it)
                                        }
                                    )
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )

                                // Default Tab Section container
                                val defaultTabLabel = remember(defaultTab) {
                                    tabOptions.firstOrNull { it.key == defaultTab }?.label ?: "Calls"
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showDefaultTabDialog = true }
                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tab,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Default Tab Section"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Choose which tab opens when the app starts (currently: $defaultTabLabel)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    if (canScroll) {
                        VerticalScrollIndicator(
                            scrollState = scrollState,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
        },
        dismissButton = {
            TextButton(onClick = { resetTabSectionsToDefault() }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default")) }
        }
    )

    if (showDefaultTabDialog) {
        DefaultTabSectionDialog(
            onDismissRequest = {
                showDefaultTabDialog = false
                defaultTab = prefs.getString(PreferenceManager.KEY_DEFAULT_TAB, "calls") ?: "calls"
            }
        )
    }
}

@Composable
private fun VerticalScrollIndicator(
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    BoxWithConstraints(
        modifier = modifier.width(10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val totalHeight = maxHeight
        val viewport = scrollState.viewportSize.toFloat()
        val total = (scrollState.maxValue + scrollState.viewportSize).toFloat()
        val visibleRatio = if (total > 0f) (viewport / total).coerceIn(0.12f, 0.7f) else 0.3f
        val thumbHeight = (totalHeight * visibleRatio).coerceAtLeast(24.dp)
        val maxTravel = (totalHeight - thumbHeight).coerceAtLeast(0.dp)
        val scrollFraction = if (scrollState.maxValue > 0) {
            (scrollState.value.toFloat() / scrollState.maxValue.toFloat()).coerceIn(0f, 1f)
        } else 0f

        val thumbOffset = maxTravel * scrollFraction
        val animatedOffset by animateDpAsState(
            targetValue = thumbOffset,
            animationSpec = spring(stiffness = Spring.StiffnessHigh),
            label = "vScrollThumbOffset"
        )

        val isDark = isSystemInDarkTheme()
        val trackColor = if (isDark) {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        }
        val indicatorColor = MaterialTheme.colorScheme.primary

        // Track in pill style
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
                .pointerInput(scrollState.maxValue) {
                    detectTapGestures { tapOffset ->
                        if (scrollState.maxValue > 0 && size.height > 0) {
                            val targetFraction = (tapOffset.y / size.height.toFloat()).coerceIn(0f, 1f)
                            coroutineScope.launch {
                                scrollState.animateScrollTo((targetFraction * scrollState.maxValue).toInt())
                            }
                        }
                    }
                }
        ) {
            // Pill thumb indicator
            Box(
                modifier = Modifier
                    .offset(y = animatedOffset)
                    .width(4.dp)
                    .height(thumbHeight)
                    .clip(RoundedCornerShape(50))
                    .background(indicatorColor)
            )
        }
    }
}

@Composable
fun DefaultTabSectionDialog(
    onDismissRequest: () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var defaultTab by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_DEFAULT_TAB, "calls") ?: "calls")
    }

    val tabOptions = remember {
        listOfNotNull(
            TabSectionItem("favorites",  "Favourites", Icons.Outlined.FavoriteBorder),
            TabSectionItem("calls",      "Calls",      Icons.Outlined.History),
            TabSectionItem("contacts",   "Contacts",   Icons.Outlined.Person),
            TabSectionItem("sms",        "SMS",        Icons.Outlined.Chat),
            TabSectionItem("voicemail",  "Voicemail",  Icons.Outlined.Voicemail),
            TabSectionItem("groups",     "Groups",     Icons.Outlined.Group),
            TabSectionItem("recordings", "Recordings", Icons.Outlined.FiberManualRecord),
            if (com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isGhostModeAvailable) TabSectionItem("ghost_mode", "Ghost Mode", Icons.Outlined.VisibilityOff) else null,
            TabSectionItem("notes",      "Note",       Icons.Outlined.Note)
        )
    }

    val availableTabOptions = remember(settingsVer) {
        tabOptions.filter { option ->
            when (option.key) {
                "favorites"  -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_FAVORITES, true)
                "calls"      -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_CALLS, true)
                "contacts"   -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_CONTACTS, true)
                "sms"        -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_SMS, true)
                "voicemail"  -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_VOICEMAIL, false)
                "groups"     -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_GROUPS, false)
                "recordings" -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_RECORDINGS, true)
                "ghost_mode" -> com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isGhostModeAvailable && prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_GHOST_MODE, false)
                "notes"      -> prefs.getBoolean(PreferenceManager.KEY_TAB_SHOW_NOTES, true)
                else         -> true
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = { Icon(Icons.Default.Tab, null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default Tab Section")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which tab opens when the app starts."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                availableTabOptions.forEach { option ->
                    val isSelected = defaultTab == option.key
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    defaultTab = option.key
                                    prefs.setString(PreferenceManager.KEY_DEFAULT_TAB, option.key)
                                }
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                option.label,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    defaultTab = option.key
                                    prefs.setString(PreferenceManager.KEY_DEFAULT_TAB, option.key)
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary,
                                    unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
        }
    )
}

