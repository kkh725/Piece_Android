package com.puzzle.network.source.notification

interface NotificationDataSource {
    suspend fun postDeviceToken(token: String): Result<Unit>
}
