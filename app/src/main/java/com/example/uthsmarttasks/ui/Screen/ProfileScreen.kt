package com.example.uthsmarttasks.ui.Screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
// ✅ ĐẢM BẢO BẠN ĐÃ IMPORT CÁI NÀY
import com.example.uthsmarttasks.data.FirebaseAuthManager
import com.google.firebase.auth.FirebaseUser
import com.example.uthsmarttasks.navigation.AppRoutes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(user: FirebaseUser?, navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = Color.White) },
                navigationIcon = {
                    // ✅ SỬA LỖI 1: NÚT NÀY GIỜ CHỈ ĐỂ QUAY LẠI
                    IconButton(onClick = {
                        navController.popBackStack() // <-- Chỉ quay lại HomeScreen
                    }) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0078D4))
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = rememberAsyncImagePainter(user?.photoUrl),
                contentDescription = "Profile Picture",
                modifier = Modifier
                    .size(130.dp)
                    .clip(CircleShape)
                    .border(3.dp, Color(0xFF0078D4), CircleShape)
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(user?.displayName ?: "No Name", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(user?.email ?: "No Email", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(50.dp))

            // ✅ SỬA LỖI 2: ĐỔI TÊN NÚT VÀ GIỮ NGUYÊN LOGIC ĐĂNG XUẤT
            Button(
                onClick = {
                    // Logic đăng xuất đã đúng
                    FirebaseAuthManager.signOut()
                    navController.navigate("login") {
                        // Xóa toàn bộ lịch sử (Home, Profile) để về Login
                        popUpTo(AppRoutes.HOME) { inclusive = true }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)), // <-- Đổi sang màu đỏ
                shape = RoundedCornerShape(25),
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(50.dp)
            ) {
                // ✅ ĐỔI TÊN NÚT
                Text("Đăng xuất", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}