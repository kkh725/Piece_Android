package com.puzzle.data.repository

import com.puzzle.datastore.datasource.token.LocalTokenDataSource
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.source.notification.NotificationDataSource
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDataSource: NotificationDataSource,
    private val localTokenDataSource: LocalTokenDataSource,
) : NotificationRepository {
    override suspend fun updateDeviceToken(token: String) {
        val accessToken = localTokenDataSource.accessToken.firstOrNull()

        if (accessToken.isNullOrBlank()) return

        notificationDataSource.updateDeviceToken(token)
    }

    override suspend fun readNotification(id: Int) = notificationDataSource.readNotification(id)

    override suspend fun getNotifications(cursor: Int?): List<Notification> =
        notificationDataSource.getNotifications(cursor).map(GetNotificationResponse::toDomain)

    override suspend fun hasUnreadNotifications(): Boolean = notificationDataSource.getNotificationCount() > 0
}
