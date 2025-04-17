package com.puzzle.profile.graph.valuetalk.contract

import com.puzzle.domain.model.profile.MyValueTalk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ValueTalkStateTest {

    private fun correctState(): ValueTalkState {
        return ValueTalkState(
            valueTalks = listOf(
                MyValueTalk(
                    id = 1,
                    questionId = 1,
                    category = "성향",
                    title = "Q1",
                    answer = "나는 이 가치관을 중요하게 생각해요. 이건 30자 이상이에요. 나는 이 가치관을 중요하게 생각해요. 이건 30자 이상이에요.",
                    summary = "",
                    guides = emptyList(),
                    placeholder = ""
                ),
                MyValueTalk(
                    id = 2,
                    questionId = 2,
                    category = "성향",
                    title = "Q2",
                    answer = "이 대답은 정말로 충분한 길이입니다. 괜찮아요! 이 대답은 정말로 충분한 길이입니다. 괜찮아요!",
                    summary = "",
                    guides = emptyList(),
                    placeholder = ""
                )
            )
        )
    }

    @Test
    fun `가치관 Talk 중 30자 이하로 작성된 것이 있으면 경고한다`() {
        // given
        val state = ValueTalkState(
            valueTalks = listOf(
                MyValueTalk(
                    id = 1,
                    questionId = 1,
                    category = "성향",
                    title = "Q1",
                    answer = "짧아요", // 30자 이하
                    summary = "",
                    guides = emptyList(),
                    placeholder = ""
                ),
                MyValueTalk(
                    id = 2,
                    questionId = 2,
                    category = "성향",
                    title = "Q2",
                    answer = "이건 충분히 긴 답변입니다. 30자 넘었어요.",
                    summary = "",
                    guides = emptyList(),
                    placeholder = ""
                )
            )
        )

        // when
        val actual = state.isValueTalkComplete

        // then
        assertFalse(actual)
    }

    @Test
    fun `모든 가치관 Talk을 30자 이상 작성했을 경우 경고하지 않는다`() {
        // given
        val state = correctState()

        // when
        val actual = state.isValueTalkComplete

        // then
        assertTrue(actual)
    }

    @Test
    fun `30자 이하로 작성된 Talk의 인덱스를 반환한다`() {
        // given
        val state = ValueTalkState(
            valueTalks = listOf(
                MyValueTalk(
                    id = 1,
                    questionId = 1,
                    category = "성향",
                    title = "Q1",
                    answer = "너무 짧은 텍스트",
                    summary = "",
                    guides = emptyList(),
                    placeholder = ""
                ),
                MyValueTalk(
                    id = 2,
                    questionId = 2,
                    category = "성향",
                    title = "Q2",
                    answer = "충분히 긴 텍스트입니다. 30자를 초과했어요!!!충분히 긴 텍스트입니다. 30자를 초과했어요!!!",
                    summary = "",
                    guides = emptyList(),
                    placeholder = ""
                )
            )
        )

        // when
        val actual = state.invalidValueTalkIndexes

        // then
        val expected = setOf(0)
        assertEquals(expected, actual)
    }
}
