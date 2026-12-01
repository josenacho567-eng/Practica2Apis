package com.example.practica2.data

import com.example.practica2.data.local.SimpsonsCacheDao
import com.example.practica2.data.mapeador.aEntidadCacheSimpsons
import com.example.practica2.data.mapeador.aResumen
import com.example.practica2.data.mapeador.toDomain
import com.example.practica2.data.remote.RetrofitClient
import com.example.practica2.data.remote.SimpsonsApiService
import com.example.practica2.model.Personaje
import com.example.practica2.model.SimpsonsResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SimpsonsRepository(
    private val cacheDao: SimpsonsCacheDao,
    private val api: SimpsonsApiService = RetrofitClient.simpsonsApi
) {
    // La lista que ve el usuario: lo que haya guardado en Room para esa pagina, con o sin internet.
    fun observarPersonajesPorPagina(pagina: Int): Flow<List<Personaje>> =
        cacheDao.observarPorPagina(pagina).map { entidades -> entidades.map { it.aResumen() } }

    suspend fun hayPersonajesEnPagina(pagina: Int): Boolean =
        cacheDao.contarPorPagina(pagina) > 0

    suspend fun obtenerTotalPaginasGuardado(): Int =
        cacheDao.obtenerTotalPaginas() ?: 1

    // Pide la pagina a la API y la GUARDA en Room. Room emite la lista automaticamente.
    suspend fun cargarPagina(pagina: Int): Int {
        val respuesta = api.getCharacters(page = pagina).toDomain()
        val totalPaginas = respuesta.pages
        val entidades = respuesta.results.map {
            it.aEntidadCacheSimpsons(pagina = pagina, totalPaginas = totalPaginas)
        }
        cacheDao.insertarTodos(entidades)
        return totalPaginas
    }

    suspend fun obtenerPersonajes(page: Int): SimpsonsResponse =
        api.getCharacters(page).toDomain()
}
