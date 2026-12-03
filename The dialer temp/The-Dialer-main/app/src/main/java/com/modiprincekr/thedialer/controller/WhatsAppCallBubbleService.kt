package com.modiprincekr.thedialer.controller

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.AudioManager
import android.media.MediaRecorder
import android.media.MediaScannerConnection
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.view.theme.Rivo4Theme
import kotlinx.coroutines.*
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WhatsAppCallBubbleService : Service() {

    companion object {
        const val ACTION_SHOW_WHATSAPP_BUBBLE = "com.modiprincekr.thedialer.ACTION_SHOW_WHATSAPP_BUBBLE"
        const val ACTION_TEST_SHOW_WHATSAPP_BUBBLE = "com.modiprincekr.thedialer.ACTION_TEST_SHOW_WHATSAPP_BUBBLE"
        const val ACTION_HIDE_WHATSAPP_BUBBLE = "com.modiprincekr.thedialer.ACTION_HIDE_WHATSAPP_BUBBLE"
        const val ACTION_START_VIDEO_RECORDING = "com.modiprincekr.thedialer.ACTION_START_VIDEO_RECORDING"
        const val ACTION_STOP_VIDEO_RECORDING = "com.modiprincekr.thedialer.ACTION_STOP_VIDEO_RECORDING"

        const val EXTRA_CALLER_NAME = "caller_name"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_RESULT_DATA = "result_data"

        private const val CHANNEL_ID = "wa_call_bubble_channel"
        private const val NOTIF_ID = 9182
    }

    private lateinit var wm: WindowManager
    private var bubbleView: ComposeView? = null
    private val lifecycleOwner = ServiceLifecycleOwner()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val callerNameState = mutableStateOf("WhatsApp Call")
    private val isExpandedState = mutableStateOf(false)
    private val isVoiceRecordingState = mutableStateOf(false)
    private val isVideoRecordingState = mutableStateOf(false)
    private val elapsedSecondsState = mutableStateOf(0)
    private var isTestMode = false

    private var timerJob: Job? = null

    // Video recording components
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var mediaRecorder: MediaRecorder? = null
    private var mixedRecorder: WhatsAppVideoAudioRecorder? = null
    private var currentVideoFile: File? = null

    private val bubbleParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        x = 24
        y = 360
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        lifecycleOwner.onCreate()
        createNotificationChannel()
        ensureForegroundService()

        // Observe voice recording state from AppFeatures
        scope.launch {
            AppFeatures.isCurrentlyRecordingFlow().collect { active ->
                isVoiceRecordingState.value = active
                updateTimerState()
            }
        }
    }

    private fun ensureForegroundService(includeMediaProjection: Boolean = isVideoRecordingState.value) {
        try {
            val notif = buildForegroundNotification()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val hasMicPerm = ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    if (includeMediaProjection) {
                        var t = ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                        if (hasMicPerm) {
                            t = t or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                        }
                        t
                    } else {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    }
                } else {
                    if (includeMediaProjection) {
                        var t = ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
                        if (hasMicPerm) {
                            t = t or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
                        }
                        t
                    } else {
                        0
                    }
                }
                startForeground(NOTIF_ID, notif, type)
            } else {
                startForeground(NOTIF_ID, notif)
            }
        } catch (_: Exception) {}
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "WhatsApp Call Assistant",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows floating recording bubble during WhatsApp calls"
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("WhatsApp Call Assistant")
            .setContentText("Call recording bubble active")
            .setSmallIcon(android.R.drawable.ic_menu_call)
            .setOngoing(true)
            .build()
    }

    private fun getSavedPosition(): Pair<Int, Int> {
        val prefs = PreferenceManager(this)
        val displayMetrics = resources.displayMetrics
        val screenW = displayMetrics.widthPixels
        val screenH = displayMetrics.heightPixels

        val defaultX = 24
        val defaultY = 360

        val rawX = prefs.getInt(PreferenceManager.KEY_WA_CALL_BUBBLE_POS_X, defaultX)
        val rawY = prefs.getInt(PreferenceManager.KEY_WA_CALL_BUBBLE_POS_Y, defaultY)

        val clampedX = rawX.coerceIn(0, (screenW - 120).coerceAtLeast(0))
        val clampedY = rawY.coerceIn(0, (screenH - 120).coerceAtLeast(0))
        return Pair(clampedX, clampedY)
    }

    private fun savePosition(x: Int, y: Int) {
        val prefs = PreferenceManager(this)
        prefs.setInt(PreferenceManager.KEY_WA_CALL_BUBBLE_POS_X, x)
        prefs.setInt(PreferenceManager.KEY_WA_CALL_BUBBLE_POS_Y, y)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: ACTION_SHOW_WHATSAPP_BUBBLE
        when (action) {
            ACTION_HIDE_WHATSAPP_BUBBLE -> {
                cleanupAndStop()
                return START_NOT_STICKY
            }
            ACTION_START_VIDEO_RECORDING -> {
                val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
                val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent?.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent?.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                if (resultCode != 0 && data != null) {
                    // Android 14–17 requirement: promote foreground service with MEDIA_PROJECTION type
                    // BEFORE calling MediaProjectionManager.getMediaProjection(resultCode, data).
                    ensureForegroundService(includeMediaProjection = true)
                    startVideoRecordingInternal(resultCode, data)
                }
            }
            ACTION_STOP_VIDEO_RECORDING -> {
                stopVideoRecordingInternal()
            }
            ACTION_SHOW_WHATSAPP_BUBBLE, ACTION_TEST_SHOW_WHATSAPP_BUBBLE -> {
                isTestMode = (action == ACTION_TEST_SHOW_WHATSAPP_BUBBLE)
                ensureForegroundService()
                val caller = intent?.getStringExtra(EXTRA_CALLER_NAME)
                if (!caller.isNullOrBlank()) {
                    callerNameState.value = caller
                }
                if (isTestMode) {
                    audioPollerJob?.cancel()
                    audioPollerJob = null
                }
                if (bubbleView == null) {
                    if (Settings.canDrawOverlays(this)) {
                        createBubble()
                    } else {
                        stopSelf()
                        return START_NOT_STICKY
                    }
                } else if (!isTestMode) {
                    startAudioManagerObservation()
                }
            }
        }
        return START_STICKY
    }

    private fun createBubble() {
        val (savedX, savedY) = getSavedPosition()
        bubbleParams.x = savedX
        bubbleParams.y = savedY

        val cv = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                Rivo4Theme {
                    WhatsAppBubbleContent(
                        callerName = callerNameState.value,
                        isExpanded = isExpandedState.value,
                        isVoiceRecording = isVoiceRecordingState.value,
                        isVideoRecording = isVideoRecordingState.value,
                        elapsedSeconds = elapsedSecondsState.value,
                        onToggleExpand = { isExpandedState.value = !isExpandedState.value },
                        onStartVoiceRecord = { startVoiceRecording() },
                        onStartVideoRecord = { startVideoRecordPrompt() },
                        onStopRecording = {
                            if (isVideoRecordingState.value) {
                                stopVideoRecordingInternal()
                            }
                            if (isVoiceRecordingState.value) {
                                stopVoiceRecording()
                            }
                        },
                        onDismiss = { cleanupAndStop() }
                    )
                }
            }
        }
        bubbleView = cv
        try {
            wm.addView(cv, bubbleParams)
            if (!isTestMode) {
                startAudioManagerObservation()
            }
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun updateTimerState() {
        val isRecording = isVoiceRecordingState.value || isVideoRecordingState.value
        if (isRecording && timerJob == null) {
            elapsedSecondsState.value = 0
            timerJob = scope.launch {
                while (isActive) {
                    delay(1000)
                    elapsedSecondsState.value += 1
                }
            }
        } else if (!isRecording) {
            timerJob?.cancel()
            timerJob = null
            elapsedSecondsState.value = 0
        }
    }

    private fun startVoiceRecording() {
        val label = callerNameState.value.takeIf { it.isNotBlank() && it != "Test WhatsApp Call" } ?: "WhatsApp_Call"
        AppFeatures.startVoiceRecording(this, label)
        Toast.makeText(this, "Recording WhatsApp voice call -> Music/TheDialer/CallRecordings", Toast.LENGTH_SHORT).show()
    }

    private fun stopVoiceRecording() {
        AppFeatures.stopVoiceRecording(this)
        Toast.makeText(this, "Saved voice recording to Call Recordings", Toast.LENGTH_LONG).show()
    }

    private fun startVideoRecordPrompt() {
        val promptIntent = Intent(this, WhatsAppVideoRecordPromptActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(promptIntent)
    }

    private fun startVideoRecordingInternal(resultCode: Int, data: Intent) {
        if (isVideoRecordingState.value) return
        try {
            // Ensure foreground service has FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION before getMediaProjection
            ensureForegroundService(includeMediaProjection = true)
            val mpm = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager ?: return
            val projection = mpm.getMediaProjection(resultCode, data) ?: return
            mediaProjection = projection
            isVideoRecordingState.value = true

            val outputDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                "TheDialer/WhatsAppCalls"
            ).apply {
                if (!exists()) mkdirs()
            }
            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val videoFile = File(outputDir, "WA_Video_$timeStamp.mp4")
            currentVideoFile = videoFile

            // Primary: Mixed MediaProjection internal call playback audio + MIC via MediaCodec/MediaMuxer
            val mixed = WhatsAppVideoAudioRecorder(this, projection, videoFile)
            if (mixed.start()) {
                mixedRecorder = mixed
                updateTimerState()
                Toast.makeText(this, "Recording WhatsApp Video + Call Audio...", Toast.LENGTH_SHORT).show()
                return
            }

            // Fallback: Standard MediaRecorder (MIC + Screen) when hardware codec muxing is unavailable
            val displayMetrics = resources.displayMetrics
            val width = (displayMetrics.widthPixels / 2) * 2
            val height = (displayMetrics.heightPixels / 2) * 2
            val dpi = displayMetrics.densityDpi

            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            try {
                recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            } catch (_: Exception) {}

            recorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setOutputFile(videoFile.absolutePath)
            recorder.setVideoSize(width, height)
            recorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
            try {
                recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            } catch (_: Exception) {}
            recorder.setVideoEncodingBitRate(6_000_000)
            recorder.setVideoFrameRate(30)
            recorder.prepare()

            virtualDisplay = projection.createVirtualDisplay(
                "WhatsAppScreenRecording",
                width, height, dpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                recorder.surface, null, null
            )

            recorder.start()
            mediaRecorder = recorder
            updateTimerState()
            Toast.makeText(this, "Recording WhatsApp Video + Audio...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            isVideoRecordingState.value = false
            Toast.makeText(this, "Failed to start video recording: ${e.message}", Toast.LENGTH_LONG).show()
            stopVideoRecordingInternal()
        }
    }

    private fun stopVideoRecordingInternal() {
        if (!isVideoRecordingState.value && mediaRecorder == null && mixedRecorder == null) return
        try {
            mixedRecorder?.stop()
        } catch (_: Exception) {}
        mixedRecorder = null

        try {
            mediaRecorder?.stop()
        } catch (_: Exception) {}
        try {
            mediaRecorder?.reset()
            mediaRecorder?.release()
        } catch (_: Exception) {}
        mediaRecorder = null

        try {
            virtualDisplay?.release()
        } catch (_: Exception) {}
        virtualDisplay = null

        try {
            mediaProjection?.stop()
        } catch (_: Exception) {}
        mediaProjection = null

        isVideoRecordingState.value = false
        updateTimerState()
        ensureForegroundService()

        val savedFile = currentVideoFile
        currentVideoFile = null
        if (savedFile != null) {
            try {
                MediaScannerConnection.scanFile(this, arrayOf(savedFile.absolutePath), arrayOf("video/mp4"), null)
            } catch (_: Exception) {}
            Toast.makeText(
                this,
                "Saved to Movies/TheDialer/WhatsAppCalls/${savedFile.name}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private var audioPollerJob: Job? = null

    private fun startAudioManagerObservation() {
        audioPollerJob?.cancel()
        audioPollerJob = scope.launch(Dispatchers.Default) {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return@launch
            var normalModeCount = 0
            while (isActive) {
                delay(2000)
                val mode = audioManager.mode
                if (mode != AudioManager.MODE_IN_COMMUNICATION && mode != AudioManager.MODE_IN_CALL) {
                    normalModeCount++
                    if (normalModeCount >= 2 && !isVideoRecordingState.value && !isVoiceRecordingState.value) {
                        withContext(Dispatchers.Main) {
                            cleanupAndStop()
                        }
                        break
                    }
                } else {
                    normalModeCount = 0
                }
            }
        }
    }

    private fun cleanupAndStop() {
        audioPollerJob?.cancel()
        audioPollerJob = null
        if (isVideoRecordingState.value) {
            stopVideoRecordingInternal()
        }
        timerJob?.cancel()
        timerJob = null
        if (bubbleView != null) {
            try {
                wm.removeView(bubbleView)
            } catch (_: Exception) {}
            bubbleView = null
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        cleanupAndStop()
        lifecycleOwner.onDestroy()
        scope.cancel()
        super.onDestroy()
    }

    @Composable
    private fun WhatsAppBubbleContent(
        callerName: String,
        isExpanded: Boolean,
        isVoiceRecording: Boolean,
        isVideoRecording: Boolean,
        elapsedSeconds: Int,
        onToggleExpand: () -> Unit,
        onStartVoiceRecord: () -> Unit,
        onStartVideoRecord: () -> Unit,
        onStopRecording: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val isRecording = isVoiceRecording || isVideoRecording
        val waGreen = Color(0xFF25D366)
        val waDarkGreen = Color(0xFF075E54)
        val recordRed = Color(0xFFE53935)

        val pulseTransition = rememberInfiniteTransition(label = "pulse")
        val pulseAlpha by pulseTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(
                animation = tween(750, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "circlePulseAlpha"
        )

        val minutes = elapsedSeconds / 60
        val seconds = elapsedSeconds % 60
        val timerString = String.format(Locale.US, "%02d:%02d", minutes, seconds)

        val density = LocalDensity.current
        val haptic = LocalHapticFeedback.current
        val bubbleSizeDp = 56.dp
        val bubbleSizePx = with(density) { bubbleSizeDp.toPx() }
        val dm = resources.displayMetrics

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.wrapContentSize()
        ) {
            // Sleek 56.dp Circular Drag Handle & Tap Target (drag gesture isolated exclusively here)
            Surface(
                shape = CircleShape,
                color = if (isRecording) recordRed.copy(alpha = pulseAlpha) else waGreen,
                shadowElevation = 8.dp,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = Color.White.copy(alpha = if (isRecording) 0.75f else 0.45f)
                ),
                modifier = Modifier
                    .size(bubbleSizeDp)
                    .clip(CircleShape)
                    .pointerInput(isRecording) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val grabX = down.position.x
                            val grabY = down.position.y
                            var dragged = false
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!dragged && (change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                    dragged = true
                                }
                                if (dragged) {
                                    change.consume()
                                    val maxX = (dm.widthPixels - bubbleSizePx.roundToInt()).coerceAtLeast(0)
                                    val maxY = (dm.heightPixels - bubbleSizePx.roundToInt()).coerceAtLeast(0)
                                    bubbleParams.x = (bubbleParams.x + change.position.x - grabX).roundToInt().coerceIn(0, maxX)
                                    bubbleParams.y = (bubbleParams.y + change.position.y - grabY).roundToInt().coerceAtLeast(0).coerceAtMost(maxY)
                                    try {
                                        bubbleView?.let { wm.updateViewLayout(it, bubbleParams) }
                                    } catch (_: Exception) {}
                                }
                                if (!change.pressed) {
                                    if (dragged) {
                                        savePosition(bubbleParams.x, bubbleParams.y)
                                    } else {
                                        change.consume()
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (isRecording) {
                                            onStopRecording()
                                        } else {
                                            onToggleExpand()
                                        }
                                    }
                                    break
                                }
                            }
                        }
                    }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Stop,
                                contentDescription = "Stop Recording",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = timerString,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "WhatsApp Call Bubble",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Expandable Floating Pill Menu (no drag pointerInput here — taps respond immediately!)
            AnimatedVisibility(
                visible = isExpanded && !isRecording,
                enter = fadeIn(tween(180)) + expandHorizontally(tween(200)),
                exit = fadeOut(tween(140)) + shrinkHorizontally(tween(160))
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, waGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val voiceInteraction = remember { MutableInteractionSource() }
                        val voicePressed by voiceInteraction.collectIsPressedAsState()
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartVoiceRecord()
                                onToggleExpand()
                            },
                            interactionSource = voiceInteraction,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .height(36.dp)
                                .graphicsLayer {
                                    val s = if (voicePressed) 0.94f else 1f
                                    scaleX = s
                                    scaleY = s
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Record Voice",
                                    tint = waDarkGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Voice", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }

                        val videoInteraction = remember { MutableInteractionSource() }
                        val videoPressed by videoInteraction.collectIsPressedAsState()
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onStartVideoRecord()
                                onToggleExpand()
                            },
                            interactionSource = videoInteraction,
                            shape = CircleShape,
                            color = waGreen,
                            modifier = Modifier
                                .height(36.dp)
                                .graphicsLayer {
                                    val s = if (videoPressed) 0.94f else 1f
                                    scaleX = s
                                    scaleY = s
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Videocam,
                                    contentDescription = "Record Video and Audio",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("Video + Audio", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                            }
                        }

                        val closeInteraction = remember { MutableInteractionSource() }
                        val closePressed by closeInteraction.collectIsPressedAsState()
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDismiss()
                            },
                            interactionSource = closeInteraction,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    val s = if (closePressed) 0.9f else 1f
                                    scaleX = s
                                    scaleY = s
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close Bubble",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
