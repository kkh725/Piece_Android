package com.puzzle.testing.domain.model.match

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus

object MockMatchInfo {
    fun default(
        matchStatus: MatchStatus = MatchStatus.BEFORE_OPEN,
        matchId: Int = 1,
        matchedUserId: Int = 100,
        remainMatchingUpdateTimeInSec: Long = System.currentTimeMillis() / 1000,
    ): MatchInfo = MatchInfo(
        matchId = matchId,
        matchedUserId = matchedUserId,
        matchStatus = matchStatus,
        description = "상대방 소개글입니다.",
        nickname = "닉네임",
        birthYear = "1995",
        location = "서울",
        job = "개발자",
        matchedValueCount = 3,
        matchedValueList = listOf("책 좋아함", "운동 좋아함", "MBTI: INFP"),
        blocked = false,
        remainMatchingUpdateTimeInSec = remainMatchingUpdateTimeInSec,
    )
}
