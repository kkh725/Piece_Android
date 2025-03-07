package com.puzzle.domain.model.notification

data class Notification(
    val notificationType: NotificationType,
    val id: String,
    val title: String,
    val body: String,
    val dateTime: String,
    val isRead: Boolean,
)

enum class NotificationType {
    PROFILE_APPROVED,
    PROFILE_REJECTED,
    MATCH_NEW,
    MATCH_ACCEPTED,
    MATCH_SUCCESS;

    companion object {
        fun create(value: String?): NotificationType {
            return NotificationType.entries.firstOrNull { it.name == value } ?: MATCH_SUCCESS
        }
    }
}
