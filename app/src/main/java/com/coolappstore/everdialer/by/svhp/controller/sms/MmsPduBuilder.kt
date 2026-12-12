package com.coolappstore.everdialer.by.svhp.controller.sms

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets
import java.util.UUID

data class MmsAttachmentInput(
    val uri: Uri,
    val mimeType: String,
    val fileName: String,
    val sizeBytes: Long
)

data class PreparedMmsPart(
    val mimeType: String,
    val fileName: String,
    val bytes: ByteArray
)

sealed interface MmsPrepResult {
    data class Success(val parts: List<PreparedMmsPart>, val pduBytes: ByteArray) : MmsPrepResult
    data class Error(val message: String) : MmsPrepResult
}

/**
 * Resolves attachment metadata from a [Uri] and builds an OMA-MMS M-Send.req PDU
 * suitable for [android.telephony.SmsManager.sendMultimediaMessage].
 */
object MmsPduBuilder {

    fun resolveAttachment(context: Context, uri: Uri, fallbackMime: String = "application/octet-stream"): MmsAttachmentInput {
        val cr = context.contentResolver
        var displayName: String? = null
        var sizeBytes = -1L
        try {
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0 && !c.isNull(nameIdx)) displayName = c.getString(nameIdx)
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) sizeBytes = c.getLong(sizeIdx)
                }
            }
        } catch (_: Throwable) {}

        val mime = cr.getType(uri)?.takeIf { it.isNotBlank() } ?: run {
            val ext = displayName?.substringAfterLast('.', "")?.lowercase().orEmpty()
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: fallbackMime
        }
        val finalName = displayName?.takeIf { it.isNotBlank() } ?: run {
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "bin"
            "attachment_${System.currentTimeMillis()}.$ext"
        }
        return MmsAttachmentInput(
            uri = uri,
            mimeType = mime,
            fileName = finalName,
            sizeBytes = sizeBytes
        )
    }

    fun parseMaxMmsBytes(label: String): Int {
        return when (label.trim().uppercase()) {
            "100KB" -> 100 * 1024
            "200KB" -> 200 * 1024
            "300KB" -> 300 * 1024
            "600KB" -> 600 * 1024
            "1MB" -> 1024 * 1024
            "2MB" -> 2 * 1024 * 1024
            else -> 300 * 1024
        }
    }

    fun prepareAndBuildSendReq(
        context: Context,
        recipientAddress: String,
        textBody: String,
        attachments: List<MmsAttachmentInput>,
        maxSizeLabel: String
    ): MmsPrepResult {
        val maxTotalBytes = parseMaxMmsBytes(maxSizeLabel)
        val headerReserve = 8 * 1024
        val textBytes = if (textBody.isNotBlank()) textBody.toByteArray(StandardCharsets.UTF_8) else ByteArray(0)
        val availableForMedia = (maxTotalBytes - headerReserve - textBytes.size).coerceAtLeast(32 * 1024)
        val perAttachmentBudget = (availableForMedia / attachments.size.coerceAtLeast(1)).coerceAtLeast(24 * 1024)

        val preparedAttachments = ArrayList<PreparedMmsPart>(attachments.size)
        var totalPayloadBytes = textBytes.size

        for (att in attachments) {
            val rawBytes = try {
                context.contentResolver.openInputStream(att.uri)?.use { it.readBytes() }
            } catch (_: Throwable) {
                null
            } ?: return MmsPrepResult.Error("Unable to read ${att.fileName}")

            val prepared = if (att.mimeType.startsWith("image/") && rawBytes.size > perAttachmentBudget) {
                val compressed = compressImageToBudget(rawBytes, perAttachmentBudget)
                    ?: return MmsPrepResult.Error("Image ${att.fileName} exceeds $maxSizeLabel MMS limit")
                val jpegName = if (att.fileName.substringAfterLast('.', "").lowercase() in setOf("jpg", "jpeg")) {
                    att.fileName
                } else {
                    "${att.fileName.substringBeforeLast('.')}.jpg"
                }
                PreparedMmsPart("image/jpeg", jpegName, compressed)
            } else {
                PreparedMmsPart(att.mimeType, att.fileName, rawBytes)
            }

            totalPayloadBytes += prepared.bytes.size
            if (totalPayloadBytes > maxTotalBytes - 2048) {
                return MmsPrepResult.Error("Attachment exceeds maximum MMS size ($maxSizeLabel)")
            }
            preparedAttachments.add(prepared)
        }

        val pdu = buildSendReqPdu(
            recipientAddress = recipientAddress,
            textBody = textBody,
            attachments = preparedAttachments
        )
        return MmsPrepResult.Success(preparedAttachments, pdu)
    }

    private fun compressImageToBudget(rawBytes: ByteArray, maxBytes: Int): ByteArray? {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
        val origW = boundsOpts.outWidth
        val origH = boundsOpts.outHeight
        if (origW <= 0 || origH <= 0) return null

        var sampleSize = 1
        val maxDim = 1600
        while ((origW / sampleSize) > maxDim || (origH / sampleSize) > maxDim) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        var bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts) ?: return null

        return try {
            for (scaleAttempt in 0 until 4) {
                for (quality in intArrayOf(85, 70, 55, 40, 28)) {
                    val out = ByteArrayOutputStream()
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    val candidate = out.toByteArray()
                    if (candidate.size <= maxBytes) {
                        return candidate
                    }
                }
                val nextW = (bitmap.width * 0.7f).toInt().coerceAtLeast(160)
                val nextH = (bitmap.height * 0.7f).toInt().coerceAtLeast(160)
                val scaled = Bitmap.createScaledBitmap(bitmap, nextW, nextH, true)
                if (scaled !== bitmap) {
                    bitmap.recycle()
                    bitmap = scaled
                }
            }
            val finalOut = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 25, finalOut)
            finalOut.toByteArray().takeIf { it.size <= maxBytes }
        } finally {
            bitmap.recycle()
        }
    }

    private fun buildSendReqPdu(
        recipientAddress: String,
        textBody: String,
        attachments: List<PreparedMmsPart>
    ): ByteArray {
        val out = ByteArrayOutputStream()

        // X-Mms-Message-Type (0x8C): m-send-req (0x80)
        out.write(0x8C)
        out.write(0x80)

        // X-Mms-Transaction-Id (0x98): ASCII string + NUL
        out.write(0x98)
        val txId = "T${UUID.randomUUID().toString().replace("-", "").take(16)}"
        out.write(txId.toByteArray(StandardCharsets.US_ASCII))
        out.write(0x00)

        // X-Mms-MMS-Version (0x8D): 1.2 (0x92)
        out.write(0x8D)
        out.write(0x92)

        // From (0x89): Insert-address-token (0x01, 0x81)
        out.write(0x89)
        out.write(0x01)
        out.write(0x81)

        // To (0x97): address/TYPE=PLMN + NUL (or raw email if contains '@')
        out.write(0x97)
        val formattedRecipient = if (recipientAddress.contains("@")) {
            recipientAddress.trim()
        } else {
            "${recipientAddress.trim()}/TYPE=PLMN"
        }
        writeEncodedStringValue(out, formattedRecipient)

        // Content-Type (0x84): application/vnd.wap.multipart.mixed (0x23 | 0x80 = 0xA3)
        out.write(0x84)
        out.write(0xA3)

        val entries = ArrayList<PreparedMmsPart>(attachments.size + 1)
        if (textBody.isNotBlank()) {
            entries.add(
                PreparedMmsPart(
                    mimeType = "text/plain",
                    fileName = "text.txt",
                    bytes = textBody.toByteArray(StandardCharsets.UTF_8)
                )
            )
        }
        entries.addAll(attachments)

        // Multipart body: nEntries (uintvar)
        writeUintvar(out, entries.size)

        for ((index, part) in entries.withIndex()) {
            val partHeaders = buildPartHeaders(part, index)
            writeUintvar(out, partHeaders.size)
            writeUintvar(out, part.bytes.size)
            out.write(partHeaders)
            out.write(part.bytes)
        }

        return out.toByteArray()
    }

    private fun buildPartHeaders(part: PreparedMmsPart, index: Int): ByteArray {
        val headersOut = ByteArrayOutputStream()

        // 1. Part Content-Type (first field in WSP multipart entry, no header field tag)
        val ctInner = ByteArrayOutputStream()
        val wellKnownCode = wellKnownMediaTypeCode(part.mimeType)
        if (wellKnownCode != null) {
            ctInner.write(wellKnownCode or 0x80)
        } else {
            ctInner.write(part.mimeType.toByteArray(StandardCharsets.US_ASCII))
            ctInner.write(0x00)
        }

        if (part.mimeType == "text/plain") {
            // Parameter Charset (0x81): UTF-8 (106 -> 0xEA)
            ctInner.write(0x81)
            ctInner.write(0xEA)
        } else {
            // Parameter Name (0x85): ASCII filename + NUL
            ctInner.write(0x85)
            ctInner.write(sanitizeAsciiName(part.fileName, index).toByteArray(StandardCharsets.US_ASCII))
            ctInner.write(0x00)
        }

        val ctInnerBytes = ctInner.toByteArray()
        writeValueLength(headersOut, ctInnerBytes.size)
        headersOut.write(ctInnerBytes)

        val safeName = sanitizeAsciiName(part.fileName, index)

        // 2. Content-ID (0xC0): <part_N> + NUL
        headersOut.write(0xC0)
        headersOut.write("<part_$index>".toByteArray(StandardCharsets.US_ASCII))
        headersOut.write(0x00)

        // 3. Content-Location (0x8E): filename + NUL
        headersOut.write(0x8E)
        headersOut.write(safeName.toByteArray(StandardCharsets.US_ASCII))
        headersOut.write(0x00)

        return headersOut.toByteArray()
    }

    private fun sanitizeAsciiName(name: String, index: Int): String {
        val cleaned = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return cleaned.ifBlank { "part_$index" }.take(64)
    }

    private fun wellKnownMediaTypeCode(mimeType: String): Int? {
        return when (mimeType.lowercase()) {
            "text/plain" -> 0x03
            "image/gif" -> 0x1D
            "image/jpeg", "image/jpg" -> 0x1E
            "image/tiff" -> 0x1F
            "image/png" -> 0x20
            else -> null
        }
    }

    private fun writeEncodedStringValue(out: ByteArrayOutputStream, text: String) {
        val bytes = text.toByteArray(StandardCharsets.UTF_8)
        val inner = ByteArrayOutputStream()
        // Charset UTF-8 (0xEA)
        inner.write(0xEA)
        inner.write(bytes)
        inner.write(0x00)
        val innerBytes = inner.toByteArray()
        writeValueLength(out, innerBytes.size)
        out.write(innerBytes)
    }

    private fun writeValueLength(out: ByteArrayOutputStream, length: Int) {
        if (length <= 30) {
            out.write(length)
        } else {
            out.write(0x1F)
            writeUintvar(out, length)
        }
    }

    private fun writeUintvar(out: ByteArrayOutputStream, value: Int) {
        var v = value
        val buf = ByteArray(5)
        var pos = 4
        buf[pos] = (v and 0x7F).toByte()
        v = v ushr 7
        while (v > 0 && pos > 0) {
            pos--
            buf[pos] = ((v and 0x7F) or 0x80).toByte()
            v = v ushr 7
        }
        out.write(buf, pos, 5 - pos)
    }
}
