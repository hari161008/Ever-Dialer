package com.coolappstore.everdialer.by.svhp.view.components

import android.content.res.Configuration
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.coolappstore.everdialer.by.svhp.view.theme.ProvideScaledDensity
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.createBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
// painterResource() cannot load the launcher mipmap because on API 26+ it's an AdaptiveIconDrawable
// (<adaptive-icon> XML), which is neither a VectorDrawable nor a rasterized PNG/WEBP — it throws
// IllegalArgumentException and crashes. Rendering the resolved application icon Drawable onto a
// Bitmap works for any icon type, adaptive or not.
@Composable
private fun rememberAppIconPainter(): BitmapPainter {
    val context = LocalContext.current
    return remember {
        val drawable = context.packageManager.getApplicationIcon(context.packageName)
        val width = drawable.intrinsicWidth.coerceAtLeast(1)
        val height = drawable.intrinsicHeight.coerceAtLeast(1)
        val bitmap = createBitmap(width, height)
        val canvas = android.graphics.Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        BitmapPainter(bitmap.asImageBitmap())
    }
}

// ─── Shared pop-in wrapper ────────────────────────────────────────────────────

@Composable
private fun LaunchDialogSurface(
    onDismissRequest: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.82f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ldScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "ldAlpha"
    )

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    ProvideScaledDensity {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = !isLandscape
            )
        ) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .then(
                        if (isLandscape) Modifier.widthIn(max = 520.dp).padding(horizontal = 24.dp, vertical = 12.dp)
                        else Modifier
                    )
                    .fillMaxWidth()
                    .scale(scale)
                    .alpha(alpha)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            }
        }
    }
}

// ─── Solid banner with app icon ───────────────────────────────────────────────

@Composable
private fun DialogBanner(
    title: String,
    subtitle: String,
    headerContent: (@Composable BoxScope.() -> Unit)? = null
) {
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (isLandscape) 96.dp else 170.dp)
            .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        headerContent?.invoke(this)

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = rememberAppIconPainter(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // App icon
                Image(
                    painter = rememberAppIconPainter(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
        }
    }
}

// ─── Android 14 Restricted Settings Dialog ───────────────────────────────────

@Composable
fun Android14WelcomeDialog(
    onAppInfo: () -> Unit,
    onContinue: () -> Unit
) {
    LaunchDialogSurface {
        DialogBanner(
            title = "Welcome to Ever Dialer",
            subtitle = "One-time setup required"
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp).padding(top = 1.dp)
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Android 14+ requires \"Allow restricted settings\" to set this as default dialer when installed outside Play Store."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        lineHeight = 18.sp
                    )
                }
            }

            StepRow(number = "1", icon = Icons.Default.TouchApp,     text = "Long-press Ever Dialer icon → tap App info")
            StepRow(number = "2", icon = Icons.Default.MoreVert,     text = "Tap the ⋮ menu (top-right corner)")
            StepRow(number = "3", icon = Icons.Default.LockOpen,     text = "Tap \"Allow restricted settings\"")
            StepRow(number = "4", icon = Icons.Default.Celebration,  text = "Return here and set as default dialer. Enjoy!")

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onAppInfo,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("App Info")) }

                Button(
                    onClick = onContinue,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Continue")) }
            }
        }
    }
}

@Composable
fun FullScreenIntentDialog(
    onEnable: () -> Unit,
    onSkip: () -> Unit
) {
    LaunchDialogSurface {
        DialogBanner(
            title = "One More Step",
            subtitle = "Enable full-screen incoming calls"
        )

        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp).padding(top = 1.dp)
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Android disables full-screen notifications for new apps by default. Without it, the incoming call screen won't show when your phone is locked."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        lineHeight = 18.sp
                    )
                }
            }

            StepRow(number = "1", icon = Icons.Default.TouchApp,    text = "Tap \"Enable\" below to open system settings")
            StepRow(number = "2", icon = Icons.Default.ToggleOn,    text = "Turn on \"Allow full screen notifications\"")
            StepRow(number = "3", icon = Icons.Default.Celebration, text = "Return here — incoming calls will now show full-screen")

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onSkip,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Later")) }

                Button(
                    onClick = onEnable,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) { Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Enable")) }
            }
        }
    }
}

@Composable
private fun StepRow(number: String, icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(
            com.coolappstore.everdialer.by.svhp.controller.util.tr(text),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            lineHeight = 17.sp
        )
    }
}

// ─── Telegram Join Dialog ─────────────────────────────────────────────────────

@Composable
fun TelegramJoinDialog(
    onJoin: () -> Unit,
    onSkip: () -> Unit
) {
    TelegramPromptDialog(
        title = "Join the Group",
        subtitle = "Stay connected with the community",
        body = "Support the developer by joining the Telegram group. It's the best way to stay connected, request features, and get help.",
        joinButtonText = "Join Group",
        onJoin = onJoin,
        onSkip = onSkip
    )
}

@Composable
fun TelegramChannelDialog(
    onJoin: () -> Unit,
    onSkip: () -> Unit
) {
    TelegramPromptDialog(
        title = "Join the Channel",
        subtitle = "Announcements & new releases",
        body = "We have created a new Telegram channel, please join this channel for announcements.",
        joinButtonText = "Join Channel",
        onJoin = onJoin,
        onSkip = onSkip
    )
}

@Composable
private fun TelegramPromptDialog(
    title: String,
    subtitle: String,
    body: String,
    joinButtonText: String,
    onJoin: () -> Unit,
    onSkip: () -> Unit
) {
    LaunchDialogSurface {
        // Solid banner — pills sit inside top area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            // Pills row at top
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Updates", "Support", "Features").forEach { label ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                    ) {
                        Text(
                            com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Centred icon + title
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = rememberAppIconPainter(),
                    contentDescription = null,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    com.coolappstore.everdialer.by.svhp.controller.util.tr(subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                )
            }
        }

        // Body
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                com.coolappstore.everdialer.by.svhp.controller.util.tr(body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            // Feature chips — wraps to a second line instead of squishing when there isn't enough width
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FeatureChip(icon = Icons.Outlined.Announcement, label = "Announcements")
                FeatureChip(icon = Icons.Outlined.BugReport,    label = "Bug Fixes")
                FeatureChip(icon = Icons.Outlined.Star,         label = "Rate")
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Outlined.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Links also available in Settings → About"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onJoin,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50)
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr(joinButtonText), fontWeight = FontWeight.Bold)
            }

            TextButton(
                onClick = onSkip,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Maybe Later"), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun FeatureChip(icon: ImageVector, label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                com.coolappstore.everdialer.by.svhp.controller.util.tr(label),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

// ─── Donate Dialog ────────────────────────────────────────────────────────────

@Composable
fun DonateDialog(
    initialWaitSeconds: Int = 10,
    onDonate: () -> Unit,
    onLater: () -> Unit
) {
    var secondsRemaining by remember(initialWaitSeconds) { mutableIntStateOf(initialWaitSeconds) }

    LaunchedEffect(initialWaitSeconds) {
        while (secondsRemaining > 0) {
            delay(1000L)
            secondsRemaining--
        }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    LaunchDialogSurface {
        DialogBanner(
            title = "Support Ever Dialer",
            subtitle = "Open Source Project"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = if (isLandscape) 14.dp else 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        com.coolappstore.everdialer.by.svhp.controller.util.tr("Donate to this open source project using \"UPI, Buy me a coffee or GitHub Sponsor\""),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        lineHeight = 20.sp
                    )
                }
            }

            Text(
                com.coolappstore.everdialer.by.svhp.controller.util.tr("Your contribution helps keep Ever Dialer completely free, privacy-friendly, and actively maintained."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onLater,
                    enabled = secondsRemaining == 0,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) {
                    val laterText = com.coolappstore.everdialer.by.svhp.controller.util.tr("Later")
                    Text(
                        if (secondsRemaining > 0) "$laterText (${secondsRemaining}s)" else laterText,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onDonate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Donate"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DonateOptionDialog(
    title: String = "Donate",
    description: String = "Choose how you'd like to open the donation page:",
    icon: ImageVector = Icons.Default.Favorite,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onDismiss: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenInApp: () -> Unit
) {
    ProvideScaledDensity {
        AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            title = {
                Text(
                    text = com.coolappstore.everdialer.by.svhp.controller.util.tr(title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = com.coolappstore.everdialer.by.svhp.controller.util.tr(description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(6.dp)) {
                            RivoListItem(
                                headline = "Open in Phone Browser",
                                supporting = "Use Chrome, Firefox or default browser",
                                leadingIcon = Icons.Outlined.OpenInBrowser,
                                iconContainerColor = Color(0xFF2196F3),
                                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = onOpenBrowser
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                            RivoListItem(
                                headline = "Open in App",
                                supporting = "In-app web view with floating controls",
                                leadingIcon = Icons.Outlined.PhoneAndroid,
                                iconContainerColor = Color(0xFF673AB7),
                                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                onClick = onOpenInApp
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(com.coolappstore.everdialer.by.svhp.controller.util.tr("Cancel"), fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}


