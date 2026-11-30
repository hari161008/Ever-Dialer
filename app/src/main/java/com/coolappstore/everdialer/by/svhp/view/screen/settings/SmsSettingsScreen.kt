package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.net.Uri
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.ramcosta.composedestinations.generated.destinations.PfpShapeChooserScreenDestination
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.BlockedSmsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CreateSmsCategoryScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppIconScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsAppearanceSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsSendingReceivingSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsArchiveSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

private val ColorBlue     = Color(0xFF2196F3)
private val ColorGreen    = Color(0xFF4CAF50)
private val ColorAmber    = Color(0xFFFF9800)
private val ColorPurple   = Color(0xFF9C27B0)
private val ColorIndigo   = Color(0xFF3F51B5)
private val ColorTeal     = Color(0xFF009688)
private val ColorRed      = Color(0xFFE53935)
private val ColorCyan     = Color(0xFF00BCD4)
private val ColorBluGrey  = Color(0xFF607D8B)

private fun loadSmsBitmapFromRes(context: android.content.Context, resId: Int): Bitmap? {
    if (resId == 0) return null
    return try {
        val drawable = context.resources.getDrawable(resId, context.theme)
        when (drawable) {
            is BitmapDrawable -> drawable.bitmap
            is AdaptiveIconDrawable -> {
                val bmp = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, 192, 192)
                drawable.draw(canvas)
                bmp
            }
            else -> drawable.toBitmap(192, 192)
        }
    } catch (_: Exception) { null }
}

internal fun updateSmsLauncherAlias(
    context: android.content.Context,
    enabled: Boolean,
    appName: String,
    iconKey: String
) {
    val pm = context.packageManager
    val nameKeyMap = mapOf(
        "Ever SMS" to "EverSms",
        "Ever Messages" to "EverMessages",
        "SMS" to "Sms",
        "Messages" to "Messages",
        "Chats" to "Chats"
    )
    val appNames = listOf("Ever SMS", "Ever Messages", "SMS", "Messages", "Chats")
    val icons = listOf("default", "google", "nothing", "lineageos", "windows_phone", "bubble_blue", "purple", "amoled", "coral", "neon_green", "yellow")

    // Determine target alias
    val nameSuffix = nameKeyMap[appName] ?: "EverSms"
    val iconSuffix = when (iconKey) {
        "google" -> "_Google"
        "nothing" -> "_Nothing"
        "lineageos" -> "_LineageOS"
        "windows_phone" -> "_WindowsPhone"
        "bubble_blue" -> "_BubbleBlue"
        "purple" -> "_Purple"
        "amoled" -> "_Amoled"
        "coral" -> "_Coral"
        "neon_green" -> "_NeonGreen"
        "yellow" -> "_Yellow"
        else -> ""
    }
    val manifestNamespace = "com.coolappstore.everdialer.by.svhp"
    val targetAlias = "$manifestNamespace.SmsLauncherAlias${nameSuffix}${iconSuffix}"

    // Disable legacy alias if still enabled
    val oldAlias = "$manifestNamespace.SmsLauncherAlias"
    try {
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, oldAlias),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    } catch (_: Exception) {}

    // Update all permutations
    for (name in appNames) {
        val curNameSuffix = nameKeyMap[name] ?: "EverSms"
        for (icon in icons) {
            val curIconSuffix = when (icon) {
                "google" -> "_Google"
                "nothing" -> "_Nothing"
                "lineageos" -> "_LineageOS"
                "windows_phone" -> "_WindowsPhone"
                "bubble_blue" -> "_BubbleBlue"
                "purple" -> "_Purple"
                "amoled" -> "_Amoled"
                "coral" -> "_Coral"
                "neon_green" -> "_NeonGreen"
                "yellow" -> "_Yellow"
                else -> ""
            }
            val aliasComponentStr = "$manifestNamespace.SmsLauncherAlias${curNameSuffix}${curIconSuffix}"
            try {
                val shouldEnable = enabled && (aliasComponentStr == targetAlias)
                val newState = if (shouldEnable) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                val current = pm.getComponentEnabledSetting(ComponentName(context.packageName, aliasComponentStr))
                if (current != newState) {
                    pm.setComponentEnabledSetting(
                        ComponentName(context.packageName, aliasComponentStr),
                        newState,
                        PackageManager.DONT_KILL_APP
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsSettingsScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM: SmsViewModel = koinActivityViewModel()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var isDefaultSms by remember { mutableStateOf(DefaultSmsManager.isDefaultSms(context)) }
    val defaultSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultSms = DefaultSmsManager.isDefaultSms(context)
        smsVM.refreshConversations()
    }

    // Settings States
    val smsEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_ENABLED, false)
    }
    val textSize = remember(settingsVer) {
        prefs.getFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE)
    }
    val unreadAtTop = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_UNREAD_AT_TOP, true)
    }
    val sendDelaySeconds = remember(settingsVer) {
        prefs.getInt(PreferenceManager.KEY_SMS_SEND_DELAY_SECONDS, 0)
    }
    val showSimInChat = remember(settingsVer) {
        prefs.isShowSimInChat(context)
    }
    val deliveryReports = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_DELIVERY_REPORTS, false)
    }
    val signatureEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SIGNATURE_ENABLED, false)
    }
    val signatureText = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SIGNATURE, "") ?: ""
    }
    val stripUnicode = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_STRIP_UNICODE, false)
    }
    val mobileOnly = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_MOBILE_ONLY, false)
    }
    val longAsMms = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_LONG_AS_MMS, false)
    }
    val maxMmsSize = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_MAX_MMS_SIZE, "300KB") ?: "300KB"
    }
    val disableScreenshots = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_DISABLE_SCREENSHOTS, false)
    }
    val autoColorAvatars = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_AUTO_COLOR_AVATARS, true)
    }
    val showAvatar = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)
    }
    var smsPfpShape by remember(settingsVer) {
        mutableStateOf(prefs.getString(PreferenceManager.KEY_SMS_PFP_SHAPE, "circle") ?: "circle")
    }
    val showStt = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true)
    }
    val swipeRightAction = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SWIPE_RIGHT_ACTION, "none") ?: "none"
    }
    val swipeLeftAction = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SWIPE_LEFT_ACTION, "none") ?: "none"
    }
    val floatingBubble = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_FLOATING_BUBBLE, false)
    }
    val smsLauncherIconEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_LAUNCHER_ICON_ENABLED, true)
    }
    val smsAppName = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_LAUNCHER_APP_NAME, "Ever SMS") ?: "Ever SMS"
    }
    val smsAppIcon = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_SMS_SELECTED_APP_ICON, "default") ?: "default"
    }
    val moveToTrash = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_MOVE_TO_TRASH, true)
    }
    var blockedCount by remember { mutableStateOf(BlockedNumbersManager.getBlockedList(prefs).size) }
    LaunchedEffect(settingsVer) {
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val list = BlockedNumbersManager.getBlockedList(context, prefs)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                blockedCount = list.size
            }
        }
    }

    // Dialog state controllers
    var showCategoriesDialog by remember { mutableStateOf(false) }
    var showDefaultCategoryDialog by remember { mutableStateOf(false) }
    var defaultSmsCategory by remember { mutableStateOf(prefs.getDefaultSmsCategory()) }
    var showSwipeRightDialog by remember { mutableStateOf(false) }
    var showSwipeLeftDialog by remember { mutableStateOf(false) }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "SMS & Messages Settings",
                    onBackClick = { closeWithAnimation() }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) { paddingValues ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
            contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Master Enable SMS Toggle Card
            item {
                RivoAnimatedSection(delayMs = 0L) {
                    RivoExpressiveCard {
                        RivoSwitchListItem(
                            headline = "Enable SMS",
                            supporting = if (smsEnabled) "SMS and messaging features are active" else "Turn on to send and receive text messages",
                            leadingIcon = Icons.Outlined.Sms,
                            checked = smsEnabled,
                            onCheckedChange = { isChecked ->
                                prefs.setBoolean(PreferenceManager.KEY_SMS_ENABLED, isChecked)
                                if (isChecked) {
                                    smsVM.refreshConversations()
                                } else {
                                    smsVM.clearConversations()
                                }
                            }
                        )
                    }
                }
            }

            // Default App Status Card (only shown when Ever Dialer is not default)
            if (!isDefaultSms) {
                item {
                    RivoAnimatedSection(delayMs = 0L) {
                        RivoExpressiveCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Not Default SMS App",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Tap to set as default to send and receive messages",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { DefaultSmsManager.requestDefaultSms(defaultSmsLauncher, context) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Set Default")
                                }
                            }
                        }
                    }
                }
            }

            // Category Section (above Appearance)
            item {
                RivoAnimatedSection(delayMs = 35L) {
                    Column {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Category",
                                supporting = "Customize pills, reorder, visibility & custom categories",
                                leadingIcon = Icons.Default.Category,
                                iconContainerColor = ColorPurple,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("sms_category", highlightedKey) { highlightedKey = null },
                                onClick = { showCategoriesDialog = true }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                            val allSmsCategories = remember(showCategoriesDialog, showDefaultCategoryDialog) {
                                prefs.getAllSmsCategories()
                            }
                            val currentSmsCategoryLabel = remember(defaultSmsCategory, allSmsCategories) {
                                allSmsCategories.firstOrNull { it.id == defaultSmsCategory }?.name ?: "All"
                            }
                            RivoListItem(
                                headline = "Default Category",
                                supporting = "Choose which category opens when SMS screen starts (currently: $currentSmsCategoryLabel)",
                                leadingIcon = Icons.Default.Tab,
                                iconContainerColor = ColorPurple,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("sms_default_category", highlightedKey) { highlightedKey = null },
                                onClick = { showDefaultCategoryDialog = true }
                            )
                        }
                    }
                }
            }

            // Appearance Section
            item {
                RivoAnimatedSection(delayMs = 40L) {
                    Column {
                        RivoSectionHeader("Appearance")
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Appearance",
                                supporting = "Message text size, show SIM in chat, avatars, composer, and app drawer icon",
                                leadingIcon = Icons.Outlined.Palette,
                                iconContainerColor = ColorPurple,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    navigator.navigate(SmsAppearanceSettingsScreenDestination)
                                }
                            )
                        }
                    }
                }
            }

            // General & Sending Section
            item {
                RivoAnimatedSection(delayMs = 80L) {
                    Column {
                        RivoSectionHeader("Sending & Receiving")
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Sending and receiving",
                                supporting = "Delivery reports, delayed sending, signature, MMS, and filters",
                                leadingIcon = Icons.Outlined.Send,
                                iconContainerColor = ColorBlue,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    navigator.navigate(SmsSendingReceivingSettingsScreenDestination)
                                }
                            )
                        }
                    }
                }
            }

            // Gestures & Swipe Actions Section
            item {
                RivoAnimatedSection(delayMs = 120L) {
                    Column {
                        RivoSectionHeader("Swipe Actions")
                        RivoExpressiveCard {
                            Column {
                                RivoListItem(
                                    headline = "Swipe right action",
                                    supporting = when (swipeRightAction) {
                                        "call" -> "Direct Call"
                                        "read" -> "Mark as Read / Unread"
                                        "delete" -> "Delete Conversation"
                                        else -> "None"
                                    },
                                    leadingIcon = Icons.Outlined.SwipeRight,
                                    iconContainerColor = ColorGreen,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { showSwipeRightDialog = true }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                RivoListItem(
                                    headline = "Swipe left action",
                                    supporting = when (swipeLeftAction) {
                                        "call" -> "Direct Call"
                                        "delete" -> "Delete Conversation"
                                        "read" -> "Mark as Read / Unread"
                                        else -> "None"
                                    },
                                    leadingIcon = Icons.Outlined.SwipeLeft,
                                    iconContainerColor = ColorRed,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { showSwipeLeftDialog = true }
                                )
                            }
                        }
                    }
                }
            }

            // Blocked SMS Section
            item {
                RivoAnimatedSection(delayMs = 140L) {
                    Column {
                        RivoSectionHeader("Blocked SMS")
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Blocked senders & numbers",
                                supporting = if (blockedCount == 0) "No blocked SMS senders"
                                             else "$blockedCount blocked sender${if (blockedCount > 1) "s" else ""}",
                                leadingIcon = Icons.Outlined.Block,
                                iconContainerColor = ColorRed,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = {
                                    navigator.navigate(BlockedSmsScreenDestination())
                                }
                            )
                        }
                    }
                }
            }

            // Chats & Storage (Archive & Trash) Section
            item {
                RivoAnimatedSection(delayMs = 150L) {
                    Column {
                        RivoSectionHeader("Chats & Storage")
                        RivoExpressiveCard {
                            Column {
                                RivoListItem(
                                    headline = "Archive",
                                    supporting = "Notification behavior and indicators for archived chats",
                                    leadingIcon = Icons.Outlined.Archive,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = {
                                        navigator.navigate(SmsArchiveSettingsScreenDestination)
                                    }
                                )
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                RivoSwitchListItem(
                                    headline = "Move to trash",
                                    supporting = "Move deleted conversations to trash instead of deleting permanently",
                                    leadingIcon = Icons.Outlined.Delete,
                                    iconContainerColor = ColorRed,
                                    checked = moveToTrash,
                                    onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_SMS_MOVE_TO_TRASH, it) }
                                )
                            }
                        }
                    }
                }
            }

            // Sync Section
            item {
                RivoAnimatedSection(delayMs = 160L) {
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Sync messages & threads",
                            supporting = "Force reload all SMS and MMS conversations from system telephony provider",
                            leadingIcon = Icons.Outlined.Sync,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.Default.ChevronRight,
                            onClick = {
                                smsVM.refreshConversations()
                                navigator.navigateUp()
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showSwipeRightDialog) {
        val options = listOf("call" to "Direct Call", "read" to "Mark as Read / Unread", "delete" to "Delete Conversation", "none" to "None")
        AlertDialog(
            onDismissRequest = { showSwipeRightDialog = false },
            title = { Text("Swipe Right Action") },
            text = {
                Column {
                    options.forEach { (action, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setSwipeAction("sms", "right", action)
                                    showSwipeRightDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = swipeRightAction == action,
                                onClick = {
                                    prefs.setSwipeAction("sms", "right", action)
                                    showSwipeRightDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSwipeRightDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showSwipeLeftDialog) {
        val options = listOf("call" to "Direct Call", "read" to "Mark as Read / Unread", "delete" to "Delete Conversation", "none" to "None")
        AlertDialog(
            onDismissRequest = { showSwipeLeftDialog = false },
            title = { Text("Swipe Left Action") },
            text = {
                Column {
                    options.forEach { (action, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.setSwipeAction("sms", "left", action)
                                    showSwipeLeftDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = swipeLeftAction == action,
                                onClick = {
                                    prefs.setSwipeAction("sms", "left", action)
                                    showSwipeLeftDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSwipeLeftDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCategoriesDialog) {
        com.coolappstore.everdialer.by.svhp.view.components.SmsCategoriesDialog(
            onDismissRequest = { showCategoriesDialog = false },
            onAddClick = {
                showCategoriesDialog = false
                navigator.navigate(CreateSmsCategoryScreenDestination())
            },
            onEditClick = { categoryId ->
                showCategoriesDialog = false
                navigator.navigate(CreateSmsCategoryScreenDestination(categoryId = categoryId))
            }
        )
    }

    if (showDefaultCategoryDialog) {
        val visibleCategories = remember(showDefaultCategoryDialog) {
            val all = prefs.getAllSmsCategories()
            val hidden = prefs.getHiddenSmsCategories()
            all.filterNot { hidden.contains(it.id) }
        }
        AlertDialog(
            onDismissRequest = { showDefaultCategoryDialog = false },
            icon = { Icon(Icons.Default.Tab, null, tint = ColorPurple) },
            title = { Text("Default Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Choose which category opens when SMS starts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    visibleCategories.forEach { option ->
                        val isSelected = defaultSmsCategory == option.id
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
                                        defaultSmsCategory = option.id
                                        prefs.setDefaultSmsCategory(option.id)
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
                                        defaultSmsCategory = option.id
                                        prefs.setDefaultSmsCategory(option.id)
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
                TextButton(onClick = { showDefaultCategoryDialog = false }) { Text("Done") }
            }
        )
    }
    }
}
