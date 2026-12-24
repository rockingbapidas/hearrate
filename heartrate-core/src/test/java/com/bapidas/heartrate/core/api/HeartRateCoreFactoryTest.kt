package com.bapidas.heartrate.core.api

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class HeartRateCoreFactoryTest {

    @Test
    fun `factory creates engine that converts YUV and computes red average`() {
        val engine = HeartRateCoreFactory.create()
        engine.reset(startTimeMillis = 0L)

        val result = engine.processYuvFrame(
            yPlane = byteArrayOf(76, 76, 76, 76),
            uPlane = byteArrayOf(85),
            vPlane = byteArrayOf(255.toByte()),
            width = 2,
            height = 2,
            timestampMillis = 1_000L
        )

        assertArrayEquals(byteArrayOf(76, 76, 76, 76, 255.toByte(), 85), result.nv21)
        assertEquals(255, result.redAverage)
        assertEquals(null, result.bpm)
    }
}
