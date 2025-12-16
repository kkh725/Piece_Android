package com.puzzle.data.repository

import com.puzzle.datastore.datasource.matching.LocalMatchingDataSource
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchStatus
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.network.source.matching.MatchingDataSource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import javax.inject.Inject

class MatchingRepositoryImpl @Inject constructor(
    private val localMatchingDataSource: LocalMatchingDataSource,
    private val matchingDataSource: MatchingDataSource,
) : MatchingRepository {
    override suspend fun reportUser(userId: Int, reason: String) =
        matchingDataSource.reportUser(userId = userId, reason = reason)

    override suspend fun refuseMatch(matchId: Int) = matchingDataSource.refuseMatch(matchId)

    override suspend fun blockUser(matchId: Int) = matchingDataSource.blockUser(matchId)

    override suspend fun blockContacts(phoneNumbers: List<String>) =
        matchingDataSource.blockContacts(phoneNumbers)

    override suspend fun getOpponentContacts(matchId: Int) =
        matchingDataSource.getContacts(matchId).toDomain()

    override suspend fun postOpponentContacts(matchId: Int) =
        matchingDataSource.postContacts(matchId)

    override suspend fun getCanFreeMatch(): Boolean =
        matchingDataSource.getCanFreeMatch().canFreeMatch

    override suspend fun getNewInstantMatch(): Int =
        matchingDataSource.getNewInstantMatch()

    override suspend fun getMatchInfoList(): List<MatchInfo> =
        matchingDataSource.getMatchInfoList().map { it.toDomain() }
            .filterNot { it.matchStatus == MatchStatus.REFUSED || it.isBlocked}

    override suspend fun getOpponentProfile(matchId: Int): OpponentProfile = coroutineScope {
        val valueTalksDeferred = async { matchingDataSource.getOpponentValueTalks(matchId).toDomain() }
        val valuePicksDeferred = async { matchingDataSource.getOpponentValuePicks(matchId).toDomain() }
        val profileBasicDeferred = async { matchingDataSource.getOpponentProfileBasic(matchId).toDomain() }

        val valuePicks = valuePicksDeferred.await()
        val valueTalks = valueTalksDeferred.await()
        val profileBasic = profileBasicDeferred.await()

        OpponentProfile(
            matchId = profileBasic.matchId,
            matchedUserId = profileBasic.matchedUserId,
            matchStatus = profileBasic.matchStatus,
            matchType = profileBasic.matchType,
            matchedDateTime = profileBasic.matchedDateTime,
            description = profileBasic.description,
            nickname = profileBasic.nickname,
            age = profileBasic.age,
            birthYear = profileBasic.birthYear,
            height = profileBasic.height,
            weight = profileBasic.weight,
            location = profileBasic.location,
            job = profileBasic.job,
            smokingStatus = profileBasic.smokingStatus,
            valuePicks = valuePicks,
            valueTalks = valueTalks,
            isImageViewed = profileBasic.isImageViewed
        )
    }

    override suspend fun postOpponentProfile(matchId: Int) =
        matchingDataSource.postOpponentProfileImage(matchId)

    override suspend fun getOpponentProfileImage(matchId: Int) =
        matchingDataSource.getOpponentProfileImage(matchId).toDomain()

    override suspend fun checkMatchingPiece(matchId: Int) =
        matchingDataSource.checkMatchingPiece(matchId)

    override suspend fun acceptMatching(matchId: Int) = matchingDataSource.acceptMatching(matchId)

    override suspend fun isFirstMatching(): Boolean =
        localMatchingDataSource.consumeIsFirstMatching()

    override suspend fun isNewMatching(): Boolean = localMatchingDataSource.consumeIsNewMatching()
}
