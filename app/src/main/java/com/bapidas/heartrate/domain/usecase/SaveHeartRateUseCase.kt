package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.HeartRateRecord
import com.bapidas.heartrate.domain.repository.HistoryRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class SaveHeartRateUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(
        bpm: String,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val date = SimpleDateFormat(DATE_PATTERN, Locale.ENGLISH).format(Date(timestampMillis))
        val time = SimpleDateFormat(TIME_PATTERN, Locale.ENGLISH).format(Date(timestampMillis))
        historyRepository.saveRecord(
            HeartRateRecord(
                bpm = bpm,
                date = date,
                time = time
            )
        )
    }

    private companion object {
        const val DATE_PATTERN = "dd/MM/yyyy"
        const val TIME_PATTERN = "hh:mm a"
    }
}
