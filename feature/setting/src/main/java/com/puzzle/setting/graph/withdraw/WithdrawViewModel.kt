package com.puzzle.setting.graph.withdraw

import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.BottomSheetContent
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.navigation.AuthGraphBaseRoute
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.setting.graph.withdraw.contract.PartnerFoundMethod
import com.puzzle.setting.graph.withdraw.contract.WithdrawIntent
import com.puzzle.setting.graph.withdraw.contract.WithdrawPage
import com.puzzle.setting.graph.withdraw.contract.WithdrawReason
import com.puzzle.setting.graph.withdraw.contract.WithdrawState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WithdrawViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val errorHelper: ErrorHelper,
    private val analyticsHelper: AnalyticsHelper,
    private val eventHelper: EventHelper,
    internal val navigationHelper: NavigationHelper,
) : BaseViewModel<WithdrawState, WithdrawIntent>(WithdrawState()) {

    override suspend fun processIntent(intent: WithdrawIntent) {
        when (intent) {
            is WithdrawIntent.OnReasonsClick -> selectReason(intent.withdrawReason)
            is WithdrawIntent.UpdateReason -> updateReason(intent.reason)
            WithdrawIntent.OnNextClick -> moveToNextPage()
            WithdrawIntent.OnWithdrawClick -> withdraw()
            WithdrawIntent.onBackClick -> moveToPreviousScreen()
            is WithdrawIntent.OnPartnerFoundingClick -> {
                selectReason(WithdrawReason.FoundPartner)

                eventHelper.sendEvent(
                    PieceEvent.ShowBottomSheet(
                        BottomSheetContent(
                            sheetContent = intent.content,
                            onDismiss = { selectReason(null) },
                        )
                    )
                )
            }

            is WithdrawIntent.OnFoundPartnerMethodClick -> setPartnerFoundingMethod(intent.method)
        }
    }

    private fun updateReason(reason: String) {
        setState { copy(reason = reason) }
    }

    private fun moveToPreviousScreen() {
        val previous = WithdrawPage.getPreviousPage(currentState.currentPage)

        if (previous == null) {
            navigationHelper.navigate(NavigationEvent.Up)
            return
        }

        setState { copy(currentPage = previous) }
    }

    private fun moveToNextPage() {
        setState {
            copy(currentPage = WithdrawPage.getNextPage(currentPage))
        }
    }

    private fun withdraw() {
        viewModelScope.launch {
            val reason = when (currentState.selectedReason) {
                WithdrawReason.Other -> currentState.reason
                WithdrawReason.FoundPartner -> currentState.foundPartnerWay?.displayText ?: ""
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

    private fun selectReason(reason: WithdrawReason?) {
        setState {
            val selectedReason = if (this.selectedReason == reason) null else reason
            copy(selectedReason = selectedReason)
        }
    }

    private fun setPartnerFoundingMethod(method: PartnerFoundMethod) {
        setState {
            copy(foundPartnerWay = method)
        }

        eventHelper.sendEvent(PieceEvent.HideBottomSheet)
        moveToNextPage()
    }
}
