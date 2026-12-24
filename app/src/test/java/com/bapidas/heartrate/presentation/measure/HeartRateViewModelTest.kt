package com.bapidas.heartrate.presentation.measure

import com.bapidas.heartrate.domain.model.MeasurementEvent
import com.bapidas.heartrate.domain.model.MeasurementResult
import com.bapidas.heartrate.domain.repository.HeartRateSensorRepository
import com.bapidas.heartrate.domain.repository.HistoryRepository
import com.bapidas.heartrate.domain.usecase.EvaluateMeasurementUseCase
import com.bapidas.heartrate.domain.usecase.MeasureHeartRateUseCase
import com.bapidas.heartrate.domain.usecase.SaveHeartRateUseCase
import com.bapidas.heartrate.domain.usecase.StopMeasurementUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.any

@ExperimentalCoroutinesApi
class HeartRateViewModelTest {

    @Mock
    private lateinit var historyRepository: HistoryRepository
    @Mock
    private lateinit var sensorRepository: HeartRateSensorRepository

    private lateinit var eventFlow: MutableSharedFlow<MeasurementEvent>
    private lateinit var viewModel: HeartRateViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)
        eventFlow = MutableSharedFlow()
        `when`(sensorRepository.observeMeasurement(any())).thenReturn(eventFlow)

        viewModel = HeartRateViewModel(
            measureHeartRateUseCase = MeasureHeartRateUseCase(sensorRepository),
            stopMeasurementUseCase = StopMeasurementUseCase(sensorRepository),
            evaluateMeasurementUseCase = EvaluateMeasurementUseCase(),
            saveHeartRateUseCase = SaveHeartRateUseCase(historyRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state has 000 bpm and is not measuring`() {
        assertEquals(HeartRateUiState(), viewModel.uiState.value)
    }

    @Test
    fun `toggleMeasurement starts collecting events and updates uiState`() = runTest {
        viewModel.onToggleMeasurement()
        advanceUntilIdle()

        eventFlow.emit(MeasurementEvent.Started)
        advanceUntilIdle()
        assertEquals(true, viewModel.uiState.value.isMeasuring)

        eventFlow.emit(MeasurementEvent.Progress(45))
        eventFlow.emit(MeasurementEvent.Pulse("075"))
        advanceUntilIdle()
        assertEquals(45, viewModel.uiState.value.progress)
        assertEquals("075", viewModel.uiState.value.beatsPerMinute)

        eventFlow.emit(MeasurementEvent.Stopped)
        advanceUntilIdle()
        assertEquals(100, viewModel.uiState.value.progress)
        assertEquals(false, viewModel.uiState.value.isMeasuring)
        assertEquals(MeasurementResult.Success("075"), viewModel.uiState.value.measurementResult)
    }

    @Test
    fun `stopped event with low bpm sets Error result`() = runTest {
        viewModel.onToggleMeasurement()
        advanceUntilIdle()

        eventFlow.emit(MeasurementEvent.Started)
        eventFlow.emit(MeasurementEvent.Pulse("040"))
        eventFlow.emit(MeasurementEvent.Stopped)
        advanceUntilIdle()

        assertEquals(MeasurementResult.Error, viewModel.uiState.value.measurementResult)
    }

    @Test
    fun `toggleMeasurement stops measurement when already measuring`() = runTest {
        viewModel.onToggleMeasurement()
        advanceUntilIdle()
        eventFlow.emit(MeasurementEvent.Started)
        advanceUntilIdle()

        viewModel.onToggleMeasurement()
        verify(sensorRepository).stopMeasurement()
        assertEquals(false, viewModel.uiState.value.isMeasuring)
    }

    @Test
    fun `onSaveHeartRate saves record and resets state`() = runTest {
        viewModel.onToggleMeasurement()
        advanceUntilIdle()
        eventFlow.emit(MeasurementEvent.Pulse("082"))
        advanceUntilIdle()

        viewModel.onSaveHeartRate()
        advanceUntilIdle()

        verify(historyRepository).saveRecord(any())
        assertEquals(HeartRateUiState(), viewModel.uiState.value)
    }

    @Test
    fun `onReset clears uiState`() = runTest {
        viewModel.onToggleMeasurement()
        advanceUntilIdle()
        eventFlow.emit(MeasurementEvent.Pulse("082"))
        advanceUntilIdle()

        viewModel.onReset()
        assertEquals(HeartRateUiState(), viewModel.uiState.value)
    }
}
