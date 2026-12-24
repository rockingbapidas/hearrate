package com.bapidas.heartrate.domain.model

sealed interface MeasurementResult {
    data class Success(val bpm: String) : MeasurementResult
    data object Error : MeasurementResult
}
