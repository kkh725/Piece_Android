package com.puzzle.auth.graph.login

import com.airbnb.mvrx.MavericksViewModel
import com.airbnb.mvrx.MavericksViewModelFactory
import com.airbnb.mvrx.hilt.AssistedViewModelFactory
import com.airbnb.mvrx.hilt.hiltMavericksViewModelFactory
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.auth.graph.login.contract.LoginIntent
import com.puzzle.auth.graph.login.contract.LoginSideEffect
import com.puzzle.auth.graph.login.contract.LoginState
import com.puzzle.common.event.EventHelper
import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.domain.model.error.ErrorHelper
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
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class LoginViewModel @AssistedInject constructor(
    @Assisted initialState: LoginState,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    private val analyticsHelper: AnalyticsHelper,
    internal val eventHelper: EventHelper,
) : MavericksViewModel<LoginState>(initialState) {
    private val _intents = Channel<LoginIntent>(BUFFERED)

    private val _sideEffects = Channel<LoginSideEffect>(BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        _intents.receiveAsFlow()
            .onEach(::processIntent)
            .launchIn(viewModelScope)
    }

    internal fun onIntent(intent: LoginIntent) = viewModelScope.launch {
        _intents.send(intent)
    }

    private suspend fun processIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.Navigate -> navigationHelper.navigate(intent.navigationEvent)
            is LoginIntent.LoginOAuth -> {
                setState { copy(isLoading = true) }
                when (intent.oAuthProvider) {
                    OAuthProvider.KAKAO -> _sideEffects.send(LoginSideEffect.LoginKakao)
                    OAuthProvider.GOOGLE -> _sideEffects.send(LoginSideEffect.LoginGoogle)
                }
            }
        }
    }

    internal fun loginOAuth(oAuthProvider: OAuthProvider, token: String) = viewModelScope.launch {
        authRepository.loginOauth(
            oAuthProvider = oAuthProvider,
            oauthCredential = token,
        ).onSuccess { userRole ->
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
            }
        }.onFailure { errorHelper.sendError(it) }
            .also { setState { copy(isLoading = false) } }
    }

    private suspend fun setLogUserId() = userRepository.getUserInfo()
        .onSuccess { userInfo ->
            analyticsHelper.setUserId(userInfo.userId.toString())
            errorHelper.setUserId(userInfo.userId.toString())
        }

    internal fun loginFailure(throwable: Throwable) = viewModelScope.launch {
        setState { copy(isLoading = false) }
        errorHelper.sendError(throwable)
    }

    @AssistedFactory
    interface Factory : AssistedViewModelFactory<LoginViewModel, LoginState> {
        override fun create(state: LoginState): LoginViewModel
    }

    companion object :
        MavericksViewModelFactory<LoginViewModel, LoginState> by hiltMavericksViewModelFactory()
}
