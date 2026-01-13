package com.puzzle.network.source.notification

import com.puzzle.network.model.notification.GetNotificationResponse

interface NotificationDataSource {
    suspend fun updateDeviceToken(token: String)
    suspend fun postDeviceToken()
    suspend fun getNotifications(cursor: Int?): List<GetNotificationResponse>
    suspend fun getNotificationCount(): Int
    suspend fun readNotification(id: Int)
}
