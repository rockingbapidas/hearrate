package com.bapidas.heartrate.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_table")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val heartRate: String,
    val dateString: String,
    val timeString: String
)
