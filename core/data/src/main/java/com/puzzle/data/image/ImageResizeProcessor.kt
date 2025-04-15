package com.puzzle.data.image

import androidx.core.net.toUri
import com.puzzle.data.image.resizer.ContentImageResizer
import com.puzzle.data.image.resizer.FileImageResizer
import java.io.InputStream
import javax.inject.Inject

class ImageResizeProcessor @Inject constructor(
    private val fileResizer: FileImageResizer,
    private val contentResizer: ContentImageResizer,
) {
    fun resizeImage(uri: String, width: Int = 512, height: Int = 512): InputStream {
        return when (uri.toUri().scheme?.lowercase()) {
            UriScheme.FILE.scheme, null -> fileResizer.resizeImage(uri, width, height)
            UriScheme.CONTENT.scheme -> contentResizer.resizeImage(uri, width, height)
            else -> throw IllegalArgumentException("지원하지 않는 URI 스킴입니다: $uri")
        }
    }
}
