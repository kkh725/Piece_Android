package com.puzzle.matching.graph.detail

import androidx.compose.runtime.Composable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.getRemainingTimeInSec
import com.puzzle.common.getRemainingTimeUntil24Hours
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.BottomSheetContent
import com.puzzle.common.ui.SnackBarState
import com.puzzle.designsystem.R
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.PieceErrorCode
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.timer.Timer.Companion.TIMEOUT_FLAG
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.ACCEPT_MATCHING
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.INSUFFICIENT_PUZZLE
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PROFILE_IMAGE_DETAIL
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PROFILE_TIMER_COMPLETE
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PURCHASE_ACCEPT_MATCHING
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.PURCHASE_CHECK_PICTURE
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType.REFUSE_MATCHING
import com.puzzle.matching.graph.detail.common.constant.PUZZLE_COUNT_CHECK_PICTURE
import com.puzzle.matching.graph.detail.common.contract.effect.SnackBarSideEffect
import com.puzzle.matching.graph.detail.contract.MatchingDetailIntent
import com.puzzle.matching.graph.detail.contract.MatchingDetailState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.StoreRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchingDetailViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    private val navigationHelper: NavigationHelper,
    internal val eventHelper: EventHelper,
    private val errorHelper: ErrorHelper,
    private val timer: Timer,
    savedStateHandle: SavedStateHandle
) : BaseViewModel<MatchingDetailState, MatchingDetailIntent>(MatchingDetailState()) {
    private val matchId: Int = savedStateHandle["matchId"] ?: -1
    private var timerJob: Job? = null

    private val _sideEffect = Channel<SnackBarSideEffect>(BUFFERED)
    val sideEffect = _sideEffect.receiveAsFlow()

    init {
        setState { copy(isLoading = true) }

        viewModelScope.launch {
            initMatchDetailInfo()
            setState { copy(isLoading = false) }
        }
    }

    private suspend fun initMatchDetailInfo() = suspendRunCatching {
        matchingRepository.getOpponentProfile(matchId = matchId)
    }.onSuccess { response ->
        setState { copy(profile = response) }

        if (shouldCheckMatchingPiece(response)) checkMatchingPiece(response.matchId)

        startTimer(response)
    }.onFailure {
        handleMatchingDetailError(it)
    }

    private fun shouldCheckMatchingPiece(profile: OpponentProfile): Boolean = when {
        profile.matchStatus == MatchStatus.BEFORE_OPEN -> true
        profile.matchType == MatchType.AUTO && profile.matchStatus == MatchStatus.GREEN_LIGHT -> true
        else -> false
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
            is MatchingDetailIntent.OnShowDialog -> showDialog(intent.dialogType)
            is MatchingDetailIntent.OnConfirmDialogClick -> processConfirmDialog(intent.dialogType)
            MatchingDetailIntent.OnDismissDialogClick -> setState {
                copy(
                    isShowDialog = false,
                    isPuzzleUsedForImage = false
                )
            }

            MatchingDetailIntent.OnShowOpponentImageClick -> onShowOpponentImageClick()
            MatchingDetailIntent.OnAcceptMatchingClick -> onAcceptMatchingClick()
        }
    }

    private fun refuseMatching() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.refuseMatch(matchId = matchId)
        }.onSuccess {
            setState {
                copy(
                    profile = profile?.copy(matchStatus = MatchStatus.RESPONDED),
                    isShowDialog = false
                )
            }
            _sideEffect.send(SnackBarSideEffect.Matching(R.string.match_refuse))
            navigationHelper.navigate(To(route = MatchingGraph.MatchingRoute, popUpTo = true))
        }.onFailure {
            handleMatchingDetailError(it)
        }
    }

    private fun setNextPage() {
        setState { copy(currentPage = MatchingDetailState.MatchingDetailPage.getNextPage(currentPage)) }
    }

    private fun setPreviousPage() {
        setState {
            copy(
                currentPage = MatchingDetailState.MatchingDetailPage.getPreviousPage(
                    currentPage
                )
            )
        }
    }

    private fun onBlockClick() {
        navigationHelper.navigate(
            To(
                MatchingGraph.BlockRoute(
                    matchId = matchId,
                    userName = currentState.profile?.nickname ?: return,
                )
            )
        )

        hideBottomSheet()
    }

    private fun onAcceptMatchingClick() {
        if (currentState.profile?.matchType == MatchType.BASIC) showDialog(ACCEPT_MATCHING)
        else showDialog(PURCHASE_ACCEPT_MATCHING)
    }

    private fun onReportClick() {
        navigationHelper.navigate(
            To(
                MatchingGraph.ReportRoute(
                    userId = currentState.profile?.matchedUserId ?: return,
                    userName = currentState.profile?.nickname ?: return,
                )
            )
        )

        hideBottomSheet()
    }

    private fun acceptMatching() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.acceptMatching(matchId = matchId)
        }.onSuccess {

            setState {
                copy(
                    isShowDialog = false,
                    profile = profile?.copy(
                        matchStatus = MatchStatus.RESPONDED
                    )
                )
            }

            _sideEffect.send(SnackBarSideEffect.Matching(R.string.match_accept))

            navigationHelper.navigate(
                To(
                    route = MatchingGraph.MatchingRoute,
                    popUpTo = true,
                )
            )

        }.onFailure {
            handleMatchingDetailError(it)
        }
    }

    private fun processConfirmDialog(dialogType: MatchingDetailDialogType) {
        when (dialogType) {
            PURCHASE_ACCEPT_MATCHING, ACCEPT_MATCHING -> acceptMatching()

            REFUSE_MATCHING -> refuseMatching()

            PURCHASE_CHECK_PICTURE -> purchaseProfileImage()

            PROFILE_IMAGE_DETAIL -> {
                if (currentState.profile?.matchType == MatchType.BASIC) showDialog(
                    dialogType = ACCEPT_MATCHING
                )
                else showDialog(dialogType = PURCHASE_ACCEPT_MATCHING)
            }

            PROFILE_TIMER_COMPLETE ->
                navigationHelper.navigate(To(route = MatchingGraph.MatchingRoute, popUpTo = true))

            INSUFFICIENT_PUZZLE ->
                navigationHelper.navigate(To(StoreRoute))
        }
    }

    private fun onShowOpponentImageClick() = viewModelScope.launch {
        val profile = currentState.profile ?: return@launch

        if (profile.isImageViewed || profile.matchType == MatchType.BASIC) {
            loadProfileImage()
        } else {
            showDialog(PURCHASE_CHECK_PICTURE)
        }

    }

    private fun purchaseProfileImage() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.postOpponentProfile(matchId = matchId)
        }.onSuccess {
            setState {
                copy(
                    profile = profile?.copy(
                        isImageViewed = true,
                    ),
                    isPuzzleUsedForImage = true
                )
            }
            loadProfileImage()
        }.onFailure {
            handleMatchingDetailError(it)
        }
    }

    private fun loadProfileImage() = viewModelScope.launch {

        suspendRunCatching {
            matchingRepository.getOpponentProfileImage(matchId = matchId)
        }.onSuccess { imageUrl ->
            setState {
                copy(imageUrl = imageUrl)
            }

            showDialog(PROFILE_IMAGE_DETAIL)

        }.onFailure {
            handleMatchingDetailError(it)
        }
    }

    private fun checkMatchingPiece(matchId: Int) = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.checkMatchingPiece(matchId)
        }.onFailure { handleMatchingDetailError(it) }
    }

    private fun startTimer(opponentProfile: OpponentProfile) {
        timerJob?.cancel()

        val remainTime = when (opponentProfile.matchType) {
            MatchType.BASIC -> getRemainingTimeInSec()
            else -> getRemainingTimeUntil24Hours(opponentProfile.matchedDateTime)
        }

        timerJob = viewModelScope.launch {
            timer.startTimer(remainTime)
                .collect { remainTimeInSec ->
                    setState { copy(remainWaitingTimeInSec = remainTimeInSec) }

                    if (remainTimeInSec == TIMEOUT_FLAG) {
                        timerJob?.cancel()
                        showDialog(PROFILE_TIMER_COMPLETE)
                    }
                }
        }
    }

    private fun showDialog(dialogType: MatchingDetailDialogType) =
        setState { copy(isShowDialog = true, dialogType = dialogType) }

    private fun showBottomSheet(content: @Composable () -> Unit) {
        eventHelper.sendEvent(PieceEvent.ShowBottomSheet(BottomSheetContent(content)))
    }

    private fun hideBottomSheet() {
        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
    }

    private suspend fun handleMatchingDetailError(throwable: Throwable) {

        (throwable as? HttpResponseException)?.let {
            when (it.errorCode) {
                PieceErrorCode.NOTFOUND_MATCH -> {
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(SnackBarState.Info(PieceErrorCode.NOTFOUND_MATCH.msg))
                    )
                    navigationHelper.navigate(
                        To(route = MatchingGraph.MatchingRoute, popUpTo = true)
                    )
                }

                PieceErrorCode.INVALID_MATCH_ACCESS -> {
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(SnackBarState.Info(PieceErrorCode.INVALID_MATCH_ACCESS.msg))
                    )
                    navigationHelper.navigate(
                        To(route = MatchingGraph.MatchingRoute, popUpTo = true)
                    )
                }

                PieceErrorCode.NOT_ENOUGH_PUZZLE -> {
                    showDialog(INSUFFICIENT_PUZZLE)
                }

                PieceErrorCode.ALREADY_PURCHASED_IMAGE -> {
                    loadProfileImage()
                }

                PieceErrorCode.ALREADY_ACCEPTED_MATCH_INFO -> {
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(SnackBarState.Info(PieceErrorCode.ALREADY_ACCEPTED_MATCH_INFO.msg))
                    )

                    setState {
                        copy(
                            profile = profile?.copy(
                                matchStatus = MatchStatus.RESPONDED
                            )
                        )
                    }
                }

                else -> errorHelper.sendError(throwable)
            }
            return
        }

        errorHelper.sendError(throwable)

    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

}
