package com.puzzle.matching.graph.detail.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.profile.OpponentProfile

data class MatchingDetailState(
    val isLoading: Boolean = false,
    val matchId: Int = 0,
    val userId: Int = 0,
    val matchStatus: MatchStatus? = null,
    val currentPage: MatchingDetailPage = MatchingDetailPage.BasicInfoPage,
    val profile: OpponentProfile? = null,
) : MavericksState {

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
