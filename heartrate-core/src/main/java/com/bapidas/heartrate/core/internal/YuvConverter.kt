package com.bapidas.heartrate.core.internal

internal object YuvConverter {

    fun toNv21(yPlane: ByteArray, uPlane: ByteArray, vPlane: ByteArray): ByteArray {
        val nv21 = ByteArray(yPlane.size + uPlane.size + vPlane.size)
        yPlane.copyInto(nv21, destinationOffset = 0)
        vPlane.copyInto(nv21, destinationOffset = yPlane.size)
        uPlane.copyInto(nv21, destinationOffset = yPlane.size + vPlane.size)
        return nv21
    }
}
