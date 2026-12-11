package com.coolappstore.everdialer.by.svhp.controller.vvm

data class OmtpStatusMessage(
    val provisioningState: ProvisioningState,
    val returnCode: String?,
    val subscriberType: String?,
    val imapServer: String?,
    val imapPort: Int?,
    val smtpServer: String?,
    val smtpPort: Int?,
    val imapUsername: String?,
    val imapPassword: String?,
    val smtpUsername: String?,
    val smtpPassword: String?,
    val tuiAccessNumber: String?,
    val clientSmsDestinationNumber: String?,
    val language: String?,
    val maxGreetingLengthSeconds: Int?,
    val maxVoicemailLengthSeconds: Int?,
) {
    fun hasUsableImapCredentials(): Boolean {
        return provisioningState.isProvisioned() &&
            !imapServer.isNullOrBlank() &&
            (imapPort ?: 0) > 0 &&
            !imapUsername.isNullOrBlank() &&
            !imapPassword.isNullOrBlank()
    }
}

enum class ProvisioningState(val omtpCode: String) {
    NEW_USER("N"),
    READY("R"),
    PROVISIONED("P"),
    BLOCKED("B"),
    UNKNOWN_USER("U"),
    UNKNOWN("?");

    fun isProvisioned(): Boolean = this == READY || this == PROVISIONED

    companion object {
        fun fromCode(code: String?): ProvisioningState {
            if (code.isNullOrBlank()) return UNKNOWN
            return entries.firstOrNull { it.omtpCode.equals(code.trim(), ignoreCase = true) } ?: UNKNOWN
        }
    }
}
