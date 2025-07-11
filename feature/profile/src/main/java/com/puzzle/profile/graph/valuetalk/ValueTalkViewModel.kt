package com.puzzle.profile.graph.valuetalk

import androidx.lifecycle.viewModelScope
import com.puzzle.common.base.BaseViewModel
import com.puzzle.common.event.EventHelper
import com.puzzle.common.event.PieceEvent
import com.puzzle.common.suspendRunCatching
import com.puzzle.common.ui.SnackBarState
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationHelper
import com.puzzle.profile.graph.valuetalk.contract.ValueTalkIntent
import com.puzzle.profile.graph.valuetalk.contract.ValueTalkState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ValueTalkViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    internal val navigationHelper: NavigationHelper,
    private val errorHelper: ErrorHelper,
    private val eventHelper: EventHelper,
) : BaseViewModel<ValueTalkState, ValueTalkIntent>(ValueTalkState()) {

    init {
        initValueTalk()
    }

    private fun initValueTalk() = viewModelScope.launch {
        suspendRunCatching {
            profileRepository.getMyValueTalks()
        }.onSuccess {
            setState { copy(valueTalks = it) }
        }.onFailure { errorHelper.sendError(it) }

        profileRepository.aiSummary
            .collect { response ->
                setState {
                    copy(
                        valueTalks = valueTalks.map { valueTalk ->
                            if (valueTalk.id == response.id) valueTalk.copy(summary = response.summary)
                            else valueTalk
                        }.toList()
                    )
                }
            }
    }

    internal fun connectSse() {
        viewModelScope.launch {
            suspendRunCatching {
                profileRepository.connectSSE()
            }.onFailure { errorHelper.sendError(it) }
        }
    }

    internal fun disconnectSse() {
        viewModelScope.launch {
            suspendRunCatching {
                profileRepository.disconnectSSE()
            }.onFailure { errorHelper.sendError(it) }
        }
    }

    override suspend fun processIntent(intent: ValueTalkIntent) {
        when (intent) {
            ValueTalkIntent.OnBackClick -> processBackClick()
            ValueTalkIntent.OnEditClick -> setEditMode()
            is ValueTalkIntent.OnUpdateClick -> updateValueTalk(intent.newValueTalks)
            is ValueTalkIntent.OnAiSummarySaveClick -> updateAiSummaryClick(intent.newValueTalk)
        }
    }

    private fun processBackClick() {
        when (currentState.screenState) {
            ValueTalkState.ScreenState.NORMAL -> navigationHelper.navigate(NavigationEvent.Up)
            ValueTalkState.ScreenState.EDITING ->
                setState { copy(screenState = ValueTalkState.ScreenState.NORMAL) }
        }
    }

    private fun setEditMode() = setState { copy(screenState = ValueTalkState.ScreenState.EDITING) }

    private fun updateValueTalk(valueTalks: List<MyValueTalk>) {
        if (!isValueTalkComplete(valueTalks)) {
            eventHelper.sendEvent(PieceEvent.ShowSnackBar(SnackBarState.Info("모든 항목을 작성해 주세요")))
            return
        }

        viewModelScope.launch {
            suspendRunCatching {
                profileRepository.updateMyValueTalks(valueTalks)
            }.onSuccess {
                val newValueTalks = currentState.valueTalks.zip(valueTalks) { old, new ->
                    if (old.answer == new.answer) {
                        new
                    } else {
                        new.copy(summary = "")
                    }
                }

                setState {
                    copy(
                        screenState = ValueTalkState.ScreenState.NORMAL,
                        valueTalks = newValueTalks,
                    )
                }
            }.onFailure { errorHelper.sendError(it) }
        }
    }

    private fun isValueTalkComplete(valueTalks: List<MyValueTalk>): Boolean =
        valueTalks.find { it.answer.length < 30 } == null

    private fun updateAiSummaryClick(valueTalk: MyValueTalk) = viewModelScope.launch {
        suspendRunCatching {
            profileRepository.updateAiSummary(
                profileTalkId = valueTalk.id,
                summary = valueTalk.summary,
            )
        }.onSuccess {
            setState {
                val newValueTalks = valueTalks.map {
                    if (it.id == valueTalk.id) valueTalk
                    else it
                }

                copy(
                    screenState = ValueTalkState.ScreenState.NORMAL,
                    valueTalks = newValueTalks,
                )
            }
        }.onFailure { errorHelper.sendError(it) }
    }
}
