package com.puzzle.domain.usecase.profile

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.repository.ProfileRepository
import javax.inject.Inject

class GetMyValueTalksUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(): Result<List<MyValueTalk>> = suspendRunCatching {
        profileRepository.retrieveMyValueTalks()
            ?: run {
                profileRepository.loadMyValueTalks().getOrThrow()
                profileRepository.retrieveMyValueTalks()!!
            }
    }
}
