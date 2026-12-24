package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.HeartRateInsight
import com.bapidas.heartrate.domain.repository.HeartRateInsightRepository
import com.bapidas.heartrate.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

class AnalyzeHeartRateUseCase @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val insightRepository: HeartRateInsightRepository
) {
    suspend operator fun invoke(bpmString: String): HeartRateInsight {
        val bpm = bpmString.toIntOrNull() ?: 0
        val recentBpms = historyRepository.getHistoryWithLimit(RECENT_HISTORY_LIMIT)
            .firstOrNull()
            ?.mapNotNull { it.bpm.toIntOrNull() }
            .orEmpty()
        return insightRepository.analyze(bpm = bpm, recentBpms = recentBpms)
    }

    private companion object {
        const val RECENT_HISTORY_LIMIT = 5
    }
}
