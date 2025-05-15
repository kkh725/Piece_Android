package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserInfo
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.model.user.UserSetting
import com.puzzle.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDateTime

class FakeUserRepository : UserRepository {
    private var userRole: UserRole = UserRole.PENDING
    private var userInfo: UserInfo? = null
    private var rejectReason: RejectReason? = null
    private var userSetting: UserSetting? = null
    private var blockSyncTime: LocalDateTime = LocalDateTime.now()

    fun setUserRole(role: UserRole) {
        this.userRole = role
    }

    fun setUserInfo(info: UserInfo) {
        this.userInfo = info
    }

    fun setRejectReason(reason: RejectReason) {
        this.rejectReason = reason
    }

    fun setUserSetting(setting: UserSetting) {
        this.userSetting = setting
    }

    fun setBlockSyncTime(time: LocalDateTime) {
        this.blockSyncTime = time
    }

    override fun getUserRole(): Flow<UserRole> = flowOf(userRole)

    override suspend fun getUserInfo(): Result<UserInfo> {
        return userInfo?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("UserInfo not set"))
    }

    override suspend fun getRejectReason(): Result<RejectReason> {
        return rejectReason?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("RejectReason not set"))
    }

    override suspend fun getUserSettingInfo(): Result<UserSetting> {
        return userSetting?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("UserSetting not set"))
    }

    override suspend fun getBlockSyncTime(): Result<LocalDateTime> {
        return Result.success(blockSyncTime)
    }

    override suspend fun updatePushNotification(toggle: Boolean): Result<Unit> =
        Result.success(Unit)

    override suspend fun updateMatchNotification(toggle: Boolean): Result<Unit> =
        Result.success(Unit)

    override suspend fun updateBlockAcquaintances(toggle: Boolean): Result<Unit> =
        Result.success(Unit)
}
