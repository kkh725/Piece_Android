package com.puzzle.data.source.user

import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse
import com.puzzle.network.source.user.UserDataSource

class FakeUserDataSource : UserDataSource {
    private var userInfoResponse: GetUserInfoResponse = DUMMY_PENDING_USER_INFO_RESPONSE

    fun setUserInfoResponse(userInfoResponse: GetUserInfoResponse) {
        this.userInfoResponse = userInfoResponse
    }

    override suspend fun getUserInfo(): Result<GetUserInfoResponse> {
        return Result.success(userInfoResponse)
    }

    override suspend fun getSettingsInfo(): Result<GetSettingInfoResponse> {
        TODO("Not yet implemented")
    }

    override suspend fun getRejectReason(): Result<GetRejectReasonResponse> {
        TODO("Not yet implemented")
    }

    override suspend fun updatePushNotification(toggle: Boolean): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMatchNotification(toggle: Boolean): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun updateBlockAcquaintances(toggle: Boolean): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getBlockSyncTime(): Result<GetBlockSyncTimeResponse> {
        TODO("Not yet implemented")
    }

    companion object {
        val DUMMY_ROLE_CHANGED_USER_INFO_RESPONSE = GetUserInfoResponse(
            userId = 1,
            profileStatus = "APPROVED",
            role = "USER",
            hasRoleChanged = true,
            accessToken = "accessToken",
            refreshToken = "refreshToken",
        )

        val DUMMY_PENDING_USER_INFO_RESPONSE = GetUserInfoResponse(
            userId = 2,
            profileStatus = "APPROVED",
            role = "PENDING",
            hasRoleChanged = false,
            accessToken = null,
            refreshToken = null,
        )
    }
}
