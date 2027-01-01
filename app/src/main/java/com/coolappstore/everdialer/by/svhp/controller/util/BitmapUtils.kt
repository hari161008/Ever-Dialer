package com.coolappstore.everdialer.by.svhp.controller.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

/**
 * Decodes a bitmap from [uri] downsampled with `inSampleSize` so neither dimension
 * substantially exceeds [maxDim], avoiding multi-megabyte full-resolution allocations
 * that can trigger OutOfMemoryError or long GC pauses.
 */
fun decodeSampledBitmapFromUri(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val outW = boundsOpts.outWidth
        val outH = boundsOpts.outHeight
        var sampleSize = 1
        if (outW > 0 && outH > 0) {
            while (outW / (sampleSize * 2) >= maxDim && outH / (sampleSize * 2) >= maxDim) {
                sampleSize *= 2
            }
        }
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    } catch (_: OutOfMemoryError) {
        null
    } catch (_: Throwable) {
        null
    }
}
