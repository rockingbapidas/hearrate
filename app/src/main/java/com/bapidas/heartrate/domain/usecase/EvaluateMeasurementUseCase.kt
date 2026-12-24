package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.MeasurementResult
import javax.inject.Inject

class EvaluateMeasurementUseCase @Inject constructor() {
    operator fun invoke(bpmString: String): MeasurementResult {
        val value = bpmString.toIntOrNull() ?: 0
        return if (value < MIN_VALID_BPM) {
            MeasurementResult.Error
        } else {
            MeasurementResult.Success(bpmString)
        }
    }

    private companion object {
        const val MIN_VALID_BPM = 50
    }
}
