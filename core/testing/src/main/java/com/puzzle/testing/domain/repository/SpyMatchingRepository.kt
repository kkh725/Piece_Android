package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.testing.domain.model.match.MockMatchInfo

class SpyMatchingRepository : MatchingRepository {

    private var matchInfoResult: Result<MatchInfo> = Result.success(MockMatchInfo.default())
    private var opponentProfile: OpponentProfile? = null
    private var isFirstMatchingValue: Boolean = false
    private var isNewMatchingValue: Boolean = true
    val blockedNumbers = mutableListOf<String>()

    fun setMatchInfoResult(result: Result<MatchInfo>) {
        matchInfoResult = result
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

    override suspend fun getMatchInfo(): Result<MatchInfo> = matchInfoResult
    override suspend fun getOpponentProfile(): Result<OpponentProfile> {
        return opponentProfile?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("OpponentProfile not set"))
    }

    override suspend fun isFirstMatching(): Boolean = isFirstMatchingValue
    override suspend fun isNewMatching(): Boolean = isNewMatchingValue

    override suspend fun blockContacts(phoneNumbers: List<String>): Result<Unit> {
        blockedNumbers.clear()
        blockedNumbers.addAll(phoneNumbers)
        return Result.success(Unit)
    }

    override suspend fun refuseMatch(): Result<Unit> = Result.success(Unit)
    override suspend fun reportUser(userId: Int, reason: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun getOpponentContacts(): Result<List<Contact>> = Result.success(emptyList())
    override suspend fun blockUser(matchId: Int): Result<Unit> = Result.success(Unit)

    override suspend fun checkMatchingPiece(): Result<Unit> = Result.success(Unit)
    override suspend fun acceptMatching(): Result<Unit> = Result.success(Unit)
}
