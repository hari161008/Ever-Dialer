package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.Context
import android.telephony.TelephonyManager

object VvmKnownCarriers {

    data class Entry(
        val destinationNumber: String,
        val portNumber: Int,
        val cellularDataRequired: Boolean,
        val sslEnabled: Boolean,
    )

    private val BY_MCC_MNC: Map<String, Entry> = buildMap {
        val orangeFrance = Entry("21101", 20481, cellularDataRequired = true, sslEnabled = false)
        put("20801", orangeFrance)
        put("20802", orangeFrance)
        put("20815", Entry("2051", 5499, cellularDataRequired = true, sslEnabled = true))
    }

    private val CLIENT_TYPE_BY_MCC_MNC: Map<String, String> = mapOf(
        "20815" to "free.VVM.10",
        "20820" to "OMTP",
        "20821" to "OMTP",
        "20888" to "OMTP",
    )

    fun lookup(context: Context, subscriptionId: Int): Entry? =
        BY_MCC_MNC[simOperator(context, subscriptionId)]

    fun clientType(context: Context, subscriptionId: Int): String? =
        CLIENT_TYPE_BY_MCC_MNC[simOperator(context, subscriptionId)]

    private fun simOperator(context: Context, subscriptionId: Int): String? {
        return try {
            context.getSystemService(TelephonyManager::class.java)
                ?.createForSubscriptionId(subscriptionId)
                ?.simOperator
                ?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }
}
