package com.example.proyectobank.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyectobank.presentation.home.ShowHome
import com.example.proyectobank.presentation.login.ShowLogin
import com.example.proyectobank.presentation.profile.ShowProfile
import com.example.proyectobank.presentation.register.ShowRegister
import com.example.proyectobank.presentation.transfer.ShowTransfer

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            ShowLogin(navController = navController)
        }
        composable("register") {
            ShowRegister(navController = navController)
        }
        composable("home/{documentNumber}") { backStackEntry ->
            val documentNumber = backStackEntry.arguments?.getString("documentNumber") ?: ""
            ShowHome(documentNumber = documentNumber, navController = navController)
        }
        composable("transfer/{documentNumber}") { backStackEntry ->
            val documentNumber = backStackEntry.arguments?.getString("documentNumber") ?: ""
            ShowTransfer(documentNumber = documentNumber, navController = navController)
        }
        composable("profile/{documentNumber}") { backStackEntry ->
            val documentNumber = backStackEntry.arguments?.getString("documentNumber") ?: ""
            ShowProfile(documentNumber = documentNumber, navController = navController)
        }
    }
}
