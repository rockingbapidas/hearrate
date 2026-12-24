package com.bapidas.heartrate.ai.api

import com.bapidas.heartrate.ai.internal.HeartRateInsightSchema
import kotlinx.coroutines.flow.Flow

/**
 * Internal contract implemented by each on-device SLM backend (Gemini Nano, LiteRT-LM, etc.).
 */
internal interface LocalSlmClient {
    val source: InsightSource
    suspend fun checkAvailability(): AiAvailability
    fun downloadModel(): Flow<AiModelDownloadState>
    suspend fun warmup()
    suspend fun generateStructured(prompt: String): HeartRateInsightSchema?
    suspend fun generateText(prompt: String): String?
    fun generateTextStream(prompt: String): Flow<String>
    fun close()
}