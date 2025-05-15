package com.puzzle.data.image

import java.io.ByteArrayInputStream
import java.io.InputStream

class SpyImageResizeProcessor : ImageResizeProcessor {
    var resizeImageCallCount = 0
        private set

    override fun resizeImage(
        uri: String,
        width: Int,
        height: Int
    ): InputStream {
        resizeImageCallCount++
        return ByteArrayInputStream(ByteArray(0))
    }
}
