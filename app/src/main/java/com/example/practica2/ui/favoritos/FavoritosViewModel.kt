package com.example.practica2.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica2.data.FavoritosRickAndMortyRepository
import com.example.practica2.data.FavoritosSimpsonsRepository
import com.example.practica2.data.local.RickAndMortyDatabase
import com.example.practica2.model.Personaje
import com.example.practica2.ui.FuenteApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<Personaje> = emptyList(),
    val cargando: Boolean = true
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {
    private val database = RickAndMortyDatabase.obtener(application)
    private val favoritosRickAndMortyRepo = FavoritosRickAndMortyRepository(database.favoritoDao())
    private val favoritosSimpsonsRepo = FavoritosSimpsonsRepository(database.favoritoSimpsonsDao())

    private val _fuenteSeleccionada = MutableStateFlow(FuenteApi.RICK_AND_MORTY)
    val fuenteSeleccionada: StateFlow<FuenteApi> = _fuenteSeleccionada.asStateFlow()

    val uiState: StateFlow<FavoritosUiState> = combine(
        favoritosRickAndMortyRepo.observarFavoritos(),
        favoritosSimpsonsRepo.observarFavoritos(),
        _fuenteSeleccionada
    ) { listaRickAndMorty, listaSimpsons, fuente ->
        val lista = when (fuente) {
            FuenteApi.RICK_AND_MORTY -> listaRickAndMorty
            FuenteApi.SIMPSONS -> listaSimpsons
        }
        FavoritosUiState(favoritos = lista, cargando = false)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritosUiState()
    )

    fun seleccionarFuente(fuente: FuenteApi) {
        _fuenteSeleccionada.value = fuente
    }

    fun quitar(personaje: Personaje) {
        val fuente = _fuenteSeleccionada.value
        viewModelScope.launch {
            when (fuente) {
                FuenteApi.RICK_AND_MORTY -> favoritosRickAndMortyRepo.quitar(personaje.id)
                FuenteApi.SIMPSONS -> favoritosSimpsonsRepo.quitar(personaje.id)
            }
        }
    }
}
