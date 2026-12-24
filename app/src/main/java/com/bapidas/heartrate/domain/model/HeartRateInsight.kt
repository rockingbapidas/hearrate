package com.bapidas.heartrate.domain.model

enum class HeartRateInsightSource {
    GEMINI_NANO,
    LOCAL_SLM,
    OFFLINE_GUIDE
}

data class HeartRateInsight(
    val zoneLabel: String,
    val summary: String,
    val tips: List<String>,
    val source: HeartRateInsightSource,
    val disclaimer: String
)
