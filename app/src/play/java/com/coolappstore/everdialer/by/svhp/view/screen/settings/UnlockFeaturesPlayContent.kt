package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.BlurOn
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.Lens
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Panorama
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.coolappstore.everdialer.by.svhp.billing.PlayProManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitch
import com.coolappstore.everdialer.by.svhp.view.components.ScrollHapticsEffect
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic
import com.coolappstore.everdialer.by.svhp.view.components.rivoHeadingColor
import com.coolappstore.everdialer.by.svhp.view.components.rivoScaledPillShape
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.ExpressiveShapeHolder
import com.coolappstore.everdialer.by.svhp.view.theme.expressive.PetalMaterialShapes
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.generated.destinations.AppIconsAndNamesScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AppSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.AutoBackupSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BackgroundsSettingsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.BiometricScreenDestination
import com.ramcosta.composedestinations.generated.destinations.ContactsHiderScreenDestination
import com.ramcosta.composedestinations.generated.destinations.CustomFontScreenDestination
import com.ramcosta.composedestinations.generated.destinations.DialpadCustomisationScreenDestination
import com.ramcosta.composedestinations.generated.destinations.InterfaceScreenDestination
import com.ramcosta.composedestinations.generated.destinations.LiquidGlassElementsScreenDestination
import com.ramcosta.composedestinations.generated.destinations.RingHapticScreenDestination
import com.ramcosta.composedestinations.generated.destinations.SimAndCallPlacementScreenDestination
import com.ramcosta.composedestinations.generated.destinations.TextAnimationScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

@Composable
fun UnlockFeaturesPlayScreen(
    navigator: DestinationsNavigator,
    onOpenWhatItUnlocks: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val prefs = koinInject<PreferenceManager>()
    val listState = rememberLazyListState()
    ScrollHapticsEffect(listState)

    val proState by PlayProManager.state.collectAsState()
    val settingsVer by prefs.settingsChanged.collectAsState()
    val showEasterEgg = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_SHOW_EASTER_EGG_ON_SETTINGS, true)
    }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Monthly (default), 1 = Forever
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val cardRadius = LocalCardCornerRadius.current
    val cardShape = remember(cardRadius) { RoundedCornerShape(cardRadius) }
    val pillShape = rivoScaledPillShape()

    LaunchedEffect(Unit) {
        PlayProManager.refreshState(context)
    }

    LaunchedEffect(proState.trialExpiryEpochMs) {
        if (proState.trialExpiryEpochMs > 0L) {
            while (true) {
                val current = System.currentTimeMillis()
                nowMs = current
                if (current >= proState.trialExpiryEpochMs) {
                    PlayProManager.refreshState(context)
                    break
                }
                delay(1000L)
            }
        } else {
            nowMs = System.currentTimeMillis()
        }
    }

    LaunchedEffect(proState.statusMessage) {
        val msg = proState.statusMessage
        if (!msg.isNullOrBlank()) {
            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t(msg), Toast.LENGTH_SHORT).show()
            PlayProManager.clearStatusMessage()
        }
    }

    val isTrialActive = proState.isTrialActive(nowMs)
    val trialRemaining = if (isTrialActive) {
        PlayProManager.formatRemainingTime(proState.trialExpiryEpochMs, nowMs)
    } else {
        null
    }
    val displayMinutes = proState.currentDisplayMinutes(nowMs)
    val trialHeadline = when (displayMinutes) {
        60 -> "Unlock All for 1 hr"
        30 -> "Unlock All for 30 min"
        else -> "Unlock All for 10 min"
    }
    val trialSupporting = when {
        isTrialActive && trialRemaining != null -> "Active · $trialRemaining remaining"
        proState.isPurchasedPro -> "All features are unlocked and ready on this account."
        displayMinutes == 60 -> "Off · Try every feature free for 1 hr"
        displayMinutes == 30 -> "Off · Try every feature free for 30 min"
        else -> "Off · Try every feature free for 10 min"
    }
    val isTrialSwitchEnabled = isTrialActive || proState.canStartTrial

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Unlock Features",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = 24.dp + navBarBottom
                )
            ) {
                if (proState.isPurchasedPro) {
                    item(key = "unlocked_active_banner") {
                        RivoAnimatedSection(delayMs = 0L) {
                            UnlockedActiveBannerCard(cardShape = cardShape)
                        }
                    }
                }

                // ── 1. What it unlocks? ────────────────────────────────────────
                item(key = "what_it_unlocks") {
                    RivoAnimatedSection(delayMs = 0L) {
                        ExpressiveActionRowCard(
                            headline = "What it unlocks?",
                            supporting = "View All The Unlockable Features",
                            icon = Icons.Outlined.AutoAwesome,
                            badgeShape = PetalMaterialShapes.Cookie7Sided,
                            lightBg = Color(0xFFECE6F5),
                            lightFg = Color(0xFF33224D),
                            lightBadgeBg = Color(0xFF7E57C2),
                            darkBg = Color(0xFF292336),
                            darkFg = Color(0xFFE7DDF7),
                            darkBadgeBg = Color(0xFF9575CD),
                            cardShape = cardShape,
                            onClick = onOpenWhatItUnlocks,
                            trailing = { fgColor ->
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = fgColor.copy(alpha = 0.72f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        )
                    }
                }

                // ── 2. Free trial toggle OR Easter Egg toggle when unlocked ────
                if (proState.isPurchasedPro) {
                    item(key = "easter_egg_toggle") {
                        RivoAnimatedSection(delayMs = 30L) {
                            ExpressiveActionRowCard(
                                headline = "Show Easter Egg on Settings Screens",
                                supporting = "Show banner behind top elements",
                                icon = Icons.Outlined.AutoAwesome,
                                badgeShape = PetalMaterialShapes.Sunny,
                                lightBg = Color(0xFFE3EDF5),
                                lightFg = Color(0xFF1B3347),
                                lightBadgeBg = Color(0xFF4A7BB8),
                                darkBg = Color(0xFF202C37),
                                darkFg = Color(0xFFD7E6F4),
                                darkBadgeBg = Color(0xFF6B9BD6),
                                cardShape = cardShape,
                                onClick = {
                                    prefs.setBoolean(PreferenceManager.KEY_SHOW_EASTER_EGG_ON_SETTINGS, !showEasterEgg)
                                },
                                trailing = { _ ->
                                    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
                                    RivoSwitch(
                                        checked = showEasterEgg,
                                        onCheckedChange = { enabled ->
                                            prefs.setBoolean(PreferenceManager.KEY_SHOW_EASTER_EGG_ON_SETTINGS, enabled)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = if (isDark) Color(0xFF162433) else Color.White,
                                            checkedTrackColor = if (isDark) Color(0xFF6B9BD6) else Color(0xFF4A7BB8),
                                            checkedBorderColor = Color.Transparent,
                                            uncheckedThumbColor = if (isDark) Color(0xFFB0B8C2) else Color(0xFF6B7280),
                                            uncheckedTrackColor = if (isDark) Color(0xFF2E3A47) else Color(0xFFDCE3EC),
                                            uncheckedBorderColor = Color.Transparent
                                        )
                                    )
                                }
                            )
                        }
                    }
                } else {
                    item(key = "free_trial_toggle") {
                        RivoAnimatedSection(delayMs = 30L) {
                            ExpressiveActionRowCard(
                                headline = trialHeadline,
                                supporting = trialSupporting,
                                icon = Icons.Outlined.Timer,
                                badgeShape = PetalMaterialShapes.Cookie10Sided,
                                lightBg = Color(0xFFE2EFEA),
                                lightFg = Color(0xFF163D35),
                                lightBadgeBg = Color(0xFF2E8B7A),
                                darkBg = Color(0xFF1D302B),
                                darkFg = Color(0xFFD2ECE5),
                                darkBadgeBg = Color(0xFF52A898),
                                cardShape = cardShape,
                                enabled = isTrialSwitchEnabled,
                                onClick = {
                                    PlayProManager.setTrialEnabled(context, !isTrialActive)
                                },
                                trailing = { _ ->
                                    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
                                    RivoSwitch(
                                        checked = isTrialActive,
                                        enabled = isTrialSwitchEnabled,
                                        onCheckedChange = { enabled ->
                                            PlayProManager.setTrialEnabled(context, enabled)
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = if (isDark) Color(0xFF102420) else Color.White,
                                            checkedTrackColor = if (isDark) Color(0xFF52A898) else Color(0xFF2E8B7A),
                                            checkedBorderColor = Color.Transparent,
                                            uncheckedThumbColor = if (isDark) Color(0xFFB0B8B6) else Color(0xFF6B7280),
                                            uncheckedTrackColor = if (isDark) Color(0xFF2A3B36) else Color(0xFFD8E5E0),
                                            uncheckedBorderColor = Color.Transparent
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                // ── 3. Pill tabs (Monthly default, Forever) ────────────────────
                item(key = "plan_pills") {
                    RivoAnimatedSection(delayMs = 60L) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(pillShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val tabs = listOf(
                                "Monthly" to Icons.Outlined.CalendarMonth,
                                "Forever" to Icons.Outlined.AllInclusive
                            )
                            tabs.forEachIndexed { index, (label, icon) ->
                                val isSelected = selectedTab == index
                                val bgAnim by animateColorAsState(
                                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "unlockPillBg_$index"
                                )
                                val fgAnim by animateColorAsState(
                                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "unlockPillFg_$index"
                                )
                                Surface(
                                    shape = pillShape,
                                    color = bgAnim,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(pillShape)
                                        .clickable {
                                            if (selectedTab != index) {
                                                performAppHaptic(
                                                    context,
                                                    prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                                    prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                                )
                                                selectedTab = index
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            icon,
                                            contentDescription = null,
                                            tint = fgAnim,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = tr(label),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = fgAnim,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── 4. Expressive money containers (amount alone) ──────────────
                if (selectedTab == 0) {
                    itemsIndexed(
                        items = PlayProManager.MONTHLY_TIERS,
                        key = { _, tier -> tier.basePlanId }
                    ) { index, tier ->
                        val displayPrice = proState.monthlyPrices[tier.basePlanId]
                            ?: remember(tier.inrAmount, configuration) {
                                PlayProManager.formatFallbackPrice(tier.inrAmount, context)
                            }
                        RivoAnimatedSection(delayMs = (80L + index * 20L).coerceAtMost(220L)) {
                            ExpressivePriceCard(
                                index = index,
                                amountLabel = displayPrice,
                                cardShape = cardShape,
                                onClick = {
                                    val activity = context as? Activity
                                    if (activity != null) {
                                        PlayProManager.launchMonthlyPurchase(activity, tier.basePlanId)
                                    }
                                }
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = PlayProManager.FOREVER_TIERS,
                        key = { _, tier -> tier.productId }
                    ) { index, tier ->
                        val displayPrice = proState.foreverPrices[tier.productId]
                            ?: remember(tier.inrAmount, configuration) {
                                PlayProManager.formatFallbackPrice(tier.inrAmount, context)
                            }
                        RivoAnimatedSection(delayMs = (80L + index * 20L).coerceAtMost(220L)) {
                            ExpressivePriceCard(
                                index = index,
                                amountLabel = displayPrice,
                                cardShape = cardShape,
                                onClick = {
                                    val activity = context as? Activity
                                    if (activity != null) {
                                        PlayProManager.launchForeverPurchase(activity, tier.productId)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnlockedActiveBannerCard(
    cardShape: RoundedCornerShape
) {
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColor = if (isDark) Color(0xFF1B332A) else Color(0xFFE4F2EA)
    val fgColor = if (isDark) Color(0xFFD5EDE1) else Color(0xFF173D2D)
    val badgeBg = if (isDark) Color(0xFF5FB08F) else Color(0xFF3E8E6E)
    val badgeIconTint = if (isDark) Color(0xFF0E241C) else Color.White

    val infiniteTransition = rememberInfiniteTransition(label = "unlockedBannerLive")
    val liveScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "unlockedBannerScale"
    )
    val liveRotation by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "unlockedBannerRot"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor)
    ) {
        Icon(
            imageVector = Icons.Outlined.Verified,
            contentDescription = null,
            tint = fgColor.copy(alpha = 0.10f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 16.dp, y = 10.dp)
                .size(132.dp)
                .graphicsLayer {
                    rotationZ = liveRotation
                    scaleX = liveScale
                    scaleY = liveScale
                }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(PetalMaterialShapes.Cookie9Sided.toShape())
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = badgeIconTint,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tr("All Features Unlocked"),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = fgColor
                )

                Text(
                    text = tr("All features are unlocked and ready on this account."),
                    style = MaterialTheme.typography.bodySmall,
                    color = fgColor.copy(alpha = 0.84f)
                )
            }
        }
    }
}

@Composable
private fun ExpressiveActionRowCard(
    headline: String,
    supporting: String,
    icon: ImageVector,
    badgeShape: ExpressiveShapeHolder,
    lightBg: Color,
    lightFg: Color,
    lightBadgeBg: Color,
    darkBg: Color,
    darkFg: Color,
    darkBadgeBg: Color,
    cardShape: RoundedCornerShape,
    enabled: Boolean = true,
    onClick: () -> Unit,
    trailing: @Composable (Color) -> Unit
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColor = if (isDark) darkBg else lightBg
    val fgColor = if (isDark) darkFg else lightFg
    val badgeBg = if (isDark) darkBadgeBg else lightBadgeBg
    val badgeIconTint = if (isDark) Color(0xFF14181F) else Color.White

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor)
            .then(if (!enabled) Modifier.alpha(0.45f) else Modifier)
            .clickable(enabled = enabled) {
                if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                    performAppHaptic(
                        context,
                        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                    )
                }
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(badgeShape.toShape())
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeIconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = tr(headline),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = fgColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tr(supporting),
                    style = MaterialTheme.typography.bodySmall,
                    color = fgColor.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            trailing(fgColor)
        }
    }
}

private data class ExpressiveCardTheme(
    val lightBg: Color,
    val lightFg: Color,
    val lightPillBg: Color,
    val darkBg: Color,
    val darkFg: Color,
    val darkPillBg: Color,
    val icon: ImageVector,
    val badgeShape: ExpressiveShapeHolder
)

private val EXPRESSIVE_CARD_STYLES by lazy {
    listOf(
        // 0: Soft Apricot / Warm Sand
        ExpressiveCardTheme(
            lightBg = Color(0xFFF3E2CE),
            lightFg = Color(0xFF573818),
            lightPillBg = Color(0xFFE3CCB0),
            darkBg = Color(0xFF3B2C1E),
            darkFg = Color(0xFFF2DFC9),
            darkPillBg = Color(0xFF4F3C2B),
            icon = Icons.Outlined.WorkspacePremium,
            badgeShape = PetalMaterialShapes.Cookie9Sided
        ),
        // 1: Dusty Rose / Blush
        ExpressiveCardTheme(
            lightBg = Color(0xFFF2DCE2),
            lightFg = Color(0xFF572434),
            lightPillBg = Color(0xFFE2C3CC),
            darkBg = Color(0xFF3B242B),
            darkFg = Color(0xFFF2D9E0),
            darkPillBg = Color(0xFF4F333C),
            icon = Icons.Outlined.Payments,
            badgeShape = PetalMaterialShapes.Sunny
        ),
        // 2: Soft Sage / Mint
        ExpressiveCardTheme(
            lightBg = Color(0xFFE3F1E8),
            lightFg = Color(0xFF1F452E),
            lightPillBg = Color(0xFFCAE2D3),
            darkBg = Color(0xFF1F3629),
            darkFg = Color(0xFFD4EBDD),
            darkPillBg = Color(0xFF2D4A3A),
            icon = Icons.Outlined.AutoAwesome,
            badgeShape = PetalMaterialShapes.Cookie7Sided
        ),
        // 3: Powder Sky / Slate Blue
        ExpressiveCardTheme(
            lightBg = Color(0xFFE2EDF7),
            lightFg = Color(0xFF1E3B54),
            lightPillBg = Color(0xFFC8DCEE),
            darkBg = Color(0xFF1F3040),
            darkFg = Color(0xFFD4E4F2),
            darkPillBg = Color(0xFF2C4257),
            icon = Icons.Outlined.Diamond,
            badgeShape = PetalMaterialShapes.Cookie6Sided
        ),
        // 4: Muted Lavender / Iris
        ExpressiveCardTheme(
            lightBg = Color(0xFFEAE4F5),
            lightFg = Color(0xFF39295C),
            lightPillBg = Color(0xFFD6CBEB),
            darkBg = Color(0xFF2E2640),
            darkFg = Color(0xFFE4DCF2),
            darkPillBg = Color(0xFF403657),
            icon = Icons.Outlined.Verified,
            badgeShape = PetalMaterialShapes.Cookie10Sided
        ),
        // 5: Soft Seafoam / Teal
        ExpressiveCardTheme(
            lightBg = Color(0xFFE0F1F0),
            lightFg = Color(0xFF194241),
            lightPillBg = Color(0xFFC6E2E0),
            darkBg = Color(0xFF1D3535),
            darkFg = Color(0xFFD2EAE9),
            darkPillBg = Color(0xFF2A4A4A),
            icon = Icons.Outlined.StarOutline,
            badgeShape = PetalMaterialShapes.VerySunny
        ),
        // 6: Buttercream / Soft Amber
        ExpressiveCardTheme(
            lightBg = Color(0xFFF3ECC9),
            lightFg = Color(0xFF4A3D14),
            lightPillBg = Color(0xFFE3D8AA),
            darkBg = Color(0xFF38321B),
            darkFg = Color(0xFFF0E7C5),
            darkPillBg = Color(0xFF4C4427),
            icon = Icons.Outlined.AutoAwesome,
            badgeShape = PetalMaterialShapes.Cookie12Sided
        ),
        // 7: Soft Coral / Terracotta Tint
        ExpressiveCardTheme(
            lightBg = Color(0xFFF2DDD6),
            lightFg = Color(0xFF572B1E),
            lightPillBg = Color(0xFFE3C6BC),
            darkBg = Color(0xFF3B2721),
            darkFg = Color(0xFFF2DCD4),
            darkPillBg = Color(0xFF4F362E),
            icon = Icons.Outlined.Diamond,
            badgeShape = PetalMaterialShapes.Flower
        )
    )
}

@Composable
private fun ExpressivePriceCard(
    index: Int,
    amountLabel: String,
    cardShape: RoundedCornerShape,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val pillShape = rivoScaledPillShape()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val style = EXPRESSIVE_CARD_STYLES[index % EXPRESSIVE_CARD_STYLES.size]

    val containerBg = if (isDark) style.darkBg else style.lightBg
    val fgColor = if (isDark) style.darkFg else style.lightFg
    val pillBg = if (isDark) style.darkPillBg else style.lightPillBg

    val infiniteTransition = rememberInfiniteTransition(label = "bgIconLive_$index")
    val liveRotation by infiniteTransition.animateFloat(
        initialValue = -19f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800 + (index % 3) * 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgIconRot_$index"
    )
    val liveScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000 + (index % 4) * 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgIconScale_$index"
    )
    val liveFloatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400 + (index % 3) * 450, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bgIconFloat_$index"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(containerBg)
            .clickable {
                if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                    performAppHaptic(
                        context,
                        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                    )
                }
                onClick()
            }
    ) {
        // Large live animated watermark icon on the right
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = fgColor.copy(alpha = 0.14f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 14.dp, y = 12.dp)
                .size(144.dp)
                .graphicsLayer {
                    rotationZ = liveRotation
                    scaleX = liveScale
                    scaleY = liveScale
                    translationY = liveFloatY * density
                }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.75f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = amountLabel,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = pillShape,
                    color = pillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr("Unlock"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = fgColor,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = fgColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class UnlockableFeatureItem(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconColor: Color,
    val navigate: (DestinationsNavigator) -> Unit
)

@Composable
fun WhatItUnlocksPlayScreen(navigator: DestinationsNavigator) {
    val listState = rememberLazyListState()
    ScrollHapticsEffect(listState)
    val cardShape = RoundedCornerShape(LocalCardCornerRadius.current)

    val unlockableItems = remember {
        listOf(
            UnlockableFeatureItem(
                key = "liquid_blur",
                title = "Liquid & Blur Effects",
                subtitle = "Material Liquid You Glass & Material Blur Effects",
                icon = Icons.Outlined.Lens,
                iconColor = Color(0xFF00BCD4)
            ) { it.navigate(LiquidGlassElementsScreenDestination()) },
            UnlockableFeatureItem(
                key = "saturated_colors",
                title = "Saturated Colors",
                subtitle = "Rich saturated colors behind containers and backgrounds",
                icon = Icons.Outlined.InvertColors,
                iconColor = Color(0xFFFF9800)
            ) { it.navigate(InterfaceScreenDestination(highlightKey = "saturated_colors")) },
            UnlockableFeatureItem(
                key = "external_ttf_fonts",
                title = "External .ttf Fonts",
                subtitle = "Pick and apply custom TrueType (.ttf) fonts",
                icon = Icons.Outlined.FontDownload,
                iconColor = Color(0xFF3F51B5)
            ) { it.navigate(CustomFontScreenDestination()) },
            UnlockableFeatureItem(
                key = "text_animations",
                title = "Text Animations",
                subtitle = "Character typing, particle & cursor animations",
                icon = Icons.Outlined.TextFields,
                iconColor = Color(0xFFE91E63)
            ) { it.navigate(TextAnimationScreenDestination(highlightKey = "text_anim_enabled")) },
            UnlockableFeatureItem(
                key = "bottom_settings_header",
                title = "Bottom Settings Header & Back Button",
                subtitle = "Move back button and settings heading to bottom",
                icon = Icons.Outlined.VerticalAlignBottom,
                iconColor = Color(0xFF009688)
            ) { it.navigate(InterfaceScreenDestination(highlightKey = "settings_header_at_bottom")) },
            UnlockableFeatureItem(
                key = "custom_app_names",
                title = "Custom App Names",
                subtitle = "Custom launcher names for Dialer, Contacts & SMS",
                icon = Icons.Outlined.Badge,
                iconColor = Color(0xFF009688)
            ) { it.navigate(AppIconsAndNamesScreenDestination()) },
            UnlockableFeatureItem(
                key = "motion_blur",
                title = "Motion Blur in Animation",
                subtitle = "Dynamic motion blur during zoom page transitions",
                icon = Icons.Outlined.BlurOn,
                iconColor = Color(0xFF9C27B0)
            ) { it.navigate(InterfaceScreenDestination(highlightKey = "motion_blur_animation")) },
            UnlockableFeatureItem(
                key = "dialpad_custom_button_style",
                title = "Custom Dialpad Button Style",
                subtitle = "Custom button shapes, rotation & letter sizing",
                icon = Icons.Outlined.Category,
                iconColor = Color(0xFF4CAF50)
            ) { it.navigate(DialpadCustomisationScreenDestination()) },
            UnlockableFeatureItem(
                key = "custom_contact_header",
                title = "Custom Contact Header",
                subtitle = "Custom photo, video or wallpaper header behind PFP",
                icon = Icons.Outlined.Panorama,
                iconColor = Color(0xFF009688)
            ) { it.navigate(BackgroundsSettingsScreenDestination(highlightKey = "bg_contact_header")) },
            UnlockableFeatureItem(
                key = "auto_ring_haptic",
                title = "Auto Ring Haptic",
                subtitle = "Beat-synced vibration matching your ringtone",
                icon = Icons.Outlined.GraphicEq,
                iconColor = Color(0xFF9C27B0)
            ) { it.navigate(RingHapticScreenDestination()) },
            UnlockableFeatureItem(
                key = "pattern_password_lock",
                title = "Pattern & Password Lock",
                subtitle = "Pattern and password authentication methods",
                icon = Icons.Outlined.Lock,
                iconColor = Color(0xFFFF9800)
            ) { it.navigate(BiometricScreenDestination(highlightKey = "auth_method_pattern")) },
            UnlockableFeatureItem(
                key = "auto_speaker",
                title = "Auto Speaker",
                subtitle = "Automatically switch between loudspeaker and earpiece",
                icon = Icons.Outlined.VolumeUp,
                iconColor = Color(0xFFE91E63)
            ) { it.navigate(AppSettingsScreenDestination(highlightKey = "auto_speaker")) },
            UnlockableFeatureItem(
                key = "confirm_placing_call",
                title = "Confirm Placing a Call",
                subtitle = "Ask for confirmation before placing outgoing calls",
                icon = Icons.Outlined.Call,
                iconColor = Color(0xFF3F51B5)
            ) { it.navigate(SimAndCallPlacementScreenDestination(highlightKey = "confirm_placing_call")) },
            UnlockableFeatureItem(
                key = "contacts_hider",
                title = "Contacts Hider",
                subtitle = "Secret dialpad code and hidden contacts privacy tools",
                icon = Icons.Outlined.PersonOff,
                iconColor = Color(0xFF607D8B)
            ) { it.navigate(ContactsHiderScreenDestination()) },
            UnlockableFeatureItem(
                key = "auto_backup",
                title = "Auto Backup",
                subtitle = "Scheduled automatic local or folder backups",
                icon = Icons.Outlined.CloudSync,
                iconColor = Color(0xFF673AB7)
            ) { it.navigate(AutoBackupSettingsScreenDestination()) }
        )
    }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        val isDarkTheme = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
        val surfaceBaseArgb = if (isDarkTheme) {
            MaterialTheme.colorScheme.surfaceContainerLow.toArgb()
        } else {
            MaterialTheme.colorScheme.surface.toArgb()
        }
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "What it unlocks?",
                    onBackClick = { closeWithAnimation() }
                )
            }
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = 24.dp + navBarBottom
                )
            ) {
                item(key = "header") {
                    RivoAnimatedSection(delayMs = 0L) {
                        Column(modifier = Modifier.padding(start = 12.dp, bottom = 2.dp)) {
                            Text(
                                text = tr("Unlockable Features"),
                                style = MaterialTheme.typography.labelLarge,
                                color = rivoHeadingColor()
                            )
                            Text(
                                text = tr("Tap any feature to open its setting"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = unlockableItems,
                    key = { _, item -> item.key }
                ) { index, item ->
                    val solidTint = Color(
                        ColorUtils.blendARGB(
                            surfaceBaseArgb,
                            item.iconColor.toArgb(),
                            if (isDarkTheme) 0.11f else 0.06f
                        )
                    )
                    RivoAnimatedSection(delayMs = (20L + index * 15L).coerceAtMost(240L)) {
                        RivoExpressiveCard(
                            shape = cardShape,
                            containerColor = solidTint
                        ) {
                            RivoListItem(
                                headline = item.title,
                                supporting = item.subtitle,
                                leadingIcon = item.icon,
                                iconContainerColor = item.iconColor,
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = { item.navigate(navigator) }
                            )
                        }
                    }
                }
            }
        }
    }
}
