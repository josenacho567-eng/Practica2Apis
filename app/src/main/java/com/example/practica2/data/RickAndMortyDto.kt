package com.example.practica2.data

data class PersonajesListResponse(
    val info: InfoPaginaDto,
    val results: List<ListaPersonajesDto>,
)

data class InfoPaginaDto(
    val count: Int,
    val pages: Int,
    val next: String?,
)
data class ListaPersonajesDto(
    val id: Int,
    val name: String,
    val gender: String
)
