package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.PhoneCallback
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.view.WindowManager
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.ramcosta.composedestinations.generated.destinations.DialPadScreenDestination
import com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.FakeCallManager
import com.coolappstore.everdialer.by.svhp.controller.util.DialpadToneStyle
import com.coolappstore.everdialer.by.svhp.controller.util.DialpadTonePlayer
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingOutlinedTextField
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.ScrollHapticsEffect
import com.coolappstore.everdialer.by.svhp.controller.util.IndexedSearchText
import com.coolappstore.everdialer.by.svhp.controller.util.PrecomputedT9Index
import com.coolappstore.everdialer.by.svhp.controller.util.convertTextToT9Digits
import com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore
import com.coolappstore.everdialer.by.svhp.controller.util.normalizePhoneCleanWithPlus
import com.coolappstore.everdialer.by.svhp.controller.util.normalizePhoneDigitsOnly
import com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchQuery
import com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText
import com.coolappstore.everdialer.by.svhp.controller.util.precomputeT9Index
import com.coolappstore.everdialer.by.svhp.controller.util.scorePhoneNumberMatch
import com.coolappstore.everdialer.by.svhp.controller.util.scoreT9Match
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.controller.util.normalizeNumberDigits
import com.coolappstore.everdialer.by.svhp.controller.util.getWhatsAppIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getTelegramIcon
import com.coolappstore.everdialer.by.svhp.controller.util.isAnyPackageInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isTelegramInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.WHATSAPP_PACKAGES
import com.coolappstore.everdialer.by.svhp.controller.util.openWhatsAppChat
import com.coolappstore.everdialer.by.svhp.controller.util.openTelegramChat
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startTelegramVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startTelegramVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.controller.util.placeCallHonoringContactSim
import com.coolappstore.everdialer.by.svhp.view.components.AppQuickActionsDialog
import com.coolappstore.everdialer.by.svhp.view.components.AddContactChoiceDialog
import com.coolappstore.everdialer.by.svhp.view.components.SelectExistingContactDialog
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.ramcosta.composedestinations.generated.destinations.ContactEditScreenDestination
import com.coolappstore.everdialer.by.svhp.view.components.CallChatViaOverlay
import com.coolappstore.everdialer.by.svhp.controller.UssdRepository
import com.coolappstore.everdialer.by.svhp.modal.data.RecordingItem
import com.coolappstore.everdialer.by.svhp.view.components.LocalAvatarDisplayConfig
import com.coolappstore.everdialer.by.svhp.view.components.rememberAvatarDisplayConfig
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry
import com.coolappstore.everdialer.by.svhp.view.components.CallLogTile
import com.coolappstore.everdialer.by.svhp.view.components.SimCardNotchShape
import com.coolappstore.everdialer.by.svhp.view.components.SimPickerDialog
import com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot
import com.coolappstore.everdialer.by.svhp.view.components.TopBar
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenu
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenuItem
import com.coolappstore.everdialer.by.svhp.view.components.getSearchFilterState
import com.coolappstore.everdialer.by.svhp.view.components.tiles.SingleTile
import com.coolappstore.everdialer.by.svhp.view.components.tiles.TileGroup
import com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager
import com.coolappstore.everdialer.by.svhp.view.components.SearchHistorySection
import com.coolappstore.everdialer.by.svhp.view.screen.settings.AddMode
import com.coolappstore.everdialer.by.svhp.view.screen.settings.FakeCallAddSheet
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.HiddenContactsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import java.util.Locale
import com.coolappstore.everdialer.by.svhp.liquidglass.drawBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.drawPlainBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.blur
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.lens
import com.coolappstore.everdialer.by.svhp.liquidglass.effects.colorControls
import com.coolappstore.everdialer.by.svhp.liquidglass.highlight.Highlight
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import kotlinx.coroutines.CancellationException
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.rememberLayerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.backdrops.layerBackdrop
import com.coolappstore.everdialer.by.svhp.liquidglass.LocalLiquidGlassBackdrop

/**
 * Keeps the in-progress dialed digits alive across the dialpad bottom sheet being dismissed
 * (e.g. by swiping down on the drag handle) and reopened. The sheet's composable is fully torn
 * down on dismiss, so a plain `remember` loses the typed number; this small in-memory holder
 * survives that as long as the process is alive, matching what users expect from a dialer.
 */
private object DialpadDraftHolder {
    var pendingNumber: String = ""
}

/** Extra (non-contact) result rows shown below matched contacts in the dialpad's search-results
 *  panel, gated by the persisted "Filter" checkboxes (see [SearchFilterButton]). */
private sealed class DialpadExtraResult {
    data class NonContact(val entry: CallLogEntry) : DialpadExtraResult()
    data class Recording(val item: RecordingItem) : DialpadExtraResult()
    data class ContactNote(val note: com.coolappstore.everdialer.by.svhp.controller.util.NoteEntry) : DialpadExtraResult()
    data class RecordingNote(val item: RecordingItem) : DialpadExtraResult()
}

@Composable
private fun DialpadExtraResultTile(
    result: DialpadExtraResult,
    onCallNumber: (String) -> Unit,
    onOpenContactInfo: (String) -> Unit
) {
    // Tapping the row body dials directly only when Settings → Call Settings → "Direct Call on
    // Tap" is on; otherwise it opens Contact Info instead (see onCallNumber passed in by the
    // caller). Tapping the avatar/pfp always opens the contact info page for that number
    // (pre-filled as "Unknown"/add-new since it isn't a saved contact yet) regardless of that
    // setting — matching how saved-contact rows in this same search results list already treat
    // pfp taps (onAvatarClick -> ContactDetailsScreen).
    RivoScrollAnimatedItem {
    when (result) {
        is DialpadExtraResult.NonContact -> SingleTile(
            title = result.entry.name?.ifEmpty { result.entry.number } ?: result.entry.number,
            subtitle = if (result.entry.name.isNullOrEmpty() || result.entry.name == result.entry.number) null else result.entry.number,
            icon = Icons.Default.Person,
            phoneNumber = result.entry.number,
            onAvatarClick = { onOpenContactInfo(result.entry.number) },
            onClick = { onCallNumber(result.entry.number) }
        )
        is DialpadExtraResult.Recording -> SingleTile(
            title = result.item.contactName?.ifBlank { result.item.phoneNumber } ?: result.item.phoneNumber,
            subtitle = result.item.phoneNumber,
            icon = Icons.Default.Mic,
            phoneNumber = result.item.phoneNumber,
            onAvatarClick = { if (result.item.phoneNumber.isNotBlank()) onOpenContactInfo(result.item.phoneNumber) },
            onClick = { if (result.item.phoneNumber.isNotBlank()) onCallNumber(result.item.phoneNumber) }
        )
        is DialpadExtraResult.ContactNote -> SingleTile(
            title = result.note.contactName.ifBlank { result.note.phoneNumber.ifBlank { "Unknown" } },
            subtitle = result.note.content,
            icon = Icons.Default.StickyNote2,
            phoneNumber = result.note.phoneNumber,
            onAvatarClick = { if (result.note.phoneNumber.isNotBlank()) onOpenContactInfo(result.note.phoneNumber) },
            onClick = { if (result.note.phoneNumber.isNotBlank()) onCallNumber(result.note.phoneNumber) }
        )
        is DialpadExtraResult.RecordingNote -> SingleTile(
            title = result.item.contactName?.ifBlank { result.item.phoneNumber } ?: result.item.phoneNumber,
            subtitle = result.item.noteText,
            icon = Icons.Default.Mic,
            phoneNumber = result.item.phoneNumber,
            onAvatarClick = { if (result.item.phoneNumber.isNotBlank()) onOpenContactInfo(result.item.phoneNumber) },
            onClick = { if (result.item.phoneNumber.isNotBlank()) onCallNumber(result.item.phoneNumber) }
        )
    }
    }
}

@Composable
private fun DialpadRecentCallLogsList(
    recentLogs: List<CallLogEntry>,
    showSimButtons: Boolean,
    directCallOnTap: Boolean,
    context: Context,
    prefs: PreferenceManager,
    replaceNumber: (String) -> Unit,
    clearSearch: () -> Unit,
    navigateToContact: (String?, String?) -> Unit,
    onShowSimPickerForNumber: (String) -> Unit,
    navigator: DestinationsNavigator? = null
) {
    recentLogs.forEachIndexed { index, log ->
        RivoScrollAnimatedItem {
        Column(modifier = Modifier.fillMaxWidth()) {
        CallLogTile(
            log = log,
            navigator = navigator,
            onTileClick = { clickedLog ->
                if (showSimButtons && clickedLog.number.isNotEmpty()) {
                    replaceNumber(clickedLog.number)
                    clearSearch()
                } else if (directCallOnTap) {
                    val recentSlot = if (clickedLog.simSlot in 0..1) clickedLog.simSlot else null
                    placeCallHonoringContactSim(context, prefs, clickedLog.contactId ?: clickedLog.number, clickedLog.number, recentSlot) {
                        onShowSimPickerForNumber(clickedLog.number)
                    }
                } else {
                    navigateToContact(clickedLog.contactId, clickedLog.number)
                }
            },
            onButtonClick = { clickedLog ->
                val recentSlot = if (clickedLog.simSlot in 0..1) clickedLog.simSlot else null
                placeCallHonoringContactSim(context, prefs, clickedLog.contactId ?: clickedLog.number, clickedLog.number, recentSlot) {
                    onShowSimPickerForNumber(clickedLog.number)
                }
            },
            onAvatarClick = { clickedLog ->
                navigateToContact(clickedLog.contactId, clickedLog.number)
            }
        )
        if (index < recentLogs.size - 1) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )
        }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Destination<RootGraph>
@Composable
fun DialPadScreen(
    navController: NavController,
    navigator: DestinationsNavigator,
    initialNumber: String? = null
) {
    val sheetScope = rememberCoroutineScope()

    // See DialPadContent's `closing` param doc — flipping this clears focus and hides IME
    // cleanly before the slide-down starts.
    var dialpadClosing by remember { mutableStateOf(false) }

    // Lock the window so the keyboard never pushes the dialpad up.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (view.context as? android.app.Activity)?.window
        val prevMode = window?.attributes?.softInputMode ?: 0
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        onDispose {
            window?.setSoftInputMode(prevMode)
            com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState.hideForDialpad = false
        }
    }

    SideEffect {
        if (!dialpadClosing) {
            com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState.hideForDialpad = true
        }
    }

    val currentNavEntry by navController.currentBackStackEntryAsState()
    val isDialpadTop = currentNavEntry?.destination?.route?.contains(DialPadScreenDestination.baseRoute, ignoreCase = true) == true

    var hasEnteredOnce by rememberSaveable { mutableStateOf(false) }
    val closeProgress = remember { Animatable(0f) }
    val openAlpha = remember { Animatable(if (hasEnteredOnce) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!hasEnteredOnce) {
            hasEnteredOnce = true
            openAlpha.animateTo(1f, tween(durationMillis = com.coolappstore.everdialer.by.svhp.view.theme.animDuration(400), easing = FastOutSlowInEasing))
        } else {
            openAlpha.snapTo(1f)
        }
    }
    LaunchedEffect(dialpadClosing) {
        if (dialpadClosing && closeProgress.value < 1f && !closeProgress.isRunning) {
            closeProgress.animateTo(1f, tween(durationMillis = com.coolappstore.everdialer.by.svhp.view.theme.animDuration(280), easing = FastOutLinearInEasing))
        }
    }
    val slowSlideSpec = tween<Float>(durationMillis = com.coolappstore.everdialer.by.svhp.view.theme.animDuration(650), easing = FastOutSlowInEasing)
    val dialpadConfiguration = LocalConfiguration.current
    val slideDistance = dialpadConfiguration.screenHeightDp.dp + 150.dp

    fun finishDismiss() {
        if (navController.currentDestination?.route?.contains("dial_pad_screen") == true) {
            navigator.navigateUp()
        }
    }

    fun closeWithSlowAnimation() {
        if (dialpadClosing) return
        dialpadClosing = true
        com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState.hideForDialpad = false
        sheetScope.launch {
            closeProgress.animateTo(1f, slowSlideSpec)
        }.invokeOnCompletion {
            finishDismiss()
        }
    }

    // Hosted directly inside NavHost (not in a separate Dialog/ModalBottomSheet window) so
    // navigating to Contact Info keeps the dialpad open underneath and uses the app-wide
    // opening and closing destination animations.
    Box(modifier = Modifier.fillMaxSize()) {
        val prefs = koinInject<PreferenceManager>()
        val settingsState by prefs.settingsChanged.collectAsState()
        val bgType = remember(settingsState) { prefs.getString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none") ?: "none" }
        val bgPath = remember(settingsState) { prefs.getString(PreferenceManager.KEY_DIALPAD_BG_PATH, "") ?: "" }
        val bgFile = remember(bgPath) { if (bgPath.isNotEmpty()) java.io.File(bgPath) else null }
        val hasCustomBg = (bgType == "wallpaper") || ((bgType == "picture" || bgType == "video") && bgFile != null && bgFile.exists())
        val bgZoom = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_ZOOM, 1f) }
        val bgPanX = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_PAN_X, 0f) }
        val bgPanY = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_PAN_Y, 0f) }
        val bgDim = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_DIM, 0f) }
        val bgBlur = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_BLUR, 0f) }
        val bgVideoSpeed = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_VIDEO_SPEED, 1.0f) }

        val bgLuminance = remember(settingsState, bgType, bgPath, bgDim) {
            if (bgType == "wallpaper") {
                com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager.getWallpaperLuminance(view.context, bgDim)
            } else if (hasCustomBg && bgFile != null && bgFile.exists()) {
                com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager.getOrCalculateDialpadLuminance(prefs, bgFile, bgType == "video", bgDim)
            } else 0.2f
        }
        val isBrightBg = hasCustomBg && bgLuminance > 0.48f

        val isWallpaper = bgType == "wallpaper"
        DisposableEffect(isWallpaper) {
            val activityWindow = (view.context as? android.app.Activity)?.window
            if (isWallpaper && activityWindow != null) {
                com.coolappstore.everdialer.by.svhp.controller.util.WallpaperWindowManager.setWallpaperActive(
                    activityWindow,
                    "DialpadActivity",
                    true
                )
            }
            onDispose {
                if (activityWindow != null) {
                    com.coolappstore.everdialer.by.svhp.controller.util.WallpaperWindowManager.setWallpaperActive(
                        activityWindow,
                        "DialpadActivity",
                        false
                    )
                }
            }
        }

        val wallpaperDisplayAlpha = (openAlpha.value * (1f - closeProgress.value)).coerceIn(0f, 1f)
        val screenAppRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)

        com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity(prefs = prefs) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = slideDistance * closeProgress.value),
                shape = RoundedCornerShape(topStart = screenAppRoundness.dp, topEnd = screenAppRoundness.dp),
                color = if (hasCustomBg) Color.Transparent else MaterialTheme.colorScheme.surface,
                tonalElevation = if (hasCustomBg) 0.dp else 4.dp
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (hasCustomBg) {
                        if (bgType == "wallpaper") {
                            // Smoothly animate the live wallpaper reveal / dismiss so there is no abrupt popping
                            if (wallpaperDisplayAlpha < 1f) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = (1f - wallpaperDisplayAlpha).coerceIn(0f, 1f)))
                                )
                            }
                            if (bgDim > 0f) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(Color.Black.copy(alpha = bgDim * wallpaperDisplayAlpha))
                                )
                            }
                        } else if (bgFile != null) {
                            com.coolappstore.everdialer.by.svhp.view.components.DialpadBackgroundLayer(
                                bgType = bgType,
                                bgFile = bgFile,
                                bgZoom = bgZoom,
                                bgPanX = bgPanX,
                                bgPanY = bgPanY,
                                bgDim = bgDim,
                                bgBlur = bgBlur,
                                bgVideoSpeed = bgVideoSpeed,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                    }

                val predictiveBackEnabled = remember(settingsState) {
                    prefs.getBoolean(PreferenceManager.KEY_PREDICTIVE_BACK_GESTURE, true)
                }
                if (predictiveBackEnabled) {
                    PredictiveBackHandler(enabled = !dialpadClosing && isDialpadTop) { progressFlow ->
                        var isCommitted = false
                        try {
                            progressFlow.collect { backEvent ->
                                closeProgress.snapTo(backEvent.progress * 0.45f)
                            }
                            isCommitted = true
                        } catch (e: CancellationException) {
                            if (!isCommitted) {
                                dialpadClosing = false
                                closeProgress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                            }
                        }
                        if (isCommitted) {
                            closeWithSlowAnimation()
                        }
                    }
                } else {
                    BackHandler(enabled = !dialpadClosing && isDialpadTop) { closeWithSlowAnimation() }
                }
                val density = LocalDensity.current
                val slideDistancePx = with(density) { slideDistance.toPx() }
                val keyboardController = LocalSoftwareKeyboardController.current
                val focusManager = LocalFocusManager.current
                val haptic = LocalHapticFeedback.current

                var isDraggingHandle by remember { mutableStateOf(false) }
                val handleWidth by animateDpAsState(
                    targetValue = if (isDraggingHandle) 52.dp else 36.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "handleWidth"
                )
                val handleHeight by animateDpAsState(
                    targetValue = if (isDraggingHandle) 5.dp else 4.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "handleHeight"
                )
                val handleColor by animateColorAsState(
                    targetValue = if (isDraggingHandle) MaterialTheme.colorScheme.primary
                    else if (hasCustomBg) (if (isBrightBg) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.6f))
                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "handleColor"
                )

                val handleDraggableState = rememberDraggableState { delta ->
                    val currentOffset = closeProgress.value * slideDistancePx
                    val newOffset = (currentOffset + delta).coerceAtLeast(0f)
                    val newProgress = (newOffset / slideDistancePx).coerceIn(0f, 1f)
                    sheetScope.launch {
                        closeProgress.snapTo(newProgress)
                    }
                }

                Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .draggable(
                                state = handleDraggableState,
                                orientation = Orientation.Vertical,
                                onDragStarted = {
                                    isDraggingHandle = true
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                onDragStopped = { velocity ->
                                    isDraggingHandle = false
                                    val progress = closeProgress.value
                                    val offsetPx = progress * slideDistancePx
                                    val dismissThresholdPx = with(density) { 90.dp.toPx() }
                                    val shouldDismiss = progress > 0.15f || offsetPx > dismissThresholdPx || velocity > 1000f

                                    sheetScope.launch {
                                        if (shouldDismiss) {
                                            dialpadClosing = true
                                            com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState.hideForDialpad = false
                                            val duration = ((1f - progress) * 360).toInt().coerceIn(160, 380)
                                            closeProgress.animateTo(
                                                targetValue = 1f,
                                                animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
                                            )
                                            finishDismiss()
                                        } else {
                                            dialpadClosing = false
                                            closeProgress.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    stiffness = Spring.StiffnessMediumLow,
                                                    dampingRatio = Spring.DampingRatioLowBouncy
                                                )
                                            )
                                        }
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape((screenAppRoundness * (3f / 28f)).dp),
                            color = handleColor,
                            modifier = Modifier.size(width = handleWidth, height = handleHeight)
                        ) {}
                    }
                    DialPadContent(
                        initialNumber = initialNumber,
                        navigator = navigator,
                        onDismiss = { closeWithSlowAnimation() },
                        closing = dialpadClosing,
                        onNavigateToContact = { contactId, phoneNumber ->
                            navigator.navigate(ContactDetailsScreenDestination(contactId = contactId, phoneNumber = phoneNumber))
                        }
                    )
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialPadContent(
    initialNumber: String? = null,
    navigator: DestinationsNavigator? = null,
    onDismiss: (() -> Unit)? = null,
    showHeader: Boolean = false,
    /** Optional override for opening Contact Info (e.g. to play a bottom-sheet hide animation
     *  first when this content is hosted inside [DialPadScreen]'s ModalBottomSheet). Falls back
     *  to a plain [navigator] navigation when this content isn't sheet-hosted. */
    onNavigateToContact: ((contactId: String?, phoneNumber: String?) -> Unit)? = null,
    /** Flips to true right when the hosting sheet (DialPadScreen / Recents' inline quick-dial
     *  sheet) starts closing, for any dismiss path — X button, swipe, scrim tap, or back. Must be
     *  read here rather than have the caller clear focus itself: when this content is hosted
     *  inside a ModalBottomSheet, the sheet renders in its own Dialog window with its own
     *  LocalFocusManager/LocalSoftwareKeyboardController, separate from the one in the composable
     *  that hosts the ModalBottomSheet call — clearing focus/hiding the keyboard from out there
     *  silently misses the search field's real owner, which is what caused the keyboard to
     *  glitch/flash back open only sometimes (whenever that mismatch happened to matter). */
    closing: Boolean = false
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    // See the `closing` param doc above — this is the correctly-scoped focus manager/keyboard
    // controller for whichever window this content actually lives in.
    LaunchedEffect(closing) {
        if (closing) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            // Compose's keyboardController.hide() goes through the IME's WindowInsetsController
            // too, but some OEM keyboards/Android builds don't reliably honor it. Going straight
            // through WindowInsetsControllerCompat on the real Android View is the lower-level,
            // more forceful equivalent and catches the cases the Compose call alone misses.
            ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
        }
    }
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val prefs = koinInject<PreferenceManager>()
    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val settingsState by prefs.settingsChanged.collectAsState()
    val bgType = remember(settingsState) { prefs.getString(PreferenceManager.KEY_DIALPAD_BG_TYPE, "none") ?: "none" }
    val bgPath = remember(settingsState) { prefs.getString(PreferenceManager.KEY_DIALPAD_BG_PATH, "") ?: "" }
    val bgFile = remember(bgPath) { if (bgPath.isNotEmpty()) java.io.File(bgPath) else null }
    val hasCustomBg = (bgType == "wallpaper") || ((bgType == "picture" || bgType == "video") && bgFile != null && bgFile.exists())
    val bgDim = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_DIALPAD_BG_DIM, 0f) }
    val bgLuminance = remember(settingsState, bgType, bgPath, bgDim) {
        if (bgType == "wallpaper") {
            com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager.getWallpaperLuminance(view.context, bgDim)
        } else if (hasCustomBg && bgFile != null && bgFile.exists()) {
            com.coolappstore.everdialer.by.svhp.controller.util.BackgroundMediaManager.getOrCalculateDialpadLuminance(prefs, bgFile, bgType == "video", bgDim)
        } else 0.2f
    }
    val isBrightBg = hasCustomBg && bgLuminance > 0.48f
    // Settings → App Settings → Call Settings → "Direct Call on Tap". When off, tapping a
    // search-result row (saved contact or non-contact) should open Contact Info instead of
    // placing a call directly — same behaviour Recents/Favorites already apply.
    val directCallOnTap = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_DIRECT_CALL_ON_TAP, true) }
    // Settings → App Settings → Appearance → "Dialpad Memory". When on (default), the typed
    // number survives the Dialpad being closed or a call being placed. When off, the Dialpad is
    // wiped clean in both of those cases.
    val dialpadMemoryEnabled = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_DIALPAD_MEMORY, true) }

    val allContacts by contactsVM.allContacts.collectAsState()
    fun navigateToContact(contactId: String? = null, phoneNumber: String? = null) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
        if (onNavigateToContact != null) onNavigateToContact(contactId, phoneNumber)
        else navigator?.navigate(ContactDetailsScreenDestination(contactId = contactId, phoneNumber = phoneNumber))
    }
    var number by rememberSaveable(initialNumber) {
        mutableStateOf(initialNumber ?: if (dialpadMemoryEnabled) DialpadDraftHolder.pendingNumber else "")
    }
    var showAddContactChoiceDialog by remember { mutableStateOf(false) }
    var showSelectExistingContactDialog by remember { mutableStateOf(false) }
    var speedDialKeyForDialog by remember { mutableStateOf<String?>(null) }
    var showNoSpeedDialDialog by remember { mutableStateOf(false) }
    var showSpeedDialAssignDialog by remember { mutableStateOf(false) }
    var pendingSpeedDialContactForNumberChoice by remember { mutableStateOf<Contact?>(null) }
    // Where new digits get inserted / backspace deletes from. Defaults to the end of the number
    // (normal typing behaviour), but the user can tap anywhere in the number to move it, so they
    // can fill in a missing digit in the middle without having to delete and retype everything.
    var cursorPosition by rememberSaveable(initialNumber) { mutableIntStateOf(number.length) }

    // Route every edit through these so the cursor position stays correct and consistent no
    // matter where the edit originates from (dialpad keys, backspace, paste, clipboard banner,
    // clearing on secret-code detection, etc.)
    fun insertAtCursor(text: String) {
        val at = cursorPosition.coerceIn(0, number.length)
        number = number.substring(0, at) + text + number.substring(at)
        cursorPosition = at + text.length
    }
    fun backspaceAtCursor() {
        val at = cursorPosition.coerceIn(0, number.length)
        if (at > 0) {
            number = number.removeRange(at - 1, at)
            cursorPosition = at - 1
        }
    }
    fun replaceNumber(text: String) {
        number = text
        cursorPosition = text.length
    }
    // Keep the draft holder in sync so dismissing the sheet (including swipe-down-to-dismiss)
    // and reopening it restores whatever digits were typed, instead of clearing them — but only
    // when Dialpad Memory is on. When it's off, never let anything typed reach the holder, so a
    // stale number can't leak back in the next time the Dialpad opens.
    LaunchedEffect(number, dialpadMemoryEnabled) {
        DialpadDraftHolder.pendingNumber = if (dialpadMemoryEnabled) number else ""
    }
    // Dialpad Memory off: wipe the typed number the moment the hosting sheet starts closing
    // (X button, swipe, scrim tap, or back), for any dismiss path.
    LaunchedEffect(closing, dialpadMemoryEnabled) {
        if (closing && !dialpadMemoryEnabled) {
            replaceNumber("")
        }
    }
    // Dialpad Memory off: wipe the typed number once a call has actually been dispatched, so
    // reopening the Dialpad (without the sheet ever fully closing, e.g. from Recents) also
    // starts blank.
    fun forgetNumberIfMemoryDisabled() {
        if (!dialpadMemoryEnabled) replaceNumber("")
    }

    // Collect USSD / MMI responses from CallService and show inline dialog
    val ussdResult by UssdRepository.response.collectAsState()
    DisposableEffect(Unit) { onDispose { UssdRepository.clear() } }

    ussdResult?.let { (request, response) ->
        AlertDialog(
            onDismissRequest = { UssdRepository.clear() },
            title = {
                Text(
                    request,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                )
            },
            text = { Text(response, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { UssdRepository.clear() }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("OK"))
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape((appRoundness * (24f / 28f)).dp)
        )
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val soundPool = remember { buildDtmfSoundPool(context) }

    // Filter state for the search bar's Filter button (Contacts / Non contacts / Contact
    // notes / Recording notes), persisted so it's remembered across app restarts.
    val settingsVerForFilter by prefs.settingsChanged.collectAsState()
    val dialpadSearchHistory = remember(settingsVerForFilter) {
        SearchHistoryManager.getHistory(prefs, SearchHistoryManager.Type.DIALPAD)
    }
    fun saveDialpadSearchQuery(q: String = searchQuery) {
        if (q.isNotBlank()) {
            SearchHistoryManager.addHistory(prefs, SearchHistoryManager.Type.DIALPAD, q)
        }
    }
    val searchFilterState = remember(settingsVerForFilter) { prefs.getSearchFilterState() }
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVerForFilter, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isBackgroundTarget = remember(settingsVerForFilter) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_BACKGROUND }
    val isSaturatedBackground = isSaturatedActive && isBackgroundTarget

    val dialpadSearchBarBg = if (isSaturatedBackground) {
        if (isDark) Color.Black else Color.White
    } else {
        Color.Transparent
    }
    val dialpadSearchBarFg = if (isSaturatedBackground) {
        if (isDark) Color.White else Color(0xFF111827)
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val dialpadSearchBarPlaceholder = if (isSaturatedBackground) {
        (if (isDark) Color.White else Color(0xFF111827)).copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val dialpadSearchBarBorder = if (isSaturatedBackground) {
        (if (isDark) Color.White else Color.Black).copy(alpha = 0.15f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }
    val callLogVM: CallLogViewModel = koinActivityViewModel()
    val callLogsForSearch by callLogVM.allCallLogs.collectAsState()

    // Extra (non-contact) results shown below matched contacts while searching — numbers from
    // the call log that aren't saved contacts, plus contact/recording notes whose content
    // matches. The "Non contacts" section reacts to *either* a typed text query (searchQuery)
    // *or* digits typed on the dialpad itself (number) so unsaved numbers from call history show
    // up while dialing a number too, not just while using the text search field. The name/note
    // based sections (contact notes, recordings, recording notes) stay text-query-only since
    // there's nothing meaningful to match against a bare typed number for those.
    val isScrollAnimEnabled = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, true) }
    val hiddenIdsRawForSearch = remember(settingsState) {
        prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: ""
    }
    data class DialpadIndexedPhone(val digitsOnly: String, val cleanWithPlus: String)
    data class DialpadIndexedContact(
        val contact: Contact,
        val nameIndex: IndexedSearchText,
        val t9Index: PrecomputedT9Index,
        val phones: List<DialpadIndexedPhone>
    )
    val dialpadContactIndex = remember(allContacts, hiddenIdsRawForSearch, settingsState) {
        val hiddenIds = if (hiddenIdsRawForSearch.isBlank()) emptySet()
        else hiddenIdsRawForSearch.split(",").filter { it.isNotBlank() }.toSet()
        val inStranger = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)
        val baseVisible = allContacts.filter { c ->
            (hiddenIds.isEmpty() || c.id !in hiddenIds) &&
                (!inStranger || com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isContactVisible(prefs, c))
        }
        val visibleContacts = if (inStranger) {
            baseVisible + com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeContacts(prefs)
                .filter { com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isContactVisible(prefs, it) }
        } else {
            baseVisible
        }
        visibleContacts.map { c ->
            DialpadIndexedContact(
                contact = c,
                nameIndex = precomputeSearchText(c.name),
                t9Index = precomputeT9Index(c.name),
                phones = c.phoneNumbers.map { num ->
                    DialpadIndexedPhone(
                        digitsOnly = normalizePhoneDigitsOnly(num),
                        cleanWithPlus = normalizePhoneCleanWithPlus(num)
                    )
                }
            )
        }
    }

    val extraSearchResults: List<DialpadExtraResult> = remember(searchQuery, number, callLogsForSearch, searchFilterState) {
        val q = searchQuery.trim()
        val numberQuery = number.trim()
        val effectiveQuery = q.ifEmpty { numberQuery }
        if (effectiveQuery.isEmpty() || !searchFilterState.nonContacts) emptyList()
        else {
            val indexedQuery = precomputeSearchQuery(effectiveQuery)
            if (indexedQuery.norm.isEmpty()) emptyList()
            else {
                val seen = LinkedHashMap<String, CallLogEntry>()
                callLogsForSearch.asSequence()
                    .filter { it.contactId.isNullOrBlank() }
                    .forEach { entry ->
                        val key = normalizeNumberDigits(entry.number).filter { it.isDigit() }.takeLast(9)
                            .ifBlank { entry.number }
                        seen.putIfAbsent(key, entry)
                    }
                seen.values.mapNotNull { entry ->
                    val phoneScore = scorePhoneNumberMatch(
                        phoneDigitsOnly = normalizePhoneDigitsOnly(entry.number),
                        phoneCleanWithPlus = normalizePhoneCleanWithPlus(entry.number),
                        query = indexedQuery
                    )
                    val nameScore = if (q.isNotEmpty() && entry.isCallerIdName && !entry.name.isNullOrBlank()) {
                        fuzzySearchScore(precomputeSearchText(entry.name), indexedQuery)
                    } else null
                    val score = maxOf(phoneScore ?: -1, nameScore ?: -1)
                    if (score >= 0) entry to score else null
                }.sortedByDescending { it.second }
                    .map { DialpadExtraResult.NonContact(it.first) }
            }
        }
    }


    val t9Enabled = prefs.getBoolean(PreferenceManager.KEY_T9_DIALING, true)
    var showSimPicker by remember { mutableStateOf(false) }
    var pendingSearchCallNumber by remember { mutableStateOf<String?>(null) }

    // "Fake Call" entry in the long-press context menu (toggled from the Fake Call screen)
    val fakeCallInContextMenu = remember(settingsState) {
        prefs.getBoolean(PreferenceManager.KEY_FAKE_CALL_IN_CONTEXT_MENU, false)
    }
    var showFakeCallSheet by remember { mutableStateOf(false) }

    // Helper: place a call respecting the contact's own "Choose Sim" preference (falling back to
    // the app-wide default SIM setting), same resolution as Contact Info → Choose Sim. contactKey
    // defaults to a saved contact matching [num], or the raw number itself when there's no match.
    fun placeCallWithSimPreference(num: String, contactKey: String = allContacts.firstOrNull { c -> c.phoneNumbers.any { numbersLikelyMatch(it, num) } }?.id ?: num) {
        var placed = true
        placeCallHonoringContactSim(context, prefs, contactKey, num) {
            placed = false
            pendingSearchCallNumber = num
            showSimPicker = true
        }
        if (placed) forgetNumberIfMemoryDisabled()
    }

    val showSimButtonsSetting = remember(settingsState) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_SIM_BUTTONS_IN_DIALPAD, false)
    }
    val hasTwoSims = remember(settingsState) {
        prefs.getActiveSimCount() >= 2 || run {
            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            try { (tm?.callCapablePhoneAccounts?.size ?: 0) >= 2 } catch (_: Throwable) { false }
        }
    }
    val showSimButtons = showSimButtonsSetting && hasTwoSims
    val sim1Color = remember(settingsState) { Color(prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR)) }
    val sim2Color = remember(settingsState) { Color(prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR)) }

    val clipText = ""
    var showClipboardBanner by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    // "Call/Chat Via" app picker (WhatsApp/Telegram), shown from the call button's long-press
    // and the long-press overflow menu — see CallChatViaOverlay for what happens after a pick.
    var showAppPicker by remember { mutableStateOf(false) }
    var searchFieldFocused by remember { mutableStateOf(false) }

    // When search field is focused, intercept back press to dismiss keyboard and restore dialpad
    BackHandler(enabled = searchFieldFocused) {
        focusManager.clearFocus()
        searchQuery = ""
    }
    var openDialpadDefault by remember {
        mutableStateOf(prefs.getBoolean(PreferenceManager.KEY_OPEN_DIALPAD_DEFAULT, true))
    }

    // Search results from search bar or dialpad input — all matches returned, ranked by relevance
    val searchResults by remember(searchQuery, number, dialpadContactIndex, t9Enabled, searchFilterState) {
        derivedStateOf {
            val q = searchQuery.trim()
            val n = number.trim()
            if (!searchFilterState.contacts) emptyList()
            else when {
                q.isNotEmpty() -> {
                    val indexedQuery = precomputeSearchQuery(q)
                    if (indexedQuery.norm.isEmpty()) emptyList()
                    else dialpadContactIndex.mapNotNull { entry ->
                        val nameScore = fuzzySearchScore(entry.nameIndex, indexedQuery)
                        var bestPhoneScore: Int? = null
                        if (indexedQuery.isPhoneLike) {
                            for (p in entry.phones) {
                                val ps = scorePhoneNumberMatch(p.digitsOnly, p.cleanWithPlus, indexedQuery)
                                if (ps != null && (bestPhoneScore == null || ps > bestPhoneScore)) {
                                    bestPhoneScore = ps
                                }
                            }
                        }
                        val score = maxOf(nameScore ?: -1, bestPhoneScore ?: -1)
                        if (score >= 0) entry to score else null
                    }.sortedWith(
                        compareByDescending<Pair<DialpadIndexedContact, Int>> { it.second }
                            .thenBy { it.first.nameIndex.norm }
                    ).map { it.first.contact }
                }
                n.isNotEmpty() -> {
                    val indexedNumberQuery = precomputeSearchQuery(n)
                    val t9DigitsOnly = n.filter { it in '0'..'9' }
                    val canUseT9 = t9Enabled && t9DigitsOnly.isNotEmpty() && t9DigitsOnly.length == n.length
                    dialpadContactIndex.mapNotNull { entry ->
                        var bestPhoneScore: Int? = null
                        if (indexedNumberQuery.isPhoneLike) {
                            for (p in entry.phones) {
                                val ps = scorePhoneNumberMatch(p.digitsOnly, p.cleanWithPlus, indexedNumberQuery)
                                if (ps != null && (bestPhoneScore == null || ps > bestPhoneScore)) {
                                    bestPhoneScore = ps
                                }
                            }
                        }
                        val t9Score = if (canUseT9) scoreT9Match(entry.t9Index, t9DigitsOnly) else null
                        val score = maxOf(bestPhoneScore ?: -1, t9Score ?: -1)
                        if (score >= 0) entry to score else null
                    }.sortedWith(
                        compareByDescending<Pair<DialpadIndexedContact, Int>> { it.second }
                            .thenBy { it.first.nameIndex.norm }
                    ).map { it.first.contact }
                }
                else -> emptyList()
            }
        }
    }

    val showCallLogsInDialpadSearchList = remember(settingsState) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_CALL_LOGS_IN_DIALPAD_SEARCH_LIST, true)
    }
    val groupCallsByLatest = remember(settingsState) {
        prefs.getBoolean(PreferenceManager.KEY_GROUP_CALLS_BY_LATEST, false)
    }
    val isSearching = searchQuery.trim().isNotEmpty() || number.isNotEmpty()
    val recentCallLogs by remember(callLogsForSearch, settingsState, groupCallsByLatest) {
        derivedStateOf {
            val hiddenIdsRaw = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: ""
            val hiddenIds = if (hiddenIdsRaw.isBlank()) emptySet() else hiddenIdsRaw.split(",").filter { it.isNotBlank() }.toSet()
            val base = if (hiddenIds.isEmpty()) callLogsForSearch else callLogsForSearch.filter { it.contactId == null || it.contactId !in hiddenIds }
            if (groupCallsByLatest) {
                val seen = LinkedHashMap<String, CallLogEntry>()
                base.forEach { entry ->
                    val key = entry.contactId?.takeIf { it.isNotBlank() } ?: normalizeNumberDigits(entry.number).ifBlank { entry.number }
                    if (!seen.containsKey(key)) {
                        seen[key] = entry
                    }
                }
                seen.values.take(10)
            } else {
                base.take(10)
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (number.isNotEmpty()) 1f else 0.95f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "numberScale"
    )

    val callPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.CALL_PHONE] == true) {
            val numToCall = pendingSearchCallNumber ?: number
            pendingSearchCallNumber = null
            val hasPhoneState = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
            if (hasPhoneState) {
                placeCallWithSimPreference(numToCall)
            } else {
                makeCall(context, numToCall)
                forgetNumberIfMemoryDisabled()
            }
        } else {
            pendingSearchCallNumber = null
        }
    }

    // Auto-process Android hidden/secret codes and MMI codes as the user types
    fun processSecretCodeIfNeeded(input: String): Boolean {
        val code = input.trim()
        if (code.length < 3) return false

        // ── Pattern 0: *#06# (IMEI) / *#07# (SAR info)  ─────────────────────────────
        // These look like MMI/USSD codes (they even used to be handled that way in this
        // app), but they are NOT network requests at all — dialing them out via
        // TelecomManager.placeCall() sends them to the SIM/carrier as if they were a real
        // number, which is exactly what was causing the SIM-picker prompt / failed "call"
        // instead of the expected system info screen. Stock dialers intercept these two
        // locally, before ever touching Telecom, and this app now does the same.
        //
        // Note: reading the real IMEI via TelephonyManager.getImei() requires
        // READ_PRIVILEGED_PHONE_STATE on Android 10+, which only privileged system apps
        // can hold — being the default dialer does not grant it. So instead of showing a
        // (permission-blocked) in-app dialog, we open Android's own "About phone → IMEI
        // information" settings screen, which is what actually has that privilege and is
        // guaranteed to exist on every device.
        if (code == "*#06#") {
            try {
                context.startActivity(
                    Intent(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {}
            return true
        }
        if (code == "*#07#") {
            UssdRepository.openSarInfo(context)
            return true
        }

        // ── Pattern 1: *#*#DIGITS#*#*  (Android secret activity codes, e.g. testing menu) ──
        // These end with #*#* so a plain endsWith("#") check misses them entirely
        val secretMatch = Regex("^\\*#\\*#(\\d+)#\\*#\\*$").find(code)
        if (secretMatch != null) {
            val digits = secretMatch.groupValues[1]
            // Fire every known delivery mechanism unconditionally rather than only
            // falling back to the classic broadcasts when sendDialerSpecialCode() throws.
            // sendDialerSpecialCode() is a fire-and-forget AIDL call — it reports no
            // success/failure back to us, so "didn't throw" is not proof the code was
            // actually delivered anywhere. Different codes are ultimately owned by
            // different apps (Settings' Testing menu for 4636, Calendar Storage for 225,
            // Play Services for 426, an OEM diagnostics app for the hardware-test codes,
            // etc.) and some only listen on one of these two channels, so sending both
            // maximizes the chance whichever app owns this particular code receives it.
            try {
                val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? android.telephony.TelephonyManager
                telephonyManager?.sendDialerSpecialCode(digits)
            } catch (_: Exception) {}
            val uri = android.net.Uri.parse("android_secret_code://$digits")
            try {
                context.sendBroadcast(
                    Intent("android.provider.Telephony.SECRET_CODE", uri).apply {
                        addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
                    }
                )
            } catch (_: Exception) {}
            try {
                context.sendBroadcast(
                    Intent("android.telephony.action.SECRET_CODE", uri).apply {
                        addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
                    }
                )
            } catch (_: Exception) {}
            return true
        }

        // ── Pattern 2: USSD / MMI codes  ──────────────────────────────────────────
        // *124#  *123#  *199#  ##002#  *21*N#  *#21#  *#62#
        // (*#06# and *#07# are intercepted above and never reach this branch.)
        val decoded = try { android.net.Uri.decode(code) } catch (_: Exception) { code }
        if (!((decoded.startsWith("*") || decoded.startsWith("#")) &&
              decoded.endsWith("#"))) return false

        // Dial USSD/MMI codes exactly like a normal call via TelecomManager.placeCall()
        // (same approach RivoPhoneApp uses). The carrier's telephony stack recognises the
        // MMI/USSD prefix itself and drives the whole USSD session — including any
        // interactive multi-step menu — through Android's own native USSD dialog, and
        // placing a real call also lets CallService's connection-event listener (see
        // isUssdNumber() below) pick up and surface the response inline when the
        // carrier/OEM supplies one. This is far more reliable than
        // TelephonyManager.sendUssdRequest(), which only supports a single
        // non-interactive request/response and fails outright on many devices, carriers,
        // and dual-SIM setups.
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            placeCallWithSimPreference(decoded)
        } else {
            pendingSearchCallNumber = decoded
            callPermissionLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE))
        }
        return true
    }


    var pendingAuthUssdCode by remember { mutableStateOf<String?>(null) }
    var pendingStrangerExitAuth by remember { mutableStateOf(false) }

    fun handleStrangerExitCodeTriggered() {
        replaceNumber("")
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isRequireAuthOnExit(prefs)) {
            pendingStrangerExitAuth = true
        } else {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.exitStrangerMode(prefs)
            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Exited Stranger Mode"), Toast.LENGTH_SHORT).show()
        }
    }

    fun executeSecretOrDial(cleanNum: String) {
        if (processSecretCodeIfNeeded(cleanNum)) {
            replaceNumber("")
            return
        }
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordCreatedNumber(prefs, cleanNum)
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "call", "Dialed number", cleanNum)
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            val hasPhoneState = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
            if (hasPhoneState) {
                placeCallWithSimPreference(cleanNum)
            } else {
                makeCall(context, cleanNum)
                forgetNumberIfMemoryDisabled()
            }
        } else {
            pendingSearchCallNumber = cleanNum
            callPermissionLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE))
        }
    }

    fun initiateCall(num: String) {
        val cleanNum = num.trim()
        if (cleanNum.isEmpty() || cleanNum == "Unknown") return
        // Check Stranger Mode enter/exit code
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)) {
            val strangerExitCode = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getExitCode(prefs)
            if (strangerExitCode.isNotEmpty() && cleanNum == strangerExitCode) {
                handleStrangerExitCodeTriggered()
                return
            }
        } else if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isEnabled(prefs)) {
            val strangerEnterCode = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getEnterCode(prefs)
            if (strangerEnterCode.isNotEmpty() && cleanNum == strangerEnterCode) {
                replaceNumber("")
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.enterStrangerMode(prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Entered Stranger Mode"), Toast.LENGTH_SHORT).show()
                return
            }
        }
        // Check Contacts Hider secret code first
        val secretCode = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_CODE, "") ?: ""
        if (secretCode.isNotEmpty() && cleanNum == secretCode) {
            replaceNumber("")
            navigator?.navigate(HiddenContactsScreenDestination)
            return
        }
        if (prefs.shouldGateUssdWithBiometric(cleanNum)) {
            pendingAuthUssdCode = cleanNum
            return
        }
        // MMI/USSD codes (*#06#, *#*#4636#*#*, *21*1234#, *124#, ##002#, etc.) are handled
        // by processSecretCodeIfNeeded which uses telecomManager.placeCall() with the raw URI
        // for proper carrier-stack routing without looping back to this app.
        executeSecretOrDial(cleanNum)
    }

    fun handleSpeedDial(digit: String) {
        if (digit == "1") {
            val vmNum = prefs.getVoicemailNumber(context)
            if (!vmNum.isNullOrBlank()) {
                initiateCall(vmNum)
            } else {
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("No voicemail set"), Toast.LENGTH_SHORT).show()
                speedDialKeyForDialog = "1"
                showNoSpeedDialDialog = true
            }
            return
        }
        val speedDialNum = prefs.getSpeedDialNumber(digit)
        if (!speedDialNum.isNullOrBlank()) {
            initiateCall(speedDialNum)
        } else {
            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("No speed dial set"), Toast.LENGTH_SHORT).show()
            speedDialKeyForDialog = digit
            showNoSpeedDialDialog = true
        }
    }

    var pendingAuthUssdSimSlot by remember { mutableStateOf<Int?>(null) }

    fun executeWithSim(cleanNum: String, simSlotIndex: Int) {
        if (processSecretCodeIfNeeded(cleanNum)) {
            replaceNumber("")
            return
        }
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)) {
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordCreatedNumber(prefs, cleanNum)
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.recordActivity(prefs, "call", "Dialed number", cleanNum)
        }
        val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        val accounts = try { telecomManager?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
        val targetAccount = getPhoneAccountForSimSlot(context, accounts, simSlotIndex)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            makeCall(context, cleanNum, targetAccount)
            forgetNumberIfMemoryDisabled()
        } else {
            pendingSearchCallNumber = cleanNum
            callPermissionLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE))
        }
    }

    fun initiateCallWithSim(num: String, simSlotIndex: Int) {
        val cleanNum = num.trim()
        if (cleanNum.isEmpty() || cleanNum == "Unknown") return
        if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)) {
            val strangerExitCode = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getExitCode(prefs)
            if (strangerExitCode.isNotEmpty() && cleanNum == strangerExitCode) {
                handleStrangerExitCodeTriggered()
                return
            }
        } else if (com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isEnabled(prefs)) {
            val strangerEnterCode = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getEnterCode(prefs)
            if (strangerEnterCode.isNotEmpty() && cleanNum == strangerEnterCode) {
                replaceNumber("")
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.enterStrangerMode(prefs)
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Entered Stranger Mode"), Toast.LENGTH_SHORT).show()
                return
            }
        }
        val secretCode = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_CODE, "") ?: ""
        if (secretCode.isNotEmpty() && cleanNum == secretCode) {
            replaceNumber("")
            navigator?.navigate(HiddenContactsScreenDestination)
            return
        }
        if (prefs.shouldGateUssdWithBiometric(cleanNum)) {
            pendingAuthUssdSimSlot = simSlotIndex
            pendingAuthUssdCode = cleanNum
            return
        }
        executeWithSim(cleanNum, simSlotIndex)
    }

    if (pendingStrangerExitAuth) {
        Dialog(
            onDismissRequest = { pendingStrangerExitAuth = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.coolappstore.everdialer.by.svhp.view.screen.auth.AuthLockScreen(
                title = "Exit Stranger Mode",
                subtitle = "Verify your identity to exit Stranger Mode",
                onSuccess = {
                    pendingStrangerExitAuth = false
                    com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.exitStrangerMode(prefs)
                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Exited Stranger Mode"), Toast.LENGTH_SHORT).show()
                },
                onDismiss = { pendingStrangerExitAuth = false }
            )
        }
    }

    if (pendingAuthUssdCode != null) {
        val gatedCode = pendingAuthUssdCode!!
        val gatedSim = pendingAuthUssdSimSlot
        Dialog(
            onDismissRequest = {
                pendingAuthUssdCode = null
                pendingAuthUssdSimSlot = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            com.coolappstore.everdialer.by.svhp.view.screen.auth.AuthLockScreen(
                title = "USSD Code",
                subtitle = "Verify your identity to run $gatedCode",
                onSuccess = {
                    pendingAuthUssdCode = null
                    pendingAuthUssdSimSlot = null
                    UssdRepository.grantOneShotAuth(gatedCode)
                    if (gatedSim != null) {
                        executeWithSim(gatedCode, gatedSim)
                    } else {
                        executeSecretOrDial(gatedCode)
                    }
                },
                onDismiss = {
                    pendingAuthUssdCode = null
                    pendingAuthUssdSimSlot = null
                }
            )
        }
    }

    if (showSimPicker) {
        val callTargetNumber = pendingSearchCallNumber ?: number
        SimPickerDialog(
            onDismissRequest = { showSimPicker = false },
            number = callTargetNumber,
            onSimSelected = { handle ->
                makeCall(context, callTargetNumber, handle)
                pendingSearchCallNumber = null
                showSimPicker = false
                forgetNumberIfMemoryDisabled()
            }
        )
    }

    if (showFakeCallSheet) {
        FakeCallAddSheet(
            mode = AddMode.Number,
            initialNumber = number,
            onDismiss = { showFakeCallSheet = false },
            onSave = { entry, exactTriggerOverride ->
                FakeCallManager.addEntry(context, prefs, entry, exactTriggerOverride)
                showFakeCallSheet = false
            }
        )
    }

    // "Call/Chat Via" — WhatsApp/Telegram app picker followed by the Chat/Voice Call/Video Call
    // popup, shared with every other long-press context menu in the app (see CallChatViaOverlay).
    // Triggered from the call button's long-press and from the "Call/Chat Via" overflow menu item.
    // The Dialpad additionally opts into Google Meet (below Telegram) and Fake Call (below Google
    // Meet), since the call button's long-press is the one place those two also make sense.
    // If the dialed number matches a saved contact, offer every number saved on that contact
    // (e.g. one with a country code, one without) instead of just the one currently typed.
    val callChatViaContact = remember(number, allContacts) {
        if (number.isBlank()) null else allContacts.find { c -> c.phoneNumbers.any { numbersLikelyMatch(number, it) } }
    }
    CallChatViaOverlay(
        phoneNumber = number.takeIf { it.isNotEmpty() },
        phoneNumbers = callChatViaContact?.phoneNumbers?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() }
            ?: listOfNotNull(number.takeIf { it.isNotEmpty() }),
        showPicker = showAppPicker,
        onPickerDismiss = { showAppPicker = false },
        showGoogleMeet = true,
        showFakeCall = fakeCallInContextMenu,
        onFakeCall = { showFakeCallSheet = true }
    )

    if (showAddContactChoiceDialog) {
        AddContactChoiceDialog(
            visible = showAddContactChoiceDialog,
            phoneNumber = number,
            onDismissRequest = { showAddContactChoiceDialog = false },
            navigator = navigator
        )
    }

    if (showSelectExistingContactDialog) {
        val allContacts by contactsVM.allContacts.collectAsState()
        SelectExistingContactDialog(
            contacts = allContacts,
            onSelectContact = { contact ->
                showSelectExistingContactDialog = false
                navigator?.navigate(
                    ContactEditScreenDestination(
                        contactId = contact.id,
                        initialPhone = number.ifBlank { null }
                    )
                )
            },
            onDismiss = { showSelectExistingContactDialog = false }
        )
    }

    if (showNoSpeedDialDialog && speedDialKeyForDialog != null) {
        val digit = speedDialKeyForDialog!!
        val isVoicemail = digit == "1"
        AlertDialog(
            onDismissRequest = {
                showNoSpeedDialDialog = false
                speedDialKeyForDialog = null
            },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isVoicemail) "Voicemail" else "Speed Dial")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isVoicemail) "No voicemail number configured for key 1." else "No speed dial set for key $digit.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNoSpeedDialDialog = false
                        showSpeedDialAssignDialog = true
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isVoicemail) "Assign Number" else "Assign Contact"))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNoSpeedDialDialog = false
                        speedDialKeyForDialog = null
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    if (showSpeedDialAssignDialog && speedDialKeyForDialog != null) {
        val allContacts by contactsVM.allContacts.collectAsState()
        val assignDigit = speedDialKeyForDialog!!
        SelectExistingContactDialog(
            contacts = allContacts,
            onSelectContact = { contact ->
                showSpeedDialAssignDialog = false
                if (contact.phoneNumbers.size > 1) {
                    pendingSpeedDialContactForNumberChoice = contact
                } else {
                    val primaryNum = prefs.getContactDefaultNumber(contact.id)?.takeIf { it in contact.phoneNumbers }
                    val phoneToAssign = primaryNum ?: contact.phoneNumbers.firstOrNull { it.isNotBlank() }
                    if (!phoneToAssign.isNullOrBlank()) {
                        prefs.setSpeedDial(assignDigit, phoneToAssign, contact.name)
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Speed dial for key $assignDigit set to ${contact.name}"), Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Selected contact has no phone number"), Toast.LENGTH_SHORT).show()
                    }
                    speedDialKeyForDialog = null
                }
            },
            onDismiss = {
                showSpeedDialAssignDialog = false
                speedDialKeyForDialog = null
            }
        )
    }

    if (pendingSpeedDialContactForNumberChoice != null && speedDialKeyForDialog != null) {
        val contact = pendingSpeedDialContactForNumberChoice!!
        val assignDigit = speedDialKeyForDialog!!
        AlertDialog(
            onDismissRequest = {
                pendingSpeedDialContactForNumberChoice = null
                speedDialKeyForDialog = null
            },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Choose Number for ${contact.name}")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    contact.phoneNumbers.forEach { numOption ->
                        Surface(
                            onClick = {
                                pendingSpeedDialContactForNumberChoice = null
                                prefs.setSpeedDial(assignDigit, numOption, contact.name)
                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Speed dial for key $assignDigit set to ${contact.name}"), Toast.LENGTH_SHORT).show()
                                speedDialKeyForDialog = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape((appRoundness * (8f / 28f)).dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = numOption,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingSpeedDialContactForNumberChoice = null
                        speedDialKeyForDialog = null
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val currentDensity = LocalDensity.current
    val rawDisplayScale = remember(settingsState) {
        prefs.getFloat(PreferenceManager.KEY_DISPLAY_SCALE, 1.0f).coerceIn(0.5f, 2.0f)
    }
    val rawFontScale = remember(settingsState) {
        prefs.getFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f).coerceIn(0.5f, 2.0f)
    }

    // Recover unscaled base density so dialpad is not hyper-sensitized by nested scaling
    val unscaledDensity = remember(currentDensity.density, rawDisplayScale) {
        if (rawDisplayScale > 0.01f) currentDensity.density / rawDisplayScale else currentDensity.density
    }
    val unscaledFontScale = remember(currentDensity.fontScale, rawFontScale) {
        if (rawFontScale > 0.01f) currentDensity.fontScale / rawFontScale else currentDensity.fontScale
    }

    // Reduced sensitivity: dialpad page adapts gently (35% slope) to display and font scale configs
    val dialpadDisplayScale = 1.0f + (rawDisplayScale - 1.0f) * 0.35f
    val dialpadFontScale = 1.0f + (rawFontScale - 1.0f) * 0.35f

    val dialpadDensity = remember(unscaledDensity, unscaledFontScale, dialpadDisplayScale, dialpadFontScale) {
        Density(
            density = unscaledDensity * dialpadDisplayScale,
            fontScale = unscaledFontScale * dialpadFontScale
        )
    }

    val dialpadAvatarConfig = rememberAvatarDisplayConfig(
        prefs,
        settingsState,
        PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE,
        PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE_ANIMATE
    )

    CompositionLocalProvider(
        LocalDensity provides dialpadDensity,
        LocalAvatarDisplayConfig provides dialpadAvatarConfig
    ) {
        if (isLandscape) {
            // Landscape: side-by-side layout — left=search+search results, right=dialpad keys+number+actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
            // Left panel: search bar + results only
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Search bar Row with Cross (dismiss) button beside it
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedTypingOutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            // Once the hosting sheet starts closing, permanently refuse focus —
                            // stronger than reactively clearing/hiding after the fact, since it
                            // guarantees the keyboard can't be re-triggered by window refocus or
                            // any other later event during the close animation/teardown.
                            .focusProperties { canFocus = !closing },
                        placeholder = {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Search contacts..."),
                                color = dialpadSearchBarPlaceholder,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = dialpadSearchBarPlaceholder) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, null, tint = dialpadSearchBarPlaceholder)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(appRoundness.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = dialpadSearchBarFg,
                            unfocusedTextColor = dialpadSearchBarFg,
                            focusedContainerColor = dialpadSearchBarBg,
                            unfocusedContainerColor = dialpadSearchBarBg,
                            focusedBorderColor = if (isSaturatedBackground) dialpadSearchBarBorder else MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = dialpadSearchBarBorder,
                            focusedLeadingIconColor = dialpadSearchBarPlaceholder,
                            unfocusedLeadingIconColor = dialpadSearchBarPlaceholder,
                            focusedTrailingIconColor = dialpadSearchBarPlaceholder,
                            unfocusedTrailingIconColor = dialpadSearchBarPlaceholder,
                            focusedPlaceholderColor = dialpadSearchBarPlaceholder,
                            unfocusedPlaceholderColor = dialpadSearchBarPlaceholder,
                            cursorColor = if (isSaturatedBackground) dialpadSearchBarFg else MaterialTheme.colorScheme.primary
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                            showKeyboardOnFocus = false
                        ),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                            onSearch = {
                                saveDialpadSearchQuery()
                                keyboardController?.hide()
                            }
                        )
                    )

                    if (onDismiss != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        val closeShape = RoundedCornerShape((appRoundness * (24f / 28f)).dp)
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(closeShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh, closeShape)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close dialpad",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Number display — below search bar (centered, clean, no cross button beside it)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape((appRoundness * (16f / 28f)).dp))
                        .background(
                            if (number.isNotEmpty())
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            else Color.Transparent
                        )
                        .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy))
                        .padding(vertical = 4.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DialpadNumberDisplay(
                        number = number,
                        fontSize = 28,
                        cursorPosition = cursorPosition,
                        onCursorPositionChange = { cursorPosition = it },
                        hasCustomBg = hasCustomBg,
                        isBrightBg = isBrightBg
                    )
                }

                // Scrollable container for search results / call logs / action chips
                val landscapeResultsListState = rememberLazyListState()
                val landscapeRecentListState = rememberLazyListState()
                LaunchedEffect(searchQuery, number) {
                    if (landscapeResultsListState.firstVisibleItemIndex > 0 || landscapeResultsListState.firstVisibleItemScrollOffset > 0) {
                        landscapeResultsListState.scrollToItem(0)
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Search results
                    val showResultsPanelLandscape = if (isSearching) {
                        searchResults.isNotEmpty() || extraSearchResults.isNotEmpty()
                    } else {
                        showCallLogsInDialpadSearchList && recentCallLogs.isNotEmpty()
                    }
                    AnimatedVisibility(
                        visible = showResultsPanelLandscape,
                        modifier = Modifier.weight(1f, fill = false),
                        enter = fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                expandVertically(tween(240, easing = FastOutSlowInEasing)),
                        exit  = fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                                shrinkVertically(tween(200, easing = FastOutLinearInEasing))
                    ) {
                        Surface(
                            shape = RoundedCornerShape((appRoundness * (20f / 28f)).dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AnimatedContent(
                                targetState = isSearching,
                                transitionSpec = {
                                    (fadeIn(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)) +
                                     slideInVertically(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)) { h -> if (targetState) 28 else -28 })
                                    .togetherWith(
                                        fadeOut(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
                                        slideOutVertically(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) { h -> if (targetState) -28 else 28 }
                                    )
                                },
                                label = "DialpadResultsSwitchAnimationLandscape",
                                modifier = Modifier.fillMaxWidth()
                            ) { searching ->
                                if (searching) {
                                    ScrollHapticsEffect(listState = landscapeResultsListState)
                                    LazyColumn(
                                        state = landscapeResultsListState,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        itemsIndexed(
                                            items = searchResults,
                                            key = { index, contact -> "ld_contact_${contact.id}_$index" }
                                        ) { index, contact ->
                                            val primaryNum = prefs.getContactDefaultNumber(contact.id)?.takeIf { it in contact.phoneNumbers }
                                            val contactNum = primaryNum ?: contact.phoneNumbers.firstOrNull()
                                            RivoScrollAnimatedItem(
                                                enabled = isScrollAnimEnabled,
                                                modifier = Modifier.animateItem(
                                                    fadeInSpec = tween(220, easing = FastOutSlowInEasing),
                                                    placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                                                    fadeOutSpec = tween(160, easing = FastOutLinearInEasing)
                                                )
                                            ) {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    SingleTile(
                                                        title    = contact.name,
                                                        subtitle = contactNum,
                                                        photoUri = contact.photoUri,
                                                        onAvatarClick = {
                                                            navigateToContact(contactId = contact.id)
                                                        },
                                                        onClick  = {
                                                            if (showSimButtons && !contactNum.isNullOrEmpty()) {
                                                                replaceNumber(contactNum)
                                                                searchQuery = ""
                                                                focusManager.clearFocus()
                                                            } else if (directCallOnTap) {
                                                                val num = contactNum ?: return@SingleTile
                                                                initiateCall(num)
                                                            } else {
                                                                navigateToContact(contactId = contact.id)
                                                            }
                                                        }
                                                    )
                                                    if (index < searchResults.size - 1 || extraSearchResults.isNotEmpty()) {
                                                        HorizontalDivider(
                                                            modifier = Modifier.padding(horizontal = 16.dp),
                                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        itemsIndexed(
                                            items = extraSearchResults,
                                            key = { index, extra ->
                                                when (extra) {
                                                    is DialpadExtraResult.NonContact -> "ld_nc_${extra.entry.number}_${extra.entry.date}_$index"
                                                    is DialpadExtraResult.Recording -> "ld_rec_${extra.item.uri}_$index"
                                                    is DialpadExtraResult.ContactNote -> "ld_cn_${extra.note.file.absolutePath}_$index"
                                                    is DialpadExtraResult.RecordingNote -> "ld_rn_${extra.item.uri}_$index"
                                                }
                                            }
                                        ) { index, extra ->
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                DialpadExtraResultTile(
                                                    result = extra,
                                                    onCallNumber = { num ->
                                                        if (showSimButtons) {
                                                            replaceNumber(num)
                                                            searchQuery = ""
                                                            focusManager.clearFocus()
                                                        } else if (directCallOnTap) {
                                                            initiateCall(num)
                                                        } else {
                                                            navigateToContact(phoneNumber = num)
                                                        }
                                                    },
                                                    onOpenContactInfo = { num ->
                                                        navigateToContact(phoneNumber = num)
                                                    }
                                                )
                                                if (index < extraSearchResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else if (showCallLogsInDialpadSearchList) {
                                    ScrollHapticsEffect(listState = landscapeRecentListState)
                                    LazyColumn(
                                        state = landscapeRecentListState,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(vertical = 4.dp)
                                    ) {
                                        item(key = "landscape_recent_logs") {
                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                DialpadRecentCallLogsList(
                                                    recentLogs = recentCallLogs,
                                                    showSimButtons = showSimButtons,
                                                    directCallOnTap = directCallOnTap,
                                                    context = context,
                                                    prefs = prefs,
                                                    replaceNumber = { replaceNumber(it) },
                                                    clearSearch = { searchQuery = ""; focusManager.clearFocus() },
                                                    navigateToContact = { cid, pnum -> navigateToContact(contactId = cid, phoneNumber = pnum) },
                                                    onShowSimPickerForNumber = { num -> pendingSearchCallNumber = num; showSimPicker = true },
                                                    navigator = navigator
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Create contact / Add to contact chips when number entered & not searching
                    AnimatedVisibility(
                        visible = number.isNotEmpty() && searchResults.isEmpty() && extraSearchResults.isEmpty() && searchQuery.isEmpty(),
                        enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(160)) + shrinkVertically(tween(180))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val intent = Intent(Intent.ACTION_INSERT).apply {
                                        type = ContactsContract.RawContacts.CONTENT_TYPE
                                        putExtra(ContactsContract.Intents.Insert.PHONE, number)
                                    }
                                    context.startActivity(intent)
                                },
                                shape = RoundedCornerShape((appRoundness * (24f / 28f)).dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Create contact"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showSelectExistingContactDialog = true
                                },
                                shape = RoundedCornerShape((appRoundness * (24f / 28f)).dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Person, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Add to contact"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                        }
                    }
                }
            }

            // Right panel: dialpad keys + action buttons below (use unscaledDensity so keypad fits panelH without double-dividing displayScale)
            val rightPanelDensity = remember(unscaledDensity, dialpadDensity.fontScale) {
                Density(
                    density = unscaledDensity,
                    fontScale = dialpadDensity.fontScale
                )
            }

            CompositionLocalProvider(LocalDensity provides rightPanelDensity) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                shape = RoundedCornerShape(appRoundness.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val panelW = maxWidth
                    val panelH = maxHeight

                    // 5 rows total: 4 key rows + 1 action row
                    val vertPadding = 6.dp
                    val horizPadding = 8.dp
                    val availableH = (panelH - vertPadding * 2).value.coerceAtLeast(180f)
                    val availableW = (panelW - horizPadding * 2).value.coerceAtLeast(160f)

                    val buttonStyle = remember(settingsState) {
                        prefs.getDialpadButtonStyle()
                    }
                    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
                    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
                    val isCustomButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM
                    val customShapePref = remember(settingsState) { prefs.getDialpadCustomShape() }
                    val customShapeIsCompact = isCustomButtons && IconShapeRegistry.parseShapeKeys(customShapePref).none {
                        it == IconShapeRegistry.KEY_DEFAULT || it == IconShapeRegistry.KEY_SQUARE
                    }

                    val heightScalePref = remember(settingsState) {
                        prefs.getFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, 1.0f).coerceIn(0.80f, 1.30f)
                    }
                    val spacingHeightScale = remember(settingsState) { prefs.getDialpadIconSpacingHeightScale() }
                    val spacingWidthScale = remember(settingsState) { prefs.getDialpadIconSpacingWidthScale() }
                    val buttonHeightScale = remember(settingsState, isCustomButtons) {
                        if (isCustomButtons) 1.0f else prefs.getDialpadButtonHeightScale()
                    }
                    val buttonWidthScale = remember(settingsState, isCustomButtons) {
                        if (isCustomButtons) 1.0f else prefs.getDialpadButtonWidthScale()
                    }
                    val customBgShapeScale = remember(settingsState, isCustomButtons) {
                        if (isCustomButtons) prefs.getDialpadCustomBgShapeScale() else 1.0f
                    }

                    // Vertical row spacing and row height (bounded safely to availableH so 5 rows never clip)
                    val rowSpacing = if (isGridButtons) {
                        0.dp
                    } else {
                        (4f * spacingHeightScale * heightScalePref).coerceIn(0f, ((availableH - 110f) / 4f).coerceAtLeast(0f)).dp
                    }
                    val maxSafeRowH = ((availableH - (4f * rowSpacing.value)) / 5f).coerceAtLeast(22f)
                    val baseKeyH = (minOf(maxSafeRowH * 0.88f, 54f) * heightScalePref).coerceIn(22f, maxSafeRowH)
                    val scaleFactor = (baseKeyH / 46f).coerceIn(0.75f, 1.15f)
                    val keyHeight = (baseKeyH * buttonHeightScale).coerceIn(22f, maxSafeRowH).dp
                    val maxSafeRowHDp = maxSafeRowH.dp

                    // 3 columns: 2 horizontal gaps
                    val baseColSpacing: Float = if (isGridButtons) {
                        0f
                    } else if (isCircleButtons || customShapeIsCompact) {
                        ((availableW - keyHeight.value * 3f) / 2.5f).coerceIn(10f, 32f)
                    } else {
                        (8f * scaleFactor * heightScalePref).coerceIn(6f, 10f)
                    }
                    val colSpacing: Dp = if (isGridButtons) {
                        0.dp
                    } else {
                        (baseColSpacing * spacingWidthScale).coerceIn(0f, ((availableW - 72f) / 2f).coerceAtLeast(0f)).dp
                    }
                    val maxKeyW = ((availableW - (2f * colSpacing.value)) / 3f).coerceAtLeast(24f)
                    val defaultLandscapeKeyW = ((availableW - baseColSpacing * 2f) / 3f).coerceAtLeast(32f) * 0.91f
                    val keyWidth: Dp = when {
                        isGridButtons -> (availableW / 3f).dp
                        isCircleButtons || customShapeIsCompact -> keyHeight.coerceAtMost(maxKeyW.dp)
                        else -> (defaultLandscapeKeyW * buttonWidthScale).coerceIn(24f, maxKeyW).dp
                    }
                    val effectiveActionRowH = if (isCustomButtons) {
                        (keyHeight * customBgShapeScale).coerceIn(22.dp, maxSafeRowHDp)
                    } else {
                        keyHeight
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = horizPadding, vertical = vertPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(rowSpacing, Alignment.CenterVertically)
                    ) {
                        val keys = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("*","0","#"))
                        val appLang = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
                        val subKeys = remember(appLang) {
                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.dialpadSubKeys(appLang)
                        }

                        // Rows 1–4: Dialpad Keys
                        keys.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(colSpacing, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                row.forEach { key ->
                                    DialPadKey(
                                        number = key,
                                        letters = subKeys[key] ?: "",
                                        soundPool = soundPool,
                                        context = context,
                                        onClick = { digit ->
                                            insertAtCursor(digit)
                                        },
                                        onLongClick = when (key) {
                                            "0" -> ({ insertAtCursor("+") })
                                            "1", "2", "3", "4", "5", "6", "7", "8", "9" -> ({ handleSpeedDial(key) })
                                            else -> null
                                        },
                                        compact = true,
                                        overrideWidth = keyWidth,
                                        overrideHeight = keyHeight,
                                        scaleFactor = scaleFactor,
                                        hasCustomBg = hasCustomBg,
                                        isBrightBg = isBrightBg,
                                        maxCustomWidth = keyWidth + maxOf(4.dp, colSpacing * 0.85f),
                                        maxCustomHeight = maxSafeRowHDp
                                    )
                                }
                            }
                        }

                        // Row 5: Action Row — strictly aligned with the 3 columns above!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = effectiveActionRowH),
                            horizontalArrangement = Arrangement.spacedBy(colSpacing, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Column 1: Add Contact (perfectly centered under 1, 4, 7, *)
                            Box(
                                modifier = Modifier.width(keyWidth).height(effectiveActionRowH),
                                contentAlignment = Alignment.Center
                            ) {
                                DialerActionExpressive(
                                    onClick = {
                                        showAddContactChoiceDialog = true
                                    },
                                    icon = Icons.Default.PersonAdd,
                                    contentDescription = "Add Contact",
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.size(width = keyWidth, height = keyHeight),
                                    isLarge = true,
                                    maxCustomHeight = maxSafeRowHDp
                                )
                            }

                            // Column 2: Call Button / Dual SIM (perfectly centered under 2, 5, 8, 0)
                            Box(
                                modifier = Modifier.width(keyWidth).height(effectiveActionRowH),
                                contentAlignment = Alignment.Center
                            ) {
                                if (showSimButtons) {
                                    val simBtnW = ((keyWidth.value - 6f) / 2f).coerceIn(14f, maxKeyW / 2f).dp
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        DialerActionExpressive(
                                            onClick = {
                                                if (number.isNotEmpty()) {
                                                    initiateCallWithSim(number, 0)
                                                } else {
                                                    val latestCall = callLogsForSearch.firstOrNull { it.number.isNotBlank() }
                                                    if (latestCall != null) replaceNumber(latestCall.number)
                                                }
                                            },
                                            onLongClick = if (number.isNotEmpty()) ({ showAppPicker = true }) else null,
                                            icon = Icons.Default.SimCard,
                                            simSlotNumber = "1",
                                            contentDescription = "Call with SIM 1",
                                            containerColor = sim1Color,
                                            customColor = sim1Color,
                                            contentColor = Color.White,
                                            modifier = Modifier.size(width = simBtnW, height = keyHeight),
                                            isLarge = true,
                                            isCallButton = true,
                                            maxCustomHeight = maxSafeRowHDp
                                        )
                                        DialerActionExpressive(
                                            onClick = {
                                                if (number.isNotEmpty()) {
                                                    initiateCallWithSim(number, 1)
                                                } else {
                                                    val latestCall = callLogsForSearch.firstOrNull { it.number.isNotBlank() }
                                                    if (latestCall != null) replaceNumber(latestCall.number)
                                                }
                                            },
                                            onLongClick = if (number.isNotEmpty()) ({ showAppPicker = true }) else null,
                                            icon = Icons.Default.SimCard,
                                            simSlotNumber = "2",
                                            contentDescription = "Call with SIM 2",
                                            containerColor = sim2Color,
                                            customColor = sim2Color,
                                            contentColor = Color.White,
                                            modifier = Modifier.size(width = simBtnW, height = keyHeight),
                                            isLarge = true,
                                            isCallButton = true,
                                            maxCustomHeight = maxSafeRowHDp
                                        )
                                    }
                                } else {
                                    DialerActionExpressive(
                                        onClick = {
                                            if (number.isNotEmpty()) {
                                                initiateCall(number)
                                            } else {
                                                val latestCall = callLogsForSearch.firstOrNull { it.number.isNotBlank() }
                                                if (latestCall != null) {
                                                    replaceNumber(latestCall.number)
                                                }
                                            }
                                        },
                                        onLongClick = if (number.isNotEmpty()) ({ showAppPicker = true }) else null,
                                        icon = Icons.Default.Call,
                                        contentDescription = "Call",
                                        containerColor = Color(0xFF34A853),
                                        contentColor = Color.White,
                                        modifier = Modifier.size(width = keyWidth, height = keyHeight),
                                        isLarge = true,
                                        isCallButton = true,
                                        maxCustomHeight = maxSafeRowHDp
                                    )
                                }
                            }

                            // Column 3: Backspace (perfectly centered under 3, 6, 9, #)
                            Box(
                                modifier = Modifier.width(keyWidth).height(effectiveActionRowH),
                                contentAlignment = Alignment.Center
                            ) {
                                BackspaceActionButton(
                                    number = number,
                                    onBackspace = { backspaceAtCursor() },
                                    onClear = { replaceNumber("") },
                                    size = minOf(keyWidth, keyHeight),
                                    isLarge = true,
                                    maxCustomHeight = maxSafeRowHDp
                                )
                            }
                        }
                    }
                    }
                }
            }
            }
        }
    } else {
        // Prevent keyboard from auto-opening on composition
        LaunchedEffect(Unit) { focusManager.clearFocus() }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenHeight = maxHeight
        val screenWidth = maxWidth

        // Layout: search bar fixed at top, scrollable middle (results/pills/clipboard),
        // dialpad card fixed at bottom. Nothing moves when results appear.
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Top
        ) {

        // ── Search bar — always visible at top of screen ───────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedTypingOutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        // Once the hosting sheet starts closing, permanently refuse focus — stronger
                        // than reactively clearing/hiding after the fact, since it guarantees the
                        // keyboard can't be re-triggered by window refocus or any other later event
                        // during the close animation/teardown.
                        .focusProperties { canFocus = !closing }
                        .onFocusChanged { focusState -> searchFieldFocused = focusState.isFocused },
                    placeholder = {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Search contacts..."),
                            color = if (hasCustomBg) (if (isBrightBg) Color.Black.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.70f)) else dialpadSearchBarPlaceholder,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant) else dialpadSearchBarPlaceholder) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                focusManager.clearFocus()
                            }) {
                                Icon(Icons.Default.Close, null, tint = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant) else dialpadSearchBarPlaceholder)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(appRoundness.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (hasCustomBg) (if (isDark) Color.White else MaterialTheme.colorScheme.onSurface) else dialpadSearchBarFg,
                        unfocusedTextColor = if (hasCustomBg) (if (isDark) Color.White else MaterialTheme.colorScheme.onSurface) else dialpadSearchBarFg,
                        focusedContainerColor = if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.65f)) else dialpadSearchBarBg,
                        unfocusedContainerColor = if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.50f)) else dialpadSearchBarBg,
                        focusedBorderColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.20f)) else if (isSaturatedBackground) dialpadSearchBarBorder else MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.12f)) else dialpadSearchBarBorder,
                        focusedLeadingIconColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant) else dialpadSearchBarPlaceholder,
                        unfocusedLeadingIconColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurfaceVariant) else dialpadSearchBarPlaceholder,
                        focusedTrailingIconColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant) else dialpadSearchBarPlaceholder,
                        unfocusedTrailingIconColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.70f) else MaterialTheme.colorScheme.onSurfaceVariant) else dialpadSearchBarPlaceholder,
                        focusedPlaceholderColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)) else dialpadSearchBarPlaceholder,
                        unfocusedPlaceholderColor = if (hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)) else dialpadSearchBarPlaceholder,
                        cursorColor = if (hasCustomBg) (if (isDark) Color.White else MaterialTheme.colorScheme.primary) else if (isSaturatedBackground) dialpadSearchBarFg else MaterialTheme.colorScheme.primary
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                        showKeyboardOnFocus = false
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = {
                            saveDialpadSearchQuery()
                            keyboardController?.hide()
                        }
                    )
                )

                if (onDismiss != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    val closeShape = RoundedCornerShape((appRoundness * (24f / 28f)).dp)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(closeShape)
                            .background(if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.65f)) else MaterialTheme.colorScheme.surfaceContainerHigh, closeShape)
                            .then(if (hasCustomBg) Modifier.border(0.5.dp, if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.12f), closeShape) else Modifier)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close dialpad",
                            tint = if (hasCustomBg) (if (isDark) Color.White else MaterialTheme.colorScheme.onSurfaceVariant) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ── Middle section: results / pills / clipboard (virtualized LazyColumn inside card) ──
        // Swallow leftover scroll delta while the list is mid-scroll so a fast fling back up to
        // the top result doesn't bleed residual velocity into the parent ModalBottomSheet and
        // get misread as swipe-to-dismiss on that same gesture. Only once the finger is lifted
        // and a fresh gesture starts while already resting at the top do we allow that next
        // gesture's overscroll to reach the sheet again — so a second, deliberate pull is needed
        // to close it, exactly like before.
        val portraitResultsListState = rememberLazyListState()
        val portraitRecentListState = rememberLazyListState()
        val activePortraitListState = if (isSearching) portraitResultsListState else portraitRecentListState
        LaunchedEffect(searchQuery, number) {
            if (portraitResultsListState.firstVisibleItemIndex > 0 || portraitResultsListState.firstVisibleItemScrollOffset > 0) {
                portraitResultsListState.scrollToItem(0)
            }
        }
        var canDismissAtTop by remember { mutableStateOf(true) }
        val swallowOverscroll = remember(activePortraitListState) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: androidx.compose.ui.input.nestedscroll.NestedScrollSource
                ): Offset {
                    val isScrolled = activePortraitListState.firstVisibleItemIndex > 0 ||
                            activePortraitListState.firstVisibleItemScrollOffset > 0
                    if (isScrolled) return available
                    return if (canDismissAtTop) Offset.Zero else available
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(activePortraitListState) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.any { it.changedToDown() }) {
                                canDismissAtTop = activePortraitListState.firstVisibleItemIndex == 0 &&
                                        activePortraitListState.firstVisibleItemScrollOffset == 0
                            }
                        }
                    }
                }
                .nestedScroll(swallowOverscroll),
            verticalArrangement = Arrangement.Top
        ) {

        // Dialpad search history when focused and query is blank
        AnimatedVisibility(
            visible = searchQuery.isBlank() && searchFieldFocused && dialpadSearchHistory.isNotEmpty(),
            enter = fadeIn(tween(200)) + expandVertically(tween(220)),
            exit = fadeOut(tween(160)) + shrinkVertically(tween(180))
        ) {
            SearchHistorySection(
                history = dialpadSearchHistory,
                onItemClick = { item ->
                    searchQuery = item
                    saveDialpadSearchQuery(item)
                },
                onRemoveItem = { item ->
                    SearchHistoryManager.removeHistoryItem(
                        prefs,
                        SearchHistoryManager.Type.DIALPAD,
                        item
                    )
                },
                onClearAll = {
                    SearchHistoryManager.clearHistory(
                        prefs,
                        SearchHistoryManager.Type.DIALPAD
                    )
                },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Search results
        val showResultsPanelPortrait = if (isSearching) {
            searchResults.isNotEmpty() || extraSearchResults.isNotEmpty()
        } else {
            showCallLogsInDialpadSearchList && recentCallLogs.isNotEmpty()
        }
        AnimatedVisibility(
            visible = showResultsPanelPortrait,
            modifier = Modifier.weight(1f, fill = false),
            enter = fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                    expandVertically(tween(240, easing = FastOutSlowInEasing)),
            exit  = fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                    shrinkVertically(tween(200, easing = FastOutLinearInEasing))
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                Surface(
                    shape = RoundedCornerShape((appRoundness * (24f / 28f)).dp),
                    color = if (hasCustomBg) (if (isDark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.65f)) else MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (hasCustomBg) androidx.compose.foundation.BorderStroke(0.5.dp, if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.12f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = isSearching,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)) +
                             slideInVertically(animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)) { h -> if (targetState) 28 else -28 })
                            .togetherWith(
                                fadeOut(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) +
                                slideOutVertically(animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing)) { h -> if (targetState) -28 else 28 }
                            )
                        },
                        label = "DialpadResultsSwitchAnimationPortrait",
                        modifier = Modifier.fillMaxWidth()
                    ) { searching ->
                        if (searching) {
                            ScrollHapticsEffect(listState = portraitResultsListState)
                            LazyColumn(
                                state = portraitResultsListState,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                itemsIndexed(
                                    items = searchResults,
                                    key = { index, contact -> "pt_contact_${contact.id}_$index" }
                                ) { index, contact ->
                                    val primaryNum = prefs.getContactDefaultNumber(contact.id)?.takeIf { it in contact.phoneNumbers }
                                    val contactNum = primaryNum ?: contact.phoneNumbers.firstOrNull()
                                    RivoScrollAnimatedItem(
                                        enabled = isScrollAnimEnabled,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = tween(220, easing = FastOutSlowInEasing),
                                            placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                                            fadeOutSpec = tween(160, easing = FastOutLinearInEasing)
                                        )
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            SingleTile(
                                                title    = contact.name,
                                                subtitle = contactNum,
                                                photoUri = contact.photoUri,
                                                onAvatarClick = {
                                                    saveDialpadSearchQuery()
                                                    navigateToContact(contactId = contact.id)
                                                },
                                                onClick  = {
                                                    saveDialpadSearchQuery()
                                                    if (showSimButtons && !contactNum.isNullOrEmpty()) {
                                                        replaceNumber(contactNum)
                                                        searchQuery = ""
                                                        focusManager.clearFocus()
                                                    } else if (directCallOnTap) {
                                                        val num = contactNum ?: return@SingleTile
                                                        initiateCall(num)
                                                    } else {
                                                        navigateToContact(contactId = contact.id)
                                                    }
                                                }
                                            )
                                            if (index < searchResults.size - 1 || extraSearchResults.isNotEmpty()) {
                                                HorizontalDivider(
                                                    modifier = Modifier.padding(horizontal = 16.dp),
                                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                )
                                            }
                                        }
                                    }
                                }
                                itemsIndexed(
                                    items = extraSearchResults,
                                    key = { index, extra ->
                                        when (extra) {
                                            is DialpadExtraResult.NonContact -> "pt_nc_${extra.entry.number}_${extra.entry.date}_$index"
                                            is DialpadExtraResult.Recording -> "pt_rec_${extra.item.uri}_$index"
                                            is DialpadExtraResult.ContactNote -> "pt_cn_${extra.note.file.absolutePath}_$index"
                                            is DialpadExtraResult.RecordingNote -> "pt_rn_${extra.item.uri}_$index"
                                        }
                                    }
                                ) { index, extra ->
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        DialpadExtraResultTile(
                                            result = extra,
                                            onCallNumber = { num ->
                                                saveDialpadSearchQuery()
                                                if (showSimButtons) {
                                                    replaceNumber(num)
                                                    searchQuery = ""
                                                    focusManager.clearFocus()
                                                } else if (directCallOnTap) {
                                                    initiateCall(num)
                                                } else {
                                                    navigateToContact(phoneNumber = num)
                                                }
                                            },
                                            onOpenContactInfo = { num ->
                                                saveDialpadSearchQuery()
                                                navigateToContact(phoneNumber = num)
                                            }
                                        )
                                        if (index < extraSearchResults.size - 1) {
                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (showCallLogsInDialpadSearchList) {
                            ScrollHapticsEffect(listState = portraitRecentListState)
                            LazyColumn(
                                state = portraitRecentListState,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(vertical = 8.dp)
                            ) {
                                item(key = "portrait_recent_logs") {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        DialpadRecentCallLogsList(
                                            recentLogs = recentCallLogs,
                                            showSimButtons = showSimButtons,
                                            directCallOnTap = directCallOnTap,
                                            context = context,
                                            prefs = prefs,
                                            replaceNumber = { replaceNumber(it) },
                                            clearSearch = { searchQuery = ""; focusManager.clearFocus() },
                                            navigateToContact = { cid, pnum -> navigateToContact(contactId = cid, phoneNumber = pnum) },
                                            onShowSimPickerForNumber = { num -> pendingSearchCallNumber = num; showSimPicker = true },
                                            navigator = navigator
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = number.isNotEmpty() && searchResults.isEmpty() && extraSearchResults.isEmpty() && searchQuery.isEmpty(),
            enter = fadeIn(tween(200)) + expandVertically(tween(220)),
            exit = fadeOut(tween(160)) + shrinkVertically(tween(180))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val intent = Intent(Intent.ACTION_INSERT).apply {
                            type = ContactsContract.RawContacts.CONTENT_TYPE
                            putExtra(ContactsContract.Intents.Insert.PHONE, number)
                        }
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape((appRoundness * (24f / 28f)).dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Create contact"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Surface(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showSelectExistingContactDialog = true
                    },
                    shape = RoundedCornerShape((appRoundness * (24f / 28f)).dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Add to contact"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }

        // Clipboard banner
        AnimatedVisibility(
            visible = showClipboardBanner,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape((appRoundness * (16f / 28f)).dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.ContentPaste, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                    Text(text = clipText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                    TextButton(onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); replaceNumber(clipText); showClipboardBanner = false }) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Use"), color = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { showClipboardBanner = false }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        } // end middle Column

        // ── Dialpad card — hides with animation when search is active ──
        val showDialpad = !searchFieldFocused && searchQuery.isEmpty()
        AnimatedVisibility(
            visible = showDialpad,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            ) + expandVertically(
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 240, easing = FastOutLinearInEasing)
            ) + shrinkVertically(
                animationSpec = tween(durationMillis = 240, easing = FastOutLinearInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = FastOutLinearInEasing))
        ) {

        Spacer(modifier = Modifier.height(2.dp))

        // ── Dialpad card — always at bottom, never moves ───────────────
        val currentDensity = LocalDensity.current
        val displayScale = remember(settingsState) {
            prefs.getFloat(PreferenceManager.KEY_DISPLAY_SCALE, 1.0f).coerceIn(0.5f, 2.0f)
        }
        val dialpadDensity = remember(currentDensity.density, currentDensity.fontScale, displayScale) {
            Density(
                density = if (displayScale > 0.01f) currentDensity.density / displayScale else currentDensity.density,
                fontScale = currentDensity.fontScale
            )
        }

        CompositionLocalProvider(LocalDensity provides dialpadDensity) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            val availableWidth = maxWidth.value
            val availableRowWidth = (availableWidth - 12f).coerceAtLeast(160f)
            val buttonStyle = remember(settingsState) {
                prefs.getDialpadButtonStyle()
            }
            val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
            val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
            val isCustomButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM
            val customShapePref = remember(settingsState) { prefs.getDialpadCustomShape() }
            val customShapeIsCompact = isCustomButtons && IconShapeRegistry.parseShapeKeys(customShapePref).none {
                it == IconShapeRegistry.KEY_DEFAULT || it == IconShapeRegistry.KEY_SQUARE
            }
            val heightScalePref = remember(settingsState) {
                prefs.getFloat(PreferenceManager.KEY_DIALPAD_HEIGHT_SCALE, 1.0f).coerceIn(0.80f, 1.30f)
            }
            val spacingHeightScale = remember(settingsState) { prefs.getDialpadIconSpacingHeightScale() }
            val spacingWidthScale = remember(settingsState) { prefs.getDialpadIconSpacingWidthScale() }
            val buttonHeightScale = remember(settingsState, isCustomButtons) {
                if (isCustomButtons) 1.0f else prefs.getDialpadButtonHeightScale()
            }
            val buttonWidthScale = remember(settingsState, isCustomButtons) {
                if (isCustomButtons) 1.0f else prefs.getDialpadButtonWidthScale()
            }

            // Dynamic, responsive dialpad key sizing:
            // Ensures dialpad buttons scale gracefully across various phone sizes:
            // compact screens (~700dp like Moto Z2 Play) get ~59dp height,
            // larger/taller modern screens (~960dp like Motorola Edge 50 Pro) scale smoothly to ~66dp.
            val baseScreenHeight = configuration.screenHeightDp.toFloat()
            // On extremely compact heights (< 580dp), gently scale down so it never clips
            val heightScale = if (baseScreenHeight < 580f) (baseScreenHeight / 580f).coerceIn(0.78f, 1.0f) else 1.0f

            val screenProgress = ((baseScreenHeight - 700f) / 260f).coerceIn(0f, 1f)
            val baseScreenKeyH = (if (isCircleButtons) {
                (62f + 6f * screenProgress) * heightScale
            } else {
                (59f + 7f * screenProgress) * heightScale
            }) * heightScalePref
            val calculatedKeyH = baseScreenKeyH * buttonHeightScale
            val baseKeyHeight: Dp = calculatedKeyH.coerceIn(24f, 102f).dp

            val scaleFactor = (baseScreenKeyH / 59f).coerceIn(0.85f, 1.35f)
            val actionSize: Dp = baseKeyHeight

            // Spacing between keys dynamically adapts to row width
            val standardKeySpacingBase: Dp = ((6.dp * scaleFactor).coerceIn(5.dp, 8.dp) * heightScalePref)
            val standardKeySpacingV: Dp = (standardKeySpacingBase.value * spacingHeightScale).coerceIn(0f, 36f).dp
            val maxSpacingH = ((availableRowWidth - 84f) / 2f).coerceAtLeast(0f)
            val standardKeySpacingH: Dp = (standardKeySpacingBase.value * spacingWidthScale).coerceIn(0f, maxSpacingH).dp

            // Dynamic key width for 3 keys in a row
            val maxAllowedKeyW = ((availableRowWidth - standardKeySpacingH.value * 2f) / 3f).coerceAtLeast(24f)
            val defaultStandardKeyW = ((availableRowWidth - standardKeySpacingBase.value * 2f) / 3f).coerceAtLeast(40f) * 0.90f
            val standardKeyWidth: Dp = if (isGridButtons) {
                (availableRowWidth / 3f).dp
            } else {
                (defaultStandardKeyW.coerceIn(80f, 112f) * buttonWidthScale).coerceIn(24f, maxAllowedKeyW).dp
            }

            // For circle / compact custom expressive buttons: balanced square targets & visible horizontal gap
            val circleSpacingV: Dp = (((8.dp * scaleFactor).coerceIn(6.dp, 10.dp) * heightScalePref).value * spacingHeightScale).coerceIn(0f, 36f).dp
            val maxCircleDiameterFromW = ((availableRowWidth - 48f) / 3f).coerceAtLeast(48f)
            val baseCircleDiameter = (minOf(62f + 6f * screenProgress, maxCircleDiameterFromW) * heightScale * heightScalePref).coerceIn(44f, 76f)
            val circleDiameter: Dp = (baseCircleDiameter * minOf(buttonWidthScale, buttonHeightScale)).coerceIn(24f, maxAllowedKeyW).dp

            val circleSpacingH: Dp = run {
                val baseDia = if (customShapeIsCompact) baseKeyHeight.value else baseCircleDiameter
                val targetDia = if (customShapeIsCompact) baseKeyHeight.value else circleDiameter.value
                val remainingForGaps = (availableRowWidth - (baseDia * 3f) - 48f).coerceAtLeast(24f)
                val baseGap = (remainingForGaps / 2f).coerceIn(16f, 32f)
                (baseGap * spacingWidthScale).coerceIn(0f, ((availableRowWidth - targetDia * 3f) / 2f).coerceAtLeast(0f)).dp
            }

            val effectiveKeySpacingV: Dp = if (isGridButtons) 0.dp else if (isCircleButtons) circleSpacingV else standardKeySpacingV
            val effectiveKeySpacingH: Dp = if (isGridButtons) 0.dp else if (isCircleButtons || customShapeIsCompact) circleSpacingH else standardKeySpacingH
            val keyWidth: Dp = when {
                isCircleButtons -> circleDiameter
                customShapeIsCompact -> baseKeyHeight.coerceAtMost(maxAllowedKeyW.dp)
                else -> standardKeyWidth
            }
            val keyHeight: Dp = if (isCircleButtons) circleDiameter else baseKeyHeight
            val callH: Dp = if (isCircleButtons || isGridButtons) minOf(keyWidth, keyHeight) else keyHeight

            // Digit row total width
            val digitRowWidth = keyWidth * 3 + effectiveKeySpacingH * 2

            // SIM button width for 4 buttons in a row with 3 gaps
            val simBtnW: Dp = if (isCircleButtons) {
                minOf(circleDiameter * 0.88f, ((digitRowWidth.value - 24f) / 4f).dp).coerceIn(36.dp, 64.dp)
            } else {
                minOf(
                    keyWidth,
                    ((availableRowWidth - effectiveKeySpacingH.value * 3f) / 4f).coerceAtLeast(32f).dp
                )
            }
            val effectiveSimCallH: Dp = if (isCircleButtons) simBtnW else callH
            val simRowSpacingH: Dp = if (isCircleButtons) {
                (((digitRowWidth.value - simBtnW.value * 4f) / 3f).coerceIn(6f, 20f) * spacingWidthScale)
                    .coerceIn(0f, ((availableRowWidth - simBtnW.value * 4f) / 3f).coerceAtLeast(0f)).dp
            } else {
                effectiveKeySpacingH.value.coerceAtMost(((availableRowWidth - simBtnW.value * 4f) / 3f).coerceAtLeast(0f)).dp
            }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = if (isGridButtons) RectangleShape else RoundedCornerShape((appRoundness * (32f / 28f)).dp),
            color = if (isGridButtons && hasCustomBg) Color.Transparent
            else if (hasCustomBg) {
                if (isDark) Color.Black.copy(alpha = if (isBrightBg) 0.50f else 0.35f)
                else Color.White.copy(alpha = if (isBrightBg) 0.60f else 0.45f)
            } else MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier.padding(
                    start = 6.dp,
                    end = 6.dp,
                    top = ((8 * scaleFactor).coerceIn(6f, 10f) * heightScalePref).dp,
                    bottom = ((16 * scaleFactor).coerceIn(12f, 20f) * heightScalePref).dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(effectiveKeySpacingV)
            ) {
                // Header row
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val backspaceSpace by animateDpAsState(
                        targetValue = if (number.isNotEmpty()) (56 * scaleFactor).coerceIn(44f, 60f).dp else 0.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "backspaceSpace"
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = backspaceSpace)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = ((46 * scaleFactor).coerceIn(40f, 48f) * (0.85f + 0.15f * heightScalePref)).dp)
                                .clip(RoundedCornerShape((appRoundness * (24f / 28f)).dp))
                                .background(
                                    if (number.isNotEmpty())
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (hasCustomBg) 0.50f else 0.30f)
                                    else Color.Transparent
                                )
                                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy))
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        showOverflowMenu = true
                                    }
                                )
                                .padding(vertical = (5 * scaleFactor).coerceIn(4f, 6f).dp, horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            DialpadNumberDisplay(
                                number = number,
                                fontSize = (34 * scaleFactor).coerceIn(24f, 38f).toInt(),
                                cursorPosition = cursorPosition,
                                onCursorPositionChange = { cursorPosition = it },
                                onLongPress = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    showOverflowMenu = true
                                },
                                hasCustomBg = hasCustomBg,
                                isBrightBg = isBrightBg
                            )
                        }
                        RivoDropdownMenu(expanded = showOverflowMenu, onDismissRequest = { showOverflowMenu = false }) {
                            if (number.isNotEmpty()) {
                                RivoDropdownMenuItem(
                                    text     = "Copy",
                                    icon     = Icons.Default.ContentCopy,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    onClick  = {
                                        clipboard.setText(AnnotatedString(number))
                                        showOverflowMenu = false
                                    }
                                )
                            }
                            val pasteText = clipboard.getText()?.text
                                ?.filter { it.isDigit() || it == '+' || it == '*' || it == '#' } ?: ""
                            if (pasteText.isNotEmpty()) {
                                RivoDropdownMenuItem(
                                    text     = "Paste",
                                    icon     = Icons.Default.ContentPaste,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    onClick  = {
                                        replaceNumber(pasteText)
                                        showOverflowMenu = false
                                    }
                                )
                            }
                            if (fakeCallInContextMenu) {
                                RivoDropdownMenuItem(
                                    text     = "Fake Call",
                                    icon     = Icons.Outlined.PhoneCallback,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    onClick  = {
                                        showOverflowMenu = false
                                        showFakeCallSheet = true
                                    }
                                )
                            }
                            if (number.isNotEmpty()) {
                                RivoDropdownMenuItem(
                                    text     = "Call/Chat Via",
                                    icon     = Icons.AutoMirrored.Filled.Chat,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    onClick  = {
                                        showOverflowMenu = false
                                        showAppPicker = true
                                    }
                                )
                            }
                            RivoDropdownMenuItem(
                                text     = "Add Contact",
                                icon     = Icons.Default.PersonAdd,
                                iconTint = MaterialTheme.colorScheme.primary,
                                onClick  = {
                                    showOverflowMenu = false
                                    showAddContactChoiceDialog = true
                                }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 4.dp)
                    ) {
                        BackspaceActionButton(
                            number = number,
                            onBackspace = { backspaceAtCursor() },
                            onClear = { replaceNumber("") },
                            size = (48 * scaleFactor).coerceIn(42f, 52f).dp
                        )
                    }
                }

                // Uniform empty space between typing box and number buttons
                Spacer(modifier = Modifier.height(((6 * scaleFactor).coerceIn(4f, 10f) * heightScalePref).dp))


                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                val dialpadBackdrop = rememberLayerBackdrop()
                val lgDialpadEnabled = remember(settingsState) {
                    prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false) &&
                    prefs.getBoolean(PreferenceManager.KEY_LG_DIALPAD_CALL_BUTTON, true)
                }
                val blurDialpadEnabled = remember(settingsState) {
                    prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false) &&
                    prefs.getBoolean(PreferenceManager.KEY_BLUR_DIALPAD_CALL_BUTTON, true) &&
                    !lgDialpadEnabled
                }
                val lgDialpadConfig = remember(settingsState) { prefs.getLiquidGlassConfig(PreferenceManager.KEY_LG_DIALPAD_CALL_BUTTON) }
                val blurDialpadConfig = remember(settingsState) { prefs.getBlurConfig(PreferenceManager.KEY_BLUR_DIALPAD_CALL_BUTTON) }

                val needDialpadBackdrop = (lgDialpadEnabled || blurDialpadEnabled) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

                // Dialpad keys
                val keys = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("*","0","#"))
                val appLangPortrait = com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage.current
                val subKeys = remember(appLangPortrait) {
                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.dialpadSubKeys(appLangPortrait)
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    if (needDialpadBackdrop) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .layerBackdrop(dialpadBackdrop)
                        )
                    }

                    val gridDividerColor = if (hasCustomBg) {
                        if (isBrightBg) Color.Black.copy(alpha = 0.50f)
                        else Color.White.copy(alpha = 0.50f)
                    } else {
                        if (isDark) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.70f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    }

                    if (isGridButtons) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            HorizontalDivider(color = gridDividerColor, thickness = 1.5.dp)
                            keys.forEachIndexed { rowIndex, row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(baseKeyHeight),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    row.forEachIndexed { colIndex, key ->
                                        if (colIndex > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .width(1.5.dp)
                                                    .fillMaxHeight()
                                                    .background(gridDividerColor)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            DialPadKey(
                                                number = key,
                                                letters = subKeys[key] ?: "",
                                                soundPool = soundPool,
                                                context = context,
                                                onClick = { digit -> insertAtCursor(digit) },
                                                onLongClick = when (key) {
                                                    "0" -> ({ insertAtCursor("+") })
                                                    "1", "2", "3", "4", "5", "6", "7", "8", "9" -> ({ handleSpeedDial(key) })
                                                    else -> null
                                                },
                                                overrideWidth = null,
                                                overrideHeight = baseKeyHeight,
                                                scaleFactor = scaleFactor,
                                                hasCustomBg = hasCustomBg,
                                                isBrightBg = isBrightBg,
                                                liquidGlassBackdrop = if (needDialpadBackdrop) dialpadBackdrop else null,
                                                liquidGlassEnabled = lgDialpadEnabled,
                                                blurEnabled = blurDialpadEnabled,
                                                lgConfig = lgDialpadConfig,
                                                blurConfig = blurDialpadConfig
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = gridDividerColor, thickness = 1.5.dp)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(effectiveKeySpacingV)
                        ) {
                            keys.forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(effectiveKeySpacingH, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    row.forEach { key ->
                                        DialPadKey(
                                            number = key,
                                            letters = subKeys[key] ?: "",
                                            soundPool = soundPool,
                                            context = context,
                                            onClick = { digit ->
                                                insertAtCursor(digit)
                                            },
                                            onLongClick = when (key) {
                                                "0" -> ({ insertAtCursor("+") })
                                                "1", "2", "3", "4", "5", "6", "7", "8", "9" -> ({ handleSpeedDial(key) })
                                                else -> null
                                            },
                                            overrideWidth = keyWidth,
                                            overrideHeight = keyHeight,
                                            scaleFactor = scaleFactor,
                                            hasCustomBg = hasCustomBg,
                                            isBrightBg = isBrightBg,
                                            liquidGlassBackdrop = if (needDialpadBackdrop) dialpadBackdrop else null,
                                            liquidGlassEnabled = lgDialpadEnabled,
                                            blurEnabled = blurDialpadEnabled,
                                            lgConfig = lgDialpadConfig,
                                            blurConfig = blurDialpadConfig,
                                            maxCustomWidth = keyWidth + maxOf(4.dp, effectiveKeySpacingH * 0.85f),
                                            maxCustomHeight = 98.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (isGridButtons) {
                    Spacer(modifier = Modifier.height((16.dp * scaleFactor).coerceIn(12.dp, 24.dp)))
                }

                val actionBgScale = remember(settingsState, isCustomButtons) {
                    if (isCustomButtons) prefs.getDialpadCustomBgShapeScale() else 1.0f
                }

                if (showSimButtons) {
                    val simMaxCustomW = simBtnW + maxOf(4.dp, simRowSpacingH * 0.85f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isCustomButtons && actionBgScale > 1.0f) {
                                    Modifier.heightIn(min = (effectiveSimCallH * actionBgScale).coerceAtMost(98.dp))
                                } else Modifier
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isGridButtons) Arrangement.SpaceEvenly else Arrangement.spacedBy(simRowSpacingH, Alignment.CenterHorizontally)
                    ) {
                        DialerActionExpressive(
                            onClick = {
                                showAddContactChoiceDialog = true
                            },
                            icon = Icons.Default.PersonAdd,
                            contentDescription = "Add Contact",
                            containerColor = if (isGridButtons) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (isGridButtons) (if (hasCustomBg) (if (isDark) Color.White else Color(0xFF1A1A1C)) else MaterialTheme.colorScheme.onSurface) else MaterialTheme.colorScheme.onSurface,
                            modifier = if (isGridButtons) Modifier.size(effectiveSimCallH) else Modifier.width(simBtnW).height(effectiveSimCallH),
                            isLarge = true,
                            maxCustomWidth = simMaxCustomW,
                            maxCustomHeight = 98.dp
                        )

                        DialerActionExpressive(
                            onClick = {
                                if (number.isNotEmpty()) {
                                    initiateCallWithSim(number, 0)
                                } else {
                                    val latestCall = callLogsForSearch.firstOrNull { it.number.isNotBlank() }
                                    if (latestCall != null) {
                                        replaceNumber(latestCall.number)
                                    }
                                }
                            },
                            onLongClick = if (number.isNotEmpty()) ({ showAppPicker = true }) else null,
                            icon = Icons.Default.SimCard,
                            simSlotNumber = "1",
                            contentDescription = "Call with SIM 1",
                            containerColor = sim1Color,
                            customColor = sim1Color,
                            contentColor = Color.White,
                            modifier = if (isGridButtons) Modifier.size(effectiveSimCallH) else Modifier.width(simBtnW).height(effectiveSimCallH),
                            isLarge = true,
                            liquidGlassBackdrop = dialpadBackdrop,
                            liquidGlassEnabled = lgDialpadEnabled,
                            blurEnabled = blurDialpadEnabled,
                            isCallButton = true,
                            maxCustomWidth = simMaxCustomW,
                            maxCustomHeight = 98.dp
                        )

                        DialerActionExpressive(
                            onClick = {
                                if (number.isNotEmpty()) {
                                    initiateCallWithSim(number, 1)
                                } else {
                                    val latestCall = callLogsForSearch.firstOrNull { it.number.isNotBlank() }
                                    if (latestCall != null) {
                                        replaceNumber(latestCall.number)
                                    }
                                }
                            },
                            onLongClick = if (number.isNotEmpty()) ({ showAppPicker = true }) else null,
                            icon = Icons.Default.SimCard,
                            simSlotNumber = "2",
                            contentDescription = "Call with SIM 2",
                            containerColor = sim2Color,
                            customColor = sim2Color,
                            contentColor = Color.White,
                            modifier = if (isGridButtons) Modifier.size(effectiveSimCallH) else Modifier.width(simBtnW).height(effectiveSimCallH),
                            isLarge = true,
                            liquidGlassBackdrop = dialpadBackdrop,
                            liquidGlassEnabled = lgDialpadEnabled,
                            blurEnabled = blurDialpadEnabled,
                            isCallButton = true,
                            maxCustomWidth = simMaxCustomW,
                            maxCustomHeight = 98.dp
                        )

                        if (isGridButtons) {
                            Spacer(modifier = Modifier.size(effectiveSimCallH))
                        } else {
                            Spacer(modifier = Modifier.width(simBtnW))
                        }
                    }
                } else {
                    val actionMaxCustomW = keyWidth + maxOf(4.dp, effectiveKeySpacingH * 0.85f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (isCustomButtons && actionBgScale > 1.0f) {
                                    Modifier.heightIn(min = (callH * actionBgScale).coerceAtMost(98.dp))
                                } else Modifier
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isGridButtons) Arrangement.SpaceEvenly else Arrangement.spacedBy(effectiveKeySpacingH, Alignment.CenterHorizontally)
                    ) {
                        DialerActionExpressive(
                            onClick = {
                                showAddContactChoiceDialog = true
                            },
                            icon = Icons.Default.PersonAdd,
                            contentDescription = "Add Contact",
                            containerColor = if (isGridButtons) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (isGridButtons) (if (hasCustomBg) (if (isDark) Color.White else Color(0xFF1A1A1C)) else MaterialTheme.colorScheme.onSurface) else MaterialTheme.colorScheme.onSurface,
                            modifier = if (isGridButtons) Modifier.size(callH) else Modifier.width(keyWidth).height(callH),
                            isLarge = true,
                            maxCustomWidth = actionMaxCustomW,
                            maxCustomHeight = 98.dp
                        )

                        DialerActionExpressive(
                            onClick = {
                                if (number.isNotEmpty()) {
                                    initiateCall(number)
                                } else {
                                    val latestCall = callLogsForSearch.firstOrNull { it.number.isNotBlank() }
                                    if (latestCall != null) {
                                        replaceNumber(latestCall.number)
                                    }
                                }
                            },
                            onLongClick = if (number.isNotEmpty()) ({ showAppPicker = true }) else null,
                            icon = Icons.Default.Call,
                            contentDescription = "Call",
                            containerColor = if (isGridButtons && hasCustomBg) (if (isDark) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.35f)) else Color(0xFF34A853),
                            contentColor = Color.White,
                            modifier = if (isGridButtons) Modifier.size(callH) else Modifier.width(keyWidth).height(callH),
                            isLarge = true,
                            liquidGlassBackdrop = dialpadBackdrop,
                            liquidGlassEnabled = lgDialpadEnabled,
                            blurEnabled = blurDialpadEnabled,
                            isCallButton = true,
                            maxCustomWidth = actionMaxCustomW,
                            maxCustomHeight = 98.dp
                        )

                        if (isGridButtons) {
                            Spacer(modifier = Modifier.size(callH))
                        } else {
                            Spacer(modifier = Modifier.width(keyWidth))
                        }
                    }
                }
                }
            }
        }
        } // end BoxWithConstraints (dialpad card)
        } // end CompositionLocalProvider (LocalDensity)

        } // end AnimatedVisibility (dialpad card)

        Spacer(modifier = Modifier.height(4.dp))
        } // end outer Column
        } // end BoxWithConstraints (screen)
    }
}
}

@Composable
fun SimCardIconWithNumber(
    simSlotNumber: String,
    tint: Color,
    isLarge: Boolean,
    modifier: Modifier = Modifier
) {
    val iconWidth = if (isLarge) 24.dp else 18.dp
    val iconHeight = if (isLarge) 28.dp else 21.dp
    val fontSize = if (isLarge) 15.sp else 11.sp

    val isTintWhite = tint == Color.White || (tint.red > 0.9f && tint.green > 0.9f && tint.blue > 0.9f)
    val bgColor = if (isTintWhite) Color.White else tint
    val textColor = if (isTintWhite) {
        val prefs = org.koin.compose.koinInject<PreferenceManager>()
        val settingsVer by prefs.settingsChanged.collectAsState()
        val sim1Color = remember(settingsVer) { Color(prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR)) }
        val sim2Color = remember(settingsVer) { Color(prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR)) }
        if (simSlotNumber == "1") sim1Color else if (simSlotNumber == "2") sim2Color else Color.Black
    } else {
        val lum = 0.299f * bgColor.red + 0.587f * bgColor.green + 0.114f * bgColor.blue
        if (lum > 0.55f) Color.Black else Color.White
    }

    Box(
        modifier = modifier
            .size(width = iconWidth, height = iconHeight)
            .clip(SimCardNotchShape)
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = simSlotNumber,
            color = textColor,
            fontSize = fontSize,
            lineHeight = fontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = androidx.compose.ui.text.TextStyle(
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialerActionExpressive(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    modifier: Modifier = Modifier.size(64.dp),
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    isLarge: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    liquidGlassBackdrop: com.coolappstore.everdialer.by.svhp.liquidglass.Backdrop? = null,
    liquidGlassEnabled: Boolean = false,
    blurEnabled: Boolean = false,
    isCallButton: Boolean = false,
    customColor: Color? = null,
    simSlotNumber: String? = null,
    maxCustomWidth: Dp? = null,
    maxCustomHeight: Dp = 98.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val coroutineScope = rememberCoroutineScope()
    var isTapPulse by remember { mutableStateOf(false) }
    var tapJob by remember { mutableStateOf<Job?>(null) }
    val isVisuallyPressed = isPressed || isTapPulse

    val prefs = koinInject<PreferenceManager>()
    val haptic = LocalHapticFeedback.current
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val settingsState by prefs.settingsChanged.collectAsState()
    val isSaturatedActive = remember(settingsState, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isSaturatedContainer = remember(settingsState) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_CONTAINER }
    val lgCallButtonConfig = remember(settingsState) { prefs.getLiquidGlassConfig(PreferenceManager.KEY_LG_DIALPAD_CALL_BUTTON) }
    val blurCallButtonConfig = remember(settingsState) { prefs.getBlurConfig(PreferenceManager.KEY_BLUR_DIALPAD_CALL_BUTTON) }

    val triggerTapPulse = {
        tapJob?.cancel()
        tapJob = coroutineScope.launch {
            isTapPulse = true
            delay(150L)
            isTapPulse = false
        }
    }

    val wrappedOnClick: () -> Unit = {
        triggerTapPulse()
        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onClick()
    }
    val wrappedOnLongClick: (() -> Unit)? = if (onLongClick != null) ({
        triggerTapPulse()
        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        onLongClick()
    }) else null

    val dialpadRoundScale = LocalCardCornerRadius.current.value.coerceAtLeast(0f) / 28f
    val cornerRadius by animateDpAsState(
        targetValue = ((if (isVisuallyPressed) (if (isLarge) 14f else 10f) else (if (isLarge) 28f else 24f)) * dialpadRoundScale).dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy), label = "ButtonShape"
    )
    val scale by animateFloatAsState(
        targetValue = if (isVisuallyPressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy), label = "ButtonScale"
    )

    val restingBgColor = when {
        customColor != null -> customColor
        isCallButton -> if (isSaturatedActive) MaterialTheme.colorScheme.primary else Color(0xFF34A853)
        isSaturatedActive && isSaturatedContainer -> androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 0.35f)
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val targetBgColor = if (isVisuallyPressed) (customColor?.let { it.copy(alpha = 0.85f) } ?: MaterialTheme.colorScheme.primary) else restingBgColor
    val animatedBgColor by animateColorAsState(targetBgColor, spring(stiffness = Spring.StiffnessMedium), "ActionBtnBgColor")

    val restingContentColor = when {
        customColor != null -> Color.White
        isCallButton -> Color.White
        isSaturatedActive && isSaturatedContainer -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.45
    val pressedContentColor = if (isPrimaryBright) Color(0xFF1C1B1F) else Color.White
    val targetContentColor = if (isVisuallyPressed) (if (customColor != null) Color.White else pressedContentColor) else restingContentColor
    val animatedContentColor by animateColorAsState(targetContentColor, spring(stiffness = Spring.StiffnessMedium), "ActionBtnContentColor")

    val useLiquidGlass = liquidGlassEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && liquidGlassBackdrop != null
    val isExpressive = com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive()
    val buttonStyle = remember(settingsState) {
        prefs.getDialpadButtonStyle()
    }
    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
    val isCustomButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM
    val customShapePref = remember(settingsState) { prefs.getDialpadCustomShape() }
    val customAnimate = remember(settingsState) { prefs.getDialpadCustomShapeAnimate() }
    val customLetterScale = remember(settingsState) { prefs.getDialpadCustomLetterSizeScale() }
    val dialpadLetterScale = remember(settingsState) { prefs.getDialpadLetterSizeScale() }
    val customBgShapeScale = remember(settingsState) { prefs.getDialpadCustomBgShapeScale() }
    val resolvedCustomKey = remember(customShapePref, contentDescription, isCustomButtons) {
        if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, contentDescription)
        else IconShapeRegistry.KEY_DEFAULT
    }
    val shouldAnimateCustom = isCustomButtons && customAnimate && IconShapeRegistry.isExpressive(resolvedCustomKey)
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val buttonShape = if (isCustomButtons) {
        IconShapeRegistry.resolveShape(resolvedCustomKey, RoundedCornerShape(cornerRadius), 0.dp)
    } else if (isCircleButtons || (isGridButtons && isCallButton)) {
        CircleShape
    } else if (isGridButtons) {
        CircleShape
    } else if (isExpressive) {
        if (isCallButton) {
            if (isVisuallyPressed) com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes.Cookie12Sided.toShape()
            else com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes.Sunny.toShape()
        } else {
            if (isVisuallyPressed) com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes.Cookie6Sided.toShape()
            else RoundedCornerShape(cornerRadius)
        }
    } else {
        RoundedCornerShape(cornerRadius)
    }
    val useBackdropBlur = blurEnabled && !useLiquidGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val actionContent = @Composable {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.then(
                if (shouldAnimateCustom) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() }
                else Modifier
            )
        ) {
            val contentScale = if (isCustomButtons) customLetterScale else dialpadLetterScale
            if (simSlotNumber != null) {
                SimCardIconWithNumber(
                    simSlotNumber = simSlotNumber,
                    tint = animatedContentColor,
                    isLarge = isLarge,
                    modifier = Modifier.scale(contentScale)
                )
            } else {
                Icon(icon, contentDescription, modifier = Modifier.size((if (isLarge) 28.dp else 24.dp) * contentScale))
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val targetSize = if (isCircleButtons) minOf(maxWidth, maxHeight) else null
        val baseBtnModifier = if (isCustomButtons) {
            val maxW = if (isLarge) (maxCustomWidth ?: (maxWidth + 4.dp)) else maxWidth
            val maxH = if (isLarge) maxCustomHeight else minOf(54.dp, maxCustomHeight)
            val effW = (maxWidth * customBgShapeScale).coerceIn(18.dp, maxW)
            val effH = (maxHeight * customBgShapeScale).coerceIn(18.dp, maxH)
            if (shouldAnimateCustom) {
                val sq = minOf(effW, effH)
                Modifier.requiredSize(sq)
            } else {
                Modifier.requiredSize(width = effW, height = effH)
            }
        } else if (targetSize != null) {
            Modifier.size(targetSize)
        } else {
            Modifier.fillMaxSize()
        }
        val btnModifier = baseBtnModifier.then(
            if (shouldAnimateCustom) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() }
            else Modifier
        )

        if (useLiquidGlass && liquidGlassBackdrop != null) {
            Box(
                modifier = btnModifier
                    .scale(scale)
                    .drawBackdrop(
                        backdrop = liquidGlassBackdrop,
                        shape = { buttonShape },
                        effects = {
                            val d = density
                            colorControls(brightness = lgCallButtonConfig.brightness, saturation = lgCallButtonConfig.saturation)
                            if (lgCallButtonConfig.blurRadiusDp > 0f) blur(lgCallButtonConfig.blurRadiusDp * d)
                            lens(
                                refractionHeight = lgCallButtonConfig.refractionHeightDp * d,
                                refractionAmount = lgCallButtonConfig.refractionAmountDp * d,
                                chromaticAberration = lgCallButtonConfig.chromaticAberration,
                                depthEffect = lgCallButtonConfig.depthEffect
                            )
                        },
                        highlight = { Highlight.Default }
                    )
                    .combinedClickable(
                        onClick = wrappedOnClick,
                        onLongClick = wrappedOnLongClick,
                        interactionSource = interactionSource,
                        indication = null
                    )
            ) {
                val glassSurfaceColor = if (isCallButton) {
                    if (isDark) {
                        androidx.compose.ui.graphics.lerp(animatedBgColor, Color(0xFF69F0AE), 0.28f).copy(alpha = 0.72f)
                    } else {
                        androidx.compose.ui.graphics.lerp(animatedBgColor, Color(0xFF0B4F24), 0.32f).copy(alpha = 0.78f)
                    }
                } else {
                    animatedBgColor.copy(alpha = 0.5f)
                }
                Surface(
                    shape = buttonShape,
                    color = glassSurfaceColor,
                    contentColor = animatedContentColor,
                    modifier = Modifier.matchParentSize()
                ) {
                    actionContent()
                }
            }
        } else if (useBackdropBlur && liquidGlassBackdrop != null) {
            Box(
                modifier = btnModifier
                    .scale(scale)
                    .drawBackdrop(
                        backdrop = liquidGlassBackdrop,
                        shape    = { buttonShape },
                        effects  = {
                            val d = density
                            colorControls(saturation = blurCallButtonConfig.saturation)
                            blur(blurCallButtonConfig.blurRadiusDp * d)
                        },
                        highlight = { Highlight.Default }
                    )
                    .combinedClickable(
                        onClick = wrappedOnClick,
                        onLongClick = wrappedOnLongClick,
                        interactionSource = interactionSource,
                        indication = null
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(animatedBgColor.copy(alpha = 0.45f), buttonShape)
                )
                actionContent()
            }
        } else {
            Surface(
                modifier = btnModifier
                    .scale(scale)
                    .combinedClickable(onClick = wrappedOnClick, onLongClick = wrappedOnLongClick, interactionSource = interactionSource, indication = null),
                shape = buttonShape,
                color = animatedBgColor,
                contentColor = animatedContentColor
            ) {
                actionContent()
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DialPadKey(
    number: String,
    letters: String,
    soundPool: SoundPool,
    context: Context,
    onClick: (String) -> Unit,
    onLongClick: (() -> Unit)? = null,
    compact: Boolean = false,
    overrideWidth: Dp? = null,
    overrideHeight: Dp? = null,
    scaleFactor: Float = 1f,
    hasCustomBg: Boolean = false,
    isBrightBg: Boolean = false,
    liquidGlassBackdrop: com.coolappstore.everdialer.by.svhp.liquidglass.Backdrop? = null,
    liquidGlassEnabled: Boolean = false,
    blurEnabled: Boolean = false,
    lgConfig: com.coolappstore.everdialer.by.svhp.controller.util.LiquidGlassElementConfig? = null,
    blurConfig: com.coolappstore.everdialer.by.svhp.controller.util.BlurElementConfig? = null,
    maxCustomWidth: Dp? = null,
    maxCustomHeight: Dp = 98.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val coroutineScope = rememberCoroutineScope()
    var isTapPulse by remember { mutableStateOf(false) }
    var tapJob by remember { mutableStateOf<Job?>(null) }
    val isVisuallyPressed = isPressed || isTapPulse

    val prefs = koinInject<PreferenceManager>()
    val haptic = LocalHapticFeedback.current
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val settingsState by prefs.settingsChanged.collectAsState()
    val isSaturatedActive = remember(settingsState, isDark) { prefs.isSaturatedForTheme(isDark) }
    val isSaturatedContainer = remember(settingsState) { prefs.getSaturatedTarget() == PreferenceManager.SATURATED_TARGET_CONTAINER }

    val keyWidth = overrideWidth ?: if (compact) 82.dp else 100.dp
    val keyHeight = overrideHeight ?: if (compact) 52.dp else 68.dp
    val buttonStyle = remember(settingsState) {
        prefs.getDialpadButtonStyle()
    }
    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
    val isCustomButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CUSTOM
    val customShapePref = remember(settingsState) { prefs.getDialpadCustomShape() }
    val customAnimate = remember(settingsState) { prefs.getDialpadCustomShapeAnimate() }
    val customLetterScale = remember(settingsState) { prefs.getDialpadCustomLetterSizeScale() }
    val dialpadLetterScale = remember(settingsState) { prefs.getDialpadLetterSizeScale() }
    val customBgShapeScale = remember(settingsState) { prefs.getDialpadCustomBgShapeScale() }
    val resolvedCustomKey = remember(customShapePref, number, isCustomButtons) {
        if (isCustomButtons) IconShapeRegistry.resolveShapeKey(customShapePref, number)
        else IconShapeRegistry.KEY_DEFAULT
    }
    val shouldAnimateCustom = isCustomButtons && customAnimate && IconShapeRegistry.isExpressive(resolvedCustomKey)
    val rotationAngleProvider = LocalPfpRotationAngle.current

    val resolvedMaxCustomW = maxCustomWidth ?: (keyWidth + 4.dp)
    val rawCustomW = (keyWidth * customBgShapeScale).coerceIn(18.dp, resolvedMaxCustomW)
    val rawCustomH = (keyHeight * customBgShapeScale).coerceIn(18.dp, maxCustomHeight)
    val customSq = (minOf(keyWidth, keyHeight) * customBgShapeScale).coerceIn(18.dp, minOf(resolvedMaxCustomW, maxCustomHeight))

    val buttonWidth = when {
        isCustomButtons -> if (shouldAnimateCustom) customSq else rawCustomW
        isCircleButtons -> minOf(keyWidth, keyHeight)
        else -> keyWidth
    }
    val buttonHeight = when {
        isCustomButtons -> if (shouldAnimateCustom) customSq else rawCustomH
        isCircleButtons -> minOf(keyWidth, keyHeight)
        else -> keyHeight
    }
    val showAlphabets = remember(settingsState) { prefs.isDialpadShowAlphabets() }
    val isStarKey = number == "*"
    val isPlusSubKey = letters.trim() == "+"
    val hasLetters = letters.isNotBlank()
    val showLetters = hasLetters && (showAlphabets || isPlusSubKey)
    val showSubInKey = showLetters && (!isGridButtons || isPlusSubKey || showAlphabets)

    val dialpadRoundScale = LocalCardCornerRadius.current.value.coerceAtLeast(0f) / 28f
    val cornerRadius by animateDpAsState(
        targetValue = ((if (isVisuallyPressed) 10f else minOf(keyHeight.value / 2f, if (compact) 22f else 26f)) * dialpadRoundScale).dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ButtonShapeAnimation"
    )
    val buttonShape = if (isCustomButtons) {
        IconShapeRegistry.resolveShape(resolvedCustomKey, RoundedCornerShape(cornerRadius), 0.dp)
    } else if (isGridButtons) {
        RectangleShape
    } else if (isCircleButtons) {
        CircleShape
    } else if (com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive()) {
        if (isVisuallyPressed) com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes.Cookie4Sided.toShape()
        else RoundedCornerShape(cornerRadius)
    } else {
        RoundedCornerShape(cornerRadius)
    }
    val scale by animateFloatAsState(
        targetValue = if (isGridButtons) 1f else (if (isVisuallyPressed) 0.88f else 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "DialKeyScale"
    )

    val baseContainer = if (isSaturatedActive && isSaturatedContainer) {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 0.35f)
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val restingBgColor = if (isGridButtons) {
        Color.Transparent
    } else if (hasCustomBg) {
        if (isDark) {
            baseContainer
        } else if (isBrightBg) {
            // Bright wallpaper: darken button slightly (by 16%) so it pops out clearly without changing its hue
            androidx.compose.ui.graphics.lerp(baseContainer, Color.Black, 0.16f)
        } else {
            baseContainer
        }
    } else {
        baseContainer
    }

    val targetBgColor = if (isVisuallyPressed) {
        if (isGridButtons) {
            if (!isDark) Color(0xFFF2F3F5).copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.primary
        }
    } else restingBgColor
    val bgColor by animateColorAsState(targetBgColor, spring(stiffness = Spring.StiffnessMedium), "DialKeyColor")

    val buttonBgLuminance = remember(restingBgColor) {
        androidx.core.graphics.ColorUtils.calculateLuminance(restingBgColor.toArgb())
    }

    val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.45
    val pressedTextColor = if (isPrimaryBright) Color(0xFF1C1B1F) else Color.White

    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val restingMainTextColor = remember(restingBgColor, onPrimaryContainer, onSurfaceColor, hasCustomBg, isGridButtons, isDark, isBrightBg) {
        if (isGridButtons) {
            if (hasCustomBg) {
                if (isBrightBg) Color(0xFF1A1A1C) else Color.White
            } else {
                if (isDark) onSurfaceColor else Color(0xFF1A1A1C)
            }
        } else if (buttonBgLuminance > 0.45) {
            if (androidx.core.graphics.ColorUtils.calculateLuminance(onPrimaryContainer.toArgb()) < 0.45) onPrimaryContainer
            else Color(0xFF1C1B1F)
        } else {
            if (androidx.core.graphics.ColorUtils.calculateLuminance(onPrimaryContainer.toArgb()) >= 0.45) onPrimaryContainer
            else Color.White
        }
    }
    val targetMainTextColor = if (isVisuallyPressed) (if (isGridButtons) restingMainTextColor else pressedTextColor) else restingMainTextColor
    val mainTextColor by animateColorAsState(targetMainTextColor, spring(stiffness = Spring.StiffnessMedium), "DialKeyTextColor")

    val restingSubTextColor = remember(restingMainTextColor) {
        restingMainTextColor.copy(alpha = 0.75f)
    }
    val targetSubTextColor = if (isVisuallyPressed) pressedTextColor.copy(alpha = 0.85f) else restingSubTextColor
    val subTextColor by animateColorAsState(targetSubTextColor, spring(stiffness = Spring.StiffnessMedium), "DialKeySubTextColor")

    val density = LocalDensity.current
    val currentFontScale = density.fontScale
    val appFontHeightScale = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_FONT_HEIGHT_SCALE, 1.0f) }
    val userFontFactor = appFontHeightScale.coerceIn(0.7f, 1.3f)

    // Base font sizes in sp - numbers font size safely increased alone when letters are hidden
    val baseMainSize = if (isStarKey) {
        if (isGridButtons) {
            if (showSubInKey) (if (compact) 26f else 32f) else (if (compact) 30f else 38f)
        } else if (isCircleButtons) {
            if (showLetters) (if (compact) 26f else 32f) else (if (compact) 30f else 38f)
        } else {
            if (showLetters) (if (compact) 23f else 28f) else (if (compact) 28f else 35f)
        }
    } else {
        if (isGridButtons) {
            if (showSubInKey) (if (compact) 26f else 32f) else (if (compact) 30f else 38f)
        } else if (isCircleButtons) {
            if (showLetters) (if (compact) 23f else 28f) else (if (compact) 29f else 36f)
        } else {
            if (showLetters) (if (compact) 20f else 25f) else (if (compact) 27f else 34f)
        }
    }
    val baseSubSize = if (isPlusSubKey) {
        if (compact) 10.5f else 11.5f
    } else {
        if (compact) 9f else 9.5f
    }

    // Safe height budget inside button: leave at least 14dp total margin (or 4dp when scaling letters)
    val buttonHeightVal = buttonHeight.value
    val letterScaleFactor = if (isCustomButtons) customLetterScale else dialpadLetterScale
    val maxContentHeight = (buttonHeightVal - (if (letterScaleFactor > 1.0f || isCustomButtons) 4f else 14f)).coerceAtLeast(10f)

    // Gap between digit and letters (0 in compact to save space, 1dp in normal)
    val gapHeight = if (showSubInKey) (if (compact) 0f else 1f) else 0f

    // Total raw text height scaled by scaleFactor, user appearance font settings, and letter size
    val targetMainH = baseMainSize * scaleFactor * userFontFactor * letterScaleFactor
    val targetSubH = baseSubSize * scaleFactor * userFontFactor * letterScaleFactor
    val renderedTotalH = (targetMainH + (if (showSubInKey) targetSubH else 0f)) * currentFontScale + gapHeight

    // If rendered text exceeds safe button height budget, scale down smoothly so it NEVER touches or crosses the button edge
    val fitRatio = if (renderedTotalH > maxContentHeight) {
        (maxContentHeight / renderedTotalH).coerceIn(0.45f, 1.0f)
    } else {
        1.0f
    }

    val finalMainFontSize = (targetMainH * fitRatio).coerceAtLeast(6f)
    val finalSubFontSize = (targetSubH * fitRatio).coerceAtLeast(4f)

    val triggerTapPulse = {
        tapJob?.cancel()
        tapJob = coroutineScope.launch {
            isTapPulse = true
            delay(150L)
            isTapPulse = false
        }
    }

    val useLiquidGlass = liquidGlassEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && liquidGlassBackdrop != null
    val useBackdropBlur = blurEnabled && !useLiquidGlass && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && liquidGlassBackdrop != null
    val btnBorder: androidx.compose.foundation.BorderStroke? = null

    val wrappedOnClick = {
        triggerTapPulse()
        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        if (prefs.getBoolean(PreferenceManager.KEY_DTMF_TONE, false)) playDtmf(context, number, soundPool, prefs)
        onClick(number)
    }
    val wrappedOnLongClick: (() -> Unit)? = if (onLongClick != null) ({
        triggerTapPulse()
        if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onLongClick()
    }) else null

    val keyContent = @Composable {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .then(
                    if (shouldAnimateCustom) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() }
                    else Modifier
                )
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = finalMainFontSize.sp,
                    lineHeight = finalMainFontSize.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    ),
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                ),
                color = mainTextColor,
                fontWeight = if (isStarKey) FontWeight.SemiBold else (if (!showSubInKey) FontWeight.Normal else FontWeight.Medium),
                maxLines = 1,
                softWrap = false
            )
            if (showSubInKey) {
                if (gapHeight > 0f) {
                    Spacer(modifier = Modifier.height(gapHeight.dp))
                }
                Text(
                    text = letters,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = finalSubFontSize.sp,
                        lineHeight = finalSubFontSize.sp,
                        lineHeightStyle = LineHeightStyle(
                            alignment = LineHeightStyle.Alignment.Center,
                            trim = LineHeightStyle.Trim.Both
                        ),
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    color = subTextColor,
                    letterSpacing = if (isPlusSubKey) 0.sp else 0.4.sp,
                    fontWeight = if (isPlusSubKey) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    val keyBoxModifier = if (isGridButtons && overrideWidth == null) {
        Modifier.fillMaxSize()
    } else if (isCustomButtons) {
        Modifier.width(keyWidth).height(maxOf(keyHeight, buttonHeight))
    } else {
        Modifier.size(
            width = if (isCircleButtons) buttonWidth else keyWidth,
            height = if (isCircleButtons) buttonHeight else keyHeight
        )
    }
    val baseBtnSizeModifier = if (isGridButtons && overrideWidth == null) {
        Modifier.fillMaxSize()
    } else if (isCustomButtons) {
        Modifier.requiredSize(width = buttonWidth, height = buttonHeight)
    } else {
        Modifier.size(width = buttonWidth, height = buttonHeight)
    }
    val btnSizeModifier = baseBtnSizeModifier.then(
        if (shouldAnimateCustom) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() }
        else Modifier
    )

    Box(
        modifier = keyBoxModifier,
        contentAlignment = Alignment.Center
    ) {
        if (useLiquidGlass && liquidGlassBackdrop != null) {
            Box(
                modifier = btnSizeModifier
                    .scale(scale)
                    .drawBackdrop(
                        backdrop = liquidGlassBackdrop,
                        shape = { buttonShape },
                        effects = {
                            val d = density.density
                            val cfg = lgConfig ?: prefs.getLiquidGlassConfig(PreferenceManager.KEY_LG_DIALPAD_CALL_BUTTON)
                            colorControls(brightness = cfg.brightness, saturation = cfg.saturation)
                            if (cfg.blurRadiusDp > 0f) blur(cfg.blurRadiusDp * d)
                            lens(
                                refractionHeight = cfg.refractionHeightDp * d,
                                refractionAmount = cfg.refractionAmountDp * d,
                                chromaticAberration = cfg.chromaticAberration,
                                depthEffect = cfg.depthEffect
                            )
                        },
                        highlight = { Highlight.Default }
                    )
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = wrappedOnClick,
                        onLongClick = wrappedOnLongClick
                    )
            ) {
                Surface(
                    shape = buttonShape,
                    color = bgColor.copy(alpha = 0.45f),
                    border = btnBorder,
                    modifier = Modifier.matchParentSize()
                ) {
                    keyContent()
                }
            }
        } else if (useBackdropBlur && liquidGlassBackdrop != null) {
            Box(
                modifier = btnSizeModifier
                    .scale(scale)
                    .drawBackdrop(
                        backdrop = liquidGlassBackdrop,
                        shape = { buttonShape },
                        effects = {
                            val d = density.density
                            val cfg = blurConfig ?: prefs.getBlurConfig(PreferenceManager.KEY_BLUR_DIALPAD_CALL_BUTTON)
                            colorControls(saturation = cfg.saturation)
                            if (cfg.blurRadiusDp > 0f) blur(cfg.blurRadiusDp * d)
                        },
                        highlight = { Highlight.Default }
                    )
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = wrappedOnClick,
                        onLongClick = wrappedOnLongClick
                    )
            ) {
                Surface(
                    shape = buttonShape,
                    color = bgColor.copy(alpha = 0.45f),
                    border = btnBorder,
                    modifier = Modifier.matchParentSize()
                ) {
                    keyContent()
                }
            }
        } else {
            Surface(
                modifier = btnSizeModifier
                    .scale(scale)
                    .combinedClickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = wrappedOnClick,
                        onLongClick = wrappedOnLongClick
                    ),
                shape = buttonShape,
                color = bgColor,
                border = btnBorder
            ) {
                keyContent()
            }
        }
    }
}

/**
 * Renders a phone number with smooth per-character animations:
 * - New chars slide up + fade + scale in from below
 * - Deleted chars slide down + fade + scale out
 * - Existing chars animate their horizontal position smoothly when neighbours appear/disappear
 *
 * Also renders a movable, blinking text cursor at [cursorPosition]. Tapping a digit moves the
 * cursor to just before or after it (whichever half was tapped), and tapping the trailing empty
 * space moves the cursor to the end — so a missing/wrong digit in the middle of the number can be
 * fixed in place instead of having to delete and retype everything after it.
 *
 * Uses a stable monotonically-increasing ID per character insertion so Compose can
 * distinguish "same char shifted left" from "new char at this slot".
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialpadNumberDisplay(
    number: String,
    fontSize: Int,
    cursorPosition: Int = number.length,
    onCursorPositionChange: (Int) -> Unit = {},
    onLongPress: () -> Unit = {},
    hasCustomBg: Boolean = false,
    isBrightBg: Boolean = false
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val prefs = koinInject<PreferenceManager>()
        val settingsState by prefs.settingsChanged.collectAsState()
        val fontScale = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f) }
        val easeOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
        val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5

        val textColor = if (hasCustomBg) {
            if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
        } else MaterialTheme.colorScheme.onSurface

        // Progressively scale down after 6 digits so 13+ digits comfortably fit
        val baseFontSize = fontSize.toFloat()
        val step = (number.length - 6).coerceAtLeast(0)
        val progressiveFactor = when {
            step == 0 -> 1.0f
            step <= 7 -> 1.0f - (step * 0.06f)
            else -> (0.58f - (step - 7) * 0.025f).coerceAtLeast(0.35f)
        }

        // Stable list of (uniqueId, char) — each insertion gets a fresh monotonic id
        // so position shifts use animateItem, not a full recompose.
        val idCounter  = remember { mutableStateOf(0) }
        val stableChars = remember { mutableStateListOf<Pair<Int, Char>>() }

        LaunchedEffect(number) {
            if (number.isEmpty()) {
                stableChars.clear()
                return@LaunchedEffect
            }
            val current = stableChars.map { it.second }.joinToString("")
            if (number == current) return@LaunchedEffect

            // Diff by common prefix/suffix so an insert or delete anywhere in the middle of the
            // string (not just at the end) only touches the characters that actually changed —
            // everything else keeps its stable id and simply slides over.
            val minLen = minOf(current.length, number.length)
            var prefixLen = 0
            while (prefixLen < minLen && current[prefixLen] == number[prefixLen]) prefixLen++

            var suffixLen = 0
            val maxSuffix = minLen - prefixLen
            while (suffixLen < maxSuffix &&
                current[current.length - 1 - suffixLen] == number[number.length - 1 - suffixLen]
            ) suffixLen++

            val removeCount = current.length - prefixLen - suffixLen
            repeat(removeCount) {
                if (stableChars.size > prefixLen) stableChars.removeAt(prefixLen)
            }
            val insertText = number.substring(prefixLen, number.length - suffixLen)
            insertText.forEachIndexed { i, ch ->
                stableChars.add(prefixLen + i, Pair(idCounter.value++, ch))
            }
        }

        // Blinking caret alpha
        val cursorBlink = rememberInfiniteTransition(label = "cursorBlink")
        val cursorAlpha by cursorBlink.animateFloat(
            initialValue = 1f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1000
                    1f at 0
                    1f at 499
                    0f at 500
                    0f at 1000
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "cursorAlpha"
        )

        val clampedCursor = cursorPosition.coerceIn(0, stableChars.size)

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val systemFontScale = density.fontScale
            val combinedScale = systemFontScale.coerceAtLeast(0.5f)
            val sideSpacerWidth = when {
                number.length <= 6 -> 24.dp
                number.length <= 13 -> (24.dp - (number.length - 6).dp * 2).coerceAtLeast(10.dp)
                else -> 10.dp
            }
            val availableWidthDp = (maxWidth - sideSpacerWidth * 2).coerceAtLeast(40.dp)

            // Ensure at least 13 digits (or current length if greater) fit comfortably within available width
            val targetDigitsToFit = maxOf(number.length, if (number.length > 6) 13 else 6)
            val maxSafeFontSize = (availableWidthDp.value / (targetDigitsToFit * 0.58f * combinedScale)).coerceAtLeast(11f)

            val targetFontSize = minOf(baseFontSize * progressiveFactor, maxSafeFontSize).coerceAtLeast(11f)
            val animatedFontSize by animateFloatAsState(
                targetValue = targetFontSize,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                label = "dialpadFontSize"
            )

            val textStyle = MaterialTheme.typography.displaySmall.copy(
                fontSize   = (animatedFontSize * fontScale).sp,
                fontWeight = FontWeight.Light
            )

            if (number.isEmpty() || stableChars.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(with(density) { (textStyle.fontSize.toDp() * 1.4f).coerceIn(40.dp, 58.dp) })
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onLongPress = { onLongPress() }
                            ) { onCursorPositionChange(0) }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(with(density) { (textStyle.fontSize.toDp() * 0.95f).coerceAtLeast(20.dp) })
                            .graphicsLayer { this.alpha = cursorAlpha }
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp))
                    )
                }
            } else {
                val listState = rememberLazyListState()
                LaunchedEffect(stableChars.size, cursorPosition) {
                    if (stableChars.isNotEmpty()) {
                        val target = (cursorPosition + 1).coerceIn(0, stableChars.size + 1)
                        listState.animateScrollToItem(target)
                    }
                }
                LazyRow(
                    state = listState,
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment     = Alignment.CenterVertically,
                    userScrollEnabled     = number.length > 12,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Leading spacer matching the trailing tap zone's width below, so the digits (and the
                    // cursor) are actually centered in the box instead of being pulled off-center by an
                    // unbalanced zone that only exists on the trailing side.
                    item(key = "leading_cursor_area") {
                        Box(modifier = Modifier.width(sideSpacerWidth))
                    }
                    itemsIndexed(
                        items = stableChars,
                        key   = { _, pair -> pair.first }
                    ) { index, pair ->
                        var appeared by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { appeared = true }

                        val offsetY by animateDpAsState(
                            targetValue  = if (appeared) 0.dp else 28.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                            label = "charOffY"
                        )
                        val alpha by animateFloatAsState(
                            targetValue  = if (appeared) 1f else 0f,
                            animationSpec = tween(220, easing = FastOutSlowInEasing),
                            label = "charAlpha"
                        )
                        val scale by animateFloatAsState(
                            targetValue  = if (appeared) 1f else 0.7f,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                            label = "charScale"
                        )

                        Box(contentAlignment = Alignment.CenterStart) {
                            // A thin blinking bar rendered just before this character when the cursor sits
                            // here, so it visually sits between the two adjacent digits.
                            if (clampedCursor == index) {
                                Box(
                                    modifier = Modifier
                                        .offset(x = (-2).dp)
                                        .width(2.5.dp)
                                        .height(with(density) { (textStyle.fontSize.toDp() * 0.95f).coerceAtLeast(18.dp) })
                                        .align(Alignment.CenterStart)
                                        .graphicsLayer { this.alpha = cursorAlpha }
                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp))
                                )
                            }
                            Text(
                                text     = pair.second.toString(),
                                style    = textStyle,
                                color    = textColor,
                                modifier = Modifier
                                    .animateItem(
                                        placementSpec  = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                                        fadeInSpec     = tween(240, easing = FastOutSlowInEasing),
                                        fadeOutSpec    = tween(180, easing = FastOutLinearInEasing)
                                    )
                                    .offset(y = offsetY)
                                    .alpha(alpha)
                                    .scale(scale)
                                    .pointerInput(pair.first) {
                                        detectTapGestures(
                                            onLongPress = { onLongPress() }
                                        ) { tapOffset ->
                                            // Tapping the left half of a digit places the cursor before it,
                                            // the right half places it after — like a normal text field.
                                            val newPos = if (tapOffset.x < size.width / 2f) index else index + 1
                                            onCursorPositionChange(newPos)
                                        }
                                    }
                            )
                        }
                    }
                    // Trailing tap target so the user can move the cursor to the very end even when there's
                    // no character there (e.g. an empty number, or after the last digit).
                    item(key = "trailing_cursor_area") {
                        Box(
                            modifier = Modifier
                                .width(sideSpacerWidth)
                                .height(with(density) { (textStyle.fontSize.toDp() * 1.4f).coerceIn(40.dp, 58.dp) })
                                .pointerInput(stableChars.size) {
                                    detectTapGestures(
                                        onLongPress = { onLongPress() }
                                    ) { onCursorPositionChange(stableChars.size) }
                                },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (clampedCursor == stableChars.size) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(with(density) { (textStyle.fontSize.toDp() * 0.95f).coerceAtLeast(18.dp) })
                                        .graphicsLayer { this.alpha = cursorAlpha }
                                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(1.dp))
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

object T9Matcher {
    fun convertNameToT9(name: String): String = convertTextToT9Digits(name)
}

private fun buildDtmfSoundPool(context: Context): SoundPool {
    val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    return SoundPool.Builder().setMaxStreams(1).setAudioAttributes(attributes).build()
}

private fun playDtmf(context: Context, key: String, soundPool: SoundPool, prefs: PreferenceManager) {
    val style = DialpadToneStyle.fromKey(prefs.getString(PreferenceManager.KEY_DIALPAD_TONE_STYLE, DialpadToneStyle.STANDARD.key))
    DialpadTonePlayer.play(context, key, style)
}

@Composable
private fun FadeScaleBox(visible: Boolean, content: @Composable () -> Unit) {
    Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
        AnimatedVisibility(visible = visible, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
            content()
        }
    }
}

/**
 * A backspace button that — unlike [FadeScaleBox]-wrapped actions — stays in the composition at
 * all times. [FadeScaleBox] fully removes/re-adds its content via AnimatedVisibility, which means
 * a tap that lands during the fade-out/fade-in transition (e.g. while rapidly deleting digits)
 * can be dropped because the hit target is mid-animation-out of the tree. Here the button is
 * always present and always hit-testable; only its visual alpha/scale animate, and the action
 * itself is simply a no-op once the number is empty — so every tap reliably registers.
 */
@Composable
private fun BackspaceActionButton(
    number: String,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    size: Dp = 64.dp,
    isLarge: Boolean = false,
    maxCustomHeight: Dp = 92.dp
) {
    val hasContent = number.isNotEmpty()
    val alpha by animateFloatAsState(if (hasContent) 1f else 0f, animationSpec = tween(120), label = "BackspaceAlpha")
    val scale by animateFloatAsState(if (hasContent) 1f else 0.7f, animationSpec = tween(120), label = "BackspaceScale")
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer { this.alpha = alpha; scaleX = scale; scaleY = scale },
        contentAlignment = Alignment.Center
    ) {
        DialerActionExpressive(
            onLongClick = { if (hasContent) onClear() },
            onClick = { if (hasContent) onBackspace() },
            icon = Icons.Default.Backspace,
            contentDescription = "Backspace",
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(size),
            isLarge = isLarge,
            maxCustomHeight = maxCustomHeight
        )
    }
}
