package com.dam.elahorcado.ui.navigation

object Rutas {
    const val INICIO = "inicio"
    const val AJUSTES = "ajustes"
    const val JUEGO = "juego/{jugador}/{categoria}/{dificultad}"
    const val RESULTADO = "resultado/{jugador}/{puntuacion}"

    fun juego(jugador: String, categoria: String, dificultad: String) =
        "juego/${android.net.Uri.encode(jugador)}/$categoria/$dificultad"

    fun resultado(jugador: String, puntuacion: Int) =
        "resultado/${android.net.Uri.encode(jugador)}/$puntuacion"
}