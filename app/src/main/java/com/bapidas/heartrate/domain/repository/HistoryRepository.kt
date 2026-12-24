package com.bapidas.heartrate.domain.repository

import com.bapidas.heartrate.domain.model.HeartRateRecord
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun getAllHistory(): Flow<List<HeartRateRecord>>
    fun getHistoryWithLimit(limit: Int): Flow<List<HeartRateRecord>>
    suspend fun saveRecord(record: HeartRateRecord)
}
