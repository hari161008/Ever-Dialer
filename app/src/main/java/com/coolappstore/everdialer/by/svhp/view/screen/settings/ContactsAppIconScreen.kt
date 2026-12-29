package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.content.ComponentName
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.SettingsPillTopAppBar
import com.coolappstore.everdialer.by.svhp.view.theme.SettingsTransitionStyle
import com.coolappstore.everdialer.by.svhp.view.theme.settingsMotionBlur
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import org.koin.compose.koinInject

private fun loadContactsBitmapFromRes(context: android.content.Context, resId: Int): Bitmap? {
    if (resId == 0) return null
    return try {
        val drawable = context.resources.getDrawable(resId, context.theme)
        when (drawable) {
            is BitmapDrawable -> drawable.bitmap
            is AdaptiveIconDrawable -> {
                val bmp = Bitmap.createBitmap(192, 192, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, 192, 192)
                drawable.draw(canvas)
                bmp
            }
            else -> drawable.toBitmap(192, 192)
        }
    } catch (_: Exception) { null }
}

data class ContactsAppIconEntry(
    val key: String,
    val label: String,
    @DrawableRes val previewRes: Int
)

internal fun buildContactsIcons(context: android.content.Context) = listOf(
    ContactsAppIconEntry("default", "Default", context.resources.getIdentifier("ic_launcher_contacts", "mipmap", context.packageName)),
    ContactsAppIconEntry("google", if (AppFeatures.isFdroidOrPlay) "Ggl" else "Google", context.resources.getIdentifier("ic_launcher_contacts_google", "mipmap", context.packageName)),
    ContactsAppIconEntry("nothing", "NOTHING", context.resources.getIdentifier("ic_launcher_contacts_nothing", "mipmap", context.packageName)),
    ContactsAppIconEntry("blue_contacts", "Blue Contacts", context.resources.getIdentifier("ic_launcher_contacts_blue_contacts", "mipmap", context.packageName)),
    ContactsAppIconEntry("windows_phone", "Windows Phone", context.resources.getIdentifier("ic_launcher_contacts_windows_phone", "mipmap", context.packageName)),
    ContactsAppIconEntry("bubble_blue", "Bubble Blue", context.resources.getIdentifier("ic_launcher_contacts_bubble_blue", "mipmap", context.packageName)),
    ContactsAppIconEntry("purple", "Purple Velvet", context.resources.getIdentifier("ic_launcher_contacts_purple", "mipmap", context.packageName)),
    ContactsAppIconEntry("amoled", if (AppFeatures.isFdroidOrPlay) "Black" else "GrapheneOS", context.resources.getIdentifier("ic_launcher_contacts_amoled", "mipmap", context.packageName)),
    ContactsAppIconEntry("coral", "Coral Sunset", context.resources.getIdentifier("ic_launcher_contacts_coral", "mipmap", context.packageName)),
    ContactsAppIconEntry("neon_green", "Neon Mint", context.resources.getIdentifier("ic_launcher_contacts_neon_green", "mipmap", context.packageName)),
    ContactsAppIconEntry("yellow", "Yellow", context.resources.getIdentifier("ic_launcher_contacts_yellow", "mipmap", context.packageName)),
    ContactsAppIconEntry("violet_gradient", "Violet Gradient", context.resources.getIdentifier("ic_launcher_contacts_violet_gradient", "mipmap", context.packageName)),
    ContactsAppIconEntry("black_gold", "Black Gold", context.resources.getIdentifier("ic_launcher_contacts_black_gold", "mipmap", context.packageName)),
    ContactsAppIconEntry("ios_green", if (AppFeatures.isFdroidOrPlay) "Classic Green" else "iOS Green", context.resources.getIdentifier("ic_launcher_contacts_ios_green", "mipmap", context.packageName)),
    ContactsAppIconEntry("samsung_blue", if (AppFeatures.isFdroidOrPlay) "Ocean Blue" else "Samsung Blue", context.resources.getIdentifier("ic_launcher_contacts_samsung_blue", "mipmap", context.packageName)),
    ContactsAppIconEntry("sunset", "Sunset", context.resources.getIdentifier("ic_launcher_contacts_sunset", "mipmap", context.packageName)),
    ContactsAppIconEntry("white_minimal", "White Minimal", context.resources.getIdentifier("ic_launcher_contacts_white_minimal", "mipmap", context.packageName))
)

internal fun updateContactsLauncherAliasFull(
    context: android.content.Context,
    enabled: Boolean,
    appName: String,
    iconKey: String
) {
    val pm = context.packageManager
    val nameKeyMap = mapOf(
        "Contacts" to "Contacts",
        "Ever Contacts" to "EverContacts",
        "Phonebook" to "Phonebook",
        "People" to "People",
        "Address Book" to "AddressBook"
    )
    val appNames = listOf("Ever Contacts", "Contacts", "Phonebook", "People", "Address Book")
    val icons = listOf("default", "google", "nothing", "blue_contacts", "windows_phone", "bubble_blue", "purple", "amoled", "coral", "neon_green", "yellow", "violet_gradient", "black_gold", "ios_green", "samsung_blue", "sunset", "white_minimal")

    val nameSuffix = nameKeyMap[appName] ?: "EverContacts"
    val iconSuffix = when (iconKey) {
        "google" -> "_Google"
        "nothing" -> "_Nothing"
        "blue_contacts" -> "_BlueContacts"
        "windows_phone" -> "_WindowsPhone"
        "bubble_blue" -> "_BubbleBlue"
        "purple" -> "_Purple"
        "amoled" -> "_Amoled"
        "coral" -> "_Coral"
        "neon_green" -> "_NeonGreen"
        "yellow" -> "_Yellow"
        "violet_gradient" -> "_VioletGradient"
        "black_gold" -> "_BlackGold"
        "ios_green" -> "_IosGreen"
        "samsung_blue" -> "_SamsungBlue"
        "sunset" -> "_Sunset"
        "white_minimal" -> "_WhiteMinimal"
        else -> ""
    }
    val manifestNamespace = "com.coolappstore.everdialer.by.svhp"
    val targetAlias = "$manifestNamespace.ContactsLauncherAlias${nameSuffix}${iconSuffix}"

    // Disable legacy alias if any
    val oldAlias = "$manifestNamespace.ContactsLauncherAlias"
    try {
        pm.setComponentEnabledSetting(
            ComponentName(context.packageName, oldAlias),
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.DONT_KILL_APP
        )
    } catch (_: Exception) {}

    // Update all combinations
    for (name in appNames) {
        val curNameSuffix = nameKeyMap[name] ?: "Contacts"
        for (icon in icons) {
            val curIconSuffix = when (icon) {
                "google" -> "_Google"
                "nothing" -> "_Nothing"
                "blue_contacts" -> "_BlueContacts"
                "windows_phone" -> "_WindowsPhone"
                "bubble_blue" -> "_BubbleBlue"
                "purple" -> "_Purple"
                "amoled" -> "_Amoled"
                "coral" -> "_Coral"
                "neon_green" -> "_NeonGreen"
                "yellow" -> "_Yellow"
                "violet_gradient" -> "_VioletGradient"
                "black_gold" -> "_BlackGold"
                "ios_green" -> "_IosGreen"
                "samsung_blue" -> "_SamsungBlue"
                "sunset" -> "_Sunset"
                "white_minimal" -> "_WhiteMinimal"
                else -> ""
            }
            val aliasComponentStr = "$manifestNamespace.ContactsLauncherAlias${curNameSuffix}${curIconSuffix}"
            try {
                val shouldEnable = enabled && (aliasComponentStr == targetAlias)
                val newState = if (shouldEnable) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                } else {
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                }
                val current = pm.getComponentEnabledSetting(ComponentName(context.packageName, aliasComponentStr))
                if (current != newState) {
                    pm.setComponentEnabledSetting(
                        ComponentName(context.packageName, aliasComponentStr),
                        newState,
                        PackageManager.DONT_KILL_APP
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>(style = SettingsTransitionStyle::class)
@Composable
fun ContactsAppIconScreen(navigator: DestinationsNavigator) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val settingsVer by prefs.settingsChanged.collectAsState()

    val icons = remember { buildContactsIcons(context) }
    var selectedKey by remember(settingsVer) {
        val key = prefs.getString(PreferenceManager.KEY_CONTACTS_SELECTED_APP_ICON, "default") ?: "default"
        mutableStateOf(if (key == "lineageos") "default" else key)
    }

    val iconBitmaps = remember {
        icons.associate { entry ->
            entry.key to loadContactsBitmapFromRes(context, entry.previewRes)?.asImageBitmap()
        }
    }

    com.coolappstore.everdialer.by.svhp.view.components.RivoSettingsScaffold(
        modifier = Modifier.settingsMotionBlur(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SettingsPillTopAppBar(
                title = "Contacts App Icon",
                onBackClick = { navigator.navigateUp() }
            )
        }
    ) { padding ->
        val navBarBottom = maxOf(WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(), padding.calculateBottomPadding())
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = padding.calculateTopPadding() + 16.dp, bottom = 16.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(3) }) {
                com.coolappstore.everdialer.by.svhp.view.components.SettingsSearchEntryPoint(navigator = navigator)
            }

            itemsIndexed(icons) { _, entry ->
                val isSelected = selectedKey == entry.key
                val bitmap = iconBitmaps[entry.key]

                com.coolappstore.everdialer.by.svhp.view.components.RivoScrollAnimatedItem {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            selectedKey = entry.key
                            prefs.setString(PreferenceManager.KEY_CONTACTS_SELECTED_APP_ICON, entry.key)
                            val contactsLauncherIconEnabled = prefs.getBoolean(PreferenceManager.KEY_CONTACTS_LAUNCHER_ICON_ENABLED, true)
                            val contactsAppName = prefs.getString(PreferenceManager.KEY_CONTACTS_LAUNCHER_APP_NAME, "Ever Contacts") ?: "Ever Contacts"
                            updateContactsLauncherAliasFull(context, contactsLauncherIconEnabled, contactsAppName, entry.key)
                        }
                        .padding(8.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .then(
                                if (isSelected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
                                else Modifier
                            )
                    ) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = entry.label,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
                }
            }
        }
    }
}
