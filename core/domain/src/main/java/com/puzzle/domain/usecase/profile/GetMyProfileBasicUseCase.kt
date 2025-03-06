package com.puzzle.domain.usecase.profile

import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.profile.MyProfileBasic
import com.puzzle.domain.repository.ProfileRepository
import javax.inject.Inject

class GetMyProfileBasicUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(): Result<MyProfileBasic> = suspendRunCatching {
        profileRepository.retrieveMyProfileBasic()
            ?: run {
                profileRepository.loadMyProfileBasic().getOrThrow()
                profileRepository.retrieveMyProfileBasic()!!
            }
    }
}
