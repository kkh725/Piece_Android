package com.puzzle.network.model.matching

import kotlinx.serialization.Serializable

@Serializable
data class GetCanFreeMatchResponse(
    val canFreeMatch: Boolean
)
