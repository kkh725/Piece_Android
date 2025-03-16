package com.puzzle.data.repository

import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.source.notification.NotificationDataSource
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDataSource: NotificationDataSource,
) : NotificationRepository {
    override suspend fun updateDeviceToken(token: String): Result<Unit> =
        notificationDataSource.updateDeviceToken(token)

    override suspend fun readNotification(id: Int): Result<Unit> =
        notificationDataSource.readNotification(id)

    override suspend fun getNotifications(cursor: Int?): Result<List<Notification>> =
        notificationDataSource.getNotifications(cursor).mapCatching {
            it.map(GetNotificationResponse::toDomain)
        }
}
