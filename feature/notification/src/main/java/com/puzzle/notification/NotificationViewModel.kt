package com.puzzle.notification

import com.airbnb.mvrx.MavericksViewModel
import com.airbnb.mvrx.MavericksViewModelFactory
import com.airbnb.mvrx.hilt.AssistedViewModelFactory
import com.airbnb.mvrx.hilt.hiltMavericksViewModelFactory
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.notification.Notification
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.notification.contract.NotificationIntent
import com.puzzle.notification.contract.NotificationState
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch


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

    private suspend fun processIntent(intent: NotificationIntent) {
        when (intent) {
            is NotificationIntent.OnItemClick -> checkAlarm(intent.notification)
            NotificationIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
        }
    }

    private fun checkAlarm(notification: Notification) {
        viewModelScope.launch {
            // 알림 읽기 API 호출
            setState {
                copy(
                    notifications = notifications.map { item ->
                        if (item.id == notification.id) item.copy(isRead = true) else item
                    }
                )
            }
        }
    }

    @AssistedFactory
    interface Factory : AssistedViewModelFactory<NotificationViewModel, NotificationState> {
        override fun create(state: NotificationState): NotificationViewModel
    }

    companion object :
        MavericksViewModelFactory<NotificationViewModel, NotificationState> by hiltMavericksViewModelFactory()
}
