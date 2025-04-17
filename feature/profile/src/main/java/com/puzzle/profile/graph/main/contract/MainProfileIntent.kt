package com.puzzle.profile.graph.main.contract

import com.puzzle.common.base.UiIntent

sealed class MainProfileIntent : UiIntent {
    data object OnBasicProfileClick : MainProfileIntent()
    data object OnNotificationClick : MainProfileIntent()
    data object OnValueTalkClick : MainProfileIntent()
    data object OnValuePickClick : MainProfileIntent()
}
