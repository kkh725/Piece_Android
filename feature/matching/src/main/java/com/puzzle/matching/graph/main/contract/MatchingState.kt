package com.puzzle.matching.graph.main.contract

import androidx.compose.runtime.Immutable
import com.puzzle.common.base.UiState
import com.puzzle.common.formatTimeToHourMinuteSecond
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserRole
import com.puzzle.matching.graph.main.constant.MatchingDialogType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentHashMapOf
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableMap

@Immutable
data class MatchingState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val canFreeMatch: Boolean = false,
    val puzzleCount : Int = 0,
    val userRole: UserRole? = null,
    val matchInfoList : ImmutableList<MatchInfo> = persistentListOf(),
    val rejectReason: RejectReason = RejectReason(reasonImage = false, reasonValues = false),
    val remainWaitingTimeInSecMap: PersistentMap<Int, Long> = persistentHashMapOf(),//<matchId, remainingTime>
    val isShowDialog : Boolean = false,
    val isBasicMatchingPoolEmptyDialogShownToday: Boolean = true,
    val dialogType: MatchingDialogType = MatchingDialogType.InSufficient
) : UiState {
    val formattedRemainingTimeMap =
        remainWaitingTimeInSecMap
            .mapValues { formatTimeToHourMinuteSecond(it.value) }
            .toImmutableMap()

    val matchingStatus: MatchingStatus = when {
        isLoading -> MatchingStatus.LOADING
        userRole == UserRole.PENDING -> MatchingStatus.PENDING
        userRole == UserRole.USER -> {
            if (matchInfoList.isEmpty() || matchInfoList.all { it.isBlocked }){
                MatchingStatus.WAITING
            }else{
                MatchingStatus.USER
            }
        }

        else -> MatchingStatus.LOADING
    }

    val shouldShowSpecialModal: Boolean =
        userRole == UserRole.USER &&
                (matchInfoList.isEmpty() || matchInfoList.none { it.matchType == MatchType.BASIC }) &&
                !isBasicMatchingPoolEmptyDialogShownToday

    enum class MatchingStatus {
        LOADING,
        PENDING,
        WAITING,
        USER
    }
}
