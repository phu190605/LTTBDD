package com.example.uthsmarttasks.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.uthsmarttasks.ui.Screen.ProfileScreen
import com.example.uthsmarttasks.ui.Screen.LoginScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = "login") {
        composable("login") { LoginScreen(navController) }
        composable("profile") {
            val user = FirebaseAuth.getInstance().currentUser
            ProfileScreen(user, navController)
        }
    }
}
