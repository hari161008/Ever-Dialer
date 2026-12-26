package com.ghostmode.app.automation

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.core.content.ContextCompat
import com.ghostmode.app.appGraph
import com.ghostmode.app.service.WorkProfileService

/**
 * Turns the mode on while the work profile is paused and off when it resumes (#23). Off by default:
 * until it is enabled in Settings every broadcast is ignored.
 *
 * The broadcast only says that the profile changed; the current state is read again instead, so a
 * late or repeated broadcast does no harm. Android delivers pausing and resuming only to receivers
 * registered at run time, see [register]; the manifest entry only handles the boot broadcast, which
 * starts the service and catches a profile that stayed paused over a restart.
 *
 * [WorkProfileService] keeps the app running so that the registered receiver is always there.
 */
class WorkProfileReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        Log.d(TAG, "Received ${intent.action}")
        val graph = context.appGraph
        if (!graph.state.workProfileTriggerEnabled.value) return
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) WorkProfileService.update(context)
        val pendingResult = goAsync()
        graph.actions.launch {
            try {
                syncWithWorkProfile()
            } catch (error: Exception) {
                Log.e(TAG, "Handling ${intent.action} failed", error)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private const val TAG = "GhostWorkProfile"

        /** Listens for the profile being paused or resumed until the returned receiver is unregistered. */
        fun register(context: Context): WorkProfileReceiver {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
                addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            }
            return WorkProfileReceiver().also {
                ContextCompat.registerReceiver(context, it, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            }
        }

        private val ACTIONS = setOf(
            Intent.ACTION_MANAGED_PROFILE_AVAILABLE,
            Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE,
            Intent.ACTION_BOOT_COMPLETED
        )
    }
}
