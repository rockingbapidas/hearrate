package com.bapidas.heartrate.core.api

import com.bapidas.heartrate.core.internal.HeartRateCoreEngineImpl

/**
 * Entry point for creating a [HeartRateCoreEngine] instance without exposing internal classes.
 */
object HeartRateCoreFactory {
    fun create(): HeartRateCoreEngine = HeartRateCoreEngineImpl()
}
