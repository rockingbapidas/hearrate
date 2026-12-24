package com.bapidas.heartrate.presentation.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.bapidas.heartrate.R
import com.bapidas.heartrate.presentation.history.HistoryScreen
import com.bapidas.heartrate.presentation.history.HistoryUiState
import com.bapidas.heartrate.presentation.measure.HeartRateScreen
import com.bapidas.heartrate.presentation.measure.HeartRateUiState
import com.bapidas.heartrate.presentation.theme.Orange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    heartRateUiState: HeartRateUiState,
    historyUiState: HistoryUiState,
    onToggleMeasurement: () -> Unit,
    onSaveHeartRate: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(stringResource(R.string.calculate), stringResource(R.string.history))

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.app_name), color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Orange
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index) Color.White else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> HeartRateScreen(
                    uiState = heartRateUiState,
                    onToggleMeasurement = onToggleMeasurement,
                    onSaveHeartRate = onSaveHeartRate,
                    onReset = onReset
                )
                1 -> HistoryScreen(uiState = historyUiState)
            }
        }
    }
}
