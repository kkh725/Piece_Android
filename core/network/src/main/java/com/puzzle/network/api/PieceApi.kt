package com.puzzle.network.api

import com.puzzle.network.model.ApiResponse
import com.puzzle.network.model.auth.LoginOauthRequest
import com.puzzle.network.model.auth.LoginOauthResponse
import com.puzzle.network.model.auth.RequestAuthCodeRequest
import com.puzzle.network.model.auth.VerifyAuthCodeRequest
import com.puzzle.network.model.auth.VerifyAuthCodeResponse
import com.puzzle.network.model.auth.WithdrawRequest
import com.puzzle.network.model.matching.BlockContactsRequest
import com.puzzle.network.model.matching.GetCanFreeMatchResponse
import com.puzzle.network.model.matching.GetContactsResponse
import com.puzzle.network.model.matching.GetMatchInfoResponse
import com.puzzle.network.model.matching.GetNewInstantMatchResponse
import com.puzzle.network.model.matching.GetOpponentProfileBasicResponse
import com.puzzle.network.model.matching.GetOpponentProfileImageResponse
import com.puzzle.network.model.matching.GetOpponentValuePicksResponse
import com.puzzle.network.model.matching.GetOpponentValueTalksResponse
import com.puzzle.network.model.matching.ReportUserRequest
import com.puzzle.network.model.notification.GetNotificationResponse
import com.puzzle.network.model.notification.PostDeviceTokenRequest
import com.puzzle.network.model.payment.GetAvailableProductResponse
import com.puzzle.network.model.payment.VerifyPurchaseProductRequest
import com.puzzle.network.model.profile.GetMyProfileBasicResponse
import com.puzzle.network.model.profile.GetMyValuePicksResponse
import com.puzzle.network.model.profile.GetMyValueTalksResponse
import com.puzzle.network.model.profile.LoadValuePickQuestionsResponse
import com.puzzle.network.model.profile.LoadValueTalkQuestionsResponse
import com.puzzle.network.model.profile.UpdateAiSummaryRequest
import com.puzzle.network.model.profile.UpdateMyProfileBasicRequest
import com.puzzle.network.model.profile.UpdateMyValuePickRequests
import com.puzzle.network.model.profile.UpdateMyValueTalkRequests
import com.puzzle.network.model.profile.UpdateProfileRequest
import com.puzzle.network.model.profile.UploadProfileRequest
import com.puzzle.network.model.profile.UploadProfileResponse
import com.puzzle.network.model.payment.VerifyPurchaseProductResponse
import com.puzzle.network.model.terms.AgreeTermsRequest
import com.puzzle.network.model.terms.LoadTermsResponse
import com.puzzle.network.model.token.RefreshTokenRequest
import com.puzzle.network.model.token.RefreshTokenResponse
import com.puzzle.network.model.user.GetBlockSyncTimeResponse
import com.puzzle.network.model.user.GetRejectReasonResponse
import com.puzzle.network.model.user.GetSettingInfoResponse
import com.puzzle.network.model.user.GetUserInfoResponse
import com.puzzle.network.model.user.GetUserPuzzleResponse
import com.puzzle.network.model.user.UpdateAgeRangeRequest
import com.puzzle.network.model.user.UpdateSettingRequest
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface PieceApi {
    @POST("/api/login/oauth")
    suspend fun loginOauth(@Body loginOauthRequest: LoginOauthRequest): ApiResponse<LoginOauthResponse>

    @POST("/api/register/sms/auth/code")
    suspend fun requestAuthCode(@Body requestAuthCodeRequest: RequestAuthCodeRequest): ApiResponse<Unit>

    @POST("/api/register/sms/auth/code/verify")
    suspend fun verifyAuthCode(@Body verifyAuthCodeRequest: VerifyAuthCodeRequest): ApiResponse<VerifyAuthCodeResponse>

    @GET("/api/terms")
    suspend fun loadTerms(): ApiResponse<LoadTermsResponse>

    @GET("/api/valuePicks")
    suspend fun loadValuePickQuestions(): ApiResponse<LoadValuePickQuestionsResponse>

    @GET("/api/valueTalks")
    suspend fun loadValueTalkQuestions(): ApiResponse<LoadValueTalkQuestionsResponse>

    @GET("/api/login/token/health-check")
    suspend fun checkTokenHealth(@Query("token") token: String): ApiResponse<Unit>

    @PATCH("/api/login/token/refresh")
    suspend fun refreshToken(@Body refreshTokenRequest: RefreshTokenRequest): ApiResponse<RefreshTokenResponse>

    @POST("/api/profiles/check-nickname")
    suspend fun checkNickname(@Query("nickname") nickname: String): ApiResponse<Boolean>

    @GET("/api/users/info")
    suspend fun getUserInfo(): ApiResponse<GetUserInfoResponse>

    @GET("/api/users/puzzle")
    suspend fun getUserPuzzle(): ApiResponse<GetUserPuzzleResponse>

    @POST("/api/profiles")
    suspend fun uploadProfile(@Body uploadProfileRequest: UploadProfileRequest): ApiResponse<UploadProfileResponse>

    @PUT("/api/profiles")
    suspend fun updateProfile(@Body updateProfileRequest: UpdateProfileRequest): ApiResponse<Unit>

    @Multipart
    @POST("/api/profiles/images")
    suspend fun uploadProfileImage(@Part file: MultipartBody.Part): ApiResponse<String>

    @POST("/api/terms/agree")
    suspend fun agreeTerms(@Body agreeTermsRequest: AgreeTermsRequest): ApiResponse<Unit>

    @POST("/api/reports")
    suspend fun reportUser(@Body reportUserRequest: ReportUserRequest): ApiResponse<Unit>

    @POST("/api/matches/{matchId}/blocks")
    suspend fun blockUser(@Path("matchId") userId: Int): ApiResponse<Unit>

    @GET("/api/matches/{matchId}/contacts")
    suspend fun getMatchesContacts(@Path("matchId") matchId: Int): ApiResponse<GetContactsResponse>

    @POST("/api/matches/{matchId}/contacts")
    suspend fun postMatchesContacts(@Path("matchId") matchId: Int): ApiResponse<Unit>

    @POST("/api/blockContacts")
    suspend fun blockContacts(@Body blockContactsRequest: BlockContactsRequest): ApiResponse<Unit>

    @GET("/api/profiles/valueTalks")
    suspend fun getMyValueTalks(): ApiResponse<GetMyValueTalksResponse>

    @GET("/api/profiles/valuePicks")
    suspend fun getMyValuePicks(): ApiResponse<GetMyValuePicksResponse>

    @GET("/api/profiles/basic")
    suspend fun getMyProfileBasic(): ApiResponse<GetMyProfileBasicResponse>

    @PUT("/api/profiles/valueTalks")
    suspend fun updateMyValueTalks(@Body updateMyValueTalkRequests: UpdateMyValueTalkRequests): ApiResponse<GetMyValueTalksResponse>

    @PUT("/api/profiles/valuePicks")
    suspend fun updateMyValuePicks(@Body updateMyValuePickRequests: UpdateMyValuePickRequests): ApiResponse<GetMyValuePicksResponse>

    @PUT("/api/matches/{matchId}/refuse")
    suspend fun refuseMatch(@Path("matchId") userId: Int): ApiResponse<Unit>

    @PUT("/api/profiles/basic")
    suspend fun updateMyProfileBasic(@Body updateMyProfileBasicRequest: UpdateMyProfileBasicRequest): ApiResponse<GetMyProfileBasicResponse>

    @PATCH("/api/profiles/valueTalks/{profileTalkId}/summary")
    suspend fun updateAiSummary(
        @Path("profileTalkId") id: Int,
        @Body updateAiSummaryRequest: UpdateAiSummaryRequest,
    ): ApiResponse<Unit>

    @GET("/api/matches/infos")
    suspend fun getMatchInfo(): ApiResponse<List<GetMatchInfoResponse>>

    @GET("/api/matches/{matchId}/values/talks")
    suspend fun getOpponentValueTalks(@Path("matchId") matchId: Int): ApiResponse<GetOpponentValueTalksResponse>

    @GET("/api/matches/{matchId}/values/picks")
    suspend fun getOpponentValuePicks(@Path("matchId") matchId: Int): ApiResponse<GetOpponentValuePicksResponse>

    @GET("/api/matches/{matchId}/profiles")
    suspend fun getOpponentProfileBasic(@Path("matchId") matchId: Int): ApiResponse<GetOpponentProfileBasicResponse>

    @GET("/api/matches/{matchId}/images")
    suspend fun getOpponentProfileImage(@Path("matchId") matchId: Int): ApiResponse<GetOpponentProfileImageResponse>

    @POST("/api/matches/{matchId}/images")
    suspend fun postOpponentProfileImage(@Path("matchId") matchId: Int): ApiResponse<Unit>


    @PATCH("/api/matches/{matchId}/pieces/check")
    suspend fun checkMatchingPiece(@Path("matchId") matchId: Int): ApiResponse<Unit>

    @POST("/api/matches/{matchId}/accept")
    suspend fun acceptMatching(@Path("matchId") matchId: Int): ApiResponse<Unit>

    @GET("/api/matches/instants/free/today")
    suspend fun getCanFreeMatch(): ApiResponse<GetCanFreeMatchResponse>

    @POST("/api/matches/instants/new")
    suspend fun getNewInstantMatch(): ApiResponse<GetNewInstantMatchResponse>

    @GET("/api/settings/infos")
    suspend fun getSettingInfos(): ApiResponse<GetSettingInfoResponse>

    @PATCH("/api/settings/matching-filter/ageRange")
    suspend fun patchMatchingFilterAgeRange(@Body updateAgeRangeRequest: UpdateAgeRangeRequest): ApiResponse<Unit>

    @PUT("/api/settings/notification")
    suspend fun updatePushNotification(@Body updateSettingRequest: UpdateSettingRequest): ApiResponse<Unit>

    @PUT("/api/settings/block/acquaintance")
    suspend fun updateBlockAcquaintances(@Body updateSettingRequest: UpdateSettingRequest): ApiResponse<Unit>

    @GET("/api/users/reject")
    suspend fun getRejectReason(): ApiResponse<GetRejectReasonResponse>

    @GET("/api/settings/blocks/contacts/sync-time")
    suspend fun getBlockSyncTime(): ApiResponse<GetBlockSyncTimeResponse>

    @DELETE("/api/sse/personal/disconnect")
    suspend fun disconnectSSE(): ApiResponse<Unit>

    @HTTP(method = "DELETE", path = "/api/users", hasBody = true)
    suspend fun withdraw(@Body withdrawRequest: WithdrawRequest): ApiResponse<Unit>

    @POST("/api/users/fcm-token")
    suspend fun postDeviceToken(@Body postDeviceTokenRequest: PostDeviceTokenRequest): ApiResponse<Unit>

    @GET("/api/notifications")
    suspend fun getNotifications(@Query("cursor") cursor: Int?): ApiResponse<List<GetNotificationResponse>>

    @GET("/api/notifications/count")
    suspend fun getNotificationsCount(): ApiResponse<Int>

    @PUT("/api/notifications/{notificationId}/read")
    suspend fun readNotification(@Path("notificationId") id: Int): ApiResponse<Unit>

    @GET("/api/cash-products")
    suspend fun getAvailableProduct(): ApiResponse<GetAvailableProductResponse>

    @POST("/api/payments/in-app")
    suspend fun verifyPurchaseProduct(@Body verifyPurchaseProductRequest: VerifyPurchaseProductRequest): ApiResponse<VerifyPurchaseProductResponse>
}
