/*
 * ShizuCallRecorder: FOSS Call recording powered through ADB/Shizuku!
 *  Copyright (C) 2026-present kitsumed (Med)
 *  This software is licensed under the GNU General Public License v3 or later, with additional terms as permitted under Section 7.
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package com.coolappstore.evercallrecorder.by.svhp.services

import android.content.Intent
import android.os.IBinder
import androidx.annotation.Keep
import com.coolappstore.evercallrecorder.by.svhp.utils.AppLogger
import com.topjohnwu.superuser.ipc.RootService

/**
 * [RootService] host that runs [ShellService] inside a root (UID 0) process managed by libsu.
 */
@Keep
class RootShellService : RootService() {

    private companion object {
        const val TAG = "SCR:RootShellService"
    }

    private var shellService: ShellService? = null

    override fun onBind(intent: Intent): IBinder {
        AppLogger.i(TAG, "RootShellService bound (UID=${android.os.Process.myUid()})")
        val service = ShellService(this)
        shellService = service
        return service
    }

    override fun onUnbind(intent: Intent): Boolean {
        AppLogger.i(TAG, "RootShellService unbound")
        shellService?.stopRecording()
        return false
    }

    override fun onDestroy() {
        AppLogger.i(TAG, "RootShellService destroyed")
        shellService?.stopRecording()
        shellService = null
        super.onDestroy()
    }
}
