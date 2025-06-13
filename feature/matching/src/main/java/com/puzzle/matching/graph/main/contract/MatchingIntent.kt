package com.puzzle.matching.graph.main.contract

import com.puzzle.common.base.UiIntent

sealed class MatchingIntent : UiIntent {
    data object OnButtonClick : MatchingIntent()
    data object OnStoreClick : MatchingIntent()
    data object OnCheckMyProfileClick : MatchingIntent()
    data object OnMatchingDetailClick : MatchingIntent()
    data object OnEditProfileClick : MatchingIntent()
    data object OnNotificationClick : MatchingIntent()
    data object OnNoticeClick : MatchingIntent()
}
