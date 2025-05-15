package com.puzzle.profile.ui;

import com.puzzle.common.isValidBirthDateFormat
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
