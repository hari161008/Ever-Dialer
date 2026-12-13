package com.coolappstore.everdialer.by.svhp.view.screen.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.ColorUtils
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.*
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

private data class TextAnimChoice(val key: String, val label: String, val subtitle: String? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun TextAnimationScreen(navigator: DestinationsNavigator, highlightKey: String? = null) {
    val prefs = koinInject<PreferenceManager>()
    val config by prefs.textAnimationConfig.collectAsState()
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()
    var highlightedKey by remember { mutableStateOf(highlightKey) }

    val isDark = ColorUtils.calculateLuminance(MaterialTheme.colorScheme.surface.toArgb()) < 0.5
    val previewSurfaceColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val previewBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = if (isDark) 0.45f else 0.7f)
    val cardRadius = LocalCardCornerRadius.current

    // Dialog states
    var showSpeedDialog by remember { mutableStateOf(false) }
    var showCurveDialog by remember { mutableStateOf(false) }
    var showScatterIntoDialog by remember { mutableStateOf(false) }
    var showParticleAmountDialog by remember { mutableStateOf(false) }
    var showCursorSpeedDialog by remember { mutableStateOf(false) }
    var showCursorShapeDialog by remember { mutableStateOf(false) }
    var showCursorColorDialog by remember { mutableStateOf(false) }

    val speedOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SPEED_FAST, "Fast"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SPEED_NORMAL, "Normal"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SPEED_SMOOTH, "Smooth"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SPEED_SLOW, "Slow")
        )
    }
    val curveOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURVE_SOFT, "Soft"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURVE_LINEAR, "Linear"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURVE_SMOOTH, "Smooth"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURVE_OVERSHOOT, "Overshoot"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURVE_ELASTIC, "Elastic"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURVE_BOUNCE, "Bounce")
        )
    }
    val scatterIntoOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SCATTER_DUST, "Dust"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SCATTER_SNOWFLAKES, "Snowflakes"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SCATTER_SAKURA, "Sakura petals"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SCATTER_LETTERS, "Letters"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_SCATTER_FALLING_LETTERS, "Falling letters")
        )
    }
    val particleAmountOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_PARTICLES_FEW, "Few"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_PARTICLES_NORMAL, "Normal"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_PARTICLES_MANY, "Many"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_PARTICLES_MAXIMUM, "Maximum")
        )
    }
    val cursorSpeedOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SPEED_SMOOTH, "Smooth"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SPEED_NORMAL, "Normal"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SPEED_FAST, "Fast"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SPEED_VERY_FAST, "Very fast")
        )
    }
    val cursorShapeOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_NORMAL, "Normal"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_THIN, "Thin"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_BOLD, "Bold"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_BLOCK, "Block"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_SHAPE_UNDERLINE, "Underline")
        )
    }
    val cursorColorOptions = remember {
        listOf(
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_COLOR_THEME, "Theme"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_COLOR_ACCENT, "Accent"),
            TextAnimChoice(PreferenceManager.TEXT_ANIM_CURSOR_COLOR_RAINBOW, "Rainbow")
        )
    }

    fun labelFor(options: List<TextAnimChoice>, key: String): String =
        options.firstOrNull { it.key == key }?.label ?: key

    // Live auto-looping preview state reacting instantaneously to every setting
    var previewText by remember { mutableStateOf("") }
    var previewSelection by remember { mutableStateOf(TextRange.Zero) }
    var previewSendBurst by remember { mutableStateOf(false) }
    val liveConfig by rememberUpdatedState(config)

    LaunchedEffect(Unit) {
        val line1 = "Typing smoothly"
        val line2 = "\nAnd a second line"
        fun charStepDelayMs(): Long = if (!liveConfig.enabled) {
            105L
        } else {
            when (liveConfig.speed) {
                PreferenceManager.TEXT_ANIM_SPEED_FAST -> 55L
                PreferenceManager.TEXT_ANIM_SPEED_SMOOTH -> 165L
                PreferenceManager.TEXT_ANIM_SPEED_SLOW -> 260L
                else -> 105L
            }
        }
        while (true) {
            previewSendBurst = false
            // Phase 1: type "Typing smoothly"
            for (i in 1..line1.length) {
                val sub = line1.substring(0, i)
                previewText = sub
                previewSelection = TextRange(sub.length)
                delay(charStepDelayMs())
            }
            delay(900L)

            // Phase 2: briefly show selection highlight ("smoothly")
            previewSelection = TextRange(7, line1.length)
            delay(650L)
            previewSelection = TextRange(line1.length)
            delay(280L)

            // Phase 3: backspace " smoothly" down to "Typing"
            for (i in (line1.length - 1) downTo 6) {
                val sub = line1.substring(0, i)
                previewText = sub
                previewSelection = TextRange(sub.length)
                delay(charStepDelayMs())
            }
            delay(900L)

            // Phase 4: type "\nAnd a second line"
            for (i in 1..line2.length) {
                val sub = "Typing" + line2.substring(0, i)
                previewText = sub
                previewSelection = TextRange(sub.length)
                delay(charStepDelayMs())
            }
            delay(900L)

            // Phase 5: clear/send burst to demonstrate burst-into-send & scatter
            previewSendBurst = true
            delay(35L)
            previewText = ""
            previewSelection = TextRange.Zero
            delay(900L)
        }
    }

    val isEnabled = config.enabled

    RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Text Animation",
                onBackClick = { navigator.navigateUp() },
                endActions = {
                    IconButton(
                        enabled = isEnabled,
                        onClick = {
                            prefs.resetTextAnimationDefaults()
                            if (prefs.textAnimationConfig.value.hapticFeedback) {
                                runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                            }
                        }
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "Reset Text Animation defaults",
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isEnabled) 1f else 0.38f)
                        )
                    }
                }
            )
        }
    ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 16.dp,
                        top = padding.calculateTopPadding() + 16.dp,
                        end = 16.dp
                    )
            ) {
                // ── Live Auto-Looping Preview (Locked at top, never scrolls) ────────
                RivoAnimatedSection(delayMs = 0L) {
                    Column(
                        modifier = Modifier.alpha(if (isEnabled) 1f else 0.55f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Preview"),
                            style = MaterialTheme.typography.labelLarge,
                            color = rivoHeadingColor(),
                            modifier = Modifier.padding(start = 12.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(cardRadius),
                            color = previewSurfaceColor,
                            border = BorderStroke(1.dp, previewBorderColor),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp)
                            ) {
                                AnimatedTypingPreviewCanvas(
                                    text = previewText,
                                    selection = previewSelection,
                                    config = config,
                                    textStyle = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp,
                                        lineHeight = 26.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    textColor = MaterialTheme.colorScheme.onSurface,
                                    primaryColor = MaterialTheme.colorScheme.primary,
                                    accentColor = MaterialTheme.colorScheme.tertiary,
                                    isSendBurstDemoActive = previewSendBurst,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(74.dp)
                                )

                                if (isEnabled && config.scatter && config.burstIntoSendButton) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.Send,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .then(scrollModifier)
                        .padding(bottom = 16.dp + navBarBottom),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    SettingsSearchEntryPoint(navigator = navigator)

                    // ── Universal Enable Toggle ──────────────────────────────────────────
                    val isProLocked = rememberIsProLocked()
                    RivoAnimatedSection(delayMs = 15L) {
                        ProLockedContainer(
                            isLocked = isProLocked,
                            onLockedClick = {
                                navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                            }
                        ) {
                            RivoExpressiveCard {
                                RivoSwitchListItem(
                                    headline = "Enable Text Animation",
                                    supporting = "Animate character typing, deletion particles, and cursor effects",
                                    leadingIcon = Icons.Outlined.TextFields,
                                    iconContainerColor = Color(0xFFE91E63),
                                    checked = isEnabled,
                                    modifier = Modifier.settingsSearchHighlight("text_anim_enabled", highlightedKey) { highlightedKey = null },
                                    onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_ENABLED, it) }
                                )
                            }
                        }
                    }

                // ── Section 1: Appearance ───────────────────────────────────────────
                RivoAnimatedSection(delayMs = 30L) {
                    Column(modifier = Modifier.alpha(if (isEnabled) 1f else 0.45f)) {
                        TextAnimSectionLabel("Appearance")
                        RivoExpressiveCard {
                            RivoListItem(
                                headline = "Speed",
                                supporting = "Duration of each character entrance animation",
                                leadingIcon = Icons.Outlined.Speed,
                                iconContainerColor = Color(0xFF2196F3),
                                trailingText = labelFor(speedOptions, config.speed),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("text_anim_speed", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled) showSpeedDialog = true }
                            )
                            TextAnimDivider()
                            RivoListItem(
                                headline = "Curve",
                                supporting = "Motion easing profile for appearing glyphs",
                                leadingIcon = Icons.Outlined.Timeline,
                                iconContainerColor = Color(0xFF009688),
                                trailingText = labelFor(curveOptions, config.curve),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("text_anim_curve", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled) showCurveDialog = true }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "From blur",
                                supporting = "Characters focus in smoothly from soft blur",
                                leadingIcon = Icons.Outlined.BlurOn,
                                iconContainerColor = Color(0xFF673AB7),
                                checked = config.fromBlur,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_from_blur", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_FROM_BLUR, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Slide from above",
                                supporting = "Typed glyphs drop cleanly into place from above",
                                leadingIcon = Icons.Outlined.ArrowDownward,
                                iconContainerColor = Color(0xFF3F51B5),
                                checked = config.slideFromAbove,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_slide_from_above", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_SLIDE_FROM_ABOVE, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Grow from a point",
                                supporting = "Scale characters up from an initial point",
                                leadingIcon = Icons.Outlined.ZoomIn,
                                iconContainerColor = Color(0xFF4CAF50),
                                checked = config.growFromPoint,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_grow_from_point", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_GROW_FROM_POINT, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Rotate in",
                                supporting = "Subtly twist new characters upright as they settle",
                                leadingIcon = Icons.Outlined.RotateRight,
                                iconContainerColor = Color(0xFFE91E63),
                                checked = config.rotateIn,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_rotate_in", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_ROTATE_IN, it) }
                            )
                        }
                    }
                }

                // ── Section 2: Deletion ─────────────────────────────────────────────
                RivoAnimatedSection(delayMs = 50L) {
                    Column(modifier = Modifier.alpha(if (isEnabled) 1f else 0.45f)) {
                        TextAnimSectionLabel("Deletion")
                        RivoExpressiveCard {
                            RivoSwitchListItem(
                                headline = "Fade out",
                                supporting = "Deleted glyphs gently dissolve instead of snapping away",
                                leadingIcon = Icons.Outlined.VisibilityOff,
                                iconContainerColor = Color(0xFF607D8B),
                                checked = config.fadeOut,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_fade_out", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_FADE_OUT, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Scatter",
                                supporting = "Break deleted text apart into animated particles",
                                leadingIcon = Icons.Outlined.Grain,
                                iconContainerColor = Color(0xFFFF9800),
                                checked = config.scatter,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_scatter", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_SCATTER, it) }
                            )
                            TextAnimDivider()
                            RivoListItem(
                                headline = "Scatter into",
                                supporting = "Particle style used when characters delete or send",
                                leadingIcon = Icons.Outlined.AutoAwesome,
                                iconContainerColor = Color(0xFFE91E63),
                                trailingText = labelFor(scatterIntoOptions, config.scatterInto),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier
                                    .alpha(if (isEnabled && config.scatter) 1f else 0.38f)
                                    .settingsSearchHighlight("text_anim_scatter_into", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled && config.scatter) showScatterIntoDialog = true }
                            )
                            TextAnimDivider()
                            RivoListItem(
                                headline = "Particle amount",
                                supporting = "Density of particles emitted per deleted character",
                                leadingIcon = Icons.Outlined.BubbleChart,
                                iconContainerColor = Color(0xFF00BCD4),
                                trailingText = labelFor(particleAmountOptions, config.particleAmount),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier
                                    .alpha(if (isEnabled && config.scatter) 1f else 0.38f)
                                    .settingsSearchHighlight("text_anim_particle_amount", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled && config.scatter) showParticleAmountDialog = true }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Burst into send button",
                                supporting = "Fly particles toward the send button when sending messages",
                                leadingIcon = Icons.AutoMirrored.Filled.Send,
                                iconContainerColor = Color(0xFF4CAF50),
                                checked = config.burstIntoSendButton,
                                enabled = isEnabled && config.scatter,
                                modifier = Modifier.settingsSearchHighlight("text_anim_burst_send", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_BURST_SEND, it) }
                            )
                        }
                    }
                }

                // ── Section 3: Cursor ───────────────────────────────────────────────
                RivoAnimatedSection(delayMs = 70L) {
                    Column(modifier = Modifier.alpha(if (isEnabled) 1f else 0.45f)) {
                        TextAnimSectionLabel("Cursor")
                        RivoExpressiveCard {
                            RivoSwitchListItem(
                                headline = "Smooth cursor",
                                supporting = "Glide cursor smoothly between character slots",
                                leadingIcon = Icons.Outlined.LinearScale,
                                iconContainerColor = Color(0xFF2196F3),
                                checked = config.smoothCursor,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_smooth_cursor", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_SMOOTH_CURSOR, it) }
                            )
                            TextAnimDivider()
                            RivoListItem(
                                headline = "Cursor speed",
                                supporting = "Glide response speed as the caret moves",
                                leadingIcon = Icons.Outlined.ShutterSpeed,
                                iconContainerColor = Color(0xFF009688),
                                trailingText = labelFor(cursorSpeedOptions, config.cursorSpeed),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("text_anim_cursor_speed", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled) showCursorSpeedDialog = true }
                            )
                            TextAnimDivider()
                            RivoListItem(
                                headline = "Cursor shape",
                                supporting = "Visual geometry of the text caret",
                                leadingIcon = Icons.Outlined.Edit,
                                iconContainerColor = Color(0xFF673AB7),
                                trailingText = labelFor(cursorShapeOptions, config.cursorShape),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("text_anim_cursor_shape", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled) showCursorShapeDialog = true }
                            )
                            TextAnimDivider()
                            RivoListItem(
                                headline = "Cursor color",
                                supporting = "Palette applied to cursor, glow and liquid selection",
                                leadingIcon = Icons.Outlined.Palette,
                                iconContainerColor = Color(0xFFE91E63),
                                trailingText = labelFor(cursorColorOptions, config.cursorColor),
                                trailingIcon = Icons.Default.ChevronRight,
                                modifier = Modifier.settingsSearchHighlight("text_anim_cursor_color", highlightedKey) { highlightedKey = null },
                                onClick = { if (isEnabled) showCursorColorDialog = true }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Soft blinking",
                                supporting = "Breathe caret opacity smoothly instead of hard blinking",
                                leadingIcon = Icons.Outlined.BrightnessMedium,
                                iconContainerColor = Color(0xFFFFC107),
                                checked = config.softBlinking,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_soft_blinking", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_SOFT_BLINKING, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Liquid cursor",
                                supporting = "Fluid stretch & soft glow during rapid caret motion",
                                leadingIcon = Icons.Outlined.WaterDrop,
                                iconContainerColor = Color(0xFF03A9F4),
                                checked = config.liquidCursor,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_liquid_cursor", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_LIQUID_CURSOR, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Liquid selection",
                                supporting = "Pill-rounded glowing selection capsule over highlighted text",
                                leadingIcon = Icons.Outlined.SelectAll,
                                iconContainerColor = Color(0xFF9C27B0),
                                checked = config.liquidSelection,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_liquid_selection", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_LIQUID_SELECTION, it) }
                            )
                            TextAnimDivider()
                            RivoSwitchListItem(
                                headline = "Cursor trail",
                                supporting = "Leave fading ribbon traces behind fast cursor movement",
                                leadingIcon = Icons.Outlined.Moving,
                                iconContainerColor = Color(0xFFFF5722),
                                checked = config.cursorTrail,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_cursor_trail", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_CURSOR_TRAIL, it) }
                            )
                        }
                    }
                }

                // ── Section 4: Feedback ─────────────────────────────────────────────
                RivoAnimatedSection(delayMs = 90L) {
                    Column(modifier = Modifier.alpha(if (isEnabled) 1f else 0.45f)) {
                        TextAnimSectionLabel("Feedback")
                        RivoExpressiveCard {
                            RivoSwitchListItem(
                                headline = "Haptic feedback",
                                supporting = "Crisp tactile tick when typing or deleting characters",
                                leadingIcon = Icons.Outlined.Vibration,
                                iconContainerColor = Color(0xFF4CAF50),
                                checked = config.hapticFeedback,
                                enabled = isEnabled,
                                modifier = Modifier.settingsSearchHighlight("text_anim_haptic_feedback", highlightedKey) { highlightedKey = null },
                                onCheckedChange = { enabled ->
                                    prefs.setBoolean(PreferenceManager.KEY_TEXT_ANIM_HAPTIC_FEEDBACK, enabled)
                                    if (enabled) {
                                        runCatching { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                }
                }
            }
        }

    if (showSpeedDialog) {
        TextAnimChoiceDialog(
            title = "Animation speed",
            icon = Icons.Outlined.Speed,
            options = speedOptions,
            selectedKey = config.speed,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_SPEED, it)
                showSpeedDialog = false
            },
            onDismiss = { showSpeedDialog = false }
        )
    }
    if (showCurveDialog) {
        TextAnimChoiceDialog(
            title = "Motion curve",
            icon = Icons.Outlined.Timeline,
            options = curveOptions,
            selectedKey = config.curve,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_CURVE, it)
                showCurveDialog = false
            },
            onDismiss = { showCurveDialog = false }
        )
    }
    if (showScatterIntoDialog) {
        TextAnimChoiceDialog(
            title = "Scatter into",
            icon = Icons.Outlined.AutoAwesome,
            options = scatterIntoOptions,
            selectedKey = config.scatterInto,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_SCATTER_INTO, it)
                showScatterIntoDialog = false
            },
            onDismiss = { showScatterIntoDialog = false }
        )
    }
    if (showParticleAmountDialog) {
        TextAnimChoiceDialog(
            title = "Particle amount",
            icon = Icons.Outlined.BubbleChart,
            options = particleAmountOptions,
            selectedKey = config.particleAmount,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_PARTICLE_AMOUNT, it)
                showParticleAmountDialog = false
            },
            onDismiss = { showParticleAmountDialog = false }
        )
    }
    if (showCursorSpeedDialog) {
        TextAnimChoiceDialog(
            title = "Cursor speed",
            icon = Icons.Outlined.ShutterSpeed,
            options = cursorSpeedOptions,
            selectedKey = config.cursorSpeed,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_CURSOR_SPEED, it)
                showCursorSpeedDialog = false
            },
            onDismiss = { showCursorSpeedDialog = false }
        )
    }
    if (showCursorShapeDialog) {
        TextAnimChoiceDialog(
            title = "Cursor shape",
            icon = Icons.Outlined.Edit,
            options = cursorShapeOptions,
            selectedKey = config.cursorShape,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_CURSOR_SHAPE, it)
                showCursorShapeDialog = false
            },
            onDismiss = { showCursorShapeDialog = false }
        )
    }
    if (showCursorColorDialog) {
        TextAnimChoiceDialog(
            title = "Cursor color",
            icon = Icons.Outlined.Palette,
            options = cursorColorOptions,
            selectedKey = config.cursorColor,
            onSelect = {
                prefs.setString(PreferenceManager.KEY_TEXT_ANIM_CURSOR_COLOR, it)
                showCursorColorDialog = false
            },
            onDismiss = { showCursorColorDialog = false }
        )
    }
}

@Composable
private fun TextAnimDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

@Composable
private fun TextAnimSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = rivoHeadingColor(),
        modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
    )
}

@Composable
private fun TextAnimChoiceDialog(
    title: String,
    @Suppress("UNUSED_PARAMETER") icon: ImageVector,
    options: List<TextAnimChoice>,
    selectedKey: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { option ->
                    val isSelected = option.key == selectedKey
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option.key) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelect(option.key) }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(option.label), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel")) }
        }
    )
}
