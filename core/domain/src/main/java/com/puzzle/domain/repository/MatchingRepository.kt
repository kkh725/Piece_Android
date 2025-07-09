package com.puzzle.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile

interface MatchingRepository {
    suspend fun refuseMatch()
    suspend fun reportUser(userId: Int, reason: String)
    suspend fun getOpponentContacts(): List<Contact>
    suspend fun blockUser(matchId: Int)
    suspend fun blockContacts(phoneNumbers: List<String>)
    suspend fun getMatchInfo(): MatchInfo
    suspend fun getOpponentProfile(): OpponentProfile
    suspend fun checkMatchingPiece()
    suspend fun acceptMatching()
    suspend fun isFirstMatching(): Boolean
    suspend fun isNewMatching(): Boolean
}
