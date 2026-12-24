package com.bapidas.heartrate.di

import com.bapidas.heartrate.data.repository.HeartRateInsightRepositoryImpl
import com.bapidas.heartrate.data.repository.HeartRateSensorRepositoryImpl
import com.bapidas.heartrate.data.repository.HistoryRepositoryImpl
import com.bapidas.heartrate.domain.repository.HeartRateInsightRepository
import com.bapidas.heartrate.domain.repository.HeartRateSensorRepository
import com.bapidas.heartrate.domain.repository.HistoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHistoryRepository(
        historyRepositoryImpl: HistoryRepositoryImpl
    ): HistoryRepository

    @Binds
    @Singleton
    abstract fun bindHeartRateSensorRepository(
        sensorRepositoryImpl: HeartRateSensorRepositoryImpl
    ): HeartRateSensorRepository

    @Binds
    @Singleton
    abstract fun bindHeartRateInsightRepository(
        insightRepositoryImpl: HeartRateInsightRepositoryImpl
    ): HeartRateInsightRepository
}
