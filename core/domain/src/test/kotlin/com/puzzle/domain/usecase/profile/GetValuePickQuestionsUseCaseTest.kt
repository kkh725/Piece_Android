package com.puzzle.domain.usecase.profile

import com.puzzle.domain.model.profile.AnswerOption
import com.puzzle.domain.model.profile.ValuePickQuestion
import com.puzzle.domain.spy.repository.SpyProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetValuePickQuestionsUseCaseTest {
    private lateinit var spyProfileRepository: SpyProfileRepository
    private lateinit var getValuePickQuestionsUseCase: GetValuePickQuestionsUseCase

    @BeforeEach
    fun setup() {
        spyProfileRepository = SpyProfileRepository()
        getValuePickQuestionsUseCase = GetValuePickQuestionsUseCase(spyProfileRepository)
    }

    @Test
    fun `로컬에서 데이터를 불러오다가 실패했을 경우 서버 데이터를 불러온다`() = runTest {
        // Given
        val remoteValuePickQuestions = dummyValuePickQuestions
        spyProfileRepository.setRemoteValuePickQuestions(remoteValuePickQuestions)

        // When
        val result = getValuePickQuestionsUseCase()

        // Then
        assertEquals(remoteValuePickQuestions, result.getOrNull())
        assertEquals(1, spyProfileRepository.loadValuePickQuestionsCallCount)
    }

    @Test
    fun `로컬에서 데이터를 성공적으로 불러올 경우 서버 요청을 하지 않는다`() = runTest {
        // Given
        val localValuePickQuestions = dummyValuePickQuestions
        spyProfileRepository.setLocalValuePickQuestions(localValuePickQuestions)

        // When
        val result = getValuePickQuestionsUseCase()

        // Then
        assertEquals(localValuePickQuestions, result.getOrNull())
        assertEquals(0, spyProfileRepository.loadValuePickQuestionsCallCount)
    }

    private val dummyValuePickQuestions = listOf(
        ValuePickQuestion(
            id = 1,
            category = "인생의 가치",
            question = "당신에게 가장 중요한 것은 무엇인가요?",
            answerOptions = listOf(
                AnswerOption(1, "성장과 배움"),
                AnswerOption(2, "가족과 관계"),
                AnswerOption(3, "자아실현"),
                AnswerOption(4, "안정과 평화")
            ),
        ),
        ValuePickQuestion(
            id = 2,
            category = "연애관",
            question = "좋은 파트너에게 가장 중요하게 생각하는 것은?",
            answerOptions = listOf(
                AnswerOption(1, "진실성"),
                AnswerOption(2, "공감능력"),
                AnswerOption(3, "지적 호기심"),
                AnswerOption(4, "유머감각")
            ),
        )
    )
}
