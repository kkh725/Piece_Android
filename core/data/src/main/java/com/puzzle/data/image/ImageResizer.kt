package com.puzzle.data.image

import java.io.InputStream

abstract class ImageResizer {
    abstract fun resizeImage(uri: String, width: Int = 512, height: Int = 512): InputStream
}
