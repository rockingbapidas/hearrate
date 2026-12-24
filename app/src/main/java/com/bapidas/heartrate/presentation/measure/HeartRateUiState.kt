package com.bapidas.heartrate.presentation.measure

import com.bapidas.heartrate.domain.model.MeasurementResult

data class HeartRateUiState(
    val beatsPerMinute: String = INITIAL_BPM,
    val progress: Int = 0,
    val isMeasuring: Boolean = false,
    val measurementResult: MeasurementResult? = null
) {
    companion object {
        const val INITIAL_BPM = "000"
    }
}
