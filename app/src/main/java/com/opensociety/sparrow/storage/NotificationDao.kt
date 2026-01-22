package com.opensociety.sparrow.storage

import android.app.Notification
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("SELECT * FROM notifications WHERE is_read = 0")  // Query for unread notifications
    suspend fun getUnreadNotifications(): List<NotificationEntity>

    @Query("UPDATE notifications SET is_read = 1 WHERE id = :notificationId")  // Mark a notification as read
    suspend fun markNotificationAsRead(notificationId: String)
}
