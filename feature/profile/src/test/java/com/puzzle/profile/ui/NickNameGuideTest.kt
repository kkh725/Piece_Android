package com.puzzle.profile.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class NickNameGuideTest {

    @ParameterizedTest
    @ValueSource(strings = ["a", "abc", "abcdef"])
    fun `닉네임 길이가 1~6자 이내이면 LENGTH_GUIDE를 반환한다`(nickname: String) {
        // when
        val actual = NickNameGuide.fromLengthCheck(nickname)

        // then
        val expected = NickNameGuide.LENGTH_GUIDE
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["abcdefg", "abcdefgh", "닉네임길이초과"])
    fun `닉네임 길이가 6자를 초과하면 LENGTH_EXCEEDED_ERROR를 반환한다`(nickname: String) {
        // when
        val actual = NickNameGuide.fromLengthCheck(nickname)

        // then
        val expected = NickNameGuide.LENGTH_EXCEEDED_ERROR
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["a", "abc", "abcdef"])
    fun `닉네임이 저장 가능하면 true를 반환한다`(nickname: String) {
        // when
        val actual = NickNameGuide.isSavable(nickname)

        // then
        val expected = true
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "abcdefg", "너무긴닉네임이에요"])
    fun `닉네임이 비어있거나 너무 길면 저장 불가능하므로 false를 반환한다`(nickname: String) {
        // when
        val actual = NickNameGuide.isSavable(nickname)

        // then
        val expected = false
        assertEquals(expected, actual)
    }
}
