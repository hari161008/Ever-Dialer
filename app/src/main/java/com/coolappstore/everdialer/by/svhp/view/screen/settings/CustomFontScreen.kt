package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSlider
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.*
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import android.os.Build
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import java.io.File

private fun Modifier.fontCornerRoundingEffect(roundness: Float): Modifier = this.then(
    if (roundness > 0.01f && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val blurRadius = roundness * 2.5f
        val alphaMultiplier = 1.0f + roundness * 8.0f
        val alphaBias = -roundness * 3.5f
        val colorMatrix = android.graphics.ColorMatrix(floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, alphaMultiplier, alphaBias * 255f
        ))
        Modifier.graphicsLayer {
            val blurEffect = android.graphics.RenderEffect.createBlurEffect(
                blurRadius,
                blurRadius,
                android.graphics.Shader.TileMode.CLAMP
            )
            val colorFilterEffect = android.graphics.RenderEffect.createColorFilterEffect(
                android.graphics.ColorMatrixColorFilter(colorMatrix)
            )
            val chainEffect = android.graphics.RenderEffect.createChainEffect(
                colorFilterEffect,
                blurEffect
            )
            renderEffect = chainEffect.asComposeRenderEffect()
        }
    } else {
        Modifier
    }
)

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun CustomFontScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs: PreferenceManager = koinInject()

    val settingsVersion by prefs.settingsChanged.collectAsState()

    // Read current font path / ID from prefs
    val savedFontValue = remember(settingsVersion) {
        prefs.getString(PreferenceManager.KEY_CUSTOM_FONT_PATH, AppFontConstants.FONT_ID_SYSTEM)
            ?: AppFontConstants.FONT_ID_SYSTEM
    }

    var selectedFontId by remember(savedFontValue) {
        mutableStateOf(if (savedFontValue.isEmpty()) AppFontConstants.FONT_ID_SYSTEM else savedFontValue)
    }

    var displayScale by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_DISPLAY_SCALE, 1.0f))
    }

    var fontSizeScale by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f))
    }

    var fontHeightScale by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_FONT_HEIGHT_SCALE, 1.0f))
    }

    var fontWidthScale by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_FONT_WIDTH_SCALE, 1.0f))
    }

    var fontWeightOverride by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_FONT_WEIGHT_OVERRIDE, 400f))
    }

    var fontOrientation by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_FONT_ORIENTATION, 0f))
    }

    var fontRoundness by remember(settingsVersion) {
        mutableFloatStateOf(prefs.getFloat(PreferenceManager.KEY_FONT_ROUNDNESS, 0.0f))
    }

    var isFontAdjustmentsExpanded by remember { mutableStateOf(false) }
    var isDisplaySizeExpanded by remember { mutableStateOf(false) }

    val activeTransform = remember(fontHeightScale, fontWidthScale, fontOrientation) {
        val effectiveScaleX = if (fontHeightScale > 0.01f) fontWidthScale / fontHeightScale else fontWidthScale
        if (effectiveScaleX != 1.0f || fontOrientation != 0f) {
            TextGeometricTransform(
                scaleX = effectiveScaleX,
                skewX = -fontOrientation / 60f
            )
        } else {
            null
        }
    }

    val weightOffset = remember(fontWeightOverride) { (fontWeightOverride - 400f).roundToInt() }
    val previewHeadingWeight = remember(weightOffset) { FontWeight((FontWeight.Bold.weight + weightOffset).coerceIn(100, 900)) }
    val previewBodyWeight = remember(weightOffset) { FontWeight((FontWeight.Normal.weight + weightOffset).coerceIn(100, 900)) }
    val previewPrimaryWeight = remember(weightOffset) { FontWeight((FontWeight.SemiBold.weight + weightOffset).coerceIn(100, 900)) }

    // Selected font family for live preview
    val activePreviewFamily: FontFamily = remember(selectedFontId) {
        AppFontHelper.resolveFontFamily(selectedFontId)
    }

    // Info dialog state
    var inspectingFontItem by remember { mutableStateOf<AppFontItem?>(null) }

    // External font file picker
    val fontPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                try {
                    val fontFile = File(context.filesDir, "custom_font.ttf")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        fontFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    prefs.setString(PreferenceManager.KEY_CUSTOM_FONT_PATH, fontFile.absolutePath)
                    selectedFontId = fontFile.absolutePath
                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Custom font loaded"), Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("Failed to load font file: ${e.localizedMessage}"), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val customFile = remember(settingsVersion) {
        val file = File(context.filesDir, "custom_font.ttf")
        if (file.exists()) file else null
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Fonts",
                onBackClick = { navigator.navigateUp() }
            )
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Pinned Live Preview Container (locked from scrolling) ────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        top = padding.calculateTopPadding() + 12.dp,
                        end = 16.dp,
                        bottom = 8.dp
                    )
            ) {
                RivoAnimatedSection(delayMs = 0L) {
                    Card(
                        shape = RoundedCornerShape(LocalCardCornerRadius.current),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Header row with chip
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.FontDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = AppFontHelper.getFontDisplayName(selectedFontId),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Live Preview"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Preview Heading
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("The quick brown fox jumps over the lazy dog."),
                            fontFamily = activePreviewFamily,
                            fontSize = (19 * fontSizeScale * fontHeightScale).sp,
                            fontWeight = previewHeadingWeight,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = (26 * fontSizeScale * fontHeightScale).sp,
                            style = LocalTextStyle.current.copy(textGeometricTransform = activeTransform),
                            modifier = Modifier.fontCornerRoundingEffect(fontRoundness)
                        )

                        // Preview Body Paragraph
                        Surface(
                            shape = RoundedCornerShape(LocalCardCornerRadius.current.coerceAtMost(22.dp)),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr("Sphinx of black quartz, judge my vow. Ever Dialer pairs Material You expressive typography with dynamic color theming across all screens."),
                                    fontFamily = activePreviewFamily,
                                    fontSize = (14 * fontSizeScale * fontHeightScale).sp,
                                    fontWeight = previewBodyWeight,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = (21 * fontSizeScale * fontHeightScale).sp,
                                    style = LocalTextStyle.current.copy(textGeometricTransform = activeTransform),
                                    modifier = Modifier.fontCornerRoundingEffect(fontRoundness)
                                )
                                Text(
                                    text = "+1 (555) 019-2834 • 0123456789",
                                    fontFamily = activePreviewFamily,
                                    fontSize = (15 * fontSizeScale * fontHeightScale).sp,
                                    fontWeight = previewPrimaryWeight,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.5.sp,
                                    lineHeight = (22 * fontSizeScale * fontHeightScale).sp,
                                    style = LocalTextStyle.current.copy(textGeometricTransform = activeTransform),
                                    modifier = Modifier.fontCornerRoundingEffect(fontRoundness)
                                )
                            }
                        }
                    }
                }
            }
            }

            // ── Scrollable Font Controls & Font List ─────────────────────────────
            val scrollState = rememberScrollState()
            com.coolappstore.everdialer.by.svhp.view.components.ProvideRivoVerticalScroll(scrollState) { scrollModifier ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .then(scrollModifier)
                    .padding(
                        start = 16.dp,
                        top = 8.dp,
                        end = 16.dp,
                        bottom = 24.dp + navBarBottom
                    ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)

                RivoAnimatedSection(delayMs = 0L) {
                    Card(
                        shape = RoundedCornerShape(LocalCardCornerRadius.current),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // ── Font Adjustments (Height, Width, Weight, Orientation, Corner Rounding) ─
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isFontAdjustmentsExpanded = !isFontAdjustmentsExpanded }
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Font Adjustments"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!isFontAdjustmentsExpanded) {
                                        Text(
                                            "Height ${(fontHeightScale * 100).roundToInt()}%, Width ${(fontWidthScale * 100).roundToInt()}%, Weight ${fontWeightOverride.roundToInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            fontHeightScale = 1.0f
                                            fontWidthScale = 1.0f
                                            fontWeightOverride = 400f
                                            fontOrientation = 0f
                                            fontRoundness = 0.0f
                                            prefs.setFloat(PreferenceManager.KEY_FONT_HEIGHT_SCALE, 1.0f)
                                            prefs.setFloat(PreferenceManager.KEY_FONT_WIDTH_SCALE, 1.0f)
                                            prefs.setFloat(PreferenceManager.KEY_FONT_WEIGHT_OVERRIDE, 400f)
                                            prefs.setFloat(PreferenceManager.KEY_FONT_ORIENTATION, 0f)
                                            prefs.setFloat(PreferenceManager.KEY_FONT_ROUNDNESS, 0.0f)
                                        },
                                        modifier = Modifier.size(28.dp),
                                        shape = CircleShape,
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Icon(
                                            Icons.Default.Refresh,
                                            contentDescription = "Reset adjustments",
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { isFontAdjustmentsExpanded = !isFontAdjustmentsExpanded },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFontAdjustmentsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = if (isFontAdjustmentsExpanded) "Collapse" else "Expand",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isFontAdjustmentsExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                                    // Height Slider
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Height"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(fontHeightScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontHeightScale,
                                        onValueChange = { fontHeightScale = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_FONT_HEIGHT_SCALE, fontHeightScale)
                                        },
                                        valueRange = 0.70f..1.50f,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Width Slider
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Width"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(fontWidthScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontWidthScale,
                                        onValueChange = { fontWidthScale = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_FONT_WIDTH_SCALE, fontWidthScale)
                                        },
                                        valueRange = 0.70f..1.50f,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Weight Slider
                                    val weightLabel = when (fontWeightOverride.roundToInt()) {
                                        in 100..150 -> "Thin (100)"
                                        in 151..250 -> "Extra Light (200)"
                                        in 251..350 -> "Light (300)"
                                        in 351..450 -> "Normal (400)"
                                        in 451..550 -> "Medium (500)"
                                        in 551..650 -> "Semi Bold (600)"
                                        in 651..750 -> "Bold (700)"
                                        in 751..850 -> "Extra Bold (800)"
                                        else -> "Black (900)"
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Weight"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            weightLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontWeightOverride,
                                        onValueChange = { fontWeightOverride = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_FONT_WEIGHT_OVERRIDE, fontWeightOverride)
                                        },
                                        valueRange = 100f..900f,
                                        steps = 7,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Orientation Slider
                                    val orientationDeg = fontOrientation.roundToInt()
                                    val orientationLabel = when {
                                        orientationDeg == 0 -> "0° (Upright)"
                                        orientationDeg > 0 -> "+${orientationDeg}° (Italic)"
                                        else -> "${orientationDeg}° (Reverse)"
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Orientation"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            orientationLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontOrientation,
                                        onValueChange = { fontOrientation = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_FONT_ORIENTATION, fontOrientation)
                                        },
                                        valueRange = -30f..30f,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Font Corner Rounding Slider
                                    val fontRoundPercent = (fontRoundness * 100).roundToInt()
                                    val fontRoundLabel = when {
                                        fontRoundPercent == 0 -> "0% (Sharp)"
                                        fontRoundPercent >= 75 -> "$fontRoundPercent% (Curved)"
                                        else -> "$fontRoundPercent% (Rounded)"
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Font Corner Rounding"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                com.coolappstore.everdialer.by.svhp.controller.util.tr("Round sharp corners in font letters"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            fontRoundLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontRoundness,
                                        onValueChange = { fontRoundness = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_FONT_ROUNDNESS, fontRoundness)
                                        },
                                        valueRange = 0f..1f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )

                        // ── Display & Font Scaling Sliders ─────────────────────────
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isDisplaySizeExpanded = !isDisplaySizeExpanded }
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Display & Font Size"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!isDisplaySizeExpanded) {
                                        Text(
                                            "Display ${(displayScale * 100).roundToInt()}%, Font ${(fontSizeScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            displayScale = 1.0f
                                            fontSizeScale = 1.0f
                                            prefs.setFloat(PreferenceManager.KEY_DISPLAY_SCALE, 1.0f)
                                            prefs.setFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, 1.0f)
                                        },
                                        modifier = Modifier.size(28.dp),
                                        shape = CircleShape,
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    ) {
                                        Icon(
                                            Icons.Default.Refresh,
                                            contentDescription = "Reset scale",
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { isDisplaySizeExpanded = !isDisplaySizeExpanded },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isDisplaySizeExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                            contentDescription = if (isDisplaySizeExpanded) "Collapse" else "Expand",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isDisplaySizeExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                                    // Display Scaling Slider
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Display Scaling"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(displayScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = displayScale,
                                        onValueChange = { displayScale = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_DISPLAY_SCALE, displayScale)
                                        },
                                        valueRange = 0.70f..1.40f,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    // Font Size Slider
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            com.coolappstore.everdialer.by.svhp.controller.util.tr("Font Size"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            "${(fontSizeScale * 100).roundToInt()}%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    RivoSlider(
                                        value = fontSizeScale,
                                        onValueChange = { fontSizeScale = it },
                                        onValueChangeFinished = {
                                            prefs.setFloat(PreferenceManager.KEY_CUSTOM_FONT_SIZE, fontSizeScale)
                                        },
                                        valueRange = 0.70f..1.40f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Custom Font File (.ttf) Section (Placed Above Fonts) ───────────
            RivoAnimatedSection(delayMs = 40L) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RivoSectionHeader(title = "Custom Font File")

                    val isCustomFileActive = customFile != null && selectedFontId == customFile.absolutePath
                    val isProLocked = com.coolappstore.everdialer.by.svhp.view.components.rememberIsProLocked()

                    com.coolappstore.everdialer.by.svhp.view.components.ProLockedContainer(
                        isLocked = isProLocked,
                        onLockedClick = {
                            navigator.navigate(com.ramcosta.composedestinations.generated.destinations.UnlockFeaturesScreenDestination())
                        }
                    ) {
                        RivoExpressiveCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isCustomFileActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { fontPickerLauncher.launch("font/ttf") },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(
                                        Icons.Default.FolderOpen,
                                        contentDescription = "Pick .ttf file",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            if (customFile != null) {
                                                selectedFontId = customFile.absolutePath
                                                prefs.setString(PreferenceManager.KEY_CUSTOM_FONT_PATH, customFile.absolutePath)
                                            } else {
                                                fontPickerLauncher.launch("font/ttf")
                                            }
                                        }
                                ) {
                                    Text(
                                        text = if (customFile != null) com.coolappstore.everdialer.by.svhp.controller.util.tr("Imported Font (${customFile.name})") else com.coolappstore.everdialer.by.svhp.controller.util.tr("Pick external .ttf file"),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isCustomFileActive) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCustomFileActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (customFile != null) "Tap to activate or replace" else "Load any TrueType font from device storage"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (customFile != null) {
                                    IconButton(
                                        onClick = {
                                            customFile.delete()
                                            selectedFontId = AppFontConstants.FONT_ID_SYSTEM
                                            prefs.setString(PreferenceManager.KEY_CUSTOM_FONT_PATH, null)
                                        },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete imported font",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }

                                    RadioButton(
                                        selected = isCustomFileActive,
                                        onClick = {
                                            selectedFontId = customFile.absolutePath
                                            prefs.setString(PreferenceManager.KEY_CUSTOM_FONT_PATH, customFile.absolutePath)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Categorized Built-in Fonts Sections ─────────────────────────────
            val fontCategories = remember { BuiltInAppFonts.groupBy { it.category }.entries.toList() }
            fontCategories.forEachIndexed { catIndex, (category, fontsInCategory) ->
                RivoAnimatedSection(delayMs = (80L + catIndex * 20L).coerceAtMost(180L)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RivoSectionHeader(title = category)

                        RivoExpressiveCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                fontsInCategory.forEachIndexed { index, fontItem ->
                                    val isSelected = (selectedFontId == fontItem.id) ||
                                            (fontItem.id == AppFontConstants.FONT_ID_SYSTEM &&
                                                    (selectedFontId.isEmpty() || selectedFontId == "system" || (selectedFontId.startsWith("/") && !File(selectedFontId).exists())))

                                    val targetBg = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    } else {
                                        Color.Transparent
                                    }
                                    val animatedBg by animateColorAsState(targetBg, label = "fontItemBg")

                                    val selectFont = {
                                        selectedFontId = fontItem.id
                                        val pathToSave = if (fontItem.id == AppFontConstants.FONT_ID_SYSTEM) {
                                            null
                                        } else {
                                            fontItem.id
                                        }
                                        prefs.setString(PreferenceManager.KEY_CUSTOM_FONT_PATH, pathToSave)
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(animatedBg)
                                            .clickable(onClick = selectFont)
                                            .padding(horizontal = 8.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { inspectingFontItem = fontItem },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = "About & License for ${fontItem.name}",
                                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = fontItem.name,
                                                fontFamily = fontItem.fontFamily,
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${fontItem.styleTag} • ${fontItem.designer.split(",").firstOrNull() ?: fontItem.designer}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Spacer(Modifier.width(8.dp))

                                        RadioButton(
                                            selected = isSelected,
                                            onClick = selectFont
                                        )
                                    }

                                    if (index < fontsInCategory.size - 1) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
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

    // ── Font Info & License Dialog ───────────────────────────────────────────
    inspectingFontItem?.let { fontItem ->
        FontInfoLicenseDialog(
            fontItem = fontItem,
            onDismiss = { inspectingFontItem = null }
        )
    }
}

@Composable
fun FontInfoLicenseDialog(
    fontItem: AppFontItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showFullLicense by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = fontItem.name,
                        fontFamily = fontItem.fontFamily,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(
                        text = fontItem.styleTag,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Designer info
                Column {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("DESIGNER"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = fontItem.designer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // About section
                Column {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr("ABOUT"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = fontItem.about,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                // Upstream link
                if (fontItem.upstreamUrl.isNotEmpty() && fontItem.upstreamUrl.startsWith("http")) {
                    FilledTonalButton(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fontItem.upstreamUrl))
                                context.startActivity(intent)
                            } catch (_: Exception) {}
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("View on Google Fonts / Project"))
                    }
                }

                // License Section
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = com.coolappstore.everdialer.by.svhp.controller.util.tr("LICENSE"),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(
                            onClick = { showFullLicense = !showFullLicense },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = com.coolappstore.everdialer.by.svhp.controller.util.tr(if (showFullLicense) "Hide text" else "Show license text"),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Text(
                        text = fontItem.copyrightNotice,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = fontItem.licenseName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    AnimatedVisibility(visible = showFullLicense) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Font License", fontItem.licenseText))
                                            Toast.makeText(context, com.coolappstore.everdialer.by.svhp.controller.util.AppStrings.t("License copied to clipboard"), Toast.LENGTH_SHORT).show()
                                        },
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Copy"), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(
                                    text = fontItem.licenseText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = onDismiss,
                shape = CircleShape
            ) {
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Close"))
            }
        }
    )
}
