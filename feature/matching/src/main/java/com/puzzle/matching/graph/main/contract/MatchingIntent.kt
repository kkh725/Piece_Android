package com.puzzle.matching.graph.main.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.matching.graph.detail.common.constant.PurchaseDialogType

sealed class MatchingIntent : UiIntent {
    data class OnAcceptClick(val dialogType: PurchaseDialogType) : MatchingIntent()
    data object OnDisMissClick : MatchingIntent()
    data object OnStoreClick : MatchingIntent()
    data object OnCheckMyProfileClick : MatchingIntent()
    data object OnEditProfileClick : MatchingIntent()
    data object OnNotificationClick : MatchingIntent()
    data object OnNewMatchingCardClick: MatchingIntent()
    data class OnMatchingCardClick(val match : MatchInfo) : MatchingIntent()
}
