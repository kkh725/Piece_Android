package com.puzzle.store.contract

import com.puzzle.common.base.UiState

data class StoreState(
    val isLoading: Boolean = false,
) : UiState
