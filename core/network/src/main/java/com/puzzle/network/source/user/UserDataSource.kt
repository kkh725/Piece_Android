package com.puzzle.network.source.user

import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse

interface UserDataSource {
    suspend fun getSettingsInfo(): Result<GetSettingInfoResponse>
    suspend fun getRejectReason(): Result<GetRejectReasonResponse>
    suspend fun getUserInfo(): Result<GetUserInfoResponse>
    suspend fun updatePushNotification(toggle: Boolean): Result<Unit>
    suspend fun updateMatchNotification(toggle: Boolean): Result<Unit>
    suspend fun updateBlockAcquaintances(toggle: Boolean): Result<Unit>
    suspend fun getBlockSyncTime(): Result<GetBlockSyncTimeResponse>
}
