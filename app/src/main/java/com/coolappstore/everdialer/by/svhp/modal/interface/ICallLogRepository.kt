package com.coolappstore.everdialer.by.svhp.modal.`interface`

import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry

interface ICallLogRepository {
    fun getCallLogs(limit: Int? = null): List<CallLogEntry>
    fun getBlockedCallLogs(): List<CallLogEntry> = emptyList()
    fun getIndividualCallLogsForContact(contactId: String?, phoneNumbers: Collection<String>): List<CallLogEntry> = emptyList()
    fun getLatestCallDate(): Long?
    fun deleteCallLog(entry: CallLogEntry): Boolean
    fun deleteCallLogs(entries: Collection<CallLogEntry>): Boolean
    fun invalidateContactIndex()
}