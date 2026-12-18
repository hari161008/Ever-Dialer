package com.coolappstore.everdialer.by.svhp.view.screen

import android.Manifest
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.compose.BackHandler
import androidx.activity.BackEventCompat
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.util.lerp
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import com.coolappstore.everdialer.by.svhp.controller.CallLogViewModel
import com.coolappstore.everdialer.by.svhp.controller.ContactsViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.ContactsHiderManager
import com.coolappstore.everdialer.by.svhp.controller.util.IndexedSearchText
import com.coolappstore.everdialer.by.svhp.controller.util.LocalAppLanguage
import com.coolappstore.everdialer.by.svhp.controller.util.NoteEntry
import com.coolappstore.everdialer.by.svhp.controller.util.NoteManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.SearchHistoryManager
import com.coolappstore.everdialer.by.svhp.controller.util.formatCallLogDate
import com.coolappstore.everdialer.by.svhp.controller.util.formatTimeOnly
import com.coolappstore.everdialer.by.svhp.controller.util.fuzzySearchScore
import com.coolappstore.everdialer.by.svhp.controller.util.normalizeNumberDigits
import com.coolappstore.everdialer.by.svhp.controller.util.normalizePhoneCleanWithPlus
import com.coolappstore.everdialer.by.svhp.controller.util.normalizePhoneDigitsOnly
import com.coolappstore.everdialer.by.svhp.controller.util.numbersLikelyMatch
import com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchQuery
import com.coolappstore.everdialer.by.svhp.controller.util.precomputeSearchText
import com.coolappstore.everdialer.by.svhp.controller.util.scoreNoteOrSnippet
import com.coolappstore.everdialer.by.svhp.controller.util.scorePhoneNumberMatch
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.components.tiles.SingleTile
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.modal.data.RecordingItem
import com.coolappstore.everdialer.by.svhp.controller.SmsViewModel
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.ContactDetailsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialPadScreenDestination
import com.ramcosta.composedestinations.generated.destinations.NotesScreenDestination
import com.coolappstore.everdialer.by.svhp.view.components.NavBarVisibilityState
import com.ramcosta.composedestinations.generated.destinations.RecordingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SmsChatScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

import com.coolappstore.everdialer.by.svhp.controller.util.VoiceSearchHelper
import com.coolappstore.everdialer.by.svhp.controller.util.rememberVoiceSearchLauncher

@OptIn(ExperimentalPermissionsApi::class)
@Destination<RootGraph>(style = com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle::class)
@Composable
fun SearchScreen(
    navController: NavController,
    navigator: DestinationsNavigator,
    initialQuery: String? = null
) {
    com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        val permState = rememberPermissionState(Manifest.permission.READ_CONTACTS)
        val listState = rememberLazyListState()

        val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
        DisposableEffect(lifecycleOwner) {
            com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isSearchOpening = true
            val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                    com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isSearchOpening = true
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose {
                lifecycleOwner.lifecycle.removeObserver(observer)
                com.coolappstore.everdialer.by.svhp.view.theme.SettingsClickTracker.isSearchOpening = false
            }
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                ContactSearchContent(
                    navigator = navigator,
                    navController = navController,
                    isGranted = permState.status == PermissionStatus.Granted,
                    onRequestPermission = { permState.launchPermissionRequest() },
                    listState = listState,
                    initialQuery = initialQuery,
                    onBack = {
                        NavBarVisibilityState.hideForSettingsEntry = false
                        closeWithAnimation()
                    }
                )
            }
        }
    }
}

/**
 * Corner shape for a row inside a visually-grouped "card" of lazily rendered results — rounded
 * only on the outer edge of the first/last row in the group so consecutive rows still read as one
 * continuous card, just like [RivoExpressiveCard], while each row is its own LazyColumn item.
 */
@Composable
private fun groupedRowShape(index: Int, count: Int): Shape {
    val corner = (LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (20f / 28f)).dp
    val top = if (index == 0) corner else 0.dp
    val bottom = if (index == count - 1) corner else 0.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactSearchContent(
    navigator: DestinationsNavigator,
    navController: NavController,
    isGranted: Boolean,
    onRequestPermission: () -> Unit,
    listState: androidx.compose.foundation.lazy.LazyListState,
    initialQuery: String? = null,
    onBack: () -> Unit = { navigator.navigateUp() },
    searchBarProgress: Float = 1f,
    contentAlpha: Float = 1f
) {
    val standaloneMode = com.coolappstore.everdialer.by.svhp.LocalStandaloneAppMode.current
    val effectiveGranted = isGranted || standaloneMode == com.coolappstore.everdialer.by.svhp.StandaloneAppMode.SMS
    if (!effectiveGranted) {
        PermissionDeniedView(
            icon = Icons.Default.Person,
            title = "Contacts Permission Required",
            description = "To search your contacts and identify incoming calls, Ever Dialer needs access to your contacts.",
            onGrantClick = onRequestPermission
        )
        return
    }

    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val contactsVM: ContactsViewModel = koinActivityViewModel()
    val callLogVM: CallLogViewModel = koinActivityViewModel()
    val smsVM: SmsViewModel = koinActivityViewModel()
    val allContacts by contactsVM.allContacts.collectAsState()
    val callLogs by callLogVM.allCallLogs.collectAsState()
    val recordings by AppFeatures.rememberRecordings()
    val contactGroups by contactsVM.contactGroups.collectAsState()
    val smsConversations by smsVM.conversations.collectAsState()

    val settingsVer by prefs.settingsChanged.collectAsState()
    val hiddenContactIds = remember(settingsVer) { ContactsHiderManager.getHiddenIds(prefs) }
    val contacts = remember(allContacts, hiddenContactIds, settingsVer) {
        val inStranger = com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)
        val base = if (hiddenContactIds.isEmpty()) allContacts else allContacts.filter { it.id !in hiddenContactIds }
        if (inStranger) {
            (base + com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.getFakeContacts(prefs))
                .filter { com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isContactVisible(prefs, it) }
        } else {
            base
        }
    }
    val isScrollAnimEnabled = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_SCROLL_ANIMATION, true) }
    val use24HourTime = remember(settingsVer) { prefs.getBoolean(PreferenceManager.KEY_CALL_TIME_FORMAT_24H, false) }
    val hiddenGroupIds = remember(settingsVer) { prefs.getHiddenContactGroupIds() }
    val enabledAccountKeys by contactsVM.enabledAccountKeys.collectAsState()
    val contactsAvatarConfig = rememberAvatarDisplayConfig(
        prefs,
        settingsVer,
        PreferenceManager.KEY_CONTACTS_PFP_SHAPE,
        PreferenceManager.KEY_CONTACTS_PFP_SHAPE_ANIMATE
    )
    val callLogsAvatarConfig = rememberAvatarDisplayConfig(
        prefs,
        settingsVer,
        PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE,
        PreferenceManager.KEY_CALL_LOGS_PFP_SHAPE_ANIMATE
    )
    val smsAvatarConfig = rememberAvatarDisplayConfig(
        prefs,
        settingsVer,
        PreferenceManager.KEY_SMS_PFP_SHAPE,
        PreferenceManager.KEY_SMS_PFP_SHAPE_ANIMATE
    )

    LaunchedEffect(Unit) {
        contactsVM.fetchContactGroups()
        smsVM.refreshConversations()
    }

    val visibleContactGroups = remember(contactGroups, hiddenGroupIds, enabledAccountKeys) {
        contactGroups.filter { it.id !in hiddenGroupIds }.filter { group ->
            com.coolappstore.everdialer.by.svhp.view.components.isGroupMatchingAccountFilter(group, enabledAccountKeys)
        }
    }

    val rawFilterState = remember(settingsVer) { prefs.getSearchFilterState() }
    val inStrangerSearch = remember(settingsVer) {
        com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isActive(prefs)
    }
    val hideRecorderInSearch = remember(settingsVer, inStrangerSearch) {
        inStrangerSearch && com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideRecorderEnabled(prefs)
    }
    val hideSettingsInSearch = remember(settingsVer, inStrangerSearch) {
        inStrangerSearch && (
            com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideSettingsIconEnabled(prefs) ||
                com.coolappstore.everdialer.by.svhp.controller.util.StrangerModeManager.isHideInSettingsEnabled(prefs)
        )
    }
    val filterState = remember(rawFilterState, standaloneMode, hideRecorderInSearch, hideSettingsInSearch) {
        val base = when (standaloneMode) {
            com.coolappstore.everdialer.by.svhp.StandaloneAppMode.SMS -> SearchFilterState(
                contacts = false,
                nonContacts = false,
                sms = true,
                recordings = false,
                groups = false,
                contactNotes = false,
                recordingNotes = false,
                settings = false,
                order = listOf("sms")
            )
            com.coolappstore.everdialer.by.svhp.StandaloneAppMode.CONTACTS -> SearchFilterState(
                contacts = true,
                nonContacts = false,
                sms = false,
                recordings = false,
                groups = false,
                contactNotes = false,
                recordingNotes = false,
                settings = false,
                order = listOf("contacts")
            )
            com.coolappstore.everdialer.by.svhp.StandaloneAppMode.NONE -> rawFilterState
        }
        if (hideRecorderInSearch || hideSettingsInSearch) {
            base.copy(
                recordings = if (hideRecorderInSearch) false else base.recordings,
                recordingNotes = if (hideRecorderInSearch) false else base.recordingNotes,
                settings = if (hideSettingsInSearch) false else base.settings
            )
        } else base
    }

    // TextFieldValue (not a plain String) so the cursor position survives this screen being
    // recreated — e.g. navigating into a contact's details and pressing back. With a plain
    // String, re-requesting focus on the freshly recomposed field always snapped the cursor
    // back to index 0 instead of staying at the end of the restored text.
    var queryFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        val q = initialQuery ?: ""
        mutableStateOf(TextFieldValue(q, TextRange(q.length)))
    }
    val query = queryFieldValue.text
    val searchHistory = remember(settingsVer) {
        SearchHistoryManager.getHistory(prefs, SearchHistoryManager.Type.UNIVERSAL)
    }
    fun saveSearchQuery() {
        if (query.isNotBlank()) {
            SearchHistoryManager.addHistory(prefs, SearchHistoryManager.Type.UNIVERSAL, query)
        }
    }
    val voiceSearchLauncher = rememberVoiceSearchLauncher { spokenText ->
        queryFieldValue = TextFieldValue(spokenText, TextRange(spokenText.length))
        if (spokenText.isNotBlank()) {
            SearchHistoryManager.addHistory(prefs, SearchHistoryManager.Type.UNIVERSAL, spokenText)
        }
    }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    // Only auto-focus + show the keyboard the very first time this screen is genuinely entered,
    // not every time it re-enters composition — which also happens when returning here after a
    // destination pushed on top of it (e.g. tapping a result to open the Dialpad, then closing
    // the Dialpad) navigates back. Without this guard, LaunchedEffect(Unit) refires on that
    // return trip and pops the keyboard back open right as the Dialpad page closes.
    var hasAutoFocused by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!hasAutoFocused) {
            hasAutoFocused = true
            kotlinx.coroutines.delay(180)
            focusRequester.requestFocus()
            // Restore the cursor to the end of any already-typed query rather than letting the
            // newly (re)created text field default the selection back to the very start.
            queryFieldValue = queryFieldValue.copy(selection = TextRange(queryFieldValue.text.length))
            keyboardController?.show()
        }
    }


    // ── Precomputed search index over `contacts` ────────────────────────────────────────────
    // Built only when the contacts list itself changes (cold start / cache refresh) instead of
    // on every keystroke, keeping typing instant even with 2,500+ contacts.
    data class IndexedPhone(val digitsOnly: String, val cleanWithPlus: String)
    data class IndexedContact(
        val contact: Contact,
        val nameIndex: IndexedSearchText,
        val phones: List<IndexedPhone>
    )
    val contactIndex = remember(contacts) {
        contacts.map { c ->
            IndexedContact(
                contact = c,
                nameIndex = precomputeSearchText(c.name),
                phones = c.phoneNumbers.map { num ->
                    IndexedPhone(
                        digitsOnly = normalizePhoneDigitsOnly(num),
                        cleanWithPlus = normalizePhoneCleanWithPlus(num)
                    )
                }
            )
        }
    }

    // Notes live on disk as individual files — reading them is real I/O, so this loads once per
    // Search session instead of on every keystroke.
    var allNotes by remember { mutableStateOf<List<NoteEntry>>(emptyList()) }
    LaunchedEffect(Unit) {
        allNotes = withContext(Dispatchers.IO) {
            runCatching { NoteManager.getAllNotes(context) }.getOrDefault(emptyList())
        }
    }

    val appLang = LocalAppLanguage.current
    val globalSettings = remember { buildGlobalSettingsSearchEntries() }
    data class IndexedSettingEntry(
        val entry: GlobalSettingsSearchEntry,
        val titleIndex: IndexedSearchText,
        val subtitleIndex: IndexedSearchText,
        val keywordsIndex: IndexedSearchText?,
        val trTitleIndex: IndexedSearchText?,
        val trSubtitleIndex: IndexedSearchText?
    )
    val settingsIndex = remember(globalSettings, appLang) {
        globalSettings.map { entry ->
            val trTitle = if (entry.translateTitle) AppStrings.get(entry.title, appLang) else entry.title
            val trSubtitle = if (entry.translateSubtitle) AppStrings.get(entry.subtitle, appLang) else entry.subtitle
            IndexedSettingEntry(
                entry = entry,
                titleIndex = precomputeSearchText(entry.title),
                subtitleIndex = precomputeSearchText(entry.subtitle),
                keywordsIndex = if (entry.searchKeywords.isNotBlank()) precomputeSearchText(entry.searchKeywords) else null,
                trTitleIndex = if (entry.translateTitle && trTitle != entry.title) precomputeSearchText(trTitle) else null,
                trSubtitleIndex = if (entry.translateSubtitle && trSubtitle != entry.subtitle) precomputeSearchText(trSubtitle) else null
            )
        }
    }

    var prevQueryForScroll by rememberSaveable { mutableStateOf(query) }
    LaunchedEffect(query) {
        if (query != prevQueryForScroll) {
            prevQueryForScroll = query
            if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
                listState.scrollToItem(0)
            }
        }
    }

    // ── Synchronous, same-frame search ──────────────────────────────────────────────────────
    // Deliberately NOT a LaunchedEffect/coroutine + mutableStateOf combo: that pattern always
    // renders one extra frame with the *previous* (often empty) results before the new ones
    // land, which is exactly the "flashes no results for a moment" bug. Filtering & relevance
    // ranking run directly inside composition via `remember`, keyed on the query and precomputed
    // indexes so every result is returned and ranked by relevance on the very first frame.
    data class SearchResults(
        val contacts: List<Contact>,
        val nonContacts: List<CallLogEntry>,
        val sms: List<SmsConversation>,
        val notes: List<NoteEntry>,
        val recordingNotes: List<RecordingItem>,
        val recordings: List<RecordingItem>,
        val groups: List<com.coolappstore.everdialer.by.svhp.modal.data.ContactGroup>,
        val settings: List<GlobalSettingsSearchEntry>
    )
    val emptySearchResults = remember { SearchResults(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList()) }
    val searchResults = remember(query, contactIndex, callLogs, smsConversations, allNotes, recordings, visibleContactGroups, settingsIndex, filterState) {
        val q = query.trim()
        if (q.isEmpty()) {
            return@remember if (filterState.groups && visibleContactGroups.isNotEmpty()) {
                SearchResults(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), visibleContactGroups, emptyList())
            } else {
                emptySearchResults
            }
        }

        val indexedQuery = precomputeSearchQuery(q)
        if (indexedQuery.norm.isEmpty()) {
            return@remember emptySearchResults
        }

        val fc = if (!filterState.contacts) emptyList()
        else contactIndex.mapNotNull { entry ->
            val nameScore = fuzzySearchScore(entry.nameIndex, indexedQuery)
            var bestPhoneScore: Int? = null
            if (indexedQuery.isPhoneLike) {
                for (p in entry.phones) {
                    val ps = scorePhoneNumberMatch(p.digitsOnly, p.cleanWithPlus, indexedQuery)
                    if (ps != null && (bestPhoneScore == null || ps > bestPhoneScore)) {
                        bestPhoneScore = ps
                    }
                }
            }
            val score = maxOf(nameScore ?: -1, bestPhoneScore ?: -1)
            if (score >= 0) Pair(entry, score) else null
        }.sortedWith(
            compareByDescending<Pair<IndexedContact, Int>> { it.second }
                .thenBy { it.first.nameIndex.norm }
        ).map { it.first.contact }

        // Numbers that show up in the call log but aren't saved as a contact — i.e. what
        // "Non contacts" in the Filter menu refers to. Deduplicated by normalized number,
        // keeping the most recent entry (callLogs is already date-descending).
        val ncr = if (!filterState.nonContacts) emptyList()
        else {
            val seen = LinkedHashMap<String, CallLogEntry>()
            callLogs.asSequence()
                .filter { it.contactId.isNullOrBlank() }
                .forEach { entry ->
                    val key = normalizeNumberDigits(entry.number).filter { it.isDigit() }.takeLast(9)
                        .ifBlank { entry.number }
                    seen.putIfAbsent(key, entry)
                }
            seen.values.mapNotNull { entry ->
                val phoneScore = scorePhoneNumberMatch(
                    phoneDigitsOnly = normalizePhoneDigitsOnly(entry.number),
                    phoneCleanWithPlus = normalizePhoneCleanWithPlus(entry.number),
                    query = indexedQuery
                )
                val nameScore = if (entry.isCallerIdName && !entry.name.isNullOrBlank()) {
                    fuzzySearchScore(precomputeSearchText(entry.name), indexedQuery)
                } else null
                val score = maxOf(phoneScore ?: -1, nameScore ?: -1)
                if (score >= 0) entry to score else null
            }.sortedByDescending { it.second }
                .map { it.first }
        }

        val srSms = if (!filterState.sms) emptyList()
        else smsConversations.mapNotNull { conv ->
            val nameScore = conv.contactName?.let { fuzzySearchScore(precomputeSearchText(it), indexedQuery) }
            val addrPhoneScore = scorePhoneNumberMatch(
                phoneDigitsOnly = normalizePhoneDigitsOnly(conv.address),
                phoneCleanWithPlus = normalizePhoneCleanWithPlus(conv.address),
                query = indexedQuery
            )
            // Alphanumeric sender IDs (e.g. bank/service names) when query is text
            val addrTextScore = if (!indexedQuery.isPhoneLike) {
                fuzzySearchScore(precomputeSearchText(conv.address), indexedQuery)
            } else null
            val snippetScore = scoreNoteOrSnippet(conv.snippet, indexedQuery)?.let { (it - 1_500).coerceAtLeast(1) }
            val score = maxOf(nameScore ?: -1, addrPhoneScore ?: -1, addrTextScore ?: -1, snippetScore ?: -1)
            if (score >= 0) conv to score else null
        }.sortedByDescending { it.second }
            .map { it.first }

        // Notes attached to a contact/number (from the call screen or contact info screen).
        val cnr = if (!filterState.contactNotes) emptyList()
        else allNotes.mapNotNull { note ->
            val nameScore = fuzzySearchScore(precomputeSearchText(note.contactName), indexedQuery)
            val phoneScore = scorePhoneNumberMatch(
                phoneDigitsOnly = normalizePhoneDigitsOnly(note.phoneNumber),
                phoneCleanWithPlus = normalizePhoneCleanWithPlus(note.phoneNumber),
                query = indexedQuery
            )
            val contentScore = scoreNoteOrSnippet(note.content, indexedQuery)?.let { (it - 1_000).coerceAtLeast(1) }
            val score = maxOf(nameScore ?: -1, phoneScore ?: -1, contentScore ?: -1)
            if (score >= 0) note to score else null
        }.sortedByDescending { it.second }
            .map { it.first }

        // Notes attached to individual call recordings (call recorder's playback screen).
        val rnrScored = if (!filterState.recordingNotes) emptyList()
        else recordings.mapNotNull { rec ->
            if (rec.noteText.isBlank()) null
            else scoreNoteOrSnippet(rec.noteText, indexedQuery)?.let { rec to it }
        }.sortedByDescending { it.second }
        val rnr = rnrScored.map { it.first }
        val rnrUris = rnr.mapTo(HashSet(rnr.size)) { it.uri }

        // The call recordings themselves — matched by the caller's name/number rather than
        // by note content (that's `rnr` above). Excludes anything already counted there so
        // the same recording doesn't show up twice under two different headings.
        val rr = if (!filterState.recordings) emptyList()
        else recordings.mapNotNull { rec ->
            if (rec.uri in rnrUris) null
            else {
                val cName = rec.contactName
                val nameScore = if (!cName.isNullOrBlank()) fuzzySearchScore(precomputeSearchText(cName), indexedQuery) else null
                val phoneScore = scorePhoneNumberMatch(
                    phoneDigitsOnly = normalizePhoneDigitsOnly(rec.phoneNumber),
                    phoneCleanWithPlus = normalizePhoneCleanWithPlus(rec.phoneNumber),
                    query = indexedQuery
                )
                val score = maxOf(nameScore ?: -1, phoneScore ?: -1)
                if (score >= 0) rec to score else null
            }
        }.sortedByDescending { it.second }
            .map { it.first }

        val gr = if (!filterState.groups) emptyList()
        else visibleContactGroups.mapNotNull { group ->
            fuzzySearchScore(precomputeSearchText(group.name), indexedQuery)?.let { group to it }
        }.sortedWith(
            compareByDescending<Pair<com.coolappstore.everdialer.by.svhp.modal.data.ContactGroup, Int>> { it.second }
                .thenBy { it.first.name.lowercase() }
        ).map { it.first }

        val sr = if (!filterState.settings) emptyList()
        else settingsIndex.mapNotNull { item ->
            val titleScore = fuzzySearchScore(item.titleIndex, indexedQuery)
            val trTitleScore = item.trTitleIndex?.let { fuzzySearchScore(it, indexedQuery) }
            val subScore = fuzzySearchScore(item.subtitleIndex, indexedQuery)?.let { (it - 400).coerceAtLeast(1) }
            val trSubScore = item.trSubtitleIndex?.let { fuzzySearchScore(it, indexedQuery)?.let { s -> (s - 400).coerceAtLeast(1) } }
            val kwScore = item.keywordsIndex?.let { fuzzySearchScore(it, indexedQuery)?.let { s -> (s - 600).coerceAtLeast(1) } }
            val score = maxOf(titleScore ?: -1, trTitleScore ?: -1, subScore ?: -1, trSubScore ?: -1, kwScore ?: -1)
            if (score >= 0) item.entry to score else null
        }.sortedByDescending { it.second }
            .map { it.first }

        SearchResults(fc, ncr, srSms, cnr, rnr, rr, gr, sr)
    }
    val filteredContacts = searchResults.contacts
    val nonContactResults = searchResults.nonContacts
    val smsResults = searchResults.sms
    val contactNoteResults = searchResults.notes
    val recordingNoteResults = searchResults.recordingNotes
    val recordingResults = searchResults.recordings
    val groupResults = searchResults.groups
    val settingResults = searchResults.settings

    val totalResults = filteredContacts.size + nonContactResults.size + smsResults.size + recordingResults.size +
            groupResults.size + contactNoteResults.size + recordingNoteResults.size + settingResults.size
    val hasAnyResults = totalResults > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .imePadding()
    ) {
        // Search bar + filter button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppSearchBar(
                modifier = Modifier.weight(1f),
                isEditable = true,
                query = queryFieldValue,
                onQueryChange = { queryFieldValue = it },
                onBackClick = onBack,
                onClearClick = { queryFieldValue = TextFieldValue("") },
                onVoiceClick = { VoiceSearchHelper.launchVoiceSearch(context, voiceSearchLauncher) },
                focusRequester = focusRequester,
                onSearchAction = {
                    saveSearchQuery()
                    keyboardController?.hide()
                },
                animProgress = searchBarProgress
            )
            if (standaloneMode == com.coolappstore.everdialer.by.svhp.StandaloneAppMode.NONE) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        alpha = contentAlpha
                        scaleX = (0.5f + 0.5f * contentAlpha).coerceIn(0f, 1f)
                        scaleY = (0.5f + 0.5f * contentAlpha).coerceIn(0f, 1f)
                    }
                ) {
                    SearchFilterButton()
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .graphicsLayer { alpha = contentAlpha }
        ) {
            // Call this number chip
        if (standaloneMode == com.coolappstore.everdialer.by.svhp.StandaloneAppMode.NONE &&
            query.isNotEmpty() && query.all { it.isDigit() || it == '+' || it == '-' || it == ' ' }
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Call, null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Call $query",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        saveSearchQuery()
                        keyboardController?.hide()
                        navigator.navigate(DialPadScreenDestination(initialNumber = query))
                    }) {
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Open Dialpad"), color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Which top-level state the body below is in — used as the AnimatedContent key so
        // switching between them (e.g. blank prompt → results appearing as you type) gets the
        // same kind of sliding/fading reveal as the Dialpad's search results panel, instead of
        // just instantly swapping.
        val needsContactsLoading = (filterState.contacts || filterState.groups) &&
            contacts.isEmpty() && visibleContactGroups.isEmpty()
        val searchUiState = when {
            needsContactsLoading -> "loading"
            query.isBlank() && !hasAnyResults -> "blank"
            !hasAnyResults -> "empty"
            else -> "results"
        }
        AnimatedContent(
            targetState = searchUiState,
            transitionSpec = {
                (fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 6 } +
                        expandVertically(tween(380, easing = FastOutSlowInEasing), expandFrom = Alignment.Top))
                    .togetherWith(
                        fadeOut(tween(220, easing = FastOutLinearInEasing)) +
                                shrinkVertically(tween(220, easing = FastOutLinearInEasing), shrinkTowards = Alignment.Top)
                    )
            },
            label = "SearchResultsState"
        ) { state ->
            when (state) {
                "loading" -> RivoLoadingIndicatorView()
                "blank" -> {
                    if (searchHistory.isNotEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
                            SearchHistorySection(
                                history = searchHistory,
                                onItemClick = { item ->
                                    queryFieldValue = TextFieldValue(item, TextRange(item.length))
                                    SearchHistoryManager.addHistory(prefs, SearchHistoryManager.Type.UNIVERSAL, item)
                                },
                                onRemoveItem = { item ->
                                    SearchHistoryManager.removeHistoryItem(prefs, SearchHistoryManager.Type.UNIVERSAL, item)
                                },
                                onClearAll = {
                                    SearchHistoryManager.clearHistory(prefs, SearchHistoryManager.Type.UNIVERSAL)
                                }
                            )
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    null,
                                    modifier = Modifier.size(48.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                )
                                val blankTitle = when (standaloneMode) {
                                    com.coolappstore.everdialer.by.svhp.StandaloneAppMode.SMS -> "Search Messages"
                                    com.coolappstore.everdialer.by.svhp.StandaloneAppMode.CONTACTS -> "Search Contacts"
                                    com.coolappstore.everdialer.by.svhp.StandaloneAppMode.NONE -> "Universal Search"
                                }
                                Text(
                                    com.coolappstore.everdialer.by.svhp.controller.util.tr(blankTitle),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                "empty" -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.SearchOff,
                                null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Text(
                                "No results for \"$query\"",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                ScrollHapticsEffect(listState = listState)
                // ── Virtualized results list ────────────────────────────────────────────────
                // Every row below is its own LazyColumn item (itemsIndexed) instead of being
                // eagerly `forEach`-composed inside a single non-lazy `item {}`. That non-lazy
                // pattern is exactly what made typing feel laggy/hardcoded on large contact
                // lists: every keystroke recomposed and measured *every* matched row at once
                // (hundreds of ContactListItems, each with its own avatar image load, gesture
                // detector, and animation) before the frame could even show the new character.
                // Rows are now composed/measured only when they actually scroll into view —
                // the same "only pay for what's on screen" approach that keeps the Dialpad's
                // inline search snappy — while still keeping the same look via
                // [groupedRowShape] (rounded top/bottom only) and the exact same tile
                // composables/animations already used elsewhere.
                CompositionLocalProvider(LocalAvatarDisplayConfig provides contactsAvatarConfig) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.padding(start = 8.dp),
                            shape = RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("$totalResults Result${if (totalResults != 1) "s" else ""}"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    filterState.order.forEach { sectionKey ->
                        when (sectionKey) {
                            "contacts" -> {
                                if (filteredContacts.isNotEmpty()) {
                                    item(key = "section_contacts_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Contacts")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = filteredContacts,
                                        key = { index, contact -> "contact_${contact.id}_$index" }
                                    ) { index, contact ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, filteredContacts.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                ContactListItem(
                                                    contact = contact,
                                                    navigator = navigator
                                                )
                                                if (index < filteredContacts.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_contacts_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "non_contacts" -> {
                                if (nonContactResults.isNotEmpty()) {
                                    item(key = "section_non_contacts_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Non Contacts")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = nonContactResults,
                                        key = { index, entry -> "noncontact_${entry.number}_${entry.date}_$index" }
                                    ) { index, entry ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, nonContactResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                CompositionLocalProvider(LocalAvatarDisplayConfig provides callLogsAvatarConfig) {
                                                SingleTile(
                                                    title = entry.name?.ifEmpty { entry.number } ?: entry.number,
                                                    subtitle = if (entry.name.isNullOrEmpty() || entry.name == entry.number) null else entry.number,
                                                    icon = Icons.Default.Person,
                                                    phoneNumber = entry.number,
                                                    onAvatarClick = {
                                                        keyboardController?.hide()
                                                        navigator.navigate(ContactDetailsScreenDestination(phoneNumber = entry.number))
                                                    },
                                                    trailingContent = {
                                                        IconButton(onClick = {
                                                            keyboardController?.hide()
                                                            navigator.navigate(DialPadScreenDestination(initialNumber = entry.number))
                                                        }) {
                                                            Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary)
                                                        }
                                                    },
                                                    onClick = {
                                                        keyboardController?.hide()
                                                        navigator.navigate(DialPadScreenDestination(initialNumber = entry.number))
                                                    }
                                                )
                                                }
                                                if (index < nonContactResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_non_contacts_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "sms" -> {
                                if (smsResults.isNotEmpty()) {
                                    item(key = "section_sms_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "SMS")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = smsResults,
                                        key = { index, conv -> "sms_${conv.threadId}_$index" }
                                    ) { index, conv ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, smsResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                CompositionLocalProvider(LocalAvatarDisplayConfig provides smsAvatarConfig) {
                                                SingleTile(
                                                    title = conv.contactName ?: conv.address,
                                                    subtitle = conv.snippet,
                                                    photoUri = conv.photoUri,
                                                    phoneNumber = conv.address,
                                                    onAvatarClick = {
                                                        keyboardController?.hide()
                                                        navigator.navigate(ContactDetailsScreenDestination(phoneNumber = conv.address))
                                                    },
                                                    onClick = {
                                                        saveSearchQuery()
                                                        keyboardController?.hide()
                                                        navigator.navigate(
                                                            SmsChatScreenDestination(
                                                                threadId = conv.threadId,
                                                                address = conv.address,
                                                                contactName = conv.contactName
                                                            )
                                                        )
                                                    }
                                                )
                                                }
                                                if (index < smsResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_sms_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "recordings" -> {
                                if (recordingResults.isNotEmpty()) {
                                    item(key = "section_recordings_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Recordings")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = recordingResults,
                                        key = { index, rec -> "recording_${rec.uri}_$index" }
                                    ) { index, rec ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, recordingResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                CompositionLocalProvider(LocalAvatarDisplayConfig provides callLogsAvatarConfig) {
                                                SingleTile(
                                                    title = rec.contactName?.ifBlank { rec.phoneNumber } ?: rec.phoneNumber,
                                                    subtitle = rec.phoneNumber,
                                                    icon = Icons.Default.Mic,
                                                    phoneNumber = rec.phoneNumber,
                                                    trailingContent = rec.date?.let { recDate ->
                                                        {
                                                            Column(
                                                                horizontalAlignment = Alignment.End,
                                                                verticalArrangement = Arrangement.Center
                                                            ) {
                                                                Text(
                                                                    text = formatTimeOnly(recDate.time, use24HourTime),
                                                                    style = MaterialTheme.typography.bodySmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    maxLines = 1
                                                                )
                                                                Text(
                                                                    text = formatCallLogDate(recDate.time),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    },
                                                    onAvatarClick = {
                                                        keyboardController?.hide()
                                                        navigator.navigate(ContactDetailsScreenDestination(phoneNumber = rec.phoneNumber))
                                                    },
                                                    onClick = {
                                                        keyboardController?.hide()
                                                        NavBarVisibilityState.hideForSettingsEntry = true
                                                        navigator.navigate(
                                                            RecordingsScreenDestination(
                                                                openedFromSettings = true,
                                                                openedRecordingUri = rec.uri.toString()
                                                            )
                                                        )
                                                    }
                                                )
                                                }
                                                if (index < recordingResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_recordings_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "groups" -> {
                                if (groupResults.isNotEmpty()) {
                                    item(key = "section_groups_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Groups")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = groupResults,
                                        key = { index, group -> "group_${group.id}_$index" }
                                    ) { index, group ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, groupResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                SingleTile(
                                                    title = group.name,
                                                    subtitle = "${group.contactIds.size} ${if (group.contactIds.size == 1) "contact" else "contacts"}",
                                                    icon = Icons.Default.Group,
                                                    iconContainerColor = Color(0xFF2196F3),
                                                    onClick = {
                                                        contactsVM.setGroupFilter(group.id)
                                                        navController.navigate(ContactScreenDestination.route) {
                                                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                                            launchSingleTop = true
                                                            restoreState = true
                                                        }
                                                    }
                                                )
                                                if (index < groupResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_groups_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "contact_notes" -> {
                                if (contactNoteResults.isNotEmpty()) {
                                    item(key = "section_contact_notes_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Notes")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = contactNoteResults,
                                        key = { index, note -> "note_${note.file.absolutePath}_$index" }
                                    ) { index, note ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, contactNoteResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                SingleTile(
                                                    title = note.contactName.ifBlank { note.phoneNumber.ifBlank { "Unknown" } },
                                                    subtitle = note.content,
                                                    icon = Icons.Default.StickyNote2,
                                                    phoneNumber = note.phoneNumber,
                                                    onAvatarClick = {
                                                        keyboardController?.hide()
                                                        navigator.navigate(ContactDetailsScreenDestination(phoneNumber = note.phoneNumber))
                                                    },
                                                    supportingContent = {
                                                        Text(
                                                            note.content,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    onClick = {
                                                        keyboardController?.hide()
                                                        NavBarVisibilityState.hideForSearchResult = true
                                                        navigator.navigate(NotesScreenDestination(highlightQuery = query))
                                                    }
                                                )
                                                if (index < contactNoteResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_contact_notes_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "recording_notes" -> {
                                if (recordingNoteResults.isNotEmpty()) {
                                    item(key = "section_recording_notes_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Recording Notes")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = recordingNoteResults,
                                        key = { index, rec -> "recordingnote_${rec.uri}_$index" }
                                    ) { index, rec ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, recordingNoteResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                CompositionLocalProvider(LocalAvatarDisplayConfig provides callLogsAvatarConfig) {
                                                SingleTile(
                                                    title = rec.contactName?.ifBlank { rec.phoneNumber } ?: rec.phoneNumber,
                                                    subtitle = rec.noteText,
                                                    icon = Icons.Default.Mic,
                                                    phoneNumber = rec.phoneNumber,
                                                    onAvatarClick = {
                                                        keyboardController?.hide()
                                                        navigator.navigate(ContactDetailsScreenDestination(phoneNumber = rec.phoneNumber))
                                                    },
                                                    supportingContent = {
                                                        Text(
                                                            rec.noteText,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    onClick = {
                                                        keyboardController?.hide()
                                                        NavBarVisibilityState.hideForSettingsEntry = true
                                                        navigator.navigate(
                                                            RecordingsScreenDestination(
                                                                openedFromSettings = true,
                                                                openedRecordingUri = rec.uri.toString()
                                                            )
                                                        )
                                                    }
                                                )
                                                }
                                                if (index < recordingNoteResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_recording_notes_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                            "settings" -> {
                                if (settingResults.isNotEmpty()) {
                                    item(key = "section_settings_header") {
                                        RivoScrollAnimatedItem(enabled = isScrollAnimEnabled) {
                                            Column {
                                                RivoSectionHeader(title = "Settings")
                                                Spacer(modifier = Modifier.height(8.dp))
                                            }
                                        }
                                    }
                                    itemsIndexed(
                                        items = settingResults,
                                        key = { index, entry -> "setting_${entry.key}_${entry.title}_$index" }
                                    ) { index, entry ->
                                        RivoScrollAnimatedItem(
                                            enabled = isScrollAnimEnabled,
                                            modifier = Modifier.animateItem(
                                                fadeInSpec = tween(320, easing = FastOutSlowInEasing),
                                                placementSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                                                fadeOutSpec = tween(180, easing = FastOutLinearInEasing)
                                            )
                                        ) {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = groupedRowShape(index, settingResults.size),
                                            color = MaterialTheme.colorScheme.surfaceContainerLow
                                        ) {
                                            Column {
                                                RivoListItem(
                                                    headline = entry.title,
                                                    supporting = entry.subtitle,
                                                    leadingIcon = entry.icon,
                                                    iconContainerColor = entry.iconContainerColor,
                                                    trailingIcon = Icons.Default.ChevronRight,
                                                    onClick = {
                                                        keyboardController?.hide()
                                                        if (entry.navigateTo != null) {
                                                            entry.navigateTo.invoke(navigator)
                                                        } else {
                                                            navigator.navigate(SettingsScreenDestination(highlightKey = entry.key))
                                                        }
                                                    }
                                                )
                                                if (index < settingResults.size - 1) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                    )
                                                }
                                            }
                                        }
                                        }
                                    }
                                    item(key = "section_settings_spacer") { Spacer(modifier = Modifier.height(16.dp)) }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
                }
                }
            }
        }
        }
    }
}
