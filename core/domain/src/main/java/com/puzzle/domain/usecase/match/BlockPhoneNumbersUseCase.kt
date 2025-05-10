package com.puzzle.domain.usecase.match

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.repository.MatchingRepository
import javax.inject.Inject

class BlockPhoneNumbersUseCase @Inject constructor(
    private val matchingRepository: MatchingRepository,
) {
    suspend operator fun invoke(phoneNumbers: List<String>): Result<Unit> = suspendRunCatching {
        matchingRepository.blockContacts(phoneNumbers)
    }
}
