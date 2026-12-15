package com.dam.elahorcado.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dam.elahorcado.ui.theme.ElAhorcadoTheme
import com.dam.elahorcado.viewmodel.SettingsUiState
import com.dam.elahorcado.viewmodel.SettingsViewModel
import com.dam.elahorcado.R

@Composable
fun SettingsScreen(settingsViewModel: SettingsViewModel) {
    val ajustes by settingsViewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        ajustes = ajustes,
        onTemaOscuro = settingsViewModel::cambiarTemaOscuro,
        onPalabras = settingsViewModel::cambiarPalabrasPorPartida,
        onPistas = settingsViewModel::cambiarPistas,
        onMostrarCategoria = settingsViewModel::cambiarMostrarCategoria
    )
}

/** Contenido sin estado de Ajustes: recibe el estado y los eventos por parámetro. */
@Composable
fun SettingsContent(
    ajustes: SettingsUiState,
    onTemaOscuro: (Boolean) -> Unit,
    onPalabras: (Int) -> Unit,
    onPistas: (Boolean) -> Unit,
    onMostrarCategoria: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.ajustes_titulo),
            style = MaterialTheme.typography.headlineLarge
        )

        FilaSwitch(
            texto = stringResource(R.string.ajustes_tema_oscuro),
            marcado = ajustes.temaOscuro,
            onCambio = onTemaOscuro
        )

        SelectorPalabras(cantidad = ajustes.palabrasPorPartida, onCambio = onPalabras)

        FilaSwitch(
            texto = stringResource(R.string.ajustes_pistas),
            marcado = ajustes.pistasActivadas,
            onCambio = onPistas
        )

        FilaCheckbox(
            texto = stringResource(R.string.ajustes_mostrar_categoria),
            marcado = ajustes.mostrarCategoria,
            onCambio = onMostrarCategoria
        )
    }
}

@Composable
fun FilaSwitch(texto: String, marcado: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(texto)
        Switch(checked = marcado, onCheckedChange = onCambio)
    }
}

@Composable
fun FilaCheckbox(texto: String, marcado: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = marcado, onCheckedChange = onCambio)
        Text(texto)
    }
}

// Palabras por partida: 5 o 10 (RadioButton)
private val OPCIONES_PALABRAS = listOf(5, 10)

@Composable
fun SelectorPalabras(cantidad: Int, onCambio: (Int) -> Unit) {
    Column {
        Text(
            stringResource(R.string.ajustes_palabras),
            style = MaterialTheme.typography.titleMedium
        )
        OPCIONES_PALABRAS.forEach { opcion ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = opcion == cantidad,
                        onClick = { onCambio(opcion) },
                        role = Role.RadioButton
                    )
            ) {
                RadioButton(selected = opcion == cantidad, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ajustes_palabras_opcion, opcion))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsContentPreview() {
    ElAhorcadoTheme {
        Surface {
            SettingsContent(SettingsUiState(), {}, {}, {}, {})
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SettingsContentOscuroPreview() {
    ElAhorcadoTheme {
        Surface {
            SettingsContent(SettingsUiState(temaOscuro = true), {}, {}, {}, {})
        }
    }
}
