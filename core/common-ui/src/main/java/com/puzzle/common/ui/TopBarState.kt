package com.puzzle.common.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

sealed class TopBarState {
    data class Main(
        val title: String,
        val textStyle: TextStyle,
        val titleColor: Color,
        val modifier: Modifier = Modifier,
        val rightComponent: @Composable () -> Unit = {},
    ) : TopBarState()

    data class SubBack(
        val title: String,
        val onBackClick: () -> Unit,
        val modifier: Modifier = Modifier,
        val isShowBackButton: Boolean = true,
        val rightComponent: @Composable () -> Unit = {}
    ) : TopBarState()

    data class SubClose(
        val title: String,
        val onCloseClick: () -> Unit,
        val contentColor: Color,
        val modifier: Modifier = Modifier,
        val closeButtonEnabled: Boolean = true,
    ) : TopBarState()

    data class Puzzle(
        val count: Int,
        val chipColor: Color,
        val contentColor: Color,
        val modifier: Modifier = Modifier,
        val isShowPlus: Boolean = true,
        val leftComponent: @Composable () -> Unit = {},
        val rightComponent: @Composable () -> Unit = {},
        val onStoreClick: () -> Unit = {}
    ) : TopBarState()

    data object None : TopBarState()
}
