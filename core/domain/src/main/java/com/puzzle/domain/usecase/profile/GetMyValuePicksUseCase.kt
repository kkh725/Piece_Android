package com.puzzle.domain.usecase.profile

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.repository.ProfileRepository
import javax.inject.Inject

class GetMyValuePicksUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(): Result<List<MyValuePick>> = suspendRunCatching {
        profileRepository.retrieveMyValuePicks()
            ?: run {
                profileRepository.loadMyValuePicks().getOrThrow()
                profileRepository.retrieveMyValuePicks()!!
            }
    }
}
