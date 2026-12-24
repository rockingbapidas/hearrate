package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.AiAvailability
import com.bapidas.heartrate.ai.api.AiModelDownloadState
import com.bapidas.heartrate.ai.api.HeartRateAiEngine
import com.bapidas.heartrate.ai.api.HeartRateAiInsight
import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest
import com.bapidas.heartrate.ai.api.LocalSlmClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow

/**
 * Orchestrates multiple on-device SLM backends in priority order
 * (e.g., Gemini Nano -> LiteRT-LM local `.litertlm` model -> deterministic rule-based fallback).
 */
internal class HeartRateAiEngineImpl(
    private val clients: List<LocalSlmClient>
) : HeartRateAiEngine {

    constructor(slmClient: LocalSlmClient) : this(listOf(slmClient))

    override suspend fun checkAvailability(): AiAvailability {
        var best: AiAvailability = AiAvailability.Unavailable
        for (client in clients) {
            when (val status = client.checkAvailability()) {
                AiAvailability.Available -> return AiAvailability.Available
                AiAvailability.Downloading -> best = AiAvailability.Downloading
                AiAvailability.Downloadable -> if (best == AiAvailability.Unavailable) best = status
                AiAvailability.Unavailable -> Unit
            }
        }
        return best
    }

    override fun downloadModel(): Flow<AiModelDownloadState> = flow {
        val downloadable = clients.firstOrNull { it.checkAvailability() == AiAvailability.Downloadable }
        if (downloadable == null) {
            emit(AiModelDownloadState.Failed("No downloadable SLM backend available"))
            return@flow
        }
        downloadable.downloadModel().collect { emit(it) }
    }

    override suspend fun warmup() {
        val active = findAvailableClient() ?: return
        active.warmup()
    }

    override suspend fun analyze(request: HeartRateAnalysisRequest): HeartRateAiInsight {
        val fallback = RuleBasedInsightGenerator.generate(request)
        val prompt = HeartRatePromptBuilder.build(request)

        for (client in clients) {
            if (client.checkAvailability() != AiAvailability.Available) continue
            val insight = runClientAnalysis(client, prompt, fallback)
            if (insight != null) return insight
        }
        return fallback
    }

    private suspend fun runClientAnalysis(
        client: LocalSlmClient,
        prompt: String,
        fallback: HeartRateAiInsight
    ): HeartRateAiInsight? = try {
        val structured = client.generateStructured(prompt)
        if (structured != null && structured.summary.isNotBlank()) {
            HeartRateAiInsight(
                zoneLabel = structured.zoneLabel.ifBlank { fallback.zoneLabel },
                summary = structured.summary.trim(),
                tips = structured.tips.filter { it.isNotBlank() }.ifEmpty { fallback.tips },
                source = client.source
            )
        } else {
            val text = client.generateText(prompt)
            if (text != null) {
                fallback.copy(
                    summary = text.trim(),
                    source = client.source
                )
            } else {
                null
            }
        }
    } catch (_: Throwable) {
        null
    }

    override fun analyzeStream(request: HeartRateAnalysisRequest): Flow<String> {
        val prompt = HeartRatePromptBuilder.build(request)
        return flow {
            val active = findAvailableClient()
            if (active == null) {
                emit(RuleBasedInsightGenerator.generate(request).summary)
                return@flow
            }
            active.generateTextStream(prompt)
                .catch { emit(RuleBasedInsightGenerator.generate(request).summary) }
                .collect { chunk ->
                    if (chunk.isNotEmpty()) emit(chunk)
                }
        }
    }

    private suspend fun findAvailableClient(): LocalSlmClient? {
        return clients.firstOrNull { it.checkAvailability() == AiAvailability.Available }
    }

    override fun close() {
        clients.forEach { it.close() }
    }
}
