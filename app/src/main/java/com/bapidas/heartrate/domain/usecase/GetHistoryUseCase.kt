package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.HeartRateRecord
import com.bapidas.heartrate.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    operator fun invoke(): Flow<List<HeartRateRecord>> = historyRepository.getAllHistory()
}
