package com.coolappstore.everdialer.by.svhp.controller.util

data class ChatBackgroundSpec(
    val type: String = "none",
    val path: String = "",
    val zoom: Float = 1f,
    val panX: Float = 0f,
    val panY: Float = 0f,
    val dim: Float = 0f,
    val blur: Float = 0f,
    val videoSpeed: Float = 1.0f,
    val legacyUri: String? = null
) {
    val file: java.io.File?
        get() = path.takeIf { it.isNotBlank() }?.let { java.io.File(it) }?.takeIf { it.exists() }
    val hasCustomBackground: Boolean
        get() = type == "wallpaper" || ((type == "picture" || type == "video") && file != null) || !legacyUri.isNullOrBlank()
}

/**
 * Manages per-chat and global customization for SMS conversations:
 * - Custom Background (none / wallpaper / picture / video with zoom, pan, dim, blur & speed)
 * - Legacy Wallpaper URI fallback
 * - Solid Background Color (ARGB Int)
 * - Outgoing Bubble Color (ARGB Int)
 * - Incoming Bubble Color (ARGB Int)
 * - Chat Text Size (sp Float)
 */
object SmsChatCustomizationManager {

    private const val PREF_KEY_GLOBAL_WALLPAPER_URI = "sms_custom_global_wallpaper_uri"
    private const val PREF_KEY_GLOBAL_BG_COLOR = "sms_custom_global_bg_color"
    private const val PREF_KEY_GLOBAL_OUTGOING_COLOR = "sms_custom_global_outgoing_color"
    private const val PREF_KEY_GLOBAL_INCOMING_COLOR = "sms_custom_global_incoming_color"
    private const val PREF_KEY_GLOBAL_AUTO_COLOR_BG = "sms_custom_global_auto_color_bg"
    private const val PREF_KEY_GLOBAL_AUTO_COLOR_OUTGOING = "sms_custom_global_auto_color_outgoing"
    private const val PREF_KEY_GLOBAL_AUTO_COLOR_INCOMING = "sms_custom_global_auto_color_incoming"
    private const val PREF_KEY_GLOBAL_TEXT_SIZE = "sms_custom_global_text_size"
    private const val PREF_KEY_GLOBAL_CONTAINER_STYLE = "sms_custom_global_container_style"

    const val CONTAINER_STYLE_DEFAULT = "default"
    const val CONTAINER_STYLE_BUBBLE = "bubble"

    const val ELEMENT_CHAT_TOP_BAR = "chat_top_bar"
    const val ELEMENT_CHAT_BOTTOM_BAR = "chat_bottom_bar"
    const val ELEMENT_CHAT_BUBBLES = "chat_bubbles"

    fun normalizeAddress(address: String?): String {
        if (address == null) return ""
        val digits = address.filter { it.isDigit() }
        if (digits.length >= 7) return digits.takeLast(10)
        return address.filter { it.isLetterOrDigit() }.lowercase()
    }

    fun bgPrefix(address: String = ""): String {
        val norm = normalizeAddress(address)
        return if (norm.isNotBlank()) "sms_chat_$norm" else "sms_chat_global"
    }

    fun getBackgroundSpecForScope(prefs: PreferenceManager, address: String = ""): ChatBackgroundSpec {
        val prefix = bgPrefix(address)
        val type = prefs.getString("${prefix}_bg_type", "none") ?: "none"
        val path = prefs.getString("${prefix}_bg_path", "") ?: ""
        val legacyKey = normalizeAddress(address).let { norm ->
            if (norm.isNotBlank()) "sms_custom_wallpaper_uri_$norm" else PREF_KEY_GLOBAL_WALLPAPER_URI
        }
        val legacyUri = prefs.getString(legacyKey, null)?.takeIf { it.isNotBlank() }
        return ChatBackgroundSpec(
            type = if (type == "none" && legacyUri != null) "legacy" else type,
            path = path,
            zoom = prefs.getFloat("${prefix}_bg_zoom", 1f),
            panX = prefs.getFloat("${prefix}_bg_pan_x", 0f),
            panY = prefs.getFloat("${prefix}_bg_pan_y", 0f),
            dim = prefs.getFloat("${prefix}_bg_dim", 0f),
            blur = prefs.getFloat("${prefix}_bg_blur", 0f),
            videoSpeed = prefs.getFloat("${prefix}_bg_video_speed", 1.0f),
            legacyUri = legacyUri
        )
    }

    fun getBackgroundSpec(prefs: PreferenceManager, address: String = ""): ChatBackgroundSpec {
        if (normalizeAddress(address).isNotBlank()) {
            val chatSpec = getBackgroundSpecForScope(prefs, address)
            if (chatSpec.hasCustomBackground) return chatSpec
        }
        return getBackgroundSpecForScope(prefs, "")
    }

    fun clearBackgroundSpec(context: android.content.Context, prefs: PreferenceManager, address: String = "") {
        val prefix = bgPrefix(address)
        listOf("type", "path", "zoom", "pan_x", "pan_y", "dim", "blur", "video_speed").forEach { suffix ->
            prefs.remove("${prefix}_bg_${suffix}")
        }
        setWallpaperUri(prefs, address, null)
        BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
    }

    fun setWallpaperBackground(context: android.content.Context, prefs: PreferenceManager, address: String = "") {
        val prefix = bgPrefix(address)
        prefs.setString("${prefix}_bg_type", "wallpaper")
        prefs.setString("${prefix}_bg_path", "")
        setWallpaperUri(prefs, address, null)
        setBackgroundColor(prefs, address, null)
        BackgroundMediaManager.pruneOrphanedBackgrounds(context, prefs)
    }

    // ── Wallpaper URI ───────────────────────────────────────────────────────────

    fun getWallpaperUri(prefs: PreferenceManager, address: String = ""): String? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val chatUri = prefs.getString("sms_custom_wallpaper_uri_$norm", null)
            if (!chatUri.isNullOrBlank()) return chatUri
        }
        return prefs.getString(PREF_KEY_GLOBAL_WALLPAPER_URI, null)?.takeIf { it.isNotBlank() }
    }

    fun setWallpaperUri(prefs: PreferenceManager, address: String, uri: String?) {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            if (uri != null) prefs.setString("sms_custom_wallpaper_uri_$norm", uri)
            else prefs.remove("sms_custom_wallpaper_uri_$norm")
        } else {
            if (uri != null) prefs.setString(PREF_KEY_GLOBAL_WALLPAPER_URI, uri)
            else prefs.remove(PREF_KEY_GLOBAL_WALLPAPER_URI)
        }
    }

    // ── Background Color (ARGB) ──────────────────────────────────────────────────

    fun getBackgroundColor(prefs: PreferenceManager, address: String = ""): Int? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_bg_color_$norm"
            val c = prefs.getInt(key, -1)
            if (c != -1) return c
        }
        val global = prefs.getInt(PREF_KEY_GLOBAL_BG_COLOR, -1)
        return if (global != -1) global else null
    }

    fun setBackgroundColor(prefs: PreferenceManager, address: String, color: Int?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_bg_color_$norm" else PREF_KEY_GLOBAL_BG_COLOR
        if (color != null) prefs.setInt(key, color) else prefs.remove(key)
    }

    // ── Outgoing Bubble Color (ARGB) ─────────────────────────────────────────────

    fun getOutgoingBubbleColor(prefs: PreferenceManager, address: String = ""): Int? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_outgoing_color_$norm"
            val c = prefs.getInt(key, -1)
            if (c != -1) return c
        }
        val global = prefs.getInt(PREF_KEY_GLOBAL_OUTGOING_COLOR, -1)
        return if (global != -1) global else null
    }

    fun setOutgoingBubbleColor(prefs: PreferenceManager, address: String, color: Int?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_outgoing_color_$norm" else PREF_KEY_GLOBAL_OUTGOING_COLOR
        if (color != null) prefs.setInt(key, color) else prefs.remove(key)
    }

    // ── Incoming Bubble Color (ARGB) ─────────────────────────────────────────────

    fun getIncomingBubbleColor(prefs: PreferenceManager, address: String = ""): Int? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_incoming_color_$norm"
            val c = prefs.getInt(key, -1)
            if (c != -1) return c
        }
        val global = prefs.getInt(PREF_KEY_GLOBAL_INCOMING_COLOR, -1)
        return if (global != -1) global else null
    }

    fun setIncomingBubbleColor(prefs: PreferenceManager, address: String, color: Int?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_incoming_color_$norm" else PREF_KEY_GLOBAL_INCOMING_COLOR
        if (color != null) prefs.setInt(key, color) else prefs.remove(key)
    }

    // ── Automatic Contact Color ─────────────────────────────────────────────────

    fun isAutoContactColorBg(prefs: PreferenceManager, address: String = ""): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_auto_color_bg_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean(PREF_KEY_GLOBAL_AUTO_COLOR_BG, false)
    }

    fun setAutoContactColorBg(prefs: PreferenceManager, address: String, enabled: Boolean) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_auto_color_bg_$norm" else PREF_KEY_GLOBAL_AUTO_COLOR_BG
        prefs.setBoolean(key, enabled)
    }

    fun isAutoContactColorOutgoing(prefs: PreferenceManager, address: String = ""): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_auto_color_outgoing_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean(PREF_KEY_GLOBAL_AUTO_COLOR_OUTGOING, false)
    }

    fun setAutoContactColorOutgoing(prefs: PreferenceManager, address: String, enabled: Boolean) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_auto_color_outgoing_$norm" else PREF_KEY_GLOBAL_AUTO_COLOR_OUTGOING
        prefs.setBoolean(key, enabled)
    }

    fun isAutoContactColorIncoming(prefs: PreferenceManager, address: String = ""): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_auto_color_incoming_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean(PREF_KEY_GLOBAL_AUTO_COLOR_INCOMING, false)
    }

    fun setAutoContactColorIncoming(prefs: PreferenceManager, address: String, enabled: Boolean) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_auto_color_incoming_$norm" else PREF_KEY_GLOBAL_AUTO_COLOR_INCOMING
        prefs.setBoolean(key, enabled)
    }

    private fun contactSeedArgb(contactName: String?, address: String): Int {
        val trimmedName = contactName?.trim().orEmpty()
        val colorKey = when {
            trimmedName.isNotEmpty() -> trimmedName
            address.trim().isNotEmpty() -> address.trim()
            else -> "unknown_caller"
        }
        val palette = com.coolappstore.everdialer.by.svhp.view.components.avatarColors
        val chosen = palette[kotlin.math.abs(colorKey.hashCode()) % palette.size]
        return (0xFF shl 24) or
            (((chosen.red * 255f).toInt() and 0xFF) shl 16) or
            (((chosen.green * 255f).toInt() and 0xFF) shl 8) or
            ((chosen.blue * 255f).toInt() and 0xFF)
    }

    fun resolveContactAutoBackgroundColorInt(contactName: String?, address: String, isDark: Boolean): Int {
        val seed = contactSeedArgb(contactName, address)
        val base = if (isDark) 0xFF121216.toInt() else 0xFFFDFCFE.toInt()
        val ratio = if (isDark) 0.18f else 0.08f
        return androidx.core.graphics.ColorUtils.blendARGB(base, seed, ratio)
    }

    fun resolveContactAutoOutgoingColorInt(contactName: String?, address: String, isDark: Boolean): Int {
        val seed = contactSeedArgb(contactName, address)
        return if (isDark) {
            androidx.core.graphics.ColorUtils.blendARGB(seed, 0xFF000000.toInt(), 0.12f)
        } else {
            seed
        }
    }

    fun resolveContactAutoIncomingColorInt(contactName: String?, address: String, isDark: Boolean): Int {
        val seed = contactSeedArgb(contactName, address)
        val base = if (isDark) 0xFF1E1E24.toInt() else 0xFFFFFFFF.toInt()
        val ratio = if (isDark) 0.32f else 0.18f
        return androidx.core.graphics.ColorUtils.blendARGB(base, seed, ratio)
    }

    /**
     * Resolves the effective chat canvas solid color ARGB integer, honoring per-chat overrides
     * (media/solid/auto) before global settings (media/solid/auto). Returns `null` when a media
     * wallpaper/picture/video takes precedence or when the default theme surface should be used.
     */
    fun resolveEffectiveBackgroundColorInt(
        prefs: PreferenceManager,
        address: String,
        contactName: String?,
        isDark: Boolean
    ): Int? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            if (getBackgroundSpecForScope(prefs, address).hasCustomBackground) return null
            val perChatSolid = prefs.getInt("sms_custom_bg_color_$norm", -1)
            if (perChatSolid != -1) return perChatSolid
            val perChatAutoKey = "sms_custom_auto_color_bg_$norm"
            if (prefs.contains(perChatAutoKey)) {
                return if (prefs.getBoolean(perChatAutoKey, false)) {
                    resolveContactAutoBackgroundColorInt(contactName, address, isDark)
                } else null
            }
        }
        if (getBackgroundSpecForScope(prefs, "").hasCustomBackground) return null
        val globalSolid = prefs.getInt(PREF_KEY_GLOBAL_BG_COLOR, -1)
        if (globalSolid != -1) return globalSolid
        if (prefs.getBoolean(PREF_KEY_GLOBAL_AUTO_COLOR_BG, false)) {
            return resolveContactAutoBackgroundColorInt(contactName, address, isDark)
        }
        return null
    }

    fun shouldSuppressBackgroundMediaForPerChatAutoColor(prefs: PreferenceManager, address: String): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isBlank()) return false
        if (getBackgroundSpecForScope(prefs, address).hasCustomBackground) return false
        if (prefs.getInt("sms_custom_bg_color_$norm", -1) != -1) return false
        val perChatAutoKey = "sms_custom_auto_color_bg_$norm"
        return prefs.contains(perChatAutoKey) && prefs.getBoolean(perChatAutoKey, false)
    }

    fun resolveEffectiveOutgoingColorInt(
        prefs: PreferenceManager,
        address: String,
        contactName: String?,
        isDark: Boolean
    ): Int? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val perChatSolid = prefs.getInt("sms_custom_outgoing_color_$norm", -1)
            if (perChatSolid != -1) return perChatSolid
            val perChatAutoKey = "sms_custom_auto_color_outgoing_$norm"
            if (prefs.contains(perChatAutoKey)) {
                return if (prefs.getBoolean(perChatAutoKey, false)) {
                    resolveContactAutoOutgoingColorInt(contactName, address, isDark)
                } else null
            }
        }
        val globalSolid = prefs.getInt(PREF_KEY_GLOBAL_OUTGOING_COLOR, -1)
        if (globalSolid != -1) return globalSolid
        if (prefs.getBoolean(PREF_KEY_GLOBAL_AUTO_COLOR_OUTGOING, false)) {
            return resolveContactAutoOutgoingColorInt(contactName, address, isDark)
        }
        return null
    }

    fun resolveEffectiveIncomingColorInt(
        prefs: PreferenceManager,
        address: String,
        contactName: String?,
        isDark: Boolean
    ): Int? {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val perChatSolid = prefs.getInt("sms_custom_incoming_color_$norm", -1)
            if (perChatSolid != -1) return perChatSolid
            val perChatAutoKey = "sms_custom_auto_color_incoming_$norm"
            if (prefs.contains(perChatAutoKey)) {
                return if (prefs.getBoolean(perChatAutoKey, false)) {
                    resolveContactAutoIncomingColorInt(contactName, address, isDark)
                } else null
            }
        }
        val globalSolid = prefs.getInt(PREF_KEY_GLOBAL_INCOMING_COLOR, -1)
        if (globalSolid != -1) return globalSolid
        if (prefs.getBoolean(PREF_KEY_GLOBAL_AUTO_COLOR_INCOMING, false)) {
            return resolveContactAutoIncomingColorInt(contactName, address, isDark)
        }
        return null
    }

    // ── Text Size (sp) ───────────────────────────────────────────────────────────

    fun getTextSize(prefs: PreferenceManager, address: String = ""): Float {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_text_size_$norm"
            val s = prefs.getFloat(key, -1f)
            if (s > 0f) return s
        }
        val global = prefs.getFloat(PREF_KEY_GLOBAL_TEXT_SIZE, -1f)
        if (global > 0f) return global
        return prefs.getFloat(PreferenceManager.KEY_SMS_CHAT_TEXT_SIZE, PreferenceManager.DEFAULT_SMS_CHAT_TEXT_SIZE)
    }

    fun setTextSize(prefs: PreferenceManager, address: String, sizeSp: Float?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_text_size_$norm" else PREF_KEY_GLOBAL_TEXT_SIZE
        if (sizeSp != null && sizeSp > 0f) prefs.setFloat(key, sizeSp) else prefs.remove(key)
    }

    // ── Message Container Style ──────────────────────────────────────────────────

    fun getContainerStyle(prefs: PreferenceManager, address: String = ""): String {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val chatStyle = prefs.getString("sms_custom_container_style_$norm", null)
            if (chatStyle == CONTAINER_STYLE_DEFAULT || chatStyle == CONTAINER_STYLE_BUBBLE) {
                return chatStyle
            }
        }
        val global = prefs.getString(PREF_KEY_GLOBAL_CONTAINER_STYLE, null)
        return if (global == CONTAINER_STYLE_BUBBLE) CONTAINER_STYLE_BUBBLE else CONTAINER_STYLE_DEFAULT
    }

    fun setContainerStyle(prefs: PreferenceManager, address: String, style: String?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_container_style_$norm" else PREF_KEY_GLOBAL_CONTAINER_STYLE
        if (style == CONTAINER_STYLE_DEFAULT || style == CONTAINER_STYLE_BUBBLE) {
            prefs.setString(key, style)
        } else {
            prefs.remove(key)
        }
    }

    // ── Blur Effects ─────────────────────────────────────────────────────────────

    fun isBlurEffectsMasterEnabled(prefs: PreferenceManager, address: String = ""): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_blur_master_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean("sms_blur_master_global", prefs.getBoolean(PreferenceManager.KEY_BLUR_EFFECTS, false))
    }

    fun setBlurEffectsMasterEnabled(prefs: PreferenceManager, address: String, enabled: Boolean?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_blur_master_$norm" else "sms_blur_master_global"
        if (enabled != null) prefs.setBoolean(key, enabled) else prefs.remove(key)
    }

    fun isElementBlurEnabled(prefs: PreferenceManager, address: String, element: String): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_blur_${element}_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean("sms_blur_${element}_global", false)
    }

    fun setElementBlurEnabled(prefs: PreferenceManager, address: String, element: String, enabled: Boolean?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_blur_${element}_$norm" else "sms_blur_${element}_global"
        if (enabled != null) prefs.setBoolean(key, enabled) else prefs.remove(key)
    }

    fun getElementBlurConfig(prefs: PreferenceManager, address: String = "", element: String): BlurElementConfig {
        val norm = normalizeAddress(address)
        val prefix = if (norm.isNotBlank()) "sms_blur_cfg_${element}_$norm" else "sms_blur_cfg_${element}_global"
        val fallbackPrefix = "sms_blur_cfg_${element}_global"

        val blurRadiusDp = prefs.getFloat("${prefix}_blur", prefs.getFloat("${fallbackPrefix}_blur", 18f))
        val saturation = prefs.getFloat("${prefix}_saturation", prefs.getFloat("${fallbackPrefix}_saturation", 1.2f))

        return BlurElementConfig(
            blurRadiusDp = blurRadiusDp,
            saturation = saturation
        )
    }

    fun setElementBlurConfig(prefs: PreferenceManager, address: String = "", element: String, config: BlurElementConfig) {
        val norm = normalizeAddress(address)
        val prefix = if (norm.isNotBlank()) "sms_blur_cfg_${element}_$norm" else "sms_blur_cfg_${element}_global"
        prefs.setFloat("${prefix}_blur", config.blurRadiusDp)
        prefs.setFloat("${prefix}_saturation", config.saturation)
    }

    fun isTranslucentBars(prefs: PreferenceManager, address: String = ""): Boolean {
        return isBlurEffectsMasterEnabled(prefs, address) &&
            (isElementBlurEnabled(prefs, address, ELEMENT_CHAT_TOP_BAR) || isElementBlurEnabled(prefs, address, ELEMENT_CHAT_BOTTOM_BAR))
    }

    fun isTranslucentBubbles(prefs: PreferenceManager, address: String = ""): Boolean {
        return isBlurEffectsMasterEnabled(prefs, address) && isElementBlurEnabled(prefs, address, ELEMENT_CHAT_BUBBLES)
    }

    // ── Reset ────────────────────────────────────────────────────────────────────

    fun resetChatCustomization(prefs: PreferenceManager, address: String) {
        val norm = normalizeAddress(address)
        val prefix = bgPrefix(address)
        listOf("type", "path", "zoom", "pan_x", "pan_y", "dim", "blur", "video_speed").forEach { suffix ->
            prefs.remove("${prefix}_bg_${suffix}")
        }
        if (norm.isNotBlank()) {
            prefs.remove("sms_custom_wallpaper_uri_$norm")
            prefs.remove("sms_custom_bg_color_$norm")
            prefs.remove("sms_custom_outgoing_color_$norm")
            prefs.remove("sms_custom_incoming_color_$norm")
            prefs.remove("sms_custom_auto_color_bg_$norm")
            prefs.remove("sms_custom_auto_color_outgoing_$norm")
            prefs.remove("sms_custom_auto_color_incoming_$norm")
            prefs.remove("sms_custom_text_size_$norm")
            prefs.remove("sms_custom_container_style_$norm")
            prefs.remove("sms_blur_master_$norm")
            listOf(ELEMENT_CHAT_TOP_BAR, ELEMENT_CHAT_BOTTOM_BAR, ELEMENT_CHAT_BUBBLES).forEach { el ->
                prefs.remove("sms_blur_${el}_$norm")
                prefs.remove("sms_blur_cfg_${el}_${norm}_blur")
                prefs.remove("sms_blur_cfg_${el}_${norm}_saturation")
            }
        } else {
            prefs.remove(PREF_KEY_GLOBAL_WALLPAPER_URI)
            prefs.remove(PREF_KEY_GLOBAL_BG_COLOR)
            prefs.remove(PREF_KEY_GLOBAL_OUTGOING_COLOR)
            prefs.remove(PREF_KEY_GLOBAL_INCOMING_COLOR)
            prefs.remove(PREF_KEY_GLOBAL_AUTO_COLOR_BG)
            prefs.remove(PREF_KEY_GLOBAL_AUTO_COLOR_OUTGOING)
            prefs.remove(PREF_KEY_GLOBAL_AUTO_COLOR_INCOMING)
            prefs.remove(PREF_KEY_GLOBAL_TEXT_SIZE)
            prefs.remove(PREF_KEY_GLOBAL_CONTAINER_STYLE)
            prefs.remove("sms_blur_master_global")
            listOf(ELEMENT_CHAT_TOP_BAR, ELEMENT_CHAT_BOTTOM_BAR, ELEMENT_CHAT_BUBBLES).forEach { el ->
                prefs.remove("sms_blur_${el}_global")
                prefs.remove("sms_blur_cfg_${el}_global_blur")
                prefs.remove("sms_blur_cfg_${el}_global_saturation")
            }
        }
    }
}
