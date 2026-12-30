package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.coolappstore.everdialer.by.svhp.APP_VERSION
import com.coolappstore.everdialer.by.svhp.view.components.DonateOptionDialog
import com.coolappstore.everdialer.by.svhp.GITHUB_URL
import com.coolappstore.everdialer.by.svhp.PLAYSTORE_PRIVACY_POLICY_URL
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.TELEGRAM_ANNOUNCEMENTS_CHANNEL_URL
import com.coolappstore.everdialer.by.svhp.TELEGRAM_CHANNEL_URL
import com.coolappstore.everdialer.by.svhp.TELEGRAM_DEV_URL
import com.coolappstore.everdialer.by.svhp.TELEGRAM_SUPPORT_URL
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.openLink
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.SettingsBackIconButton
import com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint
import com.coolappstore.everdialer.by.svhp.view.components.settingsSearchHighlight
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur

private val ColorBlue     = Color(0xFF2196F3)
private val ColorGreen    = Color(0xFF4CAF50)
private val ColorDeepPurp = Color(0xFF7C4DFF)
private val ColorOrange   = Color(0xFFFF9800)
private val ColorCyan     = Color(0xFF00BCD4)
private val ColorTeal     = Color(0xFF009688)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun AboutAppScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()

    // Hidden easter egg: tapping "Made By Hari :)" 3 times quickly toggles a secret flag that hides
    // the Rate and Review section (and its heading) from Settings, and also hides the manual
    // "Hide Rate And Review" toggle in Appearance so there's no visible trace of it :)
    var hariTapCount by remember { mutableStateOf(0) }
    var lastHariTapTime by remember { mutableStateOf(0L) }
    val selectedAppNameKey = prefs.getString(PreferenceManager.KEY_APP_NAME_PRESET, "default") ?: "default"
    val displayAppName = buildAppNamePresets(context).firstOrNull { it.key == selectedAppNameKey }?.label
        ?.substringBefore(" (Default)")
        ?: com.coolappstore.everdialer.by.svhp.APP_NAME
    var highlightedKey by remember { mutableStateOf(highlightKey) }
    var showDonateDialog by remember { mutableStateOf(false) }
    var showBmacDialog by remember { mutableStateOf(false) }
    var showGithubSponsorDialog by remember { mutableStateOf(false) }

    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.75f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "logoScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(450),
        label = "logoAlpha"
    )
    LaunchedEffect(Unit) { visible = true }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar(
                title = "About Ever Dialer",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        val scrollState = rememberScrollState()
        com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(scrollModifier)
                .padding(start = 16.dp, top = padding.calculateTopPadding() + 12.dp, end = 16.dp, bottom = 24.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSearchEntryPoint(navigator = navigator)

            // ── Unified Hero Card with Material Expressive Dual-Pane Shape ────
            RivoAnimatedSection(delayMs = 40L) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Top row: Dual-pane header (App Icon on left, Title & Badges on right)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            // Left pane: App Icon with expressive container
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .size(86.dp)
                                    .scale(scale)
                                    .alpha(alpha),
                                shadowElevation = 0.dp
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(R.mipmap.ic_launcher)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Ever Dialer Icon",
                                        modifier = Modifier.size(68.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            // Right pane: Title, Tagline and Badges
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = displayAppName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Modern. Fast. Reliable."),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(Modifier.height(4.dp))

                                // Chips row
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Version chip
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = null,
                                                modifier = Modifier.size(13.dp),
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Text(
                                                text = "v$APP_VERSION",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    // Open Source badge
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.VerifiedUser,
                                                contentDescription = null,
                                                modifier = Modifier.size(13.dp),
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                            Text(
                                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("GPL-3.0"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom row: Quick stats row (App Build & License)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AboutStatCard(
                                label = "Installed Build",
                                value = AppFeatures.installedBuildName,
                                icon = Icons.Outlined.PhoneAndroid,
                                modifier = Modifier.weight(1f)
                            )
                            AboutStatCard(
                                label = "License",
                                value = "GNU GPL v3",
                                icon = Icons.Outlined.Code,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // ── Developer & Project Section ────────────────────────────
            RivoAnimatedSection(delayMs = 120L) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RivoSectionHeader(title = "Developer & Source")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Forked And Made By Hari :)",
                            supporting = "Project Lead & Maintainer · Forked & modified from RivoPhoneApp by Grinch_ · GNU GPLv3",
                            leadingIcon = Icons.Outlined.Person,
                            iconContainerColor = ColorBlue,
                            modifier = Modifier.settingsSearchHighlight("made_by_hari", highlightedKey) { highlightedKey = null },
                            onClick = {
                                val now = System.currentTimeMillis()
                                if (now - lastHariTapTime > 1500L) hariTapCount = 0
                                lastHariTapTime = now
                                hariTapCount++
                                if (hariTapCount >= 3) {
                                    hariTapCount = 0
                                    val newSecretState = !prefs.getBoolean(
                                        PreferenceManager.KEY_RATE_REVIEW_HIDDEN_SECRET,
                                        false
                                    )
                                    prefs.setBoolean(
                                        PreferenceManager.KEY_RATE_REVIEW_HIDDEN_SECRET,
                                        newSecretState
                                    )
                                }
                                openLink(context, TELEGRAM_DEV_URL)
                            }
                        )
                    }

                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Contributors",
                            supporting = "Developers & contributors behind Ever Dialer",
                            leadingIcon = Icons.Outlined.Groups,
                            iconContainerColor = ColorDeepPurp,
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("contributors_link", highlightedKey) { highlightedKey = null },
                            onClick = {
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.ContributorsScreenDestination)
                            }
                        )
                    }

                    DonateContainer(
                        modifier = Modifier.settingsSearchHighlight("donate", highlightedKey) { highlightedKey = null },
                        onDonateClick = { showDonateDialog = true },
                        onBuyMeACoffeeClick = { showBmacDialog = true },
                        onGitHubSponsorClick = { showGithubSponsorDialog = true },
                        onUpiClick = { openLink(context, DonateWebViewConfig.DEFAULT_DONATE_URL) }
                    )

                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Source Code",
                            supporting = "GitHub Repository · Free & Open Source",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = ColorGreen,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            modifier = Modifier.settingsSearchHighlight("source_code", highlightedKey) { highlightedKey = null },
                            onClick = { openLink(context, GITHUB_URL) }
                        )
                    }

                    if (AppFeatures.isPlayStore) {
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Privacy Policy",
                                supporting = "Read how Ever Dialer protects your privacy",
                                leadingIcon = Icons.Outlined.Security,
                                iconContainerColor = ColorTeal,
                                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                modifier = Modifier.settingsSearchHighlight("privacy_policy", highlightedKey) { highlightedKey = null },
                                onClick = {
                                    DonateWebViewConfig.targetUrl = PLAYSTORE_PRIVACY_POLICY_URL
                                    DonateWebViewConfig.targetTitle = "Privacy Policy"
                                    navigator.navigate(com.ramcosta.composedestinations.generated.destinations.DonateWebViewScreenDestination)
                                }
                            )
                        }
                    }
                }
            }

            // ── Community & Support Links Section ───────────────────────
            RivoAnimatedSection(delayMs = 190L) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RivoSectionHeader(title = "Community & Ecosystem")
                    RivoExpressiveCard {
                        RivoListItem(
                            headline = "Telegram App Support Group",
                            supporting = "Bug Reports | Feature Requests | Support",
                            leadingIcon = Icons.Outlined.Groups,
                            iconContainerColor = ColorDeepPurp,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            modifier = Modifier.settingsSearchHighlight("telegram_support", highlightedKey) { highlightedKey = null },
                            onClick = { openLink(context, TELEGRAM_SUPPORT_URL) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        RivoListItem(
                            headline = "Telegram Announcements Channel",
                            supporting = "Only Announcements & App Updates",
                            leadingIcon = Icons.Outlined.Notifications,
                            iconContainerColor = ColorBlue,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            modifier = Modifier.settingsSearchHighlight("telegram_announcements_channel", highlightedKey) { highlightedKey = null },
                            onClick = { openLink(context, TELEGRAM_ANNOUNCEMENTS_CHANNEL_URL) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        RivoListItem(
                            headline = "App Recommending Channel in Telegram",
                            supporting = "Discover | Explore | Cool Apps | Updates",
                            leadingIcon = Icons.Outlined.StarOutline,
                            iconContainerColor = ColorCyan,
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            modifier = Modifier.settingsSearchHighlight("telegram_channel", highlightedKey) { highlightedKey = null },
                            onClick = { openLink(context, TELEGRAM_CHANNEL_URL) }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        RivoListItem(
                            headline = "More Apps",
                            supporting = "Check out other apps from the developer",
                            leadingIcon = Icons.Default.Apps,
                            iconContainerColor = Color(0xFF3F51B5),
                            trailingIcon = Icons.Default.ChevronRight,
                            modifier = Modifier.settingsSearchHighlight("more_apps", highlightedKey) { highlightedKey = null },
                            onClick = { navigator.navigate(com.ramcosta.composedestinations.generated.destinations.MoreAppsWebViewScreenDestination) }
                        )
                    }
                }
            }

            // ── Apps That Are Being Used As Base ───────────────────────
            RivoAnimatedSection(delayMs = 240L) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RivoSectionHeader(title = "Apps that are being used as base")
                    RivoExpressiveCard {
                        // 1. RivoPhone / Revo Dialer
                        RivoListItem(
                            headline = "RivoPhone (Upstream Base)",
                            supporting = "Based on / Forked from RivoPhoneApp by Grinch_ (https://github.com/user-grinch/RivoPhoneApp)\nCopyright (C) 2025-2026 RivoPhone Project · GNU GPLv3 Section 7",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF673AB7),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/user-grinch/RivoPhoneApp") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 2. The Dialer
                        RivoListItem(
                            headline = "The Dialer",
                            supporting = "Speed dial & UI enhancements · By modiprincekr-07 (GPL-3.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF009688),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/modiprincekr-07/Ever-Dialer") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 3. P Dialer
                        RivoListItem(
                            headline = "P Dialer",
                            supporting = "Dialer base fork · By MoHamed-B-M (GPL-3.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF2196F3),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/MoHamed-B-M/Pdialer") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 4. ShizuCallRecorder
                        RivoListItem(
                            headline = "ShizuCallRecorder",
                            supporting = "Non-root call recording engine · By kitsumed (GPL-3.0 Section 7)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFFE91E63),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/kitsumed/ShizuCallRecorder") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 5. scrcpy-server
                        RivoListItem(
                            headline = "scrcpy-server",
                            supporting = "Audio & device bridge · By Genymobile & Romain Vimont (Apache-2.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF607D8B),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/Genymobile/scrcpy") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 6. Liquid Glass
                        RivoListItem(
                            headline = "Liquid Glass",
                            supporting = "Dynamic liquid glass blur effects · By Kyant0 (Apache-2.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF00BCD4),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/Kyant0/AndroidLiquidGlass") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 7. Quik SMS
                        RivoListItem(
                            headline = "Quik SMS",
                            supporting = "SMS & MMS messaging client · By quik-sms (GPL-3.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFFFF9800),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/quik-sms/quik") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 8. Network Switch
                        RivoListItem(
                            headline = "Network Switch",
                            supporting = "Network mode & SIM switching · By aunchagaonkar (GPL-3.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF4CAF50),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/aunchagaonkar/NetworkSwitch") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        if (com.coolappstore.everdialer.by.svhp.feature.AppFeatures.isGhostModeAvailable) {
                            // 9. Ghost Mode
                            RivoListItem(
                                headline = "Ghost Mode",
                                supporting = "Cellular call ghosting while keeping mobile data · By Foxlape (Apache-2.0)",
                                leadingIcon = Icons.Outlined.Code,
                                iconContainerColor = Color(0xFF5E35B1),
                                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = { openLink(context, "https://github.com/Foxlape/GhostMode") }
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                        // 9. Raise To Answer
                        RivoListItem(
                            headline = "Raise To Answer",
                            supporting = "Sensor-based call gestures · By Sylvia van Os / TheLastProject (MIT)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF009688),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/TheLastProject/RaiseToAnswer") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 10. Wallpaper Export
                        RivoListItem(
                            headline = "Wallpaper Export",
                            supporting = "Device wallpaper export helper · By cvzi (GPL-3.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF795548),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/cvzi/WallpaperExport") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 11. LineageOS Dialer
                        RivoListItem(
                            headline = "LineageOS Dialer",
                            supporting = "Dialer & Telecom utilities · By LineageOS (Apache-2.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF3F51B5),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/Lineageos/android_packages_apps_Dialer") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 12. LineageOS Messaging
                        RivoListItem(
                            headline = "LineageOS Messaging",
                            supporting = "Messaging utilities · By LineageOS (Apache-2.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF795548),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/LineageOS/android_packages_apps_Messaging") }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        // 13. AukDialer
                        RivoListItem(
                            headline = "AukDialer",
                            supporting = "Visual Voicemail (OMTP/IMAP) & Voicemail settings · By Victor-root (GPL-3.0)",
                            leadingIcon = Icons.Outlined.Code,
                            iconContainerColor = Color(0xFF00897B),
                            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = { openLink(context, "https://github.com/Victor-root/AukDialer") }
                        )
                    }
                }
            }

            // ── Subtle Footer ─────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Ever Dialer • Material You • Built with ♥"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }
        }

        if (showDonateDialog) {
            DonateOptionDialog(
                title = "Donate",
                description = "Choose how you'd like to open the donation page:",
                icon = Icons.Default.Favorite,
                iconTint = MaterialTheme.colorScheme.primary,
                onDismiss = { showDonateDialog = false },
                onOpenBrowser = {
                    showDonateDialog = false
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DonateWebViewConfig.DEFAULT_DONATE_URL)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                },
                onOpenInApp = {
                    showDonateDialog = false
                    DonateWebViewConfig.targetUrl = DonateWebViewConfig.DEFAULT_DONATE_URL
                    DonateWebViewConfig.targetTitle = "Donate"
                    navigator.navigate(com.ramcosta.composedestinations.generated.destinations.DonateWebViewScreenDestination)
                }
            )
        }

        if (showBmacDialog) {
            DonateOptionDialog(
                title = "Buy Me A Coffee",
                description = "Choose how you'd like to open Buy Me A Coffee:",
                icon = Icons.Filled.LocalCafe,
                iconTint = Color(0xFFFF9800),
                onDismiss = { showBmacDialog = false },
                onOpenBrowser = {
                    showBmacDialog = false
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DonateWebViewConfig.BUY_ME_A_COFFEE_URL)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                },
                onOpenInApp = {
                    showBmacDialog = false
                    DonateWebViewConfig.targetUrl = DonateWebViewConfig.BUY_ME_A_COFFEE_URL
                    DonateWebViewConfig.targetTitle = "Buy Me A Coffee"
                    navigator.navigate(com.ramcosta.composedestinations.generated.destinations.DonateWebViewScreenDestination)
                }
            )
        }

        if (showGithubSponsorDialog) {
            DonateOptionDialog(
                title = "GitHub Sponsors",
                description = "Choose how you'd like to open GitHub Sponsors:",
                icon = Icons.Default.Favorite,
                iconTint = Color(0xFFEA4AAA),
                onDismiss = { showGithubSponsorDialog = false },
                onOpenBrowser = {
                    showGithubSponsorDialog = false
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DonateWebViewConfig.GITHUB_SPONSORS_URL)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                },
                onOpenInApp = {
                    showGithubSponsorDialog = false
                    DonateWebViewConfig.targetUrl = DonateWebViewConfig.GITHUB_SPONSORS_URL
                    DonateWebViewConfig.targetTitle = "GitHub Sponsors"
                    navigator.navigate(com.ramcosta.composedestinations.generated.destinations.DonateWebViewScreenDestination)
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DonateContainer(
    modifier: Modifier = Modifier,
    onDonateClick: () -> Unit,
    onBuyMeACoffeeClick: () -> Unit,
    onGitHubSponsorClick: () -> Unit,
    onUpiClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "donateLandscapeMotion")
    val cloud1Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud1"
    )
    val cloud2Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(23000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud2"
    )
    val cloud3Progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(19500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud3"
    )
    val starTwinkle by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "starTwinkle"
    )
    val mistOffset by infiniteTransition.animateFloat(
        initialValue = -30f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mistOffset"
    )
    val petalProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petals"
    )

    val primaryCol = MaterialTheme.colorScheme.primary
    val secondaryCol = MaterialTheme.colorScheme.secondary
    val tertiaryCol = MaterialTheme.colorScheme.tertiary
    val surfaceCol = MaterialTheme.colorScheme.surfaceContainerHigh
    val isDark = isSystemInDarkTheme()

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        shadowElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .then(modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 190.dp)
        ) {
            // ── Background Clean 2D Flat-Vector Mount Fuji Landscape ──
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(32.dp))
            ) {
                val w = size.width
                val h = size.height

                // 1. Soft 2D Horizon Glow behind the mountain
                val sunCenter = Offset(w * 0.85f, h * 0.28f)
                val sunRadius = h * 0.145f
                drawCircle(
                    color = (if (isDark) Color(0xFFFF7A70) else Color(0xFFE85D56)).copy(alpha = if (isDark) 0.12f else 0.10f),
                    center = sunCenter,
                    radius = sunRadius * 1.65f
                )
                // Crisp 2D Sun Disc
                drawCircle(
                    color = (if (isDark) Color(0xFFFF7A70) else Color(0xFFE85D56)).copy(alpha = if (isDark) 0.42f else 0.36f),
                    center = sunCenter,
                    radius = sunRadius
                )

                // 2. Subtle 2D 4-Point Stars in upper-right sky
                fun drawSparkleStar(cx: Float, cy: Float, starSize: Float, alpha: Float) {
                    val sPath = Path().apply {
                        moveTo(cx, cy - starSize)
                        quadraticTo(cx, cy, cx + starSize, cy)
                        quadraticTo(cx, cy, cx, cy + starSize)
                        quadraticTo(cx, cy, cx - starSize, cy)
                        quadraticTo(cx, cy, cx, cy - starSize)
                        close()
                    }
                    drawPath(sPath, color = Color.White.copy(alpha = alpha.coerceIn(0f, 1f)))
                }

                drawSparkleStar(w * 0.64f, h * 0.14f, 5.5f, starTwinkle * 0.65f)
                drawSparkleStar(w * 0.74f, h * 0.10f, 7f, (1.25f - starTwinkle) * 0.75f)
                drawSparkleStar(w * 0.94f, h * 0.15f, 5f, starTwinkle * 0.55f)

                // 3. Flat 2D Minimalist Pill Clouds (continuously moving across the sky & slopes)
                fun drawFlatCloud(x: Float, y: Float, cloudW: Float, cloudH: Float, alpha: Float) {
                    val cColor = (if (isDark) Color(0xFFE2E8F0) else Color.White).copy(alpha = alpha)
                    drawRoundRect(
                        color = cColor,
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(cloudW, cloudH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cloudH / 2f, cloudH / 2f)
                    )
                    drawRoundRect(
                        color = cColor,
                        topLeft = Offset(x + cloudW * 0.22f, y - cloudH * 0.55f),
                        size = androidx.compose.ui.geometry.Size(cloudW * 0.52f, cloudH * 0.9f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(cloudH / 2f, cloudH / 2f)
                    )
                }

                val c1W = 82f
                val c1X = -c1W + ((cloud1Progress + 0.15f) % 1f) * (w + c1W * 2f)
                drawFlatCloud(c1X, h * 0.15f, c1W, 13f, if (isDark) 0.16f else 0.36f)

                val c2W = 64f
                val c2X = -c2W + ((cloud2Progress + 0.62f) % 1f) * (w + c2W * 2f)
                drawFlatCloud(c2X, h * 0.38f, c2W, 11f, if (isDark) 0.12f else 0.28f)

                val c3W = 72f
                val c3X = (w + c3W) - ((cloud3Progress + 0.35f) % 1f) * (w + c3W * 2f)
                drawFlatCloud(c3X, h * 0.55f, c3W, 11f, if (isDark) 0.11f else 0.25f)

                // 4. Distant 2D Rolling Foothill Silhouette
                val hillPath = Path().apply {
                    moveTo(w * 0.16f, h + 6f)
                    cubicTo(
                        w * 0.36f, h * 0.76f,
                        w * 0.56f, h * 0.72f,
                        w * 0.74f, h * 0.80f
                    )
                    cubicTo(
                        w * 0.88f, h * 0.86f,
                        w * 0.96f, h * 0.74f,
                        w * 1.08f, h * 0.78f
                    )
                    lineTo(w * 1.08f, h + 6f)
                    close()
                }
                drawPath(
                    hillPath,
                    color = tertiaryCol.copy(alpha = if (isDark) 0.18f else 0.13f)
                )

                // 5. Wide Iconic 2D Flat-Vector Mount Fuji (sweeping concave volcanic slopes & crater rim)
                val fujiLeftBase = w * 0.22f
                val fujiRightBase = w * 1.08f
                val fujiCraterLeft = w * 0.665f
                val fujiCraterRight = w * 0.765f
                val fujiPeakY = h * 0.29f
                val fujiBottomY = h + 8f

                val fujiBodyPath = Path().apply {
                    moveTo(fujiLeftBase, fujiBottomY)
                    cubicTo(
                        w * 0.43f, h * 0.84f,
                        w * 0.57f, h * 0.56f,
                        fujiCraterLeft, fujiPeakY
                    )
                    lineTo(fujiCraterRight, fujiPeakY)
                    cubicTo(
                        w * 0.85f, h * 0.56f,
                        w * 0.96f, h * 0.84f,
                        fujiRightBase, fujiBottomY
                    )
                    close()
                }
                drawPath(
                    fujiBodyPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primaryCol.copy(alpha = if (isDark) 0.38f else 0.24f),
                            secondaryCol.copy(alpha = if (isDark) 0.48f else 0.30f)
                        ),
                        startY = fujiPeakY,
                        endY = fujiBottomY
                    )
                )

                // Crisp 2D Cel-Shaded Right Shadow Wing (subtle depth without harsh vertical seam)
                val fujiCenterX = (fujiCraterLeft + fujiCraterRight) * 0.5f
                val fujiShadowPath = Path().apply {
                    moveTo(fujiCenterX + w * 0.01f, fujiPeakY)
                    lineTo(fujiCraterRight, fujiPeakY)
                    cubicTo(
                        w * 0.85f, h * 0.56f,
                        w * 0.96f, h * 0.84f,
                        fujiRightBase, fujiBottomY
                    )
                    lineTo(w * 0.79f, fujiBottomY)
                    cubicTo(
                        w * 0.77f, h * 0.76f,
                        w * 0.75f, h * 0.54f,
                        fujiCenterX + w * 0.01f, fujiPeakY
                    )
                    close()
                }
                drawPath(
                    fujiShadowPath,
                    color = (if (isDark) Color(0xFF101828) else primaryCol).copy(alpha = if (isDark) 0.26f else 0.13f)
                )

                // 6. Smooth 2D Scalloped Snow Cap (proportioned to wide Mount Fuji)
                val snowLeftX = w * 0.575f
                val snowRightX = w * 0.855f
                val snowDropY = fujiPeakY + h * 0.22f
                val snowCapPath = Path().apply {
                    moveTo(fujiCraterLeft, fujiPeakY)
                    lineTo(fujiCraterRight, fujiPeakY)
                    cubicTo(
                        w * 0.795f, fujiPeakY + h * 0.09f,
                        w * 0.825f, fujiPeakY + h * 0.16f,
                        snowRightX, snowDropY
                    )
                    quadraticTo(w * 0.805f, snowDropY + h * 0.045f, w * 0.77f, snowDropY - h * 0.015f)
                    quadraticTo(w * 0.715f, snowDropY + h * 0.05f, w * 0.66f, snowDropY - h * 0.015f)
                    quadraticTo(w * 0.615f, snowDropY + h * 0.04f, snowLeftX, snowDropY)
                    cubicTo(
                        w * 0.605f, fujiPeakY + h * 0.16f,
                        w * 0.635f, fujiPeakY + h * 0.09f,
                        fujiCraterLeft, fujiPeakY
                    )
                    close()
                }
                drawPath(
                    snowCapPath,
                    color = Color.White.copy(alpha = if (isDark) 0.80f else 0.92f)
                )

                // Subtle 2D shaded right edge on the snow cap
                val snowShadePath = Path().apply {
                    moveTo(fujiCenterX + w * 0.01f, fujiPeakY)
                    lineTo(fujiCraterRight, fujiPeakY)
                    cubicTo(
                        w * 0.795f, fujiPeakY + h * 0.09f,
                        w * 0.825f, fujiPeakY + h * 0.16f,
                        snowRightX, snowDropY
                    )
                    quadraticTo(w * 0.805f, snowDropY + h * 0.045f, w * 0.77f, snowDropY - h * 0.015f)
                    quadraticTo(w * 0.74f, snowDropY + h * 0.02f, fujiCenterX + w * 0.01f, fujiPeakY)
                    close()
                }
                drawPath(
                    snowShadePath,
                    color = (if (isDark) Color(0xFFB8CCE0) else Color(0xFFDCE8F5)).copy(alpha = 0.55f)
                )

                // 7. Clean 2D Foreground Rolling Hill & Mist Band
                val fgHillPath = Path().apply {
                    moveTo(w * 0.28f, h + 6f)
                    cubicTo(
                        w * 0.50f, h * 0.84f,
                        w * 0.74f, h * 0.86f,
                        w * 1.06f, h * 0.80f
                    )
                    lineTo(w * 1.06f, h + 6f)
                    close()
                }
                drawPath(
                    fgHillPath,
                    color = surfaceCol.copy(alpha = if (isDark) 0.65f else 0.55f)
                )

                // Soft 2D Mist Ribbon across lower Fuji
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            (if (isDark) Color.White else surfaceCol).copy(alpha = if (isDark) 0.14f else 0.45f),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(w * 0.52f + mistOffset * 0.6f, h * 0.78f),
                    size = androidx.compose.ui.geometry.Size(w * 0.48f, 12f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
                )

                // 8. Stylized 2D Sakura Petals drifting gently on the right side
                val petalColors = listOf(
                    Color(0xFFFF80AB),
                    Color(0xFFFFA6C9),
                    Color(0xFFFFB2DD)
                )
                for (i in 0..4) {
                    val pT = (petalProgress + i * 0.20f) % 1.0f
                    val pX = w * (0.94f - pT * 0.40f) + kotlin.math.sin(pT * 6.28f + i) * 14f
                    val pY = h * 0.10f + pT * (h * 0.78f)
                    val pAlpha = (kotlin.math.sin(pT * 3.14f) * (if (isDark) 0.65f else 0.75f)).coerceIn(0f, 1f)
                    val pLen = 7.5f + (i % 2) * 2.5f
                    val pWid = 4.2f
                    val petalPath = Path().apply {
                        moveTo(pX, pY - pLen * 0.5f)
                        quadraticTo(pX + pWid, pY, pX, pY + pLen * 0.5f)
                        quadraticTo(pX - pWid, pY, pX, pY - pLen * 0.5f)
                        close()
                    }
                    drawPath(
                        petalPath,
                        color = petalColors[i % petalColors.size].copy(alpha = pAlpha)
                    )
                }
            }

            // ── Foreground Modern Material You Content ──
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("SUPPORT DEVELOPMENT"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Donate"),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Support this open-source project and future updates. Every contribution matters!"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(0.68f)
                )

                Spacer(Modifier.height(4.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onDonateClick,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Contribute"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    BuyMeACoffeeButton(
                        onClick = onBuyMeACoffeeClick
                    )

                    GitHubSponsorButton(
                        onClick = onGitHubSponsorClick
                    )

                    UpiButton(
                        onClick = onUpiClick
                    )
                }
            }
        }
    }
}

/**
 * Premium animated "Buy Me A Coffee" button with:
 * - Dynamic Steaming Coffee Cup icon (smooth sinusoidal steam curls)
 * - Satin shimmer sweep gliding across the surface periodically
 * - Tactile spring-based press physics
 * - Warm golden-amber gradient harmonized with Material You
 */
@Composable
fun BuyMeACoffeeButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Smooth spring press scale micro-interaction
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bmacPressScale"
    )

    // Specular satin shimmer sweep animation
    val infiniteTransition = rememberInfiniteTransition(label = "bmacShimmer")
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bmacShimmerSweep"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.28f)
        ),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFFDD00),
                            Color(0xFFFFC000),
                            Color(0xFFFFA500)
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    // Satin sheen sweep reflection band
                    if (shimmerPhase in -0.3f..1.3f) {
                        val sweepWidth = size.width * 0.45f
                        val startX = size.width * shimmerPhase - sweepWidth / 2
                        val shimmerBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(startX + sweepWidth, size.height)
                        )
                        drawRect(brush = shimmerBrush)
                    }
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Steaming Coffee Cup Icon with animated steam wisps
                SteamingCoffeeCup(
                    modifier = Modifier.size(18.dp),
                    cupColor = Color(0xFF231600)
                )

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Buy Me A Coffee"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF231600),
                    letterSpacing = 0.2.sp
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color(0xFF231600),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Modern animated "GitHub Sponsor" button with:
 * - Dynamic favorite heart icon
 * - Satin shimmer sweep gliding across the surface periodically
 * - Tactile spring-based press physics
 * - Vibrant GitHub Sponsors signature pink/rose gradient
 */
@Composable
fun GitHubSponsorButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Smooth spring press scale micro-interaction
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "ghSponsorPressScale"
    )

    // Specular satin shimmer sweep animation
    val infiniteTransition = rememberInfiniteTransition(label = "ghSponsorShimmer")
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ghSponsorShimmerSweep"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.28f)
        ),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFEA4AAA),
                            Color(0xFFD63384),
                            Color(0xFFBE185D)
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    // Satin sheen sweep reflection band
                    if (shimmerPhase in -0.3f..1.3f) {
                        val sweepWidth = size.width * 0.45f
                        val startX = size.width * shimmerPhase - sweepWidth / 2
                        val shimmerBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(startX + sweepWidth, size.height)
                        )
                        drawRect(brush = shimmerBrush)
                    }
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("GitHub Sponsor"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.2.sp
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Animated "UPI" pill button redirecting to the UPI donation page.
 */
@Composable
fun UpiButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "upiPressScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "upiShimmer")
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "upiShimmerSweep"
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            color = Color.White.copy(alpha = 0.28f)
        ),
        interactionSource = interactionSource
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF00A86B),
                            Color(0xFF00897B),
                            Color(0xFF00695C)
                        )
                    )
                )
                .drawWithContent {
                    drawContent()
                    if (shimmerPhase in -0.3f..1.3f) {
                        val sweepWidth = size.width * 0.45f
                        val startX = size.width * shimmerPhase - sweepWidth / 2
                        val shimmerBrush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            start = Offset(startX, 0f),
                            end = Offset(startX + sweepWidth, size.height)
                        )
                        drawRect(brush = shimmerBrush)
                    }
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CurrencyRupee,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("UPI"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 0.3.sp
                )

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

/**
 * Custom vector Coffee Cup with delicately animated rising steam wisps.
 */
@Composable
fun SteamingCoffeeCup(
    modifier: Modifier = Modifier,
    cupColor: Color = Color(0xFF231600)
) {
    val steamTransition = rememberInfiniteTransition(label = "steamTransition")
    val steamTime by steamTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "steamTime"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Coffee Cup Body (occupies bottom portion: from y = h * 0.44 to h * 0.94)
        val cupTop = h * 0.44f
        val cupBottom = h * 0.94f
        val cupLeft = w * 0.10f
        val cupRight = w * 0.72f
        val cupWidth = cupRight - cupLeft

        val cupPath = Path().apply {
            moveTo(cupLeft, cupTop)
            lineTo(cupRight, cupTop)
            cubicTo(
                cupRight, cupBottom,
                cupRight - cupWidth * 0.15f, cupBottom,
                cupLeft + cupWidth * 0.5f, cupBottom
            )
            cubicTo(
                cupLeft + cupWidth * 0.15f, cupBottom,
                cupLeft, cupBottom,
                cupLeft, cupTop
            )
            close()
        }
        drawPath(cupPath, color = cupColor)

        // Cup Handle (on the right side)
        val handleCenterY = cupTop + (cupBottom - cupTop) * 0.42f
        val handleRadius = (cupBottom - cupTop) * 0.32f
        drawArc(
            color = cupColor,
            startAngle = -75f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cupRight - handleRadius * 0.4f, handleCenterY - handleRadius),
            size = androidx.compose.ui.geometry.Size(handleRadius * 1.35f, handleRadius * 2f),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Saucer Base Line
        drawLine(
            color = cupColor,
            start = Offset(cupLeft - w * 0.05f, cupBottom + 1.dp.toPx()),
            end = Offset(cupRight + w * 0.08f, cupBottom + 1.dp.toPx()),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Rising Animated Steam Wisps
        val wispOffsets = listOf(0.30f to 0.0f, 0.52f to 0.5f)
        for ((xRatio, phaseOffset) in wispOffsets) {
            val progress = (steamTime + phaseOffset) % 1.0f
            val currentY = cupTop - progress * (cupTop * 0.95f)
            val sway = kotlin.math.sin(progress * 6.28318f) * (w * 0.09f)
            val currentX = w * xRatio + sway
            val alpha = (kotlin.math.sin(progress * 3.14159f)).coerceIn(0f, 1f) * 0.85f

            val steamWispPath = Path().apply {
                val segmentLen = cupTop * 0.35f
                moveTo(currentX, currentY + segmentLen * 0.5f)
                cubicTo(
                    currentX - sway * 0.6f, currentY + segmentLen * 0.2f,
                    currentX + sway * 0.6f, currentY - segmentLen * 0.2f,
                    currentX, currentY - segmentLen * 0.5f
                )
            }
            drawPath(
                path = steamWispPath,
                color = cupColor.copy(alpha = alpha),
                style = Stroke(
                    width = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )
        }
    }
}

@Composable
private fun AboutStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
