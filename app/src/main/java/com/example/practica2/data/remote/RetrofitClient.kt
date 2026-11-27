package com.example.practica2.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val SIMPSONS_BASE_URL = "https://thesimpsonsapi.com/api/"
    private const val RICK_AND_MORTY_BASE_URL = "https://rickandmortyapi.com/api/"

    private val clienteHttp: OkHttpClient = OkHttpClient.Builder()
        // Muestra cada peticion en Logcat (filtrar por "OkHttp"): util para depurar y para clase.
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    val simpsonsApi: SimpsonsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(SIMPSONS_BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objetos Kotlin
            .build()
            .create(SimpsonsApiService::class.java)
    }

    val rickAndMortyApi: RickAndMortyApiService by lazy {
        Retrofit.Builder()
            .baseUrl(RICK_AND_MORTY_BASE_URL)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objetos Kotlin
            .build()
            .create(RickAndMortyApiService::class.java)
    }
}
