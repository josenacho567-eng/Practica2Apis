package com.example.practica2.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica2.model.Personaje
import com.example.practica2.ui.theme.Practica2Theme

@Composable
fun PersonajesScreen(
    viewModel: PersonajesViewModel = viewModel(),
    onVerFavoritos: () -> Unit = {},
) {
    val fuenteSeleccionada by viewModel.fuenteSeleccionada.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    PersonajesScreenContent(
        fuenteSeleccionada = fuenteSeleccionada,
        uiState = uiState,
        onVerFavoritos = onVerFavoritos,
        onSeleccionarFuente = viewModel::seleccionarFuente,
        onReintentar = { viewModel.cargarPersonajes() },
        onAlternarFavorito = viewModel::alternarFavorito,
        onPaginaAnterior = viewModel::paginaAnterior,
        onPaginaSiguiente = viewModel::paginaSiguiente
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreenContent(
    fuenteSeleccionada: FuenteApi,
    uiState: PersonajesUiState,
    onVerFavoritos: () -> Unit = {},
    onSeleccionarFuente: (FuenteApi) -> Unit = {},
    onReintentar: () -> Unit = {},
    onAlternarFavorito: (Personaje) -> Unit = {},
    onPaginaAnterior: () -> Unit = {},
    onPaginaSiguiente: () -> Unit = {},
) {
    val fuentes = FuenteApi.entries

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Personajes") },
                actions = {
                    IconButton(onClick = onVerFavoritos) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Ver favoritos"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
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

            when (val state = uiState) {
                is PersonajesUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is PersonajesUiState.Error -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Error: ${state.mensaje}",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onReintentar) {
                            Text("Reintentar")
                        }
                    }
                }

                is PersonajesUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.personajes, key = { it.id }) { personaje ->
                                PersonajeCard(
                                    personaje = personaje,
                                    esFavorito = personaje.id in state.favoritosIds,
                                    mostrarFavorito = fuenteSeleccionada == FuenteApi.RICK_AND_MORTY,
                                    onAlternarFavorito = { onAlternarFavorito(personaje) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = onPaginaAnterior,
                                enabled = state.paginaActual > 1
                            ) {
                                Text("Anterior")
                            }

                            Text(
                                text = "Página ${state.paginaActual} de ${state.totalPaginas}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )

                            Button(
                                onClick = onPaginaSiguiente,
                                enabled = state.paginaActual < state.totalPaginas
                            ) {
                                Text("Siguiente")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PersonajeCard(
    personaje: Personaje,
    esFavorito: Boolean = false,
    mostrarFavorito: Boolean = false,
    onAlternarFavorito: () -> Unit = {},
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth().then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        top = 16.dp,
                        end = if (mostrarFavorito) 64.dp else 16.dp,
                        bottom = 16.dp
                    )
            ) {
                Text(
                    text = "#${personaje.id} - ${personaje.name}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Género: ${personaje.gender}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (mostrarFavorito) {
                IconButton(
                    onClick = onAlternarFavorito,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (esFavorito) Icons.Default.Favorite
                            else Icons.Default.FavoriteBorder,
                        contentDescription = if (esFavorito) "Quitar de favoritos"
                            else "Agregar a favoritos",
                        tint = if (esFavorito) Color(0xFFE53935)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Personajes - Con Datos")
@Composable
private fun PersonajesScreenSuccessPreview() {
    Practica2Theme {
        PersonajesScreenContent(
            fuenteSeleccionada = FuenteApi.RICK_AND_MORTY,
            uiState = PersonajesUiState.Success(
                personajes = listOf(
                    Personaje(1, "Rick Sanchez", "Male"),
                    Personaje(2, "Morty Smith", "Male"),
                    Personaje(3, "Summer Smith", "Female")
                ),
                paginaActual = 1,
                totalPaginas = 42,
                favoritosIds = setOf(1)
            )
        )
    }
}

@Preview(showBackground = true, name = "Personajes - Cargando")
@Composable
private fun PersonajesScreenLoadingPreview() {
    Practica2Theme {
        PersonajesScreenContent(
            fuenteSeleccionada = FuenteApi.RICK_AND_MORTY,
            uiState = PersonajesUiState.Loading
        )
    }
}

@Preview(showBackground = true, name = "Personajes - Error")
@Composable
private fun PersonajesScreenErrorPreview() {
    Practica2Theme {
        PersonajesScreenContent(
            fuenteSeleccionada = FuenteApi.SIMPSONS,
            uiState = PersonajesUiState.Error("No se pudo conectar al servidor")
        )
    }
}
