package com.coolappstore.everdialer.by.svhp.view.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.formatDate
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenu
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenuItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsArchiveListScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM = koinActivityViewModel<SmsViewModel>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val rawConversations by smsVM.filteredConversations.collectAsState()
    val archivedThreadIds = remember(settingsVer) { prefs.getSmsArchivedThreadIds() }
    val archivedConversations = remember(rawConversations, archivedThreadIds) {
        rawConversations.filter { archivedThreadIds.contains(it.threadId) }.sortedByDescending { it.date }
    }

    val autoColor = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
    }
    val showAvatar = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_SHOW_AVATAR, true)
    }
    val use24HourTime = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, false)
    }

    var selectedConvForMenu by remember { mutableStateOf<SmsConversation?>(null) }
    var threadToDelete by remember { mutableStateOf<SmsConversation?>(null) }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Archived",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { paddingValues ->
            if (archivedConversations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.Archive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("No archived chats"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Conversations you archive will appear here"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    itemsIndexed(
                        items = archivedConversations,
                        key = { _, conv -> conv.threadId }
                    ) { index, conv ->
                        val isFirst = index == 0
                        val isLast = index == archivedConversations.size - 1
                        val itemShape = RoundedCornerShape(
                            topStart = if (isFirst) 20.dp else 4.dp,
                            topEnd = if (isFirst) 20.dp else 4.dp,
                            bottomStart = if (isLast) 20.dp else 4.dp,
                            bottomEnd = if (isLast) 20.dp else 4.dp
                        )

                        RivoScrollAnimatedItem {
                        Surface(
                            shape = itemShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                if (!isFirst) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                        thickness = 0.5.dp
                                    )
                                }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    ConversationItemRow(
                                        conversation = conv,
                                        timeStr = if (conv.date <= 0) "" else formatDate(conv.date, use24HourTime),
                                        isSelected = false,
                                        isSelectionMode = false,
                                        autoColor = autoColor,
                                        showAvatar = showAvatar,
                                        shape = itemShape,
                                        onClick = {
                                            if (conv.threadId > 0) {
                                                smsVM.loadThreadMessages(conv.threadId)
                                            }
                                            navigator.navigate(
                                                SmsChatScreenDestination(
                                                    threadId = conv.threadId,
                                                    address = conv.address,
                                                    contactName = conv.contactName,
                                                    photoUri = conv.photoUri
                                                )
                                            )
                                        },
                                        onLongClick = {
                                            selectedConvForMenu = conv
                                        },
                                        onAvatarClick = {
                                            navigator.navigate(
                                                ContactDetailsScreenDestination(
                                                    phoneNumber = conv.address
                                                )
                                            )
                                        }
                                    )

                                    if (selectedConvForMenu?.threadId == conv.threadId) {
                                        RivoDropdownMenu(
                                            expanded = true,
                                            onDismissRequest = { selectedConvForMenu = null }
                                        ) {
                                            RivoDropdownMenuItem(
                                                text = "Unarchive",
                                                icon = Icons.Outlined.Unarchive,
                                                iconTint = Color(0xFF673AB7),
                                                onClick = {
                                                    selectedConvForMenu = null
                                                    prefs.setSmsThreadArchived(conv.threadId, false)
                                                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Unarchived chat"), Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                            RivoDropdownMenuItem(
                                                text = "Delete",
                                                icon = Icons.Outlined.Delete,
                                                iconTint = MaterialTheme.colorScheme.error,
                                                isDestructive = true,
                                                onClick = {
                                                    selectedConvForMenu = null
                                                    threadToDelete = conv
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    threadToDelete?.let { conv ->
        val moveToTrash = prefs.getBoolean(PreferenceManager.KEY_SMS_MOVE_TO_TRASH, true)
        AlertDialog(
            onDismissRequest = { threadToDelete = null },
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move to trash?" else "Delete conversation?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete conversation with ${conv.contactName ?: conv.address}?")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val tid = conv.threadId
                        threadToDelete = null
                        prefs.setSmsThreadArchived(tid, false)
                        if (moveToTrash) {
                            prefs.setSmsThreadInTrash(tid, true)
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Moved to trash"), Toast.LENGTH_SHORT).show()
                        } else {
                            smsVM.deleteThread(tid)
                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Deleted"), Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(if (moveToTrash) "Move to trash" else "Delete"))
                }
            },
            dismissButton = {
                TextButton(onClick = { threadToDelete = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }
}
