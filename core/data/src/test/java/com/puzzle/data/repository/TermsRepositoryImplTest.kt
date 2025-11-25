package com.puzzle.data.repository

import com.puzzle.data.source.term.FakeLocalTermDataSource
import com.puzzle.data.source.term.FakeTermDataSource
import com.puzzle.data.source.term.FakeTermDataSource.Companion.DUMMY_TERM_RESPONSE
import com.puzzle.network.model.UNKNOWN_INT
import com.puzzle.network.model.terms.TermResponse
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.collections.first

class TermsRepositoryImplTest {
    private lateinit var termDataSource: FakeTermDataSource
    private lateinit var localTermDataSource: FakeLocalTermDataSource
    private lateinit var termsRepository: TermsRepositoryImpl

    @BeforeEach
    fun setUp() {
        termDataSource = FakeTermDataSource()
        localTermDataSource = FakeLocalTermDataSource()
        termsRepository = TermsRepositoryImpl(termDataSource, localTermDataSource)
    }

    @Test
    fun `약관을 새로 갱신할 경우 id값이 올바르게 내려오지 않은 약관은 무시한다`() = runTest {
        //given
        val invalidTerms = listOf(
            TermResponse(
                termId = null,
                title = null,
                content = null,
                required = null,
                startDate = null,
            ),
            TermResponse(
                termId = 2,
                title = "Valid2",
                content = "Content2",
                required = false,
                startDate = "2024-06-01T00:00:00"
            )
        )
        termDataSource.setTerms(invalidTerms)

        // when
        val actual = termsRepository.getTerms()

        // then
        assertTrue(actual.all { it.id != UNKNOWN_INT })
        assertTrue(actual.size == 1)
    }

    @Test
    fun `갱신한 데이터는 로컬 데이터베이스에 저장한다`() = runTest {
        // given
        val validTerms = listOf(
            TermResponse(
                termId = 1,
                title = "Valid1",
                content = "Content1",
                required = true,
                startDate = "2024-06-01T00:00:00"
            ),
            TermResponse(
                termId = 2,
                title = "Valid2",
                content = "Content2",
                required = false,
                startDate = "2024-06-01T00:00:00"
            )
        )
        termDataSource.setTerms(validTerms)

        // when
        termsRepository.getTerms()

        // then
        val actual = localTermDataSource.terms.first()!!
        assertTrue(actual.size == validTerms.size)
        assertTrue(
            actual.zip(validTerms).all { (stored, response) ->
                stored.id == response.termId &&
                        stored.title == response.title &&
                        stored.content == response.content &&
                        stored.required == response.required
            }
        )
    }

    @Test
    fun `로컬이 비어있을 때 Terms API fallback이 발생한다`() = runTest {
        // given
        // localTermDataSource 현재 비어있음 (FakeLocalTermDataSource 초기 상태, API Fallback 유도 조건)
        termDataSource.setTerms(listOf(DUMMY_TERM_RESPONSE))

        // when
        val result = termsRepository.getTerms()

        // then
        assertEquals(1, termDataSource.loadTermsCallCount)

        assertEquals(1, result.size)

        val saved = localTermDataSource.terms.first()
        assertEquals(1, saved?.size)
        assertEquals(result.first(), saved?.first())
    }
}
