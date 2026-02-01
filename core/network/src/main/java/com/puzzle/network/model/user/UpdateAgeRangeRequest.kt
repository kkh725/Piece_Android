package com.puzzle.network.model.user

import kotlinx.serialization.Serializable

@Serializable
data class UpdateAgeRangeRequest(
    val allowedMinAge: Int,
    val allowedMaxAge: Int,
)