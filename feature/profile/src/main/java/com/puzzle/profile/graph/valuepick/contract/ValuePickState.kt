package com.puzzle.profile.graph.valuepick.contract

import com.puzzle.common.base.UiState
import com.puzzle.domain.model.profile.MyValuePick

data class ValuePickState(
    val screenState: ScreenState = ScreenState.NORMAL,
    val valuePicks: List<MyValuePick> = emptyList(),
) : UiState {

    enum class ScreenState {
        EDITING,
        NORMAL
    }
}
