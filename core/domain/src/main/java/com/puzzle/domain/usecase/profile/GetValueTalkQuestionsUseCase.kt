package com.puzzle.domain.usecase.profile

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.profile.ValueTalkQuestion
import com.puzzle.domain.repository.ProfileRepository
import javax.inject.Inject

class GetValueTalkQuestionsUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(): Result<List<ValueTalkQuestion>> = suspendRunCatching {
        profileRepository.retrieveValueTalkQuestion()
            ?: run {
                profileRepository.loadValueTalkQuestions().getOrThrow()
                profileRepository.retrieveValueTalkQuestion()!!
            }
    }
}
