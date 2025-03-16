package com.puzzle.network.source.notification

import com.puzzle.network.model.notification.GetNotificationResponse

interface NotificationDataSource {
    suspend fun updateDeviceToken(token: String): Result<Unit>
    suspend fun postDeviceToken(): Result<Unit>
    suspend fun getNotifications(cursor: Int?): Result<List<GetNotificationResponse>>
    suspend fun readNotification(id: Int): Result<Unit>
}
