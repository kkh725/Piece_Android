package com.puzzle.data.source.matching

import com.puzzle.network.model.matching.GetCanFreeMatchResponse
import com.puzzle.network.model.matching.GetContactsResponse
import com.puzzle.network.model.matching.GetMatchInfoResponse
import com.puzzle.network.model.matching.GetNewInstantMatchResponse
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
    override suspend fun getMatchInfoList(): List<GetMatchInfoResponse> = emptyList()

    override suspend fun getNewInstantMatch() = -1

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

    override suspend fun getOpponentProfileBasic(matchId: Int): GetOpponentProfileBasicResponse =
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
            null,
            null,
            null,
            null,
            null
        )

    override suspend fun getOpponentValuePicks(matchId: Int): GetOpponentValuePicksResponse =
        opponentValuePicksData ?: GetOpponentValuePicksResponse(
            null,
            null,
            null,
            null
        )

    override suspend fun getOpponentValueTalks(matchId: Int): GetOpponentValueTalksResponse =
        opponentValueTalksData ?: GetOpponentValueTalksResponse(
            null,
            null,
            null,
            null
        )



    override suspend fun getOpponentProfileImage(matchId: Int): GetOpponentProfileImageResponse =
        opponentProfileImageData ?: GetOpponentProfileImageResponse(null)


    override suspend fun getContacts(matchId: Int): GetContactsResponse = GetContactsResponse(imageUrl = null,
        nickname = "",
        contacts = emptyList()
    )
    override suspend fun postContacts(matchId: Int) {}
    override suspend fun postOpponentProfileImage(matchId: Int) {}
    override suspend fun refuseMatch(matchId: Int) {}
    override suspend fun reportUser(userId: Int, reason: String) {}
    override suspend fun blockUser(matchId: Int) {}
    override suspend fun blockContacts(phoneNumbers: List<String>) {}
    override suspend fun checkMatchingPiece(matchId: Int) {}
    override suspend fun acceptMatching(matchId: Int){}
}
