package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultSmsManager
import com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity
import org.koin.core.context.GlobalContext

private data class PermissionItemState(
    val icon: ImageVector,
    val label: String,
    val description: String,
    val granted: Boolean,
    val isOptional: Boolean = false,
    val statusOverride: String? = null,
    val onClick: () -> Unit
)

@Composable
fun PlayPermissionsScreen(
    onDismiss: () -> Unit,
    onSkip: () -> Unit = onDismiss,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    BackHandler { onDismiss() }

    var refreshTrigger by remember { mutableIntStateOf(0) }

    val refreshViewModels = {
        try {
            GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel>()?.fetchContacts()
            GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel>()?.refreshLogs()
            GlobalContext.get().getOrNull<com.coolappstore.everdialer.by.svhp.controller.SmsViewModel>()?.refreshConversations()
        } catch (_: Throwable) {}
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshTrigger++
                refreshViewModels()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val phonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshTrigger++
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshTrigger++
        refreshViewModels()
    }

    val callLogPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshTrigger++
        refreshViewModels()
    }

    val notificationsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshTrigger++
    }

    val defaultDialerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        refreshTrigger++
        refreshViewModels()
    }

    val smsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        refreshTrigger++
        refreshViewModels()
    }

    val defaultSmsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        refreshTrigger++
        refreshViewModels()
    }

    val openOverlaySettings = {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            context.startActivity(intent)
        } catch (_: Exception) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            try { context.startActivity(intent) } catch (_: Exception) {}
        }
    }

    // Permission check states
    val phoneGranted = remember(refreshTrigger) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ANSWER_PHONE_CALLS) == PackageManager.PERMISSION_GRANTED
    }

    val contactsGranted = remember(refreshTrigger) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CONTACTS) == PackageManager.PERMISSION_GRANTED
    }

    val defaultDialerGranted = remember(refreshTrigger) {
        DefaultDialerManager.isDefaultDialer(context)
    }

    val callLogGranted = remember(refreshTrigger) {
        defaultDialerGranted &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_CALL_LOG) == PackageManager.PERMISSION_GRANTED
    }

    val overlayGranted = remember(refreshTrigger) {
        Settings.canDrawOverlays(context)
    }

    val defaultSmsGranted = remember(refreshTrigger) {
        DefaultSmsManager.isDefaultSms(context)
    }

    val smsGranted = remember(refreshTrigger) {
        defaultSmsGranted &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
    }

    val notificationsGranted = remember(refreshTrigger) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    val requestPhonePermissions = {
        phonePermissionLauncher.launch(
            arrayOf(
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.ANSWER_PHONE_CALLS
            )
        )
    }

    val requestContactsPermissions = {
        contactsPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.WRITE_CONTACTS
            )
        )
    }

    val requestCallLogPermissions = {
        // Play Policy: never request Call Log permissions until Default Phone role is held.
        if (DefaultDialerManager.isDefaultDialer(context)) {
            callLogPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_CALL_LOG,
                    Manifest.permission.WRITE_CALL_LOG
                )
            )
        } else {
            DefaultDialerManager.requestDefaultDialer(defaultDialerLauncher, context)
        }
    }

    val requestSmsPermissions = {
        // Play Policy: never request SMS permissions until Default SMS role is held.
        if (DefaultSmsManager.isDefaultSms(context)) {
            smsPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.SEND_SMS,
                    Manifest.permission.RECEIVE_SMS
                )
            )
        } else {
            DefaultSmsManager.requestDefaultSms(defaultSmsLauncher, context)
        }
    }

    var showCallLogFallback by remember {
        mutableStateOf(defaultDialerGranted && !callLogGranted)
    }
    var showSmsFallback by remember {
        mutableStateOf(defaultSmsGranted && !smsGranted)
    }

    LaunchedEffect(defaultDialerGranted, callLogGranted) {
        if (!defaultDialerGranted) {
            showCallLogFallback = false
        } else if (!callLogGranted) {
            showCallLogFallback = true
        }
    }

    LaunchedEffect(defaultSmsGranted, smsGranted) {
        if (!defaultSmsGranted) {
            showSmsFallback = false
        } else if (!smsGranted) {
            showSmsFallback = true
        }
    }

    val permissionsList = remember(
        defaultDialerGranted, callLogGranted, showCallLogFallback,
        overlayGranted, defaultSmsGranted, smsGranted, showSmsFallback, notificationsGranted
    ) {
        val list = mutableListOf(
            PermissionItemState(
                icon = Icons.Outlined.PhoneAndroid,
                label = "Default Phone App",
                description = "Sets Ever Dialer as your device's default dialer for seamless in-call management and call history.",
                granted = defaultDialerGranted,
                onClick = { DefaultDialerManager.requestDefaultDialer(defaultDialerLauncher, context) }
            ),
            PermissionItemState(
                icon = Icons.Outlined.Layers,
                label = "Display Over Other Apps",
                description = "Enables floating ongoing call bubble, floating SMS quick replies, and missed call popups.",
                granted = overlayGranted,
                onClick = { openOverlaySettings() }
            ),
            PermissionItemState(
                icon = Icons.AutoMirrored.Outlined.Chat,
                label = "Default SMS App",
                description = "Optional — sets Ever Dialer as your default messaging handler to send and receive text messages.",
                granted = defaultSmsGranted,
                isOptional = true,
                statusOverride = if (defaultSmsGranted) "Granted" else "Optional",
                onClick = { DefaultSmsManager.requestDefaultSms(defaultSmsLauncher, context) }
            )
        )
        if (showCallLogFallback) {
            list.add(
                1,
                PermissionItemState(
                    icon = Icons.Outlined.History,
                    label = "Call History",
                    description = "Required to display recent incoming, outgoing, and missed call logs with quick redial.",
                    granted = callLogGranted,
                    onClick = { requestCallLogPermissions() }
                )
            )
        }
        if (showSmsFallback) {
            list.add(
                PermissionItemState(
                    icon = Icons.Outlined.MarkChatRead,
                    label = "SMS & Messaging",
                    description = "Optional — allows reading and sending text messages, viewing message threads, and sending quick replies.",
                    granted = smsGranted,
                    isOptional = true,
                    statusOverride = if (smsGranted) "Granted" else "Optional",
                    onClick = { requestSmsPermissions() }
                )
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(
                PermissionItemState(
                    icon = Icons.Outlined.Notifications,
                    label = "Notifications",
                    description = "Required to display incoming call alerts on screen and ongoing call notification controls.",
                    granted = notificationsGranted,
                    onClick = {
                        notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                )
            )
        }
        list
    }

    val requiredPermissions = permissionsList.filter { !it.isOptional }
    val grantedCount = requiredPermissions.count { it.granted }
    val totalCount = requiredPermissions.size
    val isComplete = grantedCount == totalCount

    val animatedProgress by animateFloatAsState(
        targetValue = if (totalCount > 0) grantedCount.toFloat() / totalCount else 0f,
        animationSpec = tween(600),
        label = "progress"
    )

    val primary = MaterialTheme.colorScheme.primary
    val primaryCont = MaterialTheme.colorScheme.primaryContainer
    val secondaryCont = MaterialTheme.colorScheme.secondaryContainer
    val tertiaryCont = MaterialTheme.colorScheme.tertiaryContainer
    val onPrimaryCont = MaterialTheme.colorScheme.onPrimaryContainer

    val grantNextAccess = {
        when {
            !defaultDialerGranted -> DefaultDialerManager.requestDefaultDialer(defaultDialerLauncher, context)
            !callLogGranted -> requestCallLogPermissions()
            !overlayGranted -> openOverlaySettings()
            !notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
            else -> onDismiss()
        }
    }

    ProvideScaledDensity {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // ── Hero header (matching Call Recorder design) ───────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(
                            Brush.linearGradient(
                                colorStops = arrayOf(
                                    0.0f to primaryCont,
                                    0.5f to secondaryCont,
                                    1.0f to tertiaryCont
                                )
                            )
                        )
                ) {
                    // Decorative expressive shapes with continuous rotation
                    val bannerTransition = rememberInfiniteTransition(label = "playPermBannerRot")
                    val rotCw by bannerTransition.animateFloat(
                        initialValue = 0f,
                        targetValue = 360f,
                        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Restart),
                        label = "rotCw"
                    )
                    val rotCcw by bannerTransition.animateFloat(
                        initialValue = 360f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing), RepeatMode.Restart),
                        label = "rotCcw"
                    )
                    val cookie9Shape = remember { playScallopShape(9, 0.80f) }
                    val cloverShape = remember { playScallopShape(4, 0.72f) }
                    val sunnyShape = remember { playScallopShape(12, 0.82f) }

                    // Large scalloped ring top-right
                    Box(
                        Modifier
                            .size(130.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 36.dp, y = (-36).dp)
                            .graphicsLayer { rotationZ = rotCw }
                            .clip(sunnyShape)
                            .background(onPrimaryCont.copy(alpha = 0.11f))
                    )
                    // Medium cookie top-right inner
                    Box(
                        Modifier
                            .size(72.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-4).dp)
                            .graphicsLayer { rotationZ = rotCcw }
                            .clip(cookie9Shape)
                            .background(primary.copy(alpha = 0.18f))
                    )
                    // Large clover bottom-left
                    Box(
                        Modifier
                            .size(110.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-32).dp, y = 32.dp)
                            .graphicsLayer { rotationZ = rotCcw }
                            .clip(cloverShape)
                            .background(onPrimaryCont.copy(alpha = 0.10f))
                    )
                    // Small accent cookie bottom-left inner
                    Box(
                        Modifier
                            .size(50.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-8).dp, y = 8.dp)
                            .graphicsLayer { rotationZ = rotCw }
                            .clip(cookie9Shape)
                            .background(primary.copy(alpha = 0.16f))
                    )
                    // Floating scalloped dot centre-right
                    Box(
                        Modifier
                            .size(22.dp)
                            .align(Alignment.CenterEnd)
                            .offset(x = (-28).dp, y = (-20).dp)
                            .graphicsLayer { rotationZ = rotCw }
                            .clip(cookie9Shape)
                            .background(onPrimaryCont.copy(alpha = 0.24f))
                    )
                    // Floating scalloped dot top-left
                    Box(
                        Modifier
                            .size(16.dp)
                            .offset(x = 28.dp, y = 32.dp)
                            .graphicsLayer { rotationZ = rotCcw }
                            .clip(cloverShape)
                            .background(onPrimaryCont.copy(alpha = 0.20f))
                    )

                    // Skip button in header
                    Surface(
                        onClick = onSkip,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                            .zIndex(2f),
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.18f),
                        contentColor = onPrimaryCont
                    ) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Skip"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        // Expressive scalloped icon badge
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(cookie9Shape)
                                .background(onPrimaryCont.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Shield,
                                contentDescription = null,
                                tint = onPrimaryCont,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("App Permissions"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = onPrimaryCont,
                            letterSpacing = (-0.3).sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Ever Dialer requires the following permissions to handle phone calls, contacts, floating heads, and messages."),
                            style = MaterialTheme.typography.bodySmall,
                            color = onPrimaryCont.copy(alpha = 0.78f),
                            lineHeight = 16.sp
                        )
                    }
                }

                // ── Progress strip (matching Call Recorder design) ─────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Setup Progress"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$grantedCount / $totalCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    PlayWavyProgressIndicator(
                        progress = animatedProgress,
                        color = primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                    )
                }

                // ── Permission rows (matching Call Recorder design) ────────────────
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    permissionsList.forEach { item ->
                        PermissionRow(
                            icon = item.icon,
                            label = item.label,
                            description = item.description,
                            granted = item.granted,
                            statusOverride = item.statusOverride,
                            onClick = item.onClick
                        )
                    }
                }

                // ── Action button (matching Call Recorder design) ──────────────────
                Surface(
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isComplete) {
                                    onDismiss()
                                } else {
                                    grantNextAccess()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            val icon = if (isComplete) Icons.Outlined.Check else Icons.Outlined.LockOpen
                            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isComplete) "Continue" else "Grant Access"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    label: String,
    description: String,
    granted: Boolean,
    statusOverride: String? = null,
    onClick: () -> Unit
) {
    val error = MaterialTheme.colorScheme.error
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVar = MaterialTheme.colorScheme.onSurfaceVariant
    val isLight = MaterialTheme.colorScheme.surface.luminance() >= 0.5f
    val grantedAccent = if (isLight) Color(0xFF2E7D32) else Color(0xFF81C784)
    val grantedContainer = if (isLight) Color(0xFFD9F0DD) else Color(0xFF1D3B22)
    val grantedBadgeBg = if (isLight) Color(0xFFBBE3C2) else Color(0xFF2B5432)

    val bgColor by animateColorAsState(
        targetValue = if (granted) grantedContainer
        else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.28f),
        animationSpec = tween(400),
        label = "bg"
    )
    val iconBgColor by animateColorAsState(
        targetValue = if (granted) grantedBadgeBg
        else MaterialTheme.colorScheme.errorContainer,
        animationSpec = tween(400),
        label = "iconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (granted) grantedAccent else error,
        animationSpec = tween(400),
        label = "iconTint"
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    val ampPx = remember(density) { with(density) { 2.5.dp.toPx() } }
    val rowShape = remember(ampPx) { playWavyPillShape(waves = 8, amplitudePx = ampPx) }
    val badgeShape = remember { playScallopShape(9, 0.80f) }

    Surface(
        shape = rowShape,
        color = bgColor,
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .then(if (!granted) Modifier.clickable { onClick() } else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(badgeShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = onSurface
                )
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(description),
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceVar,
                    lineHeight = 15.sp
                )
            }
            Surface(
                shape = CircleShape,
                color = if (granted) grantedAccent.copy(alpha = 0.16f) else error.copy(alpha = 0.14f),
                modifier = Modifier.then(if (!granted) Modifier.clickable { onClick() } else Modifier)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Outlined.ErrorOutline,
                        contentDescription = null,
                        tint = if (granted) grantedAccent else error,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = statusOverride ?: com.coolappstore.everdialer.by.svhp.controller.util.tr(if (granted) "Granted" else "Required"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (granted) grantedAccent else error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun playScallopShape(lobes: Int, innerRatio: Float): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = minOf(cx, cy)
    val steps = lobes * 16
    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * (2f * PI.toFloat())
        val wave = (1f + cos(lobes * t)) * 0.5f
        val r = maxR * (innerRatio + (1f - innerRatio) * wave)
        val x = cx + r * cos(t)
        val y = cy + r * sin(t)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private fun playWavyPillShape(waves: Int = 8, amplitudePx: Float): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = h / 2f
    val amp = amplitudePx.coerceAtMost(h * 0.12f)
    val flatStart = r.coerceAtMost(w * 0.3f)
    val flatEnd = (w - r).coerceAtLeast(flatStart)
    val span = (flatEnd - flatStart).coerceAtLeast(1f)
    val steps = (waves * 10).coerceAtLeast(24)

    moveTo(flatStart, amp)
    for (i in 1..steps) {
        val frac = i.toFloat() / steps
        val x = flatStart + span * frac
        val y = amp * (1f - cos(frac * waves * 2f * PI.toFloat())) * 0.5f
        lineTo(x, y)
    }
    for (i in 1..16) {
        val a = -PI.toFloat() / 2f + (i.toFloat() / 16f) * PI.toFloat()
        lineTo(flatEnd + r * cos(a), h / 2f + (h / 2f - amp) * sin(a))
    }
    for (i in 1..steps) {
        val frac = i.toFloat() / steps
        val x = flatEnd - span * frac
        val y = h - amp * (1f - cos(frac * waves * 2f * PI.toFloat())) * 0.5f
        lineTo(x, y)
    }
    for (i in 1..16) {
        val a = PI.toFloat() / 2f + (i.toFloat() / 16f) * PI.toFloat()
        lineTo(flatStart + r * cos(a), h / 2f + (h / 2f - amp) * sin(a))
    }
    close()
}

@Composable
private fun PlayWavyProgressIndicator(
    progress: Float,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cy = h / 2f
        val strokeW = 5.dp.toPx()
        val amp = (h - strokeW) * 0.35f
        val waves = 9f
        val steps = 120

        val trackPath = Path()
        for (i in 0..steps) {
            val frac = i.toFloat() / steps
            val x = w * frac
            val y = cy + amp * sin(frac * waves * 2f * PI.toFloat())
            if (i == 0) trackPath.moveTo(x, y) else trackPath.lineTo(x, y)
        }
        drawPath(trackPath, color = trackColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))

        val clamped = progress.coerceIn(0f, 1f)
        if (clamped > 0.005f) {
            val activeSteps = (steps * clamped).toInt().coerceAtLeast(1)
            val activePath = Path()
            for (i in 0..activeSteps) {
                val frac = (i.toFloat() / activeSteps) * clamped
                val x = w * frac
                val y = cy + amp * sin(frac * waves * 2f * PI.toFloat())
                if (i == 0) activePath.moveTo(x, y) else activePath.lineTo(x, y)
            }
            drawPath(activePath, color = color, style = Stroke(width = strokeW, cap = StrokeCap.Round))
        }
    }
}
