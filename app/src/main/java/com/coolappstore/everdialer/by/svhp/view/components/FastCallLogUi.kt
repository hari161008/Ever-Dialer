package com.coolappstore.everdialer.by.svhp.view.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.CallLog
import android.text.format.DateUtils
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallMerge
import androidx.compose.material.icons.filled.PhonePaused
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.BlockedNumbersManager
import com.coolappstore.everdialer.by.svhp.controller.util.CallCustomCategory
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.formatCallLogDate
import com.coolappstore.everdialer.by.svhp.controller.util.formatDate
import com.coolappstore.everdialer.by.svhp.controller.util.formatDateHeader
import com.coolappstore.everdialer.by.svhp.controller.util.formatDuration
import com.coolappstore.everdialer.by.svhp.controller.util.formatTimeOnly
import com.coolappstore.everdialer.by.svhp.controller.util.normalizeNumberDigits
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.controller.util.openTruecaller
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.modal.data.RecordingItem
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactEditScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Immutable
data class FastCallLogRowUi(
    val key: String,
    val selectionKey: String,
    val log: CallLogEntry,
    val matchedContact: Contact?,
    val resolvedContactName: String?,
    val displayName: String,
    val headline: String,
    val supporting: String?,
    val avatarName: String?,
    val avatarForcePersonIcon: Boolean,
    val photoUri: String?,
    val secondPhotoUri: String?,
    val resolvedSecondName: String?,
    val isContact: Boolean,
    val isMissed: Boolean,
    val isBlocked: Boolean,
    val showSimBadge: Boolean,
    val showNumberOnSupportingLine: Boolean,
    val totalCallsCount: Int,
    val trailingTime: String,
    val trailingSubText: String?,
    val trailingSubTextUseGroupStyle: Boolean
)

@Immutable
data class FastCallLogSection(
    val header: String,
    val items: List<FastCallLogRowUi>
)

@Immutable
data class FastCallLogSnapshot(
    val sections: List<FastCallLogSection> = emptyList(),
    val topEntryKey: String? = null
)

suspend fun buildFastCallLogSnapshot(
    logs: List<CallLogEntry>,
    contacts: List<Contact>,
    selectedCategoryId: String,
    hiddenIds: Set<String>,
    customCategories: List<CallCustomCategory>,
    config: CallLogDisplayConfig
): FastCallLogSnapshot = withContext(Dispatchers.Default) {
    if (logs.isEmpty()) return@withContext FastCallLogSnapshot()

    val favoriteContactIds = HashSet<String>(contacts.size / 4 + 4)
    val favoritePhoneNumbers = HashSet<String>()
    val contactsById = HashMap<String, Contact>(contacts.size)
    val contactsByDigits = HashMap<String, Contact>(contacts.size * 2)
    for (c in contacts) {
        contactsById[c.id] = c
        if (c.isFavorite) {
            favoriteContactIds.add(c.id)
        }
        for (n in c.phoneNumbers) {
            if (c.isFavorite) favoritePhoneNumbers.add(n)
            val d = normalizeNumberDigits(n)
            if (d.isNotEmpty()) {
                contactsByDigits[d] = c
                if (d.length >= 7) {
                    contactsByDigits[d.takeLast(7)] = c
                }
            }
        }
    }

    val totalCallsMap = HashMap<String, Int>(logs.size)
    for (entry in logs) {
        val key = entry.contactId?.takeIf { it.isNotBlank() }
            ?: entry.number.filter { it.isDigit() }.ifEmpty { entry.number }
        totalCallsMap[key] = (totalCallsMap[key] ?: 0) + entry.count
    }

    val base = if (hiddenIds.isEmpty()) {
        logs
    } else {
        logs.filter { it.contactId == null || it.contactId !in hiddenIds }
    }

    val custom = customCategories.firstOrNull { it.id == selectedCategoryId }
    val filteredLogs = if (custom != null) {
        base.filter { entry ->
            custom.contactPhones.any { numbersLikelyMatch(entry.number, it) }
        }
    } else {
        when (selectedCategoryId) {
            "all" -> base
            "contacts" -> base.filter { it.name != null && it.name != it.number && !it.isCallerIdName }
            "favourites" -> base.filter { log ->
                (log.contactId != null && log.contactId in favoriteContactIds) ||
                    log.number in favoritePhoneNumbers
            }
            "unknown" -> base.filter {
                it.contactId.isNullOrBlank() || it.name.isNullOrEmpty() || it.name == it.number || it.isCallerIdName
            }
            "missed" -> base.filter { it.type == CallLog.Calls.MISSED_TYPE }
            "incoming" -> base.filter { it.type == CallLog.Calls.INCOMING_TYPE }
            "outgoing" -> base.filter { it.type == CallLog.Calls.OUTGOING_TYPE }
            "blocked" -> base.filter { it.type == CallLog.Calls.BLOCKED_TYPE }
            else -> base
        }
    }

    if (filteredLogs.isEmpty()) return@withContext FastCallLogSnapshot()

    val groupedRaw: Map<String, List<CallLogEntry>> = if (config.groupCallsByLatest) {
        val groupedByNumber = LinkedHashMap<String, MutableList<CallLogEntry>>()
        for (entry in filteredLogs) {
            val key = entry.contactId?.takeIf { it.isNotBlank() }
                ?: entry.number.filter { it.isDigit() }.ifEmpty { null }
                ?: "unknown_${entry.date}_${entry.number}"
            groupedByNumber.getOrPut(key) { mutableListOf() }.add(entry)
        }
        val mergedList = groupedByNumber.values.map { list ->
            val first = list.first()
            if (list.size == 1) {
                first
            } else {
                first.copy(
                    types = list.flatMap { it.types },
                    callIds = list.flatMap { it.callIds },
                    dates = list.flatMap { it.dates }
                )
            }
        }
        mapOf("" to mergedList)
    } else {
        filteredLogs.groupBy { formatDateHeader(it.date) }
    }

    val sections = ArrayList<FastCallLogSection>(groupedRaw.size)
    val seenKeys = HashSet<String>(filteredLogs.size * 2)

    for ((header, logsInGroup) in groupedRaw) {
        val rows = ArrayList<FastCallLogRowUi>(logsInGroup.size)
        for (lg in logsInGroup) {
            val contactKey = lg.contactId?.takeIf { it.isNotBlank() }
                ?: lg.number.filter { it.isDigit() }.ifEmpty { lg.number }
            val matchedContact = if (!lg.contactId.isNullOrBlank() && lg.contactId != "0" && lg.contactId != "-1" && lg.contactId != "null") {
                contactsById[lg.contactId]
            } else if (lg.number.isNotBlank()) {
                val digits = normalizeNumberDigits(lg.number)
                contactsByDigits[digits] ?: if (digits.length >= 7) contactsByDigits[digits.takeLast(7)] else null
            } else null

            val secondMatchedContact = if (!lg.secondContactId.isNullOrBlank()) {
                contactsById[lg.secondContactId]
            } else if (!lg.secondNumber.isNullOrBlank()) {
                val digits2 = normalizeNumberDigits(lg.secondNumber)
                contactsByDigits[digits2] ?: if (digits2.length >= 7) contactsByDigits[digits2.takeLast(7)] else null
            } else null
            val resolvedSecondName = secondMatchedContact?.name?.takeIf { it.isNotBlank() }
                ?: lg.secondName?.takeIf { it.isNotBlank() }
            val resolvedSecondPhotoUri = secondMatchedContact?.photoUri ?: lg.secondPhotoUri

            val resolvedContactName = matchedContact?.name?.takeIf { it.isNotBlank() }
                ?: lg.name?.takeIf { it.isNotBlank() && it != lg.number && !lg.isCallerIdName }
            val isContact = resolvedContactName != null
            val isCallerId = !isContact && lg.isCallerIdName && !lg.name.isNullOrBlank() && lg.name != lg.number
            val isHiddenContact = config.hideNames && config.hiddenIds.isNotEmpty() &&
                lg.contactId != null && lg.contactId in config.hiddenIds
            val isMissed = lg.type == CallLog.Calls.MISSED_TYPE
            val isBlocked = lg.type == CallLog.Calls.BLOCKED_TYPE

            val displayName = when {
                lg.isMergedCall || lg.isMultiCall -> {
                    val name1 = (if (isContact) resolvedContactName else lg.name)?.ifBlank { null } ?: lg.number
                    val name2 = resolvedSecondName?.ifBlank { null } ?: lg.secondNumber ?: ""
                    if (name2.isNotBlank()) "$name1 & $name2" else name1
                }
                isHiddenContact -> lg.number
                isContact -> resolvedContactName ?: lg.number
                isCallerId -> lg.name ?: lg.number
                config.nameNonContactsAsUnknown -> "Unknown"
                else -> lg.number
            }

            val headline = buildString {
                append(displayName)
                if (lg.count > 1 && !config.showTotalCallsMade && !lg.isMultiCall) {
                    append(" (${lg.count})")
                }
            }

            val showNumberOnSupportingLine = lg.isMultiCall || (
                !isHiddenContact && (
                    (isContact && config.showNumbersInCallLogs) ||
                        (!isContact && (isCallerId || config.nameNonContactsAsUnknown))
                    )
                )

            val supporting = when {
                lg.isMergedCall -> {
                    val num2 = lg.secondNumber ?: ""
                    if (num2.isNotBlank()) "${lg.number} • $num2" else lg.number
                }
                lg.isMultiCall -> {
                    val num2 = lg.secondNumber ?: ""
                    if (num2.isNotBlank()) "1 active, 1 on hold • ${lg.number} & $num2" else "1 active, 1 on hold"
                }
                showNumberOnSupportingLine -> lg.number
                else -> null
            }

            val avatarSourceName = when {
                lg.isMergedCall -> "Conference"
                lg.isMultiCall -> "Group"
                isHiddenContact -> lg.number
                isContact -> resolvedContactName ?: lg.number
                isCallerId -> lg.name ?: lg.number
                else -> nationalNumberDigits(lg.number).ifEmpty { "Unknown" }
            }

            val trailingTime = formatTimeOnly(lg.date, config.use24HourTime)
            val trailingSubText = if (config.groupCallsByLatest) {
                val dateText = formatCallLogDate(lg.date)
                when {
                    isBlocked && lg.duration > 0 -> "$dateText • ${lg.duration}s"
                    isMissed && config.showMissedCallDuration && lg.duration > 0 -> "$dateText • ${lg.duration}s"
                    config.showTalkTime && !isMissed -> "$dateText • ${formatDuration(lg.duration)}"
                    else -> dateText
                }
            } else {
                when {
                    isBlocked -> if (lg.duration > 0) "${lg.duration}s" else null
                    isMissed -> if (config.showMissedCallDuration && lg.duration > 0) "${lg.duration}s" else null
                    config.showTalkTime -> formatDuration(lg.duration)
                    else -> null
                }
            }

            val baseKey = lg.callIds.firstOrNull()?.toString() ?: "${lg.number}_${lg.date}"
            val uniqueKey = if (seenKeys.add(baseKey)) baseKey else "${baseKey}_${lg.date}_${rows.size}"

            rows.add(
                FastCallLogRowUi(
                    key = uniqueKey,
                    selectionKey = "${lg.number}|${lg.date}",
                    log = lg,
                    matchedContact = matchedContact,
                    resolvedContactName = resolvedContactName,
                    displayName = displayName,
                    headline = headline,
                    supporting = supporting,
                    avatarName = if (config.showAvatars && (!lg.isMultiCall || lg.secondNumber.isNullOrBlank())) avatarSourceName else null,
                    avatarForcePersonIcon = !isContact && !lg.isMultiCall,
                    photoUri = if (config.showAvatars) (matchedContact?.photoUri ?: lg.photoUri) else null,
                    secondPhotoUri = if (config.showAvatars) resolvedSecondPhotoUri else null,
                    resolvedSecondName = resolvedSecondName,
                    isContact = isContact,
                    isMissed = isMissed,
                    isBlocked = isBlocked,
                    showSimBadge = config.showSims && lg.simSlot in 0..1,
                    showNumberOnSupportingLine = showNumberOnSupportingLine,
                    totalCallsCount = totalCallsMap[contactKey] ?: lg.count,
                    trailingTime = trailingTime,
                    trailingSubText = trailingSubText,
                    trailingSubTextUseGroupStyle = config.groupCallsByLatest
                )
            )
        }
        sections.add(FastCallLogSection(header = header, items = rows))
    }

    val topKey = sections.firstOrNull()?.items?.firstOrNull()?.let { "${it.log.number}_${it.log.date}" }
    FastCallLogSnapshot(sections = sections, topEntryKey = topKey)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FastCallLogRow(
    row: FastCallLogRowUi,
    config: CallLogDisplayConfig,
    isSelected: Boolean,
    selectionMode: Boolean,
    isMenuOpen: Boolean,
    badgeShape: Shape,
    swipeShape: Shape,
    navigator: DestinationsNavigator?,
    contactsVM: ContactsViewModel,
    onSelectToggle: (CallLogEntry) -> Unit,
    onSelectMode: (CallLogEntry) -> Unit,
    onTileClick: (CallLogEntry) -> Unit,
    onAvatarClick: (CallLogEntry) -> Unit,
    onButtonClick: (CallLogEntry) -> Unit,
    onDelete: () -> Unit,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    onShowMultiCallPicker: (FastCallLogRowUi) -> Unit,
    onShowAddContactChoiceDialog: (CallLogEntry) -> Unit,
    onShowMoveDialog: (FastCallLogRowUi) -> Unit,
    onShowFakeCallSheet: (CallLogEntry) -> Unit,
    onShowCallChatViaPicker: (FastCallLogRowUi) -> Unit,
    prefs: PreferenceManager
) {
    val context = LocalContext.current
    val log = row.log
    var avatarCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val recordAvatarClick: () -> Unit = {
        avatarCoords?.let { coords ->
            val center = coords.boundsInRoot().center
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                center.x, center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: rowCoords?.let { coords ->
            val bounds = coords.boundsInRoot()
            val rootSize = coords.findRootCoordinates().size
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(
                bounds.left + 38f, bounds.center.y, rootSize.width.toFloat(), rootSize.height.toFloat()
            )
        } ?: com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordNormalized(0.12f, 0.5f)
    }

    val trailingContainerColor = if (row.isMissed || row.isBlocked) {
        if (config.isSaturatedActive) MaterialTheme.colorScheme.error
        else MaterialTheme.colorScheme.errorContainer
    } else {
        if (config.isSaturatedActive) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    }

    val trailingTint = if (row.isMissed || row.isBlocked) {
        if (config.isSaturatedActive) MaterialTheme.colorScheme.onError
        else MaterialTheme.colorScheme.onErrorContainer
    } else {
        if (config.isSaturatedActive) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onPrimaryContainer
    }

    val handleSwipeAction: (String) -> Unit = { actionKey ->
        when (actionKey) {
            "call", "call_back" -> onButtonClick(log)
            "send_text" -> {
                if (log.number.isNotBlank()) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${log.number}")))
                    } catch (_: Exception) {}
                }
            }
            "delete", "delete_call_log" -> {
                if (!DefaultDialerManager.isCallLogAccessAllowed(context)) {
                    Toast.makeText(context, AppStrings.t("Set as Default Phone app to delete call logs"), Toast.LENGTH_SHORT).show()
                } else {
                    try {
                        val allIds = log.callIds.filter { it > 0 }.distinct()
                        if (allIds.isNotEmpty()) {
                            allIds.chunked(500).forEach { chunk ->
                                val inClause = chunk.joinToString(",")
                                context.contentResolver.delete(
                                    CallLog.Calls.CONTENT_URI,
                                    "${CallLog.Calls._ID} IN ($inClause)",
                                    null
                                )
                            }
                        }
                        val targetDates = (log.dates + log.date).distinct()
                        targetDates.chunked(100).forEach { dateChunk ->
                            val placeholders = dateChunk.map { "?" }.joinToString(",")
                            val args = (listOf(log.number) + dateChunk.map { it.toString() }).toTypedArray()
                            context.contentResolver.delete(
                                CallLog.Calls.CONTENT_URI,
                                "${CallLog.Calls.NUMBER} = ? AND ${CallLog.Calls.DATE} IN ($placeholders)",
                                args
                            )
                        }
                        onDelete()
                        Toast.makeText(context, AppStrings.t("Deleted from call log"), Toast.LENGTH_SHORT).show()
                    } catch (_: Exception) {
                        Toast.makeText(context, AppStrings.t("Could not delete"), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "select" -> onSelectMode(log)
            "copy_number" -> {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("phone_number", log.number))
                Toast.makeText(context, AppStrings.t("Number copied"), Toast.LENGTH_SHORT).show()
            }
            "view_contact" -> {
                if (log.isMultiCall && !log.secondNumber.isNullOrBlank()) {
                    recordAvatarClick()
                    onShowMultiCallPicker(row)
                } else if (row.isContact && navigator != null) {
                    recordAvatarClick()
                    navigator.navigate(
                        ContactDetailsScreenDestination(
                            contactId = row.matchedContact?.id ?: log.contactId ?: "null",
                            phoneNumber = log.number
                        )
                    )
                } else if (row.isContact) {
                    recordAvatarClick()
                    onTileClick(log)
                } else {
                    onShowAddContactChoiceDialog(log)
                }
            }
            "edit_contact" -> {
                if (row.isContact && navigator != null) {
                    navigator.navigate(ContactEditScreenDestination(contactId = row.matchedContact?.id ?: log.contactId ?: "null"))
                } else {
                    onShowAddContactChoiceDialog(log)
                }
            }
            "add_to_contacts" -> onShowAddContactChoiceDialog(log)
            "share", "share_contact" -> {
                val shareText = if (row.isContact) "${row.displayName}: ${log.number}" else log.number
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(intent, "Share"))
            }
            "call_chat_via" -> onShowCallChatViaPicker(row)
            "fake_call" -> onShowFakeCallSheet(log)
            "toggle_favorite" -> row.matchedContact?.let { contactsVM.toggleFavorite(it) }
            "block_number" -> {
                val isNumberBlocked = BlockedNumbersManager.isBlocked(context, prefs, log.number)
                BlockedNumbersManager.toggle(context, prefs, log.number)
                Toast.makeText(
                    context,
                    AppStrings.t(if (isNumberBlocked) "Number unblocked" else "Number blocked"),
                    Toast.LENGTH_SHORT
                ).show()
            }
            "search_truecaller" -> {
                if (!openTruecaller(context, log.number)) {
                    Toast.makeText(context, AppStrings.t("Truecaller is not installed"), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        AnimatedVisibility(
            visible = selectionMode,
            enter = fadeIn(tween(220)) + expandHorizontally(tween(220)),
            exit = fadeOut(tween(260)) + shrinkHorizontally(tween(260))
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onSelectToggle(log) },
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            SwipeableItemContainer(
                leftAction = config.leftSwipeAction,
                rightAction = config.rightSwipeAction,
                onSwipeLeft = { handleSwipeAction(config.leftSwipeKey) },
                onSwipeRight = { handleSwipeAction(config.rightSwipeKey) },
                enabled = !selectionMode,
                shape = swipeShape
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { rowCoords = it }
                        .clip(swipeShape)
                        .combinedClickable(
                            onClick = {
                                if (selectionMode) onSelectToggle(log)
                                else if (log.isMultiCall && !log.secondNumber.isNullOrBlank()) {
                                    recordAvatarClick()
                                    onShowMultiCallPicker(row)
                                } else {
                                    recordAvatarClick()
                                    onTileClick(log)
                                }
                            },
                            onLongClick = {
                                if (selectionMode) onSelectToggle(log)
                                else onOpenMenu()
                            }
                        )
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (config.showAvatars) {
                        if (log.isMultiCall && !log.secondNumber.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .onGloballyPositioned { avatarCoords = it }
                                    .clip(CircleShape)
                                    .clickable {
                                        recordAvatarClick()
                                        onShowMultiCallPicker(row)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                val p1 = (if (row.isContact) row.resolvedContactName else log.name)?.ifBlank { null } ?: log.number
                                val p2 = row.resolvedSecondName?.ifBlank { null } ?: log.secondName?.ifBlank { null } ?: log.secondNumber ?: ""
                                DualSplitAvatar(
                                    name1 = p1,
                                    number1 = log.number,
                                    photoUri1 = row.photoUri,
                                    name2 = p2,
                                    number2 = log.secondNumber ?: "",
                                    photoUri2 = row.secondPhotoUri ?: log.secondPhotoUri,
                                    size = 48.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                        } else if (row.avatarName != null || row.photoUri != null) {
                            Box(modifier = Modifier.onGloballyPositioned { avatarCoords = it }) {
                                RivoAvatar(
                                    name = row.avatarName ?: "",
                                    photoUri = row.photoUri,
                                    forcePersonIcon = row.avatarForcePersonIcon,
                                    obeySolidIcons = false,
                                    size = 48.dp,
                                    onClick = {
                                        recordAvatarClick()
                                        onAvatarClick(log.copy(contactId = row.matchedContact?.id ?: log.contactId, photoUri = row.photoUri))
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                        }
                    }

                    val displayHeadline = if (row.avatarName == null || row.headline == "Unknown" || row.headline == "Private" || row.headline == "Private Number" || row.headline == "Hidden Number" || row.headline == "Voicemail") {
                        tr(row.headline)
                    } else {
                        row.headline
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        if ((!row.showNumberOnSupportingLine && row.showSimBadge) || config.showTotalCallsMade) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                if (!row.showNumberOnSupportingLine && row.showSimBadge) {
                                    SimSlotBadge(
                                        slot = log.simSlot,
                                        overrideColor = if (log.simSlot == 0) config.sim1Color else config.sim2Color,
                                        fontSize = 8.sp,
                                        modifier = Modifier.size(width = 14.dp, height = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = displayHeadline,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (config.showTotalCallsMade) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(badgeShape)
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${row.totalCallsCount}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                lineHeight = 12.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = displayHeadline,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (!row.supporting.isNullOrBlank()) {
                            if (row.showNumberOnSupportingLine && row.showSimBadge) {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    SimSlotBadge(
                                        slot = log.simSlot,
                                        overrideColor = if (log.simSlot == 0) config.sim1Color else config.sim2Color,
                                        fontSize = 8.sp,
                                        modifier = Modifier.size(width = 14.dp, height = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = row.supporting,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                }
                            } else {
                                Text(
                                    text = row.supporting,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = row.trailingTime,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (row.isMissed || row.isBlocked) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (row.trailingSubText != null) {
                            Text(
                                text = row.trailingSubText,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 11.sp,
                                color = if (row.trailingSubTextUseGroupStyle) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                } else if (row.isMissed || row.isBlocked) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                },
                                fontWeight = FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val icon = when {
                        log.isMergedCall -> Icons.Default.CallMerge
                        log.isMultiCall -> Icons.Default.PhonePaused
                        log.type == CallLog.Calls.MISSED_TYPE -> Icons.AutoMirrored.Filled.CallMissed
                        log.type == CallLog.Calls.BLOCKED_TYPE -> Icons.Default.Block
                        log.type == CallLog.Calls.INCOMING_TYPE -> Icons.AutoMirrored.Filled.CallReceived
                        log.type == CallLog.Calls.OUTGOING_TYPE -> Icons.AutoMirrored.Filled.CallMade
                        else -> Icons.Default.Call
                    }
                    Surface(
                        shape = CircleShape,
                        color = trailingContainerColor,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                icon,
                                contentDescription = null,
                                tint = trailingTint,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            if (isMenuOpen) {
                CallLogContextMenuDropdown(
                    expanded = true,
                    onDismiss = onDismissMenu,
                    log = log,
                    matchedContact = row.matchedContact,
                    isContact = row.isContact,
                    displayName = row.displayName,
                    fakeCallInContextMenu = config.fakeCallInContextMenu,
                    navigator = navigator,
                    contactsVM = contactsVM,
                    onTileClick = onTileClick,
                    onButtonClick = onButtonClick,
                    onSelectMode = onSelectMode,
                    onDelete = onDelete,
                    onShowMultiCallPicker = { onShowMultiCallPicker(row) },
                    onShowAddContactChoiceDialog = { onShowAddContactChoiceDialog(log) },
                    onShowMoveDialog = { onShowMoveDialog(row) },
                    onShowFakeCallSheet = { onShowFakeCallSheet(log) },
                    onShowCallChatViaPicker = { onShowCallChatViaPicker(row) }
                )
            }
        }
    }
}

@Immutable
data class FastSimpleCallLogRowUi(
    val key: String,
    val log: CallLogEntry,
    val baseHeadlineKey: String,
    val count: Int,
    val supporting: String,
    val matchingRecording: RecordingItem?,
    val isMissedOrBlocked: Boolean,
    val avatarName: String = "",
    val avatarPhotoUri: String? = null,
    val avatarForcePersonIcon: Boolean = true
)

@Immutable
data class FastSimpleCallLogSection(
    val header: String,
    val items: List<FastSimpleCallLogRowUi>
)

suspend fun buildFastSimpleCallLogSections(
    logs: List<CallLogEntry>,
    recordings: List<RecordingItem>,
    contactPhoneNumbers: List<String>,
    use24HourTime: Boolean,
    showMissedCallDuration: Boolean,
    contactNameOverride: String? = null,
    contactPhotoOverride: String? = null,
    isKnownContactOverride: Boolean? = null
): List<FastSimpleCallLogSection> = withContext(Dispatchers.Default) {
    if (logs.isEmpty()) return@withContext emptyList()
    val grouped = logs.groupBy { formatDateHeader(it.date) }
    val seenKeys = HashSet<String>(logs.size)
    grouped.map { (header, logsInGroup) ->
        val rows = logsInGroup.mapIndexed { idx, lg ->
            val isMissed = lg.type == CallLog.Calls.MISSED_TYPE
            val isBlocked = lg.type == CallLog.Calls.BLOCKED_TYPE
            val ringDurationText = if ((isBlocked || (isMissed && showMissedCallDuration)) && lg.duration > 0) {
                AppStrings.t("${lg.duration}s rang")
            } else null
            val durationText = if (isMissed || isBlocked) ringDurationText
            else if (lg.duration > 0) DateUtils.formatElapsedTime(lg.duration) else null
            val count = if (lg.count > 1) lg.count else if (lg.callIds.size > 1) lg.callIds.size else if (lg.types.size > 1) lg.types.size else 1
            val baseHeadlineKey = when (lg.type) {
                CallLog.Calls.INCOMING_TYPE -> "Incoming"
                CallLog.Calls.OUTGOING_TYPE -> "Outgoing"
                CallLog.Calls.MISSED_TYPE -> "Missed"
                CallLog.Calls.BLOCKED_TYPE -> "Blocked"
                else -> "Call"
            }
            val resolvedName = contactNameOverride?.takeIf { it.isNotBlank() }
                ?: lg.name?.takeIf { it.isNotBlank() && it != lg.number && !lg.isCallerIdName }
            val isContact = isKnownContactOverride ?: (resolvedName != null && !lg.contactId.isNullOrBlank())
            val avatarSourceName = resolvedName ?: lg.number
            val avatarPhoto = contactPhotoOverride ?: lg.photoUri
            val baseKey = lg.callIds.firstOrNull()?.toString() ?: "${lg.number}_${lg.date}"
            val key = if (seenKeys.add(baseKey)) baseKey else "${baseKey}_$idx"
            FastSimpleCallLogRowUi(
                key = key,
                log = lg,
                baseHeadlineKey = baseHeadlineKey,
                count = count,
                supporting = "${formatDate(lg.date, use24HourTime)}${if (durationText != null) " • $durationText" else ""}",
                matchingRecording = findMatchingRecording(lg, recordings, contactPhoneNumbers),
                isMissedOrBlocked = isMissed || isBlocked,
                avatarName = avatarSourceName,
                avatarPhotoUri = avatarPhoto,
                avatarForcePersonIcon = !isContact
            )
        }
        FastSimpleCallLogSection(header = header, items = rows)
    }
}

@Composable
fun FastCallLogSimpleRow(
    row: FastSimpleCallLogRowUi,
    isSaturatedActive: Boolean,
    actionButtonShape: Shape,
    badgeShape: Shape,
    showContactAvatarOnRight: Boolean = false,
    showContactAvatarOnLeft: Boolean = false,
    verticalPadding: androidx.compose.ui.unit.Dp = 14.dp,
    onRecordingClick: ((RecordingItem) -> Unit)? = null,
    onCallClick: ((CallLogEntry) -> Unit)? = null
) {
    val log = row.log
    val trailingContainerColor = if (row.isMissedOrBlocked) {
        if (isSaturatedActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.errorContainer
    } else {
        if (isSaturatedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
    }
    val trailingTint = if (row.isMissedOrBlocked) {
        if (isSaturatedActive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onErrorContainer
    } else {
        if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
    }
    val icon = when (log.type) {
        CallLog.Calls.INCOMING_TYPE -> Icons.AutoMirrored.Filled.CallReceived
        CallLog.Calls.OUTGOING_TYPE -> Icons.AutoMirrored.Filled.CallMade
        CallLog.Calls.MISSED_TYPE -> Icons.AutoMirrored.Filled.CallMissed
        CallLog.Calls.BLOCKED_TYPE -> Icons.Default.Block
        else -> Icons.Default.Call
    }
    val baseHeadline = tr(row.baseHeadlineKey)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCallClick?.invoke(log) }
            .padding(horizontal = 12.dp, vertical = verticalPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showContactAvatarOnLeft) {
            RivoAvatar(
                name = row.avatarName,
                photoUri = row.avatarPhotoUri,
                forcePersonIcon = row.avatarForcePersonIcon,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (row.count > 1) "$baseHeadline (${row.count})" else baseHeadline,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (row.count > 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = badgeShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = "${row.count}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = row.supporting,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (onCallClick != null || (row.matchingRecording != null && onRecordingClick != null)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val rec = row.matchingRecording
                if (rec != null && onRecordingClick != null) {
                    Surface(
                        shape = actionButtonShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(actionButtonShape)
                            .clickable { onRecordingClick(rec) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Recording",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
                if (onCallClick != null) {
                    Surface(
                        shape = actionButtonShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(actionButtonShape)
                            .clickable { onCallClick(log) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Call",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            shape = CircleShape,
            color = trailingContainerColor,
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = trailingTint,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        if (showContactAvatarOnRight) {
            Spacer(modifier = Modifier.width(8.dp))
            RivoAvatar(
                name = row.avatarName,
                photoUri = row.avatarPhotoUri,
                forcePersonIcon = row.avatarForcePersonIcon,
                size = 34.dp
            )
        }
    }
}
