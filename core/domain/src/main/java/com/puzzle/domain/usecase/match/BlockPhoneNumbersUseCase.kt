package com.puzzle.domain.usecase.match

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.repository.MatchingRepository
import javax.inject.Inject

class BlockPhoneNumbersUseCase @Inject constructor(
    private val matchingRepository: MatchingRepository,
) {
    suspend operator fun invoke(phoneNumbers: List<String>): Result<Unit> = suspendRunCatching {
        val filtered = phoneNumbers
            .mapNotNull { normalizePhoneNumber(it) }
            .filter { it.matches(Regex("^010\\d{8}$")) }

        matchingRepository.blockContacts(filtered)
    }

    // 앞에 붙은 국가번호를 제거합니다 ex) 821012345678 -> 01012345678
    // 휴대폰 번호가 아닌 그 외의 전화번호부에 등록된 번호를 무시합니다 ex) 02112
    private fun normalizePhoneNumber(number: String): String? {
        return when {
            number.startsWith("82") && number.length >= 11 -> {
                val stripped = "0" + number.substring(2)
                stripped
            }

            number.startsWith("010") -> number
            else -> null
        }
    }
}
