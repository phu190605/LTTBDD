package com.example.navoop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun OnboardingScreen1(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // ✅ Sửa icon: dùng icon hệ thống thay vì ảnh drawable
            Image(
                painter = rememberVectorPainter(Icons.Default.AccessTime),
                contentDescription = null,
                modifier = Modifier
                    .size(150.dp)
                    .padding(bottom = 16.dp)
            )

            Text(
                "Easy Time Management",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "With management based on priority and daily tasks, stay focused and productive.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = { navController.navigate("onboarding2") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}
