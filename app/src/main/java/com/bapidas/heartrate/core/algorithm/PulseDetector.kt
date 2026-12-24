package com.bapidas.heartrate.core.algorithm

/**
 * Pure Kotlin PPG pulse-detection and BPM averaging algorithm.
 * Completely independent of Android, CameraX, coroutines, data, domain, and presentation layers.
 */
class PulseDetector(
    private val averageWindowSize: Int = DEFAULT_AVERAGE_WINDOW_SIZE,
    private val beatsWindowSize: Int = DEFAULT_BEATS_WINDOW_SIZE,
    private val calculationIntervalSeconds: Double = DEFAULT_CALCULATION_INTERVAL_SECONDS,
    private val validBpmRange: ClosedFloatingPointRange<Double> = DEFAULT_VALID_BPM_RANGE
) {
    private val averageArray = IntArray(averageWindowSize)
    private val beatsArray = DoubleArray(beatsWindowSize)

    private var averageIndex = 0
    private var beatsIndex = 0
    private var beats = 0.0
    private var windowStartMillis: Long? = null
    private var currentState = PulseWaveState.GREEN

    fun reset(startTimeMillis: Long = System.currentTimeMillis()) {
        averageIndex = 0
        beatsIndex = 0
        beats = 0.0
        currentState = PulseWaveState.GREEN
        windowStartMillis = startTimeMillis
        averageArray.fill(0)
        beatsArray.fill(0.0)
    }

    /**
     * Processes a single red-channel average sample in the range [1, 254].
     *
     * @return the smoothed BPM value when a calculation window completes with a valid reading,
     *         or `null` otherwise.
     */
    fun processSample(pixelAverage: Int, timestampMillis: Long = System.currentTimeMillis()): Int? {
        if (pixelAverage !in 1..<255) return null

        val rollingAverage = calculateRollingAverage()

        var nextState = currentState
        if (pixelAverage < rollingAverage) {
            nextState = PulseWaveState.RED
            if (nextState != currentState) {
                beats++
            }
        } else if (pixelAverage > rollingAverage) {
            nextState = PulseWaveState.GREEN
        }

        if (averageIndex >= averageWindowSize) averageIndex = 0
        averageArray[averageIndex++] = pixelAverage
        currentState = nextState

        val startMillis = windowStartMillis
        if (startMillis == null) {
            windowStartMillis = timestampMillis
            return null
        }

        val elapsedSeconds = (timestampMillis - startMillis) / 1000.0
        if (elapsedSeconds < calculationIntervalSeconds) return null

        val bpm = (beats / elapsedSeconds) * 60.0
        windowStartMillis = timestampMillis
        beats = 0.0

        if (bpm !in validBpmRange) return null

        if (beatsIndex >= beatsWindowSize) beatsIndex = 0
        beatsArray[beatsIndex++] = bpm

        return calculateBeatsAverage()
    }

    private fun calculateRollingAverage(): Int {
        var sum = 0
        var count = 0
        for (value in averageArray) {
            if (value > 0) {
                sum += value
                count++
            }
        }
        return if (count > 0) sum / count else 0
    }

    private fun calculateBeatsAverage(): Int {
        var sum = 0.0
        var count = 0
        for (value in beatsArray) {
            if (value > 0.0) {
                sum += value
                count++
            }
        }
        return if (count > 0) (sum / count).toInt() else 0
    }

    companion object {
        const val DEFAULT_AVERAGE_WINDOW_SIZE = 4
        const val DEFAULT_BEATS_WINDOW_SIZE = 3
        const val DEFAULT_CALCULATION_INTERVAL_SECONDS = 5.0
        val DEFAULT_VALID_BPM_RANGE: ClosedFloatingPointRange<Double> = 30.0..180.0
    }
}
