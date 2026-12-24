package com.bapidas.heartrate.core

import android.util.Log
import com.bapidas.heartrate.camera.CameraSupport
import com.bapidas.heartrate.camera.PreviewListener
import com.bapidas.heartrate.core.api.HeartRateCoreEngine
import com.bapidas.heartrate.core.api.HeartRateCoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Coordinates camera preview events and countdown timer, delegating all pulse-detection math
 * to the `:heartrate-core` public API ([HeartRateCoreEngine]).
 */
class HeartRate(
    private val mCameraSupport: CameraSupport,
    private val coreEngine: HeartRateCoreEngine = HeartRateCoreFactory.create()
) : HeartSupport, PreviewListener {

    private var mTimerListener: TimerListener? = null
    private var mPulseListener: PulseListener? = null

    private var timeLimit: Long = 0
    private var measurementJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val processing = AtomicBoolean(false)

    override fun startPulseCheck(timeLimit: Long): HeartSupport {
        this.timeLimit = timeLimit
        startMeasurement()
        return this
    }

    override fun startPulseCheck(): HeartSupport {
        startMeasurement()
        return this
    }

    private fun startMeasurement() {
        if (!mCameraSupport.isCameraInUse) {
            coreEngine.reset()
            mCameraSupport.open().addOnPreviewListener(this)
            mTimerListener?.onTimerStarted()
            startTimer()
        } else {
            Log.e(TAG, "Camera is already in use")
        }
    }

    override fun addOnResultListener(pulseListener: PulseListener): HeartSupport {
        mPulseListener = pulseListener
        return this
    }

    override fun addOnTimerListener(timerListener: TimerListener): HeartSupport {
        mTimerListener = timerListener
        return this
    }

    override fun stopPulseCheck() {
        if (mCameraSupport.isCameraInUse) {
            mCameraSupport.close()
            measurementJob?.cancel()
            mTimerListener?.onTimerStopped()
        }
    }

    override fun onPreviewData(data: ByteArray?) {
        // Not used in current implementation
    }

    override fun onPreviewCount(count: Int) {
        if (!processing.compareAndSet(false, true)) return
        try {
            val bpm = coreEngine.processRedAverage(count)
            if (bpm != null) {
                mPulseListener?.onPulseResult(bpm.toString())
            }
        } finally {
            processing.set(false)
        }
    }

    private fun startTimer() {
        if (timeLimit <= 0) return

        measurementJob?.cancel()
        measurementJob = scope.launch {
            var remaining = timeLimit
            while (remaining > 0) {
                mTimerListener?.onTimerRunning(remaining)
                delay(500)
                remaining -= 500
            }
            withContext(Dispatchers.Main) {
                stopPulseCheck()
            }
        }
    }

    companion object {
        private val TAG = HeartRate::class.java.simpleName
    }
}
