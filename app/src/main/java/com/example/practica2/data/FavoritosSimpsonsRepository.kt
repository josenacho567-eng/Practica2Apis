package com.example.practica2.data

import com.example.practica2.data.local.FavoritoSimpsonsDao
import com.example.practica2.data.mapeador.aEntidadSimpsons
import com.example.practica2.data.mapeador.aResumen
import com.example.practica2.model.Personaje
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosSimpsonsRepository(private val dao: FavoritoSimpsonsDao) {
    fun observarFavoritos(): Flow<List<Personaje>> =
        dao.observarFavoritos().map { entidades -> entidades.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { ids -> ids.toSet() }

    suspend fun agregar(character: Personaje) = dao.insertar(character.aEntidadSimpsons())

    suspend fun quitar(id: Int) = dao.eliminarPorId(id)
}
