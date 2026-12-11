package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.SystemClock
import android.provider.VoicemailContract
import android.telephony.CarrierConfigManager
import android.telephony.SubscriptionManager
import android.telephony.TelephonyManager
import android.telephony.VisualVoicemailService
import com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

object VoicemailDiagnostics {

    fun build(context: Context): String = buildString {
        appendLine("== Ever Dialer voicemail diagnostics ==")
        appendLine("android=${Build.VERSION.SDK_INT} device=${Build.MANUFACTURER} ${Build.MODEL}")
        appendLine("app=${appVersion(context)}")
        appendLine("defaultDialer=${runCatching { DefaultDialerManager.isDefaultDialer(context) }.getOrDefault(false)}")
        appendLine("sendSms=${granted(context, "android.permission.SEND_SMS")}")
        appendLine("readPhoneState=${granted(context, "android.permission.READ_PHONE_STATE")}")
        appendLine("readVoicemail=${granted(context, "com.android.voicemail.permission.READ_VOICEMAIL")}")
        appendLine("addVoicemail=${granted(context, "com.android.voicemail.permission.ADD_VOICEMAIL")}")
        appendLine("postNotifications=${granted(context, "android.permission.POST_NOTIFICATIONS")}")
        appendLine()
        appendNetwork(context)
        appendLine()
        appendSubscriptions(context)
        appendLine()
        appendCredentials(context)
        appendLine()
        appendVoicemails(context)
        appendLine()
        appendAudioDownload(context)
        appendLine()
        appendStatusRows(context)
        appendLine()
        appendVoicemailApps(context)
        appendLine()
        appendImapCheck(context)
    }

    private fun StringBuilder.appendVoicemailApps(context: Context) {
        appendLine("-- Other visual voicemail apps on the device --")
        try {
            val intent = android.content.Intent(VisualVoicemailService.SERVICE_INTERFACE)
            val services = context.packageManager.queryIntentServices(intent, 0)
                .mapNotNull { it.serviceInfo?.packageName }
                .filter { it != context.packageName }
                .distinct()
            appendLine(services.joinToString(", ").ifBlank { "<none>" })
        } catch (e: Exception) {
            appendLine("lookup failed: ${e.javaClass.simpleName}")
        }
    }

    private fun StringBuilder.appendNetwork(context: Context) {
        appendLine("-- Network --")
        try {
            val manager = context.getSystemService(ConnectivityManager::class.java)
            if (manager == null) {
                appendLine("connectivity service unavailable")
                return
            }
            val capabilities = manager.getNetworkCapabilities(manager.activeNetwork)
            if (capabilities == null) {
                appendLine("no active network")
                return
            }
            val transports = buildList {
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) add("wifi")
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) add("cellular")
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) add("vpn")
                if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) add("ethernet")
            }
            appendLine("active=${transports.joinToString("+").ifBlank { "unknown" }}")
            appendLine("validated=${capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)}")
            appendLine("notMetered=${capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)}")
        } catch (e: Exception) {
            appendLine("network read failed: ${e.javaClass.simpleName}")
        }
    }

    private fun StringBuilder.appendSubscriptions(context: Context) {
        appendLine("-- SIMs and carrier config --")
        val configs = VvmCarrierConfig.readAll(context)
        if (configs.isEmpty()) {
            appendLine("no active subscription")
            return
        }
        val subs = try {
            context.getSystemService(SubscriptionManager::class.java)?.activeSubscriptionInfoList
        } catch (_: Exception) {
            null
        }
        for (config in configs) {
            val sub = subs?.firstOrNull { it.subscriptionId == config.subscriptionId }
            appendLine("subId=${config.subscriptionId} carrier=${config.carrierName}")
            if (sub != null) {
                val mccStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) sub.mccString else null
                val mncStr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) sub.mncString else null
                appendLine("  mccMnc=${mccStr ?: "?"}-${mncStr ?: "?"} country=${sub.countryIso}")
                appendLine("  embedded=${sub.isEmbedded} slot=${sub.simSlotIndex}")
                val cid = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) sub.carrierId else -1
                appendLine("  carrierId=$cid gid1=${groupIdLevel1(context, config.subscriptionId)}")
            }
            appendLine("  vvmType=${config.vvmType.ifBlank { "<none>" }} supported=${config.isSupported}")
            appendLine("  source=${config.source.name.lowercase()}")
            appendLine("  configApplied=${config.configApplied}")
            appendLine("  destination=${config.destinationNumber.ifBlank { "<none>" }}")
            appendLine("  port=${config.portNumber}")
            appendLine("  clientPrefix=${config.clientPrefix}")
            appendLine("  clientType=${VvmKnownCarriers.clientType(context, config.subscriptionId) ?: "<app default>"}")
            appendLine("  ssl=${config.sslEnabled}")
            appendLine("  cellularRequired=${config.cellularDataRequired}")
            appendExtraCarrierKeys(context, config.subscriptionId)
        }
    }

    private fun StringBuilder.appendExtraCarrierKeys(context: Context, subscriptionId: Int) {
        val bundle = VvmCarrierConfig.carrierValues(
            context,
            subscriptionId,
            CarrierConfigManager.KEY_VVM_LEGACY_MODE_ENABLED_BOOL,
            CarrierConfigManager.KEY_VVM_PREFETCH_BOOL,
            CarrierConfigManager.KEY_VVM_DISABLED_CAPABILITIES_STRING_ARRAY,
            CarrierConfigManager.KEY_CARRIER_VVM_PACKAGE_NAME_STRING_ARRAY,
        ) ?: run {
            appendLine("  carrier config unreadable")
            return
        }
        appendLine("  legacyMode=${bundle.getBoolean(CarrierConfigManager.KEY_VVM_LEGACY_MODE_ENABLED_BOOL, false)}")
        appendLine("  prefetch=${bundle.getBoolean(CarrierConfigManager.KEY_VVM_PREFETCH_BOOL, false)}")
        val disabled = bundle.getStringArray(CarrierConfigManager.KEY_VVM_DISABLED_CAPABILITIES_STRING_ARRAY)
        appendLine("  disabledCapabilities=${disabled?.joinToString(",")?.ifBlank { "<none>" } ?: "<none>"}")
        val packages = bundle.getStringArray(CarrierConfigManager.KEY_CARRIER_VVM_PACKAGE_NAME_STRING_ARRAY)
        appendLine("  carrierVvmApps=${packages?.joinToString(",")?.ifBlank { "<none>" } ?: "<none>"}")
    }

    private fun StringBuilder.appendCredentials(context: Context) {
        appendLine("-- Stored credentials (values redacted) --")
        val store = VvmCredentialsStore(context)
        val subs = store.listProvisionedSubscriptions()
        if (subs.isEmpty()) {
            appendLine("none stored: the carrier never answered the STATUS request")
            return
        }
        for (subId in subs) {
            val credentials = store.load(subId)
            if (credentials == null) {
                appendLine("subId=$subId unreadable")
                continue
            }
            appendLine("subId=$subId state=${credentials.provisioningState.name}")
            appendLine("  usable=${credentials.hasUsableImapCredentials()}")
            appendLine("  returnCode=${credentials.returnCode ?: "<none>"} subscriberType=${credentials.subscriberType ?: "<none>"}")
            appendLine("  imapServer=${credentials.imapServer ?: "<none>"} port=${credentials.imapPort ?: 0}")
            appendLine("  smtpPort=${credentials.smtpPort ?: 0}")
            appendLine("  hasUser=${!credentials.imapUsername.isNullOrBlank()} hasPassword=${!credentials.imapPassword.isNullOrBlank()}")
            appendLine("  hasTui=${!credentials.tuiAccessNumber.isNullOrBlank()} language=${credentials.language ?: "<none>"}")
            appendLine("  maxGreetingS=${credentials.maxGreetingLengthSeconds ?: 0} maxMessageS=${credentials.maxVoicemailLengthSeconds ?: 0}")
            appendLine("  storedAt=${store.storedAtMs(subId) ?: 0}")
        }
    }

    private fun StringBuilder.appendAudioDownload(context: Context) {
        appendLine("-- Audio download on request --")
        val sources = try {
            context.contentResolver.query(
                VoicemailContract.Voicemails.CONTENT_URI,
                arrayOf(VoicemailContract.Voicemails.SOURCE_PACKAGE),
                null,
                null,
                null,
            )?.use { cursor -> buildSet { while (cursor.moveToNext()) cursor.getString(0)?.let(::add) } }.orEmpty()
        } catch (e: Exception) {
            appendLine("query failed: ${e.javaClass.simpleName}: ${e.message}")
            return
        }
        val others = sources - context.packageName
        if (others.isEmpty()) {
            appendLine("<no message from another app>")
            return
        }
        others.forEach { appendLine("  $it offersDownload=${VoicemailFetchRequest.isOffered(context, it)}") }
    }

    private fun StringBuilder.appendVoicemails(context: Context) {
        appendLine("-- Voicemail rows (raw, deleted=1 rows are hidden in the app) --")
        val projection = arrayOf(
            VoicemailContract.Voicemails._ID,
            VoicemailContract.Voicemails.NUMBER,
            VoicemailContract.Voicemails.DATE,
            VoicemailContract.Voicemails.DURATION,
            VoicemailContract.Voicemails.IS_READ,
            VoicemailContract.Voicemails.HAS_CONTENT,
            VoicemailContract.Voicemails.SOURCE_PACKAGE,
            VoicemailContract.Voicemails.DELETED,
        )
        try {
            context.contentResolver.query(
                VoicemailContract.Voicemails.CONTENT_URI,
                projection,
                null,
                null,
                "${VoicemailContract.Voicemails.DATE} DESC",
            )?.use { cursor ->
                if (cursor.count == 0) {
                    appendLine("provider readable, 0 rows")
                    return
                }
                appendLine("${cursor.count} row(s)")
                var shown = 0
                while (cursor.moveToNext() && shown < MAX_ROWS) {
                    appendLine(
                        "  id=${cursor.getLong(0)} number=${mask(cursor.getString(1))}" +
                            " date=${cursor.getLong(2)} durationS=${cursor.getLong(3)}" +
                            " read=${cursor.getInt(4)} hasContent=${cursor.getInt(5)}" +
                            " source=${cursor.getString(6)} deleted=${cursor.getInt(7)}"
                    )
                    shown++
                }
            } ?: appendLine("query returned no cursor")
        } catch (e: Exception) {
            appendLine("query failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun StringBuilder.appendStatusRows(context: Context) {
        appendLine("-- Status rows --")
        try {
            context.contentResolver.query(
                VoicemailContract.Status.CONTENT_URI,
                null,
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.count == 0) {
                    appendLine("no status row")
                    return
                }
                while (cursor.moveToNext()) {
                    val source = cursor.columnValue(VoicemailContract.Status.SOURCE_PACKAGE)
                    val config = configurationStateLabel(cursor.columnInt(VoicemailContract.Status.CONFIGURATION_STATE))
                    val data = dataChannelLabel(cursor.columnInt(VoicemailContract.Status.DATA_CHANNEL_STATE))
                    val notif = notificationChannelLabel(cursor.columnInt(VoicemailContract.Status.NOTIFICATION_CHANNEL_STATE))
                    appendLine("  source=$source config=$config data=$data notif=$notif")
                }
            } ?: appendLine("query returned no cursor")
        } catch (e: Exception) {
            appendLine("query failed: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private class Probe(
        val name: String,
        val tls: Boolean,
        val firstLine: String? = null,
    )

    private val ENCRYPTED_MAILBOX_PROBES = listOf(
        Probe("tls", tls = true),
        Probe("plain-command", tls = false, firstLine = "a1 CAPABILITY"),
    )

    private fun connectionSteps(context: Context, credentials: OmtpStatusMessage, useImaps: Boolean): String {
        val server = credentials.imapServer ?: return "no server"
        val port = credentials.imapPort ?: return "no port"
        if (!useImaps) return connectionSteps(server, port, Probe("plain", tls = false))
        val connectivity = context.getSystemService(ConnectivityManager::class.java)
        val network = connectivity?.boundNetworkForProcess ?: connectivity?.activeNetwork
        val mtu = network?.let { connectivity.getLinkProperties(it)?.mtu }?.takeIf { it > 0 }
        return "network mtu=${mtu ?: "<default>"}\n    " +
            ENCRYPTED_MAILBOX_PROBES.joinToString("\n    ") { "${it.name}: ${connectionSteps(server, port, it)}" }
    }

    private fun connectionSteps(server: String, port: Int, probe: Probe): String {
        val steps = mutableListOf<String>()
        val startedAt = SystemClock.elapsedRealtime()
        fun step(what: String) = steps.add("$what (${SystemClock.elapsedRealtime() - startedAt}ms)")
        try {
            val address = InetAddress.getByName(server)
            step("dns=${address.hostAddress}")
            Socket().use { raw ->
                raw.connect(InetSocketAddress(address, port), STEP_TIMEOUT_MS)
                raw.soTimeout = PROBE_READ_TIMEOUT_MS
                step("tcp=ok")
                val socket = if (probe.tls) {
                    val tls = (SSLSocketFactory.getDefault() as SSLSocketFactory)
                        .createSocket(raw, server, port, true) as SSLSocket
                    tls.startHandshake()
                    step("tls=${tls.session.protocol} ${tls.session.cipherSuite}")
                    tls
                } else {
                    raw
                }
                probe.firstLine?.let { line ->
                    socket.getOutputStream().apply { write("$line\r\n".toByteArray()); flush() }
                    step("sent=${line.ifEmpty { "<newline>" }}")
                }
                val answer = socket.getInputStream().bufferedReader().readLine()
                step("answer=${answer?.take(80) ?: "<closed>"}")
            }
        } catch (e: Exception) {
            step("stopped: ${e.javaClass.simpleName}: ${e.message ?: "<no message>"}")
        }
        return steps.joinToString(", ")
    }

    private fun StringBuilder.appendImapCheck(context: Context) {
        appendLine("-- Carrier mailbox connection --")
        val store = VvmCredentialsStore(context)
        val subs = store.listProvisionedSubscriptions()
        if (subs.isEmpty()) {
            appendLine("skipped: no credentials to connect with")
            return
        }
        for (subId in subs) {
            val credentials = store.load(subId)
            if (credentials == null || !credentials.hasUsableImapCredentials()) {
                appendLine("subId=$subId skipped: credentials incomplete")
                continue
            }
            val config = VvmCarrierConfig.read(context, subId)
            var route = if (config.cellularDataRequired) "carrier cellular (pending)" else "default"
            val checked = if (config.cellularDataRequired) {
                VvmNetwork.onCellular(
                    context,
                    subId,
                    onRoute = { taken ->
                        route = when (taken) {
                            VvmNetwork.Route.PINNED -> "carrier cellular"
                            VvmNetwork.Route.FELL_BACK -> "default (carrier cellular unavailable)"
                        }
                    },
                ) { connectionSteps(context, credentials, config.sslEnabled) to VvmImapClient(credentials, config.sslEnabled).inspect() }
            } else {
                connectionSteps(context, credentials, config.sslEnabled) to VvmImapClient(credentials, config.sslEnabled).inspect()
            }
            val (steps, inspection) = checked
            appendLine("subId=$subId route=$route")
            appendLine("  steps:\n    $steps")
            if (config.cellularDataRequired) appendMmsRouteCheck(context, subId, credentials, config.sslEnabled)
            if (!inspection.connected) {
                appendLine("  FAILED over ${inspection.protocol}: ${inspection.error}")
                continue
            }
            appendLine("  OK over ${inspection.protocol}")
            appendLine("  messages=${inspection.messageCount} unread=${inspection.unseenCount}")
            appendLine("  capabilities=${inspection.capabilities.joinToString(",").ifBlank { "<none advertised>" }}")
            appendLine("  newest=${inspection.newestMessageShape ?: "<no message to inspect>"}")
        }
    }

    private fun StringBuilder.appendMmsRouteCheck(context: Context, subId: Int, credentials: OmtpStatusMessage, useImaps: Boolean) {
        var route = "carrier mms (pending)"
        val steps = VvmNetwork.onCellular(
            context,
            subId,
            capability = NetworkCapabilities.NET_CAPABILITY_MMS,
            onRoute = { taken ->
                route = when (taken) {
                    VvmNetwork.Route.PINNED -> "carrier mms"
                    VvmNetwork.Route.FELL_BACK -> "default (carrier mms unavailable)"
                }
            },
        ) { connectionSteps(context, credentials, useImaps) }
        appendLine("  over mms: route=$route")
        appendLine("    $steps")
    }

    private fun configurationStateLabel(value: Int?): String = when (value) {
        null -> "<absent>"
        VoicemailContract.Status.CONFIGURATION_STATE_OK -> "OK"
        VoicemailContract.Status.CONFIGURATION_STATE_NOT_CONFIGURED -> "NOT_CONFIGURED"
        VoicemailContract.Status.CONFIGURATION_STATE_CAN_BE_CONFIGURED -> "CAN_BE_CONFIGURED"
        VoicemailContract.Status.CONFIGURATION_STATE_DISABLED -> "DISABLED"
        else -> "code $value"
    }

    private fun dataChannelLabel(value: Int?): String = when (value) {
        null -> "<absent>"
        VoicemailContract.Status.DATA_CHANNEL_STATE_OK -> "OK"
        VoicemailContract.Status.DATA_CHANNEL_STATE_NO_CONNECTION -> "NO_CONNECTION"
        else -> "code $value"
    }

    private fun notificationChannelLabel(value: Int?): String = when (value) {
        null -> "<absent>"
        VoicemailContract.Status.NOTIFICATION_CHANNEL_STATE_OK -> "OK"
        VoicemailContract.Status.NOTIFICATION_CHANNEL_STATE_NO_CONNECTION -> "NO_CONNECTION"
        VoicemailContract.Status.NOTIFICATION_CHANNEL_STATE_MESSAGE_WAITING -> "MESSAGE_WAITING"
        else -> "code $value"
    }

    private fun android.database.Cursor.columnValue(column: String): String {
        val index = getColumnIndex(column)
        return if (index < 0) "<absent>" else runCatching { getString(index) }.getOrNull() ?: "<null>"
    }

    private fun android.database.Cursor.columnInt(column: String): Int? {
        val index = getColumnIndex(column)
        if (index < 0) return null
        return runCatching { if (isNull(index)) null else getInt(index) }.getOrNull()
    }

    private fun granted(context: Context, permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun groupIdLevel1(context: Context, subscriptionId: Int): String {
        return try {
            context.getSystemService(TelephonyManager::class.java)
                ?.createForSubscriptionId(subscriptionId)
                ?.groupIdLevel1
                ?.takeIf { it.isNotBlank() }
                ?: "<none>"
        } catch (_: Exception) {
            "<unreadable>"
        }
    }

    private fun appVersion(context: Context): String {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
            "${info.versionName} ($code)"
        } catch (_: Exception) {
            "<unknown>"
        }
    }

    private fun mask(raw: String?): String {
        if (raw.isNullOrBlank()) return "<none>"
        val digitCount = raw.count { it.isDigit() }
        if (digitCount <= 4) return raw.map { if (it.isDigit()) '*' else it }.joinToString("")
        var seen = 0
        return raw.map { c ->
            if (!c.isDigit()) {
                c
            } else {
                seen++
                if (seen <= 2 || seen > digitCount - 2) c else '*'
            }
        }.joinToString("")
    }

    private const val MAX_ROWS = 25
    private const val STEP_TIMEOUT_MS = 15_000
    private const val PROBE_READ_TIMEOUT_MS = 10_000
}
