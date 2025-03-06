package com.puzzle.domain.model.user

data class UserInfo(
    val userId: Int,
    val userRole: UserRole,
    val profileStatus: ProfileStatus,
)
