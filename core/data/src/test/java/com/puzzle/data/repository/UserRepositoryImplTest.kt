package com.puzzle.data.repository

import com.puzzle.data.source.token.FakeLocalTokenDataSource
import com.puzzle.data.source.user.FakeLocalUserDataSource
import com.puzzle.data.source.user.FakeUserDataSource
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.repository.UserRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class UserRepositoryImplTest {
    private lateinit var localUserDataSource: FakeLocalUserDataSource
    private lateinit var localTokenDataSource: FakeLocalTokenDataSource
    private lateinit var userDataSource: FakeUserDataSource
    private lateinit var userRepository: UserRepository

    @BeforeEach
    fun setUp() {
        localUserDataSource = FakeLocalUserDataSource()
        localTokenDataSource = FakeLocalTokenDataSource()
        userDataSource = FakeUserDataSource()
        userRepository = UserRepositoryImpl(
            localUserDataSource = localUserDataSource,
            localTokenDataSource = localTokenDataSource,
            userDataSource = userDataSource,
        )
    }

    @Test
    fun `유저 정보를 조회했을 때 역할이 바뀌었으면 토큰과 역할을 갱신한다`() = runTest {
        // given
        userDataSource.setUserInfoResponse(FakeUserDataSource.DUMMY_ROLE_CHANGED_USER_INFO_RESPONSE)

        // when
        userRepository.getUserInfo()

        // then
        assertEquals("accessToken", localTokenDataSource.accessToken.first())
        assertEquals("refreshToken", localTokenDataSource.refreshToken.first())
        assertEquals(UserRole.USER.toString(), localUserDataSource.userRole.first())
    }

    @Test
    fun `유저 정보를 조회했을 때 역할이 바뀌지 않았다면 토큰과 역할을 갱신하지 않는다`() = runTest {
        // given
        userDataSource.setUserInfoResponse(FakeUserDataSource.DUMMY_PENDING_USER_INFO_RESPONSE)

        // when
        userRepository.getUserInfo()

        // then
        assertEquals("", localTokenDataSource.accessToken.first())
        assertEquals("", localTokenDataSource.refreshToken.first())
        assertEquals(UserRole.PENDING.toString(), localUserDataSource.userRole.first())
    }
}
