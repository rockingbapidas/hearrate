package com.bapidas.heartrate.presentation.measure

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bapidas.heartrate.R
import com.bapidas.heartrate.domain.model.MeasurementResult
import com.bapidas.heartrate.presentation.theme.Orange

@Composable
fun HeartRateScreen(
    uiState: HeartRateUiState,
    onToggleMeasurement: () -> Unit,
    onSaveHeartRate: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHintDialog by remember { mutableStateOf(false) }

    val animatedProgress by animateFloatAsState(
        targetValue = uiState.progress / 100f,
        animationSpec = tween(durationMillis = 500, easing = LinearEasing),
        label = "Progress"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.size(250.dp),
                color = Orange,
                strokeWidth = 8.dp,
                trackColor = Color.White.copy(alpha = 0.1f)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.place_finger),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp
                )
                Text(
                    text = uiState.beatsPerMinute,
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.hearts),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.bpm),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 18.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onToggleMeasurement,
            modifier = Modifier
                .width(200.dp)
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Orange)
        ) {
            Text(
                text = if (uiState.isMeasuring) stringResource(R.string.stop) else stringResource(R.string.start),
                color = Color.White,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showHintDialog = true },
            modifier = Modifier
                .width(200.dp)
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f))
        ) {
            Text(
                text = stringResource(R.string.how_it_works),
                color = Color.White,
                fontSize = 16.sp
            )
        }
    }

    if (showHintDialog) {
        AlertDialog(
            onDismissRequest = { showHintDialog = false },
            confirmButton = {
                TextButton(onClick = { showHintDialog = false }) {
                    Text("OK")
                }
            },
            title = { Text("How it works") },
            text = { Text("Place your finger on the camera lens and flash to measure your heart rate.") }
        )
    }

    uiState.measurementResult?.let { result ->
        when (result) {
            is MeasurementResult.Success -> {
                AlertDialog(
                    onDismissRequest = onReset,
                    confirmButton = {
                        TextButton(onClick = onSaveHeartRate) {
                            Text("SAVE")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onReset) {
                            Text("CANCEL")
                        }
                    },
                    title = { Text("Measurement Complete") },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Your heart rate is:", fontSize = 16.sp)
                            Text(
                                text = "${result.bpm} BPM",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                )
            }
            MeasurementResult.Error -> {
                AlertDialog(
                    onDismissRequest = onReset,
                    confirmButton = {
                        TextButton(onClick = {
                            onReset()
                            onToggleMeasurement()
                        }) {
                            Text("TRY AGAIN")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = onReset) {
                            Text("CANCEL")
                        }
                    },
                    title = { Text("Measurement Error") },
                    text = { Text("Could not detect pulse. Please try again.") }
                )
            }
        }
    }
}
