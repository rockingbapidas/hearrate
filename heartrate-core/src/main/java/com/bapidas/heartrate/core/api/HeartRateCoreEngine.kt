package com.bapidas.heartrate.core.api

/**
 * Public API for the pure-JVM heart-rate core module.
 *
 * All frame-conversion and PPG pulse-detection algorithms are encapsulated as `internal`
 * inside `com.bapidas.heartrate.core.internal`.
 */
interface HeartRateCoreEngine {
    fun reset(startTimeMillis: Long = System.currentTimeMillis())

    fun toNv21(yPlane: ByteArray, uPlane: ByteArray, vPlane: ByteArray): ByteArray

    fun calculateAverageRed(nv21: ByteArray, width: Int, height: Int): Int

    fun processRedAverage(redAverage: Int, timestampMillis: Long = System.currentTimeMillis()): Int?

    fun processYuvFrame(
        yPlane: ByteArray,
        uPlane: ByteArray,
        vPlane: ByteArray,
        width: Int,
        height: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ): FrameProcessResult
}
