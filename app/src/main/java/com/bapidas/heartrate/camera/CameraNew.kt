package com.bapidas.heartrate.camera

import android.content.Context
import android.media.Image
import android.os.PowerManager
import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.ProcessLifecycleOwner
import com.bapidas.heartrate.core.algorithm.RedChannelAnalyzer
import com.bapidas.heartrate.core.algorithm.YuvConverter
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * CameraX-based frame source. Extracts raw Y/U/V plane bytes from `android.media.Image`
 * and delegates all frame conversion and red-channel analysis to `core/algorithm`.
 */
class CameraNew(
    private val context: Context
) : CameraSupport {

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var cameraExecutor: ExecutorService? = null

    private var mPreviewListener: PreviewListener? = null
    private var mWakeLock: PowerManager.WakeLock? = null

    private var _isCameraInUse = false
    override val isCameraInUse: Boolean
        get() = _isCameraInUse

    init {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        mWakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "HeartRate:CameraWakeLock"
        )
    }

    @OptIn(ExperimentalGetImage::class)
    override fun open(): CameraSupport {
        if (_isCameraInUse) return this

        cameraExecutor = Executors.newSingleThreadExecutor()
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                // Use a small resolution for pulse detection to save processing power
                imageAnalysis = ImageAnalysis.Builder()
                    .setTargetResolution(Size(176, 144))
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis?.setAnalyzer(cameraExecutor!!) { imageProxy ->
                    val image = imageProxy.image
                    if (image != null && mPreviewListener != null) {
                        try {
                            val data = image.toNv21Bytes()
                            mPreviewListener?.onPreviewData(data)

                            val value = RedChannelAnalyzer.calculateAverageRed(
                                data.clone(),
                                image.width,
                                image.height
                            )
                            mPreviewListener?.onPreviewCount(value)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error during image processing", e)
                        }
                    }
                    imageProxy.close()
                }

                cameraProvider?.unbindAll()
                camera = cameraProvider?.bindToLifecycle(
                    ProcessLifecycleOwner.get(),
                    cameraSelector,
                    imageAnalysis
                )

                // Enable Torch - essential for heart rate measurement via finger
                camera?.cameraControl?.enableTorch(true)

                if (mWakeLock?.isHeld == false) {
                    mWakeLock?.acquire(10 * 60 * 1000L)
                }
                _isCameraInUse = true
            } catch (e: Exception) {
                Log.e(TAG, "Failed to bind CameraX use cases", e)
                _isCameraInUse = false
            }
        }, ContextCompat.getMainExecutor(context))

        return this
    }

    override fun close() {
        try {
            camera?.cameraControl?.enableTorch(false)
            cameraProvider?.unbindAll()
            cameraExecutor?.shutdown()

            camera = null
            imageAnalysis = null
            cameraExecutor = null

            if (mWakeLock?.isHeld == true) {
                mWakeLock?.release()
            }
            _isCameraInUse = false
        } catch (e: Exception) {
            Log.e(TAG, "Error while closing camera", e)
        }
    }

    override fun addOnPreviewListener(callBack: PreviewListener) {
        mPreviewListener = callBack
    }

    private fun Image.toNv21Bytes(): ByteArray {
        val yBuffer = planes[0].buffer
        val uBuffer = planes[1].buffer
        val vBuffer = planes[2].buffer

        val yPlane = ByteArray(yBuffer.remaining()).also { yBuffer.get(it) }
        val uPlane = ByteArray(uBuffer.remaining()).also { uBuffer.get(it) }
        val vPlane = ByteArray(vBuffer.remaining()).also { vBuffer.get(it) }

        return YuvConverter.toNv21(yPlane = yPlane, uPlane = uPlane, vPlane = vPlane)
    }

    companion object {
        private const val TAG = "CameraNew"
    }
}
