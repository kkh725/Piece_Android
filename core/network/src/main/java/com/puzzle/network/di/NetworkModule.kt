package com.puzzle.network.di

import com.google.firebase.Firebase
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.google.firebase.remoteconfig.remoteConfig
import com.puzzle.network.BuildConfig
import com.puzzle.network.source.auth.AuthDataSource
import com.puzzle.network.source.auth.AuthDataSourceImpl
import com.puzzle.network.source.error.DebugErrorDataSourceImpl
import com.puzzle.network.source.error.ErrorDataSource
import com.puzzle.network.source.error.ErrorDataSourceImpl
import com.puzzle.network.source.matching.MatchingDataSource
import com.puzzle.network.source.matching.MatchingDataSourceImpl
import com.puzzle.network.source.notification.NotificationDataSource
import com.puzzle.network.source.notification.NotificationDataSourceImpl
import com.puzzle.network.source.payment.PaymentDataSource
import com.puzzle.network.source.payment.PaymentDataSourceImpl
import com.puzzle.network.source.profile.ProfileDataSource
import com.puzzle.network.source.profile.ProfileDataSourceImpl
import com.puzzle.network.source.term.TermDataSource
import com.puzzle.network.source.term.TermDataSourceImpl
import com.puzzle.network.source.user.UserDataSource
import com.puzzle.network.source.user.UserDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindsModule {

    @Binds
    @Singleton
    abstract fun bindsAuthDataSource(
        authDataSourceImpl: AuthDataSourceImpl,
    ): AuthDataSource

    @Binds
    @Singleton
    abstract fun bindsProfileDataSource(
        profileDataSourceImpl: ProfileDataSourceImpl,
    ): ProfileDataSource

    @Binds
    @Singleton
    abstract fun bindsTermDataSource(
        termDataSourceImpl: TermDataSourceImpl,
    ): TermDataSource

    @Binds
    @Singleton
    abstract fun bindsMatchingDataSource(
        matchingDataSourceImpl: MatchingDataSourceImpl,
    ): MatchingDataSource

    @Binds
    @Singleton
    abstract fun bindsNotificationDataSource(
        notificationDataSourceImpl: NotificationDataSourceImpl,
    ): NotificationDataSource

    @Binds
    @Singleton
    abstract fun bindsUserDataSource(
        userDataSourceImpl: UserDataSourceImpl,
    ): UserDataSource

    @Binds
    @Singleton
    abstract fun bindsPaymentDataSource(
        paymentDataSourceImpl: PaymentDataSourceImpl,
    ): PaymentDataSource
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkProvidesModule {
    @Singleton
    @Provides
    fun provideFirebaseRemoteConfig(): FirebaseRemoteConfig = Firebase.remoteConfig.apply {
        val configSettings = remoteConfigSettings { minimumFetchIntervalInSeconds = 3600 }
        setConfigSettingsAsync(configSettings)
    }

    @Provides
    @Singleton
    fun provideFirebaseCrashlytics(): FirebaseCrashlytics =
        FirebaseCrashlytics.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseMessaging(): FirebaseMessaging = FirebaseMessaging.getInstance()

    @Provides
    @Singleton
    @Debug
    fun provideDebugErrorDataSource(
        debugErrorDataSourceImpl: DebugErrorDataSourceImpl
    ): ErrorDataSource = debugErrorDataSourceImpl

    @Provides
    @Singleton
    @Release
    fun provideReleaseErrorDataSource(
        errorDataSourceImpl: ErrorDataSourceImpl
    ): ErrorDataSource = errorDataSourceImpl

    @Provides
    @Singleton
    fun provideErrorDataSource(
        @Debug debugErrorDataSource: ErrorDataSource,
        @Release releaseErrorDataSource: ErrorDataSource,
    ): ErrorDataSource {
        return if (BuildConfig.BUILD_TYPE == "release") releaseErrorDataSource
        else debugErrorDataSource
    }
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Debug

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class Release
