package com.bapidas.heartrate.data.repository

import com.bapidas.heartrate.data.local.HistoryDao
import com.bapidas.heartrate.data.local.HistoryEntity
import com.bapidas.heartrate.domain.model.HeartRateRecord
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class HistoryRepositoryImplTest {

    @Mock
    private lateinit var historyDao: HistoryDao

    private lateinit var repository: HistoryRepositoryImpl

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        repository = HistoryRepositoryImpl(historyDao)
    }

    @Test
    fun `getAllHistory maps entities to domain records`() = runTest {
        val entities = listOf(HistoryEntity(1, "75", "01/01/2021", "12:00 PM"))
        val expected = listOf(HeartRateRecord(1, "75", "01/01/2021", "12:00 PM"))
        `when`(historyDao.getAllHistory()).thenReturn(flowOf(entities))

        repository.getAllHistory().collect {
            assertEquals(expected, it)
        }
        verify(historyDao).getAllHistory()
    }

    @Test
    fun `getHistoryWithLimit maps entities to domain records`() = runTest {
        val limit = 5
        val entities = listOf(HistoryEntity(1, "75", "01/01/2021", "12:00 PM"))
        val expected = listOf(HeartRateRecord(1, "75", "01/01/2021", "12:00 PM"))
        `when`(historyDao.getHistoryWithLimit(limit)).thenReturn(flowOf(entities))

        repository.getHistoryWithLimit(limit).collect {
            assertEquals(expected, it)
        }
        verify(historyDao).getHistoryWithLimit(limit)
    }

    @Test
    fun `saveRecord maps domain record to entity and inserts into dao`() = runTest {
        val record = HeartRateRecord(1, "75", "01/01/2021", "12:00 PM")
        val expectedEntity = HistoryEntity(1, "75", "01/01/2021", "12:00 PM")

        repository.saveRecord(record)

        verify(historyDao).insertHistory(expectedEntity)
    }
}
