package com.example.jarvis.feature.hud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun JarvisHudScreen(
    viewModel: HudViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JarvisColors.PureBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HudTopHeader(
            clockTime = uiState.telemetry.clockTime,
            modeTag = uiState.statusLabel
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            ArcReactor(
                isBoostActive = uiState.isBoostActive,
                statusLabel = uiState.statusLabel,
                onCoreClick = { viewModel.toggleCoreBoost() }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        DemoAudioVisualizer(isBoostActive = uiState.isBoostActive)

        Spacer(modifier = Modifier.height(10.dp))

        TelemetryGrid(snapshot = uiState.telemetry)

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HudActionButton(
                label = if (uiState.isBoostActive) "STANDBY MODE" else "BOOST CORE",
                onClick = { viewModel.toggleCoreBoost() },
                modifier = Modifier.weight(1f)
            )
            HudActionButton(
                label = "RUN DIAGNOSTICS",
                onClick = { viewModel.runSystemCheck() },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        DiagnosticsLogPanel(
            logs = uiState.logs,
            modifier = Modifier.weight(1f)
        )
    }
}
