package com.bapidas.heartrate.presentation.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.bapidas.heartrate.domain.model.HeartRateRecord
import org.junit.Rule
import org.junit.Test

class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun historyScreen_emptyList_showsNoHistoryText() {
        composeTestRule.setContent {
            HistoryScreen(uiState = HistoryUiState())
        }

        composeTestRule.onNodeWithText("No history available").assertIsDisplayed()
    }

    @Test
    fun historyScreen_withData_showsItems() {
        val records = listOf(
            HeartRateRecord(1, "75", "01/01/2021", "12:00 PM"),
            HeartRateRecord(2, "85", "02/01/2021", "01:00 PM")
        )

        composeTestRule.setContent {
            HistoryScreen(uiState = HistoryUiState(records = records))
        }

        composeTestRule.onNodeWithText("75").assertIsDisplayed()
        composeTestRule.onNodeWithText("85").assertIsDisplayed()
        composeTestRule.onNodeWithText("01/01/2021").assertIsDisplayed()
        composeTestRule.onNodeWithText("12:00 PM").assertIsDisplayed()
    }
}
