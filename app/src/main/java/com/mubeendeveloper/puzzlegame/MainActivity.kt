package com.mubeendeveloper.puzzlegame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.remember
import com.mubeendeveloper.puzzlegame.game.MastermindViewModel
import com.mubeendeveloper.puzzlegame.ui.MainScreen
import com.mubeendeveloper.puzzlegame.ui.MastermindScreen
import com.mubeendeveloper.puzzlegame.ui.SplashScreen
import com.mubeendeveloper.puzzlegame.ui.theme.MubeenGameTheme
import com.mubeendeveloper.puzzlegame.ui.theme.ThemePreferences

enum class ScreenState {
    SPLASH,
    MAIN_MENU,
    GAME
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themePreferences = ThemePreferences(this)
        setContent {
            var currentTheme by remember { mutableStateOf(themePreferences.getSavedTheme()) }

            MubeenGameTheme(appTheme = currentTheme) {
                val gameViewModel: MastermindViewModel = viewModel()
                val stats by gameViewModel.stats.collectAsState()
                var currentScreen by rememberSaveable { mutableStateOf(ScreenState.SPLASH) }

                Crossfade(
                    targetState = currentScreen,
                    animationSpec = tween(durationMillis = 400),
                    label = "ScreenNavigationTransition"
                ) { screen ->
                    when (screen) {
                        ScreenState.SPLASH -> {
                            SplashScreen(
                                onSplashFinished = { currentScreen = ScreenState.MAIN_MENU }
                            )
                        }
                        ScreenState.MAIN_MENU -> {
                            MainScreen(
                                currentTheme = currentTheme,
                                stats = stats,
                                onThemeChange = { newTheme ->
                                    currentTheme = newTheme
                                    themePreferences.saveTheme(newTheme)
                                },
                                onResetStats = { gameViewModel.resetStats() },
                                onSelectDifficulty = { difficulty ->
                                    gameViewModel.startNewGame(difficulty)
                                    currentScreen = ScreenState.GAME
                                }
                            )
                        }
                        ScreenState.GAME -> {
                            MastermindScreen(
                                viewModel = gameViewModel,
                                onBackToMenu = { currentScreen = ScreenState.MAIN_MENU }
                            )
                        }
                    }
                }
            }
        }
    }
}
