package com.puzzle.profile.ui;

import com.puzzle.common.isValidBirthDateFormat
import com.puzzle.designsystem.R
import com.puzzle.domain.model.profile.Contact

enum class InputState {
    DEFAULT,
    WARNING,
    ;

    companion object {
        private const val MAX_WEIGHT_INPUT_LENGTH: Int = 3
        private const val MAX_HEIGHT_INPUT_LENGTH: Int = 3

        fun getStringInputState(fieldValue: String?): InputState =
            if (fieldValue.isNullOrBlank()) WARNING else DEFAULT

        fun getBooleanState(fieldValue: Boolean?): InputState =
            if (fieldValue == null) WARNING else DEFAULT

        fun getContactsInputState(fieldValue: List<Contact>): InputState =
            if (fieldValue.isEmpty() || fieldValue.find { it.content.isBlank() } != null) WARNING
            else DEFAULT

        fun getBirthDateInputState(fieldValue: String?): InputState = when {
            fieldValue.isNullOrBlank() -> WARNING
            !fieldValue.isValidBirthDateFormat() -> WARNING
            else -> DEFAULT
        }

        fun getHeightInputState(fieldValue: String?, isInSave: Boolean): InputState = when {
            fieldValue.isNullOrBlank() -> if (isInSave) WARNING else DEFAULT
            fieldValue.length > MAX_HEIGHT_INPUT_LENGTH -> WARNING
            else -> DEFAULT
        }

        fun getWeightInputState(fieldValue: String?, isInSave: Boolean): InputState = when {
            fieldValue.isNullOrBlank() -> if (isInSave) WARNING else DEFAULT
            fieldValue.length > MAX_WEIGHT_INPUT_LENGTH -> WARNING
            else -> DEFAULT
        }
    }
}

enum class NickNameGuideMessage(
    val inputState: InputState,
    val guideMessageId: Int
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

    companion object {
        private const val MAX_NICK_NAME_INPUT_LENGTH: Int = 3

    }
}
