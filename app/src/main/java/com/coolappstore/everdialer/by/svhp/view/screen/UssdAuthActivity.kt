package com.coolappstore.everdialer.by.svhp.view.screen

import android.os.Build
import android.os.Bundle
import android.telecom.PhoneAccountHandle
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import com.coolappstore.everdialer.by.svhp.controller.UssdRepository
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.theme.Rivo4Theme
import org.koin.android.ext.android.inject

/**
 * Translucent authentication gate shown when a USSD / secret code trigger is invoked
 * while "Lock USSD code trigger" is enabled in Authentication -> Protection Scope.
 */
class UssdAuthActivity : FragmentActivity() {

    companion object {
        const val EXTRA_CODE = "extra_ussd_code"
        const val EXTRA_ACCOUNT_HANDLE = "extra_ussd_account_handle"
        const val EXTRA_SKIP_CONFIRM = "extra_ussd_skip_confirm"
    }

    private val prefs: PreferenceManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val code = intent?.getStringExtra(EXTRA_CODE)?.trim()
        if (code.isNullOrEmpty()) {
            finish()
            return
        }

        val accountHandle: PhoneAccountHandle? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_ACCOUNT_HANDLE, PhoneAccountHandle::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_ACCOUNT_HANDLE)
        }
        val skipConfirm = intent.getBooleanExtra(EXTRA_SKIP_CONFIRM, false)

        val biometricType = prefs.getString(PreferenceManager.KEY_BIOMETRICS_TYPE, "") ?: ""
        if (!prefs.isLockUssdTrigger() || biometricType.isEmpty()) {
            UssdRepository.executeCode(
                context = this,
                code = code,
                accountHandle = accountHandle,
                skipConfirm = skipConfirm,
                skipUssdAuth = true
            )
            finish()
            return
        }

        setContent {
            Rivo4Theme {
                val infiniteTransition = rememberInfiniteTransition(label = "ussdAuthPfpRotation")
                val rot = infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = 360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 14000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "ussdAuthPfpAngle"
                )
                val rotationProvider: () -> Float = remember(rot) { { rot.value } }
                CompositionLocalProvider(
                    com.coolappstore.everdialer.by.svhp.view.theme.expressive.LocalPfpRotationAngle provides rotationProvider
                ) {
                    com.coolappstore.everdialer.by.svhp.view.screen.auth.AuthLockScreen(
                        title = "USSD Code",
                        subtitle = "Verify your identity to run $code",
                        onSuccess = {
                            UssdRepository.executeCode(
                                context = this@UssdAuthActivity,
                                code = code,
                                accountHandle = accountHandle,
                                skipConfirm = skipConfirm,
                                skipUssdAuth = true
                            )
                            finish()
                        },
                        onDismiss = { finish() }
                    )
                }
            }
        }
    }
}
