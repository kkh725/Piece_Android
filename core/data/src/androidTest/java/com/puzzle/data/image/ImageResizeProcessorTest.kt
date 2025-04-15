package com.puzzle.data.image

import com.puzzle.data.image.resizer.ContentImageResizer
import com.puzzle.data.image.resizer.FileImageResizer
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream

class ImageResizeProcessorTest {

    private lateinit var fileResizer: FileImageResizer
    private lateinit var contentResizer: ContentImageResizer
    private lateinit var imageResizer: ImageResizeProcessor

    private val dummyInputStream = ByteArrayInputStream("dummy".toByteArray())

    @Before
    fun setUp() {
        // 실제로 이미지를 준비하고 리사이징 결과를 도출할 수 없으므로 횟수만으로 판단
        fileResizer = mockk()
        contentResizer = mockk()
        imageResizer = ImageResizeProcessor(fileResizer, contentResizer)
    }

    @Test
    fun `file_uri는_FileResizer를_호출한다`() {
        // given
        val fileUri = "file:///some/image.jpg"
        every { fileResizer.resizeImage(fileUri, any(), any()) } returns dummyInputStream

        // when
        imageResizer.resizeImage(fileUri)

        // then
        verify(exactly = 1) { fileResizer.resizeImage(fileUri, any(), any()) }
        verify(exactly = 0) { contentResizer.resizeImage(any(), any(), any()) }
    }

    @Test
    fun `content_uri는_ContentResizer를_호출한다`() {
        // given
        val contentUri = "content://media/images/1"
        every { contentResizer.resizeImage(contentUri, any(), any()) } returns dummyInputStream

        // when
        imageResizer.resizeImage(contentUri)

        // then
        verify(exactly = 1) { contentResizer.resizeImage(contentUri, any(), any()) }
        verify(exactly = 0) { fileResizer.resizeImage(any(), any(), any()) }
    }
}
