package com.coolappstore.evercallrecorder.by.svhp.ui.common

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.recorderScaledShape
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rememberRecorderAppRoundness
import com.coolappstore.evercallrecorder.by.svhp.ui.theme.rtr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class LaunchableRecorderAppInfo(
    val packageName: String,
    val appName: String
)

object RecorderInstalledAppsProvider {
    @Volatile
    private var cachedApps: List<LaunchableRecorderAppInfo>? = null
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    fun getCachedApps(): List<LaunchableRecorderAppInfo>? = cachedApps

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache[packageName]

    suspend fun loadLaunchableApps(context: Context, forceRefresh: Boolean = false): List<LaunchableRecorderAppInfo> {
        if (!forceRefresh) {
            cachedApps?.let { return it }
        }
        return withContext(Dispatchers.IO) {
            val pm = context.applicationContext.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolved = try {
                pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            } catch (_: Exception) {
                pm.queryIntentActivities(launcherIntent, 0)
            }

            val list = resolved
                .distinctBy { it.activityInfo.packageName }
                .filter { it.activityInfo.packageName != context.packageName }
                .mapNotNull { info ->
                    try {
                        val pkg = info.activityInfo.packageName
                        val label = info.loadLabel(pm).toString()
                        LaunchableRecorderAppInfo(packageName = pkg, appName = label)
                    } catch (_: Exception) {
                        null
                    }
                }
                .sortedBy { it.appName.lowercase() }

            cachedApps = list
            list
        }
    }

    suspend fun loadAppIcon(context: Context, packageName: String): ImageBitmap? {
        iconCache[packageName]?.let { return it }
        return withContext(Dispatchers.IO) {
            iconCache[packageName]?.let { return@withContext it }
            val pm = context.applicationContext.packageManager
            val bitmap = try {
                drawableToImageBitmap(pm.getApplicationIcon(packageName))
            } catch (_: Exception) {
                null
            }
            if (bitmap != null) {
                iconCache[packageName] = bitmap
            }
            bitmap
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
        val width = (drawable.intrinsicWidth.takeIf { it > 0 } ?: 96).coerceAtMost(96)
        val height = (drawable.intrinsicHeight.takeIf { it > 0 } ?: 96).coerceAtMost(96)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}

/**
 * Full-page 3rd-party app picker styled to match Ever Dialer's settings pages.
 * Uses cached app list + lazy per-row icon loading so it opens instantaneously.
 */
@Composable
fun ThirdPartyAppPickerPage(
    modifier: Modifier = Modifier,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp
) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences(context) }
    val appRoundness = rememberRecorderAppRoundness()

    var apps by remember { mutableStateOf(RecorderInstalledAppsProvider.getCachedApps().orEmpty()) }
    var isLoading by remember { mutableStateOf(apps.isEmpty()) }
    var disabledPackages by remember { mutableStateOf(preferences.getDisabledThirdPartyApps()) }
    var query by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        if (apps.isEmpty()) {
            isLoading = true
        }
        apps = RecorderInstalledAppsProvider.loadLaunchableApps(context)
        isLoading = false
    }

    val filteredApps = remember(apps, query) {
        if (query.isBlank()) apps
        else apps.filter {
            it.appName.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }
    val allPackages = remember(apps) { apps.map { it.packageName } }
    val enabledCount = remember(apps, disabledPackages) { apps.count { it.packageName !in disabledPackages } }
    val allSelected = apps.isNotEmpty() && enabledCount == apps.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topPadding)
    ) {
        // Search pill bar
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text(rtr("Search apps")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = recorderScaledShape(appRoundness, 24f),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.Transparent
            )
        )

        if (apps.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (allSelected) rtr("All apps selected") else "$enabledCount of ${apps.size} selected",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                FilledTonalButton(
                    onClick = {
                        val next = if (allSelected) allPackages.toSet() else emptySet()
                        preferences.setDisabledThirdPartyApps(next)
                        disabledPackages = next
                    },
                    shape = recorderScaledShape(appRoundness, 16f),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = rtr(if (allSelected) "Deselect all" else "Select all"),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        when {
            apps.isEmpty() && isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(30.dp))
                }
            }
            apps.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = rtr("No apps found on this device"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            filteredApps.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No apps match \"$query\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 16.dp + bottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isEnabled = app.packageName !in disabledPackages
                        ThirdPartyAppCardRow(
                            app = app,
                            checked = isEnabled,
                            appRoundness = appRoundness,
                            onCheckedChange = { enabled ->
                                preferences.setThirdPartyAppEnabled(app.packageName, enabled)
                                disabledPackages = preferences.getDisabledThirdPartyApps()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThirdPartyAppCardRow(
    app: LaunchableRecorderAppInfo,
    checked: Boolean,
    appRoundness: Float,
    onCheckedChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val iconBitmap by produceState<ImageBitmap?>(
        initialValue = RecorderInstalledAppsProvider.getCachedIcon(app.packageName),
        key1 = app.packageName
    ) {
        if (value == null) {
            value = RecorderInstalledAppsProvider.loadAppIcon(context, app.packageName)
        }
    }

    Surface(
        shape = recorderScaledShape(appRoundness, 18f),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val iconShape = recorderScaledShape(appRoundness, 12f)
            if (iconBitmap != null) {
                Image(
                    bitmap = iconBitmap!!,
                    contentDescription = null,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(iconShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(iconShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.appName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
