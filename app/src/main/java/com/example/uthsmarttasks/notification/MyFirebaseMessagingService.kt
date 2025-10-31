package com.example.uthsmarttasks.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log // <-- Thêm Log
import androidx.core.app.NotificationCompat
import com.example.uthsmarttasks.MainActivity
import com.example.uthsmarttasks.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "MyFirebaseMsgService"
        private const val CHANNEL_ID = "UTHSmartTasksChannel"
    }

    /**
     * Được gọi khi nhận được tin nhắn MỚI (khi app đang chạy ở foreground).
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d(TAG, "From: ${remoteMessage.from}")

        remoteMessage.notification?.let {
            Log.d(TAG, "Notification Body: ${it.body}")
            sendNotification(it.title ?: "UTHSmartTasks", it.body ?: "Bạn có thông báo mới!")
        }
    }

    /**
     * ✅ ĐƯỢC GỌI KHI TOKEN THAY ĐỔI
     * Đây là nơi bạn nên gửi token lên server (nếu có).
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Refreshed token: $token")
        // Gửi token này lên máy chủ của bạn
        // sendRegistrationToServer(token)
    }

    private fun sendNotification(title: String, messageBody: String) {
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = CHANNEL_ID // Sử dụng hằng số
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            // ✅ ĐÃ SỬA: Thay bằng icon chỉ có màu trắng và trong suốt
            // Bạn phải tạo file 'ic_notification' trong res/drawable
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH) // Ưu tiên cao để hiển thị

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Tạo Channel (cho Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "UTHSmartTasks Notifications",
                NotificationManager.IMPORTANCE_HIGH // Dùng HIGH cho thông báo quan trọng
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(0, notificationBuilder.build())
    }
}