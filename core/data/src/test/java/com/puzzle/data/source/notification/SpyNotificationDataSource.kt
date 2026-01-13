package com.puzzle.data.source.notification

import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.source.notification.NotificationDataSource

class SpyNotificationDataSource : NotificationDataSource {
    var updateDeviceTokenCallCount: Int = 0
    override suspend fun updateDeviceToken(token: String) {
        updateDeviceTokenCallCount++
    }

    override suspend fun getNotificationCount(): Int  = 0
    override suspend fun postDeviceToken() {}
    override suspend fun getNotifications(cursor: Int?): List<GetNotificationResponse> = emptyList()
    override suspend fun readNotification(id: Int) {}
}
