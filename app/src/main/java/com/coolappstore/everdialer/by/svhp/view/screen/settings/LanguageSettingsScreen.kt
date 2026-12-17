package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.controller.util.AppLanguage
import com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager
import com.coolappstore.everdialer.by.svhp.controller.util.LanguageCategory
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun LanguageSettingsScreen(
    navigator: DestinationsNavigator,
    highlightKey: String? = null
) {
    val context = LocalContext.current
    val prefs: PreferenceManager = koinInject()
    val settingsVer by prefs.settingsChanged.collectAsState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    var selectedCountry by rememberSaveable { mutableStateOf(AppLanguageManager.COUNTRY_ALL) }

    LaunchedEffect(highlightKey) {
        if (highlightKey != null) {
            selectedCountry = AppLanguageManager.COUNTRY_ALL
        }
    }

    val currentLangCode = remember(settingsVer) {
        prefs.getAppLanguage()
    }

    val pinnedLanguages = remember {
        AppLanguageManager.SUPPORTED_LANGUAGES.filter {
            it.code == PreferenceManager.LANGUAGE_SYSTEM || it.code == PreferenceManager.LANGUAGE_ENGLISH
        }
    }

    val countryFilters = remember {
        AppLanguageManager.COUNTRY_FILTERS
    }

    val categorizedLanguages = remember(selectedCountry) {
        AppLanguageManager.languagesForCountry(selectedCountry)
            .groupBy { it.category }
            .entries
            .sortedBy { it.key.ordinal }
    }

    val onSelectLanguage: (String) -> Unit = { code ->
        if (!currentLangCode.equals(code, ignoreCase = true)) {
            prefs.setAppLanguage(code)
            AppLanguageManager.applyLocale(context, code, recreateActivity = false)
        }
    }

    val appRoundness = LocalCardCornerRadius.current.value.coerceAtLeast(0f)
    val chipShape = RoundedCornerShape((appRoundness * (16f / 28f)).dp)

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = tr("Languages"),
                onBackClick = { navigator.navigateUp() }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())

        val scrollState = rememberScrollState()
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(start = 16.dp, top = padding.calculateTopPadding() + 12.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)

            // ── Pinned Default Languages (System default & English on top) ──
            RivoAnimatedSection(delayMs = 0L) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ImmutableSectionLabel(LanguageCategory.DEFAULT.title)
                    RivoExpressiveCard {
                        pinnedLanguages.forEachIndexed { index, lang ->
                            LanguageRow(
                                lang = lang,
                                isSelected = currentLangCode.equals(lang.code, ignoreCase = true),
                                highlightedKey = highlightedKey,
                                onHighlightConsumed = { highlightedKey = null },
                                onClick = { onSelectLanguage(lang.code) }
                            )
                            if (index < pinnedLanguages.lastIndex) {
                                CardDivider()
                            }
                        }
                    }
                }
            }

            // ── Horizontally Scrollable Country Pills ───────────────────────
            RivoAnimatedSection(delayMs = 40L) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SectionLabel(tr("Choose App Language"))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(countryFilters, key = { it }) { country ->
                            val isChipSelected = selectedCountry == country
                            FilterChip(
                                selected = isChipSelected,
                                onClick = {
                                    selectedCountry = if (isChipSelected && country != AppLanguageManager.COUNTRY_ALL) {
                                        AppLanguageManager.COUNTRY_ALL
                                    } else {
                                        country
                                    }
                                },
                                // Keep country names untranslated so users can always navigate filters safely.
                                label = { Text(country) },
                                shape = chipShape,
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            // ── Categorised Languages List ──────────────────────────────────
            categorizedLanguages.forEachIndexed { sectionIndex, (category, categoryLanguages) ->
                RivoAnimatedSection(delayMs = (60L + sectionIndex * 25L).coerceAtMost(160L)) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ImmutableSectionLabel(category.title)
                        RivoExpressiveCard {
                            categoryLanguages.forEachIndexed { index, lang ->
                                val highlightModifierKey = if (selectedCountry == AppLanguageManager.COUNTRY_ALL || lang.category != LanguageCategory.DEFAULT) {
                                    lang.code
                                } else {
                                    "${lang.code}_filtered"
                                }
                                LanguageRow(
                                    lang = lang,
                                    isSelected = currentLangCode.equals(lang.code, ignoreCase = true),
                                    highlightKeyName = highlightModifierKey,
                                    highlightedKey = highlightedKey,
                                    onHighlightConsumed = { highlightedKey = null },
                                    onClick = { onSelectLanguage(lang.code) }
                                )
                                if (index < categoryLanguages.lastIndex) {
                                    CardDivider()
                                }
                            }
                        }
                    }
                }
            }

            // ── Information Note ─────────────────────────────────────────────
            RivoAnimatedSection(delayMs = 120L) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Right-to-Left (RTL)"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tr("Selecting Arabic, Persian or Urdu activates Right-to-Left layout throughout the app, mirroring navigation and swipes while preserving standard dialpad keys."),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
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
private fun ImmutableSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp),
        color = rivoHeadingColor()
    )
}

@Composable
private fun LanguageRow(
    lang: AppLanguage,
    isSelected: Boolean,
    highlightKeyName: String = lang.code,
    highlightedKey: String?,
    onHighlightConsumed: () -> Unit,
    onClick: () -> Unit
) {
    RivoListItem(
        headline = AppLanguageManager.formatDisplayName(lang),
        supporting = lang.subtitle,
        leadingIcon = Icons.Default.Translate,
        iconContainerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
        trailingIcon = if (isSelected) Icons.Default.Check else null,
        trailingIconTint = MaterialTheme.colorScheme.primary,
        trailingIconContainerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else null,
        // Never translate language titles/subtitles so accidental changes remain easy to undo.
        translateHeadline = false,
        translateSupporting = false,
        modifier = Modifier.settingsSearchHighlight(highlightKeyName, highlightedKey, onHighlightConsumed),
        onClick = onClick
    )
}

