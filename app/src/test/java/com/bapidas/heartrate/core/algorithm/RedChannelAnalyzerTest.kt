package com.bapidas.heartrate.core.algorithm

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RedChannelAnalyzerTest {

    @Test
    fun `returns zero for empty dimensions`() {
        assertEquals(0, RedChannelAnalyzer.calculateAverageRed(ByteArray(0), width = 0, height = 0))
    }

    @Test
    fun `returns zero for black frame`() {
        val width = 2
        val height = 2
        // Y=16 (black), V=128 (neutral), U=128 (neutral)
        val nv21 = byteArrayOf(
            16, 16, 16, 16,
            128.toByte(), 128.toByte()
        )
        assertEquals(0, RedChannelAnalyzer.calculateAverageRed(nv21, width, height))
    }

    @Test
    fun `returns high red value for saturated red frame`() {
        val width = 2
        val height = 2
        // Y=81, V=240, U=90 corresponds to strong red in YUV
        val nv21 = byteArrayOf(
            81, 81, 81, 81,
            240.toByte(), 90
        )
        val avgRed = RedChannelAnalyzer.calculateAverageRed(nv21, width, height)
        assertTrue("Expected strong red (>200), got $avgRed", avgRed > 200)
    }

    @Test
    fun `returns 255 for pure red clamped buffer`() {
        val width = 2
        val height = 2
        val nv21 = byteArrayOf(
            76, 76, 76, 76,
            255.toByte(), 85
        )
        assertEquals(255, RedChannelAnalyzer.calculateAverageRed(nv21, width, height))
    }

    @Test
    fun `returns zero for zeroed buffer`() {
        val nv21 = ByteArray(6)
        assertEquals(0, RedChannelAnalyzer.calculateAverageRed(nv21, width = 2, height = 2))
    }
}
