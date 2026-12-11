package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.util.Log
import com.sun.mail.imap.IMAPFolder
import java.io.ByteArrayOutputStream
import java.util.Properties
import javax.mail.FetchProfile
import javax.mail.Flags
import javax.mail.Folder
import javax.mail.Multipart
import javax.mail.Part
import javax.mail.Session
import javax.mail.Store
import javax.mail.UIDFolder
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeBodyPart

class VvmImapClient(private val credentials: OmtpStatusMessage, private val useImaps: Boolean) {

    data class FetchedMessage(
        val serverUid: String,
        val fromAddress: String?,
        val sentDateMs: Long?,
        val durationSeconds: Int?,
        val audioBytes: ByteArray?,
        val audioContentType: String?,
    )

    sealed class SyncResult {
        data class Success(val total: Int, val written: Int, val skipped: Int) : SyncResult()
        data class Failed(val errorType: String, val errorMessage: String, val partialWritten: Int) : SyncResult()
    }

    sealed class FlagUpdateResult {
        object Success : FlagUpdateResult()
        data class Failed(val errorType: String, val errorMessage: String) : FlagUpdateResult()
    }

    data class ServerInspection(
        val connected: Boolean,
        val protocol: String,
        val error: String?,
        val capabilities: List<String>,
        val messageCount: Int,
        val unseenCount: Int,
        val newestMessageShape: String?,
    )

    internal fun inspect(): ServerInspection {
        val (server, port, username, password) = imapEndpoint()
            ?: return ServerInspection(
                connected = false,
                protocol = protocolStoreName,
                error = "credentials incomplete",
                capabilities = emptyList(),
                messageCount = 0,
                unseenCount = 0,
                newestMessageShape = null,
            )

        var store: Store? = null
        var inbox: Folder? = null
        return try {
            val session = Session.getInstance(imapProperties(server, port))
            store = session.getStore(protocolStoreName)
            store.connect(server, port, username, password)
            val capabilities = PROBED_CAPABILITIES.filter { capability ->
                runCatching { (store as? com.sun.mail.imap.IMAPStore)?.hasCapability(capability) }
                    .getOrNull() == true
            }
            inbox = store.getFolder("INBOX")
            inbox.open(Folder.READ_ONLY)
            val total = inbox.messageCount
            val unseen = runCatching { inbox.unreadMessageCount }.getOrDefault(0)
            val shape = if (total > 0) {
                runCatching { describeShape(inbox.getMessage(total)) }.getOrNull()
            } else {
                null
            }
            ServerInspection(true, protocolStoreName, null, capabilities, total, unseen, shape)
        } catch (e: Exception) {
            ServerInspection(
                connected = false,
                protocol = protocolStoreName,
                error = "${e.javaClass.simpleName}: ${e.message ?: "<no message>"}" +
                    (e.cause?.let { " (${it.javaClass.simpleName}: ${it.message})" } ?: ""),
                capabilities = emptyList(),
                messageCount = 0,
                unseenCount = 0,
                newestMessageShape = null,
            )
        } finally {
            closeSilently(inbox, store)
        }
    }

    private fun describeShape(message: javax.mail.Message): String = buildString {
        val headerNames = runCatching {
            val names = mutableSetOf<String>()
            val iterator = message.allHeaders
            while (iterator.hasMoreElements()) names += iterator.nextElement().name
            names.sorted()
        }.getOrDefault(emptyList())
        append("headers=[").append(headerNames.joinToString(",")).append(']')

        val duration = DURATION_HEADERS.firstOrNull { header ->
            runCatching { message.getHeader(header)?.isNotEmpty() == true }.getOrDefault(false)
        }
        append(" durationHeader=").append(duration ?: "<none>")
        append(" tree=")
        appendPartTree(message, depth = 0)
    }

    private fun StringBuilder.appendPartTree(part: Part, depth: Int) {
        if (depth > MAX_MIME_DEPTH) return
        val contentType = (part.contentType ?: "").trim().substringBefore(';').trim()
        val size = runCatching { part.size }.getOrDefault(-1)
        append("[d").append(depth).append(' ').append(contentType).append(' ').append(size).append(']')
        if (contentType.startsWith("multipart/", ignoreCase = true)) {
            val content = runCatching { part.content }.getOrNull()
            if (content is Multipart) {
                append('(').append(content.count).append(')')
                for (i in 0 until content.count) {
                    appendPartTree(content.getBodyPart(i), depth + 1)
                }
            }
        }
    }

    fun syncNewMessages(
        isAlreadyKnown: (serverUid: String) -> Boolean,
        onNewMessage: (FetchedMessage) -> Boolean,
    ): SyncResult {
        val (server, port, username, password) = imapEndpoint()
            ?: return SyncResult.Failed("BadConfig", "credentials incomplete", 0)

        var store: Store? = null
        var inbox: IMAPFolder? = null
        var totalSeen = 0
        var written = 0
        var skipped = 0
        return try {
            val session = Session.getInstance(imapProperties(server, port))
            store = session.getStore(protocolStoreName)
            store.connect(server, port, username, password)
            inbox = (store.getFolder("INBOX") ?: throw IllegalStateException("INBOX folder unavailable")) as IMAPFolder
            inbox.open(Folder.READ_ONLY)
            val messages = inbox.messages ?: emptyArray()
            totalSeen = messages.size
            if (messages.isNotEmpty()) {
                val profile = FetchProfile().apply {
                    add(FetchProfile.Item.ENVELOPE)
                    add(FetchProfile.Item.CONTENT_INFO)
                    add(FetchProfile.Item.FLAGS)
                    add(UIDFolder.FetchProfileItem.UID)
                    add(IMAPFolder.FetchProfileItem.MESSAGE)
                }
                inbox.fetch(messages, profile)
                for (message in messages) {
                    val uid = try {
                        inbox.getUID(message).toString()
                    } catch (_: Exception) {
                        continue
                    }
                    if (isAlreadyKnown(uid)) {
                        skipped++
                        continue
                    }
                    val fetched = try {
                        decodeMessage(message, uid)
                    } catch (e: Exception) {
                        Log.w(LOG_TAG, "Failed to decode message uid=$uid", e)
                        continue
                    }
                    val persisted = try {
                        onNewMessage(fetched)
                    } catch (e: Exception) {
                        Log.w(LOG_TAG, "Caller persist failed for uid=$uid", e)
                        false
                    }
                    if (persisted) written++
                }
            }
            SyncResult.Success(totalSeen, written, skipped)
        } catch (e: Exception) {
            Log.w(LOG_TAG, "IMAP sync failed", e)
            SyncResult.Failed(e.javaClass.simpleName, e.message ?: "<no message>", written)
        } finally {
            closeSilently(inbox, store)
        }
    }

    private fun decodeMessage(message: javax.mail.Message, uid: String): FetchedMessage {
        val sender = message.from?.firstOrNull()
        val from = callerNumber((sender as? InternetAddress)?.address ?: sender?.toString())
        val dateMs = message.sentDate?.time
            ?: message.receivedDate?.time
            ?: System.currentTimeMillis()
        var durationSeconds = parseDurationSeconds(message)

        val audio = try {
            extractAudioFromPart(message, depth = 0)
        } catch (e: Exception) {
            Log.w(LOG_TAG, "extractAudio failed for uid=$uid", e)
            null
        }
        if (durationSeconds == null && audio != null) {
            durationSeconds = audio.duration
        }

        return FetchedMessage(
            serverUid = uid,
            fromAddress = from,
            sentDateMs = dateMs,
            durationSeconds = durationSeconds,
            audioBytes = audio?.bytes,
            audioContentType = audio?.mime,
        )
    }

    private data class ExtractedAudio(val bytes: ByteArray, val mime: String, val duration: Int?)

    private fun extractAudioFromPart(part: Part, depth: Int): ExtractedAudio? {
        if (depth > MAX_MIME_DEPTH) return null
        val ctNoParams = (part.contentType ?: "").trim().substringBefore(';').trim()

        if (ctNoParams.startsWith("audio/", ignoreCase = true)) {
            val bytes = readPartBytesWithFallback(part)
            if (bytes.isNotEmpty()) {
                return ExtractedAudio(bytes, ctNoParams, parseDurationSeconds(part))
            }
            return null
        }

        if (ctNoParams.startsWith("multipart/", ignoreCase = true)) {
            val content = try {
                part.content
            } catch (_: Exception) {
                null
            }
            if (content is Multipart) {
                for (i in 0 until content.count) {
                    extractAudioFromPart(content.getBodyPart(i), depth + 1)?.let { return it }
                }
            }
        }
        return null
    }

    private fun readPartBytesWithFallback(part: Part): ByteArray {
        runCatching {
            ByteArrayOutputStream().use { out ->
                part.inputStream.use { it.copyTo(out) }
                val bytes = out.toByteArray()
                if (bytes.isNotEmpty()) return bytes
            }
        }

        if (part is MimeBodyPart) {
            runCatching {
                ByteArrayOutputStream().use { out ->
                    part.rawInputStream.use { it.copyTo(out) }
                    val raw = out.toByteArray()
                    if (raw.isEmpty()) return@runCatching
                    val decoded = when (part.encoding?.lowercase()?.trim() ?: "") {
                        "base64" -> runCatching {
                            android.util.Base64.decode(raw, android.util.Base64.DEFAULT)
                        }.getOrNull() ?: ByteArray(0)
                        else -> raw
                    }
                    if (decoded.isNotEmpty()) return decoded
                }
            }
        }
        return ByteArray(0)
    }

    private fun parseDurationSeconds(part: Part): Int? {
        for (header in DURATION_HEADERS) {
            val values = try {
                part.getHeader(header)
            } catch (_: Exception) {
                null
            }
            val raw = values?.firstOrNull()?.trim() ?: continue
            val parsed = raw.toIntOrNull() ?: raw.filter { it.isDigit() }.toIntOrNull()
            if (parsed != null && parsed > 0) return parsed
        }
        return null
    }

    private data class ImapEndpoint(val server: String, val port: Int, val username: String, val password: String)

    private fun imapEndpoint(): ImapEndpoint? {
        val server = credentials.imapServer?.takeIf { it.isNotBlank() } ?: return null
        val port = credentials.imapPort?.takeIf { it > 0 } ?: return null
        val username = credentials.imapUsername?.takeIf { it.isNotBlank() } ?: return null
        val password = credentials.imapPassword?.takeIf { it.isNotBlank() } ?: return null
        return ImapEndpoint(server, port, username, password)
    }

    private val protocolStoreName: String
        get() = if (useImaps) "imaps" else "imap"

    private fun imapProperties(server: String, port: Int): Properties {
        val prefix = if (useImaps) "mail.imaps" else "mail.imap"
        return Properties().apply {
            put("$prefix.host", server)
            put("$prefix.port", port.toString())
            put("$prefix.connectiontimeout", CONNECT_TIMEOUT_MS.toString())
            put("$prefix.timeout", READ_TIMEOUT_MS.toString())
            put("$prefix.writetimeout", READ_TIMEOUT_MS.toString())
            if (!useImaps) {
                put("$prefix.starttls.enable", "true")
            }
            put("$prefix.auth.plain.disable", "false")
            put("$prefix.auth.login.disable", "false")
            put("$prefix.sasl.enable", "false")
            put("$prefix.compress.enable", "false")
        }
    }

    fun setSeenFlag(serverUid: Long, seen: Boolean): FlagUpdateResult {
        return runImapWriteAction(expungeOnClose = false) { inbox ->
            val message = inbox.getMessageByUID(serverUid)
                ?: throw IllegalStateException("No message on server with UID $serverUid")
            inbox.setFlags(arrayOf(message), Flags(Flags.Flag.SEEN), seen)
        }
    }

    fun deleteMessage(serverUid: Long): FlagUpdateResult {
        return runImapWriteAction(expungeOnClose = true) { inbox ->
            val message = inbox.getMessageByUID(serverUid)
                ?: throw IllegalStateException("No message on server with UID $serverUid")
            inbox.setFlags(arrayOf(message), Flags(Flags.Flag.DELETED), true)
        }
    }

    private fun runImapWriteAction(
        expungeOnClose: Boolean,
        action: (IMAPFolder) -> Unit,
    ): FlagUpdateResult {
        val (server, port, username, password) = imapEndpoint()
            ?: return FlagUpdateResult.Failed("BadConfig", "credentials incomplete")

        var store: Store? = null
        var inbox: IMAPFolder? = null
        return try {
            val session = Session.getInstance(imapProperties(server, port))
            store = session.getStore(protocolStoreName)
            store.connect(server, port, username, password)
            inbox = (store.getFolder("INBOX") ?: throw IllegalStateException("INBOX folder unavailable")) as IMAPFolder
            inbox.open(Folder.READ_WRITE)
            action(inbox)
            FlagUpdateResult.Success
        } catch (e: Exception) {
            Log.w(LOG_TAG, "IMAP write action failed", e)
            FlagUpdateResult.Failed(e.javaClass.simpleName, e.message ?: "<no message>")
        } finally {
            try {
                inbox?.takeIf { it.isOpen }?.close(expungeOnClose)
            } catch (_: Exception) {
            }
            try {
                store?.takeIf { it.isConnected }?.close()
            } catch (_: Exception) {
            }
        }
    }

    private fun closeSilently(inbox: Folder?, store: Store?) {
        try {
            inbox?.takeIf { it.isOpen }?.close(false)
        } catch (_: Exception) {
        }
        try {
            store?.takeIf { it.isConnected }?.close()
        } catch (_: Exception) {
        }
    }

    companion object {
        fun callerNumber(address: String?): String? =
            address?.substringBefore('@')?.trim()?.takeIf { it.isNotEmpty() }

        private const val LOG_TAG = "VvmImapClient"
        private const val CONNECT_TIMEOUT_MS = 15_000
        private const val READ_TIMEOUT_MS = 30_000
        private const val MAX_MIME_DEPTH = 10

        private val PROBED_CAPABILITIES = listOf(
            "IMAP4rev1",
            "IMAP4",
            "STARTTLS",
            "LOGINDISABLED",
            "AUTH=PLAIN",
            "AUTH=LOGIN",
            "AUTH=CRAM-MD5",
            "AUTH=DIGEST-MD5",
            "AUTH=XOAUTH2",
            "AUTH=OAUTHBEARER",
            "UIDPLUS",
            "IDLE",
            "NAMESPACE",
            "COMPRESS=DEFLATE",
        )

        private val DURATION_HEADERS = listOf(
            "Content-Duration",
            "X-Content-Duration",
            "X-Voice-Message-Length",
            "X-CNS-Voice-Message-Length",
        )
    }
}
