package com.puzzle.data.image.resizer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.net.toUri
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ContentImageResizer @Inject constructor(
    @ApplicationContext private val context: Context
) : ImageResizer() {

    override fun decodeBitmap(uri: String, width: Int, height: Int): Bitmap {
        val parsedUri = uri.toUri()

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        context.contentResolver.openInputStream(parsedUri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }

        options.inSampleSize = calculateInSampleSize(options, width, height)
        options.inJustDecodeBounds = false

        return context.contentResolver.openInputStream(parsedUri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalStateException("Decode 실패")
    }

    override fun readOrientation(uri: String): Int {
        val parsedUri = uri.toUri()
        return context.contentResolver.openInputStream(parsedUri)?.use {
            ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqW: Int, reqH: Int): Int {
        val (h, w) = options.outHeight to options.outWidth
        var inSampleSize = 1
        while (h / inSampleSize >= reqH && w / inSampleSize >= reqW) {
            inSampleSize *= 2
        }
        return inSampleSize
    }
}
