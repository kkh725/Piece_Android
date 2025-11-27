package com.puzzle.matching.graph.detail.contract

import com.puzzle.common.HOUR_IN_SECOND
import com.puzzle.common.base.UiState
import com.puzzle.common.formatTimeToHourMinuteSecond
import com.puzzle.common.formatTimeToMinuteSecond
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.profile.OpponentProfile

data class MatchingDetailState(
    val isLoading: Boolean = false,
    val matchId: Int = 0,
    val userId: Int = 0,
    val matchType: MatchType = MatchType.BASIC,
    val matchStatus: MatchStatus? = null,
    val currentPage: MatchingDetailPage = MatchingDetailPage.BasicInfoPage,
    val remainWaitingTimeInSec : Long = 0L,
    val profile: OpponentProfile? = null,
) : UiState {
    val displayRemainTime = if (remainWaitingTimeInSec < HOUR_IN_SECOND) {
        formatTimeToMinuteSecond(remainWaitingTimeInSec)
    } else ""

    enum class MatchingDetailPage(val title: String) {
        BasicInfoPage(title = ""),
        ValuePickPage(title = "가치관 Pick"),
        ValueTalkPage(title = "가치관 Talk");

        companion object {
            fun getNextPage(currentPage: MatchingDetailPage): MatchingDetailPage {
                return when (currentPage) {
                    BasicInfoPage -> ValuePickPage
                    ValuePickPage -> ValueTalkPage
                    ValueTalkPage -> ValueTalkPage
                }
            }

            fun getPreviousPage(currentPage: MatchingDetailPage): MatchingDetailPage {
                return when (currentPage) {
                    BasicInfoPage -> BasicInfoPage
                    ValuePickPage -> BasicInfoPage
                    ValueTalkPage -> ValuePickPage
                }
            }
        }
    }
}
