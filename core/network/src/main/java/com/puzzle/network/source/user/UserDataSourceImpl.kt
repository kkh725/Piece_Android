package com.puzzle.network.source.user

import com.puzzle.network.api.PieceApi
import com.puzzle.network.model.unwrapData
import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse
import com.puzzle.network.model.user.UpdateSettingRequest
import javax.inject.Inject

class UserDataSourceImpl @Inject constructor(
    private val pieceApi: PieceApi,
) : UserDataSource {
    override suspend fun getSettingsInfo(): Result<GetSettingInfoResponse> =
        pieceApi.getSettingInfos().unwrapData()

    override suspend fun getRejectReason(): Result<GetRejectReasonResponse> =
        pieceApi.getRejectReason().unwrapData()

    override suspend fun getUserInfo(): Result<GetUserInfoResponse> =
        pieceApi.getUserInfo().unwrapData()

    override suspend fun updatePushNotification(toggle: Boolean): Result<Unit> =
        pieceApi.updatePushNotification(UpdateSettingRequest(toggle)).unwrapData()

    override suspend fun updateMatchNotification(toggle: Boolean): Result<Unit> =
        pieceApi.updateMatchNotification(UpdateSettingRequest(toggle)).unwrapData()

    override suspend fun updateBlockAcquaintances(toggle: Boolean): Result<Unit> =
        pieceApi.updateBlockAcquaintances(UpdateSettingRequest(toggle)).unwrapData()

    override suspend fun getBlockSyncTime(): Result<GetBlockSyncTimeResponse> =
        pieceApi.getBlockSyncTime().unwrapData()
}
