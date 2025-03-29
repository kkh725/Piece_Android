package com.puzzle.profile.ui

import com.puzzle.domain.model.profile.Contact
import com.puzzle.domain.model.profile.ContactType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class InputStateTest {
    @ParameterizedTest
    @ValueSource(strings = ["1000", "10000", "100000"])
    fun `몸무게는 3자리를 초과할 경우 경고한다`(input: String) {
        // when
        val actual = InputState.getWeightInputState(input, true)

        // then
        val expected = InputState.WARNING
        assertEquals(actual, expected)
    }

    @ParameterizedTest
    @ValueSource(strings = ["10", "100"])
    fun `몸무게는 2자리거나 3자리일 경우 경고하지 않는다`(input: String) {
        // when
        val actual = InputState.getWeightInputState(input, true)

        // then
        val expected = InputState.DEFAULT
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["1000", "10000", "100000"])
    fun `키는 3자리를 초과할 경우 경고한다`(input: String) {
        // when
        val actual = InputState.getWeightInputState(input, true)

        // then
        val expected = InputState.WARNING
        assertEquals(actual, expected)
    }

    @ParameterizedTest
    @ValueSource(strings = ["10", "100"])
    fun `키는 2자리거나 3자리일 경우 경고하지 않는다`(weight: String) {
        // when
        val actual = InputState.getWeightInputState(weight, true)

        // then
        val expected = InputState.DEFAULT
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["19900101", "20000614"])
    fun `생년월일 입력값이 'yyyyMMDD'형식인 경우 경고하지 않는다`(input: String) {
        // when
        val actual = InputState.getBirthDateInputState(input)

        // then
        val expected = InputState.DEFAULT
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["1990-01-01", "00-06-14"])
    fun `생년월일 입력값이 'yyyy-MM-DD'형식이 아닌 경우 경고한다`(input: String) {
        // when
        val actual = InputState.getBirthDateInputState(input)

        // then
        val expected = InputState.WARNING
        assertEquals(expected, actual)
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun `흡연 여부나 SNS 활동 여부를 선택하였을 경우 경고하지 않는다`(input: Boolean?) {
        // when
        val actual = InputState.getBooleanState(input)

        // then
        val expected = InputState.DEFAULT
        assertEquals(expected, actual)
    }

    @Test
    fun `흡연 여부나 SNS 활동 여부를 선택하지 않았을 경우 경고한다`() {
        // given
        val input = null

        // when
        val actual = InputState.getBooleanState(input)

        // then
        val expected = InputState.WARNING
        assertEquals(expected, actual)
    }

    @Test
    fun `연락처 리스트가 빈 리스트인 경우 경고한다`() {
        // given
        val input = emptyList<Contact>()

        // when
        val actual = InputState.getContactsInputState(input)

        // then
        val expected = InputState.WARNING
        assertEquals(expected, actual)
    }

    @Test
    fun `연락처 리스트에 빈 연락처 내용이 포함된 경우 경고한다`() {
        // given
        val input = listOf(
            Contact(type = ContactType.KAKAO_TALK_ID, content = ""),
            Contact(type = ContactType.PHONE_NUMBER, content = "01012345678")
        )

        // when
        val actual = InputState.getContactsInputState(input)

        // then
        val expected = InputState.WARNING
        assertEquals(expected, actual)
    }

    @Test
    fun `연락처 리스트의 모든 항목에 유효한 내용이 존재하는 경우 경고하지 않는다`() {
        // given
        val input = listOf(
            Contact(type = ContactType.KAKAO_TALK_ID, content = "test"),
            Contact(type = ContactType.PHONE_NUMBER, content = "01012345678")
        )

        // when
        val actual = InputState.getContactsInputState(input)

        // then
        val expected = InputState.DEFAULT
        assertEquals(expected, actual)
    }
}
