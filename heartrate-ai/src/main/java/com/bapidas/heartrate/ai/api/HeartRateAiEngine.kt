package com.bapidas.heartrate.ai.api

import kotlinx.coroutines.flow.Flow

/**
 * Public API for communicating with the local heart-rate SLM module.
 *
 * Callers depend only on this interface and the models in `com.bapidas.heartrate.ai.api`.
 * Runtime details (ML Kit GenAI Prompt API / Gemini Nano, structured output, fallback logic)
 * remain encapsulated inside the module.
 */
interface HeartRateAiEngine {
    suspend fun checkAvailability(): AiAvailability
    fun downloadModel(): Flow<AiModelDownloadState>
    suspend fun warmup()
    suspend fun analyze(request: HeartRateAnalysisRequest): HeartRateAiInsight
    fun analyzeStream(request: HeartRateAnalysisRequest): Flow<String>
    fun close()
}
