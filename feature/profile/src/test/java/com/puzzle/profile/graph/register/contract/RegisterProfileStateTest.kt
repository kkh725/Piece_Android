package com.puzzle.profile.graph.register.contract

import com.puzzle.domain.model.profile.AnswerOption
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.profile.graph.register.model.ValuePickRegisterRO
import com.puzzle.profile.graph.register.model.ValueTalkRegisterRO
import com.puzzle.profile.graph.valuetalk.contract.ValueTalkState
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuideMessage
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegisterProfileStateTest {

    private val dummyValuePickAnswerOptions = listOf(
        AnswerOption(number = 1, content = "선택지1"),
        AnswerOption(number = 2, content = "선택지2")
    )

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

    @Test
    fun `가치관 Pick 중 선택하지 않은 것이 있으면 경고한다`() {
        // given
        val incompleteValuePicks = listOf(
            ValuePickRegisterRO(
                id = 1,
                category = "성향",
                question = "Q1",
                answerOptions = dummyValuePickAnswerOptions,
                selectedAnswer = 1
            ),
            ValuePickRegisterRO(
                id = 2,
                category = "성향",
                question = "Q2",
                answerOptions = dummyValuePickAnswerOptions,
                selectedAnswer = null
            ),
        )
        val state = correctState().copy(valuePicks = incompleteValuePicks)

        // when
        val actual = state.isValuePickComplete

        // then
        assertFalse(actual)
    }

    @Test
    fun `가치관 Pick을 모두 선택했을 경우 경고하지 않는다`() {
        // given
        val completeValuePicks = listOf(
            ValuePickRegisterRO(
                id = 1,
                category = "성향",
                question = "Q1",
                answerOptions = dummyValuePickAnswerOptions,
                selectedAnswer = 1
            ),
            ValuePickRegisterRO(
                id = 2,
                category = "성향",
                question = "Q2",
                answerOptions = dummyValuePickAnswerOptions,
                selectedAnswer = 2
            ),
        )
        val state = correctState().copy(valuePicks = completeValuePicks)

        // when
        val actual = state.isValuePickComplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `가치관 Talk 중 30자 이하로 작성된 것이 있으면 경고한다`() {
        // given
        val incompleteValueTalks = listOf(
            ValueTalkRegisterRO(
                id = 1,
                category = "성향",
                title = "Q1",
                guides = emptyList(),
                placeholder = "",
                answer = "", // 30자 이하
            ),
            ValueTalkRegisterRO(
                id = 2,
                category = "성향",
                title = "Q2",
                guides = emptyList(),
                placeholder = "",
                answer = "나는 이 가치관을 중요하게 생각해.",
            ),
        )
        val state = correctState().copy(valueTalks = incompleteValueTalks)

        // when
        val actual = state.isValueTalkComplete

        // then
        assertFalse(actual)
    }

    @Test
    fun `모든 가치관 Talk을 30자 이상 작성했을 경우 경고하지 않는다`() {
        // given
        val completeValueTalks = listOf(
            ValueTalkRegisterRO(
                id = 1,
                category = "성향",
                title = "Q1",
                guides = emptyList(),
                placeholder = "",
                answer = "나는 이 가치관을 중요하게 생각해요. 왜냐하면 이건 30자 이상이기 때문이에요. 진짜 30자 이상이에요? 이제는 맞을거에요.",
            ),
            ValueTalkRegisterRO(
                id = 2,
                category = "성향",
                title = "Q2",
                guides = emptyList(),
                placeholder = "",
                answer = "나는 이 가치관을 중요하게 생각해요. 왜냐하면 이건 30자 이상이기 때문이에요. 진짜 30자 이상이에요? 이제는 맞을거에요.",
            ),
        )
        val state = correctState().copy(valueTalks = completeValueTalks)

        // when
        val actual = state.isValueTalkComplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `30자 이하로 작성된 Talk의 인덱스를 반환한다`() {
        // given
        val incompleteValueTalks = listOf(
            ValueTalkRegisterRO(
                id = 1,
                category = "성향",
                title = "Q1",
                guides = emptyList(),
                placeholder = "",
                answer = "", // 30자 이하
            ),
            ValueTalkRegisterRO(
                id = 2,
                category = "성향",
                title = "Q2",
                guides = emptyList(),
                placeholder = "",
                answer = "나는 이 가치관을 중요하게 생각해.나는 이 가치관을 중요하게 생각해.",
            ),
        )
        val state = correctState().copy(valueTalks = incompleteValueTalks)

        // when
        val actual = state.invalidValueTalkIndexes

        // then
        val expected = setOf(0)
        assertEquals(expected, actual)
    }
}
