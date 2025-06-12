package com.puzzle.pause

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puzzle.common.event.EventHelper
import com.puzzle.navigation.AuthGraph
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.pause.contract.PauseIntent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PauseViewModel @Inject constructor(
    private val navigationHelper: NavigationHelper,
    internal val eventHelper: EventHelper,
) : ViewModel() {
    private val intents = Channel<PauseIntent>(BUFFERED)

    init {
        intents.receiveAsFlow()
            .onEach(::processIntent)
            .launchIn(viewModelScope)
    }

    internal fun onIntent(intent: PauseIntent) = viewModelScope.launch {
        intents.send(intent)
    }

    private fun processIntent(intent: PauseIntent) {
        when (intent) {
            is PauseIntent.OnCloseClick -> navigationHelper.navigate(
                NavigationEvent.To(
                    route = AuthGraph.LoginRoute,
                    popUpTo = true,
                )
            )
        }
    }
}
