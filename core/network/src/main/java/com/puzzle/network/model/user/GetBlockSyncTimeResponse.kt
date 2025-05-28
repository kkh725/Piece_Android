package com.puzzle.network.model.user

import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

@Serializable
data class GetBlockSyncTimeResponse(
    val syncTime: String?,
) {
    fun toDomain(): LocalDateTime = syncTime
        ?.let { OffsetDateTime.parse(it, DateTimeFormatter.ISO_OFFSET_DATE_TIME) }
        ?.toLocalDateTime()
        ?: LocalDateTime.MIN
}
