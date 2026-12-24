package com.bapidas.heartrate.ai.api

/**
 * Structured input sent to [HeartRateAiEngine.analyze].
 * Keep all numeric computation in your algorithm layer; pass verified metrics here.
 */
data class HeartRateAnalysisRequest(
    val bpm: Int,
    val recentBpms: List<Int> = emptyList(),
    val contextNote: String? = null
)
