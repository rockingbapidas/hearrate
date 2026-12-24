package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.AiAvailability
import com.bapidas.heartrate.ai.api.AiModelDownloadState
import com.bapidas.heartrate.ai.api.InsightSource
import com.bapidas.heartrate.ai.api.LocalSlmClient
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.ExperimentalGenAiApi
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Feature
import com.google.mlkit.genai.prompt.GenerateContentRequest
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateTypedContentRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

internal class GeminiNanoClient(
    private val modelProvider: () -> GenerativeModel = { Generation.getClient() }
) : LocalSlmClient {

    override val source: InsightSource = InsightSource.GEMINI_NANO

    private val model: GenerativeModel by lazy(modelProvider)

    override suspend fun checkAvailability(): AiAvailability {
        return try {
            when (model.checkStatus()) {
                FeatureStatus.AVAILABLE -> AiAvailability.Available
                FeatureStatus.DOWNLOADABLE -> AiAvailability.Downloadable
                FeatureStatus.DOWNLOADING -> AiAvailability.Downloading
                else -> AiAvailability.Unavailable
            }
        } catch (_: Throwable) {
            AiAvailability.Unavailable
        }
    }

    override fun downloadModel(): Flow<AiModelDownloadState> = try {
        model.download().map { status ->
            when (status) {
                is DownloadStatus.DownloadStarted -> AiModelDownloadState.Started
                is DownloadStatus.DownloadProgress -> AiModelDownloadState.Progress(status.totalBytesDownloaded)
                DownloadStatus.DownloadCompleted -> AiModelDownloadState.Completed
                is DownloadStatus.DownloadFailed -> AiModelDownloadState.Failed(
                    status.e.message ?: "Model download failed"
                )
            }
        }
    } catch (t: Throwable) {
        flow { emit(AiModelDownloadState.Failed(t.message ?: "Model download unavailable")) }
    }

    override suspend fun warmup() {
        runCatching { model.warmup() }
    }

    @OptIn(ExperimentalGenAiApi::class)
    override suspend fun generateStructured(prompt: String): HeartRateInsightSchema? {
        if (!model.getAvailableFeatures().contains(Feature.STRUCTURED_OUTPUT)) {
            return null
        }
        val baseRequest = GenerateContentRequest.Builder(TextPart(prompt))
            .apply {
                temperature = 0.2f
                maxOutputTokens = 256
            }
            .build()
        val typedRequest = generateTypedContentRequest(
            generateContentRequest = baseRequest,
            outputClass = HeartRateInsightSchema::class
        )
        val response = model.generateContent(typedRequest)
        return response.candidates.firstOrNull()?.response
    }

    override suspend fun generateText(prompt: String): String? {
        val response = model.generateContent(prompt)
        return response.candidates.firstOrNull()?.text?.takeIf { it.isNotBlank() }
    }

    override fun generateTextStream(prompt: String): Flow<String> {
        return model.generateContentStream(prompt).map { chunk ->
            chunk.candidates.firstOrNull()?.text.orEmpty()
        }
    }

    override fun close() {
        runCatching { model.close() }
    }
}
