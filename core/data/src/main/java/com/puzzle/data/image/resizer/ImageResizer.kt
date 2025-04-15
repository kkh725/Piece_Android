package com.puzzle.data.image.resizer

import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.Build
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream

abstract class ImageResizer {
    fun resizeImage(uri: String, width: Int, height: Int): InputStream {
        val bitmap = decodeBitmap(uri, width, height)
        val orientation = readOrientation(uri)
        val rotated = rotateBitmap(bitmap, orientation)
        return compressBitmap(rotated)
    }

    protected abstract fun decodeBitmap(uri: String, width: Int, height: Int): Bitmap
    protected abstract fun readOrientation(uri: String): Int

    protected fun rotateBitmap(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
                matrix.setScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setScale(1f, -1f)
            }

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(270f)
                matrix.postScale(-1f, 1f)
            }

            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    protected fun scaleDownBitmap(bitmap: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        if (bitmap.width <= maxWidth && bitmap.height <= maxHeight) return bitmap

        val ratioBitmap = bitmap.width.toFloat() / bitmap.height
        val ratioMax = maxWidth.toFloat() / maxHeight

        val (finalWidth, finalHeight) = if (ratioMax > ratioBitmap) {
            maxHeight to (maxHeight * ratioBitmap).toInt()
        } else {
            (maxWidth to (maxWidth / ratioBitmap).toInt())
        }

        return bitmap.scale(finalWidth, finalHeight)
    }

    protected fun compressBitmap(bitmap: Bitmap): InputStream {
        val outputStream = ByteArrayOutputStream()

        val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Bitmap.CompressFormat.WEBP_LOSSY
        } else {
            Bitmap.CompressFormat.JPEG
        }

        bitmap.compress(format, 85, outputStream)
        return ByteArrayInputStream(outputStream.toByteArray())
    }
}
