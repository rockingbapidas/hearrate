package com.bapidas.heartrate.ai.internal

import com.bapidas.heartrate.ai.api.HeartRateAnalysisRequest
import org.junit.Assert.assertTrue
import org.junit.Test

class HeartRatePromptBuilderTest {

    @Test
    fun `includes current bpm, recent average, and context`() {
        val prompt = HeartRatePromptBuilder.build(
            HeartRateAnalysisRequest(
                bpm = 82,
                recentBpms = listOf(70, 74, 72),
                contextNote = "After morning walk"
            )
        )

        assertTrue(prompt.contains("82 BPM"))
        assertTrue(prompt.contains("70, 74, 72"))
        assertTrue(prompt.contains("average: 72 BPM"))
        assertTrue(prompt.contains("After morning walk"))
    }
}
