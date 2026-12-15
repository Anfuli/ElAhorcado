package com.dam.elahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.dam.elahorcado.data.BONUS_POR_INTENTO_SOBRANTE
import com.dam.elahorcado.data.PALABRAS_POR_PARTIDA_DEFECTO
import com.dam.elahorcado.data.PENALIZACION_PISTA
import com.dam.elahorcado.data.SCORE_INCREASE
import com.dam.elahorcado.data.model.Category
import com.dam.elahorcado.data.model.Difficulty
import com.dam.elahorcado.data.words.palabrasAnimales
import com.dam.elahorcado.data.words.palabrasDeportes
import com.dam.elahorcado.data.words.palabrasInformatica
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.text.compareTo
import kotlin.times

//Toda la lógica del juego vive aquí. Lo comparten Juego y Resultado
//(se crea a nivel del NavHost), por eso Resultado puede leer el resumen
//de palabras sin recibirlo como argumento.
class GameViewModel : ViewModel() {

    // _uiState es privado y mutable; uiState es público y solo de lectura
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var palabrasUsadas: MutableSet<String> = mutableSetOf()
    private var palabrasDisponibles: Set<String> = emptySet()

    fun iniciarPartida(
        categoria: Category,
        dificultad: Difficulty,
        totalPalabras: Int = PALABRAS_POR_PARTIDA_DEFECTO
    ) {
        palabrasUsadas = mutableSetOf()
        palabrasDisponibles = when (categoria) {
            Category.ANIMALES -> palabrasAnimales
            Category.INFORMATICA -> palabrasInformatica
            Category.DEPORTES -> palabrasDeportes
        }
        _uiState.value = GameUiState(
            intentosMaximos = dificultad.intentosMaximos,
            totalPalabras = totalPalabras.coerceAtMost(palabrasDisponibles.size)
        )
        siguientePalabra()
    }

    fun reiniciar() {
        _uiState.value = GameUiState()
    }

    // Elige una palabra al azar que no se haya usado antes en la partida
    private fun siguientePalabra() {
        val nueva = palabrasDisponibles.filter { it !in palabrasUsadas }.random()
        palabrasUsadas.add(nueva)
        _uiState.update {
            it.copy(
                palabraActual = nueva,
                palabraOculta = calcularOculta(nueva, emptyList()),
                letrasUsadas = emptyList(),
                fallos = 0,
                letraRepetida = false,
                estadoPalabra = EstadoPalabra.JUGANDO
            )
        }
    }

    // La palabra oculta se calcula aquí y la UI solo la muestra
    private fun calcularOculta(palabra: String, letras: List<Char>): String =
        palabra.map { if (it in letras) it.uppercaseChar() else '_' }.joinToString(" ")

    fun probarLetra(texto: String) {
        val letra = texto.lowercase().firstOrNull { it.isLetter() } ?: return
        val estado = _uiState.value

        if (letra in estado.letrasUsadas) {
            _uiState.update { it.copy(letraRepetida = true) }
            return
        }
        aplicarLetra(letra, penalizacion = 0)
    }
    fun usarPista() {
        val estado = _uiState.value
        if (estado.estadoPalabra != EstadoPalabra.JUGANDO) return
        // Si solo queda un intento, la pista nos haría perder: no se permite
        if (estado.intentosMaximos - estado.fallos <= PENALIZACION_PISTA) return

        val letra = estado.palabraActual.filter { it !in estado.letrasUsadas }.randomOrNull() ?: return
        aplicarLetra(letra, penalizacion = PENALIZACION_PISTA)
    }

    // Lógica común de probar una letra (normal o por pista)
    private fun aplicarLetra(letra: Char, penalizacion: Int) {
        val estado = _uiState.value
        val nuevasLetras = estado.letrasUsadas + letra
        val acierto = letra in estado.palabraActual
        val nuevosFallos = when {
            penalizacion > 0 -> estado.fallos + penalizacion
            acierto -> estado.fallos
            else -> estado.fallos + 1
        }
        val oculta = calcularOculta(estado.palabraActual, nuevasLetras)

        _uiState.update {
            it.copy(
                letrasUsadas = nuevasLetras,
                fallos = nuevosFallos,
                palabraOculta = oculta,
                letraRepetida = false
            )
        }

        val palabraCompleta = '_' !in oculta
        val sinIntentos = nuevosFallos >= estado.intentosMaximos
        if (palabraCompleta || sinIntentos) terminarPalabra(palabraCompleta)
    }

    // Cierra la palabra: suma puntos y la guarda en el resumen. NO avanza todavía,
    // para que el jugador vea si ha acertado y cuál era la palabra.
    private fun terminarPalabra(acertada: Boolean) {
        val estado = _uiState.value
        val sobrantes = estado.intentosMaximos - estado.fallos
        val puntos = if (acertada) SCORE_INCREASE + sobrantes * BONUS_POR_INTENTO_SOBRANTE else 0

        _uiState.update {
            it.copy(
                puntuacion = it.puntuacion + puntos,
                palabrasJugadas = it.palabrasJugadas + PalabraJugada(it.palabraActual, acertada),
                estadoPalabra = if (acertada) EstadoPalabra.ACERTADA else EstadoPalabra.FALLADA,
                // al perder se muestra la palabra completa
                palabraOculta = if (acertada) it.palabraOculta
                else it.palabraActual.uppercase().toList().joinToString(" ")
            )
        }
    }

    // Botón "Siguiente palabra" / "Ver resultado"
    fun continuar() {
        val estado = _uiState.value
        if (estado.estadoPalabra == EstadoPalabra.JUGANDO) return

        if (estado.numeroPalabra >= estado.totalPalabras) {
            _uiState.update { it.copy(partidaTerminada = true) }
        } else {
            _uiState.update { it.copy(numeroPalabra = it.numeroPalabra + 1) }
            siguientePalabra()
        }
    }
}
