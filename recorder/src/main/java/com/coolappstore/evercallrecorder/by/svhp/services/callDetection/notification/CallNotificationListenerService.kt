/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.services.callDetection.notification

import android.app.Notification
import android.app.PendingIntent
import android.app.Person
import android.content.Context
import android.net.Uri
import android.os.BadParcelableException
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.net.toUri
import androidx.core.os.BundleCompat
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.data.call.CallDirection
import com.coolappstore.evercallrecorder.by.svhp.data.call.RawCallData
import com.coolappstore.evercallrecorder.by.svhp.services.RecordingDecisionEngine
import com.coolappstore.evercallrecorder.by.svhp.system.audio.AudioModeResolver
import com.coolappstore.evercallrecorder.by.svhp.system.permissions.PermissionChecks
import com.coolappstore.evercallrecorder.by.svhp.system.telephony.TelephonyStateResolver
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import com.coolappstore.evercallrecorder.by.svhp.utils.PhoneNumberManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

/**
 * Call detection service based on [Notification.CallStyle] notifications (API 31+).
 * Tracks a single active call session and interacts with the [RecordingDecisionEngine].
 */
class CallNotificationListenerService : NotificationListenerService() {

    companion object {
        /** Regex pattern to match phone-like strings, may not be a phone number. */
        private val PHONE_LIKE_REGEX = Regex("""[+]?[0-9][0-9\s\-().]+[0-9]""")

        /** System/infrastructure packages that should never be treated as 3rd-party call apps. */
        private val IGNORED_SYSTEM_PACKAGES = setOf(
            "android",
            "com.android.systemui",
            "com.android.vending",
            "com.google.android.gms",
            "moe.shizuku.privileged.api"
        )

        /** Set of tokens that may indicate (via contains) a call-related notification channel ID. */
        private val CALL_CHANNEL_TOKENS = setOf(
            "call", "voip", "telephony", "rtc", "huddle", "av_call", "conference"
        )
        /** Used to filter out channels that are not relevant to call detection. */
        private val EXCLUDED_CALL_CHANNEL_TOKENS = setOf("missed", "callback", "voicemail", "record", "history", "log", "blocked", "spam", "msg",
            "message", "chat", "storage", "memo", "note", "tts", "assistant", "sync", "reminder")

        private val GENERIC_CALL_TITLES = setOf(
            "ongoing call", "voice call", "video call", "incoming call", "outgoing call",
            "calling", "calling...", "calling…", "ringing", "ringing...", "ringing…",
            "in call", "active call", "whatsapp call", "telegram call", "signal call",
            "discord call", "messenger call", "instagram call", "google meet", "meet",
            "tap to return to call", "return to call", "ongoing voice call", "ongoing video call",
            "connecting", "connecting...", "connecting…", "audio call", "video chat"
        )

        private val CALL_ACTION_KEYWORDS = setOf(
            "hang up", "hangup", "end call", "leave call", "decline", "answer"
        )

        private val TIMER_ONLY_REGEX = Regex("""^\d{1,2}:\d{2}(:\d{2})?$""")
        private val JID_PHONE_REGEX = Regex("""^([+]?[0-9]{7,15})@.*$""")

        data class ActiveCallSnapshot(
            val packageName: String,
            val callerName: String?,
            val phoneNumber: String?,
            val direction: CallDirection,
            val timestampMs: Long = System.currentTimeMillis()
        )

        @Volatile
        private var activeInstance: CallNotificationListenerService? = null

        @Volatile
        private var latestThirdPartySnapshot: ActiveCallSnapshot? = null

        fun getActiveCallMetadataFallback(context: Context): ActiveCallSnapshot? {
            val now = System.currentTimeMillis()
            val cached = latestThirdPartySnapshot
            if (cached != null && (now - cached.timestampMs) <= 20_000L &&
                !com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore.isSystemDialerPackage(context, cached.packageName)
            ) {
                return cached
            }
            val service = activeInstance ?: return null
            val notifications = runCatching { service.activeNotifications }.getOrNull() ?: return null
            for (sbn in notifications) {
                if (sbn.packageName == context.packageName) continue
                if (com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore.isSystemDialerPackage(context, sbn.packageName)) continue
                val n = sbn.notification ?: continue
                val ex = n.extras ?: continue
                if (!service.isValidCallNotification(n, ex)) continue
                val person = service.extractPerson(ex)
                val name = service.extractCallerName(ex, person, sbn.packageName)
                val phone = service.extractPhoneNumber(n, person)
                val dir = service.resolveDirection(n, ex)
                return ActiveCallSnapshot(
                    packageName = sbn.packageName,
                    callerName = name,
                    phoneNumber = phone,
                    direction = dir,
                    timestampMs = now
                ).also { latestThirdPartySnapshot = it }
            }
            return null
        }

        /** Set of notification categories that are not relevant to call detection. */
        @Suppress("InlinedApi")
        private val EXCLUDED_CATEGORIES = setOf(
            Notification.CATEGORY_ALARM,
            Notification.CATEGORY_ERROR,
            Notification.CATEGORY_EVENT,
            Notification.CATEGORY_PROGRESS,
            Notification.CATEGORY_PROMO,
            Notification.CATEGORY_RECOMMENDATION,
            Notification.CATEGORY_REMINDER,
            Notification.CATEGORY_TRANSPORT,
            Notification.CATEGORY_EMAIL,
            Notification.CATEGORY_NAVIGATION,
            Notification.CATEGORY_LOCATION_SHARING,
            Notification.CATEGORY_MISSED_CALL,
            Notification.CATEGORY_STOPWATCH,
            Notification.CATEGORY_WORKOUT,
            Notification.CATEGORY_VOICEMAIL,
        )
    }

    private lateinit var appPreferences: AppPreferences
    private lateinit var audioModeResolver: AudioModeResolver
    private lateinit var telephonyStateResolver: TelephonyStateResolver
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** Reference to the currently tracked call notification key. */
    private var activeTrackedNotificationKey: String? = null
    /** Reference to the currently tracked call notification package name. Used in the debounce logic. */
    private var activeTrackedPackageName: String? = null

    /** Cached call metadata from the notification */
    private var cachedCallMetadata: CachedCallMetadata? = null
    private data class CachedCallMetadata(
        var phoneNumber: String? = null,
        var callerName: String? = null,
    )

    /** Hold a reference to the current pending stop job when a notification is removed */
    private var pendingStopJob: Job? = null
    private var pendingOngoingRecheckJob: Job? = null

    /** Flag to ensure the [RecordingDecisionEngine] pipeline is only executed once per call session.*/
    private var isPipelineExecuted = false


    override fun onCreate() {
        super.onCreate()
        activeInstance = this
        appPreferences = AppPreferences(this)
        audioModeResolver = AudioModeResolver(this)
        telephonyStateResolver = TelephonyStateResolver(this)
    }

    override fun onDestroy() {
        if (activeInstance === this) activeInstance = null
        super.onDestroy()
        runCatching { serviceScope.cancel() }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        AppLogger.i("Notification listener connected. Scanning for ongoing call notifications.")
        activeNotifications?.forEach { sbn ->
            if (sbn.packageName == packageName || sbn.packageName in IGNORED_SYSTEM_PACKAGES) return@forEach
            if (activeTrackedNotificationKey == null && isValidCallNotification(sbn.notification, sbn.notification.extras)) {
                handleNotificationPosted(sbn)
                AppLogger.i("Recovery scan tried to handle notification from ${sbn.packageName}, key: ${sbn.key}")
            }
        }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName || sbn.packageName in IGNORED_SYSTEM_PACKAGES) return
        if (isValidCallNotification(sbn.notification, sbn.notification.extras)) {
            // Debounce logic for currently tracked notification or third-party apps that post new notification when call state change
            if (sbn.key == activeTrackedNotificationKey || (pendingStopJob?.isActive == true && sbn.packageName == activeTrackedPackageName)) {
                pendingStopJob?.cancel()
                pendingStopJob = null
                AppLogger.i("Notification update from the same application package during grace period. Switching lock to notification key ${sbn.key}.")
                // Key must be updated since handleNotificationPosted will check for dual-call scenario and ignore if it mismatches.
                activeTrackedNotificationKey = sbn.key
            }
            handleNotificationPosted(sbn)
        } else {
            AppLogger.v("Non-call related notification posted from ${sbn.packageName}, key: ${sbn.key}. Ignoring.")
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        if (sbn.key != activeTrackedNotificationKey) return
        AppLogger.i("Tracked call notification removed. Starting stop grace period.")
        pendingStopJob?.cancel()
        pendingStopJob = serviceScope.launch {
            delay(1.seconds)
            endSession()
        }
    }

    /**
     * Handles a posted notification, processing it as a call.
     * Assumes that the notification has already been validated as a call notification.
     *
     * @param sbn The posted [StatusBarNotification].
     */
    private fun handleNotificationPosted(sbn: StatusBarNotification) {
        val notification = sbn.notification
        val extras = sbn.notification.extras
        val callOwnerPackage = sbn.packageName
        val currentKey = sbn.key

        // If the same app posts a new call notification while the previous one was still ringing (pipeline not yet executed),
        // switch the tracked key to the new notification (e.g., Telegram switching from incoming id=203 to ongoing service id).
        if (activeTrackedNotificationKey != null && activeTrackedNotificationKey != currentKey) {
            if (callOwnerPackage == activeTrackedPackageName && !isPipelineExecuted) {
                AppLogger.i("Same-package call notification transition ($activeTrackedNotificationKey -> $currentKey). Switching tracked key.")
                activeTrackedNotificationKey = currentKey
            } else {
                AppLogger.d("Parallel call detected. Discarding new notification key $currentKey, active session exists for key $activeTrackedNotificationKey")
                return
            }
        }

        // NOTE: For third-party apps that integrate with the Telecom framework WITHOUT self-managing
        // their call (Call.Details.PROPERTY_SELF_MANAGED not set), the SYSTEM/DEFAULT DIALER is the one
        // posting the call notification (e.g. com.google.android.dialer). In that case, sbn.packageName
        // is the dialer package and we have NO reliable way to know which third-party app the call
        // belongs to from the notification alone. Package-based third-party detection only
        // works for self-managed calls (which post their own notification).
        val telecomManager = getSystemService(TELECOM_SERVICE) as? android.telecom.TelecomManager
        val isSystemDialer = callOwnerPackage == telecomManager?.systemDialerPackage ||
                callOwnerPackage == telecomManager?.defaultDialerPackage || // Could be a third-party dialer, but it also means it handle carriers calls.
                callOwnerPackage == "com.android.phone"

        val isThirdPartyAllowed = (appPreferences.isRecordThirdPartyCallsEnabled() && appPreferences.isThirdPartyAppEnabled(callOwnerPackage)) ||
                (appPreferences.isRecordWhatsAppCallsEnabled() && callOwnerPackage in com.coolappstore.evercallrecorder.by.svhp.services.call.AppCallTarget.WHATSAPP.packageNames) ||
                (appPreferences.isRecordTelegramCallsEnabled() && callOwnerPackage in com.coolappstore.evercallrecorder.by.svhp.services.call.AppCallTarget.TELEGRAM.packageNames)

        val rivoPrefs = getSharedPreferences("rivo_prefs", MODE_PRIVATE)
        val showThirdPartyLogs = rivoPrefs.getBoolean("show_third_party_call_logs", false)
        val disabledLogApps = rivoPrefs.getStringSet("disabled_third_party_call_log_apps", emptySet()) ?: emptySet()
        val isThirdPartyLogAllowed = !isSystemDialer && showThirdPartyLogs && callOwnerPackage !in disabledLogApps

        if (!isSystemDialer && !isThirdPartyAllowed && !isThirdPartyLogAllowed) {
            // Ignore and do not lock the key + package since both third-party recording and call logs are disabled.
            AppLogger.i( "Tracked call resolved to package $callOwnerPackage (not system/default dialer). Disregarding the notification update because third-party recording/logs are disabled.")
            return
        }

        // If we reach this point, we have a valid call notification. Lock it.
        if (activeTrackedNotificationKey == null) {
            activeTrackedNotificationKey = sbn.key
            activeTrackedPackageName = sbn.packageName
            AppLogger.i( "Primary call notification detected and locked. Package: $callOwnerPackage, Key: ${sbn.key}")
        }

        // If we already sent the start intent, only check if we missed caller name / phone number earlier.
        if (isPipelineExecuted) {
            val needLateName = cachedCallMetadata?.callerName.isNullOrBlank()
            val needLatePhone = cachedCallMetadata?.phoneNumber.isNullOrBlank()
            if (needLateName || needLatePhone) {
                val latePerson = extractPerson(extras)
                val lateName = if (needLateName) extractCallerName(extras, latePerson, callOwnerPackage) else null
                val latePhone = if (needLatePhone) extractPhoneNumber(notification, latePerson) else null
                if (!lateName.isNullOrBlank() || !latePhone.isNullOrBlank()) {
                    cachedCallMetadata = (cachedCallMetadata ?: CachedCallMetadata()).also {
                        if (it.callerName.isNullOrBlank() && !lateName.isNullOrBlank()) it.callerName = lateName
                        if (it.phoneNumber.isNullOrBlank() && !latePhone.isNullOrBlank()) it.phoneNumber = latePhone
                    }
                    com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore.updateCallerInfoIfMissing(
                        context = this,
                        packageName = callOwnerPackage,
                        callerName = lateName,
                        phoneNumber = latePhone
                    )
                }
            }
            return
        }

        val callDirection = resolveDirection(notification, extras)
        val isOngoing = isCallOngoing(notification, extras)

        val needName = cachedCallMetadata?.callerName.isNullOrBlank()
        val needPhone = cachedCallMetadata?.phoneNumber.isNullOrBlank()
        val extractedPerson = if (needName || needPhone) extractPerson(extras) else null
        val extractedCallerName = if (needName) extractCallerName(extras, extractedPerson, callOwnerPackage) else null
        val extractedPhoneNumber = if (needPhone) extractPhoneNumber(notification, extractedPerson) else null

        // Metadata caching (catch early data from notifications updates before it switches to an ongoing state).
        cachedCallMetadata = (cachedCallMetadata ?: CachedCallMetadata()).also {
            if (it.callerName.isNullOrBlank() && !extractedCallerName.isNullOrBlank()) {
                it.callerName = extractedCallerName
            }
            if (it.phoneNumber.isNullOrBlank() && !extractedPhoneNumber.isNullOrBlank()) {
                it.phoneNumber = extractedPhoneNumber
            }
        }
        if (!isSystemDialer) {
            latestThirdPartySnapshot = ActiveCallSnapshot(
                packageName = callOwnerPackage,
                callerName = cachedCallMetadata?.callerName,
                phoneNumber = cachedCallMetadata?.phoneNumber,
                direction = callDirection
            )
            com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore.saveVoipCallEvent(
                context = this,
                packageName = callOwnerPackage,
                callerName = cachedCallMetadata?.callerName,
                phoneNumber = cachedCallMetadata?.phoneNumber,
                direction = if (callDirection == CallDirection.INCOMING) "in" else "out"
            )
        }

        // If the call is not ongoing yet, schedule a short delayed recheck for VoIP apps (e.g. Telegram)
        // that post their foreground service notification slightly before setting AudioManager MODE_IN_COMMUNICATION.
        if (!isOngoing) {
            val rawCallType = extras.getInt(Notification.EXTRA_CALL_TYPE, Notification.CallStyle.CALL_TYPE_UNKNOWN)
            val isExplicitIncoming = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
                (rawCallType == Notification.CallStyle.CALL_TYPE_INCOMING || rawCallType == Notification.CallStyle.CALL_TYPE_SCREENING)
            val hasOngoingOrFg = (notification.flags and (Notification.FLAG_ONGOING_EVENT or Notification.FLAG_FOREGROUND_SERVICE)) != 0
            if (!isExplicitIncoming && hasOngoingOrFg && pendingOngoingRecheckJob?.isActive != true) {
                val lockedKey = activeTrackedNotificationKey
                val lockedPkg = callOwnerPackage
                pendingOngoingRecheckJob = serviceScope.launch {
                    for (delayMs in longArrayOf(400L, 1000L)) {
                        delay(delayMs)
                        if (isPipelineExecuted || activeTrackedNotificationKey != lockedKey) return@launch
                        val sbnNow = activeNotifications?.firstOrNull { it.key == lockedKey } ?: continue
                        if (isCallOngoing(sbnNow.notification, sbnNow.notification.extras)) {
                            AppLogger.i("Delayed ongoing check succeeded for $lockedPkg ($lockedKey). Triggering recording pipeline.")
                            handleNotificationPosted(sbnNow)
                            return@launch
                        }
                    }
                }
            }
            return
        }
        pendingOngoingRecheckJob?.cancel()
        pendingOngoingRecheckJob = null

        // If only 3rd-party call logs are enabled (and recording is not allowed for this app/master switch),
        // we already saved the VoIP call event above and don't start recording.
        if (!isSystemDialer && !isThirdPartyAllowed) return

        val currentCallSubscription = telephonyStateResolver.getSubscriptionInfoForActiveCall() // Only valid for carrier calls (SIMs)
        val currentSimSlot = TelephonyStateResolver.getSubscriptionSimSlotIndex(currentCallSubscription)

        isPipelineExecuted = true
        serviceScope.launch {
            val rawCallData = RawCallData(
                rawPhoneNumber = PhoneNumberManager.normalisePhoneNumber(cachedCallMetadata?.phoneNumber.orEmpty()),
                direction = callDirection,
                osProvidedCallerName = cachedCallMetadata?.callerName,
                packageName = callOwnerPackage,
                simSlotIndex = currentSimSlot,
                isCallAudioVoIpBased = audioModeResolver.isVoipAudioModeWithRetry()
            )

            val success = RecordingDecisionEngine.getInstance(this@CallNotificationListenerService)
                .executeDecisionPipeline(rawCallData)

            if (!success) {
                AppLogger.e("Failed to start recording foreground service. Resetting execution flag.")
                isPipelineExecuted = false
            }
        }
    }

    private fun endSession() {
        pendingOngoingRecheckJob?.cancel()
        pendingOngoingRecheckJob = null
        if (isPipelineExecuted) {
            RecordingDecisionEngine.getInstance(this).endRecordingSession()
        }
        cachedCallMetadata = null
        activeTrackedNotificationKey = null
        activeTrackedPackageName = null
        isPipelineExecuted = false
        pendingStopJob = null
        AppLogger.i("Call session ended. Cleared cached metadata and reset execution flag.")
    }

    /**
     * Determines whether the given notification is a valid call notification based on its extras and actions.
     * @return True if it should be processed as a call related notification, false otherwise.
     */
    private fun isValidCallNotification(notification: Notification, extras: Bundle): Boolean {
        val notificationTemplate = extras.getString(Notification.EXTRA_TEMPLATE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && notificationTemplate == Notification.CallStyle::class.java.name) {
            AppLogger.v("Notification is a valid CallStyle notification.")
            return true
        }

        // Exclude notifications that are not related to call based on their category.
        if (notification.category in EXCLUDED_CATEGORIES) {
            AppLogger.v("Notification category ${notification.category} is excluded from call detection.")
            return false
        }

        val isMessagingStyle = notificationTemplate == Notification.MessagingStyle::class.java.name
        val isMediaStyle = notificationTemplate == Notification.MediaStyle::class.java.name
        val isInboxStyle = notificationTemplate == Notification.InboxStyle::class.java.name
        val isBigPictureStyle = notificationTemplate == Notification.BigPictureStyle::class.java.name
        val isProgressStyle = Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA && notificationTemplate == Notification.ProgressStyle::class.java.name
        val isMetricStyle = Build.VERSION.SDK_INT >= 37 && notificationTemplate == "android.app.Notification\$MetricStyle"
        // Not call related.
        if (isMessagingStyle || isMediaStyle || isInboxStyle || isBigPictureStyle || isProgressStyle || isMetricStyle) {
            AppLogger.v("Notification style $notificationTemplate is excluded from call detection.")
            return false
        }

        // From here, it's an unknown style notification, maybe inside CATEGORY_CALL.
        val isAutoCancel = (notification.flags and Notification.FLAG_AUTO_CANCEL) != 0
        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        // Cannot be a call
        if (isAutoCancel || isGroupSummary) {
            AppLogger.v("Notification is auto-cancel or group summary. Excluded from call detection.")
            return false
        }

        // For notification reported as CATEGORY_CALL, treat ongoing/foreground/chronometer/call-intent events as calls
        val isCallCategory = notification.category == Notification.CATEGORY_CALL
        val hasOngoing = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0
        val hasForegroundService = (notification.flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
        val hasCallIntentExtras =
            BundleCompat.getParcelable(extras, Notification.EXTRA_HANG_UP_INTENT, PendingIntent::class.java) != null ||
            BundleCompat.getParcelable(extras, Notification.EXTRA_ANSWER_INTENT, PendingIntent::class.java) != null ||
            BundleCompat.getParcelable(extras, Notification.EXTRA_DECLINE_INTENT, PendingIntent::class.java) != null ||
            BundleCompat.getParcelable(extras, Notification.EXTRA_CALL_PERSON, Person::class.java) != null
        val hasChronometerUp = extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false) &&
            !extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN, false)

        if (isCallCategory && (hasOngoing || hasForegroundService || hasCallIntentExtras || hasChronometerUp)) {
            AppLogger.v("Notification is a call category and has call indicators. Considered as a call.")
            return true
        }

        if (hasOngoing && hasCallIntentExtras) {
            AppLogger.v("Notification has ongoing flag and call intent/person extras. Considered as a call.")
            return true
        }

        // Last resort fallback for third-party apps that do not use Styles and do not use the right notification category.
        // Require BOTH foreground service AND ongoing event so passive status notifications are never mis-detected.
        if (!hasOngoing || !hasForegroundService) {
            AppLogger.v("Notification is not both ongoing and from a foreground service. Excluded from call detection.")
            return false
        }
        val channelId = notification.channelId
        val channelIdCheck = channelId != null &&
            EXCLUDED_CALL_CHANNEL_TOKENS.none { channelId.contains(it, ignoreCase = true) } &&
            CALL_CHANNEL_TOKENS.any { channelId.contains(it, ignoreCase = true) }
        if (channelIdCheck) {
            AppLogger.v("Notification channel ID $channelId is considered call related.")
            return true
        }

        val hasCallAction = notification.actions.orEmpty().any { action ->
            CALL_ACTION_KEYWORDS.any { kw -> action.title?.toString()?.contains(kw, ignoreCase = true) == true }
        }
        if (hasCallAction && (hasChronometerUp || audioModeResolver.isCurrentlyInsideCall())) {
            AppLogger.v("Notification has call actions and chronometer/active call audio mode. Considered as a call.")
            return true
        }

        return false
    }

    /**
     * Determines whether the current notification state represents an ongoing call (OFFHOOK).
     * This should only be called once we know and locked a notification as a call notification.
     * @return True if ongoing, false otherwise.
     */
    private fun isCallOngoing(notification: Notification, extras: Bundle): Boolean {
        val rawCallType = extras.getInt(Notification.EXTRA_CALL_TYPE, Notification.CallStyle.CALL_TYPE_UNKNOWN)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 14+ (API 14)
            when (rawCallType) {
                Notification.CallStyle.CALL_TYPE_INCOMING,
                Notification.CallStyle.CALL_TYPE_SCREENING -> return false.also {
                    AppLogger.v("Detected Extra CallStyle type as INCOMING or SCREENING. Inferring call is NOT ongoing.")
                }
                Notification.CallStyle.CALL_TYPE_ONGOING -> return true.also {
                    AppLogger.v("Detected Extra CallStyle type as ONGOING. Inferring call is ongoing.")
                }
            }
        }

        // If no answer/decline option when using CallStyle only (CallStyle only to reduce incoming call false ongoing detections of third-party apps),
        // or if hangup is here in general (including third-party), we can assume it's ongoing.
        val hasAnswerOrDecline = BundleCompat.getParcelable(extras, Notification.EXTRA_ANSWER_INTENT, PendingIntent::class.java) != null ||
                BundleCompat.getParcelable(extras, Notification.EXTRA_DECLINE_INTENT, PendingIntent::class.java) != null
        val hasHangup = BundleCompat.getParcelable(extras, Notification.EXTRA_HANG_UP_INTENT, PendingIntent::class.java) != null
        val hasOngoingFlag = (notification.flags and Notification.FLAG_ONGOING_EVENT) != 0 // legacy / pre-Android 14 detection, but prone to false positive when used alone
        val isCallStyle = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && extras.getString(Notification.EXTRA_TEMPLATE) == Notification.CallStyle::class.java.name

        if (( (!hasAnswerOrDecline && isCallStyle) || hasHangup) && hasOngoingFlag) {
            AppLogger.v("Detected ongoing call based on answer/decline intent or hangup intent, and ongoing flag.")
            return true
        }

        // When ongoing flag is here, if a chronometer counting up only is present, consider the call as ongoing.
        if (extras.getBoolean(Notification.EXTRA_SHOW_CHRONOMETER, false) && !extras.getBoolean(Notification.EXTRA_CHRONOMETER_COUNT_DOWN, false) && hasOngoingFlag) {
            AppLogger.v("Detected ongoing call based on chronometer counting up and ongoing flag.")
            return true
        }

        // Fallback for third-party, look for actions that indicate an ongoing event
        for (action in notification.actions.orEmpty()) {
            @Suppress("SwitchIntDef")
            when (action.semanticAction) {
                Notification.Action.SEMANTIC_ACTION_MUTE,
                Notification.Action.SEMANTIC_ACTION_UNMUTE,
                13, // SEMANTIC_ACTION_PAUSE (API 37)
                14 -> return true.also { // SEMANTIC_ACTION_STOP (API 37)
                    AppLogger.v("Detected ongoing call based on semantic action ${action.semanticAction}.")
                }
            }
        }

        // Ongoing VoIP notifications (e.g. Telegram) often have an "End call" / "Hang up" action without CallStyle hangUpIntent
        if (hasOngoingFlag && !hasAnswerOrDecline) {
            val hasHangupTitle = notification.actions.orEmpty().any { action ->
                val title = action.title?.toString()?.lowercase() ?: ""
                title.contains("hang up") || title.contains("hangup") || title.contains("end call") || title.contains("leave call")
            }
            if (hasHangupTitle) {
                AppLogger.v("Detected ongoing call based on hangup/end-call action title and ongoing flag.")
                return true
            }
        }

        // Last resort fallback, check phone audio mode. We assume at 100% here that the notification we have is locked and is the actual call.
        return audioModeResolver.isCurrentlyInsideCall().also {
            AppLogger.v("Detected ongoing call based on phone global audio mode (inside call).")
        }
    }

    /**
     * Resolves the call direction (incoming or outgoing) based on notification extras, actions, and phone state.
     * @param notification The notification to analyze.
     * @param extras The extras bundle from the notification.
     * @return The resolved [CallDirection].
     */
    private fun resolveDirection(notification: Notification, extras: Bundle,): CallDirection {
        val hasAnswerOrDecline = BundleCompat.getParcelable(extras, Notification.EXTRA_ANSWER_INTENT, PendingIntent::class.java) != null ||
                BundleCompat.getParcelable(extras, Notification.EXTRA_DECLINE_INTENT, PendingIntent::class.java) != null
        val hasHangup = BundleCompat.getParcelable(extras, Notification.EXTRA_HANG_UP_INTENT, PendingIntent::class.java) != null

        // Android 14+ CallStyle: use the call type determine direction. Good for incoming only. Other generic notification may also use this.
        when (extras.getInt(Notification.EXTRA_CALL_TYPE, Notification.CallStyle.CALL_TYPE_UNKNOWN)) {
            Notification.CallStyle.CALL_TYPE_INCOMING,
            Notification.CallStyle.CALL_TYPE_SCREENING -> {
                AppLogger.v("Detected Extra CallStyle type as INCOMING or SCREENING. Inferring call direction as INCOMING.")
                return CallDirection.INCOMING
            }
            // We could assume that CALL_TYPE_ONGOING is outgoing if it's the first time we see the notification, but I'm not sure its ALWAYS guaranteed.
        }

        // 100% reliable for CallStyle. May also work with third-party if they use the intent strings provided by Android.
        if (hasHangup && !hasAnswerOrDecline) {
            AppLogger.v("Detected hangup action without answer/decline actions. Inferring call direction as OUTGOING.")
            return CallDirection.OUTGOING
        } else if (hasAnswerOrDecline && !hasHangup) {
            AppLogger.v("Detected answer/decline actions without hangup action. Inferring call direction as INCOMING.")
            return CallDirection.INCOMING
        }

        // Fallback detection for non-CallStyle, more generic attempt

        // Try to look for semantic in the actions registered in the notifications.
        for (action in notification.actions.orEmpty()) {
            @Suppress("SwitchIntDef")
            when (action.semanticAction) {
                Notification.Action.SEMANTIC_ACTION_CALL,
                Notification.Action.SEMANTIC_ACTION_DELETE,
                12 -> { // SEMANTIC_ACTION_PLAY (API 37)
                    AppLogger.v("Detected semantic action ${action.semanticAction}, inferring call direction as INCOMING.")
                    return CallDirection.INCOMING
                }
                Notification.Action.SEMANTIC_ACTION_MUTE,
                13, // SEMANTIC_ACTION_PAUSE (API 37)
                Notification.Action.SEMANTIC_ACTION_UNMUTE,
                14 -> { // SEMANTIC_ACTION_STOP (API 37)
                    AppLogger.v("Detected semantic action ${action.semanticAction}, inferring call direction as OUTGOING.")
                    return CallDirection.OUTGOING
                }
            }
        }

        // If the audio mode is currently in ringtone mode, we can assume it's an incoming call.
        val isRingingAudioMode = audioModeResolver.isRingtoneMode()
        if (isRingingAudioMode) {
            return CallDirection.INCOMING
        }

        // More prone to false positive, we try to dynamically find any boolean key that may indicate a direction.
        for (key in extras.keySet()) {
            val hasIncoming = key.contains("incoming", ignoreCase = true)
            val hasOutgoing = key.contains("outgoing", ignoreCase = true)
            if (!hasIncoming && !hasOutgoing) continue

            val isTrue: Boolean
            try {
                // Look ugly, but we can't default the value to null
                val asFalse = extras.getBoolean(key, false)
                val asTrue = extras.getBoolean(key, true)
                if (asFalse != asTrue) continue // Not a boolean, skip
                isTrue = asFalse
            } catch (e: BadParcelableException) {
                AppLogger.d("Skipping unparcelable extra for key: $key", e)
                continue
            }

            if (hasIncoming) {
                return if (isTrue) {
                    AppLogger.v("Resolved incoming call direction from explicit bundle key: $key")
                    CallDirection.INCOMING
                } else {
                    AppLogger.v("Resolved outgoing call direction from explicit bundle key: $key")
                    CallDirection.OUTGOING
                }
            }

            if (hasOutgoing) {
                return if (isTrue) {
                    AppLogger.v("Resolved outgoing call direction from explicit bundle key: $key")
                    CallDirection.OUTGOING
                } else {
                    AppLogger.v("Resolved incoming call direction from explicit bundle key: $key")
                    CallDirection.INCOMING
                }
            }
        }

        // Could not find / guess, assume outgoing.
        AppLogger.d("Could not resolve call direction from notification extras. Defaulting to OUTGOING.")
        return CallDirection.OUTGOING
    }

    /**
     * Attempts to extract a [Person] object from the notification extras, using various known keys and fallbacks.
     * @param extras The extras bundle from the notification.
     * @return The extracted [Person] if found, or null if not found.
     */
    fun extractPerson(extras: Bundle): Person? {
        try {
            // CallStyle variant.
            @Suppress("InlinedApi")
            BundleCompat.getParcelable(extras, Notification.EXTRA_CALL_PERSON, Person::class.java)?.let { return it.also { AppLogger.v("Resolved Person from EXTRA_CALL_PERSON") } }

            // CallStyle + sometimes used by some third-party apps
            BundleCompat.getParcelableArrayList(extras, Notification.EXTRA_PEOPLE_LIST, Person::class.java)?.firstOrNull()?.let { return it.also { AppLogger.v("Resolved Person from EXTRA_PEOPLE_LIST") } }

            // Some third-party apps may try to use the intent for messaging style instead
            BundleCompat.getParcelable(extras, Notification.EXTRA_MESSAGING_PERSON, Person::class.java)?.let { return it.also { AppLogger.v("Resolved Person from EXTRA_MESSAGING_PERSON") } }

            // Legacy deprecated EXTRA_PEOPLE that contains a list of raw URIs, may be used by some third-party
            @Suppress("DEPRECATION")
            val legacyPeople = extras.getStringArray(Notification.EXTRA_PEOPLE) ?: extras.getStringArrayList(Notification.EXTRA_PEOPLE)?.toTypedArray()

            legacyPeople?.firstOrNull { it.isNotBlank() }?.let { rawUri ->
                return Person.Builder()
                    .setUri(rawUri)
                    .build().also {
                        AppLogger.v("Resolved Person from legacy EXTRA_PEOPLE URI: $rawUri")
                    }
            }
        } catch (e: Exception) {
            AppLogger.w("Failed to parse Person from notification extras", e)
        }

        return null
    }


    /**
     * Attempts to extract phone number from an associated [Person] object or from the notification text fields.
     *
     * @return The extracted phone number if found, or null if not found.
     */
    private fun extractPhoneNumber(notification: Notification, person: Person?): String? {
        var phoneNumber: String? = null
        val personUriString = person?.uri

        if (personUriString != null) {
            val uri = runCatching { personUriString.toUri() }.getOrNull()
            if (uri != null) {
                // https://developer.android.com/reference/androidx/core/app/Person#getUri()
                when {
                    uri.scheme.equals("tel", ignoreCase = true) -> {
                        AppLogger.v("Resolved phone number from tel URI: ${uri.schemeSpecificPart}")
                        phoneNumber = uri.schemeSpecificPart
                    }
                    uri.scheme.equals("content", ignoreCase = true) -> {
                        AppLogger.v("Attempting to resolve phone number from contact content URI: $uri")
                        phoneNumber = resolveContactPhoneNumber(uri)
                    }
                    else -> {
                        AppLogger.v("Unknown URI scheme, ignoring: $personUriString")
                        AppLogger.w("Unknown URI scheme in Person URI. Cannot extract phone number. Debug build will log the full URI.")
                    }
                }
            }
        }

        val displayName = person?.name?.toString()
        if (phoneNumber == null && displayName != null) {
            if (PHONE_LIKE_REGEX.matches(displayName)) {
                AppLogger.v("Resolved phone number from Person display name: $displayName")
                phoneNumber = displayName
            }
        }
        if (phoneNumber == null) {
            val personKey = person?.key?.trim()
            if (!personKey.isNullOrBlank()) {
                val jidMatch = JID_PHONE_REGEX.matchEntire(personKey)
                if (jidMatch != null) {
                    phoneNumber = jidMatch.groupValues[1]
                } else if (PHONE_LIKE_REGEX.matches(personKey)) {
                    phoneNumber = personKey
                }
            }
        }
        if (phoneNumber == null) {
            // Fallback to trying to find a phone number in the notification text inputs
            val candidates = listOfNotNull(
                notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
                notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
                notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString(),
                notification.extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString(),
                notification.extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)?.toString(),
                notification.extras.getCharSequence(Notification.EXTRA_INFO_TEXT)?.toString(),
            )

            phoneNumber = candidates.firstNotNullOfOrNull { text -> PHONE_LIKE_REGEX.find(text)?.value }
            if (phoneNumber != null) {
                AppLogger.v("Resolved phone number from notification text: $phoneNumber")
            }
        }

        return phoneNumber
    }

    private fun extractCallerName(extras: Bundle, person: Person?, packageName: String): String? {
        val personName = person?.name?.toString()?.trim()?.takeIf { it.isNotBlank() }
        if (personName != null && !PHONE_LIKE_REGEX.matches(personName)) {
            return personName
        }
        val appName = com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore
            .resolveAppName(this, packageName)
        val rawCandidates = listOfNotNull(
            extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)?.toString(),
            extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
            extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString(),
            extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString(),
            extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)?.toString()
        )
        for (raw in rawCandidates) {
            val cleaned = cleanCallerCandidate(raw, appName) ?: continue
            return cleaned
        }
        return null
    }

    private fun cleanCallerCandidate(raw: String, appName: String): String? {
        var text = raw.trim()
        if (text.isBlank()) return null
        val lower = text.lowercase()
        if (lower in GENERIC_CALL_TITLES || TIMER_ONLY_REGEX.matches(text)) return null
        if (text.equals(appName, ignoreCase = true)) return null
        if (lower.contains("tap to return") || lower.contains("return to call")) return null

        val prefixes = listOf("calling ", "in call with ", "voice call with ", "video call with ", "call with ")
        for (prefix in prefixes) {
            if (lower.startsWith(prefix)) {
                text = text.substring(prefix.length).trim()
                break
            }
        }
        if (text.isBlank() || PHONE_LIKE_REGEX.matches(text) || text.lowercase() in GENERIC_CALL_TITLES) {
            return null
        }
        return text
    }

    /**
     * Resolves contact phone number from a contact content URI using [ContentResolver].
     * @param contactUri The URI of the contact to resolve.
     * @return The resolved phone number if found, or null if not found.
     */
    private fun resolveContactPhoneNumber(contactUri: Uri): String? {
        if (!PermissionChecks.hasContactsPermission(this)) return null
        try {
            val queryUri = contactUri.buildUpon()
                .appendPath(ContactsContract.Contacts.Data.CONTENT_DIRECTORY)
                .build()

            val cursor = contentResolver.query(
                queryUri,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.Data.MIMETYPE} = ?",
                arrayOf(ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE),
                null
            )

            if (cursor == null) {
                AppLogger.w("ContentResolver returned a null cursor for contact URI.")
                return null
            }

            cursor.use {
                if (it.moveToFirst()) {
                    return it.getString(0).also { AppLogger.v("Successfully resolved phone number from contact content URI.") }
                } else {
                    AppLogger.w("No phone number records found for the given contact URI.")
                    return null
                }
            }
        } catch (e: Exception) {
            AppLogger.e("Exception encountered while resolving contact phone number.", e)
            return null
        }
    }
}