package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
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
import kotlinx.coroutines.launch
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
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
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

    val unlockedPlanLabel = remember(
        proState.isPurchasedPro,
        proState.unlockedProductId,
        proState.unlockedBasePlanId,
        proState.monthlyPrices,
        proState.foreverPrices,
        configuration
    ) {
        if (!proState.isPurchasedPro) {
            null
        } else {
            val productId = proState.unlockedProductId
            val foreverTier = productId?.let { id ->
                PlayProManager.FOREVER_TIERS.firstOrNull { it.productId == id }
            }
            when {
                foreverTier != null -> {
                    val price = proState.foreverPrices[foreverTier.productId]
                        ?: PlayProManager.formatFallbackPrice(foreverTier.inrAmount, context)
                    "${stripTrailingDotZeroZero(price)} · Forever"
                }
                productId == PlayProManager.SUBS_PRODUCT_ID -> {
                    val monthlyTier = proState.unlockedBasePlanId?.let { bp ->
                        PlayProManager.MONTHLY_TIERS.firstOrNull { it.basePlanId == bp }
                    }
                    if (monthlyTier != null) {
                        val price = proState.monthlyPrices[monthlyTier.basePlanId]
                            ?: PlayProManager.formatFallbackPrice(monthlyTier.inrAmount, context)
                        "${stripTrailingDotZeroZero(price)}/month"
                    } else {
                        "Monthly Plan"
                    }
                }
                else -> null
            }
        }
    }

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
            val monthlyRows = remember { buildPriceBentoRows(PlayProManager.MONTHLY_TIERS.size) }
            val foreverRows = remember { buildPriceBentoRows(PlayProManager.FOREVER_TIERS.size) }
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    top = padding.calculateTopPadding() + 12.dp,
                    bottom = 24.dp + navBarBottom
                )
            ) {
                if (proState.isPurchasedPro) {
                    item(key = "unlocked_active_banner") {
                        RivoAnimatedSection(delayMs = 0L) {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                UnlockedActiveBannerCard(
                                    cardShape = cardShape,
                                    unlockedPlanLabel = unlockedPlanLabel
                                )
                            }
                        }
                    }
                }

                // ── 1 & 2. Bento 2-column row: What it unlocks? + Easter Egg / Trial ──
                item(key = "bento_top_row") {
                    RivoAnimatedSection(delayMs = 20L) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            WhatItUnlocksBentoCard(
                                cardShape = cardShape,
                                pillShape = pillShape,
                                onClick = onOpenWhatItUnlocks,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            if (proState.isPurchasedPro) {
                                EasterEggBentoCard(
                                    checked = showEasterEgg,
                                    cardShape = cardShape,
                                    onCheckedChange = { enabled ->
                                        prefs.setBoolean(PreferenceManager.KEY_SHOW_EASTER_EGG_ON_SETTINGS, enabled)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            } else {
                                FreeTrialBentoCard(
                                    headline = trialHeadline,
                                    supporting = trialSupporting,
                                    checked = isTrialActive,
                                    enabled = isTrialSwitchEnabled,
                                    cardShape = cardShape,
                                    onCheckedChange = { enabled ->
                                        PlayProManager.setTrialEnabled(context, enabled)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }

                // ── 3. Pill tabs (Monthly default, Forever) ────────────────────
                item(key = "plan_pills") {
                    RivoAnimatedSection(delayMs = 60L) {
                        val outerRadius = 26.dp
                        val innerPadding = 5.dp
                        val outerCapsule = RoundedCornerShape(outerRadius)
                        val innerCapsule = RoundedCornerShape(outerRadius - innerPadding)
                        val tabs = listOf(
                            "Monthly" to Icons.Outlined.CalendarMonth,
                            "Forever" to Icons.Outlined.AllInclusive
                        )
                        val pagerProgress = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                        val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }.coerceAtLeast(1f)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(outerRadius * 2)
                                .clip(outerCapsule)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(innerPadding)
                        ) {
                            val tabWidth = (maxWidth - innerPadding) / 2f
                            val travelDistancePx = with(density) { (tabWidth + innerPadding).toPx() }.coerceAtLeast(1f)
                            val indicatorOffset = (tabWidth + innerPadding) * pagerProgress
                            val midMotion = (1f - kotlin.math.abs(pagerProgress * 2f - 1f)).coerceIn(0f, 1f)
                            val stretchX = 1f + midMotion * 0.14f
                            val squashY = 1f - midMotion * 0.08f
                            val primaryCol = MaterialTheme.colorScheme.primary

                            // Sliding & draggable jelly pill indicator
                            Box(
                                modifier = Modifier
                                    .offset(x = indicatorOffset)
                                    .width(tabWidth)
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        scaleX = stretchX
                                        scaleY = squashY
                                    }
                                    .clip(innerCapsule)
                                    .background(primaryCol)
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(travelDistancePx, screenWidthPx) {
                                        detectHorizontalDragGestures(
                                            onHorizontalDrag = { change, dragAmount ->
                                                change.consume()
                                                val deltaRatio = dragAmount / travelDistancePx
                                                coroutineScope.launch {
                                                    pagerState.scrollBy(deltaRatio * screenWidthPx)
                                                }
                                            },
                                            onDragEnd = {
                                                val current = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                                                val target = if (current >= 0.5f) 1 else 0
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(
                                                        page = target,
                                                        animationSpec = spring(
                                                            dampingRatio = 0.72f,
                                                            stiffness = Spring.StiffnessMediumLow
                                                        )
                                                    )
                                                }
                                            },
                                            onDragCancel = {
                                                val current = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 1f)
                                                val target = if (current >= 0.5f) 1 else 0
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(
                                                        page = target,
                                                        animationSpec = spring(
                                                            dampingRatio = 0.72f,
                                                            stiffness = Spring.StiffnessMediumLow
                                                        )
                                                    )
                                                }
                                            }
                                        )
                                    },
                                horizontalArrangement = Arrangement.spacedBy(innerPadding),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tabs.forEachIndexed { index, (label, icon) ->
                                    val selectionWeight = if (index == 0) (1f - pagerProgress) else pagerProgress
                                    val fgColor = lerp(
                                        MaterialTheme.colorScheme.onSurfaceVariant,
                                        MaterialTheme.colorScheme.onPrimary,
                                        selectionWeight
                                    )
                                    val iconScale = 0.94f + selectionWeight * 0.20f
                                    val iconRotation = if (index == 1) selectionWeight * 180f else -12f * (1f - selectionWeight)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(innerCapsule)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                if (pagerState.currentPage != index) {
                                                    performAppHaptic(
                                                        context,
                                                        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                                                        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                                                    )
                                                    coroutineScope.launch {
                                                        pagerState.animateScrollToPage(
                                                            page = index,
                                                            animationSpec = spring(
                                                                dampingRatio = 0.72f,
                                                                stiffness = Spring.StiffnessMediumLow
                                                            )
                                                        )
                                                    }
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                icon,
                                                contentDescription = null,
                                                tint = fgColor,
                                                modifier = Modifier
                                                    .size(17.dp)
                                                    .graphicsLayer {
                                                        scaleX = iconScale
                                                        scaleY = iconScale
                                                        rotationZ = iconRotation
                                                    }
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = tr(label),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (selectionWeight >= 0.5f) FontWeight.Bold else FontWeight.Medium,
                                                color = fgColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ── 4. Expressive bento money containers (2-col + 1-wide) ──────
                item(key = "plan_pricing_pages") {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth(),
                        userScrollEnabled = false,
                        beyondViewportPageCount = 1,
                        verticalAlignment = Alignment.Top
                    ) { tab ->
                        val rows = if (tab == 0) monthlyRows else foreverRows
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows.forEach { row ->
                                when (row) {
                                    is PriceBentoRow.Pair -> {
                                        val firstPrice = if (tab == 0) {
                                            val firstTier = PlayProManager.MONTHLY_TIERS[row.firstIdx]
                                            proState.monthlyPrices[firstTier.basePlanId]
                                                ?: remember(firstTier.inrAmount, configuration) {
                                                    PlayProManager.formatFallbackPrice(firstTier.inrAmount, context)
                                                }
                                        } else {
                                            val firstTier = PlayProManager.FOREVER_TIERS[row.firstIdx]
                                            proState.foreverPrices[firstTier.productId]
                                                ?: remember(firstTier.inrAmount, configuration) {
                                                    PlayProManager.formatFallbackPrice(firstTier.inrAmount, context)
                                                }
                                        }
                                        val secondPrice = if (tab == 0) {
                                            val secondTier = PlayProManager.MONTHLY_TIERS[row.secondIdx]
                                            proState.monthlyPrices[secondTier.basePlanId]
                                                ?: remember(secondTier.inrAmount, configuration) {
                                                    PlayProManager.formatFallbackPrice(secondTier.inrAmount, context)
                                                }
                                        } else {
                                            val secondTier = PlayProManager.FOREVER_TIERS[row.secondIdx]
                                            proState.foreverPrices[secondTier.productId]
                                                ?: remember(secondTier.inrAmount, configuration) {
                                                    PlayProManager.formatFallbackPrice(secondTier.inrAmount, context)
                                                }
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Max),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CompactPriceBentoCard(
                                                index = row.firstIdx,
                                                amountLabel = firstPrice,
                                                isUnlocked = proState.isPurchasedPro,
                                                cardShape = cardShape,
                                                onClick = {
                                                    (context as? Activity)?.let { activity ->
                                                        if (tab == 0) {
                                                            PlayProManager.launchMonthlyPurchase(
                                                                activity,
                                                                PlayProManager.MONTHLY_TIERS[row.firstIdx].basePlanId
                                                            )
                                                        } else {
                                                            PlayProManager.launchForeverPurchase(
                                                                activity,
                                                                PlayProManager.FOREVER_TIERS[row.firstIdx].productId
                                                            )
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                            CompactPriceBentoCard(
                                                index = row.secondIdx,
                                                amountLabel = secondPrice,
                                                isUnlocked = proState.isPurchasedPro,
                                                cardShape = cardShape,
                                                onClick = {
                                                    (context as? Activity)?.let { activity ->
                                                        if (tab == 0) {
                                                            PlayProManager.launchMonthlyPurchase(
                                                                activity,
                                                                PlayProManager.MONTHLY_TIERS[row.secondIdx].basePlanId
                                                            )
                                                        } else {
                                                            PlayProManager.launchForeverPurchase(
                                                                activity,
                                                                PlayProManager.FOREVER_TIERS[row.secondIdx].productId
                                                            )
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                    }
                                    is PriceBentoRow.Wide -> {
                                        val displayPrice = if (tab == 0) {
                                            val tier = PlayProManager.MONTHLY_TIERS[row.idx]
                                            proState.monthlyPrices[tier.basePlanId]
                                                ?: remember(tier.inrAmount, configuration) {
                                                    PlayProManager.formatFallbackPrice(tier.inrAmount, context)
                                                }
                                        } else {
                                            val tier = PlayProManager.FOREVER_TIERS[row.idx]
                                            proState.foreverPrices[tier.productId]
                                                ?: remember(tier.inrAmount, configuration) {
                                                    PlayProManager.formatFallbackPrice(tier.inrAmount, context)
                                                }
                                        }
                                        WidePriceBentoCard(
                                            index = row.idx,
                                            amountLabel = displayPrice,
                                            isUnlocked = proState.isPurchasedPro,
                                            cardShape = cardShape,
                                            onClick = {
                                                (context as? Activity)?.let { activity ->
                                                    if (tab == 0) {
                                                        PlayProManager.launchMonthlyPurchase(
                                                            activity,
                                                            PlayProManager.MONTHLY_TIERS[row.idx].basePlanId
                                                        )
                                                    } else {
                                                        PlayProManager.launchForeverPurchase(
                                                            activity,
                                                            PlayProManager.FOREVER_TIERS[row.idx].productId
                                                        )
                                                    }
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
        }
    }
}

private sealed interface PriceBentoRow {
    data class Pair(val firstIdx: Int, val secondIdx: Int) : PriceBentoRow
    data class Wide(val idx: Int) : PriceBentoRow
}

private fun buildPriceBentoRows(count: Int): List<PriceBentoRow> {
    val rows = mutableListOf<PriceBentoRow>()
    var i = 0
    while (i < count) {
        if (i + 1 < count) {
            rows += PriceBentoRow.Pair(i, i + 1)
            i += 2
            if (i < count) {
                rows += PriceBentoRow.Wide(i)
                i += 1
            }
        } else {
            rows += PriceBentoRow.Wide(i)
            i += 1
        }
    }
    return rows
}

@Composable
private fun LivelyCardBackdrop(
    icon: ImageVector,
    shapeA: ExpressiveShapeHolder,
    shapeB: ExpressiveShapeHolder,
    tint: Color,
    seed: Int,
    iconSize: androidx.compose.ui.unit.Dp = 104.dp,
    iconAlignment: Alignment = Alignment.BottomEnd,
    iconOffsetX: androidx.compose.ui.unit.Dp = 14.dp,
    iconOffsetY: androidx.compose.ui.unit.Dp = 14.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "livelyCardBg_$seed")
    val spinSlow by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000 + (seed % 4) * 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "livelySpin_$seed"
    )
    val rotSwing by infiniteTransition.animateFloat(
        initialValue = -18f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200 + (seed % 3) * 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "livelyRot_$seed"
    )
    val scalePulse by infiniteTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600 + (seed % 4) * 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "livelyScale_$seed"
    )
    val driftY by infiniteTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2900 + (seed % 3) * 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "livelyDriftY_$seed"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Lively shape A (top corner)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 18.dp, y = (-18).dp)
                .size(66.dp)
                .graphicsLayer {
                    rotationZ = spinSlow
                    scaleX = scalePulse
                    scaleY = scalePulse
                    translationY = driftY * 0.6f * density
                }
                .clip(shapeA.toShape())
                .background(tint.copy(alpha = 0.065f))
        )

        // Lively shape B (opposite corner)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-14).dp, y = 16.dp)
                .size(54.dp)
                .graphicsLayer {
                    rotationZ = -spinSlow * 0.8f
                    scaleX = 2.02f - scalePulse
                    scaleY = 2.02f - scalePulse
                    translationX = driftY * 0.7f * density
                }
                .clip(shapeB.toShape())
                .background(tint.copy(alpha = 0.055f))
        )

        // Lively animated watermark icon
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint.copy(alpha = 0.11f),
            modifier = Modifier
                .align(iconAlignment)
                .offset(x = iconOffsetX, y = iconOffsetY)
                .size(iconSize)
                .graphicsLayer {
                    rotationZ = rotSwing
                    scaleX = scalePulse
                    scaleY = scalePulse
                    translationY = driftY * density
                }
        )
    }
}

@Composable
private fun UnlockedActiveBannerCard(
    cardShape: RoundedCornerShape,
    unlockedPlanLabel: String? = null
) {
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColor = if (isDark) Color(0xFF1B332A) else Color(0xFFE4F2EA)
    val fgColor = if (isDark) Color(0xFFD5EDE1) else Color(0xFF173D2D)
    val badgeBg = if (isDark) Color(0xFF5FB08F) else Color(0xFF3E8E6E)
    val badgeIconTint = if (isDark) Color(0xFF0E241C) else Color.White

    val sparkleTransition = rememberInfiniteTransition(label = "unlockedSparkle")
    val sparkleScale by sparkleTransition.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "unlockedSparkleScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(bgColor)
    ) {
        LivelyCardBackdrop(
            icon = Icons.Outlined.Verified,
            shapeA = PetalMaterialShapes.Circle,
            shapeB = PetalMaterialShapes.SoftBurst,
            tint = fgColor,
            seed = 101,
            iconSize = 112.dp,
            iconAlignment = Alignment.CenterEnd,
            iconOffsetX = 18.dp,
            iconOffsetY = 12.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(PetalMaterialShapes.Cookie9Sided.toShape())
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = badgeBg,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(16.dp)
                        .graphicsLayer {
                            scaleX = sparkleScale
                            scaleY = sparkleScale
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = badgeBg,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .size(13.dp)
                        .graphicsLayer {
                            scaleX = 2.0f - sparkleScale
                            scaleY = 2.0f - sparkleScale
                        }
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

                if (!unlockedPlanLabel.isNullOrBlank()) {
                    Text(
                        text = tr("Unlocked using: $unlockedPlanLabel"),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = fgColor.copy(alpha = 0.95f)
                    )
                }
            }
        }
    }
}

@Composable
private fun WhatItUnlocksBentoCard(
    cardShape: RoundedCornerShape,
    pillShape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColor = if (isDark) Color(0xFF292336) else Color(0xFFECE6F5)
    val fgColor = if (isDark) Color(0xFFE7DDF7) else Color(0xFF33224D)
    val badgeBg = if (isDark) Color(0xFF9575CD) else Color(0xFF7E57C2)
    val badgeIconTint = if (isDark) Color(0xFF1A1424) else Color.White
    val pillBg = if (isDark) Color(0xFF3E3452) else Color(0xFFDAD0EE)

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(bgColor)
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
        LivelyCardBackdrop(
            icon = Icons.Outlined.AutoAwesome,
            shapeA = PetalMaterialShapes.Cookie7Sided,
            shapeB = PetalMaterialShapes.Clover4Leaf,
            tint = fgColor,
            seed = 102,
            iconSize = 86.dp,
            iconAlignment = Alignment.BottomEnd,
            iconOffsetX = 14.dp,
            iconOffsetY = 12.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(PetalMaterialShapes.Cookie9Sided.toShape())
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr("What it unlocks?"),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = fgColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr("View All The Unlockable Features"),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = fgColor.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = pillShape,
                color = pillBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = tr("View All"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = fgColor,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EasterEggBentoCard(
    checked: Boolean,
    cardShape: RoundedCornerShape,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColor = if (isDark) Color(0xFF202C37) else Color(0xFFE3EDF5)
    val fgColor = if (isDark) Color(0xFFD7E6F4) else Color(0xFF1B3347)
    val badgeBg = if (isDark) Color(0xFF6B9BD6) else Color(0xFF4A7BB8)
    val badgeIconTint = if (isDark) Color(0xFF121E2B) else Color.White

    Box(
        modifier = modifier
            .clip(cardShape)
            .background(bgColor)
            .clickable {
                if (prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)) {
                    performAppHaptic(
                        context,
                        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light",
                        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
                    )
                }
                onCheckedChange(!checked)
            }
    ) {
        LivelyCardBackdrop(
            icon = Icons.Outlined.AutoAwesome,
            shapeA = PetalMaterialShapes.Sunny,
            shapeB = PetalMaterialShapes.Gem,
            tint = fgColor,
            seed = 103,
            iconSize = 84.dp,
            iconAlignment = Alignment.TopEnd,
            iconOffsetX = 16.dp,
            iconOffsetY = (-10).dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(PetalMaterialShapes.Sunny.toShape())
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr("Easter Egg"),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = fgColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr("Show banner in settings"),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = fgColor.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                RivoSwitch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = if (isDark) Color(0xFF162433) else Color.White,
                        checkedTrackColor = badgeBg,
                        checkedBorderColor = Color.Transparent,
                        uncheckedThumbColor = if (isDark) Color(0xFFB0B8C2) else Color(0xFF6B7280),
                        uncheckedTrackColor = if (isDark) Color(0xFF2E3A47) else Color(0xFFD0DBE6),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
private fun FreeTrialBentoCard(
    headline: String,
    supporting: String,
    checked: Boolean,
    enabled: Boolean,
    cardShape: RoundedCornerShape,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val bgColor = if (isDark) Color(0xFF1D302B) else Color(0xFFE2EFEA)
    val fgColor = if (isDark) Color(0xFFD2ECE5) else Color(0xFF163D35)
    val badgeBg = if (isDark) Color(0xFF52A898) else Color(0xFF2E8B7A)
    val badgeIconTint = if (isDark) Color(0xFF0E231E) else Color.White

    Box(
        modifier = modifier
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
                onCheckedChange(!checked)
            }
    ) {
        LivelyCardBackdrop(
            icon = Icons.Outlined.Timer,
            shapeA = PetalMaterialShapes.Cookie10Sided,
            shapeB = PetalMaterialShapes.Clover4Leaf,
            tint = fgColor,
            seed = 104,
            iconSize = 84.dp,
            iconAlignment = Alignment.TopEnd,
            iconOffsetX = 16.dp,
            iconOffsetY = (-10).dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(PetalMaterialShapes.Cookie10Sided.toShape())
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = badgeIconTint,
                        modifier = Modifier.size(23.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = tr(headline),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = fgColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr(supporting),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = fgColor.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                RivoSwitch(
                    checked = checked,
                    enabled = enabled,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = if (isDark) Color(0xFF102420) else Color.White,
                        checkedTrackColor = badgeBg,
                        checkedBorderColor = Color.Transparent,
                        uncheckedThumbColor = if (isDark) Color(0xFFB0B8B6) else Color(0xFF6B7280),
                        uncheckedTrackColor = if (isDark) Color(0xFF2A3B36) else Color(0xFFCDE0D9),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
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

private val TRAILING_DOT_ZERO_ZERO_REGEX = Regex("""(\d)\.00(?![\d,])""")

private fun stripTrailingDotZeroZero(price: String): String =
    price.replace(TRAILING_DOT_ZERO_ZERO_REGEX, "$1")

@Composable
private fun AutoFitPriceText(
    text: String,
    color: Color,
    maxFontSize: TextUnit,
    minFontSize: TextUnit = 10.sp,
    modifier: Modifier = Modifier
) {
    val cleanText = remember(text) { stripTrailingDotZeroZero(text) }
    val configuration = LocalConfiguration.current
    var fittedFontSize by remember(cleanText, maxFontSize, configuration.fontScale, configuration.screenWidthDp) {
        mutableStateOf(maxFontSize)
    }
    var readyToDraw by remember(cleanText, maxFontSize, configuration.fontScale, configuration.screenWidthDp) {
        mutableStateOf(false)
    }

    Text(
        text = cleanText,
        style = MaterialTheme.typography.headlineMedium.copy(
            fontSize = fittedFontSize,
            lineHeight = (fittedFontSize.value * 1.12f).sp,
            fontWeight = FontWeight.ExtraBold
        ),
        color = color,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Visible,
        onTextLayout = { result ->
            if (result.didOverflowWidth && fittedFontSize > minFontSize) {
                val nextSize = (fittedFontSize.value * 0.9f).coerceAtLeast(minFontSize.value).sp
                if (nextSize < fittedFontSize) {
                    fittedFontSize = nextSize
                } else {
                    readyToDraw = true
                }
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        }
    )
}

@Composable
private fun CompactPriceBentoCard(
    index: Int,
    amountLabel: String,
    isUnlocked: Boolean,
    cardShape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val pillShape = rivoScaledPillShape()
    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val style = EXPRESSIVE_CARD_STYLES[index % EXPRESSIVE_CARD_STYLES.size]

    val containerBg = if (isDark) style.darkBg else style.lightBg
    val fgColor = if (isDark) style.darkFg else style.lightFg
    val pillBg = if (isDark) style.darkPillBg else style.lightPillBg

    Box(
        modifier = modifier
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
        LivelyCardBackdrop(
            icon = style.icon,
            shapeA = style.badgeShape,
            shapeB = EXPRESSIVE_CARD_STYLES[(index + 2) % EXPRESSIVE_CARD_STYLES.size].badgeShape,
            tint = fgColor,
            seed = index + 200,
            iconSize = 86.dp,
            iconAlignment = Alignment.CenterEnd,
            iconOffsetX = 16.dp,
            iconOffsetY = 6.dp
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AutoFitPriceText(
                    text = amountLabel,
                    color = fgColor,
                    maxFontSize = 34.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = fgColor.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.height(18.dp))

            Surface(
                shape = pillShape,
                color = pillBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = tr(if (isUnlocked) "Unlocked" else "Unlock"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = fgColor,
                        maxLines = 1
                    )
                    if (!isUnlocked) {
                        Spacer(Modifier.width(6.dp))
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

@Composable
private fun WidePriceBentoCard(
    index: Int,
    amountLabel: String,
    isUnlocked: Boolean,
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
        LivelyCardBackdrop(
            icon = style.icon,
            shapeA = style.badgeShape,
            shapeB = EXPRESSIVE_CARD_STYLES[(index + 3) % EXPRESSIVE_CARD_STYLES.size].badgeShape,
            tint = fgColor,
            seed = index + 300,
            iconSize = 112.dp,
            iconAlignment = Alignment.CenterStart,
            iconOffsetX = 40.dp,
            iconOffsetY = 12.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AutoFitPriceText(
                text = amountLabel,
                color = fgColor,
                maxFontSize = 38.sp,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(style.badgeShape.toShape())
                    .background(pillBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = style.icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Surface(
                shape = pillShape,
                color = pillBg
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = tr(if (isUnlocked) "Unlocked" else "Unlock"),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = fgColor,
                        maxLines = 1
                    )
                    if (!isUnlocked) {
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
