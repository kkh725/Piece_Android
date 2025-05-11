package com.puzzle.domain.model.profile

data class MyProfileBasic(
    val description: String,
    val nickname: String,
    val age: Int,
    val birthdate: String,
    val height: Int,
    val weight: Int,
    val location: String,
    val job: String,
    val smokingStatus: String,
    val snsActivityLevel: String,
    val imageUrl: String,
    val pendingImageUrl: String?,
    val contacts: List<Contact>,
) {
    fun isSmoke(): Boolean = smokingStatus == SMOKE
    fun isSnsActive(): Boolean = snsActivityLevel == SNS_ACTIVITY

    private companion object {
        const val SMOKE = "흡연"
        const val SNS_ACTIVITY = "활동"
    }
}

data class MyValuePick(
    val id: Int,
    val questionId: Int,
    val category: String,
    val question: String,
    val answerOptions: List<AnswerOption>,
    val selectedAnswer: Int,
)

data class MyValueTalk(
    val id: Int,
    val questionId: Int,
    val category: String,
    val title: String,
    val answer: String,
    val summary: String,
    val guides: List<String>,
    val placeholder: String,
)
