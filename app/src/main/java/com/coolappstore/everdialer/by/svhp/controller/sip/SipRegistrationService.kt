package com.coolappstore.everdialer.by.svhp.controller.sip

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.coolappstore.everdialer.by.svhp.MainActivity
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import org.linphone.core.RegistrationState

/**
 * Foreground keepalive service that keeps Linphone SIP registration active
 * whenever at least one [com.coolappstore.everdialer.by.svhp.modal.data.SipAccount] is enabled.
 */
class SipRegistrationService : Service() {

    companion object {
        private const val TAG = "SipRegistrationService"
        const val CHANNEL_ID = "everdialer_sip_registration_channel"
        const val NOTIFICATION_ID = 9103

        fun syncServiceState(context: Context) {
            val prefs = runCatching { GlobalContext.get().get<PreferenceManager>() }
                .getOrElse { PreferenceManager(context) }
            val accounts = prefs.getSipAccounts()
            val hasEnabled = accounts.any { it.enabled && it.username.isNotBlank() && it.domain.isNotBlank() }
            val incomingEnabled = prefs.isSipIncomingCallsEnabled()

            SipConnectionService.ensureRegistered(context, accounts)
            if (hasEnabled || SipManager.isInstanceCreated) {
                runCatching { GlobalContext.get().get<SipManager>().syncAccounts(accounts) }
            }

            if (hasEnabled && incomingEnabled) {
                start(context)
            } else {
                stop(context)
            }
        }

        fun start(context: Context) {
            val intent = Intent(context, SipRegistrationService::class.java)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to start SipRegistrationService: ${e.message}")
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, SipRegistrationService::class.java))
            } catch (_: Exception) {}
        }
    }

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var sipManager: SipManager? = null
    private var prefs: PreferenceManager? = null
    private var lastNotificationText: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        prefs = runCatching { GlobalContext.get().get<PreferenceManager>() }.getOrNull()
        sipManager = runCatching { GlobalContext.get().get<SipManager>() }.getOrNull()

        val initialNotification = buildNotification("Connecting...")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, initialNotification, ServiceInfo.FOREGROUND_SERVICE_TYPE_PHONE_CALL)
        } else {
            startForeground(NOTIFICATION_ID, initialNotification)
        }

        val accounts = prefs?.getSipAccounts().orEmpty()
        val enabled = accounts.filter { it.enabled && it.username.isNotBlank() && it.domain.isNotBlank() }
        val incomingEnabled = prefs?.isSipIncomingCallsEnabled() ?: true
        if (enabled.isEmpty() || !incomingEnabled) {
            stopSelf()
            return
        }

        SipConnectionService.ensureRegistered(this, accounts)
        sipManager?.syncAccounts(accounts)
        observeRegistrationStates()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val accounts = prefs?.getSipAccounts().orEmpty()
        val enabled = accounts.filter { it.enabled && it.username.isNotBlank() && it.domain.isNotBlank() }
        val incomingEnabled = prefs?.isSipIncomingCallsEnabled() ?: true
        if (enabled.isEmpty() || !incomingEnabled) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun observeRegistrationStates() {
        val manager = sipManager ?: return
        scope.launch {
            manager.registrationStates.collectLatest { states ->
                val accounts = prefs?.getSipAccounts().orEmpty()
                val enabled = accounts.filter { it.enabled && it.username.isNotBlank() && it.domain.isNotBlank() }
                val incomingEnabled = prefs?.isSipIncomingCallsEnabled() ?: true
                if (enabled.isEmpty() || !incomingEnabled) {
                    stopSelf()
                    return@collectLatest
                }

                val registeredAccounts = enabled.filter { states[it.id] == RegistrationState.Ok }
                val hasError = enabled.any { states[it.id] == RegistrationState.Failed }
                val text = when {
                    registeredAccounts.size == 1 -> {
                        val acc = registeredAccounts.first()
                        "SIP: Registered (${acc.username}@${acc.domain})"
                    }
                    registeredAccounts.size > 1 -> {
                        "SIP: ${registeredAccounts.size} accounts registered"
                    }
                    hasError -> "SIP: Registration error"
                    else -> "Connecting..."
                }

                if (text != lastNotificationText) {
                    lastNotificationText = text
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    nm?.notify(NOTIFICATION_ID, buildNotification(text))
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SIP Registration",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Keeps SIP accounts registered for incoming and outgoing calls"
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(contentText: String): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("SIP Calling")
            .setContentText(contentText)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .build()
    }
}
