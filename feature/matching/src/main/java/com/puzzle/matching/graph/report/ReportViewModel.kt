package com.puzzle.matching.graph.report

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.matching.graph.report.contract.ReportIntent
import com.puzzle.matching.graph.report.contract.ReportState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    internal val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    private val savedStateHandle: SavedStateHandle,
) : BaseViewModel<ReportState, ReportIntent>(ReportState()) {
    val userName: String by lazy { requireNotNull(savedStateHandle["userName"]) }
    val userId: Int by lazy { requireNotNull(savedStateHandle["userId"]) }

    override suspend fun processIntent(intent: ReportIntent) {
        when (intent) {
            ReportIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)

            is ReportIntent.OnReportButtonClick -> reportUser(reason = intent.reason)

            ReportIntent.OnReportDoneClick -> navigationHelper.navigate(
                NavigationEvent.To(
                    route = MatchingGraph.MatchingRoute,
                    popUpTo = true,
                )
            )
            ReportIntent.OnDismissClick -> setState { copy(isReportDone = false) }

            is ReportIntent.SelectReportReason -> setState {
                copy(selectedReason = if (selectedReason != intent.reason) intent.reason else null)
            }
        }
    }

    private fun reportUser(reason: String) = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.reportUser(userId = userId, reason = reason)
        }.onSuccess {
            setState { copy(isReportDone = true) }
        }.onFailure { errorHelper.sendError(it) }
    }
}
