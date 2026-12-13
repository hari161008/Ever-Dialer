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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.RivoSwitchListItem
import com.coolappstore.everdialer.by.svhp.view.components.ScrollHapticsEffect
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.performAppHaptic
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
    val isDarkTheme = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5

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
                            UnlockedActiveBannerCard(
                                cardShape = cardShape,
                                pillShape = pillShape
                            )
                        }
                    }
                }

                // ── 1. What it unlocks? ────────────────────────────────────────
                item(key = "what_it_unlocks") {
                    RivoAnimatedSection(delayMs = 0L) {
                        ColorfulGradientCard(
                            shape = cardShape,
                            lightColors = listOf(Color(0xFFF3E2FF), Color(0xFFE3E9FF)),
                            darkColors = listOf(Color(0xFF332149), Color(0xFF212B4A)),
                            borderColor = Color(0xFF9C27B0).copy(alpha = if (isDarkTheme) 0.34f else 0.22f)
                        ) {
                            RivoListItem(
                                headline = "What it unlocks?",
                                supporting = "View All The Unlockable Features",
                                leadingIcon = Icons.Outlined.AutoAwesome,
                                iconContainerColor = Color(0xFF9C27B0),
                                trailingIcon = Icons.Default.ChevronRight,
                                onClick = onOpenWhatItUnlocks
                            )
                        }
                    }
                }

                // ── 2. Unlock All for 1 hr / 30 min / 10 min ───────────────────
                item(key = "free_trial_toggle") {
                    RivoAnimatedSection(delayMs = 30L) {
                        ColorfulGradientCard(
                            shape = cardShape,
                            lightColors = if (isTrialActive) {
                                listOf(Color(0xFFC5F6E5), Color(0xFFC9ECFF))
                            } else {
                                listOf(Color(0xFFD9F7EE), Color(0xFFE0F2FF))
                            },
                            darkColors = if (isTrialActive) {
                                listOf(Color(0xFF103F34), Color(0xFF123247))
                            } else {
                                listOf(Color(0xFF14352F), Color(0xFF172C3D))
                            },
                            borderColor = Color(0xFF009688).copy(alpha = if (isDarkTheme) 0.36f else 0.24f)
                        ) {
                            RivoSwitchListItem(
                                headline = trialHeadline,
                                supporting = trialSupporting,
                                leadingIcon = Icons.Outlined.Timer,
                                iconContainerColor = Color(0xFF009688),
                                checked = isTrialActive,
                                enabled = isTrialSwitchEnabled,
                                onCheckedChange = { enabled ->
                                    PlayProManager.setTrialEnabled(context, enabled)
                                }
                            )
                        }
                    }
                }

                // ── 3. Pill tabs (Monthly default, Forever) ────────────────────
                item(key = "plan_pills") {
                    RivoAnimatedSection(delayMs = 60L) {
                        val pillContainerBrush = Brush.linearGradient(
                            if (isDarkTheme) {
                                listOf(Color(0xFF28203D), Color(0xFF1B2E3C))
                            } else {
                                listOf(Color(0xFFEDE4FF), Color(0xFFDFF1FF))
                            }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(pillShape)
                                .background(pillContainerBrush)
                                .border(
                                    width = 1.dp,
                                    color = if (isDarkTheme) Color(0xFF6B5BA6).copy(alpha = 0.35f)
                                    else Color(0xFF7C4DFF).copy(alpha = 0.18f),
                                    shape = pillShape
                                )
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val tabs = listOf(
                                "Monthly" to Icons.Outlined.CalendarMonth,
                                "Forever" to Icons.Outlined.AllInclusive
                            )
                            tabs.forEachIndexed { index, (label, icon) ->
                                val isSelected = selectedTab == index
                                val activeTabColor = if (index == 0) {
                                    if (isDarkTheme) Color(0xFF7356F0) else Color(0xFF6242E8)
                                } else {
                                    if (isDarkTheme) Color(0xFF009E8E) else Color(0xFF00897B)
                                }
                                val inactiveFgColor = if (isDarkTheme) Color(0xFFD5CEE8) else Color(0xFF423A59)
                                val bgAnim by animateColorAsState(
                                    targetValue = if (isSelected) activeTabColor else Color.Transparent,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "unlockPillBg_$index"
                                )
                                val fgAnim by animateColorAsState(
                                    targetValue = if (isSelected) Color.White else inactiveFgColor,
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
private fun ColorfulGradientCard(
    shape: RoundedCornerShape,
    lightColors: List<Color>,
    darkColors: List<Color>,
    borderColor: Color,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val colors = if (isDark) darkColors else lightColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .border(width = 1.dp, color = borderColor, shape = shape)
            .padding(contentPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun UnlockedActiveBannerCard(
    cardShape: RoundedCornerShape,
    pillShape: RoundedCornerShape
) {
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColors = if (isDark) {
        listOf(Color(0xFF0E3D2F), Color(0xFF10344A), Color(0xFF272252))
    } else {
        listOf(Color(0xFFC2F5DC), Color(0xFFB7ECF4), Color(0xFFDAD5FF))
    }
    val fgColor = if (isDark) Color(0xFFD7FDE9) else Color(0xFF083525)
    val badgeBg = if (isDark) Color(0xFF34D399) else Color(0xFF059669)
    val badgeIconTint = if (isDark) Color(0xFF052E20) else Color.White
    val statusPillBg = if (isDark) Color(0xFF1D5C47) else Color(0xFFFFFFFF).copy(alpha = 0.72f)
    val statusPillFg = if (isDark) Color(0xFFA7F3D0) else Color(0xFF065F46)
    val borderColor = if (isDark) {
        Color(0xFF4ADE80).copy(alpha = 0.30f)
    } else {
        Color(0xFF059669).copy(alpha = 0.24f)
    }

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
            .background(Brush.linearGradient(bgColors))
            .border(width = 1.dp, color = borderColor, shape = cardShape)
    ) {
        Icon(
            imageVector = Icons.Outlined.Verified,
            contentDescription = null,
            tint = fgColor.copy(alpha = 0.11f),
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

        Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = null,
            tint = fgColor.copy(alpha = 0.22f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 14.dp, end = 16.dp)
                .size(22.dp)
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
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = pillShape,
                    color = statusPillBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = statusPillFg,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = tr("Unlocked"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusPillFg
                        )
                    }
                }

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
                    color = fgColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

private data class ExpressiveCardTheme(
    val lightBgStart: Color,
    val lightBgEnd: Color,
    val lightFg: Color,
    val lightPillBg: Color,
    val darkBgStart: Color,
    val darkBgEnd: Color,
    val darkFg: Color,
    val darkPillBg: Color,
    val icon: ImageVector,
    val badgeShape: ExpressiveShapeHolder
)

private val EXPRESSIVE_CARD_STYLES by lazy {
    listOf(
        // 0: Tangerine / Warm Amber
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFFFD8A8),
            lightBgEnd = Color(0xFFFFC285),
            lightFg = Color(0xFF5A2800),
            lightPillBg = Color(0xFFF7AF6A),
            darkBgStart = Color(0xFF4A280D),
            darkBgEnd = Color(0xFF381E0B),
            darkFg = Color(0xFFFFE0BA),
            darkPillBg = Color(0xFF6B3C15),
            icon = Icons.Outlined.WorkspacePremium,
            badgeShape = PetalMaterialShapes.Cookie9Sided
        ),
        // 1: Rose / Berry Pink
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFFFD1DC),
            lightBgEnd = Color(0xFFFFB6C9),
            lightFg = Color(0xFF5E112B),
            lightPillBg = Color(0xFFF79BB4),
            darkBgStart = Color(0xFF4A1728),
            darkBgEnd = Color(0xFF361220),
            darkFg = Color(0xFFFFD6E2),
            darkPillBg = Color(0xFF6D243C),
            icon = Icons.Outlined.Payments,
            badgeShape = PetalMaterialShapes.Sunny
        ),
        // 2: Mint / Emerald Green
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFC6F5D8),
            lightBgEnd = Color(0xFFA6EBC1),
            lightFg = Color(0xFF0B4223),
            lightPillBg = Color(0xFF8CDCA9),
            darkBgStart = Color(0xFF123D26),
            darkBgEnd = Color(0xFF0D2E1D),
            darkFg = Color(0xFFC7F7DA),
            darkPillBg = Color(0xFF1C5C39),
            icon = Icons.Outlined.AutoAwesome,
            badgeShape = PetalMaterialShapes.Cookie7Sided
        ),
        // 3: Sky / Azure Blue
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFC8E7FF),
            lightBgEnd = Color(0xFFA8D8FF),
            lightFg = Color(0xFF0C3559),
            lightPillBg = Color(0xFF8CC6F7),
            darkBgStart = Color(0xFF13314D),
            darkBgEnd = Color(0xFF0E243B),
            darkFg = Color(0xFFCBE8FF),
            darkPillBg = Color(0xFF1D4B75),
            icon = Icons.Outlined.Diamond,
            badgeShape = PetalMaterialShapes.Cookie6Sided
        ),
        // 4: Lavender / Electric Violet
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFE2D4FF),
            lightBgEnd = Color(0xFFCEBAFF),
            lightFg = Color(0xFF311666),
            lightPillBg = Color(0xFFBA9FF7),
            darkBgStart = Color(0xFF2D1C4F),
            darkBgEnd = Color(0xFF22153D),
            darkFg = Color(0xFFE5D9FF),
            darkPillBg = Color(0xFF432A75),
            icon = Icons.Outlined.Verified,
            badgeShape = PetalMaterialShapes.Cookie10Sided
        ),
        // 5: Teal / Aqua Cyan
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFBDF2F0),
            lightBgEnd = Color(0xFF9CE7E5),
            lightFg = Color(0xFF083D3C),
            lightPillBg = Color(0xFF7FD6D4),
            darkBgStart = Color(0xFF103B3B),
            darkBgEnd = Color(0xFF0B2C2C),
            darkFg = Color(0xFFC2F5F3),
            darkPillBg = Color(0xFF195959),
            icon = Icons.Outlined.StarOutline,
            badgeShape = PetalMaterialShapes.VerySunny
        ),
        // 6: Sunny Gold / Citrus
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFFFF0A6),
            lightBgEnd = Color(0xFFFFE27A),
            lightFg = Color(0xFF4D3900),
            lightPillBg = Color(0xFFF5CE56),
            darkBgStart = Color(0xFF42350B),
            darkBgEnd = Color(0xFF312708),
            darkFg = Color(0xFFFFF1B5),
            darkPillBg = Color(0xFF634F12),
            icon = Icons.Outlined.AutoAwesome,
            badgeShape = PetalMaterialShapes.Cookie12Sided
        ),
        // 7: Coral / Sunset Peach
        ExpressiveCardTheme(
            lightBgStart = Color(0xFFFFD4C4),
            lightBgEnd = Color(0xFFFFBCA6),
            lightFg = Color(0xFF5C1C0A),
            lightPillBg = Color(0xFFF7A188),
            darkBgStart = Color(0xFF4A1F14),
            darkBgEnd = Color(0xFF36170F),
            darkFg = Color(0xFFFFD8CA),
            darkPillBg = Color(0xFF6E2F1F),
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

    val bgBrush = Brush.linearGradient(
        if (isDark) listOf(style.darkBgStart, style.darkBgEnd)
        else listOf(style.lightBgStart, style.lightBgEnd)
    )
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
            .background(bgBrush)
            .border(
                width = 1.dp,
                color = fgColor.copy(alpha = if (isDark) 0.16f else 0.12f),
                shape = cardShape
            )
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
        // Soft expressive shape backdrop behind watermark
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset(x = 18.dp, y = 10.dp)
                .size(126.dp)
                .graphicsLayer {
                    rotationZ = -liveRotation * 0.5f
                    scaleX = liveScale
                    scaleY = liveScale
                }
                .clip(style.badgeShape.toShape())
                .background(fgColor.copy(alpha = 0.06f))
        )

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
                        ColorfulGradientCard(
                            shape = cardShape,
                            lightColors = listOf(Color(0xFFE7DCFF), Color(0xFFD2EEFF), Color(0xFFD5F7EC)),
                            darkColors = listOf(Color(0xFF2B204A), Color(0xFF17324A), Color(0xFF133B34)),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isDarkTheme) 0.30f else 0.18f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(PetalMaterialShapes.Cookie9Sided.toShape())
                                        .background(
                                            if (isDarkTheme) Color(0xFF7C5DFA) else Color(0xFF6242E8)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = tr("Unlockable Features"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = tr("Tap any feature to open its setting"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = unlockableItems,
                    key = { _, item -> item.key }
                ) { index, item ->
                    val itemArgb = item.iconColor.toArgb()
                    val tintStart = Color(
                        ColorUtils.blendARGB(surfaceBaseArgb, itemArgb, if (isDarkTheme) 0.24f else 0.14f)
                    )
                    val tintEnd = Color(
                        ColorUtils.blendARGB(surfaceBaseArgb, itemArgb, if (isDarkTheme) 0.12f else 0.06f)
                    )
                    RivoAnimatedSection(delayMs = (20L + index * 15L).coerceAtMost(240L)) {
                        ColorfulGradientCard(
                            shape = cardShape,
                            lightColors = listOf(tintStart, tintEnd),
                            darkColors = listOf(tintStart, tintEnd),
                            borderColor = item.iconColor.copy(alpha = if (isDarkTheme) 0.34f else 0.24f)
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
