package com.example.practica2.data

import com.example.practica2.data.local.FavoritoDao
import com.example.practica2.data.mapeador.aEntidad
import com.example.practica2.data.mapeador.aResumen
import com.example.practica2.model.Personaje
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class FavoritosRickAndMortyRepository(private val dao: FavoritoDao) {
    fun observarFavoritos(): Flow<List<Personaje>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }
    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }
    suspend fun agregar(character: Personaje) = dao.insertar(character.aEntidad())
    suspend fun quitar(id: Int) = dao.eliminarPorId(id)
}
