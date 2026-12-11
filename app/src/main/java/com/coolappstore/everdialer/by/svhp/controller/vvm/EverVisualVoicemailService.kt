package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.telecom.PhoneAccountHandle
import android.telephony.SubscriptionManager
import android.telephony.VisualVoicemailService
import android.telephony.VisualVoicemailSms
import android.util.Log
import com.coolappstore.everdialer.by.svhp.BuildConfig

class EverVisualVoicemailService : VisualVoicemailService() {

    override fun onCellServiceConnected(task: VisualVoicemailTask, phoneAccountHandle: PhoneAccountHandle) {
        try {
            if (BuildConfig.DEBUG) Log.i(LOG_TAG, "onCellServiceConnected account=${phoneAccountHandle.id}")
        } finally {
            safeFinish(task)
        }
    }

    override fun onSmsReceived(task: VisualVoicemailTask, sms: VisualVoicemailSms) {
        try {
            val prefix = sms.prefix ?: "<no-prefix>"
            val fields = sms.fields
            val accountId = sms.phoneAccountHandle?.id ?: "<no-account>"

            OmtpStatusParser.parseStatus(prefix, fields)?.let {
                handleParsedStatus(sms.phoneAccountHandle, accountId, it)
                return
            }
            OmtpSyncParser.parseSync(prefix, fields)?.let {
                handleParsedSync(accountId, it)
                return
            }

            if (BuildConfig.DEBUG) Log.i(
                LOG_TAG,
                "onSmsReceived unhandled prefix=$prefix account=$accountId " +
                    OmtpStatusParser.describeFieldsRedacted(fields),
            )
        } finally {
            safeFinish(task)
        }
    }

    private fun handleParsedSync(accountId: String, sync: OmtpSyncMessage) {
        if (BuildConfig.DEBUG) Log.i(LOG_TAG, "SYNC account=$accountId ev=${sync.eventType.name} trigger=${sync.shouldTriggerSync()}")
        if (!sync.shouldTriggerSync()) return
        VvmSyncWorker.enqueueAutoSync(applicationContext, trigger = "sms:${sync.eventType.name}")
    }

    private fun handleParsedStatus(
        phoneAccountHandle: PhoneAccountHandle?,
        accountId: String,
        status: OmtpStatusMessage,
    ) {
        val subscriptionId = subscriptionIdFor(accountId)

        if (subscriptionId != null) {
            try {
                VvmCredentialsStore(this).store(subscriptionId, status)
            } catch (e: Exception) {
                Log.w(LOG_TAG, "Credentials store failed subId=$subscriptionId", e)
            }
        }

        if (phoneAccountHandle != null) {
            VvmStatusWriter(this)
                .writeStatus(phoneAccountHandle.id, phoneAccountHandle.componentName?.flattenToString(), status)
                .onFailure { Log.w(LOG_TAG, "Status row write failed account=$accountId", it) }
        }

        if (BuildConfig.DEBUG) Log.i(
            LOG_TAG,
            "STATUS account=$accountId state=${status.provisioningState.name} " +
                "imapReady=${status.hasUsableImapCredentials()} rc=${status.returnCode ?: "<none>"}",
        )

        if (subscriptionId != null && status.provisioningState == ProvisioningState.NEW_USER) {
            requestActivation(subscriptionId)
        }
    }

    private fun subscriptionIdFor(accountId: String): Int? {
        accountId.toIntOrNull()?.let { return it }
        return try {
            getSystemService(SubscriptionManager::class.java)
                ?.activeSubscriptionInfoList
                ?.firstOrNull { it.iccId == accountId }
                ?.subscriptionId
        } catch (e: Exception) {
            Log.w(LOG_TAG, "Subscription lookup failed for account=$accountId", e)
            null
        }
    }

    private fun requestActivation(subscriptionId: Int) {
        val now = System.currentTimeMillis()
        if (now - lastActivationAttemptMs < ACTIVATION_COOLDOWN_MS) return
        lastActivationAttemptMs = now
        val config = VvmCarrierConfig.read(this, subscriptionId)
        when (val result = VvmRequestSender.sendActivate(this, config)) {
            is VvmRequestSender.Result.Sent ->
                if (BuildConfig.DEBUG) Log.i(LOG_TAG, "Activation requested for subId=$subscriptionId")
            is VvmRequestSender.Result.Skipped ->
                if (BuildConfig.DEBUG) Log.i(LOG_TAG, "Activation skipped for subId=$subscriptionId: ${result.reason}")
            is VvmRequestSender.Result.Failed ->
                Log.w(LOG_TAG, "Activation failed for subId=$subscriptionId: ${result.errorMessage}")
        }
    }

    override fun onSimRemoved(task: VisualVoicemailTask, phoneAccountHandle: PhoneAccountHandle) {
        try {
            if (BuildConfig.DEBUG) Log.i(LOG_TAG, "onSimRemoved account=${phoneAccountHandle.id}")
        } finally {
            safeFinish(task)
        }
    }

    override fun onStopped(task: VisualVoicemailTask) {
        try {
            if (BuildConfig.DEBUG) Log.i(LOG_TAG, "onStopped")
        } finally {
            safeFinish(task)
        }
    }

    private fun safeFinish(task: VisualVoicemailTask) {
        try {
            task.finish()
        } catch (_: Exception) {
        }
    }

    companion object {
        private const val LOG_TAG = "VvmService"
        private const val ACTIVATION_COOLDOWN_MS = 5 * 60 * 1000L

        @Volatile
        private var lastActivationAttemptMs = 0L
    }
}
