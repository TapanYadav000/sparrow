package com.opensociety.sparrow.notification

data class ReceiveNotificationInnerData(
    val reciver: String,
    val sender: SenderInfo,
    val timestamp: Timestamp,
    val status: Boolean
)