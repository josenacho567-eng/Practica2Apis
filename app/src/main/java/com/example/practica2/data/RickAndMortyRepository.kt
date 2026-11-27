package com.example.practica2.data

import com.example.practica2.data.mapeador.toDomain
import com.example.practica2.data.remote.RetrofitClient
import com.example.practica2.data.remote.RickAndMortyApiService
import com.example.practica2.model.RickAndMortyResponse

class RickAndMortyRepository(private val api: RickAndMortyApiService) {
    suspend fun obtenerPersonajes(page: Int): RickAndMortyResponse = api.obtenerPersonajes(page).toDomain()

    companion object {
        val instance by lazy {
            RickAndMortyRepository(RetrofitClient.rickAndMortyApi)
        }
    }
}
