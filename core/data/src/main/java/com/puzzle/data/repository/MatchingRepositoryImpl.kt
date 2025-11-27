package com.puzzle.data.repository

import com.puzzle.common.suspendRunCatching
import com.puzzle.datastore.datasource.matching.LocalMatchingDataSource
import com.puzzle.domain.model.error.HttpResponseException
import com.puzzle.domain.model.error.HttpResponseStatus
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.match.MatchType
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.network.model.profile.ContactResponse
import com.puzzle.network.source.matching.MatchingDataSource
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.supervisorScope
import javax.inject.Inject

class MatchingRepositoryImpl @Inject constructor(
    private val localMatchingDataSource: LocalMatchingDataSource,
    private val matchingDataSource: MatchingDataSource,
) : MatchingRepository {
    override suspend fun reportUser(userId: Int, reason: String) =
        matchingDataSource.reportUser(userId = userId, reason = reason)

    override suspend fun refuseMatch() = matchingDataSource.refuseMatch()

    override suspend fun blockUser(matchId: Int) = matchingDataSource.blockUser(matchId)

    override suspend fun blockContacts(phoneNumbers: List<String>) =
        matchingDataSource.blockContacts(phoneNumbers)

    override suspend fun getOpponentContacts(): List<Contact> {
        val response = matchingDataSource.getContacts()
        return response.contacts.map(ContactResponse::toDomain)
    }

    override suspend fun getCanFreeMatch(): Boolean =
        matchingDataSource.getCanFreeMatch().canFreeMatch

    override suspend fun getNewInstantMatch(): Unit =
        matchingDataSource.getNewInstantMatch()

    override suspend fun getBasicMatchInfo() = matchingDataSource.getMatchInfo()
        .toDomain(matchType = MatchType.BASIC)

    override suspend fun getMatchInfoList(): List<MatchInfo> = coroutineScope {
        val basicMatchDeferred = async {
            suspendRunCatching {
                listOf(matchingDataSource.getMatchInfo().toDomain(MatchType.BASIC))
            }.getOrElse { throwable ->
                if (throwable is HttpResponseException && throwable.status == HttpResponseStatus.NotFound) {
                    emptyList()
                } else throw throwable
            }
        }

        val toMeMatchListDeferred = async { matchingDataSource.getToMeMatchInfoList().map { it.toDomain(MatchType.TO_ME) } }
        val fromMeMatchListDeferred = async { matchingDataSource.getFromMeMatchInfoList().map { it.toDomain(MatchType.FROM_ME) } }

        basicMatchDeferred.await() + toMeMatchListDeferred.await() + fromMeMatchListDeferred.await()
    }

    override suspend fun getOpponentProfile(): OpponentProfile = coroutineScope {
        val valueTalksDeferred = async { matchingDataSource.getOpponentValueTalks().toDomain() }
        val valuePicksDeferred = async { matchingDataSource.getOpponentValuePicks().toDomain() }
        val profileBasicDeferred = async { matchingDataSource.getOpponentProfileBasic().toDomain() }
        val profileImageDeferred = async { matchingDataSource.getOpponentProfileImage().toDomain() }

        val valuePicks = valuePicksDeferred.await()
        val valueTalks = valueTalksDeferred.await()
        val profileBasic = profileBasicDeferred.await()
        val imageUrl = profileImageDeferred.await()

        OpponentProfile(
            matchId = profileBasic.matchId,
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
            imageUrl = imageUrl,
        )
    }

    override suspend fun checkMatchingPiece() = matchingDataSource.checkMatchingPiece()

    override suspend fun acceptMatching() = matchingDataSource.acceptMatching()

    override suspend fun isFirstMatching(): Boolean =
        localMatchingDataSource.consumeIsFirstMatching()

    override suspend fun isNewMatching(): Boolean = localMatchingDataSource.consumeIsNewMatching()
}
