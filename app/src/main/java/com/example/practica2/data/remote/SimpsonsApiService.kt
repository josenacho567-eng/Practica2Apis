package com.example.practica2.data.remote

import com.example.practica2.data.SimpsonsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface SimpsonsApiService {
    // TODO: Definir los endpoints de The Simpsons API (@GET, etc.)
    @GET("characters")
    suspend fun getCharacters(@Query("page") page: Int): SimpsonsResponseDto
}
