package com.puzzle.network.model.user

import com.puzzle.domain.model.match.MatchingAgeSpec
import com.puzzle.domain.model.user.UserSetting
import kotlinx.serialization.Serializable

@Serializable
data class GetSettingInfoResponse(
    val isNotificationEnabled: Boolean?,
    val isAcquaintanceBlockEnabled: Boolean?,
    val allowedMinAge: Int?,
    val allowedMaxAge: Int?,
) {
    fun toDomain() = UserSetting(
        isNotificationEnabled = isNotificationEnabled ?: false,
        isAcquaintanceBlockEnabled = isAcquaintanceBlockEnabled ?: false,
        allowedMinAge = (allowedMinAge ?: MatchingAgeSpec.MIN).coerceAtLeast(MatchingAgeSpec.MIN),
        allowedMaxAge = (allowedMaxAge ?: MatchingAgeSpec.MAX).coerceAtMost(MatchingAgeSpec.MAX)
    )
}
