package com.puzzle.testing.domain.model.profile

import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.profile.AnswerOption
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.model.profile.OpponentProfileBasic
import com.puzzle.domain.model.profile.OpponentValuePick
import com.puzzle.domain.model.profile.OpponentValueTalk

object MockOpponentProfile {

    fun default(matchId: Int = 1): OpponentProfile = OpponentProfile(
        matchId = matchId,
        matchedUserId = 2,
        matchStatus = MatchStatus.WAITING,
        description = "안녕하세요. 운동과 독서를 좋아합니다.",
        nickname = "상대닉네임",
        age = 29,
        birthYear = "1995",
        height = 175,
        weight = 65,
        location = "서울",
        job = "디자이너",
        smokingStatus = "비흡연",
        valuePicks = listOf(
            OpponentValuePick(
                category = "성격",
                question = "친구와 갈등이 생기면?",
                answerOptions = listOf(
                    AnswerOption(0, "직접 말한다"),
                    AnswerOption(1, "혼자 생각한다")
                ),
                selectedAnswer = 0,
                isSameWithMe = true
            )
        ),
        valueTalks = listOf(
            OpponentValueTalk(
                category = "가치관",
                summary = "가족과의 시간",
                answer = "주말마다 부모님과 함께 시간을 보내는 것이 소중하다고 생각해요."
            )
        ),
        matchType = MatchType.BASIC,
        matchedDateTime = "",
        isImageViewed = false
    )

    fun basic(matchId: Int = 1): OpponentProfileBasic = OpponentProfileBasic(
        matchId = matchId,
        matchedUserId = 4,
        matchStatus = MatchStatus.WAITING,
        description = "기본 프로필입니다.",
        nickname = "기본닉",
        age = 30,
        birthYear = "1994",
        height = 180,
        weight = 70,
        location = "부산",
        job = "PM",
        smokingStatus = "흡연",
        matchType = MatchType.BASIC,
        matchedDateTime = "",
        isImageViewed = false
    )
}
