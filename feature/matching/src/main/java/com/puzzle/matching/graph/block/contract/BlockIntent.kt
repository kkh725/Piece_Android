package com.puzzle.matching.graph.block.contract

import com.puzzle.common.base.UiIntent

sealed class BlockIntent : UiIntent {
    data object OnBackClick : BlockIntent()
    data class OnBlockButtonClick(val userId: Int) : BlockIntent()
    data object OnBlockDoneClick : BlockIntent()
}
