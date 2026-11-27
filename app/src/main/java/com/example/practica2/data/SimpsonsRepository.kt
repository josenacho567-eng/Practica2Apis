package com.example.practica2.data

import com.example.practica2.data.mapeador.toDomain
import com.example.practica2.data.remote.RetrofitClient
import com.example.practica2.data.remote.SimpsonsApiService
import com.example.practica2.model.SimpsonsResponse

class SimpsonsRepository(private val api: SimpsonsApiService) {
    suspend fun obtenerPersonajes(page: Int): SimpsonsResponse = api.getCharacters(page).toDomain()

    companion object {
        val instance by lazy {
            SimpsonsRepository(RetrofitClient.simpsonsApi)
        }
    }
}
