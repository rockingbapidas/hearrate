package com.bapidas.heartrate.data.mapper

import com.bapidas.heartrate.data.local.HistoryEntity
import com.bapidas.heartrate.domain.model.HeartRateRecord

fun HistoryEntity.toDomain(): HeartRateRecord = HeartRateRecord(
    id = id,
    bpm = heartRate,
    date = dateString,
    time = timeString
)

fun HeartRateRecord.toEntity(): HistoryEntity = HistoryEntity(
    id = id,
    heartRate = bpm,
    dateString = date,
    timeString = time
)
