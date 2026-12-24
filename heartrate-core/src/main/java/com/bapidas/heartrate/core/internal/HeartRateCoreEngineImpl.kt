package com.bapidas.heartrate.core.internal

import com.bapidas.heartrate.core.api.FrameProcessResult
import com.bapidas.heartrate.core.api.HeartRateCoreEngine

internal class HeartRateCoreEngineImpl(
    private val pulseDetector: PulseDetector = PulseDetector()
) : HeartRateCoreEngine {

    override fun reset(startTimeMillis: Long) {
        pulseDetector.reset(startTimeMillis)
    }

    override fun toNv21(yPlane: ByteArray, uPlane: ByteArray, vPlane: ByteArray): ByteArray {
        return YuvConverter.toNv21(yPlane, uPlane, vPlane)
    }

    override fun calculateAverageRed(nv21: ByteArray, width: Int, height: Int): Int {
        return RedChannelAnalyzer.calculateAverageRed(nv21, width, height)
    }

    override fun processRedAverage(redAverage: Int, timestampMillis: Long): Int? {
        return pulseDetector.processSample(redAverage, timestampMillis)
    }

    override fun processYuvFrame(
        yPlane: ByteArray,
        uPlane: ByteArray,
        vPlane: ByteArray,
        width: Int,
        height: Int,
        timestampMillis: Long
    ): FrameProcessResult {
        val nv21 = YuvConverter.toNv21(yPlane, uPlane, vPlane)
        val redAverage = RedChannelAnalyzer.calculateAverageRed(nv21, width, height)
        val bpm = pulseDetector.processSample(redAverage, timestampMillis)
        return FrameProcessResult(
            nv21 = nv21,
            redAverage = redAverage,
            bpm = bpm
        )
    }
}
