package com.coolappstore.everdialer.by.svhp.controller.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

/**
 * CompositionLocal holding the currently selected app language code.
 * Defaults to English ("en").
 */
val LocalAppLanguage = compositionLocalOf { PreferenceManager.LANGUAGE_ENGLISH }

/**
 * Convenience composable to translate a string key using the current [LocalAppLanguage].
 */
@Composable
fun tr(key: String): String {
    val lang = LocalAppLanguage.current
    return AppStrings.get(key, lang)
}

/**
 * String extension to translate inline within composables.
 */
@Composable
@JvmName("trExtension")
fun String.tr(): String {
    val lang = LocalAppLanguage.current
    return AppStrings.get(this, lang)
}

/**
 * Centralized in-memory translation repository for Ever Dialer UI strings.
 * Guarantees zero crashes and complete fallback to English whenever a translation key is missing.
 */
object AppStrings {

    @Volatile
    var currentLanguage: String = PreferenceManager.LANGUAGE_ENGLISH

    fun t(key: String): String = get(key, currentLanguage)

    fun resolveLangCode(langCode: String): String {
        val raw = if (langCode == PreferenceManager.LANGUAGE_SYSTEM || langCode.isBlank()) {
            val def = Locale.getDefault()
            if (def.language.equals("zh", ignoreCase = true)) "zh-cn" else def.language.lowercase()
        } else {
            langCode.lowercase()
        }
        return if (raw == "zh" || raw.startsWith("zh-")) "zh-cn" else raw
    }

    private fun mapFor(targetLang: String): Map<String, String>? {
        return when (targetLang) {
            PreferenceManager.LANGUAGE_ARABIC -> AppStringsAr.map
            PreferenceManager.LANGUAGE_BENGALI -> AppStringsBn.map
            PreferenceManager.LANGUAGE_CHINESE, "zh-cn", "zh" -> AppStringsZhCn.map
            PreferenceManager.LANGUAGE_DUTCH -> AppStringsNl.map
            PreferenceManager.LANGUAGE_FRENCH -> AppStringsFr.map
            PreferenceManager.LANGUAGE_GERMAN -> AppStringsDe.map
            PreferenceManager.LANGUAGE_HINDI -> AppStringsHi.map
            PreferenceManager.LANGUAGE_ITALIAN -> AppStringsIt.map
            PreferenceManager.LANGUAGE_JAPANESE -> AppStringsJa.map
            PreferenceManager.LANGUAGE_KANNADA -> AppStringsKn.map
            PreferenceManager.LANGUAGE_KOREAN -> AppStringsKo.map
            PreferenceManager.LANGUAGE_KURDISH -> AppStringsKu.map
            PreferenceManager.LANGUAGE_MALAYALAM -> AppStringsMl.map
            PreferenceManager.LANGUAGE_MARATHI -> AppStringsMr.map
            PreferenceManager.LANGUAGE_ODIA -> AppStringsOr.map
            PreferenceManager.LANGUAGE_PERSIAN -> AppStringsFa.map
            PreferenceManager.LANGUAGE_POLISH -> AppStringsPl.map
            PreferenceManager.LANGUAGE_PORTUGUESE -> AppStringsPt.map
            PreferenceManager.LANGUAGE_RUSSIAN -> AppStringsRu.map
            PreferenceManager.LANGUAGE_SPANISH -> AppStringsEs.map
            PreferenceManager.LANGUAGE_TAMIL -> AppStringsTa.map
            PreferenceManager.LANGUAGE_TELUGU -> AppStringsTe.map
            PreferenceManager.LANGUAGE_THAI -> AppStringsTh.map
            PreferenceManager.LANGUAGE_TURKISH -> AppStringsTr.map
            PreferenceManager.LANGUAGE_URDU -> AppStringsUr.map
            PreferenceManager.LANGUAGE_VIETNAMESE -> AppStringsVi.map
            else -> null
        }
    }

    fun get(key: String, langCode: String): String {
        if (key.isEmpty()) return key
        val targetLang = resolveLangCode(langCode)
        val map = mapFor(targetLang) ?: return key

        map[key]?.let { return it }
        AppStringsSmsAdditions.get(key, targetLang)?.let { return it }
        AppStringsUnlockFeatures.get(key, targetLang)?.let { return it }
        when (key) {
            "CALL" -> map["Call"]?.let { return it }
            "MESSAGE" -> map["Message"]?.let { return it }
        }
        AppStringsUnlockFeatures.translateDynamic(key, targetLang)?.let { return it }
        translateDynamic(key, targetLang)?.let { return it }
        return key
    }

    private fun trInner(inner: String, targetLang: String): String {
        val trimmed = inner.trim()
        if (trimmed.isEmpty()) return inner
        val map = mapFor(targetLang) ?: return inner
        return map[trimmed] ?: trimmed
    }

    private fun dyn(lang: String, key: String, vararg args: String): String? =
        AppStringsDynamic.format(lang, key, *args)

    private fun translateDynamic(key: String, lang: String): String? {
        when {
            key.startsWith("Currently: ") -> return dyn(lang, "dyn_currently", trInner(key.removePrefix("Currently: "), lang))
            key.startsWith("Active fallback: ") -> return dyn(lang, "dyn_active_fallback", trInner(key.removePrefix("Active fallback: "), lang))
            key.startsWith("Draft: ") -> return dyn(lang, "dyn_draft", key.removePrefix("Draft: "))
            key.startsWith("Light: ") -> return dyn(lang, "dyn_light", trInner(key.removePrefix("Light: "), lang))
            key.startsWith("Dark: ") -> return dyn(lang, "dyn_dark", trInner(key.removePrefix("Dark: "), lang))
            key.startsWith("On · ") -> return dyn(lang, "dyn_on_dot", trInner(key.removePrefix("On · "), lang))
            key.startsWith("Header banner behind PFP: ") -> return dyn(lang, "dyn_header_banner", trInner(key.removePrefix("Header banner behind PFP: "), lang))
            key.startsWith("Entire Contact Info page: ") -> return dyn(lang, "dyn_entire_contact_info", trInner(key.removePrefix("Entire Contact Info page: "), lang))
            key.startsWith("Downloading v") -> return dyn(lang, "dyn_downloading_v", key.removePrefix("Downloading v"))
            key.startsWith("Current version: ") -> return dyn(lang, "dyn_current_version", key.removePrefix("Current version: "))
            key.startsWith("Compare installed ") && key.endsWith(" with the latest release") ->
                return dyn(lang, "dyn_compare_installed", key.removePrefix("Compare installed ").removeSuffix(" with the latest release"))
            key.startsWith("Version ") && key.endsWith(" · Developer info") ->
                return dyn(lang, "dyn_version_dev_info", key.removePrefix("Version ").removeSuffix(" · Developer info"))
            key.startsWith("Reply to ") -> return dyn(lang, "dyn_reply_to", key.removePrefix("Reply to "))
            key.startsWith("Call ") && !key.contains(" ") -> return null
            key.startsWith("Choose Number for ") -> return dyn(lang, "dyn_choose_number_for", key.removePrefix("Choose Number for "))
            key.startsWith("Synced via ") -> return dyn(lang, "dyn_synced_via", key.removePrefix("Synced via "))
            key.startsWith("Sample background text behind ") -> return dyn(lang, "dyn_sample_bg_behind", trInner(key.removePrefix("Sample background text behind "), lang))
            key.endsWith(" (Shared with Call Logs)") -> return dyn(lang, "dyn_shared_with_call_logs", trInner(key.removeSuffix(" (Shared with Call Logs)"), lang))
            key.endsWith(" · Customize shapes, solid icons & size") -> return dyn(lang, "dyn_customize_shapes", trInner(key.removeSuffix(" · Customize shapes, solid icons & size"), lang))
            key.endsWith(" · 360° Rotating") -> return dyn(lang, "dyn_360_rotating", trInner(key.removeSuffix(" · 360° Rotating"), lang))
            key.endsWith(" PFP Shape") -> return dyn(lang, "dyn_pfp_shape", trInner(key.removeSuffix(" PFP Shape"), lang))
            key.endsWith(" Glass") -> return dyn(lang, "dyn_glass", trInner(key.removeSuffix(" Glass"), lang))
            key.endsWith(" Blur") -> return dyn(lang, "dyn_blur", trInner(key.removeSuffix(" Blur"), lang))
            key.endsWith(" Context Menu") -> return dyn(lang, "dyn_context_menu", trInner(key.removeSuffix(" Context Menu"), lang))
            key.endsWith(" isn't installed") -> return dyn(lang, "dyn_isnt_installed", trInner(key.removeSuffix(" isn't installed"), lang))
            key.endsWith(" • Primary") -> return dyn(lang, "dyn_bullet_primary", trInner(key.removeSuffix(" • Primary"), lang))
        }

        Regex("""^Dialpad background: (.+), button styles & layout$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_dialpad_bg_style", trInner(m.groupValues[1], lang))
        }
        Regex("""^Choose which category opens when the call logs screen starts \(currently: (.+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_start_cat_call_logs", trInner(m.groupValues[1], lang))
        }
        Regex("""^Choose which category opens when SMS screen starts \(currently: (.+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_start_cat_sms", trInner(m.groupValues[1], lang))
        }
        Regex("""^Choose which tab opens when the app starts \(currently: (.+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_start_tab", trInner(m.groupValues[1], lang))
        }
        Regex("""^Follows appearance settings \((.+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_follows_appearance", trInner(m.groupValues[1], lang))
        }
        Regex("""^(\d+) seconds? countdown$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_seconds_countdown", m.groupValues[1])
        }
        Regex("""^(\d+) selected$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_selected", m.groupValues[1])
        }
        Regex("""^Delete \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_n", m.groupValues[1])
        }
        Regex("""^Delete (\d+) contacts\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_n_contacts", m.groupValues[1])
        }
        Regex("""^Delete (\d+) notes\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_n_notes", m.groupValues[1])
        }
        Regex("""^Delete (\d+) messages\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_n_messages", m.groupValues[1])
        }
        Regex("""^Remove (\d+) from Favourites\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_remove_n_fav", m.groupValues[1])
        }
        Regex("""^Move (\d+) conversations to trash\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_move_n_conv_trash", m.groupValues[1])
        }
        Regex("""^Delete (\d+) conversations\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_n_conv", m.groupValues[1])
        }
        Regex("""^Block (\d+) conversations\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_block_n_conv", m.groupValues[1])
        }
        Regex("""^(\d+) message\(s\) copied$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_msg_copied", m.groupValues[1])
        }
        Regex("""^(\d+) (contact|contacts)$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return if (n == "1") dyn(lang, "dyn_1_contact") else dyn(lang, "dyn_n_contacts", n)
        }
        Regex("""^Redialing in (\d+)s$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_redialing_in_s", m.groupValues[1])
        }
        Regex("""^(\d+) attempts? remaining$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_attempts_remaining", m.groupValues[1])
        }
        Regex("""^(\d+) times$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_times", m.groupValues[1])
        }
        Regex("""^SIM (\d+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_sim_n", m.groupValues[1])
        }
        Regex("""^Code set \((\d+) chars\) • Dial this code to enter Stranger Mode$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_stranger_enter_code_set", m.groupValues[1])
        }
        Regex("""^Code set \((\d+) chars\) • Dial this code to exit Stranger Mode$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_stranger_exit_code_set", m.groupValues[1])
        }
        Regex("""^(\d+) contacts? visible in Stranger Mode$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return if (n == "1") dyn(lang, "dyn_stranger_1_contact_visible") else dyn(lang, "dyn_stranger_n_contacts_visible", n)
        }
        Regex("""^(\d+) fake contacts? • Only visible in Stranger Mode$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return if (n == "1") dyn(lang, "dyn_stranger_1_fake_contact") else dyn(lang, "dyn_stranger_n_fake_contacts", n)
        }
        Regex("""^No speed dial set for key (.+)\.$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_no_speed_dial_key", m.groupValues[1])
        }
        Regex("""^Speed dial for key (.+) set to (.+)$""").matchEntire(key)?.let { m ->
            val (d, name) = m.destructured
            return dyn(lang, "dyn_speed_dial_key_set", d, name)
        }
        Regex("""^Key (.+) set to (.+)$""").matchEntire(key)?.let { m ->
            val (d, name) = m.destructured
            return dyn(lang, "dyn_key_set_to", d, name)
        }
        Regex("""^Key (.+) cleared$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_key_cleared", m.groupValues[1])
        }
        Regex("""^Delete note for (.+)\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_note_for", m.groupValues[1])
        }
        Regex("""^Delete conversation with (.+)\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_delete_conv_with", m.groupValues[1])
        }
        Regex("""^Move conversation with (.+) to trash\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_move_conv_trash", m.groupValues[1])
        }
        Regex("""^This will permanently delete the conversation with (.+)\. This action cannot be undone\.$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_perm_delete_conv", m.groupValues[1])
        }
        Regex("""^Muted notifications from (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_muted_from", m.groupValues[1])
        }
        Regex("""^Unmuted (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_unmuted_name", m.groupValues[1])
        }
        Regex("""^Blocked (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_blocked_name", m.groupValues[1])
        }
        Regex("""^Unblocked (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_unblocked_name", m.groupValues[1])
        }
        Regex("""^rang (\d+)s$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_rang_s", m.groupValues[1])
        }
        Regex("""^Deletes call log entries from unsaved numbers older than (\d+) hour\(s\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_deletes_unsaved_older_hours", m.groupValues[1])
        }
        Regex("""^Deletes call log entries from unsaved numbers older than (\d+) day\(s\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_deletes_unsaved_older_days", m.groupValues[1])
        }
        Regex("""^(\d+) of (\d+) apps selected$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_apps_selected", m.groupValues[1], m.groupValues[2])
        }
        Regex("""^(\d+) app\(s\) excluded$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_apps_excluded", m.groupValues[1])
        }
        Regex("""^Key (\d+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_key_label", m.groupValues[1])
        }
        Regex("""^Missed calls \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_missed_calls_count", m.groupValues[1])
        }
        Regex("""^(\d+) callers$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_callers_count", m.groupValues[1])
        }
        Regex("""^(\d+) new messages$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_new_messages_count", m.groupValues[1])
        }
        Regex("""^Verify your identity to run (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_verify_run", m.groupValues[1])
        }
        Regex("""^Contact deleted \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_contact_deleted_count", m.groupValues[1])
        }
        Regex("""^Languages · (\d+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_languages_count", m.groupValues[1])
        }
        Regex("""^Backup saved to:\n(.+)$""", RegexOption.DOT_MATCHES_ALL).matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_backup_saved_to", m.groupValues[1])
        }
        Regex("""^(\d+) contact\(s\) selected · Tap to edit$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_contacts_selected_edit", m.groupValues[1])
        }
        Regex("""^Missed call (.+), (.+)$""").matchEntire(key)?.let { m ->
            val rel = trInner(m.groupValues[1], lang)
            val ring = translateDynamic(m.groupValues[2], lang) ?: trInner(m.groupValues[2], lang)
            return dyn(lang, "dyn_missed_call_rel_ring", rel, ring)
        }
        Regex("""^(\d+)m ago$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_m_ago", m.groupValues[1])
        }
        Regex("""^(\d+)h ago$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_h_ago", m.groupValues[1])
        }
        Regex("""^(\d+)d ago$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_d_ago", m.groupValues[1])
        }
        Regex("""^Beats \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_beats_n", m.groupValues[1])
        }
        Regex("""^(\d+) beats · (\d+)ms$""").matchEntire(key)?.let { m ->
            val (c, d) = m.destructured
            return dyn(lang, "dyn_n_beats_ms", c, d)
        }
        Regex("""^Strength (\d+)%$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_strength_pct", m.groupValues[1])
        }
        Regex("""^Starting in\s+(\d+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_starting_in_n", m.groupValues[1])
        }
        Regex("""^([0-9.]+)s · tap to add$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_s_tap_to_add", m.groupValues[1])
        }
        Regex("""^Set (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_set_label", trInner(m.groupValues[1], lang))
        }
        Regex("""^Downloading (.+)…$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_downloading_file", m.groupValues[1])
        }
        Regex("""^Copied (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_copied_code", m.groupValues[1])
        }
        Regex("""^Carrier country set to (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_carrier_country_set", m.groupValues[1])
        }
        Regex("""^Category '(.+)' updated$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_cat_updated", m.groupValues[1])
        }
        Regex("""^Category '(.+)' created$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_cat_created", m.groupValues[1])
        }
        Regex("""^Call ([+0-9#*()\s-]+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_call_num", m.groupValues[1])
        }
        Regex("""^Use (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_use_cred", trInner(m.groupValues[1], lang))
        }
        Regex("""^Your backup file has been created successfully:\n(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_backup_created", m.groupValues[1])
        }
        Regex("""^(\d+)s rang$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_s_rang", m.groupValues[1])
        }
        Regex("""^All locations \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_all_locations_n", m.groupValues[1])
        }
        Regex("""^Gmail \((.+)\)$""").matchEntire(key)?.let { m ->
            return "Gmail (${m.groupValues[1]})"
        }
        Regex("""^Visibility: (.+)$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1].split(",").joinToString(", ") { part ->
                val p = part.trim()
                translateDynamic(p, lang) ?: trInner(p, lang)
            }
            return dyn(lang, "dyn_visibility", v)
        }
        Regex("""^No description in (.+)$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return dyn(lang, "dyn_no_desc_in", loc)
        }
        Regex("""^Add description for (.+)\.\.\.$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return dyn(lang, "dyn_add_desc_for", loc)
        }
        Regex("""^Present in: (.+)$""").matchEntire(key)?.let { m ->
            val locs = m.groupValues[1].split(",").joinToString(", ") { part ->
                val p = part.trim()
                translateDynamic(p, lang) ?: trInner(p, lang)
            }
            return dyn(lang, "dyn_present_in", locs)
        }
        Regex("""^Editing only in: (.+)$""").matchEntire(key)?.let { m ->
            val locs = m.groupValues[1].split(",").joinToString(", ") { part ->
                val p = part.trim()
                translateDynamic(p, lang) ?: trInner(p, lang)
            }
            return dyn(lang, "dyn_editing_only_in", locs)
        }
        Regex("""^Moved to (.+)$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return dyn(lang, "dyn_moved_to", loc)
        }
        Regex("""^Unblock (.+)\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_unblock_q", m.groupValues[1])
        }
        Regex("""^Block (.+)\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_block_q", m.groupValues[1])
        }
        Regex("""^Switch to (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_switch_to", get(m.groupValues[1], lang))
        }
        Regex("""^Using (Shizuku|Root)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_using_method", trInner(m.groupValues[1], lang))
        }
        Regex("""^(Shizuku|Root) Access Denied$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_access_denied", trInner(m.groupValues[1], lang))
        }
        Regex("""^(\d+) apps? configured$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_apps_configured", m.groupValues[1])
        }
        Regex("""^No apps match "(.+)"$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_no_apps_match", m.groupValues[1])
        }
        Regex("""^Shizuku not available: (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_shizuku_not_avail", m.groupValues[1])
        }
        Regex("""^Syncing with (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_syncing_with", m.groupValues[1])
        }
        Regex("""^Connecting to (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_connecting_to", m.groupValues[1])
        }
        Regex("""^Linked with (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_linked_with", m.groupValues[1])
        }
        Regex("""^Version (.+) is available on Google Play$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_ver_avail_play", m.groupValues[1])
        }
        Regex("""^Version (.+) is ready to download$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_ver_ready", m.groupValues[1])
        }
        Regex("""^Ever Dialer v(.+) is the latest version$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_latest_ver", m.groupValues[1])
        }
        Regex("""^Current installed build v(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_current_build", m.groupValues[1])
        }
        Regex("""^Ever Dialer v(.+) has already been downloaded\. Would you like to install it now\?$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_already_downloaded", m.groupValues[1])
        }
        Regex("""^Checking every (.*) (hour\(s\)|day\(s\)) in the background$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            val isHours = m.groupValues[2].startsWith("hour")
            return dyn(lang, if (isHours) "dyn_checking_every_hours" else "dyn_checking_every_days", n)
        }
        Regex("""^Installed · v(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_installed_v", m.groupValues[1])
        }
        Regex("""^Latest · v(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_latest_v", m.groupValues[1])
        }
        Regex("""^Ever Dialer v(.+) is available \(you have v(.+)\)\. The APK will be downloaded to your Downloads folder\.$""").matchEntire(key)?.let { m ->
            val (latest, current) = m.destructured
            return dyn(lang, "dyn_avail_download_apk", latest, current)
        }
        Regex("""^Saved to (.+)$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return dyn(lang, "dyn_saved_to", loc)
        }
        Regex("""^Couldn't save to (.+)$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return dyn(lang, "dyn_couldnt_save_to", loc)
        }
        Regex("""^Scheduled SMS sent to (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_sched_sms_sent_to", m.groupValues[1])
        }
        Regex("""^Install failed: (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_install_failed", m.groupValues[1])
        }
        Regex("""^Failed to load file: (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_failed_load_file", m.groupValues[1])
        }
        Regex("""^Failed to save: (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_failed_save", m.groupValues[1])
        }
        Regex("""^Failed to load font file: (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_failed_load_font", m.groupValues[1])
        }
        Regex("""^Missed call from (.+) \((\d+)\)$""").matchEntire(key)?.let { m ->
            val (name, count) = m.destructured
            return dyn(lang, "dyn_missed_call_from_count", name, count)
        }
        Regex("""^Missed call from (.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_missed_call_from", m.groupValues[1])
        }
        Regex("""^(\d+) missed calls$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_missed_calls", m.groupValues[1])
        }
        Regex("""^Update Available • v(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_update_avail_v", m.groupValues[1])
        }
        Regex("""^New version v(.+) is available on Google Play \(Current: v(.+)\)\. Tap to view\.$""").matchEntire(key)?.let { m ->
            val (v, cur) = m.destructured
            return dyn(lang, "dyn_new_ver_play_summary", v, cur)
        }
        Regex("""^New version v(.+) is available \(Current: v(.+)\)\. Tap to view and install\.$""").matchEntire(key)?.let { m ->
            val (v, cur) = m.destructured
            return dyn(lang, "dyn_new_ver_summary", v, cur)
        }
        Regex("""^New version v(.+) is available on Google Play\.$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_new_ver_play", m.groupValues[1])
        }
        Regex("""^New version v(.+) is ready to install\.$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_new_ver_ready", m.groupValues[1])
        }
        Regex("""^Currently installed: v(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_currently_installed_v", m.groupValues[1])
        }
        Regex("""^(\d+) shapes selected \(randomizes per contact\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_shapes_selected", m.groupValues[1])
        }
        Regex("""^Pinned message \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_pinned_message_n", m.groupValues[1])
        }
        Regex("""^Show more \((\d+)\+\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_show_more_n", m.groupValues[1])
        }
        if (key.startsWith("History with ")) {
            return dyn(lang, "dyn_history_with", key.removePrefix("History with "))
        }
        Regex("""^Done\s+·\s+(\d+) selected$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_done_n_selected", m.groupValues[1])
        }
        Regex("""^Edit Selection\s+·\s+(\d+) selected$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_edit_selection_n_selected", m.groupValues[1])
        }
        Regex("""^(\d+) Results?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return if (n == "1") dyn(lang, "dyn_1_result") else dyn(lang, "dyn_n_results", n)
        }
        Regex("""^My Custom Codes \((\d+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_my_custom_codes_n", m.groupValues[1])
        }
        Regex("""^Click volume buttons in this order with under (\d+)ms delay to trigger DND:$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_vol_dnd_delay_hint", m.groupValues[1])
        }
        Regex("""^Download & Install v(.+)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_download_install_v", m.groupValues[1])
        }
        Regex("""^Imported Font \((.+)\)$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_imported_font", m.groupValues[1])
        }
        Regex("""^(\d+) attachment\(s\): $""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_n_attachments_prefix", m.groupValues[1])
        }
        Regex("""^(\d+) contacts? will require authentication to answer$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_contacts_will_auth", m.groupValues[1])
        }
        Regex("""^(\d+) contacts? excluded from lock$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_contacts_excluded_lock", m.groupValues[1])
        }
        Regex("""^Are you sure you want to remove '(.+)' \((.+)\)\?$""").matchEntire(key)?.let { m ->
            val (title, code) = m.destructured
            return dyn(lang, "dyn_delete_custom_code_confirm", title, code)
        }
        Regex("""^(.+) Screen$""").matchEntire(key)?.let { m ->
            return dyn(lang, "dyn_target_screen", trInner(m.groupValues[1], lang))
        }
        return null
    }

    private val latinSubKeys = mapOf(
        "1" to "   ",
        "2" to "ABC",
        "3" to "DEF",
        "4" to "GHI",
        "5" to "JKL",
        "6" to "MNO",
        "7" to "PQRS",
        "8" to "TUV",
        "9" to "WXYZ",
        "0" to "+"
    )

    /**
     * Returns localized dialpad sub-key alphabet labels for keys 0–9 matching [langCode].
     * Latin-script and Pinyin languages keep standard ITU E.161 letters; non-Latin scripts
     * display their standard/representative alphabet groups.
     */
    fun dialpadSubKeys(langCode: String): Map<String, String> {
        return when (resolveLangCode(langCode)) {
            PreferenceManager.LANGUAGE_RUSSIAN -> mapOf(
                "1" to "   ", "2" to "АБВГ", "3" to "ДЕЁЖЗ", "4" to "ИЙКЛ",
                "5" to "МНОП", "6" to "РСТУ", "7" to "ФХЦЧ", "8" to "ШЩЪЫ", "9" to "ЬЭЮЯ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_ARABIC -> mapOf(
                "1" to "   ", "2" to "أ‌ب‌ت‌ث", "3" to "ج‌ح‌خ‌د", "4" to "ذ‌ر‌ر‌ز‌س",
                "5" to "ش‌ص‌ض‌ط", "6" to "ظ‌ع‌غ‌ف", "7" to "ق‌ك‌ل‌م", "8" to "ن‌ه‌و‌ي", "9" to "ء‌آ‌ة‌ى", "0" to "+"
            )
            PreferenceManager.LANGUAGE_PERSIAN -> mapOf(
                "1" to "   ", "2" to "ا‌ب‌پ‌ت", "3" to "ث‌ج‌چ‌ح", "4" to "خ‌د‌ذ‌ر",
                "5" to "ز‌ژ‌س‌ش", "6" to "ص‌ض‌ط‌ظ", "7" to "ع‌غ‌ف‌ق", "8" to "ک‌گ‌ل‌م", "9" to "ن‌و‌ه‌ی", "0" to "+"
            )
            PreferenceManager.LANGUAGE_URDU -> mapOf(
                "1" to "   ", "2" to "ا‌ب‌پ‌ت", "3" to "ٹ‌ث‌ج‌چ", "4" to "ح‌خ‌د‌ڈ",
                "5" to "ذ‌ر‌ڑ‌ز", "6" to "ژ‌س‌ش‌ص", "7" to "ض‌ط‌ظ‌ع", "8" to "غ‌ف‌ق‌ک", "9" to "گ‌ل‌م‌ن‌و‌ہ‌ی", "0" to "+"
            )
            PreferenceManager.LANGUAGE_HINDI,
            PreferenceManager.LANGUAGE_MARATHI -> mapOf(
                "1" to "   ", "2" to "अ-ऊ", "3" to "क-ङ", "4" to "च-ञ",
                "5" to "ट-ण", "6" to "त-न", "7" to "प-म", "8" to "य-व", "9" to "श-ह", "0" to "+"
            )
            PreferenceManager.LANGUAGE_BENGALI -> mapOf(
                "1" to "   ", "2" to "অ-ঈ", "3" to "উ-ঔ", "4" to "ক-ঙ",
                "5" to "চ-ঞ", "6" to "ট-ণ", "7" to "ত-ন", "8" to "প-ম", "9" to "য-হ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_TAMIL -> mapOf(
                "1" to "   ", "2" to "அ-ஊ", "3" to "எ-ஔ", "4" to "க-ங",
                "5" to "ச-ஞ", "6" to "ட-ண", "7" to "த-ந", "8" to "ப-ம", "9" to "ய-ஹ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_TELUGU -> mapOf(
                "1" to "   ", "2" to "అ-ఊ", "3" to "ఎ-ఔ", "4" to "క-ఙ",
                "5" to "చ-ఞ", "6" to "ట-ణ", "7" to "త-న", "8" to "ప-మ", "9" to "య-హ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_KANNADA -> mapOf(
                "1" to "   ", "2" to "ಅ-ಊ", "3" to "ಎ-ಔ", "4" to "ಕ-ಙ",
                "5" to "ಚ-ಞ", "6" to "ಟ-ಣ", "7" to "ತ-ನ", "8" to "ಪ-ಮ", "9" to "ಯ-ಹ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_MALAYALAM -> mapOf(
                "1" to "   ", "2" to "അ-ഊ", "3" to "എ-ഔ", "4" to "ക-ങ",
                "5" to "ച-ഞ", "6" to "ട-ണ", "7" to "ത-ന", "8" to "പ-മ", "9" to "യ-ഹ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_ODIA -> mapOf(
                "1" to "   ", "2" to "ଅ-ଈ", "3" to "ଉ-ଔ", "4" to "କ-ଙ",
                "5" to "ଚ-ଞ", "6" to "ଟ-ଣ", "7" to "ତ-ନ", "8" to "ପ-ମ", "9" to "ଯ-ହ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_THAI -> mapOf(
                "1" to "   ", "2" to "ก-ฆ", "3" to "ง-ฌ", "4" to "ญ-ฒ",
                "5" to "ณ-ธ", "6" to "น-ฟ", "7" to "ภ-ว", "8" to "ศ-ฮ", "9" to "ฯ-์", "0" to "+"
            )
            PreferenceManager.LANGUAGE_KOREAN -> mapOf(
                "1" to "   ", "2" to "ㄱㅋ", "3" to "ㄴㄹ", "4" to "ㄷㅌ",
                "5" to "ㅂㅍ", "6" to "ㅅㅎ", "7" to "ㅈㅊ", "8" to "ㅇㅁ", "9" to "ㅣㅏㅓ", "0" to "+"
            )
            PreferenceManager.LANGUAGE_JAPANESE -> mapOf(
                "1" to "   ", "2" to "あ-お", "3" to "か-こ", "4" to "さ-そ",
                "5" to "た-と", "6" to "な-の", "7" to "は-ほ", "8" to "ま-も", "9" to "や-ん", "0" to "+"
            )
            else -> latinSubKeys
        }
    }
}
