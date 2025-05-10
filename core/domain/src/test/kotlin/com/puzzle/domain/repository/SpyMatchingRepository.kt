package com.puzzle.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile

class SpyMatchingRepository : MatchingRepository {
    val blockedNumbers = mutableListOf<String>()

    override suspend fun blockContacts(phoneNumbers: List<String>): Result<Unit> {
        blockedNumbers.clear()
        blockedNumbers.addAll(phoneNumbers)
        return Result.success(Unit)
    }

    override suspend fun refuseMatch(): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun reportUser(userId: Int, reason: String): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getOpponentContacts(): Result<List<Contact>> {
        TODO("Not yet implemented")
    }

    override suspend fun blockUser(matchId: Int): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun getMatchInfo(): Result<MatchInfo> {
        TODO("Not yet implemented")
    }

    override suspend fun getOpponentProfile(): Result<OpponentProfile> {
        TODO("Not yet implemented")
    }

    override suspend fun checkMatchingPiece(): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun acceptMatching(): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun isFirstMatching(): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun isNewMatching(): Boolean {
        TODO("Not yet implemented")
    }
}
