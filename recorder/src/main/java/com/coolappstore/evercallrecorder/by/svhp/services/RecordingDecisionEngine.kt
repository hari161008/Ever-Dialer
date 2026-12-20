/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.services

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import android.telephony.PhoneNumberUtils
import com.coolappstore.evercallrecorder.by.svhp.data.AppPreferences
import com.coolappstore.evercallrecorder.by.svhp.data.call.CallDirection
import com.coolappstore.evercallrecorder.by.svhp.data.call.EnrichedCallData
import com.coolappstore.evercallrecorder.by.svhp.data.call.RawCallData
import com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService
import com.coolappstore.evercallrecorder.by.svhp.system.permissions.PermissionChecks
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import com.coolappstore.evercallrecorder.by.svhp.utils.PhoneNumberManager

/**
 * RecordingDecisionEngine is responsible for making autonomous decisions about call recording.
 *
 * Every call detections methods must use this class to initiate the [RecordingForegroundService].
 *
 * It transforms raw call data into enriched metadata, evaluates user preferences and ignore lists,
 * and fires appropriate intents to the [RecordingForegroundService] to start recording or enter standby mode.
 *
 * @see RecordingForegroundService
 * @see EnrichedCallData
 */
class RecordingDecisionEngine private constructor(context: Context) {

    companion object {

        // Singleton instance management
        @Volatile
        private var INSTANCE: RecordingDecisionEngine? = null

        /**
         * Provides a thread-safe singleton instance of [RecordingDecisionEngine].
         * The first call initializes the instance with the provided context,
         * and subsequent calls return the same instance.
         */
        fun getInstance(context: Context): RecordingDecisionEngine {
            return INSTANCE ?: synchronized(this) {
                // We use applicationContext to avoid accidentally leaking an Activity or Service context, causing memory leaks.
                val safeContext = context.applicationContext
                INSTANCE ?: RecordingDecisionEngine(safeContext).also { INSTANCE = it }
            }
        }
    }

    private val appContext = context.applicationContext
    private val appPreferences = AppPreferences(appContext)

    init {
        AppLogger.d( "RecordingDecisionEngine initialised")
    }

    /**
     * Executes the recording decision pipeline for incoming raw call data.
     *
     * This method orchestrates the full flow:
     * 1. Transforms RawCallData into EnrichedCallData (sanitize number, format E164, check cross-country)
     * 2. Evaluates shouldAutoRecord() and ignore lists using the enriched data
     * 3. Fires the appropriate Intent to [com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService]:
     *    - [com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService.Companion.ACTION_START_RECORDING] if auto-record is enabled
     *    - [com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService.Companion.ACTION_STANDBY] otherwise
     *
     * @param rawData The [RawCallData] received from the OS or third-party source
     * @return true is an Intent to start/standby the [com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService] was fired successfully, false if there was an error
     */
    suspend fun executeDecisionPipeline(rawData: RawCallData): Boolean {
        if (!appPreferences.isCallRecordingEnabled()) {
            AppLogger.i("Master call recording switch is OFF; skipping decision pipeline.")
            return false
        }
        AppLogger.i( "Starting recording decision pipeline for ${rawData.direction} call")

        // If caller/app metadata is missing (e.g. triggered via PhoneState, InCallService, or manual start),
        // check NotificationListenerService for an active 3rd-party call notification.
        val effectiveRawData = enrichFromActiveCallNotificationIfNeeded(rawData)

        // Step 1: Transform to EnrichedCallData
        val enrichedData = EnrichedCallData.enrichMetadata(appContext, effectiveRawData)
        AppLogger.d( "Enriched call data: BestNumber=${enrichedData.getBestNumber()}, crossCountry=${enrichedData.isCrossCountry}")

        // Step 2: Evaluate recording decision
        val shouldAutoRecord = shouldAutoRecord(enrichedData)
        AppLogger.i( "Recording decision for ${enrichedData.direction} call is: shouldAutoRecord=$shouldAutoRecord")

        // Step 3: Fire appropriate Intent
        return fireRecordingServiceIntent(enrichedData, shouldAutoRecord)
    }

    private fun enrichFromActiveCallNotificationIfNeeded(rawData: RawCallData): RawCallData {
        val hasNumber = rawData.rawPhoneNumber.isNotBlank()
        val hasCaller = !rawData.osProvidedCallerName.isNullOrBlank()
        val isThirdPartyPkg = !rawData.packageName.isNullOrBlank() &&
            !com.coolappstore.evercallrecorder.by.svhp.services.call.RecordingMetadataStore
                .isSystemDialerPackage(appContext, rawData.packageName)
        if (hasNumber && hasCaller && isThirdPartyPkg) return rawData

        val snapshot = com.coolappstore.evercallrecorder.by.svhp.services.callDetection.notification.CallNotificationListenerService
            .getActiveCallMetadataFallback(appContext) ?: return rawData

        val shouldOverridePkg = !isThirdPartyPkg && (rawData.isCallAudioVoIpBased || !hasNumber)
        return rawData.copy(
            rawPhoneNumber = if (!hasNumber && !snapshot.phoneNumber.isNullOrBlank()) {
                PhoneNumberManager.normalisePhoneNumber(snapshot.phoneNumber)
            } else rawData.rawPhoneNumber,
            osProvidedCallerName = if (!hasCaller && !snapshot.callerName.isNullOrBlank()) {
                snapshot.callerName
            } else rawData.osProvidedCallerName,
            packageName = if (shouldOverridePkg) snapshot.packageName else rawData.packageName,
            isCallAudioVoIpBased = rawData.isCallAudioVoIpBased || shouldOverridePkg
        )
    }

    /**
     * Ends the current recording session, firing the STOP intent to [com.coolappstore.evercallrecorder.by.svhp.services.recording.RecordingForegroundService].
     */
    fun endRecordingSession() {
        AppLogger.d( "Ending recording session. Sending STOP INTENT to RecordingForegroundService.")

        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            action = RecordingForegroundService.ACTION_STOP_RECORDING
        }
        appContext.startService(intent)
    }

    /**
     * Determines whether the current call should be automatically recorded based on user preferences and ignore rules.
     *
     * Evaluates:
     * - Auto-record enablement for the call direction
     * - Anonymous call ignoring (incoming only)
     * - Cross-country call ignoring
     * - Contact-based filtering (ignore selected or all contacts)
     *
     * @param metadata The enriched call data to evaluate
     * @return true if the call should be recorded, false if it should enter standby
     */
    fun shouldAutoRecord(metadata: EnrichedCallData): Boolean {
        val isAnonymous = metadata.normalisedPhoneNumber.isBlank()

        return when (metadata.direction) {
            CallDirection.INCOMING -> evaluateIncomingCall(metadata, metadata.normalisedPhoneNumber, isAnonymous)
            CallDirection.OUTGOING -> evaluateOutgoingCall(metadata, metadata.normalisedPhoneNumber)
        }
    }

    /**
     * Evaluates recording decision for incoming calls.
     *
     * Checks:
     * - Auto-record enabled for incoming calls
     * - Anonymous call ignoring
     * - Cross-country call ignoring
     * - Contact filter
     */
    private fun evaluateIncomingCall(
        metadata: EnrichedCallData,
        normalisedNumber: String,
        isAnonymous: Boolean
    ): Boolean {
        if (!appPreferences.isAutoRecordIncomingEnabled()) {
            AppLogger.i( "Auto-record for incoming call is disabled")
            return false
        }

        if (isAnonymous && appPreferences.isIgnoreAnonymousIncomingEnabled()) {
            AppLogger.i( "Ignoring incoming call: call is anonymous")
            return false
        }

        if (metadata.isCrossCountry && appPreferences.isIgnoreCrossCountryIncomingEnabled()) {
            AppLogger.i( "Ignoring incoming call: call was detected as cross-country")
            return false
        }

        if (shouldIgnoreContact(
            normalisedNumber,
            appPreferences.getIgnoreContactsModeIncoming(),
            appPreferences.getIgnoredContactsIncoming()
        )
        ) {
            AppLogger.i( "Ignoring incoming call: contact filter matched")
            return false
        }

        return true
    }

    /**
     * Evaluates recording decision for outgoing calls.
     *
     * Checks:
     * - Auto-record enabled for outgoing calls
     * - Cross-country call ignoring
     * - Contact filter
     */
    private fun evaluateOutgoingCall(
        metadata: EnrichedCallData,
        normalisedNumber: String
    ): Boolean {
        if (!appPreferences.isAutoRecordOutgoingEnabled()) {
            AppLogger.i( "Auto-record for outgoing call is disabled")
            return false
        }

        if (metadata.isCrossCountry && appPreferences.isIgnoreCrossCountryOutgoingEnabled()) {
            AppLogger.i( "Ignoring outgoing call: call was detected as cross-country")
            return false
        }

        if (shouldIgnoreContact(
            normalisedNumber,
            appPreferences.getIgnoreContactsModeOutgoing(),
            appPreferences.getIgnoredContactsOutgoing()
        )
        ) {
            AppLogger.i( "Ignoring outgoing call: contact filter matched")
            return false
        }

        return true
    }

    /**
     * Determines whether a call from/to a specific phone number should be ignored
     * based on the user contact filtering preferences.
     *
     * @param normalisedNumber The normalized phone number to check
     * @param mode The contact ignore mode (NONE, ALL, or SELECTED)
     * @param ignoredContactsLookupId Set of Contacts (lookup ID) to check against (for SELECTED mode)
     * @return true if the call should be ignored, false otherwise
     */
    private fun shouldIgnoreContact(
        normalisedNumber: String,
        mode: AppPreferences.IgnoreContactsMode,
        ignoredContactsLookupId: Set<String>
    ): Boolean {

        // Fix error when phone number is blank: https://github.com/kitsumed/ShizuCallRecorder/issues/95
        // For example, this could happen with third-party app that define text in the phone numbers field, these get stripped out by us
        if (normalisedNumber.isBlank()) {
            AppLogger.i( "Cannot determine if contact should be ignored: phone number is blank, returning false")
            return false
        }

        val lookupUri = Uri.withAppendedPath(
            ContactsContract.PhoneLookup.CONTENT_FILTER_URI,
            Uri.encode(normalisedNumber)
        )

        try {
            return when (mode) {
                AppPreferences.IgnoreContactsMode.NONE -> false

                AppPreferences.IgnoreContactsMode.ALL -> {
                    if (!PermissionChecks.hasContactsPermission(appContext)) {
                        return false
                    }
                    appContext.contentResolver.query(
                        lookupUri,
                        arrayOf(ContactsContract.PhoneLookup._ID),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        cursor.moveToFirst()
                    } ?: false
                }

                AppPreferences.IgnoreContactsMode.SELECTED -> {
                    if (ignoredContactsLookupId.isEmpty()) {
                        return false
                    }

                    // ContactPickerViewModel stores selected phone numbers in this set.
                    // Check direct / normalized / PhoneNumberUtils comparison first (works even without Contacts permission).
                    val normalisedTarget = PhoneNumberManager.normalisePhoneNumber(normalisedNumber)
                    val targetDigits = normalisedNumber.filter { it.isDigit() }
                    for (savedEntry in ignoredContactsLookupId) {
                        val savedNormalised = PhoneNumberManager.normalisePhoneNumber(savedEntry)
                        val savedDigits = savedEntry.filter { it.isDigit() }
                        if (savedEntry == normalisedNumber ||
                            (normalisedTarget.isNotBlank() && savedNormalised == normalisedTarget) ||
                            (targetDigits.length >= 7 && savedDigits.length >= 7 &&
                                (targetDigits.endsWith(savedDigits.takeLast(7)) || savedDigits.endsWith(targetDigits.takeLast(7)))) ||
                            PhoneNumberUtils.compare(appContext, savedEntry, normalisedNumber)
                        ) {
                            return true
                        }
                    }

                    // Fallback: legacy LOOKUP_KEY matching if lookup keys were stored
                    if (!PermissionChecks.hasContactsPermission(appContext)) {
                        return false
                    }
                    appContext.contentResolver.query(
                        lookupUri,
                        arrayOf(ContactsContract.PhoneLookup.LOOKUP_KEY),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        val lookupIdIndex = cursor.getColumnIndexOrThrow(ContactsContract.PhoneLookup.LOOKUP_KEY)
                        while (cursor.moveToNext()) {
                            val contactLookupId = cursor.getString(lookupIdIndex)
                            if (ignoredContactsLookupId.contains(contactLookupId)) {
                                return true
                            }
                        }
                    }
                    false
                }
            }
        } catch (e: Exception) {
            AppLogger.e( "Error while checking contact ignore status for number: $normalisedNumber", e)
            return false
        }
    }

    /**
     * Fires an Intent to [RecordingForegroundService] with the appropriate action.
     *
     * @param enrichedData The enriched call data to attach to the intent
     * @param shouldAutoRecord If true, fires ACTION_START_RECORDING; otherwise ACTION_STANDBY
     * @return true if the intent was fired successfully, false if there was an error
     */
    private fun fireRecordingServiceIntent(enrichedData: EnrichedCallData, shouldAutoRecord: Boolean): Boolean {
        val action = if (shouldAutoRecord) {
            AppLogger.i( "Firing Intent: ACTION_START_RECORDING for ${enrichedData.direction} call")
            RecordingForegroundService.ACTION_START_RECORDING
        } else {
            AppLogger.i( "Firing Intent: ACTION_STANDBY for ${enrichedData.direction} call")
            RecordingForegroundService.ACTION_STANDBY
        }

        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            this.action = action
            putExtra(EnrichedCallData.EXTRA_METADATA, enrichedData)
        }

        try {
            appContext.startForegroundService(intent)
            AppLogger.d( "Intent fired successfully")
            return true
        } catch (e: Exception) {
            AppLogger.e( "Failed to fire intent to RecordingForegroundService", e)
        }
        return false
    }
}