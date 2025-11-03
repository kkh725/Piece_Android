package com.puzzle.data.di

import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.data.BillingHelperImpl
import com.puzzle.data.image.ImageResizeProcessor
import com.puzzle.data.image.ImageResizeProcessorImpl
import com.puzzle.data.repository.AuthRepositoryImpl
import com.puzzle.data.repository.ConfigureRepositoryImpl
import com.puzzle.data.repository.ErrorRepositoryImpl
import com.puzzle.data.repository.MatchingRepositoryImpl
import com.puzzle.data.repository.NotificationRepositoryImpl
import com.puzzle.billing.data.PaymentRepositoryImpl
import com.puzzle.data.repository.ProfileRepositoryImpl
import com.puzzle.data.repository.TermsRepositoryImpl
import com.puzzle.data.repository.TokenManagerImpl
import com.puzzle.data.repository.UserRepositoryImpl
import com.puzzle.domain.repository.AuthRepository
import com.puzzle.domain.repository.ConfigureRepository
import com.puzzle.domain.repository.ErrorRepository
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.domain.repository.NotificationRepository
import com.puzzle.billing.domain.PaymentRepository
import com.puzzle.domain.repository.ProfileRepository
import com.puzzle.domain.repository.TermsRepository
import com.puzzle.domain.repository.UserRepository
import com.puzzle.network.interceptor.TokenManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindTermsRepository(
        termsRepositoryImpl: TermsRepositoryImpl,
    ): TermsRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: UserRepositoryImpl,
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        profileRepositoryImpl: ProfileRepositoryImpl,
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindMatchingRepository(
        matchingRepositoryImpl: MatchingRepositoryImpl,
    ): MatchingRepository

    @Binds
    @Singleton
    abstract fun bindErrorRepository(
        errorRepositoryImpl: ErrorRepositoryImpl,
    ): ErrorRepository

    @Binds
    @Singleton
    abstract fun bindConfigureRepository(
        configureRepositoryImpl: ConfigureRepositoryImpl,
    ): ConfigureRepository

    @Binds
    @Singleton
    abstract fun bindsNotificationRepository(
        notificationRepositoryImpl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(
        paymentRepositoryImpl: PaymentRepositoryImpl
    ): PaymentRepository

    @Binds
    @Singleton
    abstract fun bindImageResizeProcessor(
        imageResizeProcessorImpl: ImageResizeProcessorImpl,
    ): ImageResizeProcessor

    @Binds
    @Singleton
    abstract fun bindTokenManager(
        tokenManagerImpl: TokenManagerImpl,
    ): TokenManager
}

@Module
@InstallIn(ViewModelComponent::class)
abstract class BillingModule {

    @Binds
    @ViewModelScoped
    abstract fun bindBillingHelper(
        billingHelperImpl: BillingHelperImpl
    ): BillingHelper
}
