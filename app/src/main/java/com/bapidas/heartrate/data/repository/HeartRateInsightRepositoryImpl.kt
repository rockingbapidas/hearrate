package com.bapidas.heartrate.data.repository

import com.bapidas.heartrate.ai.api.HeartRateAiEngine
import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest
import com.bapidas.heartrate.ai.api.InsightSource
import com.bapidas.heartrate.domain.model.HeartRateInsight
import com.bapidas.heartrate.domain.model.HeartRateInsightSource
import com.bapidas.heartrate.domain.repository.HeartRateInsightRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HeartRateInsightRepositoryImpl @Inject constructor(
    private val aiEngine: HeartRateAiEngine
) : HeartRateInsightRepository {

    override suspend fun analyze(bpm: Int, recentBpms: List<Int>): HeartRateInsight {
        val insight = aiEngine.analyze(
            HeartRateAnalysisRequest(
                bpm = bpm,
                recentBpms = recentBpms
            )
        )
        return HeartRateInsight(
            zoneLabel = insight.zoneLabel,
            summary = insight.summary,
            tips = insight.tips,
            source = insight.source.toDomainSource(),
            disclaimer = insight.disclaimer
        )
    }

    override fun close() {
        aiEngine.close()
    }

    private fun InsightSource.toDomainSource(): HeartRateInsightSource = when (this) {
        InsightSource.GEMINI_NANO -> HeartRateInsightSource.GEMINI_NANO
        InsightSource.LOCAL_SLM_LITERT -> HeartRateInsightSource.LOCAL_SLM
        InsightSource.RULE_BASED_FALLBACK -> HeartRateInsightSource.OFFLINE_GUIDE
    }
}
