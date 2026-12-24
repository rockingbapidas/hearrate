package com.bapidas.heartrate.core.algorithm

/**
 * Pure Kotlin NV21 (YUV 4:2:0) red-channel intensity analyzer.
 * Completely independent of Android's `Image` class and all app layers.
 */
object RedChannelAnalyzer {

    private const val MAX_SCALED_RED = 262_143

    /**
     * Calculates the average red intensity (0–255) from an NV21-encoded frame buffer.
     */
    fun calculateAverageRed(nv21: ByteArray, width: Int, height: Int): Int {
        val frameSize = width * height
        if (frameSize <= 0) return 0

        var redSum = 0L
        var yp = 0

        for (j in 0 until height) {
            var uvp = frameSize + (j shr 1) * width
            var v = 0

            for (i in 0 until width) {
                val yRaw = (0xff and nv21[yp].toInt()) - 16
                val y = if (yRaw < 0) 0 else yRaw

                if (i and 1 == 0) {
                    v = (0xff and nv21[uvp].toInt()) - 128
                    uvp += 2 // skip U component (not needed for Red)
                }

                val rRaw = 1192 * y + 1634 * v
                val r = when {
                    rRaw < 0 -> 0
                    rRaw > MAX_SCALED_RED -> MAX_SCALED_RED
                    else -> rRaw
                }

                redSum += (r shr 10) and 0xff
                yp++
            }
        }

        return (redSum / frameSize).toInt()
    }
}
