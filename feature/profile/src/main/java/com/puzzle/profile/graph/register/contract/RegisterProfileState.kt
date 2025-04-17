package com.puzzle.profile.graph.register.contract

import com.puzzle.common.base.UiState
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactType
import com.puzzle.domain.model.user.UserRole
import com.puzzle.profile.graph.register.model.ValuePickRegisterRO
import com.puzzle.profile.graph.register.model.ValueTalkRegisterRO
import com.puzzle.profile.ui.InputState
import com.puzzle.profile.ui.NickNameGuideMessage

data class RegisterProfileState(
    val userRole: UserRole = UserRole.REGISTER,
    val currentPage: Page = Page.BASIC_PROFILE,
    val imageUrl: String? = null,
    val imageUrlInputState: InputState = InputState.DEFAULT,
    val nickname: String = "",
    val isCheckingButtonEnabled: Boolean = false,
    val nickNameGuideMessage: NickNameGuideMessage = NickNameGuideMessage.LENGTH_GUIDE,
    val description: String = "",
    val descriptionInputState: InputState = InputState.DEFAULT,
    val birthdate: String = "",
    val birthdateInputState: InputState = InputState.DEFAULT,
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
    val contacts: List<Contact> = listOf(
        Contact(
            type = ContactType.KAKAO_TALK_ID,
            content = "",
        )
    ),
    val contactsInputState: InputState = InputState.DEFAULT,
    val valuePicks: List<ValuePickRegisterRO> = emptyList(),
    val valueTalks: List<ValueTalkRegisterRO> = emptyList(),
) : UiState {
    val isValuePickComplete: Boolean get() = valuePicks.find { it.selectedAnswer == null } == null
    val isValueTalkComplete: Boolean get() = valueTalks.find { it.answer.length < 30 } == null
    val invalidValueTalkIndexes: Set<Int>
        get() = valueTalks.mapIndexedNotNull { index, talk ->
            if (talk.answer.length < 30) index else null
        }.toSet()
    val usingSnsPlatforms = contacts.map { it.type }.toSet()

    val isInputFieldIncomplete: Boolean = contacts.isEmpty() ||
            descriptionInputState == InputState.WARNING ||
            birthdateInputState == InputState.WARNING ||
            locationInputState == InputState.WARNING ||
            heightInputState == InputState.WARNING ||
            weightInputState == InputState.WARNING ||
            jobInputState == InputState.WARNING ||
            imageUrlInputState == InputState.WARNING ||
            contactsInputState == InputState.WARNING ||
            isSnsActiveInputState == InputState.WARNING ||
            isSmokeInputState == InputState.WARNING ||
            (nickNameGuideMessage != NickNameGuideMessage.AVAILABLE
                    && nickNameGuideMessage != NickNameGuideMessage.DEFAULT)

    val nickNameStateInSavingProfile: NickNameGuideMessage =
        when {
            nickNameGuideMessage == NickNameGuideMessage.AVAILABLE -> nickNameGuideMessage
            nickNameGuideMessage == NickNameGuideMessage.DEFAULT -> nickNameGuideMessage
            nickname.isBlank() -> NickNameGuideMessage.REQUIRED_FIELD
            nickNameGuideMessage == NickNameGuideMessage.LENGTH_GUIDE -> NickNameGuideMessage.DUPLICATE_CHECK_REQUIRED
            else -> nickNameGuideMessage
        }

    enum class Page(val title: String) {
        BASIC_PROFILE(title = ""),
        VALUE_PICK(title = "가치관 Pick"),
        VALUE_TALK(title = "가치관 Talk"),
        AI_LOADING(title = ""),
        COMPLETE(title = "")
        ;

        fun getNextPage(): Page? =
            when (this) {
                BASIC_PROFILE -> VALUE_PICK
                VALUE_PICK -> VALUE_TALK
                VALUE_TALK -> AI_LOADING
                AI_LOADING -> COMPLETE
                else -> null
            }

        fun getPreviousPage(): Page? =
            when (this) {
                COMPLETE -> AI_LOADING
                AI_LOADING -> VALUE_TALK
                VALUE_TALK -> VALUE_PICK
                VALUE_PICK -> BASIC_PROFILE
                else -> null
            }
    }
}
