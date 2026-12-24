package com.bapidas.heartrate.core.algorithm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PulseDetectorTest {

    @Test
    fun `ignores out of range samples`() {
        val detector = PulseDetector()
        detector.reset(startTimeMillis = 1_000L)

        assertNull(detector.processSample(0, timestampMillis = 1_500L))
        assertNull(detector.processSample(255, timestampMillis = 2_000L))
        assertNull(detector.processSample(-10, timestampMillis = 7_000L))
    }

    @Test
    fun `returns null before calculation interval elapses`() {
        val detector = PulseDetector()
        detector.reset(startTimeMillis = 0L)

        assertNull(detector.processSample(200, timestampMillis = 1_000L))
        assertNull(detector.processSample(100, timestampMillis = 2_000L))
        assertNull(detector.processSample(200, timestampMillis = 4_900L))
    }

    @Test
    fun `detects valid bpm across 5 second window`() {
        val detector = PulseDetector()
        detector.reset(startTimeMillis = 0L)

        // Alternate high/low values to produce 6 downward transitions (beats) in 5s => 72 BPM
        val samples = listOf(200, 100, 200, 100, 200, 100, 200, 100, 200, 100, 200, 100)
        var result: Int? = null
        samples.forEachIndexed { index, sample ->
            val timestamp = ((index + 1) * 416L).coerceAtMost(5_000L)
            result = detector.processSample(sample, timestampMillis = timestamp)
        }

        // Force window completion at 5s with a final sample
        val bpm = result ?: detector.processSample(200, timestampMillis = 5_000L)
        assertTrue("Expected a valid BPM reading, got $bpm", bpm != null && bpm in 30..180)
    }

    @Test
    fun `reset clears previous state`() {
        val detector = PulseDetector()
        detector.reset(startTimeMillis = 0L)
        detector.processSample(200, timestampMillis = 1_000L)
        detector.processSample(100, timestampMillis = 2_000L)

        detector.reset(startTimeMillis = 10_000L)
        assertNull(detector.processSample(150, timestampMillis = 14_000L))
    }

    @Test
    fun `discards out of range bpm outside 30 to 180`() {
        val detector = PulseDetector()
        detector.reset(startTimeMillis = 0L)

        // Constant value => 0 beats => 0 BPM (outside valid range)
        detector.processSample(120, timestampMillis = 1_000L)
        assertEquals(null, detector.processSample(120, timestampMillis = 5_000L))
    }
}
