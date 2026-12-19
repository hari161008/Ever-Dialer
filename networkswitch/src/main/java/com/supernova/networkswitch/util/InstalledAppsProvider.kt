package com.supernova.networkswitch.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/** A single launchable app, ready to render in the "Switch Based On App Launched" picker. */
data class LaunchableAppInfo(
    val packageName: String,
    val appName: String,
    val icon: ImageBitmap? = null
)

/**
 * Loads the list of launchable (has a Home-screen launcher entry) apps installed on the device,
 * for use by the app picker in "Switch Based On App Launched".
 *
 * Icons are loaded lazily per visible row and cached in memory so the list appears immediately.
 */
object InstalledAppsProvider {

    @Volatile
    private var cachedApps: List<LaunchableAppInfo>? = null
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()

    fun getCachedApps(): List<LaunchableAppInfo>? = cachedApps

    fun getCachedIcon(packageName: String): ImageBitmap? = iconCache[packageName]

    suspend fun loadLaunchableApps(context: Context, forceRefresh: Boolean = false): List<LaunchableAppInfo> {
        if (!forceRefresh) {
            cachedApps?.let { return it }
        }
        return withContext(Dispatchers.IO) {
            val packageManager = context.packageManager
            val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val resolvedActivities = try {
                packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            } catch (_: Exception) {
                packageManager.queryIntentActivities(launcherIntent, 0)
            }

            val list = resolvedActivities
                .distinctBy { it.activityInfo.packageName }
                .filter { it.activityInfo.packageName != context.packageName }
                .mapNotNull { resolveInfo ->
                    try {
                        val packageName = resolveInfo.activityInfo.packageName
                        val label = resolveInfo.loadLabel(packageManager).toString()
                        LaunchableAppInfo(packageName = packageName, appName = label, icon = iconCache[packageName])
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
