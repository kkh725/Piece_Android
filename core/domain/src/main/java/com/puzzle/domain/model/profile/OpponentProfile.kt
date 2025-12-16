package com.puzzle.domain.model.profile

import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType

data class OpponentProfile(
    val matchId: Int,
    val matchedUserId: Int,
    val matchStatus: MatchStatus,
    val matchType: MatchType,
    val matchedDateTime: String,
    val description: String,
    val nickname: String,
    val age: Int,
    val birthYear: String,
    val height: Int,
    val weight: Int,
    val location: String,
    val job: String,
    val smokingStatus: String,
    val valuePicks: List<OpponentValuePick>,
    val valueTalks: List<OpponentValueTalk>,
    val isImageViewed: Boolean
)

data class OpponentProfileBasic(
    val matchId: Int,
    val matchedUserId: Int,
    val matchStatus: MatchStatus,
    val matchType: MatchType,
    val matchedDateTime: String,
    val description: String,
    val nickname: String,
    val age: Int,
    val birthYear: String,
    val height: Int,
    val weight: Int,
    val location: String,
    val job: String,
    val smokingStatus: String,
    val isImageViewed: Boolean,
)

data class OpponentValuePick(
    val category: String,
    val question: String,
    val answerOptions: List<AnswerOption>,
    val selectedAnswer: Int,
    val isSameWithMe: Boolean,
)

data class OpponentValueTalk(
    val category: String,
    val summary: String,
    val answer: String,
)
