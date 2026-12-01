package com.example.practica2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rick_and_morty_cache")
data class RickAndMortyCacheEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val gender: String,
    val pagina: Int,
    val totalPaginas: Int
)
