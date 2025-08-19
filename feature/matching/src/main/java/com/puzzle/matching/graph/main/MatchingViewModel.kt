package com.puzzle.matching.graph.main

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.getRemainingTimeInSec
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.MainDispatcher
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.HttpResponseStatus
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.user.ProfileStatus
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.matching.BuildConfig
import com.puzzle.matching.graph.main.contract.MatchingIntent
import com.puzzle.matching.graph.main.contract.MatchingState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.MatchingGraph.MatchingDetailRoute
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.NotificationRoute
import com.puzzle.navigation.ProfileGraph
import com.puzzle.navigation.SettingGraph
import com.puzzle.navigation.StoreRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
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

    private var timerJob: Job? = null

    override suspend fun processIntent(intent: MatchingIntent) {
        when (intent) {
            MatchingIntent.OnButtonClick -> processOnButtonClick()
            is MatchingIntent.OnMatchingDetailClick ->
                navigationHelper.navigate(To(MatchingDetailRoute))

            MatchingIntent.OnEditProfileClick -> moveToProfileRegisterScreen()
            MatchingIntent.OnCheckMyProfileClick -> navigationHelper.navigate(
                To(MatchingGraph.ProfilePreviewRoute)
            )

            MatchingIntent.OnNotificationClick -> navigationHelper.navigate(To(NotificationRoute))
            MatchingIntent.OnNoticeClick -> navigationHelper.navigate(
                To(SettingGraph.WebViewRoute("공지사항", BuildConfig.PIECE_NOTICE_URL))
            )

            MatchingIntent.OnStoreClick -> Unit
//                navigationHelper.navigate(To(StoreRoute))
        }
    }

    internal fun initMatchInfo() = viewModelScope.launch(dispatcher) {
        suspendRunCatching {
            userRepository.getUserInfo()
        }.onSuccess { userInfo ->
            setState { copy(userRole = userInfo.userRole) }

            when {
                userInfo.profileStatus == ProfileStatus.REJECTED -> getRejectReason()
                userInfo.userRole == UserRole.USER -> getMatchInfo()
                userInfo.userRole == UserRole.BANNED -> {
                    eventHelper.sendEvent(PieceEvent.ShowBannedDialog)
                    return@launch
                }

                else -> Unit
            }

            setState { copy(isLoading = false) }

        }.onFailure { errorHelper.sendError(it) }

    }

    private fun moveToProfileRegisterScreen() {
        navigationHelper.navigate(To(ProfileGraph.RegisterProfileRoute))
    }

    private suspend fun getRejectReason() {
        suspendRunCatching {
            userRepository.getRejectReason()
        }.onSuccess {
            setState { copy(rejectReason = it) }
        }.onFailure { errorHelper.sendError(it) }
    }

    private suspend fun getMatchInfo() = suspendRunCatching {
        matchingRepository.getMatchInfo()
    }.onSuccess {
        setState { copy(matchInfo = it) }

        when (it.matchStatus) {
            MatchStatus.REFUSED -> {
                startTimer()
                return@onSuccess
            }

            MatchStatus.BEFORE_OPEN -> {
                if (isNewMatching()) {
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(SnackBarState.Matching("새로운 인연이 도착했어요"))
                    )
                }
            }

            else -> Unit
        }

        suspendRunCatching {
            matchingRepository.getOpponentProfile()
        }.onFailure {
            errorHelper.sendError(it)
        }
        startTimer()
    }.onFailure {
        if (it is HttpResponseException) {
            // 1. 회원가입하고 처음 매칭을 하는데 아직 오후 10시가 안되었을 때
            // 2. 상대방 아이디가 없어졌을 때
            if (it.status == HttpResponseStatus.NotFound) {
                startTimer()
                return@onFailure
            }
        }

        errorHelper.sendError(it)
    }

    private suspend fun isNewMatching() = matchingRepository.isNewMatching()

    private fun processOnButtonClick() {
        when (currentState.matchInfo?.matchStatus) {
            MatchStatus.BEFORE_OPEN -> checkMatchingPiece()
            MatchStatus.WAITING -> acceptMatchingInWaiting()
            MatchStatus.GREEN_LIGHT -> acceptMatchingInGreenLight()
            MatchStatus.MATCHED -> navigateToContactScreen()
            else -> Unit
        }
    }

    private fun navigateToContactScreen() =
        navigationHelper.navigate(To(MatchingGraph.ContactRoute))

    private fun checkMatchingPiece() {
        viewModelScope.launch(dispatcher) {
            suspendRunCatching {
                matchingRepository.checkMatchingPiece()
            }.onSuccess {
                setState { copy(matchInfo = matchInfo?.copy(matchStatus = MatchStatus.WAITING)) }
            }.onFailure { errorHelper.sendError(it) }

            navigationHelper.navigate(To(MatchingDetailRoute))
        }
    }

    private fun acceptMatchingInWaiting() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.acceptMatching()
        }.onSuccess {
            setState { copy(matchInfo = matchInfo?.copy(matchStatus = MatchStatus.RESPONDED)) }

            eventHelper.sendEvent(
                PieceEvent.ShowSnackBar(SnackBarState.Matching("인연을 수락했어요"))
            )
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun acceptMatchingInGreenLight() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.acceptMatching()
        }.onSuccess {
            setState { copy(matchInfo = matchInfo?.copy(matchStatus = MatchStatus.MATCHED)) }
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch(dispatcher) {
            timer.startTimer(getRemainingTimeInSec())
                .collect { remainTimeInSec ->
                    setState { copy(remainWaitingTimeInSec = remainTimeInSec) }

                    if (remainTimeInSec == 0L) {
                        getMatchInfo()

                        timerJob?.cancel()
                    }
                }
        }
    }

    internal fun stopTimer() = timerJob?.cancel()

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
