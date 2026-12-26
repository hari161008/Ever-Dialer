package com.ghostmode.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ghostmode.app.R
import com.ghostmode.app.ui.theme.MonoStyle
import kotlinx.coroutines.launch

val LocalGhostCornerRadius = compositionLocalOf<Dp> { 24.dp }

data class GhostIconStyle(
    val solidIcons: Boolean = false,
    val solidIconsDynamic: Boolean = false,
    val solidBright: Boolean = false,
    val iconSizeScale: Float = 1f,
    val iconBgShapeScale: Float = 1f,
    val shapeResolver: ((key: String, defaultShape: Shape) -> Shape)? = null
)

val LocalGhostIconStyle = compositionLocalOf { GhostIconStyle() }
val ScreenPadding = 16.dp

/** Clean card surface color: bright in light mode, elevated container in dark mode, with no outline. */
@Composable
fun ghostCardColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (scheme.surface.luminance() >= 0.5f) {
        scheme.surfaceContainerLowest
    } else {
        scheme.surfaceContainerLow
    }
}

/** Smooth M3-Expressive scalloped/cookie badge shape with [lobes] rounded waves. */
fun scallopedShape(lobes: Int = 12, amplitudeFraction: Float = 0.062f): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = minOf(cx, cy)
    val baseR = maxR * (1f - amplitudeFraction)
    val amp = maxR * amplitudeFraction
    val steps = lobes * 12
    for (i in 0 until steps) {
        val angle = (2.0 * PI * i) / steps
        val r = baseR + amp * cos(lobes * angle).toFloat()
        val x = cx + r * cos(angle).toFloat()
        val y = cy + r * sin(angle).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Soft clover / puffy polygon blob shape (great for expressive icon action buttons). */
fun cloverBlobShape(lobes: Int = 3, amplitudeFraction: Float = 0.14f, rotationDeg: Float = -90f): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = minOf(cx, cy)
    val baseR = maxR * (1f - amplitudeFraction)
    val amp = maxR * amplitudeFraction
    val rotRad = Math.toRadians(rotationDeg.toDouble())
    val steps = lobes * 24
    for (i in 0 until steps) {
        val theta = (2.0 * PI * i) / steps
        val r = baseR + amp * cos(lobes * (theta - rotRad)).toFloat()
        val x = cx + r * cos(theta).toFloat()
        val y = cy + r * sin(theta).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Rounded rectangle with gentle wavy top and bottom edges (M3 Expressive wavy card/pill). */
fun wavyEdgeShape(waves: Int = 7, amplitudePx: Float = 7f, cornerRadiusPx: Float = 56f): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = minOf(cornerRadiusPx, w / 2f, h / 2f)
    val amp = minOf(amplitudePx, h * 0.12f)
    val flatW = (w - 2f * r).coerceAtLeast(1f)
    val samples = (waves * 10).coerceAtLeast(24)

    moveTo(r, amp)
    // Top wavy edge (left -> right)
    for (i in 0..samples) {
        val t = i.toFloat() / samples
        val x = r + flatW * t
        val y = amp * (1f - cos(2.0 * PI * waves * t).toFloat()) * 0.5f
        lineTo(x, y)
    }
    // Top-right corner to bottom-right corner
    quadraticTo(w, 0f, w, r)
    lineTo(w, h - r)
    quadraticTo(w, h, w - r, h - amp)
    // Bottom wavy edge (right -> left)
    for (i in samples downTo 0) {
        val t = i.toFloat() / samples
        val x = r + flatW * t
        val y = h - amp * (1f - cos(2.0 * PI * waves * t).toFloat()) * 0.5f
        lineTo(x, y)
    }
    // Bottom-left corner to top-left corner
    quadraticTo(0f, h, 0f, h - r)
    lineTo(0f, r)
    quadraticTo(0f, 0f, r, amp)
    close()
}

/** Expressive asymmetric teardrop/leaf shape for secondary action pills. */
fun teardropShape(): Shape = RoundedCornerShape(topStart = 18.dp, topEnd = 6.dp, bottomStart = 18.dp, bottomEnd = 18.dp)

/** Expressive rounded container matching Ever Dialer's RivoExpressiveCard, without borders or outlines. */
@Composable
fun GhostCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = ghostCardColor(),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(LocalGhostCornerRadius.current)
    if (onClick != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            tonalElevation = 0.dp,
            onClick = onClick
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = color,
            tonalElevation = 0.dp
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    dotColor: Color? = null
) {
    Row(
        modifier = modifier.padding(start = 6.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = text.uppercase(LocalConfiguration.current.locales[0]),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

/** Expressive rounded-square or custom-shape tinted badge behind an icon. */
@Composable
fun IconBadge(
    icon: ImageVector,
    tint: Color = MaterialTheme.colorScheme.primary,
    container: Color = tint.copy(alpha = 0.14f),
    size: Int = 40,
    shape: Shape = RoundedCornerShape(12.dp)
) {
    val iconStyle = LocalGhostIconStyle.current
    val resolvedShape = iconStyle.shapeResolver?.invoke(icon.name, shape) ?: shape
    val (resolvedContainer, resolvedTint) = if (iconStyle.solidIcons) {
        if (iconStyle.solidIconsDynamic) {
            if (iconStyle.solidBright) {
                MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
            }
        } else {
            val fg = if (tint.luminance() > 0.45f) Color(0xFF1C1B1F) else Color.White
            tint to fg
        }
    } else {
        container to tint
    }
    val boxSize = (size * iconStyle.iconBgShapeScale).dp
    val iconSize = (size * 0.55f * iconStyle.iconSizeScale).dp
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(resolvedShape)
            .background(resolvedContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = resolvedTint, modifier = Modifier.size(iconSize))
    }
}

/** One row of a settings group: expressive icon badge, title, optional summary and a trailing element. */
@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    summary: String? = null,
    onClick: (() -> Unit)? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    trailing: @Composable (RowScope.() -> Unit)? = if (onClick != null) {
        { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
    } else null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(icon, tint = iconTint, size = 40)
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (summary != null) {
                Text(
                    summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun SwitchRow(
    icon: ImageVector,
    title: String,
    summary: String?,
    checked: Boolean,
    enabled: Boolean = true,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onCheckedChange: (Boolean) -> Unit
) {
    SettingsRow(
        icon = icon,
        title = title,
        summary = summary,
        iconTint = iconTint,
        onClick = if (enabled) ({ onCheckedChange(!checked) }) else null,
        trailing = { Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled) }
    )
}

/** A group of [SettingsRow]s on one expressive card, without borders or outlines. */
@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(LocalGhostCornerRadius.current),
        color = ghostCardColor(),
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp), content = content)
    }
}

/** Colored call-to-action card for things that need the user's attention. */
@Composable
fun AlertCard(
    icon: ImageVector,
    title: String,
    text: String,
    container: Color,
    content: Color,
    // Null leaves out the button row, so a card without buttons has no empty gap at the bottom.
    actions: (@Composable RowScope.() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(LocalGhostCornerRadius.current),
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(text, style = MaterialTheme.typography.bodyMedium, color = content.copy(alpha = 0.85f))
                }
            }
            if (actions != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    content = actions
                )
            }
        }
    }
}

/** Small rounded label with a colored dot. */
@Composable
fun StatusPill(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape: Shape = CircleShape
) {
    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor))
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun InfoChip(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
    spokenText: String? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    shape: Shape = CircleShape
) {
    Row(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = contentColor)
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.spokenAs(spokenText)
        )
    }
}

/** Makes a screen reader say [text] instead of what is shown, e.g. to add what an icon says. No change if `null`. */
fun Modifier.spokenAs(text: String?): Modifier = if (text == null) this else semantics { contentDescription = text }

/** Selectable monospace block for shell commands and outputs. */
@Composable
fun CodeBlock(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                SelectionContainer {
                    Text(
                        text,
                        style = MonoStyle.copy(textDirection = TextDirection.Ltr),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior,
    actions: @Composable RowScope.() -> Unit = {}
) {
    LargeTopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
            }
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
        colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    )
}

@Composable
fun VerticalSpace(height: Int) = Spacer(Modifier.height(height.dp))

/** Copies [text] to the clipboard (Compose 1.8 suspend clipboard API). */
@Composable
fun rememberCopyToClipboard(): (String) -> Unit {
    val clipboard = androidx.compose.ui.platform.LocalClipboard.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    return { text ->
        scope.launch {
            clipboard.setClipEntry(
                androidx.compose.ui.platform.ClipEntry(android.content.ClipData.newPlainText("Ghost Mode", text))
            )
        }
    }
}
