package com.puzzle.notification

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.notification.contract.NotificationIntent
import com.puzzle.notification.contract.NotificationState
import com.puzzle.notification.contract.NotificationState.Companion.PAGING_SIZE
import com.puzzle.notification.contract.NotificationState.PagingState.END
import com.puzzle.notification.contract.NotificationState.PagingState.ERROR
import com.puzzle.notification.contract.NotificationState.PagingState.IDLE
import com.puzzle.notification.contract.NotificationState.PagingState.PAGINATING
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.UnknownHostException
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<NotificationState, NotificationIntent>(NotificationState()) {

    override suspend fun processIntent(intent: NotificationIntent) {
        when (intent) {
            is NotificationIntent.OnItemClick -> readNotification(intent.notification)
            NotificationIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
            NotificationIntent.OnListEndReached -> loadNotifications()
        }
    }

    private fun loadNotifications() {
        viewModelScope.launch {
            if (currentState.pagingState == IDLE || currentState.pagingState == ERROR) {

                setState { copy(pagingState = PAGINATING) }

                notificationRepository.getNotifications(currentState.notifications?.lastOrNull()?.id)
                    .onSuccess { newNotifications ->
                        setState {
                            val oldNotifications = currentState.notifications ?: emptyList()

                            copy(
                                notifications = oldNotifications
                                    .plus(newNotifications)
                                    .toList(),
                                pagingState = if (newNotifications.size == PAGING_SIZE) IDLE else END
                            )
                        }
                    }.onFailure { error ->
                        setState { copy(pagingState = ERROR) }

                        if (error is ConnectException) {
                            return@onFailure
                        }

                        if (error is UnknownHostException) {
                            return@onFailure
                        }

                        errorHelper.sendError(error)
                    }
            }
        }
    }

    private fun readNotification(notification: Notification) {
        viewModelScope.launch {
            notificationRepository.readNotification(notification.id)
                .onSuccess {
                    setState {
                        copy(
                            notifications = notifications?.map { item ->
                                if (item.id == notification.id) item.copy(isRead = true) else item
                            }
                        )
                    }

                    navigationHelper.navigate(To(MatchingGraph.MatchingRoute))
                }.onFailure { errorHelper.sendError(it) }
        }
    }
}
