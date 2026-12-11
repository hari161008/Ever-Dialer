package com.coolappstore.everdialer.by.svhp.view.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.graphicsLayer
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.IconShapeRegistry
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.makeCall
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.SimPickerDialog
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsHiderScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel
import android.content.Context
import android.telecom.TelecomManager
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun HiddenContactsScreen(navigator: DestinationsNavigator) {
    val prefs = koinInject<PreferenceManager>()
    val settingsVersion by prefs.settingsChanged.collectAsState()
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val context = LocalContext.current

    val hiddenIds by remember(prefs) {
        derivedStateOf {
            val raw = prefs.getString(PreferenceManager.KEY_CONTACTS_HIDER_IDS, "") ?: ""
            if (raw.isBlank()) emptySet() else raw.split(",").filter { it.isNotBlank() }.toSet()
        }
    }

    val hiddenContacts = remember(allContacts, hiddenIds) {
        allContacts.filter { it.id in hiddenIds }
    }

    var showSimPicker by remember { mutableStateOf(false) }
    var callNumber by remember { mutableStateOf("") }

    if (showSimPicker) {
        SimPickerDialog(
            onDismissRequest = { showSimPicker = false },
            number = callNumber,
            onSimSelected = { handle ->
                makeCall(context, callNumber, handle)
                showSimPicker = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Hidden Contacts"), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    val iconShape = remember(settingsVersion) { prefs.getIconShape() }
                    val iconAnimate = remember(settingsVersion) { prefs.getIconShapeAnimate() }
                    val iconSizeScale = remember(settingsVersion) { prefs.getIconSizeScale() }
                    val iconBgShapeScale = remember(settingsVersion) { prefs.getIconBgShapeScale() }
                    val backShapeKey = remember(iconShape) {
                        IconShapeRegistry.resolveShapeKey(iconShape, "hidden_contacts_back")
                    }
                    val backButtonShape = remember(backShapeKey) {
                        IconShapeRegistry.resolveShape(backShapeKey, CircleShape, 0.dp)
                    }
                    val shouldAnimateBack = iconAnimate && IconShapeRegistry.isExpressive(backShapeKey)
                    val rotationAngleProvider = LocalPfpRotationAngle.current

                    FilledIconButton(
                        onClick = { navigator.navigateUp() },
                        shape = backButtonShape,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(40.dp * iconBgShapeScale)
                            .then(if (shouldAnimateBack) Modifier.graphicsLayer { rotationZ = rotationAngleProvider() } else Modifier),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier
                                .size(22.dp * iconSizeScale)
                                .then(if (shouldAnimateBack) Modifier.graphicsLayer {
                                    rotationZ = -rotationAngleProvider()
                                    scaleX = 1.18f
                                    scaleY = 1.18f
                                } else Modifier)
                        )
                    }
                },
                actions = {
                    var showMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp)
                        ) {
                            DropdownMenuItem(
                                text = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Contacts Hider Settings")) },
                                leadingIcon = { Icon(Icons.Default.Settings, null) },
                                onClick = {
                                    showMenu = false
                                    navigator.navigate(ContactsHiderScreenDestination)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        if (hiddenContacts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Default.PersonOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("No hidden contacts"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Add contacts in Settings → Contacts Hider"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(hiddenContacts, key = { it.id }) { contact ->
                    RivoScrollAnimatedItem {
                    HiddenContactCard(
                        contact = contact,
                        onCallClick = { num ->
                            val tm = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                            val accounts = try { tm?.callCapablePhoneAccounts ?: emptyList() } catch (_: Throwable) { emptyList() }
                            if (accounts.size > 1) {
                                callNumber = num
                                showSimPicker = true
                            } else {
                                makeCall(context, num)
                            }
                        },
                        onUnhideClick = {
                            contactsVM.unhideContact(contact.id)
                        },
                        onViewClick = {
                            navigator.navigate(ContactDetailsScreenDestination(contactId = contact.id))
                        }
                    )
                    }
                }
            }
        }
    }
}

@Composable
private fun HiddenContactCard(
    contact: Contact,
    onCallClick: (String) -> Unit,
    onUnhideClick: () -> Unit,
    onViewClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
        onClick = onViewClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RivoAvatar(name = contact.name, photoUri = contact.photoUri, modifier = Modifier.size(46.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(contact.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                contact.phoneNumbers.firstOrNull()?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (contact.phoneNumbers.isNotEmpty()) {
                IconButton(onClick = { onCallClick(contact.phoneNumbers.first()) }) {
                    Icon(
                        Icons.Default.Call,
                        contentDescription = "Call",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onUnhideClick) {
                Icon(
                    Icons.Default.Visibility,
                    contentDescription = "Unhide",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
