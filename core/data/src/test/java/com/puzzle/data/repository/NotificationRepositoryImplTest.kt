package com.puzzle.data.repository

import com.puzzle.data.source.notification.SpyNotificationDataSource
import com.puzzle.data.source.token.FakeLocalTokenDataSource
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class NotificationRepositoryImplTest {
    private lateinit var notificationDataSource: SpyNotificationDataSource
    private lateinit var localTokenDataSource: FakeLocalTokenDataSource
    private lateinit var notificationRepository: NotificationRepositoryImpl

    @BeforeEach
    fun setUp() {
        notificationDataSource = SpyNotificationDataSource()
        localTokenDataSource = FakeLocalTokenDataSource()
        notificationRepository = NotificationRepositoryImpl(
            notificationDataSource = notificationDataSource,
            localTokenDataSource = localTokenDataSource,
        )
    }

    @Test
    fun `액세스 토큰이 없을 때 디바이스 토큰을 갱신하려고 하면 Api를 호출하지 않는다`() = runTest {
        // given
        localTokenDataSource.clearToken()

        // when
        notificationRepository.updateDeviceToken("deviceToken")

        // then
        val actual = notificationDataSource.updateDeviceTokenCallCount
        val expected = 0
        assertEquals(expected, actual)
    }
}
