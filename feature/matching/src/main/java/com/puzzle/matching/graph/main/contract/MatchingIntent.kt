package com.puzzle.matching.graph.main.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.matching.graph.main.constant.MatchingDialogType

sealed class MatchingIntent : UiIntent {
    data class OnConfirmDialogClick(val dialogType: MatchingDialogType) : MatchingIntent()
    data object OnDisMissClick : MatchingIntent()
    data object OnStoreClick : MatchingIntent()
    data object OnCheckMyProfileClick : MatchingIntent()
    data object OnEditProfileClick : MatchingIntent()
    data object OnNotificationClick : MatchingIntent()
    data object OnPullToRefresh : MatchingIntent()
    data object OnNewMatchingCardClick: MatchingIntent()
    data class OnMatchingCardClick(val match : MatchInfo) : MatchingIntent()
}
