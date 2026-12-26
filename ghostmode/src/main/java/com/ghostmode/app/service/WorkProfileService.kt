package com.ghostmode.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.ghostmode.app.MainActivity
import com.ghostmode.app.R
import com.ghostmode.app.appGraph
import com.ghostmode.app.automation.WorkProfileReceiver
import com.ghostmode.app.system.WorkProfile

/**
 * Keeps the app alive in the background while "Follow the work profile" is on (#23). Android only
 * delivers the pause and resume broadcasts to a receiver registered by a running process, and an
 * idle process may be killed at any time, so this service holds the receiver for as long as it runs.
 */
class WorkProfileService : Service() {

    private var receiver: WorkProfileReceiver? = null

    override fun onCreate() {
        super.onCreate()
        receiver = WorkProfileReceiver.register(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel(this)
        try {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification(this),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } catch (error: IllegalStateException) {
            // Android 12+ may refuse it when the system restarts the sticky service from the background.
            // Stop instead of crashing; the next app start or boot starts it again.
            Log.w(TAG, "Could not move the work profile service to the foreground", error)
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        receiver?.let(::unregisterReceiver)
        receiver = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "GhostWorkProfile"
        const val CHANNEL_ID = "ghost_mode_work_profile"
        private const val NOTIFICATION_ID = 1002
        private const val REQUEST_CONTENT = 20

        /**
         * Runs the service while the trigger is enabled and a work profile exists, and stops it otherwise.
         * Safe to call at any time; Android refuses to start it from the background, which is only logged.
         */
        fun update(context: Context) {
            val appContext = context.applicationContext
            val wanted = appContext.appGraph.state.workProfileTriggerEnabled.value && WorkProfile.exists(appContext)
            val intent = Intent(appContext, WorkProfileService::class.java)
            try {
                if (wanted) ContextCompat.startForegroundService(appContext, intent) else appContext.stopService(intent)
            } catch (error: IllegalStateException) {
                Log.w(TAG, "Could not start the work profile service from the background", error)
            }
        }

        private fun notification(context: Context): Notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_ghost)
                .setColor(ContextCompat.getColor(context, R.color.ghost_accent))
                .setContentTitle(context.getString(R.string.notification_work_profile_title))
                .setContentText(context.getString(R.string.notification_work_profile_text))
                .setContentIntent(
                    PendingIntent.getActivity(
                        context,
                        REQUEST_CONTENT,
                        Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                )
                .setOngoing(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_MIN)
                .setCategory(NotificationCompat.CATEGORY_SERVICE)
                .build()

        private fun createChannel(context: Context) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notification_channel_work_profile),
                    NotificationManager.IMPORTANCE_MIN
                ).apply {
                    description = context.getString(R.string.notification_channel_work_profile_desc)
                    setShowBadge(false)
                }
            )
        }
    }
}
