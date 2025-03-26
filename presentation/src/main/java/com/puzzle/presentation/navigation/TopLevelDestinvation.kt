package com.puzzle.presentation.navigation

import androidx.annotation.DrawableRes
import com.puzzle.designsystem.R
import com.puzzle.navigation.MatchingGraph
import com.puzzle.navigation.ProfileGraph
import com.puzzle.navigation.SettingGraphBaseRoute
import kotlin.reflect.KClass

enum class TopLevelDestination(
    @DrawableRes val iconDrawableId: Int,
    val contentDescription: String,
    val title: String,
    val route: KClass<*>,
) {
    PROFILE(
        iconDrawableId = R.drawable.ic_profile,
        contentDescription = "프로필",
        title = "프로필",
        route = ProfileGraph.MainProfileRoute::class,
    ),
    MATCHING(
        iconDrawableId = R.drawable.ic_profile,
        contentDescription = "매칭",
        title = "",
        route = MatchingGraph.MatchingRoute::class,
    ),
    SETTING(
        iconDrawableId = R.drawable.ic_setting,
        contentDescription = "설정",
        title = "설정",
        route = SettingGraphBaseRoute::class,
    );

    companion object {
        val topLevelDestinations = entries
    }
}
