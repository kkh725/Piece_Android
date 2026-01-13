package com.puzzle.testing.domain.model.user

import com.puzzle.domain.model.user.ProfileStatus
import com.puzzle.domain.model.user.UserInfo
import com.puzzle.domain.model.user.UserRole

object MockUserInfo {

    fun default(
        userId: Int = 1,
        userRole: UserRole = UserRole.USER,
        profileStatus: ProfileStatus = ProfileStatus.APPROVED,
    ): UserInfo {
        return UserInfo(
            userId = userId,
            userRole = userRole,
            profileStatus = profileStatus,
            isApprovalExpired = true,
        )
    }
}
