package com.puzzle.profile.graph.valuepick

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.suspendRunCatching
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.profile.graph.valuepick.contract.ValuePickIntent
import com.puzzle.profile.graph.valuepick.contract.ValuePickState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ValuePickViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    internal val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
) : BaseViewModel<ValuePickState, ValuePickIntent>(ValuePickState()) {

    init {
        initValuePick()
    }

    private fun initValuePick() = viewModelScope.launch {
        suspendRunCatching {
            profileRepository.getMyValuePicks()
        }.onSuccess {
            setState { copy(valuePicks = it) }
        }.onFailure { errorHelper.sendError(it) }
    }

    override suspend fun processIntent(intent: ValuePickIntent) {
        when (intent) {
            is ValuePickIntent.OnUpdateClick -> updateValuePicks(intent.newValuePicks)
            ValuePickIntent.OnEditClick -> setEditMode()
            ValuePickIntent.OnBackClick -> processOnBackClick()
        }
    }

    private fun setEditMode() = setState { copy(screenState = ValuePickState.ScreenState.EDITING) }

    private fun updateValuePicks(valuePicks: List<MyValuePick>) = viewModelScope.launch {
        suspendRunCatching {
            profileRepository.updateMyValuePicks(valuePicks)
        }.onSuccess {
            setState {
                copy(
                    valuePicks = it,
                    screenState = ValuePickState.ScreenState.NORMAL,
                )
            }
        }.onFailure { errorHelper.sendError(it) }
    }

    private fun processOnBackClick() {
        when (currentState.screenState) {
            ValuePickState.ScreenState.EDITING ->
                setState { copy(screenState = ValuePickState.ScreenState.NORMAL) }

            ValuePickState.ScreenState.NORMAL -> navigationHelper.navigate(NavigationEvent.Up)
        }
    }
}
