package com.example.practica2.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritoSimpsonsDao {
    @Query("SELECT * FROM favoritos_simpsons ORDER BY agregadoEn DESC")
    fun observarFavoritos(): Flow<List<FavoritoSimpsonsEntity>>

    @Query("SELECT id FROM favoritos_simpsons")
    fun observarIdsFavoritos(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoSimpsonsEntity)

    @Query("DELETE FROM favoritos_simpsons WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}
