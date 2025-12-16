package com.puzzle.matching.graph.detail.contract

import androidx.annotation.StringRes

sealed class MatchingDetailSideEffect {
    data class ShowMatchingSnackBar(@param:StringRes val resId: Int, val count: Int? = null) : MatchingDetailSideEffect()
}