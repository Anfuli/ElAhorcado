package com.dam.elahorcado.viewmodel

//Resumen de una palabra jugada (lo muestra la pantalla Resultado)
data class PalabraJugada(
    val palabra: String,
    val acertada: Boolean
)

// Estado de la palabra que se está jugando
enum class EstadoPalabra { JUGANDO, ACERTADA, FALLADA }

// Estado inmutable de la partida: la UI solo lo lee, nunca lo modifica
data class GameUiState(
    val palabraActual: String = "",
    val palabraOculta: String = "",
    val letrasUsadas: List<Char> = emptyList(),
    val fallos: Int = 0,
    val intentosMaximos: Int = 6,
    val puntuacion: Int = 0,
    val numeroPalabra: Int = 1,
    val totalPalabras: Int = 5,
    val palabrasJugadas: List<PalabraJugada> = emptyList(),
    val letraRepetida: Boolean = false,
    val estadoPalabra: EstadoPalabra = EstadoPalabra.JUGANDO,
    val partidaTerminada: Boolean = false
)