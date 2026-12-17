/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.integrations.root

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.coolappstore.evercallrecorder.by.svhp.IShellService
import com.coolappstore.evercallrecorder.by.svhp.services.RootShellService
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Manages root (su) privilege checks and binding to [RootShellService] via libsu.
 */
class RootConnectionManager(
    private val context: Context,
    private val onBinderDied: () -> Unit = {}
) {

    companion object {
        private const val TAG = "SCR:RootConnectionManager"
        private const val BIND_TIMEOUT_MS = 15_000L

        /**
         * Non-blocking check using libsu's cached root state.
         * Returns true only if a root shell has already been opened and granted in this process.
         */
        fun hasPermissionCached(): Boolean {
            return runCatching { Shell.isAppGrantedRoot() == true }.getOrDefault(false)
        }

        /**
         * Opens or reuses the global root shell off the main thread and returns whether root was granted.
         * If an earlier cached shell was non-root (e.g. user previously denied), it is closed so a retry succeeds.
         */
        suspend fun checkAndRequestRoot(): Boolean = withContext(Dispatchers.IO) {
            try {
                runCatching {
                    val cached = Shell.getCachedShell()
                    if (cached != null && !cached.isRoot) {
                        cached.close()
                    }
                }
                Shell.getShell().isRoot
            } catch (e: Exception) {
                AppLogger.e(TAG, "Error while requesting root shell", e)
                false
            }
        }
    }

    private var serviceConnection: ServiceConnection? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    /**
     * Ensures root access is granted and binds [RootShellService], returning its [IShellService] proxy.
     *
     * @throws SecurityException if root access is denied or unavailable.
     * @throws IllegalStateException if binding fails or times out.
     */
    suspend fun getShellService(): IShellService {
        if (!checkAndRequestRoot()) {
            throw SecurityException("Root access denied or unavailable")
        }

        return withTimeout(BIND_TIMEOUT_MS) {
            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { continuation ->
                    val connection = object : ServiceConnection {
                        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                            if (binder != null) {
                                val proxy = IShellService.Stub.asInterface(binder)
                                AppLogger.i(TAG, "RootShellService connected successfully")
                                if (continuation.isActive) {
                                    continuation.resume(proxy)
                                }
                            } else {
                                val e = IllegalStateException("RootService returned a null binder")
                                AppLogger.e(TAG, "RootShellService connected with null binder", e)
                                if (continuation.isActive) {
                                    continuation.resumeWithException(e)
                                }
                            }
                        }

                        override fun onServiceDisconnected(name: ComponentName?) {
                            AppLogger.w(TAG, "RootShellService disconnected prematurely")
                            unbind()
                            if (continuation.isActive) {
                                continuation.resumeWithException(
                                    IllegalStateException("RootShellService disconnected prematurely")
                                )
                            } else {
                                onBinderDied()
                            }
                        }
                    }

                    serviceConnection = connection

                    continuation.invokeOnCancellation {
                        unbind()
                    }

                    try {
                        AppLogger.i(TAG, "Binding RootShellService...")
                        RootService.bind(
                            Intent(context.applicationContext, RootShellService::class.java),
                            connection
                        )
                    } catch (e: Exception) {
                        AppLogger.e(TAG, "Failed to bind RootShellService", e)
                        serviceConnection = null
                        if (continuation.isActive) {
                            continuation.resumeWithException(e)
                        }
                    }
                }
            }
        }
    }

    /**
     * Unbinds [RootShellService] if currently bound.
     */
    fun unbind() {
        val serviceConn = serviceConnection ?: return
        serviceConnection = null

        val doUnbind = Runnable {
            try {
                RootService.unbind(serviceConn)
                AppLogger.i(TAG, "RootShellService unbound")
            } catch (e: Exception) {
                AppLogger.e(TAG, "Unexpected error while unbinding RootShellService", e)
            }
        }

        if (Looper.myLooper() == Looper.getMainLooper()) {
            doUnbind.run()
        } else {
            mainHandler.post(doUnbind)
        }
    }
}
