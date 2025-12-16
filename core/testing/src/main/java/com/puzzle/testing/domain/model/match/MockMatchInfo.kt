package com.puzzle.testing.domain.model.match

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object MockMatchInfo {
    fun default(
        matchStatus: MatchStatus = MatchStatus.BEFORE_OPEN,
        matchId: Int = 1,
        matchedUserId: Int = 100,
        matchType: MatchType = MatchType.BASIC,
    ): MatchInfo = MatchInfo(
        matchId = matchId,
        matchedUserId = matchedUserId,
        matchType = matchType,
        matchStatus = matchStatus,
        description = "상대방 소개글입니다.",
        nickname = "닉네임",
        birthYear = "1995",
        location = "서울",
        job = "개발자",
        matchedValueCount = 3,
        matchedValueList = listOf("책 좋아함", "운동 좋아함", "MBTI: INFP"),
        matchedDateTime = get23HoursAgoFormattedTime(),
        isExpanded = false,
        imageViewed = false,
        contactViewed = false,
        isBlocked = false,
    )

    private fun get23HoursAgoFormattedTime(zoneId: String = "Asia/Seoul"): String {
        val now = LocalDateTime.now(ZoneId.of(zoneId))
        val time23HoursAgo = now.minusHours(23)
        val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")
        return time23HoursAgo.format(formatter)
    }
}
