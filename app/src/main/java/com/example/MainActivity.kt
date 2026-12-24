package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.ai.configureAppCheck
import com.example.ui.RoadTwinMainShell
import com.example.ui.RoadTwinViewModel
import com.example.ui.theme.RoadTwinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)

        // STEP 2: Enable full edge-to-edge display
        enableEdgeToEdge()

        setContent {
            val viewModel: RoadTwinViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            RoadTwinTheme(darkTheme = state.isDarkTheme) {
                RoadTwinMainShell(viewModel = viewModel)
            }
        }
    }
}
