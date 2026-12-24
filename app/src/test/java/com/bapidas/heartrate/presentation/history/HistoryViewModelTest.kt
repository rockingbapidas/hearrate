package com.bapidas.heartrate.presentation.history

import app.cash.turbine.test
import com.bapidas.heartrate.domain.model.HeartRateRecord
import com.bapidas.heartrate.domain.repository.HistoryRepository
import com.bapidas.heartrate.domain.usecase.GetHistoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@ExperimentalCoroutinesApi
class HistoryViewModelTest {

    @Mock
    private lateinit var repository: HistoryRepository

    private lateinit var viewModel: HistoryViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        val records = listOf(HeartRateRecord(1, "75", "01/01/2021", "12:00 PM"))
        `when`(repository.getAllHistory()).thenReturn(MutableStateFlow(records))

        viewModel = HistoryViewModel(GetHistoryUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState emits records from GetHistoryUseCase`() = runTest {
        viewModel.uiState.test {
            var state = awaitItem()
            if (state.records.isEmpty()) {
                state = awaitItem()
            }
            assertEquals(1, state.records.size)
            assertEquals("75", state.records[0].bpm)
        }
    }
}
