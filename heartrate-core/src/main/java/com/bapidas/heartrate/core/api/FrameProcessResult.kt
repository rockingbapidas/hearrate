package com.bapidas.heartrate.core.api

/**
 * Output produced when processing a raw YUV frame through [HeartRateCoreEngine].
 */
data class FrameProcessResult(
    val nv21: ByteArray,
    val redAverage: Int,
    val bpm: Int?
)
