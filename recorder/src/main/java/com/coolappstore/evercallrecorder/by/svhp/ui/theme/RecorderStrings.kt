package com.coolappstore.evercallrecorder.by.svhp.ui.theme

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Reactive localization helper for the `:recorder` library module.
 * Reads Ever Dialer's global `"app_language"` preference from `"rivo_prefs"`
 * so embedded recorder screens and standalone recorder UI switch languages immediately
 * without requiring an Activity restart.
 */
object RecorderStrings {

    var currentLanguage by mutableStateOf("system")

    @Volatile
    private var listenerRegistered = false
    private var sharedPrefsRef: SharedPreferences? = null

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
        if (key == "app_language" || key == null) {
            currentLanguage = prefs.getString("app_language", "system") ?: "system"
        }
    }

    fun ensureSynced(context: Context) {
        if (!listenerRegistered) {
            synchronized(this) {
                if (!listenerRegistered) {
                    val prefs = try {
                        context.applicationContext.getSharedPreferences("rivo_prefs", Context.MODE_PRIVATE)
                    } catch (_: Exception) {
                        null
                    }
                    if (prefs != null) {
                        sharedPrefsRef = prefs
                        currentLanguage = prefs.getString("app_language", "system") ?: "system"
                        prefs.registerOnSharedPreferenceChangeListener(listener)
                        listenerRegistered = true
                    }
                }
            }
        }
    }

    fun resolveLangCode(langCode: String): String {
        return if (langCode.isBlank() || langCode == "system") {
            Locale.getDefault().language.lowercase()
        } else {
            langCode.lowercase()
        }
    }

    fun localizedResources(context: Context, langCode: String): Resources {
        val target = resolveLangCode(langCode)
        val locale = when (target) {
            "ar" -> Locale("ar")
            "hi" -> Locale("hi")
            "ta" -> Locale("ta")
            "en" -> Locale.ENGLISH
            else -> Locale.getDefault()
        }
        return try {
            val baseConfig = context.resources.configuration
            val config = Configuration(baseConfig)
            config.setLocale(locale)
            context.createConfigurationContext(config).resources
        } catch (_: Exception) {
            context.resources
        }
    }

    fun t(key: String): String = get(key, currentLanguage)

    fun get(key: String, langCode: String): String {
        if (key.isEmpty()) return key
        val targetLang = resolveLangCode(langCode)
        val map = when (targetLang) {
            "ar" -> ARABIC
            "hi" -> HINDI
            "ta" -> TAMIL
            else -> return key
        }
        map[key]?.let { return it }

        // Dynamic templates
        translateDynamic(key, targetLang, map)?.let { return it }
        return key
    }

    private fun translateDynamic(key: String, lang: String, map: Map<String, String>): String? {
        Regex("""^Choose (\d+) to (\d+) digits\.$""").matchEntire(key)?.let { m ->
            val (a, b) = m.destructured
            return when (lang) {
                "ar" -> "اختر من $a إلى $b أرقام."
                "hi" -> "$a से $b अंक चुनें।"
                "ta" -> "$a முதல் $b இலக்கங்களைத் தேர்ந்தெடுக்கவும்."
                else -> null
            }
        }
        Regex("""^A numeric code, (\d+) digits or more$""").matchEntire(key)?.let { m ->
            val a = m.groupValues[1]
            return when (lang) {
                "ar" -> "رمز رقمي من $a أرقام أو أكثر"
                "hi" -> "एक संख्यात्मक कोड, $a या अधिक अंक"
                "ta" -> "$a அல்லது அதற்கு மேற்பட்ட இலக்க எண் குறியீடு"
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
        Regex("""^Use at least (\d+) characters\.$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "استخدم $n أحرف على الأقل."
                "hi" -> "कम से कम $n अक्षर उपयोग करें।"
                "ta" -> "குறைந்தது $n எழுத்துக்களைப் பயன்படுத்தவும்."
                else -> null
            }
        }
        Regex("""^Delete (\d+) Recordings?\?$""").matchEntire(key)?.let { m ->
            val n = m.groupValues[1]
            return when (lang) {
                "ar" -> "حذف $n تسجيلات؟"
                "hi" -> "$n रिकॉर्डिंग हटाएँ?"
                "ta" -> "$n பதிவுகளை நீக்கவா?"
                else -> null
            }
        }
        Regex("""^This will permanently delete the selected recordings?\. This action cannot be undone\.$""").matchEntire(key)?.let {
            return when (lang) {
                "ar" -> "سيؤدي هذا إلى حذف التسجيلات المحددة نهائيًا. لا يمكن التراجع عن هذا الإجراء."
                "hi" -> "यह चयनित रिकॉर्डिंग को स्थायी रूप से हटा देगा। इसे पूर्ववत नहीं किया जा सकता।"
                "ta" -> "இது தேர்ந்தெடுக்கப்பட்ட பதிவுகளை நிரந்தரமாக நீக்கும். இதைத் திரும்பப் பெற முடியாது."
                else -> null
            }
        }
        Regex("""^Recordings older than (\d+) (hours|days) will be deleted on next app open$""").matchEntire(key)?.let { m ->
            val (v, unit) = m.destructured
            val u = when (lang) {
                "ar" -> if (unit == "hours") "ساعات" else "أيام"
                "hi" -> if (unit == "hours") "घंटे" else "दिन"
                "ta" -> if (unit == "hours") "மணி" else "நாட்கள்"
                else -> unit
            }
            return when (lang) {
                "ar" -> "سيتم حذف التسجيلات الأقدم من $v $u عند فتح التطبيق التالي"
                "hi" -> "$v $u से पुरानी रिकॉर्डिंग अगले ऐप खोलने पर हट जाएँगी"
                "ta" -> "$v $u விட பழைய பதிவுகள் அடுத்த ஆப் திறப்பில் நீக்கப்படும்"
                else -> null
            }
        }
        Regex("""^Oldest recordings deleted when folder exceeds (\d+) (MB|GB)$""").matchEntire(key)?.let { m ->
            val (v, u) = m.destructured
            return when (lang) {
                "ar" -> "تُحذف أقدم التسجيلات عندما يتجاوز المجلد $v $u"
                "hi" -> "फ़ोल्डर $v $u से अधिक होने पर सबसे पुरानी रिकॉर्डिंग हटेंगी"
                "ta" -> "கோப்புறை $v $u ஐத் தாண்டும்போது பழைய பதிவுகள் நீக்கப்படும்"
                else -> null
            }
        }
        return null
    }

    private val ARABIC: Map<String, String> = mapOf(
        "Add notes about this call…" to "أضف ملاحظات حول هذه المكالمة…",
        "Add to Favourites" to "إضافة إلى المفضلة",
        "Add/Remove Favourite" to "إضافة/إزالة المفضلة",
        "All" to "الكل",
        "Amount" to "الكمية",
        "An alphanumeric password you choose" to "كلمة مرور أبجدية رقمية تختارها",
        "Announcements · Updates · Feature Requests · Bug Fixes · Support" to "الإعلانات · التحديثات · طلبات الميزات · إصلاح الأخطاء · الدعم",
        "App Lock" to "قفل التطبيق",
        "App Lock Enabled" to "تم تمكين قفل التطبيق",
        "Appearance" to "المظهر",
        "Auto Delete" to "الحذف التلقائي",
        "Auto Delete With Respect To Space" to "الحذف التلقائي حسب المساحة",
        "Auto Delete With Respect To Time" to "الحذف التلقائي حسب الوقت",
        "Back" to "رجوع",
        "Back 5s" to "رجوع 5 ثوانٍ",
        "Backspace" to "مسح للخلف",
        "Biometrics" to "المقاييس الحيوية",
        "Call" to "اتصال",
        "Call Recording" to "تسجيل المكالمات",
        "Call recording is active. Turn off to fully stop all call monitoring." to "تسجيل المكالمات نشط. أوقفه لإيقاف مراقبة المكالمات بالكامل.",
        "Call recording is turned off" to "تسجيل المكالمات متوقف",
        "Calls aren't being monitored or recorded. Tap to turn it on in Settings." to "لا تتم مراقبة المكالمات أو تسجيلها. اضغط لتشغيله من الإعدادات.",
        "Cancel" to "إلغاء",
        "Cancel selection" to "إلغاء التحديد",
        "Choose a Folder" to "اختر مجلدًا",
        "Choose a storage location" to "اختر موقع التخزين",
        "Choose how you'd like to confirm it's really you before Ever Call Recorder opens." to "اختر كيف تود التحقق من هويتك قبل فتح مسجل المكالمات.",
        "Close" to "إغلاق",
        "Confirm" to "تأكيد",
        "Confirm It's You" to "تأكيد هويتك",
        "Confirm it's you" to "تأكيد هويتك",
        "Confirm PIN" to "تأكيد رمز PIN",
        "Confirm password" to "تأكيد كلمة المرور",
        "Confirm your PIN" to "تأكيد رمز PIN الخاص بك",
        "Contact" to "جهة الاتصال",
        "Contact 1" to "جهة الاتصال 1",
        "Contact 2" to "جهة الاتصال 2",
        "Continue" to "متابعة",
        "Create a PIN" to "إنشاء رمز PIN",
        "Create a Password" to "إنشاء كلمة مرور",
        "Date" to "التاريخ",
        "Delete" to "حذف",
        "Delete Notes With Recording" to "حذف الملاحظات مع التسجيل",
        "Delete Recording?" to "حذف التسجيل؟",
        "Delete oldest recordings when folder exceeds:" to "حذف أقدم التسجيلات عندما يتجاوز المجلد:",
        "Delete recordings older than:" to "حذف التسجيلات الأقدم من:",
        "Delete selected" to "حذف المحدد",
        "Direction" to "الاتجاه",
        "Download" to "تنزيل",
        "Downloading Update" to "جارٍ تنزيل التحديث",
        "Downloading…" to "جارٍ التنزيل…",
        "Duration" to "المدة",
        "Enable Call Recording" to "تمكين تسجيل المكالمات",
        "English (Provided as fallback)" to "الإنجليزية (افتراضي احتياطي)",
        "Enter it once more to confirm." to "أدخله مرة أخرى للتأكيد.",
        "Enter your PIN" to "أدخل رمز PIN الخاص بك",
        "Enter your PIN to continue." to "أدخل رمز PIN للمتابعة.",
        "Enter your Password" to "أدخل كلمة المرور الخاصة بك",
        "Enter your password to continue." to "أدخل كلمة المرور للمتابعة.",
        "Ever Call Recorder" to "مسجل المكالمات Ever",
        "Ever Dialer Settings" to "إعدادات Ever Dialer",
        "Example Checked Toggle" to "مثال لمفتاح محدد",
        "Example Disabled Toggle" to "مثال لمفتاح معطل",
        "Example Unchecked Toggle" to "مثال لمفتاح غير محدد",
        "Exit" to "خروج",
        "Failed to delete recording" to "فشل حذف التسجيل",
        "Failed to save recordings" to "فشل حفظ التسجيلات",
        "Favourite" to "مفضلة",
        "Favourites" to "المفضلة",
        "Follow the system prompt to enable biometric unlock." to "اتبع مطالبة النظام لتمكين الفتح بالبصمة.",
        "Format" to "التنسيق",
        "Forward 5s" to "تقديم 5 ثوانٍ",
        "Granted" to "ممنوح",
        "Hide password" to "إخفاء كلمة المرور",
        "Home" to "الرئيسية",
        "Hours" to "ساعات",
        "Days" to "أيام",
        "Time" to "الوقت",
        "MB" to "ميجابايت",
        "GB" to "جيجابايت",
        "Incoming" to "الواردة",
        "Incorrect PIN, try again." to "رمز PIN غير صحيح، حاول مرة أخرى.",
        "Incorrect password, try again." to "كلمة المرور غير صحيحة، حاول مرة أخرى.",
        "Info" to "معلومات",
        "Integrate Notes Section" to "دمج قسم الملاحظات",
        "Internal Storage" to "وحدة التخزين الداخلية",
        "Join" to "انضمام",
        "Left Swipe Action" to "إجراء السحب لليسار",
        "Memory Card" to "بطاقة الذاكرة",
        "Merged Call (2 people)" to "مكالمة مدمجة (شخصان)",
        "Multi-party Call" to "مكالمة جماعية",
        "Name" to "الاسم",
        "Name A → Z" to "الاسم أ ← ي",
        "Name Z → A" to "الاسم ي ← أ",
        "Newest first" to "الأحدث أولاً",
        "No" to "لا",
        "No favourites yet" to "لا توجد مفضلات بعد",
        "No favorites yet" to "لا توجد مفضلات بعد",
        "No fingerprint or face set up on this device yet" to "لم يتم إعداد بصمة إصبع أو وجه على هذا الجهاز بعد",
        "No recordings yet" to "لا توجد تسجيلات بعد",
        "No results found" to "لم يتم العثور على نتائج",
        "No sub-folders here" to "لا توجد مجلدات فرعية هنا",
        "None" to "بلا",
        "Normally the Call Recording menu sits below Fake Calls in Ever Dialer's Settings. Turn this on to move it up near the top, right below Updates, under its own \"Call Recording\" heading." to "عادةً ما يقع قائمة تسجيل المكالمات أسفل المكالمات الوهمية في إعدادات Ever Dialer. قم بتشغيل هذا لنقلها للأعلى أسفل التحديثات مباشرةً تحت عنوان \"تسجيل المكالمات\".",
        "Not Now" to "ليس الآن",
        "Note" to "ملاحظة",
        "Notes" to "الملاحظات",
        "Notification access" to "إذن الإشعارات",
        "Number" to "الرقم",
        "Number 1" to "الرقم 1",
        "Number 2" to "الرقم 2",
        "OK" to "موافق",
        "ON" to "مُفعّل",
        "Off" to "متوقف",
        "Off · tap to set up" to "متوقف · اضغط للإعداد",
        "Off — nothing about your calls is monitored or recorded." to "متوقف — لا تتم مراقبة أو تسجيل أي شيء عن مكالماتك.",
        "Oldest first" to "الأقدم أولاً",
        "Outgoing" to "الصادرة",
        "PIN" to "رمز PIN",
        "PINs didn't match - try again." to "رموز PIN غير متطابقة - حاول مرة أخرى.",
        "Password" to "كلمة المرور",
        "Passwords don't match" to "كلمات المرور غير متطابقة",
        "Pause" to "إيقاف مؤقت",
        "Play" to "تشغيل",
        "Please wait…" to "يرجى الانتظار…",
        "Preview with highlights:" to "معاينة مع التمييز:",
        "Record calls from apps" to "تسجيل المكالمات من التطبيقات",
        "Recording" to "التسجيل",
        "Recording Info" to "معلومات التسجيل",
        "Recordings will appear here once calls are captured." to "ستظهر التسجيلات هنا بمجرد تسجيل المكالمات.",
        "Remove Favourite" to "إزالة من المفضلة",
        "Required" to "مطلوب",
        "Right Swipe Action" to "إجراء السحب لليمين",
        "Save" to "حفظ",
        "Save Privately In-App" to "الحفظ بشكل خاص داخل التطبيق",
        "Save Recordings" to "حفظ التسجيلات",
        "Save here" to "الحفظ هنا",
        "Search" to "بحث",
        "Search in Ever Dialer" to "البحث في Ever Dialer",
        "Select" to "تحديد",
        "Select All" to "تحديد الكل",
        "Select an option" to "اختر خيارًا",
        "Selected" to "المحدد",
        "Set Password" to "تعيين كلمة المرور",
        "Set Up App Lock" to "إعداد قفل التطبيق",
        "Set up a fingerprint or face in system settings" to "قم بإعداد بصمة الإصبع أو الوجه في إعدادات النظام",
        "Settings" to "الإعدادات",
        "Setup Progress" to "تقدم الإعداد",
        "Share" to "مشاركة",
        "Share Recording" to "مشاركة التسجيل",
        "Share Recordings" to "مشاركة التسجيلات",
        "Share selected" to "مشاركة المحدد",
        "Show Recording Menu Below Updates" to "إظهار قائمة التسجيل أسفل التحديثات",
        "Show password" to "إظهار كلمة المرور",
        "Size" to "الحجم",
        "Skip" to "تخطي",
        "Tap the heart icon on any recording to save it here." to "اضغط على أيقونة القلب في أي تسجيل لحفظه هنا.",
        "Temporarily unavailable on this device" to "غير متوفر مؤقتًا على هذا الجهاز",
        "This cannot be selected" to "لا يمكن تحديد هذا",
        "This device has no biometric sensor" to "لا يحتوي هذا الجهاز على مستشعر حيوي",
        "This is what a toggle list item looks like" to "هكذا يبدو عنصر قائمة التبديل",
        "Today" to "اليوم",
        "Try Again" to "حاول مرة أخرى",
        "Try a different search term." to "جرّب مصطلح بحث مختلفًا.",
        "Type" to "النوع",
        "Unknown" to "غير معروف",
        "Unknown Version" to "إصدار غير معروف",
        "Unknown date" to "تاريخ غير معروف",
        "Unlock" to "فتح القفل",
        "Unlock Ever Call Recorder" to "فتح مسجل المكالمات Ever",
        "Unlock with Biometrics" to "الفتح بالبصمة",
        "Update Available" to "تحديث متاح",
        "Use PIN or Password instead" to "استخدم رمز PIN أو كلمة المرور بدلاً من ذلك",
        "Use your fingerprint or face to continue." to "استخدم بصمة إصبعك أو وجهك للمتابعة.",
        "Use your fingerprint or face to enable App Lock" to "استخدم بصمة إصبعك أو وجهك لتمكين قفل التطبيق",
        "Use your fingerprint or face unlock" to "استخدم بصمة الإصبع أو التعرف على الوجه للفتح",
        "Vibration" to "الاهتزاز",
        "View Contact" to "عرض جهة الاتصال",
        "View Contacts" to "عرض جهات الاتصال",
        "View Info" to "عرض المعلومات",
        "Welcome!" to "مرحبًا!",
        "Would you like to download and install it now?" to "هل ترغب في تنزيله وتثبيته الآن؟",
        "Yes" to "نعم",
        "Yesterday" to "أمس",
        "You can still save to this location." to "لا يزال بإمكانك الحفظ في هذا الموقع.",
        "You can support me only by joining my Telegram Channel and the App Support Group by navigating to Settings > About" to "يمكنك دعمي فقط عبر الانضمام إلى قناتي على تيليجرام ومجموعة دعم التطبيق من الإعدادات > حول",
        "match" to "تطابق",
        "2 calls connected" to "مكالمتان متصلتان"
    )

    private val HINDI: Map<String, String> = mapOf(
        "Add notes about this call…" to "इस कॉल के बारे में नोट्स जोड़ें…",
        "Add to Favourites" to "पसंदीदा में जोड़ें",
        "Add/Remove Favourite" to "पसंदीदा जोड़ें/हटाएँ",
        "All" to "सभी",
        "Amount" to "मात्रा",
        "An alphanumeric password you choose" to "आपके द्वारा चुना गया अक्षर-अंक पासवर्ड",
        "Announcements · Updates · Feature Requests · Bug Fixes · Support" to "घोषणाएँ · अपडेट · फ़ीचर अनुरोध · बग फ़िक्स · सहायता",
        "App Lock" to "ऐप लॉक",
        "App Lock Enabled" to "ऐप लॉक सक्षम है",
        "Appearance" to "दिखावट",
        "Auto Delete" to "स्वतः हटाएँ",
        "Auto Delete With Respect To Space" to "स्पेस के अनुसार स्वतः हटाएँ",
        "Auto Delete With Respect To Time" to "समय के अनुसार स्वतः हटाएँ",
        "Back" to "वापस",
        "Back 5s" to "5 सेकंड पीछे",
        "Backspace" to "बैकस्पेस",
        "Biometrics" to "बायोमेट्रिक्स",
        "Call" to "कॉल",
        "Call Recording" to "कॉल रिकॉर्डिंग",
        "Call recording is active. Turn off to fully stop all call monitoring." to "कॉल रिकॉर्डिंग सक्रिय है। सभी कॉल निगरानी पूरी तरह रोकने के लिए इसे बंद करें।",
        "Call recording is turned off" to "कॉल रिकॉर्डिंग बंद है",
        "Calls aren't being monitored or recorded. Tap to turn it on in Settings." to "कॉल की निगरानी या रिकॉर्डिंग नहीं हो रही है। सेटिंग्स में इसे चालू करने के लिए टैप करें।",
        "Cancel" to "रद्द करें",
        "Cancel selection" to "चयन रद्द करें",
        "Choose a Folder" to "फ़ोल्डर चुनें",
        "Choose a storage location" to "संग्रहण स्थान चुनें",
        "Choose how you'd like to confirm it's really you before Ever Call Recorder opens." to "चुनें कि Ever Call Recorder खुलने से पहले आप अपनी पहचान कैसे सत्यापित करना चाहते हैं।",
        "Close" to "बंद करें",
        "Confirm" to "पुष्टि करें",
        "Confirm It's You" to "पुष्टि करें कि यह आप हैं",
        "Confirm it's you" to "पुष्टि करें कि यह आप हैं",
        "Confirm PIN" to "PIN की पुष्टि करें",
        "Confirm password" to "पासवर्ड की पुष्टि करें",
        "Confirm your PIN" to "अपना PIN पुष्टि करें",
        "Contact" to "संपर्क",
        "Contact 1" to "संपर्क 1",
        "Contact 2" to "संपर्क 2",
        "Continue" to "जारी रखें",
        "Create a PIN" to "PIN बनाएँ",
        "Create a Password" to "पासवर्ड बनाएँ",
        "Date" to "दिनांक",
        "Delete" to "हटाएँ",
        "Delete Notes With Recording" to "रिकॉर्डिंग के साथ नोट्स हटाएँ",
        "Delete Recording?" to "रिकॉर्डिंग हटाएँ?",
        "Delete oldest recordings when folder exceeds:" to "जब फ़ोल्डर इस सीमा से अधिक हो जाए तो सबसे पुरानी रिकॉर्डिंग हटाएँ:",
        "Delete recordings older than:" to "इससे पुरानी रिकॉर्डिंग हटाएँ:",
        "Delete selected" to "चयनित हटाएँ",
        "Direction" to "दिशा",
        "Download" to "डाउनलोड करें",
        "Downloading Update" to "अपडेट डाउनलोड हो रहा है",
        "Downloading…" to "डाउनलोड हो रहा है…",
        "Duration" to "अवधि",
        "Enable Call Recording" to "कॉल रिकॉर्डिंग सक्षम करें",
        "English (Provided as fallback)" to "अंग्रेज़ी (फ़ॉलबैक के रूप में)",
        "Enter it once more to confirm." to "पुष्टि करने के लिए इसे एक बार फिर दर्ज करें।",
        "Enter your PIN" to "अपना PIN दर्ज करें",
        "Enter your PIN to continue." to "जारी रखने के लिए अपना PIN दर्ज करें।",
        "Enter your Password" to "अपना पासवर्ड दर्ज करें",
        "Enter your password to continue." to "जारी रखने के लिए अपना पासवर्ड दर्ज करें।",
        "Ever Call Recorder" to "Ever कॉल रिकॉर्डर",
        "Ever Dialer Settings" to "Ever Dialer सेटिंग्स",
        "Example Checked Toggle" to "चयनित टॉगल उदाहरण",
        "Example Disabled Toggle" to "अक्षम टॉगल उदाहरण",
        "Example Unchecked Toggle" to "अचयनित टॉगल उदाहरण",
        "Exit" to "बाहर निकलें",
        "Failed to delete recording" to "रिकॉर्डिंग हटाने में विफल",
        "Failed to save recordings" to "रिकॉर्डिंग सहेजने में विफल",
        "Favourite" to "पसंदीदा",
        "Favourites" to "पसंदीदा",
        "Follow the system prompt to enable biometric unlock." to "बायोमेट्रिक अनलॉक सक्षम करने के लिए सिस्टम निर्देश का पालन करें।",
        "Format" to "फ़ॉर्मैट",
        "Forward 5s" to "5 सेकंड आगे",
        "Granted" to "अनुमति प्राप्त",
        "Hide password" to "पासवर्ड छिपाएँ",
        "Home" to "होम",
        "Hours" to "घंटे",
        "Days" to "दिन",
        "Time" to "समय",
        "MB" to "MB",
        "GB" to "GB",
        "Incoming" to "इनकमिंग",
        "Incorrect PIN, try again." to "गलत PIN, पुनः प्रयास करें।",
        "Incorrect password, try again." to "गलत पासवर्ड, पुनः प्रयास करें।",
        "Info" to "जानकारी",
        "Integrate Notes Section" to "नोट्स अनुभाग एकीकृत करें",
        "Internal Storage" to "आंतरिक संग्रहण",
        "Join" to "जुड़ें",
        "Left Swipe Action" to "बायाँ स्वाइप क्रिया",
        "Memory Card" to "मेमोरी कार्ड",
        "Merged Call (2 people)" to "मर्ज की गई कॉल (2 लोग)",
        "Multi-party Call" to "मल्टी-पार्टी कॉल",
        "Name" to "नाम",
        "Name A → Z" to "नाम A → Z",
        "Name Z → A" to "नाम Z → A",
        "Newest first" to "नवीनतम पहले",
        "No" to "नहीं",
        "No favourites yet" to "अभी तक कोई पसंदीदा नहीं",
        "No favorites yet" to "अभी तक कोई पसंदीदा नहीं",
        "No fingerprint or face set up on this device yet" to "इस डिवाइस पर अभी तक कोई फ़िंगरप्रिंट या चेहरा सेट नहीं है",
        "No recordings yet" to "अभी तक कोई रिकॉर्डिंग नहीं",
        "No results found" to "कोई परिणाम नहीं मिला",
        "No sub-folders here" to "यहाँ कोई उप-फ़ोल्डर नहीं है",
        "None" to "कोई नहीं",
        "Normally the Call Recording menu sits below Fake Calls in Ever Dialer's Settings. Turn this on to move it up near the top, right below Updates, under its own \"Call Recording\" heading." to "आम तौर पर कॉल रिकॉर्डिंग मेनू Ever Dialer की सेटिंग्स में फ़ेक कॉल्स के नीचे होता है। इसे ऊपर, अपडेट्स के ठीक नीचे अपने अलग \"कॉल रिकॉर्डिंग\" शीर्षक के अंतर्गत ले जाने के लिए चालू करें।",
        "Not Now" to "अभी नहीं",
        "Note" to "नोट",
        "Notes" to "नोट्स",
        "Notification access" to "नोटिफ़िकेशन अनुमति",
        "Number" to "नंबर",
        "Number 1" to "नंबर 1",
        "Number 2" to "नंबर 2",
        "OK" to "ठीक है",
        "ON" to "चालू",
        "Off" to "बंद",
        "Off · tap to set up" to "बंद · सेट अप करने के लिए टैप करें",
        "Off — nothing about your calls is monitored or recorded." to "बंद — आपकी कॉल्स के बारे में कुछ भी मॉनिटर या रिकॉर्ड नहीं किया जाता।",
        "Oldest first" to "सबसे पुराना पहले",
        "Outgoing" to "आउटगोइंग",
        "PIN" to "PIN",
        "PINs didn't match - try again." to "PIN मेल नहीं खाए - पुनः प्रयास करें।",
        "Password" to "पासवर्ड",
        "Passwords don't match" to "पासवर्ड मेल नहीं खाते",
        "Pause" to "रोकें",
        "Play" to "चलाएँ",
        "Please wait…" to "कृपया प्रतीक्षा करें…",
        "Preview with highlights:" to "हाइलाइट्स के साथ पूर्वावलोकन:",
        "Record calls from apps" to "ऐप्स से कॉल्स रिकॉर्ड करें",
        "Recording" to "रिकॉर्डिंग",
        "Recording Info" to "रिकॉर्डिंग जानकारी",
        "Recordings will appear here once calls are captured." to "कॉल कैप्चर होने के बाद रिकॉर्डिंग यहाँ दिखाई देंगी।",
        "Remove Favourite" to "पसंदीदा से हटाएँ",
        "Required" to "आवश्यक",
        "Right Swipe Action" to "दायाँ स्वाइप क्रिया",
        "Save" to "सहेजें",
        "Save Privately In-App" to "ऐप में निजी रूप से सहेजें",
        "Save Recordings" to "रिकॉर्डिंग सहेजें",
        "Save here" to "यहाँ सहेजें",
        "Search" to "खोजें",
        "Search in Ever Dialer" to "Ever Dialer में खोजें",
        "Select" to "चुनें",
        "Select All" to "सभी चुनें",
        "Select an option" to "एक विकल्प चुनें",
        "Selected" to "चयनित",
        "Set Password" to "पासवर्ड सेट करें",
        "Set Up App Lock" to "ऐप लॉक सेट अप करें",
        "Set up a fingerprint or face in system settings" to "सिस्टम सेटिंग्स में फ़िंगरप्रिंट या चेहरा सेट करें",
        "Settings" to "सेटिंग्स",
        "Setup Progress" to "सेटअप प्रगति",
        "Share" to "साझा करें",
        "Share Recording" to "रिकॉर्डिंग साझा करें",
        "Share Recordings" to "रिकॉर्डिंग साझा करें",
        "Share selected" to "चयनित साझा करें",
        "Show Recording Menu Below Updates" to "अपडेट्स के नीचे रिकॉर्डिंग मेनू दिखाएँ",
        "Show password" to "पासवर्ड दिखाएँ",
        "Size" to "आकार",
        "Skip" to "छोड़ें",
        "Tap the heart icon on any recording to save it here." to "किसी भी रिकॉर्डिंग को यहाँ सहेजने के लिए दिल के आइकन पर टैप करें।",
        "Temporarily unavailable on this device" to "इस डिवाइस पर अस्थायी रूप से अनुपलब्ध",
        "This cannot be selected" to "इसे चुना नहीं जा सकता",
        "This device has no biometric sensor" to "इस डिवाइस में बायोमेट्रिक सेंसर नहीं है",
        "This is what a toggle list item looks like" to "टॉगल सूची आइटम ऐसा दिखता है",
        "Today" to "आज",
        "Try Again" to "पुनः प्रयास करें",
        "Try a different search term." to "कोई भिन्न खोज शब्द आज़माएँ।",
        "Type" to "प्रकार",
        "Unknown" to "अज्ञात",
        "Unknown Version" to "अज्ञात संस्करण",
        "Unknown date" to "अज्ञात तिथि",
        "Unlock" to "अनलॉक करें",
        "Unlock Ever Call Recorder" to "Ever कॉल रिकॉर्डर अनलॉक करें",
        "Unlock with Biometrics" to "बायोमेट्रिक्स से अनलॉक करें",
        "Update Available" to "अपडेट उपलब्ध है",
        "Use PIN or Password instead" to "इसके बजाय PIN या पासवर्ड उपयोग करें",
        "Use your fingerprint or face to continue." to "जारी रखने के लिए अपना फ़िंगरप्रिंट या चेहरा उपयोग करें।",
        "Use your fingerprint or face to enable App Lock" to "ऐप लॉक सक्षम करने के लिए फ़िंगरप्रिंट या चेहरा उपयोग करें",
        "Use your fingerprint or face unlock" to "अनलॉक करने के लिए फ़िंगरप्रिंट या फेस अनलॉक उपयोग करें",
        "Vibration" to "कंपन",
        "View Contact" to "संपर्क देखें",
        "View Contacts" to "संपर्क देखें",
        "View Info" to "जानकारी देखें",
        "Welcome!" to "स्वागत है!",
        "Would you like to download and install it now?" to "क्या आप इसे अभी डाउनलोड और इंस्टॉल करना चाहेंगे?",
        "Yes" to "हाँ",
        "Yesterday" to "कल",
        "You can still save to this location." to "आप अभी भी इस स्थान पर सहेज सकते हैं।",
        "You can support me only by joining my Telegram Channel and the App Support Group by navigating to Settings > About" to "आप सेटिंग्स > परिचय में जाकर मेरे Telegram चैनल और ऐप सहायता समूह से जुड़कर ही मेरा समर्थन कर सकते हैं",
        "match" to "मेल",
        "2 calls connected" to "2 कॉल्स जुड़ी हैं"
    )

    private val TAMIL: Map<String, String> = mapOf(
        "Add notes about this call…" to "இந்த அழைப்பைப் பற்றி குறிப்புகளைச் சேர்க்கவும்…",
        "Add to Favourites" to "விருப்பத்தில் சேர்",
        "Add/Remove Favourite" to "விருப்பத்தில் சேர்/நீக்கு",
        "All" to "அனைத்தும்",
        "Amount" to "அளவு",
        "An alphanumeric password you choose" to "நீங்கள் தேர்ந்தெடுக்கும் எழுத்து-எண் கடவுச்சொல்",
        "Announcements · Updates · Feature Requests · Bug Fixes · Support" to "அறிவிப்புகள் · புதுப்பிப்புகள் · அம்ச கோரிக்கைகள் · பிழை திருத்தங்கள் · ஆதரவு",
        "App Lock" to "ஆப் பூட்டு",
        "App Lock Enabled" to "ஆப் பூட்டு இயக்கப்பட்டது",
        "Appearance" to "தோற்றம்",
        "Auto Delete" to "தானியங்கு நீக்கம்",
        "Auto Delete With Respect To Space" to "இடத்திற்கு ஏற்ப தானியங்கு நீக்கம்",
        "Auto Delete With Respect To Time" to "நேரத்திற்கு ஏற்ப தானியங்கு நீக்கம்",
        "Back" to "பின்",
        "Back 5s" to "5 விநாடி பின்",
        "Backspace" to "பின்அழி",
        "Biometrics" to "பயோமெட்ரிக்ஸ்",
        "Call" to "அழைப்பு",
        "Call Recording" to "அழைப்பு பதிவு",
        "Call recording is active. Turn off to fully stop all call monitoring." to "அழைப்பு பதிவு செயலில் உள்ளது. அனைத்து அழைப்பு கண்காணிப்பையும் நிறுத்த இதை அணைக்கவும்.",
        "Call recording is turned off" to "அழைப்பு பதிவு அணைக்கப்பட்டுள்ளது",
        "Calls aren't being monitored or recorded. Tap to turn it on in Settings." to "அழைப்புகள் கண்காணிக்கப்படவில்லை அல்லது பதிவு செய்யப்படவில்லை. அமைப்புகளில் இயக்கத் தட்டவும்.",
        "Cancel" to "ரத்து",
        "Cancel selection" to "தேர்வை ரத்து செய்",
        "Choose a Folder" to "கோப்புறையைத் தேர்ந்தெடு",
        "Choose a storage location" to "சேமிப்பக இடத்தைத் தேர்ந்தெடு",
        "Choose how you'd like to confirm it's really you before Ever Call Recorder opens." to "Ever Call Recorder திறப்பதற்கு முன் உங்கள் அடையாளத்தை எவ்வாறு உறுதிப்படுத்த விரும்புகிறீர்கள் என்பதைத் தேர்ந்தெடுக்கவும்.",
        "Close" to "மூடு",
        "Confirm" to "உறுதிப்படுத்து",
        "Confirm It's You" to "நீங்கள் தான் என உறுதிப்படுத்துங்கள்",
        "Confirm it's you" to "நீங்கள் தான் என உறுதிப்படுத்துங்கள்",
        "Confirm PIN" to "PIN-ஐ உறுதிப்படுத்து",
        "Confirm password" to "கடவுச்சொல்லை உறுதிப்படுத்து",
        "Confirm your PIN" to "உங்கள் PIN-ஐ உறுதிப்படுத்தவும்",
        "Contact" to "தொடர்பு",
        "Contact 1" to "தொடர்பு 1",
        "Contact 2" to "தொடர்பு 2",
        "Continue" to "தொடர்க",
        "Create a PIN" to "PIN உருவாக்கு",
        "Create a Password" to "கடவுச்சொல் உருவாக்கு",
        "Date" to "தேதி",
        "Delete" to "நீக்கு",
        "Delete Notes With Recording" to "பதிவுடன் குறிப்புகளையும் நீக்கு",
        "Delete Recording?" to "பதிவை நீக்கவா?",
        "Delete oldest recordings when folder exceeds:" to "கோப்புறை இந்த அளவைத் தாண்டும்போது பழைய பதிவுகளை நீக்கு:",
        "Delete recordings older than:" to "இதை விட பழைய பதிவுகளை நீக்கு:",
        "Delete selected" to "தேர்ந்தெடுத்தவற்றை நீக்கு",
        "Direction" to "திசை",
        "Download" to "பதிவிறக்கு",
        "Downloading Update" to "புதுப்பிப்பு பதிவிறக்கப்படுகிறது",
        "Downloading…" to "பதிவிறக்கப்படுகிறது…",
        "Duration" to "கால அளவு",
        "Enable Call Recording" to "அழைப்பு பதிவை இயக்கு",
        "English (Provided as fallback)" to "ஆங்கிலம் (மாற்றாக வழங்கப்பட்டது)",
        "Enter it once more to confirm." to "உறுதிப்படுத்த மீண்டும் ஒருமுறை உள்ளிடவும்.",
        "Enter your PIN" to "உங்கள் PIN-ஐ உள்ளிடவும்",
        "Enter your PIN to continue." to "தொடர உங்கள் PIN-ஐ உள்ளிடவும்.",
        "Enter your Password" to "உங்கள் கடவுச்சொல்லை உள்ளிடவும்",
        "Enter your password to continue." to "தொடர உங்கள் கடவுச்சொல்லை உள்ளிடவும்.",
        "Ever Call Recorder" to "Ever அழைப்புப் பதிவாளர்",
        "Ever Dialer Settings" to "Ever Dialer அமைப்புகள்",
        "Example Checked Toggle" to "தேர்ந்தெடுக்கப்பட்ட மாற்றி உதாரணம்",
        "Example Disabled Toggle" to "முடக்கப்பட்ட மாற்றி உதாரணம்",
        "Example Unchecked Toggle" to "தேர்ந்தெடுக்கப்படாத மாற்றி உதாரணம்",
        "Exit" to "வெளியேறு",
        "Failed to delete recording" to "பதிவை நீக்க முடியவில்லை",
        "Failed to save recordings" to "பதிவுகளைச் சேமிக்க முடியவில்லை",
        "Favourite" to "விருப்பம்",
        "Favourites" to "விருப்பங்கள்",
        "Follow the system prompt to enable biometric unlock." to "பயோமெட்ரிக் திறப்பை இயக்க கணினி வழிகாட்டுதலைப் பின்பற்றவும்.",
        "Format" to "வடிவம்",
        "Forward 5s" to "5 விநாடி முன்",
        "Granted" to "அனுமதிக்கப்பட்டது",
        "Hide password" to "கடவுச்சொல்லை மறை",
        "Home" to "முகப்பு",
        "Hours" to "மணி",
        "Days" to "நாட்கள்",
        "Time" to "நேரம்",
        "MB" to "MB",
        "GB" to "GB",
        "Incoming" to "உள்வரும்",
        "Incorrect PIN, try again." to "தவறான PIN, மீண்டும் முயற்சிக்கவும்.",
        "Incorrect password, try again." to "தவறான கடவுச்சொல், மீண்டும் முயற்சிக்கவும்.",
        "Info" to "தகவல்",
        "Integrate Notes Section" to "குறிப்புகள் பிரிவை ஒருங்கிணைக்கவும்",
        "Internal Storage" to "உள்ளமை சேமிப்பகம்",
        "Join" to "சேர்",
        "Left Swipe Action" to "இடது ஸ்வைப் செயல்",
        "Memory Card" to "மெமரி கார்டு",
        "Merged Call (2 people)" to "இணைக்கப்பட்ட அழைப்பு (2 நபர்கள்)",
        "Multi-party Call" to "பலர் அழைப்பு",
        "Name" to "பெயர்",
        "Name A → Z" to "பெயர் A → Z",
        "Name Z → A" to "பெயர் Z → A",
        "Newest first" to "புதியவை முதலில்",
        "No" to "இல்லை",
        "No favourites yet" to "இன்னும் விருப்பங்கள் எதுவும் இல்லை",
        "No favorites yet" to "இன்னும் விருப்பங்கள் எதுவும் இல்லை",
        "No fingerprint or face set up on this device yet" to "இந்தச் சாதனத்தில் இதுவரை கைரேகை அல்லது முகம் அமைக்கப்படவில்லை",
        "No recordings yet" to "இன்னும் பதிவுகள் எதுவும் இல்லை",
        "No results found" to "முடிவுகள் எதுவும் கிடைக்கவில்லை",
        "No sub-folders here" to "இங்கே துணைக் கோப்புறைகள் இல்லை",
        "None" to "ஏதுமில்லை",
        "Normally the Call Recording menu sits below Fake Calls in Ever Dialer's Settings. Turn this on to move it up near the top, right below Updates, under its own \"Call Recording\" heading." to "வழக்கமாக Ever Dialer அமைப்புகளில் போலி அழைப்புகளுக்குக் கீழே அழைப்பு பதிவு மெனு இருக்கும். அதை மேலே புதுப்பிப்புகளுக்குக் கீழே \"அழைப்பு பதிவு\" என்ற தனித் தலைப்பின் கீழ் நகர்த்த இதை இயக்கவும்.",
        "Not Now" to "இப்போது வேண்டாம்",
        "Note" to "குறிப்பு",
        "Notes" to "குறிப்புகள்",
        "Notification access" to "அறிவிப்பு அணுகல்",
        "Number" to "எண்",
        "Number 1" to "எண் 1",
        "Number 2" to "எண் 2",
        "OK" to "சரி",
        "ON" to "இயக்கத்தில்",
        "Off" to "அணைக்கப்பட்டது",
        "Off · tap to set up" to "அணைக்கப்பட்டது · அமைக்கத் தட்டவும்",
        "Off — nothing about your calls is monitored or recorded." to "அணைக்கப்பட்டது — உங்கள் அழைப்புகள் எதுவும் கண்காணிக்கப்படவோ பதிவு செய்யப்படவோ இல்லை.",
        "Oldest first" to "பழையவை முதலில்",
        "Outgoing" to "வெளிச்செல்லும்",
        "PIN" to "PIN",
        "PINs didn't match - try again." to "PIN-கள் பொருந்தவில்லை - மீண்டும் முயற்சிக்கவும்.",
        "Password" to "கடவுச்சொல்",
        "Passwords don't match" to "கடவுச்சொற்கள் பொருந்தவில்லை",
        "Pause" to "இடைநிறுத்து",
        "Play" to "இயக்கு",
        "Please wait…" to "தயவுசெய்து காத்திருக்கவும்…",
        "Preview with highlights:" to "சிறப்பம்சங்களுடன் முன்னோட்டம்:",
        "Record calls from apps" to "ஆப்களில் இருந்து அழைப்புகளைப் பதிவு செய்",
        "Recording" to "பதிவு",
        "Recording Info" to "பதிவு தகவல்",
        "Recordings will appear here once calls are captured." to "அழைப்புகள் பதிவு செய்யப்பட்டவுடன் இங்கே தோன்றும்.",
        "Remove Favourite" to "விருப்பத்திலிருந்து நீக்கு",
        "Required" to "தேவை",
        "Right Swipe Action" to "வலது ஸ்வைப் செயல்",
        "Save" to "சேமி",
        "Save Privately In-App" to "ஆப்பிற்குள் தனிப்பட்ட முறையில் சேமி",
        "Save Recordings" to "பதிவுகளைச் சேமி",
        "Save here" to "இங்கே சேமி",
        "Search" to "தேடு",
        "Search in Ever Dialer" to "Ever Dialer இல் தேடு",
        "Select" to "தேர்ந்தெடு",
        "Select All" to "அனைத்தையும் தேர்ந்தெடு",
        "Select an option" to "ஒரு விருப்பத்தைத் தேர்ந்தெடு",
        "Selected" to "தேர்ந்தெடுக்கப்பட்டது",
        "Set Password" to "கடவுச்சொல் அமை",
        "Set Up App Lock" to "ஆப் பூட்டு அமை",
        "Set up a fingerprint or face in system settings" to "கணினி அமைப்புகளில் கைரேகை அல்லது முகத்தை அமைக்கவும்",
        "Settings" to "அமைப்புகள்",
        "Setup Progress" to "அமைப்பு நிலை",
        "Share" to "பகிர்",
        "Share Recording" to "பதிவைப் பகிர்",
        "Share Recordings" to "பதிவுகளைப் பகிர்",
        "Share selected" to "தேர்ந்தெடுத்தவற்றைப் பகிர்",
        "Show Recording Menu Below Updates" to "புதுப்பிப்புகளுக்குக் கீழே பதிவு மெனுவைக் காட்டு",
        "Show password" to "கடவுச்சொல்லைக் காட்டு",
        "Size" to "அளவு",
        "Skip" to "தவிர்",
        "Tap the heart icon on any recording to save it here." to "எந்தவொரு பதிவையும் இங்கே சேமிக்க இதய ஐகானைத் தட்டவும்.",
        "Temporarily unavailable on this device" to "இந்தச் சாதனத்தில் தற்காலிகமாகக் கிடைக்கவில்லை",
        "This cannot be selected" to "இதைத் தேர்ந்தெடுக்க முடியாது",
        "This device has no biometric sensor" to "இந்தச் சாதனத்தில் பயோமெட்ரிக் சென்சார் இல்லை",
        "This is what a toggle list item looks like" to "மாற்றிப் பட்டியல் உருப்படி இப்படித்தான் இருக்கும்",
        "Today" to "இன்று",
        "Try Again" to "மீண்டும் முயற்சிக்கவும்",
        "Try a different search term." to "வேறு தேடல் சொல்லை முயற்சிக்கவும்.",
        "Type" to "வகை",
        "Unknown" to "தெரியாதது",
        "Unknown Version" to "தெரியாத பதிப்பு",
        "Unknown date" to "தெரியாத தேதி",
        "Unlock" to "பூட்டைத் திற",
        "Unlock Ever Call Recorder" to "Ever அழைப்புப் பதிவாளரைத் திற",
        "Unlock with Biometrics" to "பயோமெட்ரிக்ஸ் மூலம் திற",
        "Update Available" to "புதுப்பிப்பு உள்ளது",
        "Use PIN or Password instead" to "பதிலாக PIN அல்லது கடவுச்சொல்லைப் பயன்படுத்தவும்",
        "Use your fingerprint or face to continue." to "தொடர உங்கள் கைரேகை அல்லது முகத்தைப் பயன்படுத்தவும்.",
        "Use your fingerprint or face to enable App Lock" to "ஆப் பூட்டை இயக்க உங்கள் கைரேகை அல்லது முகத்தைப் பயன்படுத்தவும்",
        "Use your fingerprint or face unlock" to "திறக்க கைரேகை அல்லது முக அங்கீகாரத்தைப் பயன்படுத்தவும்",
        "Vibration" to "அதிர்வு",
        "View Contact" to "தொடர்பைக் காண்க",
        "View Contacts" to "தொடர்புகளைக் காண்க",
        "View Info" to "தகவலைக் காண்க",
        "Welcome!" to "வரவேற்கிறோம்!",
        "Would you like to download and install it now?" to "இப்போது பதிவிறக்கி நிறுவ விரும்புகிறீர்களா?",
        "Yes" to "ஆம்",
        "Yesterday" to "நேற்று",
        "You can still save to this location." to "இந்த இடத்தில் இன்னும் சேமிக்கலாம்.",
        "You can support me only by joining my Telegram Channel and the App Support Group by navigating to Settings > About" to "அமைப்புகள் > பற்றி என்பதன் வழியாக எனது Telegram சேனல் மற்றும் ஆப் ஆதரவு குழுவில் இணைவதன் மூலம் மட்டுமே என்னை ஆதரிக்க முடியும்",
        "match" to "பொருத்தம்",
        "2 calls connected" to "2 அழைப்புகள் இணைக்கப்பட்டுள்ளன"
    )
}

/**
 * Composable translation lookup inside `:recorder` UI.
 */
@Composable
fun rtr(key: String): String {
    val context = LocalContext.current
    RecorderStrings.ensureSynced(context)
    return RecorderStrings.get(key, RecorderStrings.currentLanguage)
}

/**
 * Composable localized XML string resource lookup inside `:recorder` UI that respects
 * Ever Dialer's runtime `"app_language"` setting without needing an Activity restart.
 */
@Composable
fun rtrRes(@StringRes id: Int, vararg formatArgs: Any): String {
    val context = LocalContext.current
    RecorderStrings.ensureSynced(context)
    val lang = RecorderStrings.currentLanguage
    val res = remember(context, lang) { RecorderStrings.localizedResources(context, lang) }
    return remember(res, id, formatArgs) {
        try {
            if (formatArgs.isEmpty()) res.getString(id) else res.getString(id, *formatArgs)
        } catch (_: Exception) {
            if (formatArgs.isEmpty()) context.getString(id) else context.getString(id, *formatArgs)
        }
    }
}
