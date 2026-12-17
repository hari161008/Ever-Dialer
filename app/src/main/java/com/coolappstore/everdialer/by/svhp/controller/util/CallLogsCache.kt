package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import com.coolappstore.everdialer.by.svhp.modal.data.CallLogEntry
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromStream
import java.io.File

/**
 * Disk- and memory-backed cache for the resolved call logs list, mirroring [ContactsCache].
 *
 * Keeps the last-known call logs immediately available on cold and warm starts (0ms to render),
 * preventing spinner delays and avoiding expensive full queries before the UI first displays.
 * Stored in [Context.getFilesDir] so the Android OS does not clear it under storage pressure.
 */
object CallLogsCache {

    private const val CACHE_FILE_NAME = "call_logs_cache.json"
    private const val FULL_FLAG_FILE_NAME = "call_logs_cache_full_v2.flag"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    private val writeLock = Any()

    @Volatile
    private var inMemoryCache: List<CallLogEntry>? = null

    fun getInMemoryCache(): List<CallLogEntry>? = inMemoryCache

    fun setInMemoryCache(logs: List<CallLogEntry>) {
        inMemoryCache = logs
    }

    private fun cacheFile(context: Context): File =
        File(context.filesDir, CACHE_FILE_NAME)

    @OptIn(ExperimentalSerializationApi::class)
    private fun decodeFileStreaming(file: File): List<CallLogEntry> {
        if (!file.exists() || file.length() == 0L) return emptyList()
        return file.inputStream().buffered().use { stream ->
            json.decodeFromStream<List<CallLogEntry>>(stream)
        }
    }

    /**
     * Reads the cached call logs from memory or disk. Safe to call from background thread.
     * Migrates from legacy cacheDir if present.
     */
    fun read(context: Context): List<CallLogEntry> {
        inMemoryCache?.let { if (it.isNotEmpty()) return it }
        return try {
            val file = cacheFile(context)
            if (!file.exists()) {
                // Check legacy cache in cacheDir if present
                val legacyFile = File(context.cacheDir, CACHE_FILE_NAME)
                if (legacyFile.exists()) {
                    val parsed = decodeFileStreaming(legacyFile)
                    if (parsed.isNotEmpty()) {
                        inMemoryCache = parsed
                        write(context, parsed)
                    }
                    try { legacyFile.delete() } catch (_: Throwable) {}
                    return parsed
                }
                return emptyList()
            }
            val logs = decodeFileStreaming(file)
            inMemoryCache = logs
            logs
        } catch (_: Throwable) {
            emptyList()
        }
    }

    /**
     * Writes [logs] to disk and memory atomically using streaming I/O so large histories
     * never allocate a single multi-megabyte JSON string in memory.
     */
    fun write(context: Context, logs: List<CallLogEntry>) {
        inMemoryCache = logs
        synchronized(writeLock) {
            val tmp = File(context.filesDir, "$CACHE_FILE_NAME.tmp")
            try {
                tmp.outputStream().bufferedWriter(Charsets.UTF_8).use { writer ->
                    writer.write("[")
                    for (i in logs.indices) {
                        if (i > 0) writer.write(",")
                        writer.write(json.encodeToString(logs[i]))
                    }
                    writer.write("]")
                }
                val dest = cacheFile(context)
                if (!tmp.renameTo(dest)) {
                    tmp.copyTo(dest, overwrite = true)
                    tmp.delete()
                }
            } catch (_: Throwable) {
                try { tmp.delete() } catch (_: Throwable) {}
                // Best-effort
            }
        }
    }

    fun clear(context: Context) {
        inMemoryCache = null
        try {
            cacheFile(context).delete()
            File(context.filesDir, FULL_FLAG_FILE_NAME).delete()
        } catch (_: Exception) {}
    }

    fun isFullCacheSaved(context: Context): Boolean = try {
        File(context.filesDir, FULL_FLAG_FILE_NAME).exists()
    } catch (_: Exception) {
        false
    }

    fun markFullCacheSaved(context: Context, isFull: Boolean) {
        try {
            val flag = File(context.filesDir, FULL_FLAG_FILE_NAME)
            if (isFull) {
                if (!flag.exists()) flag.createNewFile()
            } else if (flag.exists()) {
                flag.delete()
            }
        } catch (_: Exception) {}
    }
}
