package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.testing.domain.model.match.MockMatchInfo

class SpyMatchingRepository : MatchingRepository {
    private var matchInfoErrorFlag: Boolean = false
    private var matchInfoResult: MatchInfo = MockMatchInfo.default()
    private var matchInfoListResult: List<MatchInfo> = listOf(matchInfoResult)
    private var opponentProfile: OpponentProfile? = null
    private var isFirstMatchingValue: Boolean = false
    private var isNewMatchingValue: Boolean = true
    val blockedNumbers = mutableListOf<String>()

    fun setMatchInfoResult(result: MatchInfo) {
        matchInfoResult = result
    }

    fun setMatchInfoListResult(result : List<MatchInfo>){
        matchInfoListResult = result
    }

    fun setMatchInfoErrorFlag(flag: Boolean) {
        matchInfoErrorFlag = flag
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

    override suspend fun getOpponentProfile(): OpponentProfile {
        return opponentProfile ?: throw IllegalStateException("OpponentProfile not set")
    }

    override suspend fun isFirstMatching(): Boolean = isFirstMatchingValue
    override suspend fun isNewMatching(): Boolean = isNewMatchingValue

    override suspend fun blockContacts(phoneNumbers: List<String>) {
        blockedNumbers.clear()
        blockedNumbers.addAll(phoneNumbers)
    }

    override suspend fun getMatchInfoList(): List<MatchInfo> = matchInfoListResult
    override suspend fun getBasicMatchInfo(): MatchInfo = matchInfoResult
    override suspend fun getCanFreeMatch(): Boolean = false
    override suspend fun getNewInstantMatch() {}
    override suspend fun refuseMatch() {}
    override suspend fun reportUser(userId: Int, reason: String) {}
    override suspend fun getOpponentContacts(): List<Contact> = emptyList()
    override suspend fun blockUser(matchId: Int) {}
    override suspend fun checkMatchingPiece() {}
    override suspend fun acceptMatching() {}
}
