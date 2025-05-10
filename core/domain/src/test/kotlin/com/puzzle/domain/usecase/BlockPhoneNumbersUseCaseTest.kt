package com.puzzle.domain.usecase

import com.puzzle.domain.repository.FakeMatchingRepository
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.domain.usecase.match.BlockPhoneNumbersUseCase
import org.junit.jupiter.api.BeforeEach

class BlockPhoneNumbersUseCaseTest {

    private lateinit var blockPhoneNumbersUseCase: BlockPhoneNumbersUseCase
    private lateinit var matchingRepository: MatchingRepository

    @BeforeEach
    fun setUp() {
        matchingRepository = FakeMatchingRepository()
        blockPhoneNumbersUseCase = BlockPhoneNumbersUseCase(matchingRepository)
    }
}
