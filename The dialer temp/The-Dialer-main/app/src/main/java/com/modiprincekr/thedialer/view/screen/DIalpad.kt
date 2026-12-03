package com.modiprincekr.thedialer.view.screen

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.provider.ContactsContract
import android.telecom.TelecomManager
import android.net.Uri
import android.widget.Toast
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContactPhone
import androidx.compose.material.icons.outlined.PhoneCallback
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import com.modiprincekr.thedialer.view.components.LocalDisableAvatarRotation
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import com.modiprincekr.thedialer.view.components.AnimatedTypingOutlinedTextField
import com.modiprincekr.thedialer.view.components.textAnimEasing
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
import android.view.WindowManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.NavController
import com.modiprincekr.thedialer.controller.CallLogViewModel
import com.modiprincekr.thedialer.controller.ContactsViewModel
import com.modiprincekr.thedialer.controller.util.FakeCallManager
import com.modiprincekr.thedialer.controller.util.DialpadToneStyle
import com.modiprincekr.thedialer.controller.util.DialpadTonePlayer
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.controller.util.makeCall
import com.modiprincekr.thedialer.controller.util.normalizeNumberDigits
import com.modiprincekr.thedialer.controller.util.getWhatsAppIcon
import com.modiprincekr.thedialer.controller.util.getTelegramIcon
import com.modiprincekr.thedialer.controller.util.isAnyPackageInstalled
import com.modiprincekr.thedialer.controller.util.isTelegramInstalled
import com.modiprincekr.thedialer.controller.util.WHATSAPP_PACKAGES
import com.modiprincekr.thedialer.controller.util.openWhatsAppChat
import com.modiprincekr.thedialer.controller.util.openTelegramChat
import com.modiprincekr.thedialer.controller.util.startWhatsAppVoiceCall
import com.modiprincekr.thedialer.controller.util.startWhatsAppVideoCall
import com.modiprincekr.thedialer.controller.util.startTelegramVoiceCall
import com.modiprincekr.thedialer.controller.util.startTelegramVideoCall
import com.modiprincekr.thedialer.controller.util.numbersLikelyMatch
import com.modiprincekr.thedialer.controller.util.placeCallHonoringContactSim
import com.modiprincekr.thedialer.view.components.AppQuickActionsDialog
import com.modiprincekr.thedialer.view.components.AddContactChoiceDialog
import com.modiprincekr.thedialer.view.components.SelectExistingContactDialog
import com.modiprincekr.thedialer.modal.data.Contact
import com.ramcosta.composedestinations.generated.destinations.ContactEditScreenDestination
import com.modiprincekr.thedialer.view.components.CallChatViaOverlay
import com.modiprincekr.thedialer.controller.UssdRepository
import com.modiprincekr.thedialer.controller.UssdCategory
import com.modiprincekr.thedialer.controller.UssdCodeItem
import androidx.compose.material.icons.outlined.Numbers
import androidx.compose.material.icons.rounded.Call
import com.modiprincekr.thedialer.modal.data.RecordingItem
import com.modiprincekr.thedialer.modal.data.CallLogEntry
import com.modiprincekr.thedialer.view.components.CallLogTile
import com.modiprincekr.thedialer.view.components.SimCardNotchShape
import com.modiprincekr.thedialer.view.components.SimPickerDialog
import com.modiprincekr.thedialer.controller.util.getPhoneAccountForSimSlot
import com.modiprincekr.thedialer.view.components.TopBar
import com.modiprincekr.thedialer.view.components.RivoDropdownMenu
import com.modiprincekr.thedialer.view.components.RivoDropdownMenuItem
import com.modiprincekr.thedialer.view.components.getSearchFilterState
import com.modiprincekr.thedialer.view.components.tiles.SingleTile
import com.modiprincekr.thedialer.view.components.tiles.TileGroup
import com.modiprincekr.thedialer.controller.util.SearchHistoryManager
import com.modiprincekr.thedialer.view.components.SearchHistorySection
import com.modiprincekr.thedialer.view.screen.settings.AddMode
import com.modiprincekr.thedialer.view.screen.settings.FakeCallAddSheet
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.HiddenContactsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import java.util.Locale
import com.modiprincekr.thedialer.liquidglass.drawBackdrop
import com.modiprincekr.thedialer.liquidglass.drawPlainBackdrop
import com.modiprincekr.thedialer.liquidglass.effects.lens
import com.modiprincekr.thedialer.liquidglass.effects.colorControls
import com.modiprincekr.thedialer.liquidglass.highlight.Highlight
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import kotlinx.coroutines.CancellationException
import com.modiprincekr.thedialer.liquidglass.backdrops.rememberLayerBackdrop
import com.modiprincekr.thedialer.liquidglass.backdrops.layerBackdrop
import com.modiprincekr.thedialer.liquidglass.LocalLiquidGlassBackdrop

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
    data class Alternate(val item: com.modiprincekr.thedialer.modal.data.AlternateNumber) : DialpadExtraResult()
    data class Recording(val item: RecordingItem) : DialpadExtraResult()
    data class ContactNote(val note: com.modiprincekr.thedialer.controller.util.NoteEntry) : DialpadExtraResult()
    data class RecordingNote(val item: RecordingItem) : DialpadExtraResult()
}

private fun extraResultKey(extra: DialpadExtraResult): String = when (extra) {
    is DialpadExtraResult.NonContact -> "nc_${extra.entry.callIds.firstOrNull() ?: extra.entry.date}_${extra.entry.number}"
    is DialpadExtraResult.Alternate -> "alt_${extra.item.id}_${extra.item.phoneNumber}"
    is DialpadExtraResult.Recording -> "rec_${extra.item.uri}_${extra.item.phoneNumber}"
    is DialpadExtraResult.ContactNote -> "note_${extra.note.phoneNumber}_${extra.note.file.name}"
    is DialpadExtraResult.RecordingNote -> "recnote_${extra.item.uri}_${extra.item.phoneNumber}"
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
    when (result) {
        is DialpadExtraResult.NonContact -> SingleTile(
            title = result.entry.name?.ifEmpty { result.entry.number } ?: result.entry.number,
            subtitle = if (result.entry.name.isNullOrEmpty() || result.entry.name == result.entry.number) null else result.entry.number,
            icon = Icons.Default.Person,
            phoneNumber = result.entry.number,
            onAvatarClick = { onOpenContactInfo(result.entry.number) },
            onClick = { onCallNumber(result.entry.number) }
        )
        is DialpadExtraResult.Alternate -> SingleTile(
            title = result.item.name,
            subtitle = "${result.item.phoneNumber} • ${result.item.categoryTag}",
            icon = Icons.Outlined.ContactPhone,
            phoneNumber = result.item.phoneNumber,
            titleTrailing = {
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(
                        text = "Alt",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            },
            onAvatarClick = { onCallNumber(result.item.phoneNumber) },
            onClick = { onCallNumber(result.item.phoneNumber) }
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
    CompositionLocalProvider(LocalDisableAvatarRotation provides true) {
        recentLogs.forEachIndexed { index, log ->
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Destination<RootGraph>
@Composable
fun DialPadScreen(
    navController: NavController,
    navigator: DestinationsNavigator,
    initialNumber: String? = null
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { true }
    )
    val sheetScope = rememberCoroutineScope()

    // See DialPadContent's `closing` param doc — flipping this (rather than clearing focus from
    // out here) is what actually reaches the search field's real focus manager, since the sheet
    // renders in its own separate Dialog window.
    var dialpadClosing by remember { mutableStateOf(false) }
    // Catch a swipe-down or scrim-tap dismiss the moment the drag/tap decides to close the sheet
    // (sheetState.targetValue flips to Hidden), not only once onDismissRequest fires after the
    // sheet's own hide animation has already finished playing — otherwise the search field keeps
    // its focus and the keyboard stays up for that whole animation before finally hiding, which is
    // exactly the "sometimes" glitch (X button / back already set dialpadClosing immediately and
    // don't have this gap; only swipe/scrim-tap went through the delayed onDismissRequest path).
    //
    // sheetState.targetValue actually starts at Hidden too, for the single frame before the sheet's
    // own internal LaunchedEffect calls show() to open it — so naively treating "target == Hidden"
    // as "closing" misfired on that very first frame and permanently blocked the search field from
    // ever focusing (via DialPadContent's `closing`-gated focusProperties) even on a fresh open.
    // hasOpenedOnce guards against that: we only start treating a Hidden target as a real close
    // once the sheet has actually reached a non-Hidden target at least once first.
    var hasOpenedOnce by remember { mutableStateOf(false) }
    LaunchedEffect(sheetState) {
        snapshotFlow { sheetState.targetValue }.collect { target ->
            if (target != SheetValue.Hidden) {
                hasOpenedOnce = true
            } else if (hasOpenedOnce) {
                dialpadClosing = true
            }
        }
    }

    // Lock the window so the keyboard never pushes the bottom sheet up.
    // WindowCompat.setDecorFitsSystemWindows(false) in MainActivity normally causes
    // the sheet to resize with the IME; overriding softInputMode here prevents that.
    val view = LocalView.current
    val isDarkTheme = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    DisposableEffect(isDarkTheme) {
        val activity = view.context as? Activity
        val window = activity?.window
        val prevMode = window?.attributes?.softInputMode ?: 0
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)
        if (!isDarkTheme && window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
            window.statusBarColor = android.graphics.Color.WHITE
            window.navigationBarColor = android.graphics.Color.WHITE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
        }
        onDispose {
            window?.setSoftInputMode(prevMode)
            if (!isDarkTheme && window != null) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = !isDarkTheme
                controller.isAppearanceLightNavigationBars = !isDarkTheme
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
            }
        }
    }

    // ModalBottomSheet.animateTo(targetValue, animationSpec) is internal, so we can't hand it a
    // custom spec to slow down its own animation. Instead we drive a manual slide + scrim fade
    // over the sheet content ourselves — slow and smooth — then finish the real dismiss/
    // navigation once that completes. Animating the scrim's alpha down alongside the slide (not
    // just translating the content) avoids the dim background cutting out abruptly the instant
    // the Dialog is torn down at the end, leaving the same (quicker) swipe-to-dismiss untouched.
    val closeProgress = remember { Animatable(0f) }
    val slowSlideSpec = tween<Float>(durationMillis = 150, easing = FastOutLinearInEasing)
    // Fixed dp offsets don't clear the screen on taller devices, so the sheet gets torn down
    // mid-slide and appears to vanish abruptly. Basing it on the actual screen height (plus a
    // buffer for the status/nav bars) guarantees it's fully off-screen before removal.
    val dialpadConfiguration = LocalConfiguration.current
    val slideDistance = dialpadConfiguration.screenHeightDp.dp + 150.dp

    // ModalBottomSheet fires onDismissRequest itself once sheetState reaches Hidden (e.g. after
    // a swipe-down completes). Without this guard, that auto-fire would also call navigateUp()
    // right after we navigate forward to Contact Info, popping DialPadScreen off the back stack —
    // so pressing back from Contact Info would skip past the dialpad entirely instead of
    // returning to it.
    var didNavigateAway by remember { mutableStateOf(false) }

    fun finishDismiss() {
        if (!didNavigateAway) {
            didNavigateAway = true
            if (navController.currentDestination?.route?.contains("dial_pad_screen") == true) {
                navigator.navigateUp()
            }
        }
    }

    // Used by swipe-down / scrim tap / predictive back — sheetState has already played its own
    // (quicker) hide animation by the time onDismissRequest fires, so just finish up.
    fun animateDismiss() {
        if (didNavigateAway) return
        dialpadClosing = true
        finishDismiss()
    }

    // Used by the X button — plays our own slow, smooth slide-down instead of relying on the
    // sheet's quicker default.
    fun closeWithSlowAnimation() {
        if (didNavigateAway) return
        dialpadClosing = true
        sheetScope.launch {
            closeProgress.animateTo(1f, slowSlideSpec)
        }.invokeOnCompletion {
            finishDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = { animateDismiss() },
        sheetState = sheetState,
        // The default containerColor/shape/dragHandle paint their own background surface that
        // sits BEHIND whatever we put in the content slot below. Animating only our content with
        // Modifier.offset moved the buttons/text but left that background surface fixed in
        // place, so the background appeared static while only the elements slid down. Making the
        // sheet itself fully transparent and drawing our own background + handle inside the
        // offset Box (below) means the background now moves together with the content as one
        // unit during the slide.
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (!isDarkTheme) Color(0xFFFFFFFF) else Color.Transparent,
        tonalElevation = 0.dp,
        // No dim behind the sheet.
        scrimColor = Color.Transparent,
        // Stop the sheet from reserving its own system-bar inset padding around the content —
        // that reserved space stayed transparent once containerColor became Transparent, showing
        // as a gap between the sheet's visible bottom and the actual screen edge. We apply the
        // navigation-bar inset ourselves inside the Surface below instead, so the background
        // extends all the way to the screen edge and only the content is padded above it.
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = null
    ) {
        val prefs = koinInject<PreferenceManager>()
        val themeMode = remember(prefs.settingsChanged.collectAsState().value) {
            prefs.getString(PreferenceManager.KEY_THEME_MODE, "auto") ?: "auto"
        }
        val sheetView = LocalView.current
        SideEffect {
            var parent = sheetView.parent
            var dialogWindow: android.view.Window? = null
            while (parent != null) {
                if (parent is DialogWindowProvider) {
                    dialogWindow = parent.window
                    break
                }
                parent = parent.parent
            }
            val targetWindow = dialogWindow ?: (sheetView.context as? Activity)?.window
            if (!isDarkTheme && targetWindow != null) {
                val controller = WindowCompat.getInsetsController(targetWindow, targetWindow.decorView)
                controller.isAppearanceLightStatusBars = true
                controller.isAppearanceLightNavigationBars = true
                targetWindow.statusBarColor = android.graphics.Color.WHITE
                targetWindow.navigationBarColor = android.graphics.Color.WHITE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    targetWindow.isStatusBarContrastEnforced = false
                    targetWindow.isNavigationBarContrastEnforced = false
                }
            }
        }
        val sheetScreenHeight = dialpadConfiguration.screenHeightDp.dp
        com.modiprincekr.thedialer.view.theme.ProvideScaledDensity(prefs = prefs) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = sheetScreenHeight)
                    .fillMaxHeight()
                    .offset(y = slideDistance * closeProgress.value)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(if (!isDarkTheme) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.surface)
            ) {
                val predictiveBackEnabled = remember(prefs.settingsChanged.collectAsState().value) {
                    prefs.getBoolean(PreferenceManager.KEY_PREDICTIVE_BACK_GESTURE, true)
                }
                if (predictiveBackEnabled) {
                    PredictiveBackHandler(enabled = !dialpadClosing && !didNavigateAway) { progressFlow ->
                        try {
                            progressFlow.collect { backEvent ->
                                closeProgress.snapTo(backEvent.progress * 0.45f)
                            }
                            dialpadClosing = true
                            closeProgress.animateTo(1f, slowSlideSpec)
                            finishDismiss()
                        } catch (e: CancellationException) {
                            dialpadClosing = false
                            closeProgress.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                        }
                    }
                } else {
                    BackHandler(enabled = !dialpadClosing && !didNavigateAway) { closeWithSlowAnimation() }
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
                    targetValue = if (!isDarkTheme) {
                        if (isDraggingHandle) Color(0xFF1F1F1F) else Color(0xFF74777F).copy(alpha = 0.4f)
                    } else {
                        if (isDraggingHandle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    },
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

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (!isDarkTheme) Color(0xFFFFFFFF) else Color.Transparent)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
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
                        Box(
                            modifier = Modifier
                                .size(width = handleWidth, height = handleHeight)
                                .background(handleColor, RoundedCornerShape(percent = 50))
                        )
                    }
                    DialPadContent(
                        initialNumber = initialNumber,
                        navigator = navigator,
                        onDismiss = { closeWithSlowAnimation() },
                        closing = dialpadClosing,
                        // Because this screen's content is a ModalBottomSheet (its own Dialog window), the
                        // NavHost's normal slide/fade destination transition can't visually animate it — a
                        // Dialog window ignores the parent's transition offsets. So instead of navigating
                        // immediately (which just swapped destinations with no visible motion), we play our
                        // own slow, smooth slide-down first, then navigate once it's finished — giving
                        // Contact Info a gentle reveal instead of popping in instantly.
                        onNavigateToContact = { contactId, phoneNumber ->
                            didNavigateAway = true
                            navigator.navigate(ContactDetailsScreenDestination(contactId = contactId, phoneNumber = phoneNumber))
                        }
                    )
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
    val settingsState by prefs.settingsChanged.collectAsState()
    val themeMode = remember(settingsState) { prefs.getString(PreferenceManager.KEY_THEME_MODE, "auto") ?: "auto" }
    val isWhiteMode = themeMode == "white"
    // Settings → App Settings → Call Settings → "Direct Call on Tap". When off, tapping a
    // search-result row (saved contact or non-contact) should open Contact Info instead of
    // placing a call directly — same behaviour Recents/Favorites already apply.
    val directCallOnTap = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_DIRECT_CALL_ON_TAP, true) }
    // Settings → App Settings → Appearance → "Dialpad Memory". When on (default), the typed
    // number survives the Dialpad being closed or a call being placed. When off, the Dialpad is
    // wiped clean in both of those cases.
    val dialpadMemoryEnabled = remember(settingsState) { prefs.getBoolean(PreferenceManager.KEY_DIALPAD_MEMORY, true) }
    val dialpadHeightScale = remember(settingsState) { prefs.getDialpadHeightScale() }
    val dialpadButtonStyle = remember(settingsState) { prefs.getDialpadButtonStyle() }
    val dialpadBgType = remember(settingsState) { prefs.getDialpadBgType() }
    val dialpadBgUri = remember(settingsState) { prefs.getDialpadBgUri() }
    val dialpadBgOpacity = remember(settingsState) { prefs.getDialpadBgOpacity() }

    val allContacts by contactsVM.allContacts.collectAsState()
    fun navigateToContact(contactId: String? = null, phoneNumber: String? = null) {
        if (onNavigateToContact != null) onNavigateToContact(contactId, phoneNumber)
        else navigator?.navigate(ContactDetailsScreenDestination(contactId = contactId, phoneNumber = phoneNumber))
    }
    var number by remember(initialNumber) {
        mutableStateOf(initialNumber ?: if (dialpadMemoryEnabled) DialpadDraftHolder.pendingNumber else "")
    }
    var isDialpadExpanded by rememberSaveable { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        isDialpadExpanded = true
    }
    LaunchedEffect(initialNumber) {
        if (!initialNumber.isNullOrEmpty()) {
            isDialpadExpanded = true
        }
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
    var cursorPosition by remember(initialNumber) { mutableIntStateOf(number.length) }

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

    val isUssdQuery = number.startsWith("*") || number.startsWith("#")
    val settingsVer by prefs.settingsChanged.collectAsState()
    val matchingUssdCodes = remember(number, settingsVer) {
        if (isUssdQuery) UssdRepository.getMatchingCodes(context, prefs, number) else emptyList()
    }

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
                    Text("OK")
                }
            },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
        )
    }
    var searchQuery by remember { mutableStateOf("") }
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
    DisposableEffect(isDark, view) {
        val window = (view.context as? Activity)?.window
        if (!isDark && window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
            window.statusBarColor = android.graphics.Color.WHITE
            window.navigationBarColor = android.graphics.Color.WHITE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
            }
        }
        onDispose {
            if (!isDark && window != null) {
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                window.navigationBarColor = android.graphics.Color.TRANSPARENT
            }
        }
    }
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
    val extraSearchResults = remember(searchQuery, number, callLogsForSearch, searchFilterState) {
        val q = searchQuery.trim()
        val numberQuery = number.trim()
        val effectiveQuery = q.ifEmpty { numberQuery }
        if (effectiveQuery.isEmpty()) emptyList()
        else {
            val results = mutableListOf<DialpadExtraResult>()
            if (searchFilterState.nonContacts) {
                val seen = LinkedHashMap<String, CallLogEntry>()
                callLogsForSearch.asSequence()
                    .filter { it.contactId.isNullOrBlank() }
                    .forEach { entry ->
                        val key = normalizeNumberDigits(entry.number).filter { it.isDigit() }.takeLast(9)
                            .ifBlank { entry.number }
                        seen.putIfAbsent(key, entry)
                    }
                seen.values.filter { entry ->
                    entry.number.replace(" ", "").contains(effectiveQuery.replace(" ", "")) ||
                            (q.isNotEmpty() && entry.isCallerIdName && (entry.name?.contains(q, ignoreCase = true) == true))
                }.take(3).forEach { results.add(DialpadExtraResult.NonContact(it)) }
            }
            val altResults = com.modiprincekr.thedialer.controller.util.AlternateNumberRepository.search(context, effectiveQuery)
            altResults.take(3).forEach { results.add(DialpadExtraResult.Alternate(it)) }
            // Notes and call recordings are intentionally excluded from the dialpad's search
            // list — it only ever shows contacts, phone numbers, or unknown (non-contact)
            // numbers. Notes/recordings still show up in the dedicated Search screen.
            results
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

    val clipText = remember {
        try {
            clipboard.getText()?.text?.filter { it.isDigit() || it == '+' || it == '*' || it == '#' } ?: ""
        } catch (_: Throwable) {
            ""
        }
    }
    var showClipboardBanner by remember { mutableStateOf(clipText.length in 7..15) }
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

    // Search results from search bar
    val searchResults by remember(searchQuery, number, allContacts, t9Enabled, searchFilterState) {
        derivedStateOf {
            val q = searchQuery.trim()
            val n = number
            if (!searchFilterState.contacts) emptyList()
            else {
                val hiddenIdsRaw = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: ""
                val hiddenIds = if (hiddenIdsRaw.isBlank()) emptySet() else hiddenIdsRaw.split(",").filter { it.isNotBlank() }.toSet()
                val contactsToSearch = if (hiddenIds.isEmpty()) allContacts else allContacts.filter { it.id !in hiddenIds }

                when {
                    q.isNotEmpty() -> contactsToSearch.filter { c ->
                        c.name.contains(q, ignoreCase = true) ||
                        c.phoneNumbers.any { it.contains(q) }
                    }.take(5)
                    n.isNotEmpty() -> contactsToSearch.filter { contact ->
                        val matchesNumber = contact.phoneNumbers.any { it.replace(" ", "").contains(n) }
                        val matchesName = if (t9Enabled) {
                            val t9Name = T9Matcher.convertNameToT9(contact.name)
                            t9Name.contains(n)
                        } else false
                        matchesNumber || matchesName
                    }.take(3)
                    else -> emptyList()
                }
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
            // "SAR information" doesn't have one stable intent action across all OEMs/OS
            // versions the way IMEI does, so try the couple of known ones first and fall
            // back to the general device-info settings screen (still a real system menu,
            // not a failed call) if none of them resolve on this device.
            val sarActions = listOf(
                "android.settings.SAR_INFORMATION",
                "android.settings.RF_EXPOSURE_SETTINGS",
                android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS
            )
            for (action in sarActions) {
                try {
                    context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    break
                } catch (_: Exception) { /* try next action */ }
            }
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


    fun initiateCall(num: String) {
        val cleanNum = num.trim()
        if (cleanNum.isEmpty() || cleanNum == "Unknown") return
        // Check Contacts Hider secret code first
        val secretCode = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_CODE, "") ?: ""
        if (secretCode.isNotEmpty() && cleanNum == secretCode) {
            replaceNumber("")
            navigator?.navigate(HiddenContactsScreenDestination)
            return
        }
        // MMI/USSD codes (*#06#, *#*#4636#*#*, *21*1234#, *124#, ##002#, etc.) are handled
        // by processSecretCodeIfNeeded which uses telecomManager.placeCall() with the raw URI
        // for proper carrier-stack routing without looping back to this app.
        if (processSecretCodeIfNeeded(cleanNum)) {
            replaceNumber("")
            return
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

    fun handleSpeedDial(digit: String) {
        if (digit == "1") {
            val vmNum = prefs.getVoicemailNumber(context)
            if (!vmNum.isNullOrBlank()) {
                initiateCall(vmNum)
            } else {
                Toast.makeText(context, "No voicemail set", Toast.LENGTH_SHORT).show()
                speedDialKeyForDialog = "1"
                showNoSpeedDialDialog = true
            }
            return
        }
        val speedDialNum = prefs.getSpeedDialNumber(digit)
        if (!speedDialNum.isNullOrBlank()) {
            initiateCall(speedDialNum)
        } else {
            Toast.makeText(context, "No speed dial set", Toast.LENGTH_SHORT).show()
            speedDialKeyForDialog = digit
            showNoSpeedDialDialog = true
        }
    }

    fun initiateCallWithSim(num: String, simSlotIndex: Int) {
        val cleanNum = num.trim()
        if (cleanNum.isEmpty() || cleanNum == "Unknown") return
        val secretCode = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_CODE, "") ?: ""
        if (secretCode.isNotEmpty() && cleanNum == secretCode) {
            replaceNumber("")
            navigator?.navigate(HiddenContactsScreenDestination)
            return
        }
        if (processSecretCodeIfNeeded(cleanNum)) {
            replaceNumber("")
            return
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
            title = { Text(if (isVoicemail) "Voicemail" else "Speed Dial") },
            text = { Text(if (isVoicemail) "No voicemail number configured for key 1." else "No speed dial set for key $digit.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNoSpeedDialDialog = false
                        showSpeedDialAssignDialog = true
                    }
                ) {
                    Text(if (isVoicemail) "Assign Number" else "Assign Contact")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showNoSpeedDialDialog = false
                        speedDialKeyForDialog = null
                    }
                ) {
                    Text("Cancel")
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
                        Toast.makeText(context, "Speed dial for key $assignDigit set to ${contact.name}", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Selected contact has no phone number", Toast.LENGTH_SHORT).show()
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
            title = { Text("Choose Number for ${contact.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    contact.phoneNumbers.forEach { numOption ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    pendingSpeedDialContactForNumberChoice = null
                                    prefs.setSpeedDial(assignDigit, numOption, contact.name)
                                    Toast.makeText(context, "Speed dial for key $assignDigit set to ${contact.name}", Toast.LENGTH_SHORT).show()
                                    speedDialKeyForDialog = null
                                }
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
                    Text("Cancel")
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

    CompositionLocalProvider(LocalDensity provides dialpadDensity) {
        if (isLandscape) {
            // Landscape: side-by-side layout — left=search+search results, right=dialpad keys+number+actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(if (!isDark) Color(0xFFFFFFFF) else Color.Transparent),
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
                                text = "Search contacts...",
                                color = if (!isDark) Color(0xFF74777F) else dialpadSearchBarPlaceholder,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (!isDark) Color(0xFFE2E3E6) else Color.Transparent, CircleShape)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        null,
                                        tint = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = if (!isDark) Color(0xFF1A1A1C) else dialpadSearchBarFg,
                            unfocusedTextColor = if (!isDark) Color(0xFF1A1A1C) else dialpadSearchBarFg,
                            focusedContainerColor = if (!isDark) Color(0xFFF2F3F5) else dialpadSearchBarBg,
                            unfocusedContainerColor = if (!isDark) Color(0xFFF2F3F5) else dialpadSearchBarBg,
                            focusedBorderColor = if (!isDark) Color.Transparent else (if (isSaturatedBackground) dialpadSearchBarBorder else MaterialTheme.colorScheme.primary),
                            unfocusedBorderColor = if (!isDark) Color.Transparent else dialpadSearchBarBorder,
                            focusedLeadingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                            unfocusedLeadingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                            focusedTrailingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                            unfocusedTrailingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                            focusedPlaceholderColor = if (!isDark) Color(0xFF74777F) else dialpadSearchBarPlaceholder,
                            unfocusedPlaceholderColor = if (!isDark) Color(0xFF74777F) else dialpadSearchBarPlaceholder,
                            cursorColor = if (!isDark) Color(0xFF1A1A1C) else (if (isSaturatedBackground) dialpadSearchBarFg else MaterialTheme.colorScheme.primary)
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
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close dialpad",
                                tint = if (!isDark) Color(0xFF1F1F1F) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Number display — below search bar (centered, clean, no cross button beside it)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (number.isNotEmpty())
                                if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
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
                        onCursorPositionChange = { cursorPosition = it }
                    )
                }

                // Scrollable container for search results / call logs / action chips
                val leftScrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .heightIn(max = configuration.screenHeightDp.dp)
                        .verticalScroll(leftScrollState),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedVisibility(
                        visible = isUssdQuery && matchingUssdCodes.isNotEmpty(),
                        enter = fadeIn(tween(160)) +
                                expandVertically(tween(200, easing = FastOutSlowInEasing)),
                        exit  = fadeOut(tween(110)) +
                                shrinkVertically(tween(150, easing = FastOutLinearInEasing))
                    ) {
                        UssdDialpadSuggestions(
                            matchingCodes = matchingUssdCodes,
                            onSelectCode = { item ->
                                replaceNumber(item.code)
                                UssdRepository.executeCode(context, item.code)
                            }
                        )
                    }

                    // Search results
                    val showResultsPanelLandscape = if (isUssdQuery) false else if (isSearching) {
                        searchResults.isNotEmpty() || extraSearchResults.isNotEmpty()
                    } else {
                        showCallLogsInDialpadSearchList && recentCallLogs.isNotEmpty()
                    }
                    AnimatedVisibility(
                        visible = showResultsPanelLandscape,
                        enter = fadeIn(tween(160)) +
                                expandVertically(tween(200, easing = FastOutSlowInEasing)),
                        exit  = fadeOut(tween(110)) +
                                shrinkVertically(tween(150, easing = FastOutLinearInEasing))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerLow)
                                .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy))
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
                                    .using(
                                        SizeTransform(
                                            clip = false,
                                            sizeAnimationSpec = { _, _ ->
                                                spring(
                                                    stiffness = Spring.StiffnessMediumLow,
                                                    dampingRatio = Spring.DampingRatioNoBouncy
                                                )
                                            }
                                        )
                                    )
                                },
                                label = "DialpadResultsSwitchAnimationLandscape",
                                modifier = Modifier.fillMaxWidth()
                            ) { searching ->
                                if (searching) {
                                    AnimatedContent(
                                        targetState = searchResults to extraSearchResults,
                                        transitionSpec = {
                                            (fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                                             slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 6 } +
                                             expandVertically(tween(380, easing = FastOutSlowInEasing), expandFrom = Alignment.Top))
                                            .togetherWith(
                                                fadeOut(tween(220, easing = FastOutLinearInEasing)) +
                                                shrinkVertically(tween(220, easing = FastOutLinearInEasing), shrinkTowards = Alignment.Top)
                                            )
                                            .using(
                                                SizeTransform(
                                                    clip = false,
                                                    sizeAnimationSpec = { _, _ ->
                                                        spring(
                                                            stiffness = Spring.StiffnessMediumLow,
                                                            dampingRatio = Spring.DampingRatioNoBouncy
                                                        )
                                                    }
                                                )
                                            )
                                        },
                                        label = "DialpadSearchResultsItemsAnimationLandscape",
                                        modifier = Modifier.fillMaxWidth()
                                    ) { (contacts, extras) ->
                                        CompositionLocalProvider(LocalDisableAvatarRotation provides true) {
                                            Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                        ) {
                                            contacts.forEach { contact ->
                                                val primaryNum = prefs.getContactDefaultNumber(contact.id)?.takeIf { it in contact.phoneNumbers }
                                                val contactNum = primaryNum ?: contact.phoneNumbers.firstOrNull()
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
                                            }
                                            extras.forEach { extra ->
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
                                            }
                                        }
                                        }
                                    }
                                } else if (showCallLogsInDialpadSearchList) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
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

                    // Create contact / Add to contact chips when number entered & not searching
                    AnimatedVisibility(
                        visible = number.isNotEmpty() && !isUssdQuery && searchResults.isEmpty() && extraSearchResults.isEmpty() && searchQuery.isEmpty(),
                        enter = fadeIn(tween(160)) + expandVertically(tween(200, easing = FastOutSlowInEasing)),
                        exit = fadeOut(tween(110)) + shrinkVertically(tween(150, easing = FastOutLinearInEasing))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val intent = Intent(Intent.ACTION_INSERT).apply {
                                            type = ContactsContract.RawContacts.CONTENT_TYPE
                                            putExtra(ContactsContract.Intents.Insert.PHONE, number)
                                        }
                                        context.startActivity(intent)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Create contact", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showSelectExistingContactDialog = true
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Default.Person, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add to contact", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                        }
                    }
                }
            }

            // Right panel: dialpad keys + action buttons below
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
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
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

                    // Vertical row spacing and row height
                    val rowSpacing = 4.dp
                    val calculatedKeyH = ((availableH - (4f * rowSpacing.value)) / 5f).coerceIn(40f, 66f)
                    val keyHeight = calculatedKeyH.dp
                    val scaleFactor = (calculatedKeyH / 46f).coerceIn(0.75f, 1.15f)

                    val isCircleButtons = dialpadButtonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
                    val isGridButtons = dialpadButtonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID

                    // 3 columns: 2 horizontal gaps
                    val colSpacing: Dp = if (isCircleButtons) {
                        ((availableW - calculatedKeyH * 3f) / 2.5f).coerceIn(12f, 32f).dp
                    } else {
                        (8.dp * scaleFactor).coerceIn(6.dp, 10.dp)
                    }
                    val maxKeyW = ((availableW - (2f * colSpacing.value)) / 3f).coerceAtLeast(48f)
                    val keyWidth: Dp = if (isCircleButtons) keyHeight else (maxKeyW.dp * 0.91f).coerceIn(48.dp, 114.dp)

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = horizPadding, vertical = vertPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val keys = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("*","0","#"))
                        val subKeys = mapOf("1" to "   ","2" to "ABC","3" to "DEF","4" to "GHI","5" to "JKL","6" to "MNO","7" to "PQRS","8" to "TUV","9" to "WXYZ","*" to "paste","0" to "+")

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
                                            "*" -> ({
                                                runCatching {
                                                    val clip = clipboard.getText()?.text ?: ""
                                                    val sanitized = clip.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                                                    if (sanitized.isNotEmpty()) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                        insertAtCursor(sanitized)
                                                    }
                                                }
                                            })
                                            "1", "2", "3", "4", "5", "6", "7", "8", "9" -> ({ handleSpeedDial(key) })
                                            else -> null
                                        },
                                        compact = true,
                                        overrideWidth = keyWidth,
                                        overrideHeight = keyHeight,
                                        scaleFactor = scaleFactor
                                    )
                                }
                            }
                        }

                        // Row 5: Action Row — strictly aligned with the 3 columns above!
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(colSpacing, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Column 1: Add Contact (perfectly centered under 1, 4, 7, *)
                            Box(
                                modifier = Modifier.size(width = keyWidth, height = keyHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                DialerActionExpressive(
                                    onClick = {
                                        showAddContactChoiceDialog = true
                                    },
                                    icon = Icons.Default.PersonAdd,
                                    contentDescription = "Add Contact",
                                    containerColor = if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = if (!isDark) Color(0xFF1A1A1C) else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(width = keyWidth, height = keyHeight),
                                    isLarge = true
                                )
                            }

                            // Column 2: Call Button / Dual SIM (perfectly centered under 2, 5, 8, 0)
                            Box(
                                modifier = Modifier.size(width = keyWidth, height = keyHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                if (showSimButtons) {
                                    val simBtnW = ((keyWidth.value - 6f) / 2f).coerceAtLeast(36f).dp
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
                                            isCallButton = true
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
                                            isCallButton = true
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
                                        isCallButton = true
                                    )
                                }
                            }

                            // Column 3: Backspace (perfectly centered under 3, 6, 9, #)
                            Box(
                                modifier = Modifier.size(width = keyWidth, height = keyHeight),
                                contentAlignment = Alignment.Center
                            ) {
                                BackspaceActionButton(
                                    number = number,
                                    onBackspace = { backspaceAtCursor() },
                                    onClear = { replaceNumber("") },
                                    size = minOf(keyWidth, keyHeight)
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

        val screenHeightDp = configuration.screenHeightDp.dp
        val screenWidthDp = configuration.screenWidthDp.dp

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(if (!isDark) Color(0xFFFFFFFF) else Color.Transparent)
        ) {
        val boundedMaxH = if (maxHeight.value.isFinite() && maxHeight > 0.dp) maxHeight else screenHeightDp
        val boundedMaxW = if (maxWidth.value.isFinite() && maxWidth > 0.dp) maxWidth else screenWidthDp
        val screenHeight = boundedMaxH
        val screenWidth = boundedMaxW
        val showDialpad = !searchFieldFocused && searchQuery.isEmpty()

        // Layout: search bar fixed at top, scrollable middle (results/pills/clipboard),
        // dialpad card fixed at bottom. Nothing moves when results appear.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .heightIn(max = boundedMaxH),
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
                val searchBarBg = if (!isDark) Color(0xFFF2F3F5) else dialpadSearchBarBg
                val searchBarBorder = if (!isDark) Color.Transparent else dialpadSearchBarBorder
                AnimatedTypingOutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        if (it.isNotEmpty()) {
                            isDialpadExpanded = false
                        }
                    },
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
                            text = "Search contacts...",
                            color = if (!isDark) Color(0xFF74777F) else dialpadSearchBarPlaceholder,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    focusManager.clearFocus()
                                },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (!isDark) Color(0xFFE2E3E6) else Color.Transparent, CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    null,
                                    tint = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (!isDark) Color(0xFF1A1A1C) else dialpadSearchBarFg,
                        unfocusedTextColor = if (!isDark) Color(0xFF1A1A1C) else dialpadSearchBarFg,
                        focusedContainerColor = searchBarBg,
                        unfocusedContainerColor = searchBarBg,
                        focusedBorderColor = searchBarBorder,
                        unfocusedBorderColor = searchBarBorder,
                        focusedLeadingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                        unfocusedLeadingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                        focusedTrailingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                        unfocusedTrailingIconColor = if (!isDark) Color(0xFF44474E) else dialpadSearchBarPlaceholder,
                        focusedPlaceholderColor = if (!isDark) Color(0xFF74777F) else dialpadSearchBarPlaceholder,
                        unfocusedPlaceholderColor = if (!isDark) Color(0xFF74777F) else dialpadSearchBarPlaceholder,
                        cursorColor = if (!isDark) Color(0xFF1A1A1C) else (if (isSaturatedBackground) dialpadSearchBarFg else MaterialTheme.colorScheme.primary)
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
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh, CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close dialpad",
                            tint = if (!isDark) Color(0xFF1F1F1F) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ── Middle section: results / pills / clipboard + collapsible keypad overlay ──
        val resultsListState = rememberLazyListState()

        // Stateless NestedScrollConnection consuming vertical onPostScroll deltas so residual
        // fling/overscroll does not propagate into ModalBottomSheet's AnchoredDraggableState.
        val resultsNestedScroll = remember {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource
                ): Offset {
                    return available.copy(x = 0f)
                }
            }
        }

        // Safe coroutine-based scroll-to-collapse observer: avoids mutating layout state
        // synchronously inside NestedScrollConnection or invalidating focus mid-scroll.
        LaunchedEffect(resultsListState) {
            snapshotFlow {
                resultsListState.isScrollInProgress to (resultsListState.firstVisibleItemIndex to resultsListState.firstVisibleItemScrollOffset)
            }.collect { (isScrolling, pos) ->
                if (isScrolling && isDialpadExpanded && (pos.first > 0 || pos.second > 24)) {
                    keyboardController?.hide()
                    isDialpadExpanded = false
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val resultsCardBg = if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerLow
            // Layer 1 (Results List): stable, unchanging height viewport
            CompositionLocalProvider(LocalDisableAvatarRotation provides true) {
                LazyColumn(
                state = resultsListState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(resultsNestedScroll),
                verticalArrangement = Arrangement.Top
            ) {

                    // Dialpad search history when focused and query is blank
                    if (searchQuery.isBlank() && searchFieldFocused && dialpadSearchHistory.isNotEmpty()) {
                        item(key = "search_history", contentType = "search_history") {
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
                    }

                    if (isUssdQuery && matchingUssdCodes.isNotEmpty()) {
                        item(key = "ussd_suggestions", contentType = "ussd_suggestions") {
                            UssdDialpadSuggestions(
                                matchingCodes = matchingUssdCodes,
                                onSelectCode = { item ->
                                    replaceNumber(item.code)
                                    UssdRepository.executeCode(context, item.code)
                                }
                            )
                        }
                    }

                    // Search results
                    val showResultsPanelPortrait = if (isUssdQuery) false else if (isSearching) {
                        searchResults.isNotEmpty() || extraSearchResults.isNotEmpty()
                    } else {
                        showCallLogsInDialpadSearchList && recentCallLogs.isNotEmpty()
                    }

                    if (showResultsPanelPortrait) {
                        if (isSearching) {
                            val totalCount = searchResults.size + extraSearchResults.size
                            itemsIndexed(
                                items = searchResults,
                                key = { _, contact -> "contact_${contact.id}" },
                                contentType = { _, _ -> "contact_item" }
                            ) { index, contact ->
                                val isFirst = index == 0
                                val isLast = index == totalCount - 1
                                val shape = when {
                                    totalCount <= 1 -> RoundedCornerShape(24.dp)
                                    isFirst -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                                    isLast -> RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                                    else -> RectangleShape
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(top = if (isFirst) 4.dp else 0.dp, bottom = if (isLast) 4.dp else 0.dp)
                                        .clip(shape)
                                        .background(resultsCardBg)
                                        .padding(top = if (isFirst) 8.dp else 0.dp, bottom = if (isLast) 8.dp else 0.dp)
                                ) {
                                    val primaryNum = prefs.getContactDefaultNumber(contact.id)?.takeIf { it in contact.phoneNumbers }
                                    val contactNum = primaryNum ?: contact.phoneNumbers.firstOrNull()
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
                                }
                            }
                            itemsIndexed(
                                items = extraSearchResults,
                                key = { _, extra -> extraResultKey(extra) },
                                contentType = { _, _ -> "extra_item" }
                            ) { extraIndex, extra ->
                                val globalIndex = searchResults.size + extraIndex
                                val isFirst = globalIndex == 0
                                val isLast = globalIndex == totalCount - 1
                                val shape = when {
                                    totalCount <= 1 -> RoundedCornerShape(24.dp)
                                    isFirst -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                                    isLast -> RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                                    else -> RectangleShape
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(top = if (isFirst) 4.dp else 0.dp, bottom = if (isLast) 4.dp else 0.dp)
                                        .clip(shape)
                                        .background(resultsCardBg)
                                        .padding(top = if (isFirst) 8.dp else 0.dp, bottom = if (isLast) 8.dp else 0.dp)
                                ) {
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
                                }
                            }
                        } else if (showCallLogsInDialpadSearchList) {
                            val totalCount = recentCallLogs.size
                            itemsIndexed(
                                items = recentCallLogs,
                                key = { index, log -> "call_log_${log.callIds.firstOrNull() ?: log.date}_${log.number}_$index" },
                                contentType = { _, _ -> "call_log_item" }
                            ) { index, log ->
                                val isFirst = index == 0
                                val isLast = index == totalCount - 1
                                val shape = when {
                                    totalCount <= 1 -> RoundedCornerShape(24.dp)
                                    isFirst -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                                    isLast -> RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                                    else -> RectangleShape
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(top = if (isFirst) 4.dp else 0.dp, bottom = if (isLast) 4.dp else 0.dp)
                                        .clip(shape)
                                        .background(resultsCardBg)
                                        .padding(top = if (isFirst) 8.dp else 0.dp, bottom = if (isLast) 8.dp else 0.dp)
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        CallLogTile(
                                            log = log,
                                            navigator = navigator,
                                            onTileClick = { clickedLog ->
                                                if (showSimButtons && clickedLog.number.isNotEmpty()) {
                                                    replaceNumber(clickedLog.number)
                                                    searchQuery = ""
                                                    focusManager.clearFocus()
                                                } else if (directCallOnTap) {
                                                    val recentSlot = if (clickedLog.simSlot in 0..1) clickedLog.simSlot else null
                                                    placeCallHonoringContactSim(context, prefs, clickedLog.contactId ?: clickedLog.number, clickedLog.number, recentSlot) {
                                                        pendingSearchCallNumber = clickedLog.number
                                                        showSimPicker = true
                                                    }
                                                } else {
                                                    navigateToContact(contactId = clickedLog.contactId, phoneNumber = clickedLog.number)
                                                }
                                            },
                                            onButtonClick = { clickedLog ->
                                                val recentSlot = if (clickedLog.simSlot in 0..1) clickedLog.simSlot else null
                                                placeCallHonoringContactSim(context, prefs, clickedLog.contactId ?: clickedLog.number, clickedLog.number, recentSlot) {
                                                    pendingSearchCallNumber = clickedLog.number
                                                    showSimPicker = true
                                                }
                                            },
                                            onAvatarClick = { clickedLog ->
                                                navigateToContact(contactId = clickedLog.contactId, phoneNumber = clickedLog.number)
                                            }
                                        )
                                        if (!isLast) {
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
                    }

                    if (number.isNotEmpty() && !isUssdQuery && searchResults.isEmpty() && extraSearchResults.isEmpty() && searchQuery.isEmpty()) {
                        item(key = "create_add_contact_actions", contentType = "actions") {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            val intent = Intent(Intent.ACTION_INSERT).apply {
                                                type = ContactsContract.RawContacts.CONTENT_TYPE
                                                putExtra(ContactsContract.Intents.Insert.PHONE, number)
                                            }
                                            context.startActivity(intent)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Default.PersonAdd, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Create contact", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showSelectExistingContactDialog = true
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Default.Person, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add to contact", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                            }
                        }
                    }

                    // Clipboard banner
                    if (showClipboardBanner) {
                        item(key = "clipboard_banner", contentType = "clipboard") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Default.ContentPaste, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                    Text(text = clipText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); replaceNumber(clipText); showClipboardBanner = false }) {
                                        Text("Use", color = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { showClipboardBanner = false }, modifier = Modifier.size(28.dp)) {
                                        Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    // Bottom padding so items scroll cleanly above the keypad when expanded or above the FAB when collapsed
                    item(key = "dialpad_bottom_spacer", contentType = "dialpad_bottom_spacer") {
                        Spacer(modifier = Modifier.height(if (showDialpad && isDialpadExpanded) 540.dp * dialpadHeightScale else 96.dp))
                    }
                } // end Layer 1 LazyColumn
            }

            // ── Layer 2 (Collapsible Keypad Overlay at Alignment.BottomCenter) ──
            if (showDialpad && isDialpadExpanded) {
                val dialpadBorderColor = if (!isDark) Color(0xFFE0E3E8) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                val dialpadContainerShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                ) {
                // Subtle soft top shadow / tonal step so results card and dialpad never blend together
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    if (!isDark) Color(0x0A000000) else Color(0x26000000)
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(dialpadContainerShape)
                        .background(if (!isDark) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, dialpadBorderColor, dialpadContainerShape)
                ) {
                    if (dialpadBgType != "none" && !dialpadBgUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(dialpadBgUri),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    if (isDark) Color.Black.copy(alpha = dialpadBgOpacity)
                                    else Color.White.copy(alpha = dialpadBgOpacity)
                                )
                        )
                    }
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
                            val availableWidth = if (maxWidth.value.isFinite() && maxWidth > 0.dp) maxWidth.value else screenWidth.value
                            val availableRowWidth = (availableWidth - 12f).coerceAtLeast(160f)
                            val isCircleButtons = dialpadButtonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
                            val isGridButtons = dialpadButtonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID

                            // Screen height in unscaled base dp:
                            val baseScreenHeight = configuration.screenHeightDp.toFloat()
                            val maxCardH = if (isCircleButtons) 545f else 515f
                            val cardHeightBudget = (baseScreenHeight - 118f).coerceIn(275f, maxCardH)
                            val calculatedKeyH = (((cardHeightBudget - 44f - 16f - 24f) / 5f).coerceIn(58f, 74f)) * dialpadHeightScale
                            val baseKeyHeight: Dp = calculatedKeyH.dp

                            // Scale factor relative to standard 50dp height
                            val scaleFactor = (calculatedKeyH / 50f).coerceIn(0.85f, 1.25f)
                            val actionSize: Dp = baseKeyHeight

                            // Spacing between keys dynamically adapts to row width
                            val standardKeySpacing: Dp = ((6.dp * scaleFactor).coerceIn(5.dp, 8.dp)) * dialpadHeightScale

                            // Dynamic key width for 3 keys in a row
                            val maxAllowedKeyW = ((availableRowWidth - standardKeySpacing.value * 2f) / 3f).coerceAtLeast(40f).dp
                            val standardKeyWidth: Dp = if (isGridButtons) (availableRowWidth / 3f).dp else (maxAllowedKeyW * 0.91f).coerceIn(80.dp, 114.dp)

                            // For circle buttons: make circles noticeably larger, with balanced spacing and paddings
                            val circleSpacingV: Dp = ((12.dp * scaleFactor).coerceIn(10.dp, 15.dp)) * dialpadHeightScale
                            val availableHeightForKeys = cardHeightBudget - 44f - 16f - 24f
                            val maxCircleDiameterFromH = ((availableHeightForKeys - circleSpacingV.value * 4f) / 5f).coerceIn(72f, 85f)
                            val maxCircleDiameterFromW = ((availableRowWidth - 48f) / 3f).coerceIn(72f, 85f)
                            val circleDiameter: Dp = minOf(maxCircleDiameterFromH, maxCircleDiameterFromW).dp

                            val circleSpacingH: Dp = run {
                                val sideMarginTarget = (availableRowWidth * 0.07f).coerceIn(16f, 28f) * 2f
                                val remainingForGaps = (availableRowWidth - (circleDiameter.value * 3f) - sideMarginTarget).coerceAtLeast(24f)
                                (remainingForGaps / 2f).coerceIn(20f, 40f).dp
                            }

                            val effectiveKeySpacingV: Dp = if (isGridButtons) 0.dp else if (isCircleButtons) circleSpacingV else standardKeySpacing
                            val effectiveKeySpacingH: Dp = if (isGridButtons) 0.dp else if (isCircleButtons) circleSpacingH else standardKeySpacing
                            val keyWidth: Dp = if (isCircleButtons) circleDiameter else standardKeyWidth
                            val keyHeight: Dp = if (isCircleButtons) circleDiameter else baseKeyHeight
                            val callH: Dp = if (isCircleButtons || isGridButtons) minOf(keyWidth, keyHeight) else keyHeight

                            // Digit row total width
                            val digitRowWidth = keyWidth * 3 + effectiveKeySpacingH * 2

                            // SIM button width for 4 buttons in a row with 3 gaps
                            val simBtnW: Dp = if (isCircleButtons) {
                                minOf(circleDiameter * 0.86f, ((digitRowWidth.value - 36f) / 4f).dp).coerceIn(56.dp, 70.dp)
                            } else {
                                minOf(
                                    keyWidth,
                                    ((availableRowWidth - effectiveKeySpacingH.value * 3f) / 4f).coerceAtLeast(36f).dp
                                )
                            }
                            val effectiveSimCallH: Dp = if (isCircleButtons) simBtnW else callH
                            val simRowSpacingH: Dp = if (isCircleButtons) {
                                ((digitRowWidth.value - simBtnW.value * 4f) / 3f).coerceIn(10f, 28f).dp
                            } else effectiveKeySpacingH

                            Column(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = (9 * scaleFactor).coerceIn(8f, 13f).dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(effectiveKeySpacingV)
                            ) {
                                // Header row: typed number display box centered in its current position, Delete button removed from top
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = (46 * scaleFactor).coerceIn(40f, 48f).dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    if (number.isNotEmpty())
                                                        if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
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
                                                .padding(vertical = (5 * scaleFactor).coerceIn(4f, 6f).dp, horizontal = 12.dp),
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
                                                }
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
                                            val pasteText = runCatching {
                                                clipboard.getText()?.text
                                                    ?.filter { it.isDigit() || it == '+' || it == '*' || it == '#' } ?: ""
                                            }.getOrDefault("")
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
                                }

                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    // Dialpad keys
                                    val keys = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("*","0","#"))
                                    val subKeys = mapOf("1" to "   ","2" to "ABC","3" to "DEF","4" to "GHI","5" to "JKL","6" to "MNO","7" to "PQRS","8" to "TUV","9" to "WXYZ","*" to "paste","0" to "+")

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(effectiveKeySpacingV)
                                    ) {
                                        val gridDividerColor = if (!isDark) Color(0xFFE2E5EA) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)

                                        if (isGridButtons) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .border(1.dp, gridDividerColor, RoundedCornerShape(18.dp))
                                            ) {
                                                keys.forEachIndexed { rowIndex, row ->
                                                    if (rowIndex > 0) {
                                                        HorizontalDivider(color = gridDividerColor, thickness = 1.dp)
                                                    }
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
                                                                        .width(1.dp)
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
                                                                    onClick = { digit ->
                                                                        isDialpadExpanded = true
                                                                        insertAtCursor(digit)
                                                                    },
                                                                    onLongClick = when (key) {
                                                                        "0" -> ({
                                                                            isDialpadExpanded = true
                                                                            insertAtCursor("+")
                                                                        })
                                                                        "*" -> ({
                                                                            runCatching {
                                                                                val clip = clipboard.getText()?.text ?: ""
                                                                                val sanitized = clip.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                                                                                if (sanitized.isNotEmpty()) {
                                                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                                    isDialpadExpanded = true
                                                                                    insertAtCursor(sanitized)
                                                                                }
                                                                            }
                                                                        })
                                                                        "1", "2", "3", "4", "5", "6", "7", "8", "9" -> ({
                                                                            isDialpadExpanded = true
                                                                            handleSpeedDial(key)
                                                                        })
                                                                        else -> null
                                                                    },
                                                                    overrideWidth = null,
                                                                    overrideHeight = baseKeyHeight,
                                                                    scaleFactor = scaleFactor
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height((12 * scaleFactor).dp * dialpadHeightScale))
                                        } else {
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
                                                                isDialpadExpanded = true
                                                                insertAtCursor(digit)
                                                            },
                                                            onLongClick = when (key) {
                                                                "0" -> ({
                                                                    isDialpadExpanded = true
                                                                    insertAtCursor("+")
                                                                })
                                                                "*" -> ({
                                                                    runCatching {
                                                                        val clip = clipboard.getText()?.text ?: ""
                                                                        val sanitized = clip.filter { it.isDigit() || it == '+' || it == '*' || it == '#' }
                                                                        if (sanitized.isNotEmpty()) {
                                                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                            isDialpadExpanded = true
                                                                            insertAtCursor(sanitized)
                                                                        }
                                                                    }
                                                                })
                                                                "1", "2", "3", "4", "5", "6", "7", "8", "9" -> ({
                                                                    isDialpadExpanded = true
                                                                    handleSpeedDial(key)
                                                                })
                                                                else -> null
                                                            },
                                                            overrideWidth = keyWidth,
                                                            overrideHeight = keyHeight,
                                                            scaleFactor = scaleFactor
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (showSimButtons) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = if (isGridButtons) Arrangement.SpaceEvenly else Arrangement.spacedBy(simRowSpacingH, Alignment.CenterHorizontally)
                                            ) {
                                                DialerActionExpressive(
                                                    onClick = {
                                                        showAddContactChoiceDialog = true
                                                    },
                                                    icon = Icons.Default.PersonAdd,
                                                    contentDescription = "Add Contact",
                                                    containerColor = if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = if (!isDark) Color(0xFF1A1A1C) else MaterialTheme.colorScheme.onSurface,
                                                    modifier = if (isGridButtons) Modifier.size(effectiveSimCallH) else Modifier.width(simBtnW).height(effectiveSimCallH),
                                                    isLarge = true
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
                                                    isCallButton = true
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
                                                    isCallButton = true
                                                )

                                                DialerActionExpressive(
                                                    onClick = {
                                                        if (number.isNotEmpty()) {
                                                            backspaceAtCursor()
                                                        }
                                                    },
                                                    onLongClick = if (number.isNotEmpty()) ({
                                                        replaceNumber("")
                                                    }) else null,
                                                    icon = Icons.AutoMirrored.Rounded.Backspace,
                                                    contentDescription = "Delete",
                                                    containerColor = if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = if (!isDark) Color(0xFFE53935) else Color(0xFFFF5252),
                                                    modifier = if (isGridButtons) Modifier.size(effectiveSimCallH) else Modifier.width(simBtnW).height(effectiveSimCallH),
                                                    isLarge = true
                                                )
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = if (isGridButtons) Arrangement.SpaceEvenly else Arrangement.spacedBy(effectiveKeySpacingH, Alignment.CenterHorizontally)
                                            ) {
                                                DialerActionExpressive(
                                                    onClick = {
                                                        showAddContactChoiceDialog = true
                                                    },
                                                    icon = Icons.Default.PersonAdd,
                                                    contentDescription = "Add Contact",
                                                    containerColor = if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = if (!isDark) Color(0xFF1A1A1C) else MaterialTheme.colorScheme.onSurface,
                                                    modifier = if (isGridButtons) Modifier.size(callH) else Modifier.width(keyWidth).height(callH),
                                                    isLarge = true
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
                                                    containerColor = Color(0xFF34A853),
                                                    contentColor = Color.White,
                                                    modifier = if (isGridButtons) Modifier.size(callH) else Modifier.width(keyWidth).height(callH),
                                                    isLarge = true,
                                                    isCallButton = true
                                                )

                                                DialerActionExpressive(
                                                    onClick = {
                                                        isDialpadExpanded = true
                                                        if (number.isNotEmpty()) {
                                                            backspaceAtCursor()
                                                        }
                                                    },
                                                    onLongClick = if (number.isNotEmpty()) ({
                                                        replaceNumber("")
                                                    }) else null,
                                                    icon = Icons.AutoMirrored.Rounded.Backspace,
                                                    contentDescription = "Delete",
                                                    containerColor = if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    contentColor = if (!isDark) Color(0xFFE53935) else Color(0xFFFF5252),
                                                    modifier = if (isGridButtons) Modifier.size(callH) else Modifier.width(keyWidth).height(callH),
                                                    isLarge = true
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } // end BoxWithConstraints (dialpad card)
                    } // end CompositionLocalProvider (LocalDensity)
                } // end Box (dialpad card container)
            } // end Column (shadow + container)
        } // end if (showDialpad && isDialpadExpanded)
        } // end layered Box

        Spacer(modifier = Modifier.height(4.dp))
        } // end outer Column

        // ── Floating Reopen Dialpad FAB ──
        AnimatedVisibility(
            visible = !isDialpadExpanded && showDialpad,
            enter = scaleIn(tween(150), initialScale = 0.8f) + fadeIn(tween(150)),
            exit = scaleOut(tween(120), targetScale = 0.8f) + fadeOut(tween(120)),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            val onReopenDialpad: () -> Unit = {
                try {
                    com.modiprincekr.thedialer.view.components.performAppHaptic(
                        context,
                        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                    )
                } catch (_: Throwable) {}
                isDialpadExpanded = true
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        if (!isDark) Color(0xFFF2F3F5).copy(alpha = 0.94f)
                        else Color(0xFF1E2025).copy(alpha = 0.92f)
                    )
                    .border(
                        1.dp,
                        if (!isDark) Color(0xFFD8DCE3) else Color.White.copy(alpha = 0.16f),
                        CircleShape
                    )
                    .clickable(onClick = onReopenDialpad),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Dialpad,
                    contentDescription = "Open Dialpad",
                    tint = if (!isDark) Color(0xFF1A1A1C) else Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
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
        Color.White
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
    liquidGlassBackdrop: com.modiprincekr.thedialer.liquidglass.Backdrop? = null,
    liquidGlassEnabled: Boolean = false,
    blurEnabled: Boolean = false,
    isCallButton: Boolean = false,
    customColor: Color? = null,
    simSlotNumber: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val coroutineScope = rememberCoroutineScope()
    var isTapPulse by remember { mutableStateOf(false) }
    var tapJob by remember { mutableStateOf<Job?>(null) }
    val isVisuallyPressed = isPressed || isTapPulse

    val prefs = koinInject<PreferenceManager>()
    val haptic = LocalHapticFeedback.current
    val settingsState by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5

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

    val cornerRadius by animateDpAsState(
        targetValue = if (isVisuallyPressed) (if (isLarge) 14.dp else 10.dp) else (if (isLarge) 28.dp else 24.dp),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy), label = "ButtonShape"
    )
    val isExpressive = com.modiprincekr.thedialer.view.theme.isMaterialExpressive()
    val buttonStyle = remember(settingsState) {
        prefs.getDialpadButtonStyle()
    }
    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID

    val scale by animateFloatAsState(
        targetValue = if (isVisuallyPressed) (if (isGridButtons && !isCallButton) 0.92f else 0.88f) else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy), label = "ButtonScale"
    )

    val restingBgColor = if (isGridButtons && !isCallButton) {
        Color.Transparent
    } else {
        customColor ?: containerColor
    }
    val targetBgColor = if (isVisuallyPressed) {
        if (isGridButtons && !isCallButton) {
            if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        } else {
            (customColor ?: containerColor).copy(alpha = 0.85f)
        }
    } else restingBgColor
    val animatedBgColor by animateColorAsState(targetBgColor, spring(stiffness = Spring.StiffnessMedium), "ActionBtnBgColor")

    val restingContentColor = contentColor
    val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(containerColor.toArgb()) > 0.45
    val pressedContentColor = if (isPrimaryBright) Color(0xFF1C1B1F) else Color.White
    val targetContentColor = if (isVisuallyPressed) pressedContentColor else restingContentColor
    val animatedContentColor by animateColorAsState(targetContentColor, spring(stiffness = Spring.StiffnessMedium), "ActionBtnContentColor")

    val buttonShape = if (isCircleButtons || (isGridButtons && isCallButton)) {
        CircleShape
    } else if (isGridButtons) {
        CircleShape
    } else if (isExpressive) {
        if (isCallButton) {
            if (isVisuallyPressed) com.modiprincekr.thedialer.view.theme.expressive.PetalMaterialShapes.Cookie12Sided.toShape()
            else com.modiprincekr.thedialer.view.theme.expressive.PetalMaterialShapes.Sunny.toShape()
        } else {
            if (isVisuallyPressed) com.modiprincekr.thedialer.view.theme.expressive.PetalMaterialShapes.Cookie6Sided.toShape()
            else RoundedCornerShape(cornerRadius)
        }
    } else {
        RoundedCornerShape(cornerRadius)
    }

    val actionContent = @Composable {
        Box(contentAlignment = Alignment.Center) {
            if (simSlotNumber != null) {
                SimCardIconWithNumber(
                    simSlotNumber = simSlotNumber,
                    tint = animatedContentColor,
                    isLarge = isLarge
                )
            } else {
                Icon(icon, contentDescription, modifier = Modifier.size(if (isLarge) 28.dp else 24.dp))
            }
        }
    }

    val btnModifier = modifier
        .then(if (scale != 1f) Modifier.scale(scale) else Modifier)
        .clip(buttonShape)
        .background(animatedBgColor)
        .combinedClickable(
            onClick = wrappedOnClick,
            onLongClick = wrappedOnLongClick,
            interactionSource = interactionSource,
            indication = null
        )

    Box(
        modifier = btnModifier,
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides animatedContentColor) {
            actionContent()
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
    scaleFactor: Float = 1f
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
    val themeMode = remember(settingsState) { prefs.getString(PreferenceManager.KEY_THEME_MODE, "auto") ?: "auto" }
    val isWhiteMode = themeMode == "white"

    val keyWidth = overrideWidth ?: if (compact) 82.dp else 100.dp
    val keyHeight = overrideHeight ?: if (compact) 52.dp else 68.dp
    val buttonStyle = remember(settingsState) {
        prefs.getDialpadButtonStyle()
    }
    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
    val buttonWidth = if (isCircleButtons) minOf(keyWidth, keyHeight) else keyWidth
    val buttonHeight = if (isCircleButtons) minOf(keyWidth, keyHeight) else keyHeight
    val isStarKey = number == "*"
    val isPlusSubKey = letters.trim() == "+"
    val isPasteSubKey = letters.trim().equals("paste", ignoreCase = true)
    val hasLetters = letters.isNotBlank()

    val cornerRadius by animateDpAsState(
        targetValue = if (isVisuallyPressed) 10.dp else minOf(keyHeight / 2, if (compact) 22.dp else 26.dp),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ButtonShapeAnimation"
    )
    val buttonShape = if (isGridButtons) {
        RectangleShape
    } else if (isCircleButtons) {
        CircleShape
    } else if (com.modiprincekr.thedialer.view.theme.isMaterialExpressive()) {
        if (isVisuallyPressed) com.modiprincekr.thedialer.view.theme.expressive.PetalMaterialShapes.Cookie4Sided.toShape()
        else RoundedCornerShape(cornerRadius)
    } else {
        RoundedCornerShape(cornerRadius)
    }
    val scale by animateFloatAsState(
        targetValue = if (isGridButtons) 1f else (if (isVisuallyPressed) 0.88f else 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "DialKeyScale"
    )

    val restingBgColor = if (isGridButtons) {
        Color.Transparent
    } else if (!isDark) {
        Color(0xFFF2F3F5)
    } else if (isSaturatedActive && isSaturatedContainer) {
        androidx.compose.ui.graphics.lerp(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, 0.35f)
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }

    val targetBgColor = if (isVisuallyPressed) {
        if (isGridButtons) {
            if (!isDark) Color(0xFFF2F3F5) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        } else if (!isDark) {
            Color(0xFFE2E3E6)
        } else {
            MaterialTheme.colorScheme.primary
        }
    } else restingBgColor
    val bgColor by animateColorAsState(targetBgColor, spring(stiffness = Spring.StiffnessMedium), "DialKeyColor")

    val isPrimaryBright = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.primary.toArgb()) > 0.45
    val pressedTextColor = if (isPrimaryBright) Color(0xFF1C1B1F) else Color.White

    val restingMainTextColor = if (!isDark) {
        Color(0xFF1A1A1C)
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    val targetMainTextColor = if (isVisuallyPressed) {
        if (!isDark) Color(0xFF1A1A1C) else pressedTextColor
    } else restingMainTextColor
    val mainTextColor by animateColorAsState(targetMainTextColor, spring(stiffness = Spring.StiffnessMedium), "DialKeyTextColor")

    val restingSubTextColor = if (!isDark) {
        Color(0xFF1A1A1C).copy(alpha = 0.70f)
    } else if (isSaturatedActive) {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f)
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
    }
    val targetSubTextColor = if (isVisuallyPressed) {
        if (!isDark) Color(0xFF1A1A1C).copy(alpha = 0.85f) else pressedTextColor.copy(alpha = 0.85f)
    } else restingSubTextColor
    val subTextColor by animateColorAsState(targetSubTextColor, spring(stiffness = Spring.StiffnessMedium), "DialKeySubTextColor")

    val density = LocalDensity.current
    val currentFontScale = density.fontScale
    val appFontHeightScale = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_FONT_HEIGHT_SCALE, 1.0f) }
    val userFontFactor = appFontHeightScale.coerceIn(0.7f, 1.3f)

    // Base font sizes in sp - numbers font size safely increased alone
    val baseMainSize = if (isStarKey) {
        if (isCircleButtons) {
            if (compact) 26f else 32f
        } else {
            if (compact) 23f else 28f
        }
    } else {
        if (isCircleButtons) {
            if (compact) 23f else 28f
        } else {
            if (compact) 20f else 25f
        }
    }
    val baseSubSize = if (isPlusSubKey) {
        if (compact) 10.5f else 11.5f
    } else if (isPasteSubKey) {
        if (compact) 8.5f else 9.5f
    } else {
        if (compact) 9f else 9.5f
    }

    // Safe height budget inside button: leave at least 14dp total margin (7dp top + 7dp bottom)
    val buttonHeightVal = buttonHeight.value
    val maxContentHeight = (buttonHeightVal - 14f).coerceAtLeast(14f)

    // Gap between digit and letters (0 in compact to save space, 1dp in normal)
    val gapHeight = if (hasLetters) (if (compact) 0f else 1f) else 0f

    // Total raw text height scaled by scaleFactor and user appearance font settings
    val targetMainH = baseMainSize * scaleFactor * userFontFactor
    val targetSubH = baseSubSize * scaleFactor * userFontFactor
    val renderedTotalH = (targetMainH + (if (hasLetters) targetSubH else 0f)) * currentFontScale + gapHeight

    // If rendered text exceeds safe button height budget, scale down smoothly so it NEVER touches or crosses the button edge
    val fitRatio = if (renderedTotalH > maxContentHeight) {
        (maxContentHeight / renderedTotalH).coerceIn(0.45f, 1.0f)
    } else {
        1.0f
    }

    val finalMainFontSize = (targetMainH * fitRatio).coerceAtLeast(9f)
    val finalSubFontSize = (targetSubH * fitRatio).coerceAtLeast(5.5f)

    val triggerTapPulse = {
        tapJob?.cancel()
        tapJob = coroutineScope.launch {
            isTapPulse = true
            delay(150L)
            isTapPulse = false
        }
    }

    val keyModifier = Modifier
        .then(
            if (isGridButtons && overrideWidth == null) {
                Modifier.fillMaxSize()
            } else {
                Modifier.size(width = buttonWidth, height = buttonHeight)
            }
        )
        .then(if (scale != 1f) Modifier.scale(scale) else Modifier)
        .clip(buttonShape)
        .background(bgColor)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = {
                triggerTapPulse()
                if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                if (prefs.getBoolean(PreferenceManager.KEY_DTMF_TONE, false)) playDtmf(context, number, soundPool, prefs)
                onClick(number)
            },
            onLongClick = if (onLongClick != null) ({
                triggerTapPulse()
                if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            }) else null
        )
        .padding(horizontal = 4.dp, vertical = 2.dp)

    Box(
        modifier = keyModifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize()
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
                fontWeight = if (isStarKey) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                softWrap = false
            )
            if (hasLetters) {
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
                    letterSpacing = if (isPlusSubKey || isPasteSubKey) 0.sp else 0.4.sp,
                    fontWeight = if (isPlusSubKey) FontWeight.Bold else if (isPasteSubKey) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false
                )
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
@Composable
private fun DialpadStyledCaret(
    cursorAlpha: Float,
    fontHeightDp: Dp,
    cursorShape: String,
    cursorColor: Color,
    modifier: Modifier = Modifier
) {
    val safeHeight = fontHeightDp.coerceAtLeast(18.dp)
    val tinted = cursorColor.copy(alpha = cursorAlpha.coerceIn(0f, 1f))
    when (cursorShape) {
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_THIN -> {
            Box(modifier = modifier.width(1.4.dp).height(safeHeight).background(tinted, RoundedCornerShape(1.dp)))
        }
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_BOLD -> {
            Box(modifier = modifier.width(3.8.dp).height(safeHeight).background(tinted, RoundedCornerShape(1.5.dp)))
        }
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_BLOCK -> {
            Box(
                modifier = modifier
                    .width(12.dp)
                    .height(safeHeight)
                    .background(cursorColor.copy(alpha = cursorAlpha * 0.35f), RoundedCornerShape(4.dp))
                    .border(1.4.dp, tinted, RoundedCornerShape(4.dp))
            )
        }
        PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_UNDERLINE -> {
            Box(
                modifier = modifier.height(safeHeight),
                contentAlignment = Alignment.BottomStart
            ) {
                Box(modifier = Modifier.width(14.dp).height(2.6.dp).background(tinted, RoundedCornerShape(2.dp)))
            }
        }
        else -> {
            Box(modifier = modifier.width(2.5.dp).height(safeHeight).background(tinted, RoundedCornerShape(1.dp)))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DialpadNumberDisplay(
    number: String,
    fontSize: Int,
    cursorPosition: Int = number.length,
    onCursorPositionChange: (Int) -> Unit = {},
    onLongPress: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        val prefs = koinInject<PreferenceManager>()
        val settingsState by prefs.settingsChanged.collectAsState()
        val animConfig by prefs.textAnimationConfig.collectAsState()
        val fontScale = remember(settingsState) { prefs.getFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f) }
        val easeCurve = remember(animConfig.curve) { textAnimEasing(animConfig.curve) }
        val textColor = MaterialTheme.colorScheme.onSurface
        val rainbowHueTransition = rememberInfiniteTransition(label = "dialpadRainbow")
        val rainbowHue by rainbowHueTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing), RepeatMode.Restart),
            label = "rainbowHue"
        )
        val caretColor = when (animConfig.cursorColor) {
            PreferenceManager.TEXT_ANIM_CURSOR_COLOR_ACCENT -> MaterialTheme.colorScheme.tertiary
            PreferenceManager.TEXT_ANIM_CURSOR_COLOR_RAINBOW -> Color.hsv(rainbowHue, 0.85f, 0.98f)
            else -> MaterialTheme.colorScheme.primary
        }

        // Progressively scale down after 6 digits so 13+ digits comfortably fit
        val baseFontSize = fontSize.toFloat()
        val step = (number.length - 6).coerceAtLeast(0)
        val progressiveFactor = when {
            step == 0 -> 1.0f
            step <= 7 -> 1.0f - (step * 0.06f)
            else -> (0.58f - (step - 7) * 0.025f).coerceAtLeast(0.35f)
        }

        val idCounter = remember { mutableStateOf(0) }
        val stableChars = remember { mutableStateListOf<Pair<Int, Char>>() }

        LaunchedEffect(number) {
            if (number.isEmpty()) {
                stableChars.clear()
                return@LaunchedEffect
            }
            val current = stableChars.map { it.second }.joinToString("")
            if (number == current) return@LaunchedEffect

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

        val cursorBlink = rememberInfiniteTransition(label = "cursorBlink")
        val softCursorAlpha by cursorBlink.animateFloat(
            initialValue = 1f,
            targetValue = 0.22f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "softCursorAlpha"
        )
        val hardCursorAlpha by cursorBlink.animateFloat(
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
            label = "hardCursorAlpha"
        )
        val cursorAlpha = if (animConfig.softBlinking) softCursorAlpha else hardCursorAlpha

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
                    DialpadStyledCaret(
                        cursorAlpha = cursorAlpha,
                        fontHeightDp = with(density) { (textStyle.fontSize.toDp() * 0.95f).coerceAtLeast(20.dp) },
                        cursorShape = animConfig.cursorShape,
                        cursorColor = caretColor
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
                    item(key = "leading_cursor_area") {
                        Box(modifier = Modifier.width(sideSpacerWidth))
                    }
                    itemsIndexed(
                        items = stableChars,
                        key   = { _, pair -> pair.first }
                    ) { index, pair ->
                        var appeared by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { appeared = true }

                        val enterDuration = animConfig.characterDurationMs
                        val startOffsetY = if (animConfig.slideFromAbove) -18.dp else 16.dp
                        val offsetY by animateDpAsState(
                            targetValue  = if (appeared) 0.dp else startOffsetY,
                            animationSpec = tween(enterDuration, easing = easeCurve),
                            label = "charOffY"
                        )
                        val alpha by animateFloatAsState(
                            targetValue  = if (appeared) 1f else 0f,
                            animationSpec = tween(enterDuration, easing = FastOutSlowInEasing),
                            label = "charAlpha"
                        )
                        val startScale = if (animConfig.growFromPoint) 0.3f else 0.92f
                        val scale by animateFloatAsState(
                            targetValue  = if (appeared) 1f else startScale,
                            animationSpec = tween(enterDuration, easing = easeCurve),
                            label = "charScale"
                        )
                        val startRot = if (animConfig.rotateIn) (if (pair.first % 2 == 0) 18f else -18f) else 0f
                        val rotZ by animateFloatAsState(
                            targetValue = if (appeared) 0f else startRot,
                            animationSpec = tween(enterDuration, easing = easeCurve),
                            label = "charRotZ"
                        )

                        Box(contentAlignment = Alignment.CenterStart) {
                            if (clampedCursor == index) {
                                DialpadStyledCaret(
                                    cursorAlpha = cursorAlpha,
                                    fontHeightDp = with(density) { (textStyle.fontSize.toDp() * 0.95f).coerceAtLeast(18.dp) },
                                    cursorShape = animConfig.cursorShape,
                                    cursorColor = caretColor,
                                    modifier = Modifier
                                        .offset(x = (-2).dp)
                                        .align(Alignment.CenterStart)
                                )
                            }
                            Text(
                                text     = pair.second.toString(),
                                style    = textStyle,
                                color    = textColor,
                                modifier = Modifier
                                    .animateItem(
                                        placementSpec  = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
                                        fadeInSpec     = tween(enterDuration, easing = FastOutSlowInEasing),
                                        fadeOutSpec    = tween((enterDuration * 0.8f).toInt().coerceAtLeast(120), easing = FastOutLinearInEasing)
                                    )
                                    .graphicsLayer {
                                        translationY = with(density) { offsetY.toPx() }
                                        scaleX = scale
                                        scaleY = scale
                                        rotationZ = rotZ
                                        this.alpha = alpha
                                    }
                                    .pointerInput(pair.first) {
                                        detectTapGestures(
                                            onLongPress = { onLongPress() }
                                        ) { tapOffset ->
                                            val newPos = if (tapOffset.x < size.width / 2f) index else index + 1
                                            onCursorPositionChange(newPos)
                                        }
                                    }
                            )
                        }
                    }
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
                                DialpadStyledCaret(
                                    cursorAlpha = cursorAlpha,
                                    fontHeightDp = with(density) { (textStyle.fontSize.toDp() * 0.95f).coerceAtLeast(18.dp) },
                                    cursorShape = animConfig.cursorShape,
                                    cursorColor = caretColor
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
    fun convertNameToT9(name: String): String {
        return name.uppercase(Locale.getDefault()).map { char ->
            when (char) {
                'A', 'B', 'C' -> '2'
                'D', 'E', 'F' -> '3'
                'G', 'H', 'I' -> '4'
                'J', 'K', 'L' -> '5'
                'M', 'N', 'O' -> '6'
                'P', 'Q', 'R', 'S' -> '7'
                'T', 'U', 'V' -> '8'
                'W', 'X', 'Y', 'Z' -> '9'
                else -> '0'
            }
        }.joinToString("")
    }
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
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(160)) + scaleIn(spring(stiffness = Spring.StiffnessMedium, dampingRatio = Spring.DampingRatioNoBouncy)),
            exit = fadeOut(tween(110)) + scaleOut(tween(140, easing = FastOutLinearInEasing))
        ) {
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
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BackspaceActionButton(
    number: String,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    size: Dp = 64.dp
) {
    val prefs = koinInject<PreferenceManager>()
    val settingsState by prefs.settingsChanged.collectAsState()
    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val themeMode = remember(settingsState) {
        prefs.getString(PreferenceManager.KEY_THEME_MODE, "auto") ?: "auto"
    }
    val isWhiteMode = themeMode == "white"
    val buttonStyle = remember(settingsState) {
        prefs.getDialpadButtonStyle()
    }
    val isCircleButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_CIRCLE
    val isGridButtons = buttonStyle == PreferenceManager.DIALPAD_BUTTON_STYLE_GRID
    val buttonShape = if (isCircleButtons || isGridButtons) CircleShape else RoundedCornerShape(20.dp)

    val restingBgColor = if (isGridButtons) {
        Color.Transparent
    } else if (!isDark) {
        Color(0xFFF2F3F5)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val hasContent = number.isNotEmpty()
    val alpha by animateFloatAsState(if (hasContent) 1f else 0f, animationSpec = tween(120), label = "BackspaceAlpha")
    val scale by animateFloatAsState(if (hasContent) 1f else 0.7f, animationSpec = tween(120), label = "BackspaceScale")
    Box(
        modifier = Modifier
            .size(size)
            .then(if (scale != 1f) Modifier.scale(scale) else Modifier)
            .clip(buttonShape)
            .background(restingBgColor)
            .combinedClickable(
                onClick = { if (hasContent) onBackspace() },
                onLongClick = { if (hasContent) onClear() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.Backspace,
            contentDescription = "Backspace",
            tint = Color(0xFFE53935).copy(alpha = alpha),
            modifier = Modifier.size(24.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UssdDialpadSuggestions(
    matchingCodes: List<UssdCodeItem>,
    onSelectCode: (UssdCodeItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (matchingCodes.isEmpty()) return

    val context = LocalContext.current
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)), RoundedCornerShape(20.dp))
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Numbers,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Shortcuts & USSD (${matchingCodes.size})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Tap to run • Hold to copy",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 210.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                matchingCodes.forEachIndexed { index, item ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { onSelectCode(item) },
                                onLongClick = {
                                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(item.code))
                                    android.widget.Toast.makeText(context, "Copied ${item.code}", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val badgeLabel = item.brand ?: when (item.category) {
                            UssdCategory.CUSTOM -> "Custom"
                            UssdCategory.CARRIER -> item.brand ?: "Carrier"
                            UssdCategory.STANDARD -> "Standard"
                            UssdCategory.DIAGNOSTIC -> "Android"
                            UssdCategory.HARDWARE -> "Test"
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (item.category) {
                                        UssdCategory.CUSTOM -> MaterialTheme.colorScheme.primaryContainer
                                        UssdCategory.CARRIER -> MaterialTheme.colorScheme.secondaryContainer
                                        UssdCategory.STANDARD -> MaterialTheme.colorScheme.tertiaryContainer
                                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    }
                                )
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = when (item.category) {
                                    UssdCategory.CUSTOM -> MaterialTheme.colorScheme.onPrimaryContainer
                                    UssdCategory.CARRIER -> MaterialTheme.colorScheme.onSecondaryContainer
                                    UssdCategory.STANDARD -> MaterialTheme.colorScheme.onTertiaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.code,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onSelectCode(item) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = "Run",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
