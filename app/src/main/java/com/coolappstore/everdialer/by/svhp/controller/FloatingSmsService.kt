package com.coolappstore.everdialer.by.svhp.controller

import android.Manifest
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.PixelFormat
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.KeyEvent
import android.webkit.MimeTypeMap
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.ViewCompositionStrategy
import android.view.HapticFeedbackConstants
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.telephony.SubscriptionInfo
import android.telephony.SubscriptionManager
import android.widget.Toast
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.coolappstore.everdialer.by.svhp.MainActivity
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.controller.sms.SmsEventBus
import com.coolappstore.everdialer.by.svhp.controller.util.ContextMenuPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiFontFamily
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiImageMap
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiInlineContent
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsChatCustomizationManager
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.modal.data.MmsPart
import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ISmsRepository
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingBasicTextField
import com.coolappstore.everdialer.by.svhp.view.components.ChatVoiceMessagePlayer
import com.coolappstore.everdialer.by.svhp.view.components.FloatingDualSimPill
import com.coolappstore.everdialer.by.svhp.view.components.LocalAvatarDisplayConfig
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenuItem
import com.coolappstore.everdialer.by.svhp.view.components.SimSlotBadge
import com.coolappstore.everdialer.by.svhp.view.components.SmsAttachmentPanel
import com.coolappstore.everdialer.by.svhp.view.components.SmsEmojiPicker
import com.coolappstore.everdialer.by.svhp.view.components.VoiceRecorderPill
import com.coolappstore.everdialer.by.svhp.view.components.deleteGraphemeAtCursor
import com.coolappstore.everdialer.by.svhp.view.components.drawSendBurstOverlay
import com.coolappstore.everdialer.by.svhp.view.components.insertTextAtCursor
import com.coolappstore.everdialer.by.svhp.view.components.rememberAvatarDisplayConfig
import com.coolappstore.everdialer.by.svhp.view.components.rememberSendButtonBurstController
import com.coolappstore.everdialer.by.svhp.view.components.resolveRivoAvatarShapeAndSpin
import com.coolappstore.everdialer.by.svhp.view.components.trackSendBurstTarget
import com.coolappstore.everdialer.by.svhp.view.screen.ModernSpeechBubbleShape
import com.coolappstore.everdialer.by.svhp.view.screen.WindowsPhoneBubbleShape
import com.coolappstore.everdialer.by.svhp.view.screen.softDropShadow
import com.coolappstore.everdialer.by.svhp.view.theme.Rivo4Theme
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalDisableAvatarRotation
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive
import kotlinx.coroutines.*
import org.koin.core.context.GlobalContext
import java.text.BreakIterator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class FloatingBubbleData(
    val threadId: Long,
    val address: String,
    val contactName: String?,
    val photoUri: String?
)

class FloatingSmsService : Service() {

    private lateinit var wm: WindowManager
    private val activeBubbles = mutableListOf<BubbleHolder>()
    private var chatView: View? = null
    private var chatOverlayBackHandler: (() -> Unit)? = null
    private val lifecycleOwner = ServiceLifecycleOwner()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private class BubbleHolder(
        val data: FloatingBubbleData,
        val view: ComposeView,
        val params: WindowManager.LayoutParams,
        val setBubbleVisible: (Boolean) -> Unit
    )

    private val chatParams = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            fitInsetsTypes = 0
            fitInsetsSides = 0
        }
    }

    companion object {
        const val EXTRA_THREAD_ID = "thread_id"
        const val EXTRA_ADDRESS = "address"
        const val EXTRA_CONTACT_NAME = "contact_name"
        const val EXTRA_PHOTO_URI = "photo_uri"

        const val EXTRA_THREAD_IDS = "thread_ids"
        const val EXTRA_ADDRESSES = "addresses"
        const val EXTRA_CONTACT_NAMES = "contact_names"
        const val EXTRA_PHOTO_URIS = "photo_uris"

        fun start(context: Context, items: List<FloatingBubbleData>) {
            if (items.isEmpty()) return
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, FloatingSmsService::class.java).apply {
                val tids = items.map { it.threadId }.toLongArray()
                val addrs = ArrayList(items.map { it.address })
                val names = ArrayList(items.map { it.contactName ?: "" })
                val photos = ArrayList(items.map { it.photoUri ?: "" })
                putExtra(EXTRA_THREAD_IDS, tids)
                putStringArrayListExtra(EXTRA_ADDRESSES, addrs)
                putStringArrayListExtra(EXTRA_CONTACT_NAMES, names)
                putStringArrayListExtra(EXTRA_PHOTO_URIS, photos)
            }
            try {
                context.startService(intent)
            } catch (_: Throwable) {}
        }

        fun start(context: Context, threadId: Long, address: String, contactName: String? = null, photoUri: String? = null) {
            start(context, listOf(FloatingBubbleData(threadId, address, contactName, photoUri)))
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, FloatingSmsService::class.java))
        }

        @Volatile
        var currentOpenData: FloatingBubbleData? = null
            internal set

        fun isChatOpenFor(incomingAddress: String, incomingThreadId: Long): Boolean {
            val current = currentOpenData ?: return false
            if (incomingThreadId > 0 && current.threadId > 0 && current.threadId == incomingThreadId) {
                return true
            }
            val curAddr = current.address.trim()
            val incAddr = incomingAddress.trim()
            if (curAddr.isNotBlank() && incAddr.isNotBlank()) {
                if (curAddr.equals(incAddr, ignoreCase = true)) {
                    return true
                }
                try {
                    if (android.telephony.PhoneNumberUtils.compare(incAddr, curAddr)) {
                        return true
                    }
                } catch (_: Throwable) {}
                val cleanInc = incAddr.filter { it.isDigit() }
                val cleanCur = curAddr.filter { it.isDigit() }
                if (cleanInc.isNotEmpty() && cleanCur.isNotEmpty()) {
                    if (cleanInc == cleanCur ||
                        (cleanInc.length >= 7 && cleanCur.length >= 7 && cleanInc.takeLast(7) == cleanCur.takeLast(7))
                    ) {
                        return true
                    }
                }
            }
            return false
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        lifecycleOwner.onCreate()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val items = mutableListOf<FloatingBubbleData>()
        val multiThreadIds = intent?.getLongArrayExtra(EXTRA_THREAD_IDS)
        val multiAddresses = intent?.getStringArrayListExtra(EXTRA_ADDRESSES)
        val multiNames = intent?.getStringArrayListExtra(EXTRA_CONTACT_NAMES)
        val multiPhotos = intent?.getStringArrayListExtra(EXTRA_PHOTO_URIS)

        if (multiThreadIds != null && multiThreadIds.isNotEmpty()) {
            for (i in multiThreadIds.indices) {
                val tid = multiThreadIds[i]
                val addr = multiAddresses?.getOrNull(i).orEmpty()
                val name = multiNames?.getOrNull(i)?.takeIf { it.isNotBlank() }
                val photo = multiPhotos?.getOrNull(i)?.takeIf { it.isNotBlank() }
                items.add(FloatingBubbleData(tid, addr, name, photo))
            }
        } else {
            val tid = intent?.getLongExtra(EXTRA_THREAD_ID, -1L) ?: -1L
            val addr = intent?.getStringExtra(EXTRA_ADDRESS).orEmpty()
            val name = intent?.getStringExtra(EXTRA_CONTACT_NAME)
            val photo = intent?.getStringExtra(EXTRA_PHOTO_URI)
            if (tid > 0 || addr.isNotBlank()) {
                items.add(FloatingBubbleData(tid, addr, name, photo))
            }
        }

        for (item in items) {
            addBubble(item)
        }

        return START_NOT_STICKY
    }

    private fun removeBubble(holder: BubbleHolder) {
        try { wm.removeViewImmediate(holder.view) } catch (_: Exception) {}
        activeBubbles.remove(holder)
        if (activeBubbles.isEmpty()) {
            stopSelf()
        }
    }

    private fun addBubble(item: FloatingBubbleData) {
        val existing = activeBubbles.find {
            (item.threadId > 0 && it.data.threadId == item.threadId) ||
                (item.address.isNotBlank() && it.data.address.isNotBlank() &&
                    (it.data.address.equals(item.address, ignoreCase = true) ||
                        android.telephony.PhoneNumberUtils.compare(it.data.address, item.address)))
        }
        if (existing != null) {
            if (chatView == null) {
                existing.view.visibility = View.VISIBLE
                existing.setBubbleVisible(true)
            }
            return
        }

        val idx = activeBubbles.size
        val params = WindowManager.LayoutParams(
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
            y = 200 + (idx * 200) % 1100
        }

        val holderRef = arrayOfNulls<BubbleHolder>(1)
        val shouldShowNow = chatView == null
        val isBubbleVisibleState = mutableStateOf(shouldShowNow)

        val cv = ComposeView(this).apply {
            visibility = if (shouldShowNow) View.VISIBLE else View.GONE
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                Rivo4Theme {
                    ProvideFloatingSmsThemeLocals {
                        val density = LocalDensity.current
                        val bubbleRadiusPx = with(density) { 38.dp.roundToPx() }
                        FloatingSmsBubbleUI(
                            name = item.contactName ?: item.address,
                            photoUri = item.photoUri,
                            params = params,
                            view = this,
                            isVisible = isBubbleVisibleState.value,
                            onTap = {
                                val centerX = params.x + bubbleRadiusPx
                                val centerY = params.y + bubbleRadiusPx
                                scope.launch {
                                    activeBubbles.forEach { it.setBubbleVisible(false) }
                                    delay(180)
                                    showChatWindow(item, centerX, centerY)
                                }
                            },
                            onDismiss = {
                                holderRef[0]?.let { removeBubble(it) }
                            }
                        )
                    }
                }
            }
        }
        val holder = BubbleHolder(item, cv, params) { visible ->
            isBubbleVisibleState.value = visible
        }
        holderRef[0] = holder
        activeBubbles.add(holder)
        try {
            wm.addView(cv, params)
        } catch (_: Exception) {
            activeBubbles.remove(holder)
            if (activeBubbles.isEmpty()) stopSelf()
        }
    }

    private class FloatingChatContainerView(
        context: Context,
        private val onBackPress: () -> Unit
    ) : android.widget.FrameLayout(context) {
        override fun dispatchKeyEvent(event: KeyEvent): Boolean {
            if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                if (event.action == KeyEvent.ACTION_UP) {
                    onBackPress()
                }
                return true
            }
            return super.dispatchKeyEvent(event)
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                try {
                    findOnBackInvokedDispatcher()?.registerOnBackInvokedCallback(
                        android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT
                    ) {
                        onBackPress()
                    }
                } catch (_: Throwable) {}
            }
        }
    }

    @Composable
    private fun DismissPill(visible: Boolean, onDismiss: () -> Unit) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(160)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut(tween(120)) + scaleOut(tween(120))
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .clickable { onDismiss() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Dismiss"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    }

    @Composable
    private fun FloatingSmsBubbleUI(
        name: String,
        photoUri: String?,
        params: WindowManager.LayoutParams,
        view: View,
        isVisible: Boolean,
        onTap: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val density = LocalDensity.current
        val config = LocalConfiguration.current
        val screenWidthPx = with(density) { config.screenWidthDp.dp.toPx().toInt() }
        val screenHeightPx = with(density) { config.screenHeightDp.dp.toPx().toInt() }
        val bubbleContainerDp = 76.dp
        val bubbleAvatarDp = 56.dp
        val bubbleSizePx = with(density) { bubbleContainerDp.roundToPx() }
        val maxX = (screenWidthPx - bubbleSizePx).coerceAtLeast(0)
        val maxY = (screenHeightPx - bubbleSizePx).coerceAtLeast(0)

        var showDismissOption by remember { mutableStateOf(false) }

        val animScale by animateFloatAsState(
            targetValue = if (isVisible) 1f else 0f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
            label = "smsBubbleScale"
        )
        val animAlpha by animateFloatAsState(
            targetValue = if (isVisible) 1f else 0f,
            animationSpec = tween(180, easing = FastOutSlowInEasing),
            label = "smsBubbleAlpha"
        )

        val pressSource = remember { MutableInteractionSource() }
        val isPressed by pressSource.collectIsPressedAsState()
        val pressScale by animateFloatAsState(
            targetValue = if (isPressed) 0.88f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "smsBubblePress"
        )

        val showAbove = params.y >= with(density) { 80.dp.roundToPx() }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .wrapContentSize()
                .graphicsLayer {
                    scaleX = animScale
                    scaleY = animScale
                    alpha = animAlpha
                }
        ) {
            if (showAbove) {
                DismissPill(
                    visible = showDismissOption,
                    onDismiss = onDismiss
                )
            }

            Box(
                modifier = Modifier
                    .size(bubbleContainerDp)
                    .graphicsLayer(scaleX = pressScale, scaleY = pressScale)
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downPos = down.position
                            var isDrag = false
                            var isLongPress = false
                            var currentChange = down

                            try {
                                withTimeout(viewConfiguration.longPressTimeoutMillis) {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        currentChange = change
                                        if (!change.pressed) {
                                            break
                                        }
                                        if ((change.position - downPos).getDistance() > viewConfiguration.touchSlop) {
                                            isDrag = true
                                            break
                                        }
                                    }
                                }
                            } catch (_: PointerEventTimeoutCancellationException) {
                                isLongPress = true
                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                showDismissOption = !showDismissOption
                            }

                            if (isDrag) {
                                showDismissOption = false
                                while (currentChange.pressed) {
                                    val delta = currentChange.position - currentChange.previousPosition
                                    currentChange.consume()
                                    params.x = (params.x + delta.x.toInt()).coerceIn(0, maxX)
                                    params.y = (params.y + delta.y.toInt()).coerceIn(0, maxY)
                                    try {
                                        wm.updateViewLayout(view, params)
                                    } catch (_: Exception) {}

                                    val event = awaitPointerEvent()
                                    currentChange = event.changes.firstOrNull { it.id == down.id } ?: break
                                }
                            } else if (isLongPress) {
                                while (currentChange.pressed) {
                                    val event = awaitPointerEvent()
                                    val nextChange = event.changes.firstOrNull { it.id == down.id } ?: break
                                    currentChange = nextChange
                                    if ((nextChange.position - downPos).getDistance() > viewConfiguration.touchSlop) {
                                        val delta = nextChange.position - nextChange.previousPosition
                                        nextChange.consume()
                                        params.x = (params.x + delta.x.toInt()).coerceIn(0, maxX)
                                        params.y = (params.y + delta.y.toInt()).coerceIn(0, maxY)
                                        try {
                                            wm.updateViewLayout(view, params)
                                        } catch (_: Exception) {}
                                    }
                                }
                            } else {
                                showDismissOption = false
                                onTap()
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val localAvatarConfig = LocalAvatarDisplayConfig.current
                val disableRotation = LocalDisableAvatarRotation.current
                val rotationProvider = LocalPfpRotationAngle.current
                val isExpressive = isMaterialExpressive()
                val isDarkSurface = androidx.core.graphics.ColorUtils.calculateLuminance(
                    MaterialTheme.colorScheme.surface.toArgb()
                ) < 0.5
                val pfpShapeKey = localAvatarConfig?.pfpShapeKey ?: "circle"
                val animatePfpShape = localAvatarConfig?.animatePfpShape ?: false
                val (resolvedAvatarShape, shouldAnimateAvatar) = remember(
                    name,
                    photoUri,
                    pfpShapeKey,
                    animatePfpShape,
                    disableRotation,
                    isExpressive
                ) {
                    resolveRivoAvatarShapeAndSpin(
                        name = name,
                        photoUri = photoUri,
                        pfpShapeKey = pfpShapeKey,
                        animatePfpShape = animatePfpShape,
                        disableRotation = disableRotation,
                        isExpressive = isExpressive,
                        size = bubbleAvatarDp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(bubbleAvatarDp)
                        .softDropShadow(
                            shape = resolvedAvatarShape,
                            elevation = 8.dp,
                            isDark = isDarkSurface,
                            alphaMultiplier = 1.2f,
                            rotationDegrees = if (shouldAnimateAvatar) rotationProvider else null
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    RivoAvatar(
                        name = name,
                        photoUri = photoUri,
                        obeySolidIcons = false,
                        size = bubbleAvatarDp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (!showAbove) {
                DismissPill(
                    visible = showDismissOption,
                    onDismiss = onDismiss
                )
            }
        }
    }

    private fun showChatWindow(item: FloatingBubbleData, bubbleCenterX: Int, bubbleCenterY: Int) {
        if (chatView != null) return
        currentOpenData = item
        activeBubbles.forEach { it.view.visibility = View.GONE }

        val container = FloatingChatContainerView(this) {
            chatOverlayBackHandler?.invoke()
        }.apply {
            isFocusable = true
            isFocusableInTouchMode = true
            systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
        }

        val cv = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setContent {
                Rivo4Theme {
                    ProvideFloatingSmsThemeLocals {
                        FloatingChatOverlay(
                            threadId = item.threadId,
                            address = item.address,
                            contactName = item.contactName,
                            photoUri = item.photoUri,
                            bubbleCenterX = bubbleCenterX,
                            bubbleCenterY = bubbleCenterY,
                            registerBackHandler = { handler ->
                                chatOverlayBackHandler = handler
                            },
                            onHide = {
                                chatOverlayBackHandler = null
                                dismissChatWindow(minimize = true)
                            },
                            onDismiss = {
                                chatOverlayBackHandler = null
                                dismissChatWindow(minimize = false)
                            },
                            onOpenFullApp = {
                                chatOverlayBackHandler = null
                                FloatingSmsHelperBridge.onOverlaySuspend = null
                                val useSeparateSmsApp = PreferenceManager(this@FloatingSmsService)
                                    .getBoolean(PreferenceManager.KEY_SMS_SEPARATE_APP, PreferenceManager.DEFAULT_SMS_SEPARATE_APP)
                                val targetClass = if (useSeparateSmsApp) {
                                    com.coolappstore.everdialer.by.svhp.SmsActivity::class.java
                                } else {
                                    MainActivity::class.java
                                }
                                val intent = Intent(this@FloatingSmsService, targetClass).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                                    putExtra("sms_address", item.address)
                                    putExtra("navigate_to_sms_thread_id", item.threadId)
                                    putExtra("navigate_to_sms_address", item.address)
                                    putExtra("from_floating_sms", true)
                                }
                                startActivity(intent)
                                dismissChatWindow(minimize = false)
                            }
                        )
                    }
                }
            }
        }
        container.addView(
            cv,
            android.widget.FrameLayout.LayoutParams(
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                android.widget.FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        chatView = container
        FloatingSmsHelperBridge.onOverlaySuspend = { suspended ->
            container.post {
                container.visibility = if (suspended) View.GONE else View.VISIBLE
            }
        }
        try {
            wm.addView(container, chatParams)
            container.requestFocus()
        } catch (_: Exception) {
            FloatingSmsHelperBridge.onOverlaySuspend = null
            activeBubbles.forEach {
                it.view.visibility = View.VISIBLE
                it.setBubbleVisible(true)
            }
        }
    }

    private fun dismissChatWindow(minimize: Boolean) {
        FloatingSmsHelperBridge.onOverlaySuspend = null
        try {
            chatView?.let { wm.removeViewImmediate(it) }
        } catch (_: Exception) {}
        chatView = null

        val item = currentOpenData
        currentOpenData = null

        if (minimize) {
            activeBubbles.forEach {
                it.view.visibility = View.VISIBLE
                it.setBubbleVisible(true)
            }
        } else {
            if (item != null) {
                val iter = activeBubbles.iterator()
                while (iter.hasNext()) {
                    val b = iter.next()
                    if (b.data.threadId == item.threadId || (item.address.isNotBlank() && b.data.address == item.address)) {
                        try { wm.removeViewImmediate(b.view) } catch (_: Exception) {}
                        iter.remove()
                    }
                }
            }
            if (activeBubbles.isEmpty()) {
                stopSelf()
            } else {
                activeBubbles.forEach {
                    it.view.visibility = View.VISIBLE
                    it.setBubbleVisible(true)
                }
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        lifecycleOwner.onDestroy()
        try {
            chatView?.let { wm.removeViewImmediate(it) }
        } catch (_: Exception) {}
        chatView = null
        currentOpenData = null
        for (b in activeBubbles) {
            try { wm.removeViewImmediate(b.view) } catch (_: Exception) {}
        }
        activeBubbles.clear()
        super.onDestroy()
    }
}

private sealed interface FloatingChatListItem {
    data class DateHeader(val dayKey: Long, val title: String) : FloatingChatListItem
    data class Message(val message: SmsMessage) : FloatingChatListItem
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
private fun ProvideFloatingSmsThemeLocals(content: @Composable () -> Unit) {
    val prefs = remember {
        try {
            GlobalContext.get().get<PreferenceManager>()
        } catch (_: Throwable) {
            null
        }
    }
    if (prefs == null) {
        content()
        return
    }
    val settingsVer by prefs.settingsChanged.collectAsState()
    val smsAvatarConfig = rememberAvatarDisplayConfig(
        prefs = prefs,
        settingsVersion = settingsVer,
        shapeKeyPref = PreferenceManager.KEY_SMS_PFP_SHAPE,
        animateShapePref = PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
    )
    val iconAnimate = remember(settingsVer) { prefs.getIconShapeAnimate() }
    val needRotation = smsAvatarConfig.animatePfpShape || iconAnimate
    val rotationAngle = if (needRotation) {
        val infiniteTransition = rememberInfiniteTransition(label = "floatingSmsRotation")
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "floatingSmsRotationDeg"
        )
        angle
    } else {
        0f
    }
    CompositionLocalProvider(
        LocalAvatarDisplayConfig provides smsAvatarConfig,
        LocalPfpRotationAngle provides { rotationAngle },
        content = content
    )
}

@Composable
private fun FloatingChatOverlay(
    threadId: Long,
    address: String,
    contactName: String?,
    photoUri: String?,
    bubbleCenterX: Int,
    bubbleCenterY: Int,
    registerBackHandler: (((() -> Unit) -> Unit))? = null,
    onHide: () -> Unit,
    onDismiss: () -> Unit,
    onOpenFullApp: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val smsRepo = remember {
        try {
            GlobalContext.get().get<ISmsRepository>()
        } catch (_: Throwable) {
            null
        }
    }
    val prefs = remember {
        try {
            GlobalContext.get().get<PreferenceManager>()
        } catch (_: Throwable) {
            null
        }
    }

    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val screenWidthPx = with(density) { config.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { config.screenHeightDp.dp.toPx() }
    val pivotX = (bubbleCenterX / screenWidthPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val pivotY = (bubbleCenterY / screenHeightPx.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val transformOrigin = remember(pivotX, pivotY) { TransformOrigin(pivotX, pivotY) }

    var isVisible by remember { mutableStateOf(false) }
    var isClosing by remember { mutableStateOf(false) }

    fun animateAndClose(action: () -> Unit) {
        if (isClosing) return
        isClosing = true
        isVisible = false
        coroutineScope.launch {
            delay(400)
            action()
        }
    }

    var activeMenuMessage by remember { mutableStateOf<SmsMessage?>(null) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var showAttachPanel by remember { mutableStateOf(false) }
    var isEmojiSearchFocused by remember { mutableStateOf(false) }
    var localPrefsVer by remember { mutableIntStateOf(0) }
    val selectedMessageIds = remember { mutableStateListOf<Long>() }
    val isSelectionMode = selectedMessageIds.isNotEmpty()
    val pendingAttachments = remember { mutableStateListOf<MmsAttachmentInput>() }
    val pendingDownloadParts = remember { mutableStateListOf<MmsPart>() }

    // Voice recorder state inside floating window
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

    fun requestAndStartVoiceRecording() {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startRealTimeVoiceRecording()
        } else {
            FloatingSmsHelperActivity.launchPicker(context, FloatingSmsHelperBridge.Action.REQUEST_MIC_PERMISSION)
        }
    }

    fun launchSaveSinglePart(part: MmsPart) {
        val srcUri = part.uri ?: return
        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(part.contentType) ?: "bin"
        val title = part.fileName?.takeIf { it.isNotBlank() } ?: "attachment_${part.id}.$ext"
        FloatingSmsHelperActivity.launchSaveAttachment(context, srcUri, part.contentType, title)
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

    LaunchedEffect(Unit) {
        FloatingSmsHelperBridge.results.collect { res ->
            when (res) {
                is FloatingSmsHelperBridge.Result.PickedAttachment -> {
                    val att = res.attachment
                    if (att != null && pendingAttachments.none { it.uri == att.uri }) {
                        pendingAttachments.add(att)
                    }
                }
                is FloatingSmsHelperBridge.Result.MicPermission -> {
                    if (res.granted) {
                        startRealTimeVoiceRecording()
                    } else {
                        Toast.makeText(
                            context,
                            com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Microphone permission required"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                is FloatingSmsHelperBridge.Result.SavedAttachment -> {
                    if (res.success && pendingDownloadParts.isNotEmpty()) {
                        val next = pendingDownloadParts.removeAt(0)
                        launchSaveSinglePart(next)
                    } else {
                        pendingDownloadParts.clear()
                    }
                }
            }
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

    LaunchedEffect(activeMenuMessage, showEmojiPicker, showAttachPanel, isVoiceRecorderVisible, isSelectionMode) {
        isVisible = true
        registerBackHandler?.invoke {
            when {
                isSelectionMode -> selectedMessageIds.clear()
                activeMenuMessage != null -> activeMenuMessage = null
                isVoiceRecorderVisible -> {
                    isVoiceRecorderVisible = false
                    isVoicePaused = false
                    releaseVoiceRecorder(deleteFile = true)
                }
                showAttachPanel -> showAttachPanel = false
                showEmojiPicker -> {
                    isEmojiSearchFocused = false
                    showEmojiPicker = false
                }
                else -> animateAndClose(onHide)
            }
        }
    }

    val animProgress by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 380,
            easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
        ),
        label = "floatingChatZoom"
    )

    val cardScale = androidx.compose.ui.util.lerp(0.04f, 1f, animProgress)
    val cardAlpha = animProgress.coerceIn(0f, 1f)
    val backdropAlpha = (0.55f * animProgress).coerceIn(0f, 0.55f)

    var effectiveThreadId by remember { mutableLongStateOf(threadId) }
    var messages by remember { mutableStateOf<List<SmsMessage>>(emptyList()) }
    var inputTfv by remember(effectiveThreadId, address) {
        val initialDraft = prefs?.getSmsDraft(effectiveThreadId, address) ?: ""
        mutableStateOf(TextFieldValue(text = initialDraft, selection = TextRange(initialDraft.length)))
    }
    val listState = rememberLazyListState()

    val settingsVer = if (prefs != null) prefs.settingsChanged.collectAsState().value else 0
    val signatureEnabled = remember(settingsVer) {
        prefs?.getBoolean(PreferenceManager.KEY_SMS_SIGNATURE_ENABLED, false) ?: false
    }
    val signatureText = remember(settingsVer) {
        prefs?.getString(PreferenceManager.KEY_SMS_SIGNATURE, "") ?: ""
    }
    val stripUnicode = remember(settingsVer) {
        prefs?.getBoolean(PreferenceManager.KEY_SMS_STRIP_UNICODE, false) ?: false
    }
    val showStt = remember(settingsVer) {
        prefs?.getBoolean(PreferenceManager.KEY_SMS_SHOW_STT, true) ?: true
    }
    val replaceVoiceWithEmoji = remember(settingsVer) {
        prefs?.getBoolean(PreferenceManager.KEY_SMS_REPLACE_VOICE_WITH_EMOJI, false) ?: false
    }
    val showAttachButtonSetting = remember(settingsVer) {
        prefs?.getBoolean(PreferenceManager.KEY_SMS_SHOW_ATTACH_BUTTON, true) ?: true
    }
    val showSimInChat = remember(settingsVer) {
        prefs?.isShowSimInChat(context) ?: false
    }
    val chatFontSize = remember(settingsVer, address) {
        if (prefs != null) SmsChatCustomizationManager.getTextSize(prefs, address) else 15.5f
    }
    val isDarkSurface = androidx.core.graphics.ColorUtils.calculateLuminance(
        MaterialTheme.colorScheme.surface.toArgb()
    ) < 0.5
    val chatBgSpec = remember(settingsVer, address) {
        prefs?.let {
            if (SmsChatCustomizationManager.shouldSuppressBackgroundMediaForPerChatAutoColor(it, address)) {
                com.coolappstore.everdialer.by.svhp.controller.util.ChatBackgroundSpec()
            } else {
                SmsChatCustomizationManager.getBackgroundSpec(it, address)
            }
        }
    }
    val customBgColorInt = remember(settingsVer, address, contactName, isDarkSurface) {
        prefs?.let { SmsChatCustomizationManager.resolveEffectiveBackgroundColorInt(it, address, contactName, isDarkSurface) }
    }
    val customOutgoingColorInt = remember(settingsVer, address, contactName, isDarkSurface) {
        prefs?.let { SmsChatCustomizationManager.resolveEffectiveOutgoingColorInt(it, address, contactName, isDarkSurface) }
    }
    val customIncomingColorInt = remember(settingsVer, address, contactName, isDarkSurface) {
        prefs?.let { SmsChatCustomizationManager.resolveEffectiveIncomingColorInt(it, address, contactName, isDarkSurface) }
    }
    val containerStyle = remember(settingsVer, address) {
        if (prefs != null) SmsChatCustomizationManager.getContainerStyle(prefs, address)
        else SmsChatCustomizationManager.CONTAINER_STYLE_DEFAULT
    }
    val isModernBubbleStyle = containerStyle == SmsChatCustomizationManager.CONTAINER_STYLE_BUBBLE

    val customEmojiFontFamily = LocalCustomEmojiFontFamily.current
    val customEmojiImageMap = LocalCustomEmojiImageMap.current
    val inlineEmojiContent = remember(customEmojiImageMap) {
        CustomEmojiPackManager.buildEmojiInlineContent(customEmojiImageMap)
    }

    LaunchedEffect(showEmojiPicker) {
        if (!showEmojiPicker) isEmojiSearchFocused = false
    }
    LaunchedEffect(showAttachButtonSetting) {
        if (!showAttachButtonSetting) showAttachPanel = false
    }
    val keyboardController = LocalSoftwareKeyboardController.current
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

    var isListeningVoice by remember { mutableStateOf(false) }
    val speechRecognizer = remember(context) {
        try {
            if (SpeechRecognizer.isRecognitionAvailable(context)) {
                SpeechRecognizer.createSpeechRecognizer(context)
            } else null
        } catch (_: Throwable) {
            null
        }
    }
    DisposableEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListeningVoice = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningVoice = false }
            override fun onError(error: Int) { isListeningVoice = false }
            override fun onResults(results: Bundle?) {
                isListeningVoice = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    val cur = inputTfv.text
                    val updated = if (cur.isBlank()) spoken else "${cur.trimEnd()} $spoken"
                    inputTfv = TextFieldValue(text = updated, selection = TextRange(updated.length))
                    prefs?.saveSmsDraft(effectiveThreadId, address, updated)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        onDispose {
            try {
                speechRecognizer?.cancel()
                speechRecognizer?.destroy()
            } catch (_: Throwable) {}
        }
    }

    val sendButtonScale = remember { Animatable(1f) }
    val sendIconOffset = remember { Animatable(0f) }
    val sendIconRotation = remember { Animatable(0f) }
    val sendBurstController = rememberSendButtonBurstController()

    val is24Hour = remember { android.text.format.DateFormat.is24HourFormat(context) }
    val timeFormat = remember(is24Hour) {
        SimpleDateFormat(if (is24Hour) "HH:mm" else "h:mm a", Locale.getDefault())
    }

    val subscriptionManager = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            context.getSystemService(Context.TELEPHONY_SUBSCRIPTION_SERVICE) as? SubscriptionManager
        } else null
    }

    val activeSims: List<SubscriptionInfo> = remember {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1 &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.READ_PHONE_STATE
                ) == PackageManager.PERMISSION_GRANTED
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
        val hasPhoneState = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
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

    var userSelectedSimManually by remember { mutableStateOf(false) }

    val initialSubId = remember(sortedSims) {
        if (sortedSims.isEmpty()) null
        else {
            val perAddressSubId = if (address.isNotBlank() && prefs != null) prefs.getInt("last_used_sms_sub_id_$address", -1) else -1
            if (perAddressSubId != -1 && sortedSims.any { it.subscriptionId == perAddressSubId }) {
                perAddressSubId
            } else {
                val forcedSlot = prefs?.getInt(PreferenceManager.KEY_SMS_DEFAULT_SIM_SLOT, -1) ?: -1
                val forcedSubId = if (forcedSlot in 0..1) {
                    sortedSims.firstOrNull { it.simSlotIndex == forcedSlot }?.subscriptionId
                } else null
                if (forcedSubId != null) {
                    forcedSubId
                } else {
                    val globalSubId = prefs?.getInt("last_used_sms_sub_id", -1) ?: -1
                    if (globalSubId != -1 && sortedSims.any { it.subscriptionId == globalSubId }) {
                        globalSubId
                    } else {
                        sortedSims.firstOrNull()?.subscriptionId
                    }
                }
            }
        }
    }

    var selectedSubId by remember(sortedSims) { mutableStateOf(initialSubId) }
    LaunchedEffect(messages) {
        val hasStoredPref = address.isNotBlank() && (prefs?.getInt("last_used_sms_sub_id_$address", -1) ?: -1) != -1
        val hasForcedDefaultSlot = (prefs?.getInt(PreferenceManager.KEY_SMS_DEFAULT_SIM_SLOT, -1) ?: -1) in 0..1
        if (!userSelectedSimManually && !hasStoredPref && !hasForcedDefaultSlot && messages.isNotEmpty() && sortedSims.size == 2) {
            val lastUsedInChat = messages.lastOrNull { m ->
                m.subId != null && sortedSims.any { it.subscriptionId == m.subId }
            }?.subId
            if (lastUsedInChat != null) {
                selectedSubId = lastUsedInChat
            }
        }
    }
    var lastScrolledLatestId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(effectiveThreadId, address) {
        if (effectiveThreadId <= 0 && address.isNotBlank()) {
            val resolved = withContext(Dispatchers.IO) {
                smsRepo?.getOrCreateThreadId(address) ?: -1L
            }
            if (resolved > 0) {
                effectiveThreadId = resolved
                FloatingSmsService.currentOpenData = FloatingSmsService.currentOpenData?.copy(threadId = resolved)
            }
        }
        while (isActive) {
            if (effectiveThreadId > 0) {
                val msgs = withContext(Dispatchers.IO) {
                    smsRepo?.getMessagesForThread(effectiveThreadId) ?: emptyList()
                }
                if (msgs != messages) {
                    messages = msgs
                }
            }
            delay(5000)
        }
    }

    LaunchedEffect(effectiveThreadId) {
        SmsEventBus.newSmsEvent.collect { eventThreadId ->
            if (effectiveThreadId > 0 && (eventThreadId == null || eventThreadId == effectiveThreadId)) {
                val msgs = withContext(Dispatchers.IO) {
                    smsRepo?.getMessagesForThread(effectiveThreadId) ?: emptyList()
                }
                if (msgs != messages) {
                    messages = msgs
                }
            }
        }
    }

    val reversedChatListItems = remember(messages) {
        val items = ArrayList<FloatingChatListItem>(messages.size + 8)
        var currentDayKey = -1L
        for (message in messages) {
            val dayKey = getDayKey(message.date)
            if (dayKey != currentDayKey) {
                currentDayKey = dayKey
                items.add(FloatingChatListItem.DateHeader(dayKey, formatChatDateHeader(message.date)))
            }
            items.add(FloatingChatListItem.Message(message))
        }
        items.asReversed()
    }

    val latestMessageId = messages.lastOrNull()?.id
    LaunchedEffect(latestMessageId) {
        if (latestMessageId != null && latestMessageId != lastScrolledLatestId) {
            val isInitialLoad = lastScrolledLatestId == null
            lastScrolledLatestId = latestMessageId
            if (isInitialLoad || listState.firstVisibleItemIndex <= 2) {
                listState.animateScrollToItem(0)
            }
        }
    }

    fun sendMessage() {
        if (inputTfv.text.isBlank() && pendingAttachments.isEmpty()) return
        val rawText = inputTfv.text.trim()
        val attachmentsToSend = pendingAttachments.toList()
        sendBurstController.triggerSendBurst(rawText)
        inputTfv = TextFieldValue("")
        pendingAttachments.clear()
        prefs?.clearSmsDraft(effectiveThreadId, address)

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

        var finalBody = rawText
        if (signatureEnabled && signatureText.isNotBlank()) {
            finalBody = "$finalBody\n$signatureText"
        }
        if (stripUnicode) {
            finalBody = java.text.Normalizer.normalize(finalBody, java.text.Normalizer.Form.NFD)
                .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        }
        selectedSubId?.let { subId ->
            prefs?.setInt("last_used_sms_sub_id", subId)
            if (address.isNotBlank()) {
                prefs?.setInt("last_used_sms_sub_id_$address", subId)
            }
        }
        val textToSend = finalBody
        coroutineScope.launch {
            if (attachmentsToSend.isNotEmpty()) {
                val error = withContext(Dispatchers.IO) {
                    smsRepo?.sendMms(address, textToSend, attachmentsToSend, selectedSubId)
                }
                if (error != null) {
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                } else {
                    val tid = if (effectiveThreadId > 0) effectiveThreadId
                    else if (address.isNotBlank()) withContext(Dispatchers.IO) {
                        smsRepo?.getOrCreateThreadId(address)?.takeIf { it > 0 } ?: effectiveThreadId
                    } else effectiveThreadId
                    if (tid > 0) {
                        val msgs = withContext(Dispatchers.IO) { smsRepo?.getMessagesForThread(tid) ?: emptyList() }
                        if (effectiveThreadId != tid) effectiveThreadId = tid
                        messages = msgs
                        listState.animateScrollToItem(0)
                        SmsEventBus.notifyNewSms(tid)
                    }
                }
            } else {
                withContext(Dispatchers.IO) {
                    val sent = smsRepo?.sendSms(address, textToSend, selectedSubId) ?: false
                    val tid = if (effectiveThreadId > 0) {
                        effectiveThreadId
                    } else if (address.isNotBlank()) {
                        smsRepo?.getOrCreateThreadId(address)?.takeIf { it > 0 } ?: effectiveThreadId
                    } else effectiveThreadId
                    if (tid > 0) {
                        val msgs = smsRepo?.getMessagesForThread(tid) ?: emptyList()
                        withContext(Dispatchers.Main) {
                            if (effectiveThreadId != tid) effectiveThreadId = tid
                            messages = msgs
                            listState.animateScrollToItem(0)
                        }
                        if (sent) {
                            SmsEventBus.notifyNewSms(tid)
                        }
                    }
                }
            }
        }
    }

    val handleOpenLink: (String) -> Unit = remember(context) {
        { url ->
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Cannot open link"), Toast.LENGTH_SHORT).show()
            }
        }
    }
    val customUriHandler = remember(handleOpenLink) {
        object : UriHandler {
            override fun openUri(uri: String) {
                handleOpenLink(uri)
            }
        }
    }

    CompositionLocalProvider(
        LocalUriHandler provides customUriHandler,
        LocalCustomEmojiInlineContent provides inlineEmojiContent
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = backdropAlpha))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateAndClose(onHide) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .imePadding()
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.82f)
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                    alpha = cardAlpha
                    this.transformOrigin = transformOrigin
                }
                .shadow(16.dp, RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header (switches smoothly to Multi-Select bar when messages are selected)
                val pinnedMsgIdsHeader = remember(settingsVer, localPrefsVer) { prefs?.getPinnedSmsMessages() ?: emptySet() }
                val starredMsgIdsHeader = remember(settingsVer, localPrefsVer) { prefs?.getStarredSmsMessages() ?: emptySet() }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AnimatedContent(
                        targetState = isSelectionMode,
                        transitionSpec = {
                            (fadeIn(tween(200)) togetherWith fadeOut(tween(160))).using(SizeTransform(clip = false))
                        },
                        label = "FloatingHeaderAnim"
                    ) { selectionActive ->
                        if (selectionActive) {
                            val allSelectedPinned = selectedMessageIds.isNotEmpty() && selectedMessageIds.all { it in pinnedMsgIdsHeader }
                            val allSelectedStarred = selectedMessageIds.isNotEmpty() && selectedMessageIds.all { it in starredMsgIdsHeader }
                            val selectedMediaParts = remember(messages, selectedMessageIds.toList()) {
                                messages.filter { it.id in selectedMessageIds && it.isMms }
                                    .flatMap { msg -> msg.parts.filter { !it.uri.isNullOrBlank() } }
                            }
                            val hasMediaSelected = selectedMediaParts.isNotEmpty()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    IconButton(
                                        onClick = { selectedMessageIds.clear() },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Cancel",
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Text(
                                        text = "${selectedMessageIds.size}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                                ) {
                                    if (hasMediaSelected) {
                                        IconButton(
                                            onClick = {
                                                launchSaveParts(selectedMediaParts)
                                                selectedMessageIds.clear()
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.Download,
                                                contentDescription = "Download",
                                                tint = Color(0xFF4CAF50),
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            val targetPinned = !allSelectedPinned
                                            val count = selectedMessageIds.size
                                            selectedMessageIds.forEach { msgId ->
                                                prefs?.setSmsMessagePinned(msgId, targetPinned)
                                            }
                                            localPrefsVer++
                                            Toast.makeText(
                                                context,
                                                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(
                                                    if (targetPinned) "$count message(s) pinned" else "$count message(s) unpinned"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            selectedMessageIds.clear()
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.PushPin,
                                            contentDescription = if (allSelectedPinned) "Unpin" else "Pin",
                                            tint = if (allSelectedPinned) Color(0xFFFF9800) else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val targetStarred = !allSelectedStarred
                                            val count = selectedMessageIds.size
                                            selectedMessageIds.forEach { msgId ->
                                                prefs?.setSmsMessageStarred(msgId, targetStarred)
                                            }
                                            localPrefsVer++
                                            Toast.makeText(
                                                context,
                                                com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(
                                                    if (targetStarred) "$count message(s) starred" else "$count message(s) unstarred"
                                                ),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            selectedMessageIds.clear()
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            if (allSelectedStarred) Icons.Default.Star else Icons.Default.StarOutline,
                                            contentDescription = if (allSelectedStarred) "Unstar" else "Star",
                                            tint = if (allSelectedStarred) Color(0xFFFFB300) else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(19.dp)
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
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.SelectAll,
                                            contentDescription = "Select All",
                                            modifier = Modifier.size(19.dp)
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
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.ContentCopy,
                                            contentDescription = "Copy",
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (!DefaultSmsManager.isDefaultSms(context)) {
                                                Toast.makeText(
                                                    context,
                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Set Ever Dialer as default SMS app to delete"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                val toDelete = selectedMessageIds.map { msgId ->
                                                    val msg = messages.firstOrNull { it.id == msgId }
                                                    msgId to (msg?.isMms ?: false)
                                                }
                                                selectedMessageIds.clear()
                                                coroutineScope.launch(Dispatchers.IO) {
                                                    smsRepo?.deleteMultipleMessages(toDelete)
                                                    if (effectiveThreadId > 0) {
                                                        val updated = smsRepo?.getMessagesForThread(effectiveThreadId) ?: emptyList()
                                                        withContext(Dispatchers.Main) {
                                                            messages = updated
                                                        }
                                                        SmsEventBus.notifyNewSms(effectiveThreadId)
                                                    }
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    onClick = { animateAndClose(onDismiss) },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.88f),
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ) {
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Dismiss"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }

                                RivoAvatar(
                                    name = contactName ?: address,
                                    photoUri = photoUri,
                                    obeySolidIcons = false,
                                    size = 40.dp,
                                    modifier = Modifier.size(40.dp)
                                )

                                Column(modifier = Modifier.weight(1f).padding(start = 2.dp)) {
                                    Text(
                                        text = contactName ?: address,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (!contactName.isNullOrBlank() && address.isNotBlank()) {
                                        Text(
                                            text = address,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                val actionBgColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.9f)

                                // Call Action
                                FilledIconButton(
                                    onClick = {
                                        if (address.isNotBlank()) {
                                            makeCall(context, address)
                                        }
                                    },
                                    shape = CircleShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionBgColor,
                                        contentColor = Color(0xFF4CAF50)
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "Call",
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                // Open in Full App Action
                                FilledIconButton(
                                    onClick = onOpenFullApp,
                                    shape = CircleShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionBgColor,
                                        contentColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = "Open in app",
                                        modifier = Modifier.size(19.dp)
                                    )
                                }

                                // "X" Action: hides chat screen and restores bubble
                                FilledIconButton(
                                    onClick = { animateAndClose(onHide) },
                                    shape = CircleShape,
                                    colors = IconButtonDefaults.filledIconButtonColors(
                                        containerColor = actionBgColor,
                                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hide",
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Messages list with chat customization & optimized scrolling
                val appCornerRadius = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
                val bubbleCornerRadius = remember(appCornerRadius) {
                    if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (14f / 28f)).dp
                }
                val modernBubbleRadius = remember(appCornerRadius) {
                    if (appCornerRadius <= 2f) 0.dp else (appCornerRadius * (18f / 28f)).coerceAtLeast(14f).dp
                }
                val outgoingTailShape = remember(bubbleCornerRadius, modernBubbleRadius, isModernBubbleStyle) {
                    if (isModernBubbleStyle) ModernSpeechBubbleShape(isOutgoing = true, cornerRadius = modernBubbleRadius, showTail = true)
                    else WindowsPhoneBubbleShape(isOutgoing = true, cornerRadius = bubbleCornerRadius)
                }
                val outgoingPlainShape = remember(bubbleCornerRadius, modernBubbleRadius, isModernBubbleStyle) {
                    if (isModernBubbleStyle) ModernSpeechBubbleShape(isOutgoing = true, cornerRadius = modernBubbleRadius, showTail = false)
                    else RoundedCornerShape(bubbleCornerRadius)
                }
                val incomingTailShape = remember(bubbleCornerRadius, modernBubbleRadius, isModernBubbleStyle) {
                    if (isModernBubbleStyle) ModernSpeechBubbleShape(isOutgoing = false, cornerRadius = modernBubbleRadius, showTail = true)
                    else WindowsPhoneBubbleShape(isOutgoing = false, cornerRadius = bubbleCornerRadius)
                }
                val incomingPlainShape = remember(bubbleCornerRadius, modernBubbleRadius, isModernBubbleStyle) {
                    if (isModernBubbleStyle) ModernSpeechBubbleShape(isOutgoing = false, cornerRadius = modernBubbleRadius, showTail = false)
                    else RoundedCornerShape(bubbleCornerRadius)
                }
                val mmsImageShape = remember(appCornerRadius) {
                    RoundedCornerShape((appCornerRadius.coerceAtLeast(0f) * (8f / 28f)).dp)
                }
                val pinnedMsgIds = remember(settingsVer, localPrefsVer) { prefs?.getPinnedSmsMessages() ?: emptySet() }
                val starredMsgIds = remember(settingsVer, localPrefsVer) { prefs?.getStarredSmsMessages() ?: emptySet() }
                val pinnedMessages = remember(messages, pinnedMsgIds) {
                    messages.filter { it.id in pinnedMsgIds }
                }
                val messageTimes = remember(reversedChatListItems, timeFormat) {
                    HashMap<Long, String>(reversedChatListItems.size).apply {
                        reversedChatListItems.forEach { entry ->
                            if (entry is FloatingChatListItem.Message) {
                                put(entry.message.id, timeFormat.format(Date(entry.message.date)))
                            }
                        }
                    }
                }
                val baseOutgoingBubbleColor = customOutgoingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.primaryContainer
                val baseIncomingBubbleColor = customIncomingColorInt?.let { Color(it) } ?: MaterialTheme.colorScheme.surfaceVariant
                val outgoingTextColor = if (customOutgoingColorInt != null || customIncomingColorInt != null) {
                    val lum = 0.299f * baseOutgoingBubbleColor.red + 0.587f * baseOutgoingBubbleColor.green + 0.114f * baseOutgoingBubbleColor.blue
                    if (lum > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
                val incomingTextColor = if (customOutgoingColorInt != null || customIncomingColorInt != null) {
                    val lum = 0.299f * baseIncomingBubbleColor.red + 0.587f * baseIncomingBubbleColor.green + 0.114f * baseIncomingBubbleColor.blue
                    if (lum > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                val linkColor = MaterialTheme.colorScheme.primary

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                        .then(
                            if (customBgColorInt != null) Modifier.background(Color(customBgColorInt))
                            else Modifier
                        )
                ) {
                    if (chatBgSpec != null) {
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

                    LazyColumn(
                        state = listState,
                        reverseLayout = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom)
                    ) {
                        itemsIndexed(
                            items = reversedChatListItems,
                            key = { _, item ->
                                when (item) {
                                    is FloatingChatListItem.DateHeader -> "date_${item.dayKey}"
                                    is FloatingChatListItem.Message -> if (item.message.isMms) "mms_${item.message.id}" else "sms_${item.message.id}"
                                }
                            },
                            contentType = { _, item ->
                                when (item) {
                                    is FloatingChatListItem.DateHeader -> "date_header"
                                    is FloatingChatListItem.Message -> if (item.message.isMms) "mms_message" else "sms_message"
                                }
                            }
                        ) { idx, item ->
                            when (item) {
                                is FloatingChatListItem.DateHeader -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape((appCornerRadius * (12f / 28f)).dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                            tonalElevation = 1.dp
                                        ) {
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(item.title),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                                is FloatingChatListItem.Message -> {
                                    val msg = item.message
                                    val isOut = msg.isOutgoing
                                    val isSelected = selectedMessageIds.contains(msg.id)
                                    val prevAbove = reversedChatListItems.getOrNull(idx + 1) as? FloatingChatListItem.Message
                                    val hasSameAbove = prevAbove != null && prevAbove.message.isOutgoing == isOut
                                    val nextBelow = if (idx > 0) reversedChatListItems.getOrNull(idx - 1) as? FloatingChatListItem.Message else null
                                    val hasSameBelow = nextBelow != null && nextBelow.message.isOutgoing == isOut
                                    val showTail = if (isModernBubbleStyle || isOut) !hasSameBelow else !hasSameAbove
                                    val baseBubbleColor = if (isOut) baseOutgoingBubbleColor else baseIncomingBubbleColor
                                    val bubbleColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else baseBubbleColor
                                    val textColor = if (isOut) outgoingTextColor else incomingTextColor
                                    val isPinned = pinnedMsgIds.contains(msg.id)
                                    val isStarred = starredMsgIds.contains(msg.id)
                                    val bubbleShape = if (isOut) {
                                        if (showTail) outgoingTailShape else outgoingPlainShape
                                    } else {
                                        if (showTail) incomingTailShape else incomingPlainShape
                                    }
                                    val selFraction by animateFloatAsState(
                                        targetValue = if (isSelectionMode) 1f else 0f,
                                        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                                        label = "floatingMsgSelAnim"
                                    )
                                    val toggleBubbleSelection: () -> Unit = {
                                        if (isSelected) selectedMessageIds.remove(msg.id)
                                        else selectedMessageIds.add(msg.id)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (isSelected) Modifier.background(
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                                    RoundedCornerShape((appCornerRadius * (14f / 28f)).dp)
                                                ) else Modifier
                                            ),
                                        horizontalArrangement = if (isOut) Arrangement.End else Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (!isOut && selFraction > 0.01f) {
                                            Box(
                                                modifier = Modifier
                                                    .width(38.dp * selFraction)
                                                    .height(36.dp)
                                                    .clipToBounds(),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = { if (isSelectionMode) toggleBubbleSelection() },
                                                    modifier = Modifier.graphicsLayer {
                                                        alpha = selFraction
                                                        val s = 0.72f + 0.28f * selFraction
                                                        scaleX = s
                                                        scaleY = s
                                                    }
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = bubbleShape,
                                            color = bubbleColor,
                                            modifier = Modifier
                                                .widthIn(max = 300.dp)
                                                .combinedClickable(
                                                    onClick = {
                                                        if (isSelectionMode) {
                                                            toggleBubbleSelection()
                                                        } else if (msg.body.isNotBlank()) {
                                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            clipboard.setPrimaryClip(ClipData.newPlainText("SMS Message", msg.body))
                                                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Copied to clipboard"), Toast.LENGTH_SHORT).show()
                                                        }
                                                    },
                                                    onLongClick = {
                                                        if (!isSelectionMode) {
                                                            activeMenuMessage = msg
                                                        } else {
                                                            toggleBubbleSelection()
                                                        }
                                                    }
                                                )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(
                                                    start = if (isModernBubbleStyle && !isOut) 20.dp else 14.dp,
                                                    end = if (isModernBubbleStyle && isOut) 20.dp else 14.dp,
                                                    top = if (isModernBubbleStyle) 10.dp else if (showTail && !isOut) 23.dp else 9.dp,
                                                    bottom = if (isModernBubbleStyle) (if (showTail) 12.dp else 10.dp) else if (showTail && isOut) 23.dp else 9.dp
                                                )
                                            ) {
                                                if (msg.isMms && msg.parts.isNotEmpty()) {
                                                    msg.parts.filter { !it.uri.isNullOrBlank() }.forEach { part ->
                                                        val partUri = remember(part.uri) { Uri.parse(part.uri) }
                                                        val openPart: () -> Unit = {
                                                            try {
                                                                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                                                    setDataAndType(partUri, part.contentType)
                                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                }
                                                                context.startActivity(viewIntent)
                                                            } catch (_: Throwable) {
                                                                Toast.makeText(
                                                                    context,
                                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("No app found to open attachment"),
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                            }
                                                        }
                                                        if (part.isImage) {
                                                            AsyncImage(
                                                                model = partUri,
                                                                contentDescription = "MMS Image",
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .heightIn(max = 200.dp)
                                                                    .clip(mmsImageShape)
                                                                    .combinedClickable(
                                                                        onClick = { if (isSelectionMode) toggleBubbleSelection() else openPart() },
                                                                        onLongClick = { if (!isSelectionMode) activeMenuMessage = msg else toggleBubbleSelection() }
                                                                    )
                                                                    .padding(bottom = 6.dp)
                                                            )
                                                        } else if (part.isAudio) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(bottom = 6.dp)
                                                            ) {
                                                                ChatVoiceMessagePlayer(
                                                                    uriStr = part.uri!!,
                                                                    textColor = textColor,
                                                                    accentColor = MaterialTheme.colorScheme.primary,
                                                                    isSelectionMode = isSelectionMode,
                                                                    onSelectionClick = toggleBubbleSelection
                                                                )
                                                            }
                                                        } else {
                                                            val attachIcon = if (part.isVideo) Icons.Outlined.Videocam else Icons.AutoMirrored.Outlined.InsertDriveFile
                                                            val attachLabel = part.fileName?.takeIf { it.isNotBlank() } ?: if (part.isVideo) "Video attachment" else part.contentType
                                                            Surface(
                                                                shape = mmsImageShape,
                                                                color = textColor.copy(alpha = 0.08f),
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(bottom = 6.dp)
                                                                    .clip(mmsImageShape)
                                                                    .combinedClickable(
                                                                        onClick = { if (isSelectionMode) toggleBubbleSelection() else openPart() },
                                                                        onLongClick = { if (!isSelectionMode) activeMenuMessage = msg else toggleBubbleSelection() }
                                                                    )
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = attachIcon,
                                                                        contentDescription = null,
                                                                        tint = textColor,
                                                                        modifier = Modifier.size(20.dp)
                                                                    )
                                                                    Text(
                                                                        text = attachLabel,
                                                                        style = MaterialTheme.typography.bodyMedium,
                                                                        color = textColor,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        modifier = Modifier.weight(1f)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                if (msg.body.isNotBlank()) {
                                                    val annotated = remember(msg.body, linkColor, customEmojiFontFamily, customEmojiImageMap) {
                                                        com.coolappstore.everdialer.by.svhp.view.screen.buildClickableMessageText(
                                                            text = msg.body,
                                                            linkColor = linkColor,
                                                            customFontFamily = customEmojiFontFamily,
                                                            customImageMap = customEmojiImageMap
                                                        )
                                                    }
                                                    Text(
                                                        text = annotated,
                                                        inlineContent = inlineEmojiContent,
                                                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = chatFontSize.sp),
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
                                                            tint = textColor.copy(alpha = 0.7f),
                                                            modifier = Modifier.size(12.dp)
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
                                                    if (showSimInChat) {
                                                        val simSlot = when {
                                                            msg.subId != null && msg.subId >= 0 -> {
                                                                sortedSims.firstOrNull { it.subscriptionId == msg.subId }?.simSlotIndex
                                                                    ?: subIdToSlotMap[msg.subId]
                                                                    ?: if (sortedSims.size == 1) sortedSims[0].simSlotIndex else -1
                                                            }
                                                            sortedSims.size == 1 -> sortedSims[0].simSlotIndex
                                                            else -> -1
                                                        }
                                                        if (simSlot in 0..1) {
                                                            SimSlotBadge(
                                                                slot = simSlot,
                                                                modifier = Modifier.size(width = 13.dp, height = 15.dp),
                                                                fontSize = 8.sp
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = messageTimes[msg.id] ?: "",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                        color = textColor.copy(alpha = 0.65f)
                                                    )
                                                    if (isOut) {
                                                        val isFailed = msg.type == android.provider.Telephony.Sms.MESSAGE_TYPE_FAILED ||
                                                            msg.deliveryStatus >= android.provider.Telephony.Sms.STATUS_FAILED
                                                        val isSending = msg.type == android.provider.Telephony.Sms.MESSAGE_TYPE_OUTBOX ||
                                                            msg.type == android.provider.Telephony.Sms.MESSAGE_TYPE_QUEUED
                                                        val isDelivered = !isFailed && !isSending &&
                                                            msg.deliveryStatus == android.provider.Telephony.Sms.STATUS_COMPLETE
                                                        val statusIcon = when {
                                                            isFailed -> Icons.Default.ErrorOutline
                                                            isSending -> Icons.Default.Schedule
                                                            isDelivered -> Icons.Default.DoneAll
                                                            else -> Icons.Default.Check
                                                        }
                                                        val statusTint = when {
                                                            isFailed -> MaterialTheme.colorScheme.error
                                                            isDelivered -> textColor.copy(alpha = 0.88f)
                                                            else -> textColor.copy(alpha = 0.65f)
                                                        }
                                                        Icon(
                                                            imageVector = statusIcon,
                                                            contentDescription = when {
                                                                isFailed -> "Failed"
                                                                isSending -> "Sending"
                                                                isDelivered -> "Delivered"
                                                                else -> "Sent"
                                                            },
                                                            tint = statusTint,
                                                            modifier = Modifier.size(if (isDelivered) 14.dp else 13.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        if (isOut && selFraction > 0.01f) {
                                            Box(
                                                modifier = Modifier
                                                    .width(38.dp * selFraction)
                                                    .height(36.dp)
                                                    .clipToBounds(),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                Checkbox(
                                                    checked = isSelected,
                                                    onCheckedChange = { if (isSelectionMode) toggleBubbleSelection() },
                                                    modifier = Modifier.graphicsLayer {
                                                        alpha = selFraction
                                                        val s = 0.72f + 0.28f * selFraction
                                                        scaleX = s
                                                        scaleY = s
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pinned Messages Floating Banner at Top (matching SmsChatScreen)
                    if (pinnedMessages.isNotEmpty()) {
                        val latestPinned = pinnedMessages.last()
                        val pinnedPillShape = RoundedCornerShape((appCornerRadius * (14f / 28f)).dp)
                        Surface(
                            shape = pinnedPillShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .clip(pinnedPillShape)
                                .clickable {
                                    val idx = reversedChatListItems.indexOfFirst {
                                        it is FloatingChatListItem.Message && it.message.id == latestPinned.id
                                    }
                                    if (idx >= 0) {
                                        coroutineScope.launch {
                                            listState.animateScrollToItem(idx)
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = null,
                                    tint = Color(0xFFFF9800),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = latestPinned.body.ifBlank { com.coolappstore.everdialer.by.svhp.controller.util.tr("Pinned attachment") },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        prefs?.setSmsMessagePinned(latestPinned.id, false)
                                        localPrefsVer++
                                    },
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Unpin",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Floating Input Bar matching SmsChatScreen composer, + attachment tray, voice recorder, SIM picker & emoji panel
                val composerPillColor = MaterialTheme.colorScheme.surfaceContainerHigh
                val composerControlHeight = 52.dp
                val animatedAttachHeight by animateDpAsState(
                    targetValue = if (showAttachButtonSetting && showAttachPanel) 136.dp else 0.dp,
                    animationSpec = tween(
                        durationMillis = if (showAttachPanel) 320 else 360,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    ),
                    label = "floatingAttachPanelHeight"
                )
                val animatedEmojiHeight by animateDpAsState(
                    targetValue = when {
                        !showStt || !replaceVoiceWithEmoji || !showEmojiPicker -> 0.dp
                        isEmojiSearchFocused -> 200.dp
                        else -> 250.dp
                    },
                    animationSpec = tween(
                        durationMillis = if (showEmojiPicker) 340 else 380,
                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                    ),
                    label = "floatingEmojiPanelHeight"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawSendBurstOverlay(sendBurstController)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    // Pending MMS Attachments Preview Strip above composer
                    AnimatedVisibility(
                        visible = pendingAttachments.isNotEmpty(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        val attachCardShape = RoundedCornerShape((appCornerRadius * (16f / 28f)).dp)
                        Surface(
                            color = composerPillColor,
                            shape = attachCardShape,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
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
                                            .height(56.dp)
                                            .clip(itemShape)
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
                                    ) {
                                        if (att.mimeType.startsWith("image/")) {
                                            AsyncImage(
                                                model = att.uri,
                                                contentDescription = att.fileName,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(itemShape)
                                            )
                                        } else {
                                            Row(
                                                modifier = Modifier
                                                    .height(56.dp)
                                                    .widthIn(min = 110.dp, max = 180.dp)
                                                    .padding(start = 10.dp, end = 24.dp),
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
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = att.fileName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { pendingAttachments.removeAt(index) },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(3.dp)
                                                .size(18.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    contentDescription = "Remove attachment",
                                                    modifier = Modifier.size(12.dp),
                                                    tint = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pill-style Real-time Voice Recorder above composer
                    AnimatedVisibility(
                        visible = isVoiceRecorderVisible,
                        enter = fadeIn(tween(260)) + expandVertically(expandFrom = Alignment.Bottom),
                        exit = fadeOut(tween(220)) + shrinkVertically(shrinkTowards = Alignment.Bottom)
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
                                        coroutineScope.launch {
                                            val err = withContext(Dispatchers.IO) {
                                                smsRepo?.sendMms(address, "", listOf(voiceAttachment), selectedSubId)
                                            }
                                            runCatching { recordedFile.delete() }
                                            if (err != null) {
                                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                            } else if (effectiveThreadId > 0) {
                                                val msgs = withContext(Dispatchers.IO) { smsRepo?.getMessagesForThread(effectiveThreadId) ?: emptyList() }
                                                messages = msgs
                                                listState.animateScrollToItem(0)
                                                SmsEventBus.notifyNewSms(effectiveThreadId)
                                            }
                                        }
                                    } else {
                                        recordedFile?.let { runCatching { it.delete() } }
                                    }
                                }
                            )
                        }
                    }
                    if (sortedSims.size == 2) {
                        val sim1Color = remember(settingsVer) {
                            Color(prefs?.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR) ?: PreferenceManager.DEFAULT_SIM1_COLOR)
                        }
                        val sim2Color = remember(settingsVer) {
                            Color(prefs?.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR) ?: PreferenceManager.DEFAULT_SIM2_COLOR)
                        }
                        FloatingDualSimPill(
                            sortedSims = sortedSims,
                            selectedSubId = selectedSubId,
                            sim1Color = sim1Color,
                            sim2Color = sim2Color,
                            pillColor = composerPillColor,
                            isDarkSurface = isDarkSurface,
                            onSelectSim = { sim ->
                                userSelectedSimManually = true
                                selectedSubId = sim.subscriptionId
                                prefs?.setInt("last_used_sms_sub_id", sim.subscriptionId)
                                if (address.isNotBlank()) {
                                    prefs?.setInt("last_used_sms_sub_id_$address", sim.subscriptionId)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.End)
                                .padding(bottom = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (showStt) {
                            val iconShape = remember(settingsVer) { prefs?.getIconShape() ?: "circle" }
                            val iconAnimate = remember(settingsVer) { prefs?.getIconShapeAnimate() ?: false }
                            val iconSizeScale = remember(settingsVer) { prefs?.getIconSizeScale() ?: 1f }
                            val voiceShapeKey = remember(iconShape) {
                                IconShapeRegistry.resolveShapeKey(iconShape, "sms_chat_voice")
                            }
                            val voiceDefaultShape = RoundedCornerShape((appCornerRadius * (26f / 28f)).dp)
                            val voiceButtonShape = remember(voiceShapeKey, voiceDefaultShape) {
                                IconShapeRegistry.resolveShape(voiceShapeKey, voiceDefaultShape, 0.dp)
                            }
                            val shouldAnimateVoice = iconAnimate && IconShapeRegistry.isExpressive(voiceShapeKey)
                            val rotationAngleProvider = LocalPfpRotationAngle.current
                            val voiceIconSize = (22.dp * iconSizeScale).coerceIn(18.dp, 28.dp)

                            val (voiceBtnBg, voiceBtnFg) = com.coolappstore.everdialer.by.svhp.view.components.rememberSettingsBackButtonColors()
                            val isVoiceOrEmojiActive = (replaceVoiceWithEmoji && showEmojiPicker) || (!replaceVoiceWithEmoji && isListeningVoice)
                            val effectiveBtnBg = if (isVoiceOrEmojiActive) MaterialTheme.colorScheme.primaryContainer else voiceBtnBg
                            val effectiveBtnFg = if (isVoiceOrEmojiActive) MaterialTheme.colorScheme.primary else voiceBtnFg

                            Box(
                                modifier = Modifier
                                    .size(composerControlHeight)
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
                                                if (next) keyboardController?.hide()
                                                showEmojiPicker = next
                                            } else {
                                                val hasAudioPerm = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (!hasAudioPerm) {
                                                    Toast.makeText(
                                                        context,
                                                        com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Microphone permission required"),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else if (speechRecognizer == null) {
                                                    Toast.makeText(
                                                        context,
                                                        com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Speech recognition not available"),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else if (isListeningVoice) {
                                                    speechRecognizer.stopListening()
                                                    isListeningVoice = false
                                                } else {
                                                    val speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                                                    }
                                                    runCatching {
                                                        speechRecognizer.startListening(speechIntent)
                                                        isListeningVoice = true
                                                    }.onFailure {
                                                        isListeningVoice = false
                                                    }
                                                }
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

                        val isMultiLine by remember { derivedStateOf { inputTfv.text.contains('\n') } }
                        val textPillShape = remember(isMultiLine, appCornerRadius) {
                            val r = if (isMultiLine) appCornerRadius * (22f / 28f) else appCornerRadius * (26f / 28f)
                            RoundedCornerShape(r.dp)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = composerControlHeight)
                                .softDropShadow(shape = textPillShape, elevation = 6.dp, isDark = isDarkSurface)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = composerControlHeight)
                                    .heightIn(max = 128.dp),
                                shape = textPillShape,
                                color = composerPillColor,
                                tonalElevation = 2.dp,
                                shadowElevation = 0.dp
                            ) {
                                val showPlusButton by remember(showAttachButtonSetting) {
                                    derivedStateOf { showAttachButtonSetting && inputTfv.text.isEmpty() }
                                }
                                val plusVisibleFraction by animateFloatAsState(
                                    targetValue = if (showPlusButton) 1f else 0f,
                                    animationSpec = tween(
                                        durationMillis = 480,
                                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                    ),
                                    label = "floatingPlusVisible"
                                )
                                val textBoxStartPad by animateDpAsState(
                                    targetValue = if (showPlusButton) 5.dp else 16.dp,
                                    animationSpec = tween(
                                        durationMillis = 480,
                                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                    ),
                                    label = "floatingTextBoxStartPad"
                                )
                                val plusRotation by animateFloatAsState(
                                    targetValue = if (showAttachPanel) 45f else 0f,
                                    animationSpec = tween(
                                        durationMillis = 340,
                                        easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                                    ),
                                    label = "floatingPlusRotation"
                                )
                                val plusBtnShape = RoundedCornerShape((appCornerRadius * (22f / 28f)).dp)
                                val plusBgColor by animateColorAsState(
                                    targetValue = if (showAttachPanel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                                    label = "floatingPlusBgColor"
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
                                            .width(44.dp * plusVisibleFraction)
                                            .height(42.dp)
                                            .clipToBounds(),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (plusVisibleFraction > 0.01f) {
                                            Box(
                                                modifier = Modifier
                                                    .requiredSize(42.dp)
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
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                    val composerVisualTransformation = remember(customEmojiFontFamily) {
                                        CustomEmojiPackManager.emojiFontVisualTransformation(customEmojiFontFamily)
                                    }
                                    AnimatedTypingBasicTextField(
                                        value = inputTfv,
                                        onValueChange = { updated ->
                                            val oldText = inputTfv.text
                                            inputTfv = updated
                                            if (updated.text != oldText) {
                                                prefs?.saveSmsDraft(effectiveThreadId, address, updated.text)
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = if (showPlusButton) 6.dp else 0.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontSize = 16.sp,
                                            lineHeight = 22.sp
                                        ),
                                        visualTransformation = composerVisualTransformation,
                                        interactionSource = composerInteractionSource,
                                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                        maxLines = 4,
                                        sendBurstController = sendBurstController,
                                        decorationBox = { innerTextField ->
                                            Box(
                                                modifier = Modifier.fillMaxWidth(),
                                                contentAlignment = Alignment.CenterStart
                                            ) {
                                                if (inputTfv.text.isEmpty()) {
                                                    Text(
                                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Text message"),
                                                        style = MaterialTheme.typography.bodyLarge.copy(
                                                            fontSize = 16.sp,
                                                            lineHeight = 22.sp
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                    )
                                                }
                                                innerTextField()
                                            }
                                        }
                                    )

                                    val canSend by remember { derivedStateOf { inputTfv.text.isNotBlank() || pendingAttachments.isNotEmpty() } }
                                    val sendBtnShape = RoundedCornerShape((appCornerRadius * (22f / 28f)).dp)
                                    Surface(
                                        shape = sendBtnShape,
                                        color = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .trackSendBurstTarget(sendBurstController)
                                            .graphicsLayer {
                                                scaleX = sendButtonScale.value
                                                scaleY = sendButtonScale.value
                                            }
                                            .clip(sendBtnShape)
                                            .clickable(enabled = canSend) { sendMessage() }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.Send,
                                                contentDescription = "Send",
                                                tint = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                                modifier = Modifier
                                                    .size(22.dp)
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
                                    FloatingSmsHelperActivity.launchPicker(context, FloatingSmsHelperBridge.Action.PICK_IMAGE)
                                },
                                onPickVideos = {
                                    showAttachPanel = false
                                    FloatingSmsHelperActivity.launchPicker(context, FloatingSmsHelperBridge.Action.PICK_VIDEO)
                                },
                                onPickAudio = {
                                    showAttachPanel = false
                                    FloatingSmsHelperActivity.launchPicker(context, FloatingSmsHelperBridge.Action.PICK_AUDIO)
                                },
                                onPickFiles = {
                                    showAttachPanel = false
                                    FloatingSmsHelperActivity.launchPicker(context, FloatingSmsHelperBridge.Action.PICK_FILE)
                                },
                                onStartVoiceMessage = {
                                    requestAndStartVoiceRecording()
                                },
                                onScheduleMessage = null
                            )
                        }
                    }

                    if (prefs != null) {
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
                                    heightOverride = if (isEmojiSearchFocused) 192.dp else 242.dp,
                                    modifier = Modifier.padding(top = 8.dp),
                                    onSearchFocusChanged = { focused ->
                                        isEmojiSearchFocused = focused
                                    },
                                    onEmojiSelected = { emoji ->
                                        val updated = insertTextAtCursor(inputTfv, emoji)
                                        inputTfv = updated
                                        prefs.saveSmsDraft(effectiveThreadId, address, updated.text)
                                    },
                                    onBackspace = {
                                        val updated = deleteGraphemeAtCursor(inputTfv)
                                        inputTfv = updated
                                        prefs.saveSmsDraft(effectiveThreadId, address, updated.text)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Message Actions In-Layout Modal Overlay (Full parity with SmsChatScreen context menu)
            AnimatedVisibility(
                visible = activeMenuMessage != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                val menuMsg = activeMenuMessage
                if (menuMsg != null) {
                    val isPinned = remember(menuMsg.id, localPrefsVer) { prefs?.isSmsMessagePinned(menuMsg.id) ?: false }
                    val isStarred = remember(menuMsg.id, localPrefsVer) { prefs?.isSmsMessageStarred(menuMsg.id) ?: false }
                    val hasDownloadableAttachments = menuMsg.isMms && menuMsg.parts.any { !it.uri.isNullOrBlank() }
                    val visibleMsgKeys = remember(settingsVer) {
                        if (prefs != null) {
                            ContextMenuPrefs.resolvedKeys(
                                prefs,
                                ContextMenuPrefs.SECTION_SMS_CHAT,
                                listOf("pin_message", "star_message", "select", "copy_text", "search_web", "delete")
                            )
                        } else {
                            listOf("pin_message", "star_message", "select", "copy_text", "search_web", "delete")
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { activeMenuMessage = null }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (24f / 28f)).dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shadowElevation = 12.dp,
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {} // block clicks from dismissing
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                            ) {
                                if (hasDownloadableAttachments) {
                                    RivoDropdownMenuItem(
                                        text = "Download",
                                        icon = Icons.Outlined.Download,
                                        iconTint = Color(0xFF4CAF50),
                                        onClick = {
                                            activeMenuMessage = null
                                            launchSaveParts(menuMsg.parts.filter { !it.uri.isNullOrBlank() })
                                        }
                                    )
                                }
                                visibleMsgKeys.forEach { key ->
                                    when (key) {
                                        "pin_message" -> RivoDropdownMenuItem(
                                            text = if (isPinned) "Unpin message" else "Pin message",
                                            icon = Icons.Default.PushPin,
                                            iconTint = Color(0xFFFF9800),
                                            onClick = {
                                                activeMenuMessage = null
                                                prefs?.setSmsMessagePinned(menuMsg.id, !isPinned)
                                                localPrefsVer++
                                            }
                                        )
                                        "star_message" -> RivoDropdownMenuItem(
                                            text = if (isStarred) "Unstar message" else "Star message",
                                            icon = if (isStarred) Icons.Default.StarOutline else Icons.Default.Star,
                                            iconTint = Color(0xFFFFB300),
                                            onClick = {
                                                activeMenuMessage = null
                                                prefs?.setSmsMessageStarred(menuMsg.id, !isStarred)
                                                localPrefsVer++
                                            }
                                        )
                                        "select" -> RivoDropdownMenuItem(
                                            text = "Select",
                                            icon = Icons.Default.SelectAll,
                                            iconTint = Color(0xFF2196F3),
                                            onClick = {
                                                activeMenuMessage = null
                                                if (!selectedMessageIds.contains(menuMsg.id)) {
                                                    selectedMessageIds.add(menuMsg.id)
                                                }
                                            }
                                        )
                                        "copy_text" -> RivoDropdownMenuItem(
                                            text = "Copy text",
                                            icon = Icons.Default.ContentCopy,
                                            iconTint = Color(0xFF009688),
                                            onClick = {
                                                activeMenuMessage = null
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("SMS Message", menuMsg.body))
                                                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Copied to clipboard"), Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        "search_web" -> if (menuMsg.body.isNotBlank()) {
                                            RivoDropdownMenuItem(
                                                text = "Search web",
                                                icon = Icons.Default.Search,
                                                iconTint = Color(0xFF1976D2),
                                                onClick = {
                                                    activeMenuMessage = null
                                                    com.coolappstore.everdialer.by.svhp.controller.util.searchNumberOnWeb(context, menuMsg.body)
                                                }
                                            )
                                        }
                                        "delete" -> Unit // handled below Share divider
                                    }
                                }
                                RivoDropdownMenuItem(
                                    text = "Share",
                                    icon = Icons.Default.Share,
                                    iconTint = Color(0xFF2196F3),
                                    onClick = {
                                        activeMenuMessage = null
                                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                            putExtra(Intent.EXTRA_TEXT, menuMsg.body)
                                            type = "text/plain"
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Message").apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        })
                                    }
                                )
                                if ("delete" in visibleMsgKeys) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                    )
                                    RivoDropdownMenuItem(
                                        text = "Delete",
                                        icon = Icons.Outlined.Delete,
                                        iconTint = MaterialTheme.colorScheme.error,
                                        isDestructive = true,
                                        onClick = {
                                            activeMenuMessage = null
                                            if (!DefaultSmsManager.isDefaultSms(context)) {
                                                Toast.makeText(
                                                    context,
                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Set Ever Dialer as default SMS app to delete"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                coroutineScope.launch(Dispatchers.IO) {
                                                    smsRepo?.deleteMessage(menuMsg.id, menuMsg.isMms)
                                                    if (effectiveThreadId > 0) {
                                                        val updated = smsRepo?.getMessagesForThread(effectiveThreadId) ?: emptyList()
                                                        withContext(Dispatchers.Main) {
                                                            messages = updated
                                                        }
                                                        SmsEventBus.notifyNewSms(effectiveThreadId)
                                                    }
                                                }
                                            }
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
}
}
