package com.puzzle.notification

import com.airbnb.mvrx.MavericksViewModel
import com.airbnb.mvrx.MavericksViewModelFactory
import com.airbnb.mvrx.hilt.AssistedViewModelFactory
import com.airbnb.mvrx.hilt.hiltMavericksViewModelFactory
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.navigation.MatchingGraphDest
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
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.UnknownHostException


class NotificationViewModel @AssistedInject constructor(
    @Assisted initialState: NotificationState,
    private val notificationRepository: NotificationRepository,
    private val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : MavericksViewModel<NotificationState>(initialState) {
    private val _intents = Channel<NotificationIntent>(BUFFERED)

    init {
        _intents.receiveAsFlow()
            .onEach(::processIntent)
            .launchIn(viewModelScope)
    }

    internal fun onIntent(intent: NotificationIntent) = viewModelScope.launch {
        _intents.send(intent)
    }

    private fun processIntent(intent: NotificationIntent) {
        when (intent) {
            is NotificationIntent.OnItemClick -> readNotification(intent.notification)
            NotificationIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
            NotificationIntent.OnListEndReached -> loadNotifications()
        }
    }

    private fun loadNotifications() {
        withState { state ->
            viewModelScope.launch {
                if (state.pagingState == IDLE || state.pagingState == ERROR) {

                    setState { copy(pagingState = PAGINATING) }

                    notificationRepository.getNotifications(state.notifications?.lastOrNull()?.id)
                        .onSuccess { newNotifications ->
                            setState {
                                val oldNotifications = state.notifications ?: emptyList()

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

                    navigationHelper.navigate(To(MatchingGraphDest.MatchingRoute))
                }.onFailure { errorHelper.sendError(it) }
        }
    }

    @AssistedFactory
    interface Factory : AssistedViewModelFactory<NotificationViewModel, NotificationState> {
        override fun create(state: NotificationState): NotificationViewModel
    }

    companion object :
        MavericksViewModelFactory<NotificationViewModel, NotificationState> by hiltMavericksViewModelFactory()
}
