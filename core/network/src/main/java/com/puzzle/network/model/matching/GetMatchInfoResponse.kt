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
    val matchId: Int?,
    val matchedUserId: Int?,
    val matchStatus: String?,
    val description: String?,
    val nickname: String?,
    val birthYear: String?,
    val location: String?,
    val job: String?,
    val isBlocked : Boolean? = null,
    val matchedValueCount: Int?,
    val matchedValueList: List<String>?,
    val matchedDateTime: String? = null
) {
    fun toDomain(matchType: MatchType) = MatchInfo(
        matchId = matchId ?: UNKNOWN_INT,
        matchedUserId = matchedUserId ?: UNKNOWN_INT,
        matchType = matchType,
        matchStatus = MatchStatus.create(matchStatus),
        description = description ?: "",
        nickname = nickname ?: UNKNOWN_STRING,
        birthYear = birthYear ?: UNKNOWN_STRING,
        location = location ?: UNKNOWN_STRING,
        job = job ?: UNKNOWN_STRING,
        isBlocked = isBlocked ?: false,
        matchedValueCount = matchedValueCount ?: UNKNOWN_INT,
        matchedValueList = matchedValueList ?: emptyList(),
        matchedDateTime = formatIsoToDate(matchedDateTime ?: UNKNOWN_STRING),
        isExpanded = false
    )
}
