package com.puzzle.notification.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.domain.model.notification.Notification

data class NotificationState(
    val notifications: List<Notification>? = null,
    val pagingState: PagingState = PagingState.IDLE,
) : MavericksState {
    enum class PagingState {
        IDLE,
        PAGINATING,
        ERROR,
        END,
    }

    companion object {
        const val PAGING_SIZE = 10
    }
}
