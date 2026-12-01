package com.example.practica2.data.mapeador

import com.example.practica2.data.InfoPaginaDto
import com.example.practica2.data.ListaPersonajesDto
import com.example.practica2.data.PersonajesListResponse
import com.example.practica2.data.local.FavoritoEntity
import com.example.practica2.data.local.RickAndMortyCacheEntity
import com.example.practica2.model.InfoPagina
import com.example.practica2.model.Personaje
import com.example.practica2.model.RickAndMortyResponse

fun PersonajesListResponse.toDomain(): RickAndMortyResponse = RickAndMortyResponse(
    info = info.toDomain(),
    results = results.map { it.toDomain() }
)

fun InfoPaginaDto.toDomain(): InfoPagina = InfoPagina(
    count = count,
    pages = pages,
    next = next
)

fun ListaPersonajesDto.toDomain(): Personaje = Personaje(
    id = id,
    name = name,
    gender = gender
)

fun FavoritoEntity.aResumen(): Personaje =
    Personaje(id = id, name = name, gender = gender)

fun Personaje.aEntidad(): FavoritoEntity =
    FavoritoEntity(id = id, name = name, gender = gender)

fun RickAndMortyCacheEntity.aResumen(): Personaje =
    Personaje(id = id, name = name, gender = gender)

fun Personaje.aEntidadCacheRickAndMorty(pagina: Int, totalPaginas: Int): RickAndMortyCacheEntity =
    RickAndMortyCacheEntity(
        id = id,
        name = name,
        gender = gender,
        pagina = pagina,
        totalPaginas = totalPaginas
    )
