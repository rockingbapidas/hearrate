package com.bapidas.heartrate.domain.repository

import com.bapidas.heartrate.domain.model.MeasurementEvent
import kotlinx.coroutines.flow.Flow

interface HeartRateSensorRepository {
    fun observeMeasurement(timeLimitMillis: Long): Flow<MeasurementEvent>
    fun stopMeasurement()
}
