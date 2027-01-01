package com.coolappstore.everdialer.by.svhp.view.theme

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import androidx.navigation.NavBackStackEntry
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.ramcosta.composedestinations.animations.NavHostAnimatedDestinationStyle
import org.koin.compose.koinInject

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import org.koin.core.context.GlobalContext
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Ultra-smooth expressive easing curves for slow, luxurious zoom motion.
 */
val SettingsSmoothEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
val SettingsSmoothEaseIn = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
val SettingsSmoothEaseOut = CubicBezierEasing(0.2f, 0f, 0f, 1f)

const val SETTINGS_ANIM_DURATION_ENTER = 420
const val SETTINGS_ANIM_DURATION_EXIT = 800

const val CHAT_ANIM_DURATION_ENTER = 600
const val CHAT_ANIM_DURATION_EXIT = 550
val ChatSmoothEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
val ChatSmoothEaseOut = CubicBezierEasing(0.2f, 0f, 0f, 1f)
val ChatSmoothEaseIn = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

const val CONTACT_DETAILS_ANIM_DURATION_ENTER = 800
const val CONTACT_DETAILS_ANIM_DURATION_EXIT = 800
val ContactDetailsSmoothEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
val ContactDetailsSmoothEaseExit = CubicBezierEasing(0.2f, 0f, 0f, 1f)

fun animDuration(baseMillis: Int): Int {
    if (isNoAnimation()) return 0
    val speed = PreferenceManager.currentAnimationScale.coerceIn(0.1f, 10.0f)
    return (baseMillis / speed).roundToInt().coerceAtLeast(10)
}

fun isNoAnimation(): Boolean {
    if (PreferenceManager.currentAnimationsDisabled) return true
    return try {
        val prefs = GlobalContext.getOrNull()?.getOrNull<PreferenceManager>()
        prefs?.getString(PreferenceManager.KEY_ANIMATION_STYLE, PreferenceManager.ANIMATION_STYLE_ZOOM) == PreferenceManager.ANIMATION_STYLE_NONE
    } catch (_: Throwable) {
        false
    }
}

const val SETTINGS_SCALE_ENTER_FROM = 0.88f
const val SETTINGS_SCALE_EXIT_TO = 0.96f

fun isSmsChatRoute(route: String?): Boolean {
    if (route == null) return false
    return route.contains("sms_chat", ignoreCase = true)
}

fun isContactDetailsRoute(route: String?): Boolean {
    if (route == null) return false
    val base = route.substringBefore("?").substringBefore("/")
    return base.contains("contact_details", ignoreCase = true) || base.contains("call_log_detail", ignoreCase = true)
}

fun isContactOrChatRoute(route: String?): Boolean {
    return isContactDetailsRoute(route) || isSmsChatRoute(route)
}

/**
 * Windows Phone Metro-style turnstile page transition specifications,
 * modeled after the Windows Phone 7/8 animation physics and MangoTile's implementation.
 */
val MetroSlideInEasing = CubicBezierEasing(0.22f, 0f, 0.05f, 1f)
const val SETTINGS_WP_ANIM_DURATION_ENTER = 750
const val SETTINGS_WP_ANIM_DURATION_EXIT = 650

fun isWindowsPhoneAnimation(): Boolean {
    return try {
        val prefs = GlobalContext.getOrNull()?.getOrNull<PreferenceManager>()
        prefs?.getString(PreferenceManager.KEY_ANIMATION_STYLE, PreferenceManager.ANIMATION_STYLE_ZOOM) == PreferenceManager.ANIMATION_STYLE_WINDOWS_PHONE
    } catch (_: Throwable) {
        false
    }
}

val PetalM3EmphasizedEasing = CubicBezierEasing(0.2f, 0.0f, 0.2f, 1.0f)
val PetalPopSlideEasing = CubicBezierEasing(0.2f, 0.0f, 0.2f, 1.0f)
val PetalPopExitSlideEasing = CubicBezierEasing(0.2f, 0.0f, 0.2f, 1.0f)
const val CARDS_ANIM_DURATION = 750
const val CARDS_PUSH_DURATION = 780
const val CARDS_POP_DURATION = 700

fun isCardsAnimation(): Boolean {
    return try {
        val prefs = GlobalContext.getOrNull()?.getOrNull<PreferenceManager>()
        prefs?.getString(PreferenceManager.KEY_ANIMATION_STYLE, PreferenceManager.ANIMATION_STYLE_ZOOM) == PreferenceManager.ANIMATION_STYLE_CARDS
    } catch (_: Throwable) {
        false
    }
}

/**
 * Tracks the last tap/click location so zoom-in originates directly from where the user clicked.
 */
object SettingsClickTracker {
    var lastOrigin: TransformOrigin = TransformOrigin.Center
        private set

    // Constant origin reserved specifically for the Ever Dialer Settings button in TopBar
    var settingsIconOrigin: TransformOrigin = TransformOrigin(0.92f, 0.05f)

    var isSettingsOpening by mutableStateOf(false)
    var isSearchOpening by mutableStateOf(false)
    var isNewMessageOpening by mutableStateOf(false)
    var isNewMessageClosing by mutableStateOf(false)
    var isNewMessageOpen by mutableStateOf(false)

    var settingsBounceTrigger by mutableIntStateOf(0)
    var searchBounceTrigger by mutableIntStateOf(0)
    var isClosingBounce by mutableStateOf(false)
        private set

    private var lastSettingsBounceTime = 0L
    private var lastSearchBounceTime = 0L
    private var hasFiredSettingsCloseBounce = false

    fun onSettingsScreenEntered() {
        hasFiredSettingsCloseBounce = false
    }

    fun triggerSettingsOpenBounce() {
        val now = System.currentTimeMillis()
        if (now - lastSettingsBounceTime > 250L) {
            lastSettingsBounceTime = now
            hasFiredSettingsCloseBounce = false
            isClosingBounce = false
            settingsBounceTrigger++
        }
    }

    fun triggerSettingsCloseBounce() {
        if (!hasFiredSettingsCloseBounce) {
            hasFiredSettingsCloseBounce = true
            isClosingBounce = true
            lastSettingsBounceTime = System.currentTimeMillis()
            settingsBounceTrigger++
        }
    }

    fun triggerSettingsBounce() {
        triggerSettingsCloseBounce()
    }

    fun triggerSearchBounce() {
        val now = System.currentTimeMillis()
        if (now - lastSearchBounceTime > 250L) {
            lastSearchBounceTime = now
            searchBounceTrigger++
        }
    }

    private val routeOrigins = mutableMapOf<String, TransformOrigin>()

    fun setOriginForRoute(route: String?, origin: TransformOrigin) {
        if (route == null) return
        val base = route.substringBefore("?").substringBefore("/")
        routeOrigins[base] = origin
        routeOrigins[route] = origin
    }

    fun getOriginForRoute(route: String?): TransformOrigin {
        if (route == null) return lastOrigin
        val base = route.substringBefore("?").substringBefore("/")
        return routeOrigins[base] ?: routeOrigins[route] ?: lastOrigin
    }

    fun recordTap(x: Float, y: Float, screenWidth: Float, screenHeight: Float) {
        if (screenWidth > 0f && screenHeight > 0f) {
            val px = (x / screenWidth).coerceIn(0f, 1f)
            val py = (y / screenHeight).coerceIn(0f, 1f)
            lastOrigin = TransformOrigin(px, py)
        }
    }

    fun recordNormalized(pivotX: Float, pivotY: Float) {
        lastOrigin = TransformOrigin(pivotX.coerceIn(0f, 1f), pivotY.coerceIn(0f, 1f))
    }

    fun notifyClosing() {
        isSettingsOpening = false
        isSearchOpening = false
        isNewMessageOpening = false
        isNewMessageClosing = true
        isNewMessageOpen = false
    }
}

/**
 * Wrapper for root settings, search, contact info, and new message destinations.
 */
@Composable
fun ExpandingScreenContainer(
    origin: TransformOrigin = SettingsClickTracker.lastOrigin,
    onClose: () -> Unit,
    content: @Composable (closeWithAnimation: () -> Unit) -> Unit
) {
    val backDispatcher = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val handleClose = {
        SettingsClickTracker.notifyClosing()
        SettingsClickTracker.triggerSettingsCloseBounce()
        if (backDispatcher != null) {
            backDispatcher.onBackPressed()
        } else {
            onClose()
        }
    }
    content(handleClose)
}

/**
 * Set of known settings route identifiers for transition matching.
 */
val settingsRoutes = setOf(
    "settings_screen",
    "call_recording_settings_screen",
    "contact_details_screen",
    "call_log_detail_screen",
    "search_screen",
    "contact_edit_screen",
    "hidden_contacts_screen",
    "interface_screen",
    "app_settings_screen",
    "sound_vibration_screen",
    "volume_dnd_screen",
    "ring_haptic_screen",
    "auto_haptics_settings_screen",
    "custom_haptic_editor_screen",
    "biometric_screen",
    "sms_hidden_chats_screen",
    "sms_hidden_chats_security_screen",
    "call_settings_screen",
    "caller_ui_screen",
    "caller_u_i_screen",
    "incoming_call_ui_screen",
    "incoming_call_u_i_screen",
    "call_logs_settings_screen",
    "call_accounts_screen",
    "sim_and_call_placement_screen",
    "answer_style_screen",
    "raise_to_answer_screen",
    "swipe_actions_screen",
    "rain_mode_screen",
    "fake_call_screen",
    "contacts_hider_screen",
    "custom_background_picker_screen",
    "contact_pfp_customization_screen",
    "pfp_shape_chooser_screen",
    "pfp_shapes_settings_screen",
    "icon_shapes_screen",
    "icon_shapes_and_size_screen",
    "liquid_glass_elements_screen",
    "blur_effects_elements_screen",
    "backup_settings_screen",
    "auto_backup_settings_screen",
    "app_icon_screen",
    "sms_app_icon_screen",
    "contacts_app_icon_screen",
    "custom_font_screen",
    "custom_emoji_screen",
    "dialpad_settings_screen",
    "dialpad_customisation_screen",
    "dialpad_button_shapes_screen",
    "default_message_app_screen",
    "navigation_settings_screen",
    "pc_connect_screen",
    "pc_sync_settings_screen",
    "language_settings_screen",
    "favourites_settings_screen",
    "contact_info_settings_screen",
    "updates_screen",
    "about_app_screen",
    "about_screen",
    "contributors_screen",
    "more_apps_web_view_screen",
    "ratings_web_view_screen",
    "donate_web_view_screen",
    "sms_settings_screen",
    "sms_appearance_settings_screen",
    "sms_sending_receiving_settings_screen",
    "avatars_settings_screen",
    "sms_archive_settings_screen",
    "sms_archive_list_screen",
    "sms_trash_list_screen",
    "sms_chat_screen",
    "new_message_screen",
    "blocked_numbers_screen",
    "blocked_sms_screen",
    "notifications_settings_screen",
    "ussd_codes_screen",
    "contacts_settings_screen",
    "scheduled_messages_screen",
    "text_animation_screen",
    "sms_chat_customization_screen",
    "backgrounds_settings_screen",
    "app_icons_and_names_screen",
    "dialer_app_icons_and_names_screen",
    "contacts_app_icons_and_names_screen",
    "sms_app_icons_and_names_screen",
    "main_screen_settings_screen",
    "speed_dial_screen",
    "unlock_features_screen",
    "unlock_features_details_screen",
    "ghost_mode_screen",
    "ghost_mode_presets_screen",
    "ghost_mode_schedules_screen",
    "ghost_mode_settings_screen",
    "ghost_mode_diagnostics_screen",
    "ghost_mode_log_screen",
    "ghost_mode_stats_screen"
)

fun isRecordingsFromSettings(entry: NavBackStackEntry?): Boolean {
    if (entry == null) return false
    val route = entry.destination.route ?: return false
    if (!route.contains("recordings_screen", ignoreCase = true)) return false
    return entry.arguments?.getBoolean("openedFromSettings", false) == true ||
           entry.arguments?.getString("openedFromSettings") == "true" ||
           route.contains("openedFromSettings=true", ignoreCase = true)
}

fun isSettingsRoute(route: String?): Boolean {
    if (route == null) return false
    val base = route.substringBefore("?").substringBefore("/")
    if (route.contains("recordings_screen", ignoreCase = true) && route.contains("openedFromSettings=true", ignoreCase = true)) return true
    return base in settingsRoutes || base.contains("ghost_mode", ignoreCase = true) || base.contains("stranger", ignoreCase = true) || base.contains("icon_shape", ignoreCase = true) || base.contains("icons_and_names", ignoreCase = true) || base.contains("main_screen", ignoreCase = true) || base.contains("speed_dial", ignoreCase = true) || base.contains("pfp_shape", ignoreCase = true) || base.contains("settings", ignoreCase = true) || base.contains("customis", ignoreCase = true) || base.contains("about", ignoreCase = true) || base.contains("contact_details", ignoreCase = true) || base.contains("call_log_detail", ignoreCase = true) || base.contains("search", ignoreCase = true) || base.contains("contact_edit", ignoreCase = true) || base.contains("sms_chat", ignoreCase = true) || base.contains("new_message", ignoreCase = true) || base.contains("blocked", ignoreCase = true) || base.contains("ussd", ignoreCase = true) || base.contains("scheduled", ignoreCase = true) || base.contains("sms_archive", ignoreCase = true) || base.contains("sms_trash", ignoreCase = true) || base.contains("avatars", ignoreCase = true)
}

fun isSettingsRoute(entry: NavBackStackEntry?): Boolean {
    if (entry == null) return false
    if (isRecordingsFromSettings(entry)) return true
    return isSettingsRoute(entry.destination.route)
}

fun isExpandingRoute(route: String?): Boolean {
    if (route == null) return false
    val base = route.substringBefore("?").substringBefore("/")
    return isSettingsRoute(route) ||
        base == "contact_details_screen" ||
        base == "call_log_detail_screen" ||
        base == "new_message_screen" ||
        base == "search_screen" ||
        base == "sms_chat_screen"
}

fun isExpandingRoute(entry: NavBackStackEntry?): Boolean {
    if (entry == null) return false
    if (isRecordingsFromSettings(entry)) return true
    return isExpandingRoute(entry.destination.route)
}


/**
 * Destination style providing dynamic transition styles:
 * - Windows Phone: Classic WP7/WP8 turnstile slide-in with scale and subtle fade
 * - Zoom (in/out): Slow, smooth zoom-in when opening and zoom-out when closing/popping
 * Fully compatible with Predictive Back gestures in Android.
 */
object SettingsTransitionStyle : NavHostAnimatedDestinationStyle() {

    override val enterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isNoAnimation()) {
            EnterTransition.None
        } else {
        val isContact = isContactOrChatRoute(targetState.destination.route)
        val isExpanding = isExpandingRoute(targetState)
        val duration = animDuration(when {
            isContact -> CONTACT_DETAILS_ANIM_DURATION_ENTER
            else -> 600
        })
        val easing = when {
            isContact -> ContactDetailsSmoothEase
            else -> SettingsSmoothEase
        }
        val easingOut = when {
            isContact -> ContactDetailsSmoothEase
            else -> SettingsSmoothEaseOut
        }
        val isRootSettings = targetState.destination.route?.substringBefore("?")?.substringBefore("/") == "settings_screen"
        val origin = when {
            isRootSettings -> SettingsClickTracker.settingsIconOrigin
            isExpanding || isContact -> SettingsClickTracker.lastOrigin
            else -> TransformOrigin.Center
        }
        if (isExpanding || isContact) {
            SettingsClickTracker.setOriginForRoute(targetState.destination.route, origin)
        }
        val initialScale = when {
            isContact -> 0.04f
            isExpanding -> 0.04f
            else -> 0.92f
        }

        if (isWindowsPhoneAnimation()) {
            TurnstileNavigationTracker.recordEnter(isBack = false, targetState.destination.route)
            fadeIn(tween(animDuration(SETTINGS_WP_ANIM_DURATION_ENTER), easing = LinearOutSlowInEasing))
        } else if (isCardsAnimation()) {
            val cardsPushDur = animDuration(CARDS_PUSH_DURATION)
            slideInHorizontally(
                initialOffsetX = { full -> full },
                animationSpec = tween(cardsPushDur, easing = PetalPopSlideEasing)
            ) + scaleIn(
                initialScale = 0.91f,
                animationSpec = tween(cardsPushDur, easing = PetalPopSlideEasing)
            )
        } else {
            scaleIn(
                animationSpec = tween(duration, easing = easing),
                initialScale = initialScale,
                transformOrigin = origin
            ) + fadeIn(tween(duration, easing = easingOut))
        }
        }
    }

    override val exitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isNoAnimation()) {
            ExitTransition.None
        } else {
        val isContact = isContactOrChatRoute(initialState.destination.route)
        val duration = animDuration(when {
            isContact -> CONTACT_DETAILS_ANIM_DURATION_EXIT
            else -> SETTINGS_ANIM_DURATION_EXIT
        })
        val easing = when {
            isContact -> ContactDetailsSmoothEaseExit
            else -> SettingsSmoothEase
        }
        val easingIn = when {
            isContact -> ContactDetailsSmoothEaseExit
            else -> SettingsSmoothEaseIn
        }

        if (isWindowsPhoneAnimation()) {
            fadeOut(tween(animDuration(SETTINGS_WP_ANIM_DURATION_EXIT), easing = FastOutLinearInEasing))
        } else if (isCardsAnimation()) {
            val cardsPushDur = animDuration(CARDS_PUSH_DURATION)
            slideOutHorizontally(
                targetOffsetX = { full -> -full / 8 },
                animationSpec = tween(cardsPushDur, easing = PetalPopSlideEasing)
            ) + scaleOut(
                animationSpec = tween(cardsPushDur, easing = PetalPopSlideEasing),
                targetScale = 0.95f
            ) + fadeOut(tween(cardsPushDur, easing = PetalPopSlideEasing), targetAlpha = 0.70f)
        } else {
            scaleOut(
                animationSpec = tween(duration, easing = easing),
                targetScale = SETTINGS_SCALE_EXIT_TO,
                transformOrigin = TransformOrigin.Center
            ) + fadeOut(tween(duration, easing = easingIn))
        }
        }
    }

    override val popEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (isNoAnimation()) {
            EnterTransition.None
        } else {
        val isContact = isContactOrChatRoute(targetState.destination.route)
        val duration = animDuration(when {
            isContact -> CONTACT_DETAILS_ANIM_DURATION_ENTER
            else -> SETTINGS_ANIM_DURATION_EXIT
        })
        val easing = when {
            isContact -> ContactDetailsSmoothEase
            else -> SettingsSmoothEase
        }
        val easingOut = when {
            isContact -> ContactDetailsSmoothEase
            else -> SettingsSmoothEaseOut
        }

        val isFromRootSettings = initialState.destination.route?.substringBefore("?")?.substringBefore("/") == "settings_screen"
        if (isFromRootSettings || isRecordingsFromSettings(initialState)) {
            SettingsClickTracker.triggerSettingsCloseBounce()
        }

        if (isWindowsPhoneAnimation()) {
            TurnstileNavigationTracker.recordEnter(isBack = true, targetState.destination.route)
            fadeIn(tween(animDuration(SETTINGS_WP_ANIM_DURATION_ENTER), easing = LinearOutSlowInEasing))
        } else if (isCardsAnimation()) {
            val cardsPopDur = animDuration(CARDS_POP_DURATION)
            slideInHorizontally(
                initialOffsetX = { full -> -full / 8 },
                animationSpec = tween(cardsPopDur, easing = PetalPopSlideEasing)
            ) + scaleIn(
                animationSpec = tween(cardsPopDur, easing = PetalPopSlideEasing),
                initialScale = 0.95f
            ) + fadeIn(tween(cardsPopDur, easing = PetalPopSlideEasing), initialAlpha = 0.70f)
        } else {
            scaleIn(
                animationSpec = tween(duration, easing = easing),
                initialScale = SETTINGS_SCALE_EXIT_TO,
                transformOrigin = TransformOrigin.Center
            ) + fadeIn(
                animationSpec = tween(duration, easing = easingOut),
                initialAlpha = 0.95f
            )
        }
        }
    }

    override val popExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (isNoAnimation()) {
            ExitTransition.None
        } else {
        val isContact = isContactOrChatRoute(initialState.destination.route)
        val isExpanding = isExpandingRoute(initialState)
        val duration = animDuration(when {
            isContact -> CONTACT_DETAILS_ANIM_DURATION_EXIT
            else -> SETTINGS_ANIM_DURATION_EXIT
        })
        val easing = when {
            isContact -> ContactDetailsSmoothEaseExit
            else -> SettingsSmoothEase
        }
        val easingIn = when {
            isContact -> ContactDetailsSmoothEaseExit
            else -> SettingsSmoothEaseIn
        }
        val isRootSettings = initialState.destination.route?.substringBefore("?")?.substringBefore("/") == "settings_screen"
        if (isRootSettings || isRecordingsFromSettings(initialState)) {
            SettingsClickTracker.triggerSettingsCloseBounce()
        }
        val origin = when {
            isRootSettings -> SettingsClickTracker.settingsIconOrigin
            isExpanding || isContact -> SettingsClickTracker.getOriginForRoute(initialState.destination.route)
            else -> TransformOrigin.Center
        }
        val targetScale = when {
            isContact -> 0.04f
            isExpanding -> 0.04f
            else -> 0.92f
        }

        if (isWindowsPhoneAnimation()) {
            slideOutHorizontally(
                animationSpec = tween(animDuration(SETTINGS_WP_ANIM_DURATION_EXIT), easing = FastOutLinearInEasing),
                targetOffsetX = { full -> full / 6 }
            ) + fadeOut(tween(animDuration(SETTINGS_WP_ANIM_DURATION_EXIT), easing = FastOutLinearInEasing))
        } else if (isCardsAnimation()) {
            val cardsPopDur = animDuration(CARDS_POP_DURATION)
            slideOutHorizontally(
                animationSpec = tween(cardsPopDur, easing = PetalPopSlideEasing),
                targetOffsetX = { full -> full }
            ) + scaleOut(
                animationSpec = tween(cardsPopDur, easing = PetalPopSlideEasing),
                targetScale = 0.85f
            ) + fadeOut(
                animationSpec = tween(cardsPopDur, easing = PetalPopSlideEasing),
                targetAlpha = 0.85f
            )
        } else {
            val fadeEasing = if (isContact || isExpanding) SettingsSmoothEase else easingIn
            scaleOut(
                animationSpec = tween(duration, easing = easing),
                targetScale = targetScale,
                transformOrigin = origin
            ) + fadeOut(tween(duration, easing = fadeEasing))
        }
        }
    }
}

/**
 * Modifier that applies a subtle dynamic motion blur during the zoom transition when opening a page,
 * and attaches a NestedScrollConnection to provide scroll haptics across all settings screens.
 * Controlled by user toggles in Settings.
 */
@Composable
fun Modifier.settingsMotionBlur(maxBlurDp: Float = 10f): Modifier {
    val context = androidx.compose.ui.platform.LocalContext.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val motionBlurEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_MOTION_BLUR_ANIMATION, false)
    }
    val scrollHapticsEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SCROLL_HAPTICS, false)
    }
    val cmPerHaptic = remember(settingsVer) {
        prefs.getFloat(PreferenceManager.KEY_SCROLL_CM_PER_HAPTIC, 1.5f)
    }
    val hapticAmplitude = remember(settingsVer) {
        prefs.getInt(PreferenceManager.KEY_SCROLL_HAPTIC_STRENGTH, 60)
    }

    val pxPerCm = with(density) { (160f / 2.54f).dp.toPx() }
    val pxThreshold = (cmPerHaptic * pxPerCm).coerceAtLeast(8f)

    val nestedScrollConnection = remember(scrollHapticsEnabled, pxThreshold, hapticAmplitude) {
        object : androidx.compose.ui.input.nestedscroll.NestedScrollConnection {
            private var hapticBucket = 0f

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
            ): Offset {
                if (scrollHapticsEnabled) {
                    val delta = kotlin.math.abs(consumed.y)
                    if (delta > 0f) {
                        hapticBucket += delta
                        if (hapticBucket >= pxThreshold) {
                            val count = (hapticBucket / pxThreshold).toInt()
                            hapticBucket -= count * pxThreshold
                            com.coolappstore.everdialer.by.svhp.view.components.performScrollHaptic(context, hapticAmplitude)
                        }
                    }
                }
                return Offset.Zero
            }
        }
    }

    var mod: Modifier = this.nestedScroll(nestedScrollConnection)

    if (!isNoAnimation() && motionBlurEnabled) {
        var isSettled by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            isSettled = true
        }
        val blurFactor by animateFloatAsState(
            targetValue = if (isSettled) 0f else 1f,
            animationSpec = tween(durationMillis = animDuration(SETTINGS_ANIM_DURATION_ENTER), easing = SettingsSmoothEase),
            label = "settingsMotionBlur"
        )
        val blurRadius = (blurFactor * maxBlurDp).dp
        if (blurRadius > 0.1.dp) {
            mod = mod.blur(radius = blurRadius, edgeTreatment = BlurredEdgeTreatment.Rectangle)
        }
    }

    if (!isNoAnimation() && isCardsAnimation()) {
        var isSettled by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            isSettled = true
        }
        val cardProgress by animateFloatAsState(
            targetValue = if (isSettled) 0f else 1f,
            animationSpec = tween(durationMillis = animDuration(CARDS_PUSH_DURATION), easing = PetalPopSlideEasing),
            label = "cardsCornerProgress"
        )
        val corner = 32.dp * cardProgress
        val elevation = 16.dp * cardProgress
        if (corner > 0.5.dp) {
            mod = mod.graphicsLayer {
                shape = RoundedCornerShape(corner)
                clip = true
                shadowElevation = elevation.toPx()
            }
        }
    }

    return mod
}

