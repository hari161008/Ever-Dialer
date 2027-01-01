package com.coolappstore.everdialer.by.svhp.view.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.formatDate
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenu
import com.coolappstore.everdialer.by.svhp.view.components.RivoDropdownMenuItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.screen.auth.AuthLockScreen
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsHiddenChatsSecurityScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun SmsHiddenChatsScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val smsVM = koinActivityViewModel<SmsViewModel>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val hiddenAuthType = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_AUTH_TYPE, "") ?: ""
    }
    val hiddenBackupType = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_BACKUP_TYPE, "") ?: ""
    }
    val hiddenPin = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_PIN, "") ?: ""
    }
    val hiddenPassword = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_PASSWORD, "") ?: ""
    }
    val hiddenPattern = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_HIDDEN_CHATS_PATTERN, "") ?: ""
    }
    var isUnlocked by remember(hiddenAuthType) { mutableStateOf(hiddenAuthType.isEmpty()) }

    val rawConversations by smsVM.filteredConversations.collectAsState()
    val hiddenThreadIds = remember(settingsVer) { prefs.getSmsHiddenThreadIds() }
    val hiddenConversations = remember(rawConversations, hiddenThreadIds) {
        rawConversations.filter { hiddenThreadIds.contains(it.threadId) }.sortedByDescending { it.date }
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
    var settingsBtnBounds by remember { mutableStateOf<Rect?>(null) }

    if (!isUnlocked && hiddenAuthType.isNotEmpty()) {
        Box(modifier = Modifier.fillMaxSize()) {
            AuthLockScreen(
                title = "Hidden Chats",
                subtitle = "Authenticate to view hidden conversations",
                onSuccess = { isUnlocked = true },
                onDismiss = { navigator.navigateUp() },
                canDismiss = true,
                authTypeOverride = hiddenAuthType,
                backupTypeOverride = hiddenBackupType,
                expectedPinOverride = hiddenPin,
                expectedPasswordOverride = hiddenPassword,
                expectedPatternOverride = hiddenPattern
            )
        }
        return
    }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Hidden Chats",
                    onBackClick = { closeWithAnimation() },
                    endActions = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .onGloballyPositioned { coords ->
                                    settingsBtnBounds = coords.boundsInRoot()
                                }
                                .clickable {
                                    val dm = context.resources.displayMetrics
                                    val sw = dm.widthPixels.toFloat()
                                    val sh = dm.heightPixels.toFloat()
                                    settingsBtnBounds?.let { b ->
                                        val cx = (b.left + b.right) / 2f
                                        val cy = (b.top + b.bottom) / 2f
                                        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.recordTap(cx, cy, sw, sh)
                                        if (sw > 0f && sh > 0f) {
                                            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.setOriginForRoute(
                                                "sms_hidden_chats_security_screen",
                                                TransformOrigin((cx / sw).coerceIn(0f, 1f), (cy / sh).coerceIn(0f, 1f))
                                            )
                                        }
                                    }
                                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.triggerSettingsOpenBounce()
                                    navigator.navigate(SmsHiddenChatsSecurityScreenDestination)
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Hidden Chats Security",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                )
            }
        ) { paddingValues ->
            if (hiddenConversations.isEmpty()) {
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
                                    Icons.Outlined.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Text(
                            "No hidden chats",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Long-press any conversation in Messages and tap Hide. Hidden chats and hidden contacts never trigger notifications.",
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
                ) {
                    itemsIndexed(hiddenConversations, key = { _, c -> c.threadId }) { index, conv ->
                        val isFirst = index == 0
                        val isLast = index == hiddenConversations.size - 1
                        val itemShape = RoundedCornerShape(
                            topStart = if (isFirst) 20.dp else 4.dp,
                            topEnd = if (isFirst) 20.dp else 4.dp,
                            bottomStart = if (isLast) 20.dp else 4.dp,
                            bottomEnd = if (isLast) 20.dp else 4.dp
                        )
                        RivoScrollAnimatedItem {
                            Box {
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
                                    onLongClick = { selectedConvForMenu = conv },
                                    onAvatarClick = {
                                        if (conv.address.isNotBlank()) {
                                            navigator.navigate(ContactDetailsScreenDestination(phoneNumber = conv.address))
                                        }
                                    }
                                )

                                if (selectedConvForMenu?.threadId == conv.threadId) {
                                    RivoDropdownMenu(
                                        expanded = true,
                                        onDismissRequest = { selectedConvForMenu = null }
                                    ) {
                                        RivoDropdownMenuItem(
                                            text = "Unhide chat",
                                            icon = Icons.Outlined.Visibility,
                                            iconTint = Color(0xFF009688),
                                            onClick = {
                                                selectedConvForMenu = null
                                                prefs.setSmsThreadHidden(conv.threadId, false)
                                                Toast.makeText(
                                                    context,
                                                    com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Chat unhidden"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        )
                                        RivoDropdownMenuItem(
                                            text = "Delete",
                                            icon = Icons.Outlined.Delete,
                                            iconTint = MaterialTheme.colorScheme.error,
                                            onClick = {
                                                selectedConvForMenu = null
                                                threadToDelete = conv
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (index < hiddenConversations.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }

    threadToDelete?.let { conv ->
        AlertDialog(
            onDismissRequest = { threadToDelete = null },
            title = { Text("Delete Conversation") },
            text = { Text("Permanently delete this conversation?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        prefs.setSmsThreadHidden(conv.threadId, false)
                        smsVM.deleteThread(conv.threadId)
                        threadToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { threadToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
