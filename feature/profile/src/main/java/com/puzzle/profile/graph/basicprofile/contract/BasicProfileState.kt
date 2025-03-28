package com.puzzle.profile.graph.basicprofile.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.domain.model.profile.Contact
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuideMessage

data class BasicProfileState(
    val profileScreenState: ScreenState = ScreenState.SAVED,
    val nickname: String = "",
    val isCheckingButtonEnabled: Boolean = false,
    val nickNameGuideMessage: NickNameGuideMessage = NickNameGuideMessage.DEFAULT,
    val description: String = "",
    val descriptionInputState: InputState = InputState.DEFAULT,
    val birthdate: String = "",
    val birthdateInputState: InputState = InputState.DEFAULT,
    val imageUrl: String = "",
    val imageUrlInputState: InputState = InputState.DEFAULT,
    val location: String = "",
    val locationInputState: InputState = InputState.DEFAULT,
    val height: String = "",
    val heightInputState: InputState = InputState.DEFAULT,
    val weight: String = "",
    val weightInputState: InputState = InputState.DEFAULT,
    val job: String = "",
    val jobInputState: InputState = InputState.DEFAULT,
    val isSmoke: Boolean = false,
    val isSnsActive: Boolean = false,
    val contacts: List<Contact> = emptyList(),
) : MavericksState {
    val usingSnsPlatforms = contacts.map { it.type }.toSet()

    val isInputFieldIncomplete: Boolean = contacts.isEmpty() ||
            descriptionInputState == InputState.WARNING ||
            birthdateInputState == InputState.WARNING ||
            locationInputState == InputState.WARNING ||
            heightInputState == InputState.WARNING ||
            weightInputState == InputState.WARNING ||
            jobInputState == InputState.WARNING ||
            imageUrlInputState == InputState.WARNING ||
            (nickNameGuideMessage != NickNameGuideMessage.AVAILABLE
                    && nickNameGuideMessage != NickNameGuideMessage.DEFAULT)

    val nickNameStateInSavingProfile: NickNameGuideMessage = when {
        nickNameGuideMessage == NickNameGuideMessage.AVAILABLE -> NickNameGuideMessage.DEFAULT
        nickNameGuideMessage == NickNameGuideMessage.DEFAULT -> nickNameGuideMessage
        nickname.isBlank() -> NickNameGuideMessage.REQUIRED_FIELD
        nickNameGuideMessage == NickNameGuideMessage.LENGTH_GUIDE -> NickNameGuideMessage.DUPLICATE_CHECK_REQUIRED
        else -> nickNameGuideMessage
    }

    enum class ScreenState {
        EDITING,
        SAVED,
        SAVE_FAILED,
    }
}
