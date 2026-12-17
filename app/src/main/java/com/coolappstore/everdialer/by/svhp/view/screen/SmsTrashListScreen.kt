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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Restore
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
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsTrashListScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM = koinActivityViewModel<SmsViewModel>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val rawConversations by smsVM.filteredConversations.collectAsState()
    val trashThreadIds = remember(settingsVer) { prefs.getSmsTrashThreadIds() }
    val trashConversations = remember(rawConversations, trashThreadIds) {
        rawConversations.filter { trashThreadIds.contains(it.threadId) }.sortedByDescending { it.date }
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
    var threadToDeletePermanently by remember { mutableStateOf<SmsConversation?>(null) }
    var showEmptyTrashDialog by remember { mutableStateOf(false) }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Trash",
                    onBackClick = { closeWithAnimation() },
                    actions = {
                        if (trashConversations.isNotEmpty()) {
                            TextButton(
                                onClick = { showEmptyTrashDialog = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Empty"))
                            }
                        }
                    }
                )
            }
        ) { paddingValues ->
            if (trashConversations.isEmpty()) {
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
                                    Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Trash is empty"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Deleted conversations moved here can be restored or permanently removed"),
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
                        items = trashConversations,
                        key = { _, conv -> conv.threadId }
                    ) { index, conv ->
                        val isFirst = index == 0
                        val isLast = index == trashConversations.size - 1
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
                                            selectedConvForMenu = conv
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
                                                text = "Restore",
                                                icon = Icons.Outlined.Restore,
                                                iconTint = Color(0xFF4CAF50),
                                                onClick = {
                                                    selectedConvForMenu = null
                                                    prefs.setSmsThreadInTrash(conv.threadId, false)
                                                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Restored chat"), Toast.LENGTH_SHORT).show()
                                                }
                                            )
                                            RivoDropdownMenuItem(
                                                text = "Delete permanently",
                                                icon = Icons.Outlined.DeleteForever,
                                                iconTint = MaterialTheme.colorScheme.error,
                                                isDestructive = true,
                                                onClick = {
                                                    selectedConvForMenu = null
                                                    threadToDeletePermanently = conv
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

    threadToDeletePermanently?.let { conv ->
        AlertDialog(
            onDismissRequest = { threadToDeletePermanently = null },
            icon = { Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete permanently?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("This will permanently delete the conversation with ${conv.contactName ?: conv.address}. This action cannot be undone.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val tid = conv.threadId
                        threadToDeletePermanently = null
                        prefs.setSmsThreadInTrash(tid, false)
                        smsVM.deleteThread(tid)
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Permanently deleted"), Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Delete permanently"))
                }
            },
            dismissButton = {
                TextButton(onClick = { threadToDeletePermanently = null }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    if (showEmptyTrashDialog) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashDialog = false },
            icon = { Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Empty trash?")) },
            text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("All conversations in trash will be permanently deleted. This cannot be undone.")) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEmptyTrashDialog = false
                        val currentTrash = prefs.getSmsTrashThreadIds()
                        currentTrash.forEach { tid ->
                            smsVM.deleteThread(tid)
                        }
                        prefs.clearSmsTrash()
                        Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Trash emptied"), Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Empty trash"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }
}
