package com.opensociety.sparrow.profile

data class Connection(
    val _id: String,
    val connectionId: String,
    val by: User,
    val to: User,
    val status: String,
    val createdAt: String
)
