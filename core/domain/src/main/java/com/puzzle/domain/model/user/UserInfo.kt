package com.puzzle.domain.model.user

data class UserInfo(
    val userId: Int,
    val userRole: UserRole,
    val profileStatus: ProfileStatus,
    val isApprovalExpired: Boolean // 승인 후 24시간 여부
)
