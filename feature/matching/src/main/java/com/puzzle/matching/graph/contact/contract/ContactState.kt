package com.puzzle.matching.graph.contact.contract

import androidx.compose.runtime.Immutable
import com.puzzle.common.base.UiState
import com.puzzle.designsystem.R
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class ContactState(
    val isFirstMatching: Boolean = true,
    val nickName: String = "",
    val imageUrl: String = "",
    val contacts: ImmutableList<Contact> = persistentListOf(),
    val selectedContact: Contact? = null,
) : UiState

internal fun ContactType.getContactIconId(): Int? = when (this) {
    ContactType.KAKAO_TALK_ID -> R.drawable.ic_sns_kakao
    ContactType.OPEN_CHAT_URL -> R.drawable.ic_sns_openchatting
    ContactType.INSTAGRAM_ID -> R.drawable.ic_sns_instagram
    ContactType.PHONE_NUMBER -> R.drawable.ic_sns_call
    ContactType.UNKNOWN -> null
}

internal fun ContactType.getContactNameId(): Int? = when (this) {
    ContactType.KAKAO_TALK_ID -> R.string.matching_contact_kakao_id
    ContactType.OPEN_CHAT_URL -> R.string.matching_contact_open_chat_id
    ContactType.INSTAGRAM_ID -> R.string.matching_contact_insta_id
    ContactType.PHONE_NUMBER -> R.string.matching_contact_phone_number
    ContactType.UNKNOWN -> null
}

internal fun ContactType.getSelectedContactIconId(): Int? = when (this) {
    ContactType.KAKAO_TALK_ID -> R.drawable.ic_kakao_on
    ContactType.OPEN_CHAT_URL -> R.drawable.ic_open_chat_on
    ContactType.INSTAGRAM_ID -> R.drawable.ic_insta_on
    ContactType.PHONE_NUMBER -> R.drawable.ic_phone_on
    ContactType.UNKNOWN -> null
}

internal fun ContactType.getUnSelectedContactIconId(): Int? = when (this) {
    ContactType.KAKAO_TALK_ID -> R.drawable.ic_kakao_off
    ContactType.OPEN_CHAT_URL -> R.drawable.ic_open_chat_off
    ContactType.INSTAGRAM_ID -> R.drawable.ic_insta_off
    ContactType.PHONE_NUMBER -> R.drawable.ic_phone_off
    ContactType.UNKNOWN -> null
}
