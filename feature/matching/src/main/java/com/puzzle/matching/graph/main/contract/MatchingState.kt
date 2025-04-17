package com.puzzle.matching.graph.main.contract

import com.puzzle.common.base.UiState
import com.puzzle.common.formatTimeToHourMinuteSecond
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserRole

data class MatchingState(
    val isLoading: Boolean = true,
    val userRole: UserRole? = null,
    val matchInfo: MatchInfo? = null,
    val rejectReason: RejectReason = RejectReason(reasonImage = false, reasonValues = false),
    val remainWaitingTimeInSec: Long = 0L,
) : UiState {
    val formattedRemainWaitingTime: String = formatTimeToHourMinuteSecond(remainWaitingTimeInSec)

    val matchingStatus: MatchingStatus = when {
        isLoading -> MatchingStatus.LOADING
        userRole == UserRole.PENDING -> MatchingStatus.PENDING
        userRole == UserRole.USER -> {
            if (matchInfo == null || matchInfo.blocked) {
                MatchingStatus.WAITING
            } else {
                when (matchInfo.matchStatus) {
                    MatchStatus.REFUSED -> MatchingStatus.WAITING
                    MatchStatus.UNKNOWN -> MatchingStatus.LOADING
                    else -> MatchingStatus.USER
                }
            }
        }

        else -> MatchingStatus.LOADING
    }

    enum class MatchingStatus {
        LOADING,
        PENDING,
        WAITING,
        USER
    }
}
