package com.puzzle.alarm.contract

sealed class AlarmIntent {
    data class OnItemClick(val alarmType: AlarmState.Type) : AlarmIntent()
}