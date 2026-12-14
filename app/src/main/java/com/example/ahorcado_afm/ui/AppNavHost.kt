package com.example.ahorcado_afm.ui.navigation

import android.net.Uri
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ahorcado_afm.ui.screens.GameScreen
import com.example.ahorcado_afm.ui.screens.HomeScreen
import com.example.ahorcado_afm.ui.screens.ResultScreen
import com.example.ahorcado_afm.ui.screens.SettingsScreen
import com.example.ahorcado_afm.viewmodel.SettingsViewModel

object AppRoutes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val GAME = "game/{playerName}/{category}/{difficulty}"
    const val RESULT = "result/{playerName}/{score}"

    fun game(
        playerName: String,
        category: String,
        difficulty: String
    ): String {
        return "game/${Uri.encode(playerName)}/$category/$difficulty"
    }

    fun result(playerName: String, score: Int): String {
        return "result/${Uri.encode(playerName)}/$score"
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settingsUiState by settingsViewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.HOME,
        modifier = modifier
    ) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                onStartGame = { playerName, category, difficulty ->
                    navController.navigate(
                        AppRoutes.game(
                            playerName = playerName,
                            category = category.name,
                            difficulty = difficulty.name
                        )
                    )
                }
            )
        }

        composable(
            route = AppRoutes.GAME,
            arguments = listOf(
                navArgument("playerName") {
                    type = NavType.StringType
                },
                navArgument("category") {
                    type = NavType.StringType
                },
                navArgument("difficulty") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val playerName =
                backStackEntry.arguments?.getString("playerName").orEmpty()
            val category =
                backStackEntry.arguments?.getString("category").orEmpty()
            val difficulty =
                backStackEntry.arguments?.getString("difficulty").orEmpty()

            GameScreen(
                playerName = playerName,
                category = category,
                difficulty = difficulty,
                onGameFinished = { score ->
                    navController.navigate(
                        AppRoutes.result(playerName, score)
                    ) {
                        popUpTo(AppRoutes.GAME) {
                            inclusive = true
                        }
                    }
                },
                onAbandon = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = AppRoutes.RESULT,
            arguments = listOf(
                navArgument("playerName") {
                    type = NavType.StringType
                },
                navArgument("score") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val playerName =
                backStackEntry.arguments?.getString("playerName").orEmpty()
            val score =
                backStackEntry.arguments?.getInt("score") ?: 0

            ResultScreen(
                playerName = playerName,
                score = score,
                onReturnHome = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppRoutes.SETTINGS) {
            SettingsScreen(
                uiState = settingsUiState,
                onDarkThemeChange =
                    settingsViewModel::cambiarTemaOscuro,
                onWordsPerGameChange =
                    settingsViewModel::cambiarPalabrasPorPartida,
                onHintsChange =
                    settingsViewModel::cambiarPistas
            )
        }
    }
}