package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.graphics.BlurMaskFilter
import android.os.Build
import android.telephony.PhoneNumberUtils
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.coolappstore.everdialer.by.svhp.controller.FloatingSmsService
import com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiFontFamily
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiImageMap
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntSize
import kotlin.math.ceil
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsPduBuilder
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsEventBus
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsCache
import com.coolappstore.everdialer.by.svhp.controller.util.SmsChatCustomizationManager
import com.coolappstore.everdialer.by.svhp.controller.util.ContextMenuPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.VoiceSearchHelper
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.controller.util.getPhoneAccountForSimSlot
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingBasicTextField
import com.coolappstore.everdialer.by.svhp.view.components.ChatVoicePlayer
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.SimSlotBadge
import com.coolappstore.everdialer.by.svhp.view.components.SmsAttachmentPanel
import com.coolappstore.everdialer.by.svhp.view.components.SmsEmojiPicker
import com.coolappstore.everdialer.by.svhp.view.components.VoiceRecorderPill
import com.coolappstore.everdialer.by.svhp.view.components.drawSendBurstOverlay
import com.coolappstore.everdialer.by.svhp.view.components.rememberSendButtonBurstController
import com.coolappstore.everdialer.by.svhp.view.components.trackSendBurstTarget
import android.telecom.TelecomManager
import com.coolappstore.everdialer.by.svhp.controller.util.rememberVoiceSearchLauncher
import com.coolappstore.everdialer.by.svhp.controller.util.ScheduledSmsManager
import com.coolappstore.everdialer.by.svhp.modal.data.MmsPart
import com.coolappstore.everdialer.by.svhp.modal.data.ScheduledSmsEntry
import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.components.FloatingDualSimPill
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.deleteGraphemeAtCursor
import com.coolappstore.everdialer.by.svhp.view.components.insertTextAtCursor
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenu
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenuItem
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.animDuration
import com.coolappstore.everdialer.by.svhp.view.theme.SETTINGS_ANIM_DURATION_ENTER
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ScheduledMessagesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatCustomizationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsSettingsScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsChatScreen(
    navigator: DestinationsNavigator,
    threadId: Long,
    address: String,
    contactName: String? = null,
    photoUri: String? = null,
    initialText: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM: SmsViewModel = koinActivityViewModel()
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    val isThreadLoading by smsVM.isThreadLoading.collectAsState()

    var effectiveThreadId by remember(threadId) { mutableStateOf(threadId) }

    DisposableEffect(threadId, address) {
        val sessionId = smsVM.prepareThread(threadId, address)
        onDispose {
            ChatVoicePlayer.stop()
            smsVM.clearActiveThread(if (effectiveThreadId > 0) effectiveThreadId else threadId, sessionId)
        }
    }

    val vmCurrentMessages by smsVM.currentThreadMessages.collectAsState()
    val cachedMessages: List<SmsMessage> = remember(effectiveThreadId, address) {
        (if (effectiveThreadId > 0) SmsCache.getThreadMessages(effectiveThreadId) else null)
            ?: (if (address.isNotBlank()) SmsCache.getThreadMessagesByAddress(address) else null)
            ?: emptyList()
    }
    var loadThreadRequested by remember(threadId, address) {
        mutableStateOf(cachedMessages.isNotEmpty())
    }
    var hasSyncedLiveThread by remember(threadId, address) { mutableStateOf(false) }
    LaunchedEffect(vmCurrentMessages, isThreadLoading, effectiveThreadId, loadThreadRequested) {
        val matchesThread = effectiveThreadId <= 0 || vmCurrentMessages.any { it.threadId == effectiveThreadId }
        if ((vmCurrentMessages.isNotEmpty() && matchesThread) || (loadThreadRequested && !isThreadLoading)) {
            hasSyncedLiveThread = true
        }
    }
    val messages: List<SmsMessage> = remember(vmCurrentMessages, cachedMessages, effectiveThreadId, hasSyncedLiveThread) {
        when {
            vmCurrentMessages.isNotEmpty() && (effectiveThreadId <= 0 || vmCurrentMessages.any { it.threadId == effectiveThreadId }) -> vmCurrentMessages
            hasSyncedLiveThread -> {
                if (effectiveThreadId <= 0) vmCurrentMessages
                else vmCurrentMessages.filter { it.threadId == effectiveThreadId || it.threadId <= 0 }
            }
            cachedMessages.isNotEmpty() -> cachedMessages
            else -> vmCurrentMessages
        }
    }
    var hasCompletedInitialFetch by remember(threadId, address) {
        mutableStateOf<Boolean>(cachedMessages.isNotEmpty())
    }
    LaunchedEffect(vmCurrentMessages, isThreadLoading, loadThreadRequested) {
        if (vmCurrentMessages.isNotEmpty() || (loadThreadRequested && !isThreadLoading)) {
            hasCompletedInitialFetch = true
        }
    }
    val listState = remember(threadId, address) { LazyListState() }

    val parsedReactions = remember(messages) {
        com.coolappstore.everdialer.by.svhp.controller.util.SmsReactionHelper.parseThreadReactions(messages)
    }
    val displayMessages = parsedReactions.displayMessages
    val chatListItems = remember(displayMessages) {
        buildChatListItems(displayMessages)
    }

    val latestMessageKey = remember(displayMessages) {
        displayMessages.lastOrNull()?.let { if (it.isMms) -it.id - 1L else it.id }
    }
    var initialScrolledKey by remember(threadId, address) { mutableStateOf<String?>(null) }
    var lastScrolledMessageKey by remember(threadId, address) { mutableStateOf<Long?>(null) }
    var userJustSentMessage by remember { mutableStateOf(false) }
    val settledMessageKeys = remember(threadId, address) { HashSet<Long>() }
    val chatOpenedTimeMs = remember(threadId, address) { System.currentTimeMillis() }
    var liveAnimationArmed by remember(threadId, address) { mutableStateOf(false) }

    LaunchedEffect(threadId, address, hasCompletedInitialFetch) {
        if (hasCompletedInitialFetch && !liveAnimationArmed) {
            messages.forEach { m ->
                settledMessageKeys.add(if (m.isMms) -m.id - 1L else m.id)
            }
            kotlinx.coroutines.yield()
            liveAnimationArmed = true
        }
    }

    // Scroll to bottom immediately once when thread messages first load
    LaunchedEffect(threadId, address, messages.isNotEmpty()) {
        val sessionKey = "${threadId}_$address"
        if (messages.isNotEmpty() && initialScrolledKey != sessionKey) {
            initialScrolledKey = sessionKey
            lastScrolledMessageKey = latestMessageKey
            listState.scrollToItem(0)
        }
    }

    // Scroll to bottom only when actually scrolled up; at bottom the index-0 anchor keeps position rock-steady
    LaunchedEffect(latestMessageKey) {
        if (latestMessageKey != null && latestMessageKey != lastScrolledMessageKey) {
            val isFirstSeen = lastScrolledMessageKey == null
            lastScrolledMessageKey = latestMessageKey
            val shouldForceScroll = userJustSentMessage
            if (shouldForceScroll) {
                userJustSentMessage = false
            }
            val needsScrollToBottom = listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12
            if (needsScrollToBottom && (shouldForceScroll || (!isFirstSeen && listState.firstVisibleItemIndex <= 4))) {
                listState.animateScrollToItem(0)
            }
        }
    }

    val settingsVer by prefs.settingsChanged.collectAsState()
    val chatFontSize = remember(settingsVer, address) {
        SmsChatCustomizationManager.getTextSize(prefs, address)
    }
    val chatBgSpec = remember(settingsVer, address) {
        if (SmsChatCustomizationManager.shouldSuppressBackgroundMediaForPerChatAutoColor(prefs, address)) {
            com.coolappstore.everdialer.by.svhp.controller.util.ChatBackgroundSpec()
        } else {
            SmsChatCustomizationManager.getBackgroundSpec(prefs, address)
        }
    }
    val containerStyle = remember(settingsVer, address) {
        SmsChatCustomizationManager.getContainerStyle(prefs, address)
    }
    val isModernBubbleStyle = containerStyle == SmsChatCustomizationManager.CONTAINER_STYLE_BUBBLE
    val sendDelaySeconds = remember(settingsVer) {
        prefs.getInt(PreferenceManager.KEY_SMS_SEND_DELAY_SECONDS, 0)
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
    val showStt = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true)
    }
    val replaceVoiceWithEmoji = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_REPLACE_VOICE_WITH_EMOJI, false)
    }
    val showAttachButtonSetting = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_ATTACH_BUTTON, true)
    }
    val customEmojiFontFamily = remember(settingsVer) {
        CustomEmojiPackManager.getCustomEmojiFontFamily(prefs)
    }
    val customEmojiImageMap = remember(settingsVer) {
        CustomEmojiPackManager.getImageEmojiMap(prefs)
    }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var isEmojiSearchFocused by remember { mutableStateOf(false) }
    var showAttachPanel by remember { mutableStateOf(false) }
    var reactionPickerMessageId by remember { mutableStateOf<Long?>(null) }
    var reactionPickerSearchFocused by remember { mutableStateOf(false) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    LaunchedEffect(showEmojiPicker) {
        if (!showEmojiPicker) {
            isEmojiSearchFocused = false
        }
    }
    LaunchedEffect(showAttachButtonSetting) {
        if (!showAttachButtonSetting) {
            showAttachPanel = false
        }
    }
    LaunchedEffect(showStt) {
        if (!showStt) {
            showEmojiPicker = false
            isEmojiSearchFocused = false
        }
    }
    val composerInteractionSource = remember { MutableInteractionSource() }
    LaunchedEffect(composerInteractionSource) {
        composerInteractionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press && (showEmojiPicker || showAttachPanel)) {
                isEmojiSearchFocused = false
                showEmojiPicker = false
                showAttachPanel = false
            }
        }
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.isImeVisible
    val density = LocalDensity.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp() }
    val imeAboveNavDp = (imeBottomDp - navBarBottom).coerceAtLeast(0.dp)
    val targetEmojiHeight = when {
        !showStt || !replaceVoiceWithEmoji || !showEmojiPicker -> 0.dp
        isEmojiSearchFocused -> 248.dp
        else -> 358.dp
    }
    val animatedEmojiHeight by animateDpAsState(
        targetValue = targetEmojiHeight,
        animationSpec = tween(
            durationMillis = if (showEmojiPicker) 380 else 440,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "emojiPanelHeight"
    )
    val targetAttachHeight = if (showAttachPanel) 144.dp else 0.dp
    val animatedAttachHeight by animateDpAsState(
        targetValue = targetAttachHeight,
        animationSpec = tween(
            durationMillis = if (showAttachPanel) 420 else 460,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "attachPanelHeight"
    )
    val activeBottomPanelHeight = animatedEmojiHeight + animatedAttachHeight
    val bottomInsetDp = if (showEmojiPicker && isEmojiSearchFocused) {
        navBarBottom + imeAboveNavDp + activeBottomPanelHeight
    } else {
        navBarBottom + maxOf(imeAboveNavDp, activeBottomPanelHeight)
    }
    val emojiComposerBottomPad = if (showEmojiPicker && isEmojiSearchFocused) {
        navBarBottom + imeAboveNavDp
    } else {
        navBarBottom + (imeAboveNavDp - activeBottomPanelHeight).coerceAtLeast(0.dp)
    }
    var floatingBottomHeightPx by remember { mutableIntStateOf(0) }

    BackHandler(enabled = reactionPickerMessageId != null) {
        reactionPickerSearchFocused = false
        reactionPickerMessageId = null
    }
    BackHandler(enabled = showEmojiPicker || showAttachPanel) {
        isEmojiSearchFocused = false
        showEmojiPicker = false
        showAttachPanel = false
    }
    val autoColor = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
    }
    val smsAvatarConfig = com.coolappstore.everdialer.by.svhp.view.components.rememberAvatarDisplayConfig(
        prefs,
        settingsVer,
        PreferenceManager.KEY_SMS_PFP_SHAPE,
        PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
    )

    val sendButtonScale = remember { Animatable(1f) }
    val sendIconOffset = remember { Animatable(0f) }
    val sendIconRotation = remember { Animatable(0f) }
    val sendBurstController = rememberSendButtonBurstController()

    var messageTfv by remember(initialText, threadId, address) {
        val initial = if (!initialText.isNullOrBlank()) initialText else prefs.getSmsDraft(effectiveThreadId, address)
        mutableStateOf(TextFieldValue(text = initial, selection = TextRange(initial.length)))
    }
    val latestMessageText by rememberUpdatedState(messageTfv.text)
    LaunchedEffect(messageTfv.text, effectiveThreadId, address) {
        kotlinx.coroutines.delay(350L)
        prefs.saveSmsDraft(effectiveThreadId, address, messageTfv.text)
    }
    DisposableEffect(effectiveThreadId, address) {
        onDispose {
            prefs.saveSmsDraft(effectiveThreadId, address, latestMessageText)
        }
    }
    var showMenu by remember { mutableStateOf(false) }
    var isPinned by remember(settingsVer, effectiveThreadId) {
        mutableStateOf(prefs.isSmsThreadPinned(effectiveThreadId))
    }
    var isMuted by remember(settingsVer, address) {
        mutableStateOf(prefs.isSmsMuted(address))
    }
    val blockedVer by BlockedNumbersManager.blockedStateVersion.collectAsState()
    var isBlocked by remember(settingsVer, blockedVer, address) {
        mutableStateOf(BlockedNumbersManager.isBlocked(context, prefs, address))
    }
    var messageToDelete by remember { mutableStateOf<SmsMessage?>(null) }
    var messageToSelect by remember { mutableStateOf<SmsMessage?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteMultipleMessagesDialog by remember { mutableStateOf(false) }
    var showDefaultSmsRequiredDialog by remember { mutableStateOf(false) }
    var isDefaultSms by remember { mutableStateOf(DefaultSmsManager.isDefaultSms(context)) }

    val defaultSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        isDefaultSms = DefaultSmsManager.isDefaultSms(context)
    }

    // Multi-select & delete-animation state
    val selectedMessageIds = remember { mutableStateListOf<Long>() }
    val deletingMessageKeys = remember { mutableStateListOf<String>() }
    val isSelectionMode = selectedMessageIds.isNotEmpty()

    fun messageDeleteKey(id: Long, isMms: Boolean): String = if (isMms) "mms_$id" else "sms_$id"

    BackHandler(enabled = isSelectionMode) {
        selectedMessageIds.clear()
    }

    // Quik Delayed Sending Countdown state
    var pendingSendJob by remember { mutableStateOf<Job?>(null) }
    var pendingCountdown by remember { mutableIntStateOf(0) }
    var pendingMessagePayload by remember { mutableStateOf<String?>(null) }
    var pendingAttachmentPayload by remember { mutableStateOf<List<MmsAttachmentInput>>(emptyList()) }

    // MMS Attachment state & pickers
    val pendingAttachments = remember { mutableStateListOf<MmsAttachmentInput>() }

    fun addAttachmentUri(uri: Uri?, fallbackMime: String) {
        if (uri == null) return
        val resolved = MmsPduBuilder.resolveAttachment(context, uri, fallbackMime)
        if (pendingAttachments.none { it.uri == resolved.uri }) {
            pendingAttachments.add(resolved)
        }
    }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        addAttachmentUri(uri, "image/*")
    }
    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        addAttachmentUri(uri, "video/*")
    }
    val pickAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        addAttachmentUri(uri, "audio/*")
    }
    val pickFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        addAttachmentUri(uri, "application/octet-stream")
    }

    // File Saver UI (CreateDocument) for downloading received/sent MMS media & files
    val pendingDownloadParts = remember { mutableStateListOf<MmsPart>() }
    var activeDownloadPart by remember { mutableStateOf<MmsPart?>(null) }
    var nextDownloadTrigger by remember { mutableIntStateOf(0) }

    val saveAttachmentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val currentPart = activeDownloadPart
        activeDownloadPart = null
        val destUri = if (result.resultCode == Activity.RESULT_OK) result.data?.data else null
        if (currentPart != null && destUri != null && !currentPart.uri.isNullOrBlank()) {
            coroutineScope.launch(Dispatchers.IO) {
                val saved = runCatching {
                    val srcUri = Uri.parse(currentPart.uri)
                    context.contentResolver.openInputStream(srcUri)?.use { input ->
                        context.contentResolver.openOutputStream(destUri)?.use { output ->
                            input.copyTo(output)
                        }
                    }
                    true
                }.getOrDefault(false)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        context,
                        com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(
                            if (saved) "Saved attachment" else "Failed to save attachment"
                        ),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        // If multiple attachments were queued for saving, trigger next File Saver UI
        if (pendingDownloadParts.isNotEmpty() && result.resultCode == Activity.RESULT_OK) {
            nextDownloadTrigger++
        } else {
            pendingDownloadParts.clear()
        }
    }

    fun launchSaveSinglePart(part: MmsPart) {
        activeDownloadPart = part
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(part.contentType) ?: "bin"
        val title = part.fileName?.takeIf { it.isNotBlank() } ?: "attachment_${part.id}.$ext"
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = part.contentType.ifBlank { "*/*" }
            putExtra(Intent.EXTRA_TITLE, title)
        }
        try {
            saveAttachmentLauncher.launch(intent)
        } catch (_: Throwable) {
            activeDownloadPart = null
            pendingDownloadParts.clear()
            Toast.makeText(
                context,
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Unable to open file saver"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(nextDownloadTrigger) {
        if (nextDownloadTrigger > 0 && pendingDownloadParts.isNotEmpty() && activeDownloadPart == null) {
            val next = pendingDownloadParts.removeAt(0)
            launchSaveSinglePart(next)
        }
    }

    fun launchSaveParts(parts: List<MmsPart>) {
        val valid = parts.filter { !it.uri.isNullOrBlank() }
        if (valid.isEmpty()) return
        pendingDownloadParts.clear()
        val first = valid.first()
        if (valid.size > 1) {
            pendingDownloadParts.addAll(valid.drop(1))
        }
        launchSaveSinglePart(first)
    }

    // Real-time Voice Message Recorder state
    var isVoiceRecorderVisible by remember { mutableStateOf(false) }
    var isVoicePaused by remember { mutableStateOf(false) }
    var voiceDurationMs by remember { mutableLongStateOf(0L) }
    val voiceAmplitudes = remember { mutableStateListOf<Float>() }
    var voiceMediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var voiceTempFile by remember { mutableStateOf<java.io.File?>(null) }

    fun releaseVoiceRecorder(deleteFile: Boolean) {
        val rec = voiceMediaRecorder
        voiceMediaRecorder = null
        if (rec != null) {
            runCatching { rec.stop() }
            runCatching { rec.release() }
        }
        if (deleteFile) {
            voiceTempFile?.let { runCatching { it.delete() } }
            voiceTempFile = null
        }
    }

    fun startRealTimeVoiceRecording() {
        releaseVoiceRecorder(deleteFile = true)
        val outFile = java.io.File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
        val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(32000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            voiceMediaRecorder = recorder
            voiceTempFile = outFile
            voiceDurationMs = 0L
            voiceAmplitudes.clear()
            isVoicePaused = false
            showAttachPanel = false
            showEmojiPicker = false
            isVoiceRecorderVisible = true
        } catch (_: Throwable) {
            runCatching { recorder.release() }
            runCatching { outFile.delete() }
            Toast.makeText(
                context,
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Could not start voice recording"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startRealTimeVoiceRecording()
        } else {
            Toast.makeText(
                context,
                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Microphone permission required"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun requestAndStartVoiceRecording() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startRealTimeVoiceRecording()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(isVoiceRecorderVisible, isVoicePaused) {
        if (isVoiceRecorderVisible && !isVoicePaused) {
            var lastTick = System.currentTimeMillis()
            while (isActive && isVoiceRecorderVisible && !isVoicePaused) {
                delay(80)
                val now = System.currentTimeMillis()
                voiceDurationMs += (now - lastTick).coerceAtLeast(0L)
                lastTick = now
                val rawAmp = runCatching { voiceMediaRecorder?.maxAmplitude ?: 0 }.getOrDefault(0)
                val normalized = (rawAmp / 22000f).coerceIn(0.14f, 1f)
                voiceAmplitudes.add(normalized)
                if (voiceAmplitudes.size > 32) {
                    voiceAmplitudes.removeAt(0)
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            releaseVoiceRecorder(deleteFile = true)
        }
    }

    val measuredBottomBarDp = with(density) { floatingBottomHeightPx.toDp() }

    // Speech to text launcher
    val sttLauncher = rememberVoiceSearchLauncher { spokenText ->
        val cur = messageTfv.text
        val updated = if (cur.isBlank()) spokenText else "$cur $spokenText"
        messageTfv = TextFieldValue(text = updated, selection = TextRange(updated.length))
        prefs.saveSmsDraft(effectiveThreadId, address, updated)
    }

    // Resolve matched contact accurately using PhoneNumberUtils
    val matchedContact = remember(allContacts, address) {
        if (address.isBlank()) null
        else allContacts.firstOrNull { c ->
            c.phoneNumbers.any { num ->
                PhoneNumberUtils.compare(context, num, address)
            }
        }
    }

    // Resolve contact photo: use explicitly passed photoUri first, then matchedContact's photoUri.
    // If none exists, keep null (NEVER fallback to other contacts!)
    val resolvedPhotoUri = remember(photoUri, matchedContact) {
        if (!photoUri.isNullOrBlank()) photoUri
        else matchedContact?.photoUri
    }

    // Available SIM subscriptions
    val subscriptionManager = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
        } else null
    }

    val activeSims: List<SubscriptionInfo> = remember {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 &&
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.READ_PHONE_STATE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                subscriptionManager?.activeSubscriptionInfoList ?: emptyList()
            } else {
                emptyList()
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    val sortedSims: List<SubscriptionInfo> = remember(activeSims) {
        activeSims.sortedBy { it.simSlotIndex }
    }

    val messageSubIds = remember(messages) {
        messages.mapNotNull { it.subId }.distinct()
    }
    val subIdToSlotMap: Map<Int, Int> = remember(activeSims, messageSubIds) {
        val map = HashMap<Int, Int>()
        activeSims.forEach { sub ->
            if (sub.subscriptionId >= 0 && sub.simSlotIndex in 0..1) {
                map[sub.subscriptionId] = sub.simSlotIndex
            }
        }
        val hasPhoneState = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.READ_PHONE_STATE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (hasPhoneState && subscriptionManager != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    subscriptionManager.completeActiveSubscriptionInfoList.forEach { sub ->
                        if (sub.subscriptionId >= 0 && sub.simSlotIndex in 0..1) {
                            map.putIfAbsent(sub.subscriptionId, sub.simSlotIndex)
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    subscriptionManager.accessibleSubscriptionInfoList?.forEach { sub ->
                        if (sub.subscriptionId >= 0 && sub.simSlotIndex in 0..1) {
                            map.putIfAbsent(sub.subscriptionId, sub.simSlotIndex)
                        }
                    }
                }
            } catch (_: Throwable) {}
        }
        messageSubIds.forEach { subId ->
            if (subId >= 0 && !map.containsKey(subId)) {
                val resolvedSlot = try {
                    when {
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                            val idx = SubscriptionManager.getSlotIndex(subId)
                            if (idx in 0..1) idx else null
                        }
                        hasPhoneState && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 -> {
                            subscriptionManager?.getActiveSubscriptionInfo(subId)?.simSlotIndex?.takeIf { it in 0..1 }
                        }
                        else -> null
                    }
                } catch (_: Throwable) {
                    null
                }
                if (resolvedSlot != null) {
                    map[subId] = resolvedSlot
                }
            }
        }
        map
    }

    val listBottomPadding = if (floatingBottomHeightPx > 0) {
        measuredBottomBarDp + 12.dp
    } else {
        108.dp + bottomInsetDp + (if (sortedSims.size == 2) 48.dp else 0.dp) + (if (pendingCountdown > 0) 64.dp else 0.dp)
    }

    var userSelectedSimManually by remember { mutableStateOf(false) }

    val initialSubId = remember(sortedSims, settingsVer) {
        if (sortedSims.isEmpty()) null
        else {
            val perAddressSubId = if (address.isNotBlank()) prefs.getInt("last_used_sms_sub_id_$address", -1) else -1
            if (perAddressSubId != -1 && sortedSims.any { it.subscriptionId == perAddressSubId }) {
                perAddressSubId
            } else {
                val forcedSlot = prefs.getInt(PreferenceManager.KEY_SMS_DEFAULT_SIM_SLOT, -1)
                val forcedSubId = if (forcedSlot in 0..1) {
                    sortedSims.firstOrNull { it.simSlotIndex == forcedSlot }?.subscriptionId
                } else null
                if (forcedSubId != null) {
                    forcedSubId
                } else {
                    val globalSubId = prefs.getInt("last_used_sms_sub_id", -1)
                    if (globalSubId != -1 && sortedSims.any { it.subscriptionId == globalSubId }) {
                        globalSubId
                    } else {
                        sortedSims.firstOrNull()?.subscriptionId
                    }
                }
            }
        }
    }

    var selectedSubId by remember(sortedSims, initialSubId) {
        mutableStateOf(initialSubId)
    }

    LaunchedEffect(messages) {
        val hasStoredPref = address.isNotBlank() && prefs.getInt("last_used_sms_sub_id_$address", -1) != -1
        val hasForcedDefaultSlot = prefs.getInt(PreferenceManager.KEY_SMS_DEFAULT_SIM_SLOT, -1) in 0..1
        if (!userSelectedSimManually && !hasStoredPref && !hasForcedDefaultSlot && messages.isNotEmpty() && sortedSims.size == 2) {
            val lastUsedInChat = messages.lastOrNull { m ->
                m.subId != null && sortedSims.any { it.subscriptionId == m.subId }
            }?.subId
            if (lastUsedInChat != null) {
                selectedSubId = lastUsedInChat
            }
        }
    }

    LaunchedEffect(effectiveThreadId, address) {
        if (effectiveThreadId <= 0 && address.isNotBlank()) {
            val resolved = smsVM.getOrCreateThreadId(address)
            if (resolved > 0) {
                effectiveThreadId = resolved
            } else {
                loadThreadRequested = true
                // Keep retrying thread discovery if initial message/thread creation happens while screen is open
                while (isActive && effectiveThreadId <= 0) {
                    delay(2000)
                    val matchedFromList = smsVM.conversations.value.firstOrNull { conv ->
                        conv.threadId > 0 && android.telephony.PhoneNumberUtils.compare(context, conv.address, address)
                    }?.threadId
                    val retryResolved = matchedFromList ?: smsVM.getOrCreateThreadId(address)
                    if (retryResolved > 0) {
                        effectiveThreadId = retryResolved
                        break
                    }
                }
            }
        }
        if (effectiveThreadId > 0) {
            smsVM.loadThreadMessages(effectiveThreadId, address)
            loadThreadRequested = true
            // Gentle fallback refresh only when idle, so large chats are never cancelled mid-load
            while (isActive) {
                delay(15000)
                smsVM.refreshThreadIfIdle(effectiveThreadId, address)
            }
        } else if (address.isBlank()) {
            loadThreadRequested = true
        }
    }

    LaunchedEffect(address) {
        SmsEventBus.newSmsEvent.collect { _ ->
            if (effectiveThreadId <= 0 && address.isNotBlank()) {
                val resolved = smsVM.getOrCreateThreadId(address)
                if (resolved > 0) {
                    effectiveThreadId = resolved
                    smsVM.loadThreadMessages(resolved, address, forceRefresh = true)
                }
            }
        }
    }

    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    // Scheduled SMS state
    var showScheduleMenu by remember { mutableStateOf(false) }
    var scheduledVersion by remember { mutableIntStateOf(0) }
    val scheduledMessages = remember(scheduledVersion, settingsVer, effectiveThreadId, address) {
        ScheduledSmsManager.getEntriesForThreadOrAddress(prefs, effectiveThreadId, address)
    }

    fun scheduleMessageAt(timestamp: Long) {
        if (messageTfv.text.isBlank()) return
        val textToSchedule = messageTfv.text.trim()
        messageTfv = TextFieldValue("")
        prefs.clearSmsDraft(effectiveThreadId, address)
        val entry = ScheduledSmsEntry(
            id = UUID.randomUUID().toString(),
            threadId = effectiveThreadId,
            address = address,
            body = textToSchedule,
            subId = selectedSubId,
            scheduledTime = timestamp
        )
        ScheduledSmsManager.addEntry(context, prefs, entry)
        scheduledVersion++
        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Message scheduled"), Toast.LENGTH_SHORT).show()
    }

    var showModernTimePicker by remember { mutableStateOf(false) }
    var showModernDatePicker by remember { mutableStateOf(false) }
    var scheduledDateMillis by remember { mutableStateOf<Long?>(null) }

    val initialHour = remember {
        val c = Calendar.getInstance()
        (c.get(Calendar.HOUR_OF_DAY) + ((c.get(Calendar.MINUTE) + 5) / 60)) % 24
    }
    val initialMinute = remember {
        (Calendar.getInstance().get(Calendar.MINUTE) + 5) % 60
    }
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false
    )
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    fun openClockPicker() {
        scheduledDateMillis = null
        showModernTimePicker = true
    }

    fun openDatePicker() {
        showModernDatePicker = true
    }

    fun doSendMessage(rawText: String, attachmentsToSend: List<MmsAttachmentInput> = emptyList()) {
        var finalBody = rawText
        if (finalBody.isNotBlank() && signatureEnabled && signatureText.isNotBlank()) {
            finalBody = "$finalBody\n$signatureText"
        }
        if (finalBody.isNotBlank() && stripUnicode) {
            finalBody = Normalizer.normalize(finalBody, Normalizer.Form.NFD)
                .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        }

        selectedSubId?.let { subId ->
            prefs.setInt("last_used_sms_sub_id", subId)
            if (address.isNotBlank()) {
                prefs.setInt("last_used_sms_sub_id_$address", subId)
            }
        }

        userJustSentMessage = true
        loadThreadRequested = true
        hasSyncedLiveThread = true
        if (attachmentsToSend.isNotEmpty()) {
            smsVM.sendMmsMessage(address, finalBody, attachmentsToSend, selectedSubId) { errorMsg ->
                if (errorMsg != null) {
                    Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            smsVM.sendMessage(address, finalBody, selectedSubId) { success ->
                if (!success) {
                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to send message"), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun initiateSend() {
        if (messageTfv.text.isBlank() && pendingAttachments.isEmpty()) return
        val textToProcess = messageTfv.text.trim()
        val attachmentsToProcess = pendingAttachments.toList()
        sendBurstController.triggerSendBurst(textToProcess)
        messageTfv = TextFieldValue("")
        pendingAttachments.clear()
        prefs.clearSmsDraft(effectiveThreadId, address)

        // Smooth and slow tactile animation when send button is clicked
        coroutineScope.launch {
            launch {
                sendButtonScale.animateTo(
                    targetValue = 0.72f,
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                )
                sendButtonScale.animateTo(
                    targetValue = 1.1f,
                    animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
                )
                sendButtonScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                sendIconOffset.animateTo(
                    targetValue = -12f,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                )
                sendIconOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 340, easing = LinearOutSlowInEasing)
                )
            }
            launch {
                sendIconRotation.animateTo(
                    targetValue = -35f,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                )
                sendIconRotation.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 340, easing = LinearOutSlowInEasing)
                )
            }
        }

        if (sendDelaySeconds > 0) {
            // Flush any previous still-waiting delayed message instead of silently discarding it
            val prevPayload = pendingMessagePayload
            val prevAttachments = pendingAttachmentPayload
            if (pendingSendJob?.isActive == true && (prevPayload?.isNotBlank() == true || prevAttachments.isNotEmpty())) {
                pendingSendJob?.cancel()
                pendingMessagePayload = null
                pendingAttachmentPayload = emptyList()
                pendingCountdown = 0
                doSendMessage(prevPayload ?: "", prevAttachments)
            } else {
                pendingSendJob?.cancel()
            }
            pendingMessagePayload = textToProcess
            pendingAttachmentPayload = attachmentsToProcess
            pendingCountdown = sendDelaySeconds
            pendingSendJob = coroutineScope.launch {
                while (pendingCountdown > 0) {
                    delay(1000)
                    pendingCountdown -= 1
                }
                val payload = pendingMessagePayload ?: ""
                val payloadAttachments = pendingAttachmentPayload
                pendingMessagePayload = null
                pendingAttachmentPayload = emptyList()
                if (payload.isNotBlank() || payloadAttachments.isNotEmpty()) {
                    doSendMessage(payload, payloadAttachments)
                }
            }
        } else {
            doSendMessage(textToProcess, attachmentsToProcess)
        }
    }

    fun cancelPendingSend() {
        pendingSendJob?.cancel()
        pendingSendJob = null
        pendingMessagePayload?.let { restored ->
            messageTfv = TextFieldValue(text = restored, selection = TextRange(restored.length))
        }
        if (pendingAttachmentPayload.isNotEmpty()) {
            pendingAttachments.addAll(pendingAttachmentPayload)
        }
        pendingMessagePayload = null
        pendingAttachmentPayload = emptyList()
        pendingCountdown = 0
    }

    val pinnedMsgIds = remember(settingsVer) { prefs.getPinnedSmsMessages() }
    val localReactionMap = remember(settingsVer) { prefs.getSmsMessageReactions() }
    val smsReactionMap = parsedReactions.reactionByMessageKey
    val starredMsgIds = remember(settingsVer) { prefs.getStarredSmsMessages() }
    fun handleReactionChange(targetMsg: SmsMessage, newEmoji: String?) {
        val msgKey = com.coolappstore.everdialer.by.svhp.controller.util.SmsReactionHelper.messageKey(targetMsg)
        val previousEmoji = smsReactionMap[msgKey] ?: localReactionMap[targetMsg.id]
        prefs.setSmsMessageReaction(targetMsg.id, newEmoji)
        if (address.isNotBlank() && DefaultSmsManager.isDefaultSms(context)) {
            val smsBody = when {
                !newEmoji.isNullOrBlank() -> com.coolappstore.everdialer.by.svhp.controller.util.SmsReactionHelper.formatReactionSms(newEmoji, targetMsg)
                !previousEmoji.isNullOrBlank() -> com.coolappstore.everdialer.by.svhp.controller.util.SmsReactionHelper.formatRemoveReactionSms(previousEmoji, targetMsg)
                else -> null
            }
            if (!smsBody.isNullOrBlank()) {
                smsVM.sendMessage(address, smsBody, selectedSubId) { success ->
                    if (!success) {
                        Toast.makeText(
                            context,
                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to send reaction SMS"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }
    val pinnedMessages = remember(messages, settingsVer) {
        messages.filter { it.id in pinnedMsgIds }
    }
    val topBarPillColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val bottomBarPillColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val isDarkSurface = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val autoColorContactName = contactName?.takeIf { it.isNotBlank() } ?: matchedContact?.name
    val customBgColorInt = remember(settingsVer, address, autoColorContactName, isDarkSurface) {
        SmsChatCustomizationManager.resolveEffectiveBackgroundColorInt(prefs, address, autoColorContactName, isDarkSurface)
    }
    val customOutgoingColorInt = remember(settingsVer, address, autoColorContactName, isDarkSurface) {
        SmsChatCustomizationManager.resolveEffectiveOutgoingColorInt(prefs, address, autoColorContactName, isDarkSurface)
    }
    val customIncomingColorInt = remember(settingsVer, address, autoColorContactName, isDarkSurface) {
        SmsChatCustomizationManager.resolveEffectiveIncomingColorInt(prefs, address, autoColorContactName, isDarkSurface)
    }

    val customEmojiInlineContent = remember(customEmojiImageMap) {
        CustomEmojiPackManager.buildEmojiInlineContent(customEmojiImageMap)
    }

    CompositionLocalProvider(
        LocalCustomEmojiFontFamily provides customEmojiFontFamily,
        LocalCustomEmojiImageMap provides customEmojiImageMap,
        com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiInlineContent provides customEmojiInlineContent
    ) {
        ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // 1. Chat background + wallpaper + scrolling messages
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (!chatBgSpec.hasCustomBackground) {
                                Modifier.background(customBgColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surface)
                            } else {
                                Modifier
                            }
                        )
                ) {
                    when (chatBgSpec.type) {
                        "wallpaper" -> {
                            val wallpaperDrawable = remember {
                                try {
                                    android.app.WallpaperManager.getInstance(context).drawable
                                } catch (_: Throwable) { null }
                            }
                            if (wallpaperDrawable != null) {
                                AsyncImage(
                                    model = wallpaperDrawable,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        "picture", "video" -> {
                            com.coolappstore.everdialer.by.svhp.view.components.DialpadBackgroundLayer(
                                bgType = chatBgSpec.type,
                                bgFile = chatBgSpec.file,
                                bgZoom = chatBgSpec.zoom,
                                bgPanX = chatBgSpec.panX,
                                bgPanY = chatBgSpec.panY,
                                bgDim = chatBgSpec.dim,
                                bgBlur = chatBgSpec.blur,
                                bgVideoSpeed = chatBgSpec.videoSpeed
                            )
                        }
                        "legacy" -> {
                            chatBgSpec.legacyUri?.let { uriStr ->
                                AsyncImage(
                                    model = Uri.parse(uriStr),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!hasCompletedInitialFetch || isThreadLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("No messages in this conversation"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    val showSimInChat = remember(settingsVer) { prefs.isShowSimInChat(context) }
                    val appCornerRadius = remember(settingsVer) { prefs.getFloat(PreferenceManager.KEY_CORNER_RADIUS, 28f) }
                    val bubbleCornerRadius = remember(appCornerRadius) {
                        if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (14f / 28f)).dp
                    }
                    val modernBubbleRadius = remember(appCornerRadius) {
                        if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (18f / 28f)).coerceAtLeast(14f).dp
                    }
                    val outgoingShape = remember(isModernBubbleStyle, bubbleCornerRadius, modernBubbleRadius) {
                        if (isModernBubbleStyle) {
                            ModernSpeechBubbleShape(isOutgoing = true, cornerRadius = modernBubbleRadius, showTail = true)
                        } else {
                            WindowsPhoneBubbleShape(isOutgoing = true, cornerRadius = bubbleCornerRadius)
                        }
                    }
                    val outgoingPlainShape = remember(isModernBubbleStyle, bubbleCornerRadius, modernBubbleRadius) {
                        if (isModernBubbleStyle) {
                            ModernSpeechBubbleShape(isOutgoing = true, cornerRadius = modernBubbleRadius, showTail = false)
                        } else {
                            RoundedCornerShape(bubbleCornerRadius)
                        }
                    }
                    val incomingShape = remember(isModernBubbleStyle, bubbleCornerRadius, modernBubbleRadius) {
                        if (isModernBubbleStyle) {
                            ModernSpeechBubbleShape(isOutgoing = false, cornerRadius = modernBubbleRadius, showTail = true)
                        } else {
                            WindowsPhoneBubbleShape(isOutgoing = false, cornerRadius = bubbleCornerRadius)
                        }
                    }
                    val incomingPlainShape = remember(isModernBubbleStyle, bubbleCornerRadius, modernBubbleRadius) {
                        if (isModernBubbleStyle) {
                            ModernSpeechBubbleShape(isOutgoing = false, cornerRadius = modernBubbleRadius, showTail = false)
                        } else {
                            RoundedCornerShape(bubbleCornerRadius)
                        }
                    }
                    val rowShape = remember(appCornerRadius) {
                        RoundedCornerShape((appCornerRadius.coerceAtLeast(0f) * (16f / 28f)).dp)
                    }
                    val mmsImageShape = remember(appCornerRadius) {
                        RoundedCornerShape((appCornerRadius.coerceAtLeast(0f) * (8f / 28f)).dp)
                    }
                    val messageTimes = remember(messages) {
                        val map = HashMap<Long, String>(messages.size)
                        for (m in messages) {
                            val timeKey = if (m.isMms) -m.id - 1L else m.id
                            map[timeKey] = timeFormat.format(Date(m.date))
                        }
                        map
                    }
                    val reversedItems = remember(chatListItems) { chatListItems.asReversed() }
                    var activeFastMsgMenuId by remember { mutableStateOf<Long?>(null) }

                    LazyColumn(
                        state = listState,
                        reverseLayout = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
                        contentPadding = PaddingValues(
                            top = statusBarTop + 80.dp + (if (pinnedMessages.isNotEmpty()) 58.dp else 0.dp),
                            bottom = (listBottomPadding - 7.dp).coerceAtLeast(0.dp)
                        )
                    ) {
                        // Permanent index-0 anchor prevents Compose from shifting scroll position to the previous newest item when a new message arrives
                        item(key = "chat_bottom_anchor", contentType = "chatAnchor") {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                            )
                        }
                        itemsIndexed(
                            items = reversedItems,
                            key = { _, item ->
                                when (item) {
                                    is ChatListItem.DateHeader -> "date_${item.dayKey}"
                                    is ChatListItem.Message -> if (item.message.isMms) "mms_${item.message.id}" else "sms_${item.message.id}"
                                }
                            },
                            contentType = { _, item ->
                                when (item) {
                                    is ChatListItem.DateHeader -> "chatDateHeader"
                                    is ChatListItem.Message -> "chatBubbleFast"
                                }
                            }
                        ) { idx, item ->
                            when (item) {
                                is ChatListItem.DateHeader -> Box(
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(260),
                                        fadeOutSpec = tween(200),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                ) {
                                    ChatDateHeader(text = item.title)
                                }
                                is ChatListItem.Message -> {
                                    val message = item.message
                                    val prevAbove = reversedItems.getOrNull(idx + 1) as? ChatListItem.Message
                                    val hasSameAbove = prevAbove != null && prevAbove.message.isOutgoing == message.isOutgoing
                                    val nextBelow = if (idx > 0) reversedItems.getOrNull(idx - 1) as? ChatListItem.Message else null
                                    val hasSameBelow = nextBelow != null && nextBelow.message.isOutgoing == message.isOutgoing
                                    val showTail = if (isModernBubbleStyle || message.isOutgoing) !hasSameBelow else !hasSameAbove
                                    val bubbleShapeForMsg = if (message.isOutgoing) {
                                        if (showTail) outgoingShape else outgoingPlainShape
                                    } else {
                                        if (showTail) incomingShape else incomingPlainShape
                                    }
                                    val msgKey = messageDeleteKey(message.id, message.isMms)
                                    val isDeleting = msgKey in deletingMessageKeys
                                    val timeKey = if (message.isMms) -message.id - 1L else message.id
                                    val visibleState = remember(timeKey) {
                                        val isLiveNewMsg = message.date >= chatOpenedTimeMs - 3000L || userJustSentMessage
                                        val shouldReveal = liveAnimationArmed && settledMessageKeys.add(timeKey) && isLiveNewMsg
                                        MutableTransitionState(initialState = !shouldReveal).apply {
                                            targetState = true
                                        }
                                    }
                                    SideEffect {
                                        val desired = !isDeleting
                                        if (visibleState.targetState != desired) {
                                            visibleState.targetState = desired
                                        }
                                    }
                                    AnimatedVisibility(
                                        visibleState = visibleState,
                                        modifier = Modifier.animateItem(
                                            fadeInSpec = tween(260),
                                            fadeOutSpec = tween(200),
                                            placementSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        ),
                                        enter = fadeIn(
                                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                        ) + scaleIn(
                                            initialScale = 0.90f,
                                            transformOrigin = TransformOrigin(if (message.isOutgoing) 1f else 0f, 1f),
                                            animationSpec = tween(durationMillis = 260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                                        ) + expandVertically(
                                            expandFrom = Alignment.Bottom,
                                            animationSpec = tween(durationMillis = 260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                                        ),
                                        exit = fadeOut(
                                            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                                        ) + scaleOut(
                                            targetScale = 0.86f,
                                            transformOrigin = TransformOrigin(if (message.isOutgoing) 1f else 0f, 0.5f),
                                            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                        ) + shrinkVertically(
                                            shrinkTowards = Alignment.CenterVertically,
                                            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                                        )
                                    ) {
                                        com.coolappstore.everdialer.by.svhp.view.components.FastChatBubble(
                                            message = message,
                                            timeStr = messageTimes[timeKey] ?: timeFormat.format(Date(message.date)),
                                            fontSize = chatFontSize.sp,
                                            outgoingCustomColor = customOutgoingColorInt?.let { Color(it) },
                                            incomingCustomColor = customIncomingColorInt?.let { Color(it) },
                                            isSelected = selectedMessageIds.contains(message.id),
                                            isSelectionMode = isSelectionMode,
                                            isPinned = message.id in pinnedMsgIds,
                                            isStarred = message.id in starredMsgIds,
                                            reactionEmoji = smsReactionMap[timeKey] ?: localReactionMap[message.id],
                                            showSimInChat = showSimInChat,
                                            sortedSims = sortedSims,
                                            subIdToSlotMap = subIdToSlotMap,
                                            bubbleShape = bubbleShapeForMsg,
                                            isModernBubble = isModernBubbleStyle,
                                            showTail = showTail,
                                            rowShape = rowShape,
                                            mmsImageShape = mmsImageShape,
                                            isMenuOpen = activeFastMsgMenuId == message.id && !isSelectionMode,
                                            onOpenMenu = {
                                                val wasImeOpen = imeAboveNavDp > 0.dp || isImeVisible
                                                if (wasImeOpen || showEmojiPicker || showAttachPanel) {
                                                    focusManager.clearFocus()
                                                    keyboardController?.hide()
                                                    showEmojiPicker = false
                                                    showAttachPanel = false
                                                }
                                                if (wasImeOpen) {
                                                    coroutineScope.launch {
                                                        delay(120L)
                                                        activeFastMsgMenuId = message.id
                                                    }
                                                } else {
                                                    activeFastMsgMenuId = message.id
                                                }
                                            },
                                            onDismissMenu = { if (activeFastMsgMenuId == message.id) activeFastMsgMenuId = null },
                                            onOpenReactionPicker = {
                                                reactionPickerSearchFocused = false
                                                reactionPickerMessageId = message.id
                                            },
                                            onSetReaction = { newEmoji ->
                                                handleReactionChange(message, newEmoji)
                                            },
                                            onBubbleClick = {
                                                if (isSelectionMode) {
                                                    if (selectedMessageIds.contains(message.id)) {
                                                        selectedMessageIds.remove(message.id)
                                                    } else {
                                                        selectedMessageIds.add(message.id)
                                                    }
                                                }
                                            },
                                            onSelectClick = {
                                                if (!selectedMessageIds.contains(message.id)) {
                                                    selectedMessageIds.add(message.id)
                                                }
                                            },
                                            onCopyClick = { messageToSelect = message },
                                            onDeleteClick = { messageToDelete = message },
                                            onDownloadClick = {
                                                launchSaveParts(message.parts.filter { !it.uri.isNullOrBlank() })
                                            },
                                            prefs = prefs,
                                            smsVM = smsVM
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Floating Top Bar & Pinned Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            ) {
                AnimatedContent(
                    targetState = isSelectionMode,
                    transitionSpec = {
                        ((fadeIn(animationSpec = tween(260)) + slideInVertically(animationSpec = tween(260)) { -it / 3 }) togetherWith
                        (fadeOut(animationSpec = tween(220)) + slideOutVertically(animationSpec = tween(220)) { -it / 3 }))
                            .using(SizeTransform(clip = false))
                    },
                    label = "ChatTopBarAnim"
                ) { selectionMode ->
                    if (selectionMode) {
                        val allSelectedPinned = selectedMessageIds.isNotEmpty() && selectedMessageIds.all { it in pinnedMsgIds }
                        val allSelectedStarred = selectedMessageIds.isNotEmpty() && selectedMessageIds.all { it in starredMsgIds }
                        val selectedMediaParts = remember(messages, selectedMessageIds.toList()) {
                            messages.filter { it.id in selectedMessageIds && it.isMms }
                                .flatMap { msg -> msg.parts.filter { !it.uri.isNullOrBlank() } }
                        }
                        val hasMediaSelected = selectedMediaParts.isNotEmpty()
                        val selPillShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (27f / 28f)).dp)
                        val selBarHeight = 50.dp
                        val selIconBtnSize = if (hasMediaSelected) 34.dp else 38.dp
                        val selIconSize = if (hasMediaSelected) 19.dp else 21.dp
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Left floating pill: Close + selected count
                            Box(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .softDropShadow(shape = selPillShape, elevation = 6.dp, isDark = isDarkSurface)
                            ) {
                                Surface(
                                    shape = selPillShape,
                                    color = topBarPillColor,
                                    modifier = Modifier.height(selBarHeight)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 4.dp, end = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        IconButton(
                                            onClick = { selectedMessageIds.clear() },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Cancel"),
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = if (hasMediaSelected) {
                                                "${selectedMessageIds.size}"
                                            } else {
                                                "${selectedMessageIds.size} ${com.coolappstore.everdialer.by.svhp.controller.util.tr("selected")}"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Right floating pill: cleanly spaced action icons without per-button rings
                            Box(
                                modifier = Modifier
                                    .softDropShadow(shape = selPillShape, elevation = 6.dp, isDark = isDarkSurface)
                            ) {
                                Surface(
                                    shape = selPillShape,
                                    color = topBarPillColor,
                                    modifier = Modifier.height(selBarHeight)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(if (hasMediaSelected) 0.dp else 2.dp)
                                    ) {
                                        if (hasMediaSelected) {
                                            IconButton(
                                                onClick = {
                                                    launchSaveParts(selectedMediaParts)
                                                    selectedMessageIds.clear()
                                                },
                                                modifier = Modifier.size(selIconBtnSize)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Download,
                                                    contentDescription = "Download",
                                                    tint = Color(0xFF4CAF50),
                                                    modifier = Modifier.size(selIconSize)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                val targetPinned = !allSelectedPinned
                                                val count = selectedMessageIds.size
                                                selectedMessageIds.forEach { msgId ->
                                                    prefs.setSmsMessagePinned(msgId, targetPinned)
                                                }
                                                Toast.makeText(
                                                    context,
                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(
                                                        if (targetPinned) "$count message(s) pinned" else "$count message(s) unpinned"
                                                    ),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                selectedMessageIds.clear()
                                            },
                                            modifier = Modifier.size(selIconBtnSize)
                                        ) {
                                            Icon(
                                                Icons.Default.PushPin,
                                                contentDescription = if (allSelectedPinned) "Unpin" else "Pin",
                                                tint = if (allSelectedPinned) Color(0xFFFF9800) else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(selIconSize)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val targetStarred = !allSelectedStarred
                                                val count = selectedMessageIds.size
                                                selectedMessageIds.forEach { msgId ->
                                                    prefs.setSmsMessageStarred(msgId, targetStarred)
                                                }
                                                smsVM.refreshStarredMessages(prefs.getStarredSmsMessages())
                                                Toast.makeText(
                                                    context,
                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(
                                                        if (targetStarred) "$count message(s) starred" else "$count message(s) unstarred"
                                                    ),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                selectedMessageIds.clear()
                                            },
                                            modifier = Modifier.size(selIconBtnSize)
                                        ) {
                                            Icon(
                                                if (allSelectedStarred) Icons.Default.Star else Icons.Default.StarOutline,
                                                contentDescription = if (allSelectedStarred) "Unstar" else "Star",
                                                tint = if (allSelectedStarred) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(selIconSize)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (selectedMessageIds.size == messages.size) {
                                                    selectedMessageIds.clear()
                                                } else {
                                                    selectedMessageIds.clear()
                                                    selectedMessageIds.addAll(messages.map { it.id })
                                                }
                                            },
                                            modifier = Modifier.size(selIconBtnSize)
                                        ) {
                                            Icon(
                                                Icons.Default.SelectAll,
                                                contentDescription = "Select All",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(selIconSize)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                val selectedBodies = messages
                                                    .filter { selectedMessageIds.contains(it.id) }
                                                    .joinToString("\n") { it.body }
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("SMS Messages", selectedBodies))
                                                Toast.makeText(
                                                    context,
                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("${selectedMessageIds.size} message(s) copied"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                selectedMessageIds.clear()
                                            },
                                            modifier = Modifier.size(selIconBtnSize)
                                        ) {
                                            Icon(
                                                Icons.Default.ContentCopy,
                                                contentDescription = "Copy",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(selIconSize)
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                showDeleteMultipleMessagesDialog = true
                                            },
                                            modifier = Modifier.size(selIconBtnSize)
                                        ) {
                                            Icon(
                                                Icons.Outlined.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(selIconSize)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        val iconShape = remember(settingsVer) { prefs.getIconShape() }
                        val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
                        val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
                        val backShapeKey = remember(iconShape) {
                            IconShapeRegistry.resolveShapeKey(iconShape, "sms_chat_back")
                        }
                        val backDefaultShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (27f / 28f)).dp)
                        val backButtonShape = remember(backShapeKey, backDefaultShape) {
                            IconShapeRegistry.resolveShape(backShapeKey, backDefaultShape, 0.dp)
                        }
                        val shouldAnimateBack = iconAnimate && IconShapeRegistry.isExpressive(backShapeKey)
                        val rotationAngleProvider = LocalPfpRotationAngle.current
                        val topActionShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (27f / 28f)).dp)
                        val contactPillShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (27f / 28f)).dp)
                        val topBarElementHeight = 54.dp

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val (backBtnBg, backBtnFg) = com.coolappstore.everdialer.by.svhp.view.components.rememberSettingsBackButtonColors()
                            Box(
                                modifier = Modifier
                                    .size(topBarElementHeight)
                                    .softDropShadow(
                                        shape = backButtonShape,
                                        elevation = 6.dp,
                                        isDark = isDarkSurface,
                                        alphaMultiplier = 1.2f,
                                        rotationDegrees = if (shouldAnimateBack) rotationAngleProvider else null
                                    )
                            ) {
                                FilledIconButton(
                                    onClick = { closeWithAnimation() },
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = backBtnBg,
                                        contentColor = backBtnFg
                                    ),
                                    shape = backButtonShape,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(if (shouldAnimateBack) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        modifier = Modifier
                                            .size((24.dp * iconSizeScale).coerceIn(18.dp, 30.dp))
                                            .then(if (shouldAnimateBack) Modifier.graphicsLayer {
                                                rotationZ = -rotationAngleProvider()
                                                scaleX = 1.18f
                                                scaleY = 1.18f
                                            } else Modifier)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                var pillCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                                Box(
                                    modifier = Modifier.softDropShadow(shape = contactPillShape, elevation = 6.dp, isDark = isDarkSurface)
                                ) {
                                    Surface(
                                        shape = contactPillShape,
                                        color = topBarPillColor,
                                        modifier = Modifier
                                            .height(topBarElementHeight)
                                            .onGloballyPositioned { pillCoords = it }
                                            .clip(contactPillShape)
                                            .clickable {
                                                pillCoords?.let { coords ->
                                                    val center = coords.boundsInRoot().center
                                                    val rootSize = coords.findRootCoordinates().size
                                                    SettingsClickTracker.recordTap(
                                                        center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
                                                    )
                                                }
                                                navigator.navigate(
                                                    ContactDetailsScreenDestination(
                                                        contactId = matchedContact?.id,
                                                        phoneNumber = address
                                                    )
                                                )
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            androidx.compose.runtime.CompositionLocalProvider(
                                                com.coolappstore.everdialer.by.svhp.view.components.LocalAvatarDisplayConfig provides smsAvatarConfig
                                            ) {
                                                RivoAvatar(
                                                    name = contactName ?: address,
                                                    photoUri = resolvedPhotoUri,
                                                    autoColorAvatars = autoColor,
                                                    obeySolidIcons = false,
                                                    size = 40.dp
                                                )
                                            }
                                            val conversationsList by smsVM.conversations.collectAsState()
                                            val currentConv = remember(conversationsList, effectiveThreadId) {
                                                conversationsList.firstOrNull { it.threadId == effectiveThreadId }
                                            }
                                            val groupAddresses = currentConv?.allAddresses?.takeIf { it.size > 1 } ?: emptyList()
                                            val headerTitle = if (groupAddresses.isNotEmpty()) {
                                                currentConv?.contactName?.takeIf { it.isNotBlank() } ?: groupAddresses.joinToString(", ")
                                            } else {
                                                contactName ?: address
                                            }
                                            val headerSubtitle = if (groupAddresses.isNotEmpty()) {
                                                "${groupAddresses.size} participants"
                                            } else if (!contactName.isNullOrBlank()) {
                                                address
                                            } else {
                                                null
                                            }
                                            Column(modifier = Modifier.padding(end = 10.dp)) {
                                                Text(
                                                    text = headerTitle,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (!headerSubtitle.isNullOrBlank()) {
                                                    Text(
                                                        text = headerSubtitle,
                                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(topBarElementHeight)
                                    .softDropShadow(shape = topActionShape, elevation = 6.dp, isDark = isDarkSurface)
                            ) {
                                FilledIconButton(
                                    onClick = {
                                        makeCall(context, address, null)
                                    },
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = topBarPillColor,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    shape = topActionShape,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        Icons.Default.Call,
                                        contentDescription = "Call",
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                            Box {
                                Box(
                                    modifier = Modifier
                                        .size(topBarElementHeight)
                                        .softDropShadow(shape = topActionShape, elevation = 6.dp, isDark = isDarkSurface)
                                ) {
                                    FilledIconButton(
                                        onClick = { showMenu = true },
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = topBarPillColor,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = topActionShape,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            Icons.Default.MoreVert,
                                            contentDescription = "More",
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }
                                    val tm = remember(context) { context.getSystemService(android.content.Context.TELECOM_SERVICE) as? TelecomManager }
                                    val accounts = try { tm?.callCapablePhoneAccounts } catch (_: Throwable) { null } ?: emptyList()
                                    val hasTwoSims = accounts.size >= 2
                                    val account1 = getPhoneAccountForSimSlot(context, accounts, 0)
                                    val account2 = getPhoneAccountForSimSlot(context, accounts, 1)

                                    RivoDropdownMenu(
                                        expanded = showMenu,
                                        onDismissRequest = { showMenu = false }
                                    ) {
                                        RivoDropdownMenuItem(
                                            text = "Call",
                                            icon = Icons.Default.Call,
                                            iconTint = Color(0xFF4CAF50),
                                            onClick = {
                                                showMenu = false
                                                makeCall(context, address, null)
                                            },
                                            trailingContent = if (hasTwoSims && address.isNotBlank()) {
                                                {
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(
                                                            onClick = {
                                                                showMenu = false
                                                                makeCall(context, address, account1)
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
                                                                showMenu = false
                                                                makeCall(context, address, account2)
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
                                        RivoDropdownMenuItem(
                                            text = "Float",
                                            icon = Icons.Outlined.PictureInPicture,
                                            iconTint = Color(0xFF00ACC1),
                                            onClick = {
                                                showMenu = false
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
                                                        threadId = effectiveThreadId,
                                                        address = address,
                                                        contactName = contactName ?: matchedContact?.name,
                                                        photoUri = resolvedPhotoUri
                                                    )
                                                }
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = if (matchedContact != null) "Contact details" else "Add to contacts",
                                            icon = Icons.Outlined.Person,
                                            iconTint = Color(0xFF2196F3),
                                            onClick = {
                                                showMenu = false
                                                navigator.navigate(
                                                    ContactDetailsScreenDestination(
                                                        phoneNumber = address
                                                    )
                                                )
                                            }
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        RivoDropdownMenuItem(
                                            text = if (isPinned) "Unpin chat" else "Pin chat",
                                            icon = Icons.Default.PushPin,
                                            iconTint = Color(0xFFFF9800),
                                            onClick = {
                                                showMenu = false
                                                val next = !isPinned
                                                isPinned = next
                                                prefs.setSmsThreadPinned(effectiveThreadId, next)
                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(if (next) "Chat pinned" else "Chat unpinned"), Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = if (isMuted) "Unmute notifications" else "Mute notifications",
                                            icon = if (isMuted) Icons.Default.NotificationsActive else Icons.Default.NotificationsOff,
                                            iconTint = Color(0xFF9C27B0),
                                            onClick = {
                                                showMenu = false
                                                val next = !isMuted
                                                isMuted = next
                                                prefs.setSmsMuted(address, next)
                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(if (next) "Muted notifications from ${contactName ?: address}" else "Unmuted ${contactName ?: address}"), Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Mark as unread",
                                            icon = Icons.Outlined.MarkChatUnread,
                                            iconTint = Color(0xFF3F51B5),
                                            onClick = {
                                                showMenu = false
                                                smsVM.markThreadAsUnread(effectiveThreadId)
                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Marked as unread"), Toast.LENGTH_SHORT).show()
                                                closeWithAnimation()
                                            }
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        RivoDropdownMenuItem(
                                            text = if (isBlocked) "Unblock number" else "Block number",
                                            icon = if (isBlocked) Icons.Default.RemoveCircleOutline else Icons.Outlined.Block,
                                            iconTint = if (isBlocked) Color(0xFF4CAF50) else Color(0xFFFF5722),
                                            onClick = {
                                                showMenu = false
                                                val next = !isBlocked
                                                isBlocked = next
                                                BlockedNumbersManager.toggle(context, prefs, address)
                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(if (next) "Blocked ${contactName ?: address}" else "Unblocked ${contactName ?: address}"), Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Scheduled messages",
                                            icon = Icons.Default.CalendarMonth,
                                            iconTint = Color(0xFF009688),
                                            onClick = {
                                                showMenu = false
                                                SettingsClickTracker.recordNormalized(0.85f, 0.12f)
                                                navigator.navigate(
                                                    ScheduledMessagesScreenDestination(
                                                        threadId = effectiveThreadId,
                                                        address = address,
                                                        contactName = contactName ?: matchedContact?.name
                                                    )
                                                )
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Chat customisation",
                                            icon = Icons.Outlined.Palette,
                                            iconTint = MaterialTheme.colorScheme.primary,
                                            onClick = {
                                                showMenu = false
                                                SettingsClickTracker.recordNormalized(0.85f, 0.12f)
                                                navigator.navigate(
                                                    SmsChatCustomizationScreenDestination(
                                                        initialAddress = address,
                                                        initialContactName = contactName ?: matchedContact?.name ?: ""
                                                    )
                                                )
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Settings",
                                            icon = Icons.Outlined.Settings,
                                            iconTint = Color(0xFF607D8B),
                                            onClick = {
                                                showMenu = false
                                                SettingsClickTracker.recordNormalized(0.85f, 0.12f)
                                                navigator.navigate(SmsSettingsScreenDestination())
                                            }
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Delete conversation",
                                            icon = Icons.Outlined.Delete,
                                            iconTint = MaterialTheme.colorScheme.error,
                                            isDestructive = true,
                                            onClick = {
                                                showMenu = false
                                                showDeleteConfirmDialog = true
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                // Pinned message banner on top above the chat
                AnimatedVisibility(
                    visible = pinnedMessages.isNotEmpty(),
                    enter = fadeIn(tween(340, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                        expandVertically(tween(360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                        slideInVertically(tween(360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) { -it / 2 },
                    exit = fadeOut(tween(260)) +
                        shrinkVertically(tween(280)) +
                        slideOutVertically(tween(260)) { -it / 2 }
                ) {
                    val pinnedMsg = pinnedMessages.lastOrNull()
                    if (pinnedMsg != null) {
                        val pinnedShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp)
                        Surface(
                            shape = pinnedShape,
                            color = topBarPillColor,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .softDropShadow(shape = pinnedShape, elevation = 4.dp, isDark = isDarkSurface)
                                .clickable {
                                    val reversedItems = chatListItems.asReversed()
                                    val targetIndex = reversedItems.indexOfFirst {
                                        it is ChatListItem.Message && it.message.id == pinnedMsg.id
                                    }
                                    if (targetIndex >= 0) {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(targetIndex)
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(
                                            if (pinnedMessages.size > 1) "Pinned message (${pinnedMessages.size})" else "Pinned message"
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    val pinnedBody = pinnedMsg.body.ifBlank { com.coolappstore.everdialer.by.svhp.controller.util.tr("MMS Message") }
                                    val pinnedEmojiFont = LocalCustomEmojiFontFamily.current
                                    val pinnedEmojiMap = LocalCustomEmojiImageMap.current
                                    val pinnedAnnotated = remember(pinnedBody, pinnedEmojiFont, pinnedEmojiMap) {
                                        buildAnnotatedString {
                                            CustomEmojiPackManager.appendTextWithCustomEmojis(this, pinnedBody, pinnedEmojiFont, pinnedEmojiMap)
                                        }
                                    }
                                    val pinnedInlineContent = remember(pinnedEmojiMap) {
                                        CustomEmojiPackManager.buildEmojiInlineContent(pinnedEmojiMap)
                                    }
                                    AnimatedContent(
                                        targetState = pinnedAnnotated,
                                        transitionSpec = {
                                            (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 3 }) togetherWith
                                                (fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 3 })
                                        },
                                        label = "pinnedMsgBodyAnim"
                                    ) { animPinned ->
                                        Text(
                                            text = animPinned,
                                            inlineContent = pinnedInlineContent,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                IconButton(
                                    onClick = {
                                        prefs.setSmsMessagePinned(pinnedMsg.id, false)
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Unpin message",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Floating bottom container (delayed sending countdown + floating input bar on transparent background)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { floatingBottomHeightPx = it.height }
                    .padding(bottom = emojiComposerBottomPad)
                    .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp)
                    .drawSendBurstOverlay(sendBurstController)
            ) {
                // Quik Delayed Sending Countdown Banner
                AnimatedVisibility(
                    visible = pendingCountdown > 0,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val countdownShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp)
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = countdownShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        tonalElevation = 2.dp,
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CircularProgressIndicator(
                                    progress = { (pendingCountdown.toFloat() / sendDelaySeconds.toFloat()).coerceIn(0f, 1f) },
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.5.dp
                                )
                                Text(
                                    "Sending in ${pendingCountdown}s...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            TextButton(onClick = { cancelPendingSend() }) {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("UNDO"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Pending MMS Attachments Preview Strip
                AnimatedVisibility(
                    visible = pendingAttachments.isNotEmpty(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    val attachCardShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp)
                    Surface(
                        color = bottomBarPillColor,
                        shape = attachCardShape,
                        tonalElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .softDropShadow(shape = attachCardShape, elevation = 4.dp, isDark = isDarkSurface)
                    ) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            itemsIndexed(pendingAttachments) { index, att ->
                                val itemShape = RoundedCornerShape(12.dp)
                                Box(
                                    modifier = Modifier
                                        .height(60.dp)
                                        .clip(itemShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                ) {
                                    if (att.mimeType.startsWith("image/")) {
                                        AsyncImage(
                                            model = att.uri,
                                            contentDescription = att.fileName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(60.dp)
                                                .clip(itemShape)
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .height(60.dp)
                                                .widthIn(min = 120.dp, max = 190.dp)
                                                .padding(start = 10.dp, end = 26.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = when {
                                                    att.mimeType.startsWith("video/") -> Icons.Outlined.Videocam
                                                    att.mimeType.startsWith("audio/") -> Icons.Outlined.AudioFile
                                                    else -> Icons.AutoMirrored.Outlined.InsertDriveFile
                                                },
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = att.fileName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (att.sizeBytes > 0) {
                                                    val sizeText = android.text.format.Formatter.formatShortFileSize(context, att.sizeBytes)
                                                    Text(
                                                        text = sizeText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Surface(
                                        onClick = { pendingAttachments.removeAt(index) },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(3.dp)
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove attachment",
                                                modifier = Modifier.size(13.dp),
                                                tint = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Pill-style real-time Voice Message Recorder above the text box
                AnimatedVisibility(
                    visible = isVoiceRecorderVisible,
                    enter = fadeIn(
                        animationSpec = tween(durationMillis = 480, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    ) + expandVertically(
                        animationSpec = tween(durationMillis = 480, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                        expandFrom = Alignment.Bottom
                    ) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = tween(durationMillis = 480, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    ),
                    exit = fadeOut(
                        animationSpec = tween(durationMillis = 420, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    ) + shrinkVertically(
                        animationSpec = tween(durationMillis = 420, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                        shrinkTowards = Alignment.Bottom
                    ) + scaleOut(
                        targetScale = 0.92f,
                        animationSpec = tween(durationMillis = 420, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .softDropShadow(shape = CircleShape, elevation = 6.dp, isDark = isDarkSurface)
                    ) {
                        VoiceRecorderPill(
                            durationMs = voiceDurationMs,
                            isPaused = isVoicePaused,
                            amplitudes = voiceAmplitudes,
                            onDelete = {
                                isVoiceRecorderVisible = false
                                isVoicePaused = false
                                releaseVoiceRecorder(deleteFile = true)
                            },
                            onTogglePause = {
                                val rec = voiceMediaRecorder
                                if (rec != null) {
                                    if (isVoicePaused) {
                                        runCatching { rec.resume() }
                                        isVoicePaused = false
                                    } else {
                                        runCatching { rec.pause() }
                                        isVoicePaused = true
                                    }
                                }
                            },
                            onSend = {
                                isVoiceRecorderVisible = false
                                isVoicePaused = false
                                releaseVoiceRecorder(deleteFile = false)
                                val recordedFile = voiceTempFile
                                voiceTempFile = null
                                if (recordedFile != null && recordedFile.exists() && recordedFile.length() > 0L) {
                                    val voiceAttachment = MmsAttachmentInput(
                                        uri = Uri.fromFile(recordedFile),
                                        mimeType = "audio/mp4",
                                        fileName = recordedFile.name,
                                        sizeBytes = recordedFile.length()
                                    )
                                    userJustSentMessage = true
                                    smsVM.sendMmsMessage(address, "", listOf(voiceAttachment), selectedSubId) { errorMsg ->
                                        runCatching { recordedFile.delete() }
                                        if (errorMsg != null) {
                                            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    coroutineScope.launch {
                                        delay(50)
                                        listState.animateScrollToItem(0)
                                    }
                                } else {
                                    recordedFile?.let { runCatching { it.delete() } }
                                }
                            }
                        )
                    }
                }

                // Floating Dual-SIM Picker Pill above the text box (only shown when device has exactly 2 SIMs)
                if (sortedSims.size == 2) {
                    val sim1Color = remember(settingsVer) { Color(prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR)) }
                    val sim2Color = remember(settingsVer) { Color(prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR)) }
                    FloatingDualSimPill(
                        sortedSims = sortedSims,
                        selectedSubId = selectedSubId,
                        sim1Color = sim1Color,
                        sim2Color = sim2Color,
                        pillColor = bottomBarPillColor,
                        isDarkSurface = isDarkSurface,
                        onSelectSim = { sim ->
                            userSelectedSimManually = true
                            selectedSubId = sim.subscriptionId
                            prefs.setInt("last_used_sms_sub_id", sim.subscriptionId)
                            if (address.isNotBlank()) {
                                prefs.setInt("last_used_sms_sub_id_$address", sim.subscriptionId)
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(bottom = 8.dp)
                    )
                }

                // Floating Input Bar Row
                val bottomBarControlHeight = 58.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Floating Additional Button (Voice or Emoji Picker) matching text box container height
                    if (showStt) {
                        val iconShape = remember(settingsVer) { prefs.getIconShape() }
                        val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
                        val iconSizeScale = remember(settingsVer) { prefs.getIconSizeScale() }
                        val voiceShapeKey = remember(iconShape) {
                            IconShapeRegistry.resolveShapeKey(iconShape, "sms_chat_voice")
                        }
                        val voiceDefaultShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (29f / 28f)).dp)
                        val voiceButtonShape = remember(voiceShapeKey, voiceDefaultShape) {
                            IconShapeRegistry.resolveShape(voiceShapeKey, voiceDefaultShape, 0.dp)
                        }
                        val shouldAnimateVoice = iconAnimate && IconShapeRegistry.isExpressive(voiceShapeKey)
                        val rotationAngleProvider = LocalPfpRotationAngle.current
                        val voiceIconSize = (24.dp * iconSizeScale).coerceIn(18.dp, 30.dp)

                        val (voiceBtnBg, voiceBtnFg) = com.coolappstore.everdialer.by.svhp.view.components.rememberSettingsBackButtonColors()
                        val effectiveBtnBg by animateColorAsState(
                            targetValue = if (replaceVoiceWithEmoji && showEmojiPicker) MaterialTheme.colorScheme.primaryContainer else voiceBtnBg,
                            animationSpec = tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                            label = "voiceBtnBg"
                        )
                        val effectiveBtnFg by animateColorAsState(
                            targetValue = if (replaceVoiceWithEmoji && showEmojiPicker) MaterialTheme.colorScheme.primary else voiceBtnFg,
                            animationSpec = tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                            label = "voiceBtnFg"
                        )
                        Box(
                            modifier = Modifier
                                .size(bottomBarControlHeight)
                                .softDropShadow(
                                    shape = voiceButtonShape,
                                    elevation = 6.dp,
                                    isDark = isDarkSurface,
                                    alphaMultiplier = 1.25f,
                                    rotationDegrees = if (shouldAnimateVoice) rotationAngleProvider else null
                                )
                        ) {
                            Surface(
                                shape = voiceButtonShape,
                                color = effectiveBtnBg,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .then(if (shouldAnimateVoice) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier),
                                tonalElevation = 2.dp,
                                shadowElevation = 0.dp
                            ) {
                                IconButton(
                                    onClick = {
                                        if (replaceVoiceWithEmoji) {
                                            val next = !showEmojiPicker
                                            isEmojiSearchFocused = false
                                            if (next) {
                                                showAttachPanel = false
                                                keyboardController?.hide()
                                            }
                                            showEmojiPicker = next
                                        } else {
                                            VoiceSearchHelper.launchVoiceSearch(context, sttLauncher)
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    val voiceIconVector = when {
                                        replaceVoiceWithEmoji && showEmojiPicker -> Icons.Outlined.Keyboard
                                        replaceVoiceWithEmoji -> Icons.Outlined.EmojiEmotions
                                        else -> Icons.Default.Mic
                                    }
                                    AnimatedContent(
                                        targetState = voiceIconVector,
                                        transitionSpec = {
                                            (fadeIn(tween(220)) + scaleIn(initialScale = 0.7f, animationSpec = tween(220))) togetherWith
                                                (fadeOut(tween(160)) + scaleOut(targetScale = 0.7f, animationSpec = tween(160)))
                                        },
                                        label = "voiceEmojiIconAnim"
                                    ) { iconVec ->
                                        Icon(
                                            imageVector = iconVec,
                                            contentDescription = if (replaceVoiceWithEmoji) "Emoji Picker" else "Speech to Text",
                                            tint = effectiveBtnFg,
                                            modifier = Modifier
                                                .size(voiceIconSize)
                                                .then(if (shouldAnimateVoice) Modifier.graphicsLayer { rotationZ = -rotationAngleProvider() } else Modifier)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floating Text Box Pill with outer 2D soft shadow matching Voice button height
                    val isMultiLine by remember { derivedStateOf { messageTfv.text.contains('\n') } }
                    val inputCornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                    val textPillShape = remember(isMultiLine, inputCornerRadius) {
                        val r = if (isMultiLine) inputCornerRadius * (24f / 28f) else inputCornerRadius * (29f / 28f)
                        RoundedCornerShape(r.dp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = bottomBarControlHeight)
                            .softDropShadow(shape = textPillShape, elevation = 6.dp, isDark = isDarkSurface)
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = bottomBarControlHeight)
                                .heightIn(max = 140.dp),
                            shape = textPillShape,
                            color = bottomBarPillColor,
                            tonalElevation = 2.dp,
                            shadowElevation = 0.dp
                        ) {
                            val showPlusButton by remember(showAttachButtonSetting) {
                                derivedStateOf { showAttachButtonSetting && messageTfv.text.isEmpty() }
                            }
                            val plusVisibleFraction by animateFloatAsState(
                                targetValue = if (showPlusButton) 1f else 0f,
                                animationSpec = tween(
                                    durationMillis = 520,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                ),
                                label = "plusVisibleFraction"
                            )
                            val textBoxStartPad by animateDpAsState(
                                targetValue = if (showPlusButton) 6.dp else 18.dp,
                                animationSpec = tween(
                                    durationMillis = 520,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                ),
                                label = "textBoxStartPad"
                            )
                            val plusRotation by animateFloatAsState(
                                targetValue = if (showAttachPanel) 45f else 0f,
                                animationSpec = tween(
                                    durationMillis = 360,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                ),
                                label = "plusRotation"
                            )
                            val plusBtnShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (22f / 28f)).dp)
                            val plusBgColor by animateColorAsState(
                                targetValue = if (showAttachPanel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                                label = "plusBgColor"
                            )
                            val plusIconTint = if (showAttachPanel) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = textBoxStartPad, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                            Box(
                                modifier = Modifier
                                    .width(48.dp * plusVisibleFraction)
                                    .height(44.dp)
                                    .clipToBounds(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (plusVisibleFraction > 0.01f) {
                                    Box(
                                        modifier = Modifier
                                            .requiredSize(44.dp)
                                            .graphicsLayer {
                                                alpha = plusVisibleFraction
                                                val s = 0.72f + 0.28f * plusVisibleFraction
                                                scaleX = s
                                                scaleY = s
                                                rotationZ = plusRotation
                                            }
                                            .clip(plusBtnShape)
                                            .background(plusBgColor)
                                            .clickable(enabled = showPlusButton) {
                                                val next = !showAttachPanel
                                                if (next) {
                                                    showEmojiPicker = false
                                                    isEmojiSearchFocused = false
                                                    keyboardController?.hide()
                                                }
                                                showAttachPanel = next
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Attach media or file",
                                            tint = plusIconTint,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                }
                            }
                            val composerVisualTransformation = remember(customEmojiFontFamily) {
                                CustomEmojiPackManager.emojiFontVisualTransformation(customEmojiFontFamily)
                            }
                            AnimatedTypingBasicTextField(
                                value = messageTfv,
                                onValueChange = {
                                    messageTfv = it
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 12.dp),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 17.sp,
                                    lineHeight = 23.sp
                                ),
                                visualTransformation = composerVisualTransformation,
                                interactionSource = composerInteractionSource,
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                maxLines = 5,
                                sendBurstController = sendBurstController,
                                decorationBox = { innerTextField ->
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (messageTfv.text.isEmpty()) {
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Text message"),
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontSize = 17.sp,
                                                    lineHeight = 23.sp
                                                ),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                            Spacer(Modifier.width(6.dp))

                            // Calendar icon with badge if scheduled messages exist for this chat
                            AnimatedVisibility(
                                visible = scheduledMessages.isNotEmpty(),
                                enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.75f, animationSpec = tween(260)) + expandHorizontally(tween(260)),
                                exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.75f, animationSpec = tween(200)) + shrinkHorizontally(tween(200))
                            ) {
                                IconButton(
                                    onClick = {
                                        navigator.navigate(
                                            ScheduledMessagesScreenDestination(
                                                threadId = effectiveThreadId,
                                                address = address,
                                                contactName = contactName ?: matchedContact?.name
                                            )
                                        )
                                    },
                                    modifier = Modifier
                                        .padding(end = 6.dp, bottom = 4.dp)
                                        .size(46.dp)
                                ) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ) {
                                                Text(
                                                    text = scheduledMessages.size.toString(),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.CalendarMonth,
                                            contentDescription = "Scheduled messages (${scheduledMessages.size})",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            // Send Button: circular curve matching the pill's circular side with uniform space
                            val canSend by remember { derivedStateOf { messageTfv.text.isNotBlank() || pendingAttachments.isNotEmpty() } }
                            val sendBtnShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (25f / 28f)).dp)
                            val sendBtnBg by animateColorAsState(
                                targetValue = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                animationSpec = tween(240, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                                label = "sendBtnBg"
                            )
                            val sendBtnIconTint by animateColorAsState(
                                targetValue = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                animationSpec = tween(240, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                                label = "sendBtnIconTint"
                            )
                            val sendReadyScale by animateFloatAsState(
                                targetValue = if (canSend) 1f else 0.94f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                label = "sendReadyScale"
                            )
                            Box {
                                Surface(
                                    shape = sendBtnShape,
                                    color = sendBtnBg,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .trackSendBurstTarget(sendBurstController)
                                        .graphicsLayer {
                                            val s = sendButtonScale.value * sendReadyScale
                                            scaleX = s
                                            scaleY = s
                                        }
                                        .clip(sendBtnShape)
                                        .combinedClickable(
                                            enabled = canSend,
                                            onClick = { initiateSend() },
                                            onLongClick = { showScheduleMenu = true }
                                        )
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send",
                                            tint = sendBtnIconTint,
                                            modifier = Modifier
                                                .size(26.dp)
                                                .graphicsLayer {
                                                    translationX = sendIconOffset.value * 0.7f
                                                    translationY = sendIconOffset.value * 0.7f
                                                    rotationZ = sendIconRotation.value
                                                }
                                        )
                                    }
                                }

                                RivoDropdownMenu(
                                    expanded = showScheduleMenu,
                                    onDismissRequest = { showScheduleMenu = false }
                                ) {
                                    RivoDropdownMenuItem(
                                        text = "Schedule with Time",
                                        icon = Icons.Default.AccessTime,
                                        iconTint = Color(0xFF00ACC1),
                                        onClick = {
                                            showScheduleMenu = false
                                            openClockPicker()
                                        }
                                    )
                                    RivoDropdownMenuItem(
                                        text = "Schedule with Date",
                                        icon = Icons.Default.CalendarToday,
                                        iconTint = Color(0xFF4CAF50),
                                        onClick = {
                                            showScheduleMenu = false
                                            openDatePicker()
                                        }
                                    )
                                }
                            }
                        }
                    }
                    }
                }

                // Smoothly animated Attachment Panel below the composer (mirrors Emoji Picker UI)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(animatedAttachHeight)
                        .clipToBounds()
                ) {
                    if (animatedAttachHeight > 0.dp) {
                        SmsAttachmentPanel(
                            heightOverride = 136.dp,
                            modifier = Modifier.padding(top = 8.dp),
                            onPickPictures = {
                                showAttachPanel = false
                                pickImageLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onPickVideos = {
                                showAttachPanel = false
                                pickVideoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            onPickAudio = {
                                showAttachPanel = false
                                pickAudioLauncher.launch("audio/*")
                            },
                            onPickFiles = {
                                showAttachPanel = false
                                pickFileLauncher.launch(arrayOf("*/*"))
                            },
                            onStartVoiceMessage = {
                                requestAndStartVoiceRecording()
                            },
                            onScheduleMessage = {
                                showAttachPanel = false
                                navigator.navigate(
                                    ScheduledMessagesScreenDestination(
                                        threadId = effectiveThreadId,
                                        address = address,
                                        contactName = contactName ?: matchedContact?.name
                                    )
                                )
                            }
                        )
                    }
                }

                // Smoothly animated Emoji Picker UI below the composer (clips while collapsing/expanding without relayout glitches)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(animatedEmojiHeight)
                        .clipToBounds()
                ) {
                    if (animatedEmojiHeight > 0.dp) {
                        SmsEmojiPicker(
                            prefs = prefs,
                            settingsVer = settingsVer,
                            isCompactHeight = isEmojiSearchFocused,
                            heightOverride = if (isEmojiSearchFocused) 240.dp else 350.dp,
                            modifier = Modifier.padding(top = 8.dp),
                            onSearchFocusChanged = { focused ->
                                isEmojiSearchFocused = focused
                            },
                            onEmojiSelected = { emoji ->
                                val updated = insertTextAtCursor(messageTfv, emoji)
                                messageTfv = updated
                                prefs.saveSmsDraft(effectiveThreadId, address, updated.text)
                            },
                            onBackspace = {
                                val updated = deleteGraphemeAtCursor(messageTfv)
                                if (updated != messageTfv) {
                                    messageTfv = updated
                                    prefs.saveSmsDraft(effectiveThreadId, address, updated.text)
                                }
                            }
                        )
                    }
                }
            }

            // 4. Reaction Emoji Selector Window (same SmsEmojiPicker UI as chat emoji selector)
            val reactionScrimAlpha by animateFloatAsState(
                targetValue = if (reactionPickerMessageId != null) 0.42f else 0f,
                animationSpec = tween(durationMillis = 360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
                label = "reactionScrimAlpha"
            )
            if (reactionScrimAlpha > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = reactionScrimAlpha))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            reactionPickerSearchFocused = false
                            reactionPickerMessageId = null
                        }
                )
            }
            AnimatedVisibility(
                visible = reactionPickerMessageId != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                enter = fadeIn(tween(340, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                    slideInVertically(tween(380, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) { it / 2 },
                exit = fadeOut(tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                    slideOutVertically(tween(280, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) { it / 2 }
            ) {
                val targetMsgId = reactionPickerMessageId
                SmsEmojiPicker(
                    prefs = prefs,
                    settingsVer = settingsVer,
                    isCompactHeight = reactionPickerSearchFocused,
                    heightOverride = if (reactionPickerSearchFocused) 240.dp else 350.dp,
                    showBackspace = false,
                    onSearchFocusChanged = { focused ->
                        reactionPickerSearchFocused = focused
                    },
                    onEmojiSelected = { emoji ->
                        if (targetMsgId != null) {
                            val targetMsg = displayMessages.firstOrNull { it.id == targetMsgId }
                                ?: messages.firstOrNull { it.id == targetMsgId }
                            if (targetMsg != null) {
                                handleReactionChange(targetMsg, emoji)
                            } else {
                                prefs.setSmsMessageReaction(targetMsgId, emoji)
                            }
                        }
                        reactionPickerSearchFocused = false
                        reactionPickerMessageId = null
                    },
                    onBackspace = {}
                )
            }
        }
    }

    // Delete conversation confirmation dialog
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete conversation?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("All messages in this conversation will be permanently deleted.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        if (!DefaultSmsManager.isDefaultSms(context)) {
                            showDefaultSmsRequiredDialog = true
                        } else {
                            smsVM.deleteThread(effectiveThreadId) {
                                closeWithAnimation()
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Select message text dialog
    messageToSelect?.let { msg ->
        AlertDialog(
            onDismissRequest = { messageToSelect = null },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Select text")) },
            text = {
                SelectionContainer {
                    Text(
                        text = msg.body,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = chatFontSize.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("SMS Message", msg.body))
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Copied all"), Toast.LENGTH_SHORT).show()
                        messageToSelect = null
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Copy all"))
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToSelect = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done"))
                }
            }
        )
    }

    // Delete multiple messages confirmation dialog
    if (showDeleteMultipleMessagesDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteMultipleMessagesDialog = false },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete ${selectedMessageIds.size} messages?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("The selected messages will be permanently deleted.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toDelete = selectedMessageIds.map { msgId ->
                            val msg = messages.firstOrNull { it.id == msgId }
                            msgId to (msg?.isMms ?: false)
                        }
                        selectedMessageIds.clear()
                        showDeleteMultipleMessagesDialog = false
                        if (!DefaultSmsManager.isDefaultSms(context)) {
                            showDefaultSmsRequiredDialog = true
                        } else {
                            loadThreadRequested = true
                            hasSyncedLiveThread = true
                            val keys = toDelete.map { (id, isMms) -> messageDeleteKey(id, isMms) }
                            keys.forEach { if (it !in deletingMessageKeys) deletingMessageKeys.add(it) }
                            coroutineScope.launch {
                                delay(280L)
                                smsVM.deleteMultipleMessages(toDelete, effectiveThreadId) { success ->
                                    deletingMessageKeys.removeAll(keys)
                                    if (!success) {
                                        Toast.makeText(
                                            context,
                                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to delete message"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteMultipleMessagesDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Delete single message confirmation dialog
    messageToDelete?.let { msg ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete message?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("This message will be deleted permanently.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val mId = msg.id
                        val isMms = msg.isMms
                        messageToDelete = null
                        if (!DefaultSmsManager.isDefaultSms(context)) {
                            showDefaultSmsRequiredDialog = true
                        } else {
                            loadThreadRequested = true
                            hasSyncedLiveThread = true
                            val key = messageDeleteKey(mId, isMms)
                            if (key !in deletingMessageKeys) deletingMessageKeys.add(key)
                            val deleteTid = msg.threadId.takeIf { it > 0 } ?: effectiveThreadId
                            coroutineScope.launch {
                                delay(280L)
                                smsVM.deleteMessage(mId, deleteTid, isMms) { success ->
                                    deletingMessageKeys.remove(key)
                                    if (!success) {
                                        Toast.makeText(
                                            context,
                                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to delete message"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Default SMS App Required Dialog
    if (showDefaultSmsRequiredDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultSmsRequiredDialog = false },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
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

    // Modern Material You DatePicker Dialog
    if (showModernDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showModernDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedUtcMillis = datePickerState.selectedDateMillis
                        if (selectedUtcMillis != null) {
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = selectedUtcMillis
                            }
                            val localCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            scheduledDateMillis = localCal.timeInMillis
                            showModernDatePicker = false
                            showModernTimePicker = true
                        } else {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Please select a date"), Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Next"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showModernDatePicker = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = true
            )
        }
    }

    // Modern Material You TimePicker Dialog
    if (showModernTimePicker) {
        AlertDialog(
            onDismissRequest = {
                showModernTimePicker = false
                scheduledDateMillis = null
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targetCal = Calendar.getInstance().apply {
                            if (scheduledDateMillis != null) {
                                timeInMillis = scheduledDateMillis!!
                            }
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        if (scheduledDateMillis == null && targetCal.timeInMillis <= System.currentTimeMillis()) {
                            targetCal.add(Calendar.DAY_OF_YEAR, 1)
                        }
                        if (targetCal.timeInMillis > System.currentTimeMillis()) {
                            scheduleMessageAt(targetCal.timeInMillis)
                            showModernTimePicker = false
                            scheduledDateMillis = null
                        } else {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Cannot schedule in the past"), Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Schedule"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showModernTimePicker = false
                        scheduledDateMillis = null
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            },
            title = {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (scheduledDateMillis != null) "Select Time" else "Schedule Message"),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors()
                    )
                }
            },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
    }
    }
}

private sealed interface ChatListItem {
    data class DateHeader(val dayKey: Long, val title: String) : ChatListItem
    data class Message(val message: SmsMessage) : ChatListItem
}

private fun buildChatListItems(messages: List<SmsMessage>): List<ChatListItem> {
    if (messages.isEmpty()) return emptyList()
    val items = ArrayList<ChatListItem>(messages.size + 16)
    val cal = Calendar.getInstance()
    val todayYear = cal.get(Calendar.YEAR)
    val todayDay = cal.get(Calendar.DAY_OF_YEAR)
    var headerFormatter: SimpleDateFormat? = null
    var currentDayKey = -1L

    for (message in messages) {
        var time = message.date
        if (time in 1..999999999999L) {
            time *= 1000L
        }
        cal.timeInMillis = time
        val msgYear = cal.get(Calendar.YEAR)
        val msgDay = cal.get(Calendar.DAY_OF_YEAR)
        val dayKey = (msgYear.toLong() shl 10) or msgDay.toLong()
        if (dayKey != currentDayKey) {
            currentDayKey = dayKey
            val title = when {
                todayYear == msgYear && todayDay == msgDay -> "Today"
                todayYear == msgYear && todayDay - msgDay == 1 -> "Yesterday"
                todayYear - msgYear == 1 && todayDay == 1 && msgDay >= 365 -> "Yesterday"
                else -> {
                    val fmt = headerFormatter ?: SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).also {
                        headerFormatter = it
                    }
                    fmt.format(Date(time))
                }
            }
            items.add(ChatListItem.DateHeader(dayKey, title))
        }
        items.add(ChatListItem.Message(message))
    }
    return items
}

@Composable
internal fun ChatDateHeader(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (12f / 28f)).dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
            tonalElevation = 1.dp
        ) {
            Text(
                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(text),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

internal fun buildClickableMessageText(
    text: String,
    linkColor: Color,
    customFontFamily: FontFamily? = null,
    customImageMap: Map<String, java.io.File> = emptyMap()
): AnnotatedString {
    val urlPattern = android.util.Patterns.WEB_URL
    return buildAnnotatedString {
        var lastIdx = 0
        val matcher = urlPattern.matcher(text)
        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()
            CustomEmojiPackManager.appendTextWithCustomEmojis(this, text.substring(lastIdx, start), customFontFamily, customImageMap)
            val rawUrl = matcher.group() ?: ""
            val fullUrl = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) rawUrl else "https://$rawUrl"
            val link = LinkAnnotation.Url(
                url = fullUrl,
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = linkColor,
                        textDecoration = TextDecoration.Underline
                    )
                )
            )
            withLink(link) {
                append(rawUrl)
            }
            lastIdx = end
        }
        CustomEmojiPackManager.appendTextWithCustomEmojis(this, text.substring(lastIdx), customFontFamily, customImageMap)
    }
}

/**
 * Draws a soft 2D Canvas shadow behind [shape] using BlurMaskFilter instead of HWUI's 3D
 * RenderNode shadowElevation, preventing the one-time shadow glitch when the enter transition
 * tears down its compositing layer.
 */
@Composable
internal fun Modifier.softDropShadow(
    shape: Shape,
    elevation: Dp = 6.dp,
    isDark: Boolean = false,
    alphaMultiplier: Float = 1f,
    rotationDegrees: (() -> Float)? = null
): Modifier {
    val ambientPaint = remember { Paint() }
    val spotPaint = remember { Paint() }
    val clearPaint = remember { Paint().apply { blendMode = BlendMode.Clear } }
    val shadowLayer = rememberGraphicsLayer()
    return this.drawWithContent {
        val elevPx = elevation.toPx()
        val contentWidth = size.width
        val contentHeight = size.height
        if (elevPx <= 0f || contentWidth <= 0f || contentHeight <= 0f) {
            drawContent()
            return@drawWithContent
        }
        val outline = shape.createOutline(size, layoutDirection, this)
        val ambientBlur = (elevPx * 1.4f).coerceAtLeast(1f)
        val spotBlur = (elevPx * 0.9f).coerceAtLeast(1f)
        val spotOffsetY = elevPx * 0.45f
        val pad = ceil((ambientBlur * 2f).coerceAtLeast(spotBlur * 2f + spotOffsetY))

        val layerWidth = ceil(contentWidth + pad * 2f).toInt()
        val layerHeight = ceil(contentHeight + pad * 2f).toInt()

        ambientPaint.color = Color.Black.copy(
            alpha = ((if (isDark) 0.36f else 0.16f) * alphaMultiplier).coerceAtMost(0.75f)
        )
        ambientPaint.asFrameworkPaint().maskFilter = BlurMaskFilter(ambientBlur, BlurMaskFilter.Blur.NORMAL)

        spotPaint.color = Color.Black.copy(
            alpha = ((if (isDark) 0.52f else 0.26f) * alphaMultiplier).coerceAtMost(0.88f)
        )
        spotPaint.asFrameworkPaint().maskFilter = BlurMaskFilter(spotBlur, BlurMaskFilter.Blur.NORMAL)

        val deg = rotationDegrees?.invoke() ?: 0f
        shadowLayer.compositingStrategy = CompositingStrategy.Offscreen
        shadowLayer.record(IntSize(layerWidth, layerHeight)) {
            val canvas = drawContext.canvas
            val cx = contentWidth / 2f
            val cy = contentHeight / 2f
            fun drawWithOptionalRotation(action: () -> Unit) {
                if (deg != 0f) {
                    canvas.save()
                    canvas.translate(cx, cy)
                    canvas.rotate(deg)
                    canvas.translate(-cx, -cy)
                    action()
                    canvas.restore()
                } else {
                    action()
                }
            }

            translate(pad, pad) {
                drawWithOptionalRotation {
                    canvas.drawOutline(outline, ambientPaint)
                }
                translate(top = spotOffsetY) {
                    drawWithOptionalRotation {
                        canvas.drawOutline(outline, spotPaint)
                    }
                }
                drawWithOptionalRotation {
                    canvas.drawOutline(outline, clearPaint)
                }
            }
        }

        translate(-pad, -pad) {
            drawLayer(shadowLayer)
        }
        drawContent()
    }
}

internal class WindowsPhoneBubbleShape(
    private val isOutgoing: Boolean,
    private val cornerRadius: Dp = 14.dp,
    private val tailHeight: Dp = 14.dp,
    private val tailWidth: Dp = 20.dp
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val th = with(density) { tailHeight.toPx() }.coerceAtMost(h * 0.42f).coerceAtLeast(0f)

        val path = Path().apply {
            if (isOutgoing) {
                // Outgoing bubble: 3 rounded corners + big right-angle triangle at the outermost bottom-right corner
                val bodyBottom = (h - th).coerceAtLeast(0f)
                val r = with(density) { cornerRadius.toPx() }
                    .coerceAtMost(w / 2f)
                    .coerceAtMost(bodyBottom / 2f)
                    .coerceAtLeast(0f)
                val tw = with(density) { tailWidth.toPx() }
                    .coerceAtMost((w - r).coerceAtLeast(0f) * 0.70f)
                    .coerceAtLeast(0f)

                moveTo(r, 0f)
                lineTo(w - r, 0f)
                if (r > 0f) {
                    arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
                } else {
                    lineTo(w, 0f)
                }
                if (tw > 1f && th > 1f) {
                    lineTo(w, h)
                    lineTo(w - tw, bodyBottom)
                } else {
                    lineTo(w, bodyBottom)
                }
                lineTo(r, bodyBottom)
                if (r > 0f) {
                    arcTo(Rect(0f, bodyBottom - 2 * r, 2 * r, bodyBottom), 90f, 90f, false)
                } else {
                    lineTo(0f, bodyBottom)
                }
                lineTo(0f, r)
                if (r > 0f) {
                    arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
                } else {
                    lineTo(0f, 0f)
                }
                close()
            } else {
                // Incoming bubble: 3 rounded corners + big right-angle triangle at the outermost top-left corner
                val bodyTop = th
                val bodyHeight = (h - bodyTop).coerceAtLeast(0f)
                val r = with(density) { cornerRadius.toPx() }
                    .coerceAtMost(w / 2f)
                    .coerceAtMost(bodyHeight / 2f)
                    .coerceAtLeast(0f)
                val tw = with(density) { tailWidth.toPx() }
                    .coerceAtMost((w - r).coerceAtLeast(0f) * 0.70f)
                    .coerceAtLeast(0f)

                if (tw > 1f && th > 1f) {
                    moveTo(0f, 0f)
                    lineTo(tw, bodyTop)
                } else {
                    moveTo(0f, bodyTop)
                }
                lineTo(w - r, bodyTop)
                if (r > 0f) {
                    arcTo(Rect(w - 2 * r, bodyTop, w, bodyTop + 2 * r), -90f, 90f, false)
                } else {
                    lineTo(w, bodyTop)
                }
                lineTo(w, h - r)
                if (r > 0f) {
                    arcTo(Rect(w - 2 * r, h - 2 * r, w, h), 0f, 90f, false)
                } else {
                    lineTo(w, h)
                }
                lineTo(r, h)
                if (r > 0f) {
                    arcTo(Rect(0f, h - 2 * r, 2 * r, h), 90f, 90f, false)
                } else {
                    lineTo(0f, h)
                }
                lineTo(0f, if (tw > 1f && th > 1f) 0f else bodyTop)
                close()
            }
        }
        return Outline.Generic(path)
    }
}

internal class ModernSpeechBubbleShape(
    private val isOutgoing: Boolean,
    private val cornerRadius: Dp = 18.dp,
    private val tailWidth: Dp = 7.dp,
    private val tailDrop: Dp = 2.dp,
    private val showTail: Boolean = true
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val tw = with(density) { tailWidth.toPx() }.coerceAtMost(w * 0.18f).coerceAtLeast(0f)
        val th = if (showTail) with(density) { tailDrop.toPx() }.coerceAtMost(h * 0.12f).coerceAtLeast(0f) else 0f
        val bb = (h - th).coerceAtLeast(0f)
        val bw = (w - tw).coerceAtLeast(0f)
        val r = with(density) { cornerRadius.toPx() }
            .coerceAtMost(bw / 2f)
            .coerceAtMost(bb / 2f)
            .coerceAtLeast(0f)

        val path = Path().apply {
            if (isOutgoing) {
                moveTo(r, 0f)
                lineTo(bw - r, 0f)
                if (r > 0f) {
                    arcTo(Rect(bw - 2 * r, 0f, bw, 2 * r), -90f, 90f, false)
                } else {
                    lineTo(bw, 0f)
                }
                if (showTail && tw > 1f) {
                    val tailStartY = (bb - r * 0.55f).coerceAtLeast(r)
                    lineTo(bw, tailStartY)
                    cubicTo(
                        bw, bb - th * 0.1f,
                        bw + tw * 0.45f, bb + th * 0.65f,
                        w, h
                    )
                    val bottomJoinX = (bw - r * 0.65f).coerceAtLeast(r)
                    cubicTo(
                        bw + tw * 0.25f, h,
                        bw - r * 0.15f, bb + th * 0.35f,
                        bottomJoinX, bb
                    )
                } else {
                    lineTo(bw, bb - r)
                    if (r > 0f) {
                        arcTo(Rect(bw - 2 * r, bb - 2 * r, bw, bb), 0f, 90f, false)
                    } else {
                        lineTo(bw, bb)
                    }
                }
                lineTo(r, bb)
                if (r > 0f) {
                    arcTo(Rect(0f, bb - 2 * r, 2 * r, bb), 90f, 90f, false)
                } else {
                    lineTo(0f, bb)
                }
                lineTo(0f, r)
                if (r > 0f) {
                    arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
                } else {
                    lineTo(0f, 0f)
                }
                close()
            } else {
                val bxStart = tw
                moveTo(bxStart + r, 0f)
                lineTo(w - r, 0f)
                if (r > 0f) {
                    arcTo(Rect(w - 2 * r, 0f, w, 2 * r), -90f, 90f, false)
                } else {
                    lineTo(w, 0f)
                }
                lineTo(w, bb - r)
                if (r > 0f) {
                    arcTo(Rect(w - 2 * r, bb - 2 * r, w, bb), 0f, 90f, false)
                } else {
                    lineTo(w, bb)
                }
                if (showTail && tw > 1f) {
                    val bottomJoinX = (bxStart + r * 0.65f).coerceAtMost(w - r)
                    val tailStartY = (bb - r * 0.55f).coerceAtLeast(r)
                    lineTo(bottomJoinX, bb)
                    cubicTo(
                        bxStart + r * 0.15f, bb + th * 0.35f,
                        bxStart - tw * 0.25f, h,
                        0f, h
                    )
                    cubicTo(
                        bxStart - tw * 0.45f, bb + th * 0.65f,
                        bxStart, bb - th * 0.1f,
                        bxStart, tailStartY
                    )
                } else {
                    lineTo(bxStart + r, bb)
                    if (r > 0f) {
                        arcTo(Rect(bxStart, bb - 2 * r, bxStart + 2 * r, bb), 90f, 90f, false)
                    } else {
                        lineTo(bxStart, bb)
                    }
                }
                lineTo(bxStart, r)
                if (r > 0f) {
                    arcTo(Rect(bxStart, 0f, bxStart + 2 * r, 2 * r), 180f, 90f, false)
                } else {
                    lineTo(bxStart, 0f)
                }
                close()
            }
        }
        return Outline.Generic(path)
    }
}
