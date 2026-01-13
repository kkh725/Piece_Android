package com.puzzle.domain.repository

import com.puzzle.domain.model.notification.Notification

interface NotificationRepository {
    suspend fun updateDeviceToken(token: String)
    suspend fun readNotification(id: Int)
    suspend fun getNotifications(cursor: Int?): List<Notification>
    suspend fun hasUnreadNotifications(): Boolean
}
