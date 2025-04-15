package com.puzzle.profile.graph.valuetalk.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.domain.model.profile.MyValueTalk

data class ValueTalkState(
    val screenState: ScreenState = ScreenState.NORMAL,
    val valueTalks: List<MyValueTalk> = emptyList(),
) : MavericksState {
    val isValueTalkComplete: Boolean = valueTalks.find { it.answer.isBlank() } == null

    enum class ScreenState {
        EDITING,
        NORMAL
    }
}
