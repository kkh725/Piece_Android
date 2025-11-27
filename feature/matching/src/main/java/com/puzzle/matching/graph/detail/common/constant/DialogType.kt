package com.puzzle.matching.graph.detail.common.constant

sealed interface DialogType

sealed interface BasicDialogType : DialogType {
    data object AcceptMatching : BasicDialogType
    data object DeclineMatching : BasicDialogType
    data object ProfileImageDetail : BasicDialogType
}

sealed interface PurchaseDialogType : DialogType{
    data class PurchaseContact(val nickName: String) : PurchaseDialogType
    data object PurchaseNewMatch : PurchaseDialogType
    data object InsufficientPuzzle : PurchaseDialogType
}