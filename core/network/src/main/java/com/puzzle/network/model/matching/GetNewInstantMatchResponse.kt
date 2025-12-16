package com.puzzle.network.model.matching

import kotlinx.serialization.Serializable

@Serializable
data class GetNewInstantMatchResponse(
    val matchId : Int
)