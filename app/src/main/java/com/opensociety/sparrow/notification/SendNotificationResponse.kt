package com.opensociety.sparrow.notification

data class SendNotificationResponse(
    val status: String,
    val message: String,
    val data: List<SendNotificationData>
)
