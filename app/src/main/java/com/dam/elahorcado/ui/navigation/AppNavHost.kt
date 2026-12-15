package com.dam.elahorcado.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dam.elahorcado.data.model.Category
import com.dam.elahorcado.data.model.Difficulty
import com.dam.elahorcado.ui.screens.GameScreen
import com.dam.elahorcado.ui.screens.HomeScreen
import com.dam.elahorcado.ui.screens.ResultScreen
import com.dam.elahorcado.ui.screens.SettingsScreen
import com.dam.elahorcado.viewmodel.GameViewModel
import com.dam.elahorcado.viewmodel.SettingsViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    settingsViewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val gameViewModel: GameViewModel = viewModel()
    val ajustes by settingsViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Rutas.INICIO,
        modifier = modifier
    ) {
        composable(Rutas.INICIO) {
            HomeScreen(onJugar = { jugador, categoria, dificultad ->
                // La partida se prepara SIEMPRE al pulsar Jugar, así nunca se arrastra
                // el estado de una partida anterior.
                gameViewModel.iniciarPartida(categoria, dificultad, ajustes.palabrasPorPartida)
                navController.navigate(Rutas.juego(jugador, categoria.name, dificultad.name))
            })
        }

        composable(
            route = Rutas.JUEGO,
            arguments = listOf(
                navArgument("jugador") { type = NavType.StringType },
                navArgument("categoria") { type = NavType.StringType },
                navArgument("dificultad") { type = NavType.StringType }
            )
        ) { entrada ->
            val jugador = entrada.arguments?.getString("jugador").orEmpty()
            val categoria = Category.valueOf(entrada.arguments?.getString("categoria")!!)
            val dificultad = Difficulty.valueOf(entrada.arguments?.getString("dificultad")!!)

            GameScreen(
                jugador = jugador,
                categoria = categoria,
                dificultad = dificultad,
                totalPalabras = ajustes.palabrasPorPartida,
                mostrarCategoria = ajustes.mostrarCategoria,
                pistasActivadas = ajustes.pistasActivadas,
                gameViewModel = gameViewModel,
                onAbandonar = {
                    navController.navigate(Rutas.INICIO) {
                        popUpTo(Rutas.INICIO) { inclusive = true }
                    }
                },
                onPartidaTerminada = { puntos ->
                    navController.navigate(Rutas.resultado(jugador, puntos)) {
                        popUpTo(Rutas.INICIO)
                    }
                }
            )
        }

        composable(
            route = Rutas.RESULTADO,
            arguments = listOf(
                navArgument("jugador") { type = NavType.StringType },
                navArgument("puntuacion") { type = NavType.IntType }
            )
        ) { entrada ->
            ResultScreen(
                jugador = entrada.arguments?.getString("jugador").orEmpty(),
                puntuacion = entrada.arguments?.getInt("puntuacion") ?: 0,
                gameViewModel = gameViewModel,
                onVolverAJugar = {
                    navController.navigate(Rutas.INICIO) {
                        popUpTo(Rutas.INICIO) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.AJUSTES) {
            SettingsScreen(settingsViewModel = settingsViewModel)
        }
    }
}