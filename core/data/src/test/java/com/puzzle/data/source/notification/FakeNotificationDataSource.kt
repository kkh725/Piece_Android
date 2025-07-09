package com.puzzle.data.source.notification

import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.source.notification.NotificationDataSource

class FakeNotificationDataSource : NotificationDataSource {
    override suspend fun updateDeviceToken(token: String) {}
    override suspend fun postDeviceToken() {}
    override suspend fun getNotifications(cursor: Int?): List<GetNotificationResponse> = emptyList()
    override suspend fun readNotification(id: Int) {}
}
