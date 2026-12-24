package com.bapidas.heartrate.domain.repository

import com.bapidas.heartrate.domain.model.HeartRateInsight

interface HeartRateInsightRepository {
    suspend fun analyze(bpm: Int, recentBpms: List<Int>): HeartRateInsight
    fun close()
}
