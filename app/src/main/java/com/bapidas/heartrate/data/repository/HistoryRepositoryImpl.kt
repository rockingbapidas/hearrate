package com.bapidas.heartrate.data.repository

import com.bapidas.heartrate.data.local.HistoryDao
import com.bapidas.heartrate.data.mapper.toDomain
import com.bapidas.heartrate.data.mapper.toEntity
import com.bapidas.heartrate.domain.model.HeartRateRecord
import com.bapidas.heartrate.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao
) : HistoryRepository {

    override fun getAllHistory(): Flow<List<HeartRateRecord>> =
        historyDao.getAllHistory().map { entities -> entities.map { it.toDomain() } }

    override fun getHistoryWithLimit(limit: Int): Flow<List<HeartRateRecord>> =
        historyDao.getHistoryWithLimit(limit).map { entities -> entities.map { it.toDomain() } }

    override suspend fun saveRecord(record: HeartRateRecord) {
        historyDao.insertHistory(record.toEntity())
    }
}
