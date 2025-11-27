package com.puzzle.data.source.matching

import com.puzzle.network.model.matching.GetCanFreeMatchResponse
import com.puzzle.network.model.matching.GetContactsResponse
import com.puzzle.network.model.matching.GetMatchInfoResponse
import com.puzzle.network.model.matching.GetOpponentProfileBasicResponse
import com.puzzle.network.model.matching.GetOpponentProfileImageResponse
import com.puzzle.network.model.matching.GetOpponentValuePicksResponse
import com.puzzle.network.model.matching.GetOpponentValueTalksResponse
import com.puzzle.network.source.matching.MatchingDataSource

class FakeMatchingDataSource : MatchingDataSource {
    private var opponentProfileBasicData: GetOpponentProfileBasicResponse? = null
    private var opponentValuePicksData: GetOpponentValuePicksResponse? = null
    private var opponentValueTalksData: GetOpponentValueTalksResponse? = null
    private var opponentProfileImageData: GetOpponentProfileImageResponse? = null

    override suspend fun getCanFreeMatch(): GetCanFreeMatchResponse = GetCanFreeMatchResponse(false)
    override suspend fun getToMeMatchInfoList(): List<GetMatchInfoResponse> =
        listOf(
            GetMatchInfoResponse(
                matchId = 1234,
                matchStatus = "WAITING",
                description = "안녕하세요, 저는 음악과 여행을 좋아하는 사람입니다.",
                nickname = "여행하는음악가",
                birthYear = "1995",
                location = "서울특별시",
                job = "음악 프로듀서",
                matchedUserId = 1,
                isBlocked = false,
                matchedValueCount = 3,
                matchedValueList = listOf("음악", "여행", "독서")
            )
        )

    override suspend fun getFromMeMatchInfoList(): List<GetMatchInfoResponse> =
        listOf(
            GetMatchInfoResponse(
                matchId = 1234,
                matchStatus = "WAITING",
                description = "안녕하세요, 저는 음악과 여행을 좋아하는 사람입니다.",
                nickname = "여행하는음악가",
                birthYear = "1995",
                location = "서울특별시",
                job = "음악 프로듀서",
                matchedUserId = 1,
                isBlocked = false,
                matchedValueCount = 3,
                matchedValueList = listOf("음악", "여행", "독서")
            )
        )

    override suspend fun getNewInstantMatch() {}

    fun setOpponentProfileData(
        basicData: GetOpponentProfileBasicResponse,
        valuePicksData: GetOpponentValuePicksResponse,
        valueTalksData: GetOpponentValueTalksResponse,
        profileImageData: GetOpponentProfileImageResponse
    ) {
        opponentProfileBasicData = basicData
        opponentValuePicksData = valuePicksData
        opponentValueTalksData = valueTalksData
        opponentProfileImageData = profileImageData
    }

    override suspend fun getOpponentProfileBasic(): GetOpponentProfileBasicResponse =
        opponentProfileBasicData ?: GetOpponentProfileBasicResponse(
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null
        )

    override suspend fun getOpponentValuePicks(): GetOpponentValuePicksResponse =
        opponentValuePicksData ?: GetOpponentValuePicksResponse(
            null,
            null,
            null,
            null
        )

    override suspend fun getOpponentValueTalks(): GetOpponentValueTalksResponse =
        opponentValueTalksData ?: GetOpponentValueTalksResponse(
            null,
            null,
            null,
            null
        )

    override suspend fun getOpponentProfileImage(): GetOpponentProfileImageResponse =
        opponentProfileImageData ?: GetOpponentProfileImageResponse(null)

    override suspend fun getMatchInfo(): GetMatchInfoResponse = GetMatchInfoResponse(
        matchId = 1234,
        matchStatus = "WAITING",
        description = "안녕하세요, 저는 음악과 여행을 좋아하는 사람입니다.",
        nickname = "여행하는음악가",
        birthYear = "1995",
        location = "서울특별시",
        job = "음악 프로듀서",
        matchedUserId = 1,
        isBlocked = false,
        matchedValueCount = 3,
        matchedValueList = listOf("음악", "여행", "독서")
    )

    override suspend fun getContacts(): GetContactsResponse = GetContactsResponse()

    override suspend fun refuseMatch() {}
    override suspend fun reportUser(userId: Int, reason: String) {}
    override suspend fun blockUser(matchId: Int) {}
    override suspend fun blockContacts(phoneNumbers: List<String>) {}
    override suspend fun checkMatchingPiece() {}
    override suspend fun acceptMatching(){}
}
