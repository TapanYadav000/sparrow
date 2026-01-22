package com.opensociety.sparrow.notification

data class SendNotificationInnerData(
    val reciver: ReceiverInfo,
    val sender: String,
    val timestamp: Timestamp,
    val status: Boolean
)
