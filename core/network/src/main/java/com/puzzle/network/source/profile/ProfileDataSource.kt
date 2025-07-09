package com.puzzle.network.source.profile

import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.model.profile.ValuePickAnswer
import com.puzzle.domain.model.profile.ValueTalkAnswer
import com.puzzle.network.model.profile.GetMyProfileBasicResponse
import com.puzzle.network.model.profile.GetMyValuePicksResponse
import com.puzzle.network.model.profile.GetMyValueTalksResponse
import com.puzzle.network.model.profile.LoadValuePickQuestionsResponse
import com.puzzle.network.model.profile.LoadValueTalkQuestionsResponse
import com.puzzle.network.model.profile.UploadProfileResponse
import java.io.InputStream

interface ProfileDataSource {
    suspend fun loadValuePickQuestions(): LoadValuePickQuestionsResponse
    suspend fun loadValueTalkQuestions(): LoadValueTalkQuestionsResponse

    suspend fun getMyProfileBasic():GetMyProfileBasicResponse
    suspend fun getMyValueTalks(): GetMyValueTalksResponse
    suspend fun getMyValuePicks(): GetMyValuePicksResponse

    suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): GetMyValueTalksResponse
    suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): GetMyValuePicksResponse
    suspend fun updateAiSummary(
        profileTalkId: Int,
        summary: String
    )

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
    ): GetMyProfileBasicResponse

    suspend fun checkNickname(nickname: String): Boolean

    suspend fun uploadProfileImage(imageInputStream: InputStream):String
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
    ): UploadProfileResponse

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
        valueTalks: List<ValueTalkAnswer>,
    )

    suspend fun disconnectSSE()
}
