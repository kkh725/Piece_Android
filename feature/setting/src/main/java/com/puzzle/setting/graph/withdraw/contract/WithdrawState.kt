package com.puzzle.setting.graph.withdraw.contract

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

enum class PartnerFoundMethod(val displayText: String) {
    PIECE("피스를 통해 만났어요"),
    OTHER("다른 경로로 만났어요");
}
