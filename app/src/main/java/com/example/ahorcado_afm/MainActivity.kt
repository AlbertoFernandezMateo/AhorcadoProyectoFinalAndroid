package com.example.ahorcado_afm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ahorcado_afm.ui.Ahorcado_AFMTheme
import com.example.ahorcado_afm.ui.navigation.AppNavHost
import com.example.ahorcado_afm.ui.navigation.AppRoutes
import com.example.ahorcado_afm.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            Ahorcado_AFMTheme(
                darkTheme = settingsUiState.darkTheme,
                dynamicColor = false
            ) {
                AhorcadoApp(settingsViewModel)
            }
        }
    }
}

@Composable
private fun AhorcadoApp(
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute != AppRoutes.SETTINGS,
                    onClick = {
                        navController.navigate(AppRoutes.HOME) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("J") },
                    label = {
                        Text(stringResource(R.string.nav_play))
                    }
                )

                NavigationBarItem(
                    selected = currentRoute == AppRoutes.SETTINGS,
                    onClick = {
                        navController.navigate(AppRoutes.SETTINGS) {
                            popUpTo(
                                navController.graph.findStartDestination().id
                            ) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("A") },
                    label = {
                        Text(stringResource(R.string.nav_settings))
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            settingsViewModel = settingsViewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}