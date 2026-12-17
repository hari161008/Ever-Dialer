package com.coolappstore.everdialer.by.svhp.controller.util

import android.app.Activity
import android.app.DownloadManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import com.coolappstore.everdialer.by.svhp.PLAYSTORE_APP_DETAILS_URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ReleaseInfo(
    val tagName: String,
    val apkUrl: String?,
    val releaseNotes: String? = null,
    val publishedAt: String? = null
)

private fun selectBestApkUrl(assets: org.json.JSONArray?): String? {
    if (assets == null) return null
    val candidates = mutableListOf<Pair<String, String>>()
    for (i in 0 until assets.length()) {
        val asset = assets.optJSONObject(i) ?: continue
        val name = asset.optString("name", "")
        val url = asset.optString("browser_download_url", "")
        if (name.endsWith(".apk", ignoreCase = true) && url.isNotBlank()) {
            candidates.add(name to url)
        }
    }
    if (candidates.isEmpty()) return null
    if (candidates.size == 1) return candidates[0].second

    val deviceAbis = Build.SUPPORTED_ABIS.map { it.lowercase(Locale.ROOT) }
    val primaryAbi = deviceAbis.firstOrNull().orEmpty()
    val knownAbis = listOf("arm64-v8a", "armeabi-v7a", "x86_64", "x86")

    return candidates.maxByOrNull { (rawName, _) ->
        val name = rawName.lowercase(Locale.ROOT)
        var score = 0
        if ("github" in name) score += 200
        if ("fdroid" in name || "f-droid" in name || "play" in name) score -= 200
        if ("unsigned" in name || "debug" in name) score -= 300
        if ("universal" in name || "all" in name) score += 40

        val matchingAbiIndex = deviceAbis.indexOfFirst { abi -> abi in name }
        if (matchingAbiIndex == 0 && primaryAbi.isNotEmpty()) score += 120
        else if (matchingAbiIndex > 0) score += (100 - matchingAbiIndex * 10)
        else {
            val mentionsOtherAbi = knownAbis.any { abi -> abi in name && abi !in deviceAbis }
            if (mentionsOtherAbi) score -= 150
        }
        score
    }?.second
}

private fun parseReleaseJson(json: JSONObject): ReleaseInfo {
    val tag = json.optString("tag_name", "")
    val apkUrl = selectBestApkUrl(json.optJSONArray("assets"))
    val notes = json.optString("body", "").trim().ifBlank { null }
    val publishedAt = json.optString("published_at", "").ifBlank { null }
    return ReleaseInfo(
        tagName = tag.trimStart('v', 'V'),
        apkUrl = apkUrl,
        releaseNotes = notes,
        publishedAt = publishedAt
    )
}

suspend fun fetchLatestRelease(apiUrl: String): ReleaseInfo? = withContext(Dispatchers.IO) {
    try {
        val connection = URL(apiUrl).openConnection() as HttpURLConnection
        connection.apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        if (connection.responseCode != 200) return@withContext null
        val body = connection.inputStream.bufferedReader().readText()
        parseReleaseJson(JSONObject(body))
    } catch (_: Exception) { null }
}

/**
 * Fetches the currently published app version from the Google Play Store web listing.
 * Returns null if the network request fails or if Google Play reports "Varies with device" /
 * does not expose a numeric version string.
 */
suspend fun fetchPlayStoreLatestRelease(
    playStoreUrl: String = PLAYSTORE_APP_DETAILS_URL
): ReleaseInfo? = withContext(Dispatchers.IO) {
    try {
        val separator = if ("?" in playStoreUrl) "&" else "?"
        val queryUrl = "$playStoreUrl${separator}hl=en&gl=US"
        val connection = URL(queryUrl).openConnection() as HttpURLConnection
        connection.apply {
            requestMethod = "GET"
            setRequestProperty(
                "User-Agent",
                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
            )
            setRequestProperty("Accept-Language", "en-US,en;q=0.9")
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        if (connection.responseCode != 200) return@withContext null
        val html = connection.inputStream.bufferedReader().readText()

        val version = Regex(""""141":\[\[\["(\d+(?:\.\d+)+)"\]\]""")
            .find(html)?.groupValues?.getOrNull(1)
            ?: Regex("""\[\[\["(\d+\.\d+(?:\.\d+)+)"\]\],\[\[\[\d+\]\]""")
                .find(html)?.groupValues?.getOrNull(1)
            ?: Regex("""Current Version.*?(\d+\.\d+(?:\.\d+)+)""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
                .find(html)?.groupValues?.getOrNull(1)
            ?: return@withContext null

        val publishedAt = Regex(""""146":\[\["([^"]+)"""")
            .find(html)?.groupValues?.getOrNull(1)

        ReleaseInfo(
            tagName = version.trimStart('v', 'V'),
            apkUrl = null,
            releaseNotes = null,
            publishedAt = publishedAt
        )
    } catch (_: Exception) {
        null
    }
}

/**
 * Fetches the release whose tag matches [version] (with or without a leading "v")
 * from the repo's full releases list. Used to show release notes for the
 * currently-installed version, so the user can compare it against the latest.
 */
suspend fun fetchReleaseForVersion(apiListUrl: String, version: String): ReleaseInfo? = withContext(Dispatchers.IO) {
    try {
        val connection = URL(apiListUrl).openConnection() as HttpURLConnection
        connection.apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/vnd.github+json")
            connectTimeout = 10_000
            readTimeout = 10_000
        }
        if (connection.responseCode != 200) return@withContext null
        val body = connection.inputStream.bufferedReader().readText()
        val array = org.json.JSONArray(body)
        val target = version.trimStart('v', 'V')
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val tag = obj.optString("tag_name", "").trimStart('v', 'V')
            if (tag == target) return@withContext parseReleaseJson(obj)
        }
        null
    } catch (_: Exception) { null }
}

fun isNewerVersion(latest: String, current: String): Boolean {
    fun parts(v: String) = v.split(".").mapNotNull { it.toIntOrNull() }
    val l = parts(latest); val c = parts(current)
    val len = maxOf(l.size, c.size)
    for (i in 0 until len) {
        val lp = l.getOrElse(i) { 0 }; val cp = c.getOrElse(i) { 0 }
        if (lp > cp) return true; if (lp < cp) return false
    }
    return false
}

private const val APK_FILE_NAME = "EverDialer_update.apk"

/**
 * App-private external downloads directory (with cache fallback). Avoids Scoped Storage
 * `-1.apk` filename collisions and read/delete permission failures on public Downloads.
 */
fun getApkDestinationFile(context: Context): File {
    val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        ?: File(context.cacheDir, "updates")
    if (!dir.exists()) dir.mkdirs()
    return File(dir, APK_FILE_NAME)
}

/**
 * Ensures the completed [DownloadManager] payload is present at [getApkDestinationFile].
 */
fun resolveDownloadedApkFile(context: Context, downloadId: Long, dm: DownloadManager): File {
    val dest = getApkDestinationFile(context)
    if (dest.exists() && dest.length() > 0L && isApkArchiveValid(context, dest)) {
        return dest
    }
    try {
        dm.openDownloadedFile(downloadId)?.use { pfd ->
            FileInputStream(pfd.fileDescriptor).use { input ->
                FileOutputStream(dest, false).use { output ->
                    input.copyTo(output)
                }
            }
        }
    } catch (_: Exception) {}
    return dest
}

fun isApkArchiveValid(context: Context, file: File): Boolean {
    if (!file.exists() || file.length() <= 0L) return false
    return try {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(file.absolutePath, PackageManager.PackageInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(file.absolutePath, 0)
        }
        info != null && info.packageName == context.packageName
    } catch (_: Exception) {
        false
    }
}

/**
 * Enqueue an APK download to app-private Downloads so DownloadManager always writes cleanly
 * to the exact target path without filename collisions across Android 8–16.
 * Returns the DownloadManager download ID, or null on failure.
 */
fun enqueueApkDownload(context: Context, apkUrl: String): Long? {
    return try {
        val file = getApkDestinationFile(context)
        if (file.exists()) file.delete()
        file.parentFile?.listFiles()?.forEach { child ->
            if (child.name.startsWith("EverDialer_update") && child.name.endsWith(".apk")) {
                try { child.delete() } catch (_: Exception) {}
            }
        }

        val request = DownloadManager.Request(Uri.parse(apkUrl)).apply {
            setTitle("Ever Dialer Update")
            setDescription("Downloading latest version…")
            setMimeType("application/vnd.android.package-archive")
            // Show during download only — no "completed" notification (we launch installer directly)
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
            if (context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) != null) {
                setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, APK_FILE_NAME)
            } else {
                setDestinationUri(Uri.fromFile(file))
            }
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
        }

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    } catch (_: Exception) { null }
}

private fun showToastOnMain(appContext: Context, message: String) {
    Handler(Looper.getMainLooper()).post {
        Toast.makeText(appContext, message, Toast.LENGTH_LONG).show()
    }
}

private fun launchInstallIntent(hostContext: Context, appContext: Context, intent: Intent): Boolean {
    return try {
        val activity = hostContext as? Activity
        if (activity != null && !activity.isFinishing && !activity.isDestroyed) {
            activity.startActivity(intent)
        } else {
            val newTaskIntent = Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            appContext.startActivity(newTaskIntent)
        }
        true
    } catch (_: Exception) {
        try {
            appContext.startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) {
            false
        }
    }
}

private fun clearDownloadedUpdateState(appContext: Context, file: File) {
    try { file.delete() } catch (_: Exception) {}
    try {
        PreferenceManager(appContext).remove(PreferenceManager.KEY_DOWNLOADED_UPDATE_VERSION)
    } catch (_: Exception) {}
}

/**
 * Trigger the PackageInstaller UI cleanly on Android 8–16 and delete the APK only on success.
 */
fun installApkAndScheduleDelete(context: Context, file: File) {
    val appCtx = context.applicationContext
    if (!file.exists() || file.length() <= 0L || !isApkArchiveValid(appCtx, file)) {
        clearDownloadedUpdateState(appCtx, file)
        showToastOnMain(
            appCtx,
            AppStrings.t("Downloaded update package is invalid or incomplete. Please try downloading again.")
        )
        return
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !appCtx.packageManager.canRequestPackageInstalls()) {
        val permIntent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${appCtx.packageName}")
        )
        launchInstallIntent(context, appCtx, permIntent)
        showToastOnMain(
            appCtx,
            AppStrings.t("Please allow installing unknown apps for Ever Dialer, then tap Install again.")
        )
        return
    }

    Thread {
        try {
            val packageInstaller = appCtx.packageManager.packageInstaller
            // Clean up any stale uncommitted sessions owned by our app to avoid session quota failures
            try {
                packageInstaller.mySessions.forEach { info ->
                    if (!info.isActive) {
                        try { packageInstaller.abandonSession(info.sessionId) } catch (_: Exception) {}
                    }
                }
            } catch (_: Exception) {}

            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL).apply {
                setAppPackageName(appCtx.packageName)
                setSize(file.length())
            }
            val sessionId = packageInstaller.createSession(params)
            var committed = false
            val session = packageInstaller.openSession(sessionId)
            try {
                FileInputStream(file).use { fis ->
                    session.openWrite("base.apk", 0, file.length()).use { os ->
                        fis.copyTo(os)
                        session.fsync(os)
                    }
                }

                val installResultAction = "${appCtx.packageName}.INSTALL_RESULT.$sessionId"
                val receiverRegistered = java.util.concurrent.atomic.AtomicBoolean(false)

                lateinit var resultReceiver: BroadcastReceiver
                resultReceiver = object : BroadcastReceiver() {
                    override fun onReceive(ctx: Context?, intent: Intent?) {
                        val status = intent?.getIntExtra(PackageInstaller.EXTRA_STATUS, -1) ?: -1
                        if (status == PackageInstaller.STATUS_PENDING_USER_ACTION) {
                            val confirmIntent = IntentCompat.getParcelableExtra(
                                intent!!,
                                Intent.EXTRA_INTENT,
                                Intent::class.java
                            )
                            if (confirmIntent == null || !launchInstallIntent(context, appCtx, confirmIntent)) {
                                if (receiverRegistered.compareAndSet(true, false)) {
                                    try { appCtx.unregisterReceiver(this) } catch (_: Exception) {}
                                }
                                try { packageInstaller.abandonSession(sessionId) } catch (_: Exception) {}
                                Handler(Looper.getMainLooper()).post { installApkLegacy(context, file) }
                            }
                            return
                        }

                        if (receiverRegistered.compareAndSet(true, false)) {
                            try { appCtx.unregisterReceiver(this) } catch (_: Exception) {}
                        }

                        when (status) {
                            PackageInstaller.STATUS_SUCCESS -> {
                                clearDownloadedUpdateState(appCtx, file)
                            }
                            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                                // User canceled installation; keep the verified APK for retry.
                            }
                            PackageInstaller.STATUS_FAILURE_CONFLICT -> {
                                val msg = intent?.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                                showToastOnMain(
                                    appCtx,
                                    AppStrings.t("Install failed: package conflict${if (!msg.isNullOrBlank()) " ($msg)" else ""}.")
                                )
                            }
                            PackageInstaller.STATUS_FAILURE,
                            PackageInstaller.STATUS_FAILURE_BLOCKED -> {
                                // Some OEM installers block PackageInstaller sessions; fall back cleanly to FileProvider VIEW.
                                Handler(Looper.getMainLooper()).post { installApkLegacy(context, file) }
                            }
                            else -> {
                                val msg = intent?.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                                showToastOnMain(
                                    appCtx,
                                    AppStrings.t("Install failed${if (!msg.isNullOrBlank()) ": $msg" else ""}")
                                )
                            }
                        }
                    }
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    appCtx.registerReceiver(resultReceiver, IntentFilter(installResultAction), Context.RECEIVER_EXPORTED)
                } else {
                    @Suppress("UnspecifiedRegisterReceiverFlag")
                    appCtx.registerReceiver(resultReceiver, IntentFilter(installResultAction))
                }
                receiverRegistered.set(true)

                val resultIntent = Intent(installResultAction).setPackage(appCtx.packageName)
                val piFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
                val pi = PendingIntent.getBroadcast(appCtx, sessionId, resultIntent, piFlags)
                session.commit(pi.intentSender)
                committed = true
            } finally {
                try { session.close() } catch (_: Exception) {}
                if (!committed) {
                    try { packageInstaller.abandonSession(sessionId) } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {
            Handler(Looper.getMainLooper()).post {
                installApkLegacy(context, file)
            }
        }
    }.start()
}

private fun installApkLegacy(context: Context, file: File) {
    val appCtx = context.applicationContext
    try {
        val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            FileProvider.getUriForFile(appCtx, "${appCtx.packageName}.provider", file)
        } else {
            Uri.fromFile(file)
        }
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (!launchInstallIntent(context, appCtx, intent)) {
            showToastOnMain(appCtx, AppStrings.t("Unable to open package installer."))
        }
    } catch (e: Exception) {
        showToastOnMain(appCtx, AppStrings.t("Install failed: ${e.message ?: "Package installer error"}"))
    }
}

// Keep old name for call-site compatibility
fun downloadAndInstallApk(context: Context, apkUrl: String) {
    enqueueApkDownload(context, apkUrl)
}

fun installApk(context: Context, file: File) = installApkAndScheduleDelete(context, file)
