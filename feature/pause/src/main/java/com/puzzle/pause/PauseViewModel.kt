package com.puzzle.pause

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.puzzle.analytics.AnalyticsHelper
import com.puzzle.common.event.EventHelper
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.user.UserRole.PENDING
import com.puzzle.domain.model.user.UserRole.USER
import com.puzzle.domain.repository.UserRepository
import com.puzzle.navigation.AuthGraph
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.NavigationEvent.TopLevelTo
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
    private val userRepository: UserRepository,
    private val navigationHelper: NavigationHelper,
    internal val eventHelper: EventHelper,
    private val analyticsHelper: AnalyticsHelper,
    private val errorHelper: ErrorHelper,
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

    private suspend fun processIntent(intent: PauseIntent) {
        when (intent) {
            is PauseIntent.OnCloseClick -> routeByUserRole()
        }
    }

    private suspend fun routeByUserRole() {
        userRepository.getUserInfo()
            .onSuccess { userInfo ->
                analyticsHelper.setUserId(userInfo.userId.toString())
                errorHelper.setUserId(userInfo.userId.toString())

                when (userInfo.userRole) {
                    PENDING, USER -> navigationHelper.navigate(TopLevelTo(route = MatchingGraph.MatchingRoute))
                    else -> navigationHelper.navigate(TopLevelTo(route = AuthGraph.LoginRoute))
                }
            }.onFailure {
                Log.d("test", it.stackTraceToString())

                navigationHelper.navigate(TopLevelTo(route = AuthGraph.LoginRoute))
            }
    }
}
