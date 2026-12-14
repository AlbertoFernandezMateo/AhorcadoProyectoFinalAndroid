package com.example.ahorcado_afm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ahorcado_afm.data.SettingsUiState

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onDarkThemeChange: (Boolean) -> Unit,
    onWordsPerGameChange: (Int) -> Unit,
    onHintsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Ajustes",
            style = MaterialTheme.typography.headlineMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tema oscuro",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Activa o desactiva el tema oscuro")
            }

            Switch(
                checked = uiState.darkTheme,
                onCheckedChange = onDarkThemeChange
            )
        }

        Text(
            text = "Palabras por partida",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = uiState.wordsPerGame == 5,
                onClick = { onWordsPerGameChange(5) }
            )
            Text("5 palabras")

            Spacer(modifier = Modifier.weight(1f))

            RadioButton(
                selected = uiState.wordsPerGame == 10,
                onClick = { onWordsPerGameChange(10) }
            )
            Text("10 palabras")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pistas",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Permitir usar pistas durante la partida")
            }

            Switch(
                checked = uiState.hintsEnabled,
                onCheckedChange = onHintsChange
            )
        }
    }
}