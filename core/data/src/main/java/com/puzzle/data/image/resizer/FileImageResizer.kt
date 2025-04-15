package com.puzzle.data.image.resizer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject

class FileImageResizer @Inject constructor() : ImageResizer() {
    override fun decodeBitmap(uri: String, width: Int, height: Int): Bitmap {
        val file = File(uri)
        require(file.exists()) { "File does not exist: $uri" }

        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        FileInputStream(file).use {
            BitmapFactory.decodeStream(it, null, options)
        }

        options.inSampleSize = calculateInSampleSize(options, width, height)
        options.inJustDecodeBounds = false

        return FileInputStream(file).use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalStateException("Decode 실패")
    }

    override fun readOrientation(uri: String): Int {
        val file = File(uri)
        val exif = ExifInterface(file.absolutePath)
        return exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
        )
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
