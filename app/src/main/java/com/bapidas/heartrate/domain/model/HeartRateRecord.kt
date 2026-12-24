package com.bapidas.heartrate.domain.model

data class HeartRateRecord(
    val id: Int = 0,
    val bpm: String,
    val date: String,
    val time: String
)
