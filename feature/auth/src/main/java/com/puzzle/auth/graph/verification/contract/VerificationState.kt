package com.puzzle.auth.graph.verification.contract

import com.puzzle.common.base.UiState
import com.puzzle.common.formatTimeToMinuteSecond
import com.puzzle.designsystem.R
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.auth.OAuthProvider

data class VerificationState(
    val isValidPhoneNumber: Boolean = true,
    val isAuthCodeRequested: Boolean = false,
    val authCodeStatus: AuthCodeStatus = AuthCodeStatus.INIT,
    val remainingTimeInSec: Long = Timer.DEFAULT_DURATION_IN_SEC,
    val duplicateOAuthProvider: OAuthProvider? = null,
    val authCodeTrigger: Long? = null
) : UiState {
    val formattedRemainingTimeInSec: String = formatTimeToMinuteSecond(remainingTimeInSec)

    enum class AuthCodeStatus(val displayResId: Int) {
        INIT(displayResId = R.string.verification_do_not_share),
        VERIFIED(displayResId = R.string.verification_verified),
        INVALID(displayResId = R.string.verification_invalid_code),
        DUPLICATED(R.string.empty),
        TIME_EXPIRED(displayResId = R.string.verification_time_expired),
    }
}
