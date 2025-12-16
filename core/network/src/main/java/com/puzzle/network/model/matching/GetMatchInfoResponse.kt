package com.puzzle.network.model.matching

import com.puzzle.common.formatIsoToDate
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.network.model.UNKNOWN_INT
import com.puzzle.network.model.UNKNOWN_STRING
import kotlinx.serialization.Serializable

@Serializable
data class GetMatchInfoResponse(
    val matchId: Int? = null,
    val matchType: String? = null,
    val createdAt: String? = null,
    val matchedUserId: Int? = null,
    val matchStatus: String? = null,
    val description: String? = null,
    val nickname: String? = null,
    val birthYear: String? = null,
    val location: String? = null,
    val job: String? = null,
    val matchedValueCount: Int? = null,
    val matchedValueList: List<String>? = null,
    val isImageViewed: Boolean? = null,
    val isContactViewed: Boolean? = null,
    val isBlocked: Boolean? = null
) {
    fun toDomain() = MatchInfo(
        matchId = matchId ?: UNKNOWN_INT,
        matchedUserId = matchedUserId ?: UNKNOWN_INT,
        matchType = MatchType.create(matchType),
        matchStatus = MatchStatus.create(matchStatus),
        description = description ?: "",
        nickname = nickname ?: UNKNOWN_STRING,
        birthYear = birthYear?.takeLast(2) ?: UNKNOWN_STRING,
        location = location ?: UNKNOWN_STRING,
        job = job ?: UNKNOWN_STRING,
        isBlocked = isBlocked ?: false,  // 수정
        matchedValueCount = matchedValueCount ?: UNKNOWN_INT,
        matchedValueList = matchedValueList ?: emptyList(),
        matchedDateTime = formatIsoToDate(createdAt ?: UNKNOWN_STRING), // createdAt 사용
        imageViewed = isImageViewed ?: false,
        contactViewed = isContactViewed ?: false,
        isExpanded = false
    )
}
