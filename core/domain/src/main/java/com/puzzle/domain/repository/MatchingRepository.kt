package com.puzzle.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.ContactInfo
import com.puzzle.domain.model.profile.OpponentProfile

interface MatchingRepository {
    suspend fun refuseMatch(matchId: Int)
    suspend fun reportUser(userId: Int, reason: String)
    suspend fun blockUser(matchId: Int)
    suspend fun blockContacts(phoneNumbers: List<String>)
    suspend fun getCanFreeMatch() : Boolean
    suspend fun getNewInstantMatch() : Int
    suspend fun getOpponentContacts(matchId: Int): ContactInfo
    suspend fun postOpponentContacts(matchId: Int)
    suspend fun getOpponentProfile(matchId: Int): OpponentProfile
    suspend fun postOpponentProfile(matchId: Int)
    suspend fun getOpponentProfileImage(matchId: Int): String
    suspend fun checkMatchingPiece(matchId: Int)
    suspend fun acceptMatching(matchId: Int)
    suspend fun isFirstMatching(): Boolean
    suspend fun isNewMatching(): Boolean
    suspend fun getMatchInfoList(): List<MatchInfo>
}
