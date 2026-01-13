package com.puzzle.billing.di

import com.puzzle.billing.data.BillingHelperImpl
import com.puzzle.billing.data.PaymentRepositoryImpl
import com.puzzle.billing.domain.BillingHelper
import com.puzzle.billing.domain.PaymentRepository
import com.puzzle.billing.network.source.payment.PaymentDataSource
import com.puzzle.billing.network.source.payment.PaymentDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillingModule {
    @Binds
    @Singleton
    abstract fun bindPaymentDataSource(
        paymentDataSourceImpl: PaymentDataSourceImpl
    ): PaymentDataSource

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(
        paymentRepositoryImpl: PaymentRepositoryImpl
    ): PaymentRepository

    @Binds
    @Singleton
    abstract fun bindBillingHelper(
        billingHelperImpl: BillingHelperImpl
    ): BillingHelper
}
