package com.coolappstore.everdialer.by.svhp.modal.`interface`

import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.modal.data.SmsConversation
import com.coolappstore.everdialer.by.svhp.modal.data.SmsMessage

interface ISmsRepository {
    suspend fun getConversations(): List<SmsConversation>
    suspend fun getConversationsPaged(limit: Int? = null): List<SmsConversation> = getConversations()
    suspend fun getMessagesForThread(threadId: Long): List<SmsMessage>
    suspend fun getMessagesForThreadRecent(threadId: Long, limit: Int): List<SmsMessage> = getMessagesForThread(threadId)
    suspend fun getOrCreateThreadId(address: String): Long
    suspend fun sendSms(address: String, body: String, subId: Int? = null): Boolean
    suspend fun sendMms(address: String, body: String, attachments: List<MmsAttachmentInput>, subId: Int? = null): String?
    suspend fun deleteThread(threadId: Long): Boolean
    suspend fun deleteMultipleThreads(threadIds: List<Long>): Boolean
    suspend fun deleteMessage(messageId: Long, isMms: Boolean = false): Boolean
    suspend fun deleteMultipleMessages(messagesToDelete: List<Pair<Long, Boolean>>): Boolean
    suspend fun markThreadAsRead(threadId: Long)
    suspend fun markThreadAsUnread(threadId: Long)
    suspend fun getMessagesByIds(messageIds: Set<Long>): List<SmsMessage>
    fun resolveContactInfo(address: String): Pair<String?, String?>
}

