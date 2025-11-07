package com.example.uthsmarttasks.ui.Screen

import android.app.Activity
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
// import androidx.navigation.NavController // <-- BẠN CÓ THỂ XÓA DÒNG NÀY
import com.example.uthsmarttasks.data.FirebaseAuthManager
import com.example.uthsmarttasks.ui.home.EmptyView
import com.example.uthsmarttasks.ui.theme.UTHSmartTasksTheme
import com.example.uthsmarttasks.viewmodel.LoginViewModel
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult

@Composable
fun LoginScreen(
    // ❌ ĐÃ XÓA: navController: NavController
    // ✅ ĐÃ THÊM: onLoginSuccess
    viewModel: LoginViewModel = viewModel(),
    onLoginSuccess: () -> Unit
) {
    val activity = LocalContext.current as Activity
    val uiState by viewModel.uiState.collectAsState()

    val isLoading = uiState.isLoading
    val isCodeSent = uiState.isCodeSent

    var phoneNumber by remember { mutableStateOf("+84") }
    var smsCode by remember { mutableStateOf("") }

    // --- 1. KHỞI TẠO CÁC LAUNCHER ---
    val callbackManager = remember { CallbackManager.Factory.create() }
    val loginManager = remember { LoginManager.getInstance() }

    val googleLoginLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK)
            viewModel.handleSignInResult(activity, result.data)
    }

    val facebookLoginLauncher = rememberLauncherForActivityResult(
        contract = loginManager.createLogInActivityResultContract(callbackManager)
    ) { _ ->
        Log.d("FB_LAUNCHER", "Facebook Activity Result received.")
    }

    DisposableEffect(Unit) {
        loginManager.registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) {
                Log.d("FB_LOGIN", "Success: ${result.accessToken.token}")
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
        onDispose {
            loginManager.unregisterCallback(callbackManager)
        }
    }

    // --- 2. GIAO DIỆN CHÍNH ---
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
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
        ) {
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

            Spacer(modifier = Modifier.height(40.dp))

            // ... (Nút Google và Facebook giữ nguyên)
            Button(
                onClick = {
                    val signInIntent = FirebaseAuthManager.googleSignInIntent(activity)
                    googleLoginLauncher.launch(signInIntent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                enabled = !isLoading
            ) {
                Text("Sign in with Google", color = Color.White, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    facebookLoginLauncher.launch(listOf("email", "public_profile"))
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2)),
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                enabled = !isLoading
            ) {
                Text("Sign in with Facebook", color = Color.White, fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Hoặc", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(24.dp))

            // --- 3. GIAO DIỆN ĐĂNG NHẬP SĐT ---
            AnimatedContent(
                targetState = isCodeSent,
                label = "PhoneAuthUI"
            ) { codeWasSent ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (!codeWasSent) {
                        // --- Giai đoạn 1: Nhập SĐT ---
                        TextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Số điện thoại (ví dụ: +84123456789)") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.5f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(50),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.sendVerificationCode(phoneNumber, activity)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                            enabled = !isLoading
                        ) {
                            Text("Gửi mã OTP", color = Color(0xFF0078D4), fontSize = 16.sp)
                        }
                    } else {
                        // --- Giai đoạn 2: Nhập OTP ---
                        TextField(
                            value = smsCode,
                            onValueChange = { smsCode = it },
                            label = { Text("Mã OTP (ví dụ: 123456)") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.5f),
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(50),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(0.8f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.signInWithSmsCode(smsCode)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)), // Màu xanh lá
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth(0.8f).height(55.dp),
                            enabled = !isLoading
                        ) {
                            Text("Xác nhận Đăng nhập", color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }

            if (isLoading) {
                Spacer(modifier = Modifier.height(20.dp))
                CircularProgressIndicator(color = Color.White)
            }

            // ✅ SỬA ĐỔI QUAN TRỌNG NẰM Ở ĐÂY
            if (uiState.isSuccess) {
                LaunchedEffect(uiState.isSuccess) {
                    Toast.makeText(activity, "Login successful!", Toast.LENGTH_SHORT).show()
                    // ❌ ĐÃ XÓA: navController.navigate("profile") { ... }

                    // ✅ ĐÃ THAY BẰNG:
                    onLoginSuccess()
                }
            }

            uiState.error?.let {
                LaunchedEffect(uiState.error) {
                    if (it.isNotEmpty()) {
                        Toast.makeText(activity, it, Toast.LENGTH_SHORT).show()
                        viewModel.clearError()
                    }
                }
            }
        }
    }
}
