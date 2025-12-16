package com.puzzle.network.source.matching

import com.puzzle.network.api.PieceApi
import com.puzzle.network.model.matching.BlockContactsRequest
import com.puzzle.network.model.matching.GetCanFreeMatchResponse
import com.puzzle.network.model.matching.GetContactsResponse
import com.puzzle.network.model.matching.GetMatchInfoResponse
import com.puzzle.network.model.matching.GetOpponentProfileBasicResponse
import com.puzzle.network.model.matching.GetOpponentProfileImageResponse
import com.puzzle.network.model.matching.GetOpponentValuePicksResponse
import com.puzzle.network.model.matching.GetOpponentValueTalksResponse
import com.puzzle.network.model.matching.ReportUserRequest
import com.puzzle.network.model.unwrapData
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MatchingDataSourceImpl @Inject constructor(
    private val pieceApi: PieceApi
) : MatchingDataSource {
    override suspend fun refuseMatch(matchId: Int) = pieceApi.refuseMatch(matchId).unwrapData()

    override suspend fun reportUser(userId: Int, reason: String) =
        pieceApi.reportUser(ReportUserRequest(userId = userId, reason = reason)).unwrapData()

    override suspend fun blockUser(matchId: Int) =
        pieceApi.blockUser(matchId).unwrapData()

    override suspend fun blockContacts(phoneNumbers: List<String>) =
        pieceApi.blockContacts(BlockContactsRequest(phoneNumbers)).unwrapData()

    override suspend fun getCanFreeMatch(): GetCanFreeMatchResponse =
        pieceApi.getCanFreeMatch().unwrapData()

    override suspend fun getMatchInfoList(): List<GetMatchInfoResponse> =
        pieceApi.getMatchInfo().unwrapData()

    override suspend fun getNewInstantMatch() : Int = pieceApi.getNewInstantMatch().unwrapData().matchId

    override suspend fun getContacts(matchId: Int): GetContactsResponse =
        pieceApi.getMatchesContacts(matchId).unwrapData()

    override suspend fun postContacts(matchId: Int) =
        pieceApi.postMatchesContacts(matchId).unwrapData()

    override suspend fun getOpponentValueTalks(matchId: Int): GetOpponentValueTalksResponse =
        pieceApi.getOpponentValueTalks(matchId).unwrapData()

    override suspend fun getOpponentValuePicks(matchId: Int): GetOpponentValuePicksResponse =
        pieceApi.getOpponentValuePicks(matchId).unwrapData()

    override suspend fun getOpponentProfileBasic(matchId: Int): GetOpponentProfileBasicResponse =
        pieceApi.getOpponentProfileBasic(matchId).unwrapData()

    override suspend fun getOpponentProfileImage(matchId: Int): GetOpponentProfileImageResponse =
        pieceApi.getOpponentProfileImage(matchId).unwrapData()

    override suspend fun postOpponentProfileImage(matchId: Int) =
        pieceApi.postOpponentProfileImage(matchId).unwrapData()

    override suspend fun checkMatchingPiece(matchId : Int) = pieceApi.checkMatchingPiece(matchId).unwrapData()
    override suspend fun acceptMatching(matchId: Int) = pieceApi.acceptMatching(matchId).unwrapData()
}
