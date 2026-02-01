package com.puzzle.data.source.user

import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse
import com.puzzle.network.model.user.GetUserPuzzleResponse
import com.puzzle.network.source.user.UserDataSource

class FakeUserDataSource : UserDataSource {
    private var userInfoResponse: GetUserInfoResponse = DUMMY_PENDING_USER_INFO_RESPONSE

    fun setUserInfoResponse(userInfoResponse: GetUserInfoResponse) {
        this.userInfoResponse = userInfoResponse
    }

    override suspend fun getUserInfo(): GetUserInfoResponse = userInfoResponse
    override suspend fun getUserPuzzle(): GetUserPuzzleResponse = throw NotImplementedError()
    override suspend fun updateMatchingFilterAgeRange(
        allowedMatchingMinAge: Int,
        allowedMatchingMaxAge: Int
    ) {}

    override suspend fun getBlockSyncTime(): GetBlockSyncTimeResponse = throw NotImplementedError()
    override suspend fun getSettingsInfo(): GetSettingInfoResponse = throw NotImplementedError()
    override suspend fun getRejectReason(): GetRejectReasonResponse = throw NotImplementedError()
    override suspend fun updatePushNotification(toggle: Boolean) {}
    override suspend fun updateBlockAcquaintances(toggle: Boolean) {}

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
