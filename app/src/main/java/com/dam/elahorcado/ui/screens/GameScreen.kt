package com.dam.elahorcado.ui.screens

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dam.elahorcado.data.ETAPAS_AHORCADO
import com.dam.elahorcado.data.PENALIZACION_PISTA
import com.dam.elahorcado.data.etapaAhorcado
import com.dam.elahorcado.data.model.Category
import com.dam.elahorcado.data.model.Difficulty
import com.dam.elahorcado.ui.theme.ElAhorcadoTheme
import com.dam.elahorcado.viewmodel.EstadoPalabra
import com.dam.elahorcado.viewmodel.GameUiState
import com.dam.elahorcado.viewmodel.GameViewModel
import com.dam.elahorcado.R

//Pantalla de juego: obtiene el estado del ViewModel y gestiona el diálogo de abandonar.
//Todo el dibujo de la interfaz está en [GameContent], que no tiene estado propio.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    jugador: String,
    categoria: Category,
    dificultad: Difficulty,
    totalPalabras: Int,
    mostrarCategoria: Boolean,
    pistasActivadas: Boolean,
    gameViewModel: GameViewModel,
    onAbandonar: () -> Unit,
    onPartidaTerminada: (Int) -> Unit
) {
    val estado by gameViewModel.uiState.collectAsStateWithLifecycle()
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }

    // Red de seguridad: si el sistema mató el proceso y el ViewModel está vacío, se empieza de nuevo
    LaunchedEffect(Unit) {
        if (estado.palabraActual.isEmpty()) {
            gameViewModel.iniciarPartida(categoria, dificultad, totalPalabras)
        }
    }

    // Al terminar la partida se navega a Resultado pasando la puntuación
    LaunchedEffect(estado.partidaTerminada) {
        if (estado.partidaTerminada) onPartidaTerminada(estado.puntuacion)
    }

    // El botón "atrás" del sistema también pide confirmación
    BackHandler { mostrarDialogo = true }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.juego_titulo)) },
                actions = {
                    TextButton(onClick = { mostrarDialogo = true }) {
                        Text(stringResource(R.string.juego_abandonar))
                    }
                }
            )
        }
    ) { padding ->
        GameContent(
            jugador = jugador,
            categoria = categoria,
            dificultad = dificultad,
            estado = estado,
            mostrarCategoria = mostrarCategoria,
            pistasActivadas = pistasActivadas,
            onProbarLetra = gameViewModel::probarLetra,
            onPista = gameViewModel::usarPista,
            onContinuar = gameViewModel::continuar,
            modifier = Modifier.padding(padding)
        )
    }

    if (mostrarDialogo) {
        DialogoAbandonar(
            onConfirmar = {
                mostrarDialogo = false
                gameViewModel.reiniciar()
                onAbandonar()
            },
            onCancelar = { mostrarDialogo = false }
        )
    }
}

//Contenido de la partida. Sin estado: recibe el estado y los eventos por parámetro.
@Composable
fun GameContent(
    jugador: String,
    categoria: Category,
    dificultad: Difficulty,
    estado: GameUiState,
    mostrarCategoria: Boolean,
    pistasActivadas: Boolean,
    onProbarLetra: (String) -> Unit,
    onPista: () -> Unit,
    onContinuar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontal = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (horizontal) {
        // Apaisado: dibujo a la izquierda, controles a la derecha
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CabeceraPartida(jugador, categoria, dificultad, estado, mostrarCategoria)
                ZonaDibujo(estado, tamanoDibujo = 130.dp)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ZonaJuego(estado, pistasActivadas, onProbarLetra, onPista, onContinuar)
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CabeceraPartida(jugador, categoria, dificultad, estado, mostrarCategoria)
            ZonaDibujo(estado, tamanoDibujo = 180.dp)
            ZonaJuego(estado, pistasActivadas, onProbarLetra, onPista, onContinuar)
        }
    }
}

@Composable
fun CabeceraPartida(
    jugador: String,
    categoria: Category,
    dificultad: Difficulty,
    estado: GameUiState,
    mostrarCategoria: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(jugador, style = MaterialTheme.typography.titleMedium)
        // Ajuste "mostrar categoría": solo se ve la categoría si está activado
        val detalle = if (mostrarCategoria) {
            "${nombreCategoria(categoria)} · ${nombreDificultad(dificultad)}"
        } else {
            nombreDificultad(dificultad)
        }
        Text(detalle, style = MaterialTheme.typography.labelLarge)
        Text(stringResource(R.string.juego_palabra_num, estado.numeroPalabra, estado.totalPalabras))
        Text(
            stringResource(R.string.juego_puntos, estado.puntuacion),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun ZonaDibujo(estado: GameUiState, tamanoDibujo: Dp) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ImagenAhorcado(
            etapa = etapaAhorcado(estado.fallos, estado.intentosMaximos),
            modifier = Modifier.size(tamanoDibujo)
        )
        IntentosRestantes(fallos = estado.fallos, intentosMaximos = estado.intentosMaximos)
    }
}

@Composable
fun ZonaJuego(
    estado: GameUiState,
    pistasActivadas: Boolean,
    onProbarLetra: (String) -> Unit,
    onPista: () -> Unit,
    onContinuar: () -> Unit
) {
    PalabraOculta(texto = estado.palabraOculta)

    if (estado.estadoPalabra == EstadoPalabra.JUGANDO) {
        CampoLetra(letraRepetida = estado.letraRepetida, onProbar = onProbarLetra)

        if (pistasActivadas) {
            val restantes = estado.intentosMaximos - estado.fallos
            OutlinedButton(
                onClick = onPista,
                // con un solo intento la pista nos haría perder, así que se desactiva
                enabled = restantes > PENALIZACION_PISTA
            ) { Text(stringResource(R.string.juego_pista)) }
        }

        Text(
            stringResource(
                R.string.juego_letras_usadas,
                estado.letrasUsadas.joinToString(", ") { it.uppercase() }
            )
        )
    } else {
        ResultadoPalabra(
            acertada = estado.estadoPalabra == EstadoPalabra.ACERTADA,
            palabra = estado.palabraActual,
            esUltima = estado.numeroPalabra >= estado.totalPalabras,
            onContinuar = onContinuar
        )
    }
}

/** Dibujo del ahorcado (ahorcado_0.png ... ahorcado_6.png). Recibe solo la etapa (0..6), ya calculada. */
@Composable
fun ImagenAhorcado(etapa: Int, modifier: Modifier = Modifier) {
    val imagenes = listOf(
        R.drawable.ahorcado_0,
        R.drawable.ahorcado_1,
        R.drawable.ahorcado_2,
        R.drawable.ahorcado_3,
        R.drawable.ahorcado_4,
        R.drawable.ahorcado_5,
        R.drawable.ahorcado_6
    )
    val etapaSegura = etapa.coerceIn(0, ETAPAS_AHORCADO)
    Image(
        painter = painterResource(imagenes[etapaSegura]),
        contentDescription = stringResource(R.string.juego_dibujo, etapaSegura, ETAPAS_AHORCADO),
        modifier = modifier
    )
}

@Composable
fun IntentosRestantes(fallos: Int, intentosMaximos: Int, modifier: Modifier = Modifier) {
    val restantes = (intentosMaximos - fallos).coerceAtLeast(0)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.juego_intentos, restantes))
        LinearProgressIndicator(
            progress = { restantes.toFloat() / intentosMaximos },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun PalabraOculta(texto: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Text(
            text = texto,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CampoLetra(
    letraRepetida: Boolean,
    onProbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var letra by rememberSaveable { mutableStateOf("") }

    fun probar() {
        if (letra.isNotBlank()) {
            onProbar(letra)
            letra = ""
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = letra,
            // solo una letra (se descartan números y símbolos)
            onValueChange = { nueva -> if (nueva.length <= 1 && nueva.all { it.isLetter() }) letra = nueva },
            label = { Text(stringResource(R.string.juego_letra)) },
            isError = letraRepetida,
            supportingText = {
                if (letraRepetida) Text(stringResource(R.string.juego_letra_repetida))
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { probar() }),
            modifier = Modifier.width(140.dp)
        )
        Button(
            onClick = { probar() },
            enabled = letra.isNotBlank(),
            modifier = Modifier.padding(top = 8.dp)
        ) { Text(stringResource(R.string.juego_probar)) }
    }
}

/** Tarjeta que aparece al acabar una palabra: dice si se acertó y muestra la palabra. */
@Composable
fun ResultadoPalabra(
    acertada: Boolean,
    palabra: String,
    esUltima: Boolean,
    onContinuar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colores = if (acertada) {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    } else {
        CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    }
    Card(modifier = modifier.fillMaxWidth(), colors = colores) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(if (acertada) R.string.juego_acertaste else R.string.juego_fallaste),
                style = MaterialTheme.typography.titleLarge
            )
            Text(stringResource(R.string.juego_la_palabra_era, palabra.uppercase()))
            Button(onClick = onContinuar) {
                Text(
                    stringResource(
                        if (esUltima) R.string.juego_ver_resultado else R.string.juego_siguiente
                    )
                )
            }
        }
    }
}

@Composable
fun DialogoAbandonar(onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(stringResource(R.string.juego_dialogo_titulo)) },
        text = { Text(stringResource(R.string.juego_dialogo_texto)) },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text(stringResource(R.string.juego_si)) }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text(stringResource(R.string.juego_no)) }
        }
    )
}

// ---------------------------- Previews ----------------------------

private val estadoDemo = GameUiState(
    palabraActual = "elefante",
    palabraOculta = "E _ E _ _ _ _ E",
    letrasUsadas = listOf('e', 'x', 'q'),
    fallos = 2,
    intentosMaximos = 6,
    puntuacion = 40,
    numeroPalabra = 2,
    totalPalabras = 5
)

@Composable
private fun GameContentDemo(estado: GameUiState) {
    ElAhorcadoTheme {
        Surface {
            GameContent(
                jugador = "Ana",
                categoria = Category.ANIMALES,
                dificultad = Difficulty.NORMAL,
                estado = estado,
                mostrarCategoria = true,
                pistasActivadas = true,
                onProbarLetra = {},
                onPista = {},
                onContinuar = {}
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
fun GameContentPreview() = GameContentDemo(estadoDemo)

@Preview(showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun GameContentOscuroPreview() = GameContentDemo(estadoDemo)

@Preview(showBackground = true, heightDp = 800, locale = "en")
@Composable
fun GameContentInglesPreview() = GameContentDemo(
    estadoDemo.copy(
        fallos = 6,
        palabraOculta = "E L E F A N T E",
        estadoPalabra = EstadoPalabra.FALLADA
    )
)

