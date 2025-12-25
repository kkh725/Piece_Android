package com.puzzle.matching.graph.block

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.matching.graph.block.contract.BlockIntent
import com.puzzle.matching.graph.block.contract.BlockState
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BlockViewModel @Inject constructor(
    private val matchingRepository: MatchingRepository,
    internal val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    private val savedStateHandle: SavedStateHandle,
) : BaseViewModel<BlockState, BlockIntent>(BlockState()) {
    val matchId: Int by lazy { requireNotNull(savedStateHandle["matchId"]) }
    val userName: String by lazy { requireNotNull(savedStateHandle["userName"]) }

    override suspend fun processIntent(intent: BlockIntent) {
        when (intent) {
            BlockIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
            is BlockIntent.OnBlockButtonClick -> blockUser()
            BlockIntent.OnDismissClick -> setState { copy(isBlockDone = false) }
            BlockIntent.OnBlockDoneClick -> navigationHelper.navigate(
                NavigationEvent.To(
                    route = MatchingGraph.MatchingRoute,
                    popUpTo = true,
                )
            )
        }
    }

    private fun blockUser() = viewModelScope.launch {
        suspendRunCatching {
            matchingRepository.blockUser(matchId = matchId)
        }.onSuccess {
            setState { copy(isBlockDone = true) }
        }.onFailure { errorHelper.sendError(it) }
    }
}

