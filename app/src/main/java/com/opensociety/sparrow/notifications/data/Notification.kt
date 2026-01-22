package com.opensociety.sparrow.notifications.data

data class Notification(
    val _id: String,
    val type: String,
    val title: String,
    val content: String,
    val recipient: String,
    val sender: Sender,
    val read: Boolean,
    val priority: String,
    val action_id: String,
    val delivery_methods: List<String>,
    val timestamp: String,
    val attachments: List<String>,
    val createdAt: String? = null, // Optional field
    val updatedAt: String? = null // Optional field
)
