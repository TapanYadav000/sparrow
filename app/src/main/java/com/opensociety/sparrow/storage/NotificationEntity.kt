package com.opensociety.sparrow.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val message: String,
    val timestamp: Long,
    var is_read: Boolean = false // Default is unread
)

