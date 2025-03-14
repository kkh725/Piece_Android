package com.puzzle.domain.repository

import com.puzzle.domain.model.notification.Notification

interface NotificationRepository {
    suspend fun updateDeviceToken(token: String): Result<Unit>
    suspend fun readNotification(id: String): Result<Unit>
    suspend fun getNotifications(cursor: Int?): Result<List<Notification>>
}
