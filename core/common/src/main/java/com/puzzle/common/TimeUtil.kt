package com.puzzle.common

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/**
 * String?을 LocalDateTime으로 변환합니다.
 *
 * - 문자열이 null인 경우, [LocalDateTime.MIN]을 반환합니다.
 * - 잘못된 형식으로 인해 파싱에 실패할 경우, [LocalDateTime.MIN]을 반환합니다.
 */
fun String?.parseDateTime(): LocalDateTime {
    return try {
        this?.let { LocalDateTime.parse(it) } ?: LocalDateTime.MIN
    } catch (e: DateTimeParseException) {
        LocalDateTime.MIN
    }
}

fun String.toBirthDate(): String {
    require(this.isValidBirthDateFormat()) { "잘못된 날짜 형식입니다. YYYYMMDD 형식이어야 하는데, 입력된 값은 $this 입니다." }

    return replace(
        "^(\\d{4})(\\d{2})(\\d{2})$".toRegex(),
        "$1-$2-$3"
    )
}

fun String.isValidBirthDateFormat(): Boolean {
    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
        LocalDate.parse(this, formatter)
        true
    } catch (e: DateTimeParseException) {
        false
    }
}

/**
 * LocalDateTime을 "YYYY년 MM월 DD일 HH:mm" 형식의 문자열로 변환합니다.
 */
fun LocalDateTime.toBlockSyncFormattedTime(): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH:mm")
    return this.format(formatter)
}

/**
 * YYYY-MM-DD형식의 문자열을 "YYYYMMDD" 형식의 문자열로 변환합니다.
 */
fun String.toCompactDateString(): String {
    return this.replace("-", "")
}

/**
 * 가장 가까운 이후의 오후 10시까지 남은 초를 구합니다.
 */
fun getRemainingTimeInSec(): Long {
    val zoneId = ZoneId.of(SEOUL_TIME_ZONE)
    val now = LocalDateTime.now(zoneId)
    val today10PM = now.withHour(22).withMinute(0).withSecond(0).withNano(0)
    val targetTime = if (now.isBefore(today10PM)) today10PM else today10PM.plusDays(1)
    return Duration.between(now, targetTime).seconds
}

fun formatTimeToHourMinuteSecond(totalSeconds: Long): String {
    val hours = totalSeconds / HOUR_IN_SECOND
    val minutes = (totalSeconds % HOUR_IN_SECOND) / MINUTE_IN_SECOND
    val seconds = totalSeconds % MINUTE_IN_SECOND
    return String.format(Locale.KOREA, " %02d:%02d:%02d ", hours, minutes, seconds)
}

fun formatTimeToMinuteSecond(totalSeconds: Long): String {
    val minutes = totalSeconds / MINUTE_IN_SECOND
    val seconds = totalSeconds % MINUTE_IN_SECOND
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}

const val SECOND_IN_MILLIS: Long = 1000L
const val HOUR_IN_SECOND = 3600
const val MINUTE_IN_SECOND = 60
const val SEOUL_TIME_ZONE = "Asia/Seoul"
