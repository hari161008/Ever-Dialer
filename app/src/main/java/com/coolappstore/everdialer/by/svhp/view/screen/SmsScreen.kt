package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.layerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.rememberLayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.drawBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.blur
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.colorControls
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.lens
import com.coolappstore.everdialer.by.svhp.liquidglass.highlight.Highlight
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.SpeakerNotes
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsEventBus
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.graphics.Color
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import android.widget.Toast
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import android.telecom.TelecomManager
import com.coolappstore.everdialer.by.svhp.controller.util.ContextMenuPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot
import com.coolappstore.everdialer.by.svhp.view.components.SimSlotBadge
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.view.components.SwipeableItemContainer
import com.coolappstore.everdialer.by.svhp.view.components.SwipeActionItem
import com.coolappstore.everdialer.by.svhp.controller.FloatingSmsService
import com.coolappstore.everdialer.by.svhp.controller.util.SwipeActionHelper
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenu
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenuItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.ScrollHapticsEffect
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.TopBar
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.EaseInOutCubic
import com.coolappstore.everdialer.by.svhp.view.theme.TabTransitionStyle
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NewMessageScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsArchiveListScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsTrashListScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import com.coolappstore.everdialer.by.svhp.controller.util.ScheduledSmsManager
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.coolappstore.everdialer.by.svhp.controller.util.formatDate
import com.coolappstore.everdialer.by.svhp.controller.util.formatDateHeader
import com.coolappstore.everdialer.by.svhp.controller.util.formatTimeOnly
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader

internal val OTP_REGEX = Regex(
    """\b(otp|passcode|one[- ]time (?:password|passcode|code)|(?:verification|authentication|auth|security|secret|login|access|confirmation)[- ](?:code|pin|password)|your\s+(?:\w+\s+)?code\s+is|is\s+your\s+(?:\w+\s+)?(?:code|pin)|\d{4,8}\s+is\s+your|use\s+code\s+\d{4,8}|enter\s+(?:this\s+)?otp)\b|(?:\b(?:code|pin|otp)\s*[:=]\s*\d{4,8}\b)""",
    RegexOption.IGNORE_CASE
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Destination<RootGraph>(style = TabTransitionStyle::class)
@Composable
fun SmsScreen(
    navController: NavController,
    navigator: DestinationsNavigator,
    initialSharedText: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM: SmsViewModel = koinActivityViewModel()
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isSmsEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_ENABLED, false)
    }
    val fastEngine = remember(settingsVer) { prefs.isFastLogsSmsEnabled() }
    val fastTelecomSims = remember(fastEngine, context) {
        if (!fastEngine) Triple(false, null, null)
        else {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            val accounts = try { tm?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
            Triple(
                accounts.size >= 2,
                getPhoneAccountForSimSlot(context, accounts, 0),
                getPhoneAccountForSimSlot(context, accounts, 1)
            )
        }
    }

    var isDefaultSms by remember { mutableStateOf(DefaultSmsManager.isDefaultSms(context)) }
    var hasSmsPermissions by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val defaultSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultSms = DefaultSmsManager.isDefaultSms(context)
        hasSmsPermissions = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        smsVM.refreshConversations()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasSmsPermissions = permissions[Manifest.permission.READ_SMS] == true &&
                            permissions[Manifest.permission.SEND_SMS] == true
        if (hasSmsPermissions) {
            smsVM.refreshConversations()
        }
    }

    val rawConversations by smsVM.filteredConversations.collectAsState()
    val isLoading by smsVM.isLoading.collectAsState()
    val hasInitialLoaded by smsVM.hasInitialLoaded.collectAsState()
    val searchQuery by smsVM.searchQuery.collectAsState()
    val isScrollAnimEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, true)
    }

    // Show all unread messages in a dedicated section at the top (default: off -> pure time order)
    val showAllUnreadOnTop = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_ALL_UNREAD_ON_TOP, false)
    }
    val autoColor = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
    }
    val showAvatar = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)
    }
    val swipeRightAction = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SWIPE_RIGHT_ACTION, "none") ?: "none"
    }
    val swipeLeftAction = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SWIPE_LEFT_ACTION, "none") ?: "none"
    }

    val colorScheme = MaterialTheme.colorScheme
    val leftSwipeActionItem = remember(swipeLeftAction, colorScheme) {
        SwipeActionHelper.resolveActionItem(swipeLeftAction, colorScheme)
    }
    val rightSwipeActionItem = remember(swipeRightAction, colorScheme) {
        SwipeActionHelper.resolveActionItem(swipeRightAction, colorScheme)
    }

    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val listStates = remember { mutableMapOf<String, LazyListState>() }
    val chipRowState = rememberLazyListState()

    val allCategories = remember(settingsVer) { prefs.getAllSmsCategories() }
    val hiddenCategories = remember(settingsVer) { prefs.getHiddenSmsCategories() }
    val visibleCategories = remember(allCategories, hiddenCategories) {
        allCategories.filterNot { hiddenCategories.contains(it.id) }
    }
    val customCategories = remember(settingsVer) { prefs.getCustomSmsCategories() }

    var selectedFilter by remember {
        val def = prefs.getDefaultSmsCategory()
        mutableStateOf(if (def.isNotBlank()) def else (prefs.getString(PreferenceManager.KEY_SMS_SELECTED_FILTER, "all") ?: "all"))
    }

    LaunchedEffect(visibleCategories) {
        val def = prefs.getDefaultSmsCategory()
        if (visibleCategories.isNotEmpty() && visibleCategories.none { it.id == selectedFilter }) {
            val fallback = if (visibleCategories.any { it.id == def }) def else visibleCategories.first().id
            selectedFilter = fallback
            prefs.setString(PreferenceManager.KEY_SMS_SELECTED_FILTER, fallback)
        }
    }

    val favoriteNumbers = remember(allContacts) {
        allContacts.filter { it.isFavorite }.flatMap { it.phoneNumbers }.toSet()
    }
    val favoriteNames = remember(allContacts) {
        allContacts.filter { it.isFavorite }.map { it.name.trim().lowercase() }.toSet()
    }

    val pinnedThreads = remember(settingsVer) { prefs.getPinnedSmsThreads() }
    val archivedThreads = remember(settingsVer) { prefs.getSmsArchivedThreadIds() }
    val trashThreads = remember(settingsVer) { prefs.getSmsTrashThreadIds() }
    val locallyHiddenThreads = remember { mutableStateListOf<Long>() }
    val showArchiveDotPref = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SMS_ARCHIVE_NOTIF_DOT, true) }
    val hasArchivedUnread = remember(rawConversations, archivedThreads, showArchiveDotPref) {
        showArchiveDotPref && rawConversations.any { archivedThreads.contains(it.threadId) && (!it.isRead || it.unreadCount > 0) }
    }
    val activeRawConversations = remember(rawConversations, archivedThreads, trashThreads, locallyHiddenThreads.toList()) {
        rawConversations.filterNot {
            archivedThreads.contains(it.threadId) || trashThreads.contains(it.threadId) || locallyHiddenThreads.contains(it.threadId)
        }
    }
    val starredMessages by smsVM.starredMessages.collectAsState()

    val filterConversations: (String) -> List<SmsConversation> = remember(activeRawConversations, favoriteNumbers, favoriteNames, customCategories) {
        { filter ->
            val custom = customCategories.firstOrNull { it.id == filter }
            val byFilter = when {
                custom != null -> {
                    activeRawConversations.filter { conv ->
                        custom.contactPhones.any { numbersLikelyMatch(conv.address, it) }
                    }
                }
                filter == "favourites" -> {
                    activeRawConversations.filter { conv ->
                        favoriteNames.contains(conv.contactName?.trim()?.lowercase()) ||
                        favoriteNumbers.any { numbersLikelyMatch(conv.address, it) }
                    }
                }
                filter == "contacts" -> activeRawConversations.filter { !it.contactName.isNullOrBlank() }
                filter == "unknown" -> activeRawConversations.filter { it.contactName.isNullOrBlank() }
                filter == "otp" -> activeRawConversations.filter { conv ->
                    OTP_REGEX.containsMatchIn(conv.snippet)
                }
                else -> activeRawConversations
            }
            byFilter.sortedByDescending { it.date }
        }
    }

    val groupConversations: (List<SmsConversation>) -> Map<String, List<SmsConversation>> = remember {
        { convList ->
            convList.groupBy { conv ->
                if (conv.date <= 0) com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Older") else formatDateHeader(conv.date)
            }
        }
    }

    val conversations = remember(activeRawConversations, selectedFilter, favoriteNumbers, favoriteNames, pinnedThreads) {
        filterConversations(selectedFilter)
    }

    val use24HourTime = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, false) }

    var previousFilter by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(selectedFilter) {
        if (selectedFilter == "starred") {
            smsVM.refreshStarredMessages(prefs.getStarredSmsMessages())
        }
        if (previousFilter != null && previousFilter != selectedFilter) {
            listStates[selectedFilter]?.scrollToItem(0)
        }
        previousFilter = selectedFilter
    }

    // Selection mode (Quik multi-select action mode)
    val selectedThreadIds = remember { mutableStateListOf<Long>() }
    val isSelectionMode = selectedThreadIds.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedThreadIds.clear()
    }

    val cleanSharedText = remember(initialSharedText) {
        initialSharedText?.takeIf {
            it.isNotBlank() && it != "{initialSharedText}" && it != "null"
        }
    }
    var threadToDelete by remember { mutableStateOf<SmsConversation?>(null) }
    var showDeleteMultipleDialog by remember { mutableStateOf(false) }
    var showDefaultSmsRequiredDialog by remember { mutableStateOf(false) }
    var showBlockMultipleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(cleanSharedText) {
        if (!cleanSharedText.isNullOrBlank()) {
            navigator.navigate(NewMessageScreenDestination(initialText = cleanSharedText))
        }
    }

    val smsLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(smsLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isDefaultSms = DefaultSmsManager.isDefaultSms(context)
                hasSmsPermissions = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
                smsVM.refreshConversations()
            }
        }
        smsLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { smsLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        isDefaultSms = DefaultSmsManager.isDefaultSms(context)
        smsVM.refreshConversations()
    }

    LaunchedEffect(Unit) {
        SmsEventBus.newSmsEvent.collect {
            smsVM.refreshConversations()
            if (selectedFilter == "starred") {
                smsVM.refreshStarredMessages(prefs.getStarredSmsMessages())
            }
        }
    }

    val smsBackdrop = rememberLayerBackdrop()

    Scaffold(
        topBar = {
            AnimatedContent(
                targetState = isSelectionMode,
                transitionSpec = {
                    fadeIn(animationSpec = androidx.compose.animation.core.tween(400)) +
                    slideInVertically(animationSpec = androidx.compose.animation.core.tween(400)) { -it / 3 } togetherWith
                    fadeOut(animationSpec = androidx.compose.animation.core.tween(400)) +
                    slideOutVertically(animationSpec = androidx.compose.animation.core.tween(400)) { -it / 3 }
                },
                label = "SmsTopBarAnim"
            ) { selectionMode ->
                if (selectionMode) {
                    // Quik Multi-Select Top Bar
                    TopAppBar(
                        title = {
                            Text(
                                text = "${selectedThreadIds.size} selected",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { selectedThreadIds.clear() }) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel")
                            }
                        },
                        actions = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                SelectionActionButton(
                                    icon = Icons.Default.SelectAll,
                                    label = if (selectedThreadIds.size == conversations.size && conversations.isNotEmpty()) "Deselect" else "All",
                                    onClick = {
                                        if (selectedThreadIds.size == conversations.size) {
                                            selectedThreadIds.clear()
                                        } else {
                                            selectedThreadIds.clear()
                                            selectedThreadIds.addAll(conversations.map { it.threadId })
                                        }
                                    }
                                )
                                SelectionActionButton(
                                    icon = Icons.Outlined.MarkChatRead,
                                    label = "Read",
                                    onClick = {
                                        selectedThreadIds.forEach { tid ->
                                            smsVM.markThreadAsRead(tid)
                                        }
                                        selectedThreadIds.clear()
                                    }
                                )
                                SelectionActionButton(
                                    icon = Icons.Outlined.PictureInPicture,
                                    label = "Float",
                                    onClick = {
                                        if (!android.provider.Settings.canDrawOverlays(context)) {
                                            try {
                                                val intent = android.content.Intent(
                                                    android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                    android.net.Uri.parse("package:${context.packageName}")
                                                )
                                                context.startActivity(intent)
                                            } catch (_: Exception) {}
                                        } else {
                                            val itemsToFloat = selectedThreadIds.mapNotNull { tid ->
                                                conversations.find { it.threadId == tid }?.let { conv ->
                                                    com.coolappstore.everdialer.by.svhp.controller.FloatingBubbleData(
                                                        threadId = conv.threadId,
                                                        address = conv.address,
                                                        contactName = conv.contactName,
                                                        photoUri = conv.photoUri
                                                    )
                                                }
                                            }
                                            if (itemsToFloat.isNotEmpty()) {
                                                FloatingSmsService.start(context, itemsToFloat)
                                            }
                                            selectedThreadIds.clear()
                                        }
                                    }
                                )
                                SelectionActionButton(
                                    icon = Icons.Outlined.Block,
                                    label = "Block",
                                    tint = MaterialTheme.colorScheme.error,
                                    onClick = {
                                        showBlockMultipleDialog = true
                                    }
                                )
                                SelectionActionButton(
                                    icon = Icons.Outlined.Delete,
                                    label = "Delete",
                                    tint = MaterialTheme.colorScheme.error,
                                    onClick = {
                                        showDeleteMultipleDialog = true
                                    }
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                } else {
                    Column {
                        TopBar(navController = navController, navigator = navigator)
                        // Quik Header with Settings shortcut
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Messages"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // Mark all as read
                                IconButton(onClick = {
                                    conversations.filter { !it.isRead }.forEach { conv ->
                                        smsVM.markThreadAsRead(conv.threadId)
                                    }
                                }) {
                                    Icon(
                                        Icons.Outlined.DoneAll,
                                        contentDescription = "Mark all as read",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                // 3-dot Menu (Archive, Trash, SMS Settings)
                                var showTopMenu by remember { mutableStateOf(false) }
                                Box {
                                    FilledIconButton(
                                        onClick = { showTopMenu = true },
                                        shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (20f / 28f)).dp),
                                        modifier = Modifier.size(40.dp),
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.size(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.MoreVert,
                                                contentDescription = "More options",
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (hasArchivedUnread) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .size(8.dp)
                                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                                )
                                            }
                                        }
                                    }
                                    RivoDropdownMenu(
                                        expanded = showTopMenu,
                                        onDismissRequest = { showTopMenu = false }
                                    ) {
                                        RivoDropdownMenuItem(
                                            text = "Archive",
                                            icon = Icons.Outlined.Archive,
                                            iconTint = Color(0xFF673AB7),
                                            onClick = {
                                                showTopMenu = false
                                                com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.90f, 0.08f)
                                                navigator.navigate(SmsArchiveListScreenDestination)
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Trash",
                                            icon = Icons.Outlined.Delete,
                                            iconTint = MaterialTheme.colorScheme.error,
                                            onClick = {
                                                showTopMenu = false
                                                com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.90f, 0.08f)
                                                navigator.navigate(SmsTrashListScreenDestination)
                                            }
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                        )
                                        RivoDropdownMenuItem(
                                            text = "SMS Settings",
                                            icon = Icons.Outlined.Settings,
                                            iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            onClick = {
                                                showTopMenu = false
                                                com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.92f, 0.06f)
                                                navigator.navigate(SmsSettingsScreenDestination())
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Filter Pills: All, Favourites, Contacts, Unknown, OTP
                        val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
                        val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
                        val isDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, true) }
                        val usePrimary = isSaturatedActive || !isDynamic
                        LazyRow(
                            state = chipRowState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val filterOptions = visibleCategories.map { it.id to it.name }
                            itemsIndexed(filterOptions, key = { _, it -> it.first }) { index, (key, label) ->
                                val isSelected = selectedFilter == key
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        if (selectedFilter == key) {
                                            coroutineScope.launch {
                                                listStates[key]?.animateScrollToItem(0)
                                            }
                                        } else {
                                            selectedFilter = key
                                            prefs.setString(PreferenceManager.KEY_SMS_SELECTED_FILTER, key)
                                            coroutineScope.launch {
                                                listStates.getOrPut(key) { LazyListState() }.scrollToItem(0)
                                            }
                                        }
                                        coroutineScope.launch {
                                            chipRowState.animateScrollToItem(index)
                                        }
                                    },
                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(label), style = MaterialTheme.typography.labelMedium) },
                                    shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (50f / 28f)).dp),
                                    border = null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (usePrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = if (usePrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer,
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = !isSelectionMode && isSmsEnabled,
                enter = fadeIn(androidx.compose.animation.core.tween(400)) + scaleIn(androidx.compose.animation.core.tween(400), initialScale = 0.8f),
                exit = fadeOut(androidx.compose.animation.core.tween(400)) + scaleOut(androidx.compose.animation.core.tween(400), targetScale = 0.8f)
            ) {
                val liquidGlass = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) }
                val lgSmsFab = remember(settingsVer) {
                    prefs.getBoolean(PreferenceManager.KEY_LG_SMS_FAB, prefs.getBoolean(PreferenceManager.KEY_LG_CONTACTS_FAB, true))
                }
                val blurEffects = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) }
                val blurSmsFab = remember(settingsVer) {
                    prefs.getBoolean(PreferenceManager.KEY_BLUR_SMS_FAB, prefs.getBoolean(PreferenceManager.KEY_BLUR_CONTACTS_FAB, true))
                }
                val lgSmsConfig = remember(settingsVer) {
                    val key = if (prefs.contains("${PreferenceManager.KEY_LG_SMS_FAB}_blur")) {
                        PreferenceManager.KEY_LG_SMS_FAB
                    } else {
                        PreferenceManager.KEY_LG_CONTACTS_FAB
                    }
                    prefs.getLiquidGlassConfig(key)
                }
                val blurSmsConfig = remember(settingsVer) {
                    val key = if (prefs.contains("${PreferenceManager.KEY_BLUR_SMS_FAB}_blur_radius")) {
                        PreferenceManager.KEY_BLUR_SMS_FAB
                    } else {
                        PreferenceManager.KEY_BLUR_CONTACTS_FAB
                    }
                    prefs.getBlurConfig(key)
                }
                val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
                val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }
                val isDynamic = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, true) }
                val usePrimary = isSaturatedActive || !isDynamic
                val fabBg = if (usePrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                val fabFg = if (isSaturatedActive && isDark) Color.Black else if (usePrimary) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                val fabShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (17f / 28f)).dp)
                val useLiquidGlass = liquidGlass && lgSmsFab && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                val useBlur = blurEffects && blurSmsFab && !useLiquidGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                val pillNav = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_PILL_NAV, true) }
                val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route ?: ""
                val isNewMessageOpen = (currentRoute.contains("new_message", ignoreCase = true) || com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpening) && !com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing
                val newMessageExpandScale by animateFloatAsState(
                    targetValue = if (isNewMessageOpen) 2.6f else 1f,
                    animationSpec = androidx.compose.animation.core.tween(
                        durationMillis = if (isNewMessageOpen) 600 else 800,
                        easing = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)
                    ),
                    label = "newMessageExpandScale"
                )
                val newMessageFabElevation by animateDpAsState(
                    targetValue = if (isNewMessageOpen) 12.dp else 6.dp,
                    animationSpec = androidx.compose.animation.core.tween(
                        durationMillis = if (isNewMessageOpen) 600 else 800,
                        easing = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)
                    ),
                    label = "newMessageFabElevation"
                )

                var fabCoordinates by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
                val baseModifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        fabCoordinates = coordinates
                    }
                    .scale(newMessageExpandScale)
                    .then(
                        if (isLandscape) {
                            Modifier.navigationBarsPadding().padding(bottom = 12.dp, end = 8.dp)
                        } else if (pillNav) {
                            Modifier.navigationBarsPadding().padding(bottom = 92.dp)
                        } else {
                            Modifier.navigationBarsPadding().padding(bottom = 80.dp)
                        }
                    )
                val fabOnClick: () -> Unit = {
                    if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                        com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic(
                            context,
                            prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                            prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                        )
                    }
                    fabCoordinates?.let { coords ->
                        val center = coords.boundsInRoot().center
                        val rootSize = coords.findRootCoordinates().size
                        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                            center.x,
                            center.y,
                            rootSize.width.toFloat(),
                            rootSize.height.toFloat()
                        )
                    } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.88f, 0.92f)
                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing = false
                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpening = true
                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpen = true
                    navigator.navigate(NewMessageScreenDestination(initialText = null))
                }

                if (useLiquidGlass) {
                    FloatingActionButton(
                        onClick = fabOnClick,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        shape = fabShape,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp
                        ),
                        modifier = baseModifier.drawBackdrop(
                            backdrop = smsBackdrop,
                            shape = { fabShape },
                            effects = {
                                val d = density
                                colorControls(brightness = lgSmsConfig.brightness, saturation = lgSmsConfig.saturation)
                                if (lgSmsConfig.blurRadiusDp > 0f) blur(lgSmsConfig.blurRadiusDp * d)
                                lens(
                                    refractionHeight = lgSmsConfig.refractionHeightDp * d,
                                    refractionAmount = lgSmsConfig.refractionAmountDp * d,
                                    chromaticAberration = lgSmsConfig.chromaticAberration,
                                    depthEffect = lgSmsConfig.depthEffect
                                )
                            },
                            highlight = { Highlight.Default }
                        )
                    ) {
                        Icon(Icons.Default.AddComment, contentDescription = "New Message")
                    }
                } else if (useBlur) {
                    Box(
                        modifier = baseModifier.drawBackdrop(
                            backdrop = smsBackdrop,
                            shape = { fabShape },
                            effects = {
                                val d = density
                                colorControls(saturation = blurSmsConfig.saturation)
                                blur(blurSmsConfig.blurRadiusDp * d)
                            },
                            highlight = { Highlight.Default }
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(fabBg.copy(alpha = 0.35f), fabShape)
                        )
                        FloatingActionButton(
                            onClick = fabOnClick,
                            containerColor = Color.Transparent,
                            contentColor = fabFg,
                            shape = fabShape,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp,
                                focusedElevation = 0.dp,
                                hoveredElevation = 0.dp
                            )
                        ) {
                            Icon(Icons.Default.AddComment, contentDescription = "New Message")
                        }
                    }
                } else {
                    FloatingActionButton(
                        onClick = fabOnClick,
                        containerColor = fabBg,
                        contentColor = fabFg,
                        shape = fabShape,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = newMessageFabElevation,
                            pressedElevation = newMessageFabElevation,
                            focusedElevation = newMessageFabElevation,
                            hoveredElevation = newMessageFabElevation
                        ),
                        modifier = baseModifier
                    ) {
                        Icon(Icons.Default.AddComment, contentDescription = "New Message")
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets(0)
    ) { paddingValues ->
        val smsAvatarConfig = com.coolappstore.everdialer.by.svhp.view.components.rememberAvatarDisplayConfig(
            prefs,
            settingsVer,
            PreferenceManager.KEY_SMS_PFP_SHAPE,
            PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
        )
        CompositionLocalProvider(
            com.coolappstore.everdialer.by.svhp.view.components.LocalAvatarDisplayConfig provides smsAvatarConfig
        ) {
            val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val needBackdropContent = remember(settingsVer) {
            val lgSms = prefs.getBoolean(PreferenceManager.KEY_LG_SMS_FAB, prefs.getBoolean(PreferenceManager.KEY_LG_CONTACTS_FAB, true))
            val blurSms = prefs.getBoolean(PreferenceManager.KEY_BLUR_SMS_FAB, prefs.getBoolean(PreferenceManager.KEY_BLUR_CONTACTS_FAB, true))
            val lg = prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) && lgSms
            val bl = prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) && blurSms
            (lg || bl) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        }

        AnimatedContent(
            targetState = selectedFilter,
            transitionSpec = {
                val filterKeys = listOf("all", "favourites", "starred", "scheduled", "contacts", "unknown", "otp")
                val fromIdx = filterKeys.indexOf(initialState).let { if (it == -1) 0 else it }
                val toIdx = filterKeys.indexOf(targetState).let { if (it == -1) 0 else it }
                val isForward = toIdx >= fromIdx
                val slideOffset = 240

                if (isForward) {
                    (slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetX = { slideOffset.coerceAtMost(it / 3) }
                    ) + fadeIn(
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    )) togetherWith (slideOutHorizontally(
                        animationSpec = tween(180, easing = FastOutLinearInEasing),
                        targetOffsetX = { -slideOffset.coerceAtMost(it / 3) }
                    ) + fadeOut(
                        animationSpec = tween(180, easing = FastOutLinearInEasing)
                    ))
                } else {
                    (slideInHorizontally(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                        initialOffsetX = { -slideOffset.coerceAtMost(it / 3) }
                    ) + fadeIn(
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    )) togetherWith (slideOutHorizontally(
                        animationSpec = tween(180, easing = FastOutLinearInEasing),
                        targetOffsetX = { slideOffset.coerceAtMost(it / 3) }
                    ) + fadeOut(
                        animationSpec = tween(180, easing = FastOutLinearInEasing)
                    ))
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .then(if (needBackdropContent) Modifier.layerBackdrop(smsBackdrop) else Modifier),
            label = "SmsTabAnimatedContent"
        ) { currentFilter ->
            val currentListState = rememberSaveable(currentFilter, saver = LazyListState.Saver) {
                listStates.getOrPut(currentFilter) { LazyListState() }
            }
            listStates[currentFilter] = currentListState
            ScrollHapticsEffect(currentListState)
            val currentConversations = remember(activeRawConversations, currentFilter, favoriteNumbers, favoriteNames, customCategories, fastEngine) {
                if (fastEngine) emptyList() else filterConversations(currentFilter)
            }
            val (pinnedConvs, unpinnedConvs) = remember(currentConversations, pinnedThreads, fastEngine) {
                if (fastEngine) emptyList<SmsConversation>() to emptyList()
                else currentConversations.partition { pinnedThreads.contains(it.threadId) }
            }
            val (unreadConvs, remainingUnpinnedConvs) = remember(unpinnedConvs, showAllUnreadOnTop, fastEngine) {
                if (fastEngine) emptyList<SmsConversation>() to emptyList()
                else if (showAllUnreadOnTop) {
                    unpinnedConvs.partition { !it.isRead || it.unreadCount > 0 }
                } else {
                    emptyList<SmsConversation>() to unpinnedConvs
                }
            }
            val currentGrouped = remember(remainingUnpinnedConvs, fastEngine) {
                if (fastEngine) emptyMap() else groupConversations(remainingUnpinnedConvs)
            }
            val fastSmsSnapshotState = remember(currentFilter) {
                mutableStateOf(com.coolappstore.everdialer.by.svhp.view.components.FastSmsInboxSnapshot())
            }
            if (fastEngine && currentFilter != "starred" && currentFilter != "scheduled") {
                LaunchedEffect(
                    activeRawConversations,
                    currentFilter,
                    favoriteNumbers,
                    favoriteNames,
                    customCategories,
                    pinnedThreads,
                    showAllUnreadOnTop,
                    use24HourTime,
                    settingsVer
                ) {
                    fastSmsSnapshotState.value = com.coolappstore.everdialer.by.svhp.view.components.buildFastSmsInboxSnapshot(
                        activeRawConversations = activeRawConversations,
                        currentFilter = currentFilter,
                        favoriteNumbers = favoriteNumbers,
                        favoriteNames = favoriteNames,
                        customCategories = customCategories,
                        pinnedThreads = pinnedThreads,
                        showAllUnreadOnTop = showAllUnreadOnTop,
                        use24HourTime = use24HourTime,
                        prefs = prefs
                    )
                }
            }
            val fastSmsSnapshot = fastSmsSnapshotState.value
            var activeFastMenuKey by remember { mutableStateOf<String?>(null) }
            val fastCornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp
            val topCardShape = remember(fastCornerRadius) { RoundedCornerShape(topStart = fastCornerRadius, topEnd = fastCornerRadius) }
            val bottomCardShape = remember(fastCornerRadius) { RoundedCornerShape(bottomStart = fastCornerRadius, bottomEnd = fastCornerRadius) }
            val singleCardShape = remember(fastCornerRadius) { RoundedCornerShape(fastCornerRadius) }
            val middleCardShape = androidx.compose.ui.graphics.RectangleShape
            val allScheduled = remember(settingsVer, currentFilter) {
                if (currentFilter == "scheduled") {
                    ScheduledSmsManager.loadEntries(prefs).sortedBy { it.scheduledTime }
                } else emptyList()
            }

            LazyColumn(
                state = currentListState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // Default SMS App Warning Banner
                if (!isDefaultSms) {
                    item(key = "banner_default_sms") {
                        Surface(
                            onClick = {
                                DefaultSmsManager.requestDefaultSms(defaultSmsLauncher, context)
                            },
                            shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (18f / 28f)).dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Outlined.Sms,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Set as Default SMS App"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Allow Ever Dialer to send, receive, and manage your text messages seamlessly."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

                // Permissions prompt banner (Play Policy: only prompt for SMS permissions after Default SMS role is held)
                if (isSmsEnabled && !hasSmsPermissions && DefaultSmsManager.isSmsAccessAllowed(context)) {
                    item(key = "banner_permissions") {
                        Surface(
                            onClick = {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.READ_SMS,
                                        Manifest.permission.SEND_SMS,
                                        Manifest.permission.RECEIVE_SMS
                                    )
                                )
                            },
                            shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (18f / 28f)).dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.Security,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("SMS Permission Required"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Tap to grant SMS permissions so Ever Dialer can display your conversations."),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isSmsEnabled) {
                    item(key = "sms_disabled_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 60.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Outlined.Sms,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("SMS is disabled"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Turn on SMS in settings to view and send messages"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        navigator.navigate(SmsSettingsScreenDestination())
                                    },
                                    shape = RoundedCornerShape(LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp)
                                ) {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Open SMS Settings"))
                                }
                            }
                        }
                    }
                } else if (currentFilter == "starred") {
                    // Starred Messages Subsection
                    if (starredMessages.isEmpty()) {
                        if (isLoading || !hasInitialLoaded) {
                            item(key = "loading_state_starred") {
                                SmsLoadingView()
                            }
                        } else {
                            item(key = "empty_state_starred") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 60.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.size(72.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.StarOutline,
                                                    contentDescription = null,
                                                    tint = Color(0xFFFFB300),
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("No starred messages"),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Star important messages by long pressing them in any chat"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = starredMessages,
                            key = { _, it -> "starred_${it.message.id}" }
                        ) { index, item ->
                            val isFirst = index == 0
                            val isLast = index == starredMessages.size - 1
                            val cornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp
                            val topStart = if (isFirst) cornerRadius else 0.dp
                            val topEnd = if (isFirst) cornerRadius else 0.dp
                            val bottomStart = if (isLast) cornerRadius else 0.dp
                            val bottomEnd = if (isLast) cornerRadius else 0.dp
                            val itemShape = RoundedCornerShape(
                                topStart = topStart,
                                topEnd = topEnd,
                                bottomStart = bottomStart,
                                bottomEnd = bottomEnd
                            )
                            var showStarredMenu by remember { mutableStateOf(false) }
                            var starredCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
                            var starredAvatarCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
                            val recordStarredAvatarClick: () -> Unit = {
                                starredAvatarCoords?.takeIf { it.isAttached }?.let { coords ->
                                    val center = coords.boundsInRoot().center
                                    val rootSize = coords.findRootCoordinates().size
                                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                                        center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
                                    )
                                } ?: starredCoords?.takeIf { it.isAttached }?.let { coords ->
                                    val bounds = coords.boundsInRoot()
                                    val rootSize = coords.findRootCoordinates().size
                                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                                        bounds.left + 38f, bounds.center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
                                    )
                                } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.12f, 0.5f)
                            }
                            RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = itemShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { starredCoords = it }
                                            .combinedClickable(
                                                onClick = {
                                                    recordStarredAvatarClick()
                                                    navigator.navigate(
                                                        SmsChatScreenDestination(
                                                            threadId = item.message.threadId,
                                                            address = item.message.address,
                                                            contactName = item.contactName,
                                                            photoUri = item.photoUri
                                                        )
                                                    )
                                                },
                                                onLongClick = {
                                                    showStarredMenu = true
                                                }
                                            )
                                    ) {
                                        Column {
                                            if (!isFirst) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 16.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                    thickness = 0.5.dp
                                                )
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (showAvatar) {
                                                    Box(modifier = Modifier.onGloballyPositioned { starredAvatarCoords = it }) {
                                                        RivoAvatar(
                                                            name = item.contactName ?: item.message.address,
                                                            photoUri = item.photoUri,
                                                            autoColorAvatars = autoColor,
                                                            obeySolidIcons = false,
                                                            size = 48.dp
                                                        )
                                                    }
                                                    Spacer(Modifier.width(14.dp))
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = item.contactName ?: item.message.address,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        Spacer(Modifier.width(8.dp))
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                Icons.Default.Star,
                                                                contentDescription = "Starred",
                                                                tint = Color(0xFFFFB300),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                            Spacer(Modifier.width(4.dp))
                                                            Text(
                                                                text = if (item.message.date <= 0) "" else formatTimeOnly(item.message.date, use24HourTime),
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                            )
                                                        }
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = item.message.body.ifBlank { "MMS Message" },
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    RivoDropdownMenu(
                                        expanded = showStarredMenu,
                                        onDismissRequest = { showStarredMenu = false }
                                    ) {
                                        RivoDropdownMenuItem(
                                            text = "Unstar message",
                                            icon = Icons.Default.StarOutline,
                                            iconTint = Color(0xFFFFB300),
                                            onClick = {
                                                showStarredMenu = false
                                                prefs.setSmsMessageStarred(item.message.id, false)
                                                smsVM.refreshStarredMessages(prefs.getStarredSmsMessages())
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Open in chat",
                                            icon = Icons.AutoMirrored.Outlined.Chat,
                                            iconTint = Color(0xFF2196F3),
                                            onClick = {
                                                showStarredMenu = false
                                                recordStarredAvatarClick()
                                                navigator.navigate(
                                                    SmsChatScreenDestination(
                                                        threadId = item.message.threadId,
                                                        address = item.message.address,
                                                        contactName = item.contactName,
                                                        photoUri = item.photoUri
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                            if (isLast) Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                } else if (currentFilter == "scheduled") {
                    if (allScheduled.isEmpty()) {
                        item(key = "empty_state_scheduled") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 60.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.AccessTime,
                                                contentDescription = null,
                                                tint = Color(0xFF00ACC1),
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("No scheduled messages"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Scheduled messages from all chats will appear here"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = allScheduled,
                            key = { _, entry -> "all_sched_${entry.id}" }
                        ) { index, entry ->
                            val isFirst = index == 0
                            val isLast = index == allScheduled.size - 1
                            val cornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp
                            val topStart = if (isFirst) cornerRadius else 0.dp
                            val topEnd = if (isFirst) cornerRadius else 0.dp
                            val bottomStart = if (isLast) cornerRadius else 0.dp
                            val bottomEnd = if (isLast) cornerRadius else 0.dp
                            val itemShape = RoundedCornerShape(
                                topStart = topStart,
                                topEnd = topEnd,
                                bottomStart = bottomStart,
                                bottomEnd = bottomEnd
                            )
                            val resolvedContact = remember(entry.address, allContacts) {
                                allContacts.firstOrNull { c ->
                                    c.phoneNumbers.any { p ->
                                        android.telephony.PhoneNumberUtils.compare(context, p, entry.address)
                                    }
                                }
                            }
                            val targetName = resolvedContact?.name?.ifBlank { null } ?: entry.address
                            val targetPhoto = resolvedContact?.photoUri
                            val schedTimeStr = remember(entry.scheduledTime) {
                                val cal = Calendar.getInstance().apply { timeInMillis = entry.scheduledTime }
                                val today = Calendar.getInstance()
                                val isToday = cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                                              cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                                val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
                                val isTomorrow = cal.get(Calendar.YEAR) == tomorrow.get(Calendar.YEAR) &&
                                                 cal.get(Calendar.DAY_OF_YEAR) == tomorrow.get(Calendar.DAY_OF_YEAR)
                                val timeStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(entry.scheduledTime))
                                when {
                                    isToday -> "Today at $timeStr"
                                    isTomorrow -> "Tomorrow at $timeStr"
                                    else -> SimpleDateFormat("MMM d, yyyy 'at' h:mm a", Locale.getDefault()).format(Date(entry.scheduledTime))
                                }
                            }
                            RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = itemShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                navigator.navigate(
                                                    SmsChatScreenDestination(
                                                        threadId = entry.threadId,
                                                        address = entry.address,
                                                        contactName = targetName,
                                                        photoUri = targetPhoto
                                                    )
                                                )
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (showAvatar) {
                                                    RivoAvatar(
                                                        name = targetName,
                                                        photoUri = targetPhoto,
                                                        autoColorAvatars = autoColor,
                                                        obeySolidIcons = false,
                                                        size = 46.dp
                                                    )
                                                    Spacer(Modifier.width(12.dp))
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = targetName,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.weight(1f, fill = false)
                                                        )
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.AccessTime,
                                                                contentDescription = null,
                                                                tint = Color(0xFF00ACC1),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = schedTimeStr,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = Color(0xFF00ACC1),
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                        }
                                                    }
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = entry.body,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                                                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Cancelled scheduled message"), Toast.LENGTH_SHORT).show()
                                                    },
                                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"), style = MaterialTheme.typography.labelMedium)
                                                }
                                                Spacer(Modifier.width(8.dp))
                                                Button(
                                                    onClick = {
                                                        ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                                                        smsVM.sendMessage(entry.address, entry.body, entry.subId) { success ->
                                                            if (success) {
                                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Message sent"), Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to send"), Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    },
                                                    shape = RoundedCornerShape(LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp)
                                                ) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Send now"), style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            if (isLast) Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                } else {
                    if (fastEngine) {
                        if (fastSmsSnapshot.totalFilteredCount == 0) {
                            if (activeRawConversations.isEmpty() && (isLoading || !hasInitialLoaded)) {
                                item(key = "loading_state_$currentFilter") {
                                    SmsLoadingView()
                                }
                            } else if (activeRawConversations.isEmpty() || currentFilter != "all") {
                                item(key = "empty_state_$currentFilter") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 60.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier.size(72.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        Icons.AutoMirrored.Outlined.Chat,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(36.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                if (searchQuery.isNotBlank()) "No conversations match '$searchQuery'" else "No messages yet",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Start a conversation by tapping the button below"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            val (fastHasTwoSims, fastAccount1, fastAccount2) = fastTelecomSims

                            fastSmsSnapshot.sections.forEach { section ->
                                if (section.title.isNotBlank()) {
                                    item(key = "fast_header_${currentFilter}_${section.keyPrefix}", contentType = "sectionHeader") {
                                        Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)) {
                                            RivoSectionHeader(title = section.title)
                                        }
                                    }
                                }
                                itemsIndexed(
                                    items = section.items,
                                    key = { _, row -> row.key },
                                    contentType = { _, _ -> "conversationItemFast" }
                                ) { index, row ->
                                    val conv = row.conversation
                                    val isFirst = index == 0
                                    val isLast = index == section.items.size - 1
                                    val itemShape = when {
                                        isFirst && isLast -> singleCardShape
                                        isFirst -> topCardShape
                                        isLast -> bottomCardShape
                                        else -> middleCardShape
                                    }
                                    val isSelected = selectedThreadIds.contains(conv.threadId)

                                    RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                    Surface(
                                        shape = itemShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            if (!isFirst) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 16.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                    thickness = 0.5.dp
                                                )
                                            }
                                            com.coolappstore.everdialer.by.svhp.view.components.FastConversationRow(
                                                row = row,
                                                isSelected = isSelected,
                                                isSelectionMode = isSelectionMode,
                                                isMenuOpen = activeFastMenuKey == row.key && !isSelectionMode,
                                                autoColor = autoColor,
                                                showAvatar = showAvatar,
                                                itemShape = itemShape,
                                                leftAction = leftSwipeActionItem,
                                                rightAction = rightSwipeActionItem,
                                                swipeLeftKey = swipeLeftAction,
                                                swipeRightKey = swipeRightAction,
                                                onSwipeAction = { actionKey ->
                                                    when (actionKey) {
                                                        "call" -> makeCall(context, conv.address, null)
                                                        "read" -> smsVM.markThreadAsRead(conv.threadId)
                                                        "delete" -> threadToDelete = conv
                                                    }
                                                },
                                                onClick = {
                                                    if (isSelectionMode) {
                                                        if (isSelected) selectedThreadIds.remove(conv.threadId)
                                                        else selectedThreadIds.add(conv.threadId)
                                                    } else {
                                                        if (conv.threadId > 0) {
                                                            smsVM.loadThreadMessages(conv.threadId)
                                                        }
                                                        navigator.navigate(
                                                            SmsChatScreenDestination(
                                                                threadId = conv.threadId,
                                                                address = conv.address,
                                                                contactName = conv.contactName,
                                                                photoUri = conv.photoUri
                                                            )
                                                        )
                                                    }
                                                },
                                                onLongClick = {
                                                    if (isSelectionMode) {
                                                        if (isSelected) selectedThreadIds.remove(conv.threadId)
                                                        else selectedThreadIds.add(conv.threadId)
                                                    } else {
                                                        activeFastMenuKey = row.key
                                                    }
                                                },
                                                onAvatarClick = {
                                                    if (!isSelectionMode) {
                                                        navigator.navigate(
                                                            ContactDetailsScreenDestination(
                                                                phoneNumber = conv.address
                                                            )
                                                        )
                                                    }
                                                },
                                                onDismissMenu = {
                                                    if (activeFastMenuKey == row.key) activeFastMenuKey = null
                                                },
                                                context = context,
                                                prefs = prefs,
                                                smsVM = smsVM,
                                                hasTwoSims = fastHasTwoSims,
                                                account1 = fastAccount1,
                                                account2 = fastAccount2,
                                                selectedThreadIds = selectedThreadIds,
                                                onDeleteRequest = { threadToDelete = conv }
                                            )
                                        }
                                    }
                                    }
                                    if (isLast) Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }
                    } else {
                    // Empty or loading state for conversations
                    if (currentConversations.isEmpty()) {
                        if (isLoading || !hasInitialLoaded) {
                            item(key = "loading_state_$currentFilter") {
                                SmsLoadingView()
                            }
                        } else {
                            item(key = "empty_state_$currentFilter") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 60.dp)
                                        .animateItem(
                                            fadeInSpec = tween(260, easing = FastOutSlowInEasing),
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                            fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                        ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.Chat,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        if (searchQuery.isNotBlank()) "No conversations match '$searchQuery'" else "No messages yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Start a conversation by tapping the button below"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                    // Pinned and Unread top containers (each rendered as a single unified card container)
                    for ((sectionTitle, sectionConvs) in listOf("Pinned" to pinnedConvs, "Unread" to unreadConvs)) {
                        if (sectionConvs.isEmpty()) continue
                        val keyPrefix = sectionTitle.lowercase()
                        item(key = "header_${currentFilter}_$keyPrefix", contentType = "sectionHeader") {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .animateItem(
                                        fadeInSpec = null,
                                        placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                        fadeOutSpec = tween(450, easing = FastOutLinearInEasing)
                                    )
                            ) {
                                RivoSectionHeader(title = sectionTitle)
                            }
                        }

                        itemsIndexed(
                            items = sectionConvs,
                            key = { _, it -> "${keyPrefix}_${it.threadId}" },
                            contentType = { _, _ -> "conversationItem" }
                        ) { index, conv ->
                            val isFirst = index == 0
                            val isLast = index == sectionConvs.size - 1
                            val cornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp
                            val topStart = if (isFirst) cornerRadius else 0.dp
                            val topEnd = if (isFirst) cornerRadius else 0.dp
                            val bottomStart = if (isLast) cornerRadius else 0.dp
                            val bottomEnd = if (isLast) cornerRadius else 0.dp
                            val itemShape = RoundedCornerShape(
                                topStart = topStart,
                                topEnd = topEnd,
                                bottomStart = bottomStart,
                                bottomEnd = bottomEnd
                            )
                            val isSelected = selectedThreadIds.contains(conv.threadId)
                            val isPinned = pinnedThreads.contains(conv.threadId)
                            val isMuted = prefs.isSmsMuted(conv.address)
                            var showConversationMenu by remember { mutableStateOf(false) }

                            val handleSwipeAction: (String) -> Unit = { actionKey ->
                                when (actionKey) {
                                    "call" -> makeCall(context, conv.address, null)
                                    "read" -> smsVM.markThreadAsRead(conv.threadId)
                                    "delete" -> threadToDelete = conv
                                }
                            }

                            RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = itemShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            if (!isFirst) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 16.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                    thickness = 0.5.dp
                                                )
                                            }
                                            SwipeableItemContainer(
                                                modifier = Modifier.animateItem(
                                                    fadeInSpec = tween(400, easing = FastOutSlowInEasing),
                                                    placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                    fadeOutSpec = tween(450, easing = FastOutLinearInEasing)
                                                ),
                                                leftAction = leftSwipeActionItem,
                                                rightAction = rightSwipeActionItem,
                                                onSwipeLeft = { handleSwipeAction(swipeLeftAction) },
                                                onSwipeRight = { handleSwipeAction(swipeRightAction) },
                                                enabled = !isSelectionMode,
                                                shape = itemShape
                                            ) {
                                                ConversationItemRow(
                                                    conversation = conv,
                                                    timeStr = if (conv.date <= 0) "" else formatDate(conv.date, use24HourTime),
                                                    isSelected = isSelected,
                                                    isSelectionMode = isSelectionMode,
                                                    autoColor = autoColor,
                                                    showAvatar = showAvatar,
                                                    isPinned = isPinned,
                                                    isMuted = isMuted,
                                                    shape = itemShape,
                                                    onClick = {
                                                        if (isSelectionMode) {
                                                            if (isSelected) selectedThreadIds.remove(conv.threadId)
                                                            else selectedThreadIds.add(conv.threadId)
                                                        } else {
                                                            if (conv.threadId > 0) {
                                                                smsVM.loadThreadMessages(conv.threadId)
                                                            }
                                                            navigator.navigate(
                                                                SmsChatScreenDestination(
                                                                    threadId = conv.threadId,
                                                                    address = conv.address,
                                                                    contactName = conv.contactName,
                                                                    photoUri = conv.photoUri
                                                                )
                                                            )
                                                        }
                                                    },
                                                    onLongClick = {
                                                        if (isSelectionMode) {
                                                            if (isSelected) selectedThreadIds.remove(conv.threadId)
                                                            else selectedThreadIds.add(conv.threadId)
                                                        } else {
                                                            showConversationMenu = true
                                                        }
                                                    },
                                                    onAvatarClick = {
                                                        if (!isSelectionMode) {
                                                            navigator.navigate(
                                                                ContactDetailsScreenDestination(
                                                                    phoneNumber = conv.address
                                                                )
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    val tm = remember(context) { context.getSystemService(android.content.Context.TELECOM_SERVICE) as? TelecomManager }
                                    val accounts = try { tm?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
                                    val hasTwoSims = accounts.size >= 2
                                    val account1 = getPhoneAccountForSimSlot(context, accounts, 0)
                                    val account2 = getPhoneAccountForSimSlot(context, accounts, 1)

                                    RivoDropdownMenu(
                                        expanded = showConversationMenu,
                                        onDismissRequest = { showConversationMenu = false }
                                    ) {
                                        SmsConversationContextMenuItems(
                                            context = context,
                                            prefs = prefs,
                                            smsVM = smsVM,
                                            conv = conv,
                                            isPinned = isPinned,
                                            isMuted = isMuted,
                                            hasTwoSims = hasTwoSims,
                                            account1 = account1,
                                            account2 = account2,
                                            selectedThreadIds = selectedThreadIds,
                                            onDismiss = { showConversationMenu = false },
                                            onDeleteRequest = { threadToDelete = conv }
                                        )
                                    }
                                }
                            }
                            if (isLast) Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    // Conversation items grouped by date header
                    currentGrouped.forEach { (header, convsInGroup) ->
                        if (header.isNotBlank()) {
                            item(key = "header_${currentFilter}_$header", contentType = "sectionHeader") {
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp, vertical = 4.dp)
                                        .animateItem(
                                            fadeInSpec = null,
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                            fadeOutSpec = tween(450, easing = FastOutLinearInEasing)
                                        )
                                ) {
                                    RivoSectionHeader(title = header)
                                }
                            }
                        }

                        itemsIndexed(
                            items = convsInGroup,
                            key = { _, it -> it.threadId },
                            contentType = { _, _ -> "conversationItem" }
                        ) { index, conv ->
                            val isFirst = index == 0
                            val isLast = index == convsInGroup.size - 1
                            val cornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f).dp
                            val topStart = if (isFirst) cornerRadius else 0.dp
                            val topEnd = if (isFirst) cornerRadius else 0.dp
                            val bottomStart = if (isLast) cornerRadius else 0.dp
                            val bottomEnd = if (isLast) cornerRadius else 0.dp
                            val itemShape = RoundedCornerShape(
                                topStart = topStart,
                                topEnd = topEnd,
                                bottomStart = bottomStart,
                                bottomEnd = bottomEnd
                            )
                            val isSelected = selectedThreadIds.contains(conv.threadId)
                            val isPinned = pinnedThreads.contains(conv.threadId)
                            val isMuted = prefs.isSmsMuted(conv.address)
                            var showConversationMenu by remember { mutableStateOf(false) }

                            val handleSwipeAction: (String) -> Unit = { actionKey ->
                                when (actionKey) {
                                    "call" -> makeCall(context, conv.address, null)
                                    "read" -> smsVM.markThreadAsRead(conv.threadId)
                                    "delete" -> threadToDelete = conv
                                }
                            }

                            RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        shape = itemShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            if (!isFirst) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 16.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                    thickness = 0.5.dp
                                                )
                                            }
                                            SwipeableItemContainer(
                                                modifier = Modifier.animateItem(
                                                    fadeInSpec = tween(400, easing = FastOutSlowInEasing),
                                                    placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                    fadeOutSpec = tween(450, easing = FastOutLinearInEasing)
                                                ),
                                                leftAction = leftSwipeActionItem,
                                                rightAction = rightSwipeActionItem,
                                                onSwipeLeft = { handleSwipeAction(swipeLeftAction) },
                                                onSwipeRight = { handleSwipeAction(swipeRightAction) },
                                                enabled = !isSelectionMode,
                                                shape = itemShape
                                            ) {
                                                ConversationItemRow(
                                                    conversation = conv,
                                                    timeStr = if (conv.date <= 0) "" else formatTimeOnly(conv.date, use24HourTime),
                                                    isSelected = isSelected,
                                                    isSelectionMode = isSelectionMode,
                                                    autoColor = autoColor,
                                                    showAvatar = showAvatar,
                                                    isPinned = isPinned,
                                                    isMuted = isMuted,
                                                    shape = itemShape,
                                                    onClick = {
                                                        if (isSelectionMode) {
                                                            if (isSelected) selectedThreadIds.remove(conv.threadId)
                                                            else selectedThreadIds.add(conv.threadId)
                                                        } else {
                                                            if (conv.threadId > 0) {
                                                                smsVM.loadThreadMessages(conv.threadId)
                                                            }
                                                            navigator.navigate(
                                                                SmsChatScreenDestination(
                                                                    threadId = conv.threadId,
                                                                    address = conv.address,
                                                                    contactName = conv.contactName,
                                                                    photoUri = conv.photoUri
                                                                )
                                                            )
                                                        }
                                                    },
                                                    onLongClick = {
                                                        if (isSelectionMode) {
                                                            if (isSelected) selectedThreadIds.remove(conv.threadId)
                                                            else selectedThreadIds.add(conv.threadId)
                                                        } else {
                                                            showConversationMenu = true
                                                        }
                                                    },
                                                    onAvatarClick = {
                                                        if (!isSelectionMode) {
                                                            navigator.navigate(
                                                                ContactDetailsScreenDestination(
                                                                    phoneNumber = conv.address
                                                                )
                                                            )
                                                        }
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    val tm = remember(context) { context.getSystemService(android.content.Context.TELECOM_SERVICE) as? TelecomManager }
                                    val accounts = try { tm?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
                                    val hasTwoSims = accounts.size >= 2
                                    val account1 = getPhoneAccountForSimSlot(context, accounts, 0)
                                    val account2 = getPhoneAccountForSimSlot(context, accounts, 1)

                                    RivoDropdownMenu(
                                        expanded = showConversationMenu,
                                        onDismissRequest = { showConversationMenu = false }
                                    ) {
                                        SmsConversationContextMenuItems(
                                            context = context,
                                            prefs = prefs,
                                            smsVM = smsVM,
                                            conv = conv,
                                            isPinned = isPinned,
                                            isMuted = isMuted,
                                            hasTwoSims = hasTwoSims,
                                            account1 = account1,
                                            account2 = account2,
                                            selectedThreadIds = selectedThreadIds,
                                            onDismiss = { showConversationMenu = false },
                                            onDeleteRequest = { threadToDelete = conv }
                                        )
                                    }
                                }
                            }
                            if (isLast) Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                    }
                }
            }
        }
    }

    // Delete single thread confirmation
    threadToDelete?.let { conv ->
        val moveToTrash = prefs.getBoolean(PreferenceManager.KEY_SMS_MOVE_TO_TRASH, true)
        AlertDialog(
            onDismissRequest = { threadToDelete = null },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move to trash?" else "Delete conversation?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move conversation with ${conv.contactName ?: conv.address} to trash?" else "Delete conversation with ${conv.contactName ?: conv.address}?")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val tid = conv.threadId
                        threadToDelete = null
                        locallyHiddenThreads.add(tid)
                        if (moveToTrash) {
                            prefs.setSmsThreadInTrash(tid, true)
                            android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Moved to trash"), android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            if (!DefaultSmsManager.isDefaultSms(context)) {
                                showDefaultSmsRequiredDialog = true
                            } else {
                                smsVM.deleteThread(tid)
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move to trash" else "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { threadToDelete = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Delete multiple selected threads confirmation
    if (showDeleteMultipleDialog) {
        val moveToTrash = prefs.getBoolean(PreferenceManager.KEY_SMS_MOVE_TO_TRASH, true)
        AlertDialog(
            onDismissRequest = { showDeleteMultipleDialog = false },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move ${selectedThreadIds.size} conversations to trash?" else "Delete ${selectedThreadIds.size} conversations?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Selected conversations will be moved to trash." else "All messages in the selected conversations will be permanently deleted.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toDelete = selectedThreadIds.toList()
                        locallyHiddenThreads.addAll(toDelete)
                        selectedThreadIds.clear()
                        showDeleteMultipleDialog = false
                        if (moveToTrash) {
                            toDelete.forEach { prefs.setSmsThreadInTrash(it, true) }
                            android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Moved to trash"), android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            if (!DefaultSmsManager.isDefaultSms(context)) {
                                showDefaultSmsRequiredDialog = true
                            } else {
                                smsVM.deleteMultipleThreads(toDelete)
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move to trash" else "Delete All"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteMultipleDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Default SMS App Required Dialog
    if (showDefaultSmsRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultSmsRequiredDialog = false },
            icon = { Icon(Icons.Outlined.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default SMS app required")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Android requires Ever Dialer to be set as the default SMS app to delete messages or conversations from your device.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDefaultSmsRequiredDialog = false
                        DefaultSmsManager.requestDefaultSms(defaultSmsLauncher, context)
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Set as default"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDefaultSmsRequiredDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Block multiple selected threads confirmation
    if (showBlockMultipleDialog) {
        AlertDialog(
            onDismissRequest = { showBlockMultipleDialog = false },
            icon = { Icon(Icons.Outlined.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Block ${selectedThreadIds.size} conversations?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Calls and messages from the selected numbers will be blocked.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toBlock = conversations.filter { it.threadId in selectedThreadIds }
                        toBlock.forEach { conv ->
                            if (conv.address.isNotBlank()) {
                                BlockedNumbersManager.block(context, prefs, conv.address)
                            }
                        }
                        selectedThreadIds.clear()
                        showBlockMultipleDialog = false
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Blocked selected conversations"), Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Block"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockMultipleDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }
    }
}

@Composable
private fun SelectionActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (8f / 28f)).dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(20.dp),
            tint = if (enabled) tint else tint.copy(alpha = 0.38f)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (enabled) tint else tint.copy(alpha = 0.38f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ConversationItemRow(
    conversation: SmsConversation,
    timeStr: String,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    autoColor: Boolean,
    showAvatar: Boolean = true,
    isPinned: Boolean = false,
    isMuted: Boolean = false,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp),
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val draft = remember(conversation.threadId, conversation.address, settingsVer) {
        prefs.getSmsDraft(conversation.threadId, conversation.address)
    }

    val targetBgColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        !conversation.isRead -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.Transparent
    }
    val animatedBgColor by androidx.compose.animation.animateColorAsState(
        targetValue = targetBgColor,
        animationSpec = androidx.compose.animation.core.tween(400),
        label = "ConversationRowBgAnim"
    )

    var rowCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }
    var avatarCoords by remember { mutableStateOf<androidx.compose.ui.layout.LayoutCoordinates?>(null) }

    val recordAvatarClick: () -> Unit = {
        avatarCoords?.takeIf { it.isAttached }?.let { coords ->
            val center = coords.boundsInRoot().center
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: rowCoords?.takeIf { it.isAttached }?.let { coords ->
            val bounds = coords.boundsInRoot()
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                bounds.left + 38f, bounds.center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.12f, 0.5f)
    }

    Surface(
        shape = shape,
        color = animatedBgColor,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowCoords = it }
            .combinedClickable(
                onClick = {
                    recordAvatarClick()
                    onClick()
                },
                onLongClick = onLongClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = isSelectionMode,
                enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(300)) +
                        expandHorizontally(animationSpec = androidx.compose.animation.core.tween(300)),
                exit = fadeOut(animationSpec = androidx.compose.animation.core.tween(300)) +
                        shrinkHorizontally(animationSpec = androidx.compose.animation.core.tween(300))
            ) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onClick() },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            if (showAvatar) {
                Box(
                    modifier = Modifier
                        .onGloballyPositioned { avatarCoords = it }
                        .clip(CircleShape)
                        .clickable {
                            recordAvatarClick()
                            onAvatarClick()
                        }
                ) {
                    RivoAvatar(
                        name = conversation.contactName ?: conversation.address,
                        photoUri = conversation.photoUri,
                        autoColorAvatars = autoColor,
                        obeySolidIcons = false,
                        size = 48.dp
                    )
                }
                Spacer(Modifier.width(14.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                val customEmojiFont = com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiFontFamily.current
                val customEmojiMap = com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiImageMap.current
                val customInlineEmoji = remember(customEmojiMap) {
                    com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager.buildEmojiInlineContent(customEmojiMap)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val rawTitle = conversation.contactName ?: conversation.address
                        val titleAnnotated = remember(rawTitle, customEmojiFont, customEmojiMap) {
                            androidx.compose.ui.text.buildAnnotatedString {
                                com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager.appendTextWithCustomEmojis(this, rawTitle, customEmojiFont, customEmojiMap)
                            }
                        }
                        Text(
                            text = titleAnnotated,
                            inlineContent = customInlineEmoji,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (!conversation.isRead) FontWeight.Bold else FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isPinned) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        if (isMuted) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Default.NotificationsOff,
                                contentDescription = "Muted",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    if (timeStr.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!conversation.isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = if (!conversation.isRead) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (draft.isNotBlank()) {
                        val draftColor = MaterialTheme.colorScheme.error
                        val draftAnnotated = remember(draft, draftColor, customEmojiFont, customEmojiMap) {
                            androidx.compose.ui.text.buildAnnotatedString {
                                withStyle(SpanStyle(color = draftColor, fontWeight = FontWeight.SemiBold)) {
                                    append("Draft: ")
                                }
                                com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager.appendTextWithCustomEmojis(this, draft, customEmojiFont, customEmojiMap)
                            }
                        }
                        Text(
                            text = draftAnnotated,
                            inlineContent = customInlineEmoji,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        val snippetRaw = conversation.snippet.ifBlank { com.coolappstore.everdialer.by.svhp.controller.util.tr("No message text") }
                        val snippetAnnotated = remember(snippetRaw, customEmojiFont, customEmojiMap) {
                            androidx.compose.ui.text.buildAnnotatedString {
                                com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager.appendTextWithCustomEmojis(this, snippetRaw, customEmojiFont, customEmojiMap)
                            }
                        }
                        Text(
                            text = snippetAnnotated,
                            inlineContent = customInlineEmoji,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (!conversation.isRead) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (!conversation.isRead) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (!conversation.isRead) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(10.dp)
                        ) {}
                    }
                }
            }
        }
    }
}

@Composable
private fun SmsLoadingView() {
    val infiniteTransition = rememberInfiniteTransition(label = "smsLoading")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "smsLoadingScale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "smsLoadingAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 60.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier
                    .size(76.dp)
                    .graphicsLayer {
                        scaleX = pulseScale
                        scaleY = pulseScale
                        alpha = pulseAlpha
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Chat,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val dotScale by infiniteTransition.animateFloat(
                        initialValue = 0.5f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900, delayMillis = index * 200, easing = EaseInOutCubic),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot$index"
                    )
                    val dotAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.35f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900, delayMillis = index * 200, easing = EaseInOutCubic),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dotAlpha$index"
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer {
                                scaleX = dotScale
                                scaleY = dotScale
                                alpha = dotAlpha
                            }
                    ) {}
                }
            }

            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Loading messages…"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = pulseAlpha)
            )
        }
    }
}

@Composable
internal fun SmsConversationContextMenuItems(
    context: android.content.Context,
    prefs: com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager,
    smsVM: com.coolappstore.everdialer.by.svhp.controller.SmsViewModel,
    conv: SmsConversation,
    isPinned: Boolean,
    isMuted: Boolean,
    hasTwoSims: Boolean,
    account1: android.telecom.PhoneAccountHandle?,
    account2: android.telecom.PhoneAccountHandle?,
    selectedThreadIds: androidx.compose.runtime.snapshots.SnapshotStateList<Long>,
    onDismiss: () -> Unit,
    onDeleteRequest: () -> Unit
) {
    val defaultKeys = remember {
        listOf("call", "float", "pin_chat", "mute_notifications", "mark_read_unread", "select", "block_number", "archive", "delete")
    }
    val visibleKeys = remember {
        ContextMenuPrefs.resolvedKeys(prefs, ContextMenuPrefs.SECTION_SMS_SECTION, defaultKeys)
    }

    visibleKeys.forEach { menuKey ->
        when (menuKey) {
            "call" -> {
                RivoDropdownMenuItem(
                    text = "Call",
                    icon = Icons.Default.Call,
                    iconTint = Color(0xFF4CAF50),
                    onClick = {
                        onDismiss()
                        makeCall(context, conv.address, null)
                    },
                    trailingContent = if (hasTwoSims && conv.address.isNotBlank()) {
                        {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        onDismiss()
                                        makeCall(context, conv.address, account1)
                                    },
                                    shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (8f / 28f)).dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(width = 36.dp, height = 32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        SimSlotBadge(slot = 0)
                                    }
                                }
                                Surface(
                                    onClick = {
                                        onDismiss()
                                        makeCall(context, conv.address, account2)
                                    },
                                    shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (8f / 28f)).dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(width = 36.dp, height = 32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        SimSlotBadge(slot = 1)
                                    }
                                }
                            }
                        }
                    } else null
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }
            "float" -> {
                RivoDropdownMenuItem(
                    text = "Float",
                    icon = Icons.Outlined.PictureInPicture,
                    iconTint = Color(0xFF00ACC1),
                    onClick = {
                        onDismiss()
                        if (!android.provider.Settings.canDrawOverlays(context)) {
                            try {
                                val intent = android.content.Intent(
                                    android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    android.net.Uri.parse("package:${context.packageName}")
                                )
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        } else {
                            FloatingSmsService.start(
                                context = context,
                                threadId = conv.threadId,
                                address = conv.address,
                                contactName = conv.contactName,
                                photoUri = conv.photoUri
                            )
                        }
                    }
                )
            }
            "pin_chat" -> {
                RivoDropdownMenuItem(
                    text = if (isPinned) "Unpin chat" else "Pin chat",
                    icon = Icons.Default.PushPin,
                    iconTint = Color(0xFFFF9800),
                    onClick = {
                        onDismiss()
                        prefs.setSmsThreadPinned(conv.threadId, !isPinned)
                    }
                )
            }
            "mute_notifications" -> {
                RivoDropdownMenuItem(
                    text = if (isMuted) "Unmute notifications" else "Mute notifications",
                    icon = if (isMuted) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                    iconTint = Color(0xFF9C27B0),
                    onClick = {
                        onDismiss()
                        prefs.setSmsMuted(conv.address, !isMuted)
                        android.widget.Toast.makeText(
                            context,
                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(if (isMuted) "Unmuted ${conv.contactName ?: conv.address}" else "Muted notifications from ${conv.contactName ?: conv.address}"),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
            "mark_read_unread" -> {
                RivoDropdownMenuItem(
                    text = if (conv.isRead) "Mark as unread" else "Mark as read",
                    icon = if (conv.isRead) Icons.Outlined.MarkChatUnread else Icons.Outlined.MarkChatRead,
                    iconTint = Color(0xFF3F51B5),
                    onClick = {
                        onDismiss()
                        if (conv.isRead) {
                            smsVM.markThreadAsUnread(conv.threadId)
                        } else {
                            smsVM.markThreadAsRead(conv.threadId)
                        }
                    }
                )
            }
            "select" -> {
                RivoDropdownMenuItem(
                    text = "Select",
                    icon = Icons.Default.CheckBox,
                    iconTint = Color(0xFF2196F3),
                    onClick = {
                        onDismiss()
                        selectedThreadIds.add(conv.threadId)
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }
            "block_number" -> {
                RivoDropdownMenuItem(
                    text = "Block number",
                    icon = Icons.Outlined.Block,
                    iconTint = Color(0xFFFF5722),
                    isDestructive = true,
                    onClick = {
                        onDismiss()
                        com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager.block(context, prefs, conv.address)
                        android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Blocked ${conv.contactName ?: conv.address}"), android.widget.Toast.LENGTH_SHORT).show()
                    }
                )
            }
            "archive" -> {
                val isArchived = prefs.isSmsThreadArchived(conv.threadId)
                RivoDropdownMenuItem(
                    text = if (isArchived) "Unarchive" else "Archive",
                    icon = Icons.Outlined.Archive,
                    iconTint = Color(0xFF673AB7),
                    onClick = {
                        onDismiss()
                        prefs.setSmsThreadArchived(conv.threadId, !isArchived)
                        android.widget.Toast.makeText(
                            context,
                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(if (isArchived) "Unarchived chat" else "Chat archived"),
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
            "delete" -> {
                RivoDropdownMenuItem(
                    text = "Delete",
                    icon = Icons.Outlined.Delete,
                    iconTint = MaterialTheme.colorScheme.error,
                    isDestructive = true,
                    onClick = {
                        onDismiss()
                        onDeleteRequest()
                    }
                )
            }
        }
    }
}



