package com.puzzle.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.event.SnackBarType
import com.puzzle.domain.model.configure.ForceUpdate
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
import com.puzzle.navigation.OnboardingRoute
import com.puzzle.navigation.PauseRoute
import dagger.hilt.android.lifecycle.HiltViewModel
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
    internal val navigationHelper: NavigationHelper,
    internal val eventHelper: EventHelper,
) : ViewModel() {
    private val _forceUpdate = MutableStateFlow<ForceUpdate?>(null)
    val forceUpdate = _forceUpdate.asStateFlow()

    val userRole = userRepository.getUserRole()
        .stateIn(
            scope = viewModelScope,
            started = WhileSubscribed(5000L),
            initialValue = NONE
        )

    init {
        handleError()
        initConfigure()
    }

    private fun handleError() = viewModelScope.launch {
        errorHelper.errorEvent.collect { exception ->
            when (exception) {
                is HttpResponseException -> {
                    handleHttpError(exception)
                    return@collect
                }

                else -> exception.message?.let { errorMsg ->
                    eventHelper.sendEvent(
                        PieceEvent.ShowSnackBar(
                            msg = errorMsg,
                            type = SnackBarType.Info
                        )
                    )
                }
            }
        }
    }

    private fun handleHttpError(exception: HttpResponseException) {
        when (exception.errorCode) {
            PieceErrorCode.EXPIRED_REFRESH_TOKEN -> navigationHelper.navigate(
                TopLevelTo(AuthGraphBaseRoute)
            )

            PieceErrorCode.PERMANENTLY_BANNED -> eventHelper.sendEvent(PieceEvent.ShowBannedDialog)

            else -> exception.msg?.let { errorMsg ->
                eventHelper.sendEvent(
                    PieceEvent.ShowSnackBar(
                        msg = errorMsg,
                        type = SnackBarType.Info
                    )
                )
            }
        }
    }

    private fun initConfigure() = viewModelScope.launch {
        val forceUpdateJob = launch { checkMinVersion() }
        val loadTermsJob = launch { loadTerms() }
        val loadValuePicksJob = launch { loadValuePicks() }
        val loadValueTalksJob = launch { loadValueTalks() }

        forceUpdateJob.join()
        loadTermsJob.join()
        loadValuePicksJob.join()
        loadValueTalksJob.join()
    }

    private suspend fun checkMinVersion() {
        configureRepository.getForceUpdateMinVersion()
            .onSuccess { _forceUpdate.value = it }
            .onFailure { errorHelper.sendError(it) }
    }

    private suspend fun loadTerms() {
        termsRepository.loadTerms()
            .onFailure { errorHelper.sendError(it) }
    }

    private suspend fun loadValuePicks() {
        profileRepository.loadValuePickQuestions()
            .onFailure { errorHelper.sendError(it) }
    }

    private suspend fun loadValueTalks() {
        profileRepository.loadValueTalkQuestions()
            .onFailure { errorHelper.sendError(it) }
    }

    internal fun checkSessionRouting() = viewModelScope.launch {
        // 토큰이 만료 되었을경우 종료
        authRepository.checkTokenHealth()
            .onFailure { exception ->
                when {
                    (exception is IllegalArgumentException ||
                            (exception is HttpResponseException && exception.status == HttpResponseStatus.Unauthorized)
                            ) -> {
                        navigationHelper.navigate(TopLevelTo(route = OnboardingRoute))
                        return@launch
                    }

                    else -> errorHelper.sendError(exception)
                }
            }

        // 토큰이 만료되지 않을경우 UserRole에 따라 화면 분기
        userRepository.getUserInfo()
            .onSuccess { userInfo ->
                analyticsHelper.setUserId(userInfo.userId.toString())
                errorHelper.setUserId(userInfo.userId.toString())

                // 안드로이드 일시중지까지 기능 Block
                when (userInfo.userRole) {
                    PENDING, USER -> navigationHelper.navigate(TopLevelTo(route = PauseRoute))
                    else -> Unit
                }
            }
    }

    internal fun readNotification(notificationId: Int) = viewModelScope.launch {
        notificationRepository.readNotification(notificationId)
            .onFailure { errorHelper.sendError(it) }
    }
}
