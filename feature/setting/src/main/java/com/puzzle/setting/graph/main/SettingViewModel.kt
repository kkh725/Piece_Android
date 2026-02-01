package com.puzzle.setting.graph.main

import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.finally
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.toBlockSyncFormattedTime
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.domain.usecase.match.BlockPhoneNumbersUseCase
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.SettingGraph
import com.puzzle.setting.BuildConfig
import com.puzzle.setting.graph.main.contract.SettingIntent
import com.puzzle.setting.graph.main.contract.SettingSideEffect
import com.puzzle.setting.graph.main.contract.SettingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val blockPhoneNumbersUseCase: BlockPhoneNumbersUseCase,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val analyticsHelper: AnalyticsHelper,
    internal val navigationHelper: NavigationHelper,
    internal val errorBus: ErrorHelper,
) : BaseViewModel<SettingState, SettingIntent>(SettingState()) {

    private val _sideEffects = Channel<SettingSideEffect>(BUFFERED)
    val sideEffects = _sideEffects.receiveAsFlow()

    init {
        fetchSetting()
    }

    private fun fetchSetting() = viewModelScope.launch {
        suspendRunCatching {
            val infoDeferred = async { userRepository.getUserSettingInfo() }
            val syncTimeDeferred = async { userRepository.getBlockSyncTime() }

            infoDeferred.await() to syncTimeDeferred.await()
        }.onSuccess { (info, syncTime) ->
            // syncTime == null이라면 LocalDateTime.MIN로 변환됨
            val isMinTime = syncTime == LocalDateTime.MIN
            setState {
                copy(
                    isContactBlocked = if (isMinTime) false else info.isAcquaintanceBlockEnabled,
                    isPushNotificationEnabled = info.isNotificationEnabled,
                    allowedMatchingMinAge = info.allowedMinAge,
                    allowedMatchingMaxAge = info.allowedMaxAge,
                    lastRefreshTime = syncTime.toBlockSyncFormattedTime()
                )
            }
        }.onFailure {
            errorBus.sendError(it)
        }
    }

    private fun syncBlockTime() = viewModelScope.launch {
        suspendRunCatching {
            userRepository.getBlockSyncTime()
        }.onSuccess {
            setState { copy(lastRefreshTime = it.toBlockSyncFormattedTime()) }
        }.onFailure { errorBus.sendError(it) }
    }

    internal fun setAppVersion(version: String) = setState {
        copy(version = version)
    }

    override suspend fun processIntent(intent: SettingIntent) {
        when (intent) {
            is SettingIntent.OnWithdrawClick -> moveToWithdrawScreen()
            is SettingIntent.OnLogoutClick -> logout()
            SettingIntent.OnInquiryClick -> navigateToWebView(
                "문의하기",
                BuildConfig.PIECE_CHANNEL_TALK_URL
            )

            SettingIntent.OnNoticeClick -> navigateToWebView("공지사항", BuildConfig.PIECE_NOTICE_URL)
            SettingIntent.OnPrivacyAndPolicyClick -> navigateToWebView(
                "개인정보처리방침",
                BuildConfig.PIECE_PRIVACY_AND_POLICY_URL
            )

            SettingIntent.OnTermsOfUseClick -> navigateToWebView(
                "이용약관",
                BuildConfig.PIECE_TERMS_OF_USE_URL
            )

            is SettingIntent.UpdateBlockAcquaintances -> updateBlockAcquaintances(intent.isBlocked, intent.phoneNumbers)
            SettingIntent.UpdatePushNotification -> updatePushNotification()
            is SettingIntent.OnRefreshClick -> syncBlockedContacts(intent.phoneNumbers)
            is SettingIntent.OnMatchingAgeValueChangeFinished -> updateMatchingFilterAgeRange (
                allowedMatchingMinAge = intent.allowedMatchingMinAge,
                allowedMatchingMaxAge = intent.allowedMatchingMaxAge
            )
            SettingIntent.OnOssClick -> _sideEffects.send(SettingSideEffect.OpenOssLicense)
        }
    }

    private fun moveToWithdrawScreen() = navigationHelper.navigate(To(SettingGraph.WithdrawRoute))

    private fun navigateToWebView(title: String, url: String) =
        navigationHelper.navigate(To(SettingGraph.WebViewRoute(title = title, url = url)))

    private suspend fun logout() {
        suspendRunCatching {
            authRepository.logout()
        }.onSuccess {
            analyticsHelper.clearUserId()
            errorBus.clearUserId()
            navigationHelper.navigate(NavigationEvent.TopLevelTo(AuthGraphBaseRoute))
        }.onFailure { errorBus.sendError(it) }
    }

    private fun updateBlockAcquaintances(isBlocked: Boolean, phoneNumbers: List<String>) = viewModelScope.launch {
        suspendRunCatching {
            userRepository.updateBlockAcquaintances(isBlocked)
        }.onSuccess {
            setState { copy(isContactBlocked = isBlocked) }
            if (isBlocked) syncBlockedContacts(phoneNumbers)
        }.onFailure {
            errorBus.sendError(it)
        }
    }
    private fun syncBlockedContacts(phoneNumbers: List<String>) = viewModelScope.launch {
        setState { copy(isLoadingContactsBlocked = true) }

        suspendRunCatching {
            blockPhoneNumbersUseCase(phoneNumbers = phoneNumbers)
        }.onSuccess {
            syncBlockTime()
        }.onFailure {
            errorBus.sendError(it)
        }.finally { setState { copy(isLoadingContactsBlocked = false) } }
    }

    private fun updatePushNotification() {
        viewModelScope.launch {
            suspendRunCatching {
                userRepository.updatePushNotification(!currentState.isPushNotificationEnabled)
            }.onSuccess {
                setState { copy(isPushNotificationEnabled = !currentState.isPushNotificationEnabled) }
            }.onFailure { errorBus.sendError(it) }
        }
    }

    private fun updateMatchingFilterAgeRange(allowedMatchingMinAge: Int, allowedMatchingMaxAge: Int) {
        viewModelScope.launch {
            suspendRunCatching {
                userRepository.updateMatchingFilterAgeRange(
                    allowedMatchingMinAge = allowedMatchingMinAge,
                    allowedMatchingMaxAge = allowedMatchingMaxAge
                )
            }.onFailure { errorBus.sendError(it) }
             .finally { fetchSetting() }
        }
    }
}
