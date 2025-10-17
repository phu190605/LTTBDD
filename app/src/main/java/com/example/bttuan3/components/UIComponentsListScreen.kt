package com.example.bttuan3.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UIComponentsListScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("UI Components List") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Display", style = MaterialTheme.typography.titleMedium)
            ComponentButton("Text", "Displays text") { navController.navigate("textDetail") }
            ComponentButton("Image", "Displays an image") { navController.navigate("imageDetail") }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Input", style = MaterialTheme.typography.titleMedium)
            ComponentButton("TextField", "Input field for text") { navController.navigate("textField") }
            ComponentButton("PasswordField", "Input field for passwords") { navController.navigate("passwordField") }

            Spacer(modifier = Modifier.height(12.dp))

            Text("Layout", style = MaterialTheme.typography.titleMedium)
            ComponentButton("Column", "Arranges elements vertically") { navController.navigate("columnLayout") }
            ComponentButton("Row", "Arranges elements horizontally") { navController.navigate("rowLayout") }
        }
    }
}

@Composable
fun ComponentButton(title: String, desc: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(desc, style = MaterialTheme.typography.bodySmall)
        }
    }
}
