package com.puzzle.matching.graph.report.contract

import com.puzzle.common.base.UiIntent

sealed class ReportIntent : UiIntent {
    data object OnBackClick : ReportIntent()
    data class OnReportButtonClick(val reason: String) : ReportIntent()
    data object OnReportDoneClick : ReportIntent()
    data object OnDismissClick : ReportIntent()
    data class SelectReportReason(val reason: ReportState.ReportReason) : ReportIntent()
}
