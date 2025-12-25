package com.puzzle.matching.graph.block.contract

import com.puzzle.common.base.UiIntent

sealed class BlockIntent : UiIntent {
    data object OnBackClick : BlockIntent()
    data object OnBlockButtonClick : BlockIntent()
    data object OnBlockDoneClick : BlockIntent()
    data object OnDismissClick : BlockIntent()
}
