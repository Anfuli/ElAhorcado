package com.dam.elahorcado.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dam.elahorcado.ui.theme.ElAhorcadoTheme
import com.dam.elahorcado.viewmodel.GameViewModel
import com.dam.elahorcado.viewmodel.PalabraJugada
import com.dam.elahorcado.R

//Pantalla de resultado. El jugador y la puntuación llegan como argumentos de ruta;
// el resumen de palabras sale del GameViewModel compartido con Juego.
@Composable
fun ResultScreen(
    jugador: String,
    puntuacion: Int,
    gameViewModel: GameViewModel,
    onVolverAJugar: () -> Unit
) {
    val estado by gameViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val textoCompartir = stringResource(R.string.resultado_compartir_texto, jugador, puntuacion)
    val tituloCompartir = stringResource(R.string.resultado_compartir_titulo)


    ResultContent(
        jugador = jugador,
        puntuacion = puntuacion,
        palabras = estado.palabrasJugadas,
        onCompartir = {
            // Intent implícito para compartir la puntuación con otras apps
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, textoCompartir)
            }
            context.startActivity(Intent.createChooser(intent, tituloCompartir))
        },
        onVolverAJugar = {
            gameViewModel.reiniciar()
            onVolverAJugar()
        }
    )
}

/** Contenido sin estado de la pantalla de resultado. */
@Composable
fun ResultContent(
    jugador: String,
    puntuacion: Int,
    palabras: List<PalabraJugada>,
    onCompartir: () -> Unit,
    onVolverAJugar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            stringResource(R.string.resultado_titulo),
            style = MaterialTheme.typography.headlineLarge
        )
        Text(stringResource(R.string.resultado_jugador, jugador))
        Text(
            stringResource(R.string.resultado_puntuacion, puntuacion),
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            stringResource(R.string.resultado_resumen),
            style = MaterialTheme.typography.titleMedium
        )

        ListaPalabras(
            palabras = palabras,
            modifier = Modifier.weight(1f)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCompartir) {
                Text(stringResource(R.string.resultado_compartir))
            }
            Button(onClick = onVolverAJugar) {
                Text(stringResource(R.string.resultado_volver))
            }
        }
    }
}

@Composable
fun ListaPalabras(palabras: List<PalabraJugada>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(palabras) { jugada -> ItemPalabra(jugada) }
    }
}

@Composable
fun ItemPalabra(jugada: PalabraJugada) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(jugada.palabra.uppercase(), style = MaterialTheme.typography.bodyLarge)
            Text(
                if (jugada.acertada) stringResource(R.string.resultado_acertada)
                else stringResource(R.string.resultado_fallada)
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 700)
@Composable
fun ResultContentPreview() {
    ElAhorcadoTheme {
        Surface {
            ResultContent(
                jugador = "Ana",
                puntuacion = 85,
                palabras = listOf(
                    PalabraJugada("elefante", true),
                    PalabraJugada("gato", false),
                    PalabraJugada("zorro", true)
                ),
                onCompartir = {},
                onVolverAJugar = {}
            )
        }
    }
}
