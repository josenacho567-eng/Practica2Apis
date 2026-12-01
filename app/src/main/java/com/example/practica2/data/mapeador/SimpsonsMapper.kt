package com.example.practica2.data.mapeador

import com.example.practica2.data.SimpsonsCharacterDto
import com.example.practica2.data.SimpsonsResponseDto
import com.example.practica2.data.local.FavoritoSimpsonsEntity
import com.example.practica2.data.local.SimpsonsCacheEntity
import com.example.practica2.model.Personaje
import com.example.practica2.model.SimpsonsResponse

fun SimpsonsResponseDto.toDomain(): SimpsonsResponse = SimpsonsResponse(
    count = count ?: 0,
    next = next,
    prev = prev,
    pages = pages ?: 1,
    results = results?.map { it.toDomain() } ?: emptyList()
)

fun SimpsonsCharacterDto.toDomain(): Personaje = Personaje(
    id = id ?: 0,
    name = name ?: "Desconocido",
    gender = gender ?: "Desconocido"
)

fun FavoritoSimpsonsEntity.aResumen(): Personaje =
    Personaje(id = id, name = name, gender = gender)

fun Personaje.aEntidadSimpsons(): FavoritoSimpsonsEntity =
    FavoritoSimpsonsEntity(id = id, name = name, gender = gender)

fun SimpsonsCacheEntity.aResumen(): Personaje =
    Personaje(id = id, name = name, gender = gender)

fun Personaje.aEntidadCacheSimpsons(pagina: Int, totalPaginas: Int): SimpsonsCacheEntity =
    SimpsonsCacheEntity(
        id = id,
        name = name,
        gender = gender,
        pagina = pagina,
        totalPaginas = totalPaginas
    )
