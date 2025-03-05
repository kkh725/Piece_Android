package com.puzzle.alarm

import com.airbnb.mvrx.MavericksViewModel
import com.airbnb.mvrx.MavericksViewModelFactory
import com.airbnb.mvrx.hilt.AssistedViewModelFactory
import com.airbnb.mvrx.hilt.hiltMavericksViewModelFactory
import com.puzzle.alarm.contract.AlarmIntent
import com.puzzle.alarm.contract.AlarmState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.navigation.NavigationHelper
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch


class AlarmViewModel @AssistedInject constructor(
    @Assisted initialState: AlarmState,
    internal val navigationHelper: NavigationHelper,
    internal val errorHelper: ErrorHelper,
) : MavericksViewModel<AlarmState>(initialState) {
    private val _intents = Channel<AlarmIntent>(BUFFERED)

    init {
        _intents.receiveAsFlow()
            .onEach(::processIntent)
            .launchIn(viewModelScope)
    }

    internal fun onIntent(intent: AlarmIntent) = viewModelScope.launch {
        _intents.send(intent)
    }

    private suspend fun processIntent(intent: AlarmIntent) {
        when (intent) {
            is AlarmIntent.OnItemClick -> checkAlarm(intent.alarmType)
        }
    }

    private fun checkAlarm(alarmType: AlarmState.Type) {
        viewModelScope.launch {
            setState {
                copy(
                    itemStates = itemStates.map { item ->
                        if (item.type == alarmType) item.copy(isChecked = true) else item
                    }
                )
            }
        }
    }

    @AssistedFactory
    interface Factory : AssistedViewModelFactory<AlarmViewModel, AlarmState> {
        override fun create(state: AlarmState): AlarmViewModel
    }

    companion object :
        MavericksViewModelFactory<AlarmViewModel, AlarmState> by hiltMavericksViewModelFactory()
}
