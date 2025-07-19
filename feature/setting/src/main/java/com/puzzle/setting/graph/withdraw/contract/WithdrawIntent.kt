package com.puzzle.setting.graph.withdraw.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.common.event.BottomSheetComposable

sealed class WithdrawIntent : UiIntent {
    data class OnReasonsClick(val withdrawReason: WithdrawReason) : WithdrawIntent()
    data class OnPartnerFoundingClick(val content: BottomSheetComposable) : WithdrawIntent()
    data class OnFoundPartnerMethodClick(val method: PartnerFoundMethod) : WithdrawIntent()
    data class UpdateReason(val reason: String) : WithdrawIntent()
    data object OnWithdrawClick : WithdrawIntent()
    data object OnNextClick : WithdrawIntent()
    data object onBackClick : WithdrawIntent()
}
