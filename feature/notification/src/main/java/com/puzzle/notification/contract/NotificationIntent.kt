package com.puzzle.notification.contract

import com.puzzle.domain.model.notification.Notification

sealed class NotificationIntent {
    data class OnItemClick(val notification: Notification) : NotificationIntent()
    data object OnBackClick : NotificationIntent()
    data object OnListEndReached : NotificationIntent()
}
