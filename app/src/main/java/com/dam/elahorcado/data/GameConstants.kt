package com.dam.elahorcado.data

import kotlin.math.ceil

//Puntos que se suman al acertar una palabra
const val SCORE_INCREASE = 20

//Palabra por partida por defecto
const val PALABRAS_POR_PARTIDA_DEFECTO = 5

//Intentos que se restan al usar una pista
const val PENALIZACION_PISTA = 1

//Puntos extra por cada intento sobrante
const val BONUS_POR_INTENTO_SOBRANTE = 5

// Dibujos del ahorcado con fallos: ahorcado_1 ... ahorcado_6 (ahorcado_0 = solo la horca)
const val ETAPAS_AHORCADO = 6

//Convierte los fallos en la etapa del dibujo (0..6) sea cual sea la dificultad,
// de forma que el muñeco se completa justo en el último fallo.
fun etapaAhorcado(fallos: Int, intentosMaximos: Int): Int {
    if (fallos <= 0) return 0
    val etapa = ceil(fallos * ETAPAS_AHORCADO / intentosMaximos.toDouble()).toInt()
    return etapa.coerceIn(1, ETAPAS_AHORCADO)
}