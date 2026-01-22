package com.opensociety.sparrow.notifications.data

data class ConnectionStatusRequest(
    val connectionId: String,
    val status: String
)

