package com.puzzle.analytics

sealed interface AnalyticsEvent {

    data class Track(
        val type: String,
        val properties: MutableMap<String, Any?>? = null
    ) : AnalyticsEvent {
        object Types {

            const val SCREEN_VIEW = "screen_view"
            const val BUTTON_CLICK = "button_click"
            const val ACTION = "action"
        }

        object PropertiesKeys {
            const val SCREEN_NAME = "screen_name"
            const val ACTION_NAME = "action_name"
            const val ACTION_RESULT = "action_result"
            const val BUTTON_NAME = "button_name"
        }
    }

    data class Revenue(
        val productId: String?,
        val price: Double,
        val quantity: Int
    ) : AnalyticsEvent
}
