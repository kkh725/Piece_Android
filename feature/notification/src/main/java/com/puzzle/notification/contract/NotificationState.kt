package com.puzzle.notification.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.domain.model.notification.Notification

data class NotificationState(
    val notifications: List<Notification> = emptyList(),
) : MavericksState
