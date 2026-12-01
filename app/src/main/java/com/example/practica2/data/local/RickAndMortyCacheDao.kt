package com.example.practica2.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RickAndMortyCacheDao {
    @Query("SELECT * FROM rick_and_morty_cache WHERE pagina = :pagina ORDER BY id ASC")
    fun observarPorPagina(pagina: Int): Flow<List<RickAndMortyCacheEntity>>

    @Query("SELECT * FROM rick_and_morty_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<RickAndMortyCacheEntity>>

    @Query("SELECT COUNT(*) FROM rick_and_morty_cache WHERE pagina = :pagina")
    suspend fun contarPorPagina(pagina: Int): Int

    @Query("SELECT MAX(totalPaginas) FROM rick_and_morty_cache")
    suspend fun obtenerTotalPaginas(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(personajes: List<RickAndMortyCacheEntity>)
}
