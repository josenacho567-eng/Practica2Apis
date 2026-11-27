package com.example.practica2.data.remote

import com.example.practica2.data.PersonajesListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RickAndMortyApiService {
    @GET("character")
    suspend fun obtenerPersonajes(
        @Query("page") pagina: Int,
    ): PersonajesListResponse
}
