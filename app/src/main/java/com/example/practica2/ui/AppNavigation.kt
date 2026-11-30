package com.example.practica2.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practica2.ui.favoritos.FavoritosScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "personajes"
    ) {
        composable("personajes") {
            PersonajesScreen(
                onVerFavoritos = { navController.navigate("favoritos") }
            )
        }
        composable("favoritos") {
            FavoritosScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
