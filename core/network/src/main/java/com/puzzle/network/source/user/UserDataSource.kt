package com.puzzle.network.source.user

import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse
import com.puzzle.network.model.user.GetUserPuzzleResponse

interface UserDataSource {
    suspend fun getSettingsInfo(): GetSettingInfoResponse
    suspend fun getRejectReason(): GetRejectReasonResponse
    suspend fun getUserInfo(): GetUserInfoResponse
    suspend fun getUserPuzzle(): GetUserPuzzleResponse

    suspend fun updateMatchingFilterAgeRange(allowedMatchingMinAge: Int, allowedMatchingMaxAge: Int)
    suspend fun updatePushNotification(toggle: Boolean)
    suspend fun updateBlockAcquaintances(toggle: Boolean)
    suspend fun getBlockSyncTime(): GetBlockSyncTimeResponse
}
