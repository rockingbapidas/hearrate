package com.bapidas.heartrate.ai.api

/**
 * Availability status of the on-device generative model.
 */
sealed interface AiAvailability {
    data object Available : AiAvailability
    data object Downloadable : AiAvailability
    data object Downloading : AiAvailability
    data object Unavailable : AiAvailability
}
