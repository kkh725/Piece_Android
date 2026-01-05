package com.puzzle.auth.graph.verification

import androidx.lifecycle.viewModelScope
import com.puzzle.auth.graph.verification.contract.VerificationIntent
import com.puzzle.auth.graph.verification.contract.VerificationState
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.PieceErrorCode
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.navigation.AuthGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val timer: Timer,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<VerificationState, VerificationIntent>(VerificationState()) {
    private var timerJob: Job? = null

    override suspend fun processIntent(intent: VerificationIntent) {
        when (intent) {
            is VerificationIntent.OnRequestAuthCodeClick -> requestAuthCode(intent.phoneNumber)
            is VerificationIntent.OnVerifyClick -> verifyAuthCode(
                phoneNumber = intent.phoneNumber,
                code = intent.code,
            )

            is VerificationIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
            is VerificationIntent.OnNextClick -> navigationHelper.navigate(
                NavigationEvent.TopLevelTo(AuthGraph.SignUpRoute)
            )

            is VerificationIntent.OnAlreadyRegisteredConfirmClick -> navigationHelper.navigate(
                NavigationEvent.TopLevelTo(AuthGraph.LoginRoute)
            )
        }
    }

    private fun requestAuthCode(phoneNumber: String) {
        viewModelScope.launch {
            suspendRunCatching {
                authRepository.requestAuthCode(phoneNumber)
            }.onSuccess {
                setState {
                    copy(
                        isValidPhoneNumber = true,
                        isAuthCodeRequested = true,
                        authCodeStatus = VerificationState.AuthCodeStatus.INIT,
                        authCodeTrigger = System.currentTimeMillis()
                    )
                }

                startTimer()
            }.onFailure { exception ->
                // 휴대폰 번호 옳지 않았을 떄
                if (exception is HttpResponseException) {
                    setState { copy(isValidPhoneNumber = false) }
                    return@onFailure
                }

                // 네트워크 통신 오류
                errorHelper.sendError(exception)
            }
        }
    }

    private fun verifyAuthCode(phoneNumber: String, code: String) {
        viewModelScope.launch {
            suspendRunCatching {
                authRepository.verifyAuthCode(
                    phoneNumber = phoneNumber,
                    code = code,
                )
            }.onSuccess { response ->
                timerJob?.cancel()

                // 이미 해당 번호로 가입된 계정이 있을 경우,
                if (response != null) {
                    setState {
                        copy(
                            authCodeStatus = VerificationState.AuthCodeStatus.DUPLICATED,
                            duplicateOAuthProvider = response,
                        )
                    }
                    return@launch
                }

                // 중복되는 휴대폰 번호 가입이 없을 경우,
                setState { copy(authCodeStatus = VerificationState.AuthCodeStatus.VERIFIED) }
            }.onFailure { exception ->
                // 인증에 실패했을 경우,
                if (exception is HttpResponseException) {
                    when (exception.errorCode) {
                        PieceErrorCode.CODE_NOT_EXIST, PieceErrorCode.CODE_NOT_CORRECT -> {
                            setState { copy(authCodeStatus = VerificationState.AuthCodeStatus.INVALID) }
                            return@onFailure
                        }

                        else -> Unit
                    }
                }

                errorHelper.sendError(exception)
            }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            timer.startTimer()
                .collect { remaining ->
                    setState { copy(remainingTimeInSec = remaining) }

                    if (remaining == 0L) {
                        setState {
                            copy(authCodeStatus = VerificationState.AuthCodeStatus.TIME_EXPIRED)
                        }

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
