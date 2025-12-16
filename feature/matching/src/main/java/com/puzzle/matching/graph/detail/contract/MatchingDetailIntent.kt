package com.puzzle.matching.graph.detail.contract

import androidx.compose.runtime.Composable
import com.puzzle.common.base.UiIntent
import com.puzzle.matching.graph.detail.common.constant.MatchingDetailDialogType

sealed class MatchingDetailIntent : UiIntent {
    data object OnMatchingDetailCloseClick : MatchingDetailIntent()
    data object OnPreviousPageClick : MatchingDetailIntent()
    data object OnNextPageClick : MatchingDetailIntent()
    data object OnReportClick : MatchingDetailIntent()
    data object OnBlockClick : MatchingDetailIntent()
    data class OnConfirmDialogClick(val dialogType: MatchingDetailDialogType) : MatchingDetailIntent()
    data object OnDismissDialogClick : MatchingDetailIntent()
    data class OnShowDialog(val dialogType: MatchingDetailDialogType) : MatchingDetailIntent()
    data class OnMoreClick(val content: @Composable () -> Unit) : MatchingDetailIntent()

    data object OnShowOpponentImageClick : MatchingDetailIntent()
    data object OnAcceptMatchingClick : MatchingDetailIntent()
}
