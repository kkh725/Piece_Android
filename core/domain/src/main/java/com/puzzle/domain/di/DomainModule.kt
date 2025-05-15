package com.puzzle.domain.di

import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.model.timer.TimerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DomainModule {

    @Binds
    @Singleton
    abstract fun bindsTimer(
        timerImpl: TimerImpl,
    ): Timer
}
