package com.example.navoop

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Welcome to Navoop!") }
            )
        }
    ) { innerPadding ->
        // 👇 Dùng innerPadding từ Scaffold để không bị che bởi AppBar
        Text(
            text = "This is the main screen.",
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        )
    }
}
