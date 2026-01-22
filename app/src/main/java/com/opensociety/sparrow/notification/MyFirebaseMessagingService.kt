package com.opensociety.sparrow.notification

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import android.util.Log
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.opensociety.sparrow.R

import com.opensociety.sparrow.chats.ChatActivity
import com.opensociety.sparrow.storage.AppDatabase
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyFirebaseMessagingService : FirebaseMessagingService() {
/*    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM Notification", "New token: $token")
        // Optionally send the token to your server
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.d("FCM Notification", "Message received from: ${remoteMessage.from}")

        // Check if the message contains a notification payload
        remoteMessage.notification?.let {
            val title = it.title ?: "No Title"
            val body = it.body ?: "No Body"
            Log.d("FCM Notification", "Notification Title: $title")
            Log.d("FCM Notification", "Notification Body: $body")
            showNotification(title, body, remoteMessage.data)
        }

        // Check if message contains a data payload
        if (remoteMessage.data.isNotEmpty()) {
            val data = remoteMessage.data
            val chatId = data["chatId"] ?: ""
            val otherMemberName = data["othermembername"] ?: ""
            val currentUserName = data["currentUserName"] ?: ""
            val clickAction = data["click_action"] ?: ""
            val localMessageId = data["localMessageId"] ?: ""
//            val membersJson = data["members"] ?: "[]"

            Log.d("FCM Notification", "click_action: $clickAction")
            Log.d("FCM Notification", "Data payload received: $data")

            // Handle the click action to open the ChatActivity
            if (clickAction == "ACTION_CHAT") {
                Log.d("FCM Notification", "Opening ChatActivity for chatId: $chatId")
                openChatActivity(chatId, otherMemberName, currentUserName, localMessageId)
            } else {
                Log.d("FCM Notification", "Unknown click_action: $clickAction")
            }
        } else {
            Log.w("FCM Notification", "No data payload found in the message.")
        }
    }

    private fun showNotification(title: String?, message: String?, data: Map<String, String>) {
        val channelId = "default_channel_id"
        val notificationId = 1
        val notificationManager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create a notification channel (for API 26+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Default Channel",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Default Channel for App Notifications"
            }
            notificationManager.createNotificationChannel(channel)
            Log.d("FCM Notification", "Notification channel created: $channelId")
        }

        // Create the intent for the notification click
        val intent = Intent(this, ChatActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("chatId", data["chatId"])
            putExtra("otherMemberName", data["othermembername"])
            putExtra("currentUserName", data["currentUserName"])
            putExtra("localMessageId", data["localMessageId"])
//            putExtra("members", data["members"])
            // Pass any additional data you need
        }
        Log.d("FCM Notification", "PendingIntent created for ChatActivity")

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build and display the notification
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)  // Use your app's icon here
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notificationManager.notify(notificationId, notificationBuilder.build())
        Log.d("FCM Notification", "Notification displayed with title: $title and message: $message")
    }

    // Open Chat Activity with required data
    private fun openChatActivity(
        chatId: String,
        otherMemberName: String,
        currentUserName: String,
        localMessageId: String
    ) {
        serviceScope.launch {
            Log.d("FCM Notification", "Fetching profile for user: $currentUserName")
            val profileDao = AppDatabase.getDatabase(applicationContext).profileDao()
            val profile = profileDao.getProfileById(currentUserName)

            withContext(Dispatchers.Main) {
                profile?.let {
                    val membersList = listOf(
                        Member("model4", "model4", "https://storage.googleapis.com/heartrate-35a8f.appspot.com/userphotos/model4/86c80174-aded-4f36-8309-96f5e1042c05temp_image.jpg"),
                        Member("backpain", "Blakey", "https://storage.googleapis.com/heartrate-35a8f.appspot.com/userphotos/backpain/bde68f7a-91f3-4a32-8e3a-245128a5e7adtemp_image.jpg")
                    )
                    val membersJson = Gson().toJson(membersList)

                    val intent = Intent(this@MyFirebaseMessagingService, ChatActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        putExtra("chatId", chatId)
                        putExtra("userName", it.name)
                        putExtra("userPhotoUrl", it.mainPhotoUrl)
                        putExtra("otherMemberName", otherMemberName)
                        putExtra("currentUserName", currentUserName)
                        putExtra("localMessageId", localMessageId)
                        putExtra("members", membersJson) // Pass the members JSON
                    }
                    startActivity(intent)
                } ?: run {
                    Log.e("FCM Notification", "Profile not found for $currentUserName")
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel() // Cancel any running coroutines when service is destroyed
        Log.d("FCM Notification", "MyFirebaseMessagingService destroyed and job cancelled")
    }*/
}











