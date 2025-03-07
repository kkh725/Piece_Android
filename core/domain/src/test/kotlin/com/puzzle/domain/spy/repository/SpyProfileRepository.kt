package com.puzzle.domain.spy.repository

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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class SpyProfileRepository : ProfileRepository {
    private var localValuePickQuestions: List<ValuePickQuestion>? = null
    private var localValueTalkQuestions: List<ValueTalkQuestion>? = null
    private var localMyProfileBasic: MyProfileBasic? = null
    private var localMyValueTalks: List<MyValueTalk>? = null
    private var localMyValuePicks: List<MyValuePick>? = null

    private var remoteValuePickQuestions: List<ValuePickQuestion>? = null
    private var remoteValueTalkQuestions: List<ValueTalkQuestion>? = null
    private var remoteMyProfileBasic: MyProfileBasic? = null
    private var remoteMyValueTalks: List<MyValueTalk>? = null
    private var remoteMyValuePicks: List<MyValuePick>? = null

    internal var loadValuePickQuestionsCallCount = 0
        private set

    internal var loadValueTalkQuestionsCallCount = 0
        private set

    internal var loadMyProfileBasicCallCount = 0
        private set

    internal var loadMyValueTalksCallCount = 0
        private set

    internal var loadMyValuePicksCallCount = 0
        private set

    internal fun setLocalMyProfileBasic(profileBasic: MyProfileBasic) {
        localMyProfileBasic = profileBasic
    }

    internal fun setLocalMyValueTalks(valueTalks: List<MyValueTalk>) {
        localMyValueTalks = valueTalks
    }

    internal fun setLocalMyValuePicks(valuePicks: List<MyValuePick>) {
        localMyValuePicks = valuePicks
    }

    internal fun setLocalValuePickQuestions(valuePickQuestions: List<ValuePickQuestion>) {
        localValuePickQuestions = valuePickQuestions
    }

    internal fun setLocalValueTalkQuestions(valueTalkQuestions: List<ValueTalkQuestion>) {
        localValueTalkQuestions = valueTalkQuestions
    }

    internal fun setRemoteMyProfileBasic(profileBasic: MyProfileBasic) {
        remoteMyProfileBasic = profileBasic
    }

    internal fun setRemoteMyValueTalks(valueTalks: List<MyValueTalk>) {
        remoteMyValueTalks = valueTalks
    }

    internal fun setRemoteMyValuePicks(valuePicks: List<MyValuePick>) {
        remoteMyValuePicks = valuePicks
    }

    internal fun setRemoteValuePickQuestions(valuePickQuestions: List<ValuePickQuestion>) {
        remoteValuePickQuestions = valuePickQuestions
    }

    internal fun setRemoteValueTalkQuestions(valueTalkQuestions: List<ValueTalkQuestion>) {
        remoteValueTalkQuestions = valueTalkQuestions
    }

    override val aiSummary: Flow<AiSummary>
        get() = emptyFlow()

    override suspend fun loadValuePickQuestions(): Result<Unit> {
        loadValuePickQuestionsCallCount++
        localValuePickQuestions = remoteValuePickQuestions
        return Result.success(Unit)
    }

    override suspend fun retrieveValuePickQuestion(): List<ValuePickQuestion>? =
        localValuePickQuestions

    override suspend fun loadValueTalkQuestions(): Result<Unit> {
        loadValueTalkQuestionsCallCount++
        localValueTalkQuestions = remoteValueTalkQuestions
        return Result.success(Unit)
    }

    override suspend fun retrieveValueTalkQuestion(): List<ValueTalkQuestion>? =
        localValueTalkQuestions

    override suspend fun loadMyProfileBasic(): Result<Unit> {
        loadMyProfileBasicCallCount++
        localMyProfileBasic = remoteMyProfileBasic
        return Result.success(Unit)
    }

    override suspend fun retrieveMyProfileBasic(): MyProfileBasic? = localMyProfileBasic

    override suspend fun loadMyValueTalks(): Result<Unit> {
        loadMyValueTalksCallCount++
        localMyValueTalks = remoteMyValueTalks
        return Result.success(Unit)
    }

    override suspend fun retrieveMyValueTalks(): List<MyValueTalk>? = localMyValueTalks

    override suspend fun loadMyValuePicks(): Result<Unit> {
        loadMyValuePicksCallCount++
        localMyValuePicks = remoteMyValuePicks
        return Result.success(Unit)
    }

    override suspend fun retrieveMyValuePicks(): List<MyValuePick>? = localMyValuePicks

    override suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): Result<List<MyValueTalk>> {
        TODO("Not yet implemented")
    }

    override suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): Result<List<MyValuePick>> {
        TODO("Not yet implemented")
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
    ): Result<MyProfileBasic> {
        TODO("Not yet implemented")
    }

    override suspend fun updateAiSummary(profileTalkId: Int, summary: String): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun checkNickname(nickname: String): Result<Boolean> {
        TODO("Not yet implemented")
    }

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
    ): Result<Unit> {
        TODO("Not yet implemented")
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
    ): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun connectSSE(): Result<Unit> {
        TODO("Not yet implemented")
    }

    override suspend fun disconnectSSE(): Result<Unit> {
        TODO("Not yet implemented")
    }
}
