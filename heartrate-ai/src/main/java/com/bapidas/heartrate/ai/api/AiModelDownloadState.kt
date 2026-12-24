package com.bapidas.heartrate.ai.api

/**
 * Download progress events when fetching the on-device model.
 */
sealed interface AiModelDownloadState {
    data object Started : AiModelDownloadState
    data class Progress(val bytesDownloaded: Long) : AiModelDownloadState
    data object Completed : AiModelDownloadState
    data class Failed(val message: String) : AiModelDownloadState
}
