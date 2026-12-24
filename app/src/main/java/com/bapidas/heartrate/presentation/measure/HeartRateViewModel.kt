package com.bapidas.heartrate.presentation.measure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bapidas.heartrate.domain.model.MeasurementEvent
import com.bapidas.heartrate.domain.usecase.EvaluateMeasurementUseCase
import com.bapidas.heartrate.domain.usecase.MeasureHeartRateUseCase
import com.bapidas.heartrate.domain.usecase.SaveHeartRateUseCase
import com.bapidas.heartrate.domain.usecase.StopMeasurementUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HeartRateViewModel @Inject constructor(
    private val measureHeartRateUseCase: MeasureHeartRateUseCase,
    private val stopMeasurementUseCase: StopMeasurementUseCase,
    private val evaluateMeasurementUseCase: EvaluateMeasurementUseCase,
    private val saveHeartRateUseCase: SaveHeartRateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HeartRateUiState())
    val uiState: StateFlow<HeartRateUiState> = _uiState.asStateFlow()

    private var measurementJob: Job? = null

    fun onToggleMeasurement() {
        if (_uiState.value.isMeasuring) {
            stopMeasurement()
        } else {
            startMeasurement()
        }
    }

    private fun startMeasurement() {
        measurementJob?.cancel()
        measurementJob = viewModelScope.launch {
            measureHeartRateUseCase().collect { event ->
                handleMeasurementEvent(event)
            }
        }
    }

    private fun stopMeasurement() {
        stopMeasurementUseCase()
        _uiState.update { it.copy(isMeasuring = false) }
    }

    private fun handleMeasurementEvent(event: MeasurementEvent) {
        when (event) {
            MeasurementEvent.Started -> {
                _uiState.value = HeartRateUiState(isMeasuring = true)
            }
            is MeasurementEvent.Progress -> {
                _uiState.update { it.copy(progress = event.percent) }
            }
            is MeasurementEvent.Pulse -> {
                _uiState.update { it.copy(beatsPerMinute = event.bpm) }
            }
            MeasurementEvent.Stopped -> {
                val result = evaluateMeasurementUseCase(_uiState.value.beatsPerMinute)
                _uiState.update {
                    it.copy(
                        progress = 100,
                        isMeasuring = false,
                        measurementResult = result
                    )
                }
            }
        }
    }

    fun onSaveHeartRate() {
        val bpm = _uiState.value.beatsPerMinute
        viewModelScope.launch {
            saveHeartRateUseCase(bpm)
            _uiState.value = HeartRateUiState()
        }
    }

    fun onReset() {
        _uiState.value = HeartRateUiState()
    }

    override fun onCleared() {
        if (_uiState.value.isMeasuring) {
            stopMeasurementUseCase()
        }
        super.onCleared()
    }
}
