package com.puzzle.data.repository

import com.puzzle.datastore.datasource.matching.LocalMatchingDataSource
import com.puzzle.domain.model.match.MatchInfo
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.OpponentProfile
import com.puzzle.domain.model.profile.OpponentProfileBasic
import com.puzzle.domain.model.profile.OpponentValuePick
import com.puzzle.domain.model.profile.OpponentValueTalk
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.network.model.profile.ContactResponse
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

    override suspend fun refuseMatch() = matchingDataSource.refuseMatch()

    override suspend fun blockUser(matchId: Int) = matchingDataSource.blockUser(matchId)

    override suspend fun blockContacts(phoneNumbers: List<String>) =
        matchingDataSource.blockContacts(phoneNumbers)

    override suspend fun getOpponentContacts(): List<Contact> {
        val response = matchingDataSource.getContacts()
        return response.contacts.map(ContactResponse::toDomain)
    }

    override suspend fun getMatchInfo(): MatchInfo = matchingDataSource.getMatchInfo()
        .toDomain()

    override suspend fun getOpponentProfile(): OpponentProfile = coroutineScope {
        val valueTalksDeferred = async { getOpponentValueTalks() }
        val valuePicksDeferred = async { getOpponentValuePicks() }
        val profileBasicDeferred = async { getOpponentProfileBasic() }
        val profileImageDeferred = async { getOpponentProfileImage() }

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

    private suspend fun getOpponentValueTalks(): List<OpponentValueTalk> =
        matchingDataSource.getOpponentValueTalks().toDomain()

    private suspend fun getOpponentValuePicks(): List<OpponentValuePick> =
        matchingDataSource.getOpponentValuePicks().toDomain()

    private suspend fun getOpponentProfileBasic(): OpponentProfileBasic =
        matchingDataSource.getOpponentProfileBasic().toDomain()

    private suspend fun getOpponentProfileImage(): String =
        matchingDataSource.getOpponentProfileImage().toDomain()

    override suspend fun checkMatchingPiece() = matchingDataSource.checkMatchingPiece()

    override suspend fun acceptMatching() = matchingDataSource.acceptMatching()

    override suspend fun isFirstMatching(): Boolean =
        localMatchingDataSource.consumeIsFirstMatching()

    override suspend fun isNewMatching(): Boolean = localMatchingDataSource.consumeIsNewMatching()
}
