package com.puzzle.piece

import android.app.Application
import com.kakao.sdk.common.KakaoSdk
import com.puzzle.piece.notification.NotificationService.Companion.createNotificationChannel
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PieceApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        createNotificationChannel(this)
        initKakao()
    }

    private fun initKakao() = KakaoSdk.init(this, BuildConfig.KAKAO_APP_KEY)
}
