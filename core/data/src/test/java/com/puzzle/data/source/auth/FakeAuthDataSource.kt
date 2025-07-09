package com.puzzle.data.source.auth

import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.network.model.auth.LoginOauthResponse
import com.puzzle.network.model.auth.VerifyAuthCodeResponse
import com.puzzle.network.source.auth.AuthDataSource

class FakeAuthDataSource : AuthDataSource {
    private var loginResponse = LoginOauthResponse(
        role = "NONE",
        accessToken = "accessToken",
        refreshToken = "refreshToken",
    )

    private var verifyResponse = VerifyAuthCodeResponse(
        role = "REGISTER",
        accessToken = "accessToken",
        refreshToken = "refreshToken",
        isPhoneNumberDuplicated = false,
        oauthProvider = null
    )

    override suspend fun loginOauth(
        provider: OAuthProvider,
        oauthCredential: String
    ): LoginOauthResponse = loginResponse

    override suspend fun requestAuthCode(phoneNumber: String) {}

    override suspend fun verifyAuthCode(
        phoneNumber: String,
        code: String
    ): VerifyAuthCodeResponse = verifyResponse

    override suspend fun checkTokenHealth(token: String) {}
    override suspend fun withdraw(reason: String) {}
}
