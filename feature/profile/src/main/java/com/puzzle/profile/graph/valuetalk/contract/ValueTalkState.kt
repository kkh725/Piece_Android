package com.puzzle.profile.graph.valuetalk.contract

import com.puzzle.common.base.UiState
import com.puzzle.domain.model.profile.MyValueTalk

data class ValueTalkState(
    val screenState: ScreenState = ScreenState.NORMAL,
    val valueTalks: List<MyValueTalk> = emptyList(),
) : UiState {
    val isValueTalkComplete: Boolean get() = valueTalks.find { it.answer.length < 30 } == null
    val invalidValueTalkIndexes: Set<Int>
        get() = valueTalks.mapIndexedNotNull { index, talk ->
            if (talk.answer.length < 30) index else null
        }.toSet()

    enum class ScreenState {
        EDITING,
        NORMAL
    }
}
