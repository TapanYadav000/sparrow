package com.opensociety.sparrow.notification

data class ReceiveNotificationResponse(
    val status: String,
    val message: String,
    val data: List<ReceiveNotificationData>
)
