package com.bapidas.heartrate.domain.usecase

import com.bapidas.heartrate.domain.model.MeasurementResult
import org.junit.Assert.assertEquals
import org.junit.Test

class EvaluateMeasurementUseCaseTest {

    private val useCase = EvaluateMeasurementUseCase()

    @Test
    fun `returns Success when bpm is 50 or higher`() {
        assertEquals(MeasurementResult.Success("050"), useCase("050"))
        assertEquals(MeasurementResult.Success("075"), useCase("075"))
        assertEquals(MeasurementResult.Success("120"), useCase("120"))
    }

    @Test
    fun `returns Error when bpm is below 50 or invalid`() {
        assertEquals(MeasurementResult.Error, useCase("000"))
        assertEquals(MeasurementResult.Error, useCase("049"))
        assertEquals(MeasurementResult.Error, useCase("invalid"))
    }
}
