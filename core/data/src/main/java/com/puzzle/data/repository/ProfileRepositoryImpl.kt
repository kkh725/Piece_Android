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

    override suspend fun getValuePickQuestions(): Result<List<ValuePickQuestion>> =
        suspendRunCatching {
            val localValuePickQuestions = localProfileDataSource.valuePickQuestions.firstOrNull()
            localValuePickQuestions ?: loadValuePickQuestions().getOrThrow()
        }

    override suspend fun getValueTalkQuestions(): Result<List<ValueTalkQuestion>> =
        suspendRunCatching {
            val localValueTalkQuestions = localProfileDataSource.valueTalkQuestions.firstOrNull()
            localValueTalkQuestions ?: loadValueTalkQuestions().getOrThrow()
        }

    override suspend fun getMyProfileBasic(): Result<MyProfileBasic> = suspendRunCatching {
        val localMyProfileBasic = localProfileDataSource.myProfileBasic.firstOrNull()
        localMyProfileBasic ?: loadMyProfileBasic().getOrThrow()
    }

    override suspend fun getMyValueTalks(): Result<List<MyValueTalk>> = suspendRunCatching {
        val localMyValueTalks = localProfileDataSource.myValueTalks.firstOrNull()
        localMyValueTalks ?: loadMyValueTalks().getOrThrow()
    }

    override suspend fun getMyValuePicks(): Result<List<MyValuePick>> = suspendRunCatching {
        val localMyValuePicks = localProfileDataSource.myValuePicks.firstOrNull()
        localMyValuePicks ?: loadMyValuePicks().getOrThrow()
    }

    override suspend fun loadValuePickQuestions(): Result<List<ValuePickQuestion>> =
        suspendRunCatching {
            val valuePickQuestions = profileDataSource.loadValuePickQuestions()
                .getOrThrow()
                .toDomain()
                .filter { it.id != UNKNOWN_INT }

            localProfileDataSource.setValuePickQuestions(valuePickQuestions)
            valuePickQuestions
        }

    override suspend fun loadValueTalkQuestions(): Result<List<ValueTalkQuestion>> =
        suspendRunCatching {
            val valueTalkQuestions = profileDataSource.loadValueTalkQuestions()
                .getOrThrow()
                .toDomain()
                .filter { it.id != UNKNOWN_INT }

            localProfileDataSource.setValueTalkQuestions(valueTalkQuestions)
            valueTalkQuestions
        }

    private suspend fun loadMyValueTalks(): Result<List<MyValueTalk>> = suspendRunCatching {
        val valueTalks = profileDataSource.getMyValueTalks().getOrThrow().toDomain()

        localProfileDataSource.setMyValueTalks(valueTalks)
        valueTalks
    }

    private suspend fun loadMyValuePicks(): Result<List<MyValuePick>> = suspendRunCatching {
        val valuePicks = profileDataSource.getMyValuePicks().getOrThrow().toDomain()

        localProfileDataSource.setMyValuePicks(valuePicks)
        valuePicks
    }

    private suspend fun loadMyProfileBasic(): Result<MyProfileBasic> = suspendRunCatching {
        val profileBasic = profileDataSource.getMyProfileBasic().getOrThrow().toDomain()

        localProfileDataSource.setMyProfileBasic(profileBasic)
        profileBasic
    }

    override suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): Result<List<MyValueTalk>> =
        suspendRunCatching {
            val updatedValueTalks =
                profileDataSource.updateMyValueTalks(valueTalks).getOrThrow().toDomain()

            localProfileDataSource.setMyValueTalks(updatedValueTalks)
            updatedValueTalks
        }

    override suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): Result<List<MyValuePick>> =
        suspendRunCatching {
            val updatedValuePicks =
                profileDataSource.updateMyValuePicks(valuePicks).getOrThrow().toDomain()

            localProfileDataSource.setMyValuePicks(updatedValuePicks)
            updatedValuePicks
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
    ): Result<MyProfileBasic> = suspendRunCatching {
        val uploadedImageUrl = if (UriScheme.isLocalUri(imageUrl)) {
            imageResizer.resizeImage(imageUrl).use { imageInputStream ->
                profileDataSource.uploadProfileImage(imageInputStream).getOrThrow()
            }
        } else imageUrl

        val updatedProfileBasic = profileDataSource.updateMyProfileBasic(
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
        ).getOrThrow().toDomain()

        localProfileDataSource.setMyProfileBasic(updatedProfileBasic)
        updatedProfileBasic
    }

    override suspend fun updateAiSummary(profileTalkId: Int, summary: String): Result<Unit> =
        suspendRunCatching {
            profileDataSource.updateAiSummary(
                profileTalkId = profileTalkId,
                summary = summary,
            ).onSuccess {
                val oldValueTalks = localProfileDataSource.myValueTalks.firstOrNull() ?: emptyList()
                val newValueTalks = oldValueTalks.map { valueTalk ->
                    if (valueTalk.id == profileTalkId) valueTalk.copy(summary = summary)
                    else valueTalk
                }

                localProfileDataSource.setMyValueTalks(newValueTalks)
            }
        }

    override suspend fun checkNickname(nickname: String): Result<Boolean> =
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
    ): Result<Unit> = suspendRunCatching {
        val uploadedImageUrl = if (UriScheme.isLocalUri(imageUrl)) {
            imageResizer.resizeImage(imageUrl).use { imageInputStream ->
                profileDataSource.uploadProfileImage(imageInputStream).getOrThrow()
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
        ).getOrThrow()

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
    ): Result<Unit> = suspendRunCatching {
        val uploadedImageUrl = if (UriScheme.isLocalUri(imageUrl)) {
            imageResizer.resizeImage(imageUrl).use { imageInputStream ->
                profileDataSource.uploadProfileImage(imageInputStream).getOrThrow()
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
        ).getOrThrow()
    }

    override suspend fun connectSSE(): Result<Unit> = suspendRunCatching { sseClient.connect() }
    override suspend fun disconnectSSE(): Result<Unit> = suspendRunCatching {
        profileDataSource.disconnectSSE().getOrThrow()
        sseClient.disconnect()
    }
}
