package com.coolappstore.everdialer.by.svhp.modal.`interface`

import com.coolappstore.everdialer.by.svhp.modal.data.Voicemail
import com.coolappstore.everdialer.by.svhp.modal.data.VoicemailProbeResult
import com.coolappstore.everdialer.by.svhp.modal.data.VoicemailStatus

interface IVoicemailRepository {
    fun isDefaultDialer(): Boolean

    /** Why voicemail is or is not working right now. */
    fun getStatus(): VoicemailStatus
    fun getVoicemails(): List<Voicemail>
    fun markAsRead(id: Long, isRead: Boolean): Result<Unit>
    fun delete(id: Long): Result<Unit>

    /**
     * Asks the app [voicemail] came from to download its audio, which then arrives as a change to
     * its row. False when that app takes no such request.
     */
    fun requestContent(voicemail: Voicemail): Boolean

    /**
     * Registers the carrier SMS filter on every active SIM. Returns how many accepted it. With
     * [provisionMissing], a SIM with no mailbox settings yet asks its carrier for them.
     */
    fun registerSmsFilter(provisionMissing: Boolean = true): Result<Int>

    /** Asks each carrier for the mailbox credentials. Requires SEND_SMS. */
    fun requestProvisioning(): List<VoicemailProbeResult>

    /** Asks each carrier to switch the mailbox on, for one that stays silent to a mere status request. */
    fun requestActivation(): List<VoicemailProbeResult>

    /** Runs a sync now and returns how many new messages were imported. */
    fun syncNow(): Result<Int>
}
