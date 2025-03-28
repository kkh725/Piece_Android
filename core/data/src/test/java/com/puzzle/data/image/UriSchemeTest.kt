package com.puzzle.data.image

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class UriSchemeTest {
    @ParameterizedTest
    @ValueSource(
        strings = [
            "content://sample/path",
            "file://sample/path",
        ]
    )
    fun `content와 file 스킴은 Local URI이다`(uri: String) {
        // when
        val result = UriScheme.isLocalUri(uri)

        // then
        assertTrue(result)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "http://sample/path",
            "https://sample/path",
        ]
    )
    fun `http와 https 스킴은 Local URI가 아니다`(uri: String) {
        // when
        val result = UriScheme.isLocalUri(uri)

        // then
        assertFalse(result, "URI '$uri'는 Local URI가 아니어야 합니다.")
    }
}
