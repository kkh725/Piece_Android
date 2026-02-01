package com.puzzle.domain.repository

import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserInfo
import com.puzzle.domain.model.user.UserPuzzle
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.model.user.UserSetting
import kotlinx.coroutines.flow.Flow
import java.time.LocalDateTime

interface UserRepository {
    fun getUserRole(): Flow<UserRole>
    suspend fun getRejectReason(): RejectReason
    suspend fun getUserSettingInfo(): UserSetting
    suspend fun getBlockSyncTime(): LocalDateTime
    suspend fun getUserInfo(): UserInfo
    suspend fun getUserPuzzle(): UserPuzzle
    suspend fun updateMatchingFilterAgeRange(allowedMatchingMinAge: Int, allowedMatchingMaxAge: Int)
    suspend fun updatePushNotification(toggle: Boolean)
    suspend fun updateBlockAcquaintances(toggle: Boolean)
    fun getLastMatchingPoolEmptyDialogShownDate(): Flow<String>
    suspend fun setLastMatchingPoolEmptyDialogShownDate(dateString: String)
    suspend fun clearLastMatchingPoolEmptyDialogShownDate()
}
