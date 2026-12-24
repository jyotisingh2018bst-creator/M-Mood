package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BottomNavBar
import com.example.ui.components.MiniPlayer
import com.example.ui.screens.*
import com.example.ui.theme.MMoodTheme
import com.example.ui.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MMoodTheme {
                val viewModel: MusicViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()
                val isFullScreen by viewModel.isPlayerFullScreen.collectAsState()
                var isGuestMode by remember { mutableStateOf(false) }

                if (!isGuestMode) {
                    AuthScreen(
                        onSignInClicked = { isGuestMode = true },
                        onGuestClicked = { isGuestMode = true }
                    )
                } else if (isFullScreen) {
                    PlayerScreen(viewModel = viewModel)
                } else {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
                            androidx.compose.foundation.layout.Column {
                                MiniPlayer(viewModel = viewModel)
                                BottomNavBar(viewModel = viewModel, currentScreen = currentScreen)
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentScreen) {
                                "home" -> HomeScreen(viewModel = viewModel)
                                "search" -> SearchScreen(viewModel = viewModel)
                                "explore" -> ExploreMoodScreen(viewModel = viewModel)
                                "library" -> LibraryScreen(viewModel = viewModel)
                                "profile" -> ProfileAdminScreen(viewModel = viewModel)
                                else -> HomeScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
