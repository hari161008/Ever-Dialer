package com.coolappstore.everdialer.by.svhp.view.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiEntry
import com.coolappstore.everdialer.by.svhp.controller.util.CustomEmojiPackManager
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.controller.util.tr
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private sealed interface EmojiGridItem {
    val itemKey: String
    data class Header(
        val title: String,
        val isRecent: Boolean = false,
        override val itemKey: String = if (isRecent) "h_recent" else "h_$title"
    ) : EmojiGridItem
    data class UnicodeItem(
        val emoji: String,
        override val itemKey: String
    ) : EmojiGridItem
    data class CustomItem(
        val entry: CustomEmojiEntry,
        override val itemKey: String
    ) : EmojiGridItem
}

private data class EmojiTabSpec(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val startGridIndex: Int
)

@Composable
fun SmsEmojiPicker(
    prefs: PreferenceManager,
    settingsVer: Int,
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
    isCompactHeight: Boolean = false,
    heightOverride: Dp? = null,
    onSearchFocusChanged: (Boolean) -> Unit = {},
    showBackspace: Boolean = true
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()
    val categoryRowState = rememberLazyListState()
    var searchQuery by remember { mutableStateOf("") }
    var recentVersion by remember { mutableIntStateOf(0) }
    var programmaticTabIndex by remember { mutableStateOf<Int?>(null) }
    var gridScrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }

    val customFontFamily: FontFamily? = remember(settingsVer) {
        CustomEmojiPackManager.getCustomEmojiFontFamily(prefs)
    }
    val customPackEntries = remember(settingsVer) {
        CustomEmojiPackManager.loadCustomPackEntries(prefs)
    }
    val customImageMap = remember(settingsVer) {
        CustomEmojiPackManager.getImageEmojiMap(prefs)
    }
    val recentEmojis = remember(settingsVer, recentVersion) {
        CustomEmojiPackManager.getRecentEmojis(prefs)
    }

    val hapticsEnabled = remember(settingsVer) {
        prefs.getBoolean(PreferenceManager.KEY_APP_HAPTICS, true)
    }
    val hapticsStrength = remember(settingsVer) {
        prefs.getString(PreferenceManager.KEY_APP_HAPTICS_STRENGTH, "light") ?: "light"
    }
    val hapticsCustom = remember(settingsVer) {
        prefs.getFloat(PreferenceManager.KEY_HAPTICS_CUSTOM_INTENSITY, 0.5f)
    }

    val (allGridItems, tabs) = remember(recentEmojis, customPackEntries) {
        val items = ArrayList<EmojiGridItem>(1300)
        val tabList = ArrayList<EmojiTabSpec>()

        if (recentEmojis.isNotEmpty()) {
            tabList.add(EmojiTabSpec("recent", "Recent", Icons.Outlined.History, items.size))
            items.add(EmojiGridItem.Header("Recent", isRecent = true))
            recentEmojis.forEach { items.add(EmojiGridItem.UnicodeItem(it, "u_recent_$it")) }
        }

        if (customPackEntries.isNotEmpty()) {
            tabList.add(EmojiTabSpec("custom_pack", "Custom Pack", Icons.Outlined.AutoAwesome, items.size))
            items.add(EmojiGridItem.Header("Custom Pack"))
            customPackEntries.forEachIndexed { idx, entry ->
                items.add(EmojiGridItem.CustomItem(entry, "c_pack_${idx}_${entry.value}"))
            }
        }

        for (cat in SmsEmojiData.categories) {
            tabList.add(EmojiTabSpec(cat.id, cat.title, cat.icon, items.size))
            items.add(EmojiGridItem.Header(cat.title))
            cat.emojis.forEachIndexed { idx, emoji ->
                items.add(EmojiGridItem.UnicodeItem(emoji, "u_${cat.id}_${idx}_$emoji"))
            }
        }

        items to tabList
    }

    val searchResults = remember(searchQuery, customPackEntries) {
        val q = searchQuery.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) {
            emptyList()
        } else {
            val out = ArrayList<EmojiGridItem>()
            if (customPackEntries.isNotEmpty()) {
                val terms = q.split(' ').filter { it.isNotBlank() }
                customPackEntries.filter { entry ->
                    val hay = "${entry.label} ${entry.value}".lowercase(Locale.ROOT)
                    terms.all { hay.contains(it) }
                }.forEachIndexed { idx, entry ->
                    out.add(EmojiGridItem.CustomItem(entry, "c_search_${idx}_${entry.value}"))
                }
            }
            SmsEmojiData.searchEmojis(q).forEachIndexed { idx, emoji ->
                out.add(EmojiGridItem.UnicodeItem(emoji, "u_search_${idx}_$emoji"))
            }
            out
        }
    }

    var prevHasRecent by remember { mutableStateOf(recentEmojis.isNotEmpty()) }
    LaunchedEffect(recentEmojis.isNotEmpty()) {
        val nowHasRecent = recentEmojis.isNotEmpty()
        if (!prevHasRecent && nowHasRecent && searchQuery.isBlank() && gridState.firstVisibleItemIndex <= 4) {
            gridState.animateScrollToItem(0)
        }
        prevHasRecent = nowHasRecent
    }

    LaunchedEffect(gridState) {
        gridState.interactionSource.interactions.collect { interaction ->
            if (interaction is DragInteraction.Start) {
                gridScrollJob?.cancel()
                programmaticTabIndex = null
            }
        }
    }

    val scrollDerivedTabIndex by remember(tabs, searchQuery) {
        derivedStateOf {
            if (searchQuery.isNotBlank() || tabs.isEmpty()) 0
            else {
                val firstVisible = gridState.firstVisibleItemIndex
                var active = 0
                for (i in tabs.indices) {
                    if (tabs[i].startGridIndex <= firstVisible + 1) active = i
                }
                active
            }
        }
    }
    val activeTabIndex = (programmaticTabIndex ?: scrollDerivedTabIndex).coerceIn(0, (tabs.size - 1).coerceAtLeast(0))

    LaunchedEffect(activeTabIndex, tabs.size, searchQuery) {
        if (searchQuery.isBlank() && tabs.isNotEmpty() && activeTabIndex in tabs.indices) {
            val layoutInfo = categoryRowState.layoutInfo
            val visibleItem = layoutInfo.visibleItemsInfo.firstOrNull { it.index == activeTabIndex }
            val viewportWidth = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
            val edgeMargin = 32
            val needsScroll = visibleItem == null ||
                visibleItem.offset < layoutInfo.viewportStartOffset + edgeMargin ||
                visibleItem.offset + visibleItem.size > layoutInfo.viewportEndOffset - edgeMargin
            if (needsScroll && viewportWidth > 0) {
                val itemSize = visibleItem?.size ?: layoutInfo.visibleItemsInfo.firstOrNull()?.size ?: 100
                val centerOffset = -((viewportWidth - itemSize) / 2).coerceAtLeast(0)
                categoryRowState.animateScrollToItem(activeTabIndex, centerOffset)
            }
        }
    }

    val cornerRadius = (LocalCardCornerRadius.current.value.coerceAtLeast(0f) * (24f / 28f)).dp
    val pickerShape = RoundedCornerShape(cornerRadius)
    val pickerHeight = heightOverride ?: if (isCompactHeight) 240.dp else 350.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(pickerHeight),
        shape = pickerShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, bottom = 6.dp)
        ) {
            // Top Search Bar + Backspace button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = tr("Search emojis"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { state ->
                                        onSearchFocusChanged(state.isFocused)
                                    }
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = tr("Clear"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (showBackspace) {
                    val currentOnBackspace by rememberUpdatedState(onBackspace)
                    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
                    val currentHapticsStrength by rememberUpdatedState(hapticsStrength)
                    val currentHapticsCustom by rememberUpdatedState(hapticsCustom)
                    val backspaceInteractionSource = remember { MutableInteractionSource() }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .semantics { role = Role.Button }
                            .indication(backspaceInteractionSource, LocalIndication.current)
                            .pointerInput(Unit) {
                                awaitEachGesture {
                                    val down = awaitFirstDown(requireUnconsumed = false)
                                    val press = PressInteraction.Press(down.position)
                                    val pressEmitJob = scope.launch { backspaceInteractionSource.emit(press) }
                                    val repeatJob = scope.launch {
                                        if (currentHapticsEnabled) {
                                            performAppHaptic(context, currentHapticsStrength, currentHapticsCustom)
                                        }
                                        currentOnBackspace()
                                        delay(380L)
                                        while (isActive) {
                                            if (currentHapticsEnabled) {
                                                performAppHaptic(context, currentHapticsStrength, currentHapticsCustom)
                                            }
                                            currentOnBackspace()
                                            delay(55L)
                                        }
                                    }
                                    val up = waitForUpOrCancellation()
                                    repeatJob.cancel()
                                    pressEmitJob.cancel()
                                    scope.launch {
                                        backspaceInteractionSource.emit(
                                            if (up != null) PressInteraction.Release(press) else PressInteraction.Cancel(press)
                                        )
                                    }
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                contentDescription = tr("Delete"),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Category Strip (shown when not searching)
            if (searchQuery.isBlank() && tabs.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    state = categoryRowState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    itemsIndexed(tabs, key = { _, t -> t.id }) { index, tab ->
                        val selected = index == activeTabIndex
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            label = "emojiTabBg"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            label = "emojiTabTint"
                        )
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.08f else 1f,
                            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                            label = "emojiTabScale"
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(pillBg)
                                .clickable {
                                    if (hapticsEnabled) {
                                        performAppHaptic(context, hapticsStrength, hapticsCustom)
                                    }
                                    programmaticTabIndex = index
                                    gridScrollJob?.cancel()
                                    gridScrollJob = scope.launch {
                                        val maxIdx = (allGridItems.size - 1).coerceAtLeast(0)
                                        val target = tab.startGridIndex.coerceIn(0, maxIdx)
                                        val current = gridState.firstVisibleItemIndex
                                        val delta = target - current
                                        // Pre-position close to the destination for long jumps so animateScrollToItem glides smoothly
                                        if (kotlin.math.abs(delta) > 40) {
                                            val preJump = if (delta > 0) {
                                                (target - 32).coerceAtLeast(0)
                                            } else {
                                                (target + 32).coerceAtMost(maxIdx)
                                            }
                                            gridState.scrollToItem(preJump)
                                        }
                                        gridState.animateScrollToItem(target)
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tr(tab.title),
                                tint = iconTint,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            val displayedItems = if (searchQuery.isNotBlank()) searchResults else allGridItems

            if (displayedItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tr("No emojis found"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 42.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(
                        items = displayedItems,
                        key = { it.itemKey },
                        span = { item ->
                            when (item) {
                                is EmojiGridItem.Header -> GridItemSpan(maxLineSpan)
                                else -> GridItemSpan(1)
                            }
                        },
                        contentType = { item ->
                            when (item) {
                                is EmojiGridItem.Header -> "header"
                                is EmojiGridItem.CustomItem -> "custom"
                                is EmojiGridItem.UnicodeItem -> "unicode"
                            }
                        }
                    ) { item ->
                        val itemAnimMod = Modifier.animateItem(
                            fadeInSpec = tween(250, easing = FastOutSlowInEasing),
                            placementSpec = spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow),
                            fadeOutSpec = tween(220, easing = FastOutLinearInEasing)
                        )
                        when (item) {
                            is EmojiGridItem.Header -> {
                                Row(
                                    modifier = itemAnimMod
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tr(item.title),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (item.isRecent) {
                                        IconButton(
                                            onClick = {
                                                if (hapticsEnabled) {
                                                    performAppHaptic(context, hapticsStrength, hapticsCustom)
                                                }
                                                CustomEmojiPackManager.clearRecentEmojis(prefs)
                                                recentVersion++
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = tr("Clear"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            is EmojiGridItem.UnicodeItem -> {
                                Box(
                                    modifier = itemAnimMod
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (hapticsEnabled) {
                                                performAppHaptic(context, hapticsStrength, hapticsCustom)
                                            }
                                            CustomEmojiPackManager.recordRecentEmoji(prefs, item.emoji)
                                            recentVersion++
                                            onEmojiSelected(item.emoji)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val customImg = customImageMap[item.emoji]
                                    if (customImg != null) {
                                        AsyncImage(
                                            model = customImg,
                                            contentDescription = item.emoji,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    } else {
                                        Text(
                                            text = item.emoji,
                                            fontSize = 24.sp,
                                            fontFamily = customFontFamily,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            is EmojiGridItem.CustomItem -> {
                                Box(
                                    modifier = itemAnimMod
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            if (hapticsEnabled) {
                                                performAppHaptic(context, hapticsStrength, hapticsCustom)
                                            }
                                            CustomEmojiPackManager.recordRecentEmoji(prefs, item.entry.value)
                                            recentVersion++
                                            onEmojiSelected(item.entry.value)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    val imgPath = item.entry.imagePath
                                    if (!imgPath.isNullOrBlank()) {
                                        AsyncImage(
                                            model = File(imgPath),
                                            contentDescription = item.entry.label,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    } else {
                                        Text(
                                            text = item.entry.value,
                                            fontSize = if (item.entry.value.length <= 4) 24.sp else 14.sp,
                                            fontFamily = customFontFamily,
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

internal fun insertTextAtCursor(current: TextFieldValue, inserted: String): TextFieldValue {
    val text = current.text
    val start = current.selection.min.coerceIn(0, text.length)
    val end = current.selection.max.coerceIn(0, text.length)
    val newText = buildString(text.length - (end - start) + inserted.length) {
        append(text, 0, start)
        append(inserted)
        append(text, end, text.length)
    }
    return TextFieldValue(
        text = newText,
        selection = TextRange(start + inserted.length)
    )
}

internal fun deleteGraphemeAtCursor(current: TextFieldValue): TextFieldValue {
    val text = current.text
    if (text.isEmpty()) return current
    val start = current.selection.min.coerceIn(0, text.length)
    val end = current.selection.max.coerceIn(0, text.length)
    if (end > start) {
        return TextFieldValue(
            text = text.removeRange(start, end),
            selection = TextRange(start)
        )
    }
    if (start == 0) return current
    val bi = java.text.BreakIterator.getCharacterInstance()
    bi.setText(text)
    val prev = bi.preceding(start)
    val deleteFrom = if (prev != java.text.BreakIterator.DONE && prev < start) prev else (start - 1).coerceAtLeast(0)
    return TextFieldValue(
        text = text.removeRange(deleteFrom, start),
        selection = TextRange(deleteFrom)
    )
}
