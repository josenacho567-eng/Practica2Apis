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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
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

// Lo único que el ViewModel maneja por su cuenta: el estado de la conexión con la API y la paginación.
private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val paginaActual: Int = 1,
    val totalPaginas: Int = 1
)

@OptIn(ExperimentalCoroutinesApi::class)
class PersonajesViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RickAndMortyDatabase.obtener(application)
    private val rickAndMortyRepo = RickAndMortyRepository(database.rickAndMortyCacheDao())
    private val simpsonsRepo = SimpsonsRepository(database.simpsonsCacheDao())
    private val favoritosRickAndMortyRepo = FavoritosRickAndMortyRepository(database.favoritoDao())
    private val favoritosSimpsonsRepo = FavoritosSimpsonsRepository(database.favoritoSimpsonsDao())

    private var cargaJob: Job? = null

    private val _fuenteSeleccionada = MutableStateFlow(FuenteApi.RICK_AND_MORTY)
    val fuenteSeleccionada: StateFlow<FuenteApi> = _fuenteSeleccionada.asStateFlow()

    private val _estadoRed = MutableStateFlow(EstadoRed())

    // Flujo de la lista guardada en Room según la API y página seleccionadas (Fuente única de verdad)
    private val personajesEnCache = combine(_fuenteSeleccionada, _estadoRed) { fuente, red ->
        fuente to red.paginaActual
    }.flatMapLatest { (fuente, pagina) ->
        when (fuente) {
            FuenteApi.RICK_AND_MORTY -> rickAndMortyRepo.observarPersonajesPorPagina(pagina)
            FuenteApi.SIMPSONS -> simpsonsRepo.observarPersonajesPorPagina(pagina)
        }
    }

    // Flujo de los IDs favoritos según la API seleccionada
    private val favoritosIds = combine(
        _fuenteSeleccionada,
        favoritosRickAndMortyRepo.observarIds(),
        favoritosSimpsonsRepo.observarIds()
    ) { fuente, idsRickAndMorty, idsSimpsons ->
        when (fuente) {
            FuenteApi.RICK_AND_MORTY -> idsRickAndMorty
            FuenteApi.SIMPSONS -> idsSimpsons
        }
    }

    // Combina los 3 flujos: 1. la lista guardada en Room, 2. estado de la red, 3. favoritos
    val uiState: StateFlow<PersonajesUiState> = combine(
        personajesEnCache,
        _estadoRed,
        favoritosIds
    ) { personajes, red, idsFavoritos ->
        when {
            red.cargando && personajes.isEmpty() -> PersonajesUiState.Loading
            red.error != null && personajes.isEmpty() -> PersonajesUiState.Error(red.error)
            else -> PersonajesUiState.Success(
                personajes = personajes,
                paginaActual = red.paginaActual,
                totalPaginas = red.totalPaginas,
                favoritosIds = idsFavoritos
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PersonajesUiState.Loading
    )

    init {
        cargarPersonajes(1)
    }

    fun seleccionarFuente(fuente: FuenteApi) {
        if (_fuenteSeleccionada.value != fuente) {
            _fuenteSeleccionada.value = fuente
            cargarPersonajes(1)
        }
    }

    fun cargarPersonajes(pagina: Int = _estadoRed.value.paginaActual) {
        cargaJob?.cancel()
        _estadoRed.update { it.copy(cargando = true, error = null, paginaActual = pagina) }
        cargaJob = viewModelScope.launch {
            try {
                when (_fuenteSeleccionada.value) {
                    FuenteApi.RICK_AND_MORTY -> {
                        if (rickAndMortyRepo.hayPersonajesEnPagina(pagina)) {
                            // Ya hay datos en Room: se muestran al instante y NO se llama a la API
                            val totalGuardado = rickAndMortyRepo.obtenerTotalPaginasGuardado()
                            _estadoRed.update {
                                it.copy(
                                    cargando = false,
                                    error = null,
                                    paginaActual = pagina,
                                    totalPaginas = totalGuardado
                                )
                            }
                        } else {
                            // Caché vacía para esta página: descargar de la API y guardar en Room
                            val totalPaginas = rickAndMortyRepo.cargarPagina(pagina)
                            _estadoRed.update {
                                it.copy(
                                    cargando = false,
                                    error = null,
                                    paginaActual = pagina,
                                    totalPaginas = totalPaginas
                                )
                            }
                        }
                    }

                    FuenteApi.SIMPSONS -> {
                        if (simpsonsRepo.hayPersonajesEnPagina(pagina)) {
                            // Ya hay datos en Room: se muestran al instante y NO se llama a la API
                            val totalGuardado = simpsonsRepo.obtenerTotalPaginasGuardado()
                            _estadoRed.update {
                                it.copy(
                                    cargando = false,
                                    error = null,
                                    paginaActual = pagina,
                                    totalPaginas = totalGuardado
                                )
                            }
                        } else {
                            // Caché vacía para esta página: descargar de la API y guardar en Room
                            val totalPaginas = simpsonsRepo.cargarPagina(pagina)
                            _estadoRed.update {
                                it.copy(
                                    cargando = false,
                                    error = null,
                                    paginaActual = pagina,
                                    totalPaginas = totalPaginas
                                )
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estadoRed.update {
                    it.copy(
                        cargando = false,
                        error = e.localizedMessage ?: "Error desconocido al cargar los personajes"
                    )
                }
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
        val red = _estadoRed.value
        if (red.paginaActual < red.totalPaginas) {
            cargarPersonajes(red.paginaActual + 1)
        }
    }

    fun paginaAnterior() {
        val red = _estadoRed.value
        if (red.paginaActual > 1) {
            cargarPersonajes(red.paginaActual - 1)
        }
    }
}
