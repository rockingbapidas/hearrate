package com.bapidas.heartrate.domain.model

sealed interface MeasurementEvent {
    data object Started : MeasurementEvent
    data class Progress(val percent: Int) : MeasurementEvent
    data class Pulse(val bpm: String) : MeasurementEvent
    data object Stopped : MeasurementEvent
}
