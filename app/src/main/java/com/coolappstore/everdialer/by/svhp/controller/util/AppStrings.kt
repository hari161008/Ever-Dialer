package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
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
 * Convenience composable to translate and format a string key with arguments using [LocalAppLanguage].
 */
@Composable
fun tr(key: String, vararg args: Any?): String {
    val lang = LocalAppLanguage.current
    return AppStrings.format(key, lang, *args)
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
 * Non-composable Context helpers for Toasts, notifications, and Services.
 */
fun Context.trStr(key: String): String {
    val lang = PreferenceManager(this).getAppLanguage()
    return AppStrings.get(key, lang)
}

fun Context.trStr(key: String, vararg args: Any?): String {
    val lang = PreferenceManager(this).getAppLanguage()
    return AppStrings.format(key, lang, *args)
}

/**
 * Centralized in-memory translation repository for Ever Dialer UI strings.
 * Guarantees zero crashes and complete fallback to English whenever a translation key is missing.
 */
object AppStrings {

    @Volatile
    var currentLanguage: String = PreferenceManager.LANGUAGE_SYSTEM

    fun get(key: String, langCode: String = currentLanguage): String {
        val targetLang = if (langCode == PreferenceManager.LANGUAGE_SYSTEM) {
            AppLanguageManager.resolveLocale(langCode).language.lowercase(Locale.ROOT)
        } else {
            langCode.lowercase(Locale.ROOT)
        }

        val map = when (targetLang) {
            PreferenceManager.LANGUAGE_ARABIC, "ar" -> ARABIC
            PreferenceManager.LANGUAGE_FARSI, "fa" -> FARSI
            PreferenceManager.LANGUAGE_HINDI, "hi" -> HINDI
            PreferenceManager.LANGUAGE_TAMIL, "ta" -> TAMIL
            else -> null
        }

        return map?.get(key) ?: key
    }

    fun format(key: String, langCode: String = currentLanguage, vararg args: Any?): String {
        val template = get(key, langCode)
        return try {
            String.format(AppLanguageManager.resolveLocale(langCode), template, *args)
        } catch (_: Throwable) {
            template
        }
    }

    private val FARSI: Map<String, String> = mapOf(
        // Navigation & Tabs
        "Favourites" to "علاقه‌مندی‌ها",
        "Favorites" to "علاقه‌مندی‌ها",
        "Calls" to "تماس‌ها",
        "Recents" to "تماس‌های اخیر",
        "Contacts" to "مخاطبین",
        "SMS" to "پیامک",
        "Groups" to "گروه‌ها",
        "Recordings" to "ضبط‌ها",
        "Notes" to "یادداشت‌ها",
        "Dialpad" to "صفحه‌کلید شماره‌گیری",
        "Search in Ever Dialer" to "جستجو در Ever Dialer",
        "Search" to "جستجو",
        "Settings" to "تنظیمات",

        // Settings Sections
        "General" to "عمومی",
        "Appearance" to "ظاهر",
        "Gestures" to "حرکات",
        "Call Screen" to "صفحه تماس",
        "Advanced" to "پیشرفته",
        "Backup & Restore" to "پشتیبان‌گیری و بازیابی",
        "Languages" to "زبان‌ها",
        "About" to "درباره",

        // Settings Items
        "Default Phone App" to "برنامه تلفن پیش‌فرض",
        "Make Ever Dialer your primary phone application" to "Ever Dialer را به عنوان برنامه اصلی تلفن خود قرار دهید",
        "Speed Dial" to "شماره‌گیری سریع",
        "Quick Responses" to "پاسخ‌های سریع",
        "Blocked Numbers" to "شماره‌های مسدودشده",
        "Manage blocked phone numbers" to "مدیریت شماره‌های تلفن مسدودشده",
        "Sound & Vibration" to "صدا و لرزش",
        "Display & Theme" to "نمایش و پوسته",
        "Swipe Actions" to "اقدامات کشیدن",
        "Call Recording" to "ضبط تماس",
        "SIM Cards" to "سیم‌کارت‌ها",
        "Configure default SIM and preferences" to "پیکربندی سیم‌کارت پیش‌فرض و ترجیحات",
        "App language and layout direction" to "زبان برنامه و جهت چیدمان",
        "About Ever Dialer" to "درباره Ever Dialer",
        "Version" to "نسخه",
        "Search settings" to "جستجو در تنظیمات",
        "Back" to "بازگشت",

        // Languages Screen
        "Choose App Language" to "انتخاب زبان برنامه",
        "Right-to-Left (RTL)" to "راست‌به‌چپ (RTL)",
        "Selecting Arabic activates Right-to-Left layout throughout the app, mirroring navigation and swipes while preserving standard dialpad keys." to "انتخاب زبان‌های راست‌به‌چپ مانند فارسی و عربی، چیدمان راست‌به‌چپ را در سراسر برنامه فعال می‌کند و پیمایش و کشیدن را قرینه می‌کند، در حالی که استاندارد صفحه‌کلید شماره‌گیری حفظ می‌شود.",
        "System default" to "پیش‌فرض سیستم",
        "Follow System" to "پیروی از سیستم",
        "English" to "انگلیسی",
        "Arabic" to "عربی",
        "Farsi" to "فارسی",
        "Hindi" to "هندی",
        "Tamil" to "تامیلی",

        // Call Logs & Filters
        "All" to "همه",
        "Missed" to "ازدست‌رفته",
        "Known" to "شناخته‌شده",
        "Unknown" to "ناشناس",
        "Incoming" to "ورودی",
        "Outgoing" to "خروجی",
        "Blocked" to "مسدودشده",
        "Today" to "امروز",
        "Call Time" to "مدت تماس",
        "No recent calls" to "تماس اخیری وجود ندارد",
        "No call history found" to "سابقه تماسی یافت نشد",
        "Clear call log" to "پاک کردن گزارش تماس",
        "Delete" to "حذف",
        "Cancel" to "لغو",
        "Delete entries?" to "موارد حذف شوند؟",
        "This will permanently delete the selected call log entries." to "این کار موارد انتخاب‌شده از گزارش تماس را برای همیشه حذف می‌کند.",
        "Grouped based on date" to "دسته‌بندی‌شده بر اساس تاریخ",

        // Contacts
        "Search contacts" to "جستجوی مخاطبین",
        "Search contacts..." to "جستجوی مخاطبین...",
        "Create contact" to "ایجاد مخاطب",
        "Create new contact" to "ایجاد مخاطب جدید",
        "Add Contact" to "افزودن مخاطب",
        "Add a new contact" to "افزودن یک مخاطب جدید",
        "Add to existing contact" to "افزودن به مخاطب موجود",
        "Select contact" to "انتخاب مخاطب",
        "No contacts found" to "مخاطبی یافت نشد",
        "Ungrouped" to "بدون گروه",
        "Call" to "تماس",
        "Message" to "پیام",
        "Edit" to "ویرایش",
        "Share" to "اشتراک‌گذاری",
        "Add favorite" to "افزودن به علاقه‌مندی‌ها",
        "Add to favorites" to "افزودن به علاقه‌مندی‌ها",
        "Remove from favorites" to "حذف از علاقه‌مندی‌ها",
        "No favorites yet" to "هنوز علاقه‌مندی وجود ندارد",
        "No favourites yet" to "هنوز علاقه‌مندی وجود ندارد",
        "No Favorites Yet" to "هنوز علاقه‌مندی وجود ندارد",
        "Star a contact to add them here" to "برای افزودن مخاطب به اینجا، آن را ستاره‌دار کنید",
        "Add a new number to existing contact" to "افزودن شماره جدید به مخاطب موجود",
        "Mobile" to "موبایل",
        "Home" to "منزل",
        "Work" to "محل کار",
        "Other" to "سایر",

        // In-Call & Call Activity
        "Incoming Call" to "تماس ورودی",
        "Calling" to "در حال تماس",
        "Calling..." to "در حال تماس...",
        "Call Ended" to "تماس پایان یافت",
        "On Hold" to "در انتظار",
        "Choose account" to "انتخاب حساب",
        "Declined" to "رد شد",
        "Hanging up..." to "در حال قطع تماس...",
        "Connecting..." to "در حال اتصال...",
        "Swipe to answer" to "برای پاسخ دادن بکشید",
        "Swipe to decline" to "برای رد کردن بکشید",
        "Answer" to "پاسخ",
        "Decline" to "رد کردن",
        "Mute" to "بی‌صدا",
        "Unmute" to "رفع بی‌صدا",
        "Speaker" to "بلندگو",
        "Keypad" to "صفحه‌کلید",
        "Hold" to "نگه‌داشتن",
        "Unhold" to "ادامه تماس",
        "Merge" to "ادغام",
        "Merge Calls" to "ادغام تماس‌ها",
        "Add Person" to "افزودن فرد",
        "Add call" to "افزودن تماس",
        "Note" to "یادداشت",
        "Record" to "ضبط",
        "Stop" to "توقف",
        "Recording" to "در حال ضبط",
        "Bluetooth" to "بلوتوث",
        "Hang Up" to "قطع تماس",
        "End call" to "پایان تماس",
        "Auto Redial?" to "شماره‌گیری مجدد خودکار؟",
        "Redial" to "شماره‌گیری مجدد",
        "Redial attempts" to "تلاش‌های شماره‌گیری مجدد",

        // Common Actions
        "OK" to "تایید",
        "Done" to "انجام شد",
        "Save" to "ذخیره",
        "Close" to "بستن",
        "Apply" to "اعمال",
        "Reset" to "بازنشانی",
        "Open" to "باز کردن",
        "Yes" to "بله",
        "No" to "خیر",
        "Voicemail" to "پست صوتی",
        "Clear" to "پاک کردن",

        // Additional UI Strings
        "Select All" to "انتخاب همه",
        "Deselect All" to "لغو انتخاب همه",
        "Select" to "انتخاب",
        "Delete Recording?" to "حذف ضبط؟",
        "Recording Info" to "اطلاعات ضبط",
        "Call recording is turned off" to "ضبط تماس خاموش است",
        "Calls aren't being monitored or recorded. Tap to turn it on in Settings." to "تماس‌ها نظارت یا ضبط نمی‌شوند. برای روشن کردن به تنظیمات بروید.",
        "Checking for Updates" to "در حال بررسی برای به‌روزرسانی‌ها",
        "You're Up to Date" to "برنامه شما به‌روز است",
        "Great!" to "عالی!",
        "View Update" to "مشاهده به‌روزرسانی",
        "Later" to "بعداً",
        "Downloading Update" to "در حال دانلود به‌روزرسانی",
        "Installing when ready…" to "نصب هنگام آماده شدن…",
        "Update Check Failed" to "بررسی به‌روزرسانی ناموفق بود",
        "Choose Sim" to "انتخاب سیم‌کارت",
        "Choose Default Number" to "انتخاب شماره پیش‌فرض",
        "Ask Every Time" to "هر بار پرسیده شود",
        "Select Number" to "انتخاب شماره",
        "Call is Ongoing — Tap to return" to "تماس در جریان است — برای بازگشت ضربه بزنید",
        "Set Up App Lock" to "تنظیم قفل برنامه",
        "Create a PIN" to "ایجاد رمز PIN",
        "Confirm your PIN" to "تایید رمز PIN",
        "Create a Password" to "ایجاد رمز عبور",
        "Confirm password" to "تایید رمز عبور",
        "Unlock with Biometrics" to "باز کردن با بیومتریک",
        "App Lock Enabled" to "قفل برنامه فعال شد",
        "Type your note here…" to "یادداشت خود را اینجا بنویسید…",
        "Type your note here..." to "یادداشت خود را اینجا بنویسید...",
        "Save & Close" to "ذخیره و بستن",
        "Type a message..." to "تایپ پیام...",
        "Grouped based on number" to "دسته‌بندی‌شده بر اساس شماره",
        "App Lock" to "قفل برنامه",
        "Add Code" to "افزودن کد",
        "Title / Name *" to "عنوان / نام *",
        "Code or Number *" to "کد یا شماره *",
        "Description / Note (Optional)" to "توضیحات / یادداشت (اختیاری)",
        "Delete Custom Code?" to "حذف کد سفارشی؟",
        "Check for Updates" to "بررسی برای به‌روزرسانی",
        "Delayed Sending" to "ارسال با تاخیر",
        "Message Signature" to "امضای پیام",
        "Enable signature" to "فعال‌سازی امضا",
        "Maximum MMS Size" to "حداکثر اندازه MMS",
        "Swipe Right Action" to "اقدام کشیدن به راست",
        "Swipe Left Action" to "اقدام کشیدن به چپ",
        "Show Favourites in list" to "نمایش علاقه‌مندی‌ها در فهرست",
        "Volume DND" to "DND دکمه‌های صدا",
        "Auto Call Haptics" to "بازخورد لمسی خودکار تماس",
        "Edit Ring Haptic" to "ویرایش لرزش زنگ",
        "Ring Haptic" to "لرزش زنگ",
        "Call Haptic" to "لرزش تماس",
        "Test Call Haptic" to "تست لرزش تماس",
        "Clear all" to "پاک کردن همه",
        "Clear All" to "پاک کردن همه",
        "Reassign / Replace" to "تخصیص مجدد / جایگزینی",
        "Remove Speed Dial" to "حذف شماره‌گیری سریع",
        "Voicemail Number" to "شماره پست صوتی",
        "Call Voicemail" to "تماس با پست صوتی",
        "Change Voicemail Number" to "تغییر شماره پست صوتی",
        "Reset to Carrier Default" to "بازنشانی به پیش‌فرض اپراتور",
        "No custom codes saved yet" to "هنوز هیچ کد سفارشی ذخیره نشده است",
        "Hidden Contacts" to "مخاطبین پنهان",
        "Contacts Hider Settings" to "تنظیمات مخفی‌کننده مخاطبین",
        "Remove Imported" to "حذف موارد واردشده",
        "Clean Up Groups" to "پاکسازی گروه‌ها",
        "Open SMS Settings" to "باز کردن تنظیمات پیامک",
        "Default SMS app required" to "برنامه پیامک پیش‌فرض الزامی است",
        "Set as default" to "تنظیم به عنوان پیش‌فرض",
        "Empty trash" to "خالی کردن سطل زباله",
        "Empty trash?" to "خالی کردن سطل زباله؟",
        "Delete permanently" to "حذف دائمی",
        "Delete permanently?" to "حذف دائمی؟",
        "Send now" to "ارسال اکنون",
        "Change date" to "تغییر تاریخ",
        "Change time" to "تغییر زمان",
        "Add Phone" to "افزودن تلفن",
        "Add Email" to "افزودن ایمیل",
        "Add Address" to "افزودن آدرس",
        "Birthday" to "تاریخ تولد",
        "Description" to "توضیحات",
        "Visibility" to "قابلیت دیدن",
        "Show full history" to "نمایش کامل سابقه",
        "Contact QR" to "QR مخاطب",
        "Use" to "استفاده",
        "Name (A to Z)" to "نام (الف تا ی)",
        "Name (Z to A)" to "نام (ی تا الف)",
        "Most Contacts" to "بیشترین مخاطبین",
        "Least Contacts" to "کمترین مخاطبین",
        "Select text" to "انتخاب متن",
        "Copy all" to "کپی همه",
        "Schedule" to "زمان‌بندی",
        "Next" to "بعدی",
        "Compact" to "فشرده",
        "Tall" to "بلند",
        "Small" to "کوچک",
        "Large" to "بزرگ",
        "Narrow" to "باریک",
        "Full Width" to "عرض کامل",
        "End Call" to "پایان تماس",
        "Category Name" to "نام دسته‌بندی",
        "Specified" to "مشخص‌شده",
        "Exclude" to "استثنا",
        "Choose Backup Credential" to "انتخاب اعتبار پشتیبان",
        "Animation Style" to "سبک پویانمایی",
        "Context Menu Elements" to "عناصر منوی سیاق",
        "App Theme" to "پوسته برنامه",
        "Color Mode" to "حالت رنگ",
        "Theme Colors" to "رنگ‌های پوسته",
        "Primary Color" to "رنگ اصلی",
        "Hex Color" to "کد رنگ هگز",
        "Fonts" to "قلم‌ها",
        "Roundness" to "گردی گوشه‌ها",
        "Visual Effects" to "جلوه‌های بصری",
        "Call UI" to "رابط کاربری تماس",
        "UI Elements" to "عناصر رابط کاربری",
        "Avatars" to "آواتارها",
        "App Name" to "نام برنامه",
        "Syncing with PC…" to "در حال همگام‌سازی با کامپیوتر…",
        "Connecting…" to "در حال اتصال…",
        "Retry Sync" to "تلاش مجدد همگام‌سازی",
        "Timeline" to "خط زمانی",
        "Recorder" to "ضبط‌کننده",
        "Strength" to "شدت",
        "Time offset" to "افست زمانی",
        "Auto" to "خودکار",
        "Custom" to "سفارشی",
        "Intensity" to "شدت",
        "How Auto Beat Haptics works" to "نحوه کارکرد بازخورد لمسی خودکار",
        "Beat Sensitivity" to "حسایت ضربه",
        "Haptic Strength" to "شدت لرزش",
        "Heads up" to "توجه",
        "Got it" to "متوجه شدم",
        "Retry" to "تلاش مجدد",
        "Device Compatible" to "دستگاه سازگار است",
        "Device Not Compatible" to "دستگاه سازگار نیست",
        "Network Mode" to "حالت شبکه",
        "Configuration Preview" to "پیش‌نمایش پیکربندی",
        "Save Configuration" to "ذخیره پیکربندی",
        "Grant Usage Access" to "اعطای دسترسی استفاده",
        "Search apps" to "جستجوی برنامه‌ها"
    )

    private val ARABIC: Map<String, String> = mapOf(
        // Navigation & Tabs
        "Favourites" to "المفضلة",
        "Favorites" to "المفضلة",
        "Calls" to "المكالمات",
        "Recents" to "المكالمات الأخيرة",
        "Contacts" to "جهات الاتصال",
        "SMS" to "الرسائل",
        "Groups" to "المجموعات",
        "Recordings" to "التسجيلات",
        "Notes" to "الملاحظات",
        "Dialpad" to "لوحة الاتصال",
        "Search in Ever Dialer" to "البحث في إيفر دايلر",
        "Search" to "بحث",
        "Settings" to "الإعدادات",

        // Settings Sections
        "General" to "عام",
        "Appearance" to "المظهر",
        "Gestures" to "الإيماءات",
        "Call Screen" to "شاشة المكالمات",
        "Advanced" to "خيارات متقدمة",
        "Backup & Restore" to "النسخ الاحتياطي والاستعادة",
        "Languages" to "اللغات",
        "About" to "حول",

        // Settings Items
        "Default Phone App" to "تطبيق الهاتف الافتراضي",
        "Make Ever Dialer your primary phone application" to "اجعل إيفر دايلر تطبيق الهاتف الأساسي",
        "Speed Dial" to "الاتصال السريع",
        "Quick Responses" to "الردود السريعة",
        "Blocked Numbers" to "الأرقام المحظورة",
        "Manage blocked phone numbers" to "إدارة أرقام الهواتف المحظورة",
        "Sound & Vibration" to "الصوت والاهتزاز",
        "Display & Theme" to "العرض والسمة",
        "Swipe Actions" to "إجراءات السحب",
        "Call Recording" to "تسجيل المكالمات",
        "SIM Cards" to "بطاقات SIM",
        "Configure default SIM and preferences" to "ضبط بطاقة SIM الافتراضية والتفضيلات",
        "App language and layout direction" to "لغة التطبيق واتجاه التخطيط",
        "About Ever Dialer" to "حول إيفر دايلر",
        "Version" to "الإصدار",
        "Search settings" to "البحث في الإعدادات",
        "Back" to "رجوع",

        // Languages Screen
        "Choose App Language" to "اختر لغة التطبيق",
        "Right-to-Left (RTL)" to "من اليمين إلى اليسار (RTL)",
        "Selecting Arabic activates Right-to-Left layout throughout the app, mirroring navigation and swipes while preserving standard dialpad keys." to "اختيار اللغة العربية يفعّل تخطيط اليمين إلى اليسار في جميع أنحاء التطبيق مع عكس اتجاه التنقل وحفظ ترتيب مفاتيح لوحة الاتصال القياسية.",
        "System default" to "افتراضي النظام",
        "Follow System" to "حسب النظام",
        "English" to "الإنجليزية",
        "Arabic" to "العربية",
        "Farsi" to "الفارسية",
        "Hindi" to "الهندية",
        "Tamil" to "التاميلية",

        // Call Logs & Filters
        "All" to "الكل",
        "Missed" to "الفائتة",
        "Known" to "جهات معروفة",
        "Unknown" to "غير معروف",
        "Incoming" to "واردة",
        "Outgoing" to "صادرة",
        "Blocked" to "محظورة",
        "Today" to "اليوم",
        "Call Time" to "مدة المكالمات",
        "No recent calls" to "لا توجد مكالمات حديثة",
        "No call history found" to "لم يتم العثور على سجل مكالمات",
        "Clear call log" to "مسح سجل المكالمات",
        "Delete" to "حذف",
        "Cancel" to "إلغاء",
        "Delete entries?" to "حذف العناصر المحددة؟",
        "This will permanently delete the selected call log entries." to "سيؤدي هذا إلى حذف سجلات المكالمات المحددة نهائياً.",
        "Grouped based on date" to "مجمعة حسب التاريخ",

        // Contacts
        "Search contacts" to "البحث في جهات الاتصال",
        "Search contacts..." to "البحث في جهات الاتصال...",
        "Create contact" to "إنشاء جهة اتصال",
        "Create new contact" to "إنشاء جهة اتصال جديدة",
        "Add Contact" to "إضافة جهة اتصال",
        "Add a new contact" to "إضافة جهة اتصال جديدة",
        "Add to existing contact" to "إضافة إلى جهة اتصال موجودة",
        "Select contact" to "اختر جهة اتصال",
        "No contacts found" to "لم يتم العثور على جهات اتصال",
        "Ungrouped" to "غير مصنفة",
        "Call" to "اتصال",
        "Message" to "رسالة",
        "Edit" to "تعديل",
        "Share" to "مشاركة",
        "Add favorite" to "إضافة إلى المفضلة",
        "Add to favorites" to "إضافة إلى المفضلة",
        "Remove from favorites" to "إزالة من المفضلة",
        "No favorites yet" to "لا توجد جهات اتصال مفضلة بعد",
        "No favourites yet" to "لا توجد جهات اتصال مفضلة بعد",
        "No Favorites Yet" to "لا توجد جهات اتصال مفضلة بعد",
        "Star a contact to add them here" to "قم بتمييز جهة اتصال بنجمة لإضافتها هنا",
        "Add a new number to existing contact" to "إضافة رقم جديد لجهة اتصال موجودة",
        "Mobile" to "جوال",
        "Home" to "المنزل",
        "Work" to "العمل",
        "Other" to "أخرى",

        // In-Call & Call Activity
        "Incoming Call" to "مكالمة واردة",
        "Calling" to "جارٍ الاتصال",
        "Calling..." to "جارٍ الاتصال...",
        "Call Ended" to "انتهت المكالمة",
        "On Hold" to "قيد الانتظار",
        "Choose account" to "اختر حساباً",
        "Declined" to "تم الرفض",
        "Hanging up..." to "جارٍ إنهاء المكالمة...",
        "Connecting..." to "جارٍ الاتصال...",
        "Swipe to answer" to "اسحب للرد",
        "Swipe to decline" to "اسحب للرفض",
        "Answer" to "رد",
        "Decline" to "رفض",
        "Mute" to "كتم",
        "Unmute" to "إلغاء الكتم",
        "Speaker" to "مكبر الصوت",
        "Keypad" to "لوحة المفاتيح",
        "Hold" to "تعليق",
        "Unhold" to "استئناف",
        "Merge" to "دمج",
        "Merge Calls" to "دمج المكالمات",
        "Add Person" to "إضافة شخص",
        "Add call" to "إضافة مكالمة",
        "Note" to "ملاحظة",
        "Record" to "تسجيل",
        "Stop" to "إيقاف",
        "Recording" to "جارٍ التسجيل",
        "Bluetooth" to "بلوتوث",
        "Hang Up" to "إنهاء المكالمة",
        "End call" to "إنهاء المكالمة",
        "Auto Redial?" to "إعادة الاتصال التلقائي؟",
        "Redial" to "إعادة الاتصال",
        "Redial attempts" to "محاولات إعادة الاتصال",

        // Common Actions
        "OK" to "حسناً",
        "Done" to "تم",
        "Save" to "حفظ",
        "Close" to "إغلاق",
        "Apply" to "تطبيق",
        "Reset" to "إعادة ضبط",
        "Open" to "فتح",
        "Yes" to "نعم",
        "No" to "لا",
        "Voicemail" to "البريد الصوتي",
        "Clear" to "مسح"
    )

    private val HINDI: Map<String, String> = mapOf(
        // Navigation & Tabs
        "Favourites" to "पसंदीदा",
        "Favorites" to "पसंदीदा",
        "Calls" to "कॉल",
        "Recents" to "हाल के",
        "Contacts" to "संपर्क",
        "SMS" to "एसएमएस",
        "Groups" to "समूह",
        "Recordings" to "रिकॉर्डिंग",
        "Notes" to "नोट्स",
        "Dialpad" to "डायलपैड",
        "Search in Ever Dialer" to "एवर डायलर में खोजें",
        "Search" to "खोजें",
        "Settings" to "सेटिंग्स",

        // Settings Sections
        "General" to "सामान्य",
        "Appearance" to "दिखावट",
        "Gestures" to "जेस्चर",
        "Call Screen" to "कॉल स्क्रीन",
        "Advanced" to "उन्नत",
        "Backup & Restore" to "बैकअप और रीस्टोर",
        "Languages" to "भाषाएं",
        "About" to "के बारे में",

        // Settings Items
        "Default Phone App" to "डिफ़ॉल्ट फ़ोन ऐप",
        "Make Ever Dialer your primary phone application" to "एवर डायलर को अपना मुख्य फ़ोन ऐप बनाएं",
        "Speed Dial" to "स्पीड डायल",
        "Quick Responses" to "त्वरित प्रतिक्रियाएं",
        "Blocked Numbers" to "ब्लॉक किए गए नंबर",
        "Manage blocked phone numbers" to "ब्लॉक किए गए फ़ोन नंबर प्रबंधित करें",
        "Sound & Vibration" to "ध्वनि और कंपन",
        "Display & Theme" to "प्रदर्शन और थीम",
        "Swipe Actions" to "स्वाइप क्रियाएं",
        "Call Recording" to "कॉल रिकॉर्डिंग",
        "SIM Cards" to "सिम कार्ड",
        "Configure default SIM and preferences" to "डिफ़ॉल्ट सिम और प्राथमिकताएं सेट करें",
        "App language and layout direction" to "ऐप भाषा और लेआउट दिशा",
        "About Ever Dialer" to "एवर डायलर के बारे में",
        "Version" to "संस्करण",
        "Search settings" to "सेटिंग्स खोजें",
        "Back" to "पीछे",

        // Languages Screen
        "Choose App Language" to "ऐप की भाषा चुनें",
        "Right-to-Left (RTL)" to "दाएँ से बाएँ (RTL)",
        "Selecting Arabic activates Right-to-Left layout throughout the app, mirroring navigation and swipes while preserving standard dialpad keys." to "अरबी चुनने से पूरे ऐप में दाएँ से बाएँ लेआउट सक्रिय हो जाता है, जबकि मानक डायलपैड कुंजियों को सुरक्षित रखा जाता है।",
        "System default" to "सिस्टम डिफ़ॉल्ट",
        "Follow System" to "सिस्टम के अनुसार",
        "English" to "अंग्रेज़ी",
        "Arabic" to "अरबी",
        "Farsi" to "फरसी",
        "Hindi" to "हिन्दी",
        "Tamil" to "तमिल",

        // Call Logs & Filters
        "All" to "सभी",
        "Missed" to "मिस्ड",
        "Known" to "ज्ञात",
        "Unknown" to "अज्ञात",
        "Incoming" to "इनकमिंग",
        "Outgoing" to "आउटगोइंग",
        "Blocked" to "ब्लॉक किए गए",
        "Today" to "आज",
        "Call Time" to "कॉल का समय",
        "No recent calls" to "कोई हालिया कॉल नहीं",
        "No call history found" to "कोई कॉल इतिहास नहीं मिला",
        "Clear call log" to "कॉल लॉग साफ़ करें",
        "Delete" to "हटाएं",
        "Cancel" to "रद्द करें",
        "Delete entries?" to "प्रविष्टियां हटाएं?",
        "This will permanently delete the selected call log entries." to "यह चयनित कॉल लॉग प्रविष्टियों को स्थायी रूप से हटा देगा।",
        "Grouped based on date" to "तारीख के आधार पर समूहीकृत",

        // Contacts
        "Search contacts" to "संपर्क खोजें",
        "Search contacts..." to "संपर्क खोजें...",
        "Create contact" to "संपर्क बनाएं",
        "Create new contact" to "नया संपर्क बनाएं",
        "Add Contact" to "संपर्क जोड़ें",
        "Add a new contact" to "नया संपर्क जोड़ें",
        "Add to existing contact" to "मौजूदा संपर्क में जोड़ें",
        "Select contact" to "संपर्क चुनें",
        "No contacts found" to "कोई संपर्क नहीं मिला",
        "Ungrouped" to "बिना समूह के",
        "Call" to "कॉल",
        "Message" to "संदेश",
        "Edit" to "संपादित करें",
        "Share" to "साझा करें",
        "Add favorite" to "पसंदीदा में जोड़ें",
        "Add to favorites" to "पसंदीदा में जोड़ें",
        "Remove from favorites" to "पसंदीदा से हटाएं",
        "No favorites yet" to "अभी तक कोई पसंदीदा नहीं",
        "No favourites yet" to "अभी तक कोई पसंदीदा नहीं",
        "No Favorites Yet" to "अभी तक कोई पसंदीदा नहीं",
        "Star a contact to add them here" to "उन्हें यहाँ जोड़ने के लिए किसी संपर्क को स्टार करें",
        "Add a new number to existing contact" to "मौजूदा संपर्क में नया नंबर जोड़ें",
        "Mobile" to "मोबाइल",
        "Home" to "घर",
        "Work" to "कार्य",
        "Other" to "अन्य",

        // In-Call & Call Activity
        "Incoming Call" to "इनकमिंग कॉल",
        "Calling" to "कॉल हो रही है",
        "Calling..." to "कॉल हो रही है...",
        "Call Ended" to "कॉल समाप्त",
        "On Hold" to "होल्ड पर",
        "Choose account" to "खाता चुनें",
        "Declined" to "अस्वीकार किया गया",
        "Hanging up..." to "कॉल कट रही है...",
        "Connecting..." to "कनेक्ट हो रहा है...",
        "Swipe to answer" to "उत्तर देने के लिए स्वाइप करें",
        "Swipe to decline" to "अस्वीकार करने के लिए स्वाइप करें",
        "Answer" to "उत्तर दें",
        "Decline" to "अस्वीकार करें",
        "Mute" to "म्यूट",
        "Unmute" to "अनम्यूट",
        "Speaker" to "स्पीकर",
        "Keypad" to "कीपैड",
        "Hold" to "होल्ड",
        "Unhold" to "अनहोल्ड",
        "Merge" to "मर्ज करें",
        "Merge Calls" to "कॉल मर्ज करें",
        "Add Person" to "व्यक्ति जोड़ें",
        "Add call" to "कॉल जोड़ें",
        "Note" to "नोट",
        "Record" to "रिकॉर्ड",
        "Stop" to "रोकें",
        "Recording" to "रिकॉर्डिंग जारी",
        "Bluetooth" to "ब्लूटूथ",
        "Hang Up" to "कॉल काटें",
        "End call" to "कॉल समाप्त करें",
        "Auto Redial?" to "ऑटो रीडायल?",
        "Redial" to "रीडायल",
        "Redial attempts" to "रीडायल प्रयास",

        // Common Actions
        "OK" to "ठीक है",
        "Done" to "हो गया",
        "Save" to "सहेजें",
        "Close" to "बंद करें",
        "Apply" to "लागू करें",
        "Reset" to "रीसेट करें",
        "Open" to "खोलें",
        "Yes" to "हाँ",
        "No" to "नहीं",
        "Voicemail" to "वॉइसमेल",
        "Clear" to "साफ़ करें"
    )

    private val TAMIL: Map<String, String> = mapOf(
        // Navigation & Tabs
        "Favourites" to "விருப்பங்கள்",
        "Favorites" to "விருப்பங்கள்",
        "Calls" to "அழைப்புகள்",
        "Recents" to "சமீபத்தியவை",
        "Contacts" to "தொடர்புகள்",
        "SMS" to "குறுஞ்செய்தி",
        "Groups" to "குழுக்கள்",
        "Recordings" to "பதிவுகள்",
        "Notes" to "குறிப்புகள்",
        "Dialpad" to "டயல்பேடு",
        "Search in Ever Dialer" to "எவர் டயலரில் தேடுக",
        "Search" to "தேடுக",
        "Settings" to "அமைப்புகள்",

        // Settings Sections
        "General" to "பொதுவானவை",
        "Appearance" to "தோற்றம்",
        "Gestures" to "சைகைகள்",
        "Call Screen" to "அழைப்புத் திரை",
        "Advanced" to "மேம்பட்டவை",
        "Backup & Restore" to "காப்பு & மீட்டமை",
        "Languages" to "மொழிகள்",
        "About" to "பற்றி",

        // Settings Items
        "Default Phone App" to "இயல்புநிலை தொலைபேசி பயன்பாடு",
        "Make Ever Dialer your primary phone application" to "எவர் டயலரை உங்கள் முதன்மை தொலைபேசி பயன்பாடாக அமைக்கவும்",
        "Speed Dial" to "விரைவு டயல்",
        "Quick Responses" to "விரைவு பதில்கள்",
        "Blocked Numbers" to "தடுக்கப்பட்ட எண்கள்",
        "Manage blocked phone numbers" to "தடுக்கப்பட்ட எண்களை நிர்வகிக்கவும்",
        "Sound & Vibration" to "ஒலி & அதிர்வு",
        "Display & Theme" to "காட்சி & தீம்",
        "Swipe Actions" to "ஸ்வைப் செயல்கள்",
        "Call Recording" to "அழைப்புப் பதிவு",
        "SIM Cards" to "சிம் கார்டுகள்",
        "Configure default SIM and preferences" to "இயல்புநிலை சிம் மற்றும் விருப்பங்களை உள்ளமைக்கவும்",
        "App language and layout direction" to "பயன்பாட்டு மொழி மற்றும் தளவமைப்பு திசை",
        "About Ever Dialer" to "எவர் டயலர் பற்றி",
        "Version" to "பதிப்பு",
        "Search settings" to "அமைப்புகளைத் தேடுக",
        "Back" to "பின்செல்",

        // Languages Screen
        "Choose App Language" to "பயன்பாட்டு மொழியைத் தேர்வுசெய்க",
        "Right-to-Left (RTL)" to "வலமிருந்து இடமாக (RTL)",
        "Selecting Arabic activates Right-to-Left layout throughout the app, mirroring navigation and swipes while preserving standard dialpad keys." to "அரபியைத் தேர்ந்தெடுப்பது பயன்பாட்டில் வலமிருந்து இடமாக அமைப்பைச் செயல்படுத்துகிறது, அதே சமயம் நிலையான டயல்பேட் விசைகளைப் பாதுகாக்கிறது.",
        "System default" to "கணினி இயல்புநிலை",
        "Follow System" to "கணினி அமைப்புப்படி",
        "English" to "ஆங்கிலம்",
        "Arabic" to "அரபு",
        "Farsi" to "தமிழ்",
        "Hindi" to "இந்தி",
        "Tamil" to "தமிழ்",

        // Call Logs & Filters
        "All" to "அனைத்தும்",
        "Missed" to "தவறியவை",
        "Known" to "தெரிந்தவை",
        "Unknown" to "தெரியாதவை",
        "Incoming" to "உள்வரும்",
        "Outgoing" to "வெளிச்செல்லும்",
        "Blocked" to "தடுக்கப்பட்டவை",
        "Today" to "இன்று",
        "Call Time" to "அழைப்பு நேரம்",
        "No recent calls" to "சமீபத்திய அழைப்புகள் எதுவும் இல்லை",
        "No call history found" to "அழைப்பு வரலாறு எதுவும் இல்லை",
        "Clear call log" to "அழைப்புப் பதிவை அழி",
        "Delete" to "நீக்கு",
        "Cancel" to "ரத்துசெய்",
        "Delete entries?" to "பதிவுகளை நீக்கவா?",
        "This will permanently delete the selected call log entries." to "இது தேர்ந்தெடுக்கப்பட்ட அழைப்புப் பதிவுகளை நிரந்தரமாக நீக்கும்.",
        "Grouped based on date" to "தேதி அடிப்படையில் தொகுக்கப்பட்டது",

        // Contacts
        "Search contacts" to "தொடர்புகளைத் தேடுக",
        "Search contacts..." to "தொடர்புகளைத் தேடுக...",
        "Create contact" to "தொடர்பை உருவாக்கு",
        "Create new contact" to "புதிய தொடர்பை உருவாக்கு",
        "Add Contact" to "தொடர்பைச் சேர்",
        "Add a new contact" to "புதிய தொடர்பைச் சேர்",
        "Add to existing contact" to "ஏற்கனவே உள்ள தொடர்பில் சேர்",
        "Select contact" to "தொடர்பைத் தேர்வுசெய்க",
        "No contacts found" to "தொடர்புகள் எதுவும் இல்லை",
        "Ungrouped" to "குழுவிலா",
        "Call" to "அழை",
        "Message" to "செய்தி",
        "Edit" to "திருத்து",
        "Share" to "பகிர்",
        "Add favorite" to "விருப்பத்தில் சேர்",
        "Add to favorites" to "விருப்பத்தில் சேர்",
        "Remove from favorites" to "விருப்பத்திலிருந்து நீக்கு",
        "No favorites yet" to "இன்னும் விருப்பங்கள் எதுவும் இல்லை",
        "No favourites yet" to "இன்னும் விருப்பங்கள் எதுவும் இல்லை",
        "No Favorites Yet" to "இன்னும் விருப்பங்கள் எதுவும் இல்லை",
        "Star a contact to add them here" to "அவர்களை இங்கே சேர்க்க தொடர்பை நட்சத்திரமிடுங்கள்",
        "Add a new number to existing contact" to "ஏற்கனவே உள்ள தொடர்பில் புதிய எண்ணைச் சேர்",
        "Mobile" to "மொபைல்",
        "Home" to "வீடு",
        "Work" to "பணி",
        "Other" to "மற்றவை",

        // In-Call & Call Activity
        "Incoming Call" to "உள்வரும் அழைப்பு",
        "Calling" to "அழைக்கிறது",
        "Calling..." to "அழைக்கிறது...",
        "Call Ended" to "அழைப்பு முடிந்தது",
        "On Hold" to "ஹோல்டில் உள்ளது",
        "Choose account" to "கணக்கைத் தேர்வுசெய்க",
        "Declined" to "நிராகரிக்கப்பட்டது",
        "Hanging up..." to "அழைப்பு முடிகிறது...",
        "Connecting..." to "இணைகிறது...",
        "Swipe to answer" to "பதிலளிக்க ஸ்வைப் செய்க",
        "Swipe to decline" to "நிராகரிக்க ஸ்வைப் செய்க",
        "Answer" to "பதில்",
        "Decline" to "நிராகரி",
        "Mute" to "ஒலி நிறுத்து",
        "Unmute" to "ஒலி இயக்கு",
        "Speaker" to "ஸ்பீக்கர்",
        "Keypad" to "விசைப்பலகை",
        "Hold" to "ஹோல்டு",
        "Unhold" to "தொடர்க",
        "Merge" to "இணை",
        "Merge Calls" to "அழைப்புகளை இணை",
        "Add Person" to "நபரைச் சேர்",
        "Add call" to "அழைப்பைச் சேர்",
        "Note" to "குறிப்பு",
        "Record" to "பதிவு செய்",
        "Stop" to "நிறுத்து",
        "Recording" to "பதிவாகிறது",
        "Bluetooth" to "புளூடூத்",
        "Hang Up" to "இணைப்பைத் துண்டி",
        "End call" to "அழைப்பை முடி",
        "Auto Redial?" to "தானியங்கு மறுஅழைப்பு?",
        "Redial" to "மறுஅழைப்பு",
        "Redial attempts" to "மறுஅழைப்பு முயற்சிகள்",

        // Common Actions
        "OK" to "சரி",
        "Done" to "முடிந்தது",
        "Save" to "சேமி",
        "Close" to "மூடு",
        "Apply" to "பயன்படுத்து",
        "Reset" to "மீட்டமை",
        "Open" to "திற",
        "Yes" to "ஆம்",
        "No" to "இல்லை",
        "Voicemail" to "குரலஞ்சல்",
        "Clear" to "அழி"
    )
}