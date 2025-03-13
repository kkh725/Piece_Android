package com.puzzle.matching.graph.main.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.common.formatTimeToHourMinuteSecond
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserRole

data class MatchingState(
    val isLoading: Boolean = true,
    val isNotificationEnabled: Boolean = false,
    val userRole: UserRole? = null,
    val matchInfo: MatchInfo? = null,
    val rejectReason: RejectReason = RejectReason(reasonImage = false, reasonValues = false),
    val remainWaitingTimeInSec: Long = 0L,
) : MavericksState {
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
