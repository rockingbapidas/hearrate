package com.bapidas.heartrate.core.algorithm

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class YuvConverterTest {

    @Test
    fun `toNv21 concatenates y v and u planes in order`() {
        val y = byteArrayOf(1, 2, 3, 4)
        val u = byteArrayOf(5)
        val v = byteArrayOf(6)

        val result = YuvConverter.toNv21(yPlane = y, uPlane = u, vPlane = v)

        assertArrayEquals(byteArrayOf(1, 2, 3, 4, 6, 5), result)
    }
}
