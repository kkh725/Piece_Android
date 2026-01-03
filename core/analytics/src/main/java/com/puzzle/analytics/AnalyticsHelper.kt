package com.puzzle.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.puzzle.analytics.AnalyticsEvent.Track.PropertiesKeys.ACTION_NAME
import com.puzzle.analytics.AnalyticsEvent.Track.PropertiesKeys.BUTTON_NAME
import com.puzzle.analytics.AnalyticsEvent.Track.PropertiesKeys.SCREEN_NAME
import com.puzzle.analytics.AnalyticsEvent.Track.Types.ACTION
import com.puzzle.analytics.AnalyticsEvent.Track.Types.BUTTON_CLICK
import com.puzzle.analytics.AnalyticsEvent.Track.Types.SCREEN_VIEW

abstract class AnalyticsHelper {
    abstract fun logEvent(event: AnalyticsEvent)
    abstract fun setUserId(userId: String?)

    fun trackClickEvent(
        screenName: String,
        buttonName: String,
        properties: MutableMap<String, Any?>? = null,
    ) {
        val eventProperties = mutableMapOf<String, Any?>(
            SCREEN_NAME to screenName,
            BUTTON_NAME to buttonName,
        )

        properties?.let { eventProperties.putAll(it) }

        logEvent(
            AnalyticsEvent.Track(
                type = BUTTON_CLICK,
                properties = eventProperties
            )
        )
    }

    fun trackActionEvent(
        screenName: String,
        actionName: String,
        properties: MutableMap<String, Any?>? = null,
    ) {
        val eventProperties = mutableMapOf<String, Any?>(
            SCREEN_NAME to screenName,
            ACTION_NAME to actionName,
        )

        properties?.let { eventProperties.putAll(it) }

        logEvent(
            AnalyticsEvent.Track(
                type = ACTION,
                properties = eventProperties
            )
        )
    }

    fun trackRevenueEvent(
        productId: String,
        price: Double,
        quantity: Int = 1,
    ) {
        val revenueEvent = AnalyticsEvent.Revenue(
            productId = productId,
            price = price,
            quantity = quantity,
        )

        logEvent(revenueEvent)
    }

    fun clearUserId() = setUserId(null)
}

class NoOpAnalyticsHelper : AnalyticsHelper() {
    override fun logEvent(event: AnalyticsEvent) = Unit
    override fun setUserId(userId: String?) = Unit
}

val LocalAnalyticsHelper = staticCompositionLocalOf<AnalyticsHelper> {
    NoOpAnalyticsHelper()
}

@Composable
fun TrackScreenViewEvent(
    key: Any? = Unit,
    screenName: String?,
    params: Map<String, Any?> = emptyMap(),
    analyticsHelper: AnalyticsHelper = LocalAnalyticsHelper.current,
) = LaunchedEffect(key) {
    if (screenName != null) {
        val properties = mutableMapOf<String, Any?>(
            SCREEN_NAME to screenName
        ).apply {
            if (params.isNotEmpty()) {
                putAll(params)
            }
        }

        analyticsHelper.logEvent(
            AnalyticsEvent.Track(
                type = SCREEN_VIEW,
                properties = properties,
            ),
        )
    }
}

@Composable
fun TrackNavigationDestination(navController: NavHostController) {
    val analyticsHelper = LocalAnalyticsHelper.current

    LifecycleStartEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val screenName = destination.getRouteName()
            if (screenName != null) {
                analyticsHelper.logEvent(
                    AnalyticsEvent.Track(
                        type = SCREEN_VIEW,
                        properties = mutableMapOf(SCREEN_NAME to screenName)
                    )
                )
            }
        }

        navController.addOnDestinationChangedListener(listener)
        onStopOrDispose { navController.removeOnDestinationChangedListener(listener) }
    }
}
