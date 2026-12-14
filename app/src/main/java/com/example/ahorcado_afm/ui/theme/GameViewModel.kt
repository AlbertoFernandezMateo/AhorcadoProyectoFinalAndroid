package com.example.ahorcado_afm.state

import androidx.lifecycle.ViewModel
import com.example.ahorcado_afm.data.GameUiState
import com.example.ahorcado_afm.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState = _uiState.asStateFlow()

    private lateinit var palabraActual: String

    init {
        nuevaPartida()
    }

    fun nuevaPartida() {
        palabraActual = allWords.random().uppercase()

        _uiState.value = GameUiState(
            palabraOculta = crearPalabraOculta(
                palabra = palabraActual,
                letrasUsadas = emptySet()
            )
        )
    }

    fun actualizarLetra(letra: String) {
        _uiState.update { estado ->
            estado.copy(
                letraIntroducida = letra.uppercase().takeLast(1),
                errorCampo = false
            )
        }
    }

    fun seleccionarLetra(letra: Char) {
        val estado = _uiState.value

        if (!estado.juegoTerminado && letra !in estado.letrasUsadas) {
            actualizarLetra(letra.toString())
        }
    }

    fun comprobarLetra() {
        val estado = _uiState.value
        val letra = estado.letraIntroducida.singleOrNull()

        if (estado.juegoTerminado) return

        if (letra == null || !letra.isLetter()) {
            _uiState.update { it.copy(errorCampo = true) }
            return
        }

        if (letra in estado.letrasUsadas) {
            _uiState.update { it.copy(errorCampo = true) }
            return
        }

        registrarLetra(letra, esPista = false)
    }

    fun usarPista() {
        val estado = _uiState.value

        if (estado.juegoTerminado) return

        val letrasPendientes = palabraActual
            .filter { it.isLetter() && it !in estado.letrasUsadas }
            .toSet()

        if (letrasPendientes.isEmpty()) return

        registrarLetra(
            letra = letrasPendientes.random(),
            esPista = true
        )
    }

    private fun registrarLetra(letra: Char, esPista: Boolean) {
        val estado = _uiState.value
        val letrasActualizadas = estado.letrasUsadas + letra

        val fallo = letra !in palabraActual
        val fallosActualizados =
            estado.intentosFallidos + if (fallo || esPista) 1 else 0

        val ganada = palabraActual
            .filter { it.isLetter() }
            .all { it in letrasActualizadas }

        val perdida = fallosActualizados >= estado.intentosMaximos
        val partidaTerminada = ganada || perdida

        val puntuacionActualizada = if (ganada) {
            estado.puntuacion +
                    20 +
                    (estado.intentosMaximos - fallosActualizados)
                        .coerceAtLeast(0) * 5
        } else {
            estado.puntuacion
        }

        _uiState.update { estadoActual ->
            estadoActual.copy(
                palabraOculta = if (perdida) {
                    palabraActual.toList().joinToString(" ")
                } else {
                    crearPalabraOculta(
                        palabra = palabraActual,
                        letrasUsadas = letrasActualizadas
                    )
                },
                letraIntroducida = "",
                letrasUsadas = letrasActualizadas,
                intentosFallidos = fallosActualizados,
                errorCampo = false,
                juegoTerminado = partidaTerminada,
                partidaGanada = ganada,
                puntuacion = puntuacionActualizada
            )
        }
    }

    private fun crearPalabraOculta(
        palabra: String,
        letrasUsadas: Set<Char>
    ): String {
        return palabra.map { letra ->
            when {
                !letra.isLetter() -> letra
                letra in letrasUsadas -> letra
                else -> '_'
            }
        }.joinToString(" ")
    }
}