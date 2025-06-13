package com.puzzle.pause.contract

sealed class PauseIntent {
    data object OnCloseClick : PauseIntent()
}
