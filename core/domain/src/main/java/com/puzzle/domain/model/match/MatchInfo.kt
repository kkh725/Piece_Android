package com.puzzle.domain.model.match

data class MatchInfo(
    val matchId: Int, // 식별자로 사용
    val matchedUserId: Int,
    val matchStatus: MatchStatus,
    val matchType: MatchType,
    val description: String,
    val nickname: String,
    val birthYear: String,
    val location: String,
    val job: String,
    val matchedValueCount: Int,
    val matchedValueList: List<String>,
    val isBlocked: Boolean,
    val matchedDateTime: String,
    val imageViewed : Boolean,
    val contactViewed : Boolean,
    val isExpanded : Boolean
)

enum class MatchType {
    /** 기본 10시마다 들어오는 매치 */
    BASIC,

    /** 나에 의해 생성된 매치(무료) */
    TRIAL,

    /** 나에 의해 생성된 매치(유료) */
    PREMIUM,

    /** 상대에 의해 생성된 매치 */
    AUTO,

    /** 오류 */
    UNKNOWN;

    companion object {
        fun create(value: String?): MatchType {
            if (value.isNullOrBlank()) return UNKNOWN

            return entries.find { it.name.equals(value, ignoreCase = true) }
                ?: UNKNOWN
        }
    }
}

enum class MatchStatus {
    /** 자신이 매칭 조각 열람 전 */
    BEFORE_OPEN,

    /** 자신은 매칭조각 열람, 상대는 매칭 수락 안함(열람했는지도 모름) */
    WAITING,

    /** 자신은 수락, 상대는 모름 */
    RESPONDED,

    /** 상대만 수락 */
    GREEN_LIGHT,

    /** 둘 다 수락 */
    MATCHED,

    /** 내가 거절했을 때 */
    REFUSED,

    /** 오류 */
    UNKNOWN;

    companion object {
        fun create(value: String?): MatchStatus {
            return MatchStatus.entries.firstOrNull { it.name == value } ?: UNKNOWN
        }
    }
}

