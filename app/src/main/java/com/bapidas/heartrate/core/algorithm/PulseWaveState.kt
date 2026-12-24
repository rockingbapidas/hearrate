package com.bapidas.heartrate.core.algorithm

/**
 * Tracks the current phase of the PPG pulse waveform relative to the rolling average.
 * Pure Kotlin — no Android or layer dependencies.
 */
enum class PulseWaveState {
    GREEN,
    RED
}
