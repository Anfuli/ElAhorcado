package com.dam.elahorcado.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dam.elahorcado.data.model.Category
import com.dam.elahorcado.data.model.Difficulty
import com.dam.elahorcado.ui.theme.ElAhorcadoTheme
import com.dam.elahorcado.R

@Composable
fun HomeScreen(
    onJugar: (jugador: String, categoria: Category, dificultad: Difficulty) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var errorNombre by rememberSaveable { mutableStateOf(false) }
    var categoria by rememberSaveable { mutableStateOf(Category.ANIMALES) }
    var dificultad by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.inicio_titulo),
            style = MaterialTheme.typography.headlineLarge
        )

        CampoNombre(
            nombre = nombre,
            hayError = errorNombre,
            onCambio = {
                nombre = it
                errorNombre = false
            }
        )

        SelectorCategoria(seleccionada = categoria, onSeleccion = { categoria = it })

        SelectorDificultad(seleccionada = dificultad, onSeleccion = { dificultad = it })

        Button(
            onClick = {
                if (nombre.isBlank()) errorNombre = true
                else onJugar(nombre.trim(), categoria, dificultad)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.inicio_jugar)) }
    }
}

@Composable
fun CampoNombre(nombre: String, hayError: Boolean, onCambio: (String) -> Unit) {
    OutlinedTextField(
        value = nombre,
        onValueChange = onCambio,
        label = { Text(stringResource(R.string.inicio_nombre)) },
        isError = hayError,
        supportingText = {
            if (hayError) Text(stringResource(R.string.inicio_nombre_error))
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun SelectorCategoria(seleccionada: Category, onSeleccion: (Category) -> Unit) {
    Column {
        Text(
            stringResource(R.string.inicio_categoria),
            style = MaterialTheme.typography.titleMedium
        )
        Category.entries.forEach { cat ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = cat == seleccionada,
                        onClick = { onSeleccion(cat) },
                        role = Role.RadioButton
                    )
            ) {
                RadioButton(selected = cat == seleccionada, onClick = null)
                Spacer(Modifier.width(8.dp))
                Text(nombreCategoria(cat))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorDificultad(seleccionada: Difficulty, onSeleccion: (Difficulty) -> Unit) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = nombreDificultad(seleccionada),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.inicio_dificultad)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            Difficulty.entries.forEach { dif ->
                DropdownMenuItem(
                    text = { Text(nombreDificultad(dif)) },
                    onClick = {
                        onSeleccion(dif)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun nombreCategoria(cat: Category): String = when (cat) {
    Category.ANIMALES -> stringResource(R.string.cat_animales)
    Category.INFORMATICA -> stringResource(R.string.cat_informatica)
    Category.DEPORTES -> stringResource(R.string.cat_deportes)
}

@Composable
fun nombreDificultad(dif: Difficulty): String = when (dif) {
    Difficulty.FACIL -> stringResource(R.string.dif_facil)
    Difficulty.NORMAL -> stringResource(R.string.dif_normal)
    Difficulty.DIFICIL -> stringResource(R.string.dif_dificil)
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ElAhorcadoTheme {
        HomeScreen(onJugar = { _, _, _ -> })
    }
}