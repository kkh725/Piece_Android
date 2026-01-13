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
    suspend fun getValuePickQuestions(): List<ValuePickQuestion>
    suspend fun loadValuePickQuestions(): List<ValuePickQuestion>
    suspend fun loadValueTalkQuestions(): List<ValueTalkQuestion>
    suspend fun getValueTalkQuestions(): List<ValueTalkQuestion>
    suspend fun loadMyProfileBasic(): MyProfileBasic
    suspend fun getMyValueTalks(): List<MyValueTalk>
    suspend fun getMyValuePicks(): List<MyValuePick>

    suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): List<MyValueTalk>
    suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): List<MyValuePick>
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
    ): MyProfileBasic

    suspend fun updateAiSummary(profileTalkId: Int, summary: String)

    suspend fun checkNickname(nickname: String): Boolean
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
    )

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
    )

    suspend fun clearMyProfile()

    suspend fun connectSSE()
    suspend fun disconnectSSE()
}
