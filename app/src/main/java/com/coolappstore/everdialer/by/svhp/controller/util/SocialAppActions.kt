package com.coolappstore.everdialer.by.svhp.controller.util

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import android.telephony.TelephonyManager
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat

// ── WhatsApp / Telegram / Google Meet "contact through" quick actions ──────
// Shared between the Contact Info "Social" card and the Dialpad's long-press menu, so both
// surfaces use the exact same install-detection, icon-loading, and launch behavior.

const val WHATSAPP_PACKAGE = "com.whatsapp"
const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"
val WHATSAPP_PACKAGES = setOf(WHATSAPP_PACKAGE, WHATSAPP_BUSINESS_PACKAGE)
const val OFFICIAL_TELEGRAM_PACKAGE = "org.telegram.messenger"
const val GOOGLE_MEET_PACKAGE = "com.google.android.apps.tachyon"
const val TRUECALLER_PACKAGE = "com.truecaller"
const val LINKEDIN_PACKAGE = "com.linkedin.android"

object SocialAppCache {
    private val installMap = java.util.concurrent.ConcurrentHashMap<String, Boolean>()
    private val iconMap = java.util.concurrent.ConcurrentHashMap<String, ImageBitmap>()

    fun isInstalled(context: Context, pkg: String): Boolean =
        installMap.getOrPut(pkg) {
            try {
                val appInfo = context.packageManager.getApplicationInfo(pkg, 0)
                appInfo.enabled
            } catch (_: Exception) { false }
        }

    fun isTelegramInstalled(context: Context): Boolean =
        installMap.getOrPut("telegram_client") {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?phone=0"))
                val handlers = context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
                    .mapNotNull { it.activityInfo?.packageName }
                    .filterNot { it == "android" || it.startsWith("com.android.internal") || it == context.packageName }
                    .filter { isInstalled(context, it) }
                handlers.isNotEmpty()
            } catch (_: Exception) { false }
        }

    fun getCachedIcon(key: String, loader: () -> ImageBitmap?): ImageBitmap? {
        val cached = iconMap[key]
        if (cached != null) return cached
        val loaded = try { loader() } catch (_: Exception) { null }
        if (loaded != null) iconMap[key] = loaded
        return loaded
    }

    fun clear() {
        installMap.clear()
        iconMap.clear()
    }
}

fun isPackageInstalled(context: Context, pkg: String): Boolean =
    SocialAppCache.isInstalled(context, pkg)

fun isAnyPackageInstalled(context: Context, packages: Set<String>): Boolean =
    packages.any { pkg -> isPackageInstalled(context, pkg) }

fun isWhatsAppInstalled(context: Context): Boolean = isPackageInstalled(context, WHATSAPP_PACKAGE)
fun isWhatsAppBusinessInstalled(context: Context): Boolean = isPackageInstalled(context, WHATSAPP_BUSINESS_PACKAGE)

fun drawableToImageBitmap(drawable: android.graphics.drawable.Drawable): ImageBitmap {
    val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 96
    val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 96
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap.asImageBitmap()
}

/** Loads the real launcher icon of WhatsApp if installed. */
fun getWhatsAppIcon(context: Context): ImageBitmap? {
    if (!isWhatsAppInstalled(context)) return null
    return SocialAppCache.getCachedIcon(WHATSAPP_PACKAGE) {
        try { drawableToImageBitmap(context.packageManager.getApplicationIcon(WHATSAPP_PACKAGE)) } catch (_: Exception) { null }
    }
}

/** Loads the real launcher icon of WhatsApp Business if installed. */
fun getWhatsAppBusinessIcon(context: Context): ImageBitmap? {
    if (!isWhatsAppBusinessInstalled(context)) return null
    return SocialAppCache.getCachedIcon(WHATSAPP_BUSINESS_PACKAGE) {
        try { drawableToImageBitmap(context.packageManager.getApplicationIcon(WHATSAPP_BUSINESS_PACKAGE)) } catch (_: Exception) { null }
    }
}

/** Telegram has many third-party clients/forks. Rather than guessing a package name, this
 *  resolves the exact same "tg://resolve" intent used to actually open the chat, and loads the
 *  icon of whichever app is registered to handle it — so the icon shown always matches an app
 *  that will really open. If the official Telegram app is one of the installed handlers, its icon
 *  is used; otherwise the first genuine handler is used. Android's own "Open with…" chooser
 *  (which has its own generic share icon and isn't a real Telegram client) is always excluded. */
fun getTelegramIcon(context: Context): ImageBitmap? {
    return SocialAppCache.getCachedIcon("telegram_icon") {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?phone=0"))
        val packageManager = context.packageManager
        val handlers = try {
            packageManager.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
        } catch (_: Exception) { emptyList() }
            .mapNotNull { it.activityInfo?.packageName }
            .filterNot { it == "android" || it.startsWith("com.android.internal") || it == context.packageName }
            .filter { isPackageInstalled(context, it) }
            .distinct()

        val chosenPackage = handlers.firstOrNull { it == OFFICIAL_TELEGRAM_PACKAGE } ?: handlers.firstOrNull() ?: return@getCachedIcon null
        try { drawableToImageBitmap(packageManager.getApplicationIcon(chosenPackage)) } catch (_: Exception) { null }
    }
}

/** True if at least one Telegram-capable app (official app or a fork) is installed, using the
 *  same tg:// resolution Telegram chat/call actions rely on. */
fun isTelegramInstalled(context: Context): Boolean =
    SocialAppCache.isTelegramInstalled(context)

/** True if Google Meet is installed on the device. */
fun isGoogleMeetInstalled(context: Context): Boolean = isPackageInstalled(context, GOOGLE_MEET_PACKAGE)

/** Loads Google Meet's real launcher icon if it's installed. */
fun getGoogleMeetIcon(context: Context): ImageBitmap? {
    if (!isGoogleMeetInstalled(context)) return null
    return SocialAppCache.getCachedIcon(GOOGLE_MEET_PACKAGE) {
        try {
            drawableToImageBitmap(context.packageManager.getApplicationIcon(GOOGLE_MEET_PACKAGE))
        } catch (_: Exception) { null }
    }
}

/** True if Truecaller is installed on the device. */
fun isTruecallerInstalled(context: Context): Boolean = isPackageInstalled(context, TRUECALLER_PACKAGE)

/** Loads Truecaller's real launcher icon if it's installed. */
fun getTruecallerIcon(context: Context): ImageBitmap? {
    if (!isTruecallerInstalled(context)) return null
    return SocialAppCache.getCachedIcon(TRUECALLER_PACKAGE) {
        try {
            drawableToImageBitmap(context.packageManager.getApplicationIcon(TRUECALLER_PACKAGE))
        } catch (_: Exception) { null }
    }
}

/** Best-effort device region (e.g. "IN", "US"), preferring the live network over the SIM's home
 *  country and finally the locale, so numbers typed without a country code can still be resolved
 *  to a full international number. */
private fun getDeviceCountryIso(context: Context): String? {
    return try {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        tm?.networkCountryIso?.takeIf { it.isNotBlank() }
            ?: tm?.simCountryIso?.takeIf { it.isNotBlank() }
            ?: context.resources.configuration.locales[0]?.country?.takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }?.uppercase()
}

/** Turns a locally-typed number (no leading "+") into a full E.164 international number using
 *  the device's region, e.g. "9807654321" -> "+919807654321" for a device in India. This must
 *  run through Android's own formatter rather than any manual digit-stripping: naive "drop a
 *  leading 0" heuristics corrupt numbers where a 0 legitimately appears elsewhere (e.g.
 *  "9807654321"), and WhatsApp's own web-link handler rejects/mangles numbers that aren't
 *  already in full international form. Falls back to the plain digits (old behavior) if E.164
 *  conversion isn't possible, so a number is still passed through rather than blocked entirely. */
private fun toInternationalNumber(context: Context, phoneNumber: String): String {
    val trimmed = phoneNumber.trim()
    if (trimmed.startsWith("+")) return trimmed.filter { it.isDigit() || it == '+' }

    val digitsOnly = trimmed.filter { it.isDigit() }
    if (digitsOnly.isEmpty()) return digitsOnly

    val countryIso = getDeviceCountryIso(context)
    if (countryIso != null) {
        val e164 = try { PhoneNumberUtils.formatNumberToE164(digitsOnly, countryIso) } catch (_: Exception) { null }
        if (!e164.isNullOrBlank()) return e164
    }
    return digitsOnly
}

/** Opens a WhatsApp chat with [phoneNumber]. If [message] is provided, pre-fills the message. Targets standard WhatsApp specifically. */
fun openWhatsAppChat(context: Context, phoneNumber: String, message: String? = null): Boolean {
    if (!isWhatsAppInstalled(context) && !isAnyPackageInstalled(context, WHATSAPP_PACKAGES)) return false
    val clean = toInternationalNumber(context, phoneNumber)
    if (clean.isEmpty()) return false
    val uriStr = if (!message.isNullOrBlank()) {
        "https://wa.me/$clean?text=${Uri.encode(message)}"
    } else {
        "https://wa.me/$clean"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
        if (isWhatsAppInstalled(context)) {
            setPackage(WHATSAPP_PACKAGE)
        }
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) { false }
    }
}

/** Opens a WhatsApp Business chat with [phoneNumber]. If [message] is provided, pre-fills the message. Targets WhatsApp Business specifically. */
fun openWhatsAppBusinessChat(context: Context, phoneNumber: String, message: String? = null): Boolean {
    if (!isWhatsAppBusinessInstalled(context)) return false
    val clean = toInternationalNumber(context, phoneNumber)
    if (clean.isEmpty()) return false
    val uriStr = if (!message.isNullOrBlank()) {
        "https://wa.me/$clean?text=${Uri.encode(message)}"
    } else {
        "https://wa.me/$clean"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).apply {
        setPackage(WHATSAPP_BUSINESS_PACKAGE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) { false }
    }
}

/** Opens a Telegram chat with [phoneNumber] via Android's own app chooser. If [message] is provided, pre-fills the message. Returns false if no Telegram-capable app is installed. */
fun openTelegramChat(context: Context, phoneNumber: String, message: String? = null): Boolean {
    val clean = phoneNumber.filter { it.isDigit() || it == '+' }
    val uriStr = if (!message.isNullOrBlank()) {
        "tg://msg?text=${Uri.encode(message)}"
    } else {
        "tg://resolve?phone=$clean"
    }
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriStr))
    val handlers = try { context.packageManager.queryIntentActivities(intent, 0) } catch (_: Exception) { emptyList() }
    if (handlers.isEmpty()) {
        val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse("tg://resolve?phone=$clean"))
        return try {
            context.startActivity(Intent.createChooser(fallbackIntent, "Open with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) { false }
    }
    return try {
        context.startActivity(Intent.createChooser(intent, "Open with").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: Exception) { false }
}

/** Opens the Google Meet app without targeting any particular contact. Returns false if it isn't installed. */
fun openGoogleMeetApp(context: Context): Boolean {
    val launchIntent = try { context.packageManager.getLaunchIntentForPackage(GOOGLE_MEET_PACKAGE) } catch (_: Exception) { null }
        ?: return false
    return try {
        context.startActivity(launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: Exception) { false }
}

// The custom action + explicit-component pair the stock Contacts app fires at Meet's own
// "Voice call" / "Video call" quick-action rows (visible as the ContactsAudioActionActivity /
// ContactsVideoActionActivity activity-aliases in `adb shell dumpsys package` or Settings → App
// info → Meet → "Set as default" style activity listings). Standard ACTION_CALL/ACTION_VIEW on a
// tel: Uri does NOT resolve to Meet — Meet doesn't register for those — which is why calls need to
// target this action and these exact components directly instead.
private const val TACHYON_CALL_ACTION = "com.google.android.apps.tachyon.action.CALL"
private const val TACHYON_VIDEO_ACTION_ACTIVITY = "com.google.android.apps.tachyon.ContactsVideoActionActivity"
private const val TACHYON_AUDIO_ACTION_ACTIVITY = "com.google.android.apps.tachyon.ContactsAudioActionActivity"

private fun hasCallPhonePermission(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED

/**
 * Fires the exact intent (custom action + explicit component) that the stock Contacts app fires
 * at Meet's own call-through-Meet activity aliases, for an arbitrary [phoneNumber] — this works
 * regardless of whether the number belongs to a Google-synced contact, unlike the ContactsContract
 * data-row lookup below. Requires CALL_PHONE, which these aliases are permission-protected by.
 */
private fun startTachyonCallActivity(context: Context, phoneNumber: String, activityClass: String): Boolean {
    if (!hasCallPhonePermission(context)) return false
    val clean = phoneNumber.filter { it.isDigit() || it == '+' }
    if (clean.isEmpty()) return false
    return try {
        val intent = Intent(TACHYON_CALL_ACTION, Uri.parse("tel:$clean")).apply {
            setClassName(GOOGLE_MEET_PACKAGE, activityClass)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) { false }
}

/**
 * Actually places a Google Meet video call to [phoneNumber] (Meet, formerly Duo, natively
 * supports calling a phone number the same way a regular VoIP call app does). Falls back to just
 * opening the Meet app if the CALL_PHONE permission hasn't been granted or the direct-call intent
 * can't be resolved, so the user still lands somewhere useful instead of nothing happening.
 * Returns false only if Google Meet isn't installed at all.
 */
fun startGoogleMeetCall(context: Context, phoneNumber: String): Boolean {
    if (!isPackageInstalled(context, GOOGLE_MEET_PACKAGE)) return false
    if (startTachyonCallActivity(context, phoneNumber, TACHYON_VIDEO_ACTION_ACTIVITY)) return true
    return openGoogleMeetApp(context)
}

private const val MIME_MEET_VIDEO_CALL = "vnd.android.cursor.item/com.google.android.apps.tachyon.phone"
private const val MIME_MEET_AUDIO_CALL = "vnd.android.cursor.item/com.google.android.apps.tachyon.phone.audio"

/**
 * Looks up the ContactsContract.Data row Google Meet itself registers for a synced contact —
 * the same mechanism the stock Contacts app uses to show "Voice call" / "Video call" through Meet
 * as native quick actions, so firing ACTION_VIEW on it starts a real Meet call directly instead of
 * only opening the app. Mirrors [findWhatsAppCallDataUri]. Only used as a secondary attempt now,
 * since it only finds a row for contacts Meet has actually synced — [startTachyonCallActivity]
 * above works for any number and is tried first.
 */
private fun findGoogleMeetCallDataUri(context: Context, phoneNumber: String, mimeType: String): Uri? {
    if (!isGoogleMeetInstalled(context)) return null
    if (!hasReadContactsPermission(context)) return null
    val digits = phoneNumber.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    return try {
        val cr = context.contentResolver
        cr.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.Data._ID, ContactsContract.Data.CONTACT_ID),
            "${ContactsContract.Data.MIMETYPE} = ?",
            arrayOf(mimeType),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val dataId = cursor.getLong(0)
                val contactId = cursor.getLong(1)
                if (contactHasMatchingNumber(cr, contactId, digits)) {
                    return ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, dataId)
                }
            }
            null
        }
    } catch (_: Exception) { null }
}

/** Starts a real Google Meet voice call to [phoneNumber]. Tries the same custom action + explicit
 *  component the stock Contacts app fires for its "Voice call" quick action first (works for any
 *  number); if that can't be resolved (e.g. CALL_PHONE not granted), falls back to a Meet-synced
 *  contact's registered call shortcut, then to just opening the Meet app. Returns false only if
 *  Google Meet isn't installed at all. */
fun startGoogleMeetVoiceCall(context: Context, phoneNumber: String): Boolean {
    if (!isGoogleMeetInstalled(context)) return false
    if (startTachyonCallActivity(context, phoneNumber, TACHYON_AUDIO_ACTION_ACTIVITY)) return true
    val uri = findGoogleMeetCallDataUri(context, phoneNumber, MIME_MEET_AUDIO_CALL)
    if (uri != null) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        } catch (_: Exception) { /* fall through */ }
    }
    return openGoogleMeetApp(context)
}

/** Starts a real Google Meet video call to [phoneNumber]. Tries the same custom action + explicit
 *  component the stock Contacts app fires for its "Video call" quick action first (works for any
 *  number); if that can't be resolved, falls back to a Meet-synced contact's registered call
 *  shortcut, then to just opening the Meet app. Returns false only if Google Meet isn't installed
 *  at all. */
fun startGoogleMeetVideoCall(context: Context, phoneNumber: String): Boolean {
    if (!isGoogleMeetInstalled(context)) return false
    if (startTachyonCallActivity(context, phoneNumber, TACHYON_VIDEO_ACTION_ACTIVITY)) return true
    val uri = findGoogleMeetCallDataUri(context, phoneNumber, MIME_MEET_VIDEO_CALL)
    if (uri != null) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        } catch (_: Exception) { /* fall through */ }
    }
    return openGoogleMeetApp(context)
}

private fun hasReadContactsPermission(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

/** Returns true if the raw contact behind Android Contacts row [contactId] has a saved phone
 *  number matching [digits] (via the same lenient suffix-matching rule used elsewhere in the app). */
private fun contactHasMatchingNumber(cr: ContentResolver, contactId: Long, digits: String): Boolean {
    return try {
        cr.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
            arrayOf(contactId.toString()),
            null
        )?.use { c ->
            while (c.moveToNext()) {
                val num = c.getString(0) ?: continue
                if (numbersLikelyMatch(num, digits)) return true
            }
            false
        } ?: false
    } catch (_: Exception) { false }
}

/**
 * Looks up the ContactsContract.Data row WhatsApp itself registers for a synced contact — this is
 * the same mechanism the stock Android Contacts/Dialer apps use to show "WhatsApp Voice call" /
 * "WhatsApp Video call" as native quick actions, so firing ACTION_VIEW on it starts a real
 * WhatsApp call directly instead of only opening the chat.
 */
private fun findWhatsAppCallDataUri(context: Context, phoneNumber: String, mimeType: String): Uri? {
    if (!isAnyPackageInstalled(context, WHATSAPP_PACKAGES)) return null
    if (!hasReadContactsPermission(context)) return null
    val digits = phoneNumber.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    return try {
        val cr = context.contentResolver
        cr.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.Data._ID, ContactsContract.Data.CONTACT_ID),
            "${ContactsContract.Data.MIMETYPE} = ?",
            arrayOf(mimeType),
            null
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val dataId = cursor.getLong(0)
                val contactId = cursor.getLong(1)
                if (contactHasMatchingNumber(cr, contactId, digits)) {
                    return ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, dataId)
                }
            }
            null
        }
    } catch (_: Exception) { null }
}

private const val MIME_WHATSAPP_VOICE_CALL = "vnd.android.cursor.item/vnd.com.whatsapp.voip.call"
private const val MIME_WHATSAPP_VIDEO_CALL = "vnd.android.cursor.item/vnd.com.whatsapp.video.call"
private const val MIME_WHATSAPP_BUSINESS_VOICE_CALL = "vnd.android.cursor.item/vnd.com.whatsapp.w4b.voip.call"
private const val MIME_WHATSAPP_BUSINESS_VIDEO_CALL = "vnd.android.cursor.item/vnd.com.whatsapp.w4b.video.call"

/** Starts a real WhatsApp voice call to [phoneNumber] if this contact is WhatsApp-synced on the
 *  device. Falls back to opening the WhatsApp chat when direct-call shortcut isn't available. */
fun startWhatsAppVoiceCall(context: Context, phoneNumber: String): Boolean {
    if (!isWhatsAppInstalled(context) && !isAnyPackageInstalled(context, WHATSAPP_PACKAGES)) return false
    val uri = findWhatsAppCallDataUri(context, phoneNumber, MIME_WHATSAPP_VOICE_CALL)
    if (uri != null) {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                if (isWhatsAppInstalled(context)) setPackage(WHATSAPP_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) { openWhatsAppChat(context, phoneNumber) }
    }
    return openWhatsAppChat(context, phoneNumber)
}

/** Starts a real WhatsApp video call to [phoneNumber] if this contact is WhatsApp-synced on the
 *  device. Falls back to opening the WhatsApp chat when direct-call shortcut isn't available. */
fun startWhatsAppVideoCall(context: Context, phoneNumber: String): Boolean {
    if (!isWhatsAppInstalled(context) && !isAnyPackageInstalled(context, WHATSAPP_PACKAGES)) return false
    val uri = findWhatsAppCallDataUri(context, phoneNumber, MIME_WHATSAPP_VIDEO_CALL)
    if (uri != null) {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                if (isWhatsAppInstalled(context)) setPackage(WHATSAPP_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) { openWhatsAppChat(context, phoneNumber) }
    }
    return openWhatsAppChat(context, phoneNumber)
}

/** Starts a real WhatsApp Business voice call to [phoneNumber] if synced on the device. */
fun startWhatsAppBusinessVoiceCall(context: Context, phoneNumber: String): Boolean {
    if (!isWhatsAppBusinessInstalled(context)) return false
    val uri = findWhatsAppCallDataUri(context, phoneNumber, MIME_WHATSAPP_BUSINESS_VOICE_CALL)
        ?: findWhatsAppCallDataUri(context, phoneNumber, MIME_WHATSAPP_VOICE_CALL)
    if (uri != null) {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(WHATSAPP_BUSINESS_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) { openWhatsAppBusinessChat(context, phoneNumber) }
    }
    return openWhatsAppBusinessChat(context, phoneNumber)
}

/** Starts a real WhatsApp Business video call to [phoneNumber] if synced on the device. */
fun startWhatsAppBusinessVideoCall(context: Context, phoneNumber: String): Boolean {
    if (!isWhatsAppBusinessInstalled(context)) return false
    val uri = findWhatsAppCallDataUri(context, phoneNumber, MIME_WHATSAPP_BUSINESS_VIDEO_CALL)
        ?: findWhatsAppCallDataUri(context, phoneNumber, MIME_WHATSAPP_VIDEO_CALL)
    if (uri != null) {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                setPackage(WHATSAPP_BUSINESS_PACKAGE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) { openWhatsAppBusinessChat(context, phoneNumber) }
    }
    return openWhatsAppBusinessChat(context, phoneNumber)
}

/**
 * Looks up a ContactsContract.Data row that a Telegram-capable app has registered for a synced
 * contact as a direct call action — the same mechanism findWhatsAppCallDataUri (above) uses for
 * WhatsApp. Unlike WhatsApp, Telegram (and its forks) don't share one single fixed MIME type
 * across versions/builds, so instead of an exact-string match this scans for any Data row whose
 * MIMETYPE merely mentions both "telegram" and "call" — still specific enough to avoid false
 * positives, but resilient to the exact suffix varying. [wantVideo] prefers a row whose MIMETYPE
 * also mentions "video" when one exists, falling back to whatever call-shaped row is found.
 */
private fun findTelegramCallDataUri(context: Context, phoneNumber: String, wantVideo: Boolean): Uri? {
    if (!isTelegramInstalled(context)) return null
    if (!hasReadContactsPermission(context)) return null
    val digits = phoneNumber.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    return try {
        val cr = context.contentResolver
        cr.query(
            ContactsContract.Data.CONTENT_URI,
            arrayOf(ContactsContract.Data._ID, ContactsContract.Data.CONTACT_ID, ContactsContract.Data.MIMETYPE),
            null, null, null
        )?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data._ID)
            val contactIdIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.CONTACT_ID)
            val mimeIdx = cursor.getColumnIndexOrThrow(ContactsContract.Data.MIMETYPE)
            var fallbackUri: Uri? = null
            while (cursor.moveToNext()) {
                val mime = cursor.getString(mimeIdx)?.lowercase() ?: continue
                if (!mime.contains("telegram") || !mime.contains("call")) continue
                val contactId = cursor.getLong(contactIdIdx)
                if (!contactHasMatchingNumber(cr, contactId, digits)) continue
                val uri = ContentUris.withAppendedId(ContactsContract.Data.CONTENT_URI, cursor.getLong(idIdx))
                if (mime.contains("video") == wantVideo) return uri
                if (fallbackUri == null) fallbackUri = uri
            }
            fallbackUri
        }
    } catch (_: Exception) { null }
}

/** Starts a real Telegram voice call to [phoneNumber] when this contact is Telegram-synced on the
 *  device with a registered call action (see findTelegramCallDataUri). Falls back to opening the
 *  Telegram chat (so the user can tap Call themselves) when no direct-call action is available —
 *  this is the common case, since most Telegram installs don't register one. Returns false only
 *  if no Telegram-capable app is installed. */
fun startTelegramVoiceCall(context: Context, phoneNumber: String): Boolean {
    if (!isTelegramInstalled(context)) return false
    val uri = findTelegramCallDataUri(context, phoneNumber, wantVideo = false)
    if (uri != null) {
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) { openTelegramChat(context, phoneNumber) }
    }
    return openTelegramChat(context, phoneNumber)
}

/** Starts a real Telegram video call to [phoneNumber] when this contact is Telegram-synced on the
 *  device with a registered call action (see findTelegramCallDataUri). Falls back to opening the
 *  Telegram chat (so the user can tap Video Call themselves) when no direct-call action is
 *  available. Returns false only if no Telegram-capable app is installed. */
fun startTelegramVideoCall(context: Context, phoneNumber: String): Boolean {
    if (!isTelegramInstalled(context)) return false
    val uri = findTelegramCallDataUri(context, phoneNumber, wantVideo = true)
    if (uri != null) {
        return try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) { openTelegramChat(context, phoneNumber) }
    }
    return openTelegramChat(context, phoneNumber)
}

/**
 * Opens Truecaller targeted at [phoneNumber] (so Truecaller searches/identifies or prepares to call
 * the number). Falls back to opening the Truecaller app if the specific number intent cannot be handled.
 * Returns false only if Truecaller is not installed.
 */
fun openTruecaller(context: Context, phoneNumber: String): Boolean {
    if (!isTruecallerInstalled(context)) return false
    val clean = phoneNumber.filter { it.isDigit() || it == '+' }
    if (clean.isEmpty()) return false

    // Attempt 1: ACTION_VIEW with tel: URI directed to Truecaller package
    val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse("tel:$clean")).apply {
        setPackage(TRUECALLER_PACKAGE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (viewIntent.resolveActivity(context.packageManager) != null) {
        return try {
            context.startActivity(viewIntent)
            true
        } catch (_: Exception) { false }
    }

    // Attempt 2: ACTION_DIAL directed to Truecaller package
    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
        setPackage(TRUECALLER_PACKAGE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (dialIntent.resolveActivity(context.packageManager) != null) {
        return try {
            context.startActivity(dialIntent)
            true
        } catch (_: Exception) { false }
    }

    // Attempt 3: Truecaller URI scheme search
    val customUriIntent = Intent(Intent.ACTION_VIEW, Uri.parse("truecaller://search?q=$clean")).apply {
        setPackage(TRUECALLER_PACKAGE)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (customUriIntent.resolveActivity(context.packageManager) != null) {
        return try {
            context.startActivity(customUriIntent)
            true
        } catch (_: Exception) { false }
    }

    // Attempt 4: Launch Truecaller directly
    val launchIntent = try { context.packageManager.getLaunchIntentForPackage(TRUECALLER_PACKAGE) } catch (_: Exception) { null }
    if (launchIntent != null) {
        return try {
            context.startActivity(launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: Exception) { false }
    }

    return false
}

fun isLinkedInInstalled(context: Context): Boolean = isPackageInstalled(context, LINKEDIN_PACKAGE)

fun getLinkedInIcon(context: Context): ImageBitmap? {
    if (!isLinkedInInstalled(context)) return null
    return SocialAppCache.getCachedIcon(LINKEDIN_PACKAGE) {
        try { drawableToImageBitmap(context.packageManager.getApplicationIcon(LINKEDIN_PACKAGE)) } catch (_: Exception) { null }
    }
}

fun openLinkedInSearch(context: Context, query: String): Boolean {
    val clean = query.trim()
    val url = if (clean.isNotEmpty()) {
        "https://www.linkedin.com/search/results/all/?keywords=${Uri.encode(clean)}"
    } else {
        "https://www.linkedin.com/"
    }
    return try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}

fun searchNumberOnWeb(context: Context, query: String): Boolean {
    val clean = query.trim()
    if (clean.isEmpty()) return false
    return try {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/search?q=${Uri.encode(clean)}")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        try {
            val fallback = Intent(android.app.SearchManager.QUERY).apply {
                action = Intent.ACTION_WEB_SEARCH
                putExtra(android.app.SearchManager.QUERY, clean)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
            true
        } catch (_: Exception) {
            false
        }
    }
}

const val DISCORD_PACKAGE = "com.discord"
const val INSTAGRAM_PACKAGE = "com.instagram.android"
const val MESSENGER_PACKAGE = "com.facebook.orca"
const val SNAPCHAT_PACKAGE = "com.snapchat.android"
const val X_TWITTER_PACKAGE = "com.twitter.android"
const val GOOGLE_CHAT_PACKAGE = "com.google.android.apps.dynamite"

fun getAppIconCached(context: Context, pkg: String): ImageBitmap? {
    if (!isPackageInstalled(context, pkg)) return null
    return SocialAppCache.getCachedIcon(pkg) {
        try { drawableToImageBitmap(context.packageManager.getApplicationIcon(pkg)) } catch (_: Exception) { null }
    }
}

fun getAppLabelOrFallback(context: Context, pkg: String, fallback: String): String =
    try {
        context.packageManager.getApplicationLabel(
            context.packageManager.getApplicationInfo(pkg, 0)
        ).toString()
    } catch (_: Exception) { fallback }

fun launchInstalledApp(context: Context, pkg: String): Boolean = try {
    val intent = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
    true
} catch (_: Exception) { false }

fun openSignalChat(context: Context, phoneNumber: String): Boolean {
    if (!isPackageInstalled(context, SIGNAL_PACKAGE)) return false
    val digits = phoneNumber.filter { it.isDigit() || it == '+' }
    if (digits.isNotEmpty()) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("sgnl://signal.me/#p/$digits")).apply {
                    setPackage(SIGNAL_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            return true
        } catch (_: Exception) { }
    }
    return launchInstalledApp(context, SIGNAL_PACKAGE)
}

fun openViberChat(context: Context, phoneNumber: String): Boolean {
    if (!isPackageInstalled(context, VIBER_PACKAGE)) return false
    val digits = phoneNumber.filter { it.isDigit() }
    if (digits.isNotEmpty()) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("viber://chat?number=%2B$digits")).apply {
                    setPackage(VIBER_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            return true
        } catch (_: Exception) { }
    }
    return launchInstalledApp(context, VIBER_PACKAGE)
}

fun openSkypeChat(context: Context, phoneNumber: String): Boolean {
    if (!isPackageInstalled(context, SKYPE_PACKAGE)) return false
    val digits = phoneNumber.filter { it.isDigit() }
    if (digits.isNotEmpty()) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("skype:+$digits?chat")).apply {
                    setPackage(SKYPE_PACKAGE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            return true
        } catch (_: Exception) { }
    }
    return launchInstalledApp(context, SKYPE_PACKAGE)
}

fun openWebUrl(context: Context, url: String): Boolean = try {
    context.startActivity(
        Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    )
    true
} catch (_: Exception) { false }
