package com.coolappstore.everdialer.by.svhp.view.screen.settings

import com.ramcosta.composedestinations.generated.destinations.CustomEmojiScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomFontScreenDestination
import com.ramcosta.composedestinations.generated.destinations.IconShapesScreenDestination
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.ramcosta.composedestinations.generated.destinations.MainScreenSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AvatarsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.PfpShapesSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SwipeActionsScreenDestination
import com.coolappstore.everdialer.by.svhp.view.theme.AppFontHelper
import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import com.coolappstore.everdialer.by.svhp.view.components.RivoCheckboxListItem
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import android.os.Build
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingOutlinedTextField
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.io.File
import kotlin.math.roundToInt

private val ColorPurple = Color(0xFF9C27B0)
private val ColorTeal   = Color(0xFF009688)
private val ColorAmber  = Color(0xFFFFC107)
private val ColorBlue   = Color(0xFF2196F3)
private val ColorGreen  = Color(0xFF4CAF50)
private val ColorIndigo = Color(0xFF3F51B5)
private val ColorRed    = Color(0xFFE53935)

data class ThemeOption(val key: String, val label: String)

private val themeOptions = listOf(
    ThemeOption("auto",    "Auto"),
    ThemeOption("light",   "Light"),
    ThemeOption("dark",    "Dark"),
    ThemeOption("white",   "White"),
    ThemeOption("black",   "Black"),
    ThemeOption("auto_bw", "Auto B/W")
)

private fun triggerRestartPrompt(
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    context: android.content.Context
) {
    scope.launch {
        val result = snackbarHostState.showSnackbar(
            message = "Restart required to apply theme changes fully.",
            actionLabel = "Restart",
            duration = SnackbarDuration.Long
        )
        if (result == SnackbarResult.ActionPerformed) {
            val packageManager = context.packageManager
            val intent = packageManager.getLaunchIntentForPackage(context.packageName)
            val componentName = intent?.component
            val mainIntent = android.content.Intent.makeRestartActivityTask(componentName)
            context.startActivity(mainIntent)
            Runtime.getRuntime().exit(0)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun InterfaceScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsState()
    val isInteractive = lifecycleState.isAtLeast(Lifecycle.State.STARTED)

    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var highlightedKey by remember { mutableStateOf(highlightKey) }

    var themeMode           by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_THEME_MODE, "auto") ?: "auto") }
    var dynamicColors       by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, true)) }
    var showFloatingColorPicker by remember { mutableStateOf(false) }
    var saturatedColors     by remember(settingsVer) { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SATURATED_COLORS, false)) }
    val isProLocked = com.coolappstore.everdialer.by.svhp.view.components.rememberIsProLocked()
    val navigateUnlock: () -> Unit = {
        navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
    }
    var saturatedTarget     by remember { mutableStateOf(prefs.getSaturatedTarget()) }
    var saturatedModes      by remember { mutableStateOf(prefs.getSaturatedModesSet()) }
    var saturationLevelLight by remember { mutableFloatStateOf(prefs.getSaturationLevel(false)) }
    var saturationLevelDark  by remember { mutableFloatStateOf(prefs.getSaturationLevel(true)) }
    var cornerRadius        by remember { mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_CORNER_RADIUS, 28f)) }
    val appRoundness        = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    var settingsHeaderAtBottom by remember(settingsVer) { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SETTINGS_HEADER_AT_BOTTOM, false)) }
    var settingsHeaderAlignment by remember(settingsVer) { mutableStateOf(prefs.getString(PreferenceManager.KEY_SETTINGS_HEADER_ALIGNMENT, "left") ?: "left") }
    val iconShape           = remember(settingsVer) { prefs.getIconShape() }
    val iconAnimate         = remember(settingsVer) { prefs.getIconShapeAnimate() }
    var showFirstLetter     by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_FIRST_LETTER, true)) }
    var colorfulAvatars     by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)) }
    var showAvatarsInCalls    by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_AVATARS_CALLS, true)) }
    var showAvatarsInContacts by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_AVATARS_CONTACTS, true)) }
    var showAvatarSms         by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)) }
    var showPicture         by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_PICTURE, true)) }
    var iconOnlyNav         by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_ICON_ONLY_NAV, false)) }
    var scrollIndication    by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SCROLL_INDICATION, false)) }
    var pillNav             by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_PILL_NAV, true)) }
    var groupCallsByLatest  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_GROUP_CALLS_BY_LATEST, false)) }
    var showSimsInCallLogs  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_SIMS_IN_CALL_LOGS, prefs.getShowSimsInCallLogsDefault())) }
    var showTotalCallsMade  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_TOTAL_CALLS_MADE, false)) }
    var hideDuplicateNumbersInContact by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_HIDE_DUPLICATE_NUMBERS_IN_CONTACT, true)) }
    var nameNonContactsAsUnknown by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_NAME_NON_CONTACTS_AS_UNKNOWN, true)) }
    var dialpadMemory  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_DIALPAD_MEMORY, true)) }
    var showCallLogsInDialpadSearchList by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_CALL_LOGS_IN_DIALPAD_SEARCH_LIST, true)) }
    var showNumbersInCallLogs by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_NUMBERS_IN_CALL_LOGS, true)) }

    var autoDeleteUnknownEnabled by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_ENABLED, false)) }
    var autoDeleteUnknownValue   by remember { mutableStateOf(prefs.getInt(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_VALUE, 1).toString()) }
    var autoDeleteUnknownUnit    by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_AUTO_DELETE_UNKNOWN_CALLS_UNIT, "days") ?: "days") }
    var callTimeFormat24h   by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, false)) }
    var showTalkTimeInCallLogs by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_TALK_TIME_IN_CALL_LOGS, false)) }
    var customPrimaryColor  by remember { mutableStateOf(prefs.getInt("custom_primary_color", Color(0xFF6750A4).toArgb())) }
    var showIncomingCallUI  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_INCOMING_CALL_UI, true)) }
    var showCallerUI        by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SHOW_CALLER_UI, true)) }
    var openDialpadDefault  by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_OPEN_DIALPAD_DEFAULT, false)) }
    var favoritesInList     by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_FAVORITES_IN_LIST, false)) }
    var hideRateAndReview   by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_HIDE_RATE_AND_REVIEW, false)) }
    val rateReviewToggleSettingsVersion by prefs.settingsChanged.collectAsState()
    val rateReviewSecretActive = remember(rateReviewToggleSettingsVersion) {
        prefs.getBoolean(PreferenceManager.KEY_RATE_REVIEW_HIDDEN_SECRET, false)
    }
    var scrollAnimation     by remember { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, true)) }
    var materialThemeStyle  by remember { mutableStateOf(prefs.getMaterialTheme()) }
    var animationStyle      by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_ANIMATION_STYLE, PreferenceManager.ANIMATION_STYLE_ZOOM) ?: PreferenceManager.ANIMATION_STYLE_ZOOM) }
    var showAnimationStyleDialog by remember { mutableStateOf(false) }
    var animationScale      by remember { mutableStateOf(prefs.getAnimationScale()) }
    var motionBlurAnimation by remember(settingsVer) { mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_MOTION_BLUR_ANIMATION, false)) }
    val liquidGlass = remember(rateReviewToggleSettingsVersion) { prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) }
    val blurEffects = remember(rateReviewToggleSettingsVersion) { prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) }



    // Default Tab dialog
    var showDefaultTabDialog by remember { mutableStateOf(false) }
    var defaultTab           by remember { mutableStateOf(prefs.getString(PreferenceManager.KEY_DEFAULT_TAB, "calls") ?: "calls") }

    var showTabSectionsDialog by remember { mutableStateOf(false) }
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
    data class TabOption(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
    val tabOptions = buildList {
        add(TabOption("favorites",  "Favourites", Icons.Outlined.FavoriteBorder))
        add(TabOption("calls",      "Calls",      Icons.Outlined.History))
        add(TabOption("contacts",   "Contacts",   Icons.Outlined.Person))
        add(TabOption("sms",        "SMS",        Icons.Outlined.Chat))
        add(TabOption("voicemail",  "Voicemail",  Icons.Outlined.Voicemail))
        add(TabOption("groups",     "Groups",     Icons.Outlined.Group))
        if (com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isCallRecorderAvailable) {
            add(TabOption("recordings", "Recordings", Icons.Outlined.FiberManualRecord))
        }
        if (com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isGhostModeAvailable) {
            add(TabOption("ghost_mode", "Ghost Mode", Icons.Outlined.VisibilityOff))
        }
        add(TabOption("search",     "Search",     Icons.Outlined.Search))
        add(TabOption("notes",      "Note",       Icons.Outlined.Note))
        add(TabOption("dialpad",    "Dialpad",    Icons.Outlined.Dialpad))
    }

    // Custom order of tab keys, persisted as a comma-separated string. Any tab keys
    // missing from a previously-saved (older) order are appended so new tabs always show.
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
                    } else if (key == "search") {
                        val recIdx = indexOf("recordings")
                        val grpIdx = indexOf("groups")
                        when {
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
    }

    var hexInput by remember { mutableStateOf(String.format("%06X", 0xFFFFFF and customPrimaryColor)) }
    var hexError by remember { mutableStateOf(false) }

    var displayScale  by remember { mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DISPLAY_SCALE, 1.0f)) }
    var fontSizeScale by remember { mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f)) }

    val presetColors = listOf(
        Color(0xFF6750A4), Color(0xFF0061A4), Color(0xFF006A60), Color(0xFF436916),
        Color(0xFF984061), Color(0xFF006874), Color(0xFF705D00), Color(0xFFBF0031),
        Color(0xFFE91E63), Color(0xFFFF5722), Color(0xFF795548), Color(0xFF607D8B)
    )

    fun applyHexColor(hex: String) {
        val cleaned = hex.trimStart('#').uppercase()
        if (cleaned.length == 6) {
            try {
                val colorInt = android.graphics.Color.parseColor("#$cleaned")
                customPrimaryColor = colorInt
                prefs.setInt("custom_primary_color", colorInt)
                hexError = false
                triggerRestartPrompt(scope, snackbarHostState, context)
            } catch (_: Exception) { hexError = true }
        } else {
            hexError = true
        }
    }




    // ── Animation Style Dialog ───────────────────────────────────────────────
    if (showAnimationStyleDialog) {
        AlertDialog(
            onDismissRequest = { showAnimationStyleDialog = false },
            icon = { Icon(Icons.Outlined.Animation, null, tint = ColorTeal) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Animation Style")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose the page transition animation style used when navigating between screens."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        PreferenceManager.ANIMATION_STYLE_ZOOM to "Zoom (in/out)",
                        PreferenceManager.ANIMATION_STYLE_CARDS to "Cards",
                        PreferenceManager.ANIMATION_STYLE_WINDOWS_PHONE to "Windows Phone",
                        PreferenceManager.ANIMATION_STYLE_NONE to "No Animation"
                    ).forEach { (key, label) ->
                        val isSelected = animationStyle == key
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
                                        animationStyle = key
                                        prefs.setString(PreferenceManager.KEY_ANIMATION_STYLE, key)
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                            else MaterialTheme.colorScheme.onSurface
                                )
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        animationStyle = key
                                        prefs.setString(PreferenceManager.KEY_ANIMATION_STYLE, key)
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
                TextButton(onClick = { showAnimationStyleDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
            }
        )
    }

    // ── Default Tab Dialog ─────────────────────────────────────────────────
    if (showDefaultTabDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultTabDialog = false },
            icon = { Icon(Icons.Default.Tab, null, tint = ColorIndigo) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Default Tab Section")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose which tab opens when the app starts."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    tabOptions.filter { it.key != "dialpad" }.forEach { option ->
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
                TextButton(onClick = { showDefaultTabDialog = false }) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done")) }
            }
        )
    }

    // ── Tab Sections Dialog ──────────────────────────────────────────────────
    if (showTabSectionsDialog) {
        com.coolappstore.everdialer.by.svhp.view.components.TabSectionsDialog(
            onDismissRequest = { showTabSectionsDialog = false }
        )
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar(
                title = "Appearance",
                onBackClick = { navigator.navigateUp() }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        val scrollState = rememberScrollState()
        Box(modifier = Modifier.fillMaxSize()) {
            com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(scrollModifier)
                    .padding(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {


                com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)

                // ── App Theme ────────────────────────────────────────
                    RivoAnimatedSection(delayMs = 0L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("App Theme"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Color Mode"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(Modifier.height(12.dp))
                                    themeOptions.chunked(3).forEach { rowItems ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                                            rowItems.forEach { option ->
                                                val selected = themeMode == option.key
                                                Surface(
                                                    shape = RoundedCornerShape((appRoundness * (20f / 28f)).dp),
                                                    color = if (selected) MaterialTheme.colorScheme.primary
                                                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(38.dp)
                                                        .then(
                                                            if (isInteractive) {
                                                                Modifier.clickable {
                                                                    themeMode = option.key
                                                                    prefs.setString(PreferenceManager.KEY_THEME_MODE, option.key)
                                                                    triggerRestartPrompt(scope, snackbarHostState, context)
                                                                }
                                                            } else Modifier
                                                        )
                                                ) {
                                                    val isPillBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.40
                                                    val selectedTextColor = if (isPillBright) Color(0xFF1C1B1F) else Color.White
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(option.label), style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (selected) selectedTextColor
                                                                    else MaterialTheme.colorScheme.onSurface)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            RivoExpressiveCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Display & Font Size"),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        FilledTonalIconButton(
                                            onClick = {
                                                displayScale = 1.0f
                                                fontSizeScale = 1.0f
                                                prefs.setFloat(PreferenceManager.KEY_DISPLAY_SCALE, 1.0f)
                                                prefs.setFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f)
                                            },
                                            modifier = Modifier.size(28.dp),
                                            shape = CircleShape,
                                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        ) {
                                            Icon(
                                                Icons.Default.Refresh,
                                                contentDescription = "Reset scale",
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))

                                    // Display Scaling Slider
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Display Scaling"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(displayScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = displayScale,
                                        onValueChange = { displayScale = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_DISPLAY_SCALE, displayScale)
                                        },
                                        valueRange = 0.70f..1.40f,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Font Size Slider
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Font Size"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(fontSizeScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontSizeScale,
                                        onValueChange = { fontSizeScale = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, fontSizeScale)
                                        },
                                        valueRange = 0.70f..1.40f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                // ── Theme Colors ──────────────────────────────────────
                    RivoAnimatedSection(delayMs = 60L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Theme Colors"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                RivoSwitchListItem(
                                    headline = "Dynamic Colors",
                                    supporting = "Wallpaper based app color theming",
                                    leadingIcon = Icons.Outlined.AutoAwesome,
                                    iconContainerColor = Color(0xFFE91E63),
                                    checked = dynamicColors,
                                    modifier = Modifier.settingsSearchHighlight("dynamic_colors", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        dynamicColors = it
                                        prefs.setBoolean(PreferenceManager.KEY_DYNAMIC_COLORS, it)
                                        if (!it && prefs.getInt("custom_primary_color", 0) == 0) {
                                            prefs.setInt("custom_primary_color", customPrimaryColor)
                                        }
                                        triggerRestartPrompt(scope, snackbarHostState, context)
                                    }
                                )
                                AnimatedVisibility(
                                    visible = !dynamicColors,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column {
                                        HorizontalDivider(
                                            Modifier.padding(horizontal = 16.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Primary Color"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            Spacer(Modifier.height(12.dp))
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                items(presetColors) { color ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(CircleShape)
                                                            .background(color)
                                                            .border(
                                                                width = if (customPrimaryColor == color.toArgb()) 3.dp else 0.dp,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                shape = CircleShape
                                                            )
                                                            .then(
                                                                if (isInteractive) {
                                                                    Modifier.clickable {
                                                                        customPrimaryColor = color.toArgb()
                                                                        prefs.setInt("custom_primary_color", color.toArgb())
                                                                        hexInput = String.format("%06X", 0xFFFFFF and color.toArgb())
                                                                        hexError = false
                                                                        triggerRestartPrompt(scope, snackbarHostState, context)
                                                                    }
                                                                } else Modifier
                                                            )
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(12.dp))
                                            OutlinedButton(
                                                onClick = { showFloatingColorPicker = true },
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(50.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Colorize,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Pick Custom Color (Interactive)"))
                                                Spacer(Modifier.weight(1f))
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(customPrimaryColor))
                                                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                                )
                                            }
                                            Spacer(Modifier.height(12.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier.size(40.dp).clip(CircleShape).background(
                                                        try { Color(android.graphics.Color.parseColor("#${hexInput.trimStart('#')}")) }
                                                        catch (_: Exception) { Color.Gray }
                                                    )
                                                )
                                                AnimatedTypingOutlinedTextField(
                                                    value = hexInput,
                                                    onValueChange = { v ->
                                                        hexInput = v.trimStart('#').uppercase().take(6)
                                                        hexError = false
                                                    },
                                                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Hex Color")) },
                                                    prefix = { Text("#") },
                                                    isError = hexError,
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f),
                                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                    keyboardActions = KeyboardActions(onDone = {
                                                        applyHexColor(hexInput)
                                                        keyboardController?.hide()
                                                    }),
                                                    shape = RoundedCornerShape(12.dp),
                                                    supportingText = if (hexError) {{ Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Enter a valid 6-digit hex code")) }} else null
                                                )
                                                Button(onClick = {
                                                    applyHexColor(hexInput)
                                                    keyboardController?.hide()
                                                }, shape = RoundedCornerShape(12.dp)) {
                                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Apply"))
                                                }
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                                    isLocked = isProLocked,
                                    onLockedClick = navigateUnlock,
                                    shape = com.coolappstore.everdialer.by.svhp.view.components.proRowShape()
                                ) {
                                    RivoSwitchListItem(
                                        headline = "Saturated Colors",
                                        supporting = "Apply rich saturated colors behind containers",
                                        leadingIcon = Icons.Outlined.InvertColors,
                                        iconContainerColor = Color(0xFFFF9800),
                                        checked = saturatedColors,
                                        modifier = Modifier.settingsSearchHighlight("saturated_colors", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = {
                                            saturatedColors = it
                                            prefs.setBoolean(PreferenceManager.KEY_SATURATED_COLORS, it)
                                            val newDarkStyle = if (it) PreferenceManager.SOLID_ICONS_STYLE_BRIGHT else PreferenceManager.SOLID_ICONS_STYLE_DIM
                                            val newLightStyle = PreferenceManager.SOLID_ICONS_STYLE_DIM
                                            prefs.setString(PreferenceManager.KEY_SOLID_ICONS_DARK, newDarkStyle)
                                            prefs.setString(PreferenceManager.KEY_SOLID_ICONS_LIGHT, newLightStyle)
                                            triggerRestartPrompt(scope, snackbarHostState, context)
                                        }
                                    )
                                }
                                AnimatedVisibility(
                                    visible = saturatedColors,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        val satRoundnessRatio = (appRoundness / 28f).coerceIn(0f, 1f)
                                        val satOuterShape = RoundedCornerShape((24f * satRoundnessRatio).dp)
                                        val satInnerShape = RoundedCornerShape((20f * satRoundnessRatio).dp)
                                        val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.45
                                        val selectedFg = if (isPrimaryBright) Color(0xFF1C1B1F) else Color.White

                                        Surface(
                                            shape = satOuterShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val targetsList = listOf(
                                                    "Container" to PreferenceManager.SATURATED_TARGET_CONTAINER,
                                                    "Background" to PreferenceManager.SATURATED_TARGET_BACKGROUND
                                                )
                                                targetsList.forEach { (label, key) ->
                                                    val isSelected = saturatedTarget == key
                                                    val bgColor by animateColorAsState(
                                                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        animationSpec = tween(220),
                                                        label = "satTargetBg"
                                                    )
                                                    val fgColor by animateColorAsState(
                                                        targetValue = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        animationSpec = tween(220),
                                                        label = "satTargetFg"
                                                    )
                                                    Surface(
                                                        shape = satInnerShape,
                                                        color = bgColor,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(40.dp)
                                                            .clip(satInnerShape)
                                                            .clickable {
                                                                if (saturatedTarget != key) {
                                                                    saturatedTarget = key
                                                                    prefs.setSaturatedTarget(key)
                                                                }
                                                            }
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                color = fgColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Surface(
                                            shape = satOuterShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val modesList = listOf("Light" to "light", "Dark" to "dark", "White" to "white", "Black" to "black")
                                                modesList.forEach { (label, key) ->
                                                    val isSelected = saturatedModes.contains(key)
                                                    val bgColor by animateColorAsState(
                                                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                        animationSpec = tween(220),
                                                        label = "satModeBg"
                                                    )
                                                    val fgColor by animateColorAsState(
                                                        targetValue = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        animationSpec = tween(220),
                                                        label = "satModeFg"
                                                    )
                                                    Surface(
                                                        shape = satInnerShape,
                                                        color = bgColor,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(40.dp)
                                                            .clip(satInnerShape)
                                                            .clickable {
                                                                val nextModes = if (isSelected) {
                                                                    saturatedModes - key
                                                                } else {
                                                                    saturatedModes + key
                                                                }
                                                                saturatedModes = nextModes
                                                                prefs.setString(PreferenceManager.KEY_SATURATED_MODES, nextModes.joinToString(","))
                                                            }
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(horizontal = 4.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                                                style = MaterialTheme.typography.labelLarge,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                color = fgColor,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.LightMode,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Light Mode Intensity"),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Text(
                                                    "${(saturationLevelLight * 100).toInt()}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            RivoSlider(
                                                value = saturationLevelLight,
                                                onValueChange = {
                                                    saturationLevelLight = it
                                                    prefs.setFloat(PreferenceManager.KEY_SATURATION_LEVEL_LIGHT, it)
                                                },
                                                valueRange = 0.2f..2.0f,
                                                steps = 17,
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))
                                            HorizontalDivider(
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                thickness = 0.5.dp
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.DarkMode,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Dark Mode Intensity"),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                                Text(
                                                    "${(saturationLevelDark * 100).toInt()}%",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            RivoSlider(
                                                value = saturationLevelDark,
                                                onValueChange = {
                                                    saturationLevelDark = it
                                                    prefs.setFloat(PreferenceManager.KEY_SATURATION_LEVEL_DARK, it)
                                                },
                                                valueRange = 0.2f..2.0f,
                                                steps = 17,
                                                modifier = Modifier.fillMaxWidth()
                                            )

                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                FilledTonalButton(
                                                    onClick = {
                                                        navigator.navigate(
                                                            IconShapesScreenDestination(highlightKey = "solid_icons_dynamic")
                                                        )
                                                    },
                                                    shape = RoundedCornerShape((appRoundness * (20f / 28f)).dp),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                    modifier = Modifier.height(34.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Palette,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Icon Theme"),
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold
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
                                RivoListItem(
                                    headline = "Icon Shapes and Size",
                                    supporting = "${IconShapeRegistry.getDisplayLabel(iconShape, iconAnimate)} · Customize shapes, solid icons & size",
                                    leadingIcon = Icons.Outlined.Category,
                                    iconContainerColor = Color(0xFF00BCD4),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier
                                        .settingsSearchHighlight("icon_shapes", highlightedKey) { highlightedKey = null }
                                        .settingsSearchHighlight("icon_shapes_and_size", highlightedKey) { highlightedKey = null }
                                        .settingsSearchHighlight("circle_icons", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(IconShapesScreenDestination()) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoSwitchListItem(
                                    headline = "Use Colorful Avatars",
                                    supporting = "Random colors based on contact name",
                                    leadingIcon = Icons.Outlined.AccountCircle,
                                    iconContainerColor = ColorBlue,
                                    checked = colorfulAvatars,
                                    modifier = Modifier.settingsSearchHighlight("colorful_avatars", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = { colorfulAvatars = it; prefs.setBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, it) }
                                )
                            }
                        }
                    }

                // ── Fonts & Emojis ──────────────────────────────────────
                    RivoAnimatedSection(delayMs = 70L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Fonts & Emojis"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                val currentFontName = AppFontHelper.getFontDisplayName(prefs.getString(PreferenceManager.KEY_CUSTOM_FONT_PATH, null))
                                RivoListItem(
                                    headline = "Fonts",
                                    supporting = currentFontName,
                                    leadingIcon = Icons.Outlined.TextFormat,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    onClick = { navigator.navigate(CustomFontScreenDestination()) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                val activeEmojiName = remember(settingsVer) {
                                    com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager.getActivePackName(prefs)
                                }
                                RivoListItem(
                                    headline = "Emojis",
                                    supporting = activeEmojiName ?: "System Default",
                                    leadingIcon = Icons.Outlined.EmojiEmotions,
                                    iconContainerColor = ColorTeal,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("emojis_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(CustomEmojiScreenDestination()) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                val textAnimEnabled = remember(settingsVer) {
                                    prefs.getBoolean(PreferenceManager.KEY_TEXT_ANIM_ENABLED, false)
                                }
                                RivoListItem(
                                    headline = "Text animation",
                                    supporting = if (textAnimEnabled) {
                                        "Active · Typing, deletion particles & cursor effects"
                                    } else {
                                        "Off · Tap to enable typing & cursor effects"
                                    },
                                    leadingIcon = Icons.Outlined.TextFields,
                                    iconContainerColor = Color(0xFFE91E63),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("text_animation_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(com.ramcosta.composedestinations.generated.destinations.TextAnimationScreenDestination()) }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                var iUseEverDialerBtw by remember(settingsVer) {
                                    mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_I_USE_EVER_DIALER_BTW, true))
                                }
                                RivoSwitchListItem(
                                    headline = "I use Ever Dialer btw",
                                    supporting = ":)",
                                    leadingIcon = Icons.Outlined.AutoAwesome,
                                    iconContainerColor = Color(0xFF9C27B0),
                                    checked = iUseEverDialerBtw,
                                    modifier = Modifier.settingsSearchHighlight("i_use_ever_dialer_btw", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        iUseEverDialerBtw = it
                                        prefs.setBoolean(PreferenceManager.KEY_I_USE_EVER_DIALER_BTW, it)
                                    }
                                )
                            }
                        }
                    }

                // ── Roundness & Layout ──────────────────────────────────
                    RivoAnimatedSection(delayMs = 75L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Roundness & Layout"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            com.coolappstore.everdialer.by.svhp.view.components.RivoIconBox(
                                                icon = Icons.Outlined.RoundedCorner,
                                                iconContainerColor = ColorTeal
                                            )
                                            Spacer(Modifier.width(16.dp))
                                            Column {
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("App Roundness"),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Adjust sharpness or roundness across the whole app"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        val radiusInt = cornerRadius.roundToInt()
                                        Text(
                                            "$radiusInt dp",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    cornerRadius = 28f
                                                    prefs.setFloat(PreferenceManager.KEY_CORNER_RADIUS, 28f)
                                                }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    RivoSlider(
                                        value = cornerRadius,
                                        onValueChange = {
                                            cornerRadius = it
                                            prefs.setFloat(PreferenceManager.KEY_CORNER_RADIUS, it)
                                        },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_CORNER_RADIUS, cornerRadius)
                                        },
                                        valueRange = 0f..36f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                                    isLocked = isProLocked,
                                    onLockedClick = navigateUnlock,
                                    shape = com.coolappstore.everdialer.by.svhp.view.components.proRowShape()
                                ) {
                                    RivoSwitchListItem(
                                        headline = "Show Back button and settings heading at bottom",
                                        supporting = "Move header pill to bottom center",
                                        leadingIcon = Icons.Outlined.VerticalAlignBottom,
                                        iconContainerColor = ColorTeal,
                                        checked = settingsHeaderAtBottom,
                                        modifier = Modifier.settingsSearchHighlight("settings_header_at_bottom", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = {
                                            settingsHeaderAtBottom = it
                                            prefs.setBoolean(PreferenceManager.KEY_SETTINGS_HEADER_AT_BOTTOM, it)
                                        }
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                            if (settingsHeaderAtBottom) "Back Button Position" else "Header Position"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    val roundnessRatio = (appRoundness / 28f).coerceIn(0f, 1f)
                                    val outerCornerDp = (24f * roundnessRatio).dp
                                    val innerCornerDp = (20f * roundnessRatio).dp
                                    val outerShape = RoundedCornerShape(outerCornerDp)
                                    val innerShape = RoundedCornerShape(innerCornerDp)
                                    Surface(
                                        shape = outerShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            val alignments = listOf(
                                                "Left" to "left",
                                                "Right" to "right"
                                            )
                                            val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.45
                                            val selectedFg = if (isPrimaryBright) Color(0xFF1C1B1F) else Color.White
                                            alignments.forEach { (label, key) ->
                                                val isSelected = settingsHeaderAlignment == key
                                                val bgColor by animateColorAsState(
                                                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    animationSpec = tween(220),
                                                    label = "headerAlignBg"
                                                )
                                                val fgColor by animateColorAsState(
                                                    targetValue = if (isSelected) selectedFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    animationSpec = tween(220),
                                                    label = "headerAlignFg"
                                                )
                                                Surface(
                                                    shape = innerShape,
                                                    color = bgColor,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(40.dp)
                                                        .clip(innerShape)
                                                        .clickable {
                                                            if (settingsHeaderAlignment != key) {
                                                                settingsHeaderAlignment = key
                                                                prefs.setString(PreferenceManager.KEY_SETTINGS_HEADER_ALIGNMENT, key)
                                                            }
                                                        }
                                                ) {
                                                    Box(
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                            color = fgColor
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

                // ── Liquid Glass ─────────────────────────────────────
                    RivoAnimatedSection(delayMs = 80L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Visual Effects"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                RivoExpressiveCard {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Lens,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column {
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Not supported on this device"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Blur and Liquid Glass require Android 12 or higher"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }
                            } else {
                            RivoExpressiveCard {
                                val statusText = when {
                                    liquidGlass && blurEffects -> "Liquid Glass & Blur active • Tap to configure"
                                    liquidGlass -> "Liquid Glass active • Tap to configure"
                                    blurEffects -> "Blur active • Tap to configure"
                                    else -> "Disabled • Tap to configure"
                                }
                                RivoListItem(
                                    headline = "Liquid and Blur effects",
                                    supporting = statusText,
                                    leadingIcon = Icons.Outlined.AutoAwesome,
                                    iconContainerColor = Color(0xFF00BCD4),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier
                                        .settingsSearchHighlight("liquid_glass_toggle", highlightedKey) { highlightedKey = null }
                                        .settingsSearchHighlight("liquid_glass_elements_link", highlightedKey) { highlightedKey = null }
                                        .settingsSearchHighlight("blur_effects_toggle", highlightedKey) { highlightedKey = null }
                                        .settingsSearchHighlight("blur_effects_elements_link", highlightedKey) { highlightedKey = null },
                                    onClick = {
                                        navigator.navigate(com.ramcosta.composedestinations.generated.destinations.LiquidGlassElementsScreenDestination())
                                    }
                                )
                            }
                            Spacer(Modifier.height(12.dp))

                            RivoExpressiveCard {
                                val animSupporting = when (animationStyle) {
                                    PreferenceManager.ANIMATION_STYLE_WINDOWS_PHONE -> "Windows Phone"
                                    PreferenceManager.ANIMATION_STYLE_CARDS -> "Cards"
                                    PreferenceManager.ANIMATION_STYLE_NONE -> "No Animation"
                                    else -> "Zoom (in/out)"
                                }
                                RivoListItem(
                                    headline = "Animation Style",
                                    supporting = animSupporting,
                                    leadingIcon = Icons.Outlined.Animation,
                                    iconContainerColor = ColorTeal,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("animation_style", highlightedKey) { highlightedKey = null },
                                    onClick = { showAnimationStyleDialog = true }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                // ── App Animations Scale Slider ───────────────────────
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .settingsSearchHighlight("animation_scale", highlightedKey) { highlightedKey = null }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            com.coolappstore.everdialer.by.svhp.view.components.RivoIconBox(
                                                icon = Icons.Outlined.Speed,
                                                iconContainerColor = ColorTeal
                                            )
                                            Column {
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("App Animations"),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Adjust animation speed across the whole app"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        val displayScaleText = if (animationScale % 1.0f == 0.0f) "${animationScale.toInt()}x" else String.format(java.util.Locale.US, "%.1fx", animationScale)
                                        Text(
                                            displayScaleText,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    RivoSlider(
                                        value = animationScale,
                                        onValueChange = {
                                            val snapped = ((it * 10f).roundToInt() / 10f).coerceIn(0.2f, 4.0f)
                                            animationScale = snapped
                                            prefs.setAnimationScale(snapped)
                                        },
                                        valueRange = 0.2f..4.0f,
                                        steps = 37,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            RivoExpressiveCard {
                                com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                                    isLocked = isProLocked,
                                    onLockedClick = navigateUnlock,
                                    shape = com.coolappstore.everdialer.by.svhp.view.components.proRowShape()
                                ) {
                                    RivoSwitchListItem(
                                        headline = "Motion Blur in Animation",
                                        supporting = "Apply dynamic motion blur during zoom page transitions",
                                        leadingIcon = Icons.Outlined.BlurOn,
                                        iconContainerColor = ColorPurple,
                                        checked = motionBlurAnimation,
                                        modifier = Modifier.settingsSearchHighlight("motion_blur_animation", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = {
                                            motionBlurAnimation = it
                                            prefs.setBoolean(PreferenceManager.KEY_MOTION_BLUR_ANIMATION, it)
                                        }
                                    )
                                }
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                RivoSwitchListItem(
                                    headline = "Scroll Animation",
                                    supporting = "Fade-in animation for list items as you scroll",
                                    leadingIcon = Icons.Outlined.Animation,
                                    iconContainerColor = ColorBlue,
                                    checked = scrollAnimation,
                                    modifier = Modifier.settingsSearchHighlight("scroll_animation", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = {
                                        scrollAnimation = it
                                        prefs.setBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, it)
                                    }
                                )

                            }
                            }
                        }
                    }


                // ── Call UI ───────────────────────────────────────────
                    RivoAnimatedSection(delayMs = 100L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Call UI"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                RivoListItem(
                                    headline = "Incoming Call UI",
                                    supporting = "Customize the incoming call screen appearance",
                                    leadingIcon = Icons.Outlined.CallReceived,
                                    iconContainerColor = ColorGreen,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("incoming_call_ui_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(com.ramcosta.composedestinations.generated.destinations.IncomingCallUIScreenDestination()) }
                                )
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                // ── Ongoing Call UI → separate page ─────────────────────────
                                RivoListItem(
                                    headline = "Ongoing Call UI",
                                    supporting = "Customize the in-call screen layout and controls",
                                    leadingIcon = Icons.Outlined.Person,
                                    iconContainerColor = ColorBlue,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("caller_ui_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(com.ramcosta.composedestinations.generated.destinations.CallerUIScreenDestination()) }
                                )

                            }
                        }
                    }

                // ── UI Element Visibility ────────────────────────────
                    RivoAnimatedSection(delayMs = 130L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("UI Elements"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                RivoListItem(
                                    headline = "Main Screen",
                                    supporting = "Call logs, dialpad, contacts, contact info, favourites, notes, navigation, and context menu",
                                    leadingIcon = Icons.Outlined.Dashboard,
                                    iconContainerColor = ColorIndigo,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("main_screen_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(MainScreenSettingsScreenDestination()) }
                                )
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                RivoListItem(
                                    headline = "Backgrounds",
                                    supporting = "Custom wallpapers, headers & backgrounds for calls, contact info, dialpad, and SMS",
                                    leadingIcon = Icons.Outlined.Wallpaper,
                                    iconContainerColor = Color(0xFF9C27B0),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("backgrounds_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(com.ramcosta.composedestinations.generated.destinations.BackgroundsSettingsScreenDestination()) }
                                )
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                RivoListItem(
                                    headline = "Pfp shapes",
                                    supporting = "Customize profile picture shapes across all screens",
                                    leadingIcon = Icons.Outlined.AccountCircle,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("pfp_shapes_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(PfpShapesSettingsScreenDestination()) }
                                )
                                HorizontalDivider(Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                RivoListItem(
                                    headline = "Swipe Actions",
                                    supporting = "Configure left and right swipe gestures for Call Logs, Contacts, Call Recordings, Notes, and Messages",
                                    leadingIcon = Icons.Outlined.Swipe,
                                    iconContainerColor = Color(0xFF673AB7),
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("swipe_actions", highlightedKey) { highlightedKey = null },
                                    onClick = { navigator.navigate(SwipeActionsScreenDestination()) }
                                )
                                if (!rateReviewSecretActive) {
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    RivoSwitchListItem(
                                        headline = "Hide Rate And Review",
                                        supporting = "Completely hides the Rate and Review section from Settings",
                                        leadingIcon = Icons.Outlined.VisibilityOff,
                                        iconContainerColor = ColorBlue,
                                        checked = hideRateAndReview,
                                        modifier = Modifier.settingsSearchHighlight("hide_rate_and_review", highlightedKey) { highlightedKey = null },
                                        onCheckedChange = {
                                            hideRateAndReview = it
                                            prefs.setBoolean(PreferenceManager.KEY_HIDE_RATE_AND_REVIEW, it)
                                        }
                                    )
                                }
                            }
                        }
                    }

                // ── Avatars ──────────────────────────────────────────
                    RivoAnimatedSection(delayMs = 160L) {
                        Column {
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Avatars"), style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor(),
                                modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))
                            RivoExpressiveCard {
                                RivoListItem(
                                    headline = "Avatars",
                                    supporting = "Visibility in calls, contacts and SMS, contact picture, initials, and colors",
                                    leadingIcon = Icons.Outlined.AccountCircle,
                                    iconContainerColor = ColorPurple,
                                    trailingIcon = Icons.Default.ChevronRight,
                                    modifier = Modifier.settingsSearchHighlight("avatars_settings_link", highlightedKey) { highlightedKey = null },
                                    onClick = {
                                        navigator.navigate(AvatarsSettingsScreenDestination())
                                    }
                                )
                            }
                        }
                    }

                // ── App ─────────────────────────────────────────
                    RivoAnimatedSection(delayMs = 180L) {
                    Column {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("App"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
                        )
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "App Icons And Names",
                                supporting = "Customize launcher icons and names for Dialer, Contacts, and SMS",
                                leadingIcon = Icons.Outlined.Apps,
                                iconContainerColor = ColorIndigo,
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("app_icons_and_names_link", highlightedKey) { highlightedKey = null },
                                onClick = {
                                    navigator.navigate(AppIconsAndNamesScreenDestination)
                                }
                            )
                        }
                    }
                    }

                Spacer(modifier = Modifier.height(100.dp))
            }
            }

            if (showFloatingColorPicker) {
                FloatingColorPickerDialog(
                    initialColor = Color(customPrimaryColor),
                    onDismiss = { showFloatingColorPicker = false },
                    onColorSelected = { selectedColor ->
                        showFloatingColorPicker = false
                        customPrimaryColor = selectedColor.toArgb()
                        prefs.setInt("custom_primary_color", selectedColor.toArgb())
                        hexInput = String.format("%06X", 0xFFFFFF and selectedColor.toArgb())
                        hexError = false
                        triggerRestartPrompt(scope, snackbarHostState, context)
                    }
                )
            }

        }
    }
}

@Composable
private fun FloatingColorPickerDialog(
    initialColor: Color,
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    val hsv = remember(initialColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember(initialColor) { mutableFloatStateOf(hsv[0]) }
    var sat by remember(initialColor) { mutableFloatStateOf(hsv[1].coerceIn(0f, 1f)) }
    var value by remember(initialColor) { mutableFloatStateOf(hsv[2].coerceIn(0f, 1f)) }

    val currentColor = remember(hue, sat, value) {
        val rgb = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value))
        Color(rgb)
    }

    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .clip(RoundedCornerShape(appRoundness.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Color Picker"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    // Live Color Preview Pill
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .width(80.dp)
                            .clip(RoundedCornerShape((appRoundness * (18f / 28f)).dp))
                            .background(currentColor)
                            .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape((appRoundness * (18f / 28f)).dp))
                    )
                }

                Spacer(Modifier.height(16.dp))

                // 2D Saturation-Value Panel with Pointer Reticle
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Shade & Brightness"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape((appRoundness * (16f / 28f)).dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape((appRoundness * (16f / 28f)).dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                sat = (down.position.x / size.width).coerceIn(0f, 1f)
                                value = (1f - down.position.y / size.height).coerceIn(0f, 1f)
                                down.consume()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break
                                    sat = (change.position.x / size.width).coerceIn(0f, 1f)
                                    value = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                                    change.consume()
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // 1. Horizontal gradient: White to pure Hue color
                        val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.White, pureHueColor)
                            )
                        )
                        // 2. Vertical gradient: Transparent to Black
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black)
                            )
                        )

                        // 3. Draw Pointer Reticle
                        val pointerX = (sat * size.width).coerceIn(0f, size.width)
                        val pointerY = ((1f - value) * size.height).coerceIn(0f, size.height)
                        val pointerCenter = Offset(pointerX, pointerY)

                        // Outer ring (black) for contrast
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.6f),
                            radius = 13.dp.toPx(),
                            center = pointerCenter,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        // Inner ring (white)
                        drawCircle(
                            color = Color.White,
                            radius = 10.dp.toPx(),
                            center = pointerCenter,
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                        // Center dot (current color)
                        drawCircle(
                            color = currentColor,
                            radius = 6.dp.toPx(),
                            center = pointerCenter
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Hue Slider with pointer
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Hue Spectrum"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape((appRoundness * (18f / 28f)).dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape((appRoundness * (18f / 28f)).dp))
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                hue = (down.position.x / size.width * 360f).coerceIn(0f, 360f)
                                down.consume()
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break
                                    hue = (change.position.x / size.width * 360f).coerceIn(0f, 360f)
                                    change.consume()
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val rainbow = listOf(
                            Color.Red,
                            Color.Yellow,
                            Color.Green,
                            Color.Cyan,
                            Color.Blue,
                            Color.Magenta,
                            Color.Red
                        )
                        drawRect(brush = Brush.horizontalGradient(rainbow))

                        // Pointer Thumb on Hue Bar
                        val thumbX = ((hue / 360f) * size.width).coerceIn(12.dp.toPx(), size.width - 12.dp.toPx())
                        val thumbCenter = Offset(thumbX, size.height / 2)

                        drawCircle(
                            color = Color.Black.copy(alpha = 0.5f),
                            radius = 14.dp.toPx(),
                            center = thumbCenter,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 12.dp.toPx(),
                            center = thumbCenter,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        val currentHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                        drawCircle(
                            color = currentHueColor,
                            radius = 8.dp.toPx(),
                            center = thumbCenter
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Hex Code Display
                val hexStr = remember(currentColor) {
                    String.format("#%06X", 0xFFFFFF and currentColor.toArgb())
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Hex Code"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = hexStr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(20.dp))

                // Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onColorSelected(currentColor) },
                        shape = RoundedCornerShape((appRoundness * (12f / 28f)).dp)
                    ) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Select Color"))
                    }
                }
            }
        }
    }
}
