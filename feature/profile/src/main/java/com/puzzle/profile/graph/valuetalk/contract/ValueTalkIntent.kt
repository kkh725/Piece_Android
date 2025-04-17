package com.puzzle.profile.graph.valuetalk.contract

import com.puzzle.common.base.UiIntent
import com.puzzle.domain.model.profile.MyValueTalk

sealed class ValueTalkIntent : UiIntent {
    data class OnUpdateClick(val newValueTalks: List<MyValueTalk>) : ValueTalkIntent()
    data class OnAiSummarySaveClick(val newValueTalk: MyValueTalk) : ValueTalkIntent()
    data object OnEditClick : ValueTalkIntent()
    data object OnBackClick : ValueTalkIntent()
}
