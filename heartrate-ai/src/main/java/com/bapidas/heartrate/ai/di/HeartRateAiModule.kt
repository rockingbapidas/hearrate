package com.bapidas.heartrate.ai.di

import android.content.Context
import com.bapidas.heartrate.ai.api.HeartRateAiEngine
import com.bapidas.heartrate.ai.api.LocalSlmConfig
import com.bapidas.heartrate.ai.internal.GeminiNanoClient
import com.bapidas.heartrate.ai.internal.HeartRateAiEngineImpl
import com.bapidas.heartrate.ai.internal.LiteRtLmClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HeartRateAiModule {

    @Provides
    @Singleton
    fun provideLocalSlmConfig(
        @ApplicationContext context: Context
    ): LocalSlmConfig {
        val modelsDir = File(context.filesDir, "models")
        return LocalSlmConfig(
            modelPath = File(modelsDir, LocalSlmConfig.DEFAULT_MODEL_FILE_NAME).absolutePath,
            cacheDir = context.cacheDir.absolutePath
        )
    }

    @Provides
    @Singleton
    fun provideHeartRateAiEngine(
        localSlmConfig: LocalSlmConfig
    ): HeartRateAiEngine {
        return HeartRateAiEngineImpl(
            clients = listOf(
                GeminiNanoClient(),
                LiteRtLmClient(localSlmConfig)
            )
        )
    }
}
