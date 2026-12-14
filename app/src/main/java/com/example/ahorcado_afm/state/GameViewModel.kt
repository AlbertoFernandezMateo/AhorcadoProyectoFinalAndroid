package com.example.ahorcado_afm.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ahorcado_afm.data.Category
import com.example.ahorcado_afm.data.Difficulty
import com.example.ahorcado_afm.data.GameUiState
import com.example.ahorcado_afm.data.allWords
import com.example.ahorcado_afm.data.animalWords
import com.example.ahorcado_afm.data.computerWords
import com.example.ahorcado_afm.data.sportWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState = _uiState.asStateFlow()

    private lateinit var palabraActual: String

    private var palabrasDisponibles = allWords
    private var palabrasDeLaPartida = emptyList<String>()
    private var numeroPalabraActual = 0
    private var intentosMaximos = Difficulty.NORMAL.maxAttempts
    private var cantidadPalabras = 5

    init {
        nuevaPartida()
    }

    fun configurarPartida(
        categoria: Category,
        dificultad: Difficulty,
        cantidadPalabras: Int
    ) {
        palabrasDisponibles = when (categoria) {
            Category.ANIMALES -> animalWords
            Category.INFORMATICA -> computerWords
            Category.DEPORTES -> sportWords
        }

        intentosMaximos = dificultad.maxAttempts
        this.cantidadPalabras = cantidadPalabras.coerceIn(1, palabrasDisponibles.size)

        nuevaPartida()
    }

    fun nuevaPartida() {
        palabrasDeLaPartida = palabrasDisponibles
            .shuffled()
            .take(cantidadPalabras)

        numeroPalabraActual = 0
        palabraActual = palabrasDeLaPartida[numeroPalabraActual]

        _uiState.value = GameUiState(
            palabraOculta = crearPalabraOculta(palabraActual, emptySet()),
            intentosMaximos = intentosMaximos,
            numeroPalabra = numeroPalabraActual + 1,
            palabrasPorPartida = palabrasDeLaPartida.size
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

    private fun registrarLetra(
        letra: Char,
        esPista: Boolean
    ) {
        val estado = _uiState.value
        val letrasActualizadas = estado.letrasUsadas + letra

        val fallo = letra !in palabraActual
        val fallosActualizados =
            estado.intentosFallidos + if (fallo || esPista) 1 else 0

        val palabraAcertada = palabraActual
            .filter { it.isLetter() }
            .all { it in letrasActualizadas }

        val partidaPerdida = fallosActualizados >= estado.intentosMaximos
        val quedanMasPalabras =
            numeroPalabraActual < palabrasDeLaPartida.lastIndex

        val puntuacionActualizada = if (palabraAcertada) {
            estado.puntuacion +
                    20 +
                    (estado.intentosMaximos - fallosActualizados)
                        .coerceAtLeast(0) * 5
        } else {
            estado.puntuacion
        }

        if (palabraAcertada && quedanMasPalabras) {
            numeroPalabraActual++
            palabraActual = palabrasDeLaPartida[numeroPalabraActual]

            _uiState.update {
                it.copy(
                    palabraOculta = crearPalabraOculta(palabraActual, emptySet()),
                    letraIntroducida = "",
                    letrasUsadas = emptySet(),
                    intentosFallidos = 0,
                    numeroPalabra = numeroPalabraActual + 1,
                    errorCampo = false,
                    juegoTerminado = false,
                    partidaGanada = false,
                    puntuacion = puntuacionActualizada
                )
            }
            return
        }

        val partidaTerminada = partidaPerdida || palabraAcertada

        _uiState.update {
            it.copy(
                palabraOculta = if (partidaPerdida) {
                    palabraActual.toList().joinToString(" ")
                } else {
                    crearPalabraOculta(palabraActual, letrasActualizadas)
                },
                letraIntroducida = "",
                letrasUsadas = letrasActualizadas,
                intentosFallidos = fallosActualizados,
                errorCampo = false,
                juegoTerminado = partidaTerminada,
                partidaGanada = palabraAcertada && !partidaPerdida,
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