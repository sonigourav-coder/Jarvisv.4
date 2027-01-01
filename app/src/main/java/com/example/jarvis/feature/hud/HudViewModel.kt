package com.example.jarvis.feature.hud

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.jarvis.core.common.AppConstants
import com.example.jarvis.core.common.DeviceTelemetryReader
import com.example.jarvis.core.common.TelemetrySnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class HudUiState(
    val telemetry: TelemetrySnapshot = TelemetrySnapshot(),
    val isBoostActive: Boolean = false,
    val statusLabel: String = "STANDBY",
    val logs: List<String> = emptyList()
)

class HudViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(HudUiState())
    val uiState: StateFlow<HudUiState> = _uiState.asStateFlow()

    init {
        appendLog("J.A.R.V.I.S. v3.0 Phase 1 Core initialized.")
        appendLog("Pure-Black AMOLED HUD & Telemetry active.")
        appendLog("Voice engine & mic amplitude queued for Phase 2.")
        startTelemetryLoop()
    }

    private fun startTelemetryLoop() {
        viewModelScope.launch {
            while (isActive) {
                val snap = DeviceTelemetryReader.read(getApplication())
                _uiState.update { it.copy(telemetry = snap) }
                delay(AppConstants.TELEMETRY_INTERVAL_MS)
            }
        }
    }

    fun toggleCoreBoost() {
        _uiState.update { current ->
            val nextBoost = !current.isBoostActive
            current.copy(
                isBoostActive = nextBoost,
                statusLabel = if (nextBoost) "DIAGNOSTIC" else "STANDBY"
            )
        }
        val stateWord = if (_uiState.value.isBoostActive) "ACTIVE" else "STANDBY"
        appendLog("Arc Reactor mode switched to $stateWord.")
    }

    fun runSystemCheck() {
        val snap = DeviceTelemetryReader.read(getApplication())
        _uiState.update { it.copy(telemetry = snap) }
        val ramStr = String.format(Locale.US, "%.1f/%.1f GB", snap.usedRamGb, snap.totalRamGb)
        appendLog("DIAG: ${snap.androidVersion} | BAT ${snap.batteryPercent}% | RAM $ramStr | NET ${snap.networkTransport}")
    }

    private fun appendLog(message: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val entry = "[$ts] $message"
        _uiState.update { current ->
            val updated = (listOf(entry) + current.logs).take(AppConstants.MAX_DIAGNOSTIC_LOGS)
            current.copy(logs = updated)
        }
    }
}
