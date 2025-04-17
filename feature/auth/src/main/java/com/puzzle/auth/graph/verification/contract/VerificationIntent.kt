package com.puzzle.auth.graph.verification.contract

import com.puzzle.common.base.UiIntent

sealed class VerificationIntent : UiIntent {
    data class OnRequestAuthCodeClick(val phoneNumber: String) : VerificationIntent()
    data class OnVerifyClick(val phoneNumber: String, val code: String) : VerificationIntent()
    data object OnBackClick : VerificationIntent()
    data object OnNextClick : VerificationIntent()
    data object OnAlreadyRegisteredConfirmClick : VerificationIntent()
}
