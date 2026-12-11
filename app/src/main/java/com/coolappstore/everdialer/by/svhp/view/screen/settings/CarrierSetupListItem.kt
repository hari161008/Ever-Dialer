package com.coolappstore.everdialer.by.svhp.view.screen.settings

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.CarrierSetup
import com.coolappstore.everdialer.by.svhp.controller.VoicemailViewModel
import com.coolappstore.everdialer.by.svhp.controller.util.PreferenceManager
import com.coolappstore.everdialer.by.svhp.view.components.RivoListItem
import com.coolappstore.everdialer.by.svhp.view.screen.voicemailStatusTitle
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
fun CarrierSetupListItem(
    headline: String,
    supporting: String,
    iconContainerColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = koinInject<PreferenceManager>()
    val voicemail: VoicemailViewModel = koinActivityViewModel()
    val setup by voicemail.carrierSetup.collectAsState()
    var smsDenied by remember { mutableStateOf(false) }

    LaunchedEffect(setup) {
        val works = when (setup) {
            CarrierSetup.Working -> true
            is CarrierSetup.Failed -> false
            else -> return@LaunchedEffect
        }
        prefs.setBoolean(PreferenceManager.KEY_TAB_SHOW_VOICEMAIL, works)
    }

    fun start() {
        smsDenied = false
        voicemail.setUpWithCarrier()
    }

    val smsPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) start() else smsDenied = true
    }

    val inProgress = setup == CarrierSetup.Waiting || setup == CarrierSetup.Activating || setup == CarrierSetup.Checking
    RivoListItem(
        headline = headline,
        supporting = if (smsDenied) stringResource(R.string.settings_voicemail_visual_setup_denied)
        else setup?.let { carrierSetupText(it) } ?: supporting,
        leadingIcon = Icons.Outlined.CloudSync,
        iconContainerColor = iconContainerColor,
        trailingStartContent = if (inProgress) {
            {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.2.dp
                )
            }
        } else null,
        trailingIcon = if (!inProgress && setup == CarrierSetup.Working) Icons.Outlined.CheckCircle else null,
        trailingIconTint = if (setup == CarrierSetup.Working) MaterialTheme.colorScheme.primary else null,
        modifier = modifier,
        onClick = {
            if (inProgress) return@RivoListItem
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                start()
            } else {
                smsPermission.launch(Manifest.permission.SEND_SMS)
            }
        }
    )
}

@Composable
private fun carrierSetupText(setup: CarrierSetup): String = when (setup) {
    CarrierSetup.Waiting -> stringResource(R.string.voicemail_setup_waiting)
    CarrierSetup.Activating -> stringResource(R.string.voicemail_setup_activating)
    CarrierSetup.Checking -> stringResource(R.string.voicemail_setup_checking)
    CarrierSetup.Working -> stringResource(R.string.voicemail_setup_working)
    CarrierSetup.NoAnswer -> stringResource(R.string.voicemail_setup_no_answer)
    is CarrierSetup.Failed -> {
        val reason = setup.reason?.let { stringResource(voicemailStatusTitle(it)) }
            ?: stringResource(R.string.settings_voicemail_visual_setup_failed)
        "$reason. " + stringResource(R.string.voicemail_setup_tab_hidden)
    }
}
