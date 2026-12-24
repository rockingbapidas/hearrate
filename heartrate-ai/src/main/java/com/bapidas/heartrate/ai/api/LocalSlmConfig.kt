package com.bapidas.heartrate.ai.api

/**
 * Configuration for the bundled/downloaded LiteRT-LM local SLM runtime.
 *
 * Place a quantized `.litertlm` model file (e.g., Gemma 3 1B IT int4) at [modelPath]
 * or supply [modelDownloadUrl] to download it on demand over HTTP/HTTPS.
 */
data class LocalSlmConfig(
    val modelPath: String,
    val modelDownloadUrl: String? = null,
    val authToken: String? = null,
    val maxNumTokens: Int = DEFAULT_MAX_NUM_TOKENS,
    val maxOutputTokens: Int = DEFAULT_MAX_OUTPUT_TOKENS,
    val cacheDir: String? = null
) {
    companion object {
        const val DEFAULT_MODEL_FILE_NAME = "heartrate-slm.litertlm"
        const val DEFAULT_MAX_NUM_TOKENS = 1024
        const val DEFAULT_MAX_OUTPUT_TOKENS = 256
    }
}
