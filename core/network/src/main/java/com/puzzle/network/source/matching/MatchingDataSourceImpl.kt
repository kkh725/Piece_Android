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
    override suspend fun refuseMatch() = pieceApi.refuseMatch().unwrapData()

    override suspend fun reportUser(userId: Int, reason: String) =
        pieceApi.reportUser(ReportUserRequest(userId = userId, reason = reason)).unwrapData()

    override suspend fun blockUser(matchId: Int) =
        pieceApi.blockUser(matchId).unwrapData()

    override suspend fun blockContacts(phoneNumbers: List<String>) =
        pieceApi.blockContacts(BlockContactsRequest(phoneNumbers)).unwrapData()

    override suspend fun getCanFreeMatch(): GetCanFreeMatchResponse =
        pieceApi.getCanFreeMatch().unwrapData()

    override suspend fun getMatchInfo(): GetMatchInfoResponse =
        pieceApi.getMatchInfo().unwrapData()

    override suspend fun getToMeMatchInfoList(): List<GetMatchInfoResponse> =
        pieceApi.getToMeMatchInfoList().unwrapData()

    override suspend fun getFromMeMatchInfoList(): List<GetMatchInfoResponse> =
        pieceApi.getFromMeMatchInfoList().unwrapData()

    override suspend fun getNewInstantMatch() : Unit = pieceApi.getNewInstantMatch().unwrapData()

    override suspend fun getContacts(): GetContactsResponse =
        pieceApi.getMatchesContacts().unwrapData()

    override suspend fun getOpponentValueTalks(): GetOpponentValueTalksResponse =
        pieceApi.getOpponentValueTalks().unwrapData()

    override suspend fun getOpponentValuePicks(): GetOpponentValuePicksResponse =
        pieceApi.getOpponentValuePicks().unwrapData()

    override suspend fun getOpponentProfileBasic(): GetOpponentProfileBasicResponse =
        pieceApi.getOpponentProfileBasic().unwrapData()

    override suspend fun getOpponentProfileImage(): GetOpponentProfileImageResponse =
        pieceApi.getOpponentProfileImage().unwrapData()

    override suspend fun checkMatchingPiece() = pieceApi.checkMatchingPiece().unwrapData()
    override suspend fun acceptMatching() = pieceApi.acceptMatching().unwrapData()
}
