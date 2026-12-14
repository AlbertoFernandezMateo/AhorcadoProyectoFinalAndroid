package com.example.ahorcado_afm.data

data class GameUiState(
    val palabraOculta: String = "",
    val letraIntroducida: String = "",
    val letrasUsadas: Set<Char> = emptySet(),
    val intentosFallidos: Int = 0,
    val intentosMaximos: Int = 6,
    val numeroPalabra: Int = 1,
    val palabrasPorPartida: Int = 5,
    val errorCampo: Boolean = false,
    val juegoTerminado: Boolean = false,
    val partidaGanada: Boolean = false,
    val puntuacion: Int = 0
)