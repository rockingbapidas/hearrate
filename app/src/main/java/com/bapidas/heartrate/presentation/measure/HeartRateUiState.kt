package com.bapidas.heartrate.presentation.measure

import com.bapidas.heartrate.domain.model.HeartRateInsight
import com.bapidas.heartrate.domain.model.MeasurementResult

sealed interface InsightUiState {
    data object Idle : InsightUiState
    data object Loading : InsightUiState
    data class Ready(val insight: HeartRateInsight) : InsightUiState
}

data class HeartRateUiState(
    val beatsPerMinute: String = INITIAL_BPM,
    val progress: Int = 0,
    val isMeasuring: Boolean = false,
    val measurementResult: MeasurementResult? = null,
    val insightState: InsightUiState = InsightUiState.Idle
) {
    companion object {
        const val INITIAL_BPM = "000"
    }
}
