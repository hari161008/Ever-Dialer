package com.modiprincekr.thedialer.controller.util

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Manages per-chat and global customization for SMS conversations:
 * - Wallpaper URI (internal storage image)
 * - Solid Background Color (ARGB Int)
 * - Outgoing Bubble Color (ARGB Int)
 * - Incoming Bubble Color (ARGB Int)
 * - Chat Text Size (sp Float)
 * - Expressive Animated PFP Shape (Shape Key String)
 */
object SmsChatCustomizationManager {

    private const val PREF_KEY_GLOBAL_WALLPAPER_URI = "sms_custom_global_wallpaper_uri"
    private const val PREF_KEY_GLOBAL_BG_COLOR = "sms_custom_global_bg_color"
    private const val PREF_KEY_GLOBAL_OUTGOING_COLOR = "sms_custom_global_outgoing_color"
    private const val PREF_KEY_GLOBAL_INCOMING_COLOR = "sms_custom_global_incoming_color"
    private const val PREF_KEY_GLOBAL_TEXT_SIZE = "sms_custom_global_text_size"
    private const val PREF_KEY_GLOBAL_PFP_SHAPE = "sms_custom_global_pfp_shape"
    private const val PREF_KEY_GLOBAL_TRANSLUCENT_BARS = "sms_custom_global_translucent_bars"
    private const val PREF_KEY_GLOBAL_TRANSLUCENT_BUBBLES = "sms_custom_global_translucent_bubbles"

    fun normalizeAddress(address: String?): String {
        if (address == null) return ""
        val digits = address.filter { it.isDigit() }
        if (digits.length >= 7) return digits.takeLast(10)
        return address.filter { it.isLetterOrDigit() }.lowercase()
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

    // ── PFP Shape Key ────────────────────────────────────────────────────────────

    fun getPfpShape(prefs: PreferenceManager, address: String = ""): String {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_custom_pfp_shape_$norm"
            val shape = prefs.getString(key, null)
            if (!shape.isNullOrBlank()) return shape
        }
        val global = prefs.getString(PREF_KEY_GLOBAL_PFP_SHAPE, null)
        if (!global.isNullOrBlank()) return global
        return prefs.getPfpShapeForScreen("messages")
    }

    fun setPfpShape(prefs: PreferenceManager, address: String, shapeKey: String?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_pfp_shape_$norm" else PREF_KEY_GLOBAL_PFP_SHAPE
        if (!shapeKey.isNullOrBlank()) prefs.setString(key, shapeKey) else prefs.remove(key)
    }

    // ── Translucent Bars & Translucent Bubbles ──────────────────────────────────

    const val ELEMENT_CHAT_TOP_BAR = "chat_top_bar"
    const val ELEMENT_CHAT_BOTTOM_BAR = "chat_bottom_bar"
    const val ELEMENT_CHAT_BUBBLES = "chat_bubbles"

    fun isLiquidGlassMasterEnabled(prefs: PreferenceManager, address: String = ""): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_lg_master_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean("sms_lg_master_global", prefs.getBoolean(PreferenceManager.KEY_LIQUID_GLASS, false))
    }

    fun setLiquidGlassMasterEnabled(prefs: PreferenceManager, address: String, enabled: Boolean?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_lg_master_$norm" else "sms_lg_master_global"
        if (enabled != null) prefs.setBoolean(key, enabled) else prefs.remove(key)
    }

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

    fun isElementLgEnabled(prefs: PreferenceManager, address: String, element: String): Boolean {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            val key = "sms_lg_${element}_$norm"
            if (prefs.contains(key)) return prefs.getBoolean(key, false)
        }
        return prefs.getBoolean("sms_lg_${element}_global", false)
    }

    fun setElementLgEnabled(prefs: PreferenceManager, address: String, element: String, enabled: Boolean?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_lg_${element}_$norm" else "sms_lg_${element}_global"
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

    fun getElementLgConfig(prefs: PreferenceManager, address: String = "", element: String): LiquidGlassElementConfig {
        val norm = normalizeAddress(address)
        val prefix = if (norm.isNotBlank()) "sms_lg_cfg_${element}_$norm" else "sms_lg_cfg_${element}_global"
        val fallbackPrefix = "sms_lg_cfg_${element}_global"

        val blurRadiusDp = prefs.getFloat("${prefix}_blur", prefs.getFloat("${fallbackPrefix}_blur", 16f))
        val refractionHeightDp = prefs.getFloat("${prefix}_height", prefs.getFloat("${fallbackPrefix}_height", 24f))
        val refractionAmountDp = prefs.getFloat("${prefix}_amount", prefs.getFloat("${fallbackPrefix}_amount", 40f))
        val chromaticAberration = prefs.getBoolean("${prefix}_chromatic", prefs.getBoolean("${fallbackPrefix}_chromatic", true))
        val depthEffect = prefs.getBoolean("${prefix}_depth", prefs.getBoolean("${fallbackPrefix}_depth", true))
        val saturation = prefs.getFloat("${prefix}_saturation", prefs.getFloat("${fallbackPrefix}_saturation", 1.25f))
        val brightness = prefs.getFloat("${prefix}_brightness", prefs.getFloat("${fallbackPrefix}_brightness", 0.05f))

        return LiquidGlassElementConfig(
            blurRadiusDp = blurRadiusDp,
            refractionHeightDp = refractionHeightDp,
            refractionAmountDp = refractionAmountDp,
            chromaticAberration = chromaticAberration,
            depthEffect = depthEffect,
            saturation = saturation,
            brightness = brightness
        )
    }

    fun setElementLgConfig(prefs: PreferenceManager, address: String = "", element: String, config: LiquidGlassElementConfig) {
        val norm = normalizeAddress(address)
        val prefix = if (norm.isNotBlank()) "sms_lg_cfg_${element}_$norm" else "sms_lg_cfg_${element}_global"
        prefs.setFloat("${prefix}_blur", config.blurRadiusDp)
        prefs.setFloat("${prefix}_height", config.refractionHeightDp)
        prefs.setFloat("${prefix}_amount", config.refractionAmountDp)
        prefs.setBoolean("${prefix}_chromatic", config.chromaticAberration)
        prefs.setBoolean("${prefix}_depth", config.depthEffect)
        prefs.setFloat("${prefix}_saturation", config.saturation)
        prefs.setFloat("${prefix}_brightness", config.brightness)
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
        val lgActive = isLiquidGlassMasterEnabled(prefs, address) &&
                (isElementLgEnabled(prefs, address, ELEMENT_CHAT_TOP_BAR) || isElementLgEnabled(prefs, address, ELEMENT_CHAT_BOTTOM_BAR))
        val blurActive = isBlurEffectsMasterEnabled(prefs, address) &&
                (isElementBlurEnabled(prefs, address, ELEMENT_CHAT_TOP_BAR) || isElementBlurEnabled(prefs, address, ELEMENT_CHAT_BOTTOM_BAR))
        return lgActive || blurActive
    }

    fun setTranslucentBars(prefs: PreferenceManager, address: String, enabled: Boolean?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_translucent_bars_$norm" else PREF_KEY_GLOBAL_TRANSLUCENT_BARS
        if (enabled != null) prefs.setBoolean(key, enabled) else prefs.remove(key)
    }

    fun isTranslucentBubbles(prefs: PreferenceManager, address: String = ""): Boolean {
        val lgActive = isLiquidGlassMasterEnabled(prefs, address) && isElementLgEnabled(prefs, address, ELEMENT_CHAT_BUBBLES)
        val blurActive = isBlurEffectsMasterEnabled(prefs, address) && isElementBlurEnabled(prefs, address, ELEMENT_CHAT_BUBBLES)
        return lgActive || blurActive
    }

    fun setTranslucentBubbles(prefs: PreferenceManager, address: String, enabled: Boolean?) {
        val norm = normalizeAddress(address)
        val key = if (norm.isNotBlank()) "sms_custom_translucent_bubbles_$norm" else PREF_KEY_GLOBAL_TRANSLUCENT_BUBBLES
        if (enabled != null) prefs.setBoolean(key, enabled) else prefs.remove(key)
    }

    // ── Reset ───────────────────────────────────────────────────────────────────

    fun resetChatCustomization(prefs: PreferenceManager, address: String) {
        val norm = normalizeAddress(address)
        if (norm.isNotBlank()) {
            prefs.remove("sms_custom_wallpaper_uri_$norm")
            prefs.remove("sms_custom_bg_color_$norm")
            prefs.remove("sms_custom_outgoing_color_$norm")
            prefs.remove("sms_custom_incoming_color_$norm")
            prefs.remove("sms_custom_text_size_$norm")
            prefs.remove("sms_custom_pfp_shape_$norm")
            prefs.remove("sms_custom_translucent_bars_$norm")
            prefs.remove("sms_custom_translucent_bubbles_$norm")
            prefs.remove("sms_lg_master_$norm")
            prefs.remove("sms_blur_master_$norm")
            listOf(ELEMENT_CHAT_TOP_BAR, ELEMENT_CHAT_BOTTOM_BAR, ELEMENT_CHAT_BUBBLES).forEach { el ->
                prefs.remove("sms_lg_${el}_$norm")
                prefs.remove("sms_blur_${el}_$norm")
            }
        } else {
            prefs.remove(PREF_KEY_GLOBAL_WALLPAPER_URI)
            prefs.remove(PREF_KEY_GLOBAL_BG_COLOR)
            prefs.remove(PREF_KEY_GLOBAL_OUTGOING_COLOR)
            prefs.remove(PREF_KEY_GLOBAL_INCOMING_COLOR)
            prefs.remove(PREF_KEY_GLOBAL_TEXT_SIZE)
            prefs.remove(PREF_KEY_GLOBAL_PFP_SHAPE)
            prefs.remove(PREF_KEY_GLOBAL_TRANSLUCENT_BARS)
            prefs.remove(PREF_KEY_GLOBAL_TRANSLUCENT_BUBBLES)
            prefs.remove("sms_lg_master_global")
            prefs.remove("sms_blur_master_global")
            listOf(ELEMENT_CHAT_TOP_BAR, ELEMENT_CHAT_BOTTOM_BAR, ELEMENT_CHAT_BUBBLES).forEach { el ->
                prefs.remove("sms_lg_${el}_global")
                prefs.remove("sms_blur_${el}_global")
            }
        }
    }
}
