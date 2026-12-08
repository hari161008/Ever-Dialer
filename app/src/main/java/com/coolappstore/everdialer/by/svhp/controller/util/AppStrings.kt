package com.coolappstore.everdialer.by.svhp.controller.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import java.util.Locale

/**
 * CompositionLocal holding the currently selected app language code.
 * Defaults to "system".
 */
val LocalAppLanguage = compositionLocalOf { PreferenceManager.LANGUAGE_SYSTEM }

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
    var currentLanguage: String = PreferenceManager.LANGUAGE_SYSTEM

    fun t(key: String): String = get(key, currentLanguage)

    fun resolveLangCode(langCode: String): String {
        return if (langCode == PreferenceManager.LANGUAGE_SYSTEM || langCode.isBlank()) {
            Locale.getDefault().language.lowercase()
        } else {
            langCode.lowercase()
        }
    }

    fun get(key: String, langCode: String): String {
        if (key.isEmpty()) return key
        val targetLang = resolveLangCode(langCode)

        val map = when (targetLang) {
            PreferenceManager.LANGUAGE_ARABIC, "ar" -> AppStringsAr.map
            PreferenceManager.LANGUAGE_HINDI, "hi" -> AppStringsHi.map
            PreferenceManager.LANGUAGE_TAMIL, "ta" -> AppStringsTa.map
            else -> return key
        }

        map[key]?.let { return it }
        when (key) {
            "CALL" -> map["Call"]?.let { return it }
            "MESSAGE" -> map["Message"]?.let { return it }
        }
        translateDynamic(key, targetLang)?.let { return it }
        return key
    }

    private fun trInner(inner: String, targetLang: String): String {
        val trimmed = inner.trim()
        if (trimmed.isEmpty()) return inner
        val map = when (targetLang) {
            PreferenceManager.LANGUAGE_ARABIC, "ar" -> AppStringsAr.map
            PreferenceManager.LANGUAGE_HINDI, "hi" -> AppStringsHi.map
            PreferenceManager.LANGUAGE_TAMIL, "ta" -> AppStringsTa.map
            else -> return inner
        }
        return map[trimmed] ?: trimmed
    }

    private fun translateDynamic(key: String, lang: String): String? {
        // Prefixes with nested translatable labels
        when {
            key.startsWith("Currently: ") -> {
                val rest = trInner(key.removePrefix("Currently: "), lang)
                return when (lang) {
                    "ar" -> "حاليًا: $rest"
                    "hi" -> "वर्तमान में: $rest"
                    "ta" -> "தற்போது: $rest"
                    else -> null
                }
            }
            key.startsWith("Active fallback: ") -> {
                val rest = trInner(key.removePrefix("Active fallback: "), lang)
                return when (lang) {
                    "ar" -> "البديل النشط: $rest"
                    "hi" -> "सक्रिय फ़ॉलबैक: $rest"
                    "ta" -> "செயலில் உள்ள மாற்று: $rest"
                    else -> null
                }
            }
            key.startsWith("Draft: ") -> {
                val rest = key.removePrefix("Draft: ")
                return when (lang) {
                    "ar" -> "مسودة: $rest"
                    "hi" -> "ड्राफ़्ट: $rest"
                    "ta" -> "வரைவு: $rest"
                    else -> null
                }
            }
            key.startsWith("Light: ") -> {
                val rest = trInner(key.removePrefix("Light: "), lang)
                return when (lang) {
                    "ar" -> "فاتح: $rest"
                    "hi" -> "लाइट: $rest"
                    "ta" -> "ஒளி: $rest"
                    else -> null
                }
            }
            key.startsWith("Dark: ") -> {
                val rest = trInner(key.removePrefix("Dark: "), lang)
                return when (lang) {
                    "ar" -> "داكن: $rest"
                    "hi" -> "डार्क: $rest"
                    "ta" -> "இருள்: $rest"
                    else -> null
                }
            }
            key.startsWith("On · ") -> {
                val rest = trInner(key.removePrefix("On · "), lang)
                return when (lang) {
                    "ar" -> "مُفعّل · $rest"
                    "hi" -> "चालू · $rest"
                    "ta" -> "இயக்கம் · $rest"
                    else -> null
                }
            }
            key.startsWith("Header banner behind PFP: ") -> {
                val rest = trInner(key.removePrefix("Header banner behind PFP: "), lang)
                return when (lang) {
                    "ar" -> "شريط الترويسة خلف الصورة: $rest"
                    "hi" -> "PFP के पीछे हेडर बैनर: $rest"
                    "ta" -> "PFP பின்னால் தலைப்பு பேனர்: $rest"
                    else -> null
                }
            }
            key.startsWith("Entire Contact Info page: ") -> {
                val rest = trInner(key.removePrefix("Entire Contact Info page: "), lang)
                return when (lang) {
                    "ar" -> "كامل صفحة معلومات جهة الاتصال: $rest"
                    "hi" -> "पूरी संपर्क जानकारी पृष्ठ: $rest"
                    "ta" -> "முழு தொடர்பு தகவல் பக்கம்: $rest"
                    else -> null
                }
            }
            key.startsWith("Downloading v") -> {
                val ver = key.removePrefix("Downloading v")
                return when (lang) {
                    "ar" -> "جارٍ تنزيل v$ver"
                    "hi" -> "v$ver डाउनलोड हो रहा है"
                    "ta" -> "v$ver பதிவிறக்கப்படுகிறது"
                    else -> null
                }
            }
            key.startsWith("Current version: ") -> {
                val ver = key.removePrefix("Current version: ")
                return when (lang) {
                    "ar" -> "الإصدار الحالي: $ver"
                    "hi" -> "वर्तमान संस्करण: $ver"
                    "ta" -> "தற்போதைய பதிப்பு: $ver"
                    else -> null
                }
            }
            key.startsWith("Compare installed ") && key.endsWith(" with the latest release") -> {
                val ver = key.removePrefix("Compare installed ").removeSuffix(" with the latest release")
                return when (lang) {
                    "ar" -> "قارن المثبّت $ver بأحدث إصدار"
                    "hi" -> "इंस्टॉल किए गए $ver की नवीनतम रिलीज़ से तुलना करें"
                    "ta" -> "நிறுவப்பட்ட $ver ஐ சமீபத்திய வெளியீட்டுடன் ஒப்பிடு"
                    else -> null
                }
            }
            key.startsWith("Version ") && key.endsWith(" · Developer info") -> {
                val ver = key.removePrefix("Version ").removeSuffix(" · Developer info")
                return when (lang) {
                    "ar" -> "الإصدار $ver · معلومات المطور"
                    "hi" -> "संस्करण $ver · डेवलपर जानकारी"
                    "ta" -> "பதிப்பு $ver · உருவாக்குநர் தகவல்"
                    else -> null
                }
            }
            key.startsWith("Reply to ") -> {
                val target = key.removePrefix("Reply to ")
                return when (lang) {
                    "ar" -> "الرد على $target"
                    "hi" -> "$target को उत्तर दें"
                    "ta" -> "$target க்குப் பதிலளி"
                    else -> null
                }
            }
            key.startsWith("Call ") && !key.contains(" ") -> null
            key.startsWith("Choose Number for ") -> {
                val name = key.removePrefix("Choose Number for ")
                return when (lang) {
                    "ar" -> "اختر رقمًا لـ $name"
                    "hi" -> "$name के लिए नंबर चुनें"
                    "ta" -> "$name க்கான எண்ணைத் தேர்ந்தெடு"
                    else -> null
                }
            }
            key.startsWith("Synced via ") -> {
                val acc = key.removePrefix("Synced via ")
                return when (lang) {
                    "ar" -> "متزامن عبر $acc"
                    "hi" -> "$acc द्वारा सिंक किया गया"
                    "ta" -> "$acc வழியாக ஒத்திசைக்கப்பட்டது"
                    else -> null
                }
            }
            key.startsWith("Sample background text behind ") -> {
                val el = trInner(key.removePrefix("Sample background text behind "), lang)
                return when (lang) {
                    "ar" -> "نص تجريبي للخلفية خلف $el"
                    "hi" -> "$el के पीछे नमूना पृष्ठभूमि टेक्स्ट"
                    "ta" -> "$el பின்னால் மாதிரி பின்னணி உரை"
                    else -> null
                }
            }
            key.endsWith(" (Shared with Call Logs)") -> {
                val shape = trInner(key.removeSuffix(" (Shared with Call Logs)"), lang)
                return when (lang) {
                    "ar" -> "$shape (مشترك مع سجل المكالمات)"
                    "hi" -> "$shape (कॉल लॉग के साथ साझा)"
                    "ta" -> "$shape (அழைப்புப் பதிவுடன் பகிரப்பட்டது)"
                    else -> null
                }
            }
            key.endsWith(" · Customize shapes, solid icons & size") -> {
                val shape = trInner(key.removeSuffix(" · Customize shapes, solid icons & size"), lang)
                return when (lang) {
                    "ar" -> "$shape · تخصيص الأشكال والأيقونات الصلبة والحجم"
                    "hi" -> "$shape · आकार, सॉलिड आइकन और माप कस्टमाइज़ करें"
                    "ta" -> "$shape · வடிவங்கள், திட ஐகான்கள் & அளவைத் தனிப்பயனாக்கு"
                    else -> null
                }
            }
            key.endsWith(" · 360° Rotating") -> {
                val shape = trInner(key.removeSuffix(" · 360° Rotating"), lang)
                return when (lang) {
                    "ar" -> "$shape · دوران 360°"
                    "hi" -> "$shape · 360° घूमना"
                    "ta" -> "$shape · 360° சுழற்சி"
                    else -> null
                }
            }
            key.endsWith(" PFP Shape") -> {
                val target = trInner(key.removeSuffix(" PFP Shape"), lang)
                return when (lang) {
                    "ar" -> "شكل صورة $target"
                    "hi" -> "$target PFP आकार"
                    "ta" -> "$target PFP வடிவம்"
                    else -> null
                }
            }
            key.endsWith(" Glass") -> {
                val el = trInner(key.removeSuffix(" Glass"), lang)
                return when (lang) {
                    "ar" -> "زجاج $el"
                    "hi" -> "$el ग्लास"
                    "ta" -> "$el கண்ணாடி"
                    else -> null
                }
            }
            key.endsWith(" Blur") -> {
                val el = trInner(key.removeSuffix(" Blur"), lang)
                return when (lang) {
                    "ar" -> "تمويه $el"
                    "hi" -> "$el ब्लर"
                    "ta" -> "$el மங்கல்"
                    else -> null
                }
            }
            key.endsWith(" Context Menu") -> {
                val section = trInner(key.removeSuffix(" Context Menu"), lang)
                return when (lang) {
                    "ar" -> "قائمة سياق $section"
                    "hi" -> "$section संदर्भ मेनू"
                    "ta" -> "$section சூழல் மெனு"
                    else -> null
                }
            }
            key.endsWith(" isn't installed") -> {
                val app = trInner(key.removeSuffix(" isn't installed"), lang)
                return when (lang) {
                    "ar" -> "$app غير مثبّت"
                    "hi" -> "$app इंस्टॉल नहीं है"
                    "ta" -> "$app நிறுவப்படவில்லை"
                    else -> null
                }
            }
            key.endsWith(" • Primary") -> {
                val label = trInner(key.removeSuffix(" • Primary"), lang)
                return when (lang) {
                    "ar" -> "$label • أساسي"
                    "hi" -> "$label • प्राथमिक"
                    "ta" -> "$label • முதன்மை"
                    else -> null
                }
            }
        }

        // Regex-based dynamic templates
        Regex("""^Dialpad background: (.+), button styles & layout$""").matchEntire(key)?.let { m ->
            val bg = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "خلفية لوحة الاتصال: $bg، أنماط الأزرار والتخطيط"
                "hi" -> "डायलपैड पृष्ठभूमि: $bg, बटन शैली और लेआउट"
                "ta" -> "டயல்பேட் பின்னணி: $bg, பொத்தான் பாணிகள் & அமைப்பு"
                else -> null
            }
        }
        Regex("""^Choose which category opens when the call logs screen starts \(currently: (.+)\)$""").matchEntire(key)?.let { m ->
            val cat = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "اختر الفئة التي تفتح عند بدء شاشة سجل المكالمات (حاليًا: $cat)"
                "hi" -> "चुनें कि कॉल लॉग स्क्रीन शुरू होने पर कौन सी श्रेणी खुले (वर्तमान में: $cat)"
                "ta" -> "அழைப்புப் பதிவுகள் திரை திறக்கும்போது எந்த வகை திறக்க வேண்டும் (தற்போது: $cat)"
                else -> null
            }
        }
        Regex("""^Choose which category opens when SMS screen starts \(currently: (.+)\)$""").matchEntire(key)?.let { m ->
            val cat = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "اختر الفئة التي تفتح عند بدء شاشة الرسائل (حاليًا: $cat)"
                "hi" -> "चुनें कि SMS स्क्रीन शुरू होने पर कौन सी श्रेणी खुले (वर्तमान में: $cat)"
                "ta" -> "SMS திரை திறக்கும்போது எந்த வகை திறக்க வேண்டும் (தற்போது: $cat)"
                else -> null
            }
        }
        Regex("""^Choose which tab opens when the app starts \(currently: (.+)\)$""").matchEntire(key)?.let { m ->
            val tab = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "اختر التبويب الذي يفتح عند بدء التطبيق (حاليًا: $tab)"
                "hi" -> "चुनें कि ऐप शुरू होने पर कौन सा टैब खुले (वर्तमान में: $tab)"
                "ta" -> "ஆப் தொடங்கும்போது எந்தத் தாவல் திறக்க வேண்டும் (தற்போது: $tab)"
                else -> null
            }
        }
        Regex("""^Follows appearance settings \((.+)\)$""").matchEntire(key)?.let { m ->
            val theme = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "يتبع إعدادات المظهر ($theme)"
                "hi" -> "दिखावट सेटिंग्स का पालन करता है ($theme)"
                "ta" -> "தோற்ற அமைப்புகளைப் பின்பற்றுகிறது ($theme)"
                else -> null
            }
        }
        Regex("""^(\d+) seconds? countdown$""").matchEntire(key)?.let { m ->
            val sec = m.groupValues[1]
            return when (lang) {
                "ar" -> "عد تنازلي لمدة $sec ثوانٍ"
                "hi" -> "$sec सेकंड की उलटी गिनती"
                "ta" -> "$sec விநாடிகள் கவுண்ட்டவுன்"
                else -> null
            }
        }
        Regex("""^(\d+) selected$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم تحديد $n"
                "hi" -> "$n चयनित"
                "ta" -> "$n தேர்ந்தெடுக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Delete \((\d+)\)$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف ($n)"
                "hi" -> "हटाएँ ($n)"
                "ta" -> "நீக்கு ($n)"
                else -> null
            }
        }
        Regex("""^Delete (\d+) contacts\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف $n جهات اتصال؟"
                "hi" -> "$n संपर्क हटाएँ?"
                "ta" -> "$n தொடர்புகளை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Delete (\d+) notes\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف $n ملاحظات؟"
                "hi" -> "$n नोट्स हटाएँ?"
                "ta" -> "$n குறிப்புகளை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Delete (\d+) messages\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف $n رسائل؟"
                "hi" -> "$n संदेश हटाएँ?"
                "ta" -> "$n செய்திகளை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Remove (\d+) from Favourites\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "إزالة $n من المفضلة؟"
                "hi" -> "पसंदीदा से $n हटाएँ?"
                "ta" -> "விருப்பத்திலிருந்து $n ஐ நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Move (\d+) conversations to trash\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "نقل $n محادثات إلى سلة المهملات؟"
                "hi" -> "$n बातचीत को ट्रैश में ले जाएँ?"
                "ta" -> "$n உரையாடல்களைக் குப்பைக்கு நகர்த்தவா?"
                else -> null
            }
        }
        Regex("""^Delete (\d+) conversations\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف $n محادثات؟"
                "hi" -> "$n बातचीत हटाएँ?"
                "ta" -> "$n உரையாடல்களை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Block (\d+) conversations\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حظر $n محادثات؟"
                "hi" -> "$n बातचीत ब्लॉक करें?"
                "ta" -> "$n உரையாடல்களைத் தடுக்கவா?"
                else -> null
            }
        }
        Regex("""^(\d+) message\(s\) copied$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم نسخ $n رسالة"
                "hi" -> "$n संदेश कॉपी किए गए"
                "ta" -> "$n செய்தி(கள்) நகலெடுக்கப்பட்டன"
                else -> null
            }
        }
        Regex("""^(\d+) (contact|contacts)$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> if (n == "1") "جهة اتصال واحدة" else "$n جهات اتصال"
                "hi" -> "$n संपर्क"
                "ta" -> if (n == "1") "1 தொடர்பு" else "$n தொடர்புகள்"
                else -> null
            }
        }
        Regex("""^Redialing in (\d+)s$""").matchEntire(key)?.let { m ->
            val s = m.groupValues[1]
            return when (lang) {
                "ar" -> "إعادة الاتصال خلال $s ث"
                "hi" -> "${s}s में रीडायल हो रहा है"
                "ta" -> "${s}s இல் மறுஅழைப்பு"
                else -> null
            }
        }
        Regex("""^(\d+) attempts? remaining$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "متبقي $n محاولات"
                "hi" -> "$n प्रयास शेष"
                "ta" -> "$n முயற்சிகள் மீதமுள்ளன"
                else -> null
            }
        }
        Regex("""^(\d+) times$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "$n مرات"
                "hi" -> "$n बार"
                "ta" -> "$n முறை"
                else -> null
            }
        }
        Regex("""^SIM (\d+)$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "الشريحة $n"
                "hi" -> "SIM $n"
                "ta" -> "SIM $n"
                else -> null
            }
        }
        Regex("""^No speed dial set for key (.+)\.$""").matchEntire(key)?.let { m ->
            val d = m.groupValues[1]
            return when (lang) {
                "ar" -> "لم يُعيّن اتصال سريع للمفتاح $d."
                "hi" -> "कुंजी $d के लिए कोई स्पीड डायल सेट नहीं है।"
                "ta" -> "விசை $d க்கு விரைவு டயல் அமைக்கப்படவில்லை."
                else -> null
            }
        }
        Regex("""^Speed dial for key (.+) set to (.+)$""").matchEntire(key)?.let { m ->
            val (d, name) = m.destructured
            return when (lang) {
                "ar" -> "تم تعيين الاتصال السريع للمفتاح $d إلى $name"
                "hi" -> "कुंजी $d का स्पीड डायल $name पर सेट हुआ"
                "ta" -> "விசை $d விரைவு டயல் $name ஆக அமைக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Key (.+) set to (.+)$""").matchEntire(key)?.let { m ->
            val (d, name) = m.destructured
            return when (lang) {
                "ar" -> "تم تعيين المفتاح $d إلى $name"
                "hi" -> "कुंजी $d को $name पर सेट किया गया"
                "ta" -> "விசை $d $name ஆக அமைக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Key (.+) cleared$""").matchEntire(key)?.let { m ->
            val d = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم مسح المفتاح $d"
                "hi" -> "कुंजी $d साफ़ की गई"
                "ta" -> "விசை $d அழிக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Delete note for (.+)\?$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف ملاحظة $name؟"
                "hi" -> "$name के लिए नोट हटाएँ?"
                "ta" -> "$name க்கான குறிப்பை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Delete conversation with (.+)\?$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف المحادثة مع $name؟"
                "hi" -> "$name के साथ बातचीत हटाएँ?"
                "ta" -> "$name உடனான உரையாடலை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^Move conversation with (.+) to trash\?$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "نقل المحادثة مع $name إلى سلة المهملات؟"
                "hi" -> "$name के साथ बातचीत ट्रैश में ले जाएँ?"
                "ta" -> "$name உடனான உரையாடலைக் குப்பைக்கு நகர்த்தவா?"
                else -> null
            }
        }
        Regex("""^This will permanently delete the conversation with (.+)\. This action cannot be undone\.$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "سيؤدي هذا إلى حذف المحادثة مع $name نهائيًا. لا يمكن التراجع عن هذا الإجراء."
                "hi" -> "यह $name के साथ बातचीत को स्थायी रूप से हटा देगा। इसे पूर्ववत नहीं किया जा सकता।"
                "ta" -> "இது $name உடனான உரையாடலை நிரந்தரமாக நீக்கும். இதைத் திரும்பப் பெற முடியாது."
                else -> null
            }
        }
        Regex("""^Muted notifications from (.+)$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم كتم الإشعارات من $name"
                "hi" -> "$name की सूचनाएँ म्यूट की गईं"
                "ta" -> "$name அறிவிப்புகள் அமைதியாக்கப்பட்டன"
                else -> null
            }
        }
        Regex("""^Unmuted (.+)$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم إلغاء كتم $name"
                "hi" -> "$name अनम्यूट किया गया"
                "ta" -> "$name ஒலி இயக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Blocked (.+)$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم حظر $name"
                "hi" -> "$name ब्लॉक किया गया"
                "ta" -> "$name தடுக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Unblocked (.+)$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم إلغاء حظر $name"
                "hi" -> "$name अनब्लॉक किया गया"
                "ta" -> "$name தடை நீக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^rang (\d+)s$""").matchEntire(key)?.let { m ->
            val s = m.groupValues[1]
            return when (lang) {
                "ar" -> "رنّ ${s}ث"
                "hi" -> "${s}s तक बजी"
                "ta" -> "${s}s ஒலித்தது"
                else -> null
            }
        }
        Regex("""^Missed call (.+), (.+)$""").matchEntire(key)?.let { m ->
            val rel = trInner(m.groupValues[1], lang)
            val ring = trInner(m.groupValues[2], lang)
            return when (lang) {
                "ar" -> "مكالمة فائتة $rel، $ring"
                "hi" -> "मिस्ड कॉल $rel, $ring"
                "ta" -> "தவறிய அழைப்பு $rel, $ring"
                else -> null
            }
        }
        Regex("""^(\d+)m ago$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "منذ $n د"
                "hi" -> "$n मिनट पहले"
                "ta" -> "${n}நி முன்பு"
                else -> null
            }
        }
        Regex("""^(\d+)h ago$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "منذ $n س"
                "hi" -> "$n घंटे पहले"
                "ta" -> "${n}ம முன்பு"
                else -> null
            }
        }
        Regex("""^(\d+)d ago$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "منذ $n ي"
                "hi" -> "$n दिन पहले"
                "ta" -> "${n}நா முன்பு"
                else -> null
            }
        }
        Regex("""^Beats \((\d+)\)$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "النبضات ($n)"
                "hi" -> "बीट्स ($n)"
                "ta" -> "துடிப்புகள் ($n)"
                else -> null
            }
        }
        Regex("""^(\d+) beats · (\d+)ms$""").matchEntire(key)?.let { m ->
            val (c, d) = m.destructured
            return when (lang) {
                "ar" -> "$c نبضات · ${d}ms"
                "hi" -> "$c बीट्स · ${d}ms"
                "ta" -> "$c துடிப்புகள் · ${d}ms"
                else -> null
            }
        }
        Regex("""^Strength (\d+)%$""").matchEntire(key)?.let { m ->
            val p = m.groupValues[1]
            return when (lang) {
                "ar" -> "القوة $p%"
                "hi" -> "शक्ति $p%"
                "ta" -> "வலிமை $p%"
                else -> null
            }
        }
        Regex("""^Starting in\s+(\d+)$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "البدء خلال $n"
                "hi" -> "$n में शुरू हो रहा है"
                "ta" -> "$n இல் தொடங்குகிறது"
                else -> null
            }
        }
        Regex("""^([0-9.]+)s · tap to add$""").matchEntire(key)?.let { m ->
            val s = m.groupValues[1]
            return when (lang) {
                "ar" -> "${s}ث · اضغط للإضافة"
                "hi" -> "${s}s · जोड़ने के लिए टैप करें"
                "ta" -> "${s}s · சேர்க்கத் தட்டவும்"
                else -> null
            }
        }
        Regex("""^Set (.+)$""").matchEntire(key)?.let { m ->
            val label = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "تعيين $label"
                "hi" -> "$label सेट करें"
                "ta" -> "$label அமை"
                else -> null
            }
        }
        Regex("""^Downloading (.+)…$""").matchEntire(key)?.let { m ->
            val f = m.groupValues[1]
            return when (lang) {
                "ar" -> "جارٍ تنزيل $f…"
                "hi" -> "$f डाउनलोड हो रहा है…"
                "ta" -> "$f பதிவிறக்கப்படுகிறது…"
                else -> null
            }
        }
        Regex("""^Copied (.+)$""").matchEntire(key)?.let { m ->
            val code = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم نسخ $code"
                "hi" -> "$code कॉपी किया गया"
                "ta" -> "$code நகலெடுக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Carrier country set to (.+)$""").matchEntire(key)?.let { m ->
            val c = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم تعيين بلد شركة الاتصالات إلى $c"
                "hi" -> "कैरियर देश $c पर सेट हुआ"
                "ta" -> "நெட்வொர்க் நாடு $c ஆக அமைக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Category '(.+)' updated$""").matchEntire(key)?.let { m ->
            val c = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم تحديث الفئة '$c'"
                "hi" -> "श्रेणी '$c' अपडेट की गई"
                "ta" -> "வகை '$c' புதுப்பிக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Category '(.+)' created$""").matchEntire(key)?.let { m ->
            val c = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم إنشاء الفئة '$c'"
                "hi" -> "श्रेणी '$c' बनाई गई"
                "ta" -> "வகை '$c' உருவாக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Call ([+0-9#*()\s-]+)$""").matchEntire(key)?.let { m ->
            val num = m.groupValues[1]
            return when (lang) {
                "ar" -> "اتصال بـ $num"
                "hi" -> "$num को कॉल करें"
                "ta" -> "$num ஐ அழை"
                else -> null
            }
        }
        Regex("""^Use (.+)$""").matchEntire(key)?.let { m ->
            val cred = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "استخدام $cred"
                "hi" -> "$cred उपयोग करें"
                "ta" -> "$cred பயன்படுத்து"
                else -> null
            }
        }
        Regex("""^Your backup file has been created successfully:\n(.+)$""").matchEntire(key)?.let { m ->
            val path = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم إنشاء ملف النسخة الاحتياطية بنجاح:\n$path"
                "hi" -> "आपकी बैकअप फ़ाइल सफलतापूर्वक बन गई है:\n$path"
                "ta" -> "உங்கள் காப்புப்பிரதி கோப்பு வெற்றிகரமாக உருவாக்கப்பட்டது:\n$path"
                else -> null
            }
        }
        Regex("""^(\d+)s rang$""").matchEntire(key)?.let { m ->
            val secs = m.groupValues[1]
            return when (lang) {
                "ar" -> "رنّ لـ ${secs} ث"
                "hi" -> "${secs}s घंटी बजी"
                "ta" -> "${secs} வி ஒலித்தது"
                else -> null
            }
        }
        Regex("""^All locations \((\d+)\)$""").matchEntire(key)?.let { m ->
            val count = m.groupValues[1]
            return when (lang) {
                "ar" -> "كل المواقع ($count)"
                "hi" -> "सभी स्थान ($count)"
                "ta" -> "அனைத்து இடங்களும் ($count)"
                else -> null
            }
        }
        Regex("""^Gmail \((.+)\)$""").matchEntire(key)?.let { m ->
            val account = m.groupValues[1]
            return when (lang) {
                "ar" -> "Gmail ($account)"
                "hi" -> "Gmail ($account)"
                "ta" -> "Gmail ($account)"
                else -> null
            }
        }
        Regex("""^Visibility: (.+)$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1].split(",").joinToString(", ") { part ->
                val p = part.trim()
                translateDynamic(p, lang) ?: trInner(p, lang)
            }
            return when (lang) {
                "ar" -> "الظهور: $v"
                "hi" -> "दृश्यता: $v"
                "ta" -> "தெரிவுநிலை: $v"
                else -> null
            }
        }
        Regex("""^No description in (.+)$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return when (lang) {
                "ar" -> "لا يوجد وصف في $loc"
                "hi" -> "$loc में कोई विवरण नहीं"
                "ta" -> "$loc இல் விளக்கம் இல்லை"
                else -> null
            }
        }
        Regex("""^Add description for (.+)\.\.\.$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return when (lang) {
                "ar" -> "إضافة وصف لـ $loc..."
                "hi" -> "$loc के लिए विवरण जोड़ें..."
                "ta" -> "$loc க்கு விளக்கம் சேர்..."
                else -> null
            }
        }
        Regex("""^Present in: (.+)$""").matchEntire(key)?.let { m ->
            val locs = m.groupValues[1].split(",").joinToString(", ") { part ->
                val p = part.trim()
                translateDynamic(p, lang) ?: trInner(p, lang)
            }
            return when (lang) {
                "ar" -> "موجود في: $locs"
                "hi" -> "इनमें मौजूद है: $locs"
                "ta" -> "இங்கே உள்ளது: $locs"
                else -> null
            }
        }
        Regex("""^Editing only in: (.+)$""").matchEntire(key)?.let { m ->
            val locs = m.groupValues[1].split(",").joinToString(", ") { part ->
                val p = part.trim()
                translateDynamic(p, lang) ?: trInner(p, lang)
            }
            return when (lang) {
                "ar" -> "التعديل فقط في: $locs"
                "hi" -> "केवल इनमें संपादन: $locs"
                "ta" -> "இங்கே மட்டும் திருத்தம்: $locs"
                else -> null
            }
        }
        Regex("""^Moved to (.+)$""").matchEntire(key)?.let { m ->
            val target = m.groupValues[1].trim()
            val loc = translateDynamic(target, lang) ?: trInner(target, lang)
            return when (lang) {
                "ar" -> "تم النقل إلى $loc"
                "hi" -> "$loc में ले जाया गया"
                "ta" -> "$loc க்கு மாற்றப்பட்டது"
                else -> null
            }
        }
        Regex("""^Unblock (.+)\?$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "إلغاء حظر $name؟"
                "hi" -> "$name को अनब्लॉक करें?"
                "ta" -> "$name ஐத் தடைநீக்கவா?"
                else -> null
            }
        }
        Regex("""^Block (.+)\?$""").matchEntire(key)?.let { m ->
            val name = m.groupValues[1]
            return when (lang) {
                "ar" -> "حظر $name؟"
                "hi" -> "$name को ब्लॉक करें?"
                "ta" -> "$name ஐத் தடுக்கவா?"
                else -> null
            }
        }
        Regex("""^Switch to (.+)$""").matchEntire(key)?.let { m ->
            val mode = get(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "التبديل إلى $mode"
                "hi" -> "$mode पर स्विच करें"
                "ta" -> "$mode க்கு மாற்று"
                else -> null
            }
        }
        Regex("""^Using (Shizuku|Root)$""").matchEntire(key)?.let { m ->
            val method = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "باستخدام $method"
                "hi" -> "$method का उपयोग हो रहा है"
                "ta" -> "$method பயன்படுத்தப்படுகிறது"
                else -> null
            }
        }
        Regex("""^(Shizuku|Root) Access Denied$""").matchEntire(key)?.let { m ->
            val method = trInner(m.groupValues[1], lang)
            return when (lang) {
                "ar" -> "تم رفض وصول $method"
                "hi" -> "$method एक्सेस अस्वीकृत"
                "ta" -> "$method அணுகல் மறுக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^(\d+) apps? configured$""").matchEntire(key)?.let { m ->
            val count = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم تكوين $count تطبيق"
                "hi" -> "$count ऐप कॉन्फ़िगर किए गए"
                "ta" -> "$count ஆப்ஸ் கட்டமைக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^No apps match "(.+)"$""").matchEntire(key)?.let { m ->
            val q = m.groupValues[1]
            return when (lang) {
                "ar" -> "لا توجد تطبيقات تطابق \"$q\""
                "hi" -> "\"$q\" से कोई ऐप मेल नहीं खाता"
                "ta" -> "\"$q\" உடன் பொருந்தும் ஆப்ஸ் இல்லை"
                else -> null
            }
        }
        Regex("""^Shizuku not available: (.+)$""").matchEntire(key)?.let { m ->
            val err = m.groupValues[1]
            return when (lang) {
                "ar" -> "Shizuku غير متاح: $err"
                "hi" -> "Shizuku उपलब्ध नहीं: $err"
                "ta" -> "Shizuku கிடைக்கவில்லை: $err"
                else -> null
            }
        }
        Regex("""^([0-9.]+)s · tap to add$""").matchEntire(key)?.let { m ->
            val secs = m.groupValues[1]
            return when (lang) {
                "ar" -> "${secs}ث · اضغط للإضافة"
                "hi" -> "${secs}s · जोड़ने के लिए टैप करें"
                "ta" -> "${secs}வி · சேர்க்கத் தட்டவும்"
                else -> null
            }
        }
        Regex("""^Syncing with (.+)$""").matchEntire(key)?.let { m ->
            val dev = m.groupValues[1]
            return when (lang) {
                "ar" -> "جارٍ المزامنة مع $dev"
                "hi" -> "$dev के साथ सिंक हो रहा है"
                "ta" -> "$dev உடன் ஒத்திசைக்கப்படுகிறது"
                else -> null
            }
        }
        Regex("""^Connecting to (.+)$""").matchEntire(key)?.let { m ->
            val dev = m.groupValues[1]
            return when (lang) {
                "ar" -> "جارٍ الاتصال بـ $dev"
                "hi" -> "$dev से कनेक्ट हो रहा है"
                "ta" -> "$dev உடன் இணைக்கப்படுகிறது"
                else -> null
            }
        }
        Regex("""^Linked with (.+)$""").matchEntire(key)?.let { m ->
            val dev = m.groupValues[1]
            return when (lang) {
                "ar" -> "مرتبط بـ $dev"
                "hi" -> "$dev से जुड़ा हुआ है"
                "ta" -> "$dev உடன் இணைக்கப்பட்டது"
                else -> null
            }
        }
        Regex("""^Version (.+) is available on Google Play$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "الإصدار $v متاح على Google Play"
                "hi" -> "संस्करण $v Google Play पर उपलब्ध है"
                "ta" -> "பதிப்பு $v Google Play இல் கிடைக்கிறது"
                else -> null
            }
        }
        Regex("""^Version (.+) is ready to download$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "الإصدار $v جاهز للتنزيل"
                "hi" -> "संस्करण $v डाउनलोड के लिए तैयार है"
                "ta" -> "பதிப்பு $v பதிவிறக்கத்திற்குத் தயார்"
                else -> null
            }
        }
        Regex("""^Ever Dialer v(.+) is the latest version$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "Ever Dialer v$v هو أحدث إصدار"
                "hi" -> "Ever Dialer v$v नवीनतम संस्करण है"
                "ta" -> "Ever Dialer v$v சமீபத்திய பதிப்பாகும்"
                else -> null
            }
        }
        Regex("""^Current installed build v(.+)$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "البناء المثبّت حاليًا v$v"
                "hi" -> "वर्तमान इंस्टॉल बिल्ड v$v"
                "ta" -> "தற்போது நிறுவப்பட்ட பதிப்பு v$v"
                else -> null
            }
        }
        Regex("""^Ever Dialer v(.+) has already been downloaded\. Would you like to install it now\?$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "تم تنزيل Ever Dialer v$v بالفعل. هل تريد تثبيته الآن؟"
                "hi" -> "Ever Dialer v$v पहले ही डाउनलोड हो चुका है। क्या आप इसे अभी इंस्टॉल करना चाहते हैं?"
                "ta" -> "Ever Dialer v$v ஏற்கனவே பதிவிறக்கப்பட்டது. இப்போது நிறுவ விரும்புகிறீர்களா?"
                else -> null
            }
        }
        Regex("""^Checking every (.*) (hour\(s\)|day\(s\)) in the background$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            val unitRaw = m.groupValues[2]
            val isHours = unitRaw.startsWith("hour")
            return when (lang) {
                "ar" -> "يتم التحقق كل $n ${if (isHours) "ساعة" else "يوم"} في الخلفية"
                "hi" -> "पृष्ठभूमि में हर $n ${if (isHours) "घंटे" else "दिन"} जाँच हो रही है"
                "ta" -> "பின்னணியில் ஒவ்வொரு $n ${if (isHours) "மணிநேரமும்" else "நாளும்"} சரிபார்க்கிறது"
                else -> null
            }
        }
        Regex("""^Installed · v(.+)$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "المثبّت · v$v"
                "hi" -> "इंस्टॉल · v$v"
                "ta" -> "நிறுவப்பட்டது · v$v"
                else -> null
            }
        }
        Regex("""^Latest · v(.+)$""").matchEntire(key)?.let { m ->
            val v = m.groupValues[1]
            return when (lang) {
                "ar" -> "الأحدث · v$v"
                "hi" -> "नवीनतम · v$v"
                "ta" -> "சமீபத்தியது · v$v"
                else -> null
            }
        }
        Regex("""^Ever Dialer v(.+) is available \(you have v(.+)\)\. The APK will be downloaded to your Downloads folder\.$""").matchEntire(key)?.let { m ->
            val latest = m.groupValues[1]
            val current = m.groupValues[2]
            return when (lang) {
                "ar" -> "Ever Dialer v$latest متاح (لديك v$current). سيتم تنزيل APK إلى مجلد التنزيلات."
                "hi" -> "Ever Dialer v$latest उपलब्ध है (आपके पास v$current है)। APK आपके Downloads फ़ोल्डर में डाउनलोड होगा।"
                "ta" -> "Ever Dialer v$latest கிடைக்கிறது (உங்களிடம் v$current உள்ளது). APK உங்கள் Downloads கோப்புறையில் பதிவிறக்கப்படும்."
                else -> null
            }
        }
        return null
    }
}
