package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.Context
import android.telephony.SubscriptionManager
import android.util.Log
import com.coolappstore.everdialer.by.svhp.BuildConfig

class VvmSyncEngine(private val context: Context) {

    data class SubscriptionSyncOutcome(
        val subscriptionId: Int,
        val phoneAccountId: String?,
        val success: Boolean,
        val totalSeen: Int,
        val writtenNew: Int,
        val skippedExisting: Int,
        val errorType: String?,
        val errorMessage: String?,
    )

    fun syncAllProvisionedSubscriptions(): List<SubscriptionSyncOutcome> {
        val credentialsStore = VvmCredentialsStore(context)
        val provisioned = credentialsStore.listProvisionedSubscriptions()
        if (provisioned.isEmpty()) {
            if (BuildConfig.DEBUG) Log.i(LOG_TAG, "Sync skipped: no provisioned subscription")
            return emptyList()
        }
        val writer = VvmVoicemailWriter(context)
        return provisioned.map { syncOneSubscription(it, credentialsStore, writer) }
    }

    private fun syncOneSubscription(
        subscriptionId: Int,
        credentialsStore: VvmCredentialsStore,
        writer: VvmVoicemailWriter,
    ): SubscriptionSyncOutcome {
        val phoneAccountId = lookupPhoneAccountIdForSub(subscriptionId)
        val credentials = credentialsStore.load(subscriptionId)
        if (credentials == null || !credentials.hasUsableImapCredentials()) {
            if (BuildConfig.DEBUG) Log.i(LOG_TAG, "Sync skipped for subId=$subscriptionId: credentials incomplete")
            return SubscriptionSyncOutcome(
                subscriptionId = subscriptionId,
                phoneAccountId = phoneAccountId,
                success = false,
                totalSeen = 0,
                writtenNew = 0,
                skippedExisting = 0,
                errorType = "BadConfig",
                errorMessage = "credentials incomplete",
            )
        }

        val knownUids = writer.knownServerUids(phoneAccountId)
        if (BuildConfig.DEBUG) {
            Log.d(LOG_TAG, "Sync subId=$subscriptionId account=$phoneAccountId knownUids=${knownUids.size}")
        }
        val config = VvmCarrierConfig.read(context, subscriptionId)
        val result = VvmNetwork.forCarrier(context, config) {
            VvmImapClient(credentials, config.sslEnabled).syncNewMessages(
                isAlreadyKnown = { uid -> uid in knownUids },
                onNewMessage = { fetched ->
                    val written = writer.writeFetchedMessage(phoneAccountId, fetched)
                    if (BuildConfig.DEBUG) {
                        Log.d(LOG_TAG, "uid=${fetched.serverUid} audio=${fetched.audioBytes?.size ?: 0}B write=$written")
                    }
                    written is VvmVoicemailWriter.WriteResult.Success
                },
            )
        }

        if (BuildConfig.DEBUG) Log.d(LOG_TAG, "Sync subId=$subscriptionId result=$result")
        return when (result) {
            is VvmImapClient.SyncResult.Success -> SubscriptionSyncOutcome(
                subscriptionId = subscriptionId,
                phoneAccountId = phoneAccountId,
                success = true,
                totalSeen = result.total,
                writtenNew = result.written,
                skippedExisting = result.skipped,
                errorType = null,
                errorMessage = null,
            )
            is VvmImapClient.SyncResult.Failed -> SubscriptionSyncOutcome(
                subscriptionId = subscriptionId,
                phoneAccountId = phoneAccountId,
                success = false,
                totalSeen = 0,
                writtenNew = result.partialWritten,
                skippedExisting = 0,
                errorType = result.errorType,
                errorMessage = result.errorMessage,
            )
        }
    }

    private fun lookupPhoneAccountIdForSub(subscriptionId: Int): String? {
        return try {
            val sub = context.getSystemService(SubscriptionManager::class.java)
                ?.activeSubscriptionInfoList
                ?.firstOrNull { it.subscriptionId == subscriptionId }
                ?: return subscriptionId.toString()
            sub.iccId?.takeIf { it.isNotBlank() } ?: subscriptionId.toString()
        } catch (_: Exception) {
            subscriptionId.toString()
        }
    }

    companion object {
        private const val LOG_TAG = "VvmSyncEngine"
    }
}
