package com.modiprincekr.thedialer.controller.sms

import android.app.PendingIntent
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsManager
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object MmsHelper {

    /**
     * Builds an RFC/OMA MMS SendReq PDU, saves to cache, dispatches via SmsManager.sendMultimediaMessage,
     * and inserts the sent MMS into Telephony.Mms.Sent provider.
     */
    suspend fun sendMms(
        context: Context,
        recipientAddress: String,
        body: String,
        attachmentUri: Uri,
        contentType: String,
        subId: Int? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (recipientAddress.isBlank()) return@withContext false

        try {
            // 1. Read attachment bytes
            val attachmentBytes = try {
                context.contentResolver.openInputStream(attachmentUri)?.use { it.readBytes() }
            } catch (_: Throwable) { null } ?: return@withContext false

            val transactionId = "T" + UUID.randomUUID().toString().replace("-", "").take(16)

            // 2. Build RFC/OMA MMS SendReq PDU
            val pduBytes = buildSendReqPdu(
                transactionId = transactionId,
                recipientAddress = recipientAddress,
                subject = body.take(40),
                bodyText = if (body.isNotBlank()) body else null,
                attachmentBytes = attachmentBytes,
                attachmentContentType = contentType
            )

            // 3. Write PDU to cache file
            val pduDir = File(context.cacheDir, "mms_pending").apply { mkdirs() }
            val pduFile = File(pduDir, "sendreq_${System.currentTimeMillis()}.pdu")
            FileOutputStream(pduFile).use { it.write(pduBytes) }

            val pduUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                pduFile
            )

            // 4. Send via SmsManager
            val smsManager: SmsManager = if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java).createForSubscriptionId(subId)
            } else if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                @Suppress("DEPRECATION")
                SmsManager.getSmsManagerForSubscriptionId(subId)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }

            val sentIntent = PendingIntent.getBroadcast(
                context,
                (System.currentTimeMillis() % 100000).toInt(),
                Intent("com.modiprincekr.thedialer.MMS_SENT").apply {
                    setPackage(context.packageName)
                    putExtra("pdu_path", pduFile.absolutePath)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                smsManager.sendMultimediaMessage(context, pduUri, null, null, sentIntent)
            } catch (e: Throwable) {
                android.util.Log.e("MmsHelper", "Failed to send multimedia message via SmsManager", e)
            }

            // 5. Insert into Telephony.Mms.Sent so telephony database syncs properly
            val threadId = try {
                Telephony.Threads.getOrCreateThreadId(context, recipientAddress)
            } catch (_: Throwable) { null }

            val mmsValues = ContentValues().apply {
                put(Telephony.Mms.MESSAGE_BOX, Telephony.Mms.MESSAGE_BOX_SENT)
                put(Telephony.Mms.DATE, System.currentTimeMillis() / 1000L)
                put(Telephony.Mms.READ, 1)
                put(Telephony.Mms.SEEN, 1)
                put(Telephony.Mms.MESSAGE_TYPE, 128) // PduHeaders.MESSAGE_TYPE_SEND_REQ
                put(Telephony.Mms.MMS_VERSION, 18)  // 1.2
                put(Telephony.Mms.TRANSACTION_ID, transactionId)
                put(Telephony.Mms.CONTENT_TYPE, "application/vnd.wap.multipart.related")
                if (body.isNotBlank()) {
                    put(Telephony.Mms.SUBJECT, body.take(40))
                }
                if (threadId != null && threadId > 0) {
                    put(Telephony.Mms.THREAD_ID, threadId)
                }
                if (subId != null && subId >= 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                    put(Telephony.Mms.SUBSCRIPTION_ID, subId)
                }
            }

            val insertedMmsUri = try {
                context.contentResolver.insert(Uri.parse("content://mms/sent"), mmsValues)
            } catch (_: Throwable) { null }

            if (insertedMmsUri != null) {
                val mmsId = ContentUris.parseId(insertedMmsUri)

                // Insert recipient address
                val addrValues = ContentValues().apply {
                    put("msg_id", mmsId)
                    put("address", recipientAddress)
                    put("type", 151) // PduHeaders.TO
                    put("charset", 106)
                }
                try {
                    context.contentResolver.insert(Uri.parse("content://mms/$mmsId/addr"), addrValues)
                } catch (_: Throwable) {}

                // Insert text part if present
                if (body.isNotBlank()) {
                    val textPartValues = ContentValues().apply {
                        put("mid", mmsId)
                        put("ct", "text/plain")
                        put("name", "text_0.txt")
                        put("chset", 106)
                        put("text", body)
                    }
                    try {
                        context.contentResolver.insert(Uri.parse("content://mms/$mmsId/part"), textPartValues)
                    } catch (_: Throwable) {}
                }

                // Insert media attachment part
                val ext = when {
                    contentType.contains("amr") -> "amr"
                    contentType.contains("3gpp") -> "3gp"
                    contentType.contains("gif") -> "gif"
                    contentType.contains("png") -> "png"
                    contentType.contains("webp") -> "webp"
                    contentType.contains("jpeg") || contentType.contains("jpg") -> "jpg"
                    else -> "dat"
                }
                val partValues = ContentValues().apply {
                    put("mid", mmsId)
                    put("ct", contentType)
                    put("name", "part_1.$ext")
                    put("cl", "part_1.$ext")
                }
                try {
                    val partUri = context.contentResolver.insert(Uri.parse("content://mms/$mmsId/part"), partValues)
                    if (partUri != null) {
                        context.contentResolver.openOutputStream(partUri)?.use { out ->
                            out.write(attachmentBytes)
                        }
                    }
                } catch (_: Throwable) {}
            }

            true
        } catch (e: Throwable) {
            android.util.Log.e("MmsHelper", "MMS send failed", e)
            false
        }
    }

    private fun writeUintvar(out: ByteArrayOutputStream, value: Long) {
        var v = value
        val buf = ByteArray(8)
        var idx = 0
        buf[idx++] = (v and 0x7F).toByte()
        v = v ushr 7
        while (v > 0) {
            buf[idx++] = ((v and 0x7F) or 0x80).toByte()
            v = v ushr 7
        }
        while (idx > 0) {
            out.write(buf[--idx].toInt())
        }
    }

    private fun buildSendReqPdu(
        transactionId: String,
        recipientAddress: String,
        subject: String?,
        bodyText: String?,
        attachmentBytes: ByteArray,
        attachmentContentType: String
    ): ByteArray {
        val out = ByteArrayOutputStream()

        // 1. Headers
        // X-Mms-Message-Type: m-send-req (0x80)
        out.write(0x8C)
        out.write(0x80)

        // X-Mms-Transaction-ID
        out.write(0x98)
        out.write(transactionId.toByteArray(Charsets.US_ASCII))
        out.write(0)

        // X-Mms-MMS-Version: 1.2 (0x92)
        out.write(0x8D)
        out.write(0x92)

        // Date
        val nowSec = System.currentTimeMillis() / 1000L
        out.write(0x85)
        out.write(4)
        out.write((nowSec shr 24 and 0xFF).toInt())
        out.write((nowSec shr 16 and 0xFF).toInt())
        out.write((nowSec shr 8 and 0xFF).toInt())
        out.write((nowSec and 0xFF).toInt())

        // From: insert-address-token (length 1, token 0x81)
        out.write(0x89)
        out.write(1)
        out.write(0x81)

        // To: recipient/TYPE=PLMN
        out.write(0x97)
        val toStr = if (recipientAddress.contains("/")) recipientAddress else "$recipientAddress/TYPE=PLMN"
        out.write(toStr.toByteArray(Charsets.US_ASCII))
        out.write(0)

        // Subject
        if (!subject.isNullOrBlank()) {
            out.write(0x96)
            out.write(subject.toByteArray(Charsets.UTF_8))
            out.write(0)
        }

        // Content-Type: application/vnd.wap.multipart.related (0x33 short integer)
        out.write(0x84)
        out.write(0x33 or 0x80)

        // 2. Multipart Body
        val partsCount = if (bodyText.isNullOrBlank()) 1 else 2
        writeUintvar(out, partsCount.toLong())

        // Part 1: Text if present
        if (!bodyText.isNullOrBlank()) {
            val textBytes = bodyText.toByteArray(Charsets.UTF_8)
            val headerStream = ByteArrayOutputStream()
            // Content-Type: text/plain
            headerStream.write("text/plain".toByteArray(Charsets.US_ASCII))
            headerStream.write(0)
            // Content-Location: text_0.txt
            headerStream.write(0x0E)
            headerStream.write("text_0.txt".toByteArray(Charsets.US_ASCII))
            headerStream.write(0)

            val partHeaderBytes = headerStream.toByteArray()
            writeUintvar(out, partHeaderBytes.size.toLong())
            writeUintvar(out, textBytes.size.toLong())
            out.write(partHeaderBytes)
            out.write(textBytes)
        }

        // Part 2: Media attachment
        val ext = when {
            attachmentContentType.contains("amr") -> "amr"
            attachmentContentType.contains("3gpp") -> "3gp"
            attachmentContentType.contains("gif") -> "gif"
            attachmentContentType.contains("png") -> "png"
            attachmentContentType.contains("webp") -> "webp"
            attachmentContentType.contains("jpeg") || attachmentContentType.contains("jpg") -> "jpg"
            else -> "dat"
        }
        val mediaHeaderStream = ByteArrayOutputStream()
        mediaHeaderStream.write(attachmentContentType.toByteArray(Charsets.US_ASCII))
        mediaHeaderStream.write(0)
        mediaHeaderStream.write(0x0E)
        mediaHeaderStream.write("part_1.$ext".toByteArray(Charsets.US_ASCII))
        mediaHeaderStream.write(0)

        val mediaPartHeaderBytes = mediaHeaderStream.toByteArray()
        writeUintvar(out, mediaPartHeaderBytes.size.toLong())
        writeUintvar(out, attachmentBytes.size.toLong())
        out.write(mediaPartHeaderBytes)
        out.write(attachmentBytes)

        return out.toByteArray()
    }
}
