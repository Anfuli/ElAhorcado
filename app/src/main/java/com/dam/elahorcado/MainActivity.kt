package com.dam.elahorcado

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dam.elahorcado.ui.navigation.AppNavHost
import com.dam.elahorcado.ui.navigation.Rutas
import com.dam.elahorcado.ui.theme.ElAhorcadoTheme
import com.dam.elahorcado.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsViewModel: SettingsViewModel = viewModel()
            val ajustes by settingsViewModel.uiState.collectAsStateWithLifecycle()

            ElAhorcadoTheme(darkTheme = ajustes.temaOscuro, dynamicColor = false) {
                AppPrincipal(settingsViewModel)
            }
        }
    }
}

@Composable
fun AppPrincipal(settingsViewModel: SettingsViewModel) {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val enAjustes = entrada?.destination?.route == Rutas.AJUSTES

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = !enAjustes,
                    onClick = {
                        navController.navigate(Rutas.INICIO) {
                            popUpTo(Rutas.INICIO) { inclusive = true }
                        }
                    },
                    icon = { Icon(Icons.Filled.PlayArrow, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_jugar)) }
                )
                NavigationBarItem(
                    selected = enAjustes,
                    onClick = {
                        navController.navigate(Rutas.AJUSTES) { launchSingleTop = true }
                    },
                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_ajustes)) }
                )
            }
        }
    ) { padding ->
        AppNavHost(
            navController = navController,
            settingsViewModel = settingsViewModel,
            // consumeWindowInsets evita que el Scaffold interno de Juego repita el padding de las barras
            modifier = Modifier.padding(padding).consumeWindowInsets(padding)
        )
    }
}