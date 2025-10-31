package com.example.uthsmarttasks.ui.Screen

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.uthsmarttasks.data.FirebaseAuthManager
import com.example.uthsmarttasks.viewmodel.LoginViewModel
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager // <-- IMPORT QUAN TRỌNG
import com.facebook.login.LoginResult

@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel = viewModel()) {
    val activity = LocalContext.current as Activity
    val uiState by viewModel.uiState.collectAsState()

    // 1. KHỞI TẠO CALLBACK MANAGER VÀ LOGIN MANAGER
    val callbackManager = remember { CallbackManager.Factory.create() }
    val loginManager = remember { LoginManager.getInstance() }

    // 2. LAUNCHER CHO GOOGLE (Giữ nguyên)
    val googleLoginLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK)
            viewModel.handleSignInResult(activity, result.data)
    }

    // 3. LAUNCHER CHO FACEBOOK (CONTRACT ĐÚNG)
    val facebookLoginLauncher = rememberLauncherForActivityResult<Collection<String>, CallbackManager.ActivityResultParameters>(        // ✅ SỬ DỤNG CONTRACT NÀY (Sẽ hoạt động sau khi update dependency)
        contract = loginManager.createLogInActivityResultContract(callbackManager)    ) {
        // Kết quả đã được CallbackManager xử lý (xem bước 4)
        // Không cần đọc 'result' ở đây.
        Log.d("FB_LAUNCHER", "Facebook Activity Result received.")    }

    // 4. ĐĂNG KÝ CALLBACK (Nơi xử lý logic)
    // Sử dụng DisposableEffect để đăng ký và hủy đăng ký theo vòng đời Composable
    DisposableEffect(Unit) {
        loginManager.registerCallback(callbackManager, object : FacebookCallback<LoginResult> {

            override fun onSuccess(result: LoginResult) {
                Log.d("FB_LOGIN", "Success: ${result.accessToken.token}")
                // Gọi ViewModel để xử lý đăng nhập Firebase
                viewModel.handleFacebookAccessToken(result.accessToken)
            }

            override fun onCancel() {
                Log.d("FB_LOGIN", "Canceled")
                Toast.makeText(activity, "Login cancelled.", Toast.LENGTH_SHORT).show()
            }

            override fun onError(error: FacebookException) {
                Log.e("FB_LOGIN", "Error: ${error.message}")
                Toast.makeText(activity, error.message ?: "Facebook login error", Toast.LENGTH_SHORT).show()
            }
        })

        // Hủy đăng ký callback khi Composable bị hủy
        onDispose {
            loginManager.unregisterCallback(callbackManager)
        }
    }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0078D4), Color(0xFFE3F2FD))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            // ... (Text UTH SmartTasks giữ nguyên)
            Text(
                "UTH SmartTasks",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Manage smarter, not harder",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(100.dp))

            // 🔹 Google Login
            Button(
                onClick = {
                    val signInIntent = FirebaseAuthManager.googleSignInIntent(activity)
                    googleLoginLauncher.launch(signInIntent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(55.dp)
            ) {
                Text("Sign in with Google", color = Color.White, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🔹 Facebook Login
            Button(
                onClick = {
                    // 5. GỌI LAUNCHER KHI BẤM NÚT
                    facebookLoginLauncher.launch(listOf( "public_profile"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(55.dp)
            ) {
                Text("Sign in with Facebook", color = Color.White, fontSize = 16.sp)
            }

            // ✅ Khối này bây giờ sẽ xử lý cả Google và Facebook
            if (uiState.isSuccess) {
                LaunchedEffect(uiState.isSuccess) {
                    Toast.makeText(activity, "Login successful!", Toast.LENGTH_SHORT).show()
                    navController.navigate("profile") {
                        launchSingleTop = true
                        popUpTo("login") { inclusive = true } // Xóa màn hình Login khỏi backstack
                    }
                }
            }

            uiState.error?.let {
                // Hiển thị lỗi (nếu có) từ ViewModel
                LaunchedEffect(uiState.error) {
                    if (it.isNotEmpty()) { // Chỉ hiển thị nếu lỗi không rỗng
                        Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearError() // Thêm hàm này vào ViewModel để xóa lỗi sau khi hiển thị
                    }
                }
            }
        }
    }
}