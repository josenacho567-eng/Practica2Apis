package com.example.practica2.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica2.data.RickAndMortyRepository
import com.example.practica2.data.SimpsonsRepository
import com.example.practica2.model.Personaje
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class FuenteApi(val titulo: String) {
    RICK_AND_MORTY("Rick and Morty"),
    SIMPSONS("The Simpsons")
}

sealed interface PersonajesUiState {
    object Loading : PersonajesUiState
    data class Success(
        val personajes: List<Personaje>,
        val paginaActual: Int,
        val totalPaginas: Int
    ) : PersonajesUiState
    data class Error(val mensaje: String) : PersonajesUiState
}

class PersonajesViewModel(
    private val rickAndMortyRepo: RickAndMortyRepository = RickAndMortyRepository.instance,
    private val simpsonsRepo: SimpsonsRepository = SimpsonsRepository.instance
) : ViewModel() {

    private val _fuenteSeleccionada = MutableStateFlow(FuenteApi.RICK_AND_MORTY)
    val fuenteSeleccionada: StateFlow<FuenteApi> = _fuenteSeleccionada.asStateFlow()

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1
    private var totalPaginas = 1

    init {
        cargarPersonajes(1)
    }

    fun seleccionarFuente(fuente: FuenteApi) {
        if (_fuenteSeleccionada.value != fuente) {
            _fuenteSeleccionada.value = fuente
            cargarPersonajes(1)
        }
    }

    fun cargarPersonajes(pagina: Int = paginaActual) {
        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            try {
                when (_fuenteSeleccionada.value) {
                    FuenteApi.RICK_AND_MORTY -> {
                        val respuesta = rickAndMortyRepo.obtenerPersonajes(pagina)
                        paginaActual = pagina
                        totalPaginas = respuesta.info.pages
                        _uiState.value = PersonajesUiState.Success(
                            personajes = respuesta.results,
                            paginaActual = paginaActual,
                            totalPaginas = totalPaginas
                        )
                    }
                    FuenteApi.SIMPSONS -> {
                        val respuesta = simpsonsRepo.obtenerPersonajes(pagina)
                        paginaActual = pagina
                        totalPaginas = respuesta.pages
                        _uiState.value = PersonajesUiState.Success(
                            personajes = respuesta.results,
                            paginaActual = paginaActual,
                            totalPaginas = totalPaginas
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = PersonajesUiState.Error(
                    e.localizedMessage ?: "Error desconocido al cargar los personajes"
                )
            }
        }
    }

    fun paginaSiguiente() {
        if (paginaActual < totalPaginas) {
            cargarPersonajes(paginaActual + 1)
        }
    }

    fun paginaAnterior() {
        if (paginaActual > 1) {
            cargarPersonajes(paginaActual - 1)
        }
    }
}
