/*
 * EverCallRecorder: Call recording powered through Shizuku or Root!
 *  This software is licensed under the GNU General Public License v3 or later.
 */

package com.coolappstore.evercallrecorder.by.svhp.integrations.root

import android.content.Intent
import android.os.IBinder
import com.coolappstore.evercallrecorder.by.svhp.services.shell.ShellService
import com.topjohnwu.superuser.ipc.RootService

/**
 * RootService host for [ShellService], allowing the call recording engine and privileged
 * shell commands to run in a root process (UID 0) via libsu instead of Shizuku.
 */
class RootShellService : RootService() {

    private val shellService by lazy { ShellService(this) }

    override fun onBind(intent: Intent): IBinder {
        return shellService
    }

    override fun onUnbind(intent: Intent): Boolean {
        runCatching { shellService.stopRecording() }
        return super.onUnbind(intent)
    }
}
