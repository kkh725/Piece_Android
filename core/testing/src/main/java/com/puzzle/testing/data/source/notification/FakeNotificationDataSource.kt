package com.puzzle.data.fake.source.notification

import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.source.notification.NotificationDataSource

class FakeNotificationDataSource : NotificationDataSource {
    override suspend fun updateDeviceToken(token: String): Result<Unit> = Result.success(Unit)

    override suspend fun postDeviceToken(): Result<Unit> = Result.success(Unit)
    override suspend fun getNotifications(cursor: Int?): Result<List<GetNotificationResponse>> =
        Result.success(emptyList())

    override suspend fun readNotification(id: Int): Result<Unit> = Result.success(Unit)
}
