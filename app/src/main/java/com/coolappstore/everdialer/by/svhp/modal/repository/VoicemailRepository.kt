package com.coolappstore.everdialer.by.svhp.modal.repository

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.provider.VoicemailContract
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.telephony.VisualVoicemailSmsFilterSettings
import android.util.Log
import com.coolappstore.everdialer.by.svhp.BuildConfig
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager
import com.coolappstore.everdialer.by.svhp.controller.vvm.ProvisioningState
import com.coolappstore.everdialer.by.svhp.controller.vvm.VoicemailFetchRequest
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmCarrierConfig
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmCredentialsStore
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmImapClient
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmNetwork
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmRequestSender
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmSyncEngine
import com.coolappstore.everdialer.by.svhp.controller.vvm.VvmSyncWorker
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IVoicemailRepository
import com.coolappstore.everdialer.by.svhp.modal.data.Contact
import com.coolappstore.everdialer.by.svhp.modal.data.Voicemail
import com.coolappstore.everdialer.by.svhp.modal.data.VoicemailProbeResult
import com.coolappstore.everdialer.by.svhp.modal.data.VoicemailStatus
import kotlin.math.abs

class VoicemailRepository(
    private val context: Context,
    private val contactsRepo: IContactsRepository
) : IVoicemailRepository {

    override fun isDefaultDialer(): Boolean {
        return try {
            DefaultDialerManager.isDefaultDialer(context)
        } catch (_: Exception) {
            false
        }
    }

    override fun getStatus(): VoicemailStatus {
        if (!isDefaultDialer()) return VoicemailStatus.NotDefaultDialer

        val supported = VvmCarrierConfig.readAll(context).filter { it.isSupported }
        if (supported.isEmpty()) return VoicemailStatus.CarrierUnsupported

        val store = VvmCredentialsStore(context)
        val credentials = supported.mapNotNull { store.load(it.subscriptionId) }
        if (credentials.none { it.hasUsableImapCredentials() }) {
            val states = credentials.map { it.provisioningState }
            return when {
                states.any { it == ProvisioningState.NEW_USER } -> VoicemailStatus.ActivationPending
                states.any {
                    it == ProvisioningState.BLOCKED || it == ProvisioningState.UNKNOWN_USER
                } -> VoicemailStatus.ServiceRefused
                else -> VoicemailStatus.NotProvisioned
            }
        }
        return lastSyncFailure ?: VoicemailStatus.Ready
    }

    override fun getVoicemails(): List<Voicemail> {
        val deletedFilter = "${VoicemailContract.Voicemails.DELETED} = 0"
        val items = queryVoicemails(deletedFilter)
            ?: queryVoicemails(null)
            ?: return emptyList()
        return resolveContacts(preferOwnCopies(items))
    }

    private fun preferOwnCopies(items: List<Voicemail>): List<Voicemail> {
        val ours = context.packageName
        if (items.none { it.sourcePackage != ours }) return items
        val copiesOfEach = mutableListOf<MutableList<Voicemail>>()
        for (item in items.sortedByDescending { it.date }) {
            val sameMessage = copiesOfEach.lastOrNull { copies ->
                val first = copies.first()
                first.number == item.number && abs(first.date - item.date) <= SAME_MESSAGE_WINDOW_MS
            }
            if (sameMessage != null) sameMessage += item else copiesOfEach += mutableListOf(item)
        }
        return copiesOfEach.map { copies -> copies.firstOrNull { it.sourcePackage == ours } ?: copies.first() }
    }

    private fun queryVoicemails(selection: String?): List<Voicemail>? {
        val projection = arrayOf(
            VoicemailContract.Voicemails._ID,
            VoicemailContract.Voicemails.NUMBER,
            VoicemailContract.Voicemails.DATE,
            VoicemailContract.Voicemails.DURATION,
            VoicemailContract.Voicemails.IS_READ,
            VoicemailContract.Voicemails.HAS_CONTENT,
            VoicemailContract.Voicemails.SOURCE_PACKAGE,
            VoicemailContract.Voicemails.PHONE_ACCOUNT_ID,
        )
        val items = mutableListOf<Voicemail>()
        return try {
            context.contentResolver.query(
                VoicemailContract.Voicemails.CONTENT_URI,
                projection,
                selection,
                null,
                "${VoicemailContract.Voicemails.DATE} DESC",
            )?.use { cursor ->
                while (cursor.moveToNext() && items.size < MAX_ITEMS) {
                    items.add(
                        Voicemail(
                            id = cursor.getLong(0),
                            number = VvmImapClient.callerNumber(cursor.getString(1)),
                            date = cursor.getLong(2),
                            durationSeconds = cursor.getLong(3).toInt().coerceAtLeast(0),
                            isRead = cursor.getLong(4) != 0L,
                            hasContent = cursor.getLong(5) != 0L,
                            sourcePackage = cursor.getString(6),
                            phoneAccountId = cursor.getString(7),
                        )
                    )
                }
                items
            }
        } catch (e: Exception) {
            Log.w(LOG_TAG, "Voicemail query failed (selection=$selection)", e)
            null
        }
    }

    private fun resolveContacts(items: List<Voicemail>): List<Voicemail> {
        val cache = mutableMapOf<String, Contact?>()
        return items.map { item ->
            val number = item.number?.takeIf { it.isNotBlank() } ?: return@map item
            val contact = cache.getOrPut(number) {
                try {
                    contactsRepo.getContactByNumber(number)
                } catch (_: Exception) {
                    null
                }
            }
            if (contact == null) item else item.copy(contactName = contact.name, photoUri = contact.photoUri)
        }
    }

    override fun markAsRead(id: Long, isRead: Boolean): Result<Unit> {
        return runCatching {
            val values = ContentValues().apply {
                put(VoicemailContract.Voicemails.IS_READ, if (isRead) 1 else 0)
            }
            val uri = ContentUris.withAppendedId(VoicemailContract.Voicemails.CONTENT_URI, id)
            if (context.contentResolver.update(uri, values, null, null) <= 0) {
                throw IllegalStateException("No row updated for id=$id")
            }
            pushSeenFlagToServer(id, isRead)
        }
    }

    override fun requestContent(voicemail: Voicemail): Boolean {
        val source = voicemail.sourcePackage ?: return false
        val sent = VoicemailFetchRequest.send(context, voicemail.id, source)
        if (BuildConfig.DEBUG) Log.d(LOG_TAG, "audio download asked of $source for ${voicemail.id}: sent=$sent")
        return sent
    }

    override fun delete(id: Long): Result<Unit> {
        return runCatching {
            pushDeleteToServer(id)
            val uri = ContentUris.withAppendedId(VoicemailContract.Voicemails.CONTENT_URI, id)
            if (context.contentResolver.delete(uri, null, null) <= 0) {
                throw IllegalStateException("No row deleted for id=$id")
            }
        }
    }

    override fun registerSmsFilter(provisionMissing: Boolean): Result<Int> {
        return runCatching {
            if (!isDefaultDialer()) throw IllegalStateException("Not the default dialer")
            val telephonyManager = context.getSystemService(TelephonyManager::class.java)
                ?: throw IllegalStateException("TelephonyManager unavailable")

            val supported = VvmCarrierConfig.readAll(context).filter { it.isSupported }
            if (supported.isEmpty()) {
                throw IllegalStateException("No SIM with a supported voicemail protocol")
            }

            var registered = 0
            for (config in supported) {
                try {
                    telephonyManager.createForSubscriptionId(config.subscriptionId)
                        .setVisualVoicemailSmsFilterSettings(buildSmsFilterSettings(config.clientPrefix))
                    registered++
                } catch (e: Exception) {
                    Log.w(LOG_TAG, "Filter registration failed subId=${config.subscriptionId}", e)
                }
            }
            if (registered == 0) throw IllegalStateException("No subscription accepted the filter")

            VvmSyncWorker.ensurePeriodicSync(context)
            if (provisionMissing) autoProvisionMissingSubs(supported)
            registered
        }
    }

    override fun requestProvisioning(): List<VoicemailProbeResult> = sendToEachSim(VvmRequestSender::sendStatus)

    override fun requestActivation(): List<VoicemailProbeResult> = sendToEachSim(VvmRequestSender::sendActivate)

    private fun sendToEachSim(
        send: (Context, VvmCarrierConfig) -> VvmRequestSender.Result,
    ): List<VoicemailProbeResult> {
        return VvmCarrierConfig.readAll(context).map { config ->
            when (val result = send(context, config)) {
                is VvmRequestSender.Result.Sent -> VoicemailProbeResult(
                    config.subscriptionId,
                    config.carrierName,
                    true,
                    "sent to ${config.destinationNumber}",
                )
                is VvmRequestSender.Result.Skipped -> VoicemailProbeResult(
                    config.subscriptionId,
                    config.carrierName,
                    false,
                    result.reason,
                )
                is VvmRequestSender.Result.Failed -> VoicemailProbeResult(
                    config.subscriptionId,
                    config.carrierName,
                    false,
                    "${result.errorType}: ${result.errorMessage}",
                )
            }
        }
    }

    override fun syncNow(): Result<Int> {
        return runCatching {
            val outcomes = VvmSyncEngine(context).syncAllProvisionedSubscriptions()
            val failure = outcomes.firstOrNull { !it.success }
            if (outcomes.isNotEmpty() && outcomes.none { it.success }) {
                lastSyncFailure = classifyFailure(failure?.errorType)
                throw IllegalStateException(failure?.errorMessage ?: "sync failed")
            }
            lastSyncFailure = null
            outcomes.sumOf { it.writtenNew }
        }
    }

    private fun classifyFailure(errorType: String?): VoicemailStatus {
        return if (errorType?.contains("Authentication", ignoreCase = true) == true) {
            VoicemailStatus.AuthenticationRejected
        } else {
            VoicemailStatus.ServerUnreachable
        }
    }

    private fun autoProvisionMissingSubs(configs: List<VvmCarrierConfig>) {
        val now = System.currentTimeMillis()
        if (now - lastAutoProvisionAttemptMs < AUTO_PROVISION_COOLDOWN_MS) return

        val store = VvmCredentialsStore(context)
        var sentAny = false
        for (config in configs) {
            if (store.load(config.subscriptionId)?.hasUsableImapCredentials() == true) continue
            if (VvmRequestSender.sendStatus(context, config) is VvmRequestSender.Result.Sent) {
                sentAny = true
            }
        }
        if (sentAny) lastAutoProvisionAttemptMs = now
    }

    private fun buildSmsFilterSettings(prefix: String): VisualVoicemailSmsFilterSettings =
        VisualVoicemailSmsFilterSettings.Builder().setClientPrefix(prefix).build()

    private fun pushSeenFlagToServer(rowId: Long, isRead: Boolean) {
        val meta = loadOwnedRowMeta(rowId) ?: return
        val subId = subscriptionIdFor(meta.phoneAccountId) ?: return
        val credentials = VvmCredentialsStore(context).load(subId)
            ?.takeIf { it.hasUsableImapCredentials() } ?: return
        val config = VvmCarrierConfig.read(context, subId)
        VvmNetwork.forCarrier(context, config) { VvmImapClient(credentials, config.sslEnabled).setSeenFlag(meta.serverUid, isRead) }
    }

    private fun pushDeleteToServer(rowId: Long) {
        val meta = loadOwnedRowMeta(rowId) ?: return
        val subId = subscriptionIdFor(meta.phoneAccountId) ?: return
        val credentials = VvmCredentialsStore(context).load(subId)
            ?.takeIf { it.hasUsableImapCredentials() } ?: return
        val config = VvmCarrierConfig.read(context, subId)
        VvmNetwork.forCarrier(context, config) { VvmImapClient(credentials, config.sslEnabled).deleteMessage(meta.serverUid) }
    }

    private data class OwnedRowMeta(val serverUid: Long, val phoneAccountId: String?)

    private fun loadOwnedRowMeta(rowId: Long): OwnedRowMeta? {
        val rowUri = ContentUris.withAppendedId(VoicemailContract.Voicemails.CONTENT_URI, rowId)
        val projection = arrayOf(
            VoicemailContract.Voicemails.SOURCE_PACKAGE,
            VoicemailContract.Voicemails.SOURCE_DATA,
            VoicemailContract.Voicemails.PHONE_ACCOUNT_ID,
        )
        return try {
            context.contentResolver.query(rowUri, projection, null, null, null)?.use { c ->
                if (!c.moveToNext()) return@use null
                if (c.getString(0) != context.packageName) return@use null
                val serverUid = c.getString(1)?.toLongOrNull() ?: return@use null
                OwnedRowMeta(serverUid, c.getString(2))
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun subscriptionIdFor(phoneAccountId: String?): Int? {
        return phoneAccountId?.toIntOrNull()
            ?: lookupSubIdByIccId(phoneAccountId)
            ?: VvmCredentialsStore(context).listProvisionedSubscriptions().singleOrNull()
    }

    private fun lookupSubIdByIccId(iccId: String?): Int? {
        if (iccId.isNullOrBlank()) return null
        return try {
            context.getSystemService(SubscriptionManager::class.java)
                ?.activeSubscriptionInfoList
                ?.firstOrNull { it.iccId == iccId }
                ?.subscriptionId
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val LOG_TAG = "VoicemailRepository"
        private const val MAX_ITEMS = 200
        private const val AUTO_PROVISION_COOLDOWN_MS = 60_000L
        private const val SAME_MESSAGE_WINDOW_MS = 60_000L

        @Volatile
        private var lastAutoProvisionAttemptMs: Long = 0L

        @Volatile
        private var lastSyncFailure: VoicemailStatus? = null
    }
}
