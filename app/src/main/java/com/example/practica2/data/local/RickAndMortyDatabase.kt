package com.example.practica2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database( entities = [FavoritoEntity::class], version = 1, exportSchema = false)
abstract class RickAndMortyDatabase : RoomDatabase(){
    abstract fun favoritoDao(): FavoritoDao
    companion object{
        @Volatile
        private var instancia: RickAndMortyDatabase? = null
        fun obtener(context: Context): RickAndMortyDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    RickAndMortyDatabase::class.java,
                    "PersonajesTotal.db"
                ).build().also { instancia = it }
            }
    }
}