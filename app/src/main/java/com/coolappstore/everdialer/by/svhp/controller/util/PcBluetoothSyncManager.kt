package com.coolappstore.everdialer.by.svhp.controller.util

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothServerSocket
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.ContentProviderOperation
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.telephony.TelephonyManager
import android.util.Base64
import java.io.ByteArrayOutputStream
import android.os.Looper
import android.provider.CallLog
import android.provider.ContactsContract
import android.provider.Telephony
import android.telecom.TelecomManager
import android.util.Log
import androidx.core.content.ContextCompat
import com.coolappstore.everdialer.by.svhp.modal.data.getPhoneTypeLabel
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ICallLogRepository
import com.coolappstore.everdialer.by.svhp.modal.`interface`.IContactsRepository
import com.coolappstore.everdialer.by.svhp.modal.`interface`.ISmsRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.UUID

enum class PcSyncStatus {
    DISABLED,
    CONNECTING,
    CONNECTED,
    SYNCING,
    DISCONNECTED,
    ERROR
}

class PcBluetoothSyncManager(
    private val context: Context,
    private val prefs: PreferenceManager,
    private val contactsRepository: IContactsRepository,
    private val callLogRepository: ICallLogRepository,
    private val smsRepository: ISmsRepository
) {
    companion object {
        private const val TAG = "PcBluetoothSyncManager"
        val EVER_DIALER_SYNC_UUID: UUID = UUID.fromString("fa87c0d0-afac-11de-8a39-0800200c9a66")
        val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        const val RFCOMM_CHANNEL = 4
    }

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var syncJob: Job? = null

    private val _status = MutableStateFlow(PcSyncStatus.DISABLED)
    val status: StateFlow<PcSyncStatus> = _status.asStateFlow()

    private val _connectedDeviceName = MutableStateFlow<String?>(null)
    val connectedDeviceName: StateFlow<String?> = _connectedDeviceName.asStateFlow()

    private val _lastSyncTimestamp = MutableStateFlow<Long?>(null)
    val lastSyncTimestamp: StateFlow<Long?> = _lastSyncTimestamp.asStateFlow()

    @Volatile
    private var activeSocket: BluetoothSocket? = null
    @Volatile
    private var activeWriter: BufferedWriter? = null
    @Volatile
    private var lastKnownContactSyncTimestamp: Long = 0L

    init {
        NoteManager.onNotesChanged = {
            triggerImmediateSync()
        }
        scope.launch {
            prefs.settingsChanged.collect {
                if (_status.value == PcSyncStatus.CONNECTED) {
                    triggerImmediateSync()
                }
            }
        }
        val isEnabled = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_BLUETOOTH_ENABLED, false)
        if (isEnabled) {
            start()
        }
    }

    fun hasBluetoothPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun onBluetoothSyncToggled(enabled: Boolean) {
        prefs.setBoolean(PreferenceManager.KEY_PC_SYNC_BLUETOOTH_ENABLED, enabled)
        if (enabled) {
            com.coolappstore.everdialer.by.svhp.controller.PcSyncService.start(context)
            start()
        } else {
            com.coolappstore.everdialer.by.svhp.controller.PcSyncService.stop(context)
            stop()
        }
    }

    @Synchronized
    fun start() {
        stop()
        _status.value = PcSyncStatus.CONNECTING
        syncJob = scope.launch {
            runSyncLoop()
        }
    }

    @Synchronized
    fun stop() {
        syncJob?.cancel()
        syncJob = null
        closeActiveConnection()
        _status.value = PcSyncStatus.DISABLED
        _connectedDeviceName.value = null
    }

    private fun closeActiveConnection() {
        try {
            activeWriter?.close()
        } catch (_: Exception) {}
        activeWriter = null

        try {
            activeSocket?.close()
        } catch (_: Exception) {}
        activeSocket = null
    }

    fun triggerSyncNow() {
        scope.launch {
            val writer = activeWriter
            val socket = activeSocket
            if (writer != null && socket != null && socket.isConnected) {
                Log.d(TAG, "triggerSyncNow: socket already connected, sending data directly")
                sendSyncData(writer)
            } else {
                Log.d(TAG, "triggerSyncNow: socket not connected, triggering immediate connect")
                start()
            }
        }
    }

    fun triggerImmediateSync() {
        val writer = activeWriter
        val socket = activeSocket
        if (writer != null && socket != null && socket.isConnected) {
            scope.launch(Dispatchers.IO) {
                try {
                    Log.i(TAG, "triggerImmediateSync: pushing fresh data to PC...")
                    sendSyncData(writer)
                } catch (e: Exception) {
                    Log.w(TAG, "triggerImmediateSync error: ${e.message}")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun runSyncLoop() {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = bluetoothManager?.adapter

        if (adapter == null || !adapter.isEnabled) {
            Log.w(TAG, "Bluetooth adapter unavailable or disabled")
            _status.value = PcSyncStatus.ERROR
            return
        }

        while (scope.isActive) {
            try {
                if (!hasBluetoothPermission()) {
                    Log.w(TAG, "BLUETOOTH_CONNECT permission not yet granted. Waiting...")
                    _status.value = PcSyncStatus.ERROR
                    delay(3000)
                    continue
                }

                _status.value = PcSyncStatus.CONNECTING

                // 1. Search bonded devices for a paired PC or computer
                val bonded = try {
                    adapter.bondedDevices?.toList() ?: emptyList()
                } catch (e: SecurityException) {
                    Log.e(TAG, "Missing Bluetooth permissions: ${e.message}")
                    _status.value = PcSyncStatus.ERROR
                    delay(3000)
                    continue
                }

                // Filter out audio headsets and watches
                val pcCandidates = bonded.filter { dev ->
                    val major = dev.bluetoothClass?.majorDeviceClass
                    val name = dev.name?.lowercase() ?: ""
                    val isAudioOrWatch = major == BluetoothClass.Device.Major.AUDIO_VIDEO ||
                            major == BluetoothClass.Device.Major.WEARABLE ||
                            name.contains("fireboltt") || name.contains("buds") ||
                            name.contains("headset") || name.contains("watch") ||
                            name.contains("airpods")
                    !isAudioOrWatch
                }.sortedByDescending { dev ->
                    val name = dev.name?.lowercase() ?: ""
                    val isConnected = try {
                        val m = dev.javaClass.getMethod("isConnected")
                        (m.invoke(dev) as? Boolean) == true
                    } catch (_: Exception) {
                        false
                    }

                    var score = 0
                    if (name.contains("fedora") || name.contains("hari")) score += 50
                    if (isConnected) score += 30
                    if (dev.bluetoothClass?.majorDeviceClass == BluetoothClass.Device.Major.COMPUTER) score += 20
                    if (name.contains("pc") || name.contains("laptop") || name.contains("desktop") || name.contains("linux") || name.contains("ubuntu") || name.contains("windows")) score += 15
                    score
                }

                var connected = false
                for (device in pcCandidates) {
                    if (!scope.isActive) break
                    connected = attemptClientConnect(device)
                    if (connected) break
                }

                if (!connected && scope.isActive) {
                    // 2. Also listen as RFCOMM server in case PC connects to mobile
                    listenAsServer(adapter)
                }

                if (scope.isActive) {
                    delay(3000)
                }
            } catch (e: CancellationException) {
                break
            } catch (e: Exception) {
                Log.e(TAG, "Exception in sync loop: ${e.message}", e)
                _status.value = PcSyncStatus.DISCONNECTED
                delay(3000)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun attemptClientConnect(device: BluetoothDevice): Boolean {
        val devName = device.name ?: device.address
        Log.d(TAG, "Attempting client connect to $devName (${device.address})")

        // Strategy A: Direct RFCOMM channel 4 (connects immediately without SDP lookup)
        try {
            val method = device.javaClass.getMethod("createInsecureRfcommSocket", Int::class.javaPrimitiveType)
            val socket = method.invoke(device, RFCOMM_CHANNEL) as BluetoothSocket
            socket.connect()
            if (socket.isConnected) {
                Log.i(TAG, "Successfully connected to $devName on direct RFCOMM channel $RFCOMM_CHANNEL")
                handleConnection(socket, devName)
                return true
            }
        } catch (e: Exception) {
            Log.d(TAG, "Direct channel $RFCOMM_CHANNEL connect to $devName failed: ${e.message}")
        }

        // Strategy B: SDP Ever Dialer UUID
        try {
            val socket = device.createInsecureRfcommSocketToServiceRecord(EVER_DIALER_SYNC_UUID)
            socket.connect()
            if (socket.isConnected) {
                Log.i(TAG, "Successfully connected to $devName with UUID $EVER_DIALER_SYNC_UUID")
                handleConnection(socket, devName)
                return true
            }
        } catch (e: Exception) {
            Log.d(TAG, "SDP connect to $devName via $EVER_DIALER_SYNC_UUID failed: ${e.message}")
        }

        // Strategy C: SDP SPP UUID
        try {
            val socket = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            if (socket.isConnected) {
                Log.i(TAG, "Successfully connected to $devName with UUID $SPP_UUID")
                handleConnection(socket, devName)
                return true
            }
        } catch (e: Exception) {
            Log.d(TAG, "SDP connect to $devName via $SPP_UUID failed: ${e.message}")
        }

        return false
    }

    @SuppressLint("MissingPermission")
    private suspend fun listenAsServer(adapter: BluetoothAdapter) {
        var serverSocket: BluetoothServerSocket? = null
        try {
            Log.d(TAG, "Opening RFCOMM server socket with UUID $EVER_DIALER_SYNC_UUID")
            serverSocket = adapter.listenUsingInsecureRfcommWithServiceRecord(
                "EverDialerSync",
                EVER_DIALER_SYNC_UUID
            )

            val timeoutJob = scope.launch {
                delay(3000)
                try { serverSocket?.close() } catch (_: Exception) {}
            }

            val clientSocket = try {
                withContext(Dispatchers.IO) {
                    serverSocket.accept()
                }
            } catch (e: Exception) {
                null
            } finally {
                timeoutJob.cancel()
            }

            if (clientSocket != null) {
                val clientDevName = clientSocket.remoteDevice?.name ?: "Ever Dialer PC"
                Log.i(TAG, "Accepted incoming connection from $clientDevName")
                handleConnection(clientSocket, clientDevName)
            }
        } catch (e: Exception) {
            Log.d(TAG, "Server socket listen note: ${e.message}")
        } finally {
            try {
                serverSocket?.close()
            } catch (_: Exception) {}
        }
    }

    private fun computeCallLogFingerprint(): String {
        if (!DefaultDialerManager.isCallLogAccessAllowed(context) ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED
        ) return "none"
        return try {
            context.contentResolver.query(
                CallLog.Calls.CONTENT_URI,
                arrayOf(CallLog.Calls._ID, CallLog.Calls.DATE),
                null, null,
                "${CallLog.Calls.DATE} DESC LIMIT 1"
            )?.use { c ->
                if (c.moveToFirst()) "${c.getLong(0)}-${c.getLong(1)}" else "empty"
            } ?: "none"
        } catch (_: Exception) { "error" }
    }

    private fun computeSmsFingerprint(): String {
        if (!DefaultSmsManager.isSmsAccessAllowed(context) ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED
        ) return ""
        val sb = StringBuilder()
        try {
            context.contentResolver.query(
                Telephony.Sms.CONTENT_URI,
                arrayOf(Telephony.Sms._ID, Telephony.Sms.DATE, Telephony.Sms.READ),
                null, null,
                "${Telephony.Sms._ID} DESC LIMIT 1"
            )?.use { c ->
                if (c.moveToFirst()) {
                    sb.append(c.getLong(0)).append("-").append(c.getLong(1)).append("-").append(c.getInt(2)).append(";")
                }
            }
        } catch (_: Exception) {}
        try {
            context.contentResolver.query(
                Uri.parse("content://mms-sms/conversations"),
                arrayOf("date", "snippet"),
                null, null,
                "date DESC LIMIT 1"
            )?.use { c ->
                if (c.moveToFirst()) {
                    sb.append(c.getLong(0)).append("-").append(c.getString(1)?.hashCode() ?: 0)
                }
            }
        } catch (_: Exception) {}
        return sb.toString()
    }

    private fun computeContactsFingerprint(): String {
        val sb = StringBuilder()
        try {
            context.contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(
                    ContactsContract.Contacts._ID,
                    ContactsContract.Contacts.STARRED,
                    ContactsContract.Contacts.PHOTO_ID,
                    ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP
                ),
                null, null,
                "${ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP} DESC LIMIT 1"
            )?.use { c ->
                if (c.moveToFirst()) {
                    val sIdx = c.getColumnIndex(ContactsContract.Contacts.STARRED)
                    val pIdx = c.getColumnIndex(ContactsContract.Contacts.PHOTO_ID)
                    val tIdx = c.getColumnIndex(ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP)
                    if (sIdx >= 0) sb.append(c.getInt(sIdx)).append(",")
                    if (pIdx >= 0) sb.append(c.getLong(pIdx)).append(",")
                    if (tIdx >= 0) sb.append(c.getLong(tIdx)).append(";")
                }
            }
        } catch (_: Exception) {}
        try {
            context.contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(ContactsContract.Contacts._ID),
                null, null, null
            )?.use { c ->
                sb.append("cnt:").append(c.count).append(";")
            }
        } catch (_: Exception) {}
        try {
            context.contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(ContactsContract.Contacts._ID),
                "${ContactsContract.Contacts.STARRED} = 1",
                null, null
            )?.use { c ->
                sb.append("fav:").append(c.count)
            }
        } catch (_: Exception) {}
        return sb.toString()
    }

    private fun computeNotesFingerprint(): String {
        return try {
            val notes = NoteManager.getNotesDir(context).listFiles() ?: emptyArray()
            val maxMod = notes.maxOfOrNull { it.lastModified() } ?: 0L
            "${notes.size}-$maxMod"
        } catch (_: Exception) { "none" }
    }

    private fun computeSettingsFingerprint(): String {
        val sb = StringBuilder()
        sb.append(prefs.getBoolean(PreferenceManager.KEY_CONFIRM_PLACING_CALL, false))
        sb.append(";").append(prefs.getString(PreferenceManager.KEY_PINNED_SMS_MESSAGES, ""))
        sb.append(";").append(prefs.getString(PreferenceManager.KEY_STARRED_SMS_MESSAGES, ""))
        sb.append(";").append(prefs.getString(PreferenceManager.KEY_PINNED_SMS_THREADS, ""))
        try {
            val cg = prefs.getContactGroups()
            val hiddenCg = prefs.getHiddenContactGroupIds()
            sb.append(";cgroups:").append(cg.size).append("-").append(hiddenCg.size)
        } catch (_: Exception) {}
        return sb.toString()
    }

    private fun computeStateFingerprint(): String {
        return "${computeCallLogFingerprint()}|${computeContactsFingerprint()}|${computeSmsFingerprint()}|${computeNotesFingerprint()}|${computeSettingsFingerprint()}"
    }

    private suspend fun handleConnection(socket: BluetoothSocket, deviceName: String) {
        activeSocket = socket
        _connectedDeviceName.value = deviceName
        _status.value = PcSyncStatus.CONNECTED

        val writer = BufferedWriter(OutputStreamWriter(socket.outputStream, Charsets.UTF_8))
        activeWriter = writer

        val reader = BufferedReader(InputStreamReader(socket.inputStream, Charsets.UTF_8))

        var lastCallsFp = computeCallLogFingerprint()
        var lastSmsFp = computeSmsFingerprint()
        var lastContactsFp = computeContactsFingerprint()
        var lastNotesFp = computeNotesFingerprint()
        var lastSettingsFp = computeSettingsFingerprint()
        lastKnownContactSyncTimestamp = System.currentTimeMillis()

        // 1. Send initial settings, calls, sms, notes immediately upon connection
        sendSettings(writer)
        sendCallLogs(writer)
        sendSms(writer)
        sendNotes(writer)

        // 2. Set up ContentObserver for real-time changes (calls, contacts, SMS)
        val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
            private var lastTrigger = 0L
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                val now = System.currentTimeMillis()
                if (now - lastTrigger > 50) {
                    lastTrigger = now
                    scope.launch(Dispatchers.IO) {
                        delay(100)
                        val newCallsFp = computeCallLogFingerprint()
                        if (newCallsFp != lastCallsFp) {
                            lastCallsFp = newCallsFp
                            Log.i(TAG, "ContentObserver: Call log change detected, syncing calls...")
                            sendCallLogs(writer)
                        }

                        val newSmsFp = computeSmsFingerprint()
                        if (newSmsFp != lastSmsFp) {
                            lastSmsFp = newSmsFp
                            Log.i(TAG, "ContentObserver: SMS change detected, syncing sms...")
                            sendSms(writer)
                        }

                        val newContactsFp = computeContactsFingerprint()
                        if (newContactsFp != lastContactsFp) {
                            lastContactsFp = newContactsFp
                            Log.i(TAG, "ContentObserver: Contact change detected, syncing contacts delta...")
                            sendContactsDelta(writer, lastKnownContactSyncTimestamp)
                            lastKnownContactSyncTimestamp = System.currentTimeMillis()
                        }
                    }
                }
            }
        }

        try {
            if (DefaultDialerManager.isCallLogAccessAllowed(context)) {
                context.contentResolver.registerContentObserver(CallLog.Calls.CONTENT_URI, true, contentObserver)
            }
            context.contentResolver.registerContentObserver(ContactsContract.Contacts.CONTENT_URI, true, contentObserver)
            if (DefaultSmsManager.isSmsAccessAllowed(context)) {
                context.contentResolver.registerContentObserver(Telephony.Sms.CONTENT_URI, true, contentObserver)
                context.contentResolver.registerContentObserver(Telephony.Sms.Inbox.CONTENT_URI, true, contentObserver)
                context.contentResolver.registerContentObserver(Uri.parse("content://mms-sms/conversations"), true, contentObserver)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to register content observers: ${e.message}")
        }

        val smsReceiver = object : BroadcastReceiver() {
            override fun onReceive(pContext: Context?, intent: Intent?) {
                Log.i(TAG, "Dynamic SMS broadcast received (${intent?.action}), syncing sms...")
                scope.launch(Dispatchers.IO) {
                    val w = activeWriter ?: return@launch
                    sendSms(w)
                }
            }
        }
        val statusReceiver = object : BroadcastReceiver() {
            override fun onReceive(pContext: Context?, intent: Intent?) {
                scope.launch(Dispatchers.IO) {
                    val w = activeWriter ?: return@launch
                    sendTelemetry(w)
                }
            }
        }
        try {
            val filter = IntentFilter().apply {
                addAction(Telephony.Sms.Intents.SMS_RECEIVED_ACTION)
                addAction(Telephony.Sms.Intents.SMS_DELIVER_ACTION)
            }
            ContextCompat.registerReceiver(context, smsReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
        } catch (e: Exception) {
            Log.w(TAG, "Could not register dynamic SMS receiver: ${e.message}")
        }
        try {
            val statusFilter = IntentFilter().apply {
                addAction("android.media.VOLUME_CHANGED_ACTION")
                addAction("android.net.wifi.WIFI_AP_STATE_CHANGED")
            }
            ContextCompat.registerReceiver(context, statusReceiver, statusFilter, ContextCompat.RECEIVER_EXPORTED)
        } catch (e: Exception) {
            Log.w(TAG, "Could not register volume/hotspot receiver: ${e.message}")
        }

        // 3. Periodic change-detector coroutine (runs every 800ms for notes or missed provider events + telemetry)
        var ticks = 0
        var lastTelemFp = ""
        val periodicSyncJob = scope.launch(Dispatchers.IO) {
            while (isActive && socket.isConnected) {
                delay(800)
                if (!socket.isConnected) break

                val newNotesFp = computeNotesFingerprint()
                if (newNotesFp != lastNotesFp) {
                    lastNotesFp = newNotesFp
                    Log.i(TAG, "Periodic check: Note change detected, syncing notes...")
                    sendNotes(writer)
                }

                val newSettingsFp = computeSettingsFingerprint()
                if (newSettingsFp != lastSettingsFp) {
                    lastSettingsFp = newSettingsFp
                    Log.i(TAG, "Periodic check: Settings change detected, syncing settings...")
                    sendSettings(writer)
                }

                ticks++
                if (ticks % 4 == 0) { // Every ~3.2 seconds check if telemetry (battery, wifi, signal) changed
                    val telem = getDeviceTelemetry()
                    val telemFp = telem.toString()
                    if (telemFp != lastTelemFp) {
                        lastTelemFp = telemFp
                        sendTelemetry(writer)
                    }
                }
            }
        }

        // 4. Read incoming commands from Ever Dialer PC
        try {
            while (scope.isActive && socket.isConnected) {
                val line = withContext(Dispatchers.IO) {
                    reader.readLine()
                } ?: break

                Log.d(TAG, "Received command from PC: $line")
                try {
                    val cmdObj = JSONObject(line)
                    val cmd = cmdObj.optString("cmd")
                    when (cmd) {
                        "request_sync" -> {
                            val since = cmdObj.optLong("since", 0L)
                            sendSettings(writer)
                            sendCallLogs(writer)
                            sendSms(writer)
                            sendNotes(writer)
                            if (since > 0L) {
                                sendContactsDelta(writer, since)
                            } else {
                                sendContactsFull(writer)
                            }
                            lastKnownContactSyncTimestamp = System.currentTimeMillis()
                        }
                        "request_contacts" -> {
                            val since = cmdObj.optLong("since", 0L)
                            if (since > 0L) {
                                sendContactsDelta(writer, since)
                            } else {
                                sendContactsFull(writer)
                            }
                            lastKnownContactSyncTimestamp = System.currentTimeMillis()
                        }
                        "get_contact_photo" -> {
                            val contactId = cmdObj.optString("contactId")
                            if (contactId.isNotBlank()) {
                                sendContactPhoto(writer, contactId)
                            }
                        }
                        "request_telemetry" -> {
                            sendTelemetry(writer)
                        }
                        "set_volume" -> {
                            val stream = cmdObj.optString("stream")
                            val level = cmdObj.optInt("level", -1)
                            val streamType = when (stream) {
                                "ring" -> AudioManager.STREAM_RING
                                "notification" -> AudioManager.STREAM_NOTIFICATION
                                "call" -> AudioManager.STREAM_VOICE_CALL
                                "alarm" -> AudioManager.STREAM_ALARM
                                "media" -> AudioManager.STREAM_MUSIC
                                else -> -1
                            }
                            Log.i(TAG, "Executing set_volume stream=$stream ($streamType) level=$level")
                            if (streamType != -1 && level >= 0) {
                                val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
                                try {
                                    audioManager?.setStreamVolume(streamType, level, 0)
                                } catch (e: Exception) {
                                    Log.w(TAG, "Failed to set stream volume for $stream: ${e.message}")
                                }
                                sendTelemetry(writer)
                            }
                        }
                        "make_call" -> {
                            val number = cmdObj.optString("number")
                            val requestedSimSlot = if (cmdObj.has("simSlot")) cmdObj.optInt("simSlot", 0) else 0
                            Log.i(TAG, "Executing make_call for $number (simSlot=$requestedSimSlot) via Ever Dialer")
                            if (number.isNotBlank()) {
                                withContext(Dispatchers.Main) {
                                    val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
                                    val accounts = try { telecomManager?.callCapablePhoneAccounts ?: emptyList() } catch (_: Throwable) { emptyList() }
                                    val handle = if (accounts.isNotEmpty()) {
                                        if (requestedSimSlot in 1..2) {
                                            getPhoneAccountForSimSlot(context, accounts, requestedSimSlot - 1)
                                        } else {
                                            val defaultSim = prefs.getInt(PreferenceManager.KEY_DEFAULT_SIM, prefs.getDefaultSimIndexDefault())
                                            when (defaultSim) {
                                                1 -> getPhoneAccountForSimSlot(context, accounts, 0)
                                                2 -> getPhoneAccountForSimSlot(context, accounts, 1)
                                                else -> getPhoneAccountForSimSlot(context, accounts, 0)
                                            }
                                        }
                                    } else null
                                    makeCall(context, number, accountHandle = handle, skipConfirm = true)
                                }
                            }
                        }
                        "set_contact_sim_choice" -> {
                            val contactKey = cmdObj.optString("contactKey").ifBlank { cmdObj.optString("contactId") }.ifBlank { cmdObj.optString("number") }
                            val choice = cmdObj.optString("choice")
                            Log.i(TAG, "Executing set_contact_sim_choice for $contactKey -> $choice")
                            if (contactKey.isNotBlank() && choice.isNotBlank()) {
                                prefs.setContactSimChoice(contactKey, choice)
                            }
                        }
                        "send_sms" -> {
                            val phone = cmdObj.optString("phone").ifBlank { cmdObj.optString("number") }
                            val text = cmdObj.optString("text").ifBlank { cmdObj.optString("body") }
                            Log.i(TAG, "Executing send_sms via Ever Dialer to $phone: $text")
                            if (phone.isNotBlank() && text.isNotBlank()) {
                                val success = smsRepository.sendSms(phone, text)
                                Log.i(TAG, "send_sms result: $success")
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "toggle_favorite" -> {
                            val contactId = cmdObj.optString("contactId")
                            val isFav = cmdObj.optBoolean("isFavorite", false)
                            Log.i(TAG, "Executing toggle_favorite for contactId $contactId -> $isFav")
                            if (contactId.isNotBlank()) {
                                try {
                                    val values = ContentValues().apply {
                                        put(ContactsContract.Contacts.STARRED, if (isFav) 1 else 0)
                                    }
                                    context.contentResolver.update(
                                        ContactsContract.Contacts.CONTENT_URI,
                                        values,
                                        "${ContactsContract.Contacts._ID} = ?",
                                        arrayOf(contactId)
                                    )
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error toggling favorite for $contactId: ${e.message}")
                                }
                                lastContactsFp = computeContactsFingerprint()
                                sendContactsDelta(writer, lastKnownContactSyncTimestamp - 10000)
                                lastKnownContactSyncTimestamp = System.currentTimeMillis()
                            }
                        }
                        "add_contact" -> {
                            val name = cmdObj.optString("name")
                            val phone = cmdObj.optString("phone").ifBlank { cmdObj.optString("number") }
                            Log.i(TAG, "Executing add_contact name=$name, phone=$phone")
                            if (name.isNotBlank() || phone.isNotBlank()) {
                                try {
                                    val ops = ArrayList<ContentProviderOperation>()
                                    val rawContactInsertIndex = ops.size
                                    ops.add(ContentProviderOperation.newInsert(ContactsContract.RawContacts.CONTENT_URI)
                                        .withValue(ContactsContract.RawContacts.ACCOUNT_TYPE, null)
                                        .withValue(ContactsContract.RawContacts.ACCOUNT_NAME, null)
                                        .build())
                                    if (name.isNotBlank()) {
                                        ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                                            .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawContactInsertIndex)
                                            .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE)
                                            .withValue(ContactsContract.CommonDataKinds.StructuredName.DISPLAY_NAME, name)
                                            .build())
                                    }
                                    if (phone.isNotBlank()) {
                                        ops.add(ContentProviderOperation.newInsert(ContactsContract.Data.CONTENT_URI)
                                            .withValueBackReference(ContactsContract.Data.RAW_CONTACT_ID, rawContactInsertIndex)
                                            .withValue(ContactsContract.Data.MIMETYPE, ContactsContract.CommonDataKinds.Phone.CONTENT_ITEM_TYPE)
                                            .withValue(ContactsContract.CommonDataKinds.Phone.NUMBER, phone)
                                            .withValue(ContactsContract.CommonDataKinds.Phone.TYPE, ContactsContract.CommonDataKinds.Phone.TYPE_MOBILE)
                                            .build())
                                    }
                                    context.contentResolver.applyBatch(ContactsContract.AUTHORITY, ops)
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error adding contact: ${e.message}")
                                }
                                lastContactsFp = computeContactsFingerprint()
                                sendContactsDelta(writer, lastKnownContactSyncTimestamp - 10000)
                                lastKnownContactSyncTimestamp = System.currentTimeMillis()
                            }
                        }
                        "delete_call_log" -> {
                            val id = cmdObj.optString("id")
                            val number = cmdObj.optString("number")
                            Log.i(TAG, "Executing delete_call_log id=$id, number=$number")
                            if (DefaultDialerManager.isCallLogAccessAllowed(context)) {
                                try {
                                    if (id.isNotBlank() && id.toLongOrNull() != null) {
                                        context.contentResolver.delete(
                                            CallLog.Calls.CONTENT_URI,
                                            "${CallLog.Calls._ID} = ?",
                                            arrayOf(id)
                                        )
                                    } else if (number.isNotBlank()) {
                                        context.contentResolver.delete(
                                            CallLog.Calls.CONTENT_URI,
                                            "${CallLog.Calls.NUMBER} = ?",
                                            arrayOf(number)
                                        )
                                    }
                                } catch (e: Exception) {
                                    Log.e(TAG, "Error deleting call log: ${e.message}")
                                }
                            }
                            lastCallsFp = computeCallLogFingerprint()
                            sendCallLogs(writer)
                        }
                        "delete_sms_thread" -> {
                            val threadIdStr = cmdObj.optString("threadId")
                            val threadId = threadIdStr.replace("thread_", "").toLongOrNull()
                            Log.i(TAG, "Executing delete_sms_thread threadId=$threadId")
                            if (threadId != null && threadId > 0) {
                                smsRepository.deleteThread(threadId)
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "mark_sms_read" -> {
                            val threadIdStr = cmdObj.optString("threadId")
                            val threadId = threadIdStr.replace("thread_", "").toLongOrNull()
                            Log.i(TAG, "Executing mark_sms_read threadId=$threadId")
                            if (threadId != null && threadId > 0) {
                                smsRepository.markThreadAsRead(threadId)
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "pin_sms_thread" -> {
                            val threadId = cmdObj.optLong("threadId", -1L).takeIf { it != -1L }
                                ?: cmdObj.optString("threadId").toLongOrNull()
                            val pinned = cmdObj.optBoolean("pinned", true)
                            Log.i(TAG, "Executing pin_sms_thread threadId=$threadId pinned=$pinned")
                            if (threadId != null) {
                                prefs.setSmsThreadPinned(threadId, pinned)
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "pin_sms_message" -> {
                            val messageIdStr = cmdObj.optString("messageId").replace("msg_", "")
                            val messageId = messageIdStr.toLongOrNull()
                            val pinned = cmdObj.optBoolean("pinned", true)
                            Log.i(TAG, "Executing pin_sms_message messageId=$messageId pinned=$pinned")
                            if (messageId != null) {
                                prefs.setSmsMessagePinned(messageId, pinned)
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "star_sms_message" -> {
                            val messageIdStr = cmdObj.optString("messageId").replace("msg_", "")
                            val messageId = messageIdStr.toLongOrNull()
                            val starred = cmdObj.optBoolean("starred", true)
                            Log.i(TAG, "Executing star_sms_message messageId=$messageId starred=$starred")
                            if (messageId != null) {
                                prefs.setSmsMessageStarred(messageId, starred)
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "delete_sms_message" -> {
                            val messageIdStr = cmdObj.optString("messageId").replace("msg_", "")
                            val messageId = messageIdStr.toLongOrNull()
                            val isMms = cmdObj.optBoolean("isMms", false)
                            Log.i(TAG, "Executing delete_sms_message messageId=$messageId isMms=$isMms")
                            if (messageId != null) {
                                smsRepository.deleteMessage(messageId, isMms)
                                lastSmsFp = computeSmsFingerprint()
                                sendSms(writer)
                            }
                        }
                        "block_number" -> {
                            val number = cmdObj.optString("number")
                            Log.i(TAG, "Executing block_number for $number")
                            if (number.isNotBlank()) {
                                BlockedNumbersManager.block(context, prefs, number)
                            }
                        }
                        "add_note" -> {
                            val title = cmdObj.optString("title", "Untitled Note")
                            val content = cmdObj.optString("content", "")
                            NoteManager.writeNote(context, title, "", content)
                            lastNotesFp = computeNotesFingerprint()
                            sendNotes(writer)
                        }
                        "edit_note" -> {
                            val id = cmdObj.optString("id")
                            val title = cmdObj.optString("title", "Untitled Note")
                            val content = cmdObj.optString("content", "")
                            Log.i(TAG, "Executing edit_note id=$id title=$title")
                            if (id.isNotBlank()) {
                                val file = NoteManager.getNotesDir(context).listFiles()
                                    ?.firstOrNull { it.nameWithoutExtension == id }
                                if (file != null) {
                                    file.writeText(content)
                                } else {
                                    NoteManager.writeNote(context, title, "", content)
                                }
                            } else {
                                NoteManager.writeNote(context, title, "", content)
                            }
                            lastNotesFp = computeNotesFingerprint()
                            sendNotes(writer)
                        }
                        "delete_note" -> {
                            val id = cmdObj.optString("id", "")
                            if (id.isNotBlank()) {
                                val file = NoteManager.getNotesDir(context).listFiles()
                                    ?.firstOrNull { it.nameWithoutExtension == id }
                                if (file != null) {
                                    NoteManager.deleteNoteFile(file)
                                }
                            }
                            lastNotesFp = computeNotesFingerprint()
                            sendNotes(writer)
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Error handling command JSON: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Connection lost: ${e.message}")
        } finally {
            try {
                context.unregisterReceiver(smsReceiver)
            } catch (_: Exception) {}
            try {
                context.unregisterReceiver(statusReceiver)
            } catch (_: Exception) {}
            periodicSyncJob.cancel()
            try {
                context.contentResolver.unregisterContentObserver(contentObserver)
            } catch (_: Exception) {}
            closeActiveConnection()
            _status.value = PcSyncStatus.DISCONNECTED
            _connectedDeviceName.value = null
        }
    }

    private val photoCache = java.util.concurrent.ConcurrentHashMap<String, String>()

    private fun loadPhotoBase64(context: Context, photoUriString: String?): String? {
        if (photoUriString.isNullOrBlank()) return null
        photoCache[photoUriString]?.let { return it }

        return try {
            val uri = Uri.parse(photoUriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val originalBitmap = BitmapFactory.decodeStream(stream) ?: return null
                val maxDim = 96
                val width = originalBitmap.width
                val height = originalBitmap.height
                val scaledBitmap = if (width > maxDim || height > maxDim) {
                    val ratio = width.toFloat() / height.toFloat()
                    val (newW, newH) = if (ratio > 1) {
                        Pair(maxDim, (maxDim / ratio).toInt().coerceAtLeast(1))
                    } else {
                        Pair((maxDim * ratio).toInt().coerceAtLeast(1), maxDim)
                    }
                    Bitmap.createScaledBitmap(originalBitmap, newW, newH, true)
                } else {
                    originalBitmap
                }
                val outputStream = ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                val bytes = outputStream.toByteArray()
                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                photoCache[photoUriString] = b64
                b64
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun writePacket(writer: BufferedWriter, type: String, payload: Any) {
        try {
            synchronized(writer) {
                val root = JSONObject().apply {
                    put("type", type)
                    put("payload", payload)
                }
                writer.write(root.toString())
                writer.write("\n")
                writer.flush()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error writing packet $type: ${e.message}")
        }
    }

    private fun serializeContact(c: com.coolappstore.everdialer.by.svhp.modal.data.Contact, includePhoto: Boolean): JSONObject {
        val phone = c.phones.firstOrNull()?.number ?: c.phoneNumbers.firstOrNull() ?: ""
        val syncContactPfp = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACT_PFP, true)
        val pfpBase64 = if (syncContactPfp && includePhoto) loadPhotoBase64(context, c.photoUri) else null

        val phonesJson = JSONArray()
        if (c.phones.isNotEmpty()) {
            for (p in c.phones) {
                phonesJson.put(JSONObject().apply {
                    put("number", p.number)
                    put("type", p.type)
                    put("label", getPhoneTypeLabel(p.type, p.label))
                })
            }
        } else {
            for (num in c.phoneNumbers) {
                phonesJson.put(JSONObject().apply {
                    put("number", num)
                    put("type", 2)
                    put("label", "Mobile")
                })
            }
        }

        val emailsJson = JSONArray()
        for (e in c.emails) emailsJson.put(e)

        val addressesJson = JSONArray()
        for (a in c.addresses) addressesJson.put(a)

        val accountsJson = JSONArray()
        for (acc in c.sourceAccounts) accountsJson.put(acc)

        return JSONObject().apply {
            put("id", c.id)
            put("name", c.name.ifBlank { phone })
            put("phone", phone)
            put("isFavorite", c.isFavorite)
            put("hasPhoto", !c.photoUri.isNullOrBlank())
            put("account", c.sourceAccounts.firstOrNull() ?: "Phone")
            put("simChoice", prefs.getContactSimChoice(c.id, phone))
            if (pfpBase64 != null) {
                put("photoBase64", pfpBase64)
            }
            put("phones", phonesJson)
            put("emails", emailsJson)
            put("addresses", addressesJson)
            put("accounts", accountsJson)
            if (!c.note.isNullOrBlank()) {
                put("note", c.note)
            }
        }
    }

    private fun serializeContactGroups(): JSONArray {
        val contactGroupsArray = JSONArray()
        try {
            val rawLocalGroups = prefs.getContactGroups()
            val sysGroups = runCatching { contactsRepository.getSystemContactGroups() }.getOrDefault(emptyList())
            val localGroupMap = rawLocalGroups.associateBy { it.id }.toMutableMap()
            for (sg in sysGroups) {
                val name = sg.name.trim()
                if (name.isBlank() || name.startsWith("System Group:", ignoreCase = true) ||
                    name.equals("Starred in Android", ignoreCase = true) || name.equals("My Contacts", ignoreCase = true)) {
                    continue
                }
                val existing = localGroupMap[sg.id]
                if (existing == null) {
                    localGroupMap[sg.id] = sg
                } else {
                    localGroupMap[sg.id] = existing.copy(
                        accountType = sg.accountType ?: existing.accountType,
                        accountName = sg.accountName ?: existing.accountName,
                        targetLabel = sg.targetLabel ?: existing.targetLabel,
                        contactIds = if (existing.contactIds.isEmpty() && sg.contactIds.isNotEmpty()) sg.contactIds else existing.contactIds
                    )
                }
            }
            val allGroups = localGroupMap.values.filter { it.name.isNotBlank() }
            val hiddenGroupIds = prefs.getHiddenContactGroupIds()
            for (g in allGroups) {
                if (g.id in hiddenGroupIds) continue
                val gObj = JSONObject().apply {
                    put("id", g.id)
                    put("name", g.name)
                    val ids = JSONArray()
                    for (id in g.contactIds) ids.put(id)
                    put("contactIds", ids)
                    if (g.accountType != null) put("accountType", g.accountType)
                    if (g.accountName != null) put("accountName", g.accountName)
                }
                contactGroupsArray.put(gObj)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error serializing contact groups: ${e.message}")
        }
        return contactGroupsArray
    }

    private fun serializeCallLogs(): JSONArray {
        val callLogsArray = JSONArray()
        val realLogs = try {
            callLogRepository.getCallLogs(limit = 50).take(50)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching call logs: ${e.message}")
            emptyList()
        }

        for (log in realLogs) {
            val lObj = JSONObject().apply {
                put("id", "${log.number}_${log.date}")
                put("name", log.name ?: log.number)
                put("number", log.number)
                put("type", when (log.type) {
                    android.provider.CallLog.Calls.OUTGOING_TYPE -> "outgoing"
                    android.provider.CallLog.Calls.MISSED_TYPE -> "missed"
                    else -> "incoming"
                })
                put("timestamp", log.date)
                put("duration", log.duration)
                put("simSlot", log.simSlot)
                put("count", log.count)
            }
            callLogsArray.put(lObj)
        }
        return callLogsArray
    }

    private suspend fun serializeSms(): JSONObject {
        val smsArray = JSONArray()
        val convs = try {
            smsRepository.getConversations().take(30)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching SMS conversations: ${e.message}")
            emptyList()
        }

        for (conv in convs) {
            val msgs = try {
                smsRepository.getMessagesForThread(conv.threadId).takeLast(25)
            } catch (_: Exception) {
                emptyList()
            }

            val msgsArray = JSONArray()
            for (m in msgs) {
                val mObj = JSONObject().apply {
                    put("id", m.id.toString())
                    put("body", m.body)
                    put("timestamp", m.date)
                    put("isOutgoing", m.isOutgoing)
                    put("isPinned", prefs.isSmsMessagePinned(m.id))
                    put("isStarred", prefs.isSmsMessageStarred(m.id))
                }
                msgsArray.put(mObj)
            }

            val tObj = JSONObject().apply {
                put("id", conv.threadId.toString())
                put("contactName", conv.contactName ?: conv.address)
                put("phone", conv.address)
                put("snippet", conv.snippet)
                put("timestamp", conv.date)
                put("unreadCount", conv.unreadCount)
                put("isPinned", prefs.getPinnedSmsThreads().contains(conv.threadId))
                put("messages", msgsArray)
            }
            smsArray.put(tObj)
        }

        val starredMsgIds = JSONArray(prefs.getStarredSmsMessages().map { it.toString() })
        val pinnedMsgIds = JSONArray(prefs.getPinnedSmsMessages().map { it.toString() })
        val pinnedThreadIds = JSONArray(prefs.getPinnedSmsThreads().map { it.toString() })

        val categories = prefs.getAllSmsCategories()
        val hiddenCategories = prefs.getHiddenSmsCategories()
        val smsCategoriesArray = JSONArray()
        for (c in categories) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("isCustom", c.isCustom)
                put("isVisible", !hiddenCategories.contains(c.id))
                val phones = JSONArray()
                for (p in c.contactPhones) phones.put(p)
                put("contactPhones", phones)
            }
            smsCategoriesArray.put(obj)
        }

        return JSONObject().apply {
            put("smsThreads", smsArray)
            put("starredSmsMessageIds", starredMsgIds)
            put("pinnedSmsMessageIds", pinnedMsgIds)
            put("pinnedSmsThreadIds", pinnedThreadIds)
            put("smsCategories", smsCategoriesArray)
        }
    }

    private fun serializeNotes(): JSONArray {
        val notesArray = JSONArray()
        val realNotes = try {
            NoteManager.getAllNotes(context)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching notes: ${e.message}")
            emptyList()
        }

        for (n in realNotes) {
            val nObj = JSONObject().apply {
                put("id", n.file.nameWithoutExtension)
                put("title", if (n.contactName.isNotBlank() && n.contactName != "Unknown") n.contactName else "Note")
                put("content", n.content)
                put("timestamp", n.lastModified)
            }
            notesArray.put(nObj)
        }
        return notesArray
    }

    private fun serializeSettings(): JSONObject {
        val syncFavorites = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_FAVOURITES, true)
        val syncCallLogs = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CALL_LOGS, true)
        val syncContacts = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACTS, true)
        val syncSms = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_SMS, true)
        val syncNotes = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_NOTES, true)
        val syncContactPfp = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACT_PFP, true)
        val syncDynamicColors = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_DYNAMIC_COLORS, true)
        val confirmPlacingCall = prefs.getBoolean(PreferenceManager.KEY_CONFIRM_PLACING_CALL, false)
        val activeThemeColor = com.coolappstore.everdialer.by.svhp.view.theme.getActiveThemeColor(context, prefs)
        val themeColorHex = if (syncDynamicColors) String.format("#%06X", 0xFFFFFF and activeThemeColor) else null

        val defaultSim = prefs.getInt(PreferenceManager.KEY_DEFAULT_SIM, prefs.getDefaultSimIndexDefault())
        val useSimFromCallLog = prefs.getBoolean(PreferenceManager.KEY_USE_SIM_FROM_CALL_LOG, false) || defaultSim == 3
        val lastUsedSimGlobal = prefs.getInt(PreferenceManager.KEY_LAST_USED_SIM_GLOBAL, 0)
        val sim1ColorInt = prefs.getInt(PreferenceManager.KEY_SIM1_COLOR, PreferenceManager.DEFAULT_SIM1_COLOR)
        val sim2ColorInt = prefs.getInt(PreferenceManager.KEY_SIM2_COLOR, PreferenceManager.DEFAULT_SIM2_COLOR)
        val telecomMgr = context.getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
        val phoneAccounts = try { telecomMgr?.callCapablePhoneAccounts ?: emptyList() } catch (_: Throwable) { emptyList() }
        val activeSimCount = prefs.getActiveSimCount()
        val simAccounts = try { getOrderedSimAccounts(context, phoneAccounts) } catch (_: Throwable) { emptyList<SimAccountInfo>() }
        val simCount = maxOf(activeSimCount, simAccounts.size, phoneAccounts.size).coerceAtLeast(1)

        val sim1Account = simAccounts.firstOrNull { it.slotIndex == 0 } ?: simAccounts.getOrNull(0)
        val sim2Account = simAccounts.firstOrNull { it.slotIndex == 1 } ?: simAccounts.getOrNull(1)

        val sim1Label = sim1Account?.let { it.carrierName ?: it.displayName } ?: "SIM 1"
        val sim2Label = sim2Account?.let { it.carrierName ?: it.displayName } ?: "SIM 2"
        val sim1Number = sim1Account?.number
        val sim2Number = sim2Account?.number

        val enabledFeatures = JSONObject().apply {
            put("favourites", syncFavorites)
            put("callLogs", syncCallLogs)
            put("contacts", syncContacts)
            put("sms", syncSms)
            put("notes", syncNotes)
            put("contactPfp", syncContactPfp)
            put("dynamicColors", syncDynamicColors)
            put("confirmPlacingCall", confirmPlacingCall)
        }

        val callCategories = prefs.getAllCallCategories()
        val hiddenCallCategories = prefs.getHiddenCallCategories()
        val callCategoriesArray = JSONArray()
        for (c in callCategories) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("name", c.name)
                put("isCustom", c.isCustom)
                put("isVisible", !hiddenCallCategories.contains(c.id))
                val phones = JSONArray()
                for (p in c.contactPhones) phones.put(p)
                put("contactPhones", phones)
            }
            callCategoriesArray.put(obj)
        }

        return JSONObject().apply {
            put("enabledFeatures", enabledFeatures)
            put("callCategories", callCategoriesArray)
            put("confirmPlacingCall", confirmPlacingCall)
            put("themeColor", themeColorHex)
            put("syncDynamicColors", syncDynamicColors)
            put("favoritesInList", prefs.getBoolean(PreferenceManager.KEY_FAVORITES_IN_LIST, false))
            put("defaultSim", defaultSim)
            put("useSimFromCallLog", useSimFromCallLog)
            put("lastUsedSimGlobal", lastUsedSimGlobal)
            put("simCount", simCount)
            put("sim1Color", String.format("#%06X", 0xFFFFFF and sim1ColorInt))
            put("sim2Color", String.format("#%06X", 0xFFFFFF and sim2ColorInt))
            put("sim1Label", sim1Label)
            put("sim2Label", sim2Label)
            if (!sim1Number.isNullOrBlank()) put("sim1Number", sim1Number)
            if (!sim2Number.isNullOrBlank()) put("sim2Number", sim2Number)
            put("deviceName", Build.MODEL)
            put("telemetry", getDeviceTelemetry())
            put("timestamp", System.currentTimeMillis())
        }
    }

    private fun getUpdatedContactIds(sinceTimestamp: Long): Set<String> {
        val ids = HashSet<String>()
        try {
            context.contentResolver.query(
                ContactsContract.Contacts.CONTENT_URI,
                arrayOf(ContactsContract.Contacts._ID),
                "${ContactsContract.Contacts.CONTACT_LAST_UPDATED_TIMESTAMP} > ?",
                arrayOf(sinceTimestamp.toString()),
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                while (cursor.moveToNext()) {
                    cursor.getString(idIdx)?.let { ids.add(it) }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error querying updated contacts: ${e.message}")
        }
        return ids
    }

    private fun getDeletedContactIds(sinceTimestamp: Long): List<String> {
        val deleted = ArrayList<String>()
        try {
            context.contentResolver.query(
                ContactsContract.DeletedContacts.CONTENT_URI,
                arrayOf(ContactsContract.DeletedContacts.CONTACT_ID),
                "${ContactsContract.DeletedContacts.CONTACT_DELETED_TIMESTAMP} > ?",
                arrayOf(sinceTimestamp.toString()),
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.DeletedContacts.CONTACT_ID)
                while (cursor.moveToNext()) {
                    cursor.getString(idIdx)?.let { deleted.add(it) }
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "DeletedContacts note: ${e.message}")
        }
        return deleted
    }

    suspend fun sendCallLogs(writer: BufferedWriter) = withContext(Dispatchers.IO) {
        try {
            if (DefaultDialerManager.isCallLogAccessAllowed(context) &&
                prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CALL_LOGS, true)
            ) {
                writePacket(writer, "sync_calls", serializeCallLogs())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendCallLogs: ${e.message}")
        }
    }

    suspend fun sendSms(writer: BufferedWriter) = withContext(Dispatchers.IO) {
        try {
            if (DefaultSmsManager.isSmsAccessAllowed(context) &&
                prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_SMS, true)
            ) {
                writePacket(writer, "sync_sms", serializeSms())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendSms: ${e.message}")
        }
    }

    suspend fun sendNotes(writer: BufferedWriter) = withContext(Dispatchers.IO) {
        try {
            if (prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_NOTES, true)) {
                writePacket(writer, "sync_notes", serializeNotes())
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendNotes: ${e.message}")
        }
    }

    suspend fun sendSettings(writer: BufferedWriter) = withContext(Dispatchers.IO) {
        try {
            writePacket(writer, "sync_settings", serializeSettings())
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendSettings: ${e.message}")
        }
    }

    suspend fun sendContactPhoto(writer: BufferedWriter, contactId: String) = withContext(Dispatchers.IO) {
        try {
            val c = contactsRepository.getContactById(contactId)
            val syncContactPfp = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACT_PFP, true)
            val pfpBase64 = if (syncContactPfp && c != null) loadPhotoBase64(context, c.photoUri) else null

            val obj = JSONObject().apply {
                put("contactId", contactId)
                if (pfpBase64 != null) {
                    put("photoBase64", pfpBase64)
                }
            }
            writePacket(writer, "contact_photo", obj)
            Log.i(TAG, "Sent on-demand photo for contactId=$contactId (hasPhoto=${pfpBase64 != null})")
        } catch (e: Exception) {
            Log.e(TAG, "Error sending contact photo for $contactId: ${e.message}")
        }
    }

    suspend fun sendContactsFull(writer: BufferedWriter, chunkSize: Int = 200) = withContext(Dispatchers.IO) {
        try {
            val syncFavorites = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_FAVOURITES, true)
            val syncContacts = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACTS, true)
            if (!syncContacts && !syncFavorites) return@withContext

            val realContacts = try {
                contactsRepository.getContacts()
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching contacts: ${e.message}")
                emptyList()
            }

            val filtered = if (syncContacts) realContacts else realContacts.filter { it.isFavorite }
            val syncTimestamp = System.currentTimeMillis()
            val contactGroups = serializeContactGroups()

            if (filtered.isEmpty()) {
                val chunkObj = JSONObject().apply {
                    put("chunkIndex", 0)
                    put("totalChunks", 1)
                    put("contacts", JSONArray())
                    put("contactGroups", contactGroups)
                    put("timestamp", syncTimestamp)
                }
                writePacket(writer, "sync_contacts_chunk", chunkObj)
                return@withContext
            }

            val chunks = filtered.chunked(chunkSize)
            for ((idx, chunk) in chunks.withIndex()) {
                val contactsArr = JSONArray()
                for (c in chunk) {
                    contactsArr.put(serializeContact(c, includePhoto = c.isFavorite))
                }
                val chunkObj = JSONObject().apply {
                    put("chunkIndex", idx)
                    put("totalChunks", chunks.size)
                    put("contacts", contactsArr)
                    if (idx == 0) {
                        put("contactGroups", contactGroups)
                    }
                    put("timestamp", syncTimestamp)
                }
                writePacket(writer, "sync_contacts_chunk", chunkObj)
            }
            Log.i(TAG, "Sent ${filtered.size} contacts across ${chunks.size} chunks")
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendContactsFull: ${e.message}")
        }
    }

    suspend fun sendContactsDelta(writer: BufferedWriter, sinceTimestamp: Long) = withContext(Dispatchers.IO) {
        try {
            val syncFavorites = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_FAVOURITES, true)
            val syncContacts = prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_CONTACTS, true)
            if (!syncContacts && !syncFavorites) return@withContext

            if (sinceTimestamp <= 0L) {
                sendContactsFull(writer)
                return@withContext
            }

            val updatedIds = getUpdatedContactIds(sinceTimestamp)
            val deletedIds = getDeletedContactIds(sinceTimestamp)
            val syncTimestamp = System.currentTimeMillis()
            val contactGroups = serializeContactGroups()

            val upsertedArray = JSONArray()
            for (id in updatedIds) {
                val c = contactsRepository.getContactById(id) ?: continue
                if (!syncContacts && !c.isFavorite) continue
                upsertedArray.put(serializeContact(c, includePhoto = c.isFavorite))
            }

            val deletedArray = JSONArray(deletedIds)
            val deltaObj = JSONObject().apply {
                put("timestamp", syncTimestamp)
                put("upserted", upsertedArray)
                put("deletedIds", deletedArray)
                put("contactGroups", contactGroups)
            }
            writePacket(writer, "sync_contacts_delta", deltaObj)
            Log.i(TAG, "Sent contacts delta: ${upsertedArray.length()} upserted, ${deletedArray.length()} deleted")
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendContactsDelta: ${e.message}")
        }
    }

    private suspend fun sendSyncData(writer: BufferedWriter) = withContext(Dispatchers.IO) {
        try {
            _status.value = PcSyncStatus.SYNCING
            sendSettings(writer)
            sendCallLogs(writer)
            sendSms(writer)
            sendNotes(writer)
            sendContactsFull(writer)
            _lastSyncTimestamp.value = System.currentTimeMillis()
            _status.value = PcSyncStatus.CONNECTED
        } catch (e: Exception) {
            Log.e(TAG, "Error in sendSyncData: ${e.message}", e)
            _status.value = PcSyncStatus.ERROR
        }
    }

    private fun isHotspotEnabled(): Boolean {
        return try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return false
            val method = wm.javaClass.getDeclaredMethod("isWifiApEnabled")
            method.isAccessible = true
            method.invoke(wm) as? Boolean ?: false
        } catch (_: Throwable) {
            try {
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager ?: return false
                val method = wm.javaClass.getDeclaredMethod("getWifiApState")
                method.isAccessible = true
                val state = method.invoke(wm) as? Int ?: -1
                state == 13 // WIFI_AP_STATE_ENABLED
            } catch (_: Throwable) {
                false
            }
        }
    }

    private fun getDataNetworkTypeName(): String {
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager ?: return ""
        try {
            val networkType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                tm.dataNetworkType
            } else {
                @Suppress("DEPRECATION")
                tm.networkType
            }
            val typeStr = when (networkType) {
                TelephonyManager.NETWORK_TYPE_NR -> "5G"
                TelephonyManager.NETWORK_TYPE_LTE -> "4G"
                TelephonyManager.NETWORK_TYPE_HSPAP -> "H+"
                TelephonyManager.NETWORK_TYPE_HSPA,
                TelephonyManager.NETWORK_TYPE_HSDPA,
                TelephonyManager.NETWORK_TYPE_HSUPA,
                TelephonyManager.NETWORK_TYPE_UMTS -> "3G"
                TelephonyManager.NETWORK_TYPE_EDGE -> "E"
                TelephonyManager.NETWORK_TYPE_GPRS,
                TelephonyManager.NETWORK_TYPE_CDMA,
                TelephonyManager.NETWORK_TYPE_1xRTT -> "2G"
                else -> {
                    val voiceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        try { tm.voiceNetworkType } catch (_: Throwable) { TelephonyManager.NETWORK_TYPE_UNKNOWN }
                    } else {
                        TelephonyManager.NETWORK_TYPE_UNKNOWN
                    }
                    when (voiceType) {
                        TelephonyManager.NETWORK_TYPE_NR -> "5G"
                        TelephonyManager.NETWORK_TYPE_LTE -> "4G"
                        TelephonyManager.NETWORK_TYPE_HSPAP -> "H+"
                        TelephonyManager.NETWORK_TYPE_HSPA,
                        TelephonyManager.NETWORK_TYPE_HSDPA,
                        TelephonyManager.NETWORK_TYPE_HSUPA,
                        TelephonyManager.NETWORK_TYPE_UMTS -> "3G"
                        TelephonyManager.NETWORK_TYPE_EDGE -> "E"
                        TelephonyManager.NETWORK_TYPE_GPRS -> "2G"
                        else -> ""
                    }
                }
            }
            return typeStr
        } catch (_: Throwable) {
            return ""
        }
    }

    private fun getDeviceTelemetry(): JSONObject {
        val obj = JSONObject()
        try {
            // 1. Battery
            val batteryFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryIntent = context.registerReceiver(null, batteryFilter)
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
            val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
            obj.put("batteryLevel", batteryPct)
            obj.put("isCharging", isCharging)

            // 2. Wi-Fi
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val activeNet = cm?.activeNetwork
            val caps = cm?.getNetworkCapabilities(activeNet)
            val isWifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            if (isWifiConnected) {
                val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                val rssi = wm?.connectionInfo?.rssi ?: -127
                val wifiLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    wm?.calculateSignalLevel(rssi) ?: 4
                } else {
                    @Suppress("DEPRECATION")
                    WifiManager.calculateSignalLevel(rssi, 5)
                }
                obj.put("wifiLevel", wifiLevel.coerceIn(0, 4))
                obj.put("isWifiConnected", true)
            } else {
                obj.put("wifiLevel", -1)
                obj.put("isWifiConnected", false)
            }

            // 3. Cellular Signal
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val cellLevel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                try {
                    tm?.signalStrength?.level ?: -1
                } catch (_: Throwable) { -1 }
            } else {
                -1
            }
            obj.put("cellularLevel", cellLevel.coerceIn(-1, 4))

            // 4. Hotspot & Network Data Type
            obj.put("isHotspotOn", isHotspotEnabled())
            obj.put("dataNetworkType", getDataNetworkTypeName())

            // 5. Volume Streams
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager != null) {
                val volObj = JSONObject().apply {
                    put("ring", JSONObject().apply {
                        put("current", audioManager.getStreamVolume(AudioManager.STREAM_RING))
                        put("max", audioManager.getStreamMaxVolume(AudioManager.STREAM_RING))
                    })
                    put("notification", JSONObject().apply {
                        put("current", audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION))
                        put("max", audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION))
                    })
                    put("call", JSONObject().apply {
                        put("current", audioManager.getStreamVolume(AudioManager.STREAM_VOICE_CALL))
                        put("max", audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL))
                    })
                    put("alarm", JSONObject().apply {
                        put("current", audioManager.getStreamVolume(AudioManager.STREAM_ALARM))
                        put("max", audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM))
                    })
                    put("media", JSONObject().apply {
                        put("current", audioManager.getStreamVolume(AudioManager.STREAM_MUSIC))
                        put("max", audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC))
                    })
                }
                obj.put("volume", volObj)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error gathering telemetry: ${e.message}")
        }
        return obj
    }

    private fun sendTelemetry(writer: BufferedWriter) {
        try {
            val telem = getDeviceTelemetry()
            val root = JSONObject().apply {
                put("type", "telemetry")
                put("payload", telem)
            }
            writer.write(root.toString())
            writer.write("\n")
            writer.flush()
            Log.d(TAG, "Telemetry update sent: $telem")
        } catch (e: Exception) {
            Log.w(TAG, "Error sending telemetry: ${e.message}")
        }
    }
}
