package com.puzzle.store.contract

import com.puzzle.common.base.UiIntent

sealed class StoreIntent : UiIntent {
    data object OnBackClick : StoreIntent()
    data object OnInquiryClick : StoreIntent()
}
