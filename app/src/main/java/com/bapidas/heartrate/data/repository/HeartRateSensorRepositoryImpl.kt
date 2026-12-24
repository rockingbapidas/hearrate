package com.bapidas.heartrate.data.repository

import com.bapidas.heartrate.core.HeartSupport
import com.bapidas.heartrate.core.PulseListener
import com.bapidas.heartrate.core.TimerListener
import com.bapidas.heartrate.domain.model.MeasurementEvent
import com.bapidas.heartrate.domain.repository.HeartRateSensorRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HeartRateSensorRepositoryImpl @Inject constructor(
    private val heartSupport: HeartSupport
) : HeartRateSensorRepository {

    override fun observeMeasurement(timeLimitMillis: Long): Flow<MeasurementEvent> = callbackFlow {
        heartSupport
            .addOnResultListener(object : PulseListener {
                override fun onPulseResult(pulse: String) {
                    val formatted = if (pulse.length == 2) "0$pulse" else pulse
                    trySend(MeasurementEvent.Pulse(formatted))
                }
            })
            .addOnTimerListener(object : TimerListener {
                override fun onTimerStarted() {
                    trySend(MeasurementEvent.Started)
                }

                override fun onTimerRunning(milliSecond: Long) {
                    val elapsed = (timeLimitMillis - milliSecond).coerceIn(0L, timeLimitMillis)
                    val percent = if (timeLimitMillis > 0L) {
                        (elapsed * 100 / timeLimitMillis).toInt()
                    } else {
                        0
                    }
                    trySend(MeasurementEvent.Progress(percent))
                }

                override fun onTimerStopped() {
                    trySend(MeasurementEvent.Stopped)
                    close()
                }
            })
            .startPulseCheck(timeLimitMillis)

        awaitClose {
            heartSupport.stopPulseCheck()
        }
    }

    override fun stopMeasurement() {
        heartSupport.stopPulseCheck()
    }
}
