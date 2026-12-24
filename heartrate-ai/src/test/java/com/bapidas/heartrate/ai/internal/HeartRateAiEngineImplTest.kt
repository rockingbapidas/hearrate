package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.AiAvailability
import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest
import com.bapidas.heartrate.ai.api.InsightSource
import com.bapidas.heartrate.ai.api.LocalSlmClient
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.kotlin.any

class HeartRateAiEngineImplTest {

    private lateinit var geminiClient: LocalSlmClient
    private lateinit var liteRtClient: LocalSlmClient
    private lateinit var engine: HeartRateAiEngineImpl

    @Before
    fun setUp() {
        geminiClient = mock(LocalSlmClient::class.java)
        liteRtClient = mock(LocalSlmClient::class.java)
        `when`(geminiClient.source).thenReturn(InsightSource.GEMINI_NANO)
        `when`(liteRtClient.source).thenReturn(InsightSource.LOCAL_SLM_LITERT)
        engine = HeartRateAiEngineImpl(listOf(geminiClient, liteRtClient))
    }

    @Test
    fun `analyze prefers Gemini Nano structured output when available`() = runTest {
        `when`(geminiClient.checkAvailability()).thenReturn(AiAvailability.Available)
        `when`(geminiClient.generateStructured(any())).thenReturn(
            HeartRateInsightSchema(
                zoneLabel = "Resting Normal",
                summary = "Your 74 BPM reading is steady.",
                tips = listOf("Stay hydrated", "Keep tracking daily")
            )
        )

        val result = engine.analyze(HeartRateAnalysisRequest(bpm = 74))

        assertEquals(InsightSource.GEMINI_NANO, result.source)
        assertEquals("Resting Normal", result.zoneLabel)
        assertEquals("Your 74 BPM reading is steady.", result.summary)
    }

    @Test
    fun `analyze falls back to LiteRT-LM when Gemini Nano is unavailable`() = runTest {
        `when`(geminiClient.checkAvailability()).thenReturn(AiAvailability.Unavailable)
        `when`(liteRtClient.checkAvailability()).thenReturn(AiAvailability.Available)
        `when`(liteRtClient.generateStructured(any())).thenReturn(null)
        `when`(liteRtClient.generateText(any())).thenReturn("Local SLM analysis for 74 BPM.")

        val result = engine.analyze(HeartRateAnalysisRequest(bpm = 74))

        assertEquals(InsightSource.LOCAL_SLM_LITERT, result.source)
        assertEquals("Local SLM analysis for 74 BPM.", result.summary)
    }

    @Test
    fun `analyze falls back to rule-based generator when all models are unavailable`() = runTest {
        `when`(geminiClient.checkAvailability()).thenReturn(AiAvailability.Unavailable)
        `when`(liteRtClient.checkAvailability()).thenReturn(AiAvailability.Unavailable)

        val result = engine.analyze(HeartRateAnalysisRequest(bpm = 74))

        assertEquals(InsightSource.RULE_BASED_FALLBACK, result.source)
        assertEquals("Resting Normal", result.zoneLabel)
    }

    @Test
    fun `analyze falls back to LiteRT-LM when Gemini Nano throws`() = runTest {
        `when`(geminiClient.checkAvailability()).thenReturn(AiAvailability.Available)
        `when`(geminiClient.generateStructured(any())).thenThrow(RuntimeException("AICore busy"))
        `when`(liteRtClient.checkAvailability()).thenReturn(AiAvailability.Available)
        `when`(liteRtClient.generateStructured(any())).thenReturn(null)
        `when`(liteRtClient.generateText(any())).thenReturn("Fallback from LiteRT-LM.")

        val result = engine.analyze(HeartRateAnalysisRequest(bpm = 74))

        assertEquals(InsightSource.LOCAL_SLM_LITERT, result.source)
        assertEquals("Fallback from LiteRT-LM.", result.summary)
    }

    @Test
    fun `analyzeStream emits chunks from active client`() = runTest {
        `when`(geminiClient.checkAvailability()).thenReturn(AiAvailability.Unavailable)
        `when`(liteRtClient.checkAvailability()).thenReturn(AiAvailability.Available)
        `when`(liteRtClient.generateTextStream(any())).thenReturn(flowOf("Steady ", "74 BPM."))

        val chunks = engine.analyzeStream(HeartRateAnalysisRequest(bpm = 74)).toList()

        assertEquals(listOf("Steady ", "74 BPM."), chunks)
    }

    @Test
    fun `close releases all clients`() {
        engine.close()
        verify(geminiClient).close()
        verify(liteRtClient).close()
    }
}
