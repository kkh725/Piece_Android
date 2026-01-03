package com.puzzle.matching.graph.main.constant

import com.puzzle.domain.model.match.MatchInfo

sealed interface MatchingDialogType {
    data object NewMatching : MatchingDialogType
    data class Contact(val match : MatchInfo) : MatchingDialogType
    data object InSufficient : MatchingDialogType
    data class MatchingPoolEmpty(val matchingPoolEmptyType: MatchingPoolEmptyType) : MatchingDialogType
}

sealed class MatchingPoolEmptyType {
    object Basic : MatchingPoolEmptyType()
    object New : MatchingPoolEmptyType()
}