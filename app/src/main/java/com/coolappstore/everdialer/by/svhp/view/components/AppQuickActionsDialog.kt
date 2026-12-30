package com.coolappstore.everdialer.by.svhp.view.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.PhoneCallback
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PfpShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.toPfpShape
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import org.koin.compose.koinInject
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.deduplicatePhoneNumbers
import com.coolappstore.everdialer.by.svhp.controller.util.WHATSAPP_PACKAGES
import com.coolappstore.everdialer.by.svhp.controller.util.getGoogleMeetIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getTelegramIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getTruecallerIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getWhatsAppBusinessIcon
import com.coolappstore.everdialer.by.svhp.controller.util.getWhatsAppIcon
import com.coolappstore.everdialer.by.svhp.controller.util.isAnyPackageInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isGoogleMeetInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isTelegramInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isTruecallerInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isWhatsAppBusinessInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.isWhatsAppInstalled
import com.coolappstore.everdialer.by.svhp.controller.util.openTelegramChat
import com.coolappstore.everdialer.by.svhp.controller.util.openTruecaller
import com.coolappstore.everdialer.by.svhp.controller.util.openWhatsAppBusinessChat
import com.coolappstore.everdialer.by.svhp.controller.util.openWhatsAppChat
import com.coolappstore.everdialer.by.svhp.controller.util.startGoogleMeetVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startGoogleMeetVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startTelegramVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startTelegramVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppBusinessVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppBusinessVoiceCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppVideoCall
import com.coolappstore.everdialer.by.svhp.controller.util.startWhatsAppVoiceCall

data class QuickActionItem(
    val icon: ImageVector,
    val label: String,
    val subtitle: String? = null,
    val onClick: () -> Unit
)

/**
 * Material 3 Expressive floating popup shown after tapping a Social app or "Call/Chat Via" entry.
 */
@Composable
fun AppQuickActionsDialog(
    appName: String,
    appIcon: ImageBitmap? = null,
    subtitle: String? = null,
    onChat: (() -> Unit)? = null,
    onVoiceCall: (() -> Unit)? = null,
    onVideoCall: (() -> Unit)? = null,
    extraActions: List<QuickActionItem> = emptyList(),
    onDismiss: () -> Unit
) {
    val prefs = koinInject<PreferenceManager>()
    val predictiveBackEnabled = remember { prefs.getBoolean(PreferenceManager.KEY_PREDICTIVE_BACK_GESTURE, true) }
    val backScale = remember { Animatable(1f) }
    val backAlpha = remember { Animatable(1f) }
    var contentVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        contentVisible = true
    }

    val actions = remember(onChat, onVoiceCall, onVideoCall, extraActions) {
        buildList {
            if (onChat != null) {
                add(QuickActionItem(Icons.AutoMirrored.Filled.Chat, "Chat", "Send a message", onChat))
            }
            if (onVoiceCall != null) {
                add(QuickActionItem(Icons.Default.Call, "Voice Call", "Start an audio call", onVoiceCall))
            }
            if (onVideoCall != null) {
                add(QuickActionItem(Icons.Default.Videocam, "Video Call", "Start a video call", onVideoCall))
            }
            addAll(extraActions)
        }
    }

    val cardCorner = LocalCardCornerRadius.current.value.coerceAtLeast(20f)
    val dialogShape = RoundedCornerShape((cardCorner * 1.15f).dp)
    val heroBadgeShape = remember { PfpShapeRegistry.Clover4.shape }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity {
            PredictiveBackHandler(enabled = predictiveBackEnabled) { progressFlow ->
                try {
                    progressFlow.collect { backEvent ->
                        val p = backEvent.progress
                        backScale.snapTo(1f - p * 0.28f)
                        backAlpha.snapTo(1f - p * 0.45f)
                    }
                    onDismiss()
                } catch (e: CancellationException) {
                    backScale.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                    backAlpha.animateTo(1f, spring(stiffness = Spring.StiffnessMediumLow))
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedVisibility(
                    visible = contentVisible,
                    enter = fadeIn(tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                        scaleIn(
                            initialScale = 0.86f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                ) {
                    Surface(
                        shape = dialogShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        tonalElevation = 6.dp,
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 360.dp)
                            .scale(backScale.value)
                            .alpha(backAlpha.value)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Expressive Hero Badge + App Name
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(heroBadgeShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                if (appIcon != null) {
                                    Image(
                                        bitmap = appIcon,
                                        contentDescription = appName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Chat,
                                        contentDescription = appName,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = appName,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.height(18.dp))

                            // Staggered Expressive Action Pills
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                actions.forEachIndexed { idx, action ->
                                    var rowVisible by remember { mutableStateOf(false) }
                                    LaunchedEffect(Unit) {
                                        delay(idx * 45L)
                                        rowVisible = true
                                    }
                                    val (badgeBg, badgeFg) = when (idx % 3) {
                                        0 -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                                        1 -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                                    }
                                    AnimatedVisibility(
                                        visible = rowVisible,
                                        enter = fadeIn(tween(240, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                                            slideInVertically(tween(260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) { it / 2 }
                                    ) {
                                        AppQuickActionCard(
                                            icon = action.icon,
                                            label = action.label,
                                            subtitle = action.subtitle,
                                            badgeContainerColor = badgeBg,
                                            badgeContentColor = badgeFg,
                                            onClick = action.onClick
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            FilledTonalButton(
                                onClick = onDismiss,
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppQuickActionCard(
    icon: ImageVector,
    label: String,
    subtitle: String?,
    badgeContainerColor: Color,
    badgeContentColor: Color,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "quickActionCardScale"
    )
    val cardShape = RoundedCornerShape(22.dp)
    Surface(
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.72f),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(badgeContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeContentColor,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Self-contained "Call/Chat Via" flow: an app picker (WhatsApp/Telegram, whichever are
 * installed) followed by that app's Chat/Voice Call/Video Call [AppQuickActionsDialog]. Shared by
 * every long-press context menu that offers "Call/Chat Via" (Favourites, Call Logs, Contacts, and
 * the Dialpad's own long-press menu) plus the Dialpad call button's long-press, so all of them
 * present the exact same picker and popup for a given [phoneNumber].
 *
 * [showPicker] is owned by the caller (typically toggled true from a menu item's onClick, right
 * after that menu closes itself). Once an app is chosen here, the Chat/Voice Call/Video Call
 * dialog is tracked internally and needs no further involvement from the caller.
 *
 * [showGoogleMeet] additionally lists a "Google Meet" entry below Telegram; tapping it opens the
 * same Voice Call / Video Call popup as WhatsApp/Telegram (no Chat row, since Meet has none) and
 * places a real Meet call the same way Google's own Contacts app does. [showFakeCall] additionally
 * lists a "Fake Call" entry below Google Meet, invoking [onFakeCall] on tap — off by default since
 * only the Dialpad's call button long-press opts into it.
 */
@Composable
fun CallChatViaOverlay(
    phoneNumber: String?,
    showPicker: Boolean,
    onPickerDismiss: () -> Unit,
    showGoogleMeet: Boolean = false,
    showFakeCall: Boolean = false,
    onFakeCall: (() -> Unit)? = null,
    // All of this contact's saved numbers (e.g. one with a country code, one without). When there
    // are 2+, picking WhatsApp/Telegram/Google Meet first asks which number to use instead of
    // silently defaulting to [phoneNumber] — which fixed the app to whichever number happened to
    // be saved first, even if that's not the one actually registered on WhatsApp/Meet/etc.
    phoneNumbers: List<String> = phoneNumber?.let { listOf(it) } ?: emptyList()
) {
    val prefs = koinInject<PreferenceManager>()
    val hideDuplicates = remember { prefs.getBoolean(PreferenceManager.KEY_HIDE_DUPLICATE_NUMBERS_IN_CONTACT, true) }
    val allNumbers = remember(phoneNumbers, hideDuplicates) {
        val raw = phoneNumbers.filter { it.isNotBlank() }.distinct()
        if (hideDuplicates) deduplicatePhoneNumbers(raw) else raw
    }
    if (allNumbers.isEmpty()) return
    val context = LocalContext.current
    // App chosen from the picker but still waiting on a number pick (only used when the contact
    // has 2+ numbers); null once a number has been picked (or there was only one to begin with).
    var pendingAppForNumberPick by remember { mutableStateOf<String?>(null) }
    var showAppQuickActions by remember { mutableStateOf<String?>(null) }
    var selectedNumber by remember { mutableStateOf<String?>(null) }

    fun chooseApp(app: String) {
        if (app == "truecaller") {
            if (allNumbers.size > 1) {
                pendingAppForNumberPick = "truecaller"
            } else {
                openTruecaller(context, allNumbers.first())
            }
            return
        }
        if (app == "send_text") {
            if (allNumbers.size > 1) {
                pendingAppForNumberPick = "send_text"
            } else {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:${allNumbers.first()}"))
                context.startActivity(intent)
            }
            return
        }
        if (allNumbers.size > 1) {
            pendingAppForNumberPick = app
        } else {
            selectedNumber = allNumbers.first()
            showAppQuickActions = app
        }
    }

    if (showPicker) {
        val hasWhatsApp = remember(context) { isWhatsAppInstalled(context) }
        val hasWhatsAppBusiness = remember(context) { isWhatsAppBusinessInstalled(context) }
        val hasTelegram = remember(context) { isTelegramInstalled(context) }
        val hasGoogleMeet = remember(context, showGoogleMeet) { showGoogleMeet && isGoogleMeetInstalled(context) }
        val hasTruecaller = remember(context) { isTruecallerInstalled(context) }
        val hasAnyApp = true

        if (hasAnyApp) {
            RivoDropdownMenu(expanded = showPicker, onDismissRequest = onPickerDismiss) {
                if (hasWhatsApp) {
                    RivoDropdownMenuItem(
                        text = "WhatsApp",
                        iconBitmap = remember(context) { getWhatsAppIcon(context) },
                        onClick = { onPickerDismiss(); chooseApp("whatsapp") }
                    )
                }
                if (hasWhatsAppBusiness) {
                    RivoDropdownMenuItem(
                        text = "WhatsApp Business",
                        iconBitmap = remember(context) { getWhatsAppBusinessIcon(context) },
                        onClick = { onPickerDismiss(); chooseApp("whatsapp_business") }
                    )
                }
                if (hasTelegram) {
                    RivoDropdownMenuItem(
                        text = "Telegram",
                        iconBitmap = remember(context) { getTelegramIcon(context) },
                        onClick = { onPickerDismiss(); chooseApp("telegram") }
                    )
                }
                if (hasGoogleMeet) {
                    RivoDropdownMenuItem(
                        text = "Google Meet",
                        icon = Icons.Default.VideoCall,
                        iconBitmap = remember(context) { getGoogleMeetIcon(context) },
                        onClick = { onPickerDismiss(); chooseApp("googlemeet") }
                    )
                }
                if (hasTruecaller) {
                    RivoDropdownMenuItem(
                        text = "Truecaller",
                        icon = Icons.Default.Search,
                        iconBitmap = remember(context) { getTruecallerIcon(context) },
                        onClick = { onPickerDismiss(); chooseApp("truecaller") }
                    )
                }
                if (showFakeCall && onFakeCall != null) {
                    RivoDropdownMenuItem(
                        text = "Fake Call",
                        icon = Icons.Outlined.PhoneCallback,
                        onClick = { onPickerDismiss(); onFakeCall() }
                    )
                }
                RivoDropdownMenuItem(
                    text = "Send text",
                    icon = Icons.AutoMirrored.Filled.Message,
                    onClick = { onPickerDismiss(); chooseApp("send_text") }
                )
            }
        } else {
            LaunchedEffect(showPicker) {
                onPickerDismiss()
                Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("No messaging or social apps installed"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (pendingAppForNumberPick != null) {
        val app = pendingAppForNumberPick!!
        NumberPickerDialog(
            numbers = allNumbers,
            onDismissRequest = { pendingAppForNumberPick = null },
            onNumberSelected = { number ->
                pendingAppForNumberPick = null
                if (app == "truecaller") {
                    openTruecaller(context, number)
                } else if (app == "send_text") {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("sms:$number"))
                    context.startActivity(intent)
                } else {
                    selectedNumber = number
                    showAppQuickActions = app
                }
            }
        )
    }

    if (showAppQuickActions != null && selectedNumber != null) {
        val app = showAppQuickActions!!
        val number = selectedNumber!!
        val appLabel = when (app) {
            "whatsapp" -> "WhatsApp"
            "whatsapp_business" -> "WhatsApp Business"
            "telegram" -> "Telegram"
            else -> "Google Meet"
        }
        AppQuickActionsDialog(
            appName = appLabel,
            onChat = if (app == "googlemeet") null else {
                {
                    showAppQuickActions = null
                    val opened = when (app) {
                        "whatsapp" -> openWhatsAppChat(context, number)
                        "whatsapp_business" -> openWhatsAppBusinessChat(context, number)
                        else -> openTelegramChat(context, number)
                    }
                    if (!opened) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("$appLabel isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            onVoiceCall = {
                showAppQuickActions = null
                val started = when (app) {
                    "whatsapp" -> startWhatsAppVoiceCall(context, number)
                    "whatsapp_business" -> startWhatsAppBusinessVoiceCall(context, number)
                    "telegram" -> startTelegramVoiceCall(context, number)
                    else -> startGoogleMeetVoiceCall(context, number)
                }
                if (!started) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("$appLabel isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
            },
            onVideoCall = {
                showAppQuickActions = null
                val started = when (app) {
                    "whatsapp" -> startWhatsAppVideoCall(context, number)
                    "whatsapp_business" -> startWhatsAppBusinessVideoCall(context, number)
                    "telegram" -> startTelegramVideoCall(context, number)
                    else -> startGoogleMeetVideoCall(context, number)
                }
                if (!started) android.widget.Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("$appLabel isn't installed"), android.widget.Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAppQuickActions = null }
        )
    }
}
