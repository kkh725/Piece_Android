package com.puzzle.auth.graph.login

import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.auth.graph.login.contract.LoginIntent
import com.puzzle.auth.graph.login.contract.LoginSideEffect
import com.puzzle.auth.graph.login.contract.LoginState
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.model.user.UserRole.NONE
import com.puzzle.domain.model.user.UserRole.PENDING
import com.puzzle.domain.model.user.UserRole.REGISTER
import com.puzzle.domain.model.user.UserRole.USER
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.navigation.AuthGraph
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    private val analyticsHelper: AnalyticsHelper,
    internal val eventHelper: EventHelper,
) : BaseViewModel<LoginState, LoginIntent>(LoginState()) {
    private val _sideEffects = Channel<LoginSideEffect>(BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    override suspend fun processIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.Navigate -> navigationHelper.navigate(intent.navigationEvent)
            is LoginIntent.LoginOAuth -> {
                setState { copy(isLoading = true) }

                // Android 앱에선 KAKAO, GOOGLE만 지원
                when (intent.oAuthProvider) {
                    OAuthProvider.KAKAO -> _sideEffects.send(LoginSideEffect.LoginKakao)
                    OAuthProvider.GOOGLE -> _sideEffects.send(LoginSideEffect.LoginGoogle)
                    else -> {
                        setState { copy(isLoading = false) }
                        errorHelper.sendError(
                            IllegalArgumentException("Unsupported OAuth provider: ${intent.oAuthProvider}")
                        )
                    }
                }
            }
        }
    }

    internal fun loginOAuth(oAuthProvider: OAuthProvider, token: String) = viewModelScope.launch {
        suspendRunCatching {
            authRepository.loginOauth(
                oAuthProvider = oAuthProvider,
                oauthCredential = token,
            )
        }.onSuccess { userRole ->
            setLogUserId()

            when (userRole) {
                REGISTER -> {
                    navigationHelper.navigate(
                        NavigationEvent.To(
                            route = AuthGraph.SignUpRoute,
                            popUpTo = true,
                        )
                    )
                }

                PENDING, USER -> {
                    navigationHelper.navigate(
                        NavigationEvent.To(
                            route = MatchingGraph.MatchingRoute,
                            popUpTo = true,
                        )
                    )
                }

                NONE -> navigationHelper.navigate(
                    NavigationEvent.To(
                        route = AuthGraph.VerificationRoute,
                        popUpTo = true,
                    )
                )

                UserRole.BANNED -> eventHelper.sendEvent(PieceEvent.ShowBannedDialog)
            }
        }.onFailure { errorHelper.sendError(it) }
            .also { setState { copy(isLoading = false) } }
    }

    private suspend fun setLogUserId() = suspendRunCatching {
        userRepository.getUserInfo()
    }.onSuccess { userInfo ->
        analyticsHelper.setUserId(userInfo.userId.toString())
        errorHelper.setUserId(userInfo.userId.toString())
    }

    internal fun loginFailure(throwable: Throwable) = viewModelScope.launch {
        setState { copy(isLoading = false) }
        errorHelper.sendError(throwable)
    }
}
