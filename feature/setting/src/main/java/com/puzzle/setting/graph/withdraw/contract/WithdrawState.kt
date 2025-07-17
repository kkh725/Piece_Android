package com.puzzle.setting.graph.withdraw.contract

import androidx.annotation.StringRes
import com.puzzle.common.base.UiState

data class WithdrawState(
    val currentPage: WithdrawPage = WithdrawPage.REASON,
    val isLoading: Boolean = false,
    val selectedReason: WithdrawReason? = null,
    val foundPartnerWay: PartnerFoundMethod? = null,
    val reason: String = "",
) : UiState

enum class WithdrawReason(val label: String) {
    FoundPartner("애인이 생겼어요"),
    NeedRest("잠깐 쉬고 싶어요"),
    PoorUsability("어플 사용성이 별로에요"),
    Other("기타"),
}

enum class WithdrawPage {
    REASON,
    CONFIRM;

    companion object {
        fun getNextPage(currentPage: WithdrawPage): WithdrawPage {
            return when (currentPage) {
                REASON -> CONFIRM
                CONFIRM -> CONFIRM
            }
        }

        fun getPreviousPage(currentPage: WithdrawPage): WithdrawPage? {
            return when (currentPage) {
                CONFIRM -> REASON
                REASON -> null
            }
        }
    }
}

enum class PartnerFoundMethod(@StringRes val stringRes: Int) {
    PIECE(com.puzzle.designsystem.R.string.withdraw_found_partner_piece),
    OTHER(com.puzzle.designsystem.R.string.withdraw_found_partner_other);
}
