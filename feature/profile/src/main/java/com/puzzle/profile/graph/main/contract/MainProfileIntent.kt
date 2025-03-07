package com.puzzle.profile.graph.main.contract

sealed class MainProfileIntent {
    data object OnBasicProfileClick : MainProfileIntent()
    data object OnNotificationClick : MainProfileIntent()
    data object OnValueTalkClick : MainProfileIntent()
    data object OnValuePickClick : MainProfileIntent()
}
