package com.puzzle.common

import java.time.Clock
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

/** yyyyMMdd 포맷인지 확인.*/
fun String.isValidBirthDateFormat(): Boolean {
    return try {
        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
        LocalDate.parse(this, formatter)
        true
    } catch (e: DateTimeParseException) {
        false
    }
}

/** yyyy-mm-dd -> yy 년생 ex) 1998 -> 98 */
fun String.toBirthYear(): String =
    takeIf { length >= 4 }
        ?.take(4)
        ?.takeLast(2) ?: "00"

/**
 * LocalDateTime을 "YYYY년 MM월 DD일 HH:mm" 형식의 문자열로 변환합니다.
 */
fun LocalDateTime.toBlockSyncFormattedTime(): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH:mm")
    return this.format(formatter)
}

/** YYYY-MM-DD형식의 문자열을 "YYYYMMDD" 형식의 문자열로 변환합니다 */
fun String.toCompactDateString(): String {
    return this.replace("-", "")
}

/** 가장 가까운 이후의 오후 10시까지 남은 초를 구합니다 */
fun getRemainingTimeInSec(): Long {
    val zoneId = ZoneId.of(SEOUL_TIME_ZONE)
    val now = LocalDateTime.now(zoneId)
    val today10PM = now.withHour(22).withMinute(0).withSecond(0).withNano(0)
    val targetTime = if (now.isBefore(today10PM)) today10PM else today10PM.plusDays(1)
    return Duration.between(now, targetTime).seconds
}

/**
 * 주어진 과거 시각("yyyy.MM.dd.HH.mm.ss")으로부터
 * 24시간이 지날 때까지 남은 초를 계산합니다.
 */
fun getRemainingTimeUntil24Hours(pastDateTimeString: String): Long {
    val zoneId = ZoneId.of(SEOUL_TIME_ZONE)
    val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")

    val pastDateTime = LocalDateTime.parse(pastDateTimeString, formatter)
    val targetTime = pastDateTime.plusHours(24)
    val now = LocalDateTime.now(zoneId)

    val remainingSeconds = Duration.between(now, targetTime).seconds
    return if (remainingSeconds > 0) remainingSeconds else 0L // 0 이하일 경우 0으로 처리
}

/**
 * 입력 형식: 항상 "2025-11-09T13:50:53.633789"
 * 출력 형식: "yyyy.MM.dd.HH.mm.ss" 로 변환
 */
fun formatIsoToDate(isoString: String): String {
    val inputFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    val outputFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")
    val dateTime = LocalDateTime.parse(isoString, inputFormatter)

    return dateTime.format(outputFormatter)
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

// 한국 시간 기준 22시 전이면 어제, 후면 오늘
fun getResetDateString(
    clock: Clock = Clock.system(ZoneId.of(SEOUL_TIME_ZONE))
): String {
    val now = LocalDateTime.now(clock)

    val standardDate =
        if (now.hour < DAILY_RESET_HOUR) now.minusDays(1) else now

    return standardDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
}

/** "yyyy.MM.dd.HH.mm.ss" 형식의 날짜 문자열로부터 24시간이 지났는지 확인 */
fun String.isOver24Hours(): Boolean {
    return runCatching {
        val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")
        val parsedDateTime = LocalDateTime.parse(this, formatter)
        val now = LocalDateTime.now(ZoneId.of(SEOUL_TIME_ZONE))

        val hoursSince = Duration.between(parsedDateTime, now).toHours()
        hoursSince >= 24
    }.getOrElse {
        false // 파싱 실패, 타임존 문제, 포맷 불일치 등
    }
}

const val DAILY_RESET_HOUR = 22

const val SECOND_IN_MILLIS: Long = 1000L

const val HOUR_IN_SECOND = 3600
const val MINUTE_IN_SECOND = 60
const val SEOUL_TIME_ZONE = "Asia/Seoul"
