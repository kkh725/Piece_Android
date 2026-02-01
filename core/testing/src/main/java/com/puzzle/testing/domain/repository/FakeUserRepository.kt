package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserInfo
import com.puzzle.domain.model.user.UserPuzzle
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.model.user.UserSetting
import com.puzzle.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDateTime

class FakeUserRepository : UserRepository {
    private var userRole: UserRole = UserRole.PENDING
    private var lastMatchingPoolEmptyDialogShownDate: String = ""
    private var userInfo: UserInfo? = null

    private var userPuzzle: UserPuzzle? = null
    private var rejectReason: RejectReason? = null
    private var userSetting: UserSetting? = null
    private var blockSyncTime: LocalDateTime = LocalDateTime.now()

    fun setUserRole(role: UserRole) {
        this.userRole = role
    }

    fun setUserInfo(info: UserInfo) {
        this.userInfo = info
    }

    fun setUserPuzzle(puzzle: UserPuzzle){
        this.userPuzzle = puzzle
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

    override suspend fun getUserInfo(): UserInfo {
        return userInfo ?: throw IllegalStateException("UserInfo not set")
    }

    override suspend fun getUserPuzzle(): UserPuzzle {
        return userPuzzle ?: throw IllegalStateException("UserPuzzle not set")
    }

    override suspend fun updateMatchingFilterAgeRange(
        allowedMatchingMinAge: Int,
        allowedMatchingMaxAge: Int
    ) {}

    override suspend fun getRejectReason(): RejectReason {
        return rejectReason ?: throw IllegalStateException("RejectReason not set")
    }

    override suspend fun getUserSettingInfo(): UserSetting {
        return userSetting ?: throw IllegalStateException("UserSetting not set")
    }

    override suspend fun getBlockSyncTime(): LocalDateTime {
        return blockSyncTime
    }

    override suspend fun updatePushNotification(toggle: Boolean) {}
    override suspend fun updateBlockAcquaintances(toggle: Boolean) {}
    override fun getLastMatchingPoolEmptyDialogShownDate(): Flow<String> = flowOf(lastMatchingPoolEmptyDialogShownDate)

    override suspend fun setLastMatchingPoolEmptyDialogShownDate(dateString: String) {
        this.lastMatchingPoolEmptyDialogShownDate = dateString
    }

    override suspend fun clearLastMatchingPoolEmptyDialogShownDate() {
        this.lastMatchingPoolEmptyDialogShownDate = ""
    }
}
