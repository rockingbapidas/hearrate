package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.HeartRateRecord
import com.bapidas.heartrate.domain.repository.HistoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.mockito.kotlin.argumentCaptor

class SaveHeartRateUseCaseTest {

    private val repository: HistoryRepository = mock(HistoryRepository::class.java)
    private val useCase = SaveHeartRateUseCase(repository)

    @Test
    fun `invoke formats timestamp and saves record`() = runTest {
        val captor = argumentCaptor<HeartRateRecord>()

        useCase(bpm = "078", timestampMillis = 1_609_459_200_000L)

        verify(repository).saveRecord(captor.capture())
        assertEquals("078", captor.firstValue.bpm)
        assertEquals(true, captor.firstValue.date.isNotBlank())
        assertEquals(true, captor.firstValue.time.isNotBlank())
    }
}
