package com.puzzle.matching.graph.block.contract

import com.puzzle.common.base.UiState

data class BlockState(
    val isBlockDone: Boolean = false,
) : UiState
