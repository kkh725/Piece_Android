package com.puzzle.domain.usecase.profile

import com.puzzle.domain.model.profile.ValueTalkQuestion
import com.puzzle.domain.spy.repository.SpyProfileRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class GetValueTalkQuestionsUseCaseTest {
    private lateinit var spyProfileRepository: SpyProfileRepository
    private lateinit var getValueTalkQuestionsUseCase: GetValueTalkQuestionsUseCase

    @BeforeEach
    fun setup() {
        spyProfileRepository = SpyProfileRepository()
        getValueTalkQuestionsUseCase = GetValueTalkQuestionsUseCase(spyProfileRepository)
    }

    @Test
    fun `로컬에서 데이터를 불러오다가 실패했을 경우 서버 데이터를 불러온다`() = runTest {
        // Given
        val remoteValueTalkQuestions = dummyValueTalkQuestions
        spyProfileRepository.setRemoteValueTalkQuestions(remoteValueTalkQuestions)

        // When
        val result = getValueTalkQuestionsUseCase()

        // Then
        assertEquals(remoteValueTalkQuestions, result.getOrNull())
        assertEquals(1, spyProfileRepository.loadValueTalkQuestionsCallCount)
    }

    @Test
    fun `로컬에서 데이터를 성공적으로 불러올 경우 서버 요청을 하지 않는다`() = runTest {
        // Given
        val localValueTalkQuestions = dummyValueTalkQuestions
        spyProfileRepository.setLocalValueTalkQuestions(localValueTalkQuestions)

        // When
        val result = getValueTalkQuestionsUseCase()

        // Then
        assertEquals(localValueTalkQuestions, result.getOrNull())
        assertEquals(0, spyProfileRepository.loadValueTalkQuestionsCallCount)
    }

    private val dummyValueTalkQuestions = listOf(
        ValueTalkQuestion(
            id = 1,
            category = "커리어",
            title = "나의 개발 여정",
            placeholder = "",
            guides = emptyList(),
        ),
        ValueTalkQuestion(
            id = 2,
            category = "라이프스타일",
            title = "일과 삶의 균형",
            placeholder = "",
            guides = emptyList(),
        )
    )
}
