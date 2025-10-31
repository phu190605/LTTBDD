package com.example.uthsmarttasks

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.rememberNavController
import com.example.uthsmarttasks.navigation.AppNavGraph
import com.example.uthsmarttasks.ui.theme.UTHSmartTasksTheme
// KHÔNG CẦN import android.content.Intent
// KHÔNG CẦN import com.facebook.CallbackManager
import com.facebook.appevents.AppEventsLogger
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.example.uthsmarttasks.ui.Screen.RequestNotificationPermission// <-- THÊM IMPORT

class MainActivity : ComponentActivity() {

    // ❌ ĐÃ XÓA companion object chứa CallbackManager.
    // Logic này sẽ được chuyển vào Composable của màn hình Login.

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Khởi tạo Firebase
        FirebaseApp.initializeApp(this)

        // ✅ Khởi tạo Facebook SDK
        // Các SDK mới tự động khởi tạo từ AndroidManifest.xml.
        // Bạn chỉ cần kích hoạt AppEventsLogger.
        AppEventsLogger.activateApp(application)

        // ✅ Lấy token Firebase (Giữ nguyên)
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.w("FCM", "Fetching FCM registration token failed", task.exception)
                return@addOnCompleteListener
            }
            val token = task.result
            Log.d("FCM Token", token)
        }

        // ✅ Giao diện Compose (Giữ nguyên)
        setContent {
            UTHSmartTasksTheme {
                RequestNotificationPermission()
                val navController = rememberNavController()
                // AppNavGraph của bạn sẽ điều hướng đến màn hình Login
                AppNavGraph(navController)
            }
        }
    }

    // ❌ ĐÃ XÓA phương thức onActivityResult()
    // Logic này sẽ được thay thế bằng Activity Result APIs trong màn hình Login.
}