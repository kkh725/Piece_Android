package com.puzzle.profile.graph.basicprofile.contract

import com.puzzle.common.base.UiState
import com.puzzle.domain.model.profile.Contact
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuide

data class BasicProfileState(
    val profileScreenState: ScreenState = ScreenState.SAVED,
    val nickname: String = "",
    val isCheckingButtonEnabled: Boolean = false,
    val nickNameGuide: NickNameGuide = NickNameGuide.DEFAULT,
    val description: String = "",
    val descriptionInputState: InputState = InputState.DEFAULT,
    val birthdate: String = "",
    val birthdateInputState: InputState = InputState.DEFAULT,
    val imageUrl: String = "",
    val imageUrlInputState: InputState = InputState.DEFAULT,
    val pendingImageUrl: String? = null,
    val location: String = "",
    val locationInputState: InputState = InputState.DEFAULT,
    val height: String = "",
    val heightInputState: InputState = InputState.DEFAULT,
    val weight: String = "",
    val weightInputState: InputState = InputState.DEFAULT,
    val job: String = "",
    val jobInputState: InputState = InputState.DEFAULT,
    val isSmoke: Boolean? = null,
    val isSmokeInputState: InputState = InputState.DEFAULT,
    val isSnsActive: Boolean? = null,
    val isSnsActiveInputState: InputState = InputState.DEFAULT,
    val contacts: List<Contact> = emptyList(),
    val contactsInputState: InputState = InputState.DEFAULT,
) : UiState {
    val usingSnsPlatforms = contacts.map { it.type }.toSet()

    val isInputFieldIncomplete: Boolean = contactsInputState == InputState.WARNING ||
            isSmokeInputState == InputState.WARNING ||
            isSnsActiveInputState == InputState.WARNING ||
            descriptionInputState == InputState.WARNING ||
            birthdateInputState == InputState.WARNING ||
            locationInputState == InputState.WARNING ||
            heightInputState == InputState.WARNING ||
            weightInputState == InputState.WARNING ||
            jobInputState == InputState.WARNING ||
            imageUrlInputState == InputState.WARNING ||
            (nickNameGuide != NickNameGuide.AVAILABLE
                    && nickNameGuide != NickNameGuide.DEFAULT)

    val nickNameStateInSavingProfile: NickNameGuide = when {
        nickNameGuide == NickNameGuide.AVAILABLE -> NickNameGuide.DEFAULT
        nickNameGuide == NickNameGuide.DEFAULT -> nickNameGuide
        nickname.isBlank() -> NickNameGuide.REQUIRED_FIELD
        nickNameGuide == NickNameGuide.LENGTH_GUIDE -> NickNameGuide.DUPLICATE_CHECK_REQUIRED
        else -> nickNameGuide
    }

    enum class ScreenState {
        EDITING,
        SAVED,
        SAVE_FAILED,
    }
}
