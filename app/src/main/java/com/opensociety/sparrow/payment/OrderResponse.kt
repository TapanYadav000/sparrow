package com.opensociety.sparrow.payment

data class OrderResponse(
    val status: String, val message: String, val data: OrderDataResponse
)
