package com.coolappstore.everdialer.by.svhp.view.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.coolappstore.everdialer.by.svhp.R
import com.coolappstore.everdialer.by.svhp.controller.vvm.VoicemailDiagnostics
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class VoicemailDiagnosticsCopy(val inProgress: Boolean, val copy: () -> Unit)

@Composable
fun rememberVoicemailDiagnosticsCopy(onReport: (String) -> Unit = {}): VoicemailDiagnosticsCopy {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.voicemail_diagnostics_copied)
    var inProgress by remember { mutableStateOf(false) }
    return VoicemailDiagnosticsCopy(inProgress) {
        if (!inProgress) {
            inProgress = true
            scope.launch {
                val report = withContext(Dispatchers.IO) { VoicemailDiagnostics.build(context) }
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("Ever Dialer Voicemail Diagnostics", report))
                onReport(report)
                inProgress = false
                Toast.makeText(context, copiedMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
