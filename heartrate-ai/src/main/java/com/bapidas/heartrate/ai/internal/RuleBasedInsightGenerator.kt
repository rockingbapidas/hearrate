package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.HeartRateAiInsight
import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest
import com.bapidas.heartrate.ai.api.InsightSource

/**
 * Deterministic offline fallback used when Gemini Nano is unavailable or fails.
 */
internal object RuleBasedInsightGenerator {

    fun generate(request: HeartRateAnalysisRequest): HeartRateAiInsight {
        val bpm = request.bpm
        val trendSuffix = buildTrendSuffix(bpm, request.recentBpms)

        val (zoneLabel, baseSummary, tips) = when {
            bpm < 60 -> Triple(
                "Low",
                "Your reading of $bpm BPM is below the typical 60–100 BPM adult resting range.$trendSuffix",
                listOf(
                    "If you feel fine, a lower rate can be normal for athletic or deeply relaxed people.",
                    "Retake the reading after sitting still for a minute with your finger firmly over the lens.",
                    "Consult a healthcare professional if you feel dizzy, faint, or unusually tired."
                )
            )
            bpm <= 100 -> Triple(
                "Resting Normal",
                "Your reading of $bpm BPM falls within the typical 60–100 BPM adult resting range.$trendSuffix",
                listOf(
                    "Track readings around the same time each day to establish your personal baseline.",
                    "Stay hydrated and maintain consistent sleep to support steady resting rates."
                )
            )
            bpm <= 120 -> Triple(
                "Slightly Elevated",
                "Your reading of $bpm BPM is slightly above the typical 60–100 BPM adult resting range.$trendSuffix",
                listOf(
                    "Recent activity, caffeine, stress, or poor sleep can temporarily raise your heart rate.",
                    "Take a few slow deep breaths and re-measure after resting quietly for 5 minutes."
                )
            )
            else -> Triple(
                "Elevated",
                "Your reading of $bpm BPM is notably above the typical 60–100 BPM adult resting range.$trendSuffix",
                listOf(
                    "Sit down, hydrate, and rest quietly before re-measuring to rule out motion artifacts.",
                    "If your heart rate stays high at rest or comes with discomfort, seek medical advice."
                )
            )
        }

        return HeartRateAiInsight(
            zoneLabel = zoneLabel,
            summary = baseSummary,
            tips = tips,
            source = InsightSource.RULE_BASED_FALLBACK
        )
    }

    private fun buildTrendSuffix(currentBpm: Int, recentBpms: List<Int>): String {
        if (recentBpms.isEmpty()) return ""
        val avg = recentBpms.average().toInt()
        val delta = currentBpm - avg
        return when {
            delta >= 8 -> " This is $delta BPM higher than your recent average of $avg BPM."
            delta <= -8 -> " This is ${-delta} BPM lower than your recent average of $avg BPM."
            else -> " This is consistent with your recent average of $avg BPM."
        }
    }
}
