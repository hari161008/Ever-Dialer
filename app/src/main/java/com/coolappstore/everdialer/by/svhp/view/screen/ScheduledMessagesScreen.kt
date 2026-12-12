package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsPduBuilder
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiFontFamily
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiImageMap
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.ScheduledSmsManager
import com.coolappstore.everdialer.by.svhp.controller.util.VoiceSearchHelper
import com.coolappstore.everdialer.by.svhp.controller.util.rememberVoiceSearchLauncher
import com.coolappstore.everdialer.by.svhp.modal.data.ScheduledMmsAttachment
import com.coolappstore.everdialer.by.svhp.modal.data.ScheduledSmsEntry
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingBasicTextField
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.SmsAttachmentPanel
import com.coolappstore.everdialer.by.svhp.view.components.SmsEmojiPicker
import com.coolappstore.everdialer.by.svhp.view.components.VoiceRecorderPill
import com.coolappstore.everdialer.by.svhp.view.components.drawSendBurstOverlay
import com.coolappstore.everdialer.by.svhp.view.components.rememberSendButtonBurstController
import com.coolappstore.everdialer.by.svhp.view.components.rememberSettingsBackButtonColors
import com.coolappstore.everdialer.by.svhp.view.components.trackSendBurstTarget
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ScheduledMessagesScreen(
    navigator: DestinationsNavigator,
    threadId: Long = -1L,
    address: String = "",
    contactName: String? = null
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM: SmsViewModel = koinActivityViewModel()
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var refreshKey by remember { mutableIntStateOf(0) }

    // Existing edit-entry state
    var editingEntry by remember { mutableStateOf<ScheduledSmsEntry?>(null) }
    var editedBody by remember { mutableStateOf("") }
    var editedTime by remember { mutableLongStateOf(0L) }
    var showEditDatePicker by remember { mutableStateOf(false) }
    var showEditTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(editingEntry) {
        editingEntry?.let {
            editedBody = it.body
            editedTime = it.scheduledTime
        }
    }

    val editCal = remember(editedTime) {
        Calendar.getInstance().apply {
            if (editedTime > 0) timeInMillis = editedTime
        }
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = if (editedTime > 0) editedTime else System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = editCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = editCal.get(Calendar.MINUTE),
        is24Hour = false
    )

    // New scheduled message composer state
    val showStt = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true)
    }
    val replaceVoiceWithEmoji = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_REPLACE_VOICE_WITH_EMOJI, false)
    }
    val showAttachButtonSetting = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_ATTACH_BUTTON, true)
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
    val customEmojiFontFamily = remember(settingsVer) {
        CustomEmojiPackManager.getCustomEmojiFontFamily(prefs)
    }
    val customEmojiImageMap = remember(settingsVer) {
        CustomEmojiPackManager.getImageEmojiMap(prefs)
    }

    var messageText by remember { mutableStateOf("") }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var isEmojiSearchFocused by remember { mutableStateOf(false) }
    var showAttachPanel by remember { mutableStateOf(false) }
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
    val density = LocalDensity.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val imeBottomDp = with(density) { WindowInsets.ime.getBottom(density).toDp() }
    val imeAboveNavDp = (imeBottomDp - navBarBottom).coerceAtLeast(0.dp)
    val targetEmojiHeight = when {
        !replaceVoiceWithEmoji || !showEmojiPicker -> 0.dp
        isEmojiSearchFocused -> 248.dp
        else -> 358.dp
    }
    val animatedEmojiHeight by animateDpAsState(
        targetValue = targetEmojiHeight,
        animationSpec = tween(
            durationMillis = if (showEmojiPicker) 380 else 440,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "schedEmojiPanelHeight"
    )
    val targetAttachHeight = if (showAttachPanel) 144.dp else 0.dp
    val animatedAttachHeight by animateDpAsState(
        targetValue = targetAttachHeight,
        animationSpec = tween(
            durationMillis = if (showAttachPanel) 420 else 460,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "schedAttachPanelHeight"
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
    val measuredBottomBarDp = with(density) { floatingBottomHeightPx.toDp() }
    val listBottomPadding = if (floatingBottomHeightPx > 0) {
        measuredBottomBarDp + 12.dp
    } else {
        96.dp + bottomInsetDp
    }

    BackHandler(enabled = showEmojiPicker || showAttachPanel) {
        isEmojiSearchFocused = false
        showEmojiPicker = false
        showAttachPanel = false
    }

    val sendButtonScale = remember { Animatable(1f) }
    val sendIconOffset = remember { Animatable(0f) }
    val sendIconRotation = remember { Animatable(0f) }
    val sendBurstController = rememberSendButtonBurstController()

    val sttLauncher = rememberVoiceSearchLauncher { spokenText ->
        messageText = if (messageText.isBlank()) spokenText else "$messageText $spokenText"
    }

    // Attachment & Voice recording state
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
    ) { uri -> addAttachmentUri(uri, "image/*") }
    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> addAttachmentUri(uri, "video/*") }
    val pickAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> addAttachmentUri(uri, "audio/*") }
    val pickFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> addAttachmentUri(uri, "application/octet-stream") }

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
        val outFile = java.io.File(context.cacheDir, "sched_voice_${System.currentTimeMillis()}.m4a")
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

    // SIM selection for scheduling
    val subscriptionManager = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
        } else null
    }
    val activeSims: List<SubscriptionInfo> = remember {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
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
    val initialSubId = remember(sortedSims) {
        if (sortedSims.isEmpty()) null
        else {
            val perAddressSubId = if (address.isNotBlank()) prefs.getInt("last_used_sms_sub_id_$address", -1) else -1
            if (perAddressSubId != -1 && sortedSims.any { it.subscriptionId == perAddressSubId }) {
                perAddressSubId
            } else {
                val globalSubId = prefs.getInt("last_used_sms_sub_id", -1)
                if (globalSubId != -1 && sortedSims.any { it.subscriptionId == globalSubId }) globalSubId
                else sortedSims.firstOrNull()?.subscriptionId
            }
        }
    }
    var selectedSubId by remember(sortedSims) { mutableStateOf(initialSubId) }

    // New schedule date/time picker state (mirrors SmsChatScreen)
    var pendingTextToSchedule by remember { mutableStateOf("") }
    var targetRecipientInput by remember { mutableStateOf(address) }
    var showRecipientDialog by remember { mutableStateOf(false) }
    var showScheduleDatePicker by remember { mutableStateOf(false) }
    var showScheduleTimePicker by remember { mutableStateOf(false) }
    var scheduledDateMillis by remember { mutableStateOf<Long?>(null) }

    val scheduleDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val defaultHour = remember {
        val c = Calendar.getInstance()
        (c.get(Calendar.HOUR_OF_DAY) + ((c.get(Calendar.MINUTE) + 5) / 60)) % 24
    }
    val defaultMinute = remember {
        (Calendar.getInstance().get(Calendar.MINUTE) + 5) % 60
    }
    val scheduleTimePickerState = rememberTimePickerState(
        initialHour = defaultHour,
        initialMinute = defaultMinute,
        is24Hour = false
    )

    fun finalizeSchedule(timestamp: Long) {
        val rawBody = pendingTextToSchedule.trim()
        val attachmentsSnapshot = pendingAttachments.toList()
        val destAddress = if (address.isNotBlank()) address else targetRecipientInput.trim()
        if ((rawBody.isBlank() && attachmentsSnapshot.isEmpty()) || destAddress.isBlank()) return

        var finalBody = rawBody
        if (finalBody.isNotBlank() && signatureEnabled && signatureText.isNotBlank()) {
            finalBody = "$finalBody\n$signatureText"
        }
        if (finalBody.isNotBlank() && stripUnicode) {
            finalBody = Normalizer.normalize(finalBody, Normalizer.Form.NFD)
                .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        }

        val entryId = UUID.randomUUID().toString()
        val persistedAttachments = if (attachmentsSnapshot.isNotEmpty()) {
            val dir = java.io.File(context.filesDir, "scheduled_mms").apply { mkdirs() }
            attachmentsSnapshot.mapIndexedNotNull { idx, att ->
                runCatching {
                    val safeName = att.fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "part_$idx" }
                    val destFile = java.io.File(dir, "${entryId}_${idx}_$safeName")
                    context.contentResolver.openInputStream(att.uri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (destFile.exists() && destFile.length() > 0L) {
                        ScheduledMmsAttachment(
                            filePath = destFile.absolutePath,
                            mimeType = att.mimeType,
                            fileName = att.fileName,
                            sizeBytes = destFile.length()
                        )
                    } else null
                }.getOrNull()
            }
        } else emptyList()

        val entry = ScheduledSmsEntry(
            id = entryId,
            threadId = threadId,
            address = destAddress,
            body = finalBody,
            subId = selectedSubId,
            scheduledTime = timestamp,
            attachments = persistedAttachments
        )
        ScheduledSmsManager.addEntry(context, prefs, entry)
        pendingTextToSchedule = ""
        messageText = ""
        pendingAttachments.clear()
        refreshKey++
        Toast.makeText(
            context,
            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Message scheduled"),
            Toast.LENGTH_SHORT
        ).show()
    }

    fun initiateScheduleSend() {
        if (messageText.isBlank() && pendingAttachments.isEmpty()) return
        pendingTextToSchedule = messageText.trim()
        sendBurstController.triggerSendBurst(pendingTextToSchedule)
        coroutineScope.launch {
            launch {
                sendButtonScale.animateTo(0.72f, tween(200, easing = FastOutSlowInEasing))
                sendButtonScale.animateTo(1.1f, tween(280, easing = FastOutSlowInEasing))
                sendButtonScale.animateTo(1f, tween(220, easing = LinearOutSlowInEasing))
            }
            launch {
                sendIconOffset.animateTo(-12f, tween(260, easing = FastOutSlowInEasing))
                sendIconOffset.animateTo(0f, tween(340, easing = LinearOutSlowInEasing))
            }
            launch {
                sendIconRotation.animateTo(-35f, tween(260, easing = FastOutSlowInEasing))
                sendIconRotation.animateTo(0f, tween(340, easing = LinearOutSlowInEasing))
            }
        }
        scheduledDateMillis = null
        if (address.isBlank() && targetRecipientInput.isBlank()) {
            showRecipientDialog = true
        } else {
            showScheduleDatePicker = true
        }
    }

    val isFilterByThread = threadId > 0 || address.isNotBlank()

    val entries: List<ScheduledSmsEntry> = remember(refreshKey, settingsVer, threadId, address) {
        if (isFilterByThread) {
            ScheduledSmsManager.getEntriesForThreadOrAddress(prefs, threadId, address)
        } else {
            ScheduledSmsManager.loadEntries(prefs).sortedBy { it.scheduledTime }
        }
    }

    val pageTitle = remember(contactName, isFilterByThread) {
        if (!contactName.isNullOrBlank()) "Scheduled for $contactName"
        else "Scheduled Messages"
    }

    val bottomBarPillColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val isDarkSurface = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5

    CompositionLocalProvider(
        LocalCustomEmojiFontFamily provides customEmojiFontFamily,
        LocalCustomEmojiImageMap provides customEmojiImageMap
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier.settingsMotionBlur(),
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    SettingsPillTopAppBar(
                        title = pageTitle,
                        onBackClick = { navigator.popBackStack() }
                    )
                }
            ) { innerPadding ->
                if (entries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = innerPadding.calculateTopPadding(),
                                bottom = listBottomPadding
                            )
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(80.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = Color(0xFF00ACC1),
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                            }
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("No scheduled messages"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isFilterByThread) "No scheduled messages for this conversation."
                                else "You don't have any scheduled messages across your chats.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = innerPadding.calculateTopPadding() + 12.dp,
                            bottom = listBottomPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(entries, key = { it.id }) { entry ->
                            val resolvedContact = remember(entry.address, allContacts) {
                                allContacts.firstOrNull { c ->
                                    c.phoneNumbers.any { p ->
                                        android.telephony.PhoneNumberUtils.compare(context, p, entry.address)
                                    }
                                }
                            }
                            val targetName = resolvedContact?.name?.ifBlank { null } ?: contactName ?: entry.address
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

                            RivoScrollAnimatedItem {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    tonalElevation = 2.dp,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            editingEntry = entry
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            RivoAvatar(
                                                name = targetName,
                                                photoUri = targetPhoto,
                                                size = 42.dp
                                            )

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = targetName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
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
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = Color(0xFF00ACC1),
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }

                                        // Message Body & Attachments
                                        if (entry.attachments.isNotEmpty()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = "${entry.attachments.size} attachment(s): " +
                                                        entry.attachments.joinToString(", ") { it.fileName },
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                        if (entry.body.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = entry.body,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.padding(12.dp)
                                                )
                                            }
                                        }

                                        // Actions
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                                                    refreshKey++
                                                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Scheduled message cancelled"), Toast.LENGTH_SHORT).show()
                                                },
                                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                                            }

                                            Spacer(Modifier.width(4.dp))

                                            TextButton(
                                                onClick = { editingEntry = entry }
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit"))
                                            }

                                            Spacer(Modifier.width(8.dp))

                                            Button(
                                                onClick = {
                                                    if (entry.attachments.isNotEmpty()) {
                                                        val inputs = entry.attachments.mapNotNull { att ->
                                                            val f = java.io.File(att.filePath)
                                                            if (f.exists()) {
                                                                MmsAttachmentInput(
                                                                    uri = Uri.fromFile(f),
                                                                    mimeType = att.mimeType,
                                                                    fileName = att.fileName,
                                                                    sizeBytes = att.sizeBytes
                                                                )
                                                            } else null
                                                        }
                                                        ScheduledSmsManager.removeEntry(context, prefs, entry.id, deleteAttachmentFiles = false)
                                                        if (inputs.isNotEmpty()) {
                                                            smsVM.sendMmsMessage(entry.address, entry.body, inputs, entry.subId) { err ->
                                                                entry.attachments.forEach { runCatching { java.io.File(it.filePath).delete() } }
                                                                Toast.makeText(
                                                                    context,
                                                                    err ?: com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Message sent"),
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        } else if (entry.body.isNotBlank()) {
                                                            smsVM.sendMessage(entry.address, entry.body, entry.subId) { success ->
                                                                Toast.makeText(
                                                                    context,
                                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(
                                                                        if (success) "Message sent" else "Failed to send message"
                                                                    ),
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        }
                                                    } else {
                                                        ScheduledSmsManager.removeEntry(context, prefs, entry.id)
                                                        smsVM.sendMessage(entry.address, entry.body, entry.subId) { success ->
                                                            if (success) {
                                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Message sent"), Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to send message"), Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                    refreshKey++
                                                },
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Send now"))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating bottom composer matching SmsChatScreen
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { floatingBottomHeightPx = it.height }
                    .padding(bottom = emojiComposerBottomPad)
                    .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp)
                    .drawSendBurstOverlay(sendBurstController)
            ) {
                // Pending Attachments Preview Strip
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
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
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
                                    pendingAttachments.add(
                                        MmsAttachmentInput(
                                            uri = Uri.fromFile(recordedFile),
                                            mimeType = "audio/mp4",
                                            fileName = recordedFile.name,
                                            sizeBytes = recordedFile.length()
                                        )
                                    )
                                    initiateScheduleSend()
                                } else {
                                    recordedFile?.let { runCatching { it.delete() } }
                                }
                            }
                        )
                    }
                }

                val bottomBarControlHeight = 58.dp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Floating Voice or Emoji Picker Button
                    if (showStt || replaceVoiceWithEmoji) {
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

                        val (voiceBtnBg, voiceBtnFg) = rememberSettingsBackButtonColors()
                        val effectiveBtnBg = if (replaceVoiceWithEmoji && showEmojiPicker) MaterialTheme.colorScheme.primaryContainer else voiceBtnBg
                        val effectiveBtnFg = if (replaceVoiceWithEmoji && showEmojiPicker) MaterialTheme.colorScheme.primary else voiceBtnFg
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
                                shadowElevation = 0.dp,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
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
                                    Icon(
                                        imageVector = when {
                                            replaceVoiceWithEmoji && showEmojiPicker -> Icons.Outlined.Keyboard
                                            replaceVoiceWithEmoji -> Icons.Outlined.EmojiEmotions
                                            else -> Icons.Default.Mic
                                        },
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

                    // Floating Text Box Pill
                    val isMultiLine = messageText.contains('\n')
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
                            shadowElevation = 0.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        ) {
                            val showPlusButton = showAttachButtonSetting && messageText.isEmpty()
                            val plusVisibleFraction by animateFloatAsState(
                                targetValue = if (showPlusButton) 1f else 0f,
                                animationSpec = tween(
                                    durationMillis = 520,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                ),
                                label = "schedPlusVisibleFraction"
                            )
                            val textBoxStartPad by animateDpAsState(
                                targetValue = if (showPlusButton) 8.dp else 18.dp,
                                animationSpec = tween(
                                    durationMillis = 520,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                ),
                                label = "schedTextBoxStartPad"
                            )
                            val plusRotation by animateFloatAsState(
                                targetValue = if (showAttachPanel) 45f else 0f,
                                animationSpec = tween(
                                    durationMillis = 360,
                                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                ),
                                label = "schedPlusRotation"
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = textBoxStartPad, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(44.dp * plusVisibleFraction)
                                        .height(40.dp)
                                        .clipToBounds(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (plusVisibleFraction > 0.01f) {
                                        Box(
                                            modifier = Modifier
                                                .requiredSize(40.dp)
                                                .clip(CircleShape)
                                                .graphicsLayer {
                                                    alpha = plusVisibleFraction
                                                    val s = 0.72f + 0.28f * plusVisibleFraction
                                                    scaleX = s
                                                    scaleY = s
                                                    rotationZ = plusRotation
                                                }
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
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                                val composerVisualTransformation = remember(customEmojiFontFamily) {
                                    CustomEmojiPackManager.emojiFontVisualTransformation(customEmojiFontFamily)
                                }
                                AnimatedTypingBasicTextField(
                                    value = messageText,
                                    onValueChange = { messageText = it },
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
                                            if (messageText.isEmpty()) {
                                                Text(
                                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Schedule message"),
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

                                // Dual-SIM Picker
                                if (sortedSims.size == 2) {
                                    Row(
                                        modifier = Modifier.padding(end = 6.dp, bottom = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        sortedSims.forEach { sim ->
                                            val isSelected = selectedSubId == sim.subscriptionId
                                            val slotNumber = (sim.simSlotIndex + 1).toString()
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (17f / 28f)).dp))
                                                    .background(
                                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                                        else Color.Transparent
                                                    )
                                                    .clickable {
                                                        selectedSubId = sim.subscriptionId
                                                        prefs.setInt("last_used_sms_sub_id", sim.subscriptionId)
                                                        if (address.isNotBlank()) {
                                                            prefs.setInt("last_used_sms_sub_id_$address", sim.subscriptionId)
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                SimCardIconWithNumber(
                                                    simSlotNumber = slotNumber,
                                                    tint = if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                                    isLarge = false
                                                )
                                            }
                                        }
                                    }
                                }

                                // Send button -> opens Date & Time picker to schedule
                                val canSend = messageText.isNotBlank() || pendingAttachments.isNotEmpty()
                                val sendBtnShape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (25f / 28f)).dp)
                                Surface(
                                    shape = sendBtnShape,
                                    color = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .trackSendBurstTarget(sendBurstController)
                                        .graphicsLayer {
                                            scaleX = sendButtonScale.value
                                            scaleY = sendButtonScale.value
                                        }
                                        .clip(sendBtnShape)
                                        .clickable(enabled = canSend) { initiateScheduleSend() }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Schedule send",
                                            tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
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
                            }
                        }
                    }
                }

                // Smoothly animated Attachment Panel below composer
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
                            }
                        )
                    }
                }

                // Smoothly animated Emoji Picker UI below composer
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
                                messageText += emoji
                            },
                            onBackspace = {
                                if (messageText.isNotEmpty()) {
                                    val bi = java.text.BreakIterator.getCharacterInstance()
                                    bi.setText(messageText)
                                    val end = bi.last()
                                    val prev = bi.previous()
                                    messageText = if (prev != java.text.BreakIterator.DONE && prev < end) {
                                        messageText.substring(0, prev)
                                    } else {
                                        messageText.dropLast(1)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // Recipient input dialog if ScheduledMessagesScreen was opened without a thread address
    if (showRecipientDialog) {
        AlertDialog(
            onDismissRequest = { showRecipientDialog = false },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Recipient")) },
            text = {
                OutlinedTextField(
                    value = targetRecipientInput,
                    onValueChange = { targetRecipientInput = it },
                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Phone number")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (targetRecipientInput.isBlank()) {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Enter a phone number"), Toast.LENGTH_SHORT).show()
                        } else {
                            showRecipientDialog = false
                            showScheduleDatePicker = true
                        }
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Next"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecipientDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    // Schedule DatePicker -> TimePicker (matches SmsChatScreen)
    if (showScheduleDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showScheduleDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedUtcMillis = scheduleDatePickerState.selectedDateMillis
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
                            showScheduleDatePicker = false
                            showScheduleTimePicker = true
                        } else {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Please select a date"), Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Next"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showScheduleDatePicker = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            colors = DatePickerDefaults.colors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {
            DatePicker(
                state = scheduleDatePickerState,
                showModeToggle = true
            )
        }
    }

    if (showScheduleTimePicker) {
        AlertDialog(
            onDismissRequest = {
                showScheduleTimePicker = false
                scheduledDateMillis = null
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val targetCal = Calendar.getInstance().apply {
                            if (scheduledDateMillis != null) {
                                timeInMillis = scheduledDateMillis!!
                            }
                            set(Calendar.HOUR_OF_DAY, scheduleTimePickerState.hour)
                            set(Calendar.MINUTE, scheduleTimePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        if (scheduledDateMillis == null && targetCal.timeInMillis <= System.currentTimeMillis()) {
                            targetCal.add(Calendar.DAY_OF_YEAR, 1)
                        }
                        if (targetCal.timeInMillis > System.currentTimeMillis()) {
                            finalizeSchedule(targetCal.timeInMillis)
                            showScheduleTimePicker = false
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
                        showScheduleTimePicker = false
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
                        state = scheduleTimePickerState,
                        colors = TimePickerDefaults.colors()
                    )
                }
            },
            shape = RoundedCornerShape(LocalCardCornerRadius.current),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }

    if (editingEntry != null) {
        val currentEditing = editingEntry!!
        AlertDialog(
            onDismissRequest = { editingEntry = null },
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit Scheduled Message"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedTextField(
                        value = editedBody,
                        onValueChange = { editedBody = it },
                        label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Message")) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 6,
                        shape = RoundedCornerShape(16.dp)
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Scheduled for"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val formattedDateTime = remember(editedTime) {
                                SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a", Locale.getDefault()).format(Date(editedTime))
                            }
                            Text(
                                text = formattedDateTime,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showEditDatePicker = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Change date"), style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { showEditTimePicker = true },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Change time"), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editedBody.isBlank()) {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Message cannot be empty"), Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (editedTime <= System.currentTimeMillis()) {
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Scheduled time must be in the future"), Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        val updated = currentEditing.copy(
                            body = editedBody.trim(),
                            scheduledTime = editedTime
                        )
                        ScheduledSmsManager.updateEntry(context, prefs, updated)
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Scheduled message updated"), Toast.LENGTH_SHORT).show()
                        editingEntry = null
                        refreshKey++
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Save"))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEntry = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    if (showEditDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showEditDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedUtcMillis = datePickerState.selectedDateMillis
                        if (selectedUtcMillis != null) {
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = selectedUtcMillis
                            }
                            val currentCal = Calendar.getInstance().apply {
                                timeInMillis = if (editedTime > 0) editedTime else System.currentTimeMillis()
                            }
                            val newCal = Calendar.getInstance().apply {
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                                set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                                set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            editedTime = newCal.timeInMillis
                        }
                        showEditDatePicker = false
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("OK"), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDatePicker = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            },
            shape = RoundedCornerShape(28.dp),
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

    if (showEditTimePicker) {
        AlertDialog(
            onDismissRequest = { showEditTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val currentCal = Calendar.getInstance().apply {
                            timeInMillis = if (editedTime > 0) editedTime else System.currentTimeMillis()
                        }
                        val newCal = Calendar.getInstance().apply {
                            set(Calendar.YEAR, currentCal.get(Calendar.YEAR))
                            set(Calendar.MONTH, currentCal.get(Calendar.MONTH))
                            set(Calendar.DAY_OF_MONTH, currentCal.get(Calendar.DAY_OF_MONTH))
                            set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                            set(Calendar.MINUTE, timePickerState.minute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        editedTime = newCal.timeInMillis
                        showEditTimePicker = false
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("OK"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTimePicker = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            },
            text = {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            selectorColor = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    )
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}
