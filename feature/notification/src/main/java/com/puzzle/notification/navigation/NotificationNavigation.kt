package com.puzzle.notification.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.puzzle.navigation.NotificationRoute
import com.puzzle.notification.NotificationRoute

fun NavGraphBuilder.notificationNavigation() {
    composable<NotificationRoute> {
        NotificationRoute()
    }
}
