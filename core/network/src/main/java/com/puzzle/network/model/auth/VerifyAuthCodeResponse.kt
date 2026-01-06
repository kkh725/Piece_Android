package com.puzzle.network.model.auth

import com.puzzle.domain.model.auth.OAuthProvider
import kotlinx.serialization.Serializable

@Serializable
data class VerifyAuthCodeResponse(
    val role: String?,
    val accessToken: String?,
    val refreshToken: String?,
    val isPhoneNumberDuplicated: Boolean?,
    val oauthProvider: String?,
) {
    fun toDomain(): OAuthProvider? = OAuthProvider.create(oauthProvider)
}
