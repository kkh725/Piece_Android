package com.puzzle.alarm.contract

import com.airbnb.mvrx.MavericksState
import com.puzzle.designsystem.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class AlarmState(
    val itemStates: List<ItemState> = emptyList(),
) : MavericksState {

    data class ItemState(
        val type: Type,
        val isChecked: Boolean = false,
        private val _arrivedTime: Long = System.currentTimeMillis(),
    ) {
        val arrivedTime: String = formatArrivedTime(_arrivedTime)

        private fun formatArrivedTime(timestamp: Long): String {
            val dateTime = Instant.ofEpochMilli(timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()

            val formatter = DateTimeFormatter.ofPattern("yyyy. MM. dd. HH:mm")
            return dateTime.format(formatter)
        }
    }

    enum class Type(
        val imageId: Int,
        val titleId: Int,
        val contentId: Int
    ) {
        PROFILE_APPROVED(
            imageId = R.drawable.ic_approve,
            titleId = R.string.alarm_profile_approved_title,
            contentId = R.string.alarm_profile_approved_content,
        ),
        PROFILE_REJECTED(
            imageId = R.drawable.ic_rebellion,
            titleId = R.string.alarm_profile_rejected_title,
            contentId = R.string.alarm_profile_rejected_content,
        ),
        MATCH_NEW(
            imageId = R.drawable.ic_basic,
            titleId = R.string.alarm_matching_new_title,
            contentId = R.string.alarm_matching_new_content,
        ),
        MATCH_ACCEPTED(
            imageId = R.drawable.ic_basic,
            titleId = R.string.alarm_matching_accepted_title,
            contentId = R.string.alarm_matching_accepted_content,
        ),
        MATCH_SUCCESS(
            imageId = R.drawable.ic_matching_success,
            titleId = R.string.alarm_matching_success_title,
            contentId = R.string.alarm_matching_success_content,
        ),
    }
}
