package com.modiprincekr.thedialer.controller.util

import android.content.Context
import com.modiprincekr.thedialer.modal.data.SmsConversation
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BinnedConversation(
    val threadId: Long,
    val address: String,
    val contactName: String?,
    val photoUri: String? = null,
    val snippet: String,
    val date: Long,
    val deletedAtMillis: Long
)

object SmsBinRepository {
    private const val PREFS_NAME = "sms_bin_prefs"
    private const val KEY_BINNED = "binned_conversations_json"
    private const val THIRTY_DAYS_MILLIS = 30L * 24 * 60 * 60 * 1000L

    private val json = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }

    fun getBinnedConversations(context: Context): List<BinnedConversation> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_BINNED, null) ?: return emptyList()
        return try {
            val list = json.decodeFromString<List<BinnedConversation>>(raw)
            val now = System.currentTimeMillis()
            val valid = list.filter { now - it.deletedAtMillis <= THIRTY_DAYS_MILLIS }
            if (valid.size != list.size) {
                saveList(context, valid)
            }
            valid
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun isBinned(context: Context, threadId: Long): Boolean {
        return getBinnedConversations(context).any { it.threadId == threadId }
    }

    fun moveToBin(context: Context, conversation: SmsConversation) {
        moveToBin(
            context = context,
            threadId = conversation.threadId,
            address = conversation.address,
            contactName = conversation.contactName,
            photoUri = conversation.photoUri,
            snippet = conversation.snippet,
            date = conversation.date
        )
    }

    fun moveToBin(
        context: Context,
        threadId: Long,
        address: String,
        contactName: String? = null,
        photoUri: String? = null,
        snippet: String = "",
        date: Long = System.currentTimeMillis()
    ) {
        val current = getBinnedConversations(context).toMutableList()
        current.removeAll { it.threadId == threadId }
        val binned = BinnedConversation(
            threadId = threadId,
            address = address,
            contactName = contactName,
            photoUri = photoUri,
            snippet = snippet,
            date = date,
            deletedAtMillis = System.currentTimeMillis()
        )
        current.add(0, binned)
        saveList(context, current)
    }

    fun restoreFromBin(context: Context, threadId: Long) {
        val current = getBinnedConversations(context).toMutableList()
        current.removeAll { it.threadId == threadId }
        saveList(context, current)
    }

    fun deletePermanently(context: Context, threadId: Long) {
        val current = getBinnedConversations(context).toMutableList()
        current.removeAll { it.threadId == threadId }
        saveList(context, current)
    }

    fun emptyBin(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_BINNED).apply()
    }

    private fun saveList(context: Context, list: List<BinnedConversation>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val encoded = json.encodeToString(list)
        prefs.edit().putString(KEY_BINNED, encoded).apply()
    }
}
