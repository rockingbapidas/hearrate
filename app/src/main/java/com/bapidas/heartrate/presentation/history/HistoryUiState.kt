package com.bapidas.heartrate.presentation.history

import com.bapidas.heartrate.domain.model.HeartRateRecord

data class HistoryUiState(
    val records: List<HeartRateRecord> = emptyList()
)
