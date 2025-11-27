package com.puzzle.matching.graph.detail

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.getRemainingTimeInSec
import com.puzzle.common.getRemainingTimeUntil24Hours
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.BottomSheetContent
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.matching.graph.detail.contract.MatchingDetailIntent
import com.puzzle.matching.graph.detail.contract.MatchingDetailState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class MatchingDetailViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    private val navigationHelper: NavigationHelper,
    private val eventHelper: EventHelper,
    private val errorHelper: ErrorHelper,
    private val timer: Timer,
) : BaseViewModel<MatchingDetailState, MatchingDetailIntent>(MatchingDetailState()) {

    private var timerJob : Job? = null

    init {
        initMatchDetailInfo()
    }

    private fun initMatchDetailInfo() = viewModelScope.launch {
        setState { copy(isLoading = true) }

        val opponentProfileJob = launch {
            suspendRunCatching {
                matchingRepository.getOpponentProfile()
            }.onSuccess { response ->
                setState { copy(profile = response) }
            }.onFailure {
                errorHelper.sendError(it)
            }
        }

        val matchInfoJob = launch {
            suspendRunCatching {
                matchingRepository.getBasicMatchInfo()
            }.onSuccess { response ->
                startTimer(response)
                setState {
                    copy(
                        matchId = response.matchId,
                        userId = response.matchedUserId,
                        matchStatus = response.matchStatus,
                    )
                }
            }.onFailure {
                errorHelper.sendError(it)
            }
        }

        opponentProfileJob.join()
        matchInfoJob.join()

        setState { copy(isLoading = false) }
    }

    override suspend fun processIntent(intent: MatchingDetailIntent) {
        when (intent) {
            is MatchingDetailIntent.OnMoreClick -> showBottomSheet(intent.content)
            MatchingDetailIntent.OnMatchingDetailCloseClick ->
                navigationHelper.navigate(NavigationEvent.Up)

            MatchingDetailIntent.OnPreviousPageClick -> setPreviousPage()
            MatchingDetailIntent.OnNextPageClick -> setNextPage()
            is MatchingDetailIntent.OnBlockClick -> onBlockClick()
            is MatchingDetailIntent.OnReportClick -> onReportClick()
            MatchingDetailIntent.OnAcceptClick -> acceptMatching()
            MatchingDetailIntent.OnDeclineClick -> declineMatching()
        }
    }

    private fun declineMatching() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.refuseMatch()
        }.onSuccess {
            eventHelper.sendEvent(
                PieceEvent.ShowSnackBar(SnackBarState.Matching("인연을 거절했어요"))
            )

            navigationHelper.navigate(
                NavigationEvent.To(
                    route = MatchingGraph.MatchingRoute,
                    popUpTo = true,
                )
            )
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun setNextPage() {
        setState {
            copy(currentPage = MatchingDetailState.MatchingDetailPage.getNextPage(currentPage))
        }
    }

    private fun setPreviousPage() {
        setState {
            copy(currentPage = MatchingDetailState.MatchingDetailPage.getPreviousPage(currentPage))
        }
    }

    private fun onBlockClick() {
        navigationHelper.navigate(
            NavigationEvent.To(
                MatchingGraph.BlockRoute(
                    matchId = currentState.matchId,
                    userName = currentState.profile?.nickname ?: return,
                )
            )
        )

        hideBottomSheet()
    }

    private fun onReportClick() {
        navigationHelper.navigate(
            NavigationEvent.To(
                MatchingGraph.ReportRoute(
                    userId = currentState.userId,
                    userName = currentState.profile?.nickname ?: return,
                )
            )
        )

        hideBottomSheet()
    }

    private fun acceptMatching() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.acceptMatching()
        }.onSuccess {
            navigationHelper.navigate(
                NavigationEvent.To(
                    route = MatchingGraph.MatchingRoute,
                    popUpTo = true,
                )
            )
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun startTimer(matchInfo: MatchInfo) {
        timerJob?.cancel()

        val remainTime = when (matchInfo.matchType) {
            MatchType.BASIC -> getRemainingTimeInSec()
            else -> getRemainingTimeUntil24Hours(matchInfo.matchedDateTime)
        }

        timerJob = viewModelScope.launch {
            timer.startTimer(remainTime)
                .collect { remainTimeInSec ->
                    setState { copy(remainWaitingTimeInSec = remainTimeInSec) }

                    if (remainTimeInSec == 0L) {
                        timerJob?.cancel()
                        navigationHelper.navigate(NavigationEvent.TopLevelTo(MatchingGraph.MatchingRoute))
                    }
                }
        }
    }

    private fun showBottomSheet(content: @Composable () -> Unit) {
        eventHelper.sendEvent(PieceEvent.ShowBottomSheet(BottomSheetContent(content)))
    }

    private fun hideBottomSheet() {
        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
    }
}
