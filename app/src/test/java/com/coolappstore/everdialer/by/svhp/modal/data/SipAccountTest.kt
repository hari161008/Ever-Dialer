package com.coolappstore.everdialer.by.svhp.modal.data

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class SipAccountTest {
    @Test
    fun jsonRoundTripPreservesFieldsAndDefaults() {
        val json = Json { ignoreUnknownKeys = true }
        val account = SipAccount(
            id = "acc-1",
            label = "Work SIP",
            username = "alice",
            domain = "sip.example.com",
            password = "secret",
            port = 5061,
            transport = SipTransport.TLS,
            outboundProxy = "proxy.example.com",
            enabled = true,
            isDefaultForSipUri = true
        )
        val decoded = json.decodeFromString<List<SipAccount>>(json.encodeToString(listOf(account)))
        assertEquals(listOf(account), decoded)
    }
}
