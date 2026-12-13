package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.em
import coil.compose.AsyncImage
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipInputStream

@Serializable
data class CustomEmojiEntry(
    val value: String,
    val label: String,
    val imagePath: String? = null
)

val LocalCustomEmojiFontFamily = compositionLocalOf<FontFamily?> { null }
val LocalCustomEmojiImageMap = compositionLocalOf<Map<String, File>> { emptyMap() }
val LocalCustomEmojiInlineContent = compositionLocalOf<Map<String, InlineTextContent>?> { null }

object CustomEmojiPackManager {

    private const val PACK_DIR_NAME = "custom_emoji_pack"
    private const val MANIFEST_FILE_NAME = "manifest.json"
    private const val FONT_FILE_NAME = "emoji_font.ttf"
    private const val MAX_RECENTS = 24
    private const val RECENT_DELIMITER = "\u001F"

    private val IMAGE_EXTENSIONS = setOf("png", "webp", "gif", "jpg", "jpeg")
    private val FONT_EXTENSIONS = setOf("ttf", "otf", "ttc")
    private val CODEPOINT_PREFIX_REGEX = Regex("^(?:emoji_u|u(?=[0-9a-f]{4,}))", RegexOption.IGNORE_CASE)
    private val HEX_TOKEN_REGEX = Regex("^[0-9a-f]{2,6}$", RegexOption.IGNORE_CASE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Volatile
    private var cachedFontPath: String? = null

    @Volatile
    private var cachedFontFamily: FontFamily? = null

    @Volatile
    private var cachedManifestPath: String? = null

    @Volatile
    private var cachedEntries: List<CustomEmojiEntry>? = null

    @Volatile
    private var cachedImageMapPath: String? = null

    @Volatile
    private var cachedImageMap: Map<String, File>? = null

    sealed interface ImportResult {
        data class Success(val displayName: String, val type: String, val count: Int) : ImportResult
        data class Failure(val reason: String) : ImportResult
    }

    fun getActivePackName(prefs: PreferenceManager): String? {
        val path = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
            ?.takeIf { it.isNotBlank() } ?: return null
        if (!File(path).exists()) return null
        return prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_NAME, null)
            ?.takeIf { it.isNotBlank() } ?: File(path).name
    }

    fun getActivePackType(prefs: PreferenceManager): String {
        val path = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
            ?.takeIf { it.isNotBlank() } ?: return ""
        if (!File(path).exists()) return ""
        return prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_TYPE, "") ?: ""
    }

    fun getActiveEmojiFontFile(prefs: PreferenceManager): File? {
        if (getActivePackType(prefs) != "font") return null
        val path = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
            ?.takeIf { it.isNotBlank() } ?: return null
        val file = File(path)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun getCustomEmojiFontFamily(prefs: PreferenceManager): FontFamily? {
        if (getActivePackType(prefs) != "font") return null
        val path = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
            ?.takeIf { it.isNotBlank() } ?: return null
        if (cachedFontPath == path && cachedFontFamily != null) return cachedFontFamily
        val file = File(path)
        if (!file.exists()) return null
        return try {
            val tf = Typeface.createFromFile(file)
            val ff = FontFamily(tf)
            cachedFontPath = path
            cachedFontFamily = ff
            ff
        } catch (_: Throwable) {
            null
        }
    }

    fun loadCustomPackEntries(prefs: PreferenceManager): List<CustomEmojiEntry> {
        val type = getActivePackType(prefs)
        if (type != "images" && type != "text") return emptyList()
        val path = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
            ?.takeIf { it.isNotBlank() } ?: return emptyList()
        if (cachedManifestPath == path && cachedEntries != null) {
            return cachedEntries!!
        }
        return try {
            val file = File(path)
            if (!file.exists()) return emptyList()
            val list = json.decodeFromString<List<CustomEmojiEntry>>(file.readText())
            cachedManifestPath = path
            cachedEntries = list
            list
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun clearCustomEmojiPack(context: Context, prefs: PreferenceManager) {
        cachedFontPath = null
        cachedFontFamily = null
        cachedManifestPath = null
        cachedEntries = null
        cachedImageMapPath = null
        cachedImageMap = null
        try {
            File(context.filesDir, PACK_DIR_NAME).deleteRecursively()
        } catch (_: Throwable) {}
        prefs.remove(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH)
        prefs.remove(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_NAME)
        prefs.remove(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_TYPE)
    }

    fun getImageEmojiMap(prefs: PreferenceManager): Map<String, File> {
        if (getActivePackType(prefs) != "images") return emptyMap()
        val path = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
            ?.takeIf { it.isNotBlank() } ?: return emptyMap()
        if (cachedImageMapPath == path && cachedImageMap != null) return cachedImageMap!!
        val entries = loadCustomPackEntries(prefs)
        if (entries.isEmpty()) return emptyMap()
        val map = LinkedHashMap<String, File>(entries.size)
        for (entry in entries) {
            val img = entry.imagePath?.let { File(it) }?.takeIf { it.exists() } ?: continue
            if (entry.value.isNotBlank()) {
                map.putIfAbsent(entry.value, img)
            }
        }
        // Sort keys longest-first so ZWJ/multi-codepoint emojis match before their prefixes
        val sorted = LinkedHashMap<String, File>(map.size)
        map.entries.sortedByDescending { it.key.length }.forEach { (k, v) -> sorted[k] = v }
        cachedImageMapPath = path
        cachedImageMap = sorted
        return sorted
    }

    fun getRecentEmojis(prefs: PreferenceManager): List<String> {
        val raw = prefs.getString(PreferenceManager.KEY_SMS_RECENT_EMOJIS, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(RECENT_DELIMITER).filter { it.isNotBlank() }
    }

    fun clearRecentEmojis(prefs: PreferenceManager) {
        prefs.remove(PreferenceManager.KEY_SMS_RECENT_EMOJIS)
    }

    fun isEmojiCodePoint(cp: Int): Boolean {
        return cp in 0x1F000..0x1FAFF ||
            cp in 0x2600..0x27BF ||
            cp in 0x2300..0x23FF ||
            cp in 0x2B00..0x2BFF ||
            cp in 0x1F1E6..0x1F1FF ||
            cp == 0x200D ||
            cp == 0xFE0F ||
            cp == 0x20E3 ||
            cp in 0x1F3FB..0x1F3FF
    }

    fun appendTextWithCustomEmojis(
        builder: AnnotatedString.Builder,
        text: String,
        customFontFamily: FontFamily?,
        customImageMap: Map<String, File>
    ) {
        if (text.isEmpty()) return
        if (customFontFamily == null && customImageMap.isEmpty()) {
            builder.append(text)
            return
        }

        val imageKeys = if (customImageMap.isNotEmpty()) customImageMap.keys.toList() else emptyList()
        var i = 0
        var plainStart = 0

        fun flushPlain(endIdx: Int) {
            if (endIdx <= plainStart) return
            val sub = text.substring(plainStart, endIdx)
            if (customFontFamily == null) {
                builder.append(sub)
            } else {
                appendWithEmojiFontRuns(builder, sub, customFontFamily)
            }
        }

        while (i < text.length) {
            var matchedKey: String? = null
            if (imageKeys.isNotEmpty()) {
                for (k in imageKeys) {
                    if (text.startsWith(k, startIndex = i)) {
                        matchedKey = k
                        break
                    }
                }
            }
            if (matchedKey != null) {
                flushPlain(i)
                builder.appendInlineContent(id = matchedKey, alternateText = matchedKey)
                i += matchedKey.length
                plainStart = i
            } else {
                i++
            }
        }
        flushPlain(text.length)
    }

    private fun appendWithEmojiFontRuns(
        builder: AnnotatedString.Builder,
        text: String,
        fontFamily: FontFamily
    ) {
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val charCount = Character.charCount(cp)
            val isEmoji = isEmojiCodePoint(cp) && cp != 0x200D && cp != 0xFE0F
            if (isEmoji) {
                val runStart = i
                i += charCount
                while (i < text.length) {
                    val nextCp = text.codePointAt(i)
                    if (isEmojiCodePoint(nextCp)) {
                        i += Character.charCount(nextCp)
                    } else {
                        break
                    }
                }
                val startOffset = builder.length
                builder.append(text.substring(runStart, i))
                builder.addStyle(
                    style = SpanStyle(fontFamily = fontFamily),
                    start = startOffset,
                    end = builder.length
                )
            } else {
                val runStart = i
                i += charCount
                while (i < text.length) {
                    val nextCp = text.codePointAt(i)
                    if (isEmojiCodePoint(nextCp) && nextCp != 0x200D && nextCp != 0xFE0F) {
                        break
                    }
                    i += Character.charCount(nextCp)
                }
                builder.append(text.substring(runStart, i))
            }
        }
    }

    fun buildEmojiInlineContent(customImageMap: Map<String, File>): Map<String, InlineTextContent> {
        if (customImageMap.isEmpty()) return emptyMap()
        val result = HashMap<String, InlineTextContent>(customImageMap.size)
        for ((token, file) in customImageMap) {
            result[token] = InlineTextContent(
                placeholder = Placeholder(
                    width = 1.25.em,
                    height = 1.25.em,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                AsyncImage(
                    model = file,
                    contentDescription = token,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        return result
    }

    fun emojiFontVisualTransformation(customFontFamily: FontFamily?): VisualTransformation {
        if (customFontFamily == null) return VisualTransformation.None
        return VisualTransformation { original ->
            val annotated = buildAnnotatedString {
                appendWithEmojiFontRuns(this, original.text, customFontFamily)
            }
            TransformedText(annotated, OffsetMapping.Identity)
        }
    }

    fun recordRecentEmoji(prefs: PreferenceManager, emoji: String) {
        if (emoji.isBlank()) return
        val current = getRecentEmojis(prefs).toMutableList()
        current.remove(emoji)
        current.add(0, emoji)
        val trimmed = if (current.size > MAX_RECENTS) current.take(MAX_RECENTS) else current
        prefs.setString(PreferenceManager.KEY_SMS_RECENT_EMOJIS, trimmed.joinToString(RECENT_DELIMITER))
    }

    fun importEmojiPack(context: Context, prefs: PreferenceManager, uri: Uri): ImportResult {
        val displayName = resolveDisplayName(context, uri)
        val ext = displayName.substringAfterLast('.', "").lowercase(Locale.ROOT)
        val tempFile = File(context.cacheDir, "emoji_import_${System.currentTimeMillis()}.tmp")

        return try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return ImportResult.Failure("Could not open selected file")

            if (!tempFile.exists() || tempFile.length() == 0L) {
                return ImportResult.Failure("Selected file is empty")
            }

            val detectedKind = detectPackKind(tempFile, ext)
            val packDir = File(context.filesDir, PACK_DIR_NAME)
            val stagingDir = File(context.filesDir, "${PACK_DIR_NAME}_staging_${System.currentTimeMillis()}")
            stagingDir.mkdirs()

            val result: ImportResult = when (detectedKind) {
                "font" -> {
                    val destFont = File(stagingDir, FONT_FILE_NAME)
                    tempFile.copyTo(destFont, overwrite = true)
                    val tf = try {
                        Typeface.createFromFile(destFont)
                    } catch (_: Throwable) {
                        null
                    }
                    if (tf == null) {
                        stagingDir.deleteRecursively()
                        return ImportResult.Failure("Invalid font file")
                    }
                    commitStagingDir(stagingDir, packDir)
                    val finalFont = File(packDir, FONT_FILE_NAME)
                    cachedFontPath = finalFont.absolutePath
                    cachedFontFamily = FontFamily(Typeface.createFromFile(finalFont))
                    cachedManifestPath = null
                    cachedEntries = null
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, finalFont.absolutePath)
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_NAME, displayName)
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_TYPE, "font")
                    ImportResult.Success(displayName, "font", 0)
                }
                "zip" -> {
                    val entries = unpackZipToStaging(tempFile, stagingDir, packDir)
                    if (entries.isEmpty()) {
                        stagingDir.deleteRecursively()
                        return ImportResult.Failure("No emojis found in archive")
                    }
                    val manifestFile = File(stagingDir, MANIFEST_FILE_NAME)
                    manifestFile.writeText(json.encodeToString(entries))
                    commitStagingDir(stagingDir, packDir)
                    val finalManifest = File(packDir, MANIFEST_FILE_NAME)
                    cachedFontPath = null
                    cachedFontFamily = null
                    cachedManifestPath = finalManifest.absolutePath
                    cachedEntries = entries
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, finalManifest.absolutePath)
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_NAME, displayName)
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_TYPE, "images")
                    ImportResult.Success(displayName, "images", entries.size)
                }
                "json", "text" -> {
                    val rawText = tempFile.readText()
                    val entries = parseTextOrJsonEntries(rawText)
                    if (entries.isEmpty()) {
                        stagingDir.deleteRecursively()
                        return ImportResult.Failure("No emojis found in file")
                    }
                    val manifestFile = File(stagingDir, MANIFEST_FILE_NAME)
                    manifestFile.writeText(json.encodeToString(entries))
                    commitStagingDir(stagingDir, packDir)
                    val finalManifest = File(packDir, MANIFEST_FILE_NAME)
                    cachedFontPath = null
                    cachedFontFamily = null
                    cachedManifestPath = finalManifest.absolutePath
                    cachedEntries = entries
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, finalManifest.absolutePath)
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_NAME, displayName)
                    prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_TYPE, "text")
                    ImportResult.Success(displayName, "text", entries.size)
                }
                else -> {
                    stagingDir.deleteRecursively()
                    ImportResult.Failure("Unsupported file format")
                }
            }
            result
        } catch (_: Throwable) {
            ImportResult.Failure("Failed to import emoji pack")
        } finally {
            try { tempFile.delete() } catch (_: Throwable) {}
        }
    }

    private fun commitStagingDir(stagingDir: File, targetDir: File) {
        if (targetDir.exists()) {
            targetDir.deleteRecursively()
        }
        if (!stagingDir.renameTo(targetDir)) {
            stagingDir.copyRecursively(targetDir, overwrite = true)
            stagingDir.deleteRecursively()
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val name = c.getString(0)
                    if (!name.isNullOrBlank()) return name
                }
            }
        } catch (_: Throwable) {}
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "custom_emoji_pack"
    }

    private fun detectPackKind(file: File, ext: String): String {
        if (ext in FONT_EXTENSIONS) return "font"
        if (ext == "zip") return "zip"
        if (ext == "json") return "json"
        if (ext == "txt") return "text"

        val header = ByteArray(16)
        val read = file.inputStream().use { it.read(header) }
        if (read >= 4) {
            // ZIP magic PK\x03\x04
            if (header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()) return "zip"
            // TTF / OTF / TTC magic
            val tag = String(header, 0, 4, Charsets.US_ASCII)
            if (tag == "OTTO" || tag == "ttcf" || tag == "true" ||
                (header[0] == 0x00.toByte() && header[1] == 0x01.toByte() && header[2] == 0x00.toByte() && header[3] == 0x00.toByte())
            ) {
                return "font"
            }
        }
        val snippet = file.readText().trimStart()
        if (snippet.startsWith("{") || snippet.startsWith("[")) return "json"
        return if (snippet.isNotEmpty()) "text" else ""
    }

    private fun unpackZipToStaging(zipFile: File, stagingDir: File, finalPackDir: File): List<CustomEmojiEntry> {
        val imagesStaging = File(stagingDir, "images").apply { mkdirs() }
        val imagesFinalDir = File(finalPackDir, "images")
        val canonicalStaging = imagesStaging.canonicalPath + File.separator
        val extractedImages = mutableListOf<Pair<String, File>>()
        var jsonConfigText: String? = null

        ZipInputStream(zipFile.inputStream().buffered()).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val entryName = entry.name
                val fileName = entryName.substringAfterLast('/')
                if (!entry.isDirectory && !entryName.contains("__MACOSX") && !fileName.startsWith(".")) {
                    val lower = fileName.lowercase(Locale.ROOT)
                    val entryExt = lower.substringAfterLast('.', "")
                    if (lower == "emojis.json" || lower == "pack.json" || lower == "manifest.json") {
                        jsonConfigText = zis.readBytes().toString(Charsets.UTF_8)
                    } else if (entryExt in IMAGE_EXTENSIONS) {
                        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
                        val outFile = File(imagesStaging, safeName)
                        if (outFile.canonicalPath.startsWith(canonicalStaging)) {
                            FileOutputStream(outFile).use { zis.copyTo(it) }
                            extractedImages.add(entryName to File(imagesFinalDir, safeName))
                        }
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val cfg = jsonConfigText
        val mappedFromJson = cfg?.let { parseZipJsonMetadata(it) }.orEmpty()
        if (extractedImages.isEmpty() && cfg != null) {
            return parseTextOrJsonEntries(cfg)
        }

        return extractedImages.map { (origName, finalFile) ->
            val baseName = origName.substringAfterLast('/').substringBeforeLast('.')
            val mappedEmoji = mappedFromJson[origName] ?: mappedFromJson[origName.substringAfterLast('/')] ?: mappedFromJson[baseName]
            val decodedUnicode = mappedEmoji ?: decodeCodepointFilename(baseName)
            val value = decodedUnicode ?: ":${baseName.lowercase(Locale.ROOT)}:"
            val readableLabel = buildString {
                if (decodedUnicode != null) {
                    val cp = decodedUnicode.codePointAt(0)
                    Character.getName(cp)?.lowercase(Locale.ROOT)?.let { append(it).append(' ') }
                }
                append(baseName.replace('_', ' ').replace('-', ' '))
            }.trim()
            CustomEmojiEntry(
                value = value,
                label = readableLabel,
                imagePath = finalFile.absolutePath
            )
        }
    }

    private fun decodeCodepointFilename(baseName: String): String? {
        val cleaned = CODEPOINT_PREFIX_REGEX.replace(baseName.trim(), "")
        val parts = cleaned.split('-', '_').filter { it.isNotBlank() }
        if (parts.isEmpty() || parts.any { !HEX_TOKEN_REGEX.matches(it) }) return null
        val codePoints = parts.mapNotNull { it.toIntOrNull(16) }
        if (codePoints.isEmpty() || codePoints.any { it < 0x20 || !Character.isValidCodePoint(it) }) return null
        val hasHighEmoji = codePoints.any { it >= 0x2000 }
        if (!hasHighEmoji) return null
        return buildString {
            codePoints.forEach { appendCodePoint(it) }
        }
    }

    private fun parseZipJsonMetadata(raw: String): Map<String, String> {
        val map = mutableMapOf<String, String>()
        try {
            val root = json.parseToJsonElement(raw)
            when (root) {
                is JsonObject -> {
                    for ((k, v) in root) {
                        if (v is JsonPrimitive && v.isString) {
                            map[k] = v.content
                        }
                    }
                }
                is JsonArray -> {
                    for (el in root) {
                        if (el is JsonObject) {
                            val file = el["file"]?.jsonPrimitive?.contentOrNull
                                ?: el["image"]?.jsonPrimitive?.contentOrNull
                                ?: el["name"]?.jsonPrimitive?.contentOrNull
                            val emoji = el["emoji"]?.jsonPrimitive?.contentOrNull
                                ?: el["value"]?.jsonPrimitive?.contentOrNull
                                ?: el["shortcode"]?.jsonPrimitive?.contentOrNull
                            if (!file.isNullOrBlank() && !emoji.isNullOrBlank()) {
                                map[file] = emoji
                            }
                        }
                    }
                }
                else -> {}
            }
        } catch (_: Throwable) {}
        return map
    }

    private fun parseTextOrJsonEntries(raw: String): List<CustomEmojiEntry> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        if (trimmed.startsWith("[") || trimmed.startsWith("{")) {
            try {
                val root = json.parseToJsonElement(trimmed)
                val list = mutableListOf<CustomEmojiEntry>()
                when (root) {
                    is JsonArray -> {
                        for (el in root) {
                            when (el) {
                                is JsonPrimitive -> {
                                    val v = el.contentOrNull?.trim().orEmpty()
                                    if (v.isNotEmpty()) list.add(CustomEmojiEntry(v, unicodeLabelFor(v)))
                                }
                                is JsonObject -> {
                                    val value = (el["emoji"] ?: el["value"] ?: el["char"])?.jsonPrimitive?.contentOrNull?.trim()
                                    val name = (el["name"] ?: el["label"] ?: el["keywords"])?.jsonPrimitive?.contentOrNull?.trim()
                                    if (!value.isNullOrEmpty()) {
                                        list.add(CustomEmojiEntry(value, name ?: unicodeLabelFor(value)))
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                    is JsonObject -> {
                        val emojisArray = root["emojis"] as? JsonArray
                        if (emojisArray != null) {
                            return parseTextOrJsonEntries(emojisArray.toString())
                        }
                        for ((k, v) in root) {
                            if (v is JsonPrimitive && v.isString && v.content.isNotBlank()) {
                                list.add(CustomEmojiEntry(v.content, "$k ${unicodeLabelFor(v.content)}".trim()))
                            }
                        }
                    }
                    else -> {}
                }
                if (list.isNotEmpty()) return list
            } catch (_: Throwable) {}
        }

        // Plain text: one emoji/kaomoji per line, or whitespace/comma-separated tokens
        val lines = trimmed.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }
        val entries = mutableListOf<CustomEmojiEntry>()
        for (line in lines) {
            val tokens = if (line.contains(',')) line.split(',') else listOf(line)
            for (tok in tokens) {
                val clean = tok.trim()
                if (clean.isNotEmpty()) {
                    entries.add(CustomEmojiEntry(clean, unicodeLabelFor(clean)))
                }
            }
        }
        return entries
    }

    private fun unicodeLabelFor(value: String): String {
        val sb = StringBuilder()
        var i = 0
        while (i < value.length) {
            val cp = value.codePointAt(i)
            i += Character.charCount(cp)
            if (cp == 0xFE0F || cp == 0x200D) continue
            Character.getName(cp)?.let {
                if (sb.isNotEmpty()) sb.append(' ')
                sb.append(it.lowercase(Locale.ROOT))
            }
        }
        return sb.toString().ifBlank { value }
    }

    fun invalidateCaches() {
        cachedFontPath = null
        cachedFontFamily = null
        cachedManifestPath = null
        cachedEntries = null
        cachedImageMapPath = null
        cachedImageMap = null
    }

    /**
     * Remaps stored custom emoji pack paths and image manifest entries after a backup restore
     * so packs work seamlessly across app installs or flavors.
     */
    fun remapPackAfterRestore(context: Context, prefs: PreferenceManager) {
        invalidateCaches()
        val packDir = File(context.filesDir, PACK_DIR_NAME)
        val rawPath = prefs.getString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, null)
        if (!rawPath.isNullOrBlank()) {
            val targetName = File(rawPath).name
            val resolvedFile = File(packDir, targetName)
            if (resolvedFile.exists() && resolvedFile.isFile) {
                prefs.setString(PreferenceManager.KEY_SMS_CUSTOM_EMOJI_PACK_PATH, resolvedFile.absolutePath)
            }
        }
        val manifestFile = File(packDir, MANIFEST_FILE_NAME)
        val imagesDir = File(packDir, "images")
        if (manifestFile.exists() && manifestFile.isFile && imagesDir.exists() && imagesDir.isDirectory) {
            runCatching {
                val entries = json.decodeFromString<List<CustomEmojiEntry>>(manifestFile.readText())
                var changed = false
                val updated = entries.map { entry ->
                    val oldImg = entry.imagePath
                    if (!oldImg.isNullOrBlank()) {
                        val mappedImg = File(imagesDir, File(oldImg).name)
                        if (mappedImg.exists() && mappedImg.absolutePath != oldImg) {
                            changed = true
                            entry.copy(imagePath = mappedImg.absolutePath)
                        } else entry
                    } else entry
                }
                if (changed) {
                    manifestFile.writeText(json.encodeToString(updated))
                }
            }
        }
    }
}
