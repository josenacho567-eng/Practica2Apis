package com.example.practica2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favoritos_simpsons")
data class FavoritoSimpsonsEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val gender: String,
    val agregadoEn: Long = System.currentTimeMillis()
)
