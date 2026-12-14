package com.example.ahorcado_afm.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ahorcado_afm.data.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    fun cambiarTemaOscuro(activado: Boolean) {
        _uiState.update { estado ->
            estado.copy(darkTheme = activado)
        }
    }

    fun cambiarPalabrasPorPartida(cantidad: Int) {
        if (cantidad == 5 || cantidad == 10) {
            _uiState.update { estado ->
                estado.copy(wordsPerGame = cantidad)
            }
        }
    }

    fun cambiarPistas(activadas: Boolean) {
        _uiState.update { estado ->
            estado.copy(hintsEnabled = activadas)
        }
    }
}