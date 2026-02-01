package com.puzzle.setting.graph.main.contract

import com.puzzle.common.base.UiIntent

sealed class SettingIntent : UiIntent {
    data object OnWithdrawClick : SettingIntent()
    data object OnLogoutClick : SettingIntent()
    data object OnNoticeClick : SettingIntent()
    data object OnPrivacyAndPolicyClick : SettingIntent()
    data object OnTermsOfUseClick : SettingIntent()
    data object OnInquiryClick : SettingIntent()
    data object UpdatePushNotification : SettingIntent()
    data object UpdateBlockAcquaintances : SettingIntent()
    data class OnRefreshClick(val phoneNumbers: List<String>) : SettingIntent()
    data class OnMatchingAgeValueChangeFinished(val allowedMatchingMinAge: Int, val allowedMatchingMaxAge: Int) : SettingIntent()
    data object OnOssClick : SettingIntent()
}
