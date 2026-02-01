package com.puzzle.network.source.user

import com.puzzle.network.api.PieceApi
import com.puzzle.network.model.unwrapData
import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse
import com.puzzle.network.model.user.GetUserPuzzleResponse
import com.puzzle.network.model.user.UpdateAgeRangeRequest
import com.puzzle.network.model.user.UpdateSettingRequest
import javax.inject.Inject

class UserDataSourceImpl @Inject constructor(
    private val pieceApi: PieceApi,
) : UserDataSource {
    override suspend fun getSettingsInfo(): GetSettingInfoResponse =
        pieceApi.getSettingInfos().unwrapData()

    override suspend fun getRejectReason(): GetRejectReasonResponse =
        pieceApi.getRejectReason().unwrapData()

    override suspend fun getUserInfo(): GetUserInfoResponse = pieceApi.getUserInfo().unwrapData()

    override suspend fun getUserPuzzle(): GetUserPuzzleResponse =
        pieceApi.getUserPuzzle().unwrapData()

    override suspend fun updateMatchingFilterAgeRange(allowedMatchingMinAge: Int, allowedMatchingMaxAge: Int) =
        pieceApi.patchMatchingFilterAgeRange(
            UpdateAgeRangeRequest(
                allowedMinAge = allowedMatchingMinAge,
                allowedMaxAge = allowedMatchingMaxAge,
            )
        ).unwrapData()

    override suspend fun updatePushNotification(toggle: Boolean) =
        pieceApi.updatePushNotification(UpdateSettingRequest(toggle)).unwrapData()

    override suspend fun updateBlockAcquaintances(toggle: Boolean) =
        pieceApi.updateBlockAcquaintances(UpdateSettingRequest(toggle)).unwrapData()

    override suspend fun getBlockSyncTime(): GetBlockSyncTimeResponse =
        pieceApi.getBlockSyncTime().unwrapData()
}
