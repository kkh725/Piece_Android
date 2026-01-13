package com.puzzle.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class TimeUtilTest {

    @Test
    fun `올바른 형식의 문자열을 DateTime으로 변환할 수 있다`() {
        // given
        val dateTimeString = "2024-06-01T00:00:00"
        val expected = LocalDateTime.parse(dateTimeString)

        // when
        val actual = dateTimeString.parseDateTime()

        // then
        assertEquals(expected, actual)
    }

    @Test
    fun `null 값을 DateTime으로 파싱하려고 할 경우 LocalDateTime_MIN을 반환한다`() {
        // given
        val nullString: String? = null
        val expected = LocalDateTime.MIN

        // when
        val actual = nullString.parseDateTime()

        // then
        assertEquals(expected, actual)
    }

    @Test
    fun `형식에 맞지 않은 문자열을 DateTime으로 파싱하려고 할 경우 LocalDateTime_MIN을 반환한다`() {
        // given
        val invalidString = "invalid-date-format"
        val expected = LocalDateTime.MIN

        // when
        val actual = invalidString.parseDateTime()

        // then
        assertEquals(expected, actual)
    }

    @Test
    fun `유효한 YYYYMMDD 문자열을 YYYY-MM-DD 형식으로 변환한다`() {
        assertEquals("2023-05-15", "20230515".toBirthDate())
        assertEquals("1990-01-01", "19900101".toBirthDate())
        assertEquals("2025-12-31", "20251231".toBirthDate())
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "2023051",    // 7자리 (너무 짧음)
            "202305155",  // 9자리 (너무 김)
            "abcdefgh",   // 숫자가 아님
            "2023/05/15", // 특수문자 포함
            "",           // 빈 문자열
            "2023 0515",  // 공백 포함
            " 20230515 "  // 앞뒤 공백 포함
        ]
    )
    fun `잘못된 형식을 생일 날짜로 변환하려고 할 때 IllegalArgumentException을 발생시킨다`(input: String) {
        assertThrows<IllegalArgumentException> {
            input.toBirthDate()
        }
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "2023051",    // 7자리 (너무 짧음)
            "202305155",  // 9자리 (너무 김)
            "abcdefgh",   // 숫자가 아님
            "2023/05/15", // 특수문자 포함
            "",           // 빈 문자열
            "2023 0515",  // 공백 포함
            " 20230515 "  // 앞뒤 공백 포함
        ]
    )
    fun `잘못된 형식의 생일 날짜는 false를 반환한다`(input: String) {
        assertFalse(input.isValidBirthDateFormat())
    }

    /**
     * 입력 형식: "2025-11-09T13:50:53.633789"
     * 출력 형식: "yyyy.MM.dd.HH.mm.ss" (ISO 형식)
     */
    @Test
    fun `올바른 ISO 형식을 변환할 수 있다`() {
        // given
        val input = "2025-11-09T13:50:53.633789"

        // when
        val result = formatIsoToDate(input)

        // then
        assertEquals("2025.11.09.13.50.53", result)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "2025-11-09 13:50:53",  // 공백
            "2025/11/09T13:50:53",  // 슬래시
            "abcd",                 // 문자열
            "2025-13-40T99:99:99",  // 알맞지 않은 날짜
            "",                     // 빈 문자열
            "   ",                  // 공백만
            "-1999-13-40T99:99:99", // 음수
        ]
    )
    fun `잘못된 형식을 변환하려고 하면 DateTimeParseException이 발생한다`(input: String) {
        assertThrows<DateTimeParseException> {
            formatIsoToDate(input)
        }
    }

    @Test
    fun `이미 24시간이 지난 경우 0을 반환한다`() {
        val fixedNow = LocalDateTime.of(2025, 1, 1, 12, 0, 0)

        val past = fixedNow.minusHours(30) // 30시간 전
        val pastString = past.format(DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss"))

        val result = getRemainingTimeUntil24Hours(pastString)

        assertEquals(0L, result)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "2025-11-09 13:50:53",  // 공백
            "2025/11/09T13:50:53",  // 슬래시
            "abcd",                 // 문자열
            "2025-13-40T99:99:99",  // 알맞지 않은 날짜
            "",                     // 빈 문자열
            "   ",                  // 공백만
            "-1999-13-40T99:99:99", // 음수
        ]
    )
    fun `잘못된 형식을 넣으면 DateTimeParseException을 발생시킨다`(input: String) {
        assertThrows<DateTimeParseException> {
            getRemainingTimeUntil24Hours(input)
        }
    }

    @Test
    fun `리셋 시간 이전이면 전날 날짜를 반환한다`() {
        // given
        val fixedDateTime = LocalDateTime.of(2025, 12, 30, DAILY_RESET_HOUR - 1, 0)
        val clock = Clock.fixed(
            fixedDateTime.atZone(ZoneId.of(SEOUL_TIME_ZONE)).toInstant(),
            ZoneId.of(SEOUL_TIME_ZONE)
        )

        // when
        val result = getResetDateString(clock)

        // then
        assertEquals("2025-12-29", result)
    }

    @Test
    fun `리셋 시간 이후면 오늘 날짜를 반환한다`() {
        // given
        val fixedDateTime = LocalDateTime.of(2025, 12, 30, DAILY_RESET_HOUR, 0)
        val clock = Clock.fixed(
            fixedDateTime.atZone(ZoneId.of(SEOUL_TIME_ZONE)).toInstant(),
            ZoneId.of(SEOUL_TIME_ZONE)
        )

        // when
        val result = getResetDateString(clock)

        // then
        assertEquals("2025-12-30", result)
    }

    @Test
    fun `yyyy-mm-dd 형식이면 연도 두 자리를 반환한다`() {
        // given
        val birth = "1998-03-21"

        // when
        val result = birth.toBirthYear()

        // then
        assertEquals("98", result)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "invalid-date",
            "2025-13-40 99:99:99",
            "",
            "   ",
            "abcd",
            "2025-01-01T12:00:00"
        ]
    )
    fun `파싱 실패시 isOver24Hours는 false를 반환한다`(input: String) {
        assertFalse(input.isOver24Hours())
    }

    @Test
    fun `25시간 전이면 isOver24Hours는 true를 반환한다`() {
        // given
        val now = LocalDateTime.now(ZoneId.of(SEOUL_TIME_ZONE))
        val past = now.minusHours(25)
        val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")
        val pastString = past.format(formatter)

        // when
        val result = pastString.isOver24Hours()

        // then
        assertTrue(result)
    }

    @Test
    fun `23시간 전이면 isOver24Hours는 false를 반환한다`() {
        // given
        val now = LocalDateTime.now(ZoneId.of(SEOUL_TIME_ZONE))
        val past = now.minusHours(23)
        val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")
        val pastString = past.format(formatter)

        // when
        val result = pastString.isOver24Hours()

        // then
        assertFalse(result)
    }

    @Test
    fun `정확히 24시간이면 isOver24Hours는 true를 반환한다`() {
        // given
        val now = LocalDateTime.now(ZoneId.of(SEOUL_TIME_ZONE))
        val past = now.minusHours(24)
        val formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd.HH.mm.ss")
        val pastString = past.format(formatter)

        // when
        val result = pastString.isOver24Hours()

        // then
        assertTrue(result)
    }
}