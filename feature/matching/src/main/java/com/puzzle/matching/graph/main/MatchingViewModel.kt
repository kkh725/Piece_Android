package com.puzzle.matching.graph.main

import androidx.lifecycle.viewModelScope
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.model.PurchaseResult
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.finally
import com.puzzle.common.getRemainingTimeInSec
import com.puzzle.common.getRemainingTimeUntil24Hours
import com.puzzle.common.getResetDateString
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.MainDispatcher
import com.puzzle.designsystem.R
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.PieceErrorCode
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.timer.Timer.Companion.TIMEOUT_FLAG
import com.puzzle.domain.model.user.ProfileStatus
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.matching.graph.detail.common.constant.PUZZLE_COUNT_ACCEPT_MATCHING
import com.puzzle.matching.graph.detail.common.constant.PUZZLE_COUNT_NEW_MATCH
import com.puzzle.matching.graph.detail.common.contract.effect.SnackBarSideEffect
import com.puzzle.matching.graph.main.constant.MatchingDialogType
import com.puzzle.matching.graph.main.constant.MatchingPoolEmptyType
import com.puzzle.matching.graph.main.contract.MatchingIntent
import com.puzzle.matching.graph.main.contract.MatchingState
import com.puzzle.navigation.MatchingGraph.ContactRoute
import com.puzzle.navigation.MatchingGraph.MatchingDetailRoute
import com.puzzle.navigation.MatchingGraph.ProfilePreviewRoute
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.NotificationRoute
import com.puzzle.navigation.ProfileGraph
import com.puzzle.navigation.StoreRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

@HiltViewModel
class MatchingViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository,
    private val timer: Timer,
    private val errorHelper: ErrorHelper,
    private val billingHelper: BillingHelper,
    internal val eventHelper: EventHelper,
    internal val navigationHelper: NavigationHelper,
    @param:MainDispatcher private val dispatcher: CoroutineDispatcher,
) : BaseViewModel<MatchingState, MatchingIntent>(MatchingState()) {
    private var timerJobMap: ConcurrentHashMap<Int, Job> = ConcurrentHashMap() // matchId, timerJob
    private var getMatchInfoJob: Job? = null
    private var openedMatchId: Int? = null
    private var isApprovalExpired: Boolean = true // 심사 24시간 이후 여부
    private var isBasicMatchingPoolEmptyDialogShownToday: Boolean = false // // 오늘 매칭 풀 부족 다이얼로그 표출 여부
    private var lastCheckDate: String = "" // 매칭 풀 부족 체크시각

    private val _sideEffect = Channel<SnackBarSideEffect>(BUFFERED)
    val sideEffect = _sideEffect.receiveAsFlow()

    override suspend fun processIntent(intent: MatchingIntent) {
        when (intent) {
            is MatchingIntent.OnMatchingCardClick -> processMatchCardOpen(intent.match)
            is MatchingIntent.OnNewMatchingCardClick -> processNewMatchingCardOpen()
            is MatchingIntent.OnConfirmDialogClick -> processConfirmDialog(intent.dialogType)
            is MatchingIntent.OnDisMissClick -> setState { copy(isShowDialog = false) }
            MatchingIntent.OnEditProfileClick ->
                navigationHelper.navigate(To(ProfileGraph.RegisterProfileRoute))

            MatchingIntent.OnCheckMyProfileClick -> navigationHelper.navigate(
                To(ProfilePreviewRoute)
            )

            MatchingIntent.OnNotificationClick -> navigationHelper.navigate(To(NotificationRoute))
            MatchingIntent.OnStoreClick -> navigationHelper.navigate(To(StoreRoute))
            MatchingIntent.OnPullToRefresh -> refreshMatchingList()
        }
    }

    private suspend fun fetchPuzzleCount() = suspendRunCatching {
        userRepository.getUserPuzzle()
    }.onSuccess {
        setState { copy(puzzleCount = it.count) }
    }.onFailure { handleMatchingError(it) }


    internal fun fetchNotificationsCount() = viewModelScope.launch(dispatcher) {
        suspendRunCatching {
            notificationRepository.hasUnreadNotifications()
        }.onSuccess {
            setState { copy(hasUnreadNotifications = it) }
        }.onFailure { handleMatchingError(it) }
    }

    internal fun fetchFreeMatch() = viewModelScope.launch(dispatcher) {
        suspendRunCatching {
            matchingRepository.getCanFreeMatch()
        }.onSuccess {
            setState { copy(canFreeMatch = it) }
        }.onFailure { handleMatchingError(it) }
    }

    internal fun fetchMatchInfo() = viewModelScope.launch(dispatcher) {
        suspendRunCatching {
            userRepository.getUserInfo()
        }.onSuccess { userInfo ->
            isApprovalExpired = userInfo.isApprovalExpired
            setState { copy(userRole = userInfo.userRole) }

            when {
                userInfo.profileStatus == ProfileStatus.REJECTED -> getRejectReason()
                userInfo.userRole == UserRole.USER -> {
                    fetchPuzzleCount()
                    getMatchInfoList()
                }
                userInfo.userRole == UserRole.BANNED -> {
                    eventHelper.sendEvent(PieceEvent.ShowBannedDialog)
                    return@launch
                }

                else -> setState { copy(isLoading = false) }
            }

            launch {
                try {
                    billingHelper.checkUnprocessedPurchases()
                } catch (e: Exception) {
                    errorHelper.sendError(e)
                }
            }

        }.onFailure { handleMatchingError(it) }
    }

    private suspend fun getRejectReason() = suspendRunCatching {
        userRepository.getRejectReason()
    }.onSuccess {
        setState { copy(rejectReason = it, isLoading = false) }
    }.onFailure { handleMatchingError(it) }

    private fun getMatchInfoList() {
        getMatchInfoJob?.cancel()

        getMatchInfoJob = viewModelScope.launch(dispatcher) {
            suspendRunCatching {
                matchingRepository.getMatchInfoList()
            }.onSuccess { originalList ->
                handleMatchingPoolEmptyDialog(originalList)

                val filteredList = originalList.filterNot {
                    it.matchStatus == MatchStatus.REFUSED || it.isBlocked
                }

                val openedMatchExists = filteredList.any { it.matchId == openedMatchId }
                val initialExpandedIndex =
                    filteredList.indexOfFirst { it.matchType != MatchType.AUTO }
                val expandedIndex = if (initialExpandedIndex != -1) initialExpandedIndex else 0

                val updatedList = filteredList.mapIndexed { index, matchInfo ->
                    matchInfo.copy(
                        isExpanded = if (openedMatchExists) matchInfo.matchId == openedMatchId
                        else index == expandedIndex
                    )
                }

                setState {
                    copy(
                        matchInfoList = updatedList.toImmutableList(),
                        isLoading = false
                    )
                }

                updatedList.forEach { matchInfo -> startTimer(matchInfo) }

            }.onFailure {
                handleMatchingError(it)
            }
        }
    }

    private suspend fun refreshMatchingList() {
        if (currentState.isRefreshing) return

        setState { copy(isRefreshing = true) }

        try {
            joinAll(fetchMatchInfo(), fetchFreeMatch(), fetchNotificationsCount())
        } finally {
            setState { copy(isRefreshing = false) }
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

        openedMatchId = expandedMatchId

        setState { copy(matchInfoList = updatedList) }
    }

    private fun processMatchInfo(matchInfo: MatchInfo) {
        when (matchInfo.matchStatus) {
            MatchStatus.MATCHED -> {
                when (matchInfo.matchType) {
                    MatchType.BASIC ->
                        navigationHelper.navigate(To(ContactRoute(matchInfo.matchId)))

                    MatchType.TRIAL, MatchType.PREMIUM, MatchType.AUTO -> {
                        if (matchInfo.contactViewed)
                            navigationHelper.navigate(To(ContactRoute(matchInfo.matchId)))
                        else
                            showDialog(MatchingDialogType.Contact(match = matchInfo))
                    }

                    else -> {}
                }
            }

            else ->
                navigationHelper.navigate(To(MatchingDetailRoute(matchInfo.matchId)))
        }
    }

    //private suspend fun isNewMatching() = matchingRepository.isNewMatching()

    private suspend fun processNewMatchingCardOpen() {
        if (currentState.canFreeMatch) getInstantNewMatch(true)
        else showDialog(MatchingDialogType.NewMatching)
    }

    private suspend fun getInstantNewMatch(isFree: Boolean) {
        setState { copy(isInProgress = true) }

        suspendRunCatching {
            matchingRepository.getNewInstantMatch()
        }.onSuccess { matchId ->
            if (!isFree) {
                _sideEffect.send(
                    SnackBarSideEffect.Matching(
                        R.string.puzzle_used,
                        PUZZLE_COUNT_NEW_MATCH
                    )
                )
            }
            navigationHelper.navigate(To(MatchingDetailRoute(matchId)))
            openedMatchId = matchId
        }.onFailure { throwable ->
            if (throwable is HttpResponseException) {
                when (throwable.errorCode) {
                    PieceErrorCode.NOT_ENOUGH_USER_FOR_INSTANT_MATCH -> {
                        val type =
                            if (isFree) MatchingPoolEmptyType.Basic else MatchingPoolEmptyType.New
                        showDialog(MatchingDialogType.MatchingPoolEmpty(type))
                    }

                    PieceErrorCode.EXPIRED_TOKEN -> errorHelper.sendError(throwable)

                    PieceErrorCode.NOT_ENOUGH_PUZZLE -> {
                        fetchPuzzleCount()
                        showDialog(MatchingDialogType.InSufficient)
                    }

                    else -> _sideEffect.send(SnackBarSideEffect.TextOnly(R.string.unknown_error))
                }
            } else {
                _sideEffect.send(SnackBarSideEffect.TextOnly(R.string.unknown_error))
            }
        }.finally {
            setState { copy(isInProgress = false) }
        }
    }

    private suspend fun processConfirmDialog(dialogType: MatchingDialogType) =
        when (dialogType) {
            MatchingDialogType.InSufficient -> navigationHelper.navigate(To(StoreRoute))
            is MatchingDialogType.NewMatching -> getInstantNewMatch(false)
            is MatchingDialogType.Contact -> postOpponentContact(dialogType.match.matchId)
            is MatchingDialogType.MatchingPoolEmpty -> setState { copy(isShowDialog = false) }
        }

    private suspend fun postOpponentContact(matchId: Int) = suspendRunCatching {
        matchingRepository.postOpponentContacts(matchId)
    }.onSuccess {
        _sideEffect.send(
            SnackBarSideEffect.Matching(
                R.string.puzzle_used,
                PUZZLE_COUNT_ACCEPT_MATCHING
            )
        )

        navigationHelper.navigate(To(ContactRoute(matchId)))
    }.onFailure { handleMatchingError(it, matchId) }

    private fun startTimer(matchInfo: MatchInfo) {
        timerJobMap[matchInfo.matchId]?.cancel()

        val remainTime = when (matchInfo.matchType) {
            MatchType.BASIC -> getRemainingTimeInSec()
            else -> getRemainingTimeUntil24Hours(matchInfo.matchedDateTime)
        }

        timerJobMap[matchInfo.matchId] = viewModelScope.launch(dispatcher) {
            timer.startTimer(remainTime)
                .collect { remainTimeInSec ->
                    val updateMap = currentState.remainWaitingTimeInSecMap.put(
                        matchInfo.matchId,
                        remainTimeInSec
                    )

                    setState { copy(remainWaitingTimeInSecMap = updateMap) }

                    if (remainTimeInSec == TIMEOUT_FLAG) {
                        timerJobMap[matchInfo.matchId]?.cancel()
                        timerJobMap.remove(matchInfo.matchId)
                        getMatchInfoList()
                    }
                }
        }
    }

    internal suspend fun collectPurchaseResult() {
        billingHelper.purchaseResult
            .filterIsInstance<PurchaseResult.Success>()
            .collect {
                eventHelper.sendEvent(
                    PieceEvent.ShowSnackBar(
                        SnackBarState.Info("퍼즐이 추가로 지급되었습니다.")
                    )
                )

                fetchPuzzleCount()
            }
    }

    private suspend fun handleMatchingError(throwable: Throwable, matchId: Int? = null) {
        (throwable as? HttpResponseException)?.let {
            when (it.errorCode) {
                PieceErrorCode.NOT_ENOUGH_PUZZLE -> {
                    fetchPuzzleCount()
                    showDialog(MatchingDialogType.InSufficient)
                }

                PieceErrorCode.ALREADY_PURCHASED_CONTACT -> {
                    matchId?.let { id ->
                        navigationHelper.navigate(To(ContactRoute(id)))
                    }
                }

                else -> errorHelper.sendError(throwable)
            }
            return
        }

        errorHelper.sendError(throwable)
    }

    private suspend fun handleMatchingPoolEmptyDialog(sourceList: List<MatchInfo>) {
        if (!isApprovalExpired) return

        val currentDate = getResetDateString()

        if (lastCheckDate != currentDate) {
            lastCheckDate = currentDate
            isBasicMatchingPoolEmptyDialogShownToday = false
        }

        if (isBasicMatchingPoolEmptyDialogShownToday) return

        val lastShownDate = userRepository.getLastMatchingPoolEmptyDialogShownDate().first()
        if (lastShownDate == currentDate) {
            isBasicMatchingPoolEmptyDialogShownToday = true
            return
        }

        val hasNoBasic = sourceList.none { it.matchType == MatchType.BASIC }

        if (hasNoBasic) {
            userRepository.setLastMatchingPoolEmptyDialogShownDate(currentDate)
            isBasicMatchingPoolEmptyDialogShownToday = true
            showDialog(MatchingDialogType.MatchingPoolEmpty(MatchingPoolEmptyType.Basic))
        }
    }

    internal fun stopTimerList() = timerJobMap.values.forEach(Job::cancel)

    private fun showDialog(dialogType: MatchingDialogType) =
        setState { copy(isShowDialog = true, dialogType = dialogType) }

    override fun onCleared() {
        super.onCleared()
        timerJobMap.values.forEach(Job::cancel)
    }
}
