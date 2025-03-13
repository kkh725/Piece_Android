package com.puzzle.domain.model.match

import com.puzzle.common.SECOND_IN_MILLIS

data class MatchInfo(
    val matchId: Int,
    val matchedUserId: Int,
    val matchStatus: MatchStatus,
    val description: String,
    val nickname: String,
    val birthYear: String,
    val location: String,
    val job: String,
    val matchedValueCount: Int,
    val matchedValueList: List<String>,
    val blocked: Boolean,
    val remainMatchingUpdateTimeInSec: Long = System.currentTimeMillis() / SECOND_IN_MILLIS,
)

enum class MatchStatus {
    // 자신이 매칭 조각 열람 전
    BEFORE_OPEN,

    // 자신은 매칭조각 열람, 상대는 매칭 수락 안함(열람했는지도 모름)
    WAITING,

    // 자신은 수락, 상대는 모름
    RESPONDED,

    // 자신은 열람만, 상대는 수락
    GREEN_LIGHT,

    // 둘다 수락
    MATCHED,

    // 내가 거절했을 때
    REFUSED,

    // 오류
    UNKNOWN;

    companion object {
        fun create(value: String?): MatchStatus {
            return MatchStatus.entries.firstOrNull { it.name == value } ?: UNKNOWN
        }
    }
}
