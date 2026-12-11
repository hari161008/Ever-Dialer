package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.TelephonyNetworkSpecifier
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

object VvmNetwork {

    private const val LOG_TAG = "VvmNetwork"
    private const val REQUEST_TIMEOUT_MS = 20_000
    private const val AWAIT_TIMEOUT_SECONDS = 25L

    enum class Route {
        PINNED,
        FELL_BACK,
    }

    fun <T> onCellular(
        context: Context,
        subscriptionId: Int,
        capability: Int = NetworkCapabilities.NET_CAPABILITY_INTERNET,
        onRoute: (Route) -> Unit = {},
        block: () -> T,
    ): T {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            onRoute(Route.FELL_BACK)
            return block()
        }
        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
            ?: run {
                onRoute(Route.FELL_BACK)
                return block()
            }

        val holder = NetworkHolder()
        val callback = holder.callback
        return try {
            connectivityManager.requestNetwork(
                cellularRequest(subscriptionId, capability),
                callback,
                REQUEST_TIMEOUT_MS,
            )
            val network = holder.await()
            if (network == null) {
                Log.w(LOG_TAG, "No cellular network for subId=$subscriptionId, using default route")
                onRoute(Route.FELL_BACK)
                return block()
            }
            val previous = connectivityManager.boundNetworkForProcess
            connectivityManager.bindProcessToNetwork(network)
            try {
                onRoute(Route.PINNED)
                block()
            } finally {
                connectivityManager.bindProcessToNetwork(previous)
            }
        } catch (e: Exception) {
            Log.w(LOG_TAG, "Cellular binding failed for subId=$subscriptionId", e)
            onRoute(Route.FELL_BACK)
            block()
        } finally {
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (_: Exception) {
            }
        }
    }

    fun <T> forCarrier(context: Context, config: VvmCarrierConfig, block: () -> T): T =
        if (config.cellularDataRequired) onCellular(context, config.subscriptionId, block = block) else block()

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun cellularRequest(subscriptionId: Int, capability: Int): NetworkRequest {
        return NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .addCapability(capability)
            .setNetworkSpecifier(
                TelephonyNetworkSpecifier.Builder()
                    .setSubscriptionId(subscriptionId)
                    .build()
            )
            .build()
    }

    private class NetworkHolder {
        private val latch = CountDownLatch(1)

        @Volatile
        private var network: Network? = null

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(available: Network) {
                network = available
                latch.countDown()
            }

            override fun onUnavailable() {
                latch.countDown()
            }
        }

        fun await(): Network? {
            latch.await(AWAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            return network
        }
    }
}
