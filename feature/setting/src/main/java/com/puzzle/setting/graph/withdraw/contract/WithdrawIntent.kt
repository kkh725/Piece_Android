package com.puzzle.setting.graph.withdraw.contract

import com.puzzle.common.base.UiIntent

sealed class WithdrawIntent : UiIntent {
    data class OnReasonsClick(val withdrawReason: WithdrawState.WithdrawReason) :
        WithdrawIntent()

    data class UpdateReason(val reason: String) : WithdrawIntent()
    data object OnWithdrawClick : WithdrawIntent()
    data object OnNextClick : WithdrawIntent()
    data object onBackClick : WithdrawIntent()
}
