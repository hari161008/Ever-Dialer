package com.modiprincekr.thedialer.view.screen.settings

import android.app.Activity
import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.modiprincekr.thedialer.APP_NAME
import com.modiprincekr.thedialer.R
import com.modiprincekr.thedialer.controller.util.PreferenceManager
import com.modiprincekr.thedialer.view.theme.SettingsTransitionStyle
import com.modiprincekr.thedialer.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import org.koin.compose.koinInject

internal const val KEY_SELECTED_APP_ICON = "selected_app_icon"
internal const val DEFAULT_APP_ICON_KEY = "custom_6"

data class AppIconEntry(
    val key: String,
    val label: String,
    val aliasName: String?,
    @DrawableRes val previewRes: Int,
    @DrawableRes val mipmapRes: Int = 0
)

private val CUSTOM_ICON_SPECS = listOf(
    Triple(1,  R.drawable.ic_launcher_custom_1_fg,  R.mipmap.ic_launcher_custom_1),
    Triple(2,  R.drawable.ic_launcher_custom_2_fg,  R.mipmap.ic_launcher_custom_2),
    Triple(3,  R.drawable.ic_launcher_custom_3_fg,  R.mipmap.ic_launcher_custom_3),
    Triple(4,  R.drawable.ic_launcher_custom_4_fg,  R.mipmap.ic_launcher_custom_4),
    Triple(5,  R.drawable.ic_launcher_custom_5_fg,  R.mipmap.ic_launcher_custom_5),
    Triple(6,  R.drawable.ic_launcher_custom_6_fg,  R.mipmap.ic_launcher_custom_6),
    Triple(7,  R.drawable.ic_launcher_custom_7_fg,  R.mipmap.ic_launcher_custom_7),
    Triple(8,  R.drawable.ic_launcher_custom_8_fg,  R.mipmap.ic_launcher_custom_8),
    Triple(9,  R.drawable.ic_launcher_custom_9_fg,  R.mipmap.ic_launcher_custom_9),
    Triple(10, R.drawable.ic_launcher_custom_10_fg, R.mipmap.ic_launcher_custom_10),
    Triple(11, R.drawable.ic_launcher_custom_11_fg, R.mipmap.ic_launcher_custom_11),
    Triple(12, R.drawable.ic_launcher_custom_12_fg, R.mipmap.ic_launcher_custom_12)
)

internal fun normalizeAppIconKey(iconKey: String?): String {
    if (iconKey != null && iconKey.startsWith("custom_")) {
        val index = iconKey.removePrefix("custom_").toIntOrNull()
        if (index != null && index in 1..12) return "custom_$index"
    }
    return DEFAULT_APP_ICON_KEY
}

internal fun buildIcons(@Suppress("UNUSED_PARAMETER") context: Context): List<AppIconEntry> =
    CUSTOM_ICON_SPECS.map { (index, fgRes, mipmapRes) ->
        val label = if (index == 6) "Icon 06 (Default)" else "Icon %02d".format(index)
        AppIconEntry(
            key = "custom_$index",
            label = label,
            aliasName = "MainActivityCustomIcon$index",
            previewRes = fgRes,
            mipmapRes = mipmapRes
        )
    }

// Curated App Name presets. "default" reuses the base alias for the selected custom icon
// ("The-Dialer") — see aliasNameFor(), which computes the combined icon×name alias.
internal fun buildAppNamePresets(@Suppress("UNUSED_PARAMETER") context: Context) = listOf(
    AppIconEntry("default",          "The-Dialer (Default)", null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6),
    AppIconEntry("name_phone",       "Phone",                null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6),
    AppIconEntry("name_dialer",      "Dialer",               null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6),
    AppIconEntry("name_call",        "Call",                 null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6),
    AppIconEntry("name_dial",        "Dial",                 null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6),
    AppIconEntry("name_truephone",   "True Phone",           null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6),
    AppIconEntry("name_phonedialer", "Phone Dialer",         null, R.drawable.ic_launcher_custom_6_fg, R.mipmap.ic_launcher_custom_6)
)

private fun iconIndexFor(iconKey: String): Int {
    val normalized = normalizeAppIconKey(iconKey)
    return normalized.removePrefix("custom_").toIntOrNull() ?: 6
}

private fun iconSuffix(iconKey: String): String = "CustomIcon${iconIndexFor(iconKey)}"

private fun plainIconAliasName(iconKey: String): String = "MainActivityCustomIcon${iconIndexFor(iconKey)}"

private fun nameSuffix(nameKey: String): String? = when (nameKey) {
    "name_call"        -> "Call"
    "name_dial"        -> "Dial"
    "name_truephone"   -> "TruePhone"
    "name_phonedialer" -> "PhoneDialer"
    "name_phone"       -> "Phone"
    "name_dialer"      -> "Dialer"
    else               -> null // "default" — The-Dialer
}

/** Resolves the exact activity-alias short name for a given (icon, name) combination. */
internal fun aliasNameFor(iconKey: String, nameKey: String): String {
    val nSuffix = nameSuffix(nameKey) ?: return plainIconAliasName(iconKey)
    return "MainActivityName$nSuffix${iconSuffix(iconKey)}"
}

private val ALL_ICON_KEYS = (1..12).map { "custom_$it" }
private val ALL_NAME_KEYS = listOf("default", "name_phone", "name_dialer", "name_call", "name_dial", "name_truephone", "name_phonedialer")

private fun allLauncherAliasNames(): List<String> =
    ALL_ICON_KEYS.flatMap { icon -> ALL_NAME_KEYS.map { name -> aliasNameFor(icon, name) } }.distinct()

/**
 * Only one launcher activity-alias may ever be enabled at a time — enabling more than one
 * would show multiple separate launcher icons for this app. This disables every possible
 * icon×name combo alias, then enables only [targetAliasName].
 */
internal fun applyLauncherAlias(context: Context, targetAliasName: String) {
    val pm  = context.packageManager
    val pkg = context.packageName

    val allAliasComponents = allLauncherAliasNames().map { ComponentName(pkg, "$pkg.$it") }
    val target = ComponentName(pkg, "$pkg.$targetAliasName")

    allAliasComponents.forEach { component ->
        val state = if (component == target)
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        else
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        try {
            if (pm.getComponentEnabledSetting(component) != state) {
                pm.setComponentEnabledSetting(component, state, PackageManager.DONT_KILL_APP)
            }
        } catch (_: Exception) {}
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal fun resolveSelectedAppName(context: Context, prefs: PreferenceManager): String {
    val selectedNameKey = prefs.getString(PreferenceManager.KEY_APP_NAME_PRESET, "default") ?: "default"
    return buildAppNamePresets(context)
        .firstOrNull { it.key == selectedNameKey }
        ?.label
        ?.substringBefore(" (Default)")
        ?: APP_NAME
}

internal fun resolveSelectedAppIconEntry(context: Context, prefs: PreferenceManager): AppIconEntry {
    val savedKey = normalizeAppIconKey(prefs.getString(KEY_SELECTED_APP_ICON, DEFAULT_APP_ICON_KEY))
    val icons = buildIcons(context)
    return icons.firstOrNull { it.key == savedKey } ?: icons.first { it.key == DEFAULT_APP_ICON_KEY }
}

/** Updates Android Recents / Overview header with the currently selected icon and app name. */
internal fun syncTaskDescription(context: Context, prefs: PreferenceManager) {
    val activity = context.findActivity() ?: return
    try {
        val currentAppName = resolveSelectedAppName(activity, prefs)
        val iconEntry = resolveSelectedAppIconEntry(activity, prefs)
        val currentIconResId = if (iconEntry.mipmapRes != 0) iconEntry.mipmapRes else R.mipmap.ic_launcher
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.setTaskDescription(
                ActivityManager.TaskDescription.Builder()
                    .setLabel(currentAppName)
                    .setIcon(currentIconResId)
                    .build()
            )
        } else {
            val iconBitmap = BitmapFactory.decodeResource(activity.resources, iconEntry.previewRes)
            @Suppress("DEPRECATION")
            activity.setTaskDescription(
                ActivityManager.TaskDescription(currentAppName, iconBitmap)
            )
        }
    } catch (_: Throwable) {}
}

internal fun applyIcon(context: Context, prefs: PreferenceManager, entry: AppIconEntry) {
    val currentNameKey = prefs.getString(PreferenceManager.KEY_APP_NAME_PRESET, "default") ?: "default"
    applyLauncherAlias(context, aliasNameFor(entry.key, currentNameKey))
    syncTaskDescription(context, prefs)
}

internal fun applyAppNamePreset(context: Context, prefs: PreferenceManager, entry: AppIconEntry) {
    val currentIconKey = normalizeAppIconKey(prefs.getString(KEY_SELECTED_APP_ICON, DEFAULT_APP_ICON_KEY))
    applyLauncherAlias(context, aliasNameFor(currentIconKey, entry.key))
    syncTaskDescription(context, prefs)
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun AppIconScreen(navigator: DestinationsNavigator) {
    val context = LocalContext.current
    val prefs   = koinInject<PreferenceManager>()

    val icons = remember { buildIcons(context) }

    var selectedKey by remember {
        mutableStateOf(normalizeAppIconKey(prefs.getString(KEY_SELECTED_APP_ICON, DEFAULT_APP_ICON_KEY)))
    }

    Scaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            com.modiprincekr.thedialer.view.components.SettingsPillTopAppBar(
                title = "App Icon",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(top = padding.calculateTopPadding())
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(icons, key = { _, item -> item.key }) { _, entry ->
                val isSelected = selectedKey == entry.key

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable {
                            selectedKey = entry.key
                            prefs.setString(KEY_SELECTED_APP_ICON, entry.key)
                            applyIcon(context, prefs, entry)
                        }
                        .padding(6.dp)
                ) {
                    Box(
                        modifier = Modifier.size(90.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(22.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = entry.previewRes),
                                contentDescription = entry.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(17.dp))
                            )
                        }

                        if (isSelected) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }
    }
}
