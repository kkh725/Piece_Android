package com.puzzle.store

import com.puzzle.common.base.BaseViewModel
import com.puzzle.navigation.NavigationEvent
import com.puzzle.navigation.NavigationEvent.To
import com.puzzle.navigation.NavigationHelper
import com.puzzle.navigation.SettingGraph
import com.puzzle.store.contract.StoreIntent
import com.puzzle.store.contract.StoreState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val navigationHelper: NavigationHelper,
) : BaseViewModel<StoreState, StoreIntent>(StoreState()) {

    override suspend fun processIntent(intent: StoreIntent) {
        when (intent) {
            StoreIntent.OnBackClick -> navigationHelper.navigate(NavigationEvent.Up)
            StoreIntent.OnInquiryClick -> navigationHelper.navigate(
                To(
                    SettingGraph.WebViewRoute(
                        title ="문의하기",
                        url = BuildConfig.PIECE_CHANNEL_TALK_URL,
                    )
                )
            )
        }
    }
}
