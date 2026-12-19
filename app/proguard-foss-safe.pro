# Safe partial R8 rules for GitHub & F-Droid releases:
# Keeps all app, recorder, and networkswitch classes un-shrunk and un-obfuscated
# while allowing R8 + shrinkResources to strip unused code and resources from
# third-party libraries (e.g. material-icons-extended, Compose, Media3, Coil, etc.).

-dontobfuscate

# Keep all app, recorder, and networkswitch code untouched
-keep class com.coolappstore.everdialer.** { *; }
-keep class com.coolappstore.evercallrecorder.** { *; }
-keep class com.supernova.networkswitch.** { *; }

# Keep Shizuku & Root (libsu) integrations untouched
-keep class rikka.shizuku.** { *; }
-keep class com.topjohnwu.superuser.** { *; }

# Keep Parcelables and Android system service entry points
-keep class * implements android.os.Parcelable { *; }
-keep public class * extends android.service.notification.NotificationListenerService { *; }
-keep public class * extends android.service.quicksettings.TileService { *; }

# Keep AboutLibraries & libphonenumber classes referenced dynamically
-keep class com.mikepenz.aboutlibraries.** { *; }
-keep class com.google.i18n.phonenumbers.** { *; }

# Suppress harmless R8 warnings from optional/hidden/compileOnly APIs
-dontwarn android.content.IContentProvider
-dontwarn android.os.ServiceManager
-dontwarn com.android.internal.**
-dontwarn android.telephony.**
-dontwarn rikka.shizuku.**
-dontwarn com.topjohnwu.superuser.**
-dontwarn com.mikepenz.aboutlibraries.**
-dontwarn androidx.media3.**
-dontwarn org.bouncycastle.**

# Jakarta Mail & Tink (Visual Voicemail)
-keep class javax.mail.** { *; }
-keep class com.sun.mail.** { *; }
-keep class javax.activation.** { *; }
-dontwarn javax.mail.**
-dontwarn com.sun.mail.**
-dontwarn javax.activation.**
-dontwarn com.google.errorprone.annotations.**
