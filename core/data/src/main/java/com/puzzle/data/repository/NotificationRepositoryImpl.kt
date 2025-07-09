package com.puzzle.data.repository

import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.source.notification.NotificationDataSource
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDataSource: NotificationDataSource,
) : NotificationRepository {
    override suspend fun updateDeviceToken(token: String) =
        notificationDataSource.updateDeviceToken(token)

    override suspend fun readNotification(id: Int) = notificationDataSource.readNotification(id)

    override suspend fun getNotifications(cursor: Int?): List<Notification> =
        notificationDataSource.getNotifications(cursor).map(GetNotificationResponse::toDomain)
}
