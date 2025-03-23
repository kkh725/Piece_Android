package com.puzzle.network.model.notification

import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.model.notification.NotificationType
import com.puzzle.network.model.UNKNOWN_INT
import com.puzzle.network.model.UNKNOWN_STRING
import kotlinx.serialization.Serializable

@Serializable
data class GetNotificationResponse(
    val notificationType: String?,
    val notificationId: Int?,
    val isRead: Boolean?,
    val title: String?,
    val body: String?,
    val dateTime: String?,
) {
    fun toDomain() = Notification(
        notificationType = NotificationType.create(notificationType),
        id = notificationId ?: UNKNOWN_INT,
        isRead = isRead ?: false,
        title = title ?: UNKNOWN_STRING,
        body = body ?: UNKNOWN_STRING,
        dateTime = dateTime ?: UNKNOWN_STRING,
    )
}
