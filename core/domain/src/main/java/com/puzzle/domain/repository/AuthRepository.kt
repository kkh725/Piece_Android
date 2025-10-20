package com.puzzle.domain.repository

import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.domain.model.user.UserRole

interface AuthRepository {
    suspend fun requestAuthCode(phoneNumber: String)
    suspend fun verifyAuthCode(
        phoneNumber: String,
        code: String
    ): OAuthProvider?

    suspend fun loginOauth(
        oAuthProvider: OAuthProvider,
        oauthCredential: String
    ): UserRole

    suspend fun logout()
    suspend fun withdraw(reason: String)

    suspend fun checkTokenHealth()

    suspend fun saveUserInfoForTest(
        accessToken: String,
        refreshToken: String,
        userRole: String,
    )
}
