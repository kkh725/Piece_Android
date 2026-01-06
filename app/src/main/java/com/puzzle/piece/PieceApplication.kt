package com.puzzle.piece

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.kakao.sdk.common.KakaoSdk
import com.puzzle.piece.notification.NotificationService.Companion.createNotificationChannel
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PieceApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        registerOssLicenseLifecycleCallbacks()

        createNotificationChannel(this)
        initKakao()
    }

    private fun registerOssLicenseLifecycleCallbacks() {
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                if (activity.javaClass.name.contains("com.google.android.gms.oss.licenses")) {
                    val window = activity.window
                    val decorView = window.decorView

                    (activity as? androidx.appcompat.app.AppCompatActivity)?.supportActionBar?.apply {
                        setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE))
                        elevation = 0f
                    }

                    WindowInsetsControllerCompat(window, decorView).isAppearanceLightStatusBars = true
                    WindowCompat.setDecorFitsSystemWindows(window, true)
                }
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun initKakao() = KakaoSdk.init(this, BuildConfig.KAKAO_APP_KEY)
}
