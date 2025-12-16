package com.puzzle.network.source.matching

import com.puzzle.network.model.matching.GetCanFreeMatchResponse
import com.puzzle.network.model.matching.GetContactsResponse
import com.puzzle.network.model.matching.GetMatchInfoResponse
import com.puzzle.network.model.matching.GetOpponentProfileBasicResponse
import com.puzzle.network.model.matching.GetOpponentProfileImageResponse
import com.puzzle.network.model.matching.GetOpponentValuePicksResponse
import com.puzzle.network.model.matching.GetOpponentValueTalksResponse

interface MatchingDataSource {
    suspend fun refuseMatch(matchId: Int)
    suspend fun reportUser(userId: Int, reason: String)
    suspend fun blockUser(matchId: Int)
    suspend fun blockContacts(phoneNumbers: List<String>)
    suspend fun getCanFreeMatch() : GetCanFreeMatchResponse
    suspend fun getMatchInfoList(): List<GetMatchInfoResponse>
    suspend fun getNewInstantMatch() : Int
    suspend fun getContacts(matchId: Int): GetContactsResponse
    suspend fun postContacts(matchId: Int)
    suspend fun getOpponentValueTalks(matchId: Int): GetOpponentValueTalksResponse
    suspend fun getOpponentValuePicks(matchId: Int): GetOpponentValuePicksResponse
    suspend fun getOpponentProfileBasic(matchId: Int): GetOpponentProfileBasicResponse
    suspend fun getOpponentProfileImage(matchId: Int): GetOpponentProfileImageResponse
    suspend fun postOpponentProfileImage(matchId: Int)
    suspend fun checkMatchingPiece(matchId : Int)
    suspend fun acceptMatching(matchId: Int)
}
