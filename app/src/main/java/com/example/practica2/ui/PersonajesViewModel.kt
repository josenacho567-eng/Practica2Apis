package com.example.practica2.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practica2.data.FavoritosRickAndMortyRepository
import com.example.practica2.data.FavoritosSimpsonsRepository
import com.example.practica2.data.RickAndMortyRepository
import com.example.practica2.data.SimpsonsRepository
import com.example.practica2.data.local.RickAndMortyDatabase
import com.example.practica2.model.Personaje
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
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
        val totalPaginas: Int,
        val favoritosIds: Set<Int> = emptySet()
    ) : PersonajesUiState
    data class Error(val mensaje: String) : PersonajesUiState
}

class PersonajesViewModel @JvmOverloads constructor(
    application: Application,
    private val rickAndMortyRepo: RickAndMortyRepository = RickAndMortyRepository.instance,
    private val simpsonsRepo: SimpsonsRepository = SimpsonsRepository.instance
) : AndroidViewModel(application) {

    private val database = RickAndMortyDatabase.obtener(application)
    private val favoritosRickAndMortyRepo = FavoritosRickAndMortyRepository(database.favoritoDao())
    private val favoritosSimpsonsRepo = FavoritosSimpsonsRepository(database.favoritoSimpsonsDao())

    private var cargaJob: Job? = null

    private val _fuenteSeleccionada = MutableStateFlow(FuenteApi.RICK_AND_MORTY)
    val fuenteSeleccionada: StateFlow<FuenteApi> = _fuenteSeleccionada.asStateFlow()

    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = combine(
        _uiState,
        favoritosRickAndMortyRepo.observarIds(),
        favoritosSimpsonsRepo.observarIds(),
        _fuenteSeleccionada
    ) { estado, idsRickAndMorty, idsSimpsons, fuente ->
        when (estado) {
            is PersonajesUiState.Success -> estado.copy(
                favoritosIds = when (fuente) {
                    FuenteApi.RICK_AND_MORTY -> idsRickAndMorty
                    FuenteApi.SIMPSONS -> idsSimpsons
                }
            )
            else -> estado
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonajesUiState.Loading
    )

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
        cargaJob?.cancel()
        _uiState.value = PersonajesUiState.Loading
        cargaJob = viewModelScope.launch {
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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = PersonajesUiState.Error(
                    e.localizedMessage ?: "Error desconocido al cargar los personajes"
                )
            }
        }
    }

    fun alternarFavorito(personaje: Personaje) {
        val estado = uiState.value as? PersonajesUiState.Success ?: return
        val esFavorito = personaje.id in estado.favoritosIds
        val fuente = _fuenteSeleccionada.value
        viewModelScope.launch {
            when (fuente) {
                FuenteApi.RICK_AND_MORTY -> {
                    if (esFavorito) favoritosRickAndMortyRepo.quitar(personaje.id)
                    else favoritosRickAndMortyRepo.agregar(personaje)
                }
                FuenteApi.SIMPSONS -> {
                    if (esFavorito) favoritosSimpsonsRepo.quitar(personaje.id)
                    else favoritosSimpsonsRepo.agregar(personaje)
                }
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
