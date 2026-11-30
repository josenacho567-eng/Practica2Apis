package com.example.practica2.ui.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica2.model.Personaje
import com.example.practica2.ui.FuenteApi
import com.example.practica2.ui.PersonajeCard
import com.example.practica2.ui.theme.Practica2Theme

@Composable
fun FavoritosScreen(
    onBack: () -> Unit = {},
    onPersonajeClick: (Personaje) -> Unit = {},
    viewModel: FavoritosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val fuenteSeleccionada by viewModel.fuenteSeleccionada.collectAsState()

    FavoritosScreenContent(
        uiState = uiState,
        fuenteSeleccionada = fuenteSeleccionada,
        onSeleccionarFuente = viewModel::seleccionarFuente,
        onBack = onBack,
        onPersonajeClick = onPersonajeClick,
        onQuitarFavorito = viewModel::quitar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreenContent(
    uiState: FavoritosUiState,
    fuenteSeleccionada: FuenteApi = FuenteApi.RICK_AND_MORTY,
    onSeleccionarFuente: (FuenteApi) -> Unit = {},
    onBack: () -> Unit = {},
    onPersonajeClick: (Personaje) -> Unit = {},
    onQuitarFavorito: (Personaje) -> Unit = {}
) {
    val fuentes = FuenteApi.entries

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Favoritos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TabRow(
                selectedTabIndex = fuentes.indexOf(fuenteSeleccionada)
            ) {
                fuentes.forEach { fuente ->
                    Tab(
                        selected = fuente == fuenteSeleccionada,
                        onClick = { onSeleccionarFuente(fuente) },
                        text = { Text(fuente.titulo) }
                    )
                }
            }

            when {
                uiState.cargando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.favoritos.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aún no tienes favoritos",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.favoritos, key = { it.id }) { personaje ->
                            PersonajeCard(
                                personaje = personaje,
                                esFavorito = true,
                                mostrarFavorito = true,
                                onAlternarFavorito = { onQuitarFavorito(personaje) },
                                onClick = { onPersonajeClick(personaje) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Favoritos - Con Datos")
@Composable
private fun FavoritosScreenConDatosPreview() {
    Practica2Theme {
        FavoritosScreenContent(
            fuenteSeleccionada = FuenteApi.RICK_AND_MORTY,
            uiState = FavoritosUiState(
                favoritos = listOf(
                    Personaje(1, "Rick Sanchez", "Male"),
                    Personaje(2, "Morty Smith", "Male")
                ),
                cargando = false
            )
        )
    }
}

@Preview(showBackground = true, name = "Favoritos - Vacío")
@Composable
private fun FavoritosScreenVacioPreview() {
    Practica2Theme {
        FavoritosScreenContent(
            fuenteSeleccionada = FuenteApi.SIMPSONS,
            uiState = FavoritosUiState(
                favoritos = emptyList(),
                cargando = false
            )
        )
    }
}

@Preview(showBackground = true, name = "Favoritos - Cargando")
@Composable
private fun FavoritosScreenCargandoPreview() {
    Practica2Theme {
        FavoritosScreenContent(
            fuenteSeleccionada = FuenteApi.RICK_AND_MORTY,
            uiState = FavoritosUiState(
                favoritos = emptyList(),
                cargando = true
            )
        )
    }
}
