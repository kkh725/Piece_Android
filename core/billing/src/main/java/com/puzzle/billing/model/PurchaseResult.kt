package com.puzzle.billing.model

sealed class PurchaseResult {
    data class Success(val rewardPuzzle: Int) : PurchaseResult()
    data class Failure(val throwable: Throwable) : PurchaseResult()
    data object Pending : PurchaseResult()
    data object Cancelled : PurchaseResult()
}