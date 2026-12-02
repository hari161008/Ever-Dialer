package com.coolappstore.everdialer.by.svhp.controller.sip

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.modal.data.SipAccount
import com.coolappstore.everdialer.by.svhp.modal.data.SipTransport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.linphone.core.Account
import org.linphone.core.AudioDevice
import org.linphone.core.Call
import org.linphone.core.Core
import org.linphone.core.CoreListenerStub
import org.linphone.core.Factory
import org.linphone.core.Reason
import org.linphone.core.RegistrationState
import org.linphone.core.TransportType
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages the Linphone SIP/RTP [Core] lifecycle, account registration, network handover,
 * and active SIP [Call] instances bridged to [SipConnectionService].
 */
class SipManager(
    private val context: Context,
    private val prefs: PreferenceManager
) {
    interface CallStateCallback {
        fun onSipCallStateChanged(state: Call.State, message: String)
    }

    private val appContext = context.applicationContext

    init {
        isInstanceCreated = true
    }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val lock = Any()

    private var core: Core? = null
    private var iterateRunnable: Runnable? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val _registrationStates = MutableStateFlow<Map<String, RegistrationState>>(emptyMap())
    val registrationStates: StateFlow<Map<String, RegistrationState>> = _registrationStates.asStateFlow()

    /** Active Linphone calls keyed by Telecom call ID. */
    val activeSdkCalls = ConcurrentHashMap<String, Call>()
    private val telecomIdByCall = ConcurrentHashMap<Call, String>()
    private val connectionCallbacks = ConcurrentHashMap<String, CallStateCallback>()
    private val accountIdByLinphoneAccount = ConcurrentHashMap<Account, String>()
    private val linphoneAccountById = ConcurrentHashMap<String, Account>()

    private val coreListener = object : CoreListenerStub() {
        override fun onAccountRegistrationStateChanged(
            core: Core,
            account: Account,
            state: RegistrationState,
            message: String
        ) {
            val accountId = account.params.idkey ?: accountIdByLinphoneAccount[account] ?: return
            Log.d(TAG, "Account $accountId registration -> $state ($message)")
            val updated = _registrationStates.value.toMutableMap()
            updated[accountId] = state
            _registrationStates.value = updated
        }

        override fun onCallStateChanged(
            core: Core,
            call: Call,
            state: Call.State,
            message: String
        ) {
            Log.d(TAG, "SIP call state -> $state ($message)")
            if (state == Call.State.IncomingReceived) {
                handleIncomingCall(call)
                return
            }

            val telecomCallId = telecomIdByCall[call] ?: return
            connectionCallbacks[telecomCallId]?.onSipCallStateChanged(state, message)

            if (state == Call.State.End || state == Call.State.Error || state == Call.State.Released) {
                activeSdkCalls.remove(telecomCallId)
                telecomIdByCall.remove(call)
                connectionCallbacks.remove(telecomCallId)
                if (activeSdkCalls.isEmpty() && !prefs.isSipIncomingCallsEnabled()) {
                    stopCore()
                    _registrationStates.value = emptyMap()
                }
            }
        }
    }

    /**
     * Ensures the Linphone [Core] is started when enabled accounts exist and incoming SIP calls
     * are enabled, or stops it when idle/disabled to save battery.
     */
    fun syncAccounts(accounts: List<SipAccount> = prefs.getSipAccounts()) {
        val enabledAccounts = accounts.filter { it.enabled && it.username.isNotBlank() && it.domain.isNotBlank() }
        val incomingEnabled = prefs.isSipIncomingCallsEnabled()
        if (enabledAccounts.isEmpty() || (!incomingEnabled && activeSdkCalls.isEmpty())) {
            stopCore()
            _registrationStates.value = emptyMap()
            return
        }
        if (!incomingEnabled) {
            return
        }

        mainHandler.post {
            synchronized(lock) {
                val activeCore = ensureCoreStartedLocked() ?: return@synchronized
                applyAccountsToCoreLocked(activeCore, enabledAccounts)
            }
        }
    }

    fun registerConnectionCallback(telecomCallId: String, callback: CallStateCallback) {
        connectionCallbacks[telecomCallId] = callback
    }

    fun unregisterConnectionCallback(telecomCallId: String) {
        connectionCallbacks.remove(telecomCallId)
    }

    fun getCall(telecomCallId: String): Call? = activeSdkCalls[telecomCallId]

    fun setMicEnabled(enabled: Boolean) {
        mainHandler.post {
            try {
                core?.isMicEnabled = enabled
            } catch (_: Throwable) {}
        }
    }

    fun setAudioRoute(route: Int) {
        mainHandler.post {
            val activeCore = core ?: return@post
            try {
                val devices = activeCore.audioDevices
                val targetType = when (route) {
                    android.telecom.CallAudioState.ROUTE_SPEAKER -> AudioDevice.Type.Speaker
                    android.telecom.CallAudioState.ROUTE_BLUETOOTH -> AudioDevice.Type.Bluetooth
                    android.telecom.CallAudioState.ROUTE_WIRED_HEADSET -> AudioDevice.Type.Headset
                    else -> AudioDevice.Type.Earpiece
                }
                val match = devices.firstOrNull {
                    it.type == targetType && (it.capabilities == AudioDevice.Capabilities.CapabilityPlay ||
                        it.capabilities == AudioDevice.Capabilities.CapabilityAll)
                } ?: devices.firstOrNull { it.type == targetType }
                if (match != null) {
                    activeCore.currentCall?.outputAudioDevice = match
                    activeCore.outputAudioDevice = match
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to switch SIP audio route: ${t.message}")
            }
        }
    }

    fun placeOutgoingSipCall(accountId: String, target: String, telecomCallId: String): Call? {
        val accounts = prefs.getSipAccounts()
        val sipAccount = accounts.firstOrNull { it.id == accountId && it.enabled } ?: return null

        synchronized(lock) {
            val activeCore = ensureCoreStartedLocked() ?: return null
            if (!linphoneAccountById.containsKey(accountId)) {
                applyAccountsToCoreLocked(activeCore, accounts.filter { it.enabled })
            }
            val linphoneAccount = linphoneAccountById[accountId]

            val cleanedTarget = target.trim().removePrefix("sip:").removePrefix("SIP:")
            val sipUri = if (cleanedTarget.contains("@")) {
                "sip:$cleanedTarget"
            } else {
                "sip:$cleanedTarget@${sipAccount.domain}"
            }

            val remoteAddress = activeCore.interpretUrl(sipUri)
                ?: Factory.instance().createAddress(sipUri)
            if (remoteAddress == null) {
                if (activeSdkCalls.isEmpty() && !prefs.isSipIncomingCallsEnabled()) stopCore()
                return null
            }

            val params = activeCore.createCallParams(null)?.apply {
                if (linphoneAccount != null) {
                    account = linphoneAccount
                }
            }

            val call = if (params != null) {
                activeCore.inviteAddressWithParams(remoteAddress, params)
            } else {
                activeCore.inviteAddress(remoteAddress)
            }
            if (call == null) {
                if (activeSdkCalls.isEmpty() && !prefs.isSipIncomingCallsEnabled()) stopCore()
                return null
            }

            activeSdkCalls[telecomCallId] = call
            telecomIdByCall[call] = telecomCallId
            return call
        }
    }

    private fun handleIncomingCall(call: Call) {
        if (!prefs.isSipIncomingCallsEnabled()) {
            try {
                call.decline(Reason.Declined)
            } catch (_: Throwable) {}
            return
        }

        val matchedAccount = call.params?.account
        val accountId = matchedAccount?.params?.idkey
            ?: matchedAccount?.let { accountIdByLinphoneAccount[it] }
            ?: prefs.getSipAccounts().firstOrNull { it.enabled }?.id
            ?: return

        val telecomCallId = UUID.randomUUID().toString()
        activeSdkCalls[telecomCallId] = call
        telecomIdByCall[call] = telecomCallId

        val remoteAddress = call.remoteAddress
        val remoteUri = remoteAddress?.asStringUriOnly().orEmpty()
        val displayName = remoteAddress?.displayName?.takeIf { it.isNotBlank() }
            ?: remoteAddress?.username?.takeIf { it.isNotBlank() }
            ?: remoteUri.ifBlank { "SIP Call" }

        SipConnectionService.reportIncomingCall(
            context = appContext,
            accountId = accountId,
            telecomCallId = telecomCallId,
            remoteUri = remoteUri,
            displayName = displayName
        )
    }

    private fun ensureCoreStartedLocked(): Core? {
        core?.let { return it }
        return try {
            val factory = Factory.instance()
            val newCore = factory.createCore(null, null, appContext)
            newCore.addListener(coreListener)
            newCore.isAutoIterateEnabled = false
            newCore.start()
            core = newCore
            startIterateLoop()
            registerNetworkCallback()
            newCore
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to start Linphone Core", t)
            null
        }
    }

    private fun applyAccountsToCoreLocked(activeCore: Core, enabledAccounts: List<SipAccount>) {
        activeCore.clearAccounts()
        activeCore.clearAllAuthInfo()
        accountIdByLinphoneAccount.clear()
        linphoneAccountById.clear()

        val newStates = mutableMapOf<String, RegistrationState>()
        val factory = Factory.instance()

        for (sip in enabledAccounts) {
            try {
                val authInfo = factory.createAuthInfo(
                    sip.username,
                    null,
                    sip.password,
                    null,
                    null,
                    sip.domain
                )
                activeCore.addAuthInfo(authInfo)

                val identity = factory.createAddress("sip:${sip.username}@${sip.domain}")
                val serverAddress = factory.createAddress("sip:${sip.domain}:${sip.port}")
                if (identity == null || serverAddress == null) {
                    newStates[sip.id] = RegistrationState.Failed
                    continue
                }

                serverAddress.transport = when (sip.transport) {
                    SipTransport.UDP -> TransportType.Udp
                    SipTransport.TCP -> TransportType.Tcp
                    SipTransport.TLS -> TransportType.Tls
                }

                val registerEnabled = prefs.isSipIncomingCallsEnabled()
                val params = activeCore.createAccountParams().apply {
                    identityAddress = identity
                    this.serverAddress = serverAddress
                    isRegisterEnabled = registerEnabled
                    idkey = sip.id
                    val proxy = sip.outboundProxy?.trim()
                    if (!proxy.isNullOrEmpty()) {
                        val proxyUri = if (proxy.startsWith("sip:", ignoreCase = true)) proxy else "sip:$proxy"
                        val proxyAddr = factory.createAddress(proxyUri)
                        if (proxyAddr != null) {
                            routesAddresses = arrayOf(proxyAddr)
                            isOutboundProxyEnabled = true
                        }
                    }
                }

                val account = activeCore.createAccount(params)
                activeCore.addAccount(account)
                if (sip.isDefaultForSipUri || activeCore.defaultAccount == null) {
                    activeCore.defaultAccount = account
                }
                accountIdByLinphoneAccount[account] = sip.id
                linphoneAccountById[sip.id] = account
                newStates[sip.id] = RegistrationState.Progress
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to configure SIP account ${sip.id}: ${t.message}")
                newStates[sip.id] = RegistrationState.Failed
            }
        }
        _registrationStates.value = newStates
    }

    private fun startIterateLoop() {
        if (iterateRunnable != null) return
        val runnable = object : Runnable {
            override fun run() {
                try {
                    core?.iterate()
                } catch (_: Throwable) {}
                if (core != null) {
                    mainHandler.postDelayed(this, ITERATE_INTERVAL_MS)
                }
            }
        }
        iterateRunnable = runnable
        mainHandler.post(runnable)
    }

    private fun stopCore() {
        mainHandler.post {
            synchronized(lock) {
                iterateRunnable?.let { mainHandler.removeCallbacks(it) }
                iterateRunnable = null
                unregisterNetworkCallback()
                try {
                    core?.removeListener(coreListener)
                    core?.stop()
                } catch (_: Throwable) {}
                core = null
                accountIdByLinphoneAccount.clear()
                linphoneAccountById.clear()
            }
        }
    }

    private fun registerNetworkCallback() {
        if (networkCallback != null) return
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                mainHandler.post {
                    try {
                        core?.isNetworkReachable = true
                        core?.refreshRegisters()
                    } catch (_: Throwable) {}
                }
            }

            override fun onLost(network: Network) {
                mainHandler.post {
                    try {
                        val active = cm.activeNetwork != null
                        core?.isNetworkReachable = active
                    } catch (_: Throwable) {}
                }
            }
        }
        try {
            cm.registerNetworkCallback(request, callback)
            networkCallback = callback
        } catch (_: Throwable) {}
    }

    private fun unregisterNetworkCallback() {
        val cb = networkCallback ?: return
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        try {
            cm.unregisterNetworkCallback(cb)
        } catch (_: Throwable) {}
        networkCallback = null
    }

    companion object {
        private const val TAG = "SipManager"
        private const val ITERATE_INTERVAL_MS = 20L
        @Volatile
        var isInstanceCreated = false
            private set
    }
}
