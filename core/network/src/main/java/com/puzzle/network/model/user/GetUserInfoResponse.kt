package com.puzzle.network.model.user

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
    val hasRoleChanged: Boolean?,
    val accessToken: String?,
    val refreshToken: String?,
) {
    fun toDomain() = UserInfo(
        userId = userId ?: UNKNOWN_INT,
        userRole = UserRole.create(role),
        profileStatus = ProfileStatus.create(profileStatus),
    )
}
