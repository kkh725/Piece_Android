package com.puzzle.data.repository

import com.puzzle.datastore.datasource.token.LocalTokenDataSource
import com.puzzle.datastore.datasource.user.LocalUserDataSource
import com.puzzle.domain.model.user.RejectReason
import com.puzzle.domain.model.user.UserInfo
import com.puzzle.domain.model.user.UserPuzzle
import com.puzzle.domain.model.user.UserRole
import com.puzzle.domain.model.user.UserSetting
import com.puzzle.domain.repository.UserRepository
import com.puzzle.network.source.user.UserDataSource
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val localUserDataSource: LocalUserDataSource,
    private val localTokenDataSource: LocalTokenDataSource,
    private val userDataSource: UserDataSource,
) : UserRepository {
    override fun getUserRole(): Flow<UserRole> = localUserDataSource
        .userRole
        .map(UserRole::create)

    override suspend fun getRejectReason(): RejectReason =
        userDataSource.getRejectReason().toDomain()

    override suspend fun getUserSettingInfo(): UserSetting =
        userDataSource.getSettingsInfo().toDomain()

    override fun getLastMatchingPoolEmptyDialogShownDate(): Flow<String> =
        localUserDataSource.lastMatchingPoolEmptyDialogShownDate

    override suspend fun setLastMatchingPoolEmptyDialogShownDate(dateString: String) =
        localUserDataSource.setLastMatchingPoolEmptyDialogShownDate(dateString)

    override suspend fun clearLastMatchingPoolEmptyDialogShownDate() =
        localUserDataSource.clearLastMatchingPoolEmptyDialogShownDate()

    override suspend fun getBlockSyncTime(): LocalDateTime =
        userDataSource.getBlockSyncTime().toDomain()

    override suspend fun getUserInfo(): UserInfo {
        val response = userDataSource.getUserInfo()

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

    override suspend fun getUserPuzzle(): UserPuzzle =
        userDataSource.getUserPuzzle().toDomain()

    override suspend fun updateMatchingFilterAgeRange(
        allowedMatchingMinAge: Int,
        allowedMatchingMaxAge: Int
    ) = userDataSource.updateMatchingFilterAgeRange(
        allowedMatchingMinAge = allowedMatchingMinAge,
        allowedMatchingMaxAge = allowedMatchingMaxAge
    )

    override suspend fun updatePushNotification(toggle: Boolean) =
        userDataSource.updatePushNotification(toggle)

    override suspend fun updateBlockAcquaintances(toggle: Boolean) =
        userDataSource.updateBlockAcquaintances(toggle)
}
