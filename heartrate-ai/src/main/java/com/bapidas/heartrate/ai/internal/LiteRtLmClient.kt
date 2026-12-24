package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.AiAvailability
import com.bapidas.heartrate.ai.api.AiModelDownloadState
import com.bapidas.heartrate.ai.api.InsightSource
import com.bapidas.heartrate.ai.api.LocalSlmClient
import com.bapidas.heartrate.ai.api.LocalSlmConfig
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.Message
import com.google.ai.edge.litertlm.MessageCallback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Self-hosted local SLM runtime backed by LiteRT-LM (`.litertlm` models such as Gemma / Qwen / Phi).
 * Runs on devices that do not support AICore / Gemini Nano.
 */
internal class LiteRtLmClient(
    private val config: LocalSlmConfig
) : LocalSlmClient {

    override val source: InsightSource = InsightSource.LOCAL_SLM_LITERT

    private val engineMutex = Mutex()
    private val isDownloading = AtomicBoolean(false)
    private var engine: Engine? = null

    private fun modelFileExists(): Boolean {
        val file = File(config.modelPath)
        return file.exists() && file.isFile && file.length() > 0L
    }

    override suspend fun checkAvailability(): AiAvailability = when {
        modelFileExists() -> AiAvailability.Available
        isDownloading.get() -> AiAvailability.Downloading
        !config.modelDownloadUrl.isNullOrBlank() -> AiAvailability.Downloadable
        else -> AiAvailability.Unavailable
    }

    override fun downloadModel(): Flow<AiModelDownloadState> = flow {
        if (modelFileExists()) {
            emit(AiModelDownloadState.Completed)
            return@flow
        }

        val urlString = config.modelDownloadUrl?.takeIf { it.isNotBlank() }
        if (urlString == null) {
            emit(
                AiModelDownloadState.Failed(
                    "No modelDownloadUrl configured. Set LocalSlmConfig.modelDownloadUrl or copy a .litertlm model to: ${config.modelPath}"
                )
            )
            return@flow
        }

        if (!isDownloading.compareAndSet(false, true)) {
            emit(AiModelDownloadState.Failed("Model download is already in progress"))
            return@flow
        }

        val targetFile = File(config.modelPath)
        val tempFile = File("${config.modelPath}.tmp")
        var connection: HttpURLConnection? = null

        try {
            targetFile.parentFile?.mkdirs()
            if (tempFile.exists()) tempFile.delete()

            emit(AiModelDownloadState.Started)

            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                config.authToken?.takeIf { it.isNotBlank() }?.let { token ->
                    setRequestProperty("Authorization", "Bearer $token")
                }
            }

            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                emit(AiModelDownloadState.Failed("Download failed with HTTP $responseCode"))
                return@flow
            }

            var totalBytes = 0L
            var lastReportedBytes = 0L
            val buffer = ByteArray(BUFFER_SIZE_BYTES)

            connection.inputStream.use { input ->
                tempFile.outputStream().use { output ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        totalBytes += read
                        if (totalBytes - lastReportedBytes >= PROGRESS_EMIT_STEP_BYTES) {
                            lastReportedBytes = totalBytes
                            emit(AiModelDownloadState.Progress(totalBytes))
                        }
                    }
                    output.flush()
                }
            }

            if (totalBytes <= 0L) {
                tempFile.delete()
                emit(AiModelDownloadState.Failed("Downloaded model file was empty"))
                return@flow
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.delete()
                emit(AiModelDownloadState.Failed("Failed to move downloaded model into place"))
                return@flow
            }

            if (totalBytes != lastReportedBytes) {
                emit(AiModelDownloadState.Progress(totalBytes))
            }
            emit(AiModelDownloadState.Completed)
        } catch (t: Throwable) {
            tempFile.delete()
            emit(AiModelDownloadState.Failed(t.message ?: "Model download failed"))
        } finally {
            connection?.disconnect()
            isDownloading.set(false)
        }
    }.flowOn(Dispatchers.IO)

    override suspend fun warmup() {
        if (!modelFileExists()) return
        withContext(Dispatchers.IO) {
            runCatching { getOrInitEngine() }
        }
    }

    override suspend fun generateStructured(prompt: String): HeartRateInsightSchema? = null

    override suspend fun generateText(prompt: String): String? = withContext(Dispatchers.IO) {
        if (!modelFileExists()) return@withContext null
        val initialized = getOrInitEngine() ?: return@withContext null
        initialized.createConversation().use { conversation ->
            val response = conversation.sendMessage(
                text = prompt,
                maxOutputToken = config.maxOutputTokens
            )
            response.toString().trim().takeIf { it.isNotEmpty() }
        }
    }

    override fun generateTextStream(prompt: String): Flow<String> = callbackFlow {
        if (!modelFileExists()) {
            close()
            return@callbackFlow
        }
        val initialized = withContext(Dispatchers.IO) { getOrInitEngine() }
        if (initialized == null) {
            close()
            return@callbackFlow
        }
        val conversation = initialized.createConversation()
        conversation.sendMessageStream(
            message = Message.user(prompt),
            callback = object : MessageCallback {
                override fun onMessage(message: Message) {
                    val chunk = message.toString()
                    if (chunk.isNotEmpty()) {
                        trySend(chunk)
                    }
                }

                override fun onDone() {
                    conversation.close()
                    close()
                }

                override fun onError(throwable: Throwable) {
                    conversation.close()
                    close(throwable)
                }
            },
            maxOutputToken = config.maxOutputTokens
        )
        awaitClose {
            runCatching { conversation.close() }
        }
    }

    private suspend fun getOrInitEngine(): Engine? = engineMutex.withLock {
        engine?.takeIf { it.isInitialized() }?.let { return@withLock it }
        return@withLock runCatching {
            val engineConfig = EngineConfig(
                modelPath = config.modelPath,
                backend = Backend.CPU(),
                maxNumTokens = config.maxNumTokens,
                cacheDir = config.cacheDir
            )
            Engine(engineConfig).also {
                it.initialize()
                engine = it
            }
        }.getOrNull()
    }

    override fun close() {
        runCatching { engine?.close() }
        engine = null
    }

    private companion object {
        const val CONNECT_TIMEOUT_MS = 15_000
        const val READ_TIMEOUT_MS = 60_000
        const val BUFFER_SIZE_BYTES = 16 * 1024
        const val PROGRESS_EMIT_STEP_BYTES = 256 * 1024L
    }
}
