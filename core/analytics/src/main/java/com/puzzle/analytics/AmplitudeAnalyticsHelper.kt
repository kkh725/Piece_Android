package com.puzzle.analytics

import com.amplitude.android.Amplitude
import com.amplitude.android.events.Revenue
import com.amplitude.core.events.BaseEvent
import javax.inject.Inject

class AmplitudeAnalyticsHelper @Inject constructor(
    private val amplitude: Amplitude,
) : AnalyticsHelper() {
    override fun logEvent(event: AnalyticsEvent) {
        when(event){
            is AnalyticsEvent.Track -> amplitude.track(event = event.toAmplitudeEvent())
            is AnalyticsEvent.Revenue -> amplitude.revenue(event.toRevenue())
        }
    }

    override fun setUserId(userId: String?) {
        amplitude.setUserId("piece_android_$userId")
    }

    private fun AnalyticsEvent.Track.toAmplitudeEvent(): BaseEvent = BaseEvent().apply {
        this.eventType = type
        this.eventProperties = properties
    }

    private fun AnalyticsEvent.Revenue.toRevenue(): Revenue = Revenue().apply {
        productId = this.productId
        price = this.price
        quantity = this.quantity
    }
}
