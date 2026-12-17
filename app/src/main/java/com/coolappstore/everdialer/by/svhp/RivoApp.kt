/*
 * Ever Dialer - An open-source Material You Phone and SMS replacement app.
 *
 * Based on / Forked from RivoPhoneApp by Grinch_ (https://github.com/user-grinch/RivoPhoneApp)
 * Copyright (C) 2025-2026 RivoPhone Project.
 * Copyright (C) 2026 Hari Prabhu and Ever Dialer contributors (https://github.com/hari161008/Ever-Dialer)
 *
 * Modified from RivoPhoneApp (initial fork July 2026; modified 2026).
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */

package com.coolappstore.everdialer.by.svhp

import android.app.Application
import androidx.compose.ui.platform.WindowRecomposerPolicy
import androidx.compose.ui.platform.createLifecycleAwareWindowRecomposer
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.feature.AppFeatures
import com.coolappstore.everdialer.by.svhp.view.screen.settings.applyIcon
import com.coolappstore.everdialer.by.svhp.view.screen.settings.buildIcons
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class RivoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppFeatures.init(this)
        startKoin {
            androidContext(this@RivoApp)
            modules(appModule)
        }
        installGlobalMotionDurationScale()
        restoreSavedAppIcon()
        try {
            val prefs = PreferenceManager(this)
            com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.syncWithSystemAppLocale(this, prefs)
            val appLang = prefs.getAppLanguage()
            com.coolappstore.everdialer.by.svhp.controller.util.AppLanguageManager.applyLocale(this, appLang, recreateActivity = false)
        } catch (_: Throwable) {}
        com.coolappstore.everdialer.by.svhp.controller.FakeCallConnectionService.ensureRegistered(this)
        try {
            val syncManager = org.koin.core.context.GlobalContext.get().get<com.coolappstore.everdialer.by.svhp.controller.util.PcBluetoothSyncManager>()
            val prefs = PreferenceManager(this)
            if (prefs.getBoolean(PreferenceManager.KEY_PC_SYNC_BLUETOOTH_ENABLED, false)) {
                com.coolappstore.everdialer.by.svhp.controller.PcSyncService.start(this)
                syncManager.start()
            }
        } catch (_: Throwable) {}
        initMissedCallBadgeObserver()
        try {
            com.coolappstore.everdialer.by.svhp.controller.vvm.VvmSyncWorker.ensurePeriodicSync(this)
        } catch (_: Throwable) {}
    }

    @OptIn(androidx.compose.ui.InternalComposeUiApi::class)
    private fun installGlobalMotionDurationScale() {
        var systemScale = try {
            android.provider.Settings.Global.getFloat(
                contentResolver,
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        } catch (_: Throwable) {
            1f
        }
        try {
            val uri = android.provider.Settings.Global.getUriFor(
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE
            )
            contentResolver.registerContentObserver(
                uri,
                false,
                object : android.database.ContentObserver(
                    android.os.Handler(android.os.Looper.getMainLooper())
                ) {
                    override fun onChange(selfChange: Boolean) {
                        systemScale = try {
                            android.provider.Settings.Global.getFloat(
                                contentResolver,
                                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
                                1f
                            )
                        } catch (_: Throwable) {
                            1f
                        }
                    }
                }
            )
        } catch (_: Throwable) {}

        val dynamicMotionScale = object : androidx.compose.ui.MotionDurationScale {
            override val scaleFactor: Float
                get() = if (PreferenceManager.currentAnimationsDisabled) 0f else systemScale
        }
        WindowRecomposerPolicy.setFactory { rootView ->
            rootView.createLifecycleAwareWindowRecomposer(
                coroutineContext = dynamicMotionScale
            )
        }
    }

    private fun initMissedCallBadgeObserver() {
        try {
            if (com.coolappstore.everdialer.by.svhp.controller.util.DefaultDialerManager.isCallLogAccessAllowed(this) &&
                androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.READ_CALL_LOG) == android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                contentResolver.registerContentObserver(
                    android.provider.CallLog.Calls.CONTENT_URI,
                    true,
                    object : android.database.ContentObserver(android.os.Handler(android.os.Looper.getMainLooper())) {
                        override fun onChange(selfChange: Boolean) {
                            com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.updateBadgeAsync(this@RivoApp)
                        }
                    }
                )
                com.coolappstore.everdialer.by.svhp.controller.util.MissedCallBadgeManager.updateBadgeAsync(this)
            }
        } catch (_: Throwable) {}
    }

    private fun restoreSavedAppIcon() {
        try {
            val prefs = PreferenceManager(this)
            val savedKey = prefs.getString(com.coolappstore.everdialer.by.svhp.view.screen.settings.KEY_SELECTED_APP_ICON, "default") ?: "default"
            val icons = buildIcons(this)
            val entry = icons.find { it.key == savedKey } ?: icons.first()
            applyIcon(this, prefs, entry)
        } catch (_: Exception) {}
    }
}
