package com.puzzle.profile.graph.register.contract

import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuideMessage
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegisterProfileStateTest {

    private fun correctState(): RegisterProfileState {
        return RegisterProfileState(
            imageUrlInputState = InputState.DEFAULT,
            descriptionInputState = InputState.DEFAULT,
            birthdateInputState = InputState.DEFAULT,
            locationInputState = InputState.DEFAULT,
            heightInputState = InputState.DEFAULT,
            weightInputState = InputState.DEFAULT,
            jobInputState = InputState.DEFAULT,
            isSmokeInputState = InputState.DEFAULT,
            isSnsActiveInputState = InputState.DEFAULT,
            contactsInputState = InputState.DEFAULT,
            nickNameGuideMessage = NickNameGuideMessage.AVAILABLE
        )
    }

    @Test
    fun `기본 프로필을 모두 입력하고 닉네임 중복 검사도 통과했을 경우 경고하지 않는다`() {
        // given
        val state = correctState()

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertFalse(actual)
    }

    @Test
    fun `기본 프로필 중 하나라도 작성하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(weightInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `프로필 사진을 등록하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(imageUrlInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `자기소개를 작성하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(descriptionInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `생년월일을 입력하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(birthdateInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `거주지를 입력하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(locationInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `키를 입력하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(heightInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `몸무게를 입력하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(weightInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `직업을 입력하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(jobInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `흡연 여부를 선택하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(isSmokeInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `SNS 활동 여부를 선택하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(isSnsActiveInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `연락처 정보를 입력하지 않으면 경고한다`() {
        // given
        val state = correctState().copy(contactsInputState = InputState.WARNING)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `닉네임 중복 검사를 하지 않으면 경고한다`() {
        // given
        val state =
            correctState().copy(nickNameGuideMessage = NickNameGuideMessage.LENGTH_GUIDE)

        // when
        val actual = state.isInputFieldIncomplete

        // then
        assertTrue(actual)
    }
}
