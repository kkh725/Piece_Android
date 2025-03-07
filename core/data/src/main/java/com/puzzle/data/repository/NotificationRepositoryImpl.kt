package com.puzzle.data.repository

import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.network.source.notification.NotificationDataSource
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDataSource: NotificationDataSource,
) : NotificationRepository {
    override suspend fun updateDeviceToken(token: String): Result<Unit> =
        notificationDataSource.updateDeviceToken(token)

    override suspend fun readNotification(id: String): Result<Unit> {
        return Result.success(Unit)
    }
}
