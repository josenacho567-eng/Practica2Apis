package com.example.practica2.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica2.data.FavoritosRickAndMortyRepository
import com.example.practica2.data.local.RickAndMortyDatabase
import com.example.practica2.model.Personaje
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<Personaje> = emptyList(),
    val cargando: Boolean = true
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {
    private val favoritosRepositorio = FavoritosRickAndMortyRepository(
        RickAndMortyDatabase.obtener(application).favoritoDao()
    )

    val uiState: StateFlow<FavoritosUiState> = favoritosRepositorio.observarFavoritos()
        .map { lista -> FavoritosUiState(favoritos = lista, cargando = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun quitar(personaje: Personaje) {
        viewModelScope.launch {
            favoritosRepositorio.quitar(personaje.id)
        }
    }
}
