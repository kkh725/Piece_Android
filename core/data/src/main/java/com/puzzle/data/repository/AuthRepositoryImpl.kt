package com.puzzle.data.repository

import com.puzzle.datastore.datasource.token.LocalTokenDataSource
import com.puzzle.datastore.datasource.user.LocalUserDataSource
import com.puzzle.domain.model.auth.OAuthProvider
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.network.source.auth.AuthDataSource
import com.puzzle.network.source.notification.NotificationDataSource
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authDataSource: AuthDataSource,
    private val notificationDataSource: NotificationDataSource,
    private val localTokenDataSource: LocalTokenDataSource,
    private val localUserDataSource: LocalUserDataSource,
) : AuthRepository {
    override suspend fun loginOauth(
        oAuthProvider: OAuthProvider,
        oauthCredential: String
    ): UserRole {
        val response = authDataSource.loginOauth(oAuthProvider, oauthCredential)

        coroutineScope {
            val accessTokenJob = launch {
                response.accessToken?.let { localTokenDataSource.setAccessToken(it) }
            }
            val refreshTokenJob = launch {
                response.refreshToken?.let { localTokenDataSource.setRefreshToken(it) }
            }
            val userRoleJob = launch {
                response.role?.let { localUserDataSource.setUserRole(it) }
            }

            accessTokenJob.join()
            refreshTokenJob.join()
            userRoleJob.join()
        }

        notificationDataSource.postDeviceToken()
        return UserRole.create(response.role)
    }

    override suspend fun logout() {
        coroutineScope {
            val clearUserRoleJob = launch { localUserDataSource.clearUserRole() }
            val clearLastMatchingPoolEmptyDialogShownDateJob = launch { localUserDataSource.clearLastMatchingPoolEmptyDialogShownDate() }
            val clearTokenJob = launch { localTokenDataSource.clearToken() }

            clearTokenJob.join()
            clearLastMatchingPoolEmptyDialogShownDateJob.join()
            clearUserRoleJob.join()
        }
    }

    override suspend fun withdraw(reason: String) {
        authDataSource.withdraw(reason)

        coroutineScope {
            val clearUserRoleJob = launch { localUserDataSource.clearUserRole() }
            val clearLastMatchingPoolEmptyDialogShownDateJob = launch { localUserDataSource.clearLastMatchingPoolEmptyDialogShownDate() }
            val clearTokenJob = launch { localTokenDataSource.clearToken() }

            clearTokenJob.join()
            clearLastMatchingPoolEmptyDialogShownDateJob.join()
            clearUserRoleJob.join()
        }
    }

    override suspend fun checkTokenHealth() {
        val accessToken = localTokenDataSource.accessToken.first()

        if (accessToken.isBlank()) {
            throw IllegalArgumentException("저장되어있는 토큰이 없습니다.")
        }

        authDataSource.checkTokenHealth(accessToken)
    }

    override suspend fun saveUserInfoForTest(
        accessToken: String,
        refreshToken: String,
        userRole: String
    ) {
        coroutineScope {
            val accessTokenJob = launch { localTokenDataSource.setAccessToken(accessToken) }
            val refreshTokenJob = launch { localTokenDataSource.setRefreshToken(refreshToken) }
            val userRoleJob = launch { localUserDataSource.setUserRole(userRole) }

            accessTokenJob.join()
            refreshTokenJob.join()
            userRoleJob.join()
        }

        notificationDataSource.postDeviceToken()
    }

    override suspend fun requestAuthCode(phoneNumber: String) =
        authDataSource.requestAuthCode(phoneNumber)

    override suspend fun verifyAuthCode(phoneNumber: String, code: String): OAuthProvider? {
        val response = authDataSource.verifyAuthCode(
            phoneNumber = phoneNumber,
            code = code,
        )

        coroutineScope {
            val accessTokenJob = launch {
                response.accessToken?.let { localTokenDataSource.setAccessToken(it) }
            }
            val refreshTokenJob = launch {
                response.refreshToken?.let { localTokenDataSource.setRefreshToken(it) }
            }
            val userRoleJob = launch {
                response.role?.let { localUserDataSource.setUserRole(it) }
            }

            accessTokenJob.join()
            refreshTokenJob.join()
            userRoleJob.join()
        }

        return response.toDomain()
    }
}
