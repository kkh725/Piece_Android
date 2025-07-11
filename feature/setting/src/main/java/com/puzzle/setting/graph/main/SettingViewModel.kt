package com.puzzle.setting.graph.main

import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.base.BaseViewModel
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
import com.puzzle.setting.graph.main.contract.SettingState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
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

    init {
        initSetting()
    }

    private fun initSetting() = viewModelScope.launch {
        launch {
            suspendRunCatching {
                userRepository.getUserSettingInfo()
            }.onSuccess {
                setState {
                    copy(
                        isContactBlocked = it.isAcquaintanceBlockEnabled,
                        isPushNotificationEnabled = it.isNotificationEnabled,
                        isMatchingNotificationEnabled = it.isMatchNotificationEnabled,
                    )
                }
            }.onFailure { errorBus.sendError(it) }
        }
        syncBlockTime()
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

            SettingIntent.UpdateBlockAcquaintances -> updateBlockAcquaintances()
            SettingIntent.UpdateMatchNotification -> updateMatchNotification()
            SettingIntent.UpdatePushNotification -> updatePushNotification()
            is SettingIntent.OnRefreshClick -> blockContacts(intent.phoneNumbers)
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

    private fun updateBlockAcquaintances() {
        viewModelScope.launch {
            suspendRunCatching {
                userRepository.updateBlockAcquaintances(!currentState.isContactBlocked)
            }.onSuccess {
                setState { copy(isContactBlocked = !currentState.isContactBlocked) }
                syncBlockTime()
            }.onFailure { errorBus.sendError(it) }
        }
    }

    private fun blockContacts(phoneNumbers: List<String>) = viewModelScope.launch {
        setState { copy(isLoadingContactsBlocked = true) }

        suspendRunCatching {
            blockPhoneNumbersUseCase(phoneNumbers = phoneNumbers)
        }.onSuccess {
            syncBlockTime()
        }.onFailure {
            errorBus.sendError(it)
        }.also { setState { copy(isLoadingContactsBlocked = false) } }
    }

    private fun updateMatchNotification() {
        viewModelScope.launch {
            suspendRunCatching {
                userRepository.updateMatchNotification(!currentState.isMatchingNotificationEnabled)
            }.onSuccess {
                setState { copy(isMatchingNotificationEnabled = !currentState.isMatchingNotificationEnabled) }
            }.onFailure { errorBus.sendError(it) }
        }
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
}
