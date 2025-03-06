package com.puzzle.domain.usecase.profile

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.profile.MyProfileBasic
import com.puzzle.domain.model.profile.ValuePickQuestion
import com.puzzle.domain.repository.ProfileRepository
import javax.inject.Inject

class GetValuePickQuestionsUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(): Result<List<ValuePickQuestion>> = suspendRunCatching {
        profileRepository.retrieveValuePickQuestion()
            ?: run {
                profileRepository.loadValuePickQuestions().getOrThrow()
                profileRepository.retrieveValuePickQuestion()!!
            }
    }
}
