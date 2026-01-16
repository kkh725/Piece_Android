package com.puzzle.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.configure.ForceUpdate
import com.puzzle.domain.model.configure.MaintenancePeriod
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.HttpResponseStatus
import com.puzzle.domain.model.error.PieceErrorCode
import com.puzzle.domain.model.user.UserRole.NONE
import com.puzzle.domain.model.user.UserRole.PENDING
import com.puzzle.domain.model.user.UserRole.USER
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.domain.repository.ConfigureRepository
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.domain.repository.TermsRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent.TopLevelTo
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val termsRepository: TermsRepository,
    private val userRepository: UserRepository,
    private val profileRepository: ProfileRepository,
    private val configureRepository: ConfigureRepository,
    private val notificationRepository: NotificationRepository,
    private val errorHelper: ErrorHelper,
    private val analyticsHelper: AnalyticsHelper,
    private val navigationHelper: NavigationHelper,
    private val eventHelper: EventHelper,
) : ViewModel() {
    private val _forceUpdate = MutableStateFlow<ForceUpdate?>(null)
    val forceUpdate = _forceUpdate.asStateFlow()

    private val _maintenancePeriod = MutableStateFlow<MaintenancePeriod?>(null)
    val maintenancePeriod = _maintenancePeriod.asStateFlow()

    val userRole = userRepository.getUserRole()
        .stateIn(
            scope = viewModelScope,
            started = WhileSubscribed(5000L),
            initialValue = NONE
        )

    init {
        handleError()
    }

    private fun handleError() = viewModelScope.launch {
        errorHelper.errorEvent.collect { exception ->
            when (exception) {
                is HttpResponseException -> {
                    handleHttpError(exception)
                    return@collect
                }

                else -> exception.message?.let { errorMsg ->
                    eventHelper.sendEvent(PieceEvent.ShowSnackBar(SnackBarState.Info(errorMsg)))
                }
            }
        }
    }

    private fun handleHttpError(exception: HttpResponseException) {
        when (exception.errorCode) {
            PieceErrorCode.EXPIRED_REFRESH_TOKEN -> clearAndNavigateToAuth()

            PieceErrorCode.PERMANENTLY_BANNED -> eventHelper.sendEvent(PieceEvent.ShowBannedDialog)

            else -> exception.msg?.let { errorMsg ->
                eventHelper.sendEvent(PieceEvent.ShowSnackBar(SnackBarState.Info(errorMsg)))
            }
        }
    }

    internal suspend fun initConfigure() = coroutineScope {
        launch { checkMinVersion() }
        launch { checkMaintenancePeriod() }
        launch { loadTerms() }
        launch { loadValuePicks() }
        launch { loadValueTalks() }
    }

    internal suspend fun refreshAppStatus() = coroutineScope {
        launch { checkMinVersion() }
        launch { checkMaintenancePeriod() }
    }

    private suspend fun checkMinVersion() {
        suspendRunCatching {
            configureRepository.getUpdateInfo()
        }.onSuccess {
            _forceUpdate.value = it
        }.onFailure { errorHelper.recordError(it) }
    }

    private suspend fun checkMaintenancePeriod() {
        suspendRunCatching {
            configureRepository.getMaintenancePeriod()
        }.onSuccess {
            _maintenancePeriod.value = it
        }.onFailure { errorHelper.recordError(it) }
    }

    private suspend fun loadTerms() {
        suspendRunCatching {
            termsRepository.loadTerms()
        }.onFailure { errorHelper.recordError(it) }
    }

    private suspend fun loadValuePicks() {
        suspendRunCatching {
            profileRepository.loadValuePickQuestions()
        }.onFailure { errorHelper.recordError(it) }
    }

    private suspend fun loadValueTalks() {
        suspendRunCatching {
            profileRepository.loadValueTalkQuestions()
        }.onFailure { errorHelper.recordError(it) }
    }

    internal suspend fun checkSessionRouting() {
        // 토큰이 만료 되었을경우 종료
        suspendRunCatching {
            authRepository.checkTokenHealth()
        }.onFailure { exception ->
            when {
                (exception is IllegalArgumentException ||
                        (exception is HttpResponseException && exception.status == HttpResponseStatus.Unauthorized)
                        ) -> {
                    clearAndNavigateToAuth()
                    return
                }

                else -> errorHelper.sendError(exception)
            }
        }

        // 토큰이 만료되지 않을경우 UserRole에 따라 화면 분기
        suspendRunCatching {
            userRepository.getUserInfo()
        }.onSuccess { userInfo ->
            analyticsHelper.setUserId(userInfo.userId.toString())
            errorHelper.setUserId(userInfo.userId.toString())

            when (userInfo.userRole) {
                PENDING, USER -> navigationHelper.navigate(TopLevelTo(route = MatchingGraph.MatchingRoute))
                else -> Unit
            }
        }
    }

    internal fun readNotification(notificationId: Int) = viewModelScope.launch {
        suspendRunCatching {
            notificationRepository.readNotification(notificationId)
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun clearAndNavigateToAuth() = viewModelScope.launch {
        suspendRunCatching {
            userRepository.clearLastMatchingPoolEmptyDialogShownDate()
            profileRepository.clearMyProfile()
        }.onFailure { errorHelper.recordError(it) }

        navigationHelper.navigate(TopLevelTo(AuthGraphBaseRoute))
    }
}
