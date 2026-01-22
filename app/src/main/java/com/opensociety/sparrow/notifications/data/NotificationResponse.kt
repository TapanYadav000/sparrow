package com.opensociety.sparrow.notifications.data

data class NotificationResponse(
    val status: String,
    val message: String,
    val data: List<Notification>
)
