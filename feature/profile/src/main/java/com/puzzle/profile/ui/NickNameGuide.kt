package com.puzzle.profile.ui

import androidx.annotation.StringRes
import com.puzzle.designsystem.R

enum class NickNameGuide(
    val inputState: InputState,
    @StringRes val guideMessageId: Int
) {
    DEFAULT(
        inputState = InputState.DEFAULT,
        guideMessageId = R.string.empty,
    ),
    LENGTH_GUIDE(
        inputState = InputState.DEFAULT,
        guideMessageId = R.string.basic_profile_nickname_length_guide
    ),
    REQUIRED_FIELD(
        inputState = InputState.WARNING,
        guideMessageId = R.string.basic_profile_required_field
    ),
    LENGTH_EXCEEDED_ERROR(
        inputState = InputState.WARNING,
        guideMessageId = R.string.basic_profile_nickname_length_exceed_error
    ),
    ALREADY_IN_USE(
        inputState = InputState.WARNING,
        guideMessageId = R.string.basic_profile_nickname_already_in_use
    ),
    AVAILABLE(
        inputState = InputState.DEFAULT,
        guideMessageId = R.string.basic_profile_nickname_available
    ),
    DUPLICATE_CHECK_REQUIRED(
        inputState = InputState.WARNING,
        guideMessageId = R.string.basic_profile_nickname_duplicate_check_required
    );

    fun isValidForSave(nickname: String): Boolean {
        return this == NickNameGuide.AVAILABLE || this == NickNameGuide.DEFAULT
    }

    fun resolveFinalState(nickname: String): NickNameGuide {
        return when {
            this == NickNameGuide.AVAILABLE -> NickNameGuide.DEFAULT
            this == NickNameGuide.DEFAULT -> this
            nickname.isBlank() -> NickNameGuide.REQUIRED_FIELD
            this == NickNameGuide.LENGTH_GUIDE -> NickNameGuide.DUPLICATE_CHECK_REQUIRED
            else -> this
        }
    }

    companion object {
        private const val MIN_NICK_NAME_INPUT_LENGTH: Int = 1
        private const val MAX_NICK_NAME_INPUT_LENGTH: Int = 6

        fun fromLengthCheck(nickName: String): NickNameGuide =
            if (nickName.length > MAX_NICK_NAME_INPUT_LENGTH) LENGTH_EXCEEDED_ERROR
            else LENGTH_GUIDE

        fun isSavable(nickName: String): Boolean =
            nickName.length in MIN_NICK_NAME_INPUT_LENGTH..MAX_NICK_NAME_INPUT_LENGTH
    }
}
