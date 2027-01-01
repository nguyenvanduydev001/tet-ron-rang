package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.CountdownScreen
import com.example.ui.state.CountdownViewModel
import com.example.ui.theme.TetCountdownTheme

class MainActivity : ComponentActivity() {

    private val countdownViewModel: CountdownViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val state by countdownViewModel.uiState.collectAsStateWithLifecycle()
            val settings by countdownViewModel.settingsState.collectAsStateWithLifecycle()

            TetCountdownTheme(accentPalette = state.targetInfo.palette) {
                CountdownScreen(
                    state = state,
                    settings = settings,
                    supportedYears = countdownViewModel.supportedYears,
                    onSelectYear = countdownViewModel::selectYear,
                    onResetToUpcomingTet = countdownViewModel::resetToUpcomingTet,
                    onToggleEvePreview = countdownViewModel::toggleEvePreview,
                    onToggleEffects = countdownViewModel::toggleEffects,
                    onSelectBlossomStyle = countdownViewModel::setBlossomStyle,
                    onOpenSettings = countdownViewModel::openSettings,
                    onCloseSettings = countdownViewModel::closeSettings
                )
            }
        }
    }
}
