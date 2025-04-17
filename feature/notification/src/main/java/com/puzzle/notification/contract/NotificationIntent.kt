package com.puzzle.notification.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.domain.model.notification.Notification

sealed class NotificationIntent : UiIntent {
    data class OnItemClick(val notification: Notification) : NotificationIntent()
    data object OnBackClick : NotificationIntent()
    data object OnListEndReached : NotificationIntent()
}
