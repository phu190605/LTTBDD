package com.example.uthsmarttasks.ui.Screen
import android.Manifest
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun RequestNotificationPermission() {
    // Chỉ chạy trên Android 13 (API 33, TIRAMISU) trở lên
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

        // Chuẩn bị launcher để xin quyền
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { isGranted: Boolean ->
                if (isGranted) {
                    Log.d("Permission", "POST_NOTIFICATIONS permission granted")
                } else {
                    Log.w("Permission", "POST_NOTIFICATIONS permission denied")
                    // Tùy chọn: Hiển thị thông báo giải thích
                }
            }
        )

        // Dùng LaunchedEffect để chạy một lần khi Composable hiển thị
        LaunchedEffect(key1 = Unit) {
            // (Bạn có thể kiểm tra xem quyền đã được cấp chưa trước khi xin)
            Log.d("Permission", "Requesting POST_NOTIFICATIONS permission...")
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}