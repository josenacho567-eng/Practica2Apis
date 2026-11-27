package com.example.practica2.model

data class RickAndMortyResponse(
    val info: InfoPagina,
    val results: List<Personaje>,
)

data class InfoPagina(
    val count: Int,
    val pages: Int,
    val next: String?,
)
