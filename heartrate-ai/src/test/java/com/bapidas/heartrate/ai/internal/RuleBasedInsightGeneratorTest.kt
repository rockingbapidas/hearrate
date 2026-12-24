package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest
import com.bapidas.heartrate.ai.api.InsightSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleBasedInsightGeneratorTest {

    @Test
    fun `classifies resting normal bpm with trend`() {
        val insight = RuleBasedInsightGenerator.generate(
            HeartRateAnalysisRequest(bpm = 72, recentBpms = listOf(70, 72, 74))
        )

        assertEquals("Resting Normal", insight.zoneLabel)
        assertEquals(InsightSource.RULE_BASED_FALLBACK, insight.source)
        assertTrue(insight.summary.contains("72 BPM"))
        assertTrue(insight.tips.isNotEmpty())
    }

    @Test
    fun `classifies low and elevated zones`() {
        assertEquals("Low", RuleBasedInsightGenerator.generate(HeartRateAnalysisRequest(bpm = 52)).zoneLabel)
        assertEquals("Slightly Elevated", RuleBasedInsightGenerator.generate(HeartRateAnalysisRequest(bpm = 110)).zoneLabel)
        assertEquals("Elevated", RuleBasedInsightGenerator.generate(HeartRateAnalysisRequest(bpm = 135)).zoneLabel)
    }
}
