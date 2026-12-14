package com.example.ahorcado_afm.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ahorcado_afm.data.Category
import com.example.ahorcado_afm.data.Difficulty
import com.example.ahorcado_afm.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    playerName: String,
    category: String,
    difficulty: String,
    wordsPerGame: Int,
    onGameFinished: (Int) -> Unit,
    onAbandon: () -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel()
) {
    val gameUiState by gameViewModel.uiState.collectAsState()
    var showAbandonDialog by remember { mutableStateOf(false) }

    LaunchedEffect(category, difficulty, wordsPerGame) {
        gameViewModel.configurarPartida(
            categoria = Category.valueOf(category),
            dificultad = Difficulty.valueOf(difficulty),
            cantidadPalabras = wordsPerGame
        )
    }

    LaunchedEffect(gameUiState.juegoTerminado) {
        if (gameUiState.juegoTerminado) {
            onGameFinished(gameUiState.puntuacion)
        }
    }

    val categoryText = when (category) {
        Category.ANIMALES.name -> "Animales"
        Category.INFORMATICA.name -> "Informatica"
        Category.DEPORTES.name -> "Deportes"
        else -> category
    }

    val difficultyText = when (difficulty) {
        Difficulty.FACIL.name -> "Facil"
        Difficulty.NORMAL.name -> "Normal"
        Difficulty.DIFICIL.name -> "Dificil"
        else -> difficulty
    }

    val letters = ('A'..'Z').toList()

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Partida") },
            actions = {
                TextButton(onClick = { showAbandonDialog = true }) {
                    Text("Abandonar")
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "$categoryText - dificultad $difficultyText",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Palabra ${gameUiState.numeroPalabra} " +
                        "de ${gameUiState.palabrasPorPartida}"
            )

            HangmanDrawing(
                failedAttempts = gameUiState.intentosFallidos,
                maxAttempts = gameUiState.intentosMaximos,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
            )

            Text(
                text = "Intentos: ${gameUiState.intentosFallidos} / " +
                        gameUiState.intentosMaximos
            )

            LinearProgressIndicator(
                progress = {
                    if (gameUiState.intentosMaximos == 0) {
                        0f
                    } else {
                        gameUiState.intentosFallidos.toFloat() /
                                gameUiState.intentosMaximos
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = gameUiState.palabraOculta,
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "Letras usadas: ${
                    gameUiState.letrasUsadas.sorted().joinToString(" ")
                }"
            )

            OutlinedTextField(
                value = gameUiState.letraIntroducida,
                onValueChange = { nuevaLetra ->
                    if (nuevaLetra.length <= 1) {
                        gameViewModel.actualizarLetra(nuevaLetra)
                    }
                },
                label = { Text("Escribe una letra") },
                singleLine = true,
                isError = gameUiState.errorCampo,
                supportingText = {
                    if (gameUiState.errorCampo) {
                        Text("Escribe una letra nueva")
                    }
                }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                letters.forEach { letter ->
                    Button(
                        onClick = {
                            gameViewModel.seleccionarLetra(letter)
                        },
                        enabled = !gameUiState.juegoTerminado &&
                                letter !in gameUiState.letrasUsadas
                    ) {
                        Text(letter.toString())
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { gameViewModel.comprobarLetra() },
                    enabled = !gameUiState.juegoTerminado,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Probar")
                }

                Button(
                    onClick = { gameViewModel.usarPista() },
                    enabled = !gameUiState.juegoTerminado,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Pista")
                }
            }

            Text(
                text = "Puntuacion: ${gameUiState.puntuacion}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = {
                showAbandonDialog = false
            },
            title = {
                Text("Abandonar partida")
            },
            text = {
                Text("Quieres volver al inicio?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                        onAbandon()
                    }
                ) {
                    Text("Si, volver")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAbandonDialog = false
                    }
                ) {
                    Text("Seguir jugando")
                }
            }
        )
    }
}

@Composable
private fun HangmanDrawing(
    failedAttempts: Int,
    maxAttempts: Int,
    modifier: Modifier = Modifier
) {
    val hangmanColor = MaterialTheme.colorScheme.onSurface

    val partCount = if (maxAttempts <= 0) {
        0
    } else {
        ((failedAttempts.toFloat() / maxAttempts) * 6)
            .toInt()
            .coerceIn(0, 6)
    }

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val stroke = 6f

        drawLine(
            color = hangmanColor,
            start = Offset(width * 0.15f, height * 0.90f),
            end = Offset(width * 0.65f, height * 0.90f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = hangmanColor,
            start = Offset(width * 0.28f, height * 0.90f),
            end = Offset(width * 0.28f, height * 0.10f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = hangmanColor,
            start = Offset(width * 0.28f, height * 0.10f),
            end = Offset(width * 0.68f, height * 0.10f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = hangmanColor,
            start = Offset(width * 0.68f, height * 0.10f),
            end = Offset(width * 0.68f, height * 0.22f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )

        if (partCount >= 1) {
            drawCircle(
                color = hangmanColor,
                radius = height * 0.08f,
                center = Offset(width * 0.68f, height * 0.30f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(stroke)
            )
        }
        if (partCount >= 2) {
            drawLine(
                color = hangmanColor,
                start = Offset(width * 0.68f, height * 0.38f),
                end = Offset(width * 0.68f, height * 0.62f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        if (partCount >= 3) {
            drawLine(
                color = hangmanColor,
                start = Offset(width * 0.68f, height * 0.43f),
                end = Offset(width * 0.55f, height * 0.54f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        if (partCount >= 4) {
            drawLine(
                color = hangmanColor,
                start = Offset(width * 0.68f, height * 0.43f),
                end = Offset(width * 0.81f, height * 0.54f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        if (partCount >= 5) {
            drawLine(
                color = hangmanColor,
                start = Offset(width * 0.68f, height * 0.62f),
                end = Offset(width * 0.56f, height * 0.79f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
        if (partCount >= 6) {
            drawLine(
                color = hangmanColor,
                start = Offset(width * 0.68f, height * 0.62f),
                end = Offset(width * 0.80f, height * 0.79f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }
}