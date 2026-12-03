package com.modiprincekr.thedialer.view.screen

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.telephony.PhoneNumberUtils
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocationOn
import coil.ImageLoader
import coil.request.ImageRequest
import com.modiprincekr.thedialer.controller.util.rememberGifImageLoader
import com.modiprincekr.thedialer.controller.FloatingSmsService
import com.modiprincekr.thedialer.controller.util.BlockedNumbersManager
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.TextUnit
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.modiprincekr.thedialer.controller.ContactsViewModel
import com.modiprincekr.thedialer.controller.SmsViewModel
import com.modiprincekr.thedialer.controller.sms.SmsEventBus
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.controller.util.VoiceSearchHelper
import com.modiprincekr.thedialer.controller.util.makeCall
import com.modiprincekr.thedialer.controller.util.getPhoneAccountForSimSlot
import com.modiprincekr.thedialer.view.components.SimSlotBadge
import com.modiprincekr.thedialer.view.components.performAppHaptic
import android.telecom.TelecomManager
import com.modiprincekr.thedialer.controller.util.rememberVoiceSearchLauncher
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import com.modiprincekr.thedialer.controller.util.ScheduledSmsManager
import com.modiprincekr.thedialer.controller.util.SmsBinRepository
import com.modiprincekr.thedialer.modal.data.ScheduledSmsEntry
import com.modiprincekr.thedialer.modal.data.SmsMessage
import com.modiprincekr.thedialer.modal.data.SmsConversation
import kotlinx.coroutines.flow.distinctUntilChanged
import java.io.File
import com.modiprincekr.thedialer.view.components.AnimatedTypingBasicTextField
import com.modiprincekr.thedialer.view.components.ExpressiveAvatar
import com.modiprincekr.thedialer.view.components.RivoAvatar
import com.modiprincekr.thedialer.view.components.RivoDropdownMenu
import com.modiprincekr.thedialer.view.components.RivoDropdownMenuItem
import com.modiprincekr.thedialer.view.components.drawSendBurstOverlay
import com.modiprincekr.thedialer.view.components.rememberSendButtonBurstController
import com.modiprincekr.thedialer.view.components.trackSendBurstTarget
import com.modiprincekr.thedialer.view.theme.SettingsClickTracker
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import com.modiprincekr.thedialer.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatCustomizationScreenDestination
import com.modiprincekr.thedialer.controller.util.BlurElementConfig
import com.modiprincekr.thedialer.controller.util.LiquidGlassElementConfig
import com.modiprincekr.thedialer.controller.util.SmsChatCustomizationManager
import com.modiprincekr.thedialer.liquidglass.backdrops.LayerBackdrop
import com.modiprincekr.thedialer.liquidglass.backdrops.layerBackdrop
import com.modiprincekr.thedialer.liquidglass.backdrops.rememberLayerBackdrop
import com.modiprincekr.thedialer.liquidglass.drawBackdrop
import com.modiprincekr.thedialer.liquidglass.effects.blur
import com.modiprincekr.thedialer.liquidglass.effects.colorControls
import com.modiprincekr.thedialer.liquidglass.effects.lens
import com.modiprincekr.thedialer.liquidglass.highlight.Highlight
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

typealias ScheduledSmsRepository = ScheduledSmsManager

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

    DisposableEffect(threadId, address) {
        smsVM.prepareThread(threadId, address)
        onDispose {
            smsVM.clearActiveThread()
        }
    }

    var effectiveThreadId by remember(threadId) { mutableStateOf(threadId) }
    val messages by smsVM.currentThreadMessages.collectAsState()
    val listState = rememberLazyListState()

    val chatListItems = remember(messages) {
        val items = mutableListOf<ChatListItem>()
        var currentDayKey = -1L
        for (message in messages) {
            val dayKey = getDayKey(message.date)
            if (dayKey != currentDayKey) {
                currentDayKey = dayKey
                items.add(ChatListItem.DateHeader(dayKey, formatChatDateHeader(message.date)))
            }
            items.add(ChatListItem.Message(message))
        }
        items
    }

    val latestMessageId = remember(messages) { messages.lastOrNull()?.id }
    var isInitialLoad by remember { mutableStateOf(true) }
    var previousLatestMessageId by remember { mutableStateOf<Long?>(null) }
    var userJustSentMessage by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(400)
        isInitialLoad = false
    }

    LaunchedEffect(latestMessageId, chatListItems.size) {
        if (latestMessageId != null) {
            if (isInitialLoad && previousLatestMessageId == null) {
                previousLatestMessageId = latestMessageId
                listState.scrollToItem(0)
            } else if (latestMessageId != previousLatestMessageId) {
                val wasUserSend = userJustSentMessage
                previousLatestMessageId = latestMessageId
                userJustSentMessage = false
                if (wasUserSend || listState.firstVisibleItemIndex <= 3) {
                    delay(60)
                    listState.animateScrollToItem(0)
                }
            }
        }
    }

    val settingsVer by prefs.settingsChanged.collectAsState()
    val chatFontSize = remember(settingsVer, address) {
        SmsChatCustomizationManager.getTextSize(prefs, address)
    }
    val customWallpaperUri = remember(settingsVer, address) {
        SmsChatCustomizationManager.getWallpaperUri(prefs, address)
    }
    val customBgColorInt = remember(settingsVer, address) {
        SmsChatCustomizationManager.getBackgroundColor(prefs, address)
    }
    val customOutgoingColorInt = remember(settingsVer, address) {
        SmsChatCustomizationManager.getOutgoingBubbleColor(prefs, address)
    }
    val customIncomingColorInt = remember(settingsVer, address) {
        SmsChatCustomizationManager.getIncomingBubbleColor(prefs, address)
    }
    val customPfpShape = remember(settingsVer, address) {
        SmsChatCustomizationManager.getPfpShape(prefs, address)
    }
    val chatLgMaster = remember(settingsVer, address) { SmsChatCustomizationManager.isLiquidGlassMasterEnabled(prefs, address) }
    val chatBlurMaster = remember(settingsVer, address) { SmsChatCustomizationManager.isBlurEffectsMasterEnabled(prefs, address) }

    val topBarLg = remember(settingsVer, address) {
        SmsChatCustomizationManager.getElementLgConfig(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR)
    }
    val topBarBlur = remember(settingsVer, address) {
        SmsChatCustomizationManager.getElementBlurConfig(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR)
    }
    val useLgTopBar = remember(settingsVer, address) {
        chatLgMaster && SmsChatCustomizationManager.isElementLgEnabled(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR)
    }
    val useBlurTopBar = remember(settingsVer, address) {
        !useLgTopBar && chatBlurMaster && SmsChatCustomizationManager.isElementBlurEnabled(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_TOP_BAR)
    }

    val bottomBarLg = remember(settingsVer, address) {
        SmsChatCustomizationManager.getElementLgConfig(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR)
    }
    val bottomBarBlur = remember(settingsVer, address) {
        SmsChatCustomizationManager.getElementBlurConfig(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR)
    }
    val useLgBottomBar = remember(settingsVer, address) {
        chatLgMaster && SmsChatCustomizationManager.isElementLgEnabled(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR)
    }
    val useBlurBottomBar = remember(settingsVer, address) {
        !useLgBottomBar && chatBlurMaster && SmsChatCustomizationManager.isElementBlurEnabled(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_BOTTOM_BAR)
    }
    val useBubblesGlass = remember(settingsVer, address) {
        (chatLgMaster && SmsChatCustomizationManager.isElementLgEnabled(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES)) ||
            (chatBlurMaster && SmsChatCustomizationManager.isElementBlurEnabled(prefs, address, SmsChatCustomizationManager.ELEMENT_CHAT_BUBBLES))
    }
    val chatBackdrop = rememberLayerBackdrop()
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
    val autoColor = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_AUTO_COLOR_AVATARS, true)
    }
    val showSimsInChat = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_SIMS_IN_CHAT, false)
    }

    val sendButtonScale = remember { Animatable(1f) }
    val sendIconOffset = remember { Animatable(0f) }
    val sendIconRotation = remember { Animatable(0f) }
    val sendBurstController = rememberSendButtonBurstController()

    var messageText by remember(initialText) { mutableStateOf(initialText ?: "") }
    var showMenu by remember { mutableStateOf(false) }
    var isPinned by remember(settingsVer, effectiveThreadId) {
        mutableStateOf(prefs.isSmsThreadPinned(effectiveThreadId))
    }
    var isMuted by remember(settingsVer, address) {
        mutableStateOf(prefs.isSmsMuted(address))
    }
    var isBlocked by remember(settingsVer, address) {
        mutableStateOf(BlockedNumbersManager.isBlocked(context, prefs, address))
    }
    var messageToDelete by remember { mutableStateOf<SmsMessage?>(null) }
    var messageToSelect by remember { mutableStateOf<SmsMessage?>(null) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteMultipleMessagesDialog by remember { mutableStateOf(false) }

    // Multi-select state
    val selectedMessageIds = remember { mutableStateListOf<Long>() }
    val isSelectionMode = selectedMessageIds.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedMessageIds.clear()
    }

    // Quik Delayed Sending Countdown state
    var pendingSendJob by remember { mutableStateOf<Job?>(null) }
    var pendingCountdown by remember { mutableIntStateOf(0) }
    var pendingMessagePayload by remember { mutableStateOf<String?>(null) }

    // Speech to text launcher
    val sttLauncher = rememberVoiceSearchLauncher { spokenText ->
        messageText = if (messageText.isBlank()) spokenText else "$messageText $spokenText"
    }

    var attachedUri by remember { mutableStateOf<Uri?>(null) }
    var attachedMimeType by remember { mutableStateOf<String?>(null) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    val gifImageLoader = rememberGifImageLoader()

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            attachedUri = it
            attachedMimeType = context.contentResolver.getType(it) ?: "image/jpeg"
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        bitmap?.let {
            try {
                val f = File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
                f.outputStream().use { out -> it.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out) }
                attachedUri = Uri.fromFile(f)
                attachedMimeType = "image/jpeg"
            } catch (_: Exception) {}
        }
    }
    val fileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            val size = try {
                context.contentResolver.openFileDescriptor(it, "r")?.use { fd -> fd.statSize } ?: 0L
            } catch (_: Exception) { 0L }
            if (size > 2 * 1024 * 1024) {
                Toast.makeText(context, "Attachment exceeds 2 MB limit", Toast.LENGTH_SHORT).show()
            } else {
                attachedUri = it
                attachedMimeType = context.contentResolver.getType(it) ?: "*/*"
            }
        }
    }

    // Location sharing helpers
    fun fetchAndAttachLocation() {
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? android.location.LocationManager
                val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

                if (!hasFine && !hasCoarse) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Location permission required to share location", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val gpsLoc = try { lm?.getLastKnownLocation(android.location.LocationManager.GPS_PROVIDER) } catch (_: Throwable) { null }
                val netLoc = try { lm?.getLastKnownLocation(android.location.LocationManager.NETWORK_PROVIDER) } catch (_: Throwable) { null }
                val passLoc = try { lm?.getLastKnownLocation(android.location.LocationManager.PASSIVE_PROVIDER) } catch (_: Throwable) { null }

                val loc = listOfNotNull(gpsLoc, netLoc, passLoc).maxByOrNull { it.time }

                if (loc == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Could not acquire current location. Please turn on GPS.", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                val lat = loc.latitude
                val lng = loc.longitude

                var addressName = ""
                try {
                    val geocoder = android.location.Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val parts = listOfNotNull(
                            addr.featureName,
                            addr.thoroughfare,
                            addr.subLocality,
                            addr.locality,
                            addr.adminArea
                        ).distinct()
                        addressName = parts.joinToString(", ")
                    }
                } catch (_: Throwable) {}

                val locationText = if (addressName.isNotBlank()) {
                    "📍 $addressName\nhttps://maps.google.com/?q=$lat,$lng"
                } else {
                    "📍 Location: $lat, $lng\nhttps://maps.google.com/?q=$lat,$lng"
                }

                withContext(Dispatchers.Main) {
                    messageText = if (messageText.isBlank()) locationText else "$messageText\n$locationText"
                    performAppHaptic(context, "light")
                }
            } catch (e: Throwable) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Location failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchAndAttachLocation()
        } else {
            Toast.makeText(context, "Location permission was denied", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareLocation() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchAndAttachLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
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

    var userSelectedSimManually by remember { mutableStateOf(false) }

    val initialSubId = remember(sortedSims) {
        if (sortedSims.isEmpty()) null
        else {
            val perAddressSubId = if (address.isNotBlank()) prefs.getInt("last_used_sms_sub_id_$address", -1) else -1
            if (perAddressSubId != -1 && sortedSims.any { it.subscriptionId == perAddressSubId }) {
                perAddressSubId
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

    var selectedSubId by remember(sortedSims) {
        mutableStateOf(initialSubId)
    }

    LaunchedEffect(messages) {
        val hasStoredPref = address.isNotBlank() && prefs.getInt("last_used_sms_sub_id_$address", -1) != -1
        if (!userSelectedSimManually && !hasStoredPref && messages.isNotEmpty() && sortedSims.size == 2) {
            val lastUsedInChat = messages.lastOrNull { m ->
                m.subId != null && sortedSims.any { it.subscriptionId == m.subId }
            }?.subId
            if (lastUsedInChat != null) {
                selectedSubId = lastUsedInChat
            }
        }
    }

    LaunchedEffect(effectiveThreadId, address) {
        while (isActive) {
            if (effectiveThreadId <= 0 && address.isNotBlank()) {
                val resolved = smsVM.getOrCreateThreadId(address)
                if (resolved > 0) {
                    effectiveThreadId = resolved
                }
            }
            if (effectiveThreadId > 0) {
                smsVM.loadThreadMessages(effectiveThreadId, address)
            }
            delay(1500)
        }
    }

    LaunchedEffect(address) {
        SmsEventBus.newSmsEvent.collect { eventThreadId ->
            if (effectiveThreadId <= 0 && address.isNotBlank()) {
                val resolved = smsVM.getOrCreateThreadId(address)
                if (resolved > 0) {
                    effectiveThreadId = resolved
                    smsVM.loadThreadMessages(resolved, address)
                }
            } else if (effectiveThreadId > 0) {
                if (eventThreadId == null || eventThreadId == effectiveThreadId) {
                    smsVM.loadThreadMessages(effectiveThreadId, address)
                }
            }
        }
    }

    val timeFormat = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    // Scheduled SMS state
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showScheduledPopup by remember { mutableStateOf(false) }
    val scheduledVersion by ScheduledSmsRepository.version.collectAsState()
    val scheduledMessages = remember(scheduledVersion, effectiveThreadId, address) {
        ScheduledSmsManager.getEntriesForThreadOrAddress(prefs, effectiveThreadId, address)
    }

    fun doSendMessage(rawText: String) {
        var finalBody = rawText
        if (signatureEnabled && signatureText.isNotBlank()) {
            finalBody = "$finalBody\n$signatureText"
        }
        if (stripUnicode) {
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
        smsVM.sendMessage(address, finalBody, selectedSubId) { success ->
            if (!success) {
                Toast.makeText(context, "Failed to send message", Toast.LENGTH_SHORT).show()
            }
        }
        coroutineScope.launch {
            delay(50)
            listState.animateScrollToItem(0)
        }
    }

    var currentTickerTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(scheduledMessages) {
        if (scheduledMessages.isEmpty()) {
            showScheduledPopup = false
            return@LaunchedEffect
        }
        while (isActive) {
            delay(1000)
            val now = System.currentTimeMillis()
            currentTickerTime = now
            val due = scheduledMessages.filter { it.scheduledTime <= now }
            if (due.isNotEmpty()) {
                due.forEach { entry ->
                    ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                    doSendMessage(entry.body)
                }
                if (scheduledMessages.size <= due.size) {
                    showScheduledPopup = false
                }
            }
        }
    }

    fun scheduleMessageAt(timestamp: Long, subIdToUse: Int? = selectedSubId) {
        if (messageText.isBlank()) return
        val textToSchedule = messageText.trim()
        messageText = ""
        val entry = ScheduledSmsEntry(
            id = UUID.randomUUID().toString(),
            threadId = effectiveThreadId,
            address = address,
            body = textToSchedule,
            subId = subIdToUse,
            scheduledTime = timestamp
        )
        ScheduledSmsManager.addEntry(context, prefs, entry)
        ScheduledSmsRepository.version.value++
        val formattedTime = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestamp))
        Toast.makeText(context, "Message scheduled for $formattedTime", Toast.LENGTH_SHORT).show()
    }

    fun openDatePicker(subIdToUse: Int? = selectedSubId) {
        showScheduleDialog = true
    }

    fun initiateSend() {
        if (messageText.isBlank() && attachedUri == null) return
        val textToProcess = messageText.trim()
        val uriToSend = attachedUri
        val mimeToSend = attachedMimeType ?: "image/jpeg"
        sendBurstController.triggerSendBurst(textToProcess)
        messageText = ""
        attachedUri = null
        attachedMimeType = null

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

        if (uriToSend != null) {
            userJustSentMessage = true
            smsVM.sendMms(address, textToProcess, uriToSend, mimeToSend, selectedSubId) { success ->
                if (!success) {
                    coroutineScope.launch(Dispatchers.Main) {
                        Toast.makeText(context, "Failed to send MMS", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            coroutineScope.launch {
                delay(50)
                listState.animateScrollToItem(0)
            }
        } else {
            if (sendDelaySeconds > 0) {
                pendingMessagePayload = textToProcess
                pendingCountdown = sendDelaySeconds
                pendingSendJob?.cancel()
                pendingSendJob = coroutineScope.launch {
                    while (pendingCountdown > 0) {
                        delay(1000)
                        pendingCountdown -= 1
                    }
                    val payload = pendingMessagePayload
                    pendingMessagePayload = null
                    if (!payload.isNullOrBlank()) {
                        doSendMessage(payload)
                    }
                }
            } else {
                doSendMessage(textToProcess)
            }
        }
    }

    fun cancelPendingSend() {
        pendingSendJob?.cancel()
        pendingSendJob = null
        pendingMessagePayload?.let { restored ->
            messageText = restored
        }
        pendingMessagePayload = null
        pendingCountdown = 0
    }

    val pinnedMessages = remember(messages, settingsVer) {
        messages.filter { prefs.isSmsMessagePinned(it.id) }
    }

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = Color.Transparent
    ) { _ ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .layerBackdrop(chatBackdrop)
                    .then(
                        if (customBgColorInt != null && customWallpaperUri.isNullOrBlank()) {
                            Modifier.background(Color(customBgColorInt))
                        } else if (customWallpaperUri.isNullOrBlank()) {
                            Modifier.background(MaterialTheme.colorScheme.background)
                        } else {
                            Modifier
                        }
                    )
            ) {
            if (!customWallpaperUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(customWallpaperUri),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isThreadLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(
                            text = "No messages in this conversation",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
                    contentPadding = PaddingValues(
                        top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 68.dp + (if (pinnedMessages.isNotEmpty()) 56.dp else 0.dp),
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 84.dp + (if (attachedUri != null) 64.dp else 0.dp) + (if (pendingCountdown > 0) 52.dp else 0.dp)
                    )
                ) {
                    items(
                        items = chatListItems.asReversed(),
                        key = { item ->
                            when (item) {
                                is ChatListItem.DateHeader -> "date_${item.dayKey}"
                                is ChatListItem.Message -> if (item.message.isMms) "mms_${item.message.id}" else "sms_${item.message.id}"
                            }
                        }
                    ) { item ->
                        val itemAnimModifier = Modifier.animateItem(
                            fadeInSpec = tween(350, easing = FastOutSlowInEasing),
                            placementSpec = tween(500, easing = FastOutSlowInEasing),
                            fadeOutSpec = tween(500, easing = FastOutLinearInEasing)
                        )
                        when (item) {
                            is ChatListItem.DateHeader -> {
                                ChatDateHeader(
                                    text = item.title,
                                    modifier = itemAnimModifier
                                )
                            }
                            is ChatListItem.Message -> {
                                val message = item.message
                                val msgSimSlotNumber = remember(showSimsInChat, message.subId, sortedSims) {
                                    if (!showSimsInChat || message.subId == null) null
                                    else sortedSims.firstOrNull { it.subscriptionId == message.subId }?.let { it.simSlotIndex + 1 }
                                }
                                ChatBubble(
                                    modifier = itemAnimModifier,
                                    message = message,
                                    timeStr = timeFormat.format(Date(message.date)),
                                    fontSize = chatFontSize.sp,
                                    gifImageLoader = gifImageLoader,
                                    outgoingCustomColor = customOutgoingColorInt?.let { Color(it) },
                                    incomingCustomColor = customIncomingColorInt?.let { Color(it) },
                                    isTranslucentBubbles = useBubblesGlass,
                                    simSlotNumber = msgSimSlotNumber,
                                    isSelected = selectedMessageIds.contains(message.id),
                                    isSelectionMode = isSelectionMode,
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
                                    onCopyClick = {
                                        messageToSelect = message
                                    },
                                    onDeleteClick = {
                                        messageToDelete = message
                                    }
                                )
                            }
                        }
                    }
                }
            }
            } // end layerBackdrop(chatBackdrop) Box

            val topGlassContainerColor = if (useLgTopBar || useBlurTopBar) {
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }
            val bottomGlassContainerColor = if (useLgBottomBar || useBlurBottomBar) {
                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            }

            // Floating Top Section (true floating liquid glass pills with zero full-width gray bar or divider)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
            ) {
                AnimatedContent(
                    targetState = isSelectionMode,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(260)) + slideInVertically(animationSpec = tween(260)) { -it / 3 }) togetherWith
                        (fadeOut(animationSpec = tween(220)) + slideOutVertically(animationSpec = tween(220)) { -it / 3 })
                    },
                    label = "ChatTopBarAnim"
                ) { selectionMode ->
                if (selectionMode) {
                TopAppBar(
                    title = {
                        Text(
                            text = "${selectedMessageIds.size} selected",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        FilledIconButton(
                            onClick = { selectedMessageIds.clear() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = topGlassContainerColor,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(40.dp)
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Cancel")
                        }
                    },
                    actions = {
                        FilledIconButton(
                            onClick = {
                                if (selectedMessageIds.size == messages.size) {
                                    selectedMessageIds.clear()
                                } else {
                                    selectedMessageIds.clear()
                                    selectedMessageIds.addAll(messages.map { it.id })
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = topGlassContainerColor,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                        ) {
                            Icon(Icons.Default.SelectAll, contentDescription = "Select All")
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = {
                                val selectedBodies = messages
                                    .filter { selectedMessageIds.contains(it.id) }
                                    .joinToString("\n") { it.body }
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("SMS Messages", selectedBodies))
                                Toast.makeText(context, "${selectedMessageIds.size} message(s) copied", Toast.LENGTH_SHORT).show()
                                selectedMessageIds.clear()
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = topGlassContainerColor,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledIconButton(
                            onClick = {
                                showDeleteMultipleMessagesDialog = true
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = topGlassContainerColor,
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                        ) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                        }
                        Spacer(Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            } else {
                TopAppBar(
                    title = {
                        var pillCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                        Surface(
                            shape = CircleShape,
                            color = topGlassContainerColor,
                            border = if (useLgTopBar || useBlurTopBar) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .onGloballyPositioned { pillCoords = it }
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                                .clip(CircleShape)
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
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExpressiveAvatar(
                                    name = contactName ?: address,
                                    photoUri = resolvedPhotoUri,
                                    autoColorAvatars = autoColor,
                                    obeySolidIcons = false,
                                    shapeKey = customPfpShape,
                                    size = 36.dp
                                )
                                Column(modifier = Modifier.padding(end = 12.dp)) {
                                    Text(
                                        text = contactName ?: address,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!contactName.isNullOrBlank()) {
                                        Text(
                                            text = address,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        FilledIconButton(
                            onClick = { navigator.navigateUp() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = topGlassContainerColor,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(40.dp)
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Top-Bar Wavy Circular Countdown Timer Button for Scheduled SMS
                        if (scheduledMessages.isNotEmpty()) {
                            val nearestScheduled = remember(scheduledMessages, currentTickerTime) {
                                scheduledMessages.filter { it.scheduledTime > currentTickerTime }.minByOrNull { it.scheduledTime }
                                    ?: scheduledMessages.minByOrNull { it.scheduledTime }
                            }
                            val remainingMs = remember(nearestScheduled, currentTickerTime) {
                                maxOf(0L, (nearestScheduled?.scheduledTime ?: 0L) - currentTickerTime)
                            }
                            val countdownLabel = remember(remainingMs) {
                                val totalSec = remainingMs / 1000
                                if (totalSec < 60) "${totalSec}s"
                                else if (totalSec < 3600) "${totalSec / 60}m"
                                else "${totalSec / 3600}h"
                            }

                            // Wavy pulsating animation
                            val timerTransition = rememberInfiniteTransition(label = "wavyTimer")
                            val timerPulse by timerTransition.animateFloat(
                                initialValue = 0.94f,
                                targetValue = 1.06f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = FastOutSlowInEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "timerPulse"
                            )

                            Box(contentAlignment = Alignment.Center) {
                                Surface(
                                    onClick = { showScheduledPopup = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f)),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .graphicsLayer(scaleX = timerPulse, scaleY = timerPulse)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Schedule,
                                                contentDescription = "Scheduled Message",
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = countdownLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                if (showScheduledPopup) {
                                    AlertDialog(
                                        onDismissRequest = { showScheduledPopup = false },
                                        confirmButton = {
                                            TextButton(onClick = { showScheduledPopup = false }) {
                                                Text("Close")
                                            }
                                        },
                                        title = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Schedule,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.tertiary
                                                )
                                                Text(
                                                    text = "Scheduled Messages (${scheduledMessages.size})",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        },
                                        text = {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                scheduledMessages.forEach { entry ->
                                                    val schedDateStr = remember(entry.scheduledTime) {
                                                        SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(entry.scheduledTime))
                                                    }
                                                    val entryDiff = maxOf(0L, entry.scheduledTime - System.currentTimeMillis())
                                                    val entryCountdown = if (entryDiff < 60_000) "${entryDiff / 1000}s" else if (entryDiff < 3600_000) "${entryDiff / 60_000}m" else "${entryDiff / 3600_000}h"

                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Column(modifier = Modifier.padding(10.dp)) {
                                                            Text(
                                                                text = entry.body,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = FontWeight.Medium,
                                                                color = MaterialTheme.colorScheme.onSurface
                                                            )
                                                            Spacer(Modifier.height(4.dp))
                                                            Text(
                                                                text = "$schedDateStr (in $entryCountdown)",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.tertiary
                                                            )
                                                            Spacer(Modifier.height(8.dp))
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                FilledTonalButton(
                                                                    onClick = {
                                                                        ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                                                                        doSendMessage(entry.body)
                                                                        ScheduledSmsRepository.version.value++
                                                                        if (scheduledMessages.size <= 1) {
                                                                            showScheduledPopup = false
                                                                        }
                                                                    },
                                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                                    modifier = Modifier.height(30.dp)
                                                                ) {
                                                                    Text("Send now", style = MaterialTheme.typography.labelSmall)
                                                                }
                                                                Spacer(Modifier.width(8.dp))
                                                                OutlinedButton(
                                                                    onClick = {
                                                                        ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                                                                        ScheduledSmsRepository.version.value++
                                                                        if (scheduledMessages.size <= 1) {
                                                                            showScheduledPopup = false
                                                                        }
                                                                    },
                                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                                    modifier = Modifier.height(30.dp)
                                                                ) {
                                                                    Icon(Icons.Default.Close, contentDescription = "Cancel", modifier = Modifier.size(14.dp))
                                                                    Spacer(Modifier.width(4.dp))
                                                                    Text("Cancel", style = MaterialTheme.typography.labelSmall)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                        }

                        FilledIconButton(
                            onClick = {
                                makeCall(context, address, null)
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = topGlassContainerColor,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                        ) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "Call"
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box {
                            FilledIconButton(
                                onClick = { showMenu = true },
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = topGlassContainerColor,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(40.dp)
                                    .chatGlassBackdrop(chatBackdrop, CircleShape, useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
                            ) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More")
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
                                                    shape = RoundedCornerShape(8.dp),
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
                                                    shape = RoundedCornerShape(8.dp),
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
                                        Toast.makeText(context, if (next) "Chat pinned" else "Chat unpinned", Toast.LENGTH_SHORT).show()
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
                                        Toast.makeText(context, if (next) "Muted notifications from ${contactName ?: address}" else "Unmuted ${contactName ?: address}", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                RivoDropdownMenuItem(
                                    text = "Mark as unread",
                                    icon = Icons.Outlined.MarkChatUnread,
                                    iconTint = Color(0xFF3F51B5),
                                    onClick = {
                                        showMenu = false
                                        smsVM.markThreadAsUnread(effectiveThreadId)
                                        Toast.makeText(context, "Marked as unread", Toast.LENGTH_SHORT).show()
                                        navigator.navigateUp()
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
                                        Toast.makeText(context, if (next) "Blocked ${contactName ?: address}" else "Unblocked ${contactName ?: address}", Toast.LENGTH_SHORT).show()
                                    }
                                )
                                RivoDropdownMenuItem(
                                    text = "SMS chat customization",
                                    icon = Icons.Outlined.Palette,
                                    iconTint = MaterialTheme.colorScheme.primary,
                                    onClick = {
                                        showMenu = false
                                        navigator.navigate(
                                            SmsChatCustomizationScreenDestination(
                                                initialAddress = address,
                                                initialContactName = contactName ?: ""
                                            )
                                        )
                                    }
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                                RivoDropdownMenuItem(
                                    text = "Move to Bin",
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
                        Spacer(Modifier.width(8.dp))
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        }

        // Pinned message banner on top above the chat
        AnimatedVisibility(
            visible = pinnedMessages.isNotEmpty(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            val pinnedMsg = pinnedMessages.lastOrNull()
            if (pinnedMsg != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = topGlassContainerColor,
                    tonalElevation = if (useLgTopBar || useBlurTopBar) 0.dp else 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .chatGlassBackdrop(chatBackdrop, RoundedCornerShape(16.dp), useLgTopBar, useBlurTopBar, topBarLg, topBarBlur)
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
                                text = if (pinnedMessages.size > 1) "Pinned message (${pinnedMessages.size})" else "Pinned message",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pinnedMsg.body.ifBlank { "MMS Message" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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

    // Floating Bottom Section
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
    ) {
        // Quik Delayed Sending Countdown Banner
        AnimatedVisibility(
            visible = pendingCountdown > 0,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = if (useLgBottomBar || useBlurBottomBar) 0.92f else 1f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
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
                        Text("UNDO", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Media Preview Strip
        AnimatedVisibility(
            visible = attachedUri != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            attachedUri?.let { uri ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (useLgBottomBar || useBlurBottomBar) 0.92f else 1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val mime = attachedMimeType ?: ""
                        if (mime.startsWith("image/") || mime == "image/gif") {
                            val previewRequest = remember(uri) {
                                ImageRequest.Builder(context)
                                    .data(uri)
                                    .crossfade(false)
                                    .build()
                            }
                            AsyncImage(
                                model = previewRequest,
                                imageLoader = gifImageLoader,
                                contentDescription = "Attachment preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else if (mime.startsWith("audio/")) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Audiotrack,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.AttachFile,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (mime.startsWith("audio/")) "Voice Recording" else (uri.lastPathSegment ?: "Attachment"),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = mime.ifBlank { "Media attachment" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                attachedUri = null
                                attachedMimeType = null
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Discard attachment",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Input Bar with true Liquid Glass & Blur (matching Main Tab Bar & Dialpad FAB)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .drawSendBurstOverlay(sendBurstController)
        ) {
            val composerShape = RoundedCornerShape(28.dp)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .chatGlassBackdrop(chatBackdrop, composerShape, useLgBottomBar, useBlurBottomBar, bottomBarLg, bottomBarBlur),
                shape = composerShape,
                color = bottomGlassContainerColor,
                shadowElevation = 0.dp,
                tonalElevation = if (useLgBottomBar || useBlurBottomBar) 0.dp else 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AnimatedTypingBasicTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 5,
                        sendBurstController = sendBurstController,
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (messageText.isEmpty()) {
                                    Text(
                                        text = if (attachedUri != null) "Add a caption..." else "Text message",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    IconButton(
                        onClick = {
                            performAppHaptic(context, "tick")
                            showAttachmentSheet = true
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add attachment",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    if (sortedSims.size >= 2) {
                        val currentSim = sortedSims.find { it.subscriptionId == selectedSubId } ?: sortedSims.firstOrNull()
                        val currentSlot = (currentSim?.simSlotIndex ?: 0) + 1
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    val nextSim = sortedSims.firstOrNull { it.subscriptionId != selectedSubId } ?: sortedSims.firstOrNull()
                                    if (nextSim != null) {
                                        userSelectedSimManually = true
                                        selectedSubId = nextSim.subscriptionId
                                        prefs.setInt("last_used_sms_sub_id", nextSim.subscriptionId)
                                        if (address.isNotBlank()) {
                                            prefs.setInt("last_used_sms_sub_id_$address", nextSim.subscriptionId)
                                        }
                                        performAppHaptic(context, "tick")
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.SimCard,
                                    contentDescription = "SIM",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "SIM $currentSlot",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    val canSend = messageText.isNotBlank() || attachedUri != null
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = if (canSend) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
                            },
                            modifier = Modifier
                                .size(42.dp)
                                .trackSendBurstTarget(sendBurstController)
                                .graphicsLayer {
                                    scaleX = sendButtonScale.value
                                    scaleY = sendButtonScale.value
                                }
                                .clip(CircleShape)
                                .combinedClickable(
                                    enabled = canSend,
                                    onClick = { initiateSend() },
                                    onLongClick = {
                                        if (canSend) {
                                            showScheduleDialog = true
                                        }
                                    }
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send",
                                    tint = if (canSend) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                                    },
                                    modifier = Modifier
                                        .size(20.dp)
                                        .graphicsLayer {
                                            translationX = sendIconOffset.value * 0.7f
                                            translationY = sendIconOffset.value * 0.7f
                                            rotationZ = sendIconRotation.value
                                        }
                                )
                            }
                        }

                        if (showScheduleDialog) {
                            TextScheduleDialog(
                                onDismissRequest = { showScheduleDialog = false },
                                onSchedule = { timestamp, subId ->
                                    showScheduleDialog = false
                                    scheduleMessageAt(timestamp, subId)
                                },
                                selectedSubId = selectedSubId,
                                sortedSims = sortedSims,
                                onSubIdSelected = { subId ->
                                    selectedSubId = subId
                                    prefs.setInt("last_used_sms_sub_id", subId)
                                    if (address.isNotBlank()) {
                                        prefs.setInt("last_used_sms_sub_id_$address", subId)
                                    }
                                },
                                onPickCustom = {
                                    showScheduleDialog = false
                                    openDatePicker()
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

    // Attachment bottom sheet
    if (showAttachmentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentSheet = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Share content",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AttachmentOptionItem(
                        icon = Icons.Outlined.PhotoLibrary,
                        label = "Gallery",
                        color = Color(0xFF00ACC1),
                        onClick = {
                            showAttachmentSheet = false
                            galleryLauncher.launch("image/*")
                        }
                    )

                    AttachmentOptionItem(
                        icon = Icons.Outlined.PhotoCamera,
                        label = "Camera",
                        color = Color(0xFF4CAF50),
                        onClick = {
                            showAttachmentSheet = false
                            cameraLauncher.launch(null)
                        }
                    )

                    AttachmentOptionItem(
                        icon = Icons.Rounded.LocationOn,
                        label = "Location",
                        color = Color(0xFFFF5722),
                        onClick = {
                            showAttachmentSheet = false
                            shareLocation()
                        }
                    )

                    AttachmentOptionItem(
                        icon = Icons.Outlined.AttachFile,
                        label = "File",
                        color = Color(0xFF9C27B0),
                        onClick = {
                            showAttachmentSheet = false
                            fileLauncher.launch("*/*")
                        }
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Move conversation to Bin confirmation dialog
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Move conversation to Bin?") },
            text = { Text("This conversation will be moved to Bin and kept for 30 days before permanent deletion.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        SmsBinRepository.moveToBin(
                            context = context,
                            threadId = effectiveThreadId,
                            address = address,
                            contactName = contactName ?: matchedContact?.name,
                            photoUri = resolvedPhotoUri
                        )
                        smsVM.reloadConversations()
                        Toast.makeText(context, "Moved to Bin (retained for 30 days)", Toast.LENGTH_SHORT).show()
                        navigator.navigateUp()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Move to Bin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Select message text dialog
    messageToSelect?.let { msg ->
        AlertDialog(
            onDismissRequest = { messageToSelect = null },
            title = { Text("Select text") },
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
                        Toast.makeText(context, "Copied all", Toast.LENGTH_SHORT).show()
                        messageToSelect = null
                    }
                ) {
                    Text("Copy all")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToSelect = null }) {
                    Text("Done")
                }
            }
        )
    }

    // Delete multiple messages confirmation dialog
    if (showDeleteMultipleMessagesDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteMultipleMessagesDialog = false },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete ${selectedMessageIds.size} messages?") },
            text = { Text("The selected messages will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteMultipleMessagesDialog = false
                        selectedMessageIds.forEach { msgId ->
                            val msg = messages.firstOrNull { it.id == msgId }
                            smsVM.deleteMessage(msgId, effectiveThreadId, msg?.isMms ?: false)
                        }
                        selectedMessageIds.clear()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteMultipleMessagesDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Delete single message confirmation dialog
    messageToDelete?.let { msg ->
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = { Text("Delete message?") },
            text = { Text("This message will be deleted permanently.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        smsVM.deleteMessage(msg.id, effectiveThreadId, msg.isMms)
                        messageToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private sealed interface ChatListItem {
    data class DateHeader(val dayKey: Long, val title: String) : ChatListItem
    data class Message(val message: SmsMessage) : ChatListItem
}

private fun getDayKey(timestamp: Long): Long {
    var time = timestamp
    if (time in 1..999999999999L) {
        time *= 1000L
    }
    val cal = Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

private fun formatChatDateHeader(timestamp: Long): String {
    var time = timestamp
    if (time in 1..999999999999L) {
        time *= 1000L
    }
    val cal = Calendar.getInstance()
    val todayYear = cal.get(Calendar.YEAR)
    val todayDay = cal.get(Calendar.DAY_OF_YEAR)

    cal.timeInMillis = time
    val msgYear = cal.get(Calendar.YEAR)
    val msgDay = cal.get(Calendar.DAY_OF_YEAR)

    return when {
        todayYear == msgYear && todayDay == msgDay -> "Today"
        todayYear == msgYear && todayDay - msgDay == 1 -> "Yesterday"
        todayYear - msgYear == 1 && todayDay == 1 && msgDay >= 365 -> "Yesterday"
        else -> SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date(time))
    }
}

@Composable
private fun ChatDateHeader(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
            tonalElevation = 1.dp
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

private fun buildClickableMessageText(text: String, linkColor: Color): AnnotatedString {
    val urlPattern = android.util.Patterns.WEB_URL
    return buildAnnotatedString {
        var lastIdx = 0
        val matcher = urlPattern.matcher(text)
        while (matcher.find()) {
            val start = matcher.start()
            val end = matcher.end()
            append(text.substring(lastIdx, start))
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
        append(text.substring(lastIdx))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatBubble(
    modifier: Modifier = Modifier,
    message: SmsMessage,
    timeStr: String,
    fontSize: TextUnit,
    gifImageLoader: ImageLoader,
    outgoingCustomColor: Color? = null,
    incomingCustomColor: Color? = null,
    isTranslucentBubbles: Boolean = false,
    simSlotNumber: Int? = null,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onBubbleClick: () -> Unit,
    onSelectClick: () -> Unit,
    onCopyClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isOut = message.isOutgoing
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val contentColor = LocalContentColor.current

    val baseBubbleColor = if (isOut) {
        outgoingCustomColor ?: colorScheme.primaryContainer
    } else {
        incomingCustomColor ?: colorScheme.surfaceVariant
    }
    val bubbleColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary.copy(alpha = 0.25f) else baseBubbleColor,
        animationSpec = tween(250),
        label = "BubbleColor"
    )
    val rowBg by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(250),
        label = "RowBg"
    )
    val textColor = if (outgoingCustomColor != null || incomingCustomColor != null) {
        val lum = 0.299f * baseBubbleColor.red + 0.587f * baseBubbleColor.green + 0.114f * baseBubbleColor.blue
        if (lum > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
    } else {
        if (isOut) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant
    }
    val timeColor = textColor.copy(alpha = 0.7f)
    val isDelivered = remember(message.deliveryStatus, message.isMms, message.isRead) {
        message.deliveryStatus == 0 || (message.isMms && (message.isRead || message.deliveryStatus == 0))
    }
    val deliveryIcon = if (isDelivered) Icons.Rounded.DoneAll else Icons.Rounded.Check
    val deliveryTint = if (isDelivered) Color(0xFF4CAF50) else timeColor

    var showMessageMenu by remember { mutableStateOf(false) }
    val prefs = koinInject<PreferenceManager>()
    val smsVM: SmsViewModel = koinActivityViewModel()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val isPinned = remember(settingsVer, message.id) { prefs.isSmsMessagePinned(message.id) }
    val isStarred = remember(settingsVer, message.id) { prefs.isSmsMessageStarred(message.id) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(rowBg)
            .combinedClickable(
                onClick = {
                    if (isSelectionMode) {
                        onBubbleClick()
                    }
                },
                onLongClick = {
                    if (!isSelectionMode) {
                        showMessageMenu = true
                    } else {
                        onBubbleClick()
                    }
                }
            ),
        horizontalArrangement = if (isOut) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedVisibility(
            visible = isSelectionMode && !isOut,
            enter = fadeIn(tween(250)) + expandHorizontally(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                expandFrom = Alignment.End
            ) + scaleIn(initialScale = 0.6f, animationSpec = tween(250)),
            exit = fadeOut(tween(200)) + shrinkHorizontally(
                animationSpec = tween(200),
                shrinkTowards = Alignment.End
            ) + scaleOut(targetScale = 0.6f, animationSpec = tween(200))
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onBubbleClick() },
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        val bubbleShape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isOut) 16.dp else 4.dp,
            bottomEnd = if (isOut) 4.dp else 16.dp
        )

        com.modiprincekr.thedialer.view.components.LiquidGlassPanel(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) {
                            onBubbleClick()
                        }
                    },
                    onLongClick = {
                        if (!isSelectionMode) {
                            showMessageMenu = true
                        } else {
                            onBubbleClick()
                        }
                    }
                ),
            shape = bubbleShape,
            tintColor = if (isSelected) colorScheme.primary.copy(alpha = 0.25f) else baseBubbleColor,
            accentColor = if (isOut) colorScheme.primary else colorScheme.secondary,
            blurRadius = 0.dp,
            isGlassActive = isTranslucentBubbles,
            isBlurActive = false,
            showSpecularSheen = isTranslucentBubbles
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                // MMS Image, GIF, Sticker and Audio attachments
                if (message.isMms && message.parts.isNotEmpty()) {
                    for (part in message.parts.filter { it.isImage && !it.uri.isNullOrBlank() }) {
                        val partUri = remember(part.uri) { Uri.parse(part.uri) }
                        val imageReq = remember(partUri) {
                            ImageRequest.Builder(context)
                                .data(partUri)
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = imageReq,
                            imageLoader = gifImageLoader,
                            contentDescription = if (part.contentType.contains("gif", ignoreCase = true)) "Animated GIF" else "MMS Image",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .padding(bottom = 6.dp)
                        )
                    }
                    for (part in message.parts.filter { it.isAudio && !it.uri.isNullOrBlank() }) {
                        VoiceMessagePlayer(
                            audioUri = part.uri!!,
                            tintColor = textColor,
                            isOut = isOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                    }
                }

                if (message.body.isNotBlank()) {
                    val linkColor = colorScheme.primary
                    val annotatedBody = remember(message.body, linkColor) {
                        buildClickableMessageText(message.body, linkColor)
                    }
                    Text(
                        text = annotatedBody,
                        style = typography.bodyLarge.copy(fontSize = fontSize),
                        color = textColor
                    )
                }

                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPinned) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pinned",
                            tint = timeColor,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                    if (isStarred) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Starred",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    if (simSlotNumber != null) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = textColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "SIM $simSlotNumber",
                                style = typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.SemiBold),
                                color = timeColor,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                            )
                        }
                    }
                    Text(
                        text = timeStr,
                        style = typography.labelSmall.copy(fontSize = 10.sp),
                        color = timeColor
                    )
                    if (isOut) {
                        Icon(
                            imageVector = deliveryIcon,
                            contentDescription = if (isDelivered) "Delivered" else "Sent",
                            tint = deliveryTint,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            RivoDropdownMenu(
                expanded = showMessageMenu,
                onDismissRequest = { showMessageMenu = false }
            ) {
                RivoDropdownMenuItem(
                    text = if (isPinned) "Unpin message" else "Pin message",
                    icon = Icons.Default.PushPin,
                    iconTint = Color(0xFFFF9800),
                    onClick = {
                        showMessageMenu = false
                        prefs.setSmsMessagePinned(message.id, !isPinned)
                    }
                )
                RivoDropdownMenuItem(
                    text = if (isStarred) "Unstar message" else "Star message",
                    icon = if (isStarred) Icons.Default.StarOutline else Icons.Default.Star,
                    iconTint = Color(0xFFFFB300),
                    onClick = {
                        showMessageMenu = false
                        prefs.setSmsMessageStarred(message.id, !isStarred)
                        smsVM.refreshStarredMessages(prefs.getStarredSmsMessages())
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                RivoDropdownMenuItem(
                    text = "Select",
                    icon = Icons.Default.SelectAll,
                    iconTint = Color(0xFF2196F3),
                    onClick = {
                        showMessageMenu = false
                        onSelectClick()
                    }
                )
                RivoDropdownMenuItem(
                    text = "Copy text",
                    icon = Icons.Default.ContentCopy,
                    iconTint = Color(0xFF009688),
                    onClick = {
                        showMessageMenu = false
                        onCopyClick()
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    color = colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
                RivoDropdownMenuItem(
                    text = "Delete",
                    icon = Icons.Outlined.Delete,
                    iconTint = colorScheme.error,
                    isDestructive = true,
                    onClick = {
                        showMessageMenu = false
                        onDeleteClick()
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = isSelectionMode && isOut,
            enter = fadeIn(tween(250)) + expandHorizontally(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                expandFrom = Alignment.Start
            ) + scaleIn(initialScale = 0.6f, animationSpec = tween(250)),
            exit = fadeOut(tween(200)) + shrinkHorizontally(
                animationSpec = tween(200),
                shrinkTowards = Alignment.Start
            ) + scaleOut(targetScale = 0.6f, animationSpec = tween(200))
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onBubbleClick() },
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
fun VoiceMessagePlayer(
    audioUri: String,
    tintColor: Color,
    isOut: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var durationMs by remember { mutableIntStateOf(0) }
    var currentPositionMs by remember { mutableIntStateOf(0) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(audioUri) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {}
            mediaPlayer = null
            isPlaying = false
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (isPlaying && isActive) {
                try {
                    val pos = mediaPlayer?.currentPosition ?: 0
                    currentPositionMs = pos
                    val dur = mediaPlayer?.duration ?: 0
                    if (dur > 0) durationMs = dur
                    if (mediaPlayer?.isPlaying == false) {
                        isPlaying = false
                        currentPositionMs = 0
                    }
                } catch (_: Exception) {
                    isPlaying = false
                }
                delay(100)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isOut) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = {
                    if (isPlaying) {
                        try {
                            mediaPlayer?.pause()
                            isPlaying = false
                        } catch (_: Exception) {}
                    } else {
                        try {
                            if (mediaPlayer == null) {
                                val mp = MediaPlayer().apply {
                                    setDataSource(context, Uri.parse(audioUri))
                                    prepare()
                                    setOnCompletionListener {
                                        isPlaying = false
                                        currentPositionMs = 0
                                    }
                                }
                                durationMs = mp.duration
                                mediaPlayer = mp
                            }
                            mediaPlayer?.start()
                            isPlaying = true
                        } catch (e: Exception) {
                            Toast.makeText(context, "Cannot play audio: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = tintColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                val progress = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = tintColor,
                    trackColor = tintColor.copy(alpha = 0.25f)
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val curSec = currentPositionMs / 1000
                    val durSec = durationMs / 1000
                    Text(
                        text = String.format(Locale.US, "%d:%02d", curSec / 60, curSec % 60),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = tintColor.copy(alpha = 0.75f)
                    )
                    Text(
                        text = if (durSec > 0) String.format(Locale.US, "%d:%02d", durSec / 60, durSec % 60) else "--:--",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = tintColor.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentOptionItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

data class DateWheelOption(
    val label: String,
    val calendar: Calendar
)

@Composable
fun BlockitDrumRollWheel(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    visibleItemsCount: Int = 3,
    itemHeight: androidx.compose.ui.unit.Dp = 38.dp
) {
    val context = LocalContext.current
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex.coerceIn(0, (items.size - 1).coerceAtLeast(0)))
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                if (index in items.indices && index != selectedIndex) {
                    performAppHaptic(context, "tick")
                    onSelectedIndexChanged(index)
                }
            }
    }

    LaunchedEffect(selectedIndex) {
        if (listState.firstVisibleItemIndex != selectedIndex && !listState.isScrollInProgress) {
            listState.animateScrollToItem(selectedIndex)
        }
    }

    Box(
        modifier = modifier
            .height(itemHeight * visibleItemsCount)
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight)
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    RoundedCornerShape(8.dp)
                )
        )

        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = itemHeight * ((visibleItemsCount - 1) / 2)),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(items) { index, item ->
                val isSelected = index == selectedIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clickable {
                            if (index != selectedIndex) {
                                performAppHaptic(context, "tick")
                                onSelectedIndexChanged(index)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item,
                        style = if (isSelected) {
                            MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                            )
                        },
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun TextScheduleDialog(
    onDismissRequest: () -> Unit,
    onSchedule: (timestamp: Long, subId: Int?) -> Unit,
    selectedSubId: Int?,
    sortedSims: List<android.telephony.SubscriptionInfo>,
    onSubIdSelected: (Int) -> Unit,
    onPickCustom: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val now = remember { System.currentTimeMillis() }

    val dateOptions = remember(now) {
        val list = mutableListOf<DateWheelOption>()
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val dateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        val shortFormat = SimpleDateFormat("MMM d", Locale.getDefault())

        for (i in 0 until 30) {
            val dateCal = Calendar.getInstance().apply {
                timeInMillis = cal.timeInMillis
            }
            val label = when (i) {
                0 -> "Today (${shortFormat.format(dateCal.time)})"
                1 -> "Tomorrow (${shortFormat.format(dateCal.time)})"
                else -> dateFormat.format(dateCal.time)
            }
            list.add(DateWheelOption(label, dateCal))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    val dateLabels = remember(dateOptions) { dateOptions.map { it.label } }
    val hourLabels = remember { (1..12).map { String.format(Locale.US, "%02d", it) } }
    val minuteLabels = remember { (0..59).map { String.format(Locale.US, "%02d", it) } }
    val amPmLabels = remember { listOf("AM", "PM") }

    val defaultCal = remember(now) {
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.MINUTE, 30)
        }
    }

    var selectedDateIndex by remember { mutableIntStateOf(0) }
    var selectedHourIndex by remember {
        val h = defaultCal.get(Calendar.HOUR)
        mutableIntStateOf(if (h == 0) 11 else h - 1)
    }
    var selectedMinuteIndex by remember { mutableIntStateOf(defaultCal.get(Calendar.MINUTE)) }
    var selectedAmPmIndex by remember {
        mutableIntStateOf(if (defaultCal.get(Calendar.AM_PM) == Calendar.PM) 1 else 0)
    }

    fun applyPreset(cal: Calendar) {
        performAppHaptic(context, "light")
        val nowCal = Calendar.getInstance().apply { timeInMillis = now }
        val dayDiff = ((cal.timeInMillis - nowCal.timeInMillis) / (24 * 60 * 60 * 1000L)).toInt().coerceIn(0, 29)
        selectedDateIndex = dayDiff
        val h = cal.get(Calendar.HOUR)
        selectedHourIndex = if (h == 0) 11 else h - 1
        selectedMinuteIndex = cal.get(Calendar.MINUTE)
        selectedAmPmIndex = if (cal.get(Calendar.AM_PM) == Calendar.PM) 1 else 0
    }

    val targetTimestamp = remember(selectedDateIndex, selectedHourIndex, selectedMinuteIndex, selectedAmPmIndex) {
        val dateCal = dateOptions.getOrNull(selectedDateIndex)?.calendar ?: Calendar.getInstance()
        val c = Calendar.getInstance().apply {
            set(Calendar.YEAR, dateCal.get(Calendar.YEAR))
            set(Calendar.MONTH, dateCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, dateCal.get(Calendar.DAY_OF_MONTH))

            val hour12 = selectedHourIndex + 1
            val isPm = selectedAmPmIndex == 1
            val hour24 = when {
                isPm && hour12 < 12 -> hour12 + 12
                !isPm && hour12 == 12 -> 0
                else -> hour12
            }
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, selectedMinuteIndex)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        c.timeInMillis
    }

    val isFuture = targetTimestamp > System.currentTimeMillis()
    val formattedPreview = remember(targetTimestamp) {
        SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()).format(Date(targetTimestamp))
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        icon = { Icon(Icons.Outlined.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Schedule message",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formattedPreview,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = if (isFuture) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SuggestionChip(
                        onClick = {
                            val c = Calendar.getInstance().apply { add(Calendar.MINUTE, 15) }
                            applyPreset(c)
                        },
                        label = { Text("+15m", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    SuggestionChip(
                        onClick = {
                            val c = Calendar.getInstance().apply { add(Calendar.MINUTE, 30) }
                            applyPreset(c)
                        },
                        label = { Text("+30m", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    SuggestionChip(
                        onClick = {
                            val c = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, 1) }
                            applyPreset(c)
                        },
                        label = { Text("+1h", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    SuggestionChip(
                        onClick = {
                            val c = Calendar.getInstance().apply {
                                add(Calendar.DAY_OF_YEAR, 1)
                                set(Calendar.HOUR_OF_DAY, 9)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                            }
                            applyPreset(c)
                        },
                        label = { Text("Tmrw 9 AM", fontSize = 10.5.sp) },
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    BlockitDrumRollWheel(
                        items = dateLabels,
                        selectedIndex = selectedDateIndex,
                        onSelectedIndexChanged = { selectedDateIndex = it },
                        modifier = Modifier.weight(2.3f)
                    )
                    Text(":", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outlineVariant)
                    BlockitDrumRollWheel(
                        items = hourLabels,
                        selectedIndex = selectedHourIndex,
                        onSelectedIndexChanged = { selectedHourIndex = it },
                        modifier = Modifier.weight(1.0f)
                    )
                    Text(":", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outlineVariant)
                    BlockitDrumRollWheel(
                        items = minuteLabels,
                        selectedIndex = selectedMinuteIndex,
                        onSelectedIndexChanged = { selectedMinuteIndex = it },
                        modifier = Modifier.weight(1.0f)
                    )
                    BlockitDrumRollWheel(
                        items = amPmLabels,
                        selectedIndex = selectedAmPmIndex,
                        onSelectedIndexChanged = { selectedAmPmIndex = it },
                        modifier = Modifier.weight(1.1f)
                    )
                }

                if (sortedSims.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        sortedSims.forEach { sim ->
                            val isSel = selectedSubId == sim.subscriptionId
                            val slotName = "SIM ${sim.simSlotIndex + 1}"
                            val carrierName = sim.displayName?.toString() ?: slotName
                            FilterChip(
                                selected = isSel,
                                onClick = { onSubIdSelected(sim.subscriptionId) },
                                label = { Text(carrierName.take(12), style = MaterialTheme.typography.labelSmall) },
                                leadingIcon = if (isSel) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = isFuture,
                onClick = { onSchedule(targetTimestamp, selectedSubId) },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Applies the exact same Liquid Glass refraction / Blur `drawBackdrop` shader used by BottomBar
 * and the Dialpad FAB to floating SMS chat chrome without placing RenderEffect inside LazyColumn.
 */
private fun Modifier.chatGlassBackdrop(
    backdrop: LayerBackdrop,
    shape: androidx.compose.ui.graphics.Shape,
    useLg: Boolean,
    useBlur: Boolean,
    lgConfig: LiquidGlassElementConfig,
    blurConfig: BlurElementConfig
): Modifier {
    return when {
        useLg -> this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                val d = density
                colorControls(brightness = lgConfig.brightness, saturation = lgConfig.saturation)
                if (lgConfig.blurRadiusDp > 0f) blur(lgConfig.blurRadiusDp * d)
                lens(
                    refractionHeight = lgConfig.refractionHeightDp * d,
                    refractionAmount = lgConfig.refractionAmountDp * d,
                    chromaticAberration = lgConfig.chromaticAberration,
                    depthEffect = lgConfig.depthEffect
                )
            },
            highlight = { Highlight.Default },
            shadow = null
        )
        useBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> this.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                val d = density
                colorControls(saturation = blurConfig.saturation)
                if (blurConfig.blurRadiusDp > 0f) blur(blurConfig.blurRadiusDp * d)
            },
            highlight = { Highlight.Default },
            shadow = null
        )
        else -> this
    }
}
