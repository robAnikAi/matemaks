package com.matemaks.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.matemaks.app.game.GameViewModel
import com.matemaks.app.game.Screen
import com.matemaks.app.ui.GameScreen
import com.matemaks.app.ui.HomeScreen
import com.matemaks.app.ui.MatemaksTheme
import com.matemaks.app.ui.Paper
import com.matemaks.app.ui.PaperBackground
import com.matemaks.app.ui.ResultScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MatemaksTheme {
                val viewModel: GameViewModel = viewModel()
                MatemaksApp(viewModel)
            }
        }
    }
}

@Composable
private fun MatemaksApp(viewModel: GameViewModel) {
    Box(Modifier.fillMaxSize().background(Paper)) {
        PaperBackground(Modifier.fillMaxSize())
        Crossfade(
            targetState = viewModel.screen,
            modifier = Modifier.fillMaxSize(),
            label = "screen",
        ) { screen ->
            when (screen) {
                Screen.HOME -> HomeScreen(viewModel)
                Screen.PLAY -> GameScreen(viewModel)
                Screen.RESULT -> ResultScreen(viewModel)
            }
        }
    }
}
