package com.bapidas.heartrate.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bapidas.heartrate.presentation.history.HistoryViewModel
import com.bapidas.heartrate.presentation.main.MainScreen
import com.bapidas.heartrate.presentation.measure.HeartRateViewModel
import com.bapidas.heartrate.presentation.theme.HeartRateTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val heartRateViewModel: HeartRateViewModel by viewModels()
    private val historyViewModel: HistoryViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d(TAG, "Permission granted")
        } else {
            Log.d(TAG, "Permission not granted")
            Toast.makeText(
                this,
                "You have to give permission to access camera",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        checkAndRequestPermission()

        setContent {
            val heartRateUiState by heartRateViewModel.uiState.collectAsStateWithLifecycle()
            val historyUiState by historyViewModel.uiState.collectAsStateWithLifecycle()

            HeartRateTheme {
                MainScreen(
                    heartRateUiState = heartRateUiState,
                    historyUiState = historyUiState,
                    onToggleMeasurement = heartRateViewModel::onToggleMeasurement,
                    onSaveHeartRate = heartRateViewModel::onSaveHeartRate,
                    onReset = heartRateViewModel::onReset
                )
            }
        }
    }

    private fun checkAndRequestPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "Permission already accepted")
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}
