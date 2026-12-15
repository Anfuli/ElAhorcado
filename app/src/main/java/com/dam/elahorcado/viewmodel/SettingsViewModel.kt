package com.dam.elahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.elahorcado.data.PALABRAS_POR_PARTIDA_DEFECTO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val temaOscuro: Boolean = false,
    val palabrasPorPartida: Int = PALABRAS_POR_PARTIDA_DEFECTO,
    val pistasActivadas: Boolean = true,
    val mostrarCategoria: Boolean = true
)

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun cambiarTemaOscuro(activado: Boolean) =
        _uiState.update { it.copy(temaOscuro = activado) }

    fun cambiarPalabrasPorPartida(cantidad: Int) =
        _uiState.update { it.copy(palabrasPorPartida = cantidad) }

    fun cambiarPistas(activadas: Boolean) =
        _uiState.update { it.copy(pistasActivadas = activadas) }

    fun cambiarMostrarCategoria(mostrar: Boolean) =
        _uiState.update { it.copy(mostrarCategoria = mostrar) }
}