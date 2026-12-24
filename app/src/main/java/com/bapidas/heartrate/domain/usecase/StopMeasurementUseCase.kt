package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.repository.HeartRateSensorRepository
import javax.inject.Inject

class StopMeasurementUseCase @Inject constructor(
    private val sensorRepository: HeartRateSensorRepository
) {
    operator fun invoke() {
        sensorRepository.stopMeasurement()
    }
}
