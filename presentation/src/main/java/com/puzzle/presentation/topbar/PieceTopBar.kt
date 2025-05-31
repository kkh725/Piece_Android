package com.puzzle.presentation.topbar

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import com.puzzle.common.ui.TopBarState
import com.puzzle.designsystem.component.PieceMainTopBar
import com.puzzle.designsystem.component.PiecePuzzleTopBar
import com.puzzle.designsystem.component.PieceSubBackTopBar
import com.puzzle.designsystem.component.PieceSubCloseTopBar

@Composable
internal fun PieceTopBar(topBarState: TopBarState) {
    AnimatedContent(targetState = topBarState) { state ->
        when (state) {
            is TopBarState.Main -> PieceMainTopBar(
                title = state.title,
                textStyle = state.textStyle,
                titleColor = state.titleColor,
                modifier = state.modifier,
                rightComponent = state.rightComponent,
            )

            is TopBarState.Puzzle -> PiecePuzzleTopBar(
                count = state.count,
                chipColor = state.chipColor,
                contentColor = state.contentColor,
                modifier = state.modifier,
                isShowPlus = state.isShowPlus,
                leftComponent = state.leftComponent,
                rightComponent = state.rightComponent,
                onStoreClick = state.onStoreClick,
            )

            is TopBarState.SubBack -> PieceSubBackTopBar(
                title = state.title,
                onBackClick = state.onBackClick,
                modifier = state.modifier,
                isShowBackButton = state.isShowBackButton,
                rightComponent = state.rightComponent,
            )

            is TopBarState.SubClose -> {
                PieceSubCloseTopBar(
                    title = state.title,
                    onCloseClick = state.onCloseClick,
                    modifier = state.modifier,
                    closeButtonEnabled = state.closeButtonEnabled,
                    contentColor = state.contentColor,
                )
            }

            TopBarState.None -> Unit
        }
    }
}
