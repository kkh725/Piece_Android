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

    val isInputFieldIncomplete: Boolean
        get() = listOf(
            descriptionInputState,
            birthdateInputState,
            locationInputState,
            heightInputState,
            weightInputState,
            jobInputState,
            imageUrlInputState,
            isSmokeInputState,
            isSnsActiveInputState,
            contactsInputState
        ).any { it == InputState.WARNING } || !nickNameGuide.isValidForSave(nickname)

    val nickNameStateInSavingProfile: NickNameGuide get() = nickNameGuide.resolveFinalState(nickname)

    enum class ScreenState {
        EDITING,
        SAVED,
        SAVE_FAILED,
    }
}
