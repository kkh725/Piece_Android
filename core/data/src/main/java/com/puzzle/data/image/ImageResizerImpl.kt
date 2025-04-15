package com.puzzle.data.image

import androidx.core.net.toUri
import java.io.InputStream
import javax.inject.Inject

class ImageResizerImpl @Inject constructor(
    private val fileResizer: FileImageResizer,
    private val contentResizer: ContentImageResizer,
) : ImageResizer() {

    override fun resizeImage(uri: String, width: Int, height: Int): InputStream {
        val parsedUri = uri.toUri()

        return when (parsedUri.scheme) {
            UriScheme.FILE.scheme, null -> fileResizer.resizeImage(uri, width, height)
            UriScheme.CONTENT.scheme -> contentResizer.resizeImage(uri, width, height)
            else -> throw IllegalArgumentException("지원하지 않는 URI 스킴입니다: $uri")
        }
    }
}
