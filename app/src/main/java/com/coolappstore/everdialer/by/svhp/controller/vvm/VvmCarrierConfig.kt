package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.telephony.CarrierConfigManager
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager

data class VvmCarrierConfig(
    val subscriptionId: Int,
    val carrierName: String,
    val vvmType: String,
    val destinationNumber: String,
    val portNumber: Int,
    val clientPrefix: String,
    val sslEnabled: Boolean,
    val cellularDataRequired: Boolean,
    val configApplied: Boolean = false,
    val source: Source = Source.PLATFORM,
) {

    enum class Source {
        PLATFORM,
        BUILT_IN,
        MANUAL,
    }

    val isSupported: Boolean
        get() = vvmType.equals(TelephonyManager.VVM_TYPE_OMTP, ignoreCase = true)

    val canBeProvisioned: Boolean
        get() = isSupported && destinationNumber.isNotBlank()

    companion object {
        const val DEFAULT_CLIENT_PREFIX = "//VVM"

        fun readAll(context: Context): List<VvmCarrierConfig> {
            return try {
                val subscriptionManager = context.getSystemService(SubscriptionManager::class.java)
                    ?: return emptyList()
                val subs = subscriptionManager.activeSubscriptionInfoList ?: return emptyList()
                subs.map { sub ->
                    read(context, sub.subscriptionId, sub.carrierName?.toString() ?: "")
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

        fun carrierValues(context: Context, subscriptionId: Int, vararg keys: String): PersistableBundle? {
            val manager = context.getSystemService(CarrierConfigManager::class.java) ?: return null
            return try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    manager.getConfigForSubId(subscriptionId, *keys)
                } else {
                    @Suppress("DEPRECATION")
                    manager.getConfigForSubId(subscriptionId)
                }
            } catch (_: Exception) {
                null
            }
        }

        fun read(context: Context, subscriptionId: Int, carrierName: String = ""): VvmCarrierConfig {
            val bundle = carrierValues(
                context,
                subscriptionId,
                CarrierConfigManager.KEY_VVM_TYPE_STRING,
                CarrierConfigManager.KEY_VVM_DESTINATION_NUMBER_STRING,
                CarrierConfigManager.KEY_VVM_PORT_NUMBER_INT,
                CarrierConfigManager.KEY_VVM_CLIENT_PREFIX_STRING,
                CarrierConfigManager.KEY_VVM_SSL_ENABLED_BOOL,
                CarrierConfigManager.KEY_VVM_CELLULAR_DATA_REQUIRED_BOOL,
                CarrierConfigManager.KEY_CARRIER_CONFIG_APPLIED_BOOL,
            ) ?: PersistableBundle.EMPTY
            val declaredType = bundle.getString(CarrierConfigManager.KEY_VVM_TYPE_STRING, "") ?: ""
            val declaredDestination =
                bundle.getString(CarrierConfigManager.KEY_VVM_DESTINATION_NUMBER_STRING, "") ?: ""

            val fallback = if (declaredType.isBlank() && declaredDestination.isBlank()) {
                manualFallback(context, subscriptionId)
                    ?: builtInFallback(context, subscriptionId)
            } else {
                null
            }

            val configApplied = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                CarrierConfigManager.isConfigForIdentifiedCarrier(bundle)
            } else {
                !bundle.isEmpty
            }

            return VvmCarrierConfig(
                subscriptionId = subscriptionId,
                carrierName = carrierName,
                vvmType = if (fallback != null) TelephonyManager.VVM_TYPE_OMTP else declaredType,
                destinationNumber = fallback?.destinationNumber ?: declaredDestination,
                portNumber = fallback?.portNumber
                    ?: bundle.getInt(CarrierConfigManager.KEY_VVM_PORT_NUMBER_INT, 0),
                clientPrefix = bundle.getString(CarrierConfigManager.KEY_VVM_CLIENT_PREFIX_STRING, "")
                    ?.takeIf { it.isNotEmpty() }
                    ?: DEFAULT_CLIENT_PREFIX,
                sslEnabled = fallback?.sslEnabled
                    ?: bundle.getBoolean(CarrierConfigManager.KEY_VVM_SSL_ENABLED_BOOL, false),
                cellularDataRequired = fallback?.cellularDataRequired ?: bundle.getBoolean(
                    CarrierConfigManager.KEY_VVM_CELLULAR_DATA_REQUIRED_BOOL,
                    false,
                ),
                configApplied = configApplied,
                source = fallback?.source ?: Source.PLATFORM,
            )
        }

        private data class Fallback(
            val destinationNumber: String,
            val portNumber: Int,
            val cellularDataRequired: Boolean,
            val sslEnabled: Boolean,
            val source: Source,
        )

        private fun manualFallback(context: Context, subscriptionId: Int): Fallback? {
            return VvmConfigOverride.load(context, subscriptionId)?.let {
                Fallback(it.destinationNumber, it.portNumber, true, false, Source.MANUAL)
            }
        }

        private fun builtInFallback(context: Context, subscriptionId: Int): Fallback? {
            return VvmKnownCarriers.lookup(context, subscriptionId)?.let {
                Fallback(
                    it.destinationNumber,
                    it.portNumber,
                    it.cellularDataRequired,
                    it.sslEnabled,
                    Source.BUILT_IN,
                )
            }
        }
    }
}
