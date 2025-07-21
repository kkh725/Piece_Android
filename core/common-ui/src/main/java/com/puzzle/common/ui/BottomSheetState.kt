package com.puzzle.common.ui

import androidx.compose.material.ModalBottomSheetState
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

typealias BottomSheetComposable = @Composable (() -> Unit)

@Composable
fun rememberPieceBottomSheetState(
    initContent: BottomSheetContent? = null,
    bottomSheetState: ModalBottomSheetState = rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        skipHalfExpanded = true,
    ),
): PieceBottomSheetState {
    return remember(initContent, bottomSheetState) {
        PieceBottomSheetState(
            initContent = initContent,
            state = bottomSheetState
        )
    }
}

class PieceBottomSheetState(
    initContent: BottomSheetContent? = null,
    val state: ModalBottomSheetState,
) {
    var content by mutableStateOf<BottomSheetContent?>(initContent)
    val isVisible get() = state.isVisible
    val isHidden get() = state.currentValue == ModalBottomSheetValue.Hidden
    val currentValue get() = state.currentValue

    suspend fun hide() = state.hide()
    suspend fun show() = state.show()
    fun onDismiss() = content?.onDismiss?.invoke()
}

data class BottomSheetContent(
    val sheetComposable: BottomSheetComposable,
    val onDismiss: () -> Unit = {},
)
