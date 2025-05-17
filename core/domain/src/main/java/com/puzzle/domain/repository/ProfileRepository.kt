package com.puzzle.domain.repository

import com.puzzle.domain.model.profile.AiSummary
import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.MyProfileBasic
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.model.profile.ValuePickAnswer
import com.puzzle.domain.model.profile.ValuePickQuestion
import com.puzzle.domain.model.profile.ValueTalkAnswer
import com.puzzle.domain.model.profile.ValueTalkQuestion
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    val aiSummary: Flow<AiSummary>
    suspend fun getValuePickQuestions(): Result<List<ValuePickQuestion>>
    suspend fun loadValuePickQuestions(): Result<List<ValuePickQuestion>>
    suspend fun loadValueTalkQuestions(): Result<List<ValueTalkQuestion>>
    suspend fun getValueTalkQuestions(): Result<List<ValueTalkQuestion>>
    suspend fun loadMyProfileBasic(): Result<MyProfileBasic>
    suspend fun getMyValueTalks(): Result<List<MyValueTalk>>
    suspend fun getMyValuePicks(): Result<List<MyValuePick>>

    suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): Result<List<MyValueTalk>>
    suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): Result<List<MyValuePick>>
    suspend fun updateMyProfileBasic(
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
        contacts: List<Contact>,
    ): Result<MyProfileBasic>

    suspend fun updateAiSummary(profileTalkId: Int, summary: String): Result<Unit>

    suspend fun checkNickname(nickname: String): Result<Boolean>
    suspend fun uploadProfile(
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
        valueTalks: List<ValueTalkAnswer>,
    ): Result<Unit>

    suspend fun updateProfile(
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
    ): Result<Unit>

    suspend fun connectSSE(): Result<Unit>
    suspend fun disconnectSSE(): Result<Unit>
}
