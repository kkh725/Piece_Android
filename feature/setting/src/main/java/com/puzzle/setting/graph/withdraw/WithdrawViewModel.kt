package com.puzzle.setting.graph.withdraw

import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.setting.graph.withdraw.contract.WithdrawIntent
import com.puzzle.setting.graph.withdraw.contract.WithdrawState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WithdrawViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val errorHelper: ErrorHelper,
    private val analyticsHelper: AnalyticsHelper,
    internal val navigationHelper: NavigationHelper,
) : BaseViewModel<WithdrawState, WithdrawIntent>(WithdrawState()) {

    override suspend fun processIntent(intent: WithdrawIntent) {
        when (intent) {
            is WithdrawIntent.OnReasonsClick -> selectReason(intent.withdrawReason)
            is WithdrawIntent.UpdateReason -> updateReason(intent.reason)
            WithdrawIntent.OnNextClick -> moveToWithdrawPage()
            WithdrawIntent.OnWithdrawClick -> withdraw()
            WithdrawIntent.onBackClick -> moveToPreviousScreen()
        }
    }

    private fun updateReason(reason: String) {
        setState { copy(reason = reason) }
    }

    private fun moveToPreviousScreen() {
        val previous = WithdrawState.WithdrawPage.getPreviousPage(currentState.currentPage)

        if (previous == null) {
            navigationHelper.navigate(NavigationEvent.Up)
            return
        }

        setState { copy(currentPage = previous) }
    }

    private fun moveToWithdrawPage() {
        setState {
            copy(currentPage = WithdrawState.WithdrawPage.getNextPage(currentPage))
        }
    }

    private fun withdraw() {
        viewModelScope.launch {
            val reason = when (currentState.selectedReason) {
                WithdrawState.WithdrawReason.Other -> currentState.reason
                else -> currentState.selectedReason?.label ?: ""
            }

            suspendRunCatching {
                authRepository.withdraw(reason)
            }.onSuccess {
                analyticsHelper.clearUserId()
                errorHelper.clearUserId()

                navigationHelper.navigate(NavigationEvent.TopLevelTo(AuthGraphBaseRoute))
            }.onFailure { errorHelper.sendError(it) }
        }
    }

    private fun selectReason(reason: WithdrawState.WithdrawReason) {
        setState {
            val selectedReason =
                if (this.selectedReason == reason) {
                    null
                } else {
                    reason
                }

            copy(selectedReason = selectedReason)
        }
    }
}
