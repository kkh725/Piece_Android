package com.puzzle.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import javax.inject.Inject

class FileImageResizer @Inject constructor() : ImageResizer() {

    override fun resizeImage(uri: String, width: Int, height: Int): InputStream {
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

        val bitmap = FileInputStream(file).use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalStateException("Decode 실패")

        val exif = ExifInterface(file.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
        )
        val rotatedBitmap = rotateBitmap(bitmap, orientation)

        val resizedBitmap = scaleDownBitmap(rotatedBitmap, width, height)

        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
        return ByteArrayInputStream(outputStream.toByteArray())
    }

    private fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDownBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        if (bitmap.width <= maxWidth && bitmap.height <= maxHeight) return bitmap

        val ratioBitmap = bitmap.width.toFloat() / bitmap.height
        val ratioMax = maxWidth.toFloat() / maxHeight

        val finalWidth: Int
        val finalHeight: Int
        if (ratioMax > ratioBitmap) {
            finalHeight = maxHeight
            finalWidth = (maxHeight * ratioBitmap).toInt()
        } else {
            finalWidth = maxWidth
            finalHeight = (maxWidth / ratioBitmap).toInt()
        }

        return bitmap.scale(finalWidth, finalHeight)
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
