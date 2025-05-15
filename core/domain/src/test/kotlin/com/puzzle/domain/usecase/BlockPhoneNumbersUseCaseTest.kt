package com.puzzle.domain.usecase

import com.puzzle.domain.usecase.match.BlockPhoneNumbersUseCase
import com.puzzle.testing.domain.repository.SpyMatchingRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.TestInstance
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BlockPhoneNumbersUseCaseTest {

    private lateinit var blockPhoneNumbersUseCase: BlockPhoneNumbersUseCase
    private lateinit var matchingRepository: SpyMatchingRepository

    @BeforeEach
    fun setUp() {
        matchingRepository = SpyMatchingRepository()
        blockPhoneNumbersUseCase = BlockPhoneNumbersUseCase(matchingRepository)
    }

    private fun phoneNumbersTestScenario() = listOf(
        Arguments.of(
            listOf("821012345678", "01099998888"),  // input
            listOf("01012345678", "01099998888"),   // expected
        ),

        Arguments.of(
            listOf("821112345678", "023456"),       // input
            emptyList<String>(),                    // expected
        ),

        Arguments.of(
            listOf("01012345678"),                  // input
            listOf("01012345678"),                  // expected
        ),

        Arguments.of(
            listOf("01011112222", "821011112222"),  // input
            listOf("01011112222", "01011112222"),   // expected
        ),

        Arguments.of(
            listOf("abcdefg", "821000000000"),      // input
            listOf("01000000000"),                  // expected
        )
    )


    @ParameterizedTest
    @MethodSource("phoneNumbersTestScenario")
    fun `전화번호를 정규화하고 010XXXXXXXX형식만 차단한다`(
        givenInput: List<String>,
        expected: List<String>
    ) = runTest {
        // when
        blockPhoneNumbersUseCase(givenInput)

        // then
        assertEquals(expected, matchingRepository.blockedNumbers)
    }
}
