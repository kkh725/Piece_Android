package com.puzzle.testing.domain.repository

import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactInfo
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.testing.domain.model.match.MockMatchInfo

class SpyMatchingRepository : MatchingRepository {
    private var matchInfoErrorFlag: Boolean = false
    private var matchInfoResult: MatchInfo = MockMatchInfo.default()
    private var matchInfoListResult: List<MatchInfo> = listOf(matchInfoResult)
    private var opponentProfile: OpponentProfile? = null
    private var contactInfo: ContactInfo? = null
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

    fun setContactInfo(contactInfo: ContactInfo) {
        this.contactInfo = contactInfo
    }

    fun setIsFirstMatching(value: Boolean) {
        this.isFirstMatchingValue = value
    }

    fun setIsNewMatching(value: Boolean) {
        this.isNewMatchingValue = value
    }

    override suspend fun getOpponentProfile(matchId: Int): OpponentProfile {
        return opponentProfile ?: throw IllegalStateException("OpponentProfile not set")
    }

    override suspend fun postOpponentProfile(matchId: Int) {}

    override suspend fun getOpponentProfileImage(matchId: Int): String = ""
    override suspend fun postOpponentContacts(matchId: Int) {}
    override suspend fun isFirstMatching(): Boolean = isFirstMatchingValue
    override suspend fun isNewMatching(): Boolean = isNewMatchingValue

    override suspend fun blockContacts(phoneNumbers: List<String>) {
        blockedNumbers.clear()
        blockedNumbers.addAll(phoneNumbers)
    }

    override suspend fun getMatchInfoList(): List<MatchInfo> = matchInfoListResult
    override suspend fun getCanFreeMatch(): Boolean = false
    override suspend fun getNewInstantMatch(): Int = -1
    override suspend fun refuseMatch(matchId: Int) {}

    override suspend fun reportUser(userId: Int, reason: String) {}
    override suspend fun getOpponentContacts(matchId: Int): ContactInfo {
        return contactInfo ?: throw IllegalStateException("contactInfo not set")
    }

    override suspend fun blockUser(matchId: Int) {}
    override suspend fun checkMatchingPiece(matchId: Int) {}
    override suspend fun acceptMatching(matchId: Int) {}

    companion object {
        val DUMMY_OPPONENT_PROFILE = OpponentProfile(
            matchId = 1,
            matchedUserId = 1,
            matchType = MatchType.BASIC,
            matchStatus = MatchStatus.WAITING,
            matchedDateTime = "2025.12.06.22.00.00",
            description = "Test description",
            nickname = "Test nickname",
            age = 100,
            birthYear = "1999",
            height = 180,
            weight = 50,
            location = "Test location",
            job = "Test job",
            smokingStatus = "Test smokingStatus",
            valuePicks = listOf(),
            valueTalks = listOf(),
            isImageViewed = false
        )
    }
}
