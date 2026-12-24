package com.bapidas.heartrate.presentation.measure

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HeartRateScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun heartRateScreen_initialState_showsStartButton() {
        composeTestRule.setContent {
            HeartRateScreen(
                uiState = HeartRateUiState(),
                onToggleMeasurement = {},
                onSaveHeartRate = {},
                onReset = {}
            )
        }

        composeTestRule.onNodeWithText("START").assertIsDisplayed()
        composeTestRule.onNodeWithText("000").assertIsDisplayed()
    }

    @Test
    fun heartRateScreen_clickStart_triggersCallback() {
        var clicked = false
        composeTestRule.setContent {
            HeartRateScreen(
                uiState = HeartRateUiState(),
                onToggleMeasurement = { clicked = true },
                onSaveHeartRate = {},
                onReset = {}
            )
        }

        composeTestRule.onNodeWithText("START").performClick()

        assertTrue(clicked)
    }

    @Test
    fun heartRateScreen_clickHowItWorks_showsDialog() {
        composeTestRule.setContent {
            HeartRateScreen(
                uiState = HeartRateUiState(),
                onToggleMeasurement = {},
                onSaveHeartRate = {},
                onReset = {}
            )
        }

        composeTestRule.onNodeWithText("HOW IT WORKS").performClick()

        composeTestRule.onNodeWithText("How it works").assertIsDisplayed()
        composeTestRule.onNodeWithText("Place your finger on the camera lens and flash to measure your heart rate.")
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("OK").performClick()
        composeTestRule.onNodeWithText("How it works").assertDoesNotExist()
    }
}
