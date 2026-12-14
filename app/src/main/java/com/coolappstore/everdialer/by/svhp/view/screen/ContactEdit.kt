package com.coolappstore.everdialer.by.svhp.view.screen

import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.DpOffset
import androidx.core.graphics.ColorUtils
import com.coolappstore.everdialer.by.svhp.liquidglass.shadow.Shadow
import com.coolappstore.everdialer.by.svhp.liquidglass.shadow.rivoSoftShadow
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.LocalSettingsPillAtBottom
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.modal.data.ContactAccountInfo
import com.coolappstore.everdialer.by.svhp.modal.data.ContactEvent
import com.coolappstore.everdialer.by.svhp.modal.data.ContactPhone
import com.coolappstore.everdialer.by.svhp.modal.data.ContactSaveTarget
import com.coolappstore.everdialer.by.svhp.modal.data.getPhoneTypeLabel
import com.coolappstore.everdialer.by.svhp.view.components.AnimatedTypingOutlinedTextField
import com.coolappstore.everdialer.by.svhp.view.components.RivoAvatar
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

private data class EditableField(val id: Long, val value: String)
private data class EditablePhoneField(
    val id: Long,
    val value: String,
    val type: Int = ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE,
    val customLabel: String? = null
)

private fun parseBirthdayUtcMillis(raw: String): Long? {
    val parts = raw.trim().split("-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull()?.minus(1) ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    if (m !in 0..11 || d !in 1..31) return null
    return java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(y, m, d)
    }.timeInMillis
}

private fun formatBirthdayForDisplay(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return ""
    val utcMillis = parseBirthdayUtcMillis(trimmed) ?: return trimmed
    return runCatching {
        val df = java.text.DateFormat.getDateInstance(java.text.DateFormat.MEDIUM, java.util.Locale.getDefault())
        df.timeZone = java.util.TimeZone.getTimeZone("UTC")
        df.format(java.util.Date(utcMillis))
    }.getOrDefault(trimmed)
}

private data class EditableNameParts(
    val prefix: String,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val suffix: String,
    val hasStructuredData: Boolean
)

private fun extractEditableNameParts(contact: Contact?): EditableNameParts {
    if (contact == null) return EditableNameParts("", "", "", "", "", false)
    val prefix = contact.prefix ?: ""
    val first = contact.firstName ?: ""
    val middle = contact.middleName ?: ""
    val last = contact.lastName ?: ""
    val suffix = contact.suffix ?: ""
    val hasStructured = first.isNotBlank() || last.isNotBlank() || middle.isNotBlank() || prefix.isNotBlank() || suffix.isNotBlank()
    return if (hasStructured) {
        EditableNameParts(prefix, first, middle, last, suffix, true)
    } else {
        val parts = contact.name.trim().split(Regex("\\s+"), limit = 2)
        EditableNameParts("", parts.getOrNull(0) ?: "", "", parts.getOrNull(1) ?: "", "", false)
    }
}

private fun buildInitialPhoneFields(
    contact: Contact?,
    initialPhone: String?,
    allocId: () -> Long
): List<EditablePhoneField> {
    val list = when {
        contact == null -> mutableListOf(EditablePhoneField(allocId(), initialPhone ?: ""))
        contact.phones.isNotEmpty() -> contact.phones.mapTo(mutableListOf()) {
            EditablePhoneField(allocId(), it.number, it.type, it.label)
        }
        contact.phoneNumbers.isNotEmpty() -> contact.phoneNumbers.mapTo(mutableListOf()) {
            EditablePhoneField(allocId(), it, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE, null)
        }
        else -> mutableListOf(EditablePhoneField(allocId(), ""))
    }
    if (contact != null && !initialPhone.isNullOrBlank()) {
        val cleanInit = initialPhone.filter { it.isDigit() || it == '+' }
        val alreadyPresent = list.any { field ->
            val cleanField = field.value.filter { it.isDigit() || it == '+' }
            cleanField == cleanInit || (cleanField.isNotEmpty() && cleanInit.isNotEmpty() && (cleanField.endsWith(cleanInit) || cleanInit.endsWith(cleanField)))
        }
        if (!alreadyPresent) {
            if (list.size == 1 && list[0].value.isBlank()) {
                list[0] = list[0].copy(value = initialPhone)
            } else {
                list.add(EditablePhoneField(allocId(), initialPhone))
            }
        }
    }
    return list
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.bringIntoViewOnIme(
    imeBottomPx: Int,
    contentKey: Any? = Unit
): Modifier {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    var isFocused by remember { mutableStateOf(false) }
    LaunchedEffect(isFocused, imeBottomPx, contentKey) {
        if (isFocused && imeBottomPx > 0) {
            kotlinx.coroutines.yield()
            bringIntoViewRequester.bringIntoView()
        }
    }
    return this
        .bringIntoViewRequester(bringIntoViewRequester)
        .onFocusChanged { isFocused = it.hasFocus }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContactEditScreen(
    contactId: String? = null,
    initialName: String? = null,
    initialPhone: String? = null,
    navigator: DestinationsNavigator
) {
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val prefs = koinInject<PreferenceManager>()
    val context = LocalContext.current
    val isNewContact = contactId.isNullOrBlank() || contactId == "0" || contactId == "null"

    val initialCachedContact = remember(contactId) {
        if (!isNewContact) contactsVM.allContacts.value.find { it.id == contactId } else null
    }
    val initialNameParts = remember(initialName) {
        val trimmed = (initialName ?: "").trim()
        if (trimmed.isEmpty()) Pair("", "")
        else {
            val parts = trimmed.split(Regex("\\s+"), limit = 2)
            Pair(parts.getOrElse(0) { "" }, parts.getOrElse(1) { "" })
        }
    }
    val seededNames = remember(initialCachedContact, initialNameParts) {
        if (initialCachedContact != null) {
            extractEditableNameParts(initialCachedContact)
        } else {
            EditableNameParts("", initialNameParts.first, "", initialNameParts.second, "", false)
        }
    }

    var resolvedContact by remember { mutableStateOf(initialCachedContact) }
    var isInitialized by remember { mutableStateOf(initialCachedContact != null) }
    var nextFieldId by remember { mutableLongStateOf(100L) }

    var prefix by remember { mutableStateOf(seededNames.prefix) }
    var firstName by remember { mutableStateOf(seededNames.firstName) }
    var middleName by remember { mutableStateOf(seededNames.middleName) }
    var lastName by remember { mutableStateOf(seededNames.lastName) }
    var suffix by remember { mutableStateOf(seededNames.suffix) }
    val fullName = remember(prefix, firstName, middleName, lastName, suffix) {
        listOf(prefix.trim(), firstName.trim(), middleName.trim(), lastName.trim(), suffix.trim())
            .filter { it.isNotBlank() }
            .joinToString(" ")
    }
    var photoUri by remember { mutableStateOf(initialCachedContact?.photoUri) }
    val phoneFields = remember(contactId) {
        mutableStateListOf<EditablePhoneField>().apply {
            addAll(buildInitialPhoneFields(initialCachedContact, initialPhone) { nextFieldId++ })
        }
    }
    val emailFields = remember(contactId) {
        mutableStateListOf<EditableField>().apply {
            val emails = initialCachedContact?.emails.orEmpty()
            if (emails.isNotEmpty()) emails.forEach { add(EditableField(nextFieldId++, it)) }
            else add(EditableField(nextFieldId++, ""))
        }
    }
    val addressFields = remember(contactId) {
        mutableStateListOf<EditableField>().apply {
            val addresses = initialCachedContact?.addresses.orEmpty()
            if (addresses.isNotEmpty()) addresses.forEach { add(EditableField(nextFieldId++, it)) }
            else add(EditableField(nextFieldId++, ""))
        }
    }
    var description by remember { mutableStateOf(initialCachedContact?.note ?: "") }
    var birthday by remember {
        mutableStateOf(
            initialCachedContact?.events
                ?.firstOrNull { it.type == ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY }
                ?.date ?: ""
        )
    }
    var showBirthdayPicker by remember { mutableStateOf(false) }

    var saveTargets by remember { mutableStateOf<List<ContactSaveTarget>>(emptyList()) }
    var currentAccounts by remember { mutableStateOf<List<ContactAccountInfo>>(emptyList()) }
    var selectedTarget by remember { mutableStateOf<ContactSaveTarget?>(null) }
    var updateAllLinkedAccounts by remember { mutableStateOf(true) }
    var showAccountPickerDialog by remember { mutableStateOf(false) }
    var showMultiAccountConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isNewContact) {
        val loadedTargets = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            contactsVM.getSaveTargets()
        }
        saveTargets = loadedTargets
        if (isNewContact && selectedTarget == null && loadedTargets.isNotEmpty()) {
            selectedTarget = loadedTargets.firstOrNull { it.accountType?.contains("google", ignoreCase = true) == true }
                ?: loadedTargets.firstOrNull { !it.isSim }
                ?: loadedTargets.firstOrNull()
        }
    }

    LaunchedEffect(contactId, allContacts) {
        if (!isNewContact && contactId != null) {
            val cachedOrFetched = initialCachedContact
                ?: allContacts.find { it.id == contactId }
                ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    contactsVM.getContactById(contactId)
                }

            val (accounts, structuredNameFallback) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                val accs = if (currentAccounts.isEmpty()) contactsVM.getContactAccounts(contactId) else currentAccounts
                val needsStructuredQuery = cachedOrFetched != null && !extractEditableNameParts(cachedOrFetched).hasStructuredData
                val queriedName = if (needsStructuredQuery) {
                    var loadedPrefix = ""
                    var loadedFirst = ""
                    var loadedMiddle = ""
                    var loadedLast = ""
                    var loadedSuffix = ""
                    var foundAny = false
                    try {
                        context.contentResolver.query(
                            ContactsContract.Data.CONTENT_URI,
                            arrayOf(
                                ContactsContract.CommonDataKinds.StructuredName.PREFIX,
                                ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME,
                                ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME,
                                ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME,
                                ContactsContract.CommonDataKinds.StructuredName.SUFFIX
                            ),
                            "${ContactsContract.Data.CONTACT_ID} = ? AND ${ContactsContract.Data.MIMETYPE} = ?",
                            arrayOf(contactId, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE),
                            null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val prefixIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.PREFIX)
                                val givenIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.GIVEN_NAME)
                                val middleIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.MIDDLE_NAME)
                                val familyIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.FAMILY_NAME)
                                val suffixIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.StructuredName.SUFFIX)
                                if (prefixIdx >= 0) loadedPrefix = cursor.getString(prefixIdx) ?: ""
                                if (givenIdx >= 0) loadedFirst = cursor.getString(givenIdx) ?: ""
                                if (middleIdx >= 0) loadedMiddle = cursor.getString(middleIdx) ?: ""
                                if (familyIdx >= 0) loadedLast = cursor.getString(familyIdx) ?: ""
                                if (suffixIdx >= 0) loadedSuffix = cursor.getString(suffixIdx) ?: ""
                                foundAny = loadedPrefix.isNotBlank() || loadedFirst.isNotBlank() ||
                                    loadedMiddle.isNotBlank() || loadedLast.isNotBlank() || loadedSuffix.isNotBlank()
                            }
                        }
                    } catch (_: Exception) {}
                    if (foundAny) EditableNameParts(loadedPrefix, loadedFirst, loadedMiddle, loadedLast, loadedSuffix, true) else null
                } else null
                accs to queriedName
            }

            currentAccounts = accounts

            if (cachedOrFetched != null && !isInitialized) {
                resolvedContact = cachedOrFetched
                val names = structuredNameFallback ?: extractEditableNameParts(cachedOrFetched)
                prefix = names.prefix
                firstName = names.firstName
                middleName = names.middleName
                lastName = names.lastName
                suffix = names.suffix
                photoUri = cachedOrFetched.photoUri
                phoneFields.clear()
                phoneFields.addAll(buildInitialPhoneFields(cachedOrFetched, initialPhone) { nextFieldId++ })
                emailFields.clear()
                if (cachedOrFetched.emails.isNotEmpty()) {
                    cachedOrFetched.emails.forEach { emailFields.add(EditableField(nextFieldId++, it)) }
                } else {
                    emailFields.add(EditableField(nextFieldId++, ""))
                }
                addressFields.clear()
                if (cachedOrFetched.addresses.isNotEmpty()) {
                    cachedOrFetched.addresses.forEach { addressFields.add(EditableField(nextFieldId++, it)) }
                } else {
                    addressFields.add(EditableField(nextFieldId++, ""))
                }
                description = cachedOrFetched.note ?: ""
                val bEvent = cachedOrFetched.events.firstOrNull { it.type == ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY }
                birthday = bEvent?.date ?: ""
                isInitialized = true
            } else if (structuredNameFallback != null && !seededNames.hasStructuredData) {
                prefix = structuredNameFallback.prefix
                firstName = structuredNameFallback.firstName
                middleName = structuredNameFallback.middleName
                lastName = structuredNameFallback.lastName
                suffix = structuredNameFallback.suffix
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> if (uri != null) photoUri = uri.toString() }
    )

    var phoneTypePickerIndex by remember { mutableStateOf<Int?>(null) }
    var showCustomPhoneLabelDialog by remember { mutableStateOf(false) }
    var customPhoneLabelIndex by remember { mutableStateOf<Int?>(null) }
    var customPhoneLabelInput by remember { mutableStateOf("") }

    val performSave: (ContactSaveTarget?, Boolean) -> Unit = { target, allAccounts ->
        val validPhoneFields = phoneFields.filter { it.value.trim().isNotBlank() }
        val validPhones = validPhoneFields.map { it.value.trim() }
        val contactPhones = validPhoneFields.map { 
            ContactPhone(number = it.value.trim(), type = it.type, label = it.customLabel)
        }
        val finalContactId = if (isNewContact) "0" else contactId
        val otherEvents = resolvedContact?.events?.filter { it.type != ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY } ?: emptyList()
        val updatedEvents = if (birthday.isNotBlank()) {
            otherEvents + ContactEvent(
                type = ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY,
                label = null,
                date = birthday.trim()
            )
        } else otherEvents
        val contactToSave = Contact(
            id = finalContactId,
            name = fullName,
            prefix = prefix.trim().ifBlank { null },
            firstName = firstName.trim().ifBlank { null },
            middleName = middleName.trim().ifBlank { null },
            lastName = lastName.trim().ifBlank { null },
            suffix = suffix.trim().ifBlank { null },
            phoneNumbers = validPhones,
            phones = contactPhones,
            emails = emailFields.map { it.value.trim() }.filter { it.isNotBlank() },
            addresses = addressFields.map { it.value.trim() }.filter { it.isNotBlank() },
            photoUri = photoUri,
            note = description.trim().ifBlank { null },
            isFavorite = resolvedContact?.isFavorite ?: false,
            sourceAccounts = resolvedContact?.sourceAccounts ?: emptyList(),
            events = updatedEvents
        )

        if (isNewContact) {
            val finalTarget = target ?: selectedTarget
            if (finalTarget?.isSim == true) {
                contactsVM.saveContactToSim(contactToSave, finalTarget.simSlotIndex) { success ->
                    Toast.makeText(
                        context,
                        com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(if (success) "Saved to ${finalTarget.label}" else "Couldn't save to ${finalTarget.label}"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                contactsVM.saveContact(
                    contact = contactToSave,
                    accountType = finalTarget?.accountType,
                    accountName = finalTarget?.accountName
                )
            }
        } else {
            contactsVM.saveContact(
                contact = contactToSave,
                accountType = target?.accountType,
                accountName = target?.accountName,
                updateAllAccounts = allAccounts,
                originalContact = resolvedContact
            )
        }
        navigator.navigateUp()
    }

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        showEasterEgg = false,
        topBar = {
            val validPhones = phoneFields.map { it.value.trim() }.filter { it.isNotBlank() }
            val canSave = fullName.isNotBlank() && validPhones.isNotEmpty()
            val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
            val headerShadow = Shadow(
                radius = 14.dp,
                offset = DpOffset(0.dp, 4.dp),
                color = Color.Black.copy(alpha = if (isDark) 0.44f else 0.18f)
            )
            val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
            val savePillShape = RoundedCornerShape((appRoundness * (36f / 28f)).dp)

            SettingsPillTopAppBar(
                title = if (isNewContact) "Create Contact" else "Edit Contact",
                onBackClick = { navigator.navigateUp() },
                wrapEndActionsInPill = false,
                pillShadow = headerShadow,
                endActions = {
                    Button(
                        onClick = {
                            if (isNewContact) {
                                if (selectedTarget != null) {
                                    performSave(selectedTarget, false)
                                } else {
                                    showAccountPickerDialog = true
                                }
                            } else {
                                val writable = currentAccounts.filter { !it.isReadOnly }
                                if (writable.size > 1 && !updateAllLinkedAccounts && selectedTarget == null) {
                                    showMultiAccountConfirmDialog = true
                                } else {
                                    performSave(selectedTarget, updateAllLinkedAccounts)
                                }
                            }
                        },
                        enabled = canSave,
                        modifier = Modifier
                            .height(54.dp)
                            .rivoSoftShadow(
                                shape = savePillShape,
                                shadow = headerShadow.copy(alpha = if (canSave) 1f else 0.6f)
                            ),
                        shape = savePillShape,
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
                    ) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Save"),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val listState = rememberLazyListState()
        val density = LocalDensity.current
        val imeBottomPx = WindowInsets.ime.getBottom(density)
        val imeBottomDp = with(density) { imeBottomPx.toDp() }
        val isPillAtBottom = LocalSettingsPillAtBottom.current
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val effectiveBottomContentPadding = if (isPillAtBottom) {
            24.dp + if (imeBottomPx > 0) 0.dp else innerPadding.calculateBottomPadding()
        } else {
            24.dp + (navBarBottom - imeBottomDp).coerceAtLeast(0.dp)
        }
        val imeViewportModifier = if (isPillAtBottom) {
            if (imeBottomPx > 0) Modifier.padding(bottom = innerPadding.calculateBottomPadding()) else Modifier
        } else {
            Modifier.imePadding()
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(imeViewportModifier),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                end = 16.dp,
                bottom = effectiveBottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RivoAvatar(
                        name = fullName.ifBlank { "Unknown" },
                        photoUri = photoUri,
                        modifier = Modifier.size(164.dp),
                        shape = CircleShape
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (photoUri != null) {
                            FilledTonalIconButton(
                                onClick = { photoUri = null },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                                ),
                                shape = CircleShape,
                                modifier = Modifier.size(46.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Remove photo"),
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        FilledTonalIconButton(
                            onClick = {
                                photoPickerLauncher.launch("image/*")
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = CircleShape,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Change photo"),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }

            
            item {
                val allPresentAccounts = currentAccounts
                val (storageTitle, storageSubtitle, storageIcon) = remember(
                    isNewContact,
                    allPresentAccounts,
                    selectedTarget,
                    updateAllLinkedAccounts
                ) {
                    if (isNewContact) {
                        val label = selectedTarget?.label ?: "Device Storage"
                        val sub = selectedTarget?.subLabel
                        val icon = when {
                            selectedTarget?.isSim == true -> Icons.Default.SimCard
                            selectedTarget?.accountType?.contains("google", ignoreCase = true) == true -> Icons.Default.AccountCircle
                            selectedTarget?.accountType != null -> Icons.Default.Sync
                            else -> Icons.Default.PhoneAndroid
                        }
                        Triple("Saving to", if (sub != null) "$label ($sub)" else label, icon)
                    } else {
                        val locationNames = allPresentAccounts.map { it.displayName }.distinct()
                        val allLocationsText = if (locationNames.isNotEmpty()) locationNames.joinToString(", ") else "Device Storage"
                        if (updateAllLinkedAccounts || selectedTarget == null) {
                            Triple("Edit Location", "Present in: $allLocationsText", Icons.Default.Storage)
                        } else {
                            Triple("Edit Location", "Editing only in: ${selectedTarget?.label ?: ""}", Icons.Default.Edit)
                        }
                    }
                }

                RivoScrollAnimatedItem {
                    Column {
                RivoSectionHeader(title = if (isNewContact) "Storage Location" else "Edit Location")
                RivoExpressiveCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showAccountPickerDialog = true }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    storageIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = storageTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = storageSubtitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showAccountPickerDialog = true },
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Change"), style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        // Badges for all locations wherever this contact is present (Gmail, WhatsApp, Meet, Device, SIM, etc.)
                        if (!isNewContact && allPresentAccounts.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Present across ${allPresentAccounts.size} location${if (allPresentAccounts.size != 1) "s" else ""} (edits all by default):",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                allPresentAccounts.forEach { acc ->
                                    val (badgeIcon, badgeColor) = when {
                                        acc.accountType?.contains("google", ignoreCase = true) == true ->
                                            Icons.Default.Email to Color(0xFFE53935)
                                        acc.accountType?.contains("whatsapp", ignoreCase = true) == true ->
                                            Icons.Default.Chat to Color(0xFF25D366)
                                        acc.accountType?.contains("meet", ignoreCase = true) == true ->
                                            Icons.Default.VideoCall to Color(0xFF00897B)
                                        acc.accountType?.contains("telegram", ignoreCase = true) == true ->
                                            Icons.Default.Send to Color(0xFF0088CC)
                                        acc.isSim ->
                                            Icons.Default.SimCard to Color(0xFFFB8C00)
                                        else ->
                                            Icons.Default.PhoneAndroid to Color(0xFF607D8B)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = badgeColor.copy(alpha = 0.12f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                acc.displayName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = FontWeight.Medium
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

            item {
                RivoScrollAnimatedItem {
                    Column {
                RivoSectionHeader(title = "Identity")
                RivoExpressiveCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AnimatedTypingOutlinedTextField(
                            value = prefix,
                            onValueChange = { prefix = it },
                            label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Prefix (optional)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        AnimatedTypingOutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("First Name")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        AnimatedTypingOutlinedTextField(
                            value = middleName,
                            onValueChange = { middleName = it },
                            label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Middle Name (optional)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        AnimatedTypingOutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Last Name (optional)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                        AnimatedTypingOutlinedTextField(
                            value = suffix,
                            onValueChange = { suffix = it },
                            label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Suffix (optional)")) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                }
                }
            }

            
            item {
                RivoScrollAnimatedItem {
                    Column {
                RivoSectionHeader(title = "Phone Numbers")
                RivoExpressiveCard {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        phoneFields.forEachIndexed { index, field ->
                            key(field.id) {
                                val currentTypeLabel = getPhoneTypeLabel(field.type, field.customLabel)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clickable { phoneTypePickerIndex = index }
                                            .padding(vertical = 2.dp, horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = currentTypeLabel,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = "Select phone type",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    EditField(
                                        value = field.value,
                                        onValueChange = { newValue ->
                                            phoneFields[index] = field.copy(value = newValue)
                                        },
                                        label = "Phone",
                                        icon = Icons.Default.Phone,
                                        onDelete = if (phoneFields.size > 1) { { phoneFields.removeAt(index) } } else null
                                    )
                                }
                            }
                        }
                        TextButton(
                            onClick = { phoneFields.add(EditablePhoneField(nextFieldId++, "")) },
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Add Phone"))
                        }
                    }
                }
                }
                }
            }

            
            item {
                RivoScrollAnimatedItem {
                    Column {
                RivoSectionHeader(title = "Emails")
                RivoExpressiveCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        emailFields.forEachIndexed { index, field ->
                            key(field.id) {
                                EditField(
                                    value = field.value,
                                    onValueChange = { newValue ->
                                        emailFields[index] = field.copy(value = newValue)
                                    },
                                    label = "Email",
                                    icon = Icons.Default.Email,
                                    onDelete = if (emailFields.size > 1) { { emailFields.removeAt(index) } } else null
                                )
                            }
                        }
                        TextButton(
                            onClick = { emailFields.add(EditableField(nextFieldId++, "")) },
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Add Email"))
                        }
                    }
                }
                }
                }
            }

            
            item {
                RivoScrollAnimatedItem {
                    Column {
                RivoSectionHeader(title = "Address")
                RivoExpressiveCard {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        addressFields.forEachIndexed { index, field ->
                            key(field.id) {
                                EditField(
                                    value = field.value,
                                    onValueChange = { newValue ->
                                        addressFields[index] = field.copy(value = newValue)
                                    },
                                    label = "Address",
                                    icon = Icons.Default.LocationOn,
                                    onDelete = if (addressFields.size > 1) { { addressFields.removeAt(index) } } else null
                                )
                            }
                        }
                        TextButton(
                            onClick = { addressFields.add(EditableField(nextFieldId++, "")) },
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(8.dp))
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Add Address"))
                        }
                    }
                }
                }
                }
            }

            item {
                RivoScrollAnimatedItem {
                    Column {
                        RivoSectionHeader(title = "Birthday")
                        RivoExpressiveCard {
                            val formattedBirthday = remember(birthday) { formatBirthdayForDisplay(birthday) }
                            Surface(
                                onClick = { showBirthdayPicker = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                border = BorderStroke(
                                    1.dp,
                                    if (birthday.isNotBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                    else MaterialTheme.colorScheme.outlineVariant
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
                                            .size(38.dp)
                                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.Cake,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (formattedBirthday.isNotBlank()) {
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Birthday"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = formattedBirthday,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        } else {
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Select birthday"),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (birthday.isNotBlank()) {
                                        IconButton(onClick = { birthday = "" }) {
                                            Icon(
                                                Icons.Default.Clear,
                                                contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Clear Birthday"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        Icons.Default.CalendarToday,
                                        contentDescription = com.coolappstore.everdialer.by.svhp.controller.util.tr("Pick Date"),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 4.dp).size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            
            item {
                RivoScrollAnimatedItem {
                    Column(
                        modifier = Modifier.bringIntoViewOnIme(imeBottomPx, description)
                    ) {
                RivoSectionHeader(title = "Description")
                RivoExpressiveCard {
                    AnimatedTypingOutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Description")) },
                        placeholder = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Notes synced with Google / Exchange")) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Default.Description, null) },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        minLines = 3,
                        maxLines = 6
                    )
                }
                }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showAccountPickerDialog) {
        val writableAccounts = currentAccounts.filter { !it.isReadOnly }
        Dialog(onDismissRequest = { showAccountPickerDialog = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr(if (isNewContact) "Save contact to" else "Edit location"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )

                    if (!isNewContact && currentAccounts.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    updateAllLinkedAccounts = true
                                    selectedTarget = null
                                    showAccountPickerDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "All locations (${currentAccounts.size})",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr("Edit across all accounts by default (Recommended)"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (updateAllLinkedAccounts && selectedTarget == null) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    }

                    val targetsToShow = if (!isNewContact && writableAccounts.isNotEmpty()) {
                        writableAccounts.map { acc ->
                            ContactSaveTarget(
                                label = acc.displayName,
                                subLabel = acc.accountName,
                                accountType = acc.accountType,
                                accountName = acc.accountName,
                                isSim = acc.isSim,
                                simSlotIndex = acc.simSlotIndex
                            )
                        }
                    } else {
                        saveTargets
                    }

                    targetsToShow.forEach { target ->
                        val isSelected = !updateAllLinkedAccounts && (
                            (target.accountType == selectedTarget?.accountType && target.accountName == selectedTarget?.accountName) ||
                            (target.isSim && selectedTarget?.isSim == true && target.simSlotIndex == selectedTarget?.simSlotIndex)
                        )
                        val icon: ImageVector = when {
                            target.isSim -> Icons.Default.SimCard
                            target.accountType?.contains("google", ignoreCase = true) == true -> Icons.Default.AccountCircle
                            target.accountType != null -> Icons.Default.Sync
                            else -> Icons.Default.PhoneAndroid
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTarget = target
                                    updateAllLinkedAccounts = false
                                    showAccountPickerDialog = false
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(target.label), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                if (target.subLabel != null) {
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr(target.subLabel),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    val readOnlyAccounts = currentAccounts.filter { it.isReadOnly }
                    if (!isNewContact && readOnlyAccounts.isNotEmpty()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Synced app accounts (auto-updated):"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                        )
                        readOnlyAccounts.forEach { acc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val roIcon = when {
                                    acc.accountType?.contains("whatsapp", true) == true -> Icons.Default.Chat
                                    acc.accountType?.contains("meet", true) == true -> Icons.Default.VideoCall
                                    acc.accountType?.contains("telegram", true) == true -> Icons.Default.Send
                                    else -> Icons.Default.Sync
                                }
                                Icon(
                                    roIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(16.dp))
                                Column {
                                    Text(acc.displayName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("Synced via ${acc.accountType ?: "app"}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = { showAccountPickerDialog = false },
                        modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp)
                    ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
                }
            }
        }
    }

    if (showMultiAccountConfirmDialog) {
        val writableAccounts = currentAccounts.filter { !it.isReadOnly }
        Dialog(onDismissRequest = { showMultiAccountConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Save contact changes"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("This contact is linked across multiple accounts. Choose how to save your changes:"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showMultiAccountConfirmDialog = false
                                performSave(null, true)
                            }
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                "All linked accounts (${writableAccounts.size})",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Keep unified across all accounts (Recommended)"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    writableAccounts.forEach { acc ->
                        val target = ContactSaveTarget(
                            label = acc.displayName,
                            subLabel = acc.accountName,
                            accountType = acc.accountType,
                            accountName = acc.accountName,
                            isSim = acc.isSim,
                            simSlotIndex = acc.simSlotIndex
                        )
                        val icon = when {
                            acc.isSim -> Icons.Default.SimCard
                            acc.accountType?.contains("google", ignoreCase = true) == true -> Icons.Default.AccountCircle
                            acc.accountType != null -> Icons.Default.Sync
                            else -> Icons.Default.PhoneAndroid
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showMultiAccountConfirmDialog = false
                                    performSave(target, false)
                                }
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(target.label), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                if (target.subLabel != null) {
                                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(target.subLabel), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    TextButton(
                        onClick = { showMultiAccountConfirmDialog = false },
                        modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp)
                    ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
                }
            }
        }
    }

    // Phone Type Selection Dialog
    phoneTypePickerIndex?.let { fieldIndex ->
        if (fieldIndex in phoneFields.indices) {
            val phoneTypes = listOf(
                ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE to "Mobile",
                ContactsContract.CommonDataKinds.Phone.TYPE_WORK to "Work",
                ContactsContract.CommonDataKinds.Phone.TYPE_HOME to "Home",
                ContactsContract.CommonDataKinds.Phone.TYPE_MAIN to "Main",
                ContactsContract.CommonDataKinds.Phone.TYPE_OTHER to "Other",
                ContactsContract.CommonDataKinds.Phone.TYPE_CUSTOM to "Custom"
            )

            AlertDialog(
                onDismissRequest = { phoneTypePickerIndex = null },
                title = {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Phone"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        phoneTypes.forEach { (typeVal, typeName) ->
                            val isSelected = if (typeVal == ContactsContract.CommonDataKinds.Phone.TYPE_CUSTOM) {
                                phoneFields[fieldIndex].type == ContactsContract.CommonDataKinds.Phone.TYPE_CUSTOM
                            } else {
                                phoneFields[fieldIndex].type == typeVal
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        phoneTypePickerIndex = null
                                        if (typeVal == ContactsContract.CommonDataKinds.Phone.TYPE_CUSTOM) {
                                            customPhoneLabelIndex = fieldIndex
                                            customPhoneLabelInput = phoneFields[fieldIndex].customLabel ?: ""
                                            showCustomPhoneLabelDialog = true
                                        } else {
                                            phoneFields[fieldIndex] = phoneFields[fieldIndex].copy(
                                                type = typeVal,
                                                customLabel = null
                                            )
                                        }
                                    }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = typeName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { phoneTypePickerIndex = null }) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                    }
                }
            )
        }
    }

    // Custom Phone Label Input Dialog
    if (showCustomPhoneLabelDialog) {
        AlertDialog(
            onDismissRequest = { showCustomPhoneLabelDialog = false },
            title = {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Custom label"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                AnimatedTypingOutlinedTextField(
                    value = customPhoneLabelInput,
                    onValueChange = { customPhoneLabelInput = it },
                    label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Label name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idx = customPhoneLabelIndex
                        if (idx != null && idx in phoneFields.indices) {
                            val trimmed = customPhoneLabelInput.trim()
                            if (trimmed.isNotBlank()) {
                                phoneFields[idx] = phoneFields[idx].copy(
                                    type = ContactsContract.CommonDataKinds.Phone.TYPE_CUSTOM,
                                    customLabel = trimmed
                                )
                            }
                        }
                        showCustomPhoneLabelDialog = false
                    }
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("OK"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomPhoneLabelDialog = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            }
        )
    }

    if (showBirthdayPicker) {
        val initialUtcMillis = remember(birthday) { parseBirthdayUtcMillis(birthday) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMillis,
            initialDisplayedMonthMillis = initialUtcMillis ?: System.currentTimeMillis()
        )
        val pickerColors = DatePickerDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            titleContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            headlineContentColor = MaterialTheme.colorScheme.onSurface,
            weekdayContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            subheadContentColor = MaterialTheme.colorScheme.primary,
            navigationContentColor = MaterialTheme.colorScheme.onSurface,
            yearContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            currentYearContentColor = MaterialTheme.colorScheme.primary,
            selectedYearContentColor = MaterialTheme.colorScheme.onPrimary,
            selectedYearContainerColor = MaterialTheme.colorScheme.primary,
            dayContentColor = MaterialTheme.colorScheme.onSurface,
            selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
            selectedDayContainerColor = MaterialTheme.colorScheme.primary,
            todayContentColor = MaterialTheme.colorScheme.primary,
            todayDateBorderColor = MaterialTheme.colorScheme.primary
        )
        DatePickerDialog(
            onDismissRequest = { showBirthdayPicker = false },
            confirmButton = {
                Button(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val utcCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            val y = utcCal.get(java.util.Calendar.YEAR)
                            val m = utcCal.get(java.util.Calendar.MONTH) + 1
                            val d = utcCal.get(java.util.Calendar.DAY_OF_MONTH)
                            birthday = String.format(java.util.Locale.US, "%04d-%02d-%02d", y, m, d)
                        }
                        showBirthdayPicker = false
                    },
                    shape = CircleShape
                ) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Done"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBirthdayPicker = false }) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"))
                }
            },
            shape = RoundedCornerShape(LocalCardCornerRadius.current.value.coerceAtLeast(24f).dp),
            colors = pickerColors
        ) {
            DatePicker(
                state = datePickerState,
                showModeToggle = true,
                colors = pickerColors
            )
        }
    }
}

@Composable
fun EditField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    onDelete: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        AnimatedTypingOutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(label)) },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary
            )
        )
        if (onDelete != null) {
            IconButton(
                onClick = onDelete,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                Icon(
                    Icons.Default.DeleteOutline, 
                    null, 
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
