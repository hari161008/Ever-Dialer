package com.coolappstore.everdialer.by.svhp.view.screen

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingOutlinedTextField
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun NewMessageScreen(
    navigator: DestinationsNavigator,
    initialText: String? = null
) {
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val mobileOnly = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SMS_MOBILE_ONLY, false)
    }
    val autoColor = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_COLORFUL_AVATARS, true)
    }

    var searchQuery by remember { mutableStateOf("") }

    val filteredContacts = remember(allContacts, searchQuery, mobileOnly) {
        val q = searchQuery.trim().lowercase()
        val base = if (mobileOnly) {
            allContacts.filter { c -> c.phoneNumbers.any { it.isNotBlank() } }
        } else allContacts

        if (q.isBlank()) {
            base
        } else {
            base.filter { c ->
                c.name.lowercase().contains(q) ||
                c.phoneNumbers.any { it.contains(q) }
            }
        }
    }

    val isDark = androidx.core.graphics.ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val isSaturatedActive = remember(settingsVer, isDark) { prefs.isSaturatedForTheme(isDark) }

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpening = false
        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing = false
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpening = false
                com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpening = false
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing = false
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageOpen = false
        }
    }

    fun openChatWith(number: String, name: String?) {
        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing = true
        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.notifyClosing()
        navigator.navigate(
            SmsChatScreenDestination(
                threadId = -1L,
                address = number,
                contactName = name,
                initialText = initialText
            )
        )
    }

    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        Scaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "New Message",
                    onBackClick = {
                        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isNewMessageClosing = true
                        com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.notifyClosing()
                        closeWithAnimation()
                    }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) { paddingValues ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
        ) {
            // Search Input Field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                AnimatedTypingOutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Type a name or phone number"), fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.3f),
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                )
            }

            // Direct send option if digits are entered
            val trimmedNumber = searchQuery.trim()
            if (trimmedNumber.any { it.isDigit() }) {
                var sendCardCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                Surface(
                    onClick = {
                        sendCardCoords?.let { coords ->
                            val bounds = coords.boundsInRoot()
                            val rootSize = coords.findRootCoordinates().size
                            val center = bounds.center
                            SettingsClickTracker.recordTap(
                                center.x, center.y,
                                rootSize.width.toFloat(), rootSize.height.toFloat()
                            )
                        }
                        openChatWith(trimmedNumber, null)
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSaturatedActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .onGloballyPositioned { sendCardCoords = it }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = null,
                                    tint = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                "Send to $trimmedNumber",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Start new SMS conversation"),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSaturatedActive) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Contacts List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (filteredContacts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (searchQuery.isNotBlank()) "No contacts match '$searchQuery'" else "No contacts available",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(filteredContacts, key = { it.id }) { contact ->
                        val primaryNumber = contact.phoneNumbers.firstOrNull() ?: ""
                        var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
                        RivoScrollAnimatedItem {
                        Surface(
                            onClick = {
                                if (primaryNumber.isNotBlank()) {
                                    rowCoords?.let { coords ->
                                        val bounds = coords.boundsInRoot()
                                        val rootSize = coords.findRootCoordinates().size
                                        val center = bounds.center
                                        SettingsClickTracker.recordTap(
                                            center.x, center.y,
                                            rootSize.width.toFloat(), rootSize.height.toFloat()
                                        )
                                    }
                                    openChatWith(primaryNumber, contact.name)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .onGloballyPositioned { rowCoords = it }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                RivoAvatar(
                                    name = contact.name,
                                    photoUri = contact.photoUri,
                                    autoColorAvatars = autoColor,
                                    obeySolidIcons = false,
                                    size = 44.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        contact.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (primaryNumber.isNotBlank()) {
                                        Text(
                                            primaryNumber,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
}
}
