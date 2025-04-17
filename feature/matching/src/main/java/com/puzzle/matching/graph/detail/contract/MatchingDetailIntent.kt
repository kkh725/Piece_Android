package com.puzzle.matching.graph.detail.contract

import androidx.compose.runtime.Composable
import com.puzzle.common.base.UiIntent

sealed class MatchingDetailIntent : UiIntent {
    data object OnMatchingDetailCloseClick : MatchingDetailIntent()
    data object OnPreviousPageClick : MatchingDetailIntent()
    data object OnNextPageClick : MatchingDetailIntent()
    data object OnReportClick : MatchingDetailIntent()
    data object OnBlockClick : MatchingDetailIntent()
    data object OnAcceptClick : MatchingDetailIntent()
    data object OnDeclineClick : MatchingDetailIntent()
    data class OnMoreClick(val content: @Composable () -> Unit) : MatchingDetailIntent()
}
