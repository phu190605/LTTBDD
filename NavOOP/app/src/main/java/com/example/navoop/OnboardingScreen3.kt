package com.example.navoop

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun OnboardingScreen3(navController: NavController) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            // ✅ Dùng icon hệ thống
            Image(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Success Icon",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "You're All Set!",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "Everything is ready. Let’s start managing your goals effectively!"
            )
        }

        // ✅ Nút Back / Get Started
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Back")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = { navController.navigate("main") },
                modifier = Modifier.weight(1f)
            ) {
                Text("Get Started")
            }
        }
    }
}
