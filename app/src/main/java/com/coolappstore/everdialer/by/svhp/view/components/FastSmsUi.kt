package com.coolappstore.everdialer.by.svhp.view.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Telephony
import android.telecom.PhoneAccountHandle
import android.telephony.SubscriptionInfo
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.ContextMenuPrefs
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiFontFamily
import com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiImageMap
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SmsCustomCategory
import com.coolappstore.everdialer.by.svhp.controller.util.formatDate
import com.coolappstore.everdialer.by.svhp.controller.util.formatDateHeader
import com.coolappstore.everdialer.by.svhp.controller.util.formatTimeOnly
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage
import com.coolappstore.everdialer.by.svhp.view.screen.OTP_REGEX
import com.coolappstore.everdialer.by.svhp.view.screen.SmsConversationContextMenuItems
import com.coolappstore.everdialer.by.svhp.view.screen.buildClickableMessageText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class FastSmsRowUi(
    val key: String,
    val conversation: SmsConversation,
    val displayName: String,
    val timeStr: String,
    val draft: String,
    val isPinned: Boolean,
    val isMuted: Boolean
)

@Immutable
data class FastSmsSection(
    val title: String,
    val keyPrefix: String,
    val isTopGroup: Boolean,
    val items: List<FastSmsRowUi>
)

@Immutable
data class FastSmsInboxSnapshot(
    val sections: List<FastSmsSection> = emptyList(),
    val totalFilteredCount: Int = 0
)

suspend fun buildFastSmsInboxSnapshot(
    activeRawConversations: List<SmsConversation>,
    currentFilter: String,
    favoriteNumbers: Set<String>,
    favoriteNames: Set<String>,
    customCategories: List<SmsCustomCategory>,
    pinnedThreads: Set<Long>,
    showAllUnreadOnTop: Boolean,
    use24HourTime: Boolean,
    prefs: PreferenceManager
): FastSmsInboxSnapshot = withContext(Dispatchers.Default) {
    if (activeRawConversations.isEmpty()) return@withContext FastSmsInboxSnapshot()

    val custom = customCategories.firstOrNull { it.id == currentFilter }
    val byFilter = when {
        custom != null -> activeRawConversations.filter { conv ->
            custom.contactPhones.any { numbersLikelyMatch(conv.address, it) }
        }
        currentFilter == "favourites" -> activeRawConversations.filter { conv ->
            favoriteNames.contains(conv.contactName?.trim()?.lowercase()) ||
                favoriteNumbers.any { numbersLikelyMatch(conv.address, it) }
        }
        currentFilter == "contacts" -> activeRawConversations.filter { !it.contactName.isNullOrBlank() }
        currentFilter == "unknown" -> activeRawConversations.filter { it.contactName.isNullOrBlank() }
        currentFilter == "otp" -> activeRawConversations.filter { conv ->
            OTP_REGEX.containsMatchIn(conv.snippet)
        }
        currentFilter == "personal" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isPersonal(conv.snippet, !conv.contactName.isNullOrBlank())
        }
        currentFilter == "transaction" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isTransaction(conv.snippet)
        }
        currentFilter == "offers" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isOffers(conv.snippet)
        }
        currentFilter == "promotions" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isPromotions(conv.snippet)
        }
        currentFilter == "jobs" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isJobs(conv.snippet)
        }
        currentFilter == "scam" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isScam(conv.snippet)
        }
        currentFilter == "spam" -> activeRawConversations.filter { conv ->
            com.coolappstore.everdialer.by.svhp.controller.sms.SmsCategoryClassifier.isSpam(conv.snippet)
        }
        else -> activeRawConversations
    }.sortedByDescending { it.date }

    if (byFilter.isEmpty()) return@withContext FastSmsInboxSnapshot()

    val mutedSet = prefs.getMutedSmsAddresses()
    val mutedClean = mutedSet.map { it.trim().lowercase() }
    val draftCache = HashMap<Long, String>(byFilter.size)
    val mutedCache = HashMap<Long, Boolean>(byFilter.size)

    fun isMutedFast(conv: SmsConversation): Boolean {
        return mutedCache.getOrPut(conv.threadId) {
            if (mutedClean.isEmpty() || conv.address.isBlank()) false
            else {
                val clean = conv.address.trim().lowercase()
                clean in mutedSet || mutedClean.any { it == clean || numbersLikelyMatch(it, clean) }
            }
        }
    }

    fun draftFast(conv: SmsConversation): String {
        return draftCache.getOrPut(conv.threadId) {
            prefs.getSmsDraft(conv.threadId, conv.address)
        }
    }

    val (pinnedConvs, unpinnedConvs) = byFilter.partition { pinnedThreads.contains(it.threadId) }
    val (unreadConvs, remainingUnpinnedConvs) = if (showAllUnreadOnTop) {
        unpinnedConvs.partition { !it.isRead || it.unreadCount > 0 }
    } else {
        emptyList<SmsConversation>() to unpinnedConvs
    }

    val sections = ArrayList<FastSmsSection>()

    if (pinnedConvs.isNotEmpty()) {
        sections.add(
            FastSmsSection(
                title = "Pinned",
                keyPrefix = "pinned",
                isTopGroup = true,
                items = pinnedConvs.map { conv ->
                    FastSmsRowUi(
                        key = "pinned_${conv.threadId}",
                        conversation = conv,
                        displayName = conv.contactName ?: conv.address,
                        timeStr = if (conv.date <= 0) "" else formatDate(conv.date, use24HourTime),
                        draft = draftFast(conv),
                        isPinned = true,
                        isMuted = isMutedFast(conv)
                    )
                }
            )
        )
    }

    if (unreadConvs.isNotEmpty()) {
        sections.add(
            FastSmsSection(
                title = "Unread",
                keyPrefix = "unread",
                isTopGroup = true,
                items = unreadConvs.map { conv ->
                    FastSmsRowUi(
                        key = "unread_${conv.threadId}",
                        conversation = conv,
                        displayName = conv.contactName ?: conv.address,
                        timeStr = if (conv.date <= 0) "" else formatDate(conv.date, use24HourTime),
                        draft = draftFast(conv),
                        isPinned = false,
                        isMuted = isMutedFast(conv)
                    )
                }
            )
        )
    }

    if (remainingUnpinnedConvs.isNotEmpty()) {
        val olderLabel = AppStrings.t("Older")
        val grouped = remainingUnpinnedConvs.groupBy { conv ->
            if (conv.date <= 0) olderLabel else formatDateHeader(conv.date)
        }
        grouped.forEach { (header, convsInGroup) ->
            sections.add(
                FastSmsSection(
                    title = header,
                    keyPrefix = "group_$header",
                    isTopGroup = false,
                    items = convsInGroup.map { conv ->
                        FastSmsRowUi(
                            key = "conv_${conv.threadId}",
                            conversation = conv,
                            displayName = conv.contactName ?: conv.address,
                            timeStr = if (conv.date <= 0) "" else formatTimeOnly(conv.date, use24HourTime),
                            draft = draftFast(conv),
                            isPinned = false,
                            isMuted = isMutedFast(conv)
                        )
                    }
                )
            )
        }
    }

    FastSmsInboxSnapshot(sections = sections, totalFilteredCount = byFilter.size)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FastConversationRow(
    row: FastSmsRowUi,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    isMenuOpen: Boolean,
    autoColor: Boolean,
    showAvatar: Boolean,
    itemShape: Shape,
    leftAction: SwipeActionItem?,
    rightAction: SwipeActionItem?,
    swipeLeftKey: String,
    swipeRightKey: String,
    onSwipeAction: (String) -> Unit,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onDismissMenu: () -> Unit,
    context: Context,
    prefs: PreferenceManager,
    smsVM: SmsViewModel,
    hasTwoSims: Boolean,
    account1: PhoneAccountHandle?,
    account2: PhoneAccountHandle?,
    selectedThreadIds: SnapshotStateList<Long>,
    onDeleteRequest: () -> Unit
) {
    val conv = row.conversation
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        !conv.isRead -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> Color.Transparent
    }
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var avatarCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val recordOrigin: () -> Unit = {
        avatarCoords?.takeIf { it.isAttached }?.let { coords ->
            val center = coords.boundsInRoot().center
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: rowCoords?.takeIf { it.isAttached }?.let { coords ->
            val bounds = coords.boundsInRoot()
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                bounds.left + 38f, bounds.center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.12f, 0.5f)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        SwipeableItemContainer(
            leftAction = leftAction,
            rightAction = rightAction,
            onSwipeLeft = { onSwipeAction(swipeLeftKey) },
            onSwipeRight = { onSwipeAction(swipeRightKey) },
            enabled = !isSelectionMode,
            shape = itemShape
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { rowCoords = it }
                    .clip(itemShape)
                    .background(bgColor)
                    .combinedClickable(
                        onClick = {
                            recordOrigin()
                            onClick()
                        },
                        onLongClick = onLongClick
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val selectionFraction by animateFloatAsState(
                    targetValue = if (isSelectionMode) 1f else 0f,
                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                    label = "smsListSelectionCheckbox"
                )
                if (selectionFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .width(44.dp * selectionFraction)
                            .height(40.dp)
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onClick() },
                            modifier = Modifier.graphicsLayer {
                                alpha = selectionFraction
                                val s = 0.72f + (0.28f * selectionFraction)
                                scaleX = s
                                scaleY = s
                            }
                        )
                    }
                }

                if (showAvatar) {
                    RivoAvatar(
                        name = row.displayName,
                        photoUri = conv.photoUri,
                        autoColorAvatars = autoColor,
                        obeySolidIcons = false,
                        size = 48.dp,
                        modifier = Modifier.onGloballyPositioned { avatarCoords = it },
                        onClick = {
                            recordOrigin()
                            onAvatarClick()
                        }
                    )
                    Spacer(Modifier.width(14.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    val customEmojiFont = LocalCustomEmojiFontFamily.current
                    val customEmojiMap = LocalCustomEmojiImageMap.current
                    val customInlineEmoji = remember(customEmojiMap) {
                        CustomEmojiPackManager.buildEmojiInlineContent(customEmojiMap)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f, fill = false),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val titleAnnotated = remember(row.displayName, customEmojiFont, customEmojiMap) {
                                buildAnnotatedString {
                                    CustomEmojiPackManager.appendTextWithCustomEmojis(this, row.displayName, customEmojiFont, customEmojiMap)
                                }
                            }
                            Text(
                                text = titleAnnotated,
                                inlineContent = customInlineEmoji,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (!conv.isRead) FontWeight.Bold else FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (row.isPinned) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Default.PushPin,
                                    contentDescription = "Pinned",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            if (row.isMuted) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Default.NotificationsOff,
                                    contentDescription = "Muted",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        if (row.timeStr.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = row.timeStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!conv.isRead) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                fontWeight = if (!conv.isRead) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (row.draft.isNotBlank()) {
                            val draftColor = MaterialTheme.colorScheme.error
                            val draftAnnotated = remember(row.draft, draftColor, customEmojiFont, customEmojiMap) {
                                buildAnnotatedString {
                                    withStyle(SpanStyle(color = draftColor, fontWeight = FontWeight.SemiBold)) {
                                        append("Draft: ")
                                    }
                                    CustomEmojiPackManager.appendTextWithCustomEmojis(this, row.draft, customEmojiFont, customEmojiMap)
                                }
                            }
                            Text(
                                text = draftAnnotated,
                                inlineContent = customInlineEmoji,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            val snippetRaw = conv.snippet.ifBlank { com.coolappstore.everdialer.by.svhp.controller.util.tr("No message text") }
                            val snippetAnnotated = remember(snippetRaw, customEmojiFont, customEmojiMap) {
                                buildAnnotatedString {
                                    CustomEmojiPackManager.appendTextWithCustomEmojis(this, snippetRaw, customEmojiFont, customEmojiMap)
                                }
                            }
                            Text(
                                text = snippetAnnotated,
                                inlineContent = customInlineEmoji,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (!conv.isRead) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (!conv.isRead) FontWeight.Medium else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (!conv.isRead) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                }
            }
        }

        if (isMenuOpen) {
            RivoDropdownMenu(
                expanded = true,
                onDismissRequest = onDismissMenu
            ) {
                SmsConversationContextMenuItems(
                    context = context,
                    prefs = prefs,
                    smsVM = smsVM,
                    conv = conv,
                    isPinned = row.isPinned,
                    isMuted = row.isMuted,
                    hasTwoSims = hasTwoSims,
                    account1 = account1,
                    account2 = account2,
                    selectedThreadIds = selectedThreadIds,
                    onDismiss = onDismissMenu,
                    onDeleteRequest = onDeleteRequest
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FastChatBubble(
    message: SmsMessage,
    timeStr: String,
    fontSize: TextUnit,
    outgoingCustomColor: Color?,
    incomingCustomColor: Color?,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    isPinned: Boolean,
    isStarred: Boolean,
    reactionEmoji: String? = null,
    showSimInChat: Boolean,
    sortedSims: List<SubscriptionInfo>,
    subIdToSlotMap: Map<Int, Int> = emptyMap(),
    bubbleShape: Shape,
    isModernBubble: Boolean = false,
    showTail: Boolean = true,
    rowShape: Shape,
    mmsImageShape: Shape,
    isMenuOpen: Boolean,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onBubbleClick: () -> Unit,
    onSelectClick: () -> Unit,
    onCopyClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onDownloadClick: (() -> Unit)? = null,
    onOpenReactionPicker: () -> Unit = {},
    onSetReaction: (String?) -> Unit = {},
    prefs: PreferenceManager,
    smsVM: SmsViewModel
) {
    val isOut = message.isOutgoing
    val baseBubbleColor = if (isOut) {
        outgoingCustomColor ?: MaterialTheme.colorScheme.primaryContainer
    } else {
        incomingCustomColor ?: MaterialTheme.colorScheme.surfaceVariant
    }
    val bubbleColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else baseBubbleColor,
        animationSpec = tween(durationMillis = 260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "bubbleSelColor"
    )
    val rowBg by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = tween(durationMillis = 260, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "rowSelBg"
    )
    val selectionFraction by animateFloatAsState(
        targetValue = if (isSelectionMode) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "selectionCheckboxAnim"
    )
    val textColor = if (outgoingCustomColor != null || incomingCustomColor != null) {
        val lum = 0.299f * baseBubbleColor.red + 0.587f * baseBubbleColor.green + 0.114f * baseBubbleColor.blue
        if (lum > 0.55f) Color(0xFF1C1B1F) else Color(0xFFF4EFF4)
    } else {
        if (isOut) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    }
    val timeColor = textColor.copy(alpha = 0.7f)

    val rowInteractionSource = remember { MutableInteractionSource() }
    val bubbleInteractionSource = remember { MutableInteractionSource() }
    val isBubblePressed by bubbleInteractionSource.collectIsPressedAsState()
    val bubblePressScale by animateFloatAsState(
        targetValue = if (isBubblePressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "bubblePressScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (isSelected) Modifier.background(rowBg, rowShape) else Modifier)
            .combinedClickable(
                interactionSource = rowInteractionSource,
                indication = null,
                onClick = { if (isSelectionMode) onBubbleClick() },
                onLongClick = {
                    if (!isSelectionMode) onOpenMenu() else onBubbleClick()
                }
            ),
        horizontalArrangement = if (isOut) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isOut) {
            Box(
                modifier = Modifier
                    .width(44.dp * selectionFraction)
                    .height(40.dp)
                    .clipToBounds(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (selectionFraction > 0.01f) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { if (isSelectionMode) onBubbleClick() },
                        modifier = Modifier
                            .requiredSize(40.dp)
                            .graphicsLayer {
                                alpha = selectionFraction
                                val s = 0.65f + 0.35f * selectionFraction
                                scaleX = s
                                scaleY = s
                            }
                    )
                }
            }
        }

        Box {
            Surface(
                shape = bubbleShape,
                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                color = bubbleColor,
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .graphicsLayer {
                        scaleX = bubblePressScale
                        scaleY = bubblePressScale
                    }
                    .clip(bubbleShape)
                    .combinedClickable(
                        interactionSource = bubbleInteractionSource,
                        indication = LocalIndication.current,
                        onClick = { if (isSelectionMode) onBubbleClick() },
                        onLongClick = {
                            if (!isSelectionMode) onOpenMenu() else onBubbleClick()
                        }
                    )
            ) {
                Column(
                    modifier = Modifier.padding(
                        start = if (isModernBubble && !isOut) 20.dp else 14.dp,
                        end = if (isModernBubble && isOut) 20.dp else 14.dp,
                        top = if (isModernBubble) 10.dp else if (showTail && !isOut) 23.dp else 9.dp,
                        bottom = if (isModernBubble) (if (showTail) 12.dp else 10.dp) else if (showTail && isOut) 23.dp else 9.dp
                    )
                ) {
                    if (message.isMms && message.parts.isNotEmpty()) {
                        val bubbleCtx = LocalContext.current
                        message.parts.filter { !it.uri.isNullOrBlank() }.forEach { part ->
                            val partUri = remember(part.uri) { Uri.parse(part.uri) }
                            val openPart: () -> Unit = {
                                try {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(partUri, part.contentType)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    bubbleCtx.startActivity(viewIntent)
                                } catch (_: Throwable) {
                                    Toast.makeText(
                                        bubbleCtx,
                                        AppStrings.t("No app found to open attachment"),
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
                                        .heightIn(max = 240.dp)
                                        .clip(mmsImageShape)
                                        .combinedClickable(
                                            onClick = { if (isSelectionMode) onBubbleClick() else openPart() },
                                            onLongClick = { if (!isSelectionMode) onOpenMenu() else onBubbleClick() }
                                        )
                                        .padding(bottom = 6.dp)
                                )
                            } else if (part.isAudio) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                        .clip(mmsImageShape)
                                        .combinedClickable(
                                            onClick = { if (isSelectionMode) onBubbleClick() },
                                            onLongClick = { if (!isSelectionMode) onOpenMenu() else onBubbleClick() }
                                        )
                                ) {
                                    ChatVoiceMessagePlayer(
                                        uriStr = part.uri!!,
                                        textColor = textColor,
                                        accentColor = MaterialTheme.colorScheme.primary,
                                        isSelectionMode = isSelectionMode,
                                        onSelectionClick = onBubbleClick
                                    )
                                }
                            } else {
                                val attachIcon = when {
                                    part.isVideo -> Icons.Outlined.Videocam
                                    else -> Icons.AutoMirrored.Outlined.InsertDriveFile
                                }
                                val attachLabel = part.fileName?.takeIf { it.isNotBlank() } ?: when {
                                    part.isVideo -> "Video attachment"
                                    else -> part.contentType
                                }
                                Surface(
                                    shape = mmsImageShape,
                                    color = textColor.copy(alpha = 0.08f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 6.dp)
                                        .clip(mmsImageShape)
                                        .combinedClickable(
                                            onClick = { if (isSelectionMode) onBubbleClick() else openPart() },
                                            onLongClick = { if (!isSelectionMode) onOpenMenu() else onBubbleClick() }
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

                    if (message.body.isNotBlank()) {
                        val linkColor = MaterialTheme.colorScheme.primary
                        val customFontFamily = LocalCustomEmojiFontFamily.current
                        val customImageMap = LocalCustomEmojiImageMap.current
                        val providedInlineContent = com.coolappstore.everdialer.by.svhp.controller.util.LocalCustomEmojiInlineContent.current
                        val annotatedBody = remember(message.body, linkColor, customFontFamily, customImageMap) {
                            buildClickableMessageText(message.body, linkColor, customFontFamily, customImageMap)
                        }
                        val inlineContent = providedInlineContent ?: remember(customImageMap) {
                            CustomEmojiPackManager.buildEmojiInlineContent(customImageMap)
                        }
                        Text(
                            text = annotatedBody,
                            inlineContent = inlineContent,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = fontSize),
                            color = textColor
                        )
                    }

                    Spacer(Modifier.height(3.dp))
                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AnimatedVisibility(
                            visible = isPinned,
                            enter = fadeIn(tween(220)) + scaleIn(
                                initialScale = 0.5f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                            ) + expandHorizontally(tween(220)),
                            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.5f, animationSpec = tween(180)) + shrinkHorizontally(tween(180))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = timeColor,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        AnimatedVisibility(
                            visible = isStarred,
                            enter = fadeIn(tween(220)) + scaleIn(
                                initialScale = 0.5f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                            ) + expandHorizontally(tween(220)),
                            exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.5f, animationSpec = tween(180)) + shrinkHorizontally(tween(180))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Starred",
                                tint = Color(0xFFFFB300),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        if (showSimInChat) {
                            val simSlot = when {
                                message.subId != null && message.subId >= 0 -> {
                                    sortedSims.firstOrNull { it.subscriptionId == message.subId }?.simSlotIndex
                                        ?: subIdToSlotMap[message.subId]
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
                            text = timeStr,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = timeColor
                        )
                        if (isOut) {
                            val isFailed = message.type == Telephony.Sms.MESSAGE_TYPE_FAILED ||
                                message.deliveryStatus >= Telephony.Sms.STATUS_FAILED
                            val isSending = message.type == Telephony.Sms.MESSAGE_TYPE_OUTBOX ||
                                message.type == Telephony.Sms.MESSAGE_TYPE_QUEUED
                            val isDelivered = !isFailed && !isSending &&
                                message.deliveryStatus == Telephony.Sms.STATUS_COMPLETE
                            val iconVector = when {
                                isFailed -> Icons.Default.ErrorOutline
                                isSending -> Icons.Default.Schedule
                                isDelivered -> Icons.Default.DoneAll
                                else -> Icons.Default.Check
                            }
                            val iconTint = when {
                                isFailed -> MaterialTheme.colorScheme.error
                                isDelivered -> textColor.copy(alpha = 0.9f)
                                else -> timeColor
                            }
                            val iconSize = if (isDelivered) 14.dp else 13.dp
                            AnimatedContent(
                                targetState = Triple(iconVector, iconTint, iconSize),
                                transitionSpec = {
                                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.72f, animationSpec = tween(240))) togetherWith
                                        (fadeOut(tween(160)) + scaleOut(targetScale = 0.72f, animationSpec = tween(160)))
                                },
                                label = "deliveryStatusAnim"
                            ) { (vec, tint, sz) ->
                                Icon(
                                    imageVector = vec,
                                    contentDescription = when {
                                        isFailed -> "Failed"
                                        isSending -> "Sending"
                                        isDelivered -> "Delivered"
                                        else -> "Sent"
                                    },
                                    tint = tint,
                                    modifier = Modifier.size(sz)
                                )
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = !reactionEmoji.isNullOrBlank(),
                        enter = fadeIn(tween(280, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))) +
                            scaleIn(
                                initialScale = 0.35f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            ) +
                            expandVertically(
                                expandFrom = Alignment.Top,
                                animationSpec = tween(280, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f))
                            ),
                        exit = fadeOut(tween(200)) +
                            scaleOut(targetScale = 0.35f, animationSpec = tween(200)) +
                            shrinkVertically(
                                shrinkTowards = Alignment.Top,
                                animationSpec = tween(220)
                            ),
                        modifier = Modifier.align(if (isOut) Alignment.End else Alignment.Start)
                    ) {
                        val badgeInteraction = remember { MutableInteractionSource() }
                        val isBadgePressed by badgeInteraction.collectIsPressedAsState()
                        val badgeScale by animateFloatAsState(
                            targetValue = if (isBadgePressed) 0.85f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "reactionBadgeScale"
                        )
                        Column {
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                shadowElevation = 1.dp,
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = badgeScale
                                        scaleY = badgeScale
                                    }
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = badgeInteraction,
                                        indication = LocalIndication.current
                                    ) { onSetReaction(null) }
                            ) {
                                AnimatedContent(
                                    targetState = reactionEmoji.orEmpty(),
                                    transitionSpec = {
                                        (fadeIn(tween(260)) + scaleIn(
                                            initialScale = 0.45f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )) togetherWith (fadeOut(tween(150)) + scaleOut(targetScale = 0.55f, animationSpec = tween(150)))
                                    },
                                    label = "reactionEmojiContent"
                                ) { emoji ->
                                    Text(
                                        text = emoji,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val visibleMsgKeys = remember {
                ContextMenuPrefs.resolvedKeys(
                    prefs,
                    ContextMenuPrefs.SECTION_SMS_CHAT,
                    listOf("pin_message", "star_message", "select", "copy_text", "search_web", "delete")
                )
            }
            val hasDownloadableAttachments = message.isMms && message.parts.any { !it.uri.isNullOrBlank() }
            val menuScope = rememberCoroutineScope()
            val menuCtx = LocalContext.current
            RivoDropdownMenu(
                expanded = isMenuOpen,
                onDismissRequest = onDismissMenu,
                slowAnimation = true
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("❤️", "👍", "😂", "😮", "😢", "🙏").forEach { emoji ->
                        val isSelectedEmoji = reactionEmoji == emoji
                        val emojiInteraction = remember { MutableInteractionSource() }
                        val isPressed by emojiInteraction.collectIsPressedAsState()
                        val clickPopScale = remember { Animatable(1f) }
                        val pressScale by animateFloatAsState(
                            targetValue = if (isPressed) 0.82f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "emojiPressScale"
                        )
                        val emojiBg by animateColorAsState(
                            targetValue = if (isSelectedEmoji) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = tween(220),
                            label = "emojiBg"
                        )
                        Surface(
                            shape = CircleShape,
                            color = emojiBg,
                            modifier = Modifier
                                .size(30.dp)
                                .graphicsLayer {
                                    val s = pressScale * clickPopScale.value
                                    scaleX = s
                                    scaleY = s
                                }
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = emojiInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    menuScope.launch {
                                        clickPopScale.animateTo(
                                            1.28f,
                                            spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMedium
                                            )
                                        )
                                        onSetReaction(if (isSelectedEmoji) null else emoji)
                                        onDismissMenu()
                                        clickPopScale.snapTo(1f)
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 15.sp)
                            }
                        }
                    }

                    // Plus button to open the full emoji selector window
                    val plusInteraction = remember { MutableInteractionSource() }
                    val isPlusPressed by plusInteraction.collectIsPressedAsState()
                    val plusScale by animateFloatAsState(
                        targetValue = if (isPlusPressed) 0.85f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "plusReactionScale"
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .size(30.dp)
                            .graphicsLayer {
                                scaleX = plusScale
                                scaleY = plusScale
                            }
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = plusInteraction,
                                indication = LocalIndication.current
                            ) {
                                onDismissMenu()
                                onOpenReactionPicker()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "More emojis",
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
                androidx.compose.material3.HorizontalDivider(
                    modifier = Modifier.padding(vertical = 2.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
                if (hasDownloadableAttachments && onDownloadClick != null) {
                    RivoDropdownMenuItem(
                        text = "Download",
                        icon = Icons.Outlined.Download,
                        iconTint = Color(0xFF4CAF50),
                        onClick = {
                            onDismissMenu()
                            onDownloadClick()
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
                                onDismissMenu()
                                prefs.setSmsMessagePinned(message.id, !isPinned)
                            }
                        )
                        "star_message" -> RivoDropdownMenuItem(
                            text = if (isStarred) "Unstar message" else "Star message",
                            icon = if (isStarred) Icons.Default.StarOutline else Icons.Default.Star,
                            iconTint = Color(0xFFFFB300),
                            onClick = {
                                onDismissMenu()
                                prefs.setSmsMessageStarred(message.id, !isStarred)
                                smsVM.refreshStarredMessages(prefs.getStarredSmsMessages())
                            }
                        )
                        "select" -> RivoDropdownMenuItem(
                            text = "Select",
                            icon = Icons.Default.SelectAll,
                            iconTint = Color(0xFF2196F3),
                            onClick = {
                                onDismissMenu()
                                onSelectClick()
                            }
                        )
                        "copy_text" -> RivoDropdownMenuItem(
                            text = "Copy text",
                            icon = Icons.Default.ContentCopy,
                            iconTint = Color(0xFF009688),
                            onClick = {
                                onDismissMenu()
                                onCopyClick()
                            }
                        )
                        "search_web" -> if (message.body.isNotBlank()) {
                            RivoDropdownMenuItem(
                                text = "Search web",
                                icon = Icons.Default.Search,
                                iconTint = Color(0xFF1976D2),
                                onClick = {
                                    onDismissMenu()
                                    com.coolappstore.everdialer.by.svhp.controller.util.searchNumberOnWeb(menuCtx, message.body)
                                }
                            )
                        }
                        "delete" -> RivoDropdownMenuItem(
                            text = "Delete",
                            icon = Icons.Outlined.Delete,
                            iconTint = MaterialTheme.colorScheme.error,
                            isDestructive = true,
                            onClick = {
                                onDismissMenu()
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }

        if (isOut) {
            Box(
                modifier = Modifier
                    .width(44.dp * selectionFraction)
                    .height(40.dp)
                    .clipToBounds(),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (selectionFraction > 0.01f) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { if (isSelectionMode) onBubbleClick() },
                        modifier = Modifier
                            .requiredSize(40.dp)
                            .graphicsLayer {
                                alpha = selectionFraction
                                val s = 0.65f + 0.35f * selectionFraction
                                scaleX = s
                                scaleY = s
                            }
                    )
                }
            }
        }
    }
}
