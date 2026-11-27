package com.example.practica2.model

data class SimpsonsResponse(
    val count: Int,
    val next: String?,
    val prev: String?,
    val pages: Int,
    val results: List<Personaje>
)