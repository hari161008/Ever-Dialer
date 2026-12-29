package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.roundToInt
import com.coolappstore.everdialer.by.svhp.controller.util.MissedCallDurationStore
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

private val ColorBlue   = Color(0xFF2196F3)
private val ColorGreen  = Color(0xFF4CAF50)
private val ColorPurple = Color(0xFF9C27B0)
private val ColorTeal   = Color(0xFF009688)
private val ColorRed    = Color(0xFFE53935)
private val ColorAmber  = Color(0xFFFFC107)
private val ColorOrange = Color(0xFFFF9800)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun CallLogsSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var callLogsPfpShape by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE, "circle") ?: "circle")
    }

    val isRtlLayout = androidx.compose.ui.platform.LocalLayoutDirection.current == androidx.compose.ui.unit.LayoutDirection.Rtl
    var dialpadFabX by remember {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_RECENTS_DIALPAD_FAB_X, if (isRtlLayout) 0f else 1f).coerceIn(0f, 1f))
    }
    var dialpadFabSize by remember {
        mutableFloatStateOf(
            prefs.getFloat(PreferenceManager.KEY_RECENTS_DIALPAD_FAB_SIZE, PreferenceManager.DEFAULT_RECENTS_DIALPAD_FAB_SIZE)
                .coerceIn(PreferenceManager.MIN_RECENTS_DIALPAD_FAB_SIZE, PreferenceManager.MAX_RECENTS_DIALPAD_FAB_SIZE)
        )
    }

    var groupCallsByLatest by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_GROUP_CALLS_BY_LATEST, false)) }
    var combineGroupCalls by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_COMBINE_GROUP_CALLS, true)) }
    var showSimsInCallLogs by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_SIMS_IN_CALL_LOGS, prefs.getShowSimsInCallLogsDefault())) }
    var showTotalCallsMade by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_TOTAL_CALLS_MADE, false)) }
    var nameNonContactsAsUnknown by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_NAME_NON_CONTACTS_AS_UNKNOWN, true)) }
    var showNumbersInCallLogs by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_NUMBERS_IN_CALL_LOGS, true)) }
    var showThirdPartyCallLogs by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_THIRD_PARTY_CALL_LOGS, false)) }
    var disabledThirdPartyCallLogApps by remember {
        mutableStateOf(
            context.getSharedPreferences("rivo_prefs", android.content.Context.MODE_PRIVATE)
                .getStringSet(PreferenceManager.KEY_DISABLED_THIRD_PARTY_CALL_LOG_APPS, emptySet())
                ?.toSet() ?: emptySet()
        )
    }
    var hasNotificationAccess by remember {
        mutableStateOf(context.packageName in androidx.core.app.NotificationManagerCompat.getEnabledListenerPackages(context))
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                hasNotificationAccess = context.packageName in androidx.core.app.NotificationManagerCompat.getEnabledListenerPackages(context)
                disabledThirdPartyCallLogApps = context.getSharedPreferences("rivo_prefs", android.content.Context.MODE_PRIVATE)
                    .getStringSet(PreferenceManager.KEY_DISABLED_THIRD_PARTY_CALL_LOG_APPS, emptySet())
                    ?.toSet() ?: emptySet()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var autoDeleteUnknownEnabled by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED, false)) }
    var autoDeleteUnknownValue by remember { mutableStateOf(prefs.getInt(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_VALUE, 1).toString()) }
    var autoDeleteUnknownUnit by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_UNIT, "days") ?: "days") }
    var callTimeFormat24h by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, false)) }
    var showTalkTimeInCallLogs by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_TALK_TIME_IN_CALL_LOGS, false)) }
    var showMissedCallDuration by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_MISSED_CALL_DURATION, false)) }
    var autoResetMissedCallDurationEnabled by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, false)) }
    var autoResetMissedCallDurationValue by remember { mutableStateOf(prefs.getInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, 24).toString()) }
    var autoResetMissedCallDurationUnit by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, "hours") ?: "hours") }

    // Call UI section checkboxes dialog
    var showCallUIDialog   by remember { mutableStateOf(false) }
    var showCategoriesDialog by remember { mutableStateOf(false) }
    var showDefaultCategoryDialog by remember { mutableStateOf(false) }
    var defaultCallCategory by remember { mutableStateOf(prefs.getDefaultCallCategory()) }
    var callUIShowToday    by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_TODAY, true)) }
    var callUIShowMissed   by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_MISSED, true)) }
    var callUIShowIncoming by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_INCOMING, true)) }
    var callUIShowOutgoing by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_OUTGOING, true)) }
    var callUIShowCallTime by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_CALL_TIME, true)) }
    var callUIShowContacts by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_CONTACTS, false)) }
    var callUIShowGroups   by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_UI_SHOW_GROUPS, false)) }
    var callUIContainerSize by remember {
        mutableFloatStateOf(
            prefs.getFloat(
                PreferenceManager.KEY_CALL_UI_CONTAINER_SIZE,
                PreferenceManager.DEFAULT_CALL_UI_CONTAINER_SIZE
            ).coerceIn(80f, 150f)
        )
    }

    data class CallUIOption(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val callUIOptions = listOf(
        CallUIOption("today",     "Today",     Icons.AutoMirrored.Filled.CallReceived),
        CallUIOption("missed",    "Missed",    Icons.AutoMirrored.Filled.CallMissed),
        CallUIOption("incoming",  "Incoming",  Icons.AutoMirrored.Filled.CallReceived),
        CallUIOption("outgoing",  "Outgoing",  Icons.AutoMirrored.Filled.CallMade),
        CallUIOption("call_time", "Call Time", Icons.Default.Timer),
        CallUIOption("contacts",  "Contacts",  Icons.Default.People),
        CallUIOption("groups",    "Groups",    Icons.Default.Group)
    )

    val callUIOrder = remember {
        mutableStateListOf<String>().apply {
            val saved = prefs.getString(PreferenceManager.KEY_CALL_UI_ORDER, null)
            val savedKeys = PreferenceManager.parseCallUIOrder(saved)
            addAll(savedKeys)
        }
    }
    fun persistCallUIOrder() {
        prefs.setString(PreferenceManager.KEY_CALL_UI_ORDER, callUIOrder.joinToString(","))
    }
    fun resetCallUIToDefault() {
        val defaults = PreferenceManager.DEFAULT_CALL_UI_ORDER.split(",").map { it.trim() }.filter { it.isNotBlank() }
        callUIOrder.clear()
        callUIOrder.addAll(defaults)
        persistCallUIOrder()
        callUIShowToday    = true;  prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_TODAY,    true)
        callUIShowMissed   = true;  prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_MISSED,   true)
        callUIShowIncoming = true;  prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_INCOMING, true)
        callUIShowOutgoing = true;  prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_OUTGOING, true)
        callUIShowCallTime = true;  prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_CALL_TIME, true)
        callUIShowContacts = false; prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_CONTACTS,  false)
        callUIShowGroups   = false; prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_GROUPS,    false)
        callUIContainerSize = PreferenceManager.DEFAULT_CALL_UI_CONTAINER_SIZE
        prefs.setFloat(PreferenceManager.KEY_CALL_UI_CONTAINER_SIZE, PreferenceManager.DEFAULT_CALL_UI_CONTAINER_SIZE)
    }

    if (showCallUIDialog) {
        val density = LocalDensity.current
        val haptic = LocalHapticFeedback.current
        val rowHeightDp = 52.dp
        val rowHeightPx = with(density) { rowHeightDp.toPx() }
        var draggedKey by remember { mutableStateOf<String?>(null) }
        var dragOffsetY by remember { mutableStateOf(0f) }

        fun callUIChecked(key: String): Boolean = when (key) {
            "today"     -> callUIShowToday
            "missed"    -> callUIShowMissed
            "incoming"  -> callUIShowIncoming
            "outgoing"  -> callUIShowOutgoing
            "call_time" -> callUIShowCallTime
            "contacts"  -> callUIShowContacts
            "groups"    -> callUIShowGroups
            else        -> true
        }
        fun setCallUIChecked(key: String, value: Boolean) {
            when (key) {
                "today"     -> { callUIShowToday = value;    prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_TODAY,    value) }
                "missed"    -> { callUIShowMissed = value;   prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_MISSED,   value) }
                "incoming"  -> { callUIShowIncoming = value; prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_INCOMING, value) }
                "outgoing"  -> { callUIShowOutgoing = value; prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_OUTGOING, value) }
                "call_time" -> { callUIShowCallTime = value; prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_CALL_TIME, value) }
                "contacts"  -> { callUIShowContacts = value; prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_CONTACTS,  value) }
                "groups"    -> { callUIShowGroups = value;   prefs.setBoolean(PreferenceManager.KEY_CALL_UI_SHOW_GROUPS,    value) }
            }
        }

        AlertDialog(
            onDismissRequest = { showCallUIDialog = false },
            icon = { Icon(Icons.Default.Dashboard, null, tint = ColorOrange) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Calls Section Elements")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Toggle which stat cards appear in the Calls home screen, and drag the handle to reorder them."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    val maxListHeight = (LocalConfiguration.current.screenHeightDp.dp * 0.42f).coerceAtLeast(180.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxListHeight)
                            .verticalScroll(rememberScrollState())
                    ) {
                        callUIOrder.forEach { itemKey ->
                            val option = callUIOptions.firstOrNull { it.key == itemKey } ?: return@forEach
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
                                        if (itemKey == "today") {
                                            com.coolappstore.everdialer.by.svhp.view.screen.CrossedIncomingOutgoingIcon(
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                size = 18.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = option.icon,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(option.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                        Checkbox(
                                            checked = callUIChecked(itemKey),
                                            onCheckedChange = { setCallUIChecked(itemKey, it) },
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
                                                            persistCallUIOrder()
                                                        },
                                                        onDragCancel = {
                                                            draggedKey = null
                                                            dragOffsetY = 0f
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            dragOffsetY += dragAmount.y
                                                            val currentIdx = callUIOrder.indexOf(itemKey)
                                                            if (currentIdx != -1) {
                                                                val threshold = rowHeightPx * 0.6f
                                                                if (dragOffsetY > threshold && currentIdx < callUIOrder.lastIndex) {
                                                                    val item = callUIOrder.removeAt(currentIdx)
                                                                    callUIOrder.add(currentIdx + 1, item)
                                                                    dragOffsetY -= rowHeightPx
                                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                } else if (dragOffsetY < -threshold && currentIdx > 0) {
                                                                    val item = callUIOrder.removeAt(currentIdx)
                                                                    callUIOrder.add(currentIdx - 1, item)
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

                    HorizontalDivider(
                        modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Container size"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${callUIContainerSize.roundToInt()} dp",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        RivoSlider(
                            value = callUIContainerSize,
                            onValueChange = { newSize ->
                                callUIContainerSize = newSize
                                prefs.setFloat(PreferenceManager.KEY_CALL_UI_CONTAINER_SIZE, newSize)
                            },
                            valueRange = 80f..150f,
                            steps = 13,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCallUIDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
            },
            dismissButton = {
                TextButton(onClick = { resetCallUIToDefault() }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default")) }
            }
        )
    }

    if (showCategoriesDialog) {
        com.coolappstore.everdialer.by.svhp.view.components.CallCategoriesDialog(
            onDismissRequest = { showCategoriesDialog = false },
            onAddClick = {
                showCategoriesDialog = false
                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.CreateCallCategoryScreenDestination())
            },
            onEditClick = { categoryId ->
                showCategoriesDialog = false
                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.CreateCallCategoryScreenDestination(categoryId = categoryId))
            }
        )
    }

    if (showDefaultCategoryDialog) {
        val visibleCategories = remember(showDefaultCategoryDialog) {
            val all = prefs.getAllCallCategories()
            val hidden = prefs.getHiddenCallCategories()
            all.filterNot { hidden.contains(it.id) }
        }
        AlertDialog(
            onDismissRequest = { showDefaultCategoryDialog = false },
            icon = { Icon(Icons.Default.Tab, null, tint = ColorPurple) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default Category")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which category opens when the call logs screen starts."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    visibleCategories.forEach { option ->
                        val isSelected = defaultCallCategory == option.id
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
                                        defaultCallCategory = option.id
                                        prefs.setDefaultCallCategory(option.id)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (option.isCustom) Icons.Default.People else Icons.Default.Category,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    option.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        defaultCallCategory = option.id
                                        prefs.setDefaultCallCategory(option.id)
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
                TextButton(onClick = { showDefaultCategoryDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
            }
        )
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Call Logs",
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
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Calls Screen Elements"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Calls Section Elements",
                            supporting = "Toggle and drag to reorder Today, Missed, Outgoing, Call Time, Contacts, Groups cards",
                            leadingIcon = Icons.Default.Dashboard,
                            iconContainerColor = ColorOrange,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("calls_section_elements", highlightedKey) { highlightedKey = null },
                            onClick = { showCallUIDialog = true }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                        RivoListItem(
                            headline = "Category",
                            supporting = "Customize pills, reorder, visibility & custom categories",
                            leadingIcon = Icons.Default.Category,
                            iconContainerColor = ColorPurple,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("call_category", highlightedKey) { highlightedKey = null },
                            onClick = { showCategoriesDialog = true }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                        val allCallCategories = remember(showCategoriesDialog, showDefaultCategoryDialog) {
                            prefs.getAllCallCategories()
                        }
                        val currentCallCategoryLabel = remember(defaultCallCategory, allCallCategories) {
                            allCallCategories.firstOrNull { it.id == defaultCallCategory }?.name ?: "All"
                        }
                        RivoListItem(
                            headline = "Default Category",
                            supporting = "Choose which category opens when the call logs screen starts (currently: $currentCallCategoryLabel)",
                            leadingIcon = Icons.Default.Tab,
                            iconContainerColor = ColorPurple,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("call_default_category", highlightedKey) { highlightedKey = null },
                            onClick = { showDefaultCategoryDialog = true }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                        RivoListItem(
                            headline = "PFP Shape",
                            supporting = PfpShapeRegistry.getDisplayLabel(callLogsPfpShape),
                            leadingIcon = if (callLogsPfpShape.contains("square")) Icons.Outlined.CropSquare else Icons.Outlined.AccountCircle,
                            iconContainerColor = ColorPurple,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("call_logs_pfp_shape", highlightedKey) { highlightedKey = null },
                            onClick = {
                                navigator.navigate(
                                    PfpShapeChooserScreenDestination(
                                        title = "Call Logs PFP Shape",
                                        shapePrefKey = PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE,
                                        animatePrefKey = PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE_ANIMATE
                                    )
                                )
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 30L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad Button"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ColorTeal.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Dialpad, contentDescription = null, tint = ColorTeal, modifier = Modifier.size(20.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad Button Position"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Drag to move the dialpad button in call logs from far left to far right"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            // Live preview resembling the call-log screen with its floating dialpad button.
                            // Forced LTR so 0 is the physical far left and 1 the physical far right.
                            androidx.compose.runtime.CompositionLocalProvider(
                                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                            ) {
                                BoxWithConstraints(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        repeat(3) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Box(Modifier.size(28.dp).clip(androidx.compose.foundation.shape.CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)))
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Box(Modifier.width(110.dp).height(9.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)))
                                                    Box(Modifier.width(70.dp).height(7.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)))
                                                }
                                            }
                                        }
                                    }
                                    // Centre guide: at 50% the button centre must sit exactly on it.
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .width(1.dp)
                                            .fillMaxHeight()
                                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f))
                                    )
                                    val previewFabSize = (52f * dialpadFabSize).dp
                                    val previewMargin = 12.dp
                                    val previewTravel = (maxWidth - previewFabSize - previewMargin * 2).coerceAtLeast(0.dp)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        shadowElevation = 6.dp,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .absoluteOffset(x = previewMargin + previewTravel * dialpadFabX, y = (-12).dp)
                                            .size(previewFabSize)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Dialpad, contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad"), tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size((26f * dialpadFabSize).dp))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            androidx.compose.runtime.CompositionLocalProvider(
                                androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                            ) {
                                Column {
                                    RivoSlider(
                                        value = dialpadFabX,
                                        onValueChange = { dialpadFabX = (kotlin.math.round(it * 100f) / 100f).coerceIn(0f, 1f) },
                                        onValueChangeFinished = { prefs.setFloat(PreferenceManager.KEY_RECENTS_DIALPAD_FAB_X, dialpadFabX) },
                                        valueRange = 0f..1f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Far Left"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${kotlin.math.round(dialpadFabX * 100f)}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Far Right"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Dialpad Button Size"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("100% follows the app display size. Drag to make the floating dialpad button bigger or smaller on its own."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RivoSlider(
                                    value = dialpadFabSize,
                                    onValueChange = { dialpadFabSize = (kotlin.math.round(it * 20f) / 20f).coerceIn(PreferenceManager.MIN_RECENTS_DIALPAD_FAB_SIZE, PreferenceManager.MAX_RECENTS_DIALPAD_FAB_SIZE) },
                                    onValueChangeFinished = { prefs.setFloat(PreferenceManager.KEY_RECENTS_DIALPAD_FAB_SIZE, dialpadFabSize) },
                                    valueRange = PreferenceManager.MIN_RECENTS_DIALPAD_FAB_SIZE..PreferenceManager.MAX_RECENTS_DIALPAD_FAB_SIZE,
                                    steps = 27,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${kotlin.math.round(dialpadFabSize * 100f)}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, modifier = Modifier.width(52.dp))
                                IconButton(onClick = {
                                    dialpadFabSize = PreferenceManager.DEFAULT_RECENTS_DIALPAD_FAB_SIZE
                                    prefs.remove(PreferenceManager.KEY_RECENTS_DIALPAD_FAB_SIZE)
                                }) {
                                    Icon(Icons.Default.Refresh, contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Reset"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            RivoAnimatedSection(delayMs = 35L) {
                SwipeActionConfigSection(sectionKey = "call_logs")
            }

            RivoAnimatedSection(delayMs = 40L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Grouping & History"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Group numbers in call logs based on latest calls",
                            supporting = "Sort call logs by latest calls made and group numbers, showing total call count",
                            leadingIcon = Icons.Outlined.Layers,
                            iconContainerColor = ColorBlue,
                            checked = groupCallsByLatest,
                            modifier = Modifier.settingsSearchHighlight("group_calls_by_latest", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                groupCallsByLatest = it
                                prefs.setBoolean(PreferenceManager.KEY_GROUP_CALLS_BY_LATEST, it)
                                if (it) {
                                    showTotalCallsMade = true
                                    prefs.setBoolean(PreferenceManager.KEY_SHOW_TOTAL_CALLS_MADE, true)
                                } else {
                                    showTotalCallsMade = false
                                    prefs.setBoolean(PreferenceManager.KEY_SHOW_TOTAL_CALLS_MADE, false)
                                }
                            }
                        )
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("In call logs, long pressing the all button will show a menu to choose grouped based on number or by date."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show total number of calls made",
                            supporting = "Show the total call count for each contact or number in Call Logs",
                            leadingIcon = Icons.Outlined.Call,
                            iconContainerColor = ColorPurple,
                            checked = showTotalCallsMade,
                            modifier = Modifier.settingsSearchHighlight("show_total_calls_made", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                showTotalCallsMade = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_TOTAL_CALLS_MADE, it)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Combine and show group calls",
                            supporting = "Merge simultaneous or conference calls into one entry instead of showing them separately",
                            leadingIcon = Icons.Outlined.Group,
                            iconContainerColor = ColorTeal,
                            checked = combineGroupCalls,
                            modifier = Modifier.settingsSearchHighlight("combine_group_calls", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                combineGroupCalls = it
                                prefs.setBoolean(PreferenceManager.KEY_COMBINE_GROUP_CALLS, it)
                            }
                        )
                    }
                }
            }

            RivoAnimatedSection(delayMs = 55L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Caller & Entry Display"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Show Sims In Call Logs",
                            supporting = "Show a SIM icon with its number on calls in Call Logs",
                            leadingIcon = Icons.Outlined.SimCard,
                            iconContainerColor = ColorGreen,
                            checked = showSimsInCallLogs,
                            modifier = Modifier.settingsSearchHighlight("show_sims_call_logs", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                showSimsInCallLogs = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_SIMS_IN_CALL_LOGS, it)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Name non contacts as Unknown",
                            supporting = if (nameNonContactsAsUnknown) "Show \"Unknown\" as the name for numbers not in your contacts" else "Directly show the phone number instead of \"Unknown\"",
                            leadingIcon = Icons.Outlined.PersonOff,
                            iconContainerColor = ColorTeal,
                            checked = nameNonContactsAsUnknown,
                            modifier = Modifier.settingsSearchHighlight("name_non_contacts_as_unknown", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                nameNonContactsAsUnknown = it
                                prefs.setBoolean(PreferenceManager.KEY_NAME_NON_CONTACTS_AS_UNKNOWN, it)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show numbers in call logs",
                            supporting = "Show phone numbers below contact names in call logs. When disabled, numbers are hidden for saved contacts",
                            leadingIcon = Icons.Outlined.Numbers,
                            iconContainerColor = ColorBlue,
                            checked = showNumbersInCallLogs,
                            modifier = Modifier.settingsSearchHighlight("show_numbers_in_call_logs", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                showNumbersInCallLogs = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_NUMBERS_IN_CALL_LOGS, it)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Show call logs for 3rd party apps",
                            supporting = "Show calls from apps like WhatsApp, Telegram, Signal, Google Meet, Instagram, Discord, Messenger using Notification Access",
                            leadingIcon = Icons.Outlined.Apps,
                            iconContainerColor = ColorPurple,
                            checked = showThirdPartyCallLogs,
                            modifier = Modifier.settingsSearchHighlight("show_third_party_call_logs", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { enabled ->
                                showThirdPartyCallLogs = enabled
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_THIRD_PARTY_CALL_LOGS, enabled)
                                com.coolappstore.everdialer.by.svhp.feature.AppFeatures.syncCallRecordingComponentGuard(context)
                            }
                        )
                        if (showThirdPartyCallLogs) {
                            if (!hasNotificationAccess) {
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Outlined.Warning,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Notification Access required"),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Grant Notification Access so Ever Dialer can detect calls from 3rd-party apps."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        FilledTonalButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(
                                                        android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                                            .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                                    )
                                                }
                                            },
                                            shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                                        ) {
                                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Grant Notification Access"))
                                        }
                                    }
                                }
                            }
                            HorizontalDivider(
                                Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            )
                            val totalCachedCount = remember { CallLogThirdPartyAppsProvider.getCachedApps()?.size ?: 0 }
                            val appsSummary = when {
                                disabledThirdPartyCallLogApps.isEmpty() -> "All apps selected"
                                totalCachedCount > 0 -> "${(totalCachedCount - disabledThirdPartyCallLogApps.size).coerceAtLeast(0)} of $totalCachedCount apps selected"
                                else -> "${disabledThirdPartyCallLogApps.size} app${if (disabledThirdPartyCallLogApps.size == 1) "" else "s"} excluded"
                            }
                            RivoListItem(
                                headline = "Select Apps",
                                supporting = appsSummary,
                                leadingIcon = Icons.Outlined.Checklist,
                                iconContainerColor = ColorTeal,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    navigator.navigate(com.ramcosta.composedestinations.generated.destinations.ThirdPartyCallLogAppsScreenDestination())
                                }
                            )
                        }
                    }
                }
            }

            RivoAnimatedSection(delayMs = 70L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Time & Duration"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Call Time Format in call logs",
                            supporting = if (callTimeFormat24h) "Showing call times in 24-hour format" else "Showing call times in 12-hour format",
                            leadingIcon = Icons.Outlined.Schedule,
                            iconContainerColor = ColorAmber,
                            checked = callTimeFormat24h,
                            modifier = Modifier.settingsSearchHighlight("call_time_format", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                callTimeFormat24h = it
                                prefs.setBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, it)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Talk time in call logs",
                            supporting = if (showTalkTimeInCallLogs) "Showing call duration for answered calls below the time" else "Call duration hidden in call logs",
                            leadingIcon = Icons.Outlined.Timer,
                            iconContainerColor = ColorGreen,
                            checked = showTalkTimeInCallLogs,
                            modifier = Modifier.settingsSearchHighlight("talk_time_in_call_logs", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                showTalkTimeInCallLogs = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_TALK_TIME_IN_CALL_LOGS, it)
                            }
                        )
                        HorizontalDivider(
                            Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                        RivoSwitchListItem(
                            headline = "Missed Call Duration",
                            supporting = if (showMissedCallDuration) "Showing ringing duration for missed calls below the time" else "Missed call duration hidden in call logs",
                            leadingIcon = Icons.AutoMirrored.Filled.CallMissed,
                            iconContainerColor = ColorRed,
                            checked = showMissedCallDuration,
                            modifier = Modifier.settingsSearchHighlight("missed_call_duration", highlightedKey) { highlightedKey = null },
                            onCheckedChange = {
                                showMissedCallDuration = it
                                prefs.setBoolean(PreferenceManager.KEY_SHOW_MISSED_CALL_DURATION, it)
                            }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    autoResetMissedCallDurationEnabled = !autoResetMissedCallDurationEnabled
                                    prefs.setBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, autoResetMissedCallDurationEnabled)
                                    if (autoResetMissedCallDurationEnabled) {
                                        val n = autoResetMissedCallDurationValue.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                        autoResetMissedCallDurationValue = n.toString()
                                        prefs.setInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, n)
                                        prefs.setString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, autoResetMissedCallDurationUnit)
                                    }
                                }
                                .padding(start = 24.dp, end = 16.dp, top = 6.dp, bottom = 4.dp)
                        ) {
                            Checkbox(
                                checked = autoResetMissedCallDurationEnabled,
                                onCheckedChange = { checked ->
                                    autoResetMissedCallDurationEnabled = checked
                                    prefs.setBoolean(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_ENABLED, checked)
                                    if (checked) {
                                        val n = autoResetMissedCallDurationValue.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                        autoResetMissedCallDurationValue = n.toString()
                                        prefs.setInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, n)
                                        prefs.setString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, autoResetMissedCallDurationUnit)
                                    }
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Reset missed call duration every"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 68.dp, end = 16.dp, bottom = 8.dp, top = 2.dp)
                        ) {
                            OutlinedTextField(
                                value = autoResetMissedCallDurationValue,
                                onValueChange = { raw ->
                                    val digitsOnly = raw.filter { it.isDigit() }.take(4)
                                    autoResetMissedCallDurationValue = digitsOnly
                                    val n = digitsOnly.toIntOrNull()
                                    if (n != null && n > 0) {
                                        prefs.setInt(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_VALUE, n)
                                    }
                                },
                                enabled = autoResetMissedCallDurationEnabled,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.width(90.dp)
                            )
                            FilterChip(
                                selected = autoResetMissedCallDurationUnit == "hours",
                                onClick = {
                                    autoResetMissedCallDurationUnit = "hours"
                                    prefs.setString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, "hours")
                                },
                                enabled = autoResetMissedCallDurationEnabled,
                                label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Hours")) }
                            )
                            FilterChip(
                                selected = autoResetMissedCallDurationUnit == "days",
                                onClick = {
                                    autoResetMissedCallDurationUnit = "days"
                                    prefs.setString(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_UNIT, "days")
                                },
                                enabled = autoResetMissedCallDurationEnabled,
                                label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Days")) }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 68.dp, end = 16.dp, bottom = 14.dp, top = 4.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    MissedCallDurationStore.clear(context)
                                    prefs.setLong(PreferenceManager.KEY_AUTO_RESET_MISSED_CALL_DURATION_LAST_RESET, System.currentTimeMillis())
                                    prefs.notifyChanged()
                                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Missed call duration reset"), Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Reset right now"))
                            }
                        }
                    }
                }
            }

            RivoAnimatedSection(delayMs = 85L) {
                Column {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Auto Cleanup"),
                        style = MaterialTheme.typography.labelLarge,
                        color = rivoHeadingColor(),
                        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                    )
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Auto Delete Unknown No in call log",
                            supporting = if (autoDeleteUnknownEnabled)
                                "Deletes call log entries from unsaved numbers older than $autoDeleteUnknownValue ${if (autoDeleteUnknownUnit == "hours") "hour(s)" else "day(s)"}"
                            else "Set a duration below, then turn this on to remove old call log entries from numbers not in your contacts",
                            leadingIcon = Icons.Outlined.AutoDelete,
                            iconContainerColor = ColorRed,
                            checked = autoDeleteUnknownEnabled,
                            modifier = Modifier.settingsSearchHighlight("auto_delete_unknown_calllog", highlightedKey) { highlightedKey = null },
                            onCheckedChange = { enabled ->
                                autoDeleteUnknownEnabled = enabled
                                prefs.setBoolean(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED, enabled)
                                if (enabled) {
                                    val n = autoDeleteUnknownValue.toIntOrNull()?.coerceAtLeast(1) ?: 1
                                    autoDeleteUnknownValue = n.toString()
                                    prefs.setInt(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_VALUE, n)
                                    prefs.setString(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_UNIT, autoDeleteUnknownUnit)
                                    prefs.setLong(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED_AT, System.currentTimeMillis())
                                }
                            }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(start = 68.dp, end = 16.dp, bottom = 14.dp, top = 2.dp)
                        ) {
                            OutlinedTextField(
                                value = autoDeleteUnknownValue,
                                onValueChange = { raw ->
                                    val digitsOnly = raw.filter { it.isDigit() }.take(4)
                                    autoDeleteUnknownValue = digitsOnly
                                    val n = digitsOnly.toIntOrNull()
                                    if (n != null && n > 0) {
                                        prefs.setInt(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_VALUE, n)
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.width(90.dp)
                            )
                            FilterChip(
                                selected = autoDeleteUnknownUnit == "days",
                                onClick = {
                                    autoDeleteUnknownUnit = "days"
                                    prefs.setString(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_UNIT, "days")
                                },
                                label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Days")) }
                            )
                            FilterChip(
                                selected = autoDeleteUnknownUnit == "hours",
                                onClick = {
                                    autoDeleteUnknownUnit = "hours"
                                    prefs.setString(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_UNIT, "hours")
                                },
                                label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Hours")) }
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

private data class CallLogThirdPartyAppInfo(
    val packageName: String,
    val appName: String
)

private object CallLogThirdPartyAppsProvider {
    @Volatile
    private var cachedApps: List<CallLogThirdPartyAppInfo>? = null
    private val iconCache = java.util.concurrent.ConcurrentHashMap<String, androidx.compose.ui.graphics.ImageBitmap>()

    fun getCachedApps(): List<CallLogThirdPartyAppInfo>? = cachedApps
    fun getCachedIcon(packageName: String): androidx.compose.ui.graphics.ImageBitmap? = iconCache[packageName]

    suspend fun loadLaunchableApps(context: android.content.Context): List<CallLogThirdPartyAppInfo> {
        cachedApps?.let { return it }
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val pm = context.applicationContext.packageManager
            val intent = android.content.Intent(android.content.Intent.ACTION_MAIN, null).apply {
                addCategory(android.content.Intent.CATEGORY_LAUNCHER)
            }
            val resolved = try {
                pm.queryIntentActivities(intent, android.content.pm.PackageManager.MATCH_ALL)
            } catch (_: Exception) {
                pm.queryIntentActivities(intent, 0)
            }
            val list = resolved
                .distinctBy { it.activityInfo.packageName }
                .filter { it.activityInfo.packageName != context.packageName }
                .mapNotNull { info ->
                    runCatching {
                        CallLogThirdPartyAppInfo(
                            packageName = info.activityInfo.packageName,
                            appName = info.loadLabel(pm).toString()
                        )
                    }.getOrNull()
                }
                .sortedBy { it.appName.lowercase() }
            cachedApps = list
            list
        }
    }

    suspend fun loadAppIcon(context: android.content.Context, packageName: String): androidx.compose.ui.graphics.ImageBitmap? {
        iconCache[packageName]?.let { return it }
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            iconCache[packageName]?.let { return@withContext it }
            val pm = context.applicationContext.packageManager
            val bmp = runCatching {
                val d = pm.getApplicationIcon(packageName)
                val w = (d.intrinsicWidth.takeIf { it > 0 } ?: 96).coerceAtMost(96)
                val h = (d.intrinsicHeight.takeIf { it > 0 } ?: 96).coerceAtMost(96)
                val bitmap = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                d.setBounds(0, 0, canvas.width, canvas.height)
                d.draw(canvas)
                bitmap.asImageBitmap()
            }.getOrNull()
            if (bmp != null) iconCache[packageName] = bmp
            bmp
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ThirdPartyCallLogAppsScreen(navigator: DestinationsNavigator) {
    val context = LocalContext.current
    val rivoPrefs = remember { context.getSharedPreferences("rivo_prefs", android.content.Context.MODE_PRIVATE) }
    var apps by remember { mutableStateOf(CallLogThirdPartyAppsProvider.getCachedApps().orEmpty()) }
    var isLoading by remember { mutableStateOf(apps.isEmpty()) }
    var disabledApps by remember {
        mutableStateOf(
            rivoPrefs.getStringSet(PreferenceManager.KEY_DISABLED_THIRD_PARTY_CALL_LOG_APPS, emptySet())
                ?.toSet() ?: emptySet()
        )
    }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (apps.isEmpty()) isLoading = true
        apps = CallLogThirdPartyAppsProvider.loadLaunchableApps(context)
        isLoading = false
    }

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.appName.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }
    val enabledCount = remember(apps, disabledApps) { apps.count { it.packageName !in disabledApps } }
    val allSelected = apps.isNotEmpty() && enabledCount == apps.size

    fun updateDisabled(next: Set<String>) {
        disabledApps = next
        rivoPrefs.edit().putStringSet(PreferenceManager.KEY_DISABLED_THIRD_PARTY_CALL_LOG_APPS, next).apply()
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Select Apps",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
            padding.calculateBottomPadding()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Search apps")) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    unfocusedBorderColor = Color.Transparent
                )
            )
            if (apps.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (allSelected) "All apps selected" else "$enabledCount of ${apps.size} selected",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    FilledTonalButton(
                        onClick = {
                            val next = if (allSelected) apps.map { it.packageName }.toSet() else emptySet()
                            updateDisabled(next)
                        },
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (allSelected) "Deselect all" else "Select all"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            when {
                apps.isEmpty() && isLoading -> {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(30.dp))
                    }
                }
                filtered.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (apps.isEmpty()) "No apps found on this device" else "No apps match \"$query\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                else -> {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp + navBarBottom),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered.size, key = { filtered[it].packageName }) { idx ->
                            val app = filtered[idx]
                            val checked = app.packageName !in disabledApps
                            val iconBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
                                initialValue = CallLogThirdPartyAppsProvider.getCachedIcon(app.packageName),
                                key1 = app.packageName
                            ) {
                                if (value == null) value = CallLogThirdPartyAppsProvider.loadAppIcon(context, app.packageName)
                            }
                            Surface(
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val next = disabledApps.toMutableSet()
                                        if (checked) next.add(app.packageName) else next.remove(app.packageName)
                                        updateDisabled(next)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (iconBitmap != null) {
                                        androidx.compose.foundation.Image(
                                            bitmap = iconBitmap!!,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = app.appName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.appName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Switch(
                                        checked = checked,
                                        onCheckedChange = { isChecked ->
                                            val next = disabledApps.toMutableSet()
                                            if (isChecked) next.remove(app.packageName) else next.add(app.packageName)
                                            updateDisabled(next)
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
}
