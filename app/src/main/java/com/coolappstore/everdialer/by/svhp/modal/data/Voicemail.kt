package com.coolappstore.everdialer.by.svhp.modal.data

import android.content.ContentUris
import android.net.Uri
import android.provider.VoicemailContract

data class Voicemail(
    val id: Long,
    val number: String?,
    val date: Long,
    val durationSeconds: Int,
    val isRead: Boolean,
    val hasContent: Boolean,
    val sourcePackage: String? = null,
    val phoneAccountId: String? = null,
    val contactName: String? = null,
    val photoUri: String? = null
) {
    val contentUri: Uri
        get() = ContentUris.withAppendedId(VoicemailContract.Voicemails.CONTENT_URI, id)

    fun isOwnedBy(packageName: String): Boolean = sourcePackage == packageName
}

enum class VoicemailStatus {
    Ready,
    NotDefaultDialer,
    CarrierUnsupported,
    NotProvisioned,
    ActivationPending,
    ServiceRefused,
    AuthenticationRejected,
    ServerUnreachable,
}

data class VoicemailProbeResult(
    val subscriptionId: Int,
    val carrierName: String,
    val success: Boolean,
    val message: String
)
