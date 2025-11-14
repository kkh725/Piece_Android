package com.puzzle.network.model.user

import com.puzzle.domain.model.user.UserPuzzle
import com.puzzle.network.model.UNKNOWN_INT
import kotlinx.serialization.Serializable

@Serializable
data class GetUserPuzzleResponse (
    val puzzleCount: Int?
) {
    fun toDomain() = UserPuzzle(
        count = puzzleCount ?: UNKNOWN_INT
    )
}