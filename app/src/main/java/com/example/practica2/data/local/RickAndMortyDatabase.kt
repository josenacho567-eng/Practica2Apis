package com.example.practica2.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FavoritoEntity::class,
        FavoritoSimpsonsEntity::class,
        RickAndMortyCacheEntity::class,
        SimpsonsCacheEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class RickAndMortyDatabase : RoomDatabase() {
    abstract fun favoritoDao(): FavoritoDao
    abstract fun favoritoSimpsonsDao(): FavoritoSimpsonsDao
    abstract fun rickAndMortyCacheDao(): RickAndMortyCacheDao
    abstract fun simpsonsCacheDao(): SimpsonsCacheDao

    companion object {
        @Volatile
        private var instancia: RickAndMortyDatabase? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favoritos_simpsons` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`gender` TEXT NOT NULL, " +
                        "`agregadoEn` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `rick_and_morty_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`gender` TEXT NOT NULL, " +
                        "`pagina` INTEGER NOT NULL, " +
                        "`totalPaginas` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `simpsons_cache` (" +
                        "`id` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`gender` TEXT NOT NULL, " +
                        "`pagina` INTEGER NOT NULL, " +
                        "`totalPaginas` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
            }
        }

        fun obtener(context: Context): RickAndMortyDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    RickAndMortyDatabase::class.java,
                    "PersonajesTotal.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3)
                    .build()
                    .also { instancia = it }
            }
    }
}
