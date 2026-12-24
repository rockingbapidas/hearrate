package com.bapidas.heartrate.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history_table ORDER BY id DESC")
    fun getAllHistory(): Flow<List<HistoryEntity>>

    @Query("SELECT * FROM history_table ORDER BY id DESC LIMIT :limit")
    fun getHistoryWithLimit(limit: Int): Flow<List<HistoryEntity>>

    @Insert
    suspend fun insertHistory(history: HistoryEntity): Long
}
