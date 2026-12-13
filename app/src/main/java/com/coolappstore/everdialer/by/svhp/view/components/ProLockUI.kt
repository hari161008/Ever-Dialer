package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.theme.isMaterialExpressive

/**
 * Returns `true` when the current Play build user has not unlocked Pro (neither purchased nor in active trial).
 * Always returns `false` on F-Droid and GitHub builds.
 */
@Composable
fun rememberIsProLocked(): Boolean {
    if (!AppFeatures.isPlayStore) return false
    val context = LocalContext.current
    val unlocked by AppFeatures.observeProUnlocked(context).collectAsState()
    return !unlocked
}

@Composable
fun proCardShape(): RoundedCornerShape {
    val isExpressive = isMaterialExpressive()
    return RoundedCornerShape(if (isExpressive) 28.dp else LocalCardCornerRadius.current)
}

@Composable
fun proRowShape(): RoundedCornerShape =
    RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (16f / 28f)).dp)

@Composable
fun proDialogItemShape(): RoundedCornerShape =
    RoundedCornerShape((LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (12f / 28f)).dp)

/**
 * Wraps any card, row, or dialog option container so that when [isLocked] is `true`,
 * its contents are greyed out, child clicks are intercepted to invoke [onLockedClick],
 * and a lock badge appears at the top-right corner.
 */
@Composable
fun ProLockedContainer(
    isLocked: Boolean,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = proCardShape(),
    badgePadding: PaddingValues = PaddingValues(top = 8.dp, end = 8.dp),
    badgeSize: Dp = 24.dp,
    badgeIconSize: Dp = 14.dp,
    content: @Composable () -> Unit
) {
    if (!isLocked) {
        Box(modifier = modifier) {
            content()
        }
        return
    }
    Box(
        modifier = modifier.clip(shape)
    ) {
        Box(modifier = Modifier.alpha(0.42f)) {
            content()
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = onLockedClick
                )
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.94f),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            shadowElevation = 1.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(badgePadding)
                .size(badgeSize)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = tr("Locked"),
                    modifier = Modifier.size(badgeIconSize)
                )
            }
        }
    }
}
