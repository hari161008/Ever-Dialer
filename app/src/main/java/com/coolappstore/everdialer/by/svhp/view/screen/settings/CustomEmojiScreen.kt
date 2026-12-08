package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import com.coolappstore.everdialer.by.svhp.view.components.LocalCardCornerRadius
import com.coolappstore.everdialer.by.svhp.view.components.RivoAnimatedSection
import com.coolappstore.everdialer.by.svhp.view.components.RivoExpressiveCard
import com.coolappstore.everdialer.by.svhp.view.components.RivoSectionHeader
import com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint
import com.coolappstore.everdialer.by.svhp.view.theme.ExpandingScreenContainer
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun CustomEmojiScreen(
    navigator: DestinationsNavigator
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs: PreferenceManager = koinInject()
    val settingsVer by prefs.settingsChanged.collectAsState()

    var activePackName by remember(settingsVer) {
        mutableStateOf(CustomEmojiPackManager.getActivePackName(prefs))
    }
    val customEmojiFontFamily = remember(settingsVer) {
        CustomEmojiPackManager.getCustomEmojiFontFamily(prefs)
    }
    val customImageMap = remember(settingsVer) {
        CustomEmojiPackManager.getImageEmojiMap(prefs)
    }
    val customPackEntries = remember(settingsVer) {
        CustomEmojiPackManager.loadCustomPackEntries(prefs)
    }
    val inlineEmojiContent = remember(customImageMap) {
        CustomEmojiPackManager.buildEmojiInlineContent(customImageMap)
    }

    val emojiPackPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val res = CustomEmojiPackManager.importEmojiPack(context, prefs, uri)
                withContext(Dispatchers.Main) {
                    when (res) {
                        is CustomEmojiPackManager.ImportResult.Success -> {
                            activePackName = res.displayName
                            Toast.makeText(
                                context,
                                AppStrings.t("Custom emoji pack loaded"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        is CustomEmojiPackManager.ImportResult.Failure -> {
                            Toast.makeText(
                                context,
                                AppStrings.t("Unsupported or invalid emoji pack file"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            }
        }
    }

    ExpandingScreenContainer(onClose = { navigator.navigateUp() }) { closeWithAnimation ->
        RivoSettingsScaffold(
            modifier = Modifier.settingsMotionBlur(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                SettingsPillTopAppBar(
                    title = "Emojis",
                    onBackClick = { closeWithAnimation() }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface
        ) { padding ->
            val navBarBottom = maxOf(
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
                padding.calculateBottomPadding()
            )

            Column(modifier = Modifier.fillMaxSize()) {
                // ── Pinned Live Preview Container (locked from scrolling) ──────────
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
                                                Icons.Outlined.EmojiEmotions,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = activePackName ?: tr("System Default"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = tr("Live Preview"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                val heroSample = remember(customEmojiFontFamily, customImageMap) {
                                    buildAnnotatedString {
                                        CustomEmojiPackManager.appendTextWithCustomEmojis(
                                            this,
                                            "😀 🎉 ❤️ ✨ 🔥 🚀",
                                            customEmojiFontFamily,
                                            customImageMap
                                        )
                                    }
                                }
                                Text(
                                    text = heroSample,
                                    inlineContent = inlineEmojiContent,
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Surface(
                                    shape = RoundedCornerShape(LocalCardCornerRadius.current.coerceAtMost(22.dp)),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val bodySampleText1 = tr("Hello! 👋 How are you doing today? 😊🌟")
                                        val bodyLine1 = remember(bodySampleText1, customEmojiFontFamily, customImageMap) {
                                            buildAnnotatedString {
                                                CustomEmojiPackManager.appendTextWithCustomEmojis(
                                                    this,
                                                    bodySampleText1,
                                                    customEmojiFontFamily,
                                                    customImageMap
                                                )
                                            }
                                        }
                                        Text(
                                            text = bodyLine1,
                                            inlineContent = inlineEmojiContent,
                                            fontSize = 14.sp,
                                            lineHeight = 21.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        val bodyLine2 = remember(customEmojiFontFamily, customImageMap) {
                                            buildAnnotatedString {
                                                CustomEmojiPackManager.appendTextWithCustomEmojis(
                                                    this,
                                                    "👍 😍 😂 🥳 💯 🤝 🙌 🎈",
                                                    customEmojiFontFamily,
                                                    customImageMap
                                                )
                                            }
                                        }
                                        Text(
                                            text = bodyLine2,
                                            inlineContent = inlineEmojiContent,
                                            fontSize = 17.sp,
                                            lineHeight = 24.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Scrollable Custom Emoji Picker & System Default ─────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 16.dp,
                            top = 8.dp,
                            end = 16.dp,
                            bottom = 24.dp + navBarBottom
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    SettingsSearchEntryPoint(navigator = navigator)

                    // ── Custom Emoji File Picker Section ────────────────────────────
                    RivoAnimatedSection(delayMs = 40L) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RivoSectionHeader(title = "Custom Emoji File")

                            val isCustomActive = activePackName != null
                            val customCardBg by animateColorAsState(
                                targetValue = if (isCustomActive) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    Color.Transparent
                                },
                                label = "customEmojiFileBg"
                            )

                            RivoExpressiveCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(customCardBg)
                                        .clickable { emojiPackPickerLauncher.launch(arrayOf("*/*")) }
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { emojiPackPickerLauncher.launch(arrayOf("*/*")) },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.FolderOpen,
                                            contentDescription = tr("Pick custom emoji file"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (activePackName != null) {
                                                "${tr("Imported Emoji Pack")} ($activePackName)"
                                            } else {
                                                tr("Pick external emoji file")
                                            },
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isCustomActive) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCustomActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (activePackName != null) {
                                                tr("Tap to replace or load a different emoji pack")
                                            } else {
                                                tr("Load .ttf, .otf, .ttc font or .zip, .json, .txt pack from device storage")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (activePackName != null) {
                                        IconButton(
                                            onClick = {
                                                CustomEmojiPackManager.clearCustomEmojiPack(context, prefs)
                                                activePackName = null
                                                Toast.makeText(
                                                    context,
                                                    AppStrings.t("Custom emoji pack removed"),
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.DeleteOutline,
                                                contentDescription = tr("Remove"),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }

                                        RadioButton(
                                            selected = isCustomActive,
                                            onClick = { emojiPackPickerLauncher.launch(arrayOf("*/*")) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ── Default Section (no pre-installed custom emoji packs) ──────
                    RivoAnimatedSection(delayMs = 80L) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RivoSectionHeader(title = "Default")

                            val isSystemActive = activePackName == null
                            val systemBg by animateColorAsState(
                                targetValue = if (isSystemActive) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    Color.Transparent
                                },
                                label = "systemEmojiBg"
                            )

                            val selectSystem: () -> Unit = {
                                if (activePackName != null) {
                                    CustomEmojiPackManager.clearCustomEmojiPack(context, prefs)
                                    activePackName = null
                                }
                            }

                            RivoExpressiveCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(systemBg)
                                        .clickable(onClick = selectSystem)
                                        .padding(horizontal = 8.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(38.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.EmojiEmotions,
                                            contentDescription = null,
                                            tint = if (isSystemActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr("System Default"),
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = if (isSystemActive) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSystemActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = tr("Device system emojis"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(Modifier.width(8.dp))

                                    RadioButton(
                                        selected = isSystemActive,
                                        onClick = selectSystem
                                    )
                                }
                            }
                        }
                    }

                    // ── Loaded Pack Entries Preview (for .zip / .json / .txt packs) ──
                    if (customPackEntries.isNotEmpty()) {
                        RivoAnimatedSection(delayMs = 110L) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                RivoSectionHeader(title = "Custom Pack")

                                RivoExpressiveCard {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "${customPackEntries.size} ${tr("emojis loaded")}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        val rows = remember(customPackEntries) {
                                            customPackEntries.take(36).chunked(6)
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            rows.forEach { rowItems ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceEvenly
                                                ) {
                                                    rowItems.forEach { entry ->
                                                        Box(
                                                            modifier = Modifier.size(40.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            val imgPath = entry.imagePath
                                                            if (!imgPath.isNullOrBlank()) {
                                                                AsyncImage(
                                                                    model = File(imgPath),
                                                                    contentDescription = entry.label,
                                                                    contentScale = ContentScale.Fit,
                                                                    modifier = Modifier.size(28.dp)
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = entry.value,
                                                                    fontSize = if (entry.value.length <= 4) 22.sp else 13.sp,
                                                                    fontFamily = customEmojiFontFamily,
                                                                    maxLines = 1,
                                                                    textAlign = TextAlign.Center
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
                }
            }
        }
    }
}
