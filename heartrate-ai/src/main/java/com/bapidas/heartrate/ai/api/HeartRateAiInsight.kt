package com.bapidas.heartrate.ai.api

/**
 * Identifies which engine produced the insight.
 */
enum class InsightSource {
    GEMINI_NANO,
    LOCAL_SLM_LITERT,
    RULE_BASED_FALLBACK
}

/**
 * Structured analysis returned by [HeartRateAiEngine].
 */
data class HeartRateAiInsight(
    val zoneLabel: String,
    val summary: String,
    val tips: List<String>,
    val source: InsightSource,
    val disclaimer: String = DEFAULT_DISCLAIMER
) {
    companion object {
        const val DEFAULT_DISCLAIMER =
            "Informational only — camera PPG is not a medical device and cannot diagnose conditions."
    }
}
