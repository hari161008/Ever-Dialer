package com.coolappstore.everdialer.by.svhp.controller

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsAttachmentInput
import com.coolappstore.everdialer.by.svhp.controller.sms.MmsPduBuilder
import com.coolappstore.everdialer.by.svhp.controller.util.AppStrings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object FloatingSmsHelperBridge {
    enum class Action {
        PICK_IMAGE,
        PICK_VIDEO,
        PICK_AUDIO,
        PICK_FILE,
        SAVE_ATTACHMENT,
        REQUEST_MIC_PERMISSION
    }

    sealed interface Result {
        data class PickedAttachment(val attachment: MmsAttachmentInput?) : Result
        data class SavedAttachment(val success: Boolean) : Result
        data class MicPermission(val granted: Boolean) : Result
    }

    private val _results = MutableSharedFlow<Result>(extraBufferCapacity = 8)
    val results = _results.asSharedFlow()

    @Volatile
    var onOverlaySuspend: ((Boolean) -> Unit)? = null

    internal fun emit(result: Result) {
        _results.tryEmit(result)
    }
}

class FloatingSmsHelperActivity : ComponentActivity() {

    companion object {
        private const val EXTRA_ACTION = "extra_helper_action"
        private const val EXTRA_SRC_URI = "extra_src_uri"
        private const val EXTRA_MIME_TYPE = "extra_mime_type"
        private const val EXTRA_FILE_NAME = "extra_file_name"

        fun launchPicker(context: Context, action: FloatingSmsHelperBridge.Action) {
            val intent = Intent(context, FloatingSmsHelperActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_ACTION, action.name)
            }
            context.startActivity(intent)
        }

        fun launchSaveAttachment(
            context: Context,
            srcUri: String,
            mimeType: String,
            fileName: String
        ) {
            val intent = Intent(context, FloatingSmsHelperActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra(EXTRA_ACTION, FloatingSmsHelperBridge.Action.SAVE_ATTACHMENT.name)
                putExtra(EXTRA_SRC_URI, srcUri)
                putExtra(EXTRA_MIME_TYPE, mimeType)
                putExtra(EXTRA_FILE_NAME, fileName)
            }
            context.startActivity(intent)
        }
    }

    private var dispatched = false
    private var resultSent = false

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        resolveAndFinish(uri, "image/*")
    }

    private val pickVideoLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        resolveAndFinish(uri, "video/*")
    }

    private val pickAudioLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        resolveAndFinish(uri, "audio/*")
    }

    private val pickFileLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        resolveAndFinish(uri, "application/octet-stream")
    }

    private val requestMicLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        resultSent = true
        FloatingSmsHelperBridge.emit(FloatingSmsHelperBridge.Result.MicPermission(granted))
        finishSafe()
    }

    private val saveDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        resultSent = true
        val destUri = if (res.resultCode == Activity.RESULT_OK) res.data?.data else null
        val srcStr = intent.getStringExtra(EXTRA_SRC_URI)
        if (destUri != null && !srcStr.isNullOrBlank()) {
            val appCtx = applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                val saved = runCatching {
                    val srcUri = Uri.parse(srcStr)
                    appCtx.contentResolver.openInputStream(srcUri)?.use { input ->
                        appCtx.contentResolver.openOutputStream(destUri)?.use { output ->
                            input.copyTo(output)
                        }
                    }
                    true
                }.getOrDefault(false)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        appCtx,
                        AppStrings.t(if (saved) "Saved attachment" else "Failed to save attachment"),
                        Toast.LENGTH_SHORT
                    ).show()
                    FloatingSmsHelperBridge.emit(FloatingSmsHelperBridge.Result.SavedAttachment(saved))
                    finishSafe()
                }
            }
        } else {
            FloatingSmsHelperBridge.emit(FloatingSmsHelperBridge.Result.SavedAttachment(false))
            finishSafe()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FloatingSmsHelperBridge.onOverlaySuspend?.invoke(true)

        if (savedInstanceState != null || dispatched) return
        dispatched = true

        val actionName = intent.getStringExtra(EXTRA_ACTION)
        val action = runCatching {
            FloatingSmsHelperBridge.Action.valueOf(actionName ?: "")
        }.getOrNull()

        if (action == null) {
            finishSafe()
            return
        }

        when (action) {
            FloatingSmsHelperBridge.Action.PICK_IMAGE -> {
                pickImageLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
            FloatingSmsHelperBridge.Action.PICK_VIDEO -> {
                pickVideoLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            }
            FloatingSmsHelperBridge.Action.PICK_AUDIO -> {
                pickAudioLauncher.launch("audio/*")
            }
            FloatingSmsHelperBridge.Action.PICK_FILE -> {
                pickFileLauncher.launch(arrayOf("*/*"))
            }
            FloatingSmsHelperBridge.Action.REQUEST_MIC_PERMISSION -> {
                requestMicLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
            FloatingSmsHelperBridge.Action.SAVE_ATTACHMENT -> {
                val mime = intent.getStringExtra(EXTRA_MIME_TYPE) ?: "*/*"
                val title = intent.getStringExtra(EXTRA_FILE_NAME)?.takeIf { it.isNotBlank() }
                    ?: run {
                        val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "bin"
                        "attachment_${System.currentTimeMillis()}.$ext"
                    }
                val docIntent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = mime
                    putExtra(Intent.EXTRA_TITLE, title)
                }
                runCatching {
                    saveDocumentLauncher.launch(docIntent)
                }.onFailure {
                    resultSent = true
                    FloatingSmsHelperBridge.emit(FloatingSmsHelperBridge.Result.SavedAttachment(false))
                    finishSafe()
                }
            }
        }
    }

    private fun resolveAndFinish(uri: Uri?, fallbackMime: String) {
        resultSent = true
        val resolved = if (uri != null) {
            runCatching { MmsPduBuilder.resolveAttachment(this, uri, fallbackMime) }.getOrNull()
        } else null
        FloatingSmsHelperBridge.emit(FloatingSmsHelperBridge.Result.PickedAttachment(resolved))
        finishSafe()
    }

    private fun finishSafe() {
        FloatingSmsHelperBridge.onOverlaySuspend?.invoke(false)
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    override fun onDestroy() {
        FloatingSmsHelperBridge.onOverlaySuspend?.invoke(false)
        super.onDestroy()
    }
}
