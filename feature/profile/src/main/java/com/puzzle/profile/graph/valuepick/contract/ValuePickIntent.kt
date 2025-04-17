package com.puzzle.profile.graph.valuepick.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.domain.model.profile.MyValuePick

sealed class ValuePickIntent : UiIntent {
    data class OnUpdateClick(val newValuePicks: List<MyValuePick>) : ValuePickIntent()
    data object OnEditClick : ValuePickIntent()
    data object OnBackClick : ValuePickIntent()
}
