package com.coolappstore.everdialer.by.svhp.modal.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class SipTransport {
    UDP,
    TCP,
    TLS
}

/**
 * Configured SIP account stored in [com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager].
 */
@Serializable
data class SipAccount(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val username: String,
    val domain: String,
    val password: String,
    val port: Int = 5060,
    val transport: SipTransport = SipTransport.TLS,
    val outboundProxy: String? = null,
    val enabled: Boolean = true,
    val isDefaultForSipUri: Boolean = false
)
