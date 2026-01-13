package com.puzzle.data.repository

import com.puzzle.data.source.auth.FakeAuthDataSource
import com.puzzle.data.source.notification.SpyNotificationDataSource
import com.puzzle.data.source.profile.FakeLocalProfileDataSource
import com.puzzle.data.source.token.FakeLocalTokenDataSource
import com.puzzle.data.source.user.FakeLocalUserDataSource
import com.puzzle.domain.model.auth.OAuthProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AuthRepositoryImplTest {
    private lateinit var authDataSource: FakeAuthDataSource
    private lateinit var notificationDataSource: SpyNotificationDataSource
    private lateinit var localTokenDataSource: FakeLocalTokenDataSource
    private lateinit var localUserDataSource: FakeLocalUserDataSource
    private lateinit var localProfileDataSource: FakeLocalProfileDataSource

    private lateinit var authRepository: AuthRepositoryImpl

    @BeforeEach
    fun setUp() {
        authDataSource = FakeAuthDataSource()
        notificationDataSource = SpyNotificationDataSource()
        localTokenDataSource = FakeLocalTokenDataSource()
        localUserDataSource = FakeLocalUserDataSource()
        localProfileDataSource = FakeLocalProfileDataSource()
        authRepository = AuthRepositoryImpl(
            authDataSource = authDataSource,
            notificationDataSource = notificationDataSource,
            localTokenDataSource = localTokenDataSource,
            localUserDataSource = localUserDataSource,
            localProfileDataSource = localProfileDataSource
        )
    }

    @Test
    fun `유저가 회원가입에 성공했을 경우 토큰과 유저 상태를 저장한다`() = runTest {
        // when
        authRepository.loginOauth(OAuthProvider.KAKAO, "OAuthClientToken")

        // then
        assertTrue(localTokenDataSource.accessToken.first().isNotEmpty())
        assertTrue(localTokenDataSource.refreshToken.first().isNotEmpty())
        assertEquals("NONE", localUserDataSource.userRole.first())
    }

    @Test
    fun `유저가 휴대폰 인증에 성공했을 경우 토큰과 유저 상태를 저장한다`() = runTest {
        // when
        authRepository.verifyAuthCode("01012341234", "authCode")

        // then
        assertTrue(localTokenDataSource.accessToken.first().isNotEmpty())
        assertTrue(localTokenDataSource.refreshToken.first().isNotEmpty())
        assertEquals("REGISTER", localUserDataSource.userRole.first())
    }

    @Test
    fun `로그아웃을 할 경우 로컬에 저장된 유저 데이터를 모두 제거한다`() = runTest {
        // given
        authRepository.loginOauth(OAuthProvider.KAKAO, "OAuthClientToken")

        // when
        authRepository.logout()

        // then
        assertTrue(localTokenDataSource.accessToken.first().isEmpty())
        assertTrue(localTokenDataSource.refreshToken.first().isEmpty())
        assertTrue(localUserDataSource.userRole.first().isEmpty())
        assertTrue(localUserDataSource.lastMatchingPoolEmptyDialogShownDate.first().isEmpty())
        assertTrue(localProfileDataSource.myValueTalks.first().isNullOrEmpty())
    }

    @Test
    fun `회원탈퇴를 할 경우 로컬에 저장된 유저 데이터를 모두 제거한다`() = runTest {
        // given
        authRepository.loginOauth(OAuthProvider.KAKAO, "OAuthClientToken")

        // when
        authRepository.withdraw("")

        // then
        assertTrue(localTokenDataSource.accessToken.first().isEmpty())
        assertTrue(localTokenDataSource.refreshToken.first().isEmpty())
        assertTrue(localUserDataSource.userRole.first().isEmpty())
        assertTrue(localUserDataSource.lastMatchingPoolEmptyDialogShownDate.first().isEmpty())
        assertTrue(localProfileDataSource.myValueTalks.first().isNullOrEmpty())
    }
}
