package com.puzzle.matching.graph.detail.contract

import androidx.compose.runtime.Immutable
import com.puzzle.common.HOUR_IN_SECOND
import com.puzzle.common.base.UiState
import com.puzzle.common.formatTimeToMinuteSecond
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType

@Immutable
data class MatchingDetailState(
    val isLoading: Boolean = false,
    val isPuzzleUsedForImage: Boolean = false,
    val currentPage: MatchingDetailPage = MatchingDetailPage.BasicInfoPage,
    val remainWaitingTimeInSec : Long = 0L,
    val imageUrl: String = "",
    val profile: OpponentProfile? = null,
    val isShowDialog : Boolean = false,
    val dialogType: MatchingDetailDialogType = MatchingDetailDialogType.ACCEPT_MATCHING
) : UiState {
    val displayRemainTime = when {
        remainWaitingTimeInSec < HOUR_IN_SECOND -> formatTimeToMinuteSecond(remainWaitingTimeInSec)
        else -> ""
    }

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
