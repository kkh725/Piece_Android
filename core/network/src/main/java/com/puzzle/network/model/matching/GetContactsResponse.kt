package com.puzzle.network.model.matching

import com.puzzle.domain.model.profile.ContactInfo
import com.puzzle.network.model.UNKNOWN_STRING
import com.puzzle.network.model.profile.ContactResponse
import kotlinx.serialization.Serializable

@Serializable
data class GetContactsResponse(
    val nickname: String?,
    val contacts: List<ContactResponse> = emptyList(),
    val imageUrl: String?
) {
    fun toDomain() = ContactInfo(
        nickname = nickname ?: UNKNOWN_STRING,
        contacts = contacts.map { it.toDomain() },
        imageUrl = imageUrl ?: UNKNOWN_STRING
    )
}
