package com.example.practica2.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "simpsons_cache")
data class SimpsonsCacheEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val gender: String,
    val pagina: Int,
    val totalPaginas: Int
)
