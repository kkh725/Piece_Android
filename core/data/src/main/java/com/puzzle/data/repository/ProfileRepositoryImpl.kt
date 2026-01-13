package com.puzzle.data.repository

import com.puzzle.common.suspendRunCatching
import com.puzzle.data.image.ImageResizeProcessor
import com.puzzle.data.image.UriScheme
import com.puzzle.datastore.datasource.profile.LocalProfileDataSource
import com.puzzle.datastore.datasource.token.LocalTokenDataSource
import com.puzzle.datastore.datasource.user.LocalUserDataSource
import com.puzzle.domain.model.profile.AiSummary
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.MyProfileBasic
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.model.profile.ValuePickAnswer
import com.puzzle.domain.model.profile.ValuePickQuestion
import com.puzzle.domain.model.profile.ValueTalkAnswer
import com.puzzle.domain.model.profile.ValueTalkQuestion
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.network.api.sse.SseClient
import com.puzzle.network.model.UNKNOWN_INT
import com.puzzle.network.model.profile.SseAiSummaryResponse
import com.puzzle.network.source.profile.ProfileDataSource
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

class ProfileRepositoryImpl @Inject constructor(
    private val imageResizer: ImageResizeProcessor,
    private val profileDataSource: ProfileDataSource,
    private val localProfileDataSource: LocalProfileDataSource,
    private val localTokenDataSource: LocalTokenDataSource,
    private val localUserDataSource: LocalUserDataSource,
    private val sseClient: SseClient,
) : ProfileRepository {
    override val aiSummary: Flow<AiSummary> =
        sseClient.aiSummaryResponse.map(SseAiSummaryResponse::toDomain)

    override suspend fun getValuePickQuestions(): List<ValuePickQuestion> {
        val localValuePickQuestions = localProfileDataSource.valuePickQuestions.firstOrNull()
        return localValuePickQuestions ?: loadValuePickQuestions()
    }

    override suspend fun getValueTalkQuestions(): List<ValueTalkQuestion> {
        val localValueTalkQuestions = localProfileDataSource.valueTalkQuestions.firstOrNull()
        return localValueTalkQuestions ?: loadValueTalkQuestions()
    }

    override suspend fun getMyValueTalks(): List<MyValueTalk> {
        val localMyValueTalks = localProfileDataSource.myValueTalks.firstOrNull()
        return localMyValueTalks ?: loadMyValueTalks()
    }

    override suspend fun getMyValuePicks(): List<MyValuePick> {
        val localMyValuePicks = localProfileDataSource.myValuePicks.firstOrNull()
        return localMyValuePicks ?: loadMyValuePicks()
    }

    override suspend fun loadValuePickQuestions(): List<ValuePickQuestion> {
        val valuePickQuestions = profileDataSource.loadValuePickQuestions()
            .toDomain()
            .filter { it.id != UNKNOWN_INT }

        localProfileDataSource.setValuePickQuestions(valuePickQuestions)
        return valuePickQuestions
    }

    override suspend fun loadValueTalkQuestions(): List<ValueTalkQuestion> {
        val valueTalkQuestions = profileDataSource.loadValueTalkQuestions()
            .toDomain()
            .filter { it.id != UNKNOWN_INT }

        localProfileDataSource.setValueTalkQuestions(valueTalkQuestions)
        return valueTalkQuestions
    }

    private suspend fun loadMyValueTalks(): List<MyValueTalk> {
        val valueTalks = profileDataSource.getMyValueTalks().toDomain()

        localProfileDataSource.setMyValueTalks(valueTalks)
        return valueTalks
    }

    private suspend fun loadMyValuePicks(): List<MyValuePick> {
        val valuePicks = profileDataSource.getMyValuePicks().toDomain()

        localProfileDataSource.setMyValuePicks(valuePicks)
        return valuePicks
    }

    override suspend fun loadMyProfileBasic(): MyProfileBasic =
        profileDataSource.getMyProfileBasic().toDomain()

    override suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): List<MyValueTalk> {
        val updatedValueTalks = profileDataSource.updateMyValueTalks(valueTalks).toDomain()

        localProfileDataSource.setMyValueTalks(updatedValueTalks)
        return updatedValueTalks
    }

    override suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): List<MyValuePick> {
        val updatedValuePicks = profileDataSource.updateMyValuePicks(valuePicks).toDomain()

        localProfileDataSource.setMyValuePicks(updatedValuePicks)
        return updatedValuePicks
    }

    override suspend fun updateMyProfileBasic(
        description: String,
        nickname: String,
        birthdate: String,
        height: Int,
        weight: Int,
        location: String,
        job: String,
        smokingStatus: String,
        snsActivityLevel: String,
        imageUrl: String,
        contacts: List<Contact>
    ): MyProfileBasic {
        val uploadedImageUrl = if (UriScheme.isLocalUri(imageUrl)) {
            imageResizer.resizeImage(imageUrl).use { imageInputStream ->
                profileDataSource.uploadProfileImage(imageInputStream)
            }
        } else imageUrl

        return profileDataSource.updateMyProfileBasic(
            description = description,
            nickname = nickname,
            birthdate = birthdate,
            height = height,
            weight = weight,
            location = location,
            job = job,
            smokingStatus = smokingStatus,
            snsActivityLevel = snsActivityLevel,
            imageUrl = uploadedImageUrl,
            contacts = contacts
        ).toDomain()
    }

    override suspend fun updateAiSummary(profileTalkId: Int, summary: String) {
        profileDataSource.updateAiSummary(
            profileTalkId = profileTalkId,
            summary = summary,
        )

        val oldValueTalks = localProfileDataSource.myValueTalks.firstOrNull() ?: emptyList()
        val newValueTalks = oldValueTalks.map { valueTalk ->
            if (valueTalk.id == profileTalkId) valueTalk.copy(summary = summary)
            else valueTalk
        }

        localProfileDataSource.setMyValueTalks(newValueTalks)
    }

    override suspend fun checkNickname(nickname: String): Boolean =
        profileDataSource.checkNickname(nickname)

    override suspend fun uploadProfile(
        birthdate: String,
        description: String,
        height: Int,
        weight: Int,
        imageUrl: String,
        job: String,
        location: String,
        nickname: String,
        smokingStatus: String,
        snsActivityLevel: String,
        contacts: List<Contact>,
        valuePicks: List<ValuePickAnswer>,
        valueTalks: List<ValueTalkAnswer>
    ) {
        val uploadedImageUrl = if (UriScheme.isLocalUri(imageUrl)) {
            imageResizer.resizeImage(imageUrl).use { imageInputStream ->
                profileDataSource.uploadProfileImage(imageInputStream)
            }
        } else imageUrl

        val response = profileDataSource.uploadProfile(
            birthdate = birthdate,
            description = description,
            height = height,
            weight = weight,
            imageUrl = uploadedImageUrl,
            job = job,
            location = location,
            nickname = nickname,
            smokingStatus = smokingStatus,
            snsActivityLevel = snsActivityLevel,
            contacts = contacts,
            valuePicks = valuePicks,
            valueTalks = valueTalks
        )

        coroutineScope {
            val accessTokenJob = launch {
                response.accessToken?.let { localTokenDataSource.setAccessToken(it) }
            }
            val refreshTokenJob = launch {
                response.refreshToken?.let { localTokenDataSource.setRefreshToken(it) }
            }
            val userRoleJob = launch {
                response.role?.let { localUserDataSource.setUserRole(it) }
            }

            accessTokenJob.join()
            refreshTokenJob.join()
            userRoleJob.join()
        }
    }

    override suspend fun updateProfile(
        birthdate: String,
        description: String,
        height: Int,
        weight: Int,
        imageUrl: String,
        job: String,
        location: String,
        nickname: String,
        smokingStatus: String,
        snsActivityLevel: String,
        contacts: List<Contact>,
        valuePicks: List<ValuePickAnswer>,
        valueTalks: List<ValueTalkAnswer>
    ) {
        val uploadedImageUrl = if (UriScheme.isLocalUri(imageUrl)) {
            imageResizer.resizeImage(imageUrl).use { imageInputStream ->
                profileDataSource.uploadProfileImage(imageInputStream)
            }
        } else imageUrl

        profileDataSource.updateProfile(
            birthdate = birthdate,
            description = description,
            height = height,
            weight = weight,
            imageUrl = uploadedImageUrl,
            job = job,
            location = location,
            nickname = nickname,
            smokingStatus = smokingStatus,
            snsActivityLevel = snsActivityLevel,
            contacts = contacts,
            valuePicks = valuePicks,
            valueTalks = valueTalks
        )
    }

    override suspend fun clearMyProfile() {
        localProfileDataSource.clearMyProfile()
    }

    override suspend fun connectSSE() = sseClient.connect()
    override suspend fun disconnectSSE() {
        profileDataSource.disconnectSSE()
        sseClient.disconnect()
    }
}
