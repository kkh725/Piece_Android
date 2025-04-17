package com.puzzle.auth.graph.login.contract

import com.puzzle.common.base.UiState

data class LoginState(
    val isLoading: Boolean = false,
) : UiState
