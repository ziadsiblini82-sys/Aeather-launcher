package com.aether.os.feature.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

/**
 * Memory-safe bitmap loader for custom wallpaper URIs.
 * Uses power-of-two subsampling so 3–4 GB RAM devices (e.g., Galaxy A07)
 * never hit OutOfMemoryError when decoding high-megapixel photos.
 */
object AetherWallpaperLoader {
    fun loadSampledBitmap(
        context: Context,
        uriString: String,
        targetWidth: Int = 1080,
        targetHeight: Int = 2400
    ): Bitmap? {
        return try {
            val uri = Uri.parse(uriString)
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            var sampleSize = 1
            while ((boundsOpts.outWidth / sampleSize) > targetWidth * 2 ||
                (boundsOpts.outHeight / sampleSize) > targetHeight * 2
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }
}
