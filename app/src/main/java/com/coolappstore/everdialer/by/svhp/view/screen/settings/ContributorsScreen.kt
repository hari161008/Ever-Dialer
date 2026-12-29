package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContributorsScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    var modiprincekrExpanded by remember { mutableStateOf(false) }
    var alaataheriExpanded by remember { mutableStateOf(false) }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar(
                title = "Contributors",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, top = padding.calculateTopPadding() + 16.dp, end = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)
            }

            item {
                com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem {
                    ContributorCard(
                        handle = "@modiprincekr",
                        supporting = "Co-Developer • UI/UX Architect",
                        iconContainerColor = Color(0xFF7C4DFF),
                        expanded = modiprincekrExpanded,
                        onToggleExpand = { modiprincekrExpanded = !modiprincekrExpanded },
                        socialLinks = listOf(
                            ContributorSocialLink("Instagram", Icons.Rounded.CameraAlt, "https://instagram.com/modiprincekr"),
                            ContributorSocialLink("Telegram", Icons.AutoMirrored.Rounded.Send, "https://t.me/modiprincekr"),
                            ContributorSocialLink("GitHub", Icons.Rounded.Code, "https://github.com/modiprincekr-07")
                        )
                    )
                }
            }

            item {
                com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem {
                    ContributorCard(
                        handle = "@Alaataheri",
                        supporting = "Contributor",
                        iconContainerColor = Color(0xFF7C4DFF),
                        expanded = alaataheriExpanded,
                        onToggleExpand = { alaataheriExpanded = !alaataheriExpanded },
                        socialLinks = listOf(
                            ContributorSocialLink("Telegram", Icons.AutoMirrored.Rounded.Send, "https://t.me/Alaataheri")
                        )
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

private data class ContributorSocialLink(
    val label: String,
    val icon: ImageVector,
    val url: String
)

@Composable
private fun ContributorCard(
    handle: String,
    supporting: String? = null,
    iconContainerColor: Color,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    socialLinks: List<ContributorSocialLink>
) {
    RivoExpressiveCard {
        RivoListItem(
            headline = handle,
            supporting = supporting,
            leadingIcon = Icons.Outlined.Code,
            iconContainerColor = iconContainerColor,
            trailingIcon = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            trailingIconTint = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onToggleExpand
        )

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(160)),
            exit = shrinkVertically(animationSpec = tween(150, easing = FastOutLinearInEasing)) + fadeOut(animationSpec = tween(110))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                socialLinks.forEach { link ->
                    SocialPlatformPill(
                        label = link.label,
                        icon = link.icon,
                        url = link.url,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialPlatformPill(
    label: String,
    icon: ImageVector,
    url: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        onClick = {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        },
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.height(38.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
        }
    }
}
