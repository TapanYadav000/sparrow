package com.opensociety.sparrow.profile

data class ConnectionResponse(
    val connections: List<Connection>,
    val totalPages: Int,
    val currentPage: Int
)
