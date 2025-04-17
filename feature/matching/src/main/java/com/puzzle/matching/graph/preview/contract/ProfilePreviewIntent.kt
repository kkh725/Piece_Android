package com.puzzle.matching.graph.preview.contract

import com.puzzle.common.base.UiIntent

sealed class ProfilePreviewIntent : UiIntent {
    data object OnCloseClick : ProfilePreviewIntent()
}
