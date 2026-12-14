package com.example.ahorcado_afm.data

data class SettingsUiState(
    val darkTheme: Boolean = false,
    val wordsPerGame: Int = 5,
    val hintsEnabled: Boolean = true
)