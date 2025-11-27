package com.puzzle.network.source.matching

import com.puzzle.network.model.matching.GetCanFreeMatchResponse
import com.puzzle.network.model.matching.GetContactsResponse
import com.puzzle.network.model.matching.GetMatchInfoResponse
import com.puzzle.network.model.matching.GetOpponentProfileBasicResponse
import com.puzzle.network.model.matching.GetOpponentProfileImageResponse
import com.puzzle.network.model.matching.GetOpponentValuePicksResponse
import com.puzzle.network.model.matching.GetOpponentValueTalksResponse

interface MatchingDataSource {
    suspend fun refuseMatch()
    suspend fun reportUser(userId: Int, reason: String)
    suspend fun blockUser(matchId: Int)
    suspend fun blockContacts(phoneNumbers: List<String>)
    suspend fun getCanFreeMatch() : GetCanFreeMatchResponse
    suspend fun getMatchInfo(): GetMatchInfoResponse
    suspend fun getToMeMatchInfoList() : List<GetMatchInfoResponse>
    suspend fun getFromMeMatchInfoList() : List<GetMatchInfoResponse>
    suspend fun getNewInstantMatch() : Unit
    suspend fun getContacts(): GetContactsResponse
    suspend fun getOpponentValueTalks(): GetOpponentValueTalksResponse
    suspend fun getOpponentValuePicks(): GetOpponentValuePicksResponse
    suspend fun getOpponentProfileBasic(): GetOpponentProfileBasicResponse
    suspend fun getOpponentProfileImage(): GetOpponentProfileImageResponse
    suspend fun checkMatchingPiece()
    suspend fun acceptMatching()
}
