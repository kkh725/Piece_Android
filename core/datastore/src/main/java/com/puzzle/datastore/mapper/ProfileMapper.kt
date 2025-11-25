package com.puzzle.datastore.mapper

import com.puzzle.datastore.proto.ProfileData
import com.puzzle.datastore.proto.ProtoAnswerOption
import com.puzzle.datastore.proto.ProtoMyValuePick
import com.puzzle.datastore.proto.ProtoMyValueTalk
import com.puzzle.datastore.proto.ProtoValuePickQuestion
import com.puzzle.datastore.proto.ProtoValueTalkQuestion
import com.puzzle.domain.model.profile.*

internal fun AnswerOption.toProto(): ProtoAnswerOption = ProtoAnswerOption.newBuilder()
    .setNumber(number)
    .setContent(content)
    .build()

internal fun ProtoAnswerOption.toDomain(): AnswerOption = AnswerOption(
    number = number,
    content = content
)

internal fun ValuePickQuestion.toProto(): ProtoValuePickQuestion = ProtoValuePickQuestion.newBuilder()
    .setId(id)
    .setCategory(category)
    .setQuestion(question)
    .addAllAnswerOptions(answerOptions.map { it.toProto() })
    .build()

internal fun ProtoValuePickQuestion.toDomain(): ValuePickQuestion = ValuePickQuestion(
    id = id,
    category = category,
    question = question,
    answerOptions = answerOptionsList.map { it.toDomain() }
)

internal fun MyValuePick.toProto(): ProtoMyValuePick = ProtoMyValuePick.newBuilder()
    .setId(id)
    .setQuestionId(questionId)
    .setCategory(category)
    .setQuestion(question)
    .addAllAnswerOptions(answerOptions.map { it.toProto() })
    .setSelectedAnswer(selectedAnswer)
    .build()

internal fun ProtoMyValuePick.toDomain(): MyValuePick = MyValuePick(
    id = id,
    questionId = questionId,
    category = category,
    question = question,
    answerOptions = answerOptionsList.map { it.toDomain() },
    selectedAnswer = selectedAnswer
)

internal fun ValueTalkQuestion.toProto(): ProtoValueTalkQuestion = ProtoValueTalkQuestion.newBuilder()
    .setId(id)
    .setCategory(category)
    .setTitle(title)
    .setPlaceholder(placeholder)
    .addAllGuides(guides)
    .build()

internal fun ProtoValueTalkQuestion.toDomain(): ValueTalkQuestion = ValueTalkQuestion(
    id = id,
    category = category,
    title = title,
    placeholder = placeholder,
    guides = guidesList
)

internal fun MyValueTalk.toProto(): ProtoMyValueTalk = ProtoMyValueTalk.newBuilder()
    .setId(id)
    .setQuestionId(questionId)
    .setCategory(category)
    .setTitle(title)
    .setAnswer(answer)
    .setSummary(summary)
    .addAllGuides(guides)
    .setPlaceholder(placeholder)
    .build()

internal fun ProtoMyValueTalk.toDomain(): MyValueTalk = MyValueTalk(
    id = id,
    questionId = questionId,
    category = category,
    title = title,
    answer = answer,
    summary = summary,
    guides = guidesList,
    placeholder = placeholder
)

internal fun ProfileData.toMyValuePicks(): List<MyValuePick>? =
    if (myValuePicksList.isEmpty()) null else myValuePicksList.map { it.toDomain() }

internal fun ProfileData.toMyValueTalks(): List<MyValueTalk>? =
    if (myValueTalksList.isEmpty()) null else myValueTalksList.map { it.toDomain() }

internal fun ProfileData.toValuePickQuestions(): List<ValuePickQuestion>? =
    if (valuePickQuestionsList.isEmpty()) null else valuePickQuestionsList.map { it.toDomain() }

internal fun ProfileData.toValueTalkQuestions(): List<ValueTalkQuestion>? =
    if (valueTalkQuestionsList.isEmpty()) null else valueTalkQuestionsList.map { it.toDomain() }