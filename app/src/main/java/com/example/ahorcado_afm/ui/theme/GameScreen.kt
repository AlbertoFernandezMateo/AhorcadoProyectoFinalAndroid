package com.example.ahorcado_afm.ui
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ahorcado_afm.viewmodel.GameViewModel



@Composable
fun GameScreen(
    gameViewModel: GameViewModel = viewModel()
) {
    val estado by gameViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "EL AHORCADO",
            fontSize = 26.sp
        )

        Text(
            text = dibujoAhorcado(estado.intentosFallidos),
            fontFamily = FontFamily.Monospace,
            fontSize = 18.sp,
            lineHeight = 22.sp
        )

        Text(
            text = estado.palabraOculta,
            fontSize = 30.sp,
            letterSpacing = 4.sp
        )

        Text("Intentos: ${estado.intentosMaximos - estado.intentosFallidos}")

        OutlinedTextField(
            value = estado.letraIntroducida,
            onValueChange = gameViewModel::actualizarLetra,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Escribe una letra") },
            singleLine = true,
            isError = estado.errorCampo,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii
            )
        )

        if (estado.errorCampo) {
            Text("Escribe una letra nueva.")
        }

        Text("Carrusel de letras")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ('A'..'Z')
                .filterNot { it in estado.letrasUsadas }
                .forEach { letra ->
                    OutlinedButton(
                        onClick = { gameViewModel.seleccionarLetra(letra) }
                    ) {
                        Text(letra.toString())
                    }
                }
        }

        Text(
            text = "Letras usadas: " +
                    estado.letrasUsadas.sorted().joinToString(" ")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = gameViewModel::usarPista,
                enabled = !estado.juegoTerminado
            ) {
                Text("Pista")
            }

            Button(
                onClick = gameViewModel::comprobarLetra,
                enabled = !estado.juegoTerminado
            ) {
                Text("OK")
            }
        }

        if (estado.juegoTerminado) {
            Card {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        if (estado.partidaGanada) {
                            "¡Has acertado!"
                        } else {
                            "Se han acabado los intentos."
                        }
                    )
                    Text("Puntuacion: ${estado.puntuacion}")
                    Button(onClick = gameViewModel::nuevaPartida) {
                        Text("Jugar otra vez")
                    }
                }
            }
        }
    }
}

private fun dibujoAhorcado(fallos: Int): String {
    val dibujos = listOf(
        " +---+\n |   |\n     |\n     |\n     |\n=======",
        " +---+\n |   |\n O   |\n     |\n     |\n=======",
        " +---+\n |   |\n O   |\n |   |\n     |\n=======",
        " +---+\n |   |\n O   |\n/|   |\n     |\n=======",
        " +---+\n |   |\n O   |\n/|\\  |\n     |\n=======",
        " +---+\n |   |\n O   |\n/|\\  |\n/    |\n=======",
        " +---+\n |   |\n O   |\n/|\\  |\n/ \\  |\n======="
    )

    return dibujos[fallos.coerceIn(0, dibujos.lastIndex)]
}