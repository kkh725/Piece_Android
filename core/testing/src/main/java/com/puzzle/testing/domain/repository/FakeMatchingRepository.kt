package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.repository.MatchingRepository

class FakeMatchingRepository : MatchingRepository {

    private var matchInfo: MatchInfo? = null
    private var opponentProfile: OpponentProfile? = null
    private var isFirstMatchingValue: Boolean = false
    private var isNewMatchingValue: Boolean = true

    fun setMatchInfo(info: MatchInfo) {
        this.matchInfo = info
    }

    fun setOpponentProfile(profile: OpponentProfile) {
        this.opponentProfile = profile
    }

    fun setIsFirstMatching(value: Boolean) {
        this.isFirstMatchingValue = value
    }

    fun setIsNewMatching(value: Boolean) {
        this.isNewMatchingValue = value
    }

    override suspend fun refuseMatch(): Result<Unit> = Result.success(Unit)
    override suspend fun reportUser(userId: Int, reason: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun getOpponentContacts(): Result<List<Contact>> = Result.success(emptyList())
    override suspend fun blockUser(matchId: Int): Result<Unit> = Result.success(Unit)
    override suspend fun blockContacts(phoneNumbers: List<String>): Result<Unit> =
        Result.success(Unit)

    override suspend fun checkMatchingPiece(): Result<Unit> = Result.success(Unit)
    override suspend fun acceptMatching(): Result<Unit> = Result.success(Unit)

    override suspend fun getMatchInfo(): Result<MatchInfo> {
        return matchInfo?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("MatchInfo not set"))
    }

    override suspend fun getOpponentProfile(): Result<OpponentProfile> {
        return opponentProfile?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("OpponentProfile not set"))
    }

    override suspend fun isFirstMatching(): Boolean = isFirstMatchingValue
    override suspend fun isNewMatching(): Boolean = isNewMatchingValue
}
