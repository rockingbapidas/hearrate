package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest

/**
 * Builds concise, grounded prompts for Gemini Nano.
 */
internal object HeartRatePromptBuilder {

    fun build(request: HeartRateAnalysisRequest): String {
        val trendLine = if (request.recentBpms.isNotEmpty()) {
            val average = request.recentBpms.average().toInt()
            "Recent readings (BPM): ${request.recentBpms.joinToString(", ")} (average: $average BPM)."
        } else {
            "No previous readings provided."
        }

        val contextLine = request.contextNote
            ?.takeIf { it.isNotBlank() }
            ?.let { "User context: $it." }
            ?: "User context: general measurement."

        return buildString {
            appendLine("You are a concise wellness assistant explaining a camera PPG heart rate reading.")
            appendLine("Rules:")
            appendLine("- Use ONLY the numbers provided below; do not invent statistics.")
            appendLine("- Do NOT diagnose medical conditions or give emergency instructions as a certainty.")
            appendLine("- Keep the summary to 1-2 short sentences and provide 2-3 practical tips.")
            appendLine()
            appendLine("Current reading: ${request.bpm} BPM.")
            appendLine(trendLine)
            appendLine(contextLine)
        }.trim()
    }
}
