package com.example.bttuan3


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bttuan3.components.*


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UIComponentsApp()
        }
    }
}

@Composable
fun UIComponentsApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") { UIComponentsListScreen(navController) }
        composable("textDetail") { TextDetailScreen(navController) }
        composable("imageDetail") { ImageDetailScreen(navController) }
        composable("textField") { TextFieldScreen(navController) }
        composable("passwordField") { PasswordFieldScreen(navController) }
        composable("rowLayout") { RowLayoutScreen(navController) }
        composable("columnLayout") { ColumnLayoutScreen(navController) }
    }
}