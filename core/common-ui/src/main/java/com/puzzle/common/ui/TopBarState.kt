package com.puzzle.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

sealed class TopBarState {
    data class Main(
        val title: String,
        val rightComponent: @Composable () -> Unit = {}
    ) : TopBarState()

    data class SubBack(
        val title: String,
        val onBackClick: () -> Unit,
        val rightComponent: @Composable () -> Unit = {}
    ) : TopBarState()

    data class SubClose(
        val title: String,
        val onCloseClick: () -> Unit,
        val contentColor: Color,
    ) : TopBarState()

    data class Puzzle(
        val count: Int,
        val chipColor: Color,
        val contentColor: Color,
        val isShowPlus: Boolean = true,
        val leftComponent: @Composable () -> Unit = {},
        val rightComponent: @Composable () -> Unit = {},
        val onStoreClick: () -> Unit = {}
    ) : TopBarState()
}
