package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.provider.VoicemailContract

object VoicemailFetchRequest {

    private fun intent(context: Context, id: Long, sourcePackage: String): Intent {
        val uri = ContentUris.withAppendedId(VoicemailContract.Voicemails.CONTENT_URI, id)
            .buildUpon()
            .appendQueryParameter(VoicemailContract.PARAM_KEY_SOURCE_PACKAGE, sourcePackage)
            .build()
        val type = runCatching { context.contentResolver.getType(uri) }.getOrNull()
        return Intent(VoicemailContract.ACTION_FETCH_VOICEMAIL)
            .setDataAndType(uri, type)
            .setPackage(sourcePackage)
    }

    fun isOffered(context: Context, sourcePackage: String): Boolean =
        runCatching {
            context.packageManager.queryBroadcastReceivers(intent(context, 0, sourcePackage), 0).isNotEmpty()
        }.getOrDefault(false)

    fun send(context: Context, id: Long, sourcePackage: String): Boolean {
        if (!isOffered(context, sourcePackage)) return false
        return runCatching { context.sendBroadcast(intent(context, id, sourcePackage)) }.isSuccess
    }
}
