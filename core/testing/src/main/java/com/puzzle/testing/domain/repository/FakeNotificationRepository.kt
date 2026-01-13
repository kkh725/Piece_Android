package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository

class FakeNotificationRepository : NotificationRepository {
    private var deviceToken: String = ""
    private var notifications: List<Notification> = emptyList()
    private var hasUnreadNotifications: Boolean = false

    fun setNotifications(list: List<Notification>) {
        this.notifications = list
    }

    fun setHasUnreadNotifications(hasUnreadNotifications : Boolean) {
        this.hasUnreadNotifications = hasUnreadNotifications
    }

    fun getSavedToken(): String = deviceToken

    override suspend fun updateDeviceToken(token: String) {
        this.deviceToken = token
    }

    override suspend fun readNotification(id: Int) {}

    override suspend fun getNotifications(cursor: Int?): List<Notification> = notifications

    override suspend fun hasUnreadNotifications(): Boolean = hasUnreadNotifications
}