package com.puzzle.alarm.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.puzzle.alarm.AlarmRoute
import com.puzzle.navigation.AlarmRoute

fun NavGraphBuilder.alarmNavigation() {
    composable<AlarmRoute> {
        AlarmRoute()
    }
}
