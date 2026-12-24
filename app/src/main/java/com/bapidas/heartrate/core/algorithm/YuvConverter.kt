package com.bapidas.heartrate.core.algorithm

/**
 * Pure Kotlin helper for assembling Y, U, and V plane buffers into an NV21 byte array.
 * Completely independent of Android's `Image` class and all app layers.
 */
object YuvConverter {

    /**
     * Combines Y, U, and V plane arrays into NV21 layout (`YYYY VUVU`).
     */
    fun toNv21(yPlane: ByteArray, uPlane: ByteArray, vPlane: ByteArray): ByteArray {
        val nv21 = ByteArray(yPlane.size + uPlane.size + vPlane.size)
        yPlane.copyInto(nv21, destinationOffset = 0)
        vPlane.copyInto(nv21, destinationOffset = yPlane.size)
        uPlane.copyInto(nv21, destinationOffset = yPlane.size + vPlane.size)
        return nv21
    }
}
