package com.puzzle.matching.graph.main

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.getRemainingTimeInSec
import com.puzzle.common.getRemainingTimeUntil24Hours
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.MainDispatcher
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.timer.Timer.Companion.TIMEOUT_FLAG
import com.puzzle.domain.model.user.ProfileStatus
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.matching.graph.detail.common.constant.PurchaseDialogType
import com.puzzle.matching.graph.detail.common.constant.PurchaseDialogType.InsufficientPuzzle
import com.puzzle.matching.graph.detail.common.constant.PurchaseDialogType.PurchaseNewMatch
import com.puzzle.matching.graph.detail.common.constant.PurchaseDialogType.PurchaseContact
import com.puzzle.matching.graph.main.contract.MatchingIntent
import com.puzzle.matching.graph.main.contract.MatchingState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.MatchingGraph.MatchingDetailRoute
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.NotificationRoute
import com.puzzle.navigation.ProfileGraph
import com.puzzle.navigation.StoreRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentMap
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject


@HiltViewModel
class MatchingViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    private val userRepository: UserRepository,
    private val timer: Timer,
    private val errorHelper: ErrorHelper,
    internal val eventHelper: EventHelper,
    internal val navigationHelper: NavigationHelper,
    @MainDispatcher private val dispatcher: CoroutineDispatcher,
) : BaseViewModel<MatchingState, MatchingIntent>(MatchingState()) {

    private var timerJobMap: ConcurrentHashMap<Int, Job> = ConcurrentHashMap() // matchId, timerJob
    private var getMatchInfoJob : Job? = null
    private var openMatchingId: Int? = null

    override suspend fun processIntent(intent: MatchingIntent) {
        when (intent) {
            is MatchingIntent.OnMatchingCardClick -> processMatchCardOpen(intent.match)
            is MatchingIntent.OnNewMatchingCardClick -> processNewMatchingCardOpen()
            is MatchingIntent.OnAcceptClick -> processAcceptDialog(intent.dialogType)
            is MatchingIntent.OnDisMissClick -> setState { copy(isShowDialog = false) }
            MatchingIntent.OnEditProfileClick ->
                navigationHelper.navigate(To(ProfileGraph.RegisterProfileRoute))

            MatchingIntent.OnCheckMyProfileClick -> navigationHelper.navigate(
                To(MatchingGraph.ProfilePreviewRoute)
            )

            MatchingIntent.OnNotificationClick -> navigationHelper.navigate(To(NotificationRoute))
            MatchingIntent.OnStoreClick -> navigationHelper.navigate(To(StoreRoute))
        }
    }

    internal fun initFreeMatch() = viewModelScope.launch(dispatcher) {
        suspendRunCatching {
            matchingRepository.getCanFreeMatch()
        }.onSuccess {
            setState { copy(canFreeMatch = it) }
        }.onFailure { errorHelper.sendError(it) }
    }

    internal fun initMatchInfo() = viewModelScope.launch(dispatcher) {
        suspendRunCatching {
            userRepository.getUserInfo()
        }.onSuccess { userInfo ->
            setState { copy(userRole = userInfo.userRole) }

            when {
                userInfo.profileStatus == ProfileStatus.REJECTED -> getRejectReason()
                userInfo.userRole == UserRole.USER -> getMatchInfoList()
                userInfo.userRole == UserRole.BANNED -> {
                    eventHelper.sendEvent(PieceEvent.ShowBannedDialog)
                    return@launch
                }

                else -> Unit
            }

        }.onFailure { errorHelper.sendError(it) }
    }

    private suspend fun getRejectReason() {
        suspendRunCatching {
            userRepository.getRejectReason()
        }.onSuccess {
            setState { copy(rejectReason = it, isLoading = false) }
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun getMatchInfoList() {
        getMatchInfoJob?.cancel()

        getMatchInfoJob = viewModelScope.launch(dispatcher) {
            suspendRunCatching {
                matchingRepository.getMatchInfoList()
            }.onSuccess { matchList ->
                val openedMatchExists = matchList.any { it.matchId == openMatchingId }

                val updatedList = matchList.mapIndexed { index, matchInfo ->
                    matchInfo.copy(
                        isExpanded = if (openedMatchExists) matchInfo.matchId == openMatchingId
                        else index == 0
                    )
                }

                setState { copy(matchInfoList = updatedList.toImmutableList(), isLoading = false) }

                updatedList.forEach { matchInfo -> startTimer(matchInfo) }
            }.onFailure {
                errorHelper.sendError(it)
            }
        }
    }

    private fun processMatchCardOpen(matchInfo: MatchInfo) {
        if (matchInfo.isExpanded) processExpandedCardOpen(matchInfo.matchId)
        else updateCardExpandedState(matchInfo.matchId) // 닫혀있다면 단순히 card만 오픈함.
    }

    private fun processExpandedCardOpen(matchId: Int) {
        updateCardExpandedState(matchId)

        val clickedMatchInfo = state.value.matchInfoList.find { it.matchId == matchId }
        clickedMatchInfo?.let { processMatchInfo(it) }
    }

    private fun updateCardExpandedState(expandedMatchId: Int?) {
        val updatedList = state.value.matchInfoList.map { matchInfo ->
            matchInfo.copy(isExpanded = matchInfo.matchId == expandedMatchId)
        }.toImmutableList()

        openMatchingId = expandedMatchId

        setState { copy(matchInfoList = updatedList) }
    }

    private fun processMatchInfo(matchInfo: MatchInfo) {
        when (matchInfo.matchStatus) {
            MatchStatus.MATCHED -> {
                when (matchInfo.matchType) {
                    MatchType.BASIC ->
                        navigationHelper.navigate(To(MatchingGraph.ContactRoute))

                    MatchType.TO_ME, MatchType.FROM_ME ->
                        showPurchaseDialog(PurchaseContact(nickName = matchInfo.nickname))
                }
            }

            else -> navigationHelper.navigate(To(MatchingDetailRoute)) // todo id 담아서 보낼것.
        }

        // 다중매칭에 관한 id 조회 api가 추가될때 open
//        when (matchInfo.matchStatus) {
//            MatchStatus.BEFORE_OPEN -> checkMatchingPiece()
//            MatchStatus.WAITING -> acceptMatchingInWaiting()
//            MatchStatus.GREEN_LIGHT -> acceptMatchingInGreenLight()
//            MatchStatus.MATCHED -> navigateToContactScreen()
//            else -> Unit
//        }
    }

    //private suspend fun isNewMatching() = matchingRepository.isNewMatching()

    private suspend fun processNewMatchingCardOpen() {
        if (currentState.canFreeMatch) getFreeInstantMatch()
        else showPurchaseNewMatchDialog()
    }

    private suspend fun getFreeInstantMatch() = suspendRunCatching {
        matchingRepository.getNewInstantMatch()
    }.onSuccess {
        navigationHelper.navigate(To(MatchingDetailRoute)) //todo id를 담아서 보내야할것.
    }.onFailure { errorHelper.sendError(it) }

    private fun showPurchaseNewMatchDialog() {
        if (currentState.puzzleCount < 2) showPurchaseDialog(InsufficientPuzzle)
        else showPurchaseDialog(PurchaseNewMatch)
    }

    private fun processAcceptDialog(purchaseDialogType: PurchaseDialogType) =
        when (purchaseDialogType) {
            InsufficientPuzzle -> navigationHelper.navigate(To(StoreRoute))
            PurchaseNewMatch -> {}
            is PurchaseContact -> {}
        }

//    private fun checkMatchingPiece() {
//        viewModelScope.launch(dispatcher) {
//            suspendRunCatching {
//                matchingRepository.checkMatchingPiece()
//            }.onSuccess {
//                setState { copy(matchInfo = matchInfo?.copy(matchStatus = MatchStatus.WAITING)) }
//            }.onFailure { errorHelper.sendError(it) }
//
//            navigationHelper.navigate(To(MatchingDetailRoute))
//        }
//    }
//
//    private fun acceptMatchingInWaiting() = viewModelScope.launch {
//        suspendRunCatching {
//            matchingRepository.acceptMatching()
//        }.onSuccess {
//            setState { copy(matchInfo = matchInfo?.copy(matchStatus = MatchStatus.RESPONDED)) } // todo 상태는 계속 User로 지속해야함.
//
//            eventHelper.sendEvent(
//                PieceEvent.ShowSnackBar(SnackBarState.Matching("인연을 수락했어요"))
//            )
//        }.onFailure { errorHelper.sendError(it) }
//    }
//
//    private fun acceptMatchingInGreenLight() = viewModelScope.launch {
//        suspendRunCatching {
//            matchingRepository.acceptMatching()
//        }.onSuccess {
//            setState { copy(matchInfo = matchInfo?.copy(matchStatus = MatchStatus.MATCHED)) }
//        }.onFailure { errorHelper.sendError(it) }
//    }

    private fun startTimer(matchInfo: MatchInfo) {
        timerJobMap[matchInfo.matchId]?.cancel()

        val remainTime = when (matchInfo.matchType) {
            MatchType.BASIC -> getRemainingTimeInSec()
            else -> getRemainingTimeUntil24Hours(matchInfo.matchedDateTime)
        }

        timerJobMap[matchInfo.matchId] = viewModelScope.launch(dispatcher) {
            timer.startTimer(remainTime)
                .collect { remainTimeInSec ->
                    val updateMap = currentState.remainWaitingTimeInSecMap.put(matchInfo.matchId,remainTimeInSec)

                    setState { copy(remainWaitingTimeInSecMap = updateMap) }

                    if (remainTimeInSec == TIMEOUT_FLAG) {
                        timerJobMap[matchInfo.matchId]?.cancel()
                        timerJobMap.remove(matchInfo.matchId)
                        getMatchInfoList()
                    }
                }
        }
    }

    internal fun stopTimerList() = timerJobMap.values.forEach(Job::cancel)

    private fun showPurchaseDialog(purchaseDialogType: PurchaseDialogType) =
        setState { copy(isShowDialog = true, dialogType = purchaseDialogType) }

    override fun onCleared() {
        super.onCleared()
        timerJobMap.values.forEach(Job::cancel)
    }
}
