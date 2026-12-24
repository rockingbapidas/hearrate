package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.MeasurementEvent
import com.bapidas.heartrate.domain.repository.HeartRateSensorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MeasureHeartRateUseCase @Inject constructor(
    private val sensorRepository: HeartRateSensorRepository
) {
    operator fun invoke(timeLimitMillis: Long = DEFAULT_TIME_LIMIT_MILLIS): Flow<MeasurementEvent> {
        return sensorRepository.observeMeasurement(timeLimitMillis)
    }

    companion object {
        const val DEFAULT_TIME_LIMIT_MILLIS = 20_000L
    }
}
