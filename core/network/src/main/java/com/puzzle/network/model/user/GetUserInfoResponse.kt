package com.puzzle.network.model.user

import com.puzzle.common.formatIsoToDate
import com.puzzle.common.isOver24Hours
import com.puzzle.domain.model.user.ProfileStatus
import com.puzzle.domain.model.user.UserInfo
import com.puzzle.domain.model.user.UserRole
import com.puzzle.network.model.UNKNOWN_INT
import kotlinx.serialization.Serializable

@Serializable
data class GetUserInfoResponse(
    val userId: Int?,
    val profileStatus: String?,
    val role: String?,
    val approvedAt: String? = null, // 심사 허용 시각. pending -> null
    val hasRoleChanged: Boolean? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
) {
    fun toDomain() = UserInfo(
        userId = userId ?: UNKNOWN_INT,
        userRole = UserRole.create(role),
        profileStatus = ProfileStatus.create(profileStatus),
        isApprovalExpired = approvedAt?.let { formatIsoToDate(it).isOver24Hours() } ?: false
    )
}
