package com.puzzle.data.source.profile

import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.MyValuePick
import com.puzzle.domain.model.profile.MyValueTalk
import com.puzzle.domain.model.profile.ValuePickAnswer
import com.puzzle.domain.model.profile.ValueTalkAnswer
import com.puzzle.network.model.profile.ContactResponse
import com.puzzle.network.model.profile.GetMyProfileBasicResponse
import com.puzzle.network.model.profile.GetMyValuePicksResponse
import com.puzzle.network.model.profile.GetMyValueTalksResponse
import com.puzzle.network.model.profile.LoadValuePickQuestionsResponse
import com.puzzle.network.model.profile.LoadValueTalkQuestionsResponse
import com.puzzle.network.model.profile.MyValuePickResponse
import com.puzzle.network.model.profile.MyValueTalkResponse
import com.puzzle.network.model.profile.UploadProfileResponse
import com.puzzle.network.model.profile.ValuePickAnswerResponse
import com.puzzle.network.model.profile.ValuePickResponse
import com.puzzle.network.model.profile.ValueTalkResponse
import com.puzzle.network.source.profile.ProfileDataSource
import java.io.InputStream

class FakeProfileDataSource : ProfileDataSource {

    private var myValuePicks = listOf<MyValuePickResponse>()
    private var myValueTalks = listOf<MyValueTalkResponse>()
    private var valuePicks = listOf<ValuePickResponse>()
    private var valueTalks = listOf<ValueTalkResponse>()

    internal var getMyValuePicksCallCount = 0
    internal var getMyValueTalksCallCount = 0

    internal var loadValuePickQuestionsCallCount = 0
    internal var loadValueTalkQuestionsCallCount = 0

    internal fun setMyValuePicks(picks: List<MyValuePickResponse>) {
        myValuePicks = picks
    }

    internal fun setMyValueTalks(talks: List<MyValueTalkResponse>) {
        myValueTalks = talks
    }
    internal fun setValuePicks(picks: List<ValuePickResponse>) {
        valuePicks = picks
    }

    internal fun setValueTalks(talks: List<ValueTalkResponse>) {
        valueTalks = talks
    }

    override suspend fun getMyValuePicks(): GetMyValuePicksResponse {
        getMyValuePicksCallCount++
        return GetMyValuePicksResponse(responses = myValuePicks)
    }

    override suspend fun getMyValueTalks(): GetMyValueTalksResponse {
        getMyValueTalksCallCount++
        return GetMyValueTalksResponse(responses = myValueTalks)
    }

    override suspend fun loadValuePickQuestions(): LoadValuePickQuestionsResponse {
        loadValuePickQuestionsCallCount++
        return LoadValuePickQuestionsResponse(responses = valuePicks)
    }

    override suspend fun loadValueTalkQuestions(): LoadValueTalkQuestionsResponse {
        loadValueTalkQuestionsCallCount++
        return LoadValueTalkQuestionsResponse(responses = valueTalks)
    }

    override suspend fun updateMyValueTalks(valueTalks: List<MyValueTalk>): GetMyValueTalksResponse {
        val responses = valueTalks.map { valueTalk ->
            MyValueTalkResponse(
                id = valueTalk.id,
                questionId = valueTalk.questionId,
                title = valueTalk.title,
                category = valueTalk.category,
                answer = valueTalk.answer,
                summary = valueTalk.summary,
                placeholder = valueTalk.placeholder,
                guides = valueTalk.guides,
            )
        }

        return GetMyValueTalksResponse(responses = responses)
    }

    override suspend fun updateMyValuePicks(valuePicks: List<MyValuePick>): GetMyValuePicksResponse {
        val responses = valuePicks.map { valuePick ->
            MyValuePickResponse(
                id = valuePick.id,
                questionId = valuePick.questionId,
                category = valuePick.category,
                question = valuePick.question,
                answerOptions = valuePick.answerOptions.map {
                    ValuePickAnswerResponse(
                        number = it.number,
                        content = it.content,
                    )
                },
                selectedAnswer = valuePick.selectedAnswer
            )
        }

        return GetMyValuePicksResponse(responses = responses)
    }

    override suspend fun updateAiSummary(profileTalkId: Int, summary: String) {}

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
    ): GetMyProfileBasicResponse {
        val response = GetMyProfileBasicResponse(
            description = description,
            nickname = nickname,
            age = null,
            birthdate = birthdate,
            height = height,
            weight = weight,
            location = location,
            job = job,
            smokingStatus = smokingStatus,
            snsActivityLevel = snsActivityLevel,
            imageUrl = imageUrl,
            pendingImageUrl = null,
            contacts = contacts.map { contact ->
                ContactResponse(
                    type = contact.type.name,
                    value = contact.content
                )
            }
        )

        return response
    }

    override suspend fun checkNickname(nickname: String):Boolean = true

    override suspend fun uploadProfileImage(imageInputStream: InputStream): String = ""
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
    ): UploadProfileResponse = UploadProfileResponse(
        role = "PENDING",
        accessToken = "accessToken",
        refreshToken = "refreshToken",
    )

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
    ) {}

    override suspend fun disconnectSSE() {}
    override suspend fun getMyProfileBasic(): GetMyProfileBasicResponse = throw NotImplementedError()

    companion object {
        val DUMMY_MY_VALUE_TALK_RESPONSE = MyValueTalkResponse(
            id = 1,
            questionId = 1,
            title = "ㅂㅈㄷㄱ",
            category = "ㅂㅈㄷㄱ",
            answer = "ㅂㅈㄷㄱ",
            summary = "ㅂㅈㄷㄱ",
            guides = emptyList(),
            placeholder = "ㅂㅈㄷㄱ"

        )

        val DUMMY_MY_VALUE_PICK_RESPONSE = MyValuePickResponse(
            id = 1,
            questionId = 1,
            category = "ㅁㄴㅇㄹ",
            question = "ㅁㄴㅇㄹ",
            answerOptions = emptyList(),
            selectedAnswer = 1
        )
        val DUMMY_VALUE_TALK_RESPONSE = ValueTalkResponse(
            id = 1,
            category = "ㅁㄴㅇㄹ",
            title = "ㅁㄴㅇㄹ",
            placeholder = "ㅁㄴㅇㄹ",
            guides = emptyList()
        )

        val DUMMY_VALUE_PICK_RESPONSE = ValuePickResponse(
            id = 1,
            category = "ㅋㅌㅊㅍ",
            question = "ㅋㅌㅊㅍ",
            answers = emptyList()
        )
    }
}
